<p align="center"><img src="https://img.shields.io/badge/%F0%9F%8E%89-6%2C000-gold?style=for-the-badge" alt="🎉 6,000"></p>

<h2 align="center">🎉 <b>ZyNova 累計裝機量突破 6,000，感謝每一位用戶。</b> 🎉</h2>

<p align="center"><b>User survey (300 people): 80% already use ZyNova as their main launcher.</b></p>

<p align="center"><sub>
<a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <b>繁體中文</b> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zynova-launcher.pages.dev/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Latest stable: 28.9.0** (universal APK, Android 8.0+) · [Download](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Stable-28.9.0-blue)](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk)

Android 上的 **Minecraft: Java Edition** 啟動器，以 ZalithLauncher2 原始碼獨立開發與發佈，不是官方版本。

**28.7.5 更新**：授權變更為 GPL-3.0（附加条款见 LICENSE）；老用戶升級後重新確認三份條款（年齡驗證不重走）。

## 下載

- **Latest stable 28.9.0 universal APK (Android 8.0+)**: <https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk>

Android 8.0 以上；下載 APK 後直接安裝，首次啟動依畫面提示操作。

## 主要功能

- **AI Agent**: 53 tools — install games, change settings, read logs, launch. DeepSeek by default; bring your own API key.
- **Renderers**: MobileGlues (default) / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL (last three arm64 only), with automatic fallback by game version and device; Vulkan drivers Turnip / PanVK / PurpleVK.
- **Automatic required dependencies (quick paths)**: quick install from version management, favorites quick download and AI installs resolve and download required dependencies recursively; installing from a project page installs only the chosen file, with dependencies listed in the dialog to open and install manually. Prerequisite APIs are added by the install flow (the mod-API lock is on by default: then they cannot be searched, manually duplicated or deleted; turn it off in Settings → Advanced to manage them normally).
- **Content & multiplayer**: favourites, local archive, music player; Terracotta / PCL / Hongshi / Sakura multiplayer (PCL and Hongshi are experimental).
- **Home screen**: large character model with account and version cards (round launch button on the version card; long-press the version area to pick a version).
- **插件（實驗性）**：獨立進程擴充、主頁卡片與主題；啟用需要警告 + 鎖屏驗證；帳號權杖與 API 金鑰永不提供給插件。工坊目前為空（0 條），協定未凍結；正式版 28.9.0 已包含 Plugin API v2、十個介面入口卡片及下載鏡像/啟動參數鉤子。
- **Data**: game data lives in the public `/ZyNova/.Minecraft` folder and survives uninstall; local archive copies live in the app-private folder with SHA-256 dedupe and are cleared on uninstall.
- **Completely free, no ads.**

## 驗證安裝包

Release APK 一律由同一張憑證簽署，可用 `apksigner verify --print-certs ZyNova-<版本>.apk`（沒有 SDK 時用 `keytool -printcert -jarfile`）核對憑證 SHA-256：

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

指紋不符請勿安裝；發布頁若附 SHA256SUMS，可一併核對 APK 的 SHA-256。

## 文件

[文件](../../docs/zh/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## 支持

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 📜 License

本專案程式碼遵循 **GPL-3.0（附加条款见 LICENSE）** 開源協議，全文見 [LICENSE](../../LICENSE)。

**附加條款**（依據 [GPLv3 第七條](https://www.gnu.org/licenses/gpl-3.0.html#section7)）：

1. **免责（§7(a)）**：软件按「現狀」提供，無任何擔保；使用風險自負，包括帳號、存檔与設備問題。
2. **保聲明（§7(b)）**：再分發須保留版權聲明、許可證文本與歸屬標註，不得移除或遮擋；應用內「關於 / 開源與合規」頁法律聲明須保留，原作者歸屬行不得刪除。
3. **改版標註（§7(c)）**：修改版名稱不得包含 “zynovalauncher” 或 “ZNL” 及相近混淆名稱；须在啟動頁或主界面明顯標註“是zynova非官方修改版”；不得冒充官方版本、不得接入官方更新源，須更換包名與更新地址。
4. **名稱宣傳限制（§7(d)）**：未經許可，不得用作者名義或 ZyNova 名稱為修改版背書、宣傳或暗示官方合作。
5. **商標保留（§7(e)）**：“ZyNova”“zynovalauncher”“ZNL” 名稱與圖標標誌權利保留，不授予商標權；修改版須更換圖標，不得沿用官方圖標。见 [TRADEMARK.md](../../TRADEMARK.md)——注意存在多個不同領域的同名 “ZyNova” 產品/公司，本專案與它們無任何關聯，不聲稱全球獨占。
6. **賠償（§7(f)）**：分发者若额外承诺担保或责任，须自行承担并賠償原作者。

附加條款僅適用於本專案原創材料；上游 ZalithLauncher2 与第三方組件按各自原許可證。



**引用開源專案**

- 基於 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2)（GPL-3.0）開發；源自上游的部分仍可從其原始來源按 GPL-3.0 獲得。
- 第三方組件與各自的許可證見 [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md)（含 Terracotta：AGPL-3.0）。

## Contributors

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ 星標歷史與下載量

<p align="center">
  <a href="https://www.star-history.com/#zzy89216-gif/ZyNova&Date">
    <img src="https://api.star-history.com/svg?repos=zzy89216-gif/ZyNova&type=Date" alt="ZyNova Star History" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases">
    <img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/total?style=for-the-badge&label=Downloads" alt="GitHub Downloads" />
  </a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest">
    <img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/latest/total?style=for-the-badge&label=Latest%20Release%20Downloads" alt="Latest Release Downloads" />
  </a>
  <a href="https://github.com/zzy89216-gif/ZyNova/stargazers">
    <img src="https://img.shields.io/github/stars/zzy89216-gif/ZyNova?style=for-the-badge" alt="GitHub Stars" />
  </a>
</p>

**ZyNova — Context First. Less Steps.**
