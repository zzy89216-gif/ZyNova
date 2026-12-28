# Announcements (since 28.7.10 beta, experimental)

> **Version note:** announcements are available since the 28.7.10 beta (prerelease), experimental;
> **the current stable release includes them (stable 28.7.5 did not)**. The source is one file,
> `announcement.json` at the repository root, edited by the
> maintainer; the current announcement is `enabled=true` (6000+80% survey edition, id `celebrate-6000-survey-20261227-1`, once). The Chinese edition is authoritative.

## Closing it

**Tap the blank area outside the dialog to dismiss**, or press Back.
Since the 28.9.1 beta there are no Ignore / Got it buttons; the dialog
says "tap blank space to close" at the bottom and long bodies scroll
inside the card (link/sponsor buttons remain). `mode=always` shows on
every launcher open; blank/Back dismisses only this time and does not
mark it read. `mode=once` shows once: blank tap, Back, or the link
button all record the announcement `id` as read locally and it never
shows again — a new announcement needs a new `id`. Fetching is
async after startup and never blocks or breaks the home screen;
failures fall back to the last cache or show nothing. Nothing shows
before first-run onboarding/migration finishes.

## Publishing (maintainer)

Edit root `announcement.json`, copy the same file to
`website/public/announcement.json` (the website build also copies
from root; CI checks both copies match), run
`python3 .github/scripts/check_announcement.py`, push to main.
Clients pick it up on next open via the same mirror chain as the
workshop: pages.dev → GitHub Pages → jsDelivr single file → raw →
GitHub API fallback, short timeouts, cache on failure (still
filtered by enabled/window/read state).

Fields: `id` (`[A-Za-z0-9._-]{1,64}`, must be new for each new
announcement, especially `once`), `enabled` (false disables),
`mode` (`once` default / `always`), `title` (1–80 chars),
`body` (1–16000 chars, plain text or HTML subset), `buttonText`
(≤24) + `buttonUrl` (https only), `startsAt`/`endsAt` (empty =
unbounded; ISO-8601 with timezone or epoch millis),
`minVersionCode`/`maxVersionCode` (0 = unbounded),
`font` (`{family,url,sha256}` or null). Unknown fields fail CI;
file cap 64KiB. To disable, set `enabled=false` and push (mirror
caches may lag); prefer `endsAt` for time-boxed notices, and always
set it for `always` mode. Editing an already-read `once`
announcement does nothing without a new `id`. Not showing? Check
enabled, reused id, time/version windows, both copies in sync,
website build finished, cache freshness.

## HTML subset and sanitization

Native parsing, no WebView, no JavaScript surface. Tags: `p/div`,
`br`, `b/strong`, `i/em`, `u`, `s`, `span`, `font`
(`color`/`face`/`size` 1–7), `h1/h2/h3`, `ul/ol/li`, `a` (https
only, otherwise plain text), `img` (https only, full width, max
240dp tall, alt placeholder), `blockquote`, `code`, `pre`, `hr`.
Style whitelist only: `color`, `background-color` (hex/rgb/common
names), `font-size` (clamped 10–40sp), `font-family`,
`font-weight`, `font-style`, `text-align`, `line-height`
(clamped). Sanitization strips dangerous tags with their content
(`script/iframe/object/embed/form/input/style/svg/...`), `on*`
attributes, non-whitelisted attributes, `javascript:`/`data:`/http
links and images, and all positioning/animation CSS — content
cannot cover the dialog or fake system UI. CI also rejects
dangerous markup in `body`.

## Fonts

`font-family` accepts system names (`sans-serif`, `serif`,
`monospace`, `cursive`) or the announcement's custom family:

```json
"font": {
  "family": "MyAnnouncementFont",
  "url": "https://example.com/fonts/my-font.ttf",
  "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
}
```

```html
<p style="font-family:MyAnnouncementFont;font-size:22px;color:#8E24AA">
  Custom-font headline
</p>
```

HTTPS `ttf/otf/woff2` only, 8MB download cap, SHA-256 must match,
cached locally by hash; any failure (including woff2 on devices that
cannot load it) falls back to the system font and the announcement
still shows. A malformed `font` field is ignored, never fatal.
Font licensing is the maintainer's responsibility.

## Full example (once, color + font + list + link + image)

```json
{
  "id": "2026-12-25-home-custom",
  "enabled": true,
  "mode": "once",
  "title": "New: customize your home screen",
  "body": "<h1 style=\"color:#E53935;text-align:center\">Home customization is here</h1><p style=\"font-family:MyAnnouncementFont;font-size:20px;text-align:center\">Sidebar, launch button and top bar, your way</p><ul><li>Bottom nav, right sidebar, or minimal</li><li>JSON layouts or Python-generated layouts</li><li>Download and Settings stay official</li></ul><img src=\"https://example.com/shots/home-custom.png\" alt=\"Preview\"><blockquote>Tap blank space to close; once mode never shows again.</blockquote><p>See the <a href=\"https://github.com/zzy89216-gif/ZyNova\">project page</a>.</p>",
  "buttonText": "Read the guide",
  "buttonUrl": "https://github.com/zzy89216-gif/ZyNova",
  "startsAt": "2026-12-25T00:00:00+08:00",
  "endsAt": "2027-01-15T00:00:00+08:00",
  "minVersionCode": 287900,
  "maxVersionCode": 0,
  "font": {
    "family": "MyAnnouncementFont",
    "url": "https://example.com/fonts/my-font.ttf",
    "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
  }
}
```

Image/font URLs and the hash above are placeholders — replace with
real HTTPS URLs and the real hash, then run the check script.
Maintenance notices use `mode=always` with a firm `endsAt`;
plain-text bodies work as-is with `\n` paragraph breaks.

Related: [Plugins (experimental)](plugin.md) ·
[APK plugin development guide](plugin-development.md)
