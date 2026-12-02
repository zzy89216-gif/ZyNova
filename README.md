<p align="center"><sub>
<a href="README_EN.md">English</a> · <b>简体中文</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a><br>
<a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="docs/assets/icon.png" width="120" alt="ZyNova"></p>

# ZyNova

**Android 上的 Minecraft: Java Edition 启动器** · 基于 ZalithLauncher2 自行维护发布 · GPL-3.0

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

设计只有一句：**少点几下**。先替你判断，判断不了再问一次；装游戏、装模组、理依赖、读崩溃日志，尽量交给 AI。

## 快速开始

1. 从 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 下载 APK（Android 8.0+）。
2. 首次启动：地区检查 → **允许「所有文件访问」** → 三份条款各自滑到底并勾选 → 选年龄段。
3. 登录（微软 / LittleSkin / 离线）→ 选或让 AI 装一个版本 → 启动。

游戏数据固定在 `/storage/emulated/0/ZyNova/.Minecraft`；老用户升级会先走一次迁移，进度走完点「下一步」。

## 能做什么

| | |
|---|---|
| **AI Agent** | 默认 DeepSeek，53 个工具：装游戏 / 整合包 / 模组、改设置、读日志、启动、控制音乐 |
| **一键安装** | 资源与整合包一步装完，自动解析并下载必需前置 |
| **渲染器** | 自动 / MobileGlues / Ironized Zink / GL4ES / LTW（实验性，仅 arm64） |
| **内容与联机** | 收藏与本地归档、音乐播放器、最近游玩世界与自定义主页卡片；陶瓦 / 樱花联机 |
| **数据与网络** | 游戏数据在公共目录、日志在 `/ZyNova/logs`；国内网络按需走镜像，缺文件自动回退官方 |

## 校验安装包

Release APK 长期由同一张证书签名。用 `apksigner verify --print-certs ZyNova-<版本>.apk`（没有 SDK 时用 `keytool -printcert -jarfile`）核对证书 SHA-256：

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

指纹对不上就不要安装，换回 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 重新下载。这张证书对应上游公开的默认密钥，只能用于识别「被换成别家签名」的包；下载始终以本仓库 Releases 为准。

## 版本与文档

28.5.0 起 Minecraft 26.4 系列可正常启动，新增「模组 API 锁死」开关，并同步上游修复与键位布局兼容；详见 [CHANGELOG.md](meta/CHANGELOG.md)。

用户文档 [中文](docs/zh/README.md) · [English](docs/en/README.md) ｜ 开发与发版 [AGENTS.md](AGENTS.md) · [仓库结构](meta/REPO_MAP.md) ｜ [第三方声明](meta/THIRD_PARTY_NOTICES.md) ｜ [许可证](docs/zh/licenses.md)

## 反馈与许可证

反馈：[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) ｜ 邮箱 <ZyNovaLauncher@outlook.com> ｜ 赞助 <https://afdian.com/a/hizzy>

GPL-3.0；第三方组件的许可证与使用边界见 [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md)（陶瓦联机 Terracotta 为 AGPL-3.0，本项目原样分发其二进制）。

**ZyNova — Context First. Less Steps.**
