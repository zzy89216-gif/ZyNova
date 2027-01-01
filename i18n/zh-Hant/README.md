<p align="center"><img src="../../docs/assets/icon.png" width="96" alt="ZyNova"></p>

# ZyNova

<p align="center"><sub>🌐 語言 / Languages: <a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <b>繁體中文</b> · <a href="https://zynova-launcher.pages.dev/">官網</a></sub></p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/stargazers"><img src="https://img.shields.io/github/stars/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=STARS&color=e3b341" alt="Stars"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest"><img src="https://img.shields.io/github/v/release/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=RELEASE&color=0969da" alt="Latest release"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/actions/workflows/build_apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/zzy89216-gif/ZyNova/build_apk.yml?branch=main&style=for-the-badge&logo=github&label=BUILD" alt="Build status"></a>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/issues"><img src="https://img.shields.io/github/issues/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=ISSUES&color=2da44e" alt="Open issues"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/pulls"><img src="https://img.shields.io/github/issues-pr/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=PULL%20REQUESTS&color=2da44e" alt="Open pull requests"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases"><img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/total?style=for-the-badge&logo=github&label=DOWNLOADS&color=2da44e" alt="GitHub downloads"></a>
  <a href="https://b23.tv/MZfxrsz"><img src="https://img.shields.io/badge/%E5%8A%A8%E6%80%81-BILIBILI-00A1D6?style=for-the-badge&logo=bilibili&logoColor=white" alt="Bilibili"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <a href="../../LICENSE"><img src="https://img.shields.io/badge/LICENSE-GPL--3.0-blue?style=for-the-badge" alt="License: GPL-3.0"></a>
</p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/"><img src="../../docs/assets/readme/banner-milestones.svg" width="1000" alt="預計累計裝機量 6,000+；80% 用戶把 ZyNova 當主力啟動器"></a>
</p>

<p align="center"><sub>預計累計裝機量 6,000+ 為維護者根據各渠道分發、下載等記錄估算，非精確統計；80% 為 2026-12-27 對 300 名用戶的調查。</sub></p>

> 28.9.5（versionCode 2895000）為正式版，主下載為 28.9.5 通用包。28.9.8 為測試版（預發布，Discord 發呆狀態改 Playing 類型顯示，未真機驗證），只在 Release 資產。

> 📌 **Latest stable: 28.9.5** (universal APK, Android 8.0+) · [Download](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.5/ZyNova-28.9.5.apk)

Android 上的 **Minecraft: Java Edition** 啟動器，以 ZalithLauncher2 原始碼獨立開發與發佈，不是官方版本。

**28.7.5 更新**：授權變更為 GPL-3.0（附加条款见 LICENSE）；老用戶升級後重新確認三份條款（年齡驗證不重走）。

## 下載

- **Latest stable 28.9.5 universal APK (Android 8.0+)**: <https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.5/ZyNova-28.9.5.apk>

Android 8.0 以上；下載 APK 後直接安裝，首次啟動依畫面提示操作。

<details>
<summary>與 ZalithLauncher2 的完整對比（19 項，含上游領先項）</summary>

| 功能 / 特性 | ZyNova | ZalithLauncher2（上游） |
| --- | --- | --- |
| 定位 | 基於上游深度修改，獨立名稱、包名、倉庫與發佈，非官方；GPL-3.0 + 附加條款 | 上游原版；GPL-3.0 + 附加命名條款 |
| AI 助手 | 53 個工具，可查版本、裝資源、改設定、分析崩潰；自備 API Key | 無內建 AI Agent |
| 裝模組前置 | 快捷安裝、收藏快捷下載、AI 安裝自動遞迴必需前置；詳情頁只裝所選，前置手動裝 | 下載彈窗必裝前置預設勾選，隨資源遞迴安裝 |
| 資源來源 | Modrinth / CurseForge / BBSMC 實驗性（選全部不顯示、需單獨選 BBSMC 來源；標註來源；BBSMC 網盤包跳轉網盤下載後本地匯入，不代表推薦或授權） | Modrinth / CurseForge |
| 收藏與歸檔 | 資源收藏 + 快捷下載；本地歸檔、SHA-256 去重 | 資源收藏 + 快捷下載；無本地歸檔 |
| 渲染器 | 6 個：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo（實驗）/ Krypton Wrapper / MobileGL（實驗） | 7 個：Krypton Wrapper / GL4ES / Kopper Zink 等，可裝渲染器插件 |
| Vulkan 驅動 | 內建 Turnip / PanVK / PurpleVK | 內建 Turnip 24.3.4；其餘經驅動插件接入 |
| 聯機 | 陶瓦聯機、櫻花 frp（正式）；PCL、紅石聯機（實驗） | 陶瓦聯機 |
| 插件 | 渲染器 / 驅動 / Native / FFmpeg 插件 + 通用擴展（實驗）：目前主要是入口卡片與分級，未真正接入或替換宿主核心，工坊 0 條，Starling 不內建 | 渲染器 / 驅動 / Native / FFmpeg 插件；無通用擴展工坊 |
| 音樂 | 通用播放器：MP3 / AAC / FLAC / OGG / Opus / WAV + LRC 歌詞；不支援 NBS | Note Weaver 音符盒播放器，只播 NBS |
| 主介面與人物 | 玻璃擬態、新版 / 舊版介面開關、FCL 動畫預設、長按人物設定 | 卡片式主介面、選單可拖換邊、PetLib 渲染 |
| 內容管理 | 模組 / 資源包 / 存檔 / 光影 / 截圖管理（舊後端） | 同類管理 + 統一內容管理器後端 |
| 崩潰與日誌 | 崩潰分析啟發式提示 + 日誌 | 日誌解析高亮 + 日誌分享 |
| 首次啟動與合規 | 開場頁、三份聲明、年齡 / 地區檢查、公告系統（實驗） | 歡迎 / 解包 / 協議同意；無年齡驗證 |
| 系統適配 | 高刷新率請求、各品牌遊戲空間入口 | 高刷新率請求；無遊戲空間入口 |
| 遊戲內選單 | 幀率 + 記憶體顯示預設開，音樂控制 | 幀率預設開、記憶體預設關，Note Weaver 面板 |
| 資料目錄 | 公共目錄 `/ZyNova/.Minecraft`，需所有檔案存取權限 | 預設應用外部目錄，可選遊戲目錄 |
| Java 執行時 | 內建 8 / 17 / 21 / 25 | 內建 8 / 17 / 21 / 25，2.9 起更新 |
| 帳號與密鑰 | 微軟 / 離線 / 第三方 + 衣櫥；密鑰經 Android Keystore 加密 | 微軟 / 離線 / 第三方 + 衣櫥；令牌存 Room 資料庫 |
| 文件與語言 | 中英文件各 86 篇、5 個語言介紹頁，官網中英日三語 | README 中文 / 英文 / 繁體中文，翻譯經 Weblate |

按用途選：只玩原版 / 整合包下載正式版通用包；愛裝模組用快捷安裝 / 收藏下載；想聯機先試陶瓦 / 櫻花；愛折騰再看實驗性功能。最新正式版：28.9.5。

</details>

<p align="center"><sub>請以實際為準。</sub></p>

<p align="center"><sub>📜 <a href="../../LICENSE">GPL-3.0 + Section 7 Additional Terms</a> · <a href="../../TRADEMARK.md">Trademark</a> · Based on <a href="https://github.com/ZalithLauncher/ZalithLauncher2">ZalithLauncher2</a> · <a href="../../meta/THIRD_PARTY_NOTICES.md">Third-party notices</a></sub></p>

## Contributors

- [@zzy89216-gif](https://github.com/zzy89216-gif)：維護者。
- [@chalkyduke-dot](https://github.com/chalkyduke-dot)：LWJGL 3.4.1 原生庫更新（提交已合併進主線）。
- [@Zynova-Dev](https://github.com/Zynova-Dev)：歷史開發提交。
- [@MuseAiBot](https://github.com/MuseAiBot)：AI 智能體提交身分（維護者指揮、驗收後合併）。

貢獻者名單只記有合併記錄的人（PR 合併、插件上架、翻譯或文件合併）；真機定位問題、測測試版的進更新日誌特別感謝；贊助單獨感謝，不換名號。

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ 星標歷史

<p align="center">
  <a href="https://www.star-history.com/#zzy89216-gif/ZyNova&Date">
    <img src="https://api.star-history.com/svg?repos=zzy89216-gif/ZyNova&type=Date" width="720" alt="ZyNova Star History" />
  </a>
</p>

**ZyNova — Context First. Less Steps.**
