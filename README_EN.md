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
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.1/ZyNova-28.8.1.apk"><img src="docs/assets/readme/download.png" width="680" alt="Download the latest stable APK (Android 8.0+)"></a>
</p>

<p align="center"><sub>
Latest stable <b>28.8.1</b> · Android 8.0+ · universal APK (per-ABI packages in the Release assets) · <a href="https://github.com/zzy89216-gif/ZyNova/releases">All releases</a>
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
  <img src="docs/assets/readme/features.png" width="860" alt="53 AI tools · 6 renderers · one-tap install">
</p>

## What it does

- **AI agent**: 53 tools — install games, change settings, read logs and launch, in one sentence. Bring your own API key; see the [AI tools docs](docs/en/ai-tools.md).
- **One-tap install**: games, modpacks and mods in one step, required dependencies resolved automatically.
- **Renderers**: MobileGlues / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL, the latter three arm64 only; launch falls back automatically by game version and device capability; built-in Vulkan drivers Turnip / PanVK / PurpleVK. See the [renderer docs](docs/en/renderers.md).
- **Starling (third-party)**: on the download page next to Minecraft 26.3 — a Rust rewrite of Java Edition that plays 26.3 only. Built into the arm64 package: tap to play inside ZyNova with no separate install, your Microsoft account syncs automatically, and worlds, key bindings and touch controls are its own. Not in the universal package. See the [Starling docs](docs/en/starling.md). Based on [Starling](https://github.com/starling-client/starling); ZyNova is completely free with no ads.
- **System integration**: high refresh rate requests and one-tap game-space entries for major brands.
- **Content and multiplayer**: favourites, local archive and a music player; Terracotta / PCL / Hongshi / Sakura multiplayer.
- **Plugins (experimental)**: separate-process extensions that can customize the home screen; enabling needs warning + lock-screen verification, and plugins never see account tokens or API keys. The workshop currently lists 0 plugins and the protocol is not frozen. See the [plugin docs](plugins/README.md).
- **Home screen**: new large player model on the right (fully shown, never cropped) with account and version cards with a round launch button on the right of the version card, matching the Zalith Launcher 2 home layout (the only launch entry); long-press the model for animation and sound settings, with a new/old switch in Settings.
- **Data and network**: game data in public storage, logs in `/ZyNova/logs`; mirrors on demand.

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

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
