<p align="center">
  <a href="https://zynova-launcher.pages.dev/">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/readme/header-dark.png">
    <img src="docs/assets/readme/header-light.png" width="520" alt="ZyNova">
  </picture>
  </a>
</p>

<p align="center">
  <b>为 Android 打造的 Minecraft: Java Edition 启动器</b><br>
  <sub>基于 ZalithLauncher2 · 非官方 · GPL-3.0 + 第七条附加条款</sub>
</p>

<p align="center"><sub>🌐 语言 / Languages: <b>简体中文</b> · <a href="README_EN.md">English</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/zh-Hant/README.md">繁體中文</a></sub></p>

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
  <a href="LICENSE"><img src="https://img.shields.io/badge/LICENSE-GPL--3.0-blue?style=for-the-badge" alt="License: GPL-3.0"></a>
</p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/"><img src="docs/assets/readme/banner-milestones.svg" width="1000" alt="预计累计装机量 6,000+；80% 用户把 ZyNova 当主力启动器"></a>
</p>

<p align="center"><sub>预计累计装机量 6,000+ 为维护者根据各渠道分发、下载等记录估算，非精确统计；80% 为 2026-12-27 对 300 名用户的调查。</sub></p>

> 28.9.5（versionCode 2895000）为正式版，主下载为 28.9.5 通用包。28.9.8 为测试版（预发布，Discord 发呆状态改 Playing 类型显示，未真机验证），只在 Release 资产。

> 只受理最新正式版/测试版的 Bug 反馈；旧版本问题请自行升级验证，不升级的一律直接 Close，不提供任何技术支持。

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.5/ZyNova-28.9.5.apk"><img src="docs/assets/readme/download.png" width="560" alt="下载最新正式版 APK（Android 8.0+）"></a>
</p>

<p align="center"><sub>
最新正式版 <b>28.9.5</b> · Android 8.0+ · 通用 APK（分架构包见 Release 资产） · <a href="https://github.com/zzy89216-gif/ZyNova/releases">所有版本</a>
</sub></p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/">官网</a> ·
  <a href="docs/zh/README.md">安装指南</a> ·
  <a href="meta/CHANGELOG.md">更新日志</a> ·
  <a href="https://discord.gg/dbHTApYNYJ">Discord</a> ·
  <a href="https://x.com/ZyNovaProject">X</a> ·
  <a href="https://afdian.com/a/hizzy">赞助</a> ·
  <a href="https://www.zalithlauncher.cn/">ZalithLauncher2</a>
</p>

<details>
<summary>与 ZalithLauncher2 的完整对比（20 项，含上游领先项）</summary>

| 功能 / 特性 | ZyNova | ZalithLauncher2（上游） |
| --- | --- | --- |
| 定位 | 基于上游深度修改，独立名称、包名、仓库与发布，非官方；GPL-3.0 + 附加条款 | 上游原版；GPL-3.0 + 附加命名条款 |
| AI 助手 | 53 个工具，可查版本、装资源、改配置、分析崩溃；自备 API Key | 无内置 AI Agent |
| 装模组前置 | 快捷安装、收藏快捷下载、AI 安装自动递归必需前置；详情页只装所选，前置手动装 | 下载弹窗必装前置默认勾选，随资源递归安装 |
| 资源来源 | Modrinth / CurseForge / BBSMC 实验性（选全部不显示、需单独选 BBSMC 来源；标注来源；BBSMC 网盘包跳转网盘下载后本地导入，不代表推荐或授权） | Modrinth / CurseForge |
| 收藏与归档 | 资源收藏 + 快捷下载；本地归档、SHA-256 去重 | 资源收藏 + 快捷下载；无本地归档 |
| 渲染器 | 6 个：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo（实验）/ Krypton Wrapper / MobileGL（实验） | 7 个：Krypton Wrapper / GL4ES / Kopper Zink 等，可装渲染器插件 |
| Vulkan 驱动 | 内置 Turnip / PanVK / PurpleVK | 内置 Turnip 24.3.4；其余经驱动插件接入 |
| 联机 | 陶瓦联机、樱花 frp（正式）；PCL、红石联机（实验） | 陶瓦联机 |
| 插件 | 渲染器 / 驱动 / Native / FFmpeg 插件 + 通用扩展（实验）：目前主要是入口卡片与分级，未真正接入或替换宿主核心，工坊 0 条，Starling 不内置 | 渲染器 / 驱动 / Native / FFmpeg 插件；无通用扩展工坊 |
| 音乐 | 通用播放器：MP3 / AAC / FLAC / OGG / Opus / WAV + LRC 歌词；不支持 NBS | Note Weaver 音符盒播放器，只播 NBS |
| 主界面与人物 | 玻璃拟态、新版 / 旧版界面开关、FCL 动画预设、长按人物设置 | 卡片式主界面、菜单可拖换边、PetLib 渲染 |
| 内容管理 | 模组 / 资源包 / 存档 / 光影 / 截图管理（旧后端） | 同类管理 + 统一内容管理器后端 |
| 崩溃与日志 | 崩溃分析启发式提示 + 日志 | 日志解析高亮 + 日志分享 |
| 首次启动与合规 | 开场页、三份声明、年龄 / 地区检查、公告系统（实验） | 欢迎 / 解包 / 协议同意；无年龄验证 |
| 系统适配 | 高刷新率请求、各品牌游戏空间入口 | 高刷新率请求；无游戏空间入口 |
| 游戏内菜单 | 帧率 + 内存显示默认开，音乐控制 | 帧率默认开、内存默认关，Note Weaver 面板 |
| 数据目录 | 公共目录 `/ZyNova/.Minecraft`，需所有文件访问权限 | 默认应用外部目录，可选游戏目录 |
| Java 运行时 | 内置 8 / 17 / 21 / 25 | 内置 8 / 17 / 21 / 25，2.9 起更新 |
| 账号与密钥 | 微软 / 离线 / 第三方 + 衣橱；密钥经 Android Keystore 加密 | 微软 / 离线 / 第三方 + 衣橱；令牌存 Room 数据库 |
| 文档与语言 | 中英文档各 86 篇、5 个语言介绍页，官网中英日三语 | README 中文 / 英文 / 繁体中文，翻译经 Weblate |

按用途选：只玩原版 / 整合包下载正式版通用包；爱装模组用快捷安装 / 收藏下载；想联机先试陶瓦 / 樱花；爱折腾再看实验性功能。最新正式版：28.9.5。

</details>

<p align="center"><sub>请以实际为准。</sub></p>

<p align="center"><sub>📜 <a href="LICENSE">GPL-3.0 + 第七条附加条款</a> · <a href="TRADEMARK.md">商标</a> · 基于 <a href="https://github.com/ZalithLauncher/ZalithLauncher2">ZalithLauncher2</a> · <a href="meta/THIRD_PARTY_NOTICES.md">第三方许可</a></sub></p>

## 贡献者

- [@zzy89216-gif](https://github.com/zzy89216-gif)：维护者。
- [@chalkyduke-dot](https://github.com/chalkyduke-dot)：LWJGL 3.4.1 原生库更新（提交已合并进主线）。
- [@Zynova-Dev](https://github.com/Zynova-Dev)：历史开发提交。
- [@MuseAiBot](https://github.com/MuseAiBot)：AI 智能体提交身份（维护者指挥、验收后合并）。

贡献者名单只记有合并记录的人（PR 合并、插件上架、翻译或文档合并）；真机定位问题、测测试版的进更新日志特别感谢；赞助单独感谢，不换名号。

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova 贡献者" />
</a>

## ⭐ 星标历史

<p align="center">
  <a href="https://www.star-history.com/?repos=zzy89216-gif%2FZyNova&type=date&legend=top-left">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=zzy89216-gif/ZyNova&type=date&theme=dark&legend=top-left" />
      <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=zzy89216-gif/ZyNova&type=date&legend=top-left" />
      <img src="https://api.star-history.com/chart?repos=zzy89216-gif/ZyNova&type=date&legend=top-left" width="720" alt="ZyNova Star History" />
    </picture>
  </a>
</p>

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
