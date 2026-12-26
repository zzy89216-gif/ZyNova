<p align="center"><sub>
语言 / Languages: <b>简体中文</b> · <a href="README_EN.md">English</a> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a> · <a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/readme/header-dark.png">
    <img src="docs/assets/readme/header-light.png" width="600" alt="ZyNova">
  </picture>
  </a>
</p>

<p align="center">
  <b>为 Android 打造的 Minecraft: Java Edition 启动器</b><br>
  <sub>基于 ZalithLauncher2 · 非官方 · GPL-3.0 + 第七条附加条款</sub>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.1/ZyNova-28.8.1.apk"><img src="docs/assets/readme/download.png" width="680" alt="下载最新正式版 APK（Android 8.0+）"></a>
</p>

<p align="center"><sub>
最新正式版 <b>28.8.1</b> · Android 8.0+ · 通用 APK（分架构包见 Release 资产） · <a href="https://github.com/zzy89216-gif/ZyNova/releases">所有版本</a>
</sub></p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/">官网</a> ·
  <a href="docs/zh/README.md">安装指南</a> ·
  <a href="docs/zh/README.md">用户文档</a> ·
  <a href="meta/CHANGELOG.md">更新日志</a> ·
  <a href="https://discord.gg/dbHTApYNYJ">Discord</a> ·
  <a href="https://x.com/ZyNovaProject">X</a> ·
  <a href="https://afdian.com/a/hizzy">赞助</a> ·
  <a href="https://www.zalithlauncher.cn/">ZalithLauncher2</a>
</p>

<table align="center">
  <tr>
    <td align="center"><img src="docs/assets/readme/preview.jpg" width="380" alt="ZyNova 主界面"><br><sub>主界面</sub></td>
    <td align="center"><img src="docs/assets/readme/preview-ai.jpg" width="380" alt="ZyNova AI 助手"><br><sub>AI 助手</sub></td>
  </tr>
</table>

<p align="center">
  <img src="docs/assets/readme/features.png" width="860" alt="53 个 AI 工具 · 6 个渲染器 · 一键安装">
</p>

## 能做什么

- **AI Agent**：53 个工具，一句话装游戏、改设置、读日志、启动游戏。需自备 API Key，详见[AI 工具文档](docs/zh/ai-tools.md)。
- **一键安装**：游戏、整合包与模组一步装完，必需前置自动解析下载。
- **渲染器**：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL，后三者仅 arm64；启动时按游戏版本与设备能力自动回退到能跑的渲染器；内置 Vulkan 驱动 Turnip / PanVK / PurpleVK。详见[渲染器文档](docs/zh/renderers.md)。
- **Starling（第三方）**：下载页与 Minecraft 26.3 放在一起，Rust 重写的 Java 版、只玩 26.3；已真内置进 arm64 分包，点按直接在 ZyNova 内启动、不用单独安装，微软账号自动同步，存档、键位与触控是它独立的一套。通用包不带。详见 [Starling 文档](docs/zh/starling.md)。基于 [Starling](https://github.com/starling-client/starling)，ZyNova 完全免费、无广告。
- **系统适配**：高刷新率请求与各品牌游戏空间一键入口。
- **内容与联机**：收藏、本地归档、音乐播放器；陶瓦 / PCL / 红石 / 樱花联机。
- **插件（实验性）**：独立进程扩展，可定制主页；启用需警告与锁屏验密，碰不到账号令牌与 API 密钥。工坊当前 0 条，协议未冻结。详见[插件文档](plugins/README.md)。
- **主界面**：新版右侧大人物模型（完整显示不裁切）与账号卡、版本卡与版本卡右侧圆形启动按钮（与 Zalith Launcher 2 主界面一致，唯一启动入口），长按模型调动画与音效，设置可切新版/旧版。
- **数据与网络**：游戏数据在公共目录，日志在 `/ZyNova/logs`；国内网络按需走镜像。

## 校验安装包

Release APK 长期由同一张证书签名，用 `apksigner verify --print-certs ZyNova-<版本>.apk`（无 SDK 时用 `keytool -printcert -jarfile`）核对证书 SHA-256：

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

指纹不符请不要安装，换回 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 重新下载。

## 📜 License

本项目代码遵循 **GPL-3.0（附加条款见 LICENSE）** 开源协议，全文见 [LICENSE](LICENSE)。

**附加条款**（GPLv3 第七条）：免责、保留声明、改版标注与更名、禁止冒充背书、商标保留、赔偿。全文与适用范围见 [LICENSE](LICENSE) 与 [TRADEMARK.md](TRADEMARK.md)。

**引用开源项目**

- 基于 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2)（GPL-3.0）开发；源自上游的部分仍可从其原始来源按 GPL-3.0 获得。
- 第三方组件与各自的许可证见 [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md)（含 Terracotta：AGPL-3.0）。

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
