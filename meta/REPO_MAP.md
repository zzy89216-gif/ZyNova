# 仓库结构

根目录只保留「入口文件」和「工程入口」；源码、文档、维护资料都放在二级目录里。

## 根目录（一级）

| 条目 | 用途 |
|---|---|
| [`README.md`](../README.md) / [`README_EN.md`](../README_EN.md) | 项目介绍、下载与版本说明（中 / 英，中文为默认主语言） |
| [`AGENTS.md`](../AGENTS.md) | 接手必读：状态、发版流程、文档规则、历史决定 |
| [`SECURITY.md`](../SECURITY.md) | 安全说明、漏洞报告渠道与已公开事件记录 |
| [`website/`](../website/README.md) | 官方网站源码（React + Vite，推送后自动发布到 GitHub Pages 与 Cloudflare Pages 镜像（zynova-launcher.pages.dev）） |
| `build.gradle.kts` / `settings.gradle.kts` | 根构建脚本与子项目声明 |
| `gradle.properties` / `gradle/` / `gradlew` / `gradlew.bat` | 根工程属性与 Gradle Wrapper |
| `LICENSE` | GPL-3.0 + 第七条附加条款全文（附加条款 + GPL-3.0 原文） |
| [`TRADEMARK.md`](../TRADEMARK.md) | 商标使用政策（含同名 ZyNova 说明） |
| [`CONTRIBUTING.md`](../CONTRIBUTING.md) | 贡献者协议（贡献即同意 GPL-3.0 + 第七条附加条款） |
| `.github/` | CI 工作流与 Issue 模板（`.gitignore` 为忽略规则） |
| `docs/` | 用户文档、文档中心与图片资源（见下） |
| `i18n/` | 日/韩/繁 3 种语言的项目介绍页，中英在根目录（见下） |
| `meta/` | 维护资料：变更日志、架构历史、第三方声明、本文件 |
| `modules/` | Gradle 源码模块 + 代码溯源三层（见下，先读 [`modules/README.md`](../modules/README.md)） |
| `examples/` | 示例与示范插件（独立工程，不纳入主构建，见 [`examples/README.md`](../examples/README.md)） |
| `plugins/` | 插件工坊索引与上架清单（`listings/` 一个插件一个 JSON，CI 生成 `index.json`） |
| `announcement.json` | 应用内远程公告源文件（**路径不能搬**：CI 复制到 `website/public/`、客户端与校验脚本都认根目录这份；改内容必须换 id，官网镜像由 CI 同步不要手改） |
| `NOTICE` / `robots.txt` | 版权声明 / 爬虫规则（根目录惯例位置，保留原位） |

## 维护资料 `meta/`

| 文件 | 用途 |
|---|---|
| [`CHANGELOG.md`](CHANGELOG.md) | 更新日志（按版本、分新增 / 变更 / 修复 / 说明） |
| [`HANDOFF.md`](HANDOFF.md) | 主交接文档：架构与历史，模块说明、每个版本做了什么 |
| [`HANDOFF_BRIEF.md`](HANDOFF_BRIEF.md) | 交接简要：现状速览；与主交接文档一起更新，不许只改一份 |
| [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) | 第三方开源声明（另有 APK 内副本，两处必须同步） |
| [`REPO_MAP.md`](REPO_MAP.md) | 本文件：仓库结构与放置约定 |
| [`CODE_PROVENANCE.md`](CODE_PROVENANCE.md) | 代码来源分类清单：上游原样/原创新增/上游修改，物理分离布局 |
| [`official-signature.json`](official-signature.json) | 官方签名证书 SHA-256（启动时防盗版校验用，勿改） |
| [`README.md`](README.md) | 本目录索引与冲突时谁是准绳 |
| [`AGENTS_DETAILS.md`](AGENTS_DETAILS.md) | AGENTS 功能清单与历史决定（原文迁出，防 AGENTS 过大） |
| [`patches/`](patches/) | 维护用补丁存档 |
| [`research/`](research/) | 维护用研究记录：上游同步清单、依赖审计、PCL-CE / 红石联机协议评估 |

## 源码模块 `modules/`

先读 [`modules/README.md`](../modules/README.md)：里面分主线 Gradle 子项目、代码溯源三层、独立一家三类，**不要混、不要搬**。

### 主线（Gradle 子项目）

| 目录 | 用途 |
|---|---|
| `modules/ZalithLauncher/` | 主应用模块：启动器 UI、游戏管理、AI Agent、渲染器、联机等 |
| `modules/ColorPicker/` | 颜色选择器组件（主题自定义用） |
| `modules/InputMap/` | 输入映射组件（控制布局用） |
| `modules/LayerController/` | 图层 / 视图控制组件 |
| `modules/LWJGL/` | LWJGL 相关补丁与多版本模块 |
| `modules/Terracotta/` | 陶瓦联机（AGPL-3.0，原样分发） |
| `modules/ZalithLauncher2-Original/` | **溯源层**：上游原样代码（对照基线），不是 Gradle 子项目 |
| `modules/ZalithLauncher2-Modified/` | **溯源层**：上游被改过的文件，不是 Gradle 子项目 |
| `modules/ZyNova/` | **溯源层**：ZyNova 原创新增代码，不是 Gradle 子项目 |
| `modules/ZyNovaSimpleVoiceChat/` | Simple Voice Chat 安卓原生库一家（实验性）：原创 JNI 桥源码、重编脚本与逐库许可证原文；非 Gradle 子项目，编出的四个 `.so` 在 `modules/ZalithLauncher/src/main/jniLibs/arm64-v8a/` 打包，启动器侧兼容逻辑在 `modules/ZyNova/` 覆盖层 |

## 文档 `docs/`

| 目录 / 文件 | 用途 |
|---|---|
| `docs/zh/`、`docs/en/` | 用户文档，各 88 篇 + 许可证目录各 66 篇，文件名一一对应并登记在各自 `README.md` 索引 |
| `docs/README.md` | 文档中心入口（中英索引对照） |
| `docs/assets/` | README 与文档使用的图标、赞助码等图片资源 |

## 多语言 `i18n/`

| 目录 / 文件 | 用途 |
|---|---|
| `i18n/<语言>/README.md` | 各语言的项目介绍页（ja/ko/zh-Hant 3 种语言目录） |
| `i18n/README.md` | 语言索引 |

## 边界与同步（改一处要带哪几处）

| 改动 | 必须同步 |
|---|---|
| 功能 / 界面文案 | 应用内中英日文案 + `docs/zh` 与 `docs/en` 成对 + `website/` 三语文案（发版时） |
| 版本号 / 下载链接 | `modules/ZalithLauncher/gradle.properties`（唯一来源）→ README 五语、i18n 介绍页、`website/src/config/releases.ts`、CHANGELOG |
| 公告 | 只改根目录 `announcement.json` 并换 id，官网镜像 CI 自动复制，不要手改 `website/public/announcement.json` |
| 插件协议 / 工坊规则 | `docs` 中英插件文档 + `examples/` 示例 + `plugins/` 校验（Plugin Index Check） |
| 第三方库增删 | `meta/THIRD_PARTY_NOTICES.md` + APK 内副本两处同步 |

根工程名是 `ZyNova`（`settings.gradle.kts` 的 `rootProject.name`）；主应用子项目仍叫 `:ZalithLauncher`，是上游模块名，CI 任务与源集路径都按它走，不要改。

## 生成物（不提交）

`build/`、`modules/*/build/`、`.gradle/`、`local.properties`、签名密钥等由 `.gitignore` 忽略；不要提交构建产物。

## 放置约定

1. 新增用户文档：`docs/zh/` 与 `docs/en/` **成对新增**，并在两边 `README.md` 索引登记。
2. 新增语言介绍页：`i18n/<语言>/README.md`，并在 `i18n/README.md` 登记。
3. 新增源码模块：放到 `modules/` 下，在 `settings.gradle.kts` 声明 `projectDir`，并在
   `meta/HANDOFF.md` 记录用途。
4. 维护资料（变更日志 / 架构历史 / 第三方声明 / 本结构说明）只放 `meta/`；根目录不再新增同类文件。
5. 图片资源只放 `docs/assets/`，文档与 README 用相对路径引用。
6. 改动任何路径后，检查 `docs/`、`README`、`meta/` 与 `.github/` 中的引用，保证坏链为 0、CI 路径同步。
