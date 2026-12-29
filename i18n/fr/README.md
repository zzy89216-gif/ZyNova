<p align="center"><img src="https://img.shields.io/badge/%F0%9F%8E%89-6%2C000-gold?style=for-the-badge" alt="🎉 6,000"></p>

<h2 align="center">🎉 <b>ZyNova a dépassé les 6 000 installations cumulées — merci à chaque utilisateur.</b> 🎉</h2>

<p align="center"><b>User survey (300 people): 80% already use ZyNova as their main launcher.</b></p>

<p align="center"><sub>
<a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <b>Français</b>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Latest stable: 28.9.0** (universal APK, Android 8.0+) · [Download](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Stable-28.9.0-blue)](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk)

Un lanceur **Minecraft: Java Edition** pour Android, développé à partir des sources de ZalithLauncher2 et publié de façon indépendante.


## Téléchargement

- **Latest stable 28.9.0 universal APK (Android 8.0+)**: <https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk>

Android 8.0 ou plus ; installez l'APK directement et, au premier lancement, suivez les indications à l'écran.

## Fonctionnalités

- **AI Agent**: 53 tools — install games, change settings, read logs, launch. DeepSeek by default; bring your own API key.
- **Renderers**: MobileGlues (default) / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL (last three arm64 only), with automatic fallback by game version and device; Vulkan drivers Turnip / PanVK / PurpleVK.
- **Automatic required dependencies (quick paths)**: quick install from version management, favorites quick download and AI installs resolve and download required dependencies recursively; installing from a project page installs only the chosen file, with dependencies listed in the dialog to open and install manually. Prerequisite APIs are added by the install flow (the mod-API lock is on by default: then they cannot be searched, manually duplicated or deleted; turn it off in Settings → Advanced to manage them normally).
- **Content & multiplayer**: favourites, local archive, music player; Terracotta / PCL / Hongshi / Sakura multiplayer (PCL and Hongshi are experimental).
- **Home screen**: large character model with account and version cards (round launch button on the version card; long-press the version area to pick a version).
- **Extensions (expérimental)** : extensions en processus séparé, cartes et thèmes d’accueil ; l’activation exige un avertissement + une vérification par verrouillage d’écran ; les jetons de compte et clés API ne sont jamais fournis aux extensions. L’atelier est actuellement vide (0 entrée), le protocole n’est pas figé ; la version stable 28.9.0 inclut Plugin API v2, des cartes d’accès sur dix surfaces d’interface et des hooks de miroirs de téléchargement et d’arguments de lancement.
- **Data**: game data lives in the public `/ZyNova/.Minecraft` folder and survives uninstall; local archive copies live in the app-private folder with SHA-256 dedupe and are cleared on uninstall.
- **Completely free, no ads.**

## Vérifier l'APK

Les APK de release sont toujours signés par le même certificat ; vérifiez le SHA-256 du certificat avec `apksigner verify --print-certs ZyNova-<version>.apk` (ou `keytool -printcert -jarfile` sans SDK) :

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Si l'empreinte ne correspond pas, ne l'installez pas ; si la page de release fournit un fichier SHA256SUMS, comparez aussi le SHA-256 de l'APK.

## Documentation

[Documentation](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Soutien

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 📜 License

This project's code is licensed under **GPL-3.0 with Additional Terms under Section 7 (see LICENSE)** — see [LICENSE](../../LICENSE) for the full text.

**Additional terms** (adopted under [GPLv3 §7](https://www.gnu.org/licenses/gpl-3.0.html#section7)):

1. **Disclaimer (§7(a))**: the software is provided "as is" without warranty; you use it at your own risk, including risks to your accounts, saved games and device.
2. **Preserve notices (§7(b))**: redistribution must keep the copyright notices, license text and attributions; the legal notices in the app's About / Open source & compliance section and the original authors' attribution lines must not be removed.
3. **Modified versions (§7(c))**: must not include "zynovalauncher" or "ZNL" or a confusingly similar name; must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova （是zynova非官方修改版）; must not present themselves as the official version, must not connect to the official update source, and must change the package name and update address.
4. **No endorsement (§7(d))**: without permission, do not use the authors' names or the ZyNova name to endorse or promote a modified version or imply official cooperation.
5. **Trademark reserved (§7(e))**: rights in the "ZyNova" / "zynovalauncher" / "ZNL" names and icon are reserved; no trademark rights are granted; modified versions must change the icon. See [TRADEMARK.md](../../TRADEMARK.md) — note several unrelated products/companies in other fields also use the name "ZyNova"; this project is not affiliated with them and claims no worldwide exclusive rights.
6. **Indemnification (§7(f))**: if you offer your own warranty or assume liability when redistributing, you bear it yourself and indemnify the original authors.

The Additional Terms apply only to this project's original material; upstream ZalithLauncher2 and third-party components remain under their own licenses.



**Referenced open-source projects**

- Based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (GPL-3.0); portions originating from upstream remain available under GPL-3.0 from their original sources.
- Third-party components and their licenses: [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) (including Terracotta: AGPL-3.0).

## Contributors

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ Historique des étoiles et téléchargements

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

**ZyNova — Context First. Less Steps.**
