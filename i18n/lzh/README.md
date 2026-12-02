<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <b>文言</b>
</sub></p>

<p align="center">
  <img src="../../docs/assets/icon.png" width="160" alt="ZyNova">
</p>

# ZyNova

> 📌 **今本：28.5.0** · [沿革](../../meta/CHANGELOG.md) · [新出](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

---

夫 ZyNova 者，Android 之上 **Minecraft: Java Edition** 之啟動器也。本 ZalithLauncher2 之源，別加修治而自布之，非官物也。

其設也，一語可盡：**少點數下**。凡可先爲汝決者，決之；其不能決者，乃問一次。

## 🧭 與他啟動器之異

- **不使汝迷於設置**：安裝、版本之配、模組之依，凡可自決者，皆自決之。
- **模組之患，有人任之**：整合包數十模組、依賴如蔓，悉付之於流序，不勞汝手。
- **崩潰不須妄度**：以日誌授 AI 讀之，勝於論壇翻檢十頁。

## ✨ 近事

**28.5.0**（今本）之要：

- **正 26.4 啟即潰之患**：Vulkan 渲染之路，按啟即潰者，因隨包 shaderc 原生之庫與 LWJGL 3.4.1 不合，今易以合者；已裝此件之器，升級後復解一次（約十五 MB）。LWJGL 3.3.3 之舊本無與焉。
- **增「模組 API 鎖死」之開關**：置於「設置 → 高級設置」之末，預設開。閉之則不復自補 Fabric / Quilt / Legacy Fabric 之前置 API；安裝之頁仍預勾最新之前置 API，而可自去之；前置 API 可如常模組搜索、手裝、刪、禁。
- **合於上游**：正模組同版屢促更新、存檔戲時顯示錯位、窗變而浮球出屏、規則判定之空指、JRE 25 之件誤判當復解、模組載敗之文缺飾；內置 Turnip 驅之顯名，改為其實本 Turnip 24.3.4。
- **安防**：於所涉 x86_64 運行時禁用 Base64 intrinsics（arm64 之器不與）。
- **鍵位與控制之局**：與上游同式（editorVersion 12），兩邊所出之局文可相入；同步佈局保存之原子寫、屏變後之指針處置、搖桿拖拽之最小尺寸、新搖桿預設 Ctrl 鎖；內置預設之局亦同上游今本。
- 界面之觀仍如 28.4.0。

**28.4.0**（正式之版）之要：

- 首頁改之：近戲諸界 + 諸界全錄 + 自定主頁資訊。
- 去「個性」之頁，正渲染器詳目之名，並新 Discord 之鏈。
- 刪版本改為全屏定程。
- 去首頁中央舊有依版本分組之世界卡（#100）。
- 正首頁空態之誤判：諸版皆藏時，不復勸下。
- 復退 28.3.2 中致資源管理數頁崩壞之改（列表之緩 / 圖示之通緩 / 插件之異步載入），惟存刪版本全屏之修。

> 界面之觀仍如 28.3.0，未含動玻璃、折射、磁吸之效。

本版二十八點三點零，正式之版也。其要如左：

此本總前預行諸本之所有；預行諸本已刪，惟存正式之版。

- **可並下數事**：本體、整合包、資源，一時並排，各具其程與其止；復點同物，則有告焉，不復默然。
- **首頁卡片之遷，安而不搖**：向者拖之則閃，或至傾覆；今逐卡而移，縱橫皆可，閃與潰俱去。
- **樂府之補**：歌詞可注（同名 `.lrc`，通知欄亦見其句）；頂欄有「今奏」之條，可進退、可止作；
  程與時刻皆準，雖止而位不失；橫屏之狹，亦不溢出。
- **「返於戲」之候，去而不留**：戲既退，其候即沒；雖點之於將沒之際，亦不崩。
- **AI 之增**：可並裝數本體；又添樂事二器，凡五十三器。
- **戲側之欄，新增「多人聯機」**：斂其單，歸於啟動器，徑至聯機之頁；戲不輟也。

詳見 [沿革](../../meta/CHANGELOG.md)。

## 🛠️ 主要之能

- **AI 代事**：預設 DeepSeek —— 裝本體、整合包與模組，改其設置，讀其日誌，啟其戲。
- **渲染器**：自動 / MobileGlues / Ironized Zink / GL4ES / LTW（試行）。
- **資源之核**：Modrinth / CurseForge 搜求、依賴解析、下載、校驗、安裝。
- **收藏與封存**：線上收藏 + 私有目錄封存，以 SHA-256 別其重。
- **前置 API 防誤**：Fabric API / Quilted Fabric API / Legacy Fabric API，皆由安裝之序自附，不可重裝、不可搜得、亦不可刪。

## 📦 下載與自建

- 下載：<https://github.com/zzy89216-gif/ZyNova/releases>（認其最新者）
- 自建：JDK 17 + Android SDK / NDK，行 `./gradlew ZalithLauncher:assembleRelease`
- 注意：初啟之時，示合規之序；條款之詳見 [docs/zh/licenses.md](../../docs/zh/licenses.md)

## 📚 文書

> 📚 官文惟簡體中文與英文二套（各七十八篇）；下列之文皆指簡體中文之本，用語微異。

| 內容 | 檔案 |
|---|---|
| 文書之府 | [docs/zh/README.md](../../docs/zh/README.md) |
| 安裝 / 使用 / 匯出 | [docs/zh/install.md](../../docs/zh/install.md) · [docs/zh/usage.md](../../docs/zh/usage.md) |
| 渲染器 / 登入 / 收藏 / AI | [docs/zh/renderers.md](../../docs/zh/renderers.md) · [docs/zh/login.md](../../docs/zh/login.md) · [docs/zh/favorites.md](../../docs/zh/favorites.md) · [docs/zh/ai-agent.md](../../docs/zh/ai-agent.md) |
| 疑難 / 常見 / 數據與隱私 | [docs/zh/troubleshooting.md](../../docs/zh/troubleshooting.md) · [docs/zh/faq.md](../../docs/zh/faq.md) · [docs/zh/data-and-privacy.md](../../docs/zh/data-and-privacy.md) |
| 沿革 | [CHANGELOG.md](../../meta/CHANGELOG.md) |
| 第三方授權 | [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) |
| 授權 | [LICENSE](../../LICENSE) |

## 💖 相助

- 報問題：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- 信箱：<ZyNovaLauncher@outlook.com>
- 官方 X：<https://x.com/ZyNovaProject>
- 贊助：<https://afdian.com/a/hizzy>

## ⚖️ 授權

GPL-3.0，必守開源。第三方元件與各自授權見
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) 與 [docs/zh/licenses.md](../../docs/zh/licenses.md)。

> ⚠️ **陶瓦聯機 Terracotta（多人連線）為 AGPL-3.0**，較諸元件為嚴：本專案如其原樣而布之，未改其
> 二進位。若汝改而復布，須依 AGPL-3.0 §13 公開相應源碼。

---

**ZyNova — Context First. Less Steps.**
