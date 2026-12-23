# Plugins (experimental, extension apps)

> **Experimental** (prerelease builds only for now; not yet in stable): it works and has been verified on a real device, but the protocol is not frozen and the interface may change in later versions. Enable third-party plugins with care, and only install ones from sources you trust.


> Chinese is the primary edition of this page; this English text is a translation. If they differ, the Chinese version wins.
A ZyNova plugin is a **separately installed extension app**. Once enabled in Settings, it can add home cards, change theme colors, open its own full-screen page and receive launcher events. Plugins run in their own process and can **never access your account tokens, AI API keys or other secrets**.

## For users

1. **Install the plugin** APK like any other app.
2. **Enable it**: open ZyNova → Settings → Plugins (the installed list is shown by default), find it and turn it on. The list stays in sync in real time: installing, uninstalling or updating a plugin refreshes it automatically when you return to the page or the system installer finishes — no need to leave and re-enter.
3. **Warning + password**: the first enable shows a warning explaining what the plugin can and cannot do. After continuing, you must verify with your **lock-screen password, PIN, pattern or biometrics**. This confirms that you personally agreed to enable this third-party extension.
   - If the device has no lock-screen credential, the plugin cannot be enabled. Set one in system settings first.
   - The same plugin does not need verification again later, but if its **signature changes** (for example it was repackaged by someone else), the warning and verification are required again.
4. **Use it**: registered cards appear in the home "Plugin Cards" section and theme colors apply immediately. Plugins with their own page can be opened from the plugin manager.
5. **Automatic reconnect**: if the system or OEM kills the plugin process in the background, the switch stays on and the state shows "Reconnecting"; the launcher retries with backoff (immediately when it returns to the foreground) and keeps the last registered cards and theme to avoid flicker. Only turning the switch off yourself disables the plugin.
6. **Disable / revoke / uninstall**: turning the switch off disables it and immediately removes its cards and theme. "Revoke approval" makes the next enable require verification again. "Uninstall" on the card opens the system uninstaller directly (the system shows the confirmation); once uninstalled it disappears from the list in real time, its approval record, cards and theme are cleaned up, and reinstalling requires the warning and verification again.

## Security boundary

- Plugins run in **their own process**; the host only exchanges messages with them. Plugin code never enters the launcher process.
- The interface only carries: home cards, theme colors, event notifications (game launched, instance changed, etc.), non-sensitive state (current instance name, Minecraft version, whether an account is logged in as a boolean only, recent world names), and requests for the host to perform actions (launch an instance, open a settings page).
- **Never provided**: Microsoft account tokens, login credentials, AI API keys, signing material, or other plugins' data. Plugins also cannot read the launcher's private directory.
- A plugin can still show misleading cards, make the theme ugly, request an instance launch, and use its own network permission. Only install plugins from sources you trust, and disable or uninstall them at any time.
- The host validates and rate-limits plugin messages: card titles, logs and other fields have length caps, colors must be 32-bit ARGB values, events and actions are allow-listed only. All messages are limited to 60 per plugin per 10 seconds; host actions have a 2-second minimum interval and identical actions are deduplicated within 5 seconds. Excess requests are refused with a reason in the result.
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

2. **Declare a page** (optional): an `exported=true` Activity with action `com.zynova.plugin.EXTENSION_PAGE` is the plugin's own full-screen page.
3. **Protocol**: after binding, the host sends `MSG_HOST_HELLO` (1001); `replyTo` is the host Messenger and `data` carries non-sensitive state. Send messages to `replyTo`:
   - `2001` register a home card (card_id / title / subtitle / accent_argb); clicks come back as `1002` with card_id
   - `2003` register a theme override (primary_argb / secondary_argb / tertiary_argb), `2004` clears it. With several plugins, the last theme registered wins; disabling or clearing falls back to the previous one
   - `2005` subscribe to events (comma-separated: game_launched / game_exited / instance_changed / download_finished); the host pushes `1003`
   - `2006` request state; the host replies `1004`
   - `2007` request a host action (action=launch_instance with optional instance; action=open_settings with target; action=open_plugin_page); the host replies `1005`. Host actions are throttled: 2-second minimum interval per plugin and identical actions deduplicated within 5 seconds; excess requests return `ok=false` with a reason
   - `2008` write to the host log (tag / message)
   - When the user disables the plugin the host sends `1006` and unbinds; the host also revokes its cards and theme automatically.
   - The connection can drop when the plugin process is killed in the background; the host reconnects automatically and re-sends `MSG_HOST_HELLO`. On every HELLO, re-register all cards, theme and event subscriptions (the new registration wins).
4. **Protocol constants**: copy `modules/ZyNova/ZalithLauncher/java/com/zynova/plugin/api/ZyNovaPlugin.kt` from the repository into your project; no launcher classes are needed. The sample already includes a copy.
5. **Your own storage and network**: use your own app's private storage and permissions.
6. **Distribution**: build an APK and publish it directly; there is no central review. Users go through the warning + lock-screen verification when enabling. Keep a stable signing key, because changing it forces every user to verify again.

## FAQ

- **Installed but not listed**: the host already declares both plugin intents in its manifest `<queries>`, so Android 11+ package visibility needs nothing from developers; just make sure the Service is `exported=true` and the action is spelled correctly — check those two first. The plugin manager syncs installs, uninstalls and updates in real time; no need to leave and re-enter.
- **Two plugins both set a theme — which wins**: the last plugin to register its theme; disabling it falls back to the previous plugin's theme.
- **"No lock-screen password set" when enabling**: set a lock-screen password, PIN or pattern first; it is a hard requirement.
- **Asked to verify again after an update**: the new build has a different signature. Continue only if you trust the source.

## Plugin Workshop

Settings → Plugins, then tap the small "Plugin Workshop" card at the top
left to browse published plugins. Tapping "Download" downloads the plugin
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
direct link, signing fingerprint, etc.) and open a pull request using the
"Plugin Workshop listing / update" template. Updates edit your own file;
delisting deletes it. CI automatically checks the fields, that the file
name matches the plugin name, link reachability, and downloads the APK
to verify its package name and signing fingerprint; once green, the
maintainer merges and the plugin is listed. See `plugins/README.md` in the
repository for the field format, review points and delisting rules.

For submission questions, plugin development help and suggestions, please
**open an issue** and choose the "🧩 插件投稿 / 工坊" template;
listing still goes through the PR flow.
