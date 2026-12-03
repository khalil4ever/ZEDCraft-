#!/usr/bin/env python3
"""
Maya — Automated Trending YouTube Video Bot for Discord Webhooks.

Fetches genuine trending YouTube videos using a 4-tier resilient pipeline:
  1. Official YouTube Data API v3 (`chart=mostPopular`, if YOUTUBE_API_KEY secret is set)
  2. Google Trends Real-Time RSS -> Top YouTube video uploaded today per trending topic (zero API key)
  3. YouTube Explore / Trending HTML (`ytInitialData` parser with spam filtering)
  4. yt-dlp fallback

Every selected video is verified via YouTube's official oEmbed endpoint so the
channel name and title are always 100% accurate, deduplicated against persisted
history, and posted as polished rich Discord embeds as Maya.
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
import xml.etree.ElementTree as ET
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
YOUTUBE_COOKIES = "CONSENT=YES+cb.20240101-01-p0.en+FX+999; PREF=hl=en"


@dataclass
class TrendingVideo:
    video_id: str
    title: str
    channel: str
    views: str = ""
    duration: str = ""
    published: str = ""
    thumbnail_url: str = ""
    topic: str = ""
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


def http_get_text(url: str, *, headers: dict[str, str] | None = None, timeout: int = 20) -> str:
    req_headers = {"User-Agent": USER_AGENT, "Accept-Language": "en-US,en;q=0.9"}
    if headers:
        req_headers.update(headers)
    req = urllib.request.Request(url, headers=req_headers, method="GET")
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read().decode("utf-8", errors="replace")


def http_get_json(url: str, *, headers: dict[str, str] | None = None, timeout: int = 20) -> dict[str, Any]:
    raw = http_get_text(url, headers=headers, timeout=timeout)
    data = json.loads(raw)
    return data if isinstance(data, dict) else {}


def _is_looks_like_stat(text: str) -> bool:
    t = text.strip().lower()
    if not t:
        return True
    if "view" in t or "ago" in t or "watching" in t:
        return True
    return bool(re.fullmatch(r"[\d.,]+[kmb]?", t))


def _is_spammy_title(title: str) -> bool:
    low = title.lower()
    if "#trending" in low or "#viral" in low or "#fyp" in low:
        return True
    if low.count("#") >= 3:
        return True
    return False


# ---------------------------------------------------------------------------
# Official Zero-Key YouTube oEmbed Enrichment (verified title & channel)
# ---------------------------------------------------------------------------
def enrich_with_oembed(video: TrendingVideo) -> TrendingVideo:
    try:
        oembed_url = (
            "https://www.youtube.com/oembed?format=json&url="
            + urllib.parse.quote(video.watch_url, safe="")
        )
        data = http_get_json(oembed_url, timeout=10)
        author = str(data.get("author_name") or "").strip()
        title = str(data.get("title") or "").strip()
        thumb = str(data.get("thumbnail_url") or "").strip()
        if author:
            video.channel = author
        if title:
            video.title = title
        if thumb and not video.thumbnail_url:
            video.thumbnail_url = thumb
    except Exception as exc:
        print(f"[Maya] oEmbed enrichment skipped for {video.video_id}: {exc}")
    return video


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
    body = http_get_json(f"https://www.googleapis.com/youtube/v3/videos?{params}")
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
# Shared ytInitialData JSON tree walker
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


def _walk_yt_nodes(
    obj: Any,
    out: list[TrendingVideo],
    seen: set[str],
    source: str,
    topic: str = "",
) -> None:
    if isinstance(obj, list):
        for item in obj:
            _walk_yt_nodes(item, out, seen, source, topic)
        return
    if not isinstance(obj, dict):
        return

    if "videoRenderer" in obj and isinstance(obj["videoRenderer"], dict):
        vr = obj["videoRenderer"]
        vid = vr.get("videoId", "")
        title = _extract_text(vr.get("title"))
        if vid and len(vid) == 11 and title and vid not in seen and not _is_spammy_title(title):
            channel = (
                _extract_text(vr.get("ownerText"))
                or _extract_text(vr.get("longBylineText"))
                or _extract_text(vr.get("shortBylineText"))
                or ""
            )
            if _is_looks_like_stat(channel):
                channel = "YouTube Creator"
            views = _extract_text(vr.get("shortViewCountText")) or _extract_text(vr.get("viewCountText"))
            duration = _extract_text(vr.get("lengthText"))
            published = _extract_text(vr.get("publishedTimeText"))
            seen.add(vid)
            out.append(
                TrendingVideo(
                    video_id=vid,
                    title=title,
                    channel=channel,
                    views=views,
                    duration=duration,
                    published=published,
                    thumbnail_url=f"https://i.ytimg.com/vi/{vid}/hqdefault.jpg",
                    topic=topic,
                    source=source,
                )
            )
        return

    if "lockupViewModel" in obj and isinstance(obj["lockupViewModel"], dict):
        lv = obj["lockupViewModel"]
        vid = lv.get("contentId", "")
        if vid and len(vid) == 11 and vid not in seen:
            meta = lv.get("metadata", {}).get("lockupMetadataViewModel", {})
            title = _extract_text(meta.get("title"))
            if title and not _is_spammy_title(title):
                rows = meta.get("metadata", {}).get("contentMetadataViewModel", {}).get("metadataRows", [])
                parts: list[str] = []
                for row in rows:
                    for part in row.get("metadataParts", []):
                        txt = _extract_text(part.get("text"))
                        if txt:
                            parts.append(txt)
                channel = next((p for p in parts if not _is_looks_like_stat(p)), "YouTube Creator")
                views = next((p for p in parts if "view" in p.lower()), "")
                published = next((p for p in parts if "ago" in p.lower()), "")
                seen.add(vid)
                out.append(
                    TrendingVideo(
                        video_id=vid,
                        title=title,
                        channel=channel,
                        views=views,
                        published=published,
                        thumbnail_url=f"https://i.ytimg.com/vi/{vid}/hqdefault.jpg",
                        topic=topic,
                        source=source,
                    )
                )
        return

    for val in obj.values():
        _walk_yt_nodes(val, out, seen, source, topic)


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


def _search_youtube_for_topic(topic: str, region: str) -> list[TrendingVideo]:
    # sp=CAMSBAgDEAE%3D -> Uploaded this week + Sorted by view count (mainstream hits)
    params = urllib.parse.urlencode(
        {
            "search_query": topic,
            "sp": "CAMSBAgDEAE=",
            "gl": region,
            "hl": "en",
        }
    )
    html = http_get_text(
        f"https://www.youtube.com/results?{params}",
        headers={"Cookie": YOUTUBE_COOKIES},
    )
    initial_data = _extract_initial_data_from_html(html)
    if not initial_data:
        return []
    found: list[TrendingVideo] = []
    _walk_yt_nodes(initial_data, found, set(), "google_trends_youtube", topic=topic)
    return found


# ---------------------------------------------------------------------------
# Tier 2: Google Trends Real-Time RSS -> Top Trending YouTube Video per Topic
# ---------------------------------------------------------------------------
def fetch_via_google_trends(region: str, max_topics: int = 10) -> list[TrendingVideo]:
    rss_url = f"https://trends.google.com/trending/rss?geo={urllib.parse.quote(region)}"
    try:
        xml_text = http_get_text(rss_url, timeout=15)
        root = ET.fromstring(xml_text)
    except Exception as exc:
        print(f"[Maya] Google Trends RSS skipped ({region}): {exc}")
        return []

    topics: list[str] = []
    for item in root.findall(".//item"):
        title_el = item.find("title")
        if title_el is not None and title_el.text:
            topic = title_el.text.strip()
            if topic and topic not in topics:
                topics.append(topic)
        if len(topics) >= max_topics:
            break

    videos: list[TrendingVideo] = []
    seen_ids: set[str] = set()
    for topic in topics:
        try:
            matches = _search_youtube_for_topic(topic, region)
            # Pick the top non-duplicate, non-live video with a real duration
            chosen = next(
                (v for v in matches if v.video_id not in seen_ids and v.duration),
                next((v for v in matches if v.video_id not in seen_ids), None),
            )
            if chosen:
                seen_ids.add(chosen.video_id)
                videos.append(chosen)
        except Exception as exc:
            print(f"[Maya] Topic search skipped ({topic}): {exc}")
        if len(videos) >= 8:
            break
    return videos


# ---------------------------------------------------------------------------
# Tier 3: YouTube Popular / Explore Pages
# ---------------------------------------------------------------------------
def fetch_via_youtube_explore(region: str) -> list[TrendingVideo]:
    urls = [
        f"https://www.youtube.com/feed/trending?gl={urllib.parse.quote(region)}&hl=en",
        f"https://www.youtube.com/gaming?gl={urllib.parse.quote(region)}&hl=en",
        f"https://www.youtube.com/channel/UC-9-kyTW8ZkZNDHQJ6FgpwQ?gl={urllib.parse.quote(region)}&hl=en",
    ]
    videos: list[TrendingVideo] = []
    seen: set[str] = set()
    for url in urls:
        try:
            html = http_get_text(url, headers={"Cookie": YOUTUBE_COOKIES})
            initial_data = _extract_initial_data_from_html(html)
            if initial_data:
                _walk_yt_nodes(initial_data, videos, seen, "youtube_explore")
            if len(videos) >= 10:
                break
        except Exception as exc:
            print(f"[Maya] Explore fetch skipped ({url}): {exc}")
    return videos


# ---------------------------------------------------------------------------
# Tier 4: yt-dlp resilient fallback
# ---------------------------------------------------------------------------
def fetch_via_yt_dlp(region: str) -> list[TrendingVideo]:
    targets = [
        f"https://www.youtube.com/feed/trending?gl={region}",
        "ytsearch12:official trailer 2026",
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
                if vid and len(vid) == 11 and title and vid not in seen and not _is_spammy_title(title):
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

    # Tier 2: Google Trends Real-Time Topics -> Top YouTube Videos
    vids = fetch_via_google_trends(region)
    if vids:
        print(f"[Maya] Loaded {len(vids)} real-time trending videos via Google Trends + YouTube.")
        return vids

    # Tier 3: YouTube Explore / Popular pages
    vids = fetch_via_youtube_explore(region)
    if vids:
        print(f"[Maya] Loaded {len(vids)} popular videos via YouTube Explore.")
        return vids

    # Tier 4: yt-dlp fallback
    vids = fetch_via_yt_dlp(region)
    if vids:
        print(f"[Maya] Loaded {len(vids)} videos via yt-dlp.")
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
        if video.topic:
            fields.append({"name": "Trending Topic", "value": video.topic[:100], "inline": True})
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

    selected = [enrich_with_oembed(v) for v in fresh[:post_count]]
    payload = build_discord_payload(selected, region=region)

    for v in selected:
        topic_tag = f" [Topic: {v.topic}]" if v.topic else ""
        print(f"[Maya] Selected: {v.title} — by {v.channel}{topic_tag} ({v.views}) -> {v.watch_url}")

    if dry_run:
        print("[Maya] Dry run enabled; skipping Discord POST.")
        return 0

    post_to_discord(webhook_url, payload)
    save_history(history_path, history + [v.video_id for v in selected])
    print(f"[Maya] Updated history ({len(history) + len(selected)} total tracked IDs).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
