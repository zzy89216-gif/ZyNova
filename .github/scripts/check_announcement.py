#!/usr/bin/env python3
"""公告源校验：根目录 announcement.json 与 website/public 副本一致，
字段/长度/链接规则与客户端 AnnouncementManager 同口径。
维护者改公告只改根目录文件，再把同一份复制到 website/public/
（官网构建也会从根目录复制覆盖），本脚本在 push 时兜底检查。"""
import json
import pathlib
import re
from datetime import datetime
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
ID_RE = re.compile(r"[A-Za-z0-9._-]{1,64}\Z")


def fail(msg):
    print(f"announcement check failed: {msg}", file=sys.stderr)
    sys.exit(1)


def main():
    root_file = ROOT / "announcement.json"
    public_file = ROOT / "website" / "public" / "announcement.json"
    if not root_file.is_file():
        fail("announcement.json missing at repo root")
    raw = root_file.read_bytes()
    if len(raw) > 64 * 1024:
        fail("announcement.json over 64KiB")
    if public_file.is_file() and public_file.read_bytes() != raw:
        fail("website/public/announcement.json differs from root copy; "
             "copy the root file over it")
    try:
        data = json.loads(raw.decode("utf-8"))
    except Exception as e:
        fail(f"invalid JSON: {e}")
    if not isinstance(data, dict):
        fail("top level must be an object")
    allowed = {"id", "enabled", "mode", "title", "body", "buttonText",
               "buttonUrl", "startsAt", "endsAt",
               "minVersionCode", "maxVersionCode", "font"}
    unknown = set(data) - allowed
    if unknown:
        fail(f"unknown fields: {sorted(unknown)}")
    if not ID_RE.match(str(data.get("id", ""))):
        fail("id must match [A-Za-z0-9._-]{1,64}")
    if not isinstance(data.get("enabled"), bool):
        fail("enabled must be true/false")
    if data.get("mode", "once") not in ("always", "once"):
        fail("mode must be always or once")
    for field, limit in [("title", 80), ("body", 16000), ("buttonText", 24)]:
        value = data.get(field, "")
        if not isinstance(value, str) or len(value) > limit:
            fail(f"{field} must be a string of at most {limit} chars")
    url = data.get("buttonUrl", "")
    if url and (not isinstance(url, str)
                or not url.startswith("https://") or len(url) > 2048):
        fail("buttonUrl must be https or empty")
    for field in ("minVersionCode", "maxVersionCode"):
        value = data.get(field, 0)
        if not isinstance(value, int) or isinstance(value, bool) or value < 0:
            fail(f"{field} must be a non-negative integer (0 = unset)")
    for field in ("startsAt", "endsAt"):
        value = data.get(field, "")
        if value in ("", None):
            continue
        if isinstance(value, int) and not isinstance(value, bool):
            continue
        if not isinstance(value, str):
            fail(f"{field} must be ISO-8601 string, epoch millis, or empty")
        try:
            datetime.fromisoformat(value.replace("Z", "+00:00"))
        except ValueError:
            fail(f"{field} is not ISO-8601: {value!r} "
                 "(example 2026-12-25T00:00:00+08:00)")
    body = data.get("body", "")
    lowered = body.lower()
    for danger in ("<script", "<iframe", "<object", "<embed", "<form",
                   "<input", "javascript:", "data:text/html"):
        if danger in lowered:
            fail(f"body contains forbidden markup: {danger} "
                 "(client strips it, but do not ship it)")
    if re.search(r"\son[a-z]+\s*=", lowered):
        fail("body contains on* event attribute (stripped by client; remove it)")
    font = data.get("font")
    if font is not None:
        if not isinstance(font, dict) or set(font) - {"family", "url", "sha256"}:
            fail("font must be null or {family, url, sha256}")
        family = font.get("family", "")
        url = font.get("url", "")
        sha = str(font.get("sha256", "")).lower()
        if not isinstance(family, str) or not family or len(family) > 64:
            fail("font.family must be a non-empty string up to 64 chars")
        if not isinstance(url, str) or not url.startswith("https://") \
                or len(url) > 2048:
            fail("font.url must be https")
        ext = url.split("?")[0].rsplit(".", 1)[-1].lower()
        if ext not in ("ttf", "otf", "woff2"):
            fail("font.url must end with .ttf/.otf/.woff2")
        if not re.fullmatch(r"[0-9a-f]{64}", sha):
            fail("font.sha256 must be 64 hex chars")
    lo, hi = data.get("minVersionCode", 0), data.get("maxVersionCode", 0)
    if lo and hi and lo > hi:
        fail("minVersionCode must not exceed maxVersionCode")
    print("announcement check ok:",
          data["id"], "enabled" if data["enabled"] else "disabled",
          data.get("mode", "once"))


if __name__ == "__main__":
    main()
