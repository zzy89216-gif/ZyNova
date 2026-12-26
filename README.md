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
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk"><img src="docs/assets/readme/download.png" width="680" alt="下载最新正式版 APK（Android 8.0+）"></a>
</p>

<p align="center"><sub>
最新正式版 <b>28.8.0</b> · Android 8.0+ · 通用 APK（分架构包见 Release 资产） · <a href="https://github.com/zzy89216-gif/ZyNova/releases">所有版本</a>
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
  <img src="docs/assets/readme/features.png" width="860" alt="53 个 AI 工具 · 6 个渲染器 · 自动下载前置依赖">
</p>


## 30 秒看懂：和 ZalithLauncher2 差在哪

| | ZyNova | ZalithLauncher2（上游） |
|---|---|---|
| 定位 | 基于上游深度修改、独立维护 | 上游原版 |
| AI 助手 | 53 个工具，一句话装游戏/改设置/读日志（需自备 API Key） | 无内置 AI Agent |
| 装模组 | 必需前置自动解析下载 | 手动处理前置 |
| 渲染器 | 6 个 + 3 个 Vulkan 驱动，启动自动回退 | 以上游内置为准 |
| 联机 | 陶瓦 / 樱花（正式）；PCL / 红石（实验性，见下） | 陶瓦 |
| 插件 | 实验性，工坊 1 条 | 无此插件工坊 |

**按用途选**：只想玩原版/整合包 → 下载正式版通用包，默认设置即可；爱装模组 → 用自动前置 + 收藏；想联机 → 先试陶瓦/樱花；爱折腾 → 再看实验性功能。最新正式版 **28.8.0**（整宽大启动按钮）；圆形启动按钮是 28.8.3 起的测试版布局，官网与本文主下载均为正式版。

**AI 门槛说清**：API Key 需自己准备并填入，启动器不提供、不收费；费用按你所选服务商的计价从你的账户扣，多少取决于模型与用量，不用 AI 就不产生费用。使用时，你的对话及工具结果（如相关设置、日志片段）会发送到你配置的模型服务商；对话与审计日志落盘前脱敏，账号令牌与 API Key 不提供给插件。介意就不要启用 AI，其余功能不受影响。

## 能做什么（正式功能）

- **AI Agent**：53 个工具，一句话装游戏、改设置、读日志、启动游戏。需自备 API Key，详见[AI 工具文档](docs/zh/ai-tools.md)。
- **自动下载前置依赖**：安装模组等资源时自动解析并下载必需前置；从版本管理进入收藏 / 资源管理时可快捷下载到该实例，其它入口先选版本与实例。
- **渲染器**：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL，后三者仅 arm64；启动时按游戏版本与设备能力自动回退到能跑的渲染器；内置 Vulkan 驱动 Turnip / PanVK / PurpleVK。详见[渲染器文档](docs/zh/renderers.md)。
- **系统适配**：高刷新率请求与各品牌游戏空间一键入口。
- **内容与联机**：收藏、本地归档、音乐播放器；陶瓦 / 樱花联机。
- **主界面**：新版右侧大人物模型（完整显示不裁切）与账号卡、版本卡，下方整宽大「启动游戏」按钮（正式版 28.8.0 布局；28.8.3 测试版起启动区改为与 Zalith Launcher 2 一致的圆形启动按钮），长按模型调动画与音效，设置可切新版/旧版。
- **数据与网络**：游戏数据在公共目录，日志在 `/ZyNova/logs`；国内网络按需走镜像。

> ⚠️ **实验性功能（与上面正式功能分开看，预期请放低）**：PCL / 红石联机、插件系统（独立进程扩展，可定制主页；启用需警告与锁屏验密，协议不提供账号令牌与 API 密钥，工坊当前 1 条（Starling Rust 版），协议未冻结，详见[插件文档](plugins/README.md)）、LTW-Turbo / MobileGL 渲染器。可能不稳定或随版本变化，重要存档先备份。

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
