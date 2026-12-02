<p align="center"><sub>
<a href="README.md">简体中文</a> · <b>English</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a><br>
<a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="docs/assets/icon.png" width="120" alt="ZyNova"></p>

# ZyNova

**A Minecraft: Java Edition launcher for Android** · maintained independently from ZalithLauncher2 · GPL-3.0

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

One rule: **fewer taps**. Decide for the user, ask only when it cannot; installing the game, mods and dependencies, and reading crash logs are handled by the AI where possible.

## Quick start

1. Download the APK from [Releases](https://github.com/zzy89216-gif/ZyNova/releases) (Android 8.0+).
2. First launch: region check → **allow "All files access"** → scroll each of the three documents to the end and tick it → pick an age group.
3. Sign in (Microsoft / LittleSkin / offline) → pick a version or let the AI install one → launch.

Game data lives in `/storage/emulated/0/ZyNova/.Minecraft`; existing users go through a one-time migration on upgrade (tap "Next" when it finishes).

## What it does

| | |
|---|---|
| **AI agent** | DeepSeek by default, 53 tools: install games / modpacks / mods, change settings, read logs, launch, control music |
| **One-tap install** | Resources and modpacks install in one step; required dependencies are resolved and downloaded automatically |
| **Renderers** | Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimental, arm64 only) |
| **Content and multiplayer** | Favourites with local archive, music player, recent worlds and custom home cards; Terracotta / Sakura multiplayer |
| **Data and network** | Game data in public storage, logs in `/ZyNova/logs`; mirrors are used on demand and fall back to the official source |

## Verify the APK

Release APKs are always signed with the same certificate. Check the certificate SHA-256 with `apksigner verify --print-certs ZyNova-<version>.apk` (or `keytool -printcert -jarfile` without the SDK):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

If it does not match, do not install it: download again from [Releases](https://github.com/zzy89216-gif/ZyNova/releases). The certificate is the upstream public default key, so it only proves the package was not re-signed by someone else; always download from this repository's Releases.

## Version and docs

Since 28.5.0, Minecraft 26.4 builds start normally, a "Mod API lock" switch is available, and upstream fixes plus key-layout compatibility are included; see [CHANGELOG.md](meta/CHANGELOG.md).

User documentation [中文](docs/zh/README.md) · [English](docs/en/README.md) ｜ Development and releases [AGENTS.md](AGENTS.md) · [Repository map](meta/REPO_MAP.md) ｜ [Third-party notices](meta/THIRD_PARTY_NOTICES.md) ｜ [License](docs/en/licenses.md)

## Feedback and license

Feedback: [Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) ｜ Email <ZyNovaLauncher@outlook.com> ｜ Sponsor <https://afdian.com/a/hizzy>

GPL-3.0; third-party components and their boundaries are listed in [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md) (Terracotta multiplayer is AGPL-3.0 and is redistributed unmodified).

**ZyNova — Context First. Less Steps.**
