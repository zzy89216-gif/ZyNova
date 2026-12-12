<p align="center"><sub>
<a href="README.md">简体中文</a> · <b>English</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a><br>
<a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="docs/assets/icon.png" width="120" alt="ZyNova"></p>

# ZyNova

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.9-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.9)

**A Minecraft: Java Edition launcher for Android built on ZalithLauncher2 (unofficial, GPL-3.0); currently 28.5.9, a pre-release.**

**What's new**: fixed the launcher crashing on launch on Android 8–10; tapping **Launch game** while the game is running in the background now returns to the existing session (a **Return to game** chip appears in the top bar); the in-game **Multiplayer** entry now opens a full-screen page inside the game and closing it returns to the game in one step; **Control layouts** is now a first-level Settings sidebar entry; the About page no longer shows a mascot. Also synced a batch of upstream fixes: download timeouts, offline skin UUID, Java runtime fallback, renderer library name and EGL constants. The in-game multiplayer page is larger and no longer gets stuck on a stale "Exit" screen; **Return to game** moved next to the **Home** capsule and shows on every page; the page adds **PCL multiplayer** and **Hongshi multiplayer** (experimental).

## Download

- Get the APK from [Releases](https://github.com/zzy89216-gif/ZyNova/releases) (Android 8.0+); install it directly and follow the on-screen steps on first launch (region check, storage permission, three statements and age).

## What it does

- **AI agent**: DeepSeek by default, 53 tools — install games / modpacks / mods, change settings, read logs, launch, control music
- **One-tap install**: resources and modpacks install in one step, with required dependencies resolved and downloaded automatically
- **Renderers**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimental, arm64 only)
- **Content and multiplayer**: favourites with local archive, music player, recent worlds and custom cards; Terracotta / PCL / Hongshi / Sakura multiplayer (PCL and Hongshi are experimental)
- **Data and network**: game data in public storage, logs in `/ZyNova/logs`; mirrors are used on demand and fall back to the official source

## Verify the APK

Release APKs are always signed with the same certificate. Check the certificate SHA-256 with `apksigner verify --print-certs ZyNova-<version>.apk` (or `keytool -printcert -jarfile` without the SDK):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

If the fingerprint does not match, do not install it: download again from [Releases](https://github.com/zzy89216-gif/ZyNova/releases). If the release page provides SHA256SUMS, compare the APK SHA-256 as well.

## Docs

[Chinese user docs](docs/zh/README.md) · [English user docs](docs/en/README.md) · [CHANGELOG](meta/CHANGELOG.md) ｜ [Third-party notices](meta/THIRD_PARTY_NOTICES.md)

## Feedback

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Sponsor](https://afdian.com/a/hizzy)

## License

GPL-3.0; third-party components and their licenses are listed in [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md) (Terracotta multiplayer is AGPL-3.0 and is redistributed unmodified).

**ZyNova — Context First. Less Steps.**
