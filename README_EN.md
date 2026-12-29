<p align="center"><img src="https://img.shields.io/badge/%F0%9F%8E%89-6%2C000-gold?style=for-the-badge" alt="🎉 6,000"></p>

<h2 align="center">🎉 <b>ZyNova has passed 6,000 total installs — thank you to every user.</b> 🎉</h2>

<p align="center"><b>User survey (300 people): 80% already use ZyNova as their main launcher.</b></p>

<p align="center"><sub>
Languages: <a href="README.md">简体中文</a> · <b>English</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a> · <a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <a href="https://zzy89216-gif.github.io/ZyNova/">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/readme/header-dark.png">
    <img src="docs/assets/readme/header-light.png" width="600" alt="ZyNova">
  </picture>
  </a>
</p>

<p align="center">
  <b>A Minecraft: Java Edition launcher for Android</b><br>
  <sub>Built on ZalithLauncher2 · Unofficial · GPL-3.0 + Section 7 Additional Terms</sub>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk"><img src="docs/assets/readme/download.png" width="680" alt="Download the latest stable APK (Android 8.0+)"></a>
</p>

<p align="center"><sub>
Latest stable <b>28.9.0</b> · Android 8.0+ · universal APK (per-ABI packages in the Release assets) · <a href="https://github.com/zzy89216-gif/ZyNova/releases">All releases</a>
</sub></p>

<p align="center">
  <a href="https://zzy89216-gif.github.io/ZyNova/">Website</a> ·
  <a href="docs/en/README.md">Install guide</a> ·
  <a href="docs/en/README.md">User docs</a> ·
  <a href="meta/CHANGELOG.md">Changelog</a> ·
  <a href="https://discord.gg/dbHTApYNYJ">Discord</a> ·
  <a href="https://x.com/ZyNovaProject">X</a> ·
  <a href="https://afdian.com/a/hizzy">Sponsor</a> ·
  <a href="https://www.zalithlauncher.cn/">ZalithLauncher2</a>
</p>

<table align="center">
  <tr>
    <td align="center"><img src="docs/assets/readme/preview.jpg" width="380" alt="ZyNova home screen"><br><sub>Home screen</sub></td>
    <td align="center"><img src="docs/assets/readme/preview-ai.jpg" width="380" alt="ZyNova AI agent"><br><sub>AI agent</sub></td>
  </tr>
</table>

<p align="center">
  <img src="docs/assets/readme/features.png" width="860" alt="53 AI tools · 6 renderers · automatic dependencies on quick install">
</p>


## Full comparison: every gap vs ZalithLauncher2

| | ZyNova | ZalithLauncher2 (upstream) |
|---|---|---|
| Positioning | Deeply modified fork with its own name, package, repository and releases; unofficial. GPL-3.0 + additional terms | The upstream original. GPL-3.0 + additional naming terms |
| AI assistant | 53 tools for versions, resources, settings and crash analysis; bring your own API key, billed by your provider | No built-in AI agent |
| Mod dependencies | Quick install (entered from version management), favorites quick download and AI installs resolve required dependencies recursively; installing from a project page installs only the chosen file, dependencies are listed in the dialog to open and install manually | The normal download dialog pre-checks required dependencies (already-installed ones unchecked), optional ones unchecked, and installs them recursively with the main resource; quick download also brings required dependencies automatically |
| Favorites & archive | Resource favorites + quick download (only when entered from version management); local archive imports into private storage with SHA-256 dedupe | Resource favorites + quick download; no local archive |
| Renderers | 6: MobileGlues / Ironized Zink / GL4ES / LTW-Turbo (experimental, arm64) / Krypton Wrapper (arm64) / MobileGL (experimental, arm64); launch falls back by game version and device | 7: Krypton Wrapper / GL4ES / Kopper Zink / MobileGlues / VirGL / Freedreno (Adreno) / Panfrost (Mali), plus renderer plugins |
| Vulkan drivers | Turnip / PanVK / PurpleVK built in, falls back to the system driver on GPU mismatch | Turnip 24.3.4 built in; PanVK and others via FCL driver plugins, system driver selectable |
| Multiplayer | Terracotta and Sakura frp (stable); PCL and Redstone multiplayer (experimental) | Terracotta |
| Plugins | Renderer / driver / native / FFmpeg plugins + general extension plugins (experimental, workshop currently has 0 listings, warning + password check on enable) | Renderer / driver / native / FFmpeg plugins; no general extension workshop |
| Music | General player: MP3 / AAC / FLAC / OGG / Opus / WAV + LRC lyrics, controllable in game; no NBS | Note Weaver note-block player, NBS files only; no general music player |
| Home & player model | Glass UI, new/old home switch, FCL animation presets and easter eggs, long-press model settings | Card home screen, draggable action menu, PetLib GPU player rendering |
| Content management | Mods / resource packs / saves / shaders / screenshots (older backend) | Same categories + unified content-manager backend (remembers sorting, small actions do not fully refresh) |
| Crashes & logs | Heuristic crash analysis (missing dependencies / mods / Java / memory / renderer) + logs | Log parsing/highlighting + log sharing; no crash analyzer |
| First run & compliance | Splash screen, three notices, age/region checks, announcement system (experimental) | Welcome / unpack / agreement consent (official builds), onboarding guide; no age verification or announcements |
| System adaptation | High-refresh-rate request, OEM game-space entries | High-refresh-rate request; no game-space entries |
| In-game menu | FPS + memory overlay on by default, music controls | FPS on by default, memory off by default, Note Weaver panel |
| Data directory | Public `/ZyNova/.Minecraft`, needs all-files access, game data kept on uninstall | App external files directory by default, game directory selectable |
| Java runtimes | Built-in 8 / 17 / 21 / 25 (upstream 2.9 built-in JRE update batch not synced) | Built-in 8 / 17 / 21 / 25, built-in versions updated from 2.9 |
| Accounts & secrets | Microsoft / offline / third-party accounts + wardrobe; account, AI and Sakura secrets field-encrypted with Android Keystore | Microsoft / offline / third-party accounts + wardrobe; account tokens in a Room database (no field encryption) |
| Docs & languages | 85 user-doc pages each in Chinese and English, intro pages in 23 languages; website in Chinese, English and Japanese; app languages same as upstream | README in Chinese / English / Traditional Chinese, app translations via Weblate |

**Pick by use case**: vanilla/modpacks → stable universal APK, defaults are fine; lots of mods → quick install / favorites quick download from version management (required dependencies included); multiplayer → try Terracotta/Sakura first; tinkering → then look at experimental features. Latest stable is **28.9.0** (player model, account and version cards on the right, round launch button on the version card, long-press the version area to pick a version). Main downloads here and on the website are the stable universal APK.

**AI cost and privacy, plainly**: you supply and enter your own API key; the launcher provides none and charges nothing. Usage is billed by your chosen provider to your account, depending on model and usage; not using AI costs nothing. When used, your conversation and tool results (e.g. relevant settings, log excerpts) are sent to the model provider you configured; conversations and audit logs are redacted before hitting disk, and account tokens / API keys are never provided to plugins. If that bothers you, leave AI off — everything else still works.

## What it does (stable features)

- **AI agent**: 53 tools — install games, change settings, read logs and launch, in one sentence. Bring your own API key; see the [AI tools docs](docs/en/ai-tools.md).
- **Automatic required dependencies (quick paths)**: quick install from version management, favorites quick download and AI installs resolve and download required dependencies recursively; installing from a project page installs only the chosen file, with dependencies listed in the dialog to open and install manually.
- **Renderers**: MobileGlues / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL, the latter three arm64 only; launch falls back automatically by game version and device capability; built-in Vulkan drivers Turnip / PanVK / PurpleVK. See the [renderer docs](docs/en/renderers.md).
- **System integration**: high refresh rate requests and one-tap game-space entries for major brands.
- **Content and multiplayer**: favourites, local archive and a music player; Terracotta / Sakura multiplayer.
- **Home screen**: new large player model on the right (fully shown, never cropped) with account and version cards and a round launch button on the version card (launch area matching Zalith Launcher 2; long-press the version area to pick a version); long-press the model for animation and sound settings, with a new/old switch in Settings.
- **Data and network**: game data in public storage, logs in `/ZyNova/logs`; mirrors on demand.

> ⚠️ **Experimental (separate from the stable features above; keep expectations low)**: PCL / Hongshi multiplayer, the plugin system (separate-process extensions; enabling needs warning + lock-screen verification; account tokens and API keys are never provided to plugins; workshop currently lists 0 plugins (the Starling Rust plugin was removed and its repository deleted); protocol not frozen — see [plugin docs](plugins/README.md)), and the LTW-Turbo / MobileGL renderers. These may be unstable or change between versions; back up important saves first.

## Verify the APK

Release APKs are always signed with the same certificate. Check the SHA-256 with `apksigner verify --print-certs ZyNova-<version>.apk` (or `keytool -printcert -jarfile` without the SDK):

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

If the fingerprint does not match, do not install it; download again from [Releases](https://github.com/zzy89216-gif/ZyNova/releases).

## 📜 License

This project's code is licensed under **GPL-3.0 with Additional Terms under Section 7 (see LICENSE)** — see [LICENSE](LICENSE) for the full text.

**Additional terms** (GPLv3 Section 7): disclaimer, preserve notices, modified-version naming and labeling, no endorsement, trademark reserved, and indemnification. Full text and scope: [LICENSE](LICENSE) and [TRADEMARK.md](TRADEMARK.md).

**Referenced open-source projects**

- Based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (GPL-3.0); portions originating from upstream remain available under GPL-3.0 from their original sources.
- Third-party components and their licenses: [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md) (including Terracotta: AGPL-3.0).

## Contributors

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ Star History & Downloads

<p align="center">
  <a href="https://www.star-history.com/#zzy89216-gif/ZyNova&Date">
    <img src="https://api.star-history.com/svg?repos=zzy89216-gif/ZyNova&type=Date" alt="ZyNova Star History" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases">
    <img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/total?style=for-the-badge&label=Downloads" alt="GitHub Downloads" />
  </a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest">
    <img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/latest/total?style=for-the-badge&label=Latest%20Release%20Downloads" alt="Latest Release Downloads" />
  </a>
  <a href="https://github.com/zzy89216-gif/ZyNova/stargazers">
    <img src="https://img.shields.io/github/stars/zzy89216-gif/ZyNova?style=for-the-badge" alt="GitHub Stars" />
  </a>
</p>

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
