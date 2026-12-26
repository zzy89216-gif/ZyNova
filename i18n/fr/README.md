<p align="center"><sub>
<a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <b>Français</b>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Latest stable: 28.8.0** (universal APK, Android 8.0+) · [Download](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk)
> 🧪 **Test build: 28.8.4** (pre-release; per-ABI packages in Release assets) · [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.4)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Stable-28.8.0-blue)](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk)

Un lanceur **Minecraft: Java Edition** pour Android, développé à partir des sources de ZalithLauncher2 et publié de façon indépendante.


## Téléchargement

- **Latest stable 28.8.0 universal APK (Android 8.0+)**: <https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk>
- Test build 28.8.4 (pre-release): <https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.4>

Android 8.0 ou plus ; installez l'APK directement et, au premier lancement, suivez les indications à l'écran.

## Fonctionnalités

- **Agent IA** : DeepSeek par défaut — installe le jeu, les modpacks et les mods, modifie les réglages, lit les logs, lance le jeu
- **Moteurs de rendu** : MobileGlues / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL
- **Cœur de ressources** : recherche Modrinth / CurseForge, résolution des dépendances, téléchargement, vérification, installation
- **Favoris et archives** : favoris en ligne + archive privée, déduplication SHA-256
- **Garde-fou de l'API Fabric** : Fabric API / Quilted Fabric API / Legacy Fabric API sont ajoutés par l'installation — impossible de les dupliquer, de les chercher ou de les supprimer
- **Plugins (expérimental, depuis la version stable 28.8.0）** : applications d'extension installées séparément dans leur propre processus — cartes d'accueil, couleurs de thème, page propre et événements du lanceur ; l'activation exige un avertissement + la vérification de l'écran de verrouillage, sans jamais accéder aux jetons de compte ni aux clés API. L'interface n'est pas figée et peut changer ; activez les plugins tiers avec prudence.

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

**ZyNova — Context First. Less Steps.**
