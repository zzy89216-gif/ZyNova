<p align="center"><img src="https://img.shields.io/badge/%F0%9F%8E%89-6%2C000-gold?style=for-the-badge" alt="🎉 6,000"></p>

<h2 align="center">🎉 <b>ZyNova 累计装机量突破 6,000，感谢每一位用户。</b> 🎉</h2>

<p align="center"><b>用户调查（300 人）：80% 已把 ZyNova 当成主力启动器。</b></p>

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

> 只受理最新正式版/测试版的 Bug 反馈；旧版本问题请自行升级验证，不升级的一律直接 Close，不提供任何技术支持。

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk"><img src="docs/assets/readme/download.png" width="680" alt="下载最新正式版 APK（Android 8.0+）"></a>
</p>

<p align="center"><sub>
最新正式版 <b>28.9.0</b> · Android 8.0+ · 通用 APK（分架构包见 Release 资产） · <a href="https://github.com/zzy89216-gif/ZyNova/releases">所有版本</a>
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


## 完整对比：和 ZalithLauncher2 的所有差距

| | ZyNova | ZalithLauncher2（上游） |
|---|---|---|
| 定位 | 基于上游深度修改，独立名称、包名、仓库与发布，非官方；GPL-3.0 + 附加条款 | 上游原版；GPL-3.0 + 附加命名条款 |
| AI 助手 | 53 个工具，可查版本、装资源、改配置、分析崩溃；自备 API Key，费用按服务商计价 | 无内置 AI Agent |
| 装模组前置 | 快捷安装（从版本管理进入）、收藏快捷下载、AI 安装自动递归下载必需前置；普通详情页安装只装所选文件，前置在弹窗里列出、点开手动装 | 普通下载弹窗必装前置默认勾选（已装的不勾）、可选前置默认不勾，随主资源递归安装；快捷下载同样自动带必需前置 |
| 收藏与归档 | 资源收藏 + 快捷下载（仅从版本管理进入时显示）；本地归档导入私有目录、SHA-256 去重 | 资源收藏 + 快捷下载；无本地归档 |
| 渲染器 | 6 个：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo（实验，arm64）/ Krypton Wrapper（arm64）/ MobileGL（实验，arm64）；启动按游戏版本与设备自动回退 | 7 个：Krypton Wrapper / GL4ES / Kopper Zink / MobileGlues / VirGL / Freedreno (Adreno) / Panfrost (Mali)，另可装渲染器插件 |
| Vulkan 驱动 | 内置 Turnip / PanVK / PurpleVK，GPU 不匹配回落系统驱动 | 内置 Turnip 24.3.4；PanVK 等经 FCL 驱动插件接入，可选用系统驱动 |
| 联机 | 陶瓦联机、樱花 frp（正式）；PCL 联机、红石联机（实验） | 陶瓦联机 |
| 插件 | 渲染器 / 驱动 / Native / FFmpeg 插件 + 通用扩展插件（实验，工坊当前 0 条，启用警告并验密） | 渲染器 / 驱动 / Native / FFmpeg 插件；无通用扩展工坊 |
| 音乐 | 通用播放器：MP3 / AAC / FLAC / OGG / Opus / WAV + LRC 歌词，游戏内可控制；不支持 NBS | Note Weaver 音符盒播放器，只播 NBS 格式；无通用音乐播放器 |
| 主界面与人物 | 玻璃拟态、新版 / 旧版主界面开关、FCL 动画预设与彩蛋、长按人物模型设置 | 卡片式主界面、操作菜单可拖拽换边、PetLib GPU 人物渲染 |
| 内容管理 | 模组 / 资源包 / 存档 / 光影 / 截图管理（旧后端） | 同类管理 + 统一内容管理器后端（记住排序，小操作不全量刷新） |
| 崩溃与日志 | 崩溃分析启发式提示（缺前置 / 模组 / Java / 内存 / 渲染器等）+ 日志 | 日志解析高亮 + 日志分享；无崩溃分析器 |
| 首次启动与合规 | 开场页、三份声明、年龄 / 地区检查、公告系统（实验） | 欢迎 / 解包 / 协议同意（官方构建）、新手引导；无年龄验证与公告系统 |
| 系统适配 | 高刷新率请求、各品牌游戏空间入口 | 高刷新率请求；无游戏空间入口 |
| 游戏内菜单 | 帧率 + 内存显示默认开，音乐控制 | 帧率默认开、内存默认关，Note Weaver 面板 |
| 数据目录 | 公共目录 `/ZyNova/.Minecraft`，需所有文件访问权限，卸载保留游戏数据 | 默认应用外部文件目录，可选游戏目录 |
| Java 运行时 | 内置 8 / 17 / 21 / 25（未同步上游 2.9 的内置 JRE 更新批） | 内置 8 / 17 / 21 / 25，2.9 起更新内置版本 |
| 账号与密钥 | 微软 / 离线 / 第三方账号 + 衣橱；账号、AI、樱花密钥经 Android Keystore 字段加密 | 微软 / 离线 / 第三方账号 + 衣橱；账号令牌存 Room 数据库（无字段加密） |
| 文档与语言 | 中英用户文档各 85 篇、23 个语言介绍页，官网中英日三语；应用语言与上游相同 | README 中文 / 英文 / 繁体中文，应用翻译经 Weblate |

**按用途选**：只想玩原版/整合包 → 下载正式版通用包，默认设置即可；爱装模组 → 从版本管理进入用快捷安装 / 收藏快捷下载（自动带必需前置）；想联机 → 先试陶瓦/樱花；爱折腾 → 再看实验性功能。最新正式版 **28.9.0**（右侧人物模型、账号卡与版本卡，版本卡右侧圆形启动按钮，长按版本区选版本）；官网与本文主下载均为正式版通用包。

**AI 门槛说清**：API Key 需自己准备并填入，启动器不提供、不收费；费用按你所选服务商的计价从你的账户扣，多少取决于模型与用量，不用 AI 就不产生费用。使用时，你的对话及工具结果（如相关设置、日志片段）会发送到你配置的模型服务商；对话与审计日志落盘前脱敏，账号令牌与 API Key 不提供给插件。介意就不要启用 AI，其余功能不受影响。

## 能做什么（正式功能）

- **AI Agent**：53 个工具，一句话装游戏、改设置、读日志、启动游戏。需自备 API Key，详见[AI 工具文档](docs/zh/ai-tools.md)。
- **自动下载前置依赖（快捷链路）**：从版本管理进入资源管理 / 收藏时的快捷安装、收藏快捷下载与 AI 安装会自动递归解析并下载必需前置；普通详情页安装只装所选文件，前置在弹窗里列出、点开手动装。
- **渲染器**：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL，后三者仅 arm64；启动时按游戏版本与设备能力自动回退到能跑的渲染器；内置 Vulkan 驱动 Turnip / PanVK / PurpleVK。详见[渲染器文档](docs/zh/renderers.md)。
- **系统适配**：高刷新率请求与各品牌游戏空间一键入口。
- **内容与联机**：收藏、本地归档、音乐播放器；陶瓦 / 樱花联机。
- **主界面**：新版右侧大人物模型（完整显示不裁切）与账号卡、版本卡，版本卡右侧圆形启动按钮（启动区与 Zalith Launcher 2 一致，长按版本区选版本），长按模型调动画与音效，设置可切新版/旧版。
- **数据与网络**：游戏数据在公共目录，日志在 `/ZyNova/logs`；国内网络按需走镜像。

> ⚠️ **实验性功能（与上面正式功能分开看，预期请放低）**：PCL / 红石联机、插件系统（独立进程扩展，可定制主页；启用需警告与锁屏验密，协议不提供账号令牌与 API 密钥，工坊当前 0 条，协议未冻结，详见[插件文档](plugins/README.md)）、LTW-Turbo / MobileGL 渲染器。可能不稳定或随版本变化，重要存档先备份。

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

## 贡献者

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova 贡献者" />
</a>

## ⭐ 星标历史与下载量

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

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
