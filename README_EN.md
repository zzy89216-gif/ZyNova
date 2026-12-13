<p align="center">
  <img src="docs/assets/readme/header.png" width="760" alt="ZyNova">
</p>

<p align="center">
  <b>A Minecraft: Java Edition launcher for Android</b><br>
  Built on ZalithLauncher2 · Unofficial · GPL-3.0
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest/download/ZyNova-28.6.1.apk"><img src="docs/assets/readme/download.png" width="760" alt="Download the latest stable APK (Android 8.0+)"></a>
</p>

<p align="center"><sub>
Current release <b>28.6.1</b> (stable) · Android 8.0+ · universal APK · <a href="https://github.com/zzy89216-gif/ZyNova/releases">All releases</a><br>
You need your own copy of Minecraft: Java Edition. Download ZyNova only from this repository's Releases or the official channels; APKs from other sources are not ZyNova.
</sub></p>

<p align="center">
  <a href="docs/en/README.md">Install guide</a> ·
  <a href="docs/en/README.md">User docs</a> ·
  <a href="meta/CHANGELOG.md">Changelog</a> ·
  <a href="https://discord.gg/dbHTAPYNYJ">Discord</a> ·
  <a href="https://x.com/ZyNovaProject">X</a> ·
  <a href="https://afdian.com/a/hizzy">Sponsor</a>
</p>

<p align="center"><sub>
Languages: <b>English</b> · <a href="README.md">简体中文</a> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a> · <a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="docs/assets/readme/preview.jpg" width="880" alt="ZyNova home screen: recent worlds, Minecraft news, launch button">
</p>

<p align="center">
  <img src="docs/assets/readme/preview-ai.jpg" width="880" alt="ZyNova AI agent: install games and mods, change settings, fix crashes">
</p>

<p align="center">
  <img src="docs/assets/readme/features.png" width="880" alt="53 AI tools · 5 renderers · one-tap install">
</p>

## What it does

- **AI agent**: DeepSeek by default, 53 tools — install games / modpacks / mods, change settings, read logs, launch, control music
- **One-tap install**: resources and modpacks install in one step, with required dependencies resolved and downloaded automatically
- **Renderers**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimental, arm64 only)
- **Content and multiplayer**: favourites with local archive, music player, recent worlds and custom cards; Terracotta / PCL / Hongshi / Sakura multiplayer (PCL and Hongshi are experimental)
- **Data and network**: game data in public storage, logs in `/ZyNova/logs`; mirrors are used on demand and fall back to the official source

## What's new in 28.6.1

**Security and stability fixes.**

- Account database and AI audit logs are no longer carried off-device by cloud backup
- The AI file tools' writable roots are narrowed and deletions now go to a recycle bin
- Audit and frpc logs are redacted
- The 2 MB guard for log uploads actually works
- The local authlib server binds to loopback only
- Web fetches re-validate every redirect
- Archive extraction has size and entry limits
- Fixed auth-server URLs having their path lower-cased, a misleading "refresh failed" error for incomplete third-party accounts, and the AI agent loop having no round cap

## Download and first launch

- The button at the top downloads the latest stable APK directly; older versions are available in [Releases](https://github.com/zzy89216-gif/ZyNova/releases).
- Install the APK directly (Android 8.0+) and follow the on-screen steps on first launch: region check, storage permission, three statements and age.

## Verify the APK

Release APKs are always signed with the same certificate. Check the certificate SHA-256 with `apksigner verify --print-certs ZyNova-<version>.apk` (or `keytool -printcert -jarfile` without the SDK):

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

If the fingerprint does not match, do not install it: download again from [Releases](https://github.com/zzy89216-gif/ZyNova/releases). If the release page provides SHA256SUMS, compare the APK SHA-256 as well.

## Docs

[Chinese user docs](docs/zh/README.md) · [English user docs](docs/en/README.md) · [CHANGELOG](meta/CHANGELOG.md) ｜ [Third-party notices](meta/THIRD_PARTY_NOTICES.md) ｜ [Security](SECURITY.md)

## Feedback

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Sponsor](https://afdian.com/a/hizzy)

## License

GPL-3.0; third-party components and their licenses are listed in [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md) (Terracotta multiplayer is AGPL-3.0 and is redistributed unmodified).

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>

