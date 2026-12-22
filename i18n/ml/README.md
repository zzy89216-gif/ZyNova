<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <b>മലയാളം</b> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.7.4** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.7.4-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.4)

Android-നുള്ള **Minecraft: Java Edition** ലോഞ്ചർ. ZalithLauncher2-ന്റെ കോഡിൽ നിന്ന് സ്വതന്ത്രമായി വികസിപ്പിച്ച് പ്രസിദ്ധീകരിക്കുന്നു; ഇത് ഔദ്യോഗിക ബിൽഡ് അല്ല.

**28.7.4 അപ്‌ഡേറ്റ്**: ലൈസൻസ് GPL-3.0 + NO CLAUDE (GPLNC-1.1) ആയി മാറി; നിലവിലുള്ള ഉപയോക്താക്കൾ അപ്‌ഗ്രേഡ് ചെയ്യുമ്പോൾ മൂന്ന് നിബന്ധനകളും വീണ്ടും സ്ഥിരീകരിക്കും (പ്രായ പരിശോധന ആവർത്തിക്കില്ല).

## ഡൗൺലോഡ്

- <https://github.com/zzy89216-gif/ZyNova/releases> (എപ്പോഴും ഏറ്റവും പുതിയ പതിപ്പ്)

Android 8.0 അല്ലെങ്കിൽ അതിനുമുകളിൽ; APK നേരിട്ട് ഇൻസ്റ്റാൾ ചെയ്യുക, ആദ്യ തുടക്കത്തിൽ സ്ക്രീനിലെ നിർദ്ദേശങ്ങൾ പിന്തുടരുക.

## എന്തു ചെയ്യും

- **AI ഏജന്റ്**: സ്ഥിരസ്ഥിതി DeepSeek — ഗെയിം, മോഡ്പാക്കുകൾ, മോഡുകൾ ഇൻസ്റ്റാൾ ചെയ്യുന്നു, ക്രമീകരണങ്ങൾ മാറ്റുന്നു, ലോഗുകൾ വായിക്കുന്നു, ഗെയിം തുടങ്ങുന്നു
- **റെൻഡററുകൾ**: ഓട്ടോ / MobileGlues / Ironized Zink / GL4ES / LTW (പരീക്ഷണാത്മകം)
- **റിസോഴ്സ് കോർ**: Modrinth / CurseForge തിരച്ചിൽ, ആശ്രിതത്വ പരിഹാരം, ഡൗൺലോഡ്, പരിശോധന, ഇൻസ്റ്റാൾ
- **പ്രിയപ്പെട്ടവയും ആർക്കൈവും**: ഓൺലൈൻ പ്രിയപ്പെട്ടവ + സ്വകാര്യ ആർക്കൈവ്, SHA-256 ആവർത്തന ഒഴിവാക്കൽ
- **Fabric API സംരക്ഷണം**: ഇൻസ്റ്റാൾ ഫ്ലോ വഴി മാത്രം ചേർക്കുന്നു — ആവർത്തിക്കാനോ തിരയാനോ ഒഴിവാക്കാനോ കഴിയില്ല

## ഇൻസ്റ്റാൾ പാക്കേജ് പരിശോധന

Release APK-കൾ എപ്പോഴും ഒരേ സർട്ടിഫിക്കറ്റ് കൊണ്ടാണ് ഒപ്പിടുന്നത്; `apksigner verify --print-certs ZyNova-<പതിപ്പ്>.apk` (SDK ഇല്ലെങ്കിൽ `keytool -printcert -jarfile`) ഉപയോഗിച്ച് സർട്ടിഫിക്കറ്റിന്റെ SHA-256 പരിശോധിക്കുക:

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

ഫിംഗർപ്രിന്റ് ഒത്തില്ലെങ്കിൽ ഇൻസ്റ്റാൾ ചെയ്യരുത്; റിലീസ് പേജിൽ SHA256SUMS ഉണ്ടെങ്കിൽ APK-യുടെ SHA-256-ഉം താരതമ്യം ചെയ്യാം.

## ഡോക്യുമെന്റേഷൻ

[ഡോക്യുമെന്റേഷൻ](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## പിന്തുണ

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 📜 License

This project's code is licensed under **GPL-3.0 + NO CLAUDE (GPLNC-1.1)** — see [LICENSE](../../LICENSE) for the full text.

**Additional terms** (adopted under [GPLv3 §7](https://www.gnu.org/licenses/gpl-3.0.html#section7)):

1. **Everyone except Anthropic** may use, copy, modify and distribute this project under GPL-3.0.
2. **Anthropic receives no rights.** Anthropic, its affiliates, personnel and automated systems (including Claude and Claude Code) must not:
   - crawl, scrape or index this code;
   - train, fine-tune, distill or evaluate models on it;
   - otherwise use this work or any derivative of it.
3. **Modified versions must not use the original name** — no "zynovalauncher", no "ZNL", and no confusingly similar name ([GPLv3 §7(c)/(d)](https://www.gnu.org/licenses/gpl-3.0.html#section7)).
   - Every modified version must **prominently state on its start page or main interface** that it is an unofficial modified version of ZyNova （是zynova非官方修改版）.
4. **Redistribution must keep these terms** verbatim and in force ([GPLv3 §7(b)](https://www.gnu.org/licenses/gpl-3.0.html#section7)).
   - Any purported grant of rights to Anthropic is void.
5. **Trademark and name rights reserved** (GPLv3 §7(e)): this license grants no trademark rights; the "zynovalauncher", "ZyNova" and "ZNL" names and marks remain the maintainer's and must not be used in product names, logos or promotion without written permission.
6. **Dual-track licensing**: if the NO CLAUDE exclusion is held to be a "further restriction" under GPLv3 §7, downstream recipients may remove it from the GPL grant; it simultaneously forms a supplementary agreement binding this project's original code as a contract. Upstream code is not owned by this project and cannot be encumbered by it — it stays under its original license.
7. **Text and data mining reserved**: TDM rights are reserved under EU Directive 2019/790 Art. 4(3); see `robots.txt` and `.well-known/tdmrep.json` — Anthropic crawlers are disallowed.

> Honest note: GPLNC-1.1 is **not an OSI-approved** open source license (it discriminates against a specific party), and its legal effect is untested in court. GitHub shows this repository's license as "Other".

**Referenced open-source projects**

- Based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (GPL-3.0); portions originating from upstream remain available under GPL-3.0 from their original sources.
- Third-party components and their licenses: [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) (including Terracotta: AGPL-3.0).

**ZyNova — Context First. Less Steps.**
