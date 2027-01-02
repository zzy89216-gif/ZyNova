# Plugins (experimental, extension apps)

> **Experimental** (included in the stable release; protocol not frozen): base plugin capabilities are verified on a real device; the workshop currently lists 0 plugins, Starling is not built in (its plugin was removed and its repository deleted), and general extensions are currently mainly entry cards and tiers, not truly wired into or replacing the host core; home-screen takeover / Python are experimental and still being verified on devices. The protocol is not frozen and the interface may change in later versions. Enable third-party plugins with care, and only install ones from sources you trust.


> Chinese is the primary edition of this page; this English text is a translation. If they differ, the Chinese version wins.
A ZyNova plugin is a **separately installed extension app**. Once enabled in Settings, it can add home cards, change theme colors, open its own full-screen page and receive launcher events. Plugins run in their own process and can **never access your account tokens, AI API keys or other secrets**. Plugins are APKs only; the workshop lists APKs only.

> **Since the 28.7.10 beta (experimental):** generating the whole home screen (layout, sidebar, launch button, top bar, background) and the Python authoring path ship in the 28.7.10 beta (prerelease); **the current stable release includes them (stable 28.7.5 did not)**. Home screen only — Download, Settings and other secondary pages stay official. Author guides: [APK plugin development guide](plugin-development.md), [JSON home layout](custom-home.md), [embedded Python](custom-home-python.md), [announcements](announcement.md).

The workshop currently lists 0 plugins, Starling is not built in (its plugin was removed and its repository deleted), and general extensions are currently mainly entry cards and tiers, not truly wired into or replacing the host core: the previous "ZL2-style home (unofficial)" and official sample listings were removed. If the former is installed, upgrading stops activating it, the home screen automatically reverts to the default home (a custom home you set yourself is unaffected), and a one-time prompt suggests uninstalling it; a single plugin failing to load is isolated instead of crashing the whole plugin screen.

## For users

1. **Install the plugin** APK like any other app.
2. **Enable it**: open ZyNova → Settings → Plugins (the installed list is shown by default), find it and turn it on. With many plugins, use the search box above the list to filter live by name / description / package keywords (all keywords must match; tap × to clear). The list stays in sync in real time: installing, uninstalling or updating a plugin refreshes it automatically when you return to the page or the system installer finishes — no need to leave and re-enter.
3. **Warning + password**: the first enable shows a warning explaining what the plugin can and cannot do. After continuing, you must verify with your **lock-screen password, PIN, pattern or biometrics**. This confirms that you personally agreed to enable this third-party extension.
   - If the device has no lock-screen credential, the plugin cannot be enabled. Set one in system settings first.
   - The same plugin does not need verification again later, but if its **signature changes** (for example it was repackaged by someone else), the warning and verification are required again.
4. **Use it**: registered cards appear in the home "Plugin Cards" section and theme colors apply immediately. Plugins with their own page can be opened from the plugin manager.
5. **Automatic reconnect and hot reload**: if the system or OEM kills the plugin process in the background, the switch stays on and the state shows "Reconnecting"; the launcher retries with backoff and keeps the last registered cards and theme to avoid flicker. Only turning the switch off yourself disables the plugin. Since the 28.7.10 beta, every time you open/return to the launcher or enter the home screen, enabled plugin processes are actively re-bound and activated (no waiting for backoff), and after a plugin update/reinstall the old connection is dropped and the new process is bound without restarting the launcher (hot reload); the home layout is re-requested once connected.
   - **Connection failure / fused**: after repeated failures (threshold tightened) automatic reconnect stops, and the red text on the plugin page states the most recent failure reason (e.g. bind timeout because the system did not start the process, process disconnect/crash, empty binding). Tap "Reload" on the plugin card to clear the fuse, unbind and re-activate the process — no need to toggle the switch. If it says background restrictions blocked it, open the plugin page once to bring the plugin app to the foreground, then reload.
6. **Disable / revoke / uninstall**: turning the switch off disables it and immediately removes its cards and theme. "Revoke approval" makes the next enable require verification again. "Uninstall" on the card opens the system uninstaller directly (the system shows the confirmation; the launcher declares `REQUEST_DELETE_PACKAGES` for this, which only opens the system prompt and cannot silently uninstall anything); once uninstalled it disappears from the list in real time, its approval record, cards and theme are cleaned up, and reinstalling requires the warning and verification again.

## Security boundary

- Plugins run in **their own process**; the host only exchanges messages with them. Plugin code never enters the launcher process.
- The interface only carries: home cards, theme colors, event notifications (game launched, instance changed, etc.), non-sensitive state (current instance name, Minecraft version, whether an account is logged in as a boolean only, recent world names), and requests for the host to perform actions (launch an instance, open a settings page).
- **Never provided**: Microsoft account tokens, login credentials, AI API keys, signing material, or other plugins' data. Plugins also cannot read the launcher's private directory.
- A plugin can still show misleading cards, make the theme ugly, request an instance launch, and use its own network permission. Only install plugins from sources you trust, and disable or uninstall them at any time.
- The host gates messages by the capabilities the plugin declares (`CAPABILITIES`): `home_card` is required to register/unregister home cards, `theme` to register/clear a theme, `page` to open the plugin page, `events` to subscribe to events, `actions` to request host actions (launch instance / open settings), `state` to read host state (without it HELLO / STATE only carry api_version), `log` to write to the host log, and `home_layout` (alias `home`, since the 28.7.10 beta, experimental) to generate the whole home-screen layout. Messages for an undeclared capability are refused or dropped — a plugin can only use what it declared.
- The host validates and rate-limits plugin messages: field types and length caps are listed in the developer section, colors must be 32-bit ARGB values, and events and actions are allow-listed only. All messages are limited to 60 per plugin per 10 seconds; excess messages are **silently dropped with no reply** (only a host log line). Host actions (`2007`) and, v2 registration messages (2012-2023) get a result reply (`1005`): throttling (2-second minimum interval, identical actions deduplicated within 5 seconds), unknown actions and actions the host does not accept return `ok=false` with the reason in `message`. Other invalid messages (bad card id, empty title, over the per-plugin card cap, unknown message types, etc.) are likewise silently ignored with no reply — do not wait for one.
- Host-action constraints: launching an instance still passes the minor time lock, and if the game is already running it only resumes instead of launching again; opening settings only allows the targets listed in the protocol. Plugins cannot use host actions for anything else.
- If several plugins register a theme, the last one to register wins; disabling or clearing it falls back to the previous plugin's theme.

## For developers

A minimal sample project lives in `examples/plugin-sample/` in the repository. Key points:

1. **Declare a Service** (required): an `exported=true` Service with intent-filter action `com.zynova.plugin.EXTENSION` and meta-data for API version and capabilities:

```xml
<service android:name=".PluginService" android:exported="true">
    <intent-filter>
        <action android:name="com.zynova.plugin.EXTENSION" />
    </intent-filter>
    <meta-data android:name="com.zynova.plugin.API_VERSION" android:value="1" />
    <meta-data android:name="com.zynova.plugin.CAPABILITIES"
        android:value="home_card,theme,page,events" />
    <!-- Optional: one-line description shown on the plugin manager card
         (literal text or an @string resource) -->
    <meta-data android:name="com.zynova.plugin.DESCRIPTION"
        android:value="One line about what this plugin does" />
</service>
```

`API_VERSION` is **required**: a plugin that omits it (read as 0) or declares a version the host does not support (the current stable release supports `1` and `2`; earlier stable releases support only `1`) is judged API-unsupported and cannot be bound or enabled, even though it still shows in the list. Put both `API_VERSION` and `CAPABILITIES` in the Service meta-data; do not split them onto the application level. List only the capabilities you actually use in `CAPABILITIES` (`home_card` / `theme` / `page` / `events` / `actions` / `state` / `log` / `home_layout`, comma-separated; `home_layout` is the experimental home capability since the 28.7.10 beta): the host gates by declaration, so messages for an undeclared capability are refused or dropped.

2. **Declare a page** (optional): an `exported=true` Activity with action `com.zynova.plugin.EXTENSION_PAGE` is the plugin's own full-screen page.
3. **Protocol**: after binding, the host sends `MSG_HOST_HELLO` (1001); `replyTo` is the host Messenger and `data` carries non-sensitive state (fields and types below). Send messages to `replyTo`; `data` is always a Bundle:
   - `2001` register/update a home card: `card_id` / `title` / `subtitle` are Strings, `accent_argb` is a Long. Clicks come back as `1002` (`card_id` String)
   - `2002` unregister a home card: `card_id` String; only removes your own card
   - `2003` register a theme override: `primary_argb` / `secondary_argb` / `tertiary_argb` are Longs; missing or out-of-range means that color is not overridden. `2004` clears it. With several plugins, the last theme registered wins; disabling or clearing falls back to the previous one
   - `2005` subscribe to events: `events` String, separated by commas, semicolons or spaces (game_launched / game_exited / instance_changed / download_finished); the host pushes `1003` (`event` String, `instance` String optional). Subscriptions **replace** rather than add: each `2005` set becomes the entire current subscription, an empty or all-unknown set unsubscribes from everything, and names outside the allow-list are dropped. Re-send your subscription after every HELLO; do not assume a pre-disconnect subscription survives
   - `2006` request state; the host replies `1004` with the same fields as HELLO
   - `2007` request a host action: `action` / `instance` / `target` are Strings. `action=launch_instance` takes an optional `instance` (default: the currently selected instance); `action=open_settings` requires `target`, one of `basic` / `game` / `renderer` / `network` / `ai` / `advanced` / `plugins` / `about` (anything else returns `ok=false`); `action=open_plugin_page` opens your own page (requires the `page` capability and a page Activity). The host replies `1005` (`action` String, `ok` Boolean, and on failure a `message` String with the reason). Host actions are throttled: 2-second minimum interval per plugin and identical actions deduplicated within 5 seconds; excess requests return `ok=false` with a reason
   - `2008` write to the host log (`tag` / `message` Strings)
   - When the user disables the plugin the host sends `1006` and unbinds — but `1006` is **only delivered while the plugin is currently connected**. If the plugin process was already killed or is reconnecting when disabled, it never receives `1006`; the host unbinds directly and revokes its cards and theme automatically. Do not hang required cleanup solely on `1006`; treat the next HELLO's re-registration as authoritative
   - The connection can drop when the plugin process is killed in the background; the host reconnects automatically and re-sends `MSG_HOST_HELLO`. On every HELLO, re-register all cards, theme and event subscriptions (the new registration wins).
   - **Field caps and truncation** (over-limit values are truncated or dropped as below, never an error reply): `card_id` must match `^[A-Za-z0-9._-]{1,64}$` or the whole message is dropped; `title` is trimmed then truncated to 80 chars and dropped if empty, `subtitle` truncated to 160 chars; at most 8 cards per plugin (updating an existing card takes no new slot; new cards over the cap are silently dropped); colors must be Longs within `0..0xFFFFFFFF`, with missing, out-of-range or wrongly-typed values treated as not provided; `events` is truncated to 256 chars before parsing; `action` / `target` truncated to 64 chars and `instance` to 128 chars (a truncated instance name may match nothing — pass the full name and keep it short); log `tag` truncated to 32 chars and `message` to 500 chars.
   - **State fields** (HELLO and `1004` `data`): `api_version` Int (host protocol version), `current_instance` String (absent when no instance is selected), `minecraft_version` String (may be absent), `logged_in` Boolean (whether an account is logged in, nothing more), `recent_worlds` StringArrayList (recent world names, at most 4).
   - **`game_exited` known limitation**: the protocol reserves this event, but the emission path in current builds is broken and plugins may never receive it; it is not yet verified on a real device. Do not hang critical cleanup on it alone; this note will be updated once fixed.
   - **`game_launched` coverage**: emitted when a launch request is actually accepted into the launch flow — normal launch entry, quick-join server/world, home-card launch and plugin-requested `launch_instance` are all covered; it is not emitted when the game is already running and merely resumed, when a launch is already in progress, or when the named instance does not exist. Receiving it means the launch was accepted, not that the game entered successfully (it may still fail afterwards).
4. **Protocol constants**: copy `modules/ZyNova/ZalithLauncher/java/com/zynova/plugin/api/ZyNovaPlugin.kt` from the repository into your project; no launcher classes are needed. The sample already includes a copy.
5. **Your own storage and network**: use your own app's private storage and permissions.
6. **Distribution**: build an APK and publish it directly; there is no central review. Users go through the warning + lock-screen verification when enabling. Keep a stable signing key, because changing it forces every user to verify again.

## FAQ

- **Installed but not listed**: the host already declares both plugin intents in its manifest `<queries>`, so Android 11+ package visibility needs nothing from developers; just make sure the Service is `exported=true` and the action is spelled correctly — check those two first. The plugin manager syncs installs, uninstalls and updates in real time; no need to leave and re-enter.
- **Listed but enabling fails / "API version not supported"**: check the `com.zynova.plugin.API_VERSION` meta-data first — it is required, and omitting it (read as 0) or declaring a version the host does not support (the current stable release supports `1` and `2`; earlier stable releases support only `1`) makes the plugin unbindable. Also make sure it and `CAPABILITIES` both live in the Service meta-data, not split onto the application level.
- **Sent a card / theme / subscription and nothing happened**: check that `CAPABILITIES` declares the matching capability (`home_card` / `theme` / `events`) — the host gates by declaration and undeclared messages are refused or silently dropped with no reply. Then check the field caps and `card_id` format in the developer section.
- **Two plugins both set a theme — which wins**: the last plugin to register its theme; disabling it falls back to the previous plugin's theme.
- **"No lock-screen password set" when enabling**: set a lock-screen password, PIN or pattern first; it is a hard requirement.
- **Asked to verify again after an update**: the new build has a different signature. Continue only if you trust the source.

## Plugin Workshop

Settings → Plugins, then tap the small "Plugin Workshop" card at the top
left to browse published plugins; the search box above the list filters live by name / description / author / package keywords. Tapping "Download" downloads the plugin
APK, verifies its package name and signing certificate fingerprint against
the workshop listing, and only then opens the system installer; a mismatch
is refused. Installed plugins show "Installed" and newer versions show
"Update", kept in sync in real time as plugins are installed or removed.
After installing, go back to the installed list to enable it — the warning
confirmation and lock-screen verification still apply; the workshop does
not bypass them. On first download, Android
may ask you to allow ZyNova to install unknown apps in system settings.

Authors: publish the plugin APK in your own repository's Release, fork the
ZyNova repository, add one file `plugins/listings/<plugin name>.json`
(one file per plugin; the file name must match the `name` field inside;
contents include name, description, author, package name, version, APK
direct link, signing fingerprint, etc.) and open a pull request. With
several PR templates in the repo, GitHub does not apply the listing
template automatically: append `?template=plugin_listing.md` to the
new-PR compare URL (see `plugins/README.md` for the direct-link form) so
it opens as the "Plugin Workshop listing / update" template, then fill in
the checklist plus the template's required real-device screenshots and
test evidence. Updates edit your own file; delisting deletes it. CI
automatically checks the fields, that the file name matches the plugin
name, link reachability, and downloads the APK to verify its package
name and signing fingerprint; the maintainer merges once CI is green,
the screenshots and test evidence are present, and the description is
truthful (green CI alone is not enough, and no screenshots means no
merge). Delisting only removes the record from the workshop catalog and
stops new downloads: plugins already installed on users' phones are not
disabled, uninstalled or un-approved and keep working. The catalog is
served via GitHub and the jsDelivr CDN with caching, so for a short time
after delisting some users may still see the old entry until the cache
expires. See `plugins/README.md` in the
repository for the field format, review points and delisting rules.

For submission questions, plugin development help and suggestions, please
**open an issue** and choose the "🧩 插件投稿 / 工坊" template;
listing still goes through the PR flow.

The official sample plugins (FPS Theme / Server List / Skin Viewer)
currently exist only as source templates in
`examples/official-plugins/` for authors to copy. They are **not listed
in the workshop yet** and have not shipped with any stable release, so
not finding them in the workshop is expected; they will appear as
regular listings once published.
