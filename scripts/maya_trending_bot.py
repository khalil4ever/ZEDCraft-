#!/usr/bin/env python3
"""
Maya — Automated Trending YouTube Video Bot for Discord Webhooks.

Fetches trending YouTube videos using a 4-tier resilient pipeline:
  1. Official YouTube Data API v3 (if YOUTUBE_API_KEY is configured)
  2. YouTube Innertube Browse API (FEtrending / FEexplore — zero API key required)
  3. YouTube Trending HTML (ytInitialData parser supporting videoRenderer & lockupViewModel)
  4. yt-dlp fallback (if installed)

Deduplicates against a persisted JSON history file so Maya never repeats videos,
and posts polished rich embeds to the configured Discord webhook.
"""

from __future__ import annotations

import json
import os
import re
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) "
    "Chrome/131.0.0.0 Safari/537.36"
)
ACCENT_COLORS = [0xF41F4E, 0x8B5CF6, 0x3B82F6]  # ZEDCraft crimson, violet, electric blue


@dataclass
class TrendingVideo:
    video_id: str
    title: str
    channel: str
    views: str = ""
    duration: str = ""
    published: str = ""
    thumbnail_url: str = ""
    source: str = ""

    @property
    def watch_url(self) -> str:
        return f"https://www.youtube.com/watch?v={self.video_id}"

    @property
    def best_thumbnail(self) -> str:
        return self.thumbnail_url or f"https://i.ytimg.com/vi/{self.video_id}/hqdefault.jpg"


def format_compact_number(value: int | str | None) -> str:
    if value is None:
        return ""
    if isinstance(value, str):
        stripped = value.strip()
        if not stripped.isdigit():
            return stripped
        num = int(stripped)
    else:
        num = int(value)
    if num >= 1_000_000_000:
        return f"{num / 1_000_000_000:.1f}B views"
    if num >= 1_000_000:
        return f"{num / 1_000_000:.1f}M views"
    if num >= 1_000:
        return f"{num / 1_000:.1f}K views"
    return f"{num:,} views"


def format_iso_duration(iso: str) -> str:
    match = re.match(r"PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?", iso or "")
    if not match:
        return ""
    hours = int(match.group(1) or 0)
    minutes = int(match.group(2) or 0)
    seconds = int(match.group(3) or 0)
    if hours > 0:
        return f"{hours}:{minutes:02d}:{seconds:02d}"
    return f"{minutes}:{seconds:02d}"


def format_seconds_duration(seconds: int | float | None) -> str:
    if not seconds:
        return ""
    total = int(seconds)
    hours, rem = divmod(total, 3600)
    minutes, secs = divmod(rem, 60)
    if hours > 0:
        return f"{hours}:{minutes:02d}:{secs:02d}"
    return f"{minutes}:{secs:02d}"


def http_request_json(
    url: str,
    *,
    method: str = "GET",
    payload: dict[str, Any] | None = None,
    headers: dict[str, str] | None = None,
    timeout: int = 20,
) -> tuple[int, dict[str, Any] | str]:
    req_headers = {"User-Agent": USER_AGENT, "Accept-Language": "en-US,en;q=0.9"}
    if headers:
        req_headers.update(headers)
    data = None
    if payload is not None:
        data = json.dumps(payload).encode("utf-8")
        req_headers.setdefault("Content-Type", "application/json")
    req = urllib.request.Request(url, data=data, headers=req_headers, method=method)
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        raw = resp.read().decode("utf-8", errors="replace")
        try:
            return resp.status, json.loads(raw)
        except json.JSONDecodeError:
            return resp.status, raw


# ---------------------------------------------------------------------------
# Tier 1: Official YouTube Data API v3 (optional YOUTUBE_API_KEY)
# ---------------------------------------------------------------------------
def fetch_via_youtube_api(api_key: str, region: str, limit: int = 20) -> list[TrendingVideo]:
    if not api_key or api_key.startswith("YOUR_") or api_key == "MY_YOUTUBE_API_KEY":
        return []
    params = urllib.parse.urlencode(
        {
            "part": "snippet,statistics,contentDetails",
            "chart": "mostPopular",
            "regionCode": region,
            "maxResults": str(min(limit, 50)),
            "key": api_key,
        }
    )
    url = f"https://www.googleapis.com/youtube/v3/videos?{params}"
    _, body = http_request_json(url)
    if not isinstance(body, dict):
        return []
    videos: list[TrendingVideo] = []
    for item in body.get("items", []):
        vid = item.get("id")
        snippet = item.get("snippet", {})
        stats = item.get("statistics", {})
        details = item.get("contentDetails", {})
        if not vid or not snippet.get("title"):
            continue
        thumbs = snippet.get("thumbnails", {})
        thumb = (
            thumbs.get("maxres", {}).get("url")
            or thumbs.get("high", {}).get("url")
            or thumbs.get("medium", {}).get("url")
            or ""
        )
        published_raw = snippet.get("publishedAt", "")
        published = published_raw[:10] if len(published_raw) >= 10 else ""
        videos.append(
            TrendingVideo(
                video_id=vid,
                title=snippet["title"].strip(),
                channel=snippet.get("channelTitle", "YouTube Creator").strip(),
                views=format_compact_number(stats.get("viewCount")),
                duration=format_iso_duration(details.get("duration", "")),
                published=published,
                thumbnail_url=thumb,
                source="youtube_data_api_v3",
            )
        )
    return videos


# ---------------------------------------------------------------------------
# Shared ytInitialData / Innertube JSON tree walker
# ---------------------------------------------------------------------------
def _extract_text(node: Any) -> str:
    if isinstance(node, str):
        return node.strip()
    if isinstance(node, dict):
        if "simpleText" in node:
            return str(node["simpleText"]).strip()
        if "content" in node and isinstance(node["content"], str):
            return node["content"].strip()
        if "runs" in node and isinstance(node["runs"], list):
            return "".join(str(r.get("text", "")) for r in node["runs"] if isinstance(r, dict)).strip()
    return ""


def _walk_yt_nodes(obj: Any, out: list[TrendingVideo], seen: set[str], source: str) -> None:
    if isinstance(obj, list):
        for item in obj:
            _walk_yt_nodes(item, out, seen, source)
        return
    if not isinstance(obj, dict):
        return

    # Classic YouTube videoRenderer
    if "videoRenderer" in obj and isinstance(obj["videoRenderer"], dict):
        vr = obj["videoRenderer"]
        vid = vr.get("videoId", "")
        title = _extract_text(vr.get("title"))
        if vid and len(vid) == 11 and title and vid not in seen:
            seen.add(vid)
            channel = (
                _extract_text(vr.get("ownerText"))
                or _extract_text(vr.get("longBylineText"))
                or _extract_text(vr.get("shortBylineText"))
                or "YouTube Creator"
            )
            views = _extract_text(vr.get("shortViewCountText")) or _extract_text(vr.get("viewCountText"))
            duration = _extract_text(vr.get("lengthText"))
            published = _extract_text(vr.get("publishedTimeText"))
            out.append(
                TrendingVideo(
                    video_id=vid,
                    title=title,
                    channel=channel,
                    views=views,
                    duration=duration,
                    published=published,
                    thumbnail_url=f"https://i.ytimg.com/vi/{vid}/hqdefault.jpg",
                    source=source,
                )
            )
        return

    # Modern YouTube lockupViewModel (2025/2026 layout)
    if "lockupViewModel" in obj and isinstance(obj["lockupViewModel"], dict):
        lv = obj["lockupViewModel"]
        vid = lv.get("contentId", "")
        if vid and len(vid) == 11 and vid not in seen:
            meta = lv.get("metadata", {}).get("lockupMetadataViewModel", {})
            title = _extract_text(meta.get("title"))
            rows = meta.get("metadata", {}).get("contentMetadataViewModel", {}).get("metadataRows", [])
            parts: list[str] = []
            for row in rows:
                for part in row.get("metadataParts", []):
                    txt = _extract_text(part.get("text"))
                    if txt:
                        parts.append(txt)
            channel = parts[0] if parts else "YouTube Creator"
            views = next((p for p in parts[1:] if "view" in p.lower()), "")
            published = next((p for p in parts[1:] if "ago" in p.lower()), "")
            if title:
                seen.add(vid)
                out.append(
                    TrendingVideo(
                        video_id=vid,
                        title=title,
                        channel=channel,
                        views=views,
                        published=published,
                        thumbnail_url=f"https://i.ytimg.com/vi/{vid}/hqdefault.jpg",
                        source=source,
                    )
                )
        return

    for val in obj.values():
        _walk_yt_nodes(val, out, seen, source)


# ---------------------------------------------------------------------------
# Tier 2: YouTube Innertube Browse API (zero API key required)
# ---------------------------------------------------------------------------
def fetch_via_innertube(region: str) -> list[TrendingVideo]:
    videos: list[TrendingVideo] = []
    seen: set[str] = set()
    for browse_id in ("FEtrending", "FEexplore"):
        try:
            payload = {
                "context": {
                    "client": {
                        "clientName": "WEB",
                        "clientVersion": "2.20260101.00.00",
                        "hl": "en",
                        "gl": region,
                    }
                },
                "browseId": browse_id,
            }
            _, data = http_request_json(
                "https://www.youtube.com/youtubei/v1/browse?prettyPrint=false",
                method="POST",
                payload=payload,
                headers={"Origin": "https://www.youtube.com", "Referer": "https://www.youtube.com/"},
            )
            if isinstance(data, dict):
                _walk_yt_nodes(data, videos, seen, f"innertube_{browse_id}")
            if len(videos) >= 10:
                break
        except Exception as exc:
            print(f"[Maya] Innertube {browse_id} skipped: {exc}")
    return videos


# ---------------------------------------------------------------------------
# Tier 3: YouTube Web HTML ytInitialData parser
# ---------------------------------------------------------------------------
def _extract_initial_data_from_html(html: str) -> dict[str, Any] | None:
    patterns = [
        r"var\s+ytInitialData\s*=\s*(\{.+?\})\s*;\s*</script>",
        r"window\[\"ytInitialData\"\]\s*=\s*(\{.+?\})\s*;\s*</script>",
        r"ytInitialData\s*=\s*(\{.+?\})\s*;",
    ]
    for pattern in patterns:
        match = re.search(pattern, html, re.DOTALL)
        if match:
            try:
                return json.loads(match.group(1))
            except json.JSONDecodeError:
                continue
    return None


def fetch_via_web_html(region: str) -> list[TrendingVideo]:
    urls = [
        f"https://www.youtube.com/feed/trending?gl={urllib.parse.quote(region)}&hl=en",
        # Most-viewed videos uploaded today (fallback if /feed/trending redirects in a region)
        f"https://www.youtube.com/results?search_query=trending&sp=CAMSBAgCEAE%253D&gl={urllib.parse.quote(region)}&hl=en",
    ]
    videos: list[TrendingVideo] = []
    seen: set[str] = set()
    for url in urls:
        try:
            _, raw = http_request_json(
                url,
                headers={"Cookie": "CONSENT=YES+cb.20240101-01-p0.en+FX+999; PREF=hl=en"},
            )
            if isinstance(raw, str):
                initial_data = _extract_initial_data_from_html(raw)
                if initial_data:
                    _walk_yt_nodes(initial_data, videos, seen, "youtube_web_html")
            if len(videos) >= 10:
                break
        except Exception as exc:
            print(f"[Maya] Web HTML fetch skipped ({url}): {exc}")
    return videos


# ---------------------------------------------------------------------------
# Tier 4: yt-dlp resilient fallback
# ---------------------------------------------------------------------------
def fetch_via_yt_dlp(region: str) -> list[TrendingVideo]:
    targets = [
        f"https://www.youtube.com/feed/trending?gl={region}",
        "ytsearch15:trending viral video today",
    ]
    videos: list[TrendingVideo] = []
    seen: set[str] = set()
    for target in targets:
        try:
            proc = subprocess.run(
                [
                    "yt-dlp",
                    "--flat-playlist",
                    "--dump-json",
                    "--no-warnings",
                    "--playlist-end",
                    "15",
                    target,
                ],
                capture_output=True,
                text=True,
                timeout=45,
                check=False,
            )
            for line in proc.stdout.splitlines():
                line = line.strip()
                if not line.startswith("{"):
                    continue
                item = json.loads(line)
                vid = item.get("id", "")
                title = (item.get("title") or "").strip()
                if vid and len(vid) == 11 and title and vid not in seen:
                    seen.add(vid)
                    videos.append(
                        TrendingVideo(
                            video_id=vid,
                            title=title,
                            channel=(item.get("channel") or item.get("uploader") or "YouTube Creator").strip(),
                            views=format_compact_number(item.get("view_count")),
                            duration=format_seconds_duration(item.get("duration")),
                            thumbnail_url=f"https://i.ytimg.com/vi/{vid}/hqdefault.jpg",
                            source="yt_dlp",
                        )
                    )
            if len(videos) >= 5:
                break
        except FileNotFoundError:
            print("[Maya] yt-dlp not installed; skipping Tier 4.")
            break
        except Exception as exc:
            print(f"[Maya] yt-dlp target skipped ({target}): {exc}")
    return videos


def fetch_trending_videos(region: str, api_key: str) -> list[TrendingVideo]:
    # Tier 1: Official YouTube Data API v3
    if api_key and not api_key.startswith("YOUR_"):
        try:
            vids = fetch_via_youtube_api(api_key, region)
            if vids:
                print(f"[Maya] Loaded {len(vids)} trending videos via YouTube Data API v3.")
                return vids
        except Exception as exc:
            print(f"[Maya] YouTube Data API v3 fallback triggered: {exc}")

    # Tier 2: Innertube Browse API
    vids = fetch_via_innertube(region)
    if vids:
        print(f"[Maya] Loaded {len(vids)} trending videos via YouTube Innertube.")
        return vids

    # Tier 3: Web HTML ytInitialData
    vids = fetch_via_web_html(region)
    if vids:
        print(f"[Maya] Loaded {len(vids)} trending videos via YouTube Web Trending.")
        return vids

    # Tier 4: yt-dlp fallback
    vids = fetch_via_yt_dlp(region)
    if vids:
        print(f"[Maya] Loaded {len(vids)} trending videos via yt-dlp.")
        return vids

    return []


# ---------------------------------------------------------------------------
# History / Deduplication
# ---------------------------------------------------------------------------
def load_history(path: Path) -> list[str]:
    if not path.exists():
        return []
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
        ids = data.get("posted_ids", [])
        return [str(v) for v in ids if isinstance(v, str)]
    except Exception:
        return []


def save_history(path: Path, posted_ids: list[str]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    # Keep the most recent 150 video IDs so the cache stays tiny and fresh
    trimmed = posted_ids[-150:]
    payload = {
        "updated_at": datetime.now(timezone.utc).isoformat(),
        "posted_ids": trimmed,
    }
    path.write_text(json.dumps(payload, indent=2), encoding="utf-8")


# ---------------------------------------------------------------------------
# Discord Webhook Posting (as Maya)
# ---------------------------------------------------------------------------
def build_discord_payload(videos: list[TrendingVideo], region: str) -> dict[str, Any]:
    now_iso = datetime.now(timezone.utc).isoformat()
    embeds: list[dict[str, Any]] = []
    for idx, video in enumerate(videos):
        fields: list[dict[str, Any]] = []
        if video.views:
            fields.append({"name": "Views", "value": video.views, "inline": True})
        if video.duration:
            fields.append({"name": "Duration", "value": video.duration, "inline": True})
        if video.published:
            fields.append({"name": "Uploaded", "value": video.published, "inline": True})

        embed: dict[str, Any] = {
            "title": video.title[:250],
            "url": video.watch_url,
            "color": ACCENT_COLORS[idx % len(ACCENT_COLORS)],
            "author": {"name": f"📺 {video.channel[:200]}"},
            "image": {"url": video.best_thumbnail},
            "footer": {"text": f"Maya • Trending on YouTube ({region})"},
            "timestamp": now_iso,
        }
        if fields:
            embed["fields"] = fields
        embeds.append(embed)

    plural = "video" if len(videos) == 1 else "videos"
    return {
        "username": "Maya",
        "content": f"🔥 **Trending on YouTube right now** — Maya picked {len(videos)} fresh {plural} for you:",
        "embeds": embeds,
    }


def post_to_discord(webhook_url: str, payload: dict[str, Any]) -> None:
    data = json.dumps(payload).encode("utf-8")
    for attempt in range(3):
        req = urllib.request.Request(
            webhook_url,
            data=data,
            headers={
                "Content-Type": "application/json",
                "User-Agent": "Maya-Trending-YouTube-Bot/1.0",
            },
            method="POST",
        )
        try:
            with urllib.request.urlopen(req, timeout=20) as resp:
                if 200 <= resp.status < 300:
                    print(f"[Maya] Posted to Discord successfully (HTTP {resp.status}).")
                    return
                raise RuntimeError(f"Discord returned HTTP {resp.status}")
        except urllib.error.HTTPError as err:
            if err.code == 429 and attempt < 2:
                retry_after = 2.0
                try:
                    err_body = json.loads(err.read().decode("utf-8", errors="replace"))
                    retry_after = float(err_body.get("retry_after", 2.0))
                except Exception:
                    pass
                print(f"[Maya] Rate limited by Discord, retrying in {retry_after:.1f}s...")
                time.sleep(retry_after + 0.5)
                continue
            detail = err.read().decode("utf-8", errors="replace")[:300]
            raise RuntimeError(f"Discord webhook HTTP {err.code}: {detail}") from err


def main() -> int:
    webhook_url = os.environ.get("MAYA_DISCORD_WEBHOOK", "").strip()
    if not webhook_url:
        print("[Maya] ERROR: MAYA_DISCORD_WEBHOOK environment variable is missing.", file=sys.stderr)
        return 1

    region = (os.environ.get("MAYA_REGION") or "US").strip().upper()
    post_count = max(1, min(int(os.environ.get("MAYA_POST_COUNT") or "3"), 5))
    api_key = os.environ.get("YOUTUBE_API_KEY", "").strip()
    history_path = Path(os.environ.get("MAYA_HISTORY_FILE") or ".maya_cache/history.json")
    dry_run = os.environ.get("MAYA_DRY_RUN", "0") == "1"

    videos = fetch_trending_videos(region=region, api_key=api_key)
    if not videos:
        print("[Maya] ERROR: Could not fetch any trending YouTube videos from any tier.", file=sys.stderr)
        return 1

    history = load_history(history_path)
    posted_set = set(history)
    fresh = [v for v in videos if v.video_id not in posted_set]

    if not fresh:
        print("[Maya] All current trending videos were already shared recently. Skipping to avoid duplicates.")
        return 0

    selected = fresh[:post_count]
    payload = build_discord_payload(selected, region=region)

    for v in selected:
        print(f"[Maya] Selected: {v.title} ({v.channel}) -> {v.watch_url}")

    if dry_run:
        print("[Maya] Dry run enabled; skipping Discord POST.")
        return 0

    post_to_discord(webhook_url, payload)
    save_history(history_path, history + [v.video_id for v in selected])
    print(f"[Maya] Updated history ({len(history) + len(selected)} total tracked IDs).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
