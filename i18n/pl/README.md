<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <b>Polski</b> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="../../docs/assets/icon.png" width="160" alt="ZyNova">
</p>

# ZyNova

> 📌 **Current release: 28.5.0** · [Changelog](../../meta/CHANGELOG.md) · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

---

Launcher **Minecraft: Java Edition** na Androida, rozwijany niezależnie na bazie kodu ZalithLauncher2. To nie jest oficjalna kompilacja.

Pomysł jest jeden: **mniej kliknięć**. Zamiast wyrzucać na ekran dwadzieścia ustawień, launcher najpierw decyduje sam, a pyta dopiero wtedy, gdy naprawdę nie może.

## ✨ Najnowsze zmiany

**28.5.0** (najnowsza): najważniejsze zmiany:

- **Naprawiono awarię przy 26.4**: Naprawiono awarię serii Minecraft 26.4 zaraz po naciśnięciu startu na ścieżce renderowania Vulkan: dołączona biblioteka natywna shaderc nie pasowała do LWJGL 3.4.1 i została zastąpiona pasującą kompilacją; urządzenia, które mają już ten komponent, rozpakują go jeszcze raz po aktualizacji (około 15 MB). Starsze wersje z LWJGL 3.3.3 nie są dotknięte.
- **Przełącznik „blokada API modów”**: na samym dole Ustawienia → Ustawienia zaawansowane, domyślnie włączony. Po wyłączeniu wymagane API Fabric / Quilt / Legacy Fabric nie są już dodawane automatycznie; strona instalacji nadal domyślnie zaznacza najnowsze wymagane API, ale można je odznaczyć; wymagane API można wyszukiwać, instalować ręcznie, usuwać lub wyłączać jak zwykłe mody.
- **Synchronizacja z upstream**: naprawiono powtarzające się powiadomienie o aktualizacji tego samego moda, przesunięte wyświetlanie czasu gry w zapisach, pływającą kropkę wychodzącą poza ekran po zmianie rozmiaru okna, wskaźnik null w ocenie reguł, błędne uznanie komponentu JRE 25 za wymagający rozpakowania oraz brak stylu w tekście błędu ładowania moda; wbudowany sterownik Turnip pokazuje teraz rzeczywistą wersję Turnip 24.3.4.
- **Bezpieczeństwo**: wyłączono Base64 intrinsics w dotkniętych środowiskach uruchomieniowych x86_64 (urządzenia arm64 nie są dotknięte).
- **Klawisze i układy sterowania**: ten sam format co upstream (editorVersion 12); pliki układów wyeksportowane po jednej stronie importują się po drugiej; zsynchronizowano poprawki upstream: atomowy zapis przy zapisie układu, obsługa wskaźnika po zmianie rozmiaru ekranu, minimalny rozmiar przeciągania joysticka i domyślna blokada Ctrl nowego joysticka; wbudowany układ domyślny odpowiada teraz bieżącej wersji upstream.
- Wygląd pozostaje jak w 28.4.0.

**28.4.0** (wersja stabilna): najważniejsze zmiany:

- Przebudowana strona główna: ostatnie światy + pełna lista światów + własny kanał informacyjny.
- Usunięto stronę „Personalizacja”, poprawiono tytuł szczegółów renderera, zaktualizowano link Discord.
- Usuwanie wersji pokazuje teraz określony postęp na pełnym ekranie.
- Usunięto stare karty światów grupowane według wersji ze środka strony głównej (#100).
- Naprawiono błędne wykrywanie pustego stanu: gdy wszystkie wersje są ukryte, nie proponuje już pobierania.
- Wycofano zmiany z 28.3.2, które powodowały awarie niektórych ekranów zarządzania zasobami (pamięć podręczna list / globalna pamięć ikon / asynchroniczne ładowanie wtyczek); zachowano tylko poprawkę pełnoekranową usuwania wersji.

> Wygląd pozostaje jak w 28.3.0 — bez dynamicznego szkła, załamania światła i efektów magnetycznych.

**28.3.0** (wersja stabilna): najważniejsze zmiany.

Ta stabilna wersja zbiera całą zawartość poprzednich wersji przedpremierowych (zostały one usunięte).

- **Kilka pobrań i instalacji naraz**: wersje gry, modpacki i zasoby można uruchamiać równolegle; każda z nich ma własny postęp, prędkość i anulowanie. Ponowne kliknięcie tego samego elementu pokazuje teraz komunikat zamiast nic nie robić.
- **Stabilniejsze przeciąganie kart na stronie głównej**: przeciąganie po długim przytrzymaniu nie migocze i nie wysypuje aplikacji; przy szybkim przeciąganiu karty zamieniają się po jednej, a przeciąganie w poziomie też działa.
- **Ulepszony odtwarzacz muzyki**: automatyczne wczytywanie tekstów `.lrc` o tej samej nazwie i import ze strony; powiadomienie pokazuje poprzedni i bieżący wers. W górnym pasku pojawił się mini odtwarzacz (tytuł + odtwarzanie/pauza + zmiana utworu). Pozycja i długość są poprawne także po pauzie, a interfejs nie wychodzi już za ekran w poziomie i na niskich ekranach.
- **Naprawiono „Powrót do gry”**: pozycja znika od razu po zamknięciu gry, a kliknięcie tuż przed tym nie powoduje już awarii.
- **AI rozbudowane**: można instalować kilka wersji gry naraz; dodano narzędzia do sterowania muzyką (łącznie 53 narzędzia).
- **Nowa pozycja „Gra wieloosobowa” w menu w grze**: menu się zamyka, launcher od razu otwiera stronę gry wieloosobowej, a gra działa dalej w tle.

Pełna lista zmian: [CHANGELOG.md](../../meta/CHANGELOG.md).

## 🛠️ Co potrafi

- **Agent AI**: domyślnie DeepSeek — instaluje grę, modpacki i mody, zmienia ustawienia, czyta logi, uruchamia grę
- **Renderery**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (eksperymentalny)
- **Rdzeń zasobów**: wyszukiwanie Modrinth / CurseForge, rozwiązywanie zależności, pobieranie, weryfikacja, instalacja
- **Ulubione i archiwum**: ulubione online + prywatne archiwum z deduplikacją SHA-256
- **Ochrona API Fabric**: Fabric API / Quilted Fabric API / Legacy Fabric API dodaje instalator — nie da się ich zdublować, wyszukać ani usunąć

## 🚀 Szybki start

1. Pobierz APK z [Releases](https://github.com/zzy89216-gif/ZyNova/releases) i zainstaluj (Android 8.0+)
2. Przy pierwszym uruchomieniu przeczytaj trzy dokumenty do końca, zaznacz każdy i wybierz grupę wiekową
3. Zaloguj się kontem Microsoft, wybierz lub zainstaluj wersję, uruchom

## 📦 Pobieranie i kompilacja

- Pobieranie: <https://github.com/zzy89216-gif/ZyNova/releases> (zawsze najnowsza wersja)
- Samodzielna kompilacja: JDK 17 + Android SDK / NDK, potem `./gradlew ZalithLauncher:assembleRelease`
- Uwaga: przy pierwszym uruchomieniu pojawia się procedura zgodności; szczegóły w [docs/en/licenses.md](../../docs/en/licenses.md)

## 📚 Dokumentacja

> 📚 Dokumentacja jest po chińsku i angielsku (po 78 artykułów); ta strona to wprowadzenie po polsku.

| Treść | Plik |
|---|---|
| Spis dokumentacji | [docs/en/README.md](../../docs/en/README.md) |
| Instalacja / użytkowanie / eksport | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| Renderery / logowanie / AI | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| Problemy / FAQ / dane i prywatność | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| Kompilacja / dziennik zmian | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| Przekazanie / licencje stron trzecich / licencja | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 Wsparcie

- Zgłoś błąd：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- E-mail：<ZyNovaLauncher@outlook.com>
- Oficjalny X：<https://x.com/ZyNovaProject>
- Wesprzyj projekt：<https://afdian.com/a/hizzy>

## ⚖️ Licencja

GPL-3.0 — projekt pozostaje otwartoźródłowy. Komponenty stron trzecich i ich licencje są w
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) oraz [docs/en/licenses.md](../../docs/en/licenses.md).

> ⚠️ **Terracotta (multiplatforma) jest na AGPL-3.0**, surowszej niż reszta: dystrybuowana bez zmian.
> Jeśli ją zmodyfikujesz i będziesz rozpowszechniać, art. 13 AGPL-3.0 nakazuje udostępnić odpowiedni kod
> źródłowy.

---

**ZyNova — Context First. Less Steps.**
