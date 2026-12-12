# Data and privacy

## Where data lives

| Item | Location | After uninstall |
|---|---|---|
| Instances / game files / worlds / mods | public `/ZyNova/.Minecraft/` | kept |
| Launcher logs | public `/ZyNova/logs/` | kept |
| Java runtimes / JNA | private app storage | removed |
| Favorites archive | private app storage `files/favorites/` | removed |
| Music library | private app storage `files/music/` | removed |
| Control layouts | app external dir `control_layouts/` | removed |
| Settings / account tokens | MMKV (private app storage) | removed |
| MobileGlues config | app external dir `mobileglues/config.json` | removed |

"Private app storage" is under `Android/data/com.zynova.launcher/`, which most file managers hide.
Public storage is the plain `/storage/emulated/0/ZyNova/` folder you can open directly.

## Cloud backup / switching devices

- The account database (including third-party login passwords), AI conversations and the write audit log, and
  settings that hold API keys are **excluded from system cloud backup and device transfer**: a new phone will not
  receive them, so accounts must sign in again and API keys must be re-entered.
- Game data lives in public storage and is not part of app backup; copy `/ZyNova/.Minecraft/` when switching devices.

## Permissions

- "All files access" (Android 11+) is required, otherwise `/ZyNova` cannot be read or written and the
  launcher blocks on the startup page.
- Uninstalling does **not** delete game data under `/ZyNova`; accounts, settings and runtimes are removed.

## Multiplayer networking

Multiplayer modes contact third-party services, and only when that mode is used:

| Feature | Contacts | Notes |
|---|---|---|
| Terracotta | `terracotta.glavo.site` node list + public EasyTier nodes | Room data is exchanged only between the devices in the room |
| PCL multiplayer | `uptime.easytier.cn` public node list + public EasyTier nodes | Interops with PCL-CE / Scaffolding rooms |
| Hongshi multiplayer | `hongshi.site` node list and relay | The host registers its local Minecraft port with the relay; the public address is shared with guests |
| SakuraFrp | the SakuraFrp frp service | Uses your own SakuraFrp account and access key |

While playing, your IP / virtual network address is visible to players in the same room; do not share room codes on untrusted networks.

## Log upload

- Nothing is uploaded to a public log platform unless you tap "Share link" yourself;
- Check that the log contains no tokens, cookies or server passwords before uploading (the launcher
  redacts common key formats, but do not rely on it);
- Crash analysis happens on-device and uploads nothing.

## API keys

- The AI API key is stored in private app settings;
- The CurseForge API key is injected into the APK at build time (upstream design) and is never published in the repo docs;
- Never put any key into issues, screenshots or chat logs.
