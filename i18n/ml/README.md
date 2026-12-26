<p align="center"><sub>
<a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <b>മലയാളം</b> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Latest stable: 28.8.0** (universal APK, Android 8.0+) · [Download](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk)
> 🧪 **Test build: 28.8.6** (pre-release; per-ABI packages in Release assets) · [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.6)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Stable-28.8.0-blue)](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk)

Android-നുള്ള **Minecraft: Java Edition** ലോഞ്ചർ. ZalithLauncher2-ന്റെ കോഡിൽ നിന്ന് സ്വതന്ത്രമായി വികസിപ്പിച്ച് പ്രസിദ്ധീകരിക്കുന്നു; ഇത് ഔദ്യോഗിക ബിൽഡ് അല്ല.


## ഡൗൺലോഡ്

- **Latest stable 28.8.0 universal APK (Android 8.0+)**: <https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk>
- Test build 28.8.6 (pre-release): <https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.6>

Android 8.0 അല്ലെങ്കിൽ അതിനുമുകളിൽ; APK നേരിട്ട് ഇൻസ്റ്റാൾ ചെയ്യുക, ആദ്യ തുടക്കത്തിൽ സ്ക്രീനിലെ നിർദ്ദേശങ്ങൾ പിന്തുടരുക.

## എന്തു ചെയ്യും

- **AI Agent**: 53 tools — install games, change settings, read logs, launch. DeepSeek by default; bring your own API key.
- **Renderers**: MobileGlues (default) / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL (last three arm64 only), with automatic fallback by game version and device; Vulkan drivers Turnip / PanVK / PurpleVK.
- **Automatic required dependencies**: installing mods and other resources resolves and downloads required dependencies automatically; quick download into an instance is available when entered from version management, other entries pick a version and instance first. Prerequisite APIs are added by the install flow (the mod-API lock is on by default: then they cannot be searched, manually duplicated or deleted; turn it off in Settings → Advanced to manage them normally).
- **Content & multiplayer**: favourites, local archive, music player; Terracotta / PCL / Hongshi / Sakura multiplayer (PCL and Hongshi are experimental).
- **Home screen**: large character model with account and version cards (stable 28.8.0 uses a full-width launch button; test builds from 28.8.3 use a round launch button).
- **Plugins (experimental)**: separate-process extensions, home cards and themes; activation needs warning + lock-screen verification; account tokens and API keys are never provided to plugins. Workshop currently has 1 listing (Starling Rust), protocol not frozen; test builds add plugin entry cards plus download-mirror and launch-argument hooks.
- **Data**: game data lives in the public `/ZyNova/.Minecraft` folder and survives uninstall; local archive copies live in the app-private folder with SHA-256 dedupe and are cleared on uninstall.
- **Completely free, no ads.**

## ഇൻസ്റ്റാൾ പാക്കേജ് പരിശോധന

Release APK-കൾ എപ്പോഴും ഒരേ സർട്ടിഫിക്കറ്റ് കൊണ്ടാണ് ഒപ്പിടുന്നത്; `apksigner verify --print-certs ZyNova-<പതിപ്പ്>.apk` (SDK ഇല്ലെങ്കിൽ `keytool -printcert -jarfile`) ഉപയോഗിച്ച് സർട്ടിഫിക്കറ്റിന്റെ SHA-256 പരിശോധിക്കുക:

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

ഫിംഗർപ്രിന്റ് ഒത്തില്ലെങ്കിൽ ഇൻസ്റ്റാൾ ചെയ്യരുത്; റിലീസ് പേജിൽ SHA256SUMS ഉണ്ടെങ്കിൽ APK-യുടെ SHA-256-ഉം താരതമ്യം ചെയ്യാം.

## ഡോക്യുമെന്റേഷൻ

[ഡോക്യുമെന്റേഷൻ](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## പിന്തുണ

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
