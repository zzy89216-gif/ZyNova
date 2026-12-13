<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <b>繁體中文</b> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/web/zh-Hant/">Web version</a></sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.6.1** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.6.1-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.6.1)

Android 上的 **Minecraft: Java Edition** 啟動器，以 ZalithLauncher2 原始碼獨立開發與發佈，不是官方版本。

**28.6.1 更新**：安全性與穩定性修復：帳號資料庫與 AI 稽核日誌不再隨雲端備份離開裝置；AI 檔案工具的可寫範圍收窄，刪除改為進回收桶；稽核與 frpc 日誌脫敏；日誌上傳的 2MB 上限檢查修正；本機 authlib 服務只綁回環；網頁抓取逐跳校驗重新導向；壓縮檔解壓加入體積與項目數上限。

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

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 授權

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
