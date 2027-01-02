# FAQ

**Root/Shizuku?** Not needed to play; only a few advanced device features use them.
**Microsoft login?** Yes, device-code flow; offline and third-party are also available.
**Why does my re-signed / modified build show a red block screen?** Official builds verify the APK signature.
Forks and custom builds should change the package name and branding (a different package name is not blocked);
a build that keeps the official package name but uses another certificate is treated as an impersonated build.
For a clean build with official support, email ZyNovaLauncher@outlook.com.

**Does tapping "Launch game" after returning to the launcher restart the game?** No. While the game is still
running in the background, "Launch game" returns to the existing session; the top bar also shows "Return to game".

**Which multiplayer modes are there?** The Multiplayer page switches between Terracotta / PCL / Hongshi / SakuraFrp.
Terracotta and SakuraFrp are stable; PCL and Hongshi are experimental and still need real-device verification.

**Best renderer?** MobileGlues by default (Minecraft 1.17–26.2, needs GLES 3.2+); GL4ES as fallback, Ironized Zink for desktop OpenGL 4.x / shaders when Vulkan works. On Minecraft 26.3 and later MobileGlues always crashes, so the launcher falls back automatically (Ironized Zink when Vulkan works) — no manual change needed.
**Where is Ironized Zink?** It is built in: pick Ironized Zink in Settings → Render settings; its OpenGL version (3.3–4.6) and other parameters are chosen separately in Settings → Advanced settings → Ironized Zink and is never reset by presets.
**Which APK should I download?** The universal `ZyNova-<version>.apk` (all ABIs) if unsure. Per-ABI packages in the Release assets are smaller with the same features.
**Does uninstalling delete games?** **No.** Instances, worlds and mods live in `/ZyNova/.Minecraft` and stay.
Only private app storage is removed: Java runtimes, the favourites archive, accounts and settings.
Copying `.Minecraft` elsewhere is still wise before switching devices.
**Why is "All files access" mandatory?** Game data lives where a file manager can reach it (`/ZyNova`), and
Android 11+ only allows that with the permission granted. Without it the startup page blocks you: not a
workaround, the launcher simply cannot work.
**Where exactly is my data?** Public `/storage/emulated/0/ZyNova/`: `logs/` for logs, `.Minecraft/` for game data.
Private storage (`Android/data/com.zynova.launcher/`) only holds runtimes, the favourites archive, accounts and settings.
**Where do I sign in with LittleSkin?** Accounts, then Add account, then **LittleSkin quick sign-in** in the
login menu; one tap opens the username/password dialog.
**I revoked the permission by accident — is my data gone?** Nothing is lost. The launcher immediately returns
to the permission page and does **not** switch the game directory to private storage; allow "All files access"
again and the data is back (the files never left `/ZyNova/.Minecraft`).
**The UI stutters?** Glass has a single background blur and no always-on animations. If it is still heavy,
turn "background blur" down or set "background opacity" to 100% (blur is skipped then).
**Deleting a version feels slow?** It walks the whole version folder first (counting files and size), then deletes
them one by one, so large versions take a while. Deletion now shows a full-screen determinate progress you can
cancel at any time; cancelling restores the version when possible and tells you how many files were already gone.
**Does the AI delete things?** In full-control mode it can execute writes; use confirm mode if unsure. Deleting a
game-directory file moves it into `.recycle_bin` (restorable from a file manager), but do not rely on that; every
write is recorded in the audit log with keys and passwords redacted.
**Logs private?** They may contain IDs and paths; review before sharing.

**What happens if I tap download twice?** Nothing starts twice and it is no longer reported as an error. The game
install button is disabled while its task runs; resource download rows are not disabled per session yet, but a
second tap still only shows a readable notice. Every finished install leaves one history record (kind, start / end
time, duration, success / failed / cancelled), up to 20 records, and the AI can still answer "what was the last
install" after a launcher restart.

**How do I report a problem?** Open a GitHub issue with the matching template; if you are unsure, pick
"Other / Unsure", or ask on Discord first.
For security issues (leaked credentials, privilege bypass, etc.) follow the channels in
[SECURITY.md](https://github.com/zzy89216-gif/ZyNova/blob/main/SECURITY.md) instead of opening a public issue first.

**How can I reach you outside GitHub and Discord?**
There is only one project mailbox, and it works everywhere:

| Mailbox | For |
|---|---|
| <ZyNovaLauncher@outlook.com> | The single public project mailbox (Chinese mailboxes, QQ Mail and overseas mailboxes all work) |
| <https://x.com/ZyNovaProject> | Official X account (announcements, release news) |

Please include the launcher version (Settings → About & Plugins), game version + loader, reproduction steps and a log link.
