<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <b>Română</b> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="../../docs/assets/icon.png" width="160" alt="ZyNova">
</p>

# ZyNova

> 📌 **Current release: 28.5.0** · [Changelog](../../meta/CHANGELOG.md) · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

---

Un launcher **Minecraft: Java Edition** pentru Android, întreținut independent pe baza codului ZalithLauncher2. Nu este o versiune oficială.

Ideea: **mai puține atingeri**. În loc să-ți arunce în față douăzeci de setări, launcherul decide întâi și întreabă doar când chiar nu se poate decide.

## ✨ Modificări recente

**28.5.0** (cea mai nouă): principalele modificări:

- **Reparată blocarea la 26.4**: Reparată blocarea seriei Minecraft 26.4 imediat după apăsarea startului pe calea de randare Vulkan: biblioteca nativă shaderc inclusă nu se potrivea cu LWJGL 3.4.1 și a fost înlocuită cu o compilare potrivită; dispozitivele care au deja instalată această componentă o vor dezarhiva încă o dată după actualizare (aproximativ 15 MB). Versiunile mai vechi cu LWJGL 3.3.3 nu sunt afectate.
- **Comutatorul „blocarea API-urilor pentru moduri”**: în partea de jos a Setări → Setări avansate, activ implicit. Când este dezactivat, API-urile prerequisite pentru Fabric / Quilt / Legacy Fabric nu mai sunt completate automat; pagina de instalare bifează în continuare implicit cel mai recent API prerequisite, dar îl poți debifa; API-urile prerequisite pot fi căutate, instalate manual, șterse sau dezactivate ca un mod obișnuit.
- **Sincronizare cu upstream**: reparate anunțul repetat de actualizare pentru aceeași versiune de mod, afișarea deplasată a timpului de joc în salvări, bula flotantă care ieșea de pe ecran după schimbarea dimensiunii ferestrei, un pointer null la verificarea regulilor, componenta JRE 25 semnalată greșit ca necesitând dezarhivare și lipsa stilului la textul de eroare la încărcarea modurilor; driverul Turnip integrat afișează acum versiunea reală, Turnip 24.3.4.
- **Securitate**: Base64 intrinsics dezactivate pe runtime-urile x86_64 afectate (dispozitivele arm64 nu sunt afectate).
- **Taste și machete de control**: același format ca upstream (editorVersion 12); fișierele de machetă exportate dintr-o parte pot fi importate în cealaltă; sincronizate corectările upstream pentru scrierea atomică la salvarea machetei, gestionarea pointerului după schimbarea dimensiunii ecranului, dimensiunea minimă la tragerea joystick-ului și blocarea Ctrl implicită a joystick-urilor noi; macheta implicită inclusă corespunde acum versiunii actuale din upstream.
- Aspectul rămâne ca în 28.4.0.

**28.4.0** (versiune stabilă): principalele modificări:

- Pagina principală refăcută: ultimele lumi + lista completă a lumilor + flux personalizat.
- Pagina „Personalizare” eliminată, titlul detaliilor rendererului corectat, link Discord actualizat.
- Ștergerea unei versiuni afișează acum progres determinat pe tot ecranul.
- Eliminate cardurile vechi de lumi grupate după versiune din centrul paginii principale (#100).
- Corectată detectarea greșită a stării goale: când toate versiunile sunt ascunse, nu mai sugerează descărcarea.
- Revenite asupra modificărilor din 28.3.2 care produceau închideri pe unele ecrane de gestionare a resurselor (cache pentru liste / cache global pentru pictograme / încărcare asincronă a pluginurilor); se păstrează doar corectarea pe tot ecranul la ștergerea versiunii.

> Aspectul rămâne ca în 28.3.0 — fără sticlă dinamică, refracție sau efecte magnetice.

**28.3.0** (versiune stabilă): principalele noutăți.

Această versiune stabilă reunește tot conținutul versiunilor preliminare anterioare (acestea au fost eliminate).

- **Mai multe descărcări și instalări simultane**: versiunile jocului, modpack-urile și resursele pot porni în paralel; fiecare sarcină are propriul progres, viteză și buton de anulare. Dacă apeși din nou același element, apare acum un mesaj, nu mai rămâne fără reacție.
- **Reordonarea cardurilor din ecranul principal e mai stabilă**: tragerea cu apăsare lungă nu mai pâlpâie și nu mai produce închideri; la tragere rapidă cardurile se schimbă unul câte unul, iar tragerea pe orizontală este și ea acceptată.
- **Playerul de muzică îmbunătățit**: versuri `.lrc` cu același nume încărcate automat și import din pagină; notificarea afișează rândul anterior și rândul curent. În bara de sus a apărut o mini-bară (titlu + redare/pauză + schimbare piesă). Poziția și durata sunt corecte și în pauză, iar interfața nu mai depășește ecranul pe orizontală sau pe ecrane joase.
- **„Înapoi la joc” reparat**: intrarea dispare imediat ce jocul se închide, iar un clic chiar înainte nu mai provoacă blocarea.
- **AI extins**: se pot instala mai multe versiuni ale jocului simultan; unelte noi pentru controlul muzicii (53 de unelte în total).
- **Intrare nouă „Multijucător” în meniul din joc**: meniul se închide, launcherul deschide direct pagina Multijucător, iar jocul continuă în fundal.

Toate modificările: [CHANGELOG.md](../../meta/CHANGELOG.md).

## 🛠️ Ce poate face

- **Agent AI**: DeepSeek implicit — instalează jocul, modpack-urile și modurile, modifică setările, citește logurile, pornește jocul
- **Randare**: Automat / MobileGlues / Ironized Zink / GL4ES / LTW (experimental)
- **Nucleul de resurse**: căutare Modrinth / CurseForge, rezolvarea dependențelor, descărcare, verificare, instalare
- **Favorite și arhivă**: favorite online + arhivă privată, deduplicare SHA-256
- **Protecția API Fabric**: Fabric API / Quilted Fabric API / Legacy Fabric API sunt adăugate de instalare — nu pot fi duplicate, căutate sau șterse

## 🚀 Primii pași

1. Descarcă APK-ul din [Releases](https://github.com/zzy89216-gif/ZyNova/releases) și instalează-l (Android 8.0+)
2. La prima pornire citește cele trei documente până la capăt, bifează fiecare și alege grupa de vârstă
3. Autentifică-te cu contul Microsoft, alege sau instalează o versiune, pornește

## 📦 Descărcare și compilare

- Descărcare: <https://github.com/zzy89216-gif/ZyNova/releases> (întotdeauna ultima versiune)
- Compilare proprie: JDK 17 + Android SDK / NDK, apoi `./gradlew ZalithLauncher:assembleRelease`
- Notă: la prima pornire apare fluxul de conformitate; detalii în [docs/en/licenses.md](../../docs/en/licenses.md)

## 📚 Documentație

> 📚 Documentația există în chineză și engleză (câte 78 de articole); această pagină este introducerea în română.

| Conținut | Fișier |
|---|---|
| Indexul documentației | [docs/en/README.md](../../docs/en/README.md) |
| Instalare / utilizare / export | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| Randare / autentificare / AI | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| Depanare / FAQ / date și confidențialitate | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| Compilare / jurnal de modificări | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| Predare / licențe terțe / licență | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 Sprijin

- Raportează o problemă：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- E-mail：<ZyNovaLauncher@outlook.com>
- X oficial：<https://x.com/ZyNovaProject>
- Susține proiectul：<https://afdian.com/a/hizzy>

## ⚖️ Licență

GPL-3.0 — proiectul rămâne open source. Componentele terțe și licențele lor sunt în
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) și [docs/en/licenses.md](../../docs/en/licenses.md).

> ⚠️ **Terracotta (multiplayer) este sub AGPL-3.0**, mai strictă decât restul: este distribuită
> nemodificată. Dacă o modifici și o redistribui, art. 13 din AGPL-3.0 te obligă să publici codul sursă
> corespunzător.

---

**ZyNova — Context First. Less Steps.**
