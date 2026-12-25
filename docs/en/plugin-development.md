# APK plugin development guide (experimental)

> **Version note: the home-screen and Python capabilities are
> available since the 28.7.10 beta (experimental)**; **the current stable release includes them (stable 28.7.5 did not)**. The base plugin system
> (cards/theme/page/events/actions) is in the stable release and
> still experimental; the workshop currently lists 0 plugins; the protocol is not frozen, but
> upgrades are additive and do not break old plugins.
>
> **Plugins are APKs only** — independently installed extension apps
> running in their own process. The host binds their Service and talks
> Messenger + Bundle. The workshop lists APKs only; JSON layouts and
> Python scripts are two ways an APK plugin generates the home screen,
> and local paste/import is developer preview only. Users enable a
> plugin through a warning + lock-screen verification, with approval
> bound to package name and signing fingerprint. There is no central
> review: capability gating + user approval + signature binding are
> the guardrails.
>
> **Scope:** the home capability changes the home screen only
> (layout, sidebar, launch button, top bar, background). Download,
> Settings and other secondary pages stay official; navigation only
> jumps there. Plugin code never enters the host process, and account
> tokens, AI keys and host private data never enter the protocol.
>
> The Chinese edition is authoritative; this is the core English edition.

## Three-minute version

Declare an exported Service with action
`com.zynova.plugin.EXTENSION` and meta-data for API version and
capabilities. On enable, the host binds it and sends
`MSG_HOST_HELLO` (1001) with the host Messenger in `replyTo`.
The plugin replies to `replyTo` to register home cards, theme,
home-screen layout, event subscriptions, or to request host actions.
The host gates everything by declared capabilities, validates, and
rate-limits. Disable/uninstall/kill revokes registrations and falls
back; on reconnect the host re-sends HELLO and the plugin
re-registers everything.

## Environment and project

JDK 17, Android SDK (compileSdk 35, minSdk 26, targetSdk 35 as in
the sample), Android Studio or Gradle (the sample ships no wrapper;
Studio generates one). Test on a real device with a ZyNova stable release (plugins are experimental, protocol not frozen; the workshop currently lists 0 plugins)
and a lock-screen credential set — without one, no plugin can be
enabled. Sign with a fixed release keystore from day one and back it
up: changing signature forces every user to re-approve and needs
workshop fingerprint-change review. Java works too; samples use
Kotlin. Embedded Python adds Chaquopy (~+15–25MB arm64, plugin
package only).

Copy `examples/plugin-sample/`:

```text
your-plugin/app/src/main/
  AndroidManifest.xml
  java/com/example/yourplugin/PluginService.kt
  java/com/example/yourplugin/PluginPageActivity.kt   (optional)
  java/com/zynova/plugin/api/ZyNovaPlugin.kt          (protocol constants copy)
  assets/home.json | home.py                          (optional home screen)
  python/zynova.py, home_runner.py                    (Python only)
```

Package name: at least two segments, each starting with a letter,
letters/digits/underscores, unique across the workshop. Do not
impersonate official (`com.zynova.*`, "official" names are blocked
for non-maintainers). `versionCode` must increase every release.

## Manifest and capabilities

```xml
<service android:name=".PluginService" android:exported="true">
    <intent-filter>
        <action android:name="com.zynova.plugin.EXTENSION" />
    </intent-filter>
    <meta-data android:name="com.zynova.plugin.API_VERSION"
        android:value="1" />
    <meta-data android:name="com.zynova.plugin.CAPABILITIES"
        android:value="home_card,theme,page,events,actions,state,log,home_layout" />
    <meta-data android:name="com.zynova.plugin.DESCRIPTION"
        android:value="One line: what this plugin does" />
</service>
<activity android:name=".PluginPageActivity" android:exported="true">
    <intent-filter>
        <action android:name="com.zynova.plugin.EXTENSION_PAGE" />
    </intent-filter>
</activity>
```

`API_VERSION` is required and only `1` is supported; missing or
unsupported means visible but not enableable. Put both meta-data on
the Service, not split onto `<application>`. Service and page must
be exported without permission protection or the host cannot bind/
open them. `DESCRIPTION` (≤120 chars) shows on the management card —
state home-screen changes, network use, and stored data honestly.

| Capability | Grants | Messages |
|---|---|---|
| `home_card` | Home cards | 2001/2002, tap 1002 |
| `theme` | Theme color override | 2003/2004 |
| `page` | Open own full-screen page | action `open_plugin_page` |
| `events` | Event subscriptions | 2005, push 1003 |
| `actions` | Host actions | 2007, result 1005 |
| `state` | Non-sensitive state + home ctx | HELLO/1004 fields, 1007 `ctx_json` |
| `log` | Host log | 2008 |
| `home_layout` | Generate the whole home screen (alias `home`) | 1007/2009/2010, tap 1008 |
| `python_home` | Official support plugin only (preview runtime) | 1009/2011 — do not declare |

Undeclared capabilities are refused or dropped. The approval dialog
lists declared capabilities in plain language and states what the
plugin cannot do (tokens/keys/private data, secondary pages,
bypassing verification; signature change re-approves). Declare only
what you use.

## Lifecycle and protocol

Enable (warning + verification) → bind → HELLO → register
cards/theme/layout/subscriptions → runtime callbacks, events,
actions, layout requests → process kill: host reconnects with
backoff (immediately on foreground), registrations retained, HELLO
re-sent, plugin re-registers → disable: `MSG_DISABLE` (1006, only if
currently connected) then unbind and revoke → uninstall: approval
and registrations cleaned, reinstall re-approves. Repeated bind/
runtime failures fuse reconnection until manually toggled or updated;
three consecutive bad home layouts fuse layout updates separately.

Rate limits: 60 messages per plugin per 10s, excess silently dropped
with no result. Only host actions (2007) and layout registration
(2009) get a result (1005); other invalid messages are silently
ignored — do not wait for replies.

Host → plugin: 1001 HELLO (state fields if `state` declared),
1002 card tap (`card_id`), 1003 event (`event`, optional
`instance`), 1004 state reply, 1005 action/layout result
(`action`, `ok`, `message` on failure), 1006 disable,
1007 home layout request (`request_id`, plus `ctx_json` if `state`),
1008 home button tap (`button_id`), 1009 Python preview run
(support plugin only).

Plugin → host (to HELLO's `replyTo`): 2001 register card
(`card_id/title/subtitle` String, `accent_argb` Long), 2002
unregister card, 2003 register theme (`primary/secondary/
tertiary_argb` Long, missing = keep), 2004 clear theme,
2005 subscribe events (`events` string, full replacement),
2006 request state, 2007 host action (`action/instance/target`),
2008 log (`tag/message`), 2009 register home layout
(`layout_json`, optional `request_id`), 2010 clear home layout,
2011 Python result (support plugin only).

Protocol constants live in
`modules/ZyNova/ZalithLauncher/java/com/zynova/plugin/api/ZyNovaPlugin.kt`;
copy that file into your project, never renumber. State fields
(`state` only): `api_version`, `current_instance`,
`minecraft_version`, `logged_in` (boolean only), `recent_worlds`
(≤4). Field caps: `card_id` `^[A-Za-z0-9._-]{1,64}$`, title trimmed
to 80 (empty dropped), subtitle 160, max 8 cards per plugin, colors
Long in `0..0xFFFFFFFF`, `events` truncated to 256, action/target
64, instance 128, log tag 32 / message 500, `layout_json` ≤256KB.

## Home screen: JSON or Python

Declare `home_layout` (alias `home`) to generate the whole home
screen. [JSON edition](custom-home.md): layout in
`assets/home.json` or code, returned on 1007 via 2009; shell/layout
fields, all components (incl. `skin_preview`: host-rendered current-account skin 3D model, style-only, default Steve fallback, max 2 per page), actions, variables, showWhen, canvas,
templates. [Python edition](custom-home-python.md): `assets/home.py`
run isolated in your process via the template Kotlin entry, `home`/
`ui` API (incl. `ui.skin_preview(...)`), ctx, callbacks, store, canvas, full example. Button taps
return as 1008; answer by registering a fresh layout. Guardrails:
Settings entry always kept, broken layouts keep the last good home
or default, three strikes fuse, long-press/disable restores. Layout
is data only — no code injection into the host, no secondary pages;
fork the source (GPL-3.0 + additional terms) to change the host.

## Cards, theme, page, events, actions

Cards: 2001 registers/updates (same id updates, max 8), 2002
unregisters, tap callback 1002; cards render below a custom home
layout. Theme: 2003 colors apply immediately, last registered wins,
disable/clear falls back to the previous plugin. Page: exported
`EXTENSION_PAGE` activity, opened from management or via action
`open_plugin_page` (needs `page`); note the layout button action of
the same name opens Settings → Plugins instead. Plugin settings UI
belongs on your own page; the host offers only an enable switch.

Events (2005, full replacement, re-subscribe after every HELLO):
`game_launched` (launch request accepted, not guaranteed in-game;
not sent for already-running/ignored/missing-instance cases),
`game_exited` (reserved; current builds may not deliver it — do not
hang critical cleanup on it), `instance_changed`,
`download_finished`. Payload is event name plus optional instance.

Host actions (2007, result 1005, throttled: ≥2s apart, same
action+params deduped 5s): `launch_instance` (optional `instance`;
named-but-missing fails, never launches a different one),
`launch_recent`, `open_instances`, `open_download`,
`open_settings` (`target` required:
`basic/game/renderer/network/ai/advanced/plugins/about`),
`open_plugin_page` (needs `page`). Launches still pass all host
checks (age time lock, already-running, launch in progress);
`ok=true` means accepted, not guaranteed in-game.

## Permissions, signing, build, device testing

Your APK's own permissions and private storage are yours; the host
grants none of its own. Approval binds package + signing
certificates; same-signature updates skip re-verification, signature
changes disconnect and require warning + verification again, revoke
and uninstall clean approval. No lock-screen credential means no
plugin can be enabled.

Generate and back up a release keystore, configure signing without
committing passwords, single signer, keep the same signature and
bump `versionCode` every release. Fingerprint for the workshop
record: `keytool -printcert -jarfile plugin.apk` or
`apksigner verify --print-certs plugin.apk` (SHA-256, colon hex).
Build `./gradlew :app:assembleRelease`; publish the APK to your own
GitHub Release, never commit it to the ZyNova repo.

Device checklist: install host stable release + plugin, verify the
approval dialog (package, fingerprint short code, capabilities),
then cards/taps, theme apply/fallback, page open, events (switch
instance, launch), action results, home layout + button callbacks,
secondary pages stay official, long-press restore, disable revokes
everything. Also test bad paths: invalid layout, hidden Settings
entry, script error/loop, process kill + reconnect, re-signed
overwrite demanding re-approval, no lock screen. Use 2008 host log
(needs `log`) and logcat for your own crashes. Same-signature
updates keep approval; capability changes need disable/re-enable to
refresh the approval list.

## Workshop submission and CI

APKs only. Full rules: repository `plugins/README.md`. Publish the
APK to your own Release, fork ZyNova, add exactly one file
`plugins/listings/<plugin name>.json` (filename equals `name`),
touch nothing else, and open the PR with the listing template
(`?quick_pull=1&template=plugin_listing.md`), screenshots and test
evidence included — no screenshots, no merge. CI (baseline scripts,
your record treated as data) validates fields, filename/name,
package uniqueness, URL reachability, and downloads the APK to check
package and signing fingerprint; maintainers then check description
honesty. The aggregate index is generated maintainer-side and served
from multiple mirrors; submitters never edit index files. Downloads
in the workshop verify package + fingerprint before installing;
enabling still requires warning + verification.

Record fields: `name` (1–40, filename-safe, no impersonation),
`description` (1–120, honest), `author` (1–40, GitHub username
recommended), `packageName`, `versionName` (≤64), `versionCode`
(1–2100000000, must increase), `downloadUrl` (GitHub Release direct
link only, no query/fragment, APK ≤200MB), `certSha256`,
optional `iconUrl` (https, not displayed yet) and `homepage`
(https). Record ≤64KiB, top-level object, unknown fields/duplicate
keys/BOM rejected, no subdirectories/symlinks/non-JSON in
`listings/`, one record per PR.

Updates: new Release + PR changing only your record's
version fields and URL. Signature change: update `certSha256`,
explain in the PR, needs `cert-change-approved` label after review;
identity changes (package/author/download repo/rename/downgrade/
touching others' records) need `identity-change-approved`. Labels
bind to the reviewed head and drop on new pushes. Delisting removes
the record and stops new downloads (CDN cache may lag); installed
copies are generally not remotely disabled. Exception: a plugin
confirmed to crash the host goes on the host blocklist — after
upgrading, the host no longer activates it, the home layout
automatically reverts to the default home (a custom home the user
set themselves is unaffected), and the user is prompted once to
uninstall the old plugin; its entry stays in the manager with the
reason shown.

### Plugin repository naming (enforced by CI)

The GitHub repository hosting your plugin Release must be named
`zynova-(author)-(name)`: all lowercase, only `a-z`, `0-9` and
hyphens. The author segment is your GitHub username lowercased and
must match the `downloadUrl` owner; the name segment is an English
kebab-case slug (no Chinese, spaces, underscores or capitals).
Examples: `zynova-alice-weather-home`,
`zynova-zzy89216-gif-weather-home`. The author segment `official` is
reserved for maintainer plugins. The display name (`name`) may
still be Chinese. CI rejects non-conforming repositories with
rename instructions (rename in GitHub repo Settings; old links
redirect; then update `downloadUrl`/`homepage`).
There are no legacy exceptions: the workshop currently lists 0 plugins, and every new listing is checked against this rule.


### Submission hard rules (anti-abuse; violations are rejected or delisted)

- **Fixed signature is mandatory**: every release uses the same
  release key from v1; `certSha256` must match the APK signer.
  Debug-signed packages must never be listed or released as
  official builds; CI must fail without signing secrets instead
  of falling back to debug signing. Private keys and passwords
  live only in Actions Secrets or a secure local backup — never
  in the repo, chat, issues, PRs, or the workshop record.
  Changing signature is an identity change: it needs the
  `cert-change-approved` label, a stated reason, and users
  re-approve with warning + lock-screen verification.
- **Repository naming**: only `zynova-(author)-(name)`, all
  lowercase, author segment equals the `downloadUrl` owner;
  `official` is reserved for the maintainer. Renaming the repo,
  owner, package, or author is an identity change
  (`identity-change-approved`), never a silent swap.
- **APK only**: the workshop lists standalone-process APK
  plugins only. JSON/Python are in-plugin authoring styles, not
  distribution formats. No script/theme/zip packs, nothing that
  needs verification disabled, accessibility, or overlays.
- **Own Release direct link only**: `downloadUrl` must be a
  GitHub Release asset from your own spec-named repository.
  No file hosts, short links, redirects, other people's repos,
  or CI artifact links.
- **Identity fields**: versionCode only increases; no downgrade
  and no same-versionCode package swaps.
- **Least capability**: declare only what you use; manifest
  permissions must match capabilities. Unrelated sensitive
  permissions are rejected; network use needs the `network`
  capability and a plain statement in the description.
- **No sensitive data**: plugins never receive account tokens,
  AI API keys, or signing keys, and must never ask users for
  passwords, tokens, or codes. `skin_preview` is host-rendered;
  plugins get no skin file path or account credential and must
  not fake login screens.
- **Home screen only**: download/settings pages stay stock;
  no fake system/payment/lock-screen UI, no covering the
  settings entry or launch button, no bypassing the enable
  warning + lock-screen verification.
- **No impersonation**: do not pose as ZyNova, ZalithLauncher2,
  Mojang, or Microsoft; homage plugins must say "unofficial".
  Descriptions must be truthful, including the required host
  version (e.g. "requires ZyNova 28.7.10 or later").
- **Compromised repo/key**: declare it and request delisting
  immediately; maintainers may delist first and review after.

## Fusing, fallback, troubleshooting, FAQ

Process kill keeps the switch on and registrations in place while
reconnecting; the host actively re-binds and activates enabled
plugin processes whenever the launcher is opened/foregrounded or
the home screen is entered, and force-rebinds the new process
after a plugin update/reinstall (hot reload) — re-register
everything on each HELLO. Repeated failures fuse reconnection
(threshold tightened; the plugin page shows the most recent
failure reason and offers a Reload button to clear the fuse and
re-activate, no switch toggling needed); bad home layouts
keep the last good home, three strikes fuse layout updates; script
errors/loops/timeouts report the line and keep the last good home;
disable/uninstall/revoke revokes cards, theme and layout;
re-signed overwrites demand re-approval; workshop fetch failure
shows the local cache marked as possibly stale.

Not listed: exported Service, exact action string, package differs
from host. Visible but cannot enable: `API_VERSION` = 1 on the
Service, lock screen set. No HELLO: permission-protected Service,
crash, fused state. Registrations ignored: missing capability,
field caps, rate limit. Action `ok=false`: read `message`
(unknown action, capability, throttle, missing instance, bad target,
launch blocked). Layout not applying: capability, 2009 result,
JSON validation, another plugin registered later, fuse. Empty ctx:
declare `state`. Theme stuck: Long ARGB, later plugin wins,
disable to fall back. Re-approval after update means the signature
changed. CI red: read the PR comment (fields, filename, duplicate
package, dead link, APK package/fingerprint mismatch, versionCode
not increased, multiple files changed).

FAQ: Secondary pages cannot be changed and code cannot be injected
into the host — fork instead. JSON for fixed layouts, Python for
computed ones. Local preview files are not a distribution path;
ship an APK, workshop optional. Network is allowed with your own
permission, stated honestly; Python scripts are offline by default.
Tokens/keys are unreachable; `logged_in` is boolean only. Last
registered theme/layout wins with fallback on disable. Protocol
upgrades are additive; `API_VERSION` stays 1. The sample plugin
takes over the home screen by design — disable it to revert.

## Sample walkthrough

`examples/plugin-sample/`: manifest declares Service, capabilities
(sample enables all for demo; yours should be minimal) and page
activity. `PluginService.kt` dispatches by `message.what`, stores
HELLO's `replyTo`, and on HELLO registers card, theme and event
subscription — the re-register-everything pattern. Card taps (1002)
count, update the card, and after three taps request
`open_plugin_page`. Events (1003) rewrite the card subtitle. On
1007 it builds a shell+layout JSON (bottom nav, floating launch,
top bar, callback button, recent, instances) and registers it via
2009 echoing `request_id`; 1008 taps increment and re-register to
refresh — the dynamic-home loop. Real plugins load
`assets/home.json` or generate via Python instead of concatenating
strings. `PluginPageActivity.kt` is a plain activity with its own
UI/storage. `ZyNovaPlugin.kt` is the copied protocol definition —
never renumber. `examples/python-home-support/` adds the dual-mode
Kotlin entry (1009 preview runtime; 1007 + `assets/home.py` embedded
distribution), `home_runner.py` sandbox, `zynova.py` API, and
`assets/home.py.example`.

Security recap: isolated process, data-only protocol, capability
gating, plain-language approval, signature binding, home-screen-only
scope with guardrails, validated and rate-limited messages,
whitelisted throttled actions. A plugin can still use its own
permissions, mislead in its own UI, or uglify the theme — users
should install only trusted sources and can disable/uninstall any
time. Authors: minimal capabilities, honest description, declared
network use, fixed signature, no impersonation.

Related: [Plugins (experimental)](plugin.md) ·
[JSON layout](custom-home.md) · [Embedded Python](custom-home-python.md) ·
repository `plugins/README.md`, `examples/plugin-sample/`,
`examples/python-home-support/`
