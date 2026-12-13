<p align="center">
  <img src="docs/assets/readme/header.png" width="760" alt="ZyNova">
</p>

<p align="center">
  <b>为 Android 打造的 Minecraft: Java Edition 启动器</b><br>
  基于 ZalithLauncher2 · 非官方 · GPL-3.0 开源
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest/download/ZyNova-28.6.1.apk"><img src="docs/assets/readme/download.png" width="760" alt="下载最新正式版 APK（Android 8.0+）"></a>
</p>

<p align="center"><sub>
当前版本 <b>28.6.1</b> 正式版 · Android 8.0+ · 通用 APK · <a href="https://github.com/zzy89216-gif/ZyNova/releases">所有版本</a><br>
需要自备 Minecraft: Java Edition。请只从本仓库 Releases 或官方渠道下载，其他来源的安装包不是 ZyNova。
</sub></p>

<p align="center">
  <a href="docs/zh/README.md">安装指南</a> ·
  <a href="docs/zh/README.md">用户文档</a> ·
  <a href="meta/CHANGELOG.md">更新日志</a> ·
  <a href="https://discord.gg/dbHTAPYNYJ">Discord</a> ·
  <a href="https://x.com/ZyNovaProject">X</a> ·
  <a href="https://afdian.com/a/hizzy">赞助</a>
</p>

<p align="center"><sub>
语言 / Languages: <a href="README_EN.md">English</a> · <b>简体中文</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a> · <a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="docs/assets/readme/preview.jpg" width="880" alt="ZyNova 主界面：最近游玩、Minecraft 新闻、启动游戏">
</p>

<p align="center">
  <img src="docs/assets/readme/preview-ai.jpg" width="880" alt="ZyNova AI 助手：装游戏、装模组、改设置、修崩溃">
</p>

<p align="center">
  <img src="docs/assets/readme/features.png" width="880" alt="53 个 AI 工具 · 5 种渲染方案 · 一键安装">
</p>

## 能做什么

- **AI Agent**：默认 DeepSeek，53 个工具：装游戏 / 整合包 / 模组、改设置、读日志、启动、控制音乐
- **一键安装**：资源与整合包一步装完，自动解析并下载必需前置
- **渲染器**：自动 / MobileGlues / Ironized Zink / GL4ES / LTW（实验性，仅 arm64）
- **内容与联机**：收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机（PCL 与红石为实验性）
- **数据与网络**：游戏数据在公共目录、日志在 `/ZyNova/logs`；国内网络按需走镜像，缺文件自动回退官方

## 本版更新（28.6.1）

**安全与稳定性修复。**

- 账号库 / AI 审计日志不再随云备份离开设备
- AI 文件工具的可写范围收窄，删除改为进回收站
- 审计日志与 frpc 日志脱敏
- 日志上传的 2MB 守卫修正
- 本地 authlib 服务只绑回环
- 网页抓取逐跳校验重定向
- 归档解压增加体积与条目上限
- 修复外置账号字段残缺时被误报「刷新失败」、认证服地址 path 被转小写、AI 主循环无轮数上限

## 下载与首次启动

- 页面顶部的按钮直接下载最新正式版 APK；其他版本可在 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 里选择。
- 直接安装（Android 8.0+），首次启动按提示完成地区检查、存储权限、三份声明与年龄选择。

## 校验安装包

Release APK 长期由同一张证书签名，用 `apksigner verify --print-certs ZyNova-<版本>.apk`（无 SDK 时用 `keytool -printcert -jarfile`）核对证书 SHA-256：

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

指纹不符请不要安装，换回 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 重新下载；发布页如附 SHA256SUMS，可一并核对 APK 的 SHA-256。

## 文档

[中文用户文档](docs/zh/README.md) · [English docs](docs/en/README.md) · [CHANGELOG](meta/CHANGELOG.md) ｜ [第三方声明](meta/THIRD_PARTY_NOTICES.md) ｜ [安全说明](SECURITY.md)

## 反馈

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [赞助](https://afdian.com/a/hizzy)

## 许可证

GPL-3.0；第三方组件与各自的许可证见 [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md)（陶瓦联机 Terracotta 为 AGPL-3.0，原样分发）。

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>

