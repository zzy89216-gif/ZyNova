<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <b>Roman Urdu</b> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/web/ur-Latn/">Web version</a></sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.6.1** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.6.1-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.6.1)

Android ke liye **Minecraft: Java Edition** launcher. ZalithLauncher2 ke code se mustaqil tor par banaya aur release kiya jata hai; ye official build nahi hai.

**28.6.1 update**: home page import ab "card import" ban gaya hai: "Settings → Basic settings → Home → News cards manage" mein local file ya link se import karein, naya card news section ke sab se oopar fix ho jata hai. Home type ab sirf "Blank / Card home" do hain, aur purana local / web home content khud-ba-khud ek imported card mein migrate ho jata hai.

## Download

- <https://github.com/zzy89216-gif/ZyNova/releases> (hamesha latest)

Android 8.0 ya us se naya; APK seedha install karein aur pehli baar kholne par screen ki hidayat par chalein.

## Kya kar sakta hai

- **AI Agent**: default DeepSeek — game, modpacks aur mods install karta hai, settings badalta hai, logs parhta hai, game launch karta hai
- **Renderers**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimental)
- **Resource core**: Modrinth / CurseForge search, dependency resolution, download, verify, install
- **Favourites aur archive**: online favourites + private archive, SHA-256 dedupe
- **Fabric API guard**: sirf install flow se add hoti hain — duplicate, search ya delete nahi ho sakti

## Install package ki tasdeeq

Release APK hamesha ek hi certificate se sign hote hain; certificate ka SHA-256 `apksigner verify --print-certs ZyNova-<version>.apk` (SDK na ho to `keytool -printcert -jarfile`) se check karein:

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Fingerprint match na kare to install na karein; agar release page par SHA256SUMS ho to APK ka SHA-256 bhi milaa lein.

## Documentation

[Documentation](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Support

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## Licence

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
