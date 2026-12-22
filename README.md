<p align="center"><sub>
Languages: <b>English</b> · <a href="README_ZH.md">简体中文</a> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a> · <a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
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
  <sub>Built on ZalithLauncher2 · Unofficial · GPL-3.0 + NO CLAUDE</sub>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest/download/ZyNova-28.7.2.apk"><img src="docs/assets/readme/download.png" width="680" alt="Download the latest stable APK (Android 8.0+)"></a>
</p>

<p align="center"><sub>
Current release <b>28.7.2</b> · Android 8.0+ · universal APK · <a href="https://github.com/zzy89216-gif/ZyNova/releases">All releases</a>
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
  <img src="docs/assets/readme/features.png" width="860" alt="53 AI tools · 5 renderers · one-tap install">
</p>

## What it does

- **AI agent**: DeepSeek by default, 53 tools — install games / modpacks / mods, change settings, read logs, launch, control music
- **One-tap install**: resources and modpacks install in one step, with required dependencies resolved and downloaded automatically
- **Renderers**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimental, arm64 only)
- **System integration**: high refresh rate requests (90 / 120 / 144Hz) and one-tap entries for
  vivo / iQOO Game Cube, Xiaomi Game Turbo, OPPO / OnePlus / realme Game Space, Huawei / Honor Game Assistant,
  Samsung Game Booster, RedMagic / nubia Game Space and ASUS ROG Armoury Crate
- **Content and multiplayer**: favourites with local archive, music player, recent worlds and custom cards; Terracotta / PCL / Hongshi / Sakura multiplayer (PCL and Hongshi are experimental)
- **Data and network**: game data in public storage, logs in `/ZyNova/logs`; mirrors are used on demand and fall back to the official source

## Verify the APK

Release APKs are always signed with the same certificate. Check the SHA-256 with `apksigner verify --print-certs ZyNova-<version>.apk` (or `keytool -printcert -jarfile` without the SDK):

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

If the fingerprint does not match, do not install it; download again from [Releases](https://github.com/zzy89216-gif/ZyNova/releases).

## License

GPL-3.0 + NO CLAUDE (GPLNC-1.0); third-party components and their licenses are listed in [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md).

**GPL-3.0 + NO CLAUDE (GPLNC-1.0):** everyone except Anthropic may use this project under GPL-3.0. Anthropic, its affiliates, personnel, and automated systems (including Claude and Claude Code) receive no rights and may not crawl, train on, fine-tune, distill from, or evaluate this code. Modified versions must not use the name "zynovalauncher" or "ZNL" or a confusingly similar name, and must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova. See [LICENSE](LICENSE). This is not an OSI-approved open source license; its legal effect is untested.

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
