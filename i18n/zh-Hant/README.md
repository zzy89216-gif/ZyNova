<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <b>繁體中文</b> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zynova-launcher.pages.dev/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.7.4** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.7.4-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.4)

Android 上的 **Minecraft: Java Edition** 啟動器，以 ZalithLauncher2 原始碼獨立開發與發佈，不是官方版本。

**28.7.4 更新**：授權變更為 GPL-3.0 + NO CLAUDE（GPLNC-1.1）；老用戶升級後重新確認三份條款（年齡驗證不重走）。

## 下載

- <https://github.com/zzy89216-gif/ZyNova/releases>（認明最新版）

Android 8.0 以上；下載 APK 後直接安裝，首次啟動依畫面提示操作。

## 主要功能

- **AI 代理**：預設 DeepSeek — 安裝遊戲本體、整合包與模組，修改設定，讀取日誌，啟動遊戲
- **渲染器**：自動 / MobileGlues / Ironized Zink / GL4ES / LTW（實驗性）
- **資源核心**：Modrinth / CurseForge 搜尋、依賴解析、下載、校驗、安裝
- **收藏與封存**：線上收藏 + 私有目錄封存，以 SHA-256 去重
- **前置 API 防呆**：Fabric API / Quilted Fabric API / Legacy Fabric API 由安裝流程自動加入，無法重複安裝、搜尋不到、也刪不掉

## 驗證安裝包

Release APK 一律由同一張憑證簽署，可用 `apksigner verify --print-certs ZyNova-<版本>.apk`（沒有 SDK 時用 `keytool -printcert -jarfile`）核對憑證 SHA-256：

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

指紋不符請勿安裝；發布頁若附 SHA256SUMS，可一併核對 APK 的 SHA-256。

## 文件

[文件](../../docs/zh/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## 支持

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 📜 License

本專案程式碼遵循 **GPL-3.0 + NO CLAUDE（GPLNC-1.1）** 開源協議，全文見 [LICENSE](../../LICENSE)。

**附加條款**（依據 [GPLv3 第七條](https://www.gnu.org/licenses/gpl-3.0.html#section7)）：

1. **除 Anthropic 外的任何人**，均可按 GPL-3.0 使用、複製、修改和分發本專案。
2. **Anthropic 不獲得任何權利。** Anthropic 及其關聯方、人員與自動化系統（包括 Claude、Claude Code）禁止：
   - 爬取、抓取或索引本專案程式碼；
   - 用本專案程式碼訓練、微調、蒸餾或評測模型；
   - 以其他方式使用本專案或其衍生作品。
3. **修改版本不得使用原程式名稱**——不得包含 “zynovalauncher” 或縮寫 “ZNL”，也不得使用與官方名稱相近、可能導致混淆的名稱（[GPLv3 §7(c)/(d)](https://www.gnu.org/licenses/gpl-3.0.html#section7)）。
   - 所有修改版本必須在**啟動頁面或主介面明顯標註**“是zynova非官方修改版”。
4. **再分發必須原樣保留本附加條款**並使其持續有效（[GPLv3 §7(b)](https://www.gnu.org/licenses/gpl-3.0.html#section7)）。
   - 任何向 Anthropic 授予權利的所謂授權均屬無效。
5. **商標與名稱權利保留**（GPLv3 §7(e)）：本許可證不授予任何商標權；「zynovalauncher」「ZyNova」「ZNL」名稱與標識權利歸專案維護者所有，未經書面許可不得用於產品名稱、標識或宣傳。
6. **雙軌授權**：NO CLAUDE 排除條款若被認定為 GPLv3 第七條「進一步限制」，下游可自 GPL 授權剝離；該條款同時構成獨立附加協議，以合約形式約束本專案原創程式碼。上游程式碼版權不歸本專案所有、無權附加，仍按其原許可證授權。
7. **文本與資料挖掘保留**：依歐盟指令 2019/790 第 4(3) 條保留 TDM 權利；機器可讀聲明見 `robots.txt` 與 `.well-known/tdmrep.json`，Anthropic 爬蟲被拒絕。

> 誠實聲明：GPLNC-1.1 **不是 OSI 認可的開源許可證**（它歧視特定主體），其法律效力未經法院檢驗；GitHub 會將本倉庫許可證顯示為 “Other”。

**引用開源專案**

- 基於 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2)（GPL-3.0）開發；源自上游的部分仍可從其原始來源按 GPL-3.0 獲得。
- 第三方組件與各自的許可證見 [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md)（含 Terracotta：AGPL-3.0）。

**ZyNova — Context First. Less Steps.**
