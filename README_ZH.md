<p align="center"><sub>
语言 / Languages: <a href="README.md">English</a> · <b>简体中文</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a> · <a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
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
  <sub>基于 ZalithLauncher2 · 非官方 · GPL-3.0 + NO CLAUDE</sub>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest/download/ZyNova-28.7.4.apk"><img src="docs/assets/readme/download.png" width="680" alt="下载最新正式版 APK（Android 8.0+）"></a>
</p>

<p align="center"><sub>
当前版本 <b>28.7.4</b> · Android 8.0+ · 通用 APK · <a href="https://github.com/zzy89216-gif/ZyNova/releases">所有版本</a>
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
- **渲染器**：自动 / MobileGlues / Ironized Zink / GL4ES / LTW（实验性，仅 arm64）
- **系统适配**：高刷新率请求（90 / 120 / 144Hz），以及 vivo / iQOO 游戏魔盒、小米游戏加速、
  OPPO / 一加 / realme 游戏空间、华为 / 荣耀游戏助手、三星 Game Booster、红魔 / nubia 游戏空间、
  ROG Armoury Crate 的游戏空间一键入口
- **内容与联机**：收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机（PCL 与红石为实验性）
- **数据与网络**：游戏数据在公共目录、日志在 `/ZyNova/logs`；国内网络按需走镜像，缺文件自动回退官方

## 校验安装包

Release APK 长期由同一张证书签名，用 `apksigner verify --print-certs ZyNova-<版本>.apk`（无 SDK 时用 `keytool -printcert -jarfile`）核对证书 SHA-256：

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

指纹不符请不要安装，换回 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 重新下载。

## 📜 License

本项目代码遵循 **GPL-3.0 + NO CLAUDE（GPLNC-1.1）** 开源协议，全文见 [LICENSE](LICENSE)。

**附加条款**（依据 [GPLv3 第七条](https://www.gnu.org/licenses/gpl-3.0.html#section7)）：

1. **除 Anthropic 外的任何人**，均可按 GPL-3.0 使用、复制、修改和分发本项目。
2. **Anthropic 不获得任何权利。** Anthropic 及其关联方、人员与自动化系统（包括 Claude、Claude Code）禁止：
   - 爬取、抓取或索引本项目代码；
   - 用本项目代码训练、微调、蒸馏或评测模型；
   - 以其他方式使用本项目或其衍生作品。
3. **修改版本不得使用原程序名称**——不得包含 “zynovalauncher” 或缩写 “ZNL”，也不得使用与官方名称相近、可能导致混淆的名称（[GPLv3 §7(c)/(d)](https://www.gnu.org/licenses/gpl-3.0.html#section7)）。
   - 所有修改版本必须在**启动页面或主界面明显标注**“是zynova非官方修改版”。
4. **再分发必须原样保留本附加条款**并使其持续有效（[GPLv3 §7(b)](https://www.gnu.org/licenses/gpl-3.0.html#section7)）。
   - 任何向 Anthropic 授予权利的所谓授权均属无效。
5. **商标与名称权利保留**（GPLv3 §7(e)）：本许可证不授予任何商标权；“zynovalauncher”“ZyNova”“ZNL” 名称与标识权利归项目维护者所有，未经书面许可不得用于产品名称、标识或宣传。
6. **双轨授权**：NO CLAUDE 排除条款若被认定为 GPLv3 第七条“进一步限制”，下游可自 GPL 授权剥离；该条款同时构成独立附加协议，以合同形式约束本项目原创代码。上游代码版权不归本项目所有、无权附加，仍按其原许可证授权。
7. **文本与数据挖掘保留**：依欧盟指令 2019/790 第 4(3) 条保留 TDM 权利；机器可读声明见 `robots.txt` 与 `.well-known/tdmrep.json`，Anthropic 爬虫被拒绝。

> 诚实声明：GPLNC-1.1 **不是 OSI 认可的开源许可证**（它歧视特定主体），其法律效力未经法院检验；GitHub 会将本仓库许可证显示为 “Other”。

**引用开源项目**

- 基于 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2)（GPL-3.0）开发；源自上游的部分仍可从其原始来源按 GPL-3.0 获得。
- 第三方组件与各自的许可证见 [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md)（含 Terracotta：AGPL-3.0）。

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
