<p align="center"><sub>
<a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <b>Deutsch</b> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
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

Ein Launcher für **Minecraft: Java Edition** unter Android, unabhängig gepflegt auf Basis des ZalithLauncher2-Quellcodes. Kein offizieller Build.


## Download

- **Latest stable 28.8.0 universal APK (Android 8.0+)**: <https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk>
- Test build 28.8.4 (pre-release): <https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.4>

Android 8.0 oder neuer; APK direkt installieren und beim ersten Start den Anweisungen auf dem Bildschirm folgen.

## Funktionen

- **KI-Agent**: standardmäßig DeepSeek — installiert Spiel, Modpacks und Mods, ändert Einstellungen, liest Logs, startet das Spiel
- **Renderer**: MobileGlues / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL
- **Ressourcen-Kern**: Suche bei Modrinth / CurseForge, Abhängigkeiten auflösen, herunterladen, prüfen, installieren
- **Favoriten & Archiv**: Online-Favoriten plus privates Archiv mit SHA-256-Deduplizierung
- **Fabric-API-Schutz**: Fabric API / Quilted Fabric API / Legacy Fabric API kommen nur über den Installationsablauf — kein Duplikat, nicht auffindbar, nicht löschbar
- **Plugins (experimentell, seit der stabilen Version 28.8.0）**: separat installierte Erweiterungs-Apps im eigenen Prozess — Startseiten-Karten, Themenfarben, eigene Seite und Launcher-Ereignisse; Aktivierung nur mit Warnung + Sperrbildschirm-Verifizierung, niemals Zugriff auf Konto-Token oder API-Schlüssel. Die Schnittstelle ist nicht eingefroren und kann sich ändern; Plugins von Drittanbietern nur mit Vorsicht aktivieren.

## APK prüfen

Release-APKs sind immer mit demselben Zertifikat signiert; prüfe die SHA-256 des Zertifikats mit `apksigner verify --print-certs ZyNova-<Version>.apk` (ohne SDK mit `keytool -printcert -jarfile`):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Stimmt der Fingerabdruck nicht, nicht installieren; bietet die Release-Seite eine SHA256SUMS-Datei, lässt sich die SHA-256 des APK damit zusätzlich abgleichen.

## Dokumentation

[Dokumentation](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Unterstützung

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
