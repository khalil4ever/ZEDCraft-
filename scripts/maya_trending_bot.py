#!/usr/bin/env python3
"""
Maya — Automated Viral Faceless & Short-Form Content Niche Tutorial Bot for Discord.

Modeled directly on the user's 3 reference videos:
  - 9bXK_1z71Pg: "Create This New Ai Niche & Go Viral In 48hrs | 100% FREE Tools" (Mark Ai Guy, 15:22)
  - OG0Ki3N0JKw: "How To Create Viral Roblox Animation Shorts With Claude!" (Cocajola, 12:17)
  - GHKjWpD3BII: "How I Make VIRAL Roblox Videos ($20k/Month)" (James Rasp, 11:03)

Hunts ONLY last-7-day YouTube tutorials teaching viewers how to create a specific,
repeatable viral short-form / faceless video format (Shorts, Reels, TikTok, AI video
niches, Claude/Blender/Roblox animation Shorts, satisfying transformations, AI
storytelling Shorts). Explicitly rejects software/dev/MCP/agency setup tutorials,
coding courses, music, news, gameplay, vlogs, reactions, crypto, and giveaways.

Ranks by views-per-hour + engagement, scores 0-10 via Gemini Free Tier, and posts
ONLY close matches scoring 8/10 or higher. Fail-closed: if Gemini fails or nothing
scores 8+, Maya posts NOTHING.
"""

from __future__ import annotations

import argparse
import json
import os
import random
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from dataclasses import dataclass, field
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Any

SCRIPT_DIR = Path(__file__).resolve().parent
DEFAULT_KEYWORDS_FILE = SCRIPT_DIR / "maya_keywords.json"
DEFAULT_OPENERS_FILE = SCRIPT_DIR / "maya_openers.json"

USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) "
    "Chrome/131.0.0.0 Safari/537.36"
)
YOUTUBE_COOKIES = "CONSENT=YES+cb.20240101-01-p0.en+FX+999; PREF=hl=en"
MAYA_ACCENT_COLOR = 0xF41F4E  # ZEDCraft electric crimson

GEMINI_FREE_MODELS = [
    "gemini-2.5-flash",
    "gemini-2.0-flash",
    "gemini-2.5-flash-lite",
]

# Explicit reject patterns: dev/MCP/software/agency setup guides + non-creator noise
BLOCKED_TITLE_PATTERNS = [
    # Software / MCP / Dev / Agency / General Business Setup Guides (explicitly rejected)
    r"\b(mcp\s+server|claude\s+mcp|connect\s+claude|model\s+context\s+protocol|mcp\s+setup|mcp\s+tutorial)\b",
    r"\b(agentic\s+ai|ai\s+agent\s+course|build\s+ai\s+agents|rag\s+pipeline|vector\s+database|langchain|langgraph|crewai)\b",
    r"\b(claude\s+limit|rate\s+limit|context\s+window|system\s+prompt\s+engineering|vibe\s+coding|coding\s+tutorial)\b",
    r"\b(ai\s+agency|start\s+an?\s+ai\s+agency|saas\s+app|micro\s+saas|crm\s+automation|lead\s+gen|cold\s+email)\b",
    r"\b(gmail\s+automation|slack\s+bot|whatsapp\s+bot|telegram\s+bot|discord\s+bot|calendar\s+automation|inbox\s+automation)\b",
    r"\b(n8n'?s?\s+free\s+ai\s+agent|nod\s+full\s+guide|install\s+nod|self[\s-]host|docker\s+compose|vps\s+setup|api\s+integration)\b",
    r"\b(full\s+course|crash\s+course|from\s+scratch\s+in\s+\d+\s+hours?|python\s+tutorial|javascript|nextjs|react\s+tutorial)\b",
    # Non-creator noise: music, news, actual gameplay, vlogs, reactions, compilations, scams, crypto
    r"\b(official\s+(music\s+)?video|official\s+audio|lyric\s+video|full\s+song|music\s+video)\b",
    r"\b(breaking\s+news|live\s+news|press\s+conference|election|politics|podcast\s+clip)\b",
    r"\b(gameplay|playthrough|let'?s\s+play|mabar|gta\s*[56v]|minecraft\s+survival|fortnite\s+gameplay|valorant|warzone|fifa)\b",
    r"\b(day\s+in\s+(my|the)\s+life|vlog|morning\s+routine|mukbang|prank|reaction\s+to|reacts\s+to|reacting\s+to)\b",
    r"\b(compilation|funny\s+ai|ai\s+fails|try\s+not\s+to\s+laugh|top\s+\d+\s+weirdest)\b",
    r"\b(giveaway|win\s+\$\d+|free\s+iphone|free\s+robux|subscribe\s+to\s+win)\b",
    r"\b(crypto|bitcoin|ethereum|solana|memecoin|altcoin|airdrop|forex|trading\s+bot|binary\s+options)\b",
    r"(?:\bget\s+rich\s+quick\b|\bovernight\s+millionaire\b|\bmoney\s+glitch\b)",
    r"\b(in\s+hindi|in\s+urdu|in\s+tamil|in\s+telugu|en\s+espa[ñn]ol|em\s+portugu[êe]s|bahasa\s+indonesia)\b",
]

# Must show clear viral short-form / faceless video niche creation intent
CONTENT_NICHE_SIGNALS = [
    "shorts",
    "reels",
    "tiktok",
    "faceless",
    "ai niche",
    "new niche",
    "youtube niche",
    "viral niche",
    "viral video",
    "viral ai",
    "viral animation",
    "viral roblox",
    "roblox animation",
    "roblox shorts",
    "animation shorts",
    "stickman",
    "storytelling",
    "youtube automation",
    "shorts automation",
    "google flow",
    "omniflash",
    "kling",
    "veo",
    "sora",
    "capcut",
    "higgsfield",
    "monetize",
    "faceless channel",
    "go viral",
]

METHOD_SIGNALS = [
    "how to",
    "how i make",
    "how i made",
    "create this",
    "create viral",
    "make viral",
    "tutorial",
    "step by step",
    "step-by-step",
    "workflow",
    "full guide",
    "complete guide",
    "100% free",
    "free tools",
    "free skill",
    "blueprint",
    "formula",
    "method",
    "in 48",
    "in 24",
    "from scratch",
    "build a faceless",
    "start a faceless",
]


@dataclass
class AutomationCandidate:
    video_id: str
    title: str
    channel: str
    view_count: int
    like_count: int = 0
    comment_count: int = 0
    age_hours: float = 24.0
    duration_seconds: int = 0
    duration_text: str = ""
    published_text: str = ""
    description: str = ""
    thumbnail_url: str = ""
    matched_keyword: str = ""
    ai_score: int = 0
    ai_reason: str = ""
    copy_guide: str = ""
    ai_opener: str = ""
    extras: dict[str, Any] = field(default_factory=dict)

    @property
    def watch_url(self) -> str:
        return f"https://www.youtube.com/watch?v={self.video_id}"

    @property
    def best_thumbnail(self) -> str:
        return self.thumbnail_url or f"https://i.ytimg.com/vi/{self.video_id}/hqdefault.jpg"

    @property
    def views_per_hour(self) -> float:
        return self.view_count / max(self.age_hours, 1.0)

    @property
    def engagement_rate(self) -> float:
        if self.view_count <= 0:
            return 0.0
        return (self.like_count + self.comment_count * 3) / float(self.view_count)

    @property
    def rank_score(self) -> float:
        # Rank by views per hour boosted by engagement, plus a gentle preference for the 6-25 min sweet spot
        engagement_multiplier = 1.0 + min(self.engagement_rate * 25.0, 2.5)
        length_bonus = 1.15 if (360 <= self.duration_seconds <= 1500) else 1.0
        return self.views_per_hour * engagement_multiplier * length_bonus


# ---------------------------------------------------------------------------
# Formatting & parsing helpers
# ---------------------------------------------------------------------------
def format_compact_views(num: int) -> str:
    if num >= 1_000_000_000:
        return f"{num / 1_000_000_000:.1f}B views"
    if num >= 1_000_000:
        return f"{num / 1_000_000:.1f}M views"
    if num >= 1_000:
        return f"{num / 1_000:.1f}K views"
    return f"{num:,} views"


def format_vph(vph: float) -> str:
    if vph >= 1_000_000:
        return f"{vph / 1_000_000:.1f}M/hr"
    if vph >= 1_000:
        return f"{vph / 1_000:.1f}K/hr"
    return f"{int(round(vph)):,}/hr"


def parse_compact_int(text: str) -> int:
    if not text:
        return 0
    cleaned = text.lower().replace(",", "").replace("views", "").replace("view", "").strip()
    m = re.search(r"([\d.]+)\s*([kmb])?", cleaned)
    if not m:
        return 0
    val = float(m.group(1))
    suffix = m.group(2)
    if suffix == "b":
        val *= 1_000_000_000
    elif suffix == "m":
        val *= 1_000_000
    elif suffix == "k":
        val *= 1_000
    return int(val)


def parse_duration_seconds(text: str) -> int:
    if not text:
        return 0
    if text.startswith("PT"):
        m = re.match(r"PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?", text)
        if not m:
            return 0
        return int(m.group(1) or 0) * 3600 + int(m.group(2) or 0) * 60 + int(m.group(3) or 0)
    parts = [p for p in text.strip().split(":") if p.isdigit()]
    if not parts:
        return 0
    total = 0
    for p in parts:
        total = total * 60 + int(p)
    return total


def format_duration_seconds(seconds: int) -> str:
    if seconds <= 0:
        return ""
    h, rem = divmod(seconds, 3600)
    m, s = divmod(rem, 60)
    if h > 0:
        return f"{h}:{m:02d}:{s:02d}"
    return f"{m}:{s:02d}"


def parse_relative_age_hours(text: str) -> float | None:
    if not text:
        return None
    low = text.lower().replace("streamed", "").strip()
    if "just now" in low or "second" in low:
        return 0.25
    m = re.search(r"(\d+)\s*(minute|min|m|hour|hr|h|day|d|week|wk|w|month|mo|year|yr|y)\b", low)
    if not m:
        return None
    n = float(m.group(1))
    unit = m.group(2)
    if unit in ("minute", "min", "m"):
        return max(n / 60.0, 0.25)
    if unit in ("hour", "hr", "h"):
        return max(n, 0.5)
    if unit in ("day", "d"):
        return n * 24.0
    if unit in ("week", "wk", "w"):
        return n * 168.0
    if unit in ("month", "mo"):
        return n * 720.0
    return n * 8760.0


def parse_iso_age_hours(iso_str: str) -> float | None:
    if not iso_str:
        return None
    try:
        dt = datetime.fromisoformat(iso_str.replace("Z", "+00:00"))
        if dt.tzinfo is None:
            dt = dt.replace(tzinfo=timezone.utc)
        delta = datetime.now(timezone.utc) - dt
        return max(delta.total_seconds() / 3600.0, 0.25)
    except ValueError:
        return None


def http_get_text(url: str, *, headers: dict[str, str] | None = None, timeout: int = 20) -> str:
    req_headers = {"User-Agent": USER_AGENT, "Accept-Language": "en-US,en;q=0.9"}
    if headers:
        req_headers.update(headers)
    req = urllib.request.Request(url, headers=req_headers, method="GET")
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read().decode("utf-8", errors="replace")


def http_post_json(
    url: str,
    payload: dict[str, Any],
    *,
    headers: dict[str, str] | None = None,
    timeout: int = 30,
) -> tuple[int, dict[str, Any] | str]:
    req_headers = {
        "User-Agent": USER_AGENT,
        "Content-Type": "application/json",
    }
    if headers:
        req_headers.update(headers)
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(url, data=data, headers=req_headers, method="POST")
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        raw = resp.read().decode("utf-8", errors="replace")
        try:
            return resp.status, json.loads(raw)
        except json.JSONDecodeError:
            return resp.status, raw


# ---------------------------------------------------------------------------
# Editable keyword & opener config loaders
# ---------------------------------------------------------------------------
def load_keywords(path: Path) -> list[str]:
    data = json.loads(path.read_text(encoding="utf-8"))
    kws = data.get("keywords", []) if isinstance(data, dict) else data
    cleaned = [str(k).strip() for k in kws if str(k).strip()]
    if not cleaned:
        raise RuntimeError(f"No keywords configured in {path}")
    return cleaned


def load_openers(path: Path) -> list[str]:
    data = json.loads(path.read_text(encoding="utf-8"))
    ops = data.get("openers", []) if isinstance(data, dict) else data
    cleaned = [str(o).strip() for o in ops if str(o).strip()]
    if len(cleaned) < 30:
        raise RuntimeError(f"Expected at least 30 openers in {path}, found {len(cleaned)}")
    return cleaned


def select_rotating_keywords(keywords: list[str], cursor: int, count: int) -> tuple[list[str], int]:
    total = len(keywords)
    n = min(max(1, count), total)
    picked = [keywords[(cursor + i) % total] for i in range(n)]
    next_cursor = (cursor + n) % total
    return picked, next_cursor


# ---------------------------------------------------------------------------
# YouTube 7-Day Search (API v3 when key exists, zero-key web search otherwise)
# ---------------------------------------------------------------------------
def search_youtube_api_v3(
    keywords: list[str],
    api_key: str,
    region: str,
    max_per_keyword: int = 8,
) -> list[AutomationCandidate]:
    cutoff = (datetime.now(timezone.utc) - timedelta(days=7)).strftime("%Y-%m-%dT%H:%M:%SZ")
    id_to_keyword: dict[str, str] = {}

    for kw in keywords:
        params = urllib.parse.urlencode(
            {
                "part": "id",
                "q": kw,
                "type": "video",
                "publishedAfter": cutoff,
                "relevanceLanguage": "en",
                "regionCode": region,
                "order": "relevance",
                "maxResults": str(min(max_per_keyword, 15)),
                "key": api_key,
            }
        )
        raw = http_get_text(f"https://www.googleapis.com/youtube/v3/search?{params}")
        body = json.loads(raw)
        for item in body.get("items", []):
            vid = item.get("id", {}).get("videoId", "")
            if vid and len(vid) == 11 and vid not in id_to_keyword:
                id_to_keyword[vid] = kw

    if not id_to_keyword:
        return []

    candidates: list[AutomationCandidate] = []
    all_ids = list(id_to_keyword.keys())
    for i in range(0, len(all_ids), 50):
        batch = all_ids[i : i + 50]
        params = urllib.parse.urlencode(
            {
                "part": "snippet,statistics,contentDetails",
                "id": ",".join(batch),
                "key": api_key,
            }
        )
        raw = http_get_text(f"https://www.googleapis.com/youtube/v3/videos?{params}")
        body = json.loads(raw)
        for item in body.get("items", []):
            vid = item.get("id", "")
            snippet = item.get("snippet", {})
            stats = item.get("statistics", {})
            details = item.get("contentDetails", {})
            if snippet.get("liveBroadcastContent") in ("live", "upcoming"):
                continue
            age_h = parse_iso_age_hours(snippet.get("publishedAt", ""))
            if age_h is None or age_h > 168.0:
                continue
            dur_s = parse_duration_seconds(details.get("duration", ""))
            thumbs = snippet.get("thumbnails", {})
            thumb = (
                thumbs.get("maxres", {}).get("url")
                or thumbs.get("high", {}).get("url")
                or thumbs.get("medium", {}).get("url")
                or ""
            )
            candidates.append(
                AutomationCandidate(
                    video_id=vid,
                    title=str(snippet.get("title", "")).strip(),
                    channel=str(snippet.get("channelTitle", "")).strip() or "YouTube Creator",
                    view_count=int(stats.get("viewCount") or 0),
                    like_count=int(stats.get("likeCount") or 0),
                    comment_count=int(stats.get("commentCount") or 0),
                    age_hours=age_h,
                    duration_seconds=dur_s,
                    duration_text=format_duration_seconds(dur_s),
                    published_text=str(snippet.get("publishedAt", ""))[:10],
                    description=str(snippet.get("description", "")).strip()[:2200],
                    thumbnail_url=thumb,
                    matched_keyword=id_to_keyword.get(vid, ""),
                )
            )
    return candidates


def _extract_yt_text(node: Any) -> str:
    if isinstance(node, str):
        return node.strip()
    if isinstance(node, dict):
        if "simpleText" in node:
            return str(node["simpleText"]).strip()
        if "runs" in node and isinstance(node["runs"], list):
            return "".join(str(r.get("text", "")) for r in node["runs"] if isinstance(r, dict)).strip()
    return ""


def _enrich_watch_metadata(candidate: AutomationCandidate) -> AutomationCandidate:
    """Pulls full description, exact views, likes, and comments from the public watch page."""
    try:
        html = http_get_text(
            f"https://www.youtube.com/watch?v={candidate.video_id}&hl=en",
            headers={"Cookie": YOUTUBE_COOKIES},
            timeout=15,
        )
        desc_m = re.search(r'"attributedDescription":\{"content":"((?:[^"\\]|\\.)*)"', html)
        if desc_m:
            try:
                candidate.description = json.loads('"' + desc_m.group(1) + '"')[:2200].strip()
            except json.JSONDecodeError:
                candidate.description = desc_m.group(1).replace("\\n", "\n")[:2200].strip()

        views_m = re.search(r'"videoViewCountRenderer":\{"viewCount":\{"simpleText":"([^"]+)"', html)
        if views_m:
            exact_views = parse_compact_int(views_m.group(1))
            if exact_views > 0:
                candidate.view_count = exact_views

        like_m = (
            re.search(r'"likeCount":\s*(\d+)', html)
            or re.search(r"like this video along with ([\d,]+) other people", html)
        )
        if like_m:
            candidate.like_count = int(like_m.group(1).replace(",", ""))

        comment_m = re.search(r'"contextualInfo":\{"runs":\[\{"text":"([\d.,KMBkmb]+)"\}', html)
        if comment_m:
            candidate.comment_count = parse_compact_int(comment_m.group(1))

        rel_m = re.search(
            r'"relativeDateText":\{"accessibility":\{"accessibilityData":\{"label":"([^"]+)"',
            html,
        )
        if rel_m:
            parsed_h = parse_relative_age_hours(rel_m.group(1))
            if parsed_h is not None:
                candidate.age_hours = parsed_h
                candidate.published_text = rel_m.group(1)
    except Exception as exc:
        print(f"[Maya] Watch enrichment skipped for {candidate.video_id}: {exc}")
    return candidate


def search_youtube_web_7d(
    keywords: list[str],
    region: str,
    max_per_keyword: int = 10,
) -> list[AutomationCandidate]:
    # sp=EgQIAxAB -> Type: Video + Upload Date: This week (last 7 days)
    seen: dict[str, AutomationCandidate] = {}

    for kw in keywords:
        params = urllib.parse.urlencode(
            {
                "search_query": kw,
                "sp": "EgQIAxAB",
                "hl": "en",
                "gl": region,
            }
        )
        try:
            html = http_get_text(
                f"https://www.youtube.com/results?{params}",
                headers={"Cookie": YOUTUBE_COOKIES},
            )
            m = re.search(r"var\s+ytInitialData\s*=\s*(\{.+?\})\s*;\s*</script>", html, re.DOTALL)
            if not m:
                continue
            data = json.loads(m.group(1))
        except Exception as exc:
            print(f"[Maya] Web search skipped for '{kw}': {exc}")
            continue

        added_for_kw = 0

        def walk(obj: Any) -> None:
            nonlocal added_for_kw
            if added_for_kw >= max_per_keyword:
                return
            if isinstance(obj, list):
                for item in obj:
                    walk(item)
                return
            if not isinstance(obj, dict):
                return
            if "videoRenderer" in obj and isinstance(obj["videoRenderer"], dict):
                vr = obj["videoRenderer"]
                vid = vr.get("videoId", "")
                if not vid or len(vid) != 11 or vid in seen:
                    return
                badges = json.dumps(vr.get("badges", [])).lower()
                if '"live"' in badges or "upcoming" in badges:
                    return
                title = _extract_yt_text(vr.get("title"))
                channel = _extract_yt_text(vr.get("ownerText")) or _extract_yt_text(vr.get("longBylineText"))
                views_txt = _extract_yt_text(vr.get("viewCountText")) or _extract_yt_text(vr.get("shortViewCountText"))
                pub_txt = _extract_yt_text(vr.get("publishedTimeText"))
                dur_txt = _extract_yt_text(vr.get("lengthText"))
                age_h = parse_relative_age_hours(pub_txt)
                if not title or age_h is None or age_h > 168.0:
                    return
                seen[vid] = AutomationCandidate(
                    video_id=vid,
                    title=title,
                    channel=channel or "YouTube Creator",
                    view_count=parse_compact_int(views_txt),
                    age_hours=age_h,
                    duration_seconds=parse_duration_seconds(dur_txt),
                    duration_text=dur_txt,
                    published_text=pub_txt,
                    thumbnail_url=f"https://i.ytimg.com/vi/{vid}/hqdefault.jpg",
                    matched_keyword=kw,
                )
                added_for_kw += 1
                return
            for val in obj.values():
                walk(val)

        walk(data)
    return list(seen.values())


# ---------------------------------------------------------------------------
# Strict Viral Faceless / Shorts Niche Pre-Filter
# ---------------------------------------------------------------------------
def is_mostly_latin(text: str) -> bool:
    letters = [ch for ch in text if ch.isalpha()]
    if not letters:
        return True
    latin = sum(1 for ch in letters if ord(ch) < 0x0250)
    return (latin / len(letters)) >= 0.78


def passes_hard_prefilter(candidate: AutomationCandidate) -> tuple[bool, str]:
    if candidate.age_hours > 168.0:
        return False, "older than 7 days"
    if candidate.view_count < 300:
        return False, "too few views"
    # Reference videos are 11–15 min; reject <2 min teasers and >45 min coding courses
    if candidate.duration_seconds and candidate.duration_seconds < 120:
        return False, "too short (<2 min) for an end-to-end niche tutorial"
    if candidate.duration_seconds and candidate.duration_seconds > 2700:
        return False, "too long (>45 min) — likely a full course/livestream"
    if not is_mostly_latin(candidate.title):
        return False, "non-English title"

    title_low = candidate.title.lower()
    title_and_desc = f"{title_low}\n{candidate.description[:500].lower()}"

    for pat in BLOCKED_TITLE_PATTERNS:
        if re.search(pat, title_low, re.IGNORECASE):
            return False, f"blocked title topic ({pat[:28]})"

    # Also catch software/agency/dev courses if heavily present in description
    if re.search(r"\b(ai\s+agency|mcp\s+server|rag\s+pipeline|coding\s+bootcamp|self[\s-]host\s+n8n)\b", title_and_desc):
        return False, "software/agency/dev guide, not viral content niche"

    has_niche_signal = any(sig in title_and_desc for sig in CONTENT_NICHE_SIGNALS)
    has_method_signal = any(sig in title_and_desc for sig in METHOD_SIGNALS)
    if not has_niche_signal:
        return False, "missing viral Shorts/faceless/video niche signal"
    if not has_method_signal:
        return False, "missing repeatable tutorial/method signal"

    return True, "ok"


# ---------------------------------------------------------------------------
# Gemini Free-Tier AI Relevance Check (0-10, ONLY 8+ qualify; fail-closed)
# ---------------------------------------------------------------------------
def _extract_json_array(raw_text: str) -> list[dict[str, Any]]:
    cleaned = raw_text.strip()
    if cleaned.startswith("```"):
        cleaned = re.sub(r"^```(?:json)?\s*", "", cleaned)
        cleaned = re.sub(r"\s*```$", "", cleaned)
    start = cleaned.find("[")
    end = cleaned.rfind("]")
    if start != -1 and end != -1 and end > start:
        cleaned = cleaned[start : end + 1]
    parsed = json.loads(cleaned)
    if isinstance(parsed, dict) and "results" in parsed and isinstance(parsed["results"], list):
        return parsed["results"]
    if isinstance(parsed, list):
        return parsed
    raise ValueError("Gemini response was not a JSON array")


def score_with_gemini(
    candidates: list[AutomationCandidate],
    gemini_api_key: str,
    recent_openers: list[str],
) -> list[AutomationCandidate]:
    """
    Scores all top candidates in ONE batched Gemini Free Tier request anchored to
    the user's 3 reference videos as positive examples and MCP/software setup guides
    as explicit rejects. Raises RuntimeError on failure so live mode fails closed.
    """
    if not gemini_api_key or gemini_api_key.startswith("YOUR_"):
        raise RuntimeError("GEMINI_API_KEY is not configured")

    items_for_prompt = [
        {
            "video_id": c.video_id,
            "title": c.title,
            "channel": c.channel,
            "duration": c.duration_text,
            "views": c.view_count,
            "age_hours": round(c.age_hours, 1),
            "description": (c.description or "(No description provided)")[:1400],
        }
        for c in candidates
    ]

    avoid_openers = recent_openers[-10:]
    prompt = f"""You are Maya's strict editorial scorer for a YouTube creator Discord channel.

Evaluate each candidate video on ONE exact standard:
"Is this a close match to a repeatable VIRAL FACELESS / SHORT-FORM VIDEO NICHE creation tutorial that a creator can copy to produce viral YouTube Shorts, Reels, TikToks, or animated videos?"

POSITIVE REFERENCE EXAMPLES (score 9-10 — this is the EXACT style we want):
1. "Create This New Ai Niche & Go Viral In 48hrs | 100% FREE Tools" (Mark Ai Guy, 15:22) — Teaches a specific viral faceless niche (AI car-modification transformations) end-to-end using ChatGPT + Google Flow / OmniFlash + CapCut for Shorts/Reels/TikTok.
2. "How To Create Viral Roblox Animation Shorts With Claude! - Make 'In This Town' Shorts With Claude!" (Cocajola, 12:17) — Teaches how to create a specific viral Roblox animation Shorts format using Claude Code + Town Story Engine + Blender + AI voiceovers + FFmpeg.
3. "How I Make VIRAL Roblox Videos ($20k/Month)" (James Rasp, 11:03) — Breaks down a specific lucrative viral Roblox Shorts niche using niche research, modded Roblox tools, ElevenLabs voiceovers, and high-retention editing.

EXPLICIT REJECT EXAMPLES (score 0-4 — NEVER pass these):
- Claude MCP connection/setup guides, connecting Claude to Gmail/Slack/Notion, "Never Hitting Your Claude Limit"
- Software/developer/business automation setup tutorials (e.g. "Learn n8n's FREE AI Agent / Nod", "Build AI Agents From Scratch", "Agentic AI Full Course", CRM/email/agency automation, coding tutorials, self-hosting Docker/VPS)
- Generic AI tool news/reviews with no specific viral video format to copy
- Music videos, breaking news, regular gameplay walkthroughs, vlogs, reactions, AI compilations with no method, crypto/forex, giveaways, or non-English tutorials

SCORING RUBRIC (be VERY strict — ONLY 8+ will be posted):
- 9-10: Dead-on match to the 3 reference videos — single viral faceless/Shorts/Reels/animation video niche taught end-to-end (~6–25 min) with clear repeatable tools and workflow.
- 8: Close match — actionable tutorial showing how to create viral AI Shorts/Reels/faceless videos with specific tools a viewer can copy right away.
- 5-7: Somewhat related (e.g., general editing tips, broad tool roundup, vague "10 niches" list without showing how to make the videos) — MUST score <= 7 so it is NOT posted.
- 0-4: Wrong category (software/MCP/dev/agency setup, courses, news, gameplay, vlogs, reactions, crypto, giveaways, non-English).

FOR EACH VIDEO, return a JSON object with:
- "video_id": exact string ID
- "score": integer 0-10
- "reason": 1 crisp sentence explaining why it matches or fails the 3 reference videos
- "copy_guide": 1 to 2 crisp sentences explaining "How you can copy it" grounded STRICTLY and ONLY in tools/steps explicitly stated in the video's title and description. Never invent tools or steps not in the details.
- "opener": a fresh, confident, sassy, playful grown-woman opener in Maya's hot-girl energy tailored to THIS video (flirty attitude is great, NEVER sexual, NEVER insulting, 1 short punchy sentence with 1 emoji). Must NOT repeat or closely copy any of these recent openers: {json.dumps(avoid_openers)}

Return ONLY a valid JSON array with one object per input video.

VIDEOS TO EVALUATE:
{json.dumps(items_for_prompt, ensure_ascii=False)}
"""

    last_error: Exception | None = None
    for model in GEMINI_FREE_MODELS:
        url = (
            f"https://generativelanguage.googleapis.com/v1beta/models/"
            f"{model}:generateContent?key={urllib.parse.quote(gemini_api_key, safe='')}"
        )
        payload = {
            "contents": [{"role": "user", "parts": [{"text": prompt}]}],
            "generationConfig": {
                "temperature": 0.35,
                "responseMimeType": "application/json",
            },
        }
        try:
            _, resp = http_post_json(url, payload, timeout=45)
            if not isinstance(resp, dict):
                raise RuntimeError(f"Non-JSON response from {model}")
            parts = (
                resp.get("candidates", [{}])[0]
                .get("content", {})
                .get("parts", [])
            )
            text = "".join(str(p.get("text", "")) for p in parts if isinstance(p, dict)).strip()
            results = _extract_json_array(text)
            by_id = {str(r.get("video_id", "")): r for r in results if isinstance(r, dict)}
            scored: list[AutomationCandidate] = []
            for c in candidates:
                r = by_id.get(c.video_id)
                if not r:
                    continue
                c.ai_score = max(0, min(10, int(r.get("score", 0))))
                c.ai_reason = str(r.get("reason", "")).strip()
                c.copy_guide = str(r.get("copy_guide", "")).strip()
                c.ai_opener = str(r.get("opener", "")).strip()
                scored.append(c)
            print(f"[Maya] Gemini ({model}) scored {len(scored)} candidates.")
            return scored
        except Exception as exc:
            last_error = exc
            print(f"[Maya] Gemini model {model} failed: {exc}")
            continue

    raise RuntimeError(f"All Gemini free-tier models failed: {last_error}")


# ---------------------------------------------------------------------------
# Dry-run-only local preview helper (NEVER used when posting live to Discord)
# ---------------------------------------------------------------------------
def _build_grounded_copy_guide_from_details(c: AutomationCandidate) -> str:
    """Strictly extracts creator tools/steps explicitly mentioned in the video's title & description."""
    text = f"{c.title}\n{c.description}"
    known_tools = [
        "Claude Code", "Claude", "Google Flow", "OmniFlash", "Gemini",
        "ChatGPT", "Higgsfield", "Kling", "Veo 3", "Veo", "Sora", "Runway",
        "HeyGen", "ElevenLabs", "Blender", "FFmpeg", "CapCut", "Midjourney",
        "Leonardo AI", "Remotion", "n8n", "Make.com", "Roblox", "vids.so", "RoMods",
    ]
    found_tools: list[str] = []
    for tool in known_tools:
        if re.search(rf"\b{re.escape(tool)}\b", text, re.IGNORECASE):
            if not any(tool.lower() in existing.lower() for existing in found_tools):
                found_tools.append(tool)

    clean_lines: list[str] = []
    for raw_line in c.description.splitlines():
        line = re.sub(r"https?://\S+", "", raw_line).strip(" -•|:*#→👉👇🎬🔗✅🚀🔥💡")
        if len(line) < 38 or line.endswith("→") or line.endswith(":"):
            continue
        low = line.lower()
        if any(skip in low for skip in (
            "use code", "discount", "subscribe", "follow me", "sponsor",
            "affiliate", "join my", "sign up", "free trial", "hostinger",
            "timestamps", "chapters", "00:00", "0:00", "inquiries", "inquiry",
            "contact", "partnerships", "all prompts", "tool i use", "tools i use",
            "get my", "grab the", "download the", "my skool", "my community",
            "discord.gg", "mentorship", "disclaimer", "keywords:", "@", "(at)",
            "check out", "hit like", "perks",
        )):
            continue
        if len(line.split()) < 7:
            continue
        # Skip raw chapter lines like "1:10 How Much..."
        if re.match(r"^\d+:\d{2}\b", line):
            continue
        clean_lines.append(line)
        if len(clean_lines) >= 2:
            break

    tools_str = ", ".join(found_tools[:4])
    if clean_lines and tools_str:
        snippet = clean_lines[0].rstrip(".")
        if len(snippet) > 165:
            snippet = snippet[:162].rsplit(" ", 1)[0] + "…"
        return f"Uses {tools_str} — {snippet}."
    if clean_lines:
        snippet = clean_lines[0].rstrip(".")
        if len(snippet) > 180:
            snippet = snippet[:177].rsplit(" ", 1)[0] + "…"
        return f"{snippet}."
    if tools_str:
        return f"Walks through creating this viral format step-by-step using {tools_str}."
    return "Walks through creating and repeating this viral short-form video format step-by-step."


def _preview_heuristic_score(candidates: list[AutomationCandidate]) -> list[AutomationCandidate]:
    """DRY-RUN PREVIEW ONLY when GEMINI_API_KEY is not set locally."""
    exact_format_words = [
        "shorts", "reels", "tiktok", "faceless", "ai niche", "viral niche",
        "roblox animation", "roblox shorts", "animation shorts", "stickman",
        "storytelling", "transformation", "monetize", "go viral",
    ]
    creator_tool_words = [
        "claude", "google flow", "kling", "veo", "sora", "runway", "higgsfield",
        "capcut", "elevenlabs", "blender", "ffmpeg", "chatgpt", "midjourney",
        "leonardo", "heygen", "free tools",
    ]
    tutorial_words = [
        "how to", "how i make", "how i made", "create this", "tutorial",
        "step by step", "step-by-step", "workflow", "full guide", "from scratch",
    ]
    for c in candidates:
        title_l = c.title.lower()
        blob = f"{title_l}\n{c.description[:900].lower()}"
        fmt_hits = sum(1 for w in exact_format_words if w in blob)
        tool_hits = sum(1 for w in creator_tool_words if w in blob)
        tut_hits = sum(1 for w in tutorial_words if w in title_l)
        in_sweet_spot = 360 <= c.duration_seconds <= 1500  # 6–25 min
        has_title_viral_format = any(w in title_l for w in ("viral", "shorts", "faceless", "niche", "reels", "tiktok", "animation"))
        score = (
            4
            + (2 if has_title_viral_format else 0)
            + min(fmt_hits, 2)
            + (1 if tool_hits >= 1 else 0)
            + (1 if tut_hits >= 1 else 0)
            + (1 if in_sweet_spot else 0)
        )
        # Penalize broad "top 10 niches" listicles without a single build tutorial
        if re.search(r"\b(top\s+\d+|\d+\s+best|\d+\s+faceless\s+niches|\d+\s+ai\s+niches)\b", title_l):
            score -= 3
        c.ai_score = max(0, min(10, score))
        c.ai_reason = f"Dry-run preview (format={fmt_hits}, tools={tool_hits}, sweet_spot={in_sweet_spot})"
        c.copy_guide = _build_grounded_copy_guide_from_details(c)
    return candidates


# ---------------------------------------------------------------------------
# Opener Selection (never repeats back-to-back)
# ---------------------------------------------------------------------------
def pick_maya_opener(
    candidate: AutomationCandidate,
    curated_openers: list[str],
    recent_openers: list[str],
    prefer_ai: bool,
) -> str:
    recent_norm = {o.strip().lower() for o in recent_openers[-15:]}
    last_norm = recent_openers[-1].strip().lower() if recent_openers else ""

    if prefer_ai and candidate.ai_opener:
        norm = candidate.ai_opener.strip().lower()
        if norm and norm != last_norm and norm not in recent_norm:
            return candidate.ai_opener.strip()

    fresh_pool = [o for o in curated_openers if o.strip().lower() not in recent_norm]
    if not fresh_pool:
        fresh_pool = [o for o in curated_openers if o.strip().lower() != last_norm] or curated_openers
    return random.choice(fresh_pool)


# ---------------------------------------------------------------------------
# History Persistence (posted IDs + recent openers + rotating keyword cursor)
# ---------------------------------------------------------------------------
def load_state(path: Path) -> dict[str, Any]:
    default = {"posted_ids": [], "recent_openers": [], "keyword_cursor": 0}
    if not path.exists():
        return default
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
        if not isinstance(data, dict):
            return default
        return {
            "posted_ids": [str(v) for v in data.get("posted_ids", []) if isinstance(v, str)],
            "recent_openers": [str(o) for o in data.get("recent_openers", []) if isinstance(o, str)],
            "keyword_cursor": int(data.get("keyword_cursor", 0)),
        }
    except Exception:
        return default


def save_state(path: Path, posted_ids: list[str], recent_openers: list[str], keyword_cursor: int) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "updated_at": datetime.now(timezone.utc).isoformat(),
        "keyword_cursor": keyword_cursor,
        "posted_ids": posted_ids[-300:],
        "recent_openers": recent_openers[-20:],
    }
    path.write_text(json.dumps(payload, indent=2, ensure_ascii=False), encoding="utf-8")


# ---------------------------------------------------------------------------
# Discord Post Formatting & Delivery
# ---------------------------------------------------------------------------
def format_plain_post(video: AutomationCandidate, opener: str) -> str:
    views_line = f"{format_compact_views(video.view_count)} ({format_vph(video.views_per_hour)})"
    return (
        f"{opener}\n\n"
        f"**{video.title}**\n"
        f"{video.watch_url}\n"
        f"**Views:** {views_line}\n"
        f"**How you can copy it:** {video.copy_guide}"
    )


def build_discord_payload(video: AutomationCandidate, opener: str) -> dict[str, Any]:
    views_line = f"{format_compact_views(video.view_count)} • {format_vph(video.views_per_hour)}"
    fields = [
        {"name": "Views", "value": views_line, "inline": True},
    ]
    if video.duration_text:
        fields.append({"name": "Length", "value": video.duration_text, "inline": True})
    fields.append(
        {
            "name": "How you can copy it:",
            "value": video.copy_guide[:1000],
            "inline": False,
        }
    )

    embed = {
        "title": video.title[:250],
        "url": video.watch_url,
        "description": video.watch_url,
        "color": MAYA_ACCENT_COLOR,
        "author": {"name": f"📺 {video.channel[:200]}"},
        "fields": fields,
        "image": {"url": video.best_thumbnail},
        "footer": {"text": f"Maya • Viral Content Pick ({video.ai_score}/10)"},
        "timestamp": datetime.now(timezone.utc).isoformat(),
    }
    return {
        "username": "Maya",
        "content": opener,
        "embeds": [embed],
    }


def post_to_discord(webhook_url: str, payload: dict[str, Any]) -> None:
    data = json.dumps(payload).encode("utf-8")
    for attempt in range(3):
        req = urllib.request.Request(
            webhook_url,
            data=data,
            headers={
                "Content-Type": "application/json",
                "User-Agent": "Maya-Viral-Content-Bot/3.0",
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


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Maya — Viral Faceless & Shorts Content Niche Bot")
    parser.add_argument("--dry-run", action="store_true", help="Print sample posts without posting to Discord.")
    parser.add_argument("--preview-without-gemini", action="store_true", help="Dry-run only: allow local preview if GEMINI_API_KEY is unset.")
    parser.add_argument("--count", type=int, default=None, help="Max posts to publish (default from MAYA_POST_COUNT or 2).")
    parser.add_argument("--keywords-per-run", type=int, default=None, help="How many rotating keywords to search per run.")
    parser.add_argument("--region", type=str, default=None, help="YouTube region code (default US).")
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    dry_run = args.dry_run or os.environ.get("MAYA_DRY_RUN", "0") == "1"
    webhook_url = os.environ.get("MAYA_DISCORD_WEBHOOK", "").strip()
    youtube_api_key = os.environ.get("YOUTUBE_API_KEY", "").strip()
    gemini_api_key = os.environ.get("GEMINI_API_KEY", "").strip()
    region = (args.region or os.environ.get("MAYA_REGION") or "US").strip().upper()
    post_count = max(1, min(args.count or int(os.environ.get("MAYA_POST_COUNT") or "2"), 5))
    keywords_per_run = max(1, min(args.keywords_per_run or int(os.environ.get("MAYA_KEYWORDS_PER_RUN") or "4"), 12))
    min_score = int(os.environ.get("MAYA_MIN_SCORE") or "8")
    history_path = Path(os.environ.get("MAYA_HISTORY_FILE") or ".maya_cache/history.json")
    keywords_file = Path(os.environ.get("MAYA_KEYWORDS_FILE") or str(DEFAULT_KEYWORDS_FILE))
    openers_file = Path(os.environ.get("MAYA_OPENERS_FILE") or str(DEFAULT_OPENERS_FILE))

    if not dry_run and not webhook_url:
        print("[Maya] ERROR: MAYA_DISCORD_WEBHOOK is missing. Posting nothing.", file=sys.stderr)
        return 1

    # Fail closed in live mode if Gemini API key is missing
    if not dry_run and (not gemini_api_key or gemini_api_key.startswith("YOUR_")):
        print("[Maya] GEMINI_API_KEY is missing — AI relevance check cannot run. Posting nothing (fail-closed).")
        return 0

    keywords = load_keywords(keywords_file)
    curated_openers = load_openers(openers_file)
    state = load_state(history_path)
    posted_ids: list[str] = state["posted_ids"]
    recent_openers: list[str] = state["recent_openers"]
    keyword_cursor: int = state["keyword_cursor"]

    active_keywords, next_cursor = select_rotating_keywords(keywords, keyword_cursor, keywords_per_run)
    print(f"[Maya] Rotating keywords ({len(active_keywords)}/{len(keywords)}): {active_keywords}")

    # 1. Search YouTube (last 7 days ONLY — mostPopular chart completely removed)
    raw_candidates: list[AutomationCandidate] = []
    used_api_v3 = False
    if youtube_api_key and not youtube_api_key.startswith("YOUR_"):
        try:
            raw_candidates = search_youtube_api_v3(active_keywords, youtube_api_key, region)
            used_api_v3 = bool(raw_candidates)
            print(f"[Maya] YouTube Data API v3 search returned {len(raw_candidates)} videos from the last 7 days.")
        except Exception as exc:
            print(f"[Maya] YouTube Data API v3 search failed ({exc}); falling back to YouTube Web 7-day search.")

    if not raw_candidates:
        raw_candidates = search_youtube_web_7d(active_keywords, region)
        print(f"[Maya] YouTube Web 7-day search returned {len(raw_candidates)} candidates.")

    if not raw_candidates:
        print("[Maya] No recent candidates found. Posting nothing.")
        if not dry_run:
            save_state(history_path, posted_ids, recent_openers, next_cursor)
        return 0

    # 2. Deduplicate + hard pre-filter (rejects MCP/software setup, courses, gameplay, crypto, etc.)
    posted_set = set(posted_ids)
    filtered: list[AutomationCandidate] = []
    for c in raw_candidates:
        if c.video_id in posted_set:
            continue
        ok, _ = passes_hard_prefilter(c)
        if ok:
            filtered.append(c)

    print(f"[Maya] {len(filtered)} candidates survived 7-day + viral-niche pre-filter.")
    if not filtered:
        print("[Maya] Nothing qualified after pre-filter. Posting nothing.")
        if not dry_run:
            save_state(history_path, posted_ids, recent_openers, next_cursor)
        return 0

    # 3. Enrich top pool with watch-page descriptions/likes/comments if not using API v3
    filtered.sort(key=lambda c: c.views_per_hour, reverse=True)
    enrich_pool = filtered[: max(16, post_count * 3)]
    if not used_api_v3:
        enrich_pool = [_enrich_watch_metadata(c) for c in enrich_pool]

    clean_pool = [c for c in enrich_pool if passes_hard_prefilter(c)[0]]
    clean_pool.sort(key=lambda c: c.rank_score, reverse=True)
    top_for_ai = clean_pool[:12]

    if not top_for_ai:
        print("[Maya] No candidates remained after full-description filtering. Posting nothing.")
        if not dry_run:
            save_state(history_path, posted_ids, recent_openers, next_cursor)
        return 0

    # 4. Gemini Free-Tier AI Relevance Check (0-10, post ONLY 8+; fail-closed on error)
    if gemini_api_key and not gemini_api_key.startswith("YOUR_"):
        try:
            scored = score_with_gemini(top_for_ai, gemini_api_key, recent_openers)
        except Exception as exc:
            print(f"[Maya] AI relevance check failed ({exc}). Fail-closed: posting nothing.")
            if not dry_run:
                save_state(history_path, posted_ids, recent_openers, next_cursor)
            return 0
    elif dry_run and args.preview_without_gemini:
        print("[Maya] DRY-RUN PREVIEW MODE: GEMINI_API_KEY not set locally; using local preview heuristic (live mode fails closed without GEMINI_API_KEY).")
        scored = _preview_heuristic_score(top_for_ai)
    else:
        print("[Maya] GEMINI_API_KEY not set — fail-closed: posting nothing.")
        return 0

    qualified = [c for c in scored if c.ai_score >= min_score and c.copy_guide]
    qualified.sort(key=lambda c: (c.ai_score >= 9, c.rank_score), reverse=True)

    if not qualified:
        print(f"[Maya] Zero videos scored >= {min_score}/10. Posting nothing.")
        if not dry_run:
            save_state(history_path, posted_ids, recent_openers, next_cursor)
        return 0

    # Enforce channel diversity (max 1 video per creator per drop)
    selected: list[AutomationCandidate] = []
    seen_channels: set[str] = set()
    for c in qualified:
        ch_key = c.channel.strip().lower()
        if ch_key in seen_channels and len(qualified) > post_count:
            continue
        seen_channels.add(ch_key)
        selected.append(c)
        if len(selected) >= post_count:
            break

    # 5. Build Maya posts with non-repeating openers and post (or print in dry-run)
    new_posted: list[str] = []
    new_openers: list[str] = []
    for idx, video in enumerate(selected):
        prefer_ai_opener = (idx % 2 == 0) and bool(video.ai_opener)
        opener = pick_maya_opener(
            video,
            curated_openers=curated_openers,
            recent_openers=recent_openers + new_openers,
            prefer_ai=prefer_ai_opener,
        )
        new_openers.append(opener)
        new_posted.append(video.video_id)

        if dry_run:
            print(f"\n==================== SAMPLE POST #{idx + 1} ====================")
            print(f"[Meta] Score: {video.ai_score}/10 | Channel: {video.channel} | Length: {video.duration_text} | Age: {video.age_hours:.1f}h | Likes: {video.like_count} | Rank: {video.rank_score:.1f}")
            print(format_plain_post(video, opener))
        else:
            payload = build_discord_payload(video, opener)
            post_to_discord(webhook_url, payload)
            if idx < len(selected) - 1:
                time.sleep(1.2)

    if not dry_run:
        save_state(
            history_path,
            posted_ids + new_posted,
            recent_openers + new_openers,
            next_cursor,
        )
        print(f"[Maya] Done! Published {len(new_posted)} qualifying viral-content post(s). Cursor -> {next_cursor}.")
    else:
        print(f"\n[Maya] Dry run complete — generated {len(selected)} sample post(s). Nothing was sent to Discord.")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
