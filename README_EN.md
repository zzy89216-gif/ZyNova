<p align="center">
  <a href="https://zynova-launcher.pages.dev/">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/readme/header-dark.png">
    <img src="docs/assets/readme/header-light.png" width="520" alt="ZyNova">
  </picture>
  </a>
</p>

<p align="center">
  <b>A Minecraft: Java Edition launcher for Android</b><br>
  <sub>Built on ZalithLauncher2 · Unofficial · GPL-3.0 + Section 7 Additional Terms</sub>
</p>

<p align="center"><sub>🌐 Languages: <a href="README.md">简体中文</a> · <b>English</b> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/zh-Hant/README.md">繁體中文</a></sub></p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/stargazers"><img src="https://img.shields.io/github/stars/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=STARS&color=e3b341" alt="Stars"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest"><img src="https://img.shields.io/github/v/release/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=RELEASE&color=0969da" alt="Latest release"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/actions/workflows/build_apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/zzy89216-gif/ZyNova/build_apk.yml?branch=main&style=for-the-badge&logo=github&label=BUILD" alt="Build status"></a>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/issues"><img src="https://img.shields.io/github/issues/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=ISSUES&color=2da44e" alt="Open issues"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/pulls"><img src="https://img.shields.io/github/issues-pr/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=PULL%20REQUESTS&color=2da44e" alt="Open pull requests"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases"><img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/total?style=for-the-badge&logo=github&label=DOWNLOADS&color=2da44e" alt="GitHub downloads"></a>
  <a href="https://b23.tv/MZfxrsz"><img src="https://img.shields.io/badge/%E5%8A%A8%E6%80%81-BILIBILI-00A1D6?style=for-the-badge&logo=bilibili&logoColor=white" alt="Bilibili"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <a href="LICENSE"><img src="https://img.shields.io/badge/LICENSE-GPL--3.0-blue?style=for-the-badge" alt="License: GPL-3.0"></a>
</p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/"><img src="docs/assets/readme/banner-milestones.svg" width="1000" alt="6,000+ estimated total installs; 80% use ZyNova as main launcher"></a>
</p>

<p align="center"><sub>6,000+ is the maintainer's estimated total installs from distribution/download records across channels, not an exact count; 80% is from a 2026-12-27 survey of 300 users.</sub></p>

> 28.9.9 (versionCode 2899000) is the stable release; the main download is the 28.9.9 universal APK. Discord Rich Presence (experimental) is now in stable: idle on the home screen, playing in game, back to idle after exiting, icon included out of the box.

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.9/ZyNova-28.9.9.apk"><img src="docs/assets/readme/download.png" width="560" alt="Download the latest stable APK (Android 8.0+)"></a>
</p>

<p align="center"><sub>
Latest stable <b>28.9.9</b> · Android 8.0+ · universal APK (per-ABI packages in the Release assets) · <a href="https://github.com/zzy89216-gif/ZyNova/releases">All releases</a>
</sub></p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/">Website</a> ·
  <a href="docs/en/README.md">Install guide</a> ·
  <a href="meta/CHANGELOG.md">Changelog</a> ·
  <a href="https://discord.gg/dbHTApYNYJ">Discord</a> ·
  <a href="https://x.com/ZyNovaProject">X</a> ·
  <a href="https://afdian.com/a/hizzy">Sponsor</a> ·
  <a href="https://www.zalithlauncher.cn/">ZalithLauncher2</a>
</p>

<details>
<summary>Full comparison with ZalithLauncher2 (20 rows, including where upstream leads)</summary>

| Feature | ZyNova | ZalithLauncher2 (upstream) |
| --- | --- | --- |
| Positioning | Heavily modified fork with its own name, package, repo and releases; unofficial; GPL-3.0 + additional terms | Upstream original; GPL-3.0 + additional naming terms |
| AI assistant | 53 tools to check versions, install resources, change settings and analyze crashes; bring your own API key | No built-in AI agent |
| Mod dependencies | Quick install, favorites quick-download and AI install fetch required dependencies recursively; detail pages install only the selected file, dependencies are manual | Download dialog pre-checks required dependencies and installs them recursively |
| Resource sources | Modrinth / CurseForge / BBSMC experimental (hidden under All; select BBSMC as the source; source labelled; BBSMC cloud-drive packages open the cloud drive to download, then import locally; no recommendation or authorization implied) | Modrinth / CurseForge |
| Favorites & archives | Resource favorites + quick download; local archives with SHA-256 dedup | Resource favorites + quick download; no local archives |
| Renderers | 6: MobileGlues / Ironized Zink / GL4ES / LTW-Turbo (experimental) / Krypton Wrapper / MobileGL (experimental) | 7: Krypton Wrapper / GL4ES / Kopper Zink, etc.; renderer plugins supported |
| Vulkan drivers | Built-in Turnip / PanVK / PurpleVK | Built-in Turnip 24.3.4; others via driver plugins |
| Multiplayer | Terracotta and Sakura frp (stable); PCL and Redstone (experimental) | Terracotta only |
| Plugins | Renderer / driver / Native / FFmpeg plugins + general extensions (experimental): currently mainly entry cards and tiers, not truly wired into or replacing the host core; workshop has 0 entries; Starling is not built in | Renderer / driver / Native / FFmpeg plugins; no general extension workshop |
| Music | General player: MP3 / AAC / FLAC / OGG / Opus / WAV + LRC lyrics; no NBS support | Note Weaver note-block player, NBS only |
| Home screen & character | Glassmorphism, new/legacy home toggle, FCL animation presets, long-press character settings | Card-style home, draggable menu edge, PetLib rendering |
| Content management | Mods / resource packs / worlds / shaders / screenshots (legacy backend) | Same categories + unified content-manager backend |
| Crashes & logs | Heuristic crash-analysis hints + logs | Log parsing highlights + log sharing |
| First launch & compliance | Splash page, three declarations, age/region check, announcement system (experimental) | Welcome / unpack / agreement; no age check |
| System adaptation | High-refresh-rate request, per-brand game-space entry | High-refresh-rate request; no game-space entry |
| In-game menu | FPS + memory shown by default, music controls | FPS on and memory off by default, Note Weaver panel |
| Data directory | Public `/ZyNova/.Minecraft`, needs all-files access | App external directory by default, game directory optional |
| Java runtimes | Built-in 8 / 17 / 21 / 25 | Built-in 8 / 17 / 21 / 25, updated since 2.9 |
| Accounts & keys | Microsoft / offline / third-party + wardrobe; keys encrypted via Android Keystore | Microsoft / offline / third-party + wardrobe; tokens in a Room database |
| Docs & languages | 85 docs each in Chinese and English, 5 language intro pages, trilingual (zh/en/ja) website | README in Chinese / English / Traditional Chinese, translations via Weblate |

Pick by use: vanilla/modpacks — download the stable universal APK; heavy modding — quick install / favorites download; multiplayer — try Terracotta / Sakura first; tinkering — see the experimental features. Latest stable: 28.9.9.

</details>

<p align="center"><sub>Please refer to the actual product.</sub></p>

<p align="center"><sub>📜 <a href="LICENSE">GPL-3.0 + Section 7 Additional Terms</a> · <a href="TRADEMARK.md">Trademark</a> · Based on <a href="https://github.com/ZalithLauncher/ZalithLauncher2">ZalithLauncher2</a> · <a href="meta/THIRD_PARTY_NOTICES.md">Third-party notices</a></sub></p>

## Contributors

- [@zzy89216-gif](https://github.com/zzy89216-gif): maintainer.
- [@chalkyduke-dot](https://github.com/chalkyduke-dot): LWJGL 3.4.1 native library update (commits merged into main).
- [@Zynova-Dev](https://github.com/Zynova-Dev): historical development commits.
- [@MuseAiBot](https://github.com/MuseAiBot): AI agent commit identity (directed and verified by the maintainer before merging).

This list only includes people with merged records (merged PRs, published plugins, merged translations or docs). Bug reports from real devices and beta testing are thanked in release notes; sponsorship is thanked separately and does not buy a title.

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ Star History

<p align="center">
  <a href="https://www.star-history.com/?repos=zzy89216-gif%2FZyNova&type=date&legend=top-left">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=zzy89216-gif/ZyNova&type=date&theme=dark&legend=top-left" />
      <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=zzy89216-gif/ZyNova&type=date&legend=top-left" />
      <img src="https://api.star-history.com/chart?repos=zzy89216-gif/ZyNova&type=date&legend=top-left" width="720" alt="ZyNova Star History" />
    </picture>
  </a>
</p>

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
