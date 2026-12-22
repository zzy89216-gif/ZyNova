<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <b>文言</b>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.7.4** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.7.4-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.4)

夫 ZyNova 者，Android 之上 **Minecraft: Java Edition** 之啟動器也。本 ZalithLauncher2 之源，別加修治而自布之，非官物也。

**28.7.4 更新**：許可證已改為 GPL-3.0 + NO CLAUDE（GPLNC-1.1）；舊用戶升級時須再確認三條款（年齡驗證不重走）。

## 下載

- <https://github.com/zzy89216-gif/ZyNova/releases>（認其最新者）

Android 8.0 以上；下 APK 即裝，初啟循其提示。

## 主要之能

- **AI 代事**：預設 DeepSeek —— 裝本體、整合包與模組，改其設置，讀其日誌，啟其戲。
- **渲染器**：自動 / MobileGlues / Ironized Zink / GL4ES / LTW（試行）。
- **資源之核**：Modrinth / CurseForge 搜求、依賴解析、下載、校驗、安裝。
- **收藏與封存**：線上收藏 + 私有目錄封存，以 SHA-256 別其重。
- **前置 API 防誤**：Fabric API / Quilted Fabric API / Legacy Fabric API，皆由安裝之序自附，不可重裝、不可搜得、亦不可刪。

## 驗安裝之包

發布之 APK，恆以同證署之；以 `apksigner verify --print-certs ZyNova-<版本>.apk`（無 SDK 則 `keytool -printcert -jarfile`）驗其證之 SHA-256：

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

指紋不合者勿裝；發布之頁若附 SHA256SUMS，亦可並校 APK 之 SHA-256。

## 文書

[文書](../../docs/zh/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## 相助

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
