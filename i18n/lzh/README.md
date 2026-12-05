<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <b>文言</b>
</sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.5.3** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.3-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.3)

夫 ZyNova 者，Android 之上 **Minecraft: Java Edition** 之啟動器也。本 ZalithLauncher2 之源，別加修治而自布之，非官物也。

**28.5.3 新更**：主頁之導入，改為「導入卡片」：於「設置 → 基礎設置 → 主頁 → 管理資訊卡片」中，自本土之文或連結導入，所成之卡，恆居資訊區之首；主頁之型，惟餘「空白 / 卡片主頁」二種，舊有本土、網絡主頁之内容，自移為一導入卡片。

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

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 授權

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
