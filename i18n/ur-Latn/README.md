<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <b>Roman Urdu</b> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="../../docs/assets/icon.png" width="160" alt="ZyNova">
</p>

# ZyNova

> 📌 **Current release: 28.5.0** · [Changelog](../../meta/CHANGELOG.md) · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

---

Android ke liye **Minecraft: Java Edition** launcher. ZalithLauncher2 ke code se mustaqil tor par banaya aur release kiya jata hai; ye official build nahi hai.

Soch sirf ek hai: **kam taps**. Bees settings samne rakhne ke bajaye launcher pehle khud faisla karta hai, aur sirf tab poochta hai jab waqai faisla na ho sake.

## ✨ Haal ki tabdeeliyan

**28.5.0** (latest): aham tabdeeliyan:

- **26.4 crash fix**: Vulkan rendering path par start dabane ke foran baad Minecraft 26.4 series ka crash theek kiya: saath aane wali shaderc native library LWJGL 3.4.1 se match nahi karti thi, matching build use ki gayi; jis device par yeh component pehle se install hai wo update ke baad ek baar dobara unpack karega (taqreeban 15 MB). LWJGL 3.3.3 wale purane versions mutasir nahi hote.
- **«Mod API lock» switch**: Settings → Advanced settings ke sab se neeche, default on. Off karne par Fabric / Quilt / Legacy Fabric ki prerequisite API khud se add nahi hoti; install page ab bhi latest prerequisite API default taur par tick karta hai magar aap hata sakte hain; prerequisite API ko aam mods ki tarah search, manually install, delete ya disable kiya ja sakta hai.
- **Upstream sync**: same mod version ke baar baar update prompt, saves mein playtime ka ghalat display, window size badalne ke baad floating ball ka screen se bahar jana, rule check mein null pointer, JRE 25 component ka ghalat tor par dobara unpack zaroori samajhna, aur mod load fail text mein style ki kami theek ki; built-in Turnip driver ka display name ab us ka asli version Turnip 24.3.4 hai.
- **Security**: mutasir x86_64 runtimes par Base64 intrinsics disable kiye gaye (arm64 devices mutasir nahi).
- **Keys aur control layouts**: upstream jaisa hi format (editorVersion 12); dono taraf se export kiye gaye layout files ek doosre mein import ho sakte hain; upstream ki yeh fixes sync ki gayin: layout save karte waqt atomic write, screen size badalne ke baad pointer handling, joystick drag ki minimum size, aur naye joysticks ka default Ctrl lock; built-in default layout ab upstream ke mojooda version jaisa hai.
- Look 28.4.0 jaisa hi hai.

**28.4.0** (stable version): aham tabdeeliyan:

- Home naya: haali worlds + poori world list + custom home feed.
- «Personalization» page hata diya, renderer details ka title theek kiya, Discord link update.
- Version delete ab full-screen par mukarrar progress dikhata hai.
- Home ke beech se version ke hisaab se group kiye purane world cards hata diye (#100).
- Home ki khaali halat ki ghalat pehchan theek ki: jab saare versions chhupe hon to ab download ki tajweez nahi hoti.
- 28.3.2 ki woh tabdeeliyan wapas li gayin jin se kuch resource management screens crash hoti thin (list cache / icons ka global cache / plugins ki async loading); sirf version delete ki full-screen fix rakhi gayi.

> Look 28.3.0 jaisa hi hai — dynamic glass, refraction aur magnetic effects shamil nahi.

**28.3.0** (stable version): aham tabdeeliyan.

Yeh stable version pichhle pre-releases ka poora content ek saath laati hai (woh releases hata di gayi hain).

- **Ek saath kai downloads aur installs**: game versions, modpacks aur resources ek saath shuru ho sakte hain; har task ka apna progress, speed aur cancel hota hai. Usi item par dobara dabane se ab paigham dikhta hai, khamoshi nahi.
- **Home screen ke cards ki tarteeb zyada mustahkam**: long-press karke kheenchnay se screen ab jhapki nahi maarti aur app band nahi hota; tez kheenchnay par cards ek ek karke badalte hain, aur horizontal kheenchna bhi kaam karta hai.
- **Music player behtar hua**: same naam ki `.lrc` files khud load hoti hain aur page se lyrics import ki ja sakti hain; notification pichli line aur maujooda line dikhata hai. Upar ki bar mein mini player (gaane ka naam + play/pause + track badlein) shamil hua. Pause ki halat mein bhi position aur duration theek dikhte hain, aur landscape ya chhoti screens par layout bahar nahi nikalta.
- **«Game par wapas jayein» durust kiya gaya**: game band hote hi entry ghayab ho jati hai, aur us se pehle dabane par ab crash nahi hota.
- **AI mazboot hua**: ek saath kai game versions install kiye ja sakte hain; music control ke tools shamil kiye gaye (kul 53 tools).
- **Game ke menu mein nayi «Multiplayer» entry**: menu band hota hai, launcher seedha Multiplayer page kholta hai; game band nahi hota, background mein chalta rehta hai.

Tam tabdeeliyan: [CHANGELOG.md](../../meta/CHANGELOG.md).

## 🛠️ Kya kar sakta hai

- **AI Agent**: default DeepSeek — game, modpacks aur mods install karta hai, settings badalta hai, logs parhta hai, game launch karta hai
- **Renderers**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimental)
- **Resource core**: Modrinth / CurseForge search, dependency resolution, download, verify, install
- **Favourites aur archive**: online favourites + private archive, SHA-256 dedupe
- **Fabric API guard**: sirf install flow se add hoti hain — duplicate, search ya delete nahi ho sakti

## 🚀 3 qadam

1. [Releases](https://github.com/zzy89216-gif/ZyNova/releases) se APK le kar install karein (Android 8.0+)
2. Pehli baar: teen documents aakhir tak parhein, har ek tick karein, age group chunein
3. Microsoft account se login karein, version chunein ya install karein, game chalayein

## 📖 Istilah

- **Modpack**: mods ka ek bundle jo ek hi baar mein install hota hai
- **Shader**: behtar roshni aur paani, graphics settings mein on hota hai
- **Instance**: alag folder jismein version, mods aur settings hoti hain

## 📦 Download aur build

- Download: <https://github.com/zzy89216-gif/ZyNova/releases> (hamesha latest)
- Khud build: JDK 17 + Android SDK / NDK, phir `./gradlew ZalithLauncher:assembleRelease`
- Note: pehli baar compliance flow aata hai; tafseel [docs/en/licenses.md](../../docs/en/licenses.md) mein

## 📚 Documentation

> 📚 Documentation filhaal Chinese aur English mein hai (har ek 78 articles); ye page Roman Urdu taaruf hai.

| Content | File |
|---|---|
| Documentation index | [docs/en/README.md](../../docs/en/README.md) |
| Install / usage / export | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| Rendering / login / AI | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| Troubleshooting / FAQ / privacy | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| Build / changelog | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| Handoff / third-party licences / licence | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 Support

- Masla report karein：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- Email：<ZyNovaLauncher@outlook.com>
- Official X：<https://x.com/ZyNovaProject>
- Project ko support karein：<https://afdian.com/a/hizzy>

## ⚖️ Licence

GPL-3.0 — project open source rehta hai. Third-party components aur unke licences
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) aur [docs/en/licenses.md](../../docs/en/licenses.md) mein hain.

> ⚠️ **Terracotta (multiplayer) AGPL-3.0 par hai**, baaki sab se sakht: bila tabdeeli distribute hota hai.
> Agar ise modify karke dobara distribute karein, to AGPL-3.0 §13 ke tehat mutabiq source code publish
> karna hoga.

---

**ZyNova — Context First. Less Steps.**
