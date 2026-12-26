# Embedded Python home screen in APK plugins (experimental)

> **Version note: available since the 28.7.10 beta (experimental).**
> Home-screen customization and Python support ship in the 28.7.10
> beta (prerelease); **the current stable release includes them (stable 28.7.5 did not)**.
>
> **Plugins are APKs only.** Users install an APK plugin and enable it
> with a warning + lock-screen verification; the workshop lists APKs
> only, never Python scripts. Python is a way an APK plugin generates
> its home screen: `home.py` lives in the plugin's `assets/`, runs
> isolated in the plugin's own process, and the Kotlin entry point
> turns `build(ctx)` into shell+layout for the host to validate and
> render. Pasting/importing `home.py` locally is a **developer
> preview only** (via the official Python support plugin APK as the
> runtime) — to share, package the script inside your APK and submit
> it to the workshop (see
> [APK plugin development guide](plugin-development.md)). Fixed
> layouts are better in [JSON](custom-home.md); Python is for
> sorting/filtering/grouping data, conditional shells/backgrounds,
> counters, computed canvas drawing, and logic like random launch.
>
> **Scope: home screen only.** Download, Settings and other secondary
> pages cannot be changed. Scripts never see account tokens or AI
> keys, and have no file or network access by default.
>
> The Chinese edition is authoritative; this is the core English edition.

## Three-minute version

```python
from zynova import home, ui

home.sidebar(position="bottom",
             items=["home", "instances", "download", "plugins", "settings"])
home.launch_button(position="bottom_right", text="▶ Launch")
home.top_bar(show=True, title="My launcher", actions=["settings"])

@home.on_click("hello")
def hello(ctx):
    home.store.set("clicks", home.store.get("clicks", 0) + 1)
    home.toast("Clicked %d times" % home.store.get("clicks", 0))

def build(ctx):
    return ui.column([
        ui.title(ctx.greeting),
        ui.text("%d instances, last played %s" % (
            len(ctx.instances),
            ctx.recent[0].name if ctx.recent else "nothing yet")),
        ui.button("Count", id="hello"),
        ui.recent(count=4),
        ui.instances(count=6, columns=3),
    ])

home.page(build)
```

Four pieces: `home.sidebar/launch_button/top_bar/background` set the
shell; `home.page(build)` registers the page, `build(ctx)` returns a
`ui.*` tree; `@home.on_click("id")` handles button taps;
`home.store` persists small state. The script runs top-to-bottom on
every invocation: top level registers shell/callbacks/page, then the
host calls `build(ctx)`. No infinite loops or heavy top-level work.

## Local preview (not distribution)

Install and enable the official Python support plugin APK first
(warning + lock-screen verification). **The workshop currently lists 0 plugins (the Starling Rust plugin was removed and its repository deleted) and the official Python support plugin is not listed there**: for local preview, build the repository's `examples/python-home-support/` project yourself and install its APK; do not look for it in the workshop. without it the
preview area says so plainly and the home keeps the last good or
default layout. Then Settings → Plugins → Python home dev preview:
edit or import `home.py`, enable the preview (warning, separate
warning for network scripts, then lock-screen verification). The
script runs in the support plugin's process; errors show in red with
the line number and the home keeps the last good layout. When happy,
move `home.py` into your plugin's `assets/` — do not distribute the
`.py` file for users to import.

## Packaging Python into your APK

Copy the template project `examples/python-home-support/`:

```text
your-plugin/app/src/main/
  AndroidManifest.xml        # Service + capabilities
  assets/home.py             # your script
  java/.../PythonHomeService.kt        # Kotlin entry (template)
  java/com/zynova/plugin/api/ZyNovaPlugin.kt
  python/zynova.py           # home/ui API (template, do not rename fields)
  python/home_runner.py      # sandbox runner (template)
```

Add Chaquopy (CPython ships only in your plugin package, ~+15–25MB
arm64; the host package does not grow):

```kotlin
// root build.gradle.kts
plugins { id("com.chaquo.python") version "16.0.0" apply false }
// app/build.gradle.kts
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}
android { defaultConfig {
    ndk { abiFilters += listOf("arm64-v8a") }
    chaquopy { version = "3.12"; pip { } }  // stdlib subset only in v1
} }
```

Declare capabilities `home_layout,state,actions` (`state` gets you
`ctx_json` on layout requests; `actions` lets script launch/open
calls be carried out by the host). Network scripts also declare
`INTERNET` and say so in the plugin description. Do **not** declare
`python_home` — that is reserved for the official support plugin as
the local-preview runtime. On `MSG_REQUEST_HOME_LAYOUT` (1007) the
template service loads `assets/home.py`, runs it on a background
thread via `home_runner.run(script, ctx_json, store_json,
allow_network, click_id)`, registers the resulting layout with
`MSG_REGISTER_HOME_LAYOUT` (2009), re-runs with the click id on
`MSG_HOME_LAYOUT_BUTTON` (1008), translates script actions to
whitelisted `MSG_REQUEST_ACTION` (2007) calls, and keeps
`home.store` in the plugin's private storage. Build, sign, test on a
device, and submit to the workshop exactly like any APK plugin; the
workshop validates the APK record (package, version, signing
fingerprint, download URL), not your script.

## home API

Shell: `home.sidebar(position="right", width=96, items=None,
labels=True, icons=True)` (positions `left/right/top/bottom/hidden`;
items are official nav names or custom-button dicts, may carry
`badge`), `home.launch_button(position="sidebar", text="启动游戏",
size="medium", radius=18, color=None, action=None, instance=None,
long_press_items=None)` (positions
`bottom_right/bottom_left/bottom_center/sidebar/home_only`),
`home.top_bar(show=True, title=None, actions=None)`,
`home.background(color=None, image=None, dim=0, blur=0)` (https
image, dim 0–100, blur 0–50; pick values conditionally, e.g. dim at
night). Guardrails match the JSON edition: Settings entry is always
kept, `home_only` without a launch action warns, bad layouts keep
the last good home, three strikes fuse updates.

Page/callbacks: `home.page(build)`; `@home.on_click("id")` handlers
run after a tap and before re-`build`, so store changes show up
immediately. Bind with `ui.button("Tap", id="hello")`.

Host actions (whitelist, executed after the run, max 8, throttled,
require `actions` capability): `home.launch(instance_id=None)`,
`home.launch_recent()`, `home.open_instances()`,
`home.open_download()`, `home.open_settings(target="basic")`
(targets `basic/game/renderer/network/ai/advanced/plugins/about`),
`home.open_plugins()` (Settings → Plugins, not your own page),
`home.toast(text)` (**local preview only**; ignored when embedded —
use layout text or your own page), `home.refresh()` (re-run the
script; combine with store timestamps for timed refresh, never
refresh unconditionally).

Store: `home.store.get(key, default=None)` / `set(key, value)`;
JSON-serializable values only, 64KB cap, host-kept in preview and
plugin-private when embedded, cleared on uninstall. Not encrypted —
no secrets.

## ui components

`ui.column/row/grid/card/tabs`, `ui.title/text/clock/button`,
`ui.recent/instances/favorites`, `ui.search/spacer/divider/image/
progress/canvas` — same components, fields and limits as the
[JSON edition](custom-home.md), with snake_case parameters
(`show_when` = `showWhen`, `size` = `textSize`). Canvas:
`ui.skin_preview(height=300, animation="idle", rotate=False, cape=True)` renders the current account's skin 3D model in the host (default Steve fallback, max 2 per page; scripts never see skin files or account data). `ui.canvas(draw, height=180, background=None, radius=None)` where
`draw` is a list of dicts, coordinates 0–100 percent, shapes
`rect/circle/line/path/text/image`, ≤200 commands. Python's edge is
computing coordinates from ctx (bars per instance, sun position by
time, and so on). The Chinese edition has a full example: recent
tab + sorted instance card wall + favorites + random launch + canvas.

## ctx data

Same snapshot for `build(ctx)` and click handlers. Embedded plugins
must declare `state` or ctx is defaults only (empty lists).

| Field | Meaning |
|---|---|
| `ctx.greeting` | Time-of-day greeting |
| `ctx.version` | Launcher version string |
| `ctx.instances[]` | `.id`/`.name` instance name, `.version` Minecraft version, `.loader` loader name (may be ""), `.last_played` epoch millis (0 if never) |
| `ctx.recent[]` | Recent worlds, ≤12, newest first: `.name`, `.instance`, `.last_played` |
| `ctx.favorites[]` | ≤50: `.name`, `.type`, `.source` |
| `ctx.download` | `.active`/`.progress`; **not live in v1** (always `False`/`0`) — do not fake progress |

Never available: tokens, credentials, AI keys, account identifiers,
host private directories, other plugins' data.

## Security and limits

Isolated plugin process; output is layout JSON data re-validated by
the host. No file/network by default: `open/eval/exec/compile/input`
removed, imports limited to a stdlib subset (`math, random, json,
time, datetime, collections, itertools, re, statistics, calendar,
string, textwrap`) plus `zynova`; native pip packages unsupported in
v1. Network: local preview scripts declare `# zynova: network` in
the first 5 lines and get a separate warning + verification before
`socket/urllib/http/ssl` unlock; embedded plugins declare `INTERNET`,
state it in the description, and flip the template switch. Limits:
256KB script, 2M executed-line step cap (infinite loops are cut with
a line number), 5s host watchdog in preview, layout limits as in the
JSON edition, 64KB store, 8 actions per run. This is isolation by
process + no sensitive data in the protocol + host validation + user
approval, not a hard sandbox promise: your own APK can use its own
permissions, so declare them honestly and keep capabilities minimal.

## Troubleshooting

Errors carry the script line (`home.py line 12: NameError: ...`) and
keep the last good home. Usual causes: support plugin not installed
(preview), syntax/indentation, missing `from zynova import home, ui`,
import outside the whitelist, network import without declaration,
missing `home.page(build)`, `build` returning a string/None, step
limit/timeout from loops, layout validation failure (see JSON
limits), button id mismatch with `on_click`, non-serializable store
values, empty ctx (missing `state` capability), toast doing nothing
when embedded. Three consecutive bad layouts fuse updates until the
plugin is disabled and re-enabled.

Related: [JSON layout](custom-home.md) ·
[APK plugin development guide](plugin-development.md) ·
[Plugins (experimental)](plugin.md)
