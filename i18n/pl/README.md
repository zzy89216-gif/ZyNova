<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <b>Polski</b> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.5.3** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.3-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.3)

Launcher **Minecraft: Java Edition** na Androida, rozwijany niezależnie na bazie kodu ZalithLauncher2. To nie jest oficjalna kompilacja.

**Nowości w 28.5.3**: import strony głównej to teraz import kart: w „Ustawienia → Ustawienia podstawowe → Strona główna → Zarządzaj kartami wiadomości” zaimportuj plik lokalny lub link, a nowa karta jest przypinana na górze sekcji wiadomości. Dostępne są tylko dwa typy strony głównej: „Pusta / Strona z kartami”, a dotychczasowa treść lokalna / sieciowa jest automatycznie przenoszona do jednej zaimportowanej karty.

## Pobieranie

- <https://github.com/zzy89216-gif/ZyNova/releases> (zawsze najnowsza wersja)

Android 8.0 lub nowszy; zainstaluj APK bezpośrednio, a przy pierwszym uruchomieniu postępuj zgodnie ze wskazówkami na ekranie.

## Co potrafi

- **Agent AI**: domyślnie DeepSeek — instaluje grę, modpacki i mody, zmienia ustawienia, czyta logi, uruchamia grę
- **Renderery**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (eksperymentalny)
- **Rdzeń zasobów**: wyszukiwanie Modrinth / CurseForge, rozwiązywanie zależności, pobieranie, weryfikacja, instalacja
- **Ulubione i archiwum**: ulubione online + prywatne archiwum z deduplikacją SHA-256
- **Ochrona API Fabric**: Fabric API / Quilted Fabric API / Legacy Fabric API dodaje instalator — nie da się ich zdublować, wyszukać ani usunąć

## Weryfikacja pakietu

APK-i wydawnicze są zawsze podpisywane tym samym certyfikatem; sprawdź SHA-256 certyfikatu poleceniem `apksigner verify --print-certs ZyNova-<wersja>.apk` (bez SDK: `keytool -printcert -jarfile`):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Jeśli odcisk nie pasuje, nie instaluj; gdy strona wydania udostępnia SHA256SUMS, porównaj też SHA-256 pliku APK.

## Dokumentacja

[Dokumentacja](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Wsparcie

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## Licencja

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
