<p align="center"><sub>
<a href="README_EN.md">English</a> · <b>简体中文</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a><br>
<a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="docs/assets/icon.png" width="120" alt="ZyNova"></p>

# ZyNova

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.8-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.8)

**基于 ZalithLauncher2 的 Minecraft: Java Edition Android 启动器（非官方，GPL-3.0）；当前为 28.5.8 预发行版。**

**本版更新**：修复 Android 8–10 打开启动器即崩溃；游戏在后台时点「启动游戏」直接回到原游戏（顶栏标题旁新增「返回游戏」）；游戏内「多人联机」改为游戏内全屏页，关闭或按返回一步回游戏；设置侧边栏新增「按键布局」独立入口；关于页移除吉祥物。另同步一批上游修复：下载超时、离线账号换肤 UUID、Java 运行时回退、渲染器库名与 EGL 常量等。联机页 UI 放大并修复「再打开只看到退出」的状态残留；「返回游戏」移到顶栏「主界面」旁且所有页面可见；联机页底部新增 **PCL 联机** 与 **红石联机**（实验性）。

## 下载

- 从 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 下载 APK（Android 8.0+）；直接安装，首次启动按提示完成地区检查、存储权限、三份声明与年龄选择。

## 能做什么

- **AI Agent**：默认 DeepSeek，53 个工具：装游戏 / 整合包 / 模组、改设置、读日志、启动、控制音乐
- **一键安装**：资源与整合包一步装完，自动解析并下载必需前置
- **渲染器**：自动 / MobileGlues / Ironized Zink / GL4ES / LTW（实验性，仅 arm64）
- **内容与联机**：收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机（PCL 与红石为实验性）
- **数据与网络**：游戏数据在公共目录、日志在 `/ZyNova/logs`；国内网络按需走镜像，缺文件自动回退官方

## 校验安装包

Release APK 长期由同一张证书签名，用 `apksigner verify --print-certs ZyNova-<版本>.apk`（无 SDK 时用 `keytool -printcert -jarfile`）核对证书 SHA-256：

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

指纹不符请不要安装，换回 [Releases](https://github.com/zzy89216-gif/ZyNova/releases) 重新下载；发布页如附 SHA256SUMS，可一并核对 APK 的 SHA-256。

## 文档

[中文用户文档](docs/zh/README.md) · [English docs](docs/en/README.md) · [CHANGELOG](meta/CHANGELOG.md) ｜ [第三方声明](meta/THIRD_PARTY_NOTICES.md)

## 反馈

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [赞助](https://afdian.com/a/hizzy)

## 许可证

GPL-3.0；第三方组件与各自的许可证见 [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md)（陶瓦联机 Terracotta 为 AGPL-3.0，原样分发）。

**ZyNova — Context First. Less Steps.**
