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
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.7.5/ZyNova-28.7.5.apk"><img src="docs/assets/readme/download.png" width="680" alt="下载最新正式版 APK（Android 8.0+）"></a>
</p>

<p align="center"><sub>
最新正式版 <b>28.7.5</b> · 测试版 <a href="https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.11">28.7.11（预发布）</a> · Android 8.0+ · 通用 APK · <a href="https://github.com/zzy89216-gif/ZyNova/releases">所有版本</a>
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
  <img src="docs/assets/readme/features.png" width="860" alt="53 个 AI 工具 · 5 种渲染方案 · 一键安装">
</p>

## 能做什么

- **AI Agent**：默认 DeepSeek，53 个工具：装游戏 / 整合包 / 模组、改设置、读日志、启动、控制音乐
- **一键安装**：资源与整合包一步装完，自动解析并下载必需前置
- **渲染器**：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo（实验性）/ Krypton Wrapper / MobileGL（实验性），后四者仅 arm64；内置 Vulkan 驱动 Turnip / PanVK（Mali）/ PurpleVK（Adreno）
- **系统适配**：高刷新率请求（90 / 120 / 144Hz），以及 vivo / iQOO 游戏魔盒、小米游戏加速、
  OPPO / 一加 / realme 游戏空间、华为 / 荣耀游戏助手、三星 Game Booster、红魔 / nubia 游戏空间、
  ROG Armoury Crate 的游戏空间一键入口
- **内容与联机**：收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机（PCL 与红石为实验性）
- **插件（实验性，28.7.6 预发行起，正式版暂未包含）**：独立安装的扩展 APP，在自己的进程运行——主页卡片、主题颜色、独立页面与启动器事件，设置里只有一个启用开关、配置在插件自己页面，启用需警告 + 锁屏验密；永远碰不到账号令牌与 API 密钥。28.7.10 测试版起首界面可被插件接管（侧边栏/启动按钮/顶栏/背景/主页排版可改，下载与设置页保持官方原样）：JSON 抄模板给普通人改、Python 高级模式彻底自定义，两者都是 APK 插件内部写法；含 `skin_preview` 皮肤 3D 模型组件（宿主渲染当前账号皮肤）。另有公告通知（一直通知/展示一次、点空白退出）。插件工坊在设置 → 插件左上角小卡片进入，作者按 [`plugins/README.md`](plugins/README.md) 提 PR 上架（一插件一 JSON）。已安装与工坊列表均可关键词搜索（名称 / 简介 / 包名，工坊另含作者）。基础插件能力已真机验证；首界面接管/Python 为实验性，真机验证中。协议未冻结、接口可能调整，请谨慎启用第三方插件。28.7.11 测试版起工坊当前为 0 条（原两个条目已下架）；已装「ZL2 风格主页（非官方）」的用户升级后自动回退默认主页并收到一次性卸载提示。另含开场页 v7、新版启动卡片与人物模型（设置可切新版/旧版，新用户默认新版、老用户升级默认旧版；长按模型弹不透明设置面板，动画预设含游泳/旋转跳/举手奔跑/举手跳跃/坐姿/「邦友的酒」彩蛋/待机随机变体，模型音效默认开）
- **数据与网络**：游戏数据在公共目录、日志在 `/ZyNova/logs`；国内网络按需走镜像，缺文件自动回退官方

## 校验安装包

Release APK 长期由同一张证书签名，用 `apksigner verify --print-certs ZyNova-<版本>.apk`（无 SDK 时用 `keytool -printcert -jarfile`）核对证书 SHA-256：

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

指纹不符请不要安装，换回 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 重新下载。

## 📜 License

本项目代码遵循 **GPL-3.0（附加条款见 LICENSE）** 开源协议，全文见 [LICENSE](LICENSE)。

**附加条款**（依据 [GPLv3 第七条](https://www.gnu.org/licenses/gpl-3.0.html#section7)）：

1. **免责（§7(a)）**：软件按「现状」提供，无任何担保；使用风险自负，包括账号、存档与设备问题。
2. **保声明（§7(b)）**：再分发须保留版权声明、许可证文本与归属标注，不得移除或遮挡；应用内「关于 / 开源与合规」页法律声明须保留，原作者归属行不得删除。
3. **改版标注（§7(c)）**：修改版名称不得包含 “zynovalauncher” 或 “ZNL” 及相近混淆名称；须在启动页或主界面明显标注“是zynova非官方修改版”；不得冒充官方版本、不得接入官方更新源，须更换包名与更新地址。
4. **名称宣传限制（§7(d)）**：未经许可，不得用作者名义或 ZyNova 名称为修改版背书、宣传或暗示官方合作。
5. **商标保留（§7(e)）**：“ZyNova”“zynovalauncher”“ZNL” 名称与图标标志权利保留，不授予商标权；修改版须更换图标，不得沿用官方图标。见 [TRADEMARK.md](TRADEMARK.md)——注意存在多个不同领域的同名 “ZyNova” 产品/公司，本项目与它们无任何关联，不声称全球独占。
6. **赔偿（§7(f)）**：分发者若额外承诺担保或责任，须自行承担并赔偿原作者。

附加条款仅适用于维护者拥有版权或获充分授权的原创材料，不改变上游/第三方原许可证；不撤销或削减接收者依 GPL-3.0 已取得的权利（满足条件时不可撤销）；代码授权不授予商标权，版权许可与名称/标识/官方身份相互独立；不追溯撤销此前版本既有授权。适用范围与归属以实际发布的许可证文件和源代码声明为准。



**引用开源项目**

- 基于 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2)（GPL-3.0）开发；源自上游的部分仍可从其原始来源按 GPL-3.0 获得。
- 第三方组件与各自的许可证见 [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md)（含 Terracotta：AGPL-3.0）。

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
