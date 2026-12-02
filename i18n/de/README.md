<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <b>Deutsch</b> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="../../docs/assets/icon.png" width="160" alt="ZyNova">
</p>

# ZyNova

> 📌 **Current release: 28.5.0** · [Changelog](../../meta/CHANGELOG.md) · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

---

Ein Launcher für **Minecraft: Java Edition** unter Android, unabhängig gepflegt auf Basis des ZalithLauncher2-Quellcodes. Kein offizieller Build.

Das Prinzip: **weniger tippen**. Erst entscheiden, dann fragen — und nur dort fragen, wo sich nichts entscheiden lässt. Installation, Mod-Abhängigkeiten und Absturz-Logs übernimmt der KI-Agent.

## ✨ Aktuelle Änderungen

**28.5.0** (Neueste) – wichtigste Änderungen:

- **Absturz bei 26.4 behoben**: Der Absturz der Minecraft-26.4-Reihe direkt nach dem Start über den Vulkan-Renderpfad ist behoben: Die mitgelieferte native shaderc-Bibliothek passte nicht zu LWJGL 3.4.1 und wurde durch einen passenden Build ersetzt; Geräte, die diese Komponente bereits installiert haben, entpacken sie nach dem Update einmal erneut (etwa 15 MB). Ältere Versionen mit LWJGL 3.3.3 sind nicht betroffen.
- **Schalter „Mod-API-Sperre“**: ganz unten unter Einstellungen → Erweiterte Einstellungen, standardmäßig an. Ist er aus, werden die erforderlichen APIs für Fabric / Quilt / Legacy Fabric nicht mehr automatisch ergänzt; die Installationsseite setzt weiterhin standardmäßig die neueste erforderliche API, du kannst das Häkchen aber selbst entfernen; erforderliche APIs lassen sich wie gewöhnliche Mods suchen, manuell installieren, löschen oder deaktivieren.
- **Upstream-Sync**: Behoben wurden die wiederholte Update-Meldung für dieselbe Mod-Version, die verschobene Anzeige der Spielzeit in Spielständen, der schwebende Ball, der nach einer Fenstergrößenänderung aus dem Bild läuft, ein Nullzeiger in der Regelprüfung, die fälschliche Einstufung von JRE-25-Komponenten als neu zu entpacken und fehlendes Styling im Text bei fehlgeschlagenem Mod-Laden; der integrierte Turnip-Treiber zeigt jetzt seine tatsächliche Version Turnip 24.3.4.
- **Sicherheit**: Base64-Intrinsics sind auf den betroffenen x86_64-Laufzeitumgebungen deaktiviert (arm64-Geräte sind nicht betroffen).
- **Tastenbelegung und Steuerungslayouts**: gleiches Format wie upstream (editorVersion 12), Layoutdateien aus beiden Richtungen lassen sich gegenseitig importieren; übernommen wurden die Upstream-Korrekturen für atomares Schreiben beim Speichern von Layouts, die Zeigerbehandlung nach Änderungen der Bildschirmgröße, die Mindestgröße beim Ziehen des Joysticks und die standardmäßige Ctrl-Sperre neuer Joysticks; das integrierte Standardlayout entspricht jetzt der aktuellen Upstream-Version.
- Die Optik bleibt wie in 28.4.0.

**28.4.0** (stabile Version) – wichtigste Änderungen:

- Überarbeitete Startseite: letzte Welten + vollständige Weltliste + individueller Startseiten-Feed.
- Seite „Personalisierung“ entfernt, Titel der Renderer-Details korrigiert, Discord-Link aktualisiert.
- Beim Löschen einer Version wird jetzt ein bestimmter Fortschritt im Vollbild angezeigt.
- Alte, nach Version gruppierte Weltkarten aus der Mitte der Startseite entfernt (#100).
- Fehlerhafte Leerzustands-Erkennung behoben: Wenn alle Versionen ausgeblendet sind, wird kein Download mehr vorgeschlagen.
- Änderungen aus 28.3.2 zurückgenommen, die einige Seiten zur Ressourcenverwaltung zum Absturz brachten (Listen-Cache / globaler Icon-Cache / asynchrones Laden von Plugins); nur die Vollbild-Korrektur beim Löschen einer Version bleibt.

> Die Optik bleibt wie in 28.3.0 — ohne dynamisches Glas, Refraktion oder Magneteffekte.

Die wichtigsten Neuerungen in **28.3.0** (stabile Version):

Diese stabile Version bündelt alle Inhalte der bisherigen Vorabversionen (die Vorabversionen wurden entfernt).

- **Mehrere Downloads und Installationen gleichzeitig**: Spielversionen, Modpacks und Ressourcen lassen sich parallel starten; Fortschritt, Geschwindigkeit und Abbrechen gelten für jede Aufgabe separat. Ein erneuter Klick auf dasselbe Ziel zeigt jetzt einen Hinweis, statt still nichts zu tun.
- **Stabileres Umsortieren der Startseiten-Karten**: Langes Drücken und Ziehen flackert nicht mehr und stürzt nicht ab; auch schnelles Ziehen tauscht die Karten einzeln, waagerechtes Ziehen wird ebenfalls unterstützt.
- **Musikplayer ausgebaut**: gleichnamige `.lrc`-Dateien werden automatisch geladen, Songtexte lassen sich direkt auf der Seite importieren; die Benachrichtigung zeigt die vorherige und die aktuelle Zeile. In der oberen Leiste gibt es einen Mini-Player (Titel + Wiedergabe/Pause + Titelwechsel). Position und Dauer stimmen auch im pausierten Zustand; im Querformat und auf niedrigen Bildschirmen läuft das Layout nicht mehr über.
- **„Zurück zum Spiel“ korrigiert**: Nach dem Beenden des Spiels verschwindet der Eintrag sofort; ein Klick kurz davor führt nicht mehr zum Absturz.
- **KI erweitert**: Mehrere Spielversionen lassen sich gleichzeitig installieren; neue Werkzeuge zur Musiksteuerung (insgesamt 53 Werkzeuge).
- **Neuer Eintrag „Mehrspieler“ im Spielmenü**: Das Menü schließt sich, der Launcher öffnet direkt die Mehrspieler-Seite – das Spiel läuft im Hintergrund weiter.

Vollständige Änderungen: [CHANGELOG.md](../../meta/CHANGELOG.md).

## 🛠️ Funktionen

- **KI-Agent**: standardmäßig DeepSeek — installiert Spiel, Modpacks und Mods, ändert Einstellungen, liest Logs, startet das Spiel
- **Renderer**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimentell)
- **Ressourcen-Kern**: Suche bei Modrinth / CurseForge, Abhängigkeiten auflösen, herunterladen, prüfen, installieren
- **Favoriten & Archiv**: Online-Favoriten plus privates Archiv mit SHA-256-Deduplizierung
- **Fabric-API-Schutz**: Fabric API / Quilted Fabric API / Legacy Fabric API kommen nur über den Installationsablauf — kein Duplikat, nicht auffindbar, nicht löschbar

## 🔧 Technik und Begriffe

- Android 8.0 oder neuer (`minSdk 26`), gebaut mit JDK 17 + Android SDK / NDK
- **Modpack** = Sammlung von Mods, **Shader** = erweiterte Beleuchtung und Wasser, **Instanz** = eigener Ordner mit Version, Mods und Einstellungen
- Renderer wird passend zum Gerät gewählt; bei Grafikfehlern lohnt der manuelle Wechsel

## 📦 Download und Build

- Download: <https://github.com/zzy89216-gif/ZyNova/releases> (immer die neueste Version)
- Selbst bauen: `./gradlew ZalithLauncher:assembleRelease`
- Hinweis: Beim ersten Start läuft der Compliance-Ablauf; Details in [docs/en/licenses.md](../../docs/en/licenses.md)

## 📚 Dokumentation

> 📚 Die Dokumentation gibt es auf Chinesisch und Englisch (je 78 Artikel); diese Seite ist die deutsche Einführung.

| Inhalt | Datei |
|---|---|
| Dokumentationsübersicht | [docs/en/README.md](../../docs/en/README.md) |
| Installation / Nutzung / Export | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| Renderer / Login / Favoriten / KI | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| Fehlersuche / FAQ / Daten & Datenschutz | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| Bauen / Änderungsprotokoll | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| Übergabe / Lizenzen Dritter / Lizenz | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 Unterstützung

- Fehler melden：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- E-Mail：<ZyNovaLauncher@outlook.com>
- Offizielles X：<https://x.com/ZyNovaProject>
- Unterstützen：<https://afdian.com/a/hizzy>

## ⚖️ Lizenz

GPL-3.0 — bleibt Open Source. Komponenten Dritter und ihre Lizenzen stehen in
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) und [docs/en/licenses.md](../../docs/en/licenses.md).

> ⚠️ **Terracotta (Multiplayer) steht unter AGPL-3.0** — strenger als der Rest und wird unverändert
> ausgeliefert. Wer es verändert und weiterverbreitet, muss nach AGPL-3.0 §13 den passenden Quellcode
> veröffentlichen.

---

**ZyNova — Context First. Less Steps.**
