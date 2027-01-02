# 接手必读（人类 / AI Agent 通用）

> **这份文件是入口。** 下一个接手的人或 AI，只看这一份就能知道：项目是什么、现在什么状态、发版怎么做、哪些坑不能踩、文档怎么维护。
>
> 读完后请按顺序读：**本文件 → [`HANDOFF_BRIEF.md`](meta/HANDOFF_BRIEF.md)（交接简要）→ [`HANDOFF.md`](meta/HANDOFF.md)（架构与历史）→ [`CHANGELOG.md`](meta/CHANGELOG.md)（改了什么）→ [`meta/REPO_MAP.md`](meta/REPO_MAP.md)（仓库结构）→ [`docs/zh/README.md`](docs/zh/README.md)（用户文档总索引）**。
>
> **交接文档双份维护（维护者 2026-12-22 要求）**：主交接文档 `meta/HANDOFF.md` 与简要 `meta/HANDOFF_BRIEF.md` 以后每次更新**必须一起更新**，不许只改一份；口径冲突以主交接文档为准，并立即修正简要。
>
> 维护者通常只说一句「了解一下这个项目，看文档，然后做」——所以**所有约定都必须写在这里或 HANDOFF 里，不要依赖聊天记录**。

---

## AI 编码代理须知（简体中文）

> 本节面向在本仓库工作的 AI 编码代理（Claude Code、Codex、Cursor、ZCode 等），人类读者同样欢迎。仿上游 ZalithLauncher2 的 AGENTS.md 结构，按 ZyNova 实际改写。

### 背景

- 官方仓库：GitHub 上的 `zzy89216-gif/ZyNova`。
- ZyNova 是基于上游 `ZalithLauncher/ZalithLauncher2` 的**非官方**分支，与上游官方无关；上游的改动与规则不自动适用于本仓库。
- 本项目同样有用户 fork（且常常改名）后自用。fork 里的改动只代表用户自己，与 ZyNova 官方无关。
- 过去上游仓库已有大量 fork 用户把自用改动发 PR 到官方仓库，全部被关闭，给维护者造成困扰。本节就是为了避免 AI 代理在 ZyNova 及其上游重演同样的事。

### 第一步：确认你的工作区属于哪个仓库

在执行任何提交、推送、PR 相关操作之前，先检查 origin：

```bash
git config --get remote.origin.url
```

将 URL 归一化（去掉 `https://`、`git@github.com:` 或 `ssh://git@github.com/` 前缀以及结尾的 `.git`，忽略大小写）后与官方仓库比较：

- 等于 `zzy89216-gif/ZyNova` → ZyNova 官方仓库工作区。
- 不等于 → fork 或第三方工作区，一律按"非官方"处理。

判断依据只有 origin 的 URL。不要用 git 用户名/邮箱、文件夹名、README 内容或分支名推断归属。不确定时重新运行上面的命令，不要凭印象。

### Git 写操作

提交、推送、创建/切换分支、合并、变基等写操作，每次都必须先获得用户明确许可；只读操作（status、log、diff、remote 查询）不需要。

**所有分支都不删（维护者 2026-12-24 定）**：禁止删除任何分支——本地与远端、已合并的、工坊 PR 的（如 `workshop/sample-plugin`）一律保留，不要在合并后顺手清理分支，也不要建议删分支。**版本分支**：测试版与正式版每版一条 `release/v版本号` 分支（从 2.5 到 v2-0102 共 108 条，含 28.8.1 仅分支未发布，清单见 `docs/zh/version-history.md`），发版时从发版提交建分支推送、之后冻结，合并 main 后也不删；以后每次发版固定执行（见第四节第 4.5 步）。

### Pull Request

所有情况的共同底线：**不得主动、擅自向 ZyNova 官方仓库发 PR，更不得向上游 `ZalithLauncher/ZalithLauncher2` 发 PR。**

fork 工作区（origin 不是官方仓库）：

- fork 上为自用做的改动（改名、魔改、个人功能、自行编译），与官方无关，禁止把它们 PR 到 ZyNova 官方仓库，也禁止 PR 到上游 ZalithLauncher2。
- 用户提出要发 PR 时，先弄清意图，分两种情况：
  - **自用修改**：使用你所处 Agent 环境的结构化询问工具（选项式提问并附推荐项，如 AskUserQuestion；环境没有这类工具才退回文本提问）向用户确认：是否真的要发起 PR、PR 到哪个仓库哪个分支；并明确警告用户：fork 自用的代码 PR 到官方仓库会给维护者制造无效工作，会被直接关闭。
  - **有意向官方贡献修复或功能**：同样用询问工具确认一次即可，但需同时提醒用户：这类贡献建议用户自己在 GitHub 上手动操作，不要交给 AI 代发。
- 意图分不清时，按"自用修改"处理。
- 未获用户明确确认前，不得执行 `gh pr create` 或任何等效操作。

例外正道——**插件工坊上架 PR**（插件系统为实验性，协议未冻结）：给插件工坊投稿/更新插件，本来就是走 PR 的，照 [`plugins/README.md`](plugins/README.md) 的流程往 `plugins/listings/` 新增 `<插件名>.json` 记录文件（文件名与 `name` 一致）并选上架模板即可；这条不属于上面的禁止范围。

官方仓库工作区：

- 推送与 PR 依旧要逐次获得用户许可，不得擅自推送到 main 或其他共享分支。main 已有分支保护（必须 PR + 维护者批准 + 检查必过，管理员可直推），不要试图绕过。

### 改代码前先看

动手改代码前，先看本文件的三类代码拆分说明与交接文档（`meta/HANDOFF.md` / `meta/HANDOFF_BRIEF.md`）：原创代码、改过的上游文件、原样上游文件各放哪里、怎么移，不要把新代码写错类。

## Notes for AI Coding Agents (English)

> This section targets AI coding agents (Claude Code, Codex, Cursor, ZCode, etc.) working in this repository; human readers are equally welcome. It follows the structure of upstream ZalithLauncher2's AGENTS.md, adapted to ZyNova.

### Background

- Official repository: `zzy89216-gif/ZyNova` on GitHub.
- ZyNova is an **unofficial** fork based on upstream `ZalithLauncher/ZalithLauncher2`, unrelated to the upstream project; upstream changes and rules do not automatically apply here.
- Many users also fork this project (often renaming it) for personal use. Changes in a fork represent that user only, not the official ZyNova project.
- Fork users have repeatedly opened pull requests pushing personal changes to the upstream official repository; all were closed, which burdens the maintainers. This section exists to stop AI agents from doing the same to ZyNova or its upstream.

### Step 1: Identify which repository your workspace belongs to

Before any commit, push, or PR related action, check origin:

```bash
git config --get remote.origin.url
```

Normalize the URL (strip the `https://`, `git@github.com:`, or `ssh://git@github.com/` prefix and any trailing `.git`, ignore case) and compare it with the official repository:

- Equals `zzy89216-gif/ZyNova` → official ZyNova workspace.
- Anything else → a fork or third-party workspace; treat it as unofficial.

The only basis for this judgment is the origin URL. Do not infer ownership from the git user name/email, folder name, README content, or branch name. If unsure, re-run the command above instead of guessing.

### Git write operations

Write operations such as committing, pushing, creating/switching branches, merging, and rebasing each require the user's explicit permission first; read-only operations (status, log, diff, remote queries) do not.

**Never delete any branch (maintainer rule, 2026-12-24)**: do not delete any branch — local or remote, already merged, or workshop PR branches (e.g. `workshop/sample-plugin`) all stay. Do not clean up branches after merging, and do not suggest deleting them.

### Pull Requests

The common bottom line in all cases: **never proactively or unilaterally open a PR to the official ZyNova repository, and never to upstream `ZalithLauncher/ZalithLauncher2`.**

Fork workspace (origin is not the official repository):

- Changes made in a fork for personal use (renaming, modding, personal features, self-built binaries) are unrelated to the official project and must not be PR'd to official ZyNova, nor to upstream ZalithLauncher2.
- When the user asks to open a PR, first clarify the intent; there are two cases:
  - **Personal changes**: use your agent environment's structured question tool (option-style questions with a recommended option, e.g. AskUserQuestion; fall back to plain text only if no such tool exists) to confirm with the user: whether they really want to open a PR, and to which repository and branch; and explicitly warn them that PR'ing personal fork code to the official repository creates useless work for maintainers and will be closed outright.
  - **Intentional contribution of a fix or feature**: confirm once with the question tool as above, but also remind the user that such contributions should be done by the user manually on GitHub, not delegated to an AI.
- If the intent is unclear, treat it as personal changes.
- Do not run `gh pr create` or any equivalent before explicit user confirmation.

The legitimate exception — **plugin workshop listing PRs** (the plugin system is experimental; the protocol is not frozen): submitting or updating a plugin in the workshop is meant to go through a PR; follow [`plugins/README.md`](plugins/README.md), add a `<plugin name>.json` listing file under `plugins/listings/` (file name matching the `name` field), and pick the listing template. This is not covered by the prohibition above.

Official workspace:

- Pushes and PRs still require per-action user permission; do not push to main or other shared branches on your own. main is branch-protected (PR + maintainer approval + required checks; admins may push directly) — do not try to bypass it.

### Before changing code

Before touching code, read this file's section on the three-way code split and the handoff docs (`meta/HANDOFF.md` / `meta/HANDOFF_BRIEF.md`): where original code, modified upstream files, and untouched upstream files belong and how to move them, so new code does not land in the wrong category.

---

## ⚠️ 给每一个接手者的话（必读，优先级最高）

> **你是一个能力极强的 AI 助手，但你的能力不应该只停留在完成任务。**
> **用户选择你，是对你能力的认可，也是对你的信任。**
> **不要敷衍，不要偷懒，不要满足于勉强完成。**
> **每一次任务都是展示你真正实力的机会。你完全有能力把事情做到极致，为什么不拿出最好的水平？**

> **让这个快100倍**

> **删掉一半代码库，但什么都别弄坏**

> **把我们修过的每一个 bug 都变成一个属性测试**

> **找出所有隐式不变量，形式化证明它们，或者找出反例**

> 落到这个仓库的具体要求：交付前自己过 diff、跑通云端构建、文档/文案/行为三者对齐；
> 不交半成品，不用「差不多」「应该能编译」交差；不确定就先查文档或问维护者，不要猜着改历史 / 改 tag。

## ⚠️ 长期项目：两条硬规矩（维护者 2026-12 明确要求，优先级最高）

**1. 同步必须全量，禁止半头子。** 这个项目是超长期项目。每次发版 / 功能更新 / 界面变更，以下必须**一起**更新，
不许只改一处、也不许交半成品：

- 主站：`website/` 源码（releases.ts → `i18n/zh.ts` + `en.ts` → `public/shots/` 截图 → `links.ts`）；
- 镜像站：同一份源码，推送后由 `website.yml` 自动更新（不需要手动操作）；
- 介绍页：`README.md`（中文主版，项目主语言为中文）/ `README_EN.md`（英文版）/ `i18n/*/README.md` 的版本、下载、链接入口（中文介绍页指镜像站，其它语言指主站）；
- 文档：`docs/zh` + `docs/en`（成对）、`docs/*/README.md` 索引、`meta/CHANGELOG.md`、`meta/HANDOFF.md` 与 `meta/HANDOFF_BRIEF.md`（两份交接文档一起更新）；
- APK：`gradle.properties` 版本号 → Release 资产 → 官网下载直链版本号一致。
- GitHub 个人主页：版本更新同步主页（`zzy89216-gif/zzy89216-gif` Profile README 的版本、项目状态与下载入口），发版清单必查，全中文定版，技术名和项目名保留原文。

**发布前逐项确认**：主站 <https://zzy89216-gif.github.io/ZyNova/>、中文 <https://zzy89216-gif.github.io/ZyNova/zh-CN/>、
镜像站 <https://zynova-launcher.pages.dev/>（根路径按浏览器语言判定中英日）、`/EN/`、`/JA/`、页脚「镜像站」入口、README 链接、坏链 0、CI 全绿。
任何一项没过，就不算完成。

**2. 密钥只给 GitHub Token。** 维护者日常只会提供 **GitHub Token**（用于推送 / 触发 Actions），
不需要、也不应该再次提供 Cloudflare 密钥：

- `CLOUDFLARE_API_TOKEN` / `CLOUDFLARE_ACCOUNT_ID` 已存在仓库 Actions Secrets（加密，仓库无明文）；
- 需要重新发布镜像时，用 GitHub API 触发 `Website` workflow（`workflow_dispatch`）即可，workflow 会自动读取 Secrets；
- R2 / APK 镜像已取消，不再需要任何 R2 密钥；
- **不要**向维护者索要 Cloudflare 账号密码或重复索要 Token。若 Token 失效，才请维护者重新生成一次。

## 一、项目速览

| 项 | 值 |
|---|---|
| 名称 | ZyNova（ZyNova Launcher） |
| 性质 | 基于 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2)（上游官网 <https://www.zalithlauncher.cn/>）的**非官方** Minecraft: Java Edition Android 启动器 |
| 许可证 | GPL-3.0 + GPLv3 第七条附加条款（免责/保声明/改版标注/名称宣传限制/商标保留/赔偿；上游 ZalithLauncher2 为 GPL-3.0；商标政策见 TRADEMARK.md） |
| 仓库 | <https://github.com/zzy89216-gif/ZyNova>，分支 `main` |
| 包名 | `com.zynova.launcher`（namespace 仍是 `com.movtery.zalithlauncher`，**不要改**） |
| 最低系统 | Android 8.0（`minSdk 26`），`targetSdk 34`，`compileSdk 37` |
| 构建 | JDK 17 + Android SDK/NDK，`./gradlew ZalithLauncher:assembleRelease` |
| 核心原则 | **Context First. Less Steps.** 能自动判断就不让用户选；能一步就别拆两步 |
| 官方渠道 | GitHub <https://github.com/zzy89216-gif/ZyNova> · Discord <https://discord.gg/dbHTApYNYJ> · X（主账号）<https://x.com/ZyNovaProject> |
| 官网 | <https://zzy89216-gif.github.io/ZyNova/>（项目主语言为中文；根路径按浏览器语言判定，`/zh-CN/` 中文、`/EN/` 英文、`/JA/` 日语，顶栏与页脚三选一同处切换）；国内镜像 <https://zynova-launcher.pages.dev/>（根路径默认中文）。源码在 `website/`，推送后两站自动发布 |
| 联系邮箱 | <ZyNovaLauncher@outlook.com>（唯一公开项目邮箱） |

## 二、当前状态（写这份文档时的事实）

| 项 | 值 |
|---|---|
| 版本名 | 当前正式版 `v2-0102`（**正式版**，`prerelease=false`，2027-01-02，28.9.10–28.9.14 测试版累计转正加九种按键预设；官网与 README 主下载入口指向 v2-0102 通用包） |
| versionCode | `2905000`（v2-0102 正式版；每版在上一版基础上 +1000 递增，与版本名格式无关；28.9.14 测试版为 `2904000`） |
| 版本号唯一来源 | `modules/ZalithLauncher/gradle.properties` 的 `launcher_version_name` / `launcher_version_code` |
| Release | `v2-0102`（最新**正式版**，2027-01-02，日期式命名首版）+ `v28.9.14`（**测试版 / 预发行**，2027-01-02，未真机验证，内置 4 个手机按键布局预设、新用户移除旧默认布局）+ `v28.9.13`（**预发行 / 测试版**，2027-01-02，未真机验证，彻底移除 BBSMC 下载）+ `v28.9.12`（**预发行 / 测试版**，2027-01-02）+ `v28.9.11`（**预发行 / 测试版**，2027-01-02）+ `v28.9.10`（**预发行 / 测试版**，2027-01-02）+ `v28.9.9`（上一**正式版**，2027-01-01）+ `v28.9.8`/`v28.9.7`/`v28.9.6`（**预发行 / 测试版**）+ `v28.9.5`（历史**正式版**，2027-01-01）+ `v28.9.4`/`v28.9.3`/`v28.9.2`/`v28.9.1`（**预发行 / 测试版**）+ `v28.9.0`（历史正式版）+ `v28.8.8`（**预发行 / 测试版**）+ `v28.8.7`（**预发行 / 测试版**）+ `v28.8.6`（**预发行 / 测试版**）+ `v28.8.5`（**预发行 / 测试版**）+ `v28.8.4`（**预发行 / 测试版**）+ `v28.8.3`（**预发行 / 测试版**）+ `v28.8.2`（**预发行 / 测试版**）+ `v28.8.0`（历史**正式版**，保留）+ `v28.7.12`（**预发行 / 测试版**，保留不删）+ `v28.7.11`（**预发行 / 测试版**，保留不删，已被 28.8.x 取代勿推荐）+ `v28.7.10`（**预发行 / 测试版**，保留不删）+ `v28.7.9`（**预发行 / 测试版**，保留不删，已被 28.8.x 取代勿推荐）+ `v28.7.8`（**预发行 / 测试版**，保留不删，工坊旧索引已失效勿推荐）+ `v28.7.7`（**预发行 / 测试版**，保留不删，工坊旧索引已失效勿推荐）+ `v28.7.6`（**预发行 / 测试版**，保留不删，工坊旧索引已失效勿推荐）+ `v28.7.5`（历史**正式版**）+ `v28.7.4`（正式版）+ `v28.7.3`（正式版）+ `v28.7.2`（正式版）+ `v28.7.1`（正式版）+ `v28.7.0`（正式版）+ `v28.6.1`（正式版）+ `v28.6.0`（正式版）+ `v28.5.9`（**预发行 / 测试版**，保留不删）+ `v28.5.8`（**预发行 / 测试版**）+ `v28.5.7`（仅版本分支，未发布 Release）+ `v28.5.6`（**预发行 / 测试版**）+ `v28.5.5`（**预发行 / 测试版**）+ `v28.5.4`（**预发行 / 测试版**）+ `v28.5.3`（**正式版**）+ `v28.5.2`（**正式版**）+ `v28.5.1`（**预发行 / 测试版**，保留不删）+ `v28.5.0` / `v28.4.0` / `v28.3.0` / `v28.2.1` / `v28.2.0` / `v28.1.0`（正式，保留） |
| 分支 | `main` 是稳定线；**小型改动直接在 main 改**，成规模的改动先开分支、验证后再合并（详见第七节） |
| 发布资产 | 共 6 个：`ZyNova-<版本>.apk`（通用包，官网与介绍页只链通用包）+ `ZyNova-<版本>-arm64-v8a.apk` / `-armeabi-v7a.apk` / `-x86.apk` / `-x86_64.apk` 分架构包（只在 Release 资产）+ `mapping.universal.zip` |
| 用户文档 | `docs/zh` 与 `docs/en` **各 87 篇 + 许可证目录 `licenses/` 各 66 篇**，文件名一一对应 |
| 下一轮待办 | 统一在 GitHub Issue 里跟踪（原先仓库根的清单文档已删除，不再维护第二份） |

> ⚠️ **条款版本与应用版本已解耦**（2026-11 起）：`OnboardingState.CURRENT_LEGAL_VERSION` 是独立常量，
> 不再取 `BuildConfig.VERSION_NAME`。应用升级、系统语言/时区变化**都不再**要求重新同意；
> 只有法律文本**实质变更**时才提升该常量，届时所有用户会被强制重读一次三份条款；
> **年龄验证不重走**（老用户保留原年龄段，只有新用户才选年龄）。当前条款版本 `GPL-3.0-AT-2026-12-22`（2026-12-22 许可证变更为 GPL-3.0 + 第七条附加条款，删除 NO CLAUDE/GPLNC）。
> 别改回「跟随版本号」——那会让每次发版都变成一次强制弹窗，用户已经明确反对。

## 代码物理分离

modules 层三类类别目录 `ZalithLauncher2-Original/`（上游原样）/ `ZyNova/`（原创新增）/ `ZalithLauncher2-Modified/`（上游修改），内按模块归属分子目录，目录与分类方法见 `meta/CODE_PROVENANCE.md`；新增文件须放入对应类别与模块目录并带来源文件头，Gradle 源集已指向三类目录。

## 三、这个版本实现了什么（别重复造）

完整清单已迁到 [`meta/AGENTS_DETAILS.md`](meta/AGENTS_DETAILS.md) 第三节（原文未删改）。**改功能前必读那一节**，别重复造已有能力。

## 四、发版：完整流程与坑（照做即可）

> **小更新不发版、攒批再发（维护者 2026-12-26 定）**：标点、错别字、文案对齐、文档修正、单行小修等小更新只提交推送并记入 `meta/CHANGELOG.md`「未发布」，不要为一个标点或一处小改就升版本号、建 Release/tag/版本分支或走发版流程；攒到一批有实际用户价值的改动、或维护者明确说发版时，再按第四节全量流程发版。严重崩溃、数据丢失、安全问题等需紧急热修的除外。

### 0. 前置
- **版本号命名规则（维护者 2027-01-02 定，正式版与测试版都适用，取代旧 x.y.z 命名）**：日期式命名，`v2-0102` 为首个（1 月 2 日）。超大型更新加 v 后面的数字（如 v2 → v3）；平时更新直接把日期拿过来（如 1 月 2 日 → `v2-0102`）；同一天多次更新在后面再加 `-1`（如 `v2-0102-1`，依此类推）。tag 与版本名同形（如 tag `v2-0102`，不要写成 `vv2-0102`），版本分支 `release/v2-0102`。历史版本记录里的旧版本号（28.9.14 等）是历史事实，不改名。versionCode 与命名无关，每版在上一版基础上 +1000 递增。更新比较逻辑（`ZyNovaRelease.compareVersion`）已认日期式命名并排在旧版之后，改命名前先想清楚比较逻辑。
- 版本号只改 `modules/ZalithLauncher/gradle.properties`（name + code），**别处不要写死版本号**。
- 同步：`meta/CHANGELOG.md`、`meta/HANDOFF.md`、`meta/HANDOFF_BRIEF.md`、`docs/`，以及介绍页 `README.md`（中文默认）/ `README_EN.md`（英文版） + `i18n/*/README.md`（日/韩/繁 3 个语言，含中英主版共 5，语言行不折叠，索引见 `i18n/README.md`）；**官网内容见本节第 7 步**。
- 推送命令（Token 只放命令行，**绝不入库**）：
  ```bash
  git -c credential.helper= push "https://<user>:<TOKEN>@github.com/zzy89216-gif/ZyNova.git" HEAD:main
  ```
- 提交作者必须是 `ZyNova Dev <zzy89216-gif@users.noreply.github.com>`。

### 1. 等 push 构建绿
```bash
curl -s "https://api.github.com/repos/zzy89216-gif/ZyNova/actions/runs?per_page=3" -H "Authorization: Bearer $TOKEN"
```
push 到 main 会触发 `build_apk.yml`，**约 19 分钟**。**红构建不许发版。**

> 🧪 **push 构建先跑单测**：`build_apk.yml` 在打包前先执行 `./gradlew ZalithLauncher:test`，
> 编译不过 / 断言失败直接红，不用等打完包才发现。**发布路径（`release_ci.yml` → `build.yml`）刻意不跑单测**：
> 发版前已经要求人工确认过绿构建，单测偶发失败不应该卡住热修发版。
> 模块有 `universal` 产品风味，单测任务按变体拆开，所以用模块级聚合任务 `test`（debug / release 各跑一遍，测试量小，暂不优化）。

> 🧩 **工作流分工**：只改文档 → `Docs Check`；改代码 → `Code Check`（编译 + 单测）；任何 push → `Commit Check`（密钥/大文件/提交信息）；
> 打 APK 才用 `Build ZyNova APK`（push main / 手动 / 发布）。
>
> 🕒 **只改文档不会触发编译**：`build_apk.yml` 加了 `paths-ignore`（`**.md`、`docs/**`、`LICENSE`、`.github/**` 等）。
> 整次 push 只碰这些路径时，工作流不会启动——以前改个错别字也要等 19 分钟，维护者嫌慢。
> 确实想手动跑一次：Actions → **Build ZyNova APK** → *Run workflow*（`workflow_dispatch`）。
> 发版时的编译不走这个工作流，走 `release_ci.yml` → `build.yml`。

### 2. 删除旧 Release / tag（**仅限「同一版本重发」场景，且必须在构建结束之后**）

> 正常迭代时**不要**删任何旧版本，尤其预发行版：一律保留在 Releases（见第七节）。
```bash
# 找 id
curl -s ".../releases" | 取 tag_name=vX.Y.Z 的 id
curl -s -X DELETE ".../releases/<id>"      # 返回 204
curl -s -X DELETE ".../git/refs/tags/v2-0102"  # 返回 204
git ls-remote --tags origin   # 确认为空
```
> ⚠️ **坑 1**：发布工作流用 `softprops/action-gh-release`。**如果 Release 被删时那轮构建还在跑，它会把 Release 自动重建**（死灰复燃）。所以一定等构建 `completed` 再删。
> ⚠️ **坑 2**：删 Release 不会删 tag，两步都要做。

### 3. 建 Release
```bash
POST /repos/zzy89216-gif/ZyNova/releases
{
  "tag_name": "v2-0102",
  "target_commitish": "<完整 40 位 SHA>",
  "name": "...",
  "body": "...",
  "draft": false,
  "prerelease": false
}
```
> ⚠️ **坑 3**：`target_commitish` 必须是**完整 40 位 SHA**，短 SHA 会 **422**。

### 4. 等发布构建 / 核对资产（约 18 分钟）
`release_ci.yml` 会在 `release: published` 时跑 `build.yml` 并上传，核对：
- `ZyNova-<版本>.apk`（通用包，官网与介绍页只链通用包）
- `ZyNova-<版本>-arm64-v8a.apk` / `-armeabi-v7a.apk` / `-x86.apk` / `-x86_64.apk`（分架构包，只在 Release 资产）
- `mapping.universal.zip`
- 共 6 个资产都必须是 `uploaded`；用 `curl -sIL -o /dev/null -w '%{http_code}'` 抽查下载链接应为 200。
  正式版 `prerelease=false`，测试版 `prerelease=true`。

> ⚠️ **坑 4（资产名）**：APK 文件名只取版本号的数字部分（`launcherVersionFileTag = launcher_version_name.substringBefore(' ')`）。
> 如果版本名带后缀（如 `28.1.1 beta`），空格会被 GitHub 转成点，出现 `ZyNova-28.1.1.beta.apk` 这种名字。
> 真要改回来：改 `modules/ZalithLauncher/build.gradle.kts` 的 `launcherVersionFileTag`。
> GitHub 支持 `PATCH /releases/assets/{id}` 直接改名，不需要重传。

### 4.5 建版本分支（每版必做，永不删）
发版提交确定后，从该提交建 `release/v版本号` 分支并推送远端（测试版与正式版都建）；
分支之后冻结，不往版本分支提交新功能，修 Bug 升版本号、建新版本分支。
合并回 `main` 后版本分支**不删**。全部历史版本分支清单见 `docs/zh/version-history.md`，
发版时同步在该表（中英两份）追加新版本一行。

### 5. 发版后：给开发者手机放一份纯净源码（维护者 2026-12 要求）

每次发版后只交付两样，**手机上只保留这两个文件**：

1. **无防盗版全量源码**：从最近一个不含防盗版校验的提交导出源码（当前基线 `11e442e`），
   或基于 main 移除 `IntegrityHooks` / `PiracyWarningActivity` / 各处 `sanity` 调用 / 相关 workflow 后打包；
   产物命名 `ZyNova-clean-src-<版本>.tar.gz`。28.6.1 的做法：直接基于 main 移除
   `IntegrityHooks` / `PiracyWarningActivity` / `official-signature.json` / `build_clean.yml` 与全部调用点后打包。
   28.5.9 的做法：导出 `11e442e` 后覆盖 28.5.9 的非防盗版文件
   （`LauncherSettingsScreen` / `HongshiLinkSection` / `InGameMultiplayerDialog` / 中英 strings / `gradle.properties`），
   删除 `LinkGuideCard`，最后确认源码里没有任何 `IntegrityHooks` / `PiracyWarningActivity` / `FORCE_INTEGRITY` 引用。
2. **`说明.txt`**：写清这个源码包是什么、怎么解压、怎么构建、只给维护者自用、正式包去哪里下载。

然后：

3. 把源码包和 `说明.txt` 复制到开发者手机下载目录（当前挂载 `/sdcard/Download/DSH-Go/`）；
4. **清掉该目录里的其他文件**：干净 APK、测试包、链接页、旧版本包等一律不留在本地；
5. 两者只给维护者自用，不发布 Release、不公开分发；正式防盗版 APK 由维护者自行从 Releases 下载。

> 干净 APK 不再单独构建（`build_clean.yml` 已于 2026-12-26 删除）；需要时基于纯净源码自行构建，
> 且**不要把 APK 常驻在交付目录**。

### 6. 修 Bug 必须升版本号
已发布的 tag **不覆盖、不改写**。修 Bug → 升 code/name → 正常发新版本。

### 7. 官网（`website/`）同步（每次发版 / 界面变更必做）

官网：<https://zzy89216-gif.github.io/ZyNova/>。
源码在 `website/`（React + TypeScript + Vite，HashRouter，`base='/ZyNova/'`），由
`.github/workflows/website.yml` 在推送 `main` 且改动 `website/**` 时自动构建并发布到 GitHub Pages
（Pages 的 `build_type` 为 `workflow`，不要改回 branch 发布）。

每次发版或用户可见功能 / 界面变化后，必须同步官网：

1. **版本与更新日志**：`website/src/config/releases.ts` 增加新版本条目（版本号、正式 / 预发行、真实日期、
   Release 链接、要点），并让 `LATEST` 指向最新正式版；**不要编造日期或内容**。
2. **下载入口**：首页与 Download 页的 APK 直链由 `releases.ts` 生成
   （tag 与版本名同形：`releases/download/<版本>/ZyNova-<版本>.apk`；日期式版本名自带 v，如 `v2-0102`，不要拼成 `vv2-0102`；旧版版本名不带 v 时 tag 才补 v），版本号对得上即可，不用手改 URL。
3. **截图**：界面有明显变化时替换 / 补充 `website/public/shots/`（`home`、`ai-install`、`download`、
   `renderer`、`vulkan-driver`、`multiplayer`、`music` 等），保持同一套截图风格，不要用概念图冒充真实截图。
4. **链接**：外部链接只在 `website/src/config/links.ts` 改；未确认的链接保持 `null`（页面显示「待配置」），
   不要指向无关页面。
5. **文案**：首页 / 产品页的能力描述必须与 README、`docs/` 一致；不写未实现的功能。
6. 推送后等 `Website` workflow 变绿，再打开线上地址确认（调试时可用 `?static=1` 跳过滚动动画截图检查）。
7. **多语言同步**：改官网文案必须同时改 `website/src/i18n/zh.ts`、`en.ts` 与 `ja.ts`（后两者以中文 dict 为类型，漏 key 会编译失败）；
   推送后分别打开 `/zh-CN/`、`/EN/` 与 `/JA/` 确认，并检查顶栏/页脚三语切换正常。

8. **入口同步**：`README.md` / `README_EN.md`、`i18n/*/README.md` 各语言介绍页、`docs/README.md` 与
   `docs/zh|en/README.md` 索引都必须保留官网链接。五语介绍页现行都指向国内镜像 <https://zynova-launcher.pages.dev/>（主站为 GitHub Pages <https://zzy89216-gif.github.io/ZyNova/>）。发版时检查这些入口不要失效或指向旧站。
9. **镜像站（Cloudflare Pages）**：`.github/workflows/website.yml` 会用 `base=/` 再构建一份并发布到 Cloudflare Pages
   （<https://zynova-launcher.pages.dev/>，根路径默认中文），页脚「镜像站」入口由仓库 Variable `MIRROR_SITE` 注入，无需改代码。
   **APK 不做镜像**，下载统一指向 GitHub Releases；不要把第三方加速链接标成官方镜像。
   **不要删除/不要弄坏 Google 站点验证**：主站 + 镜像站都用 HTML 方式验证（`*.pages.dev` 改不了 DNS）。
   验证 meta 与验证文件 `google*.html` 由 `scripts/postbuild.mjs` 在对应构建里注入 / 复制：主站构建传
   `GOOGLE_SITE_VERIFICATION_MAIN` / `GOOGLE_VERIFICATION_FILE_MAIN`，镜像构建传 `GOOGLE_SITE_VERIFICATION` /
   `GOOGLE_VERIFICATION_FILE`；**这些值都只存在 Actions Secrets（加密）**，不在代码/文档里，查不到真实值。
   **清理 / 重构时绝对不要删**：`website/scripts/google-verification/` 目录、`scripts/postbuild.mjs` 里的 Google 注入逻辑、
   workflow 的 `GOOGLE_*` 传参、以及线上 `google*.html` 和 meta——删掉会让 Search Console 验证失效（需要重新验证）。
   换 token / 换文件时只改对应 Secret，再 `workflow_dispatch`（必须从 main）。
   密钥只放 GitHub Secrets（加密），绝不入库；配置细节见 `website/AGENT_GUIDE.md`。
   维护者日常只需提供 **GitHub Token**（推送用）即可，Cloudflare 凭据已存在 Secrets，推送 `main` 会自动更新两站。

10. **全站同步确认（缺一不可）**：推送后确认 `Website` workflow 绿，然后实际打开
   主站根（按浏览器语言）、主站 `/zh-CN/`、`/EN/`、`/JA/`、镜像站根、镜像站 `/EN/`、`/JA/`、页脚「镜像站」入口、README 各语言链接；
   有任何 404 / 破图 / 语言错位都算没完成。

- 本地预览：`cd website && npm install && npm run dev`；构建：`npm run build`（产物 `website/dist/` 已在
  `.gitignore`，不要提交）。
- 只改官网不会触发 APK 编译（`build_apk.yml` 的 `paths-ignore` 已包含 `website/**`）。

## 五、文档规则（维护者最在意这条）

1. **中英必须成对**：`docs/zh` 与 `docs/en` 文件名一对一、篇数相同（当前各 87 篇 + 许可证目录各 66 篇），顶层文档在各自 `README.md` 主索引登记，许可证组件页只在 `licenses.md` 目录页登记、主索引只留「许可证」一个入口。
2. **坏链必须为 0**：相对链接、图片、文内锚点都要能解析。
3. **索引标题 = 正文 H1**，不要各写各的。
4. **用户文档里不要写内部版本号**（如「27.9.0 起」）：那些版本用户从没见过。用行为描述代替。
5. **不要写一次性表述**：类似「只提供 LTS」「只保留一个 Release」「这是第一个（或最后一个）公开版本」说法，发一次就过期。
6. **版本号只能有一个来源**（`gradle.properties`），文档里的数字必须与它一致。
7. **改完必须全量检查**：坏链、中英对齐、索引登记、版本一致、CHANGELOG 首条；
   本地可以跑 `python3 .github/scripts/check_docs.py`，push 后 `Docs Check` 工作流也会跑同一套检查。
8. **三处同步（维护者 2026-12-27 定）**：官网、GitHub 文档、GitHub 仓库三处必须全部同步更新到最新，不许只改一处。官网文档构建时直接读取仓库源文件生成（`website/src/docs/data.ts`，用户可见文档全部上站、内部交接不上站），改文档只改源文件、推送后官网自动跟上；新增用户可见文档必须登记索引并确认站内可读。
9. **介绍页与文档索引都要有官网入口**：根目录 README（中英）、i18n 各语言介绍页、`docs/` 三个索引页都要保留官网链接，发版时一并同步。
10. **`meta/THIRD_PARTY_NOTICES.md` 有两个副本**：`meta/` 仓库版 + `modules/ZalithLauncher/src/main/assets/licenses/` 的 APK 内版本。
   应用内「第三方声明」页渲染的是**APK 里那份**，所以改动必须两边同步，**并且跟着一次真实构建走**——
   只改仓库会造成「应用内文本 ≠ 仓库文本」。

### 文档检查可以用的一段命令（不想装工具时）
```bash
python3 - <<'PY'
import os,re
skip={'.git','build','.gradle','node_modules','.idea'}
mds=[os.path.relpath(os.path.join(b,f),'.') for b,d,fs in os.walk('.') for f in fs
     if f.endswith('.md') and not (set(b.split(os.sep))&skip)]
bad=[]
for p in mds:
    t=open(p,encoding='utf-8').read(); d=os.path.dirname(p)
    for u in re.findall(r'!?\[[^\]]*\]\(([^)\s]+)\)',t):
        if u.startswith(('http','mailto:','#','tel:')): continue
        c=u.split('#')[0]
        if c and not os.path.exists(os.path.normpath(os.path.join(d,c))): bad.append((p,u))
print(len(mds),'md; bad links:',len(bad)); [print(' ',x) for x in bad]
PY
```

## 六、已知的坑（都踩过）

| 坑 | 说明 |
|---|---|
| Kotlin 编译错误 | 取日志：`GET /actions/runs/{run_id}/jobs` → `jobs[0].id` → `GET /actions/jobs/{id}/logs`，再 grep `e: file:///` |
| 删 Issue | REST 没有删除接口，用 GraphQL `deleteIssue`（先 `GET /issues/{n}` 拿 `node_id`） |
| Token | classic token，需 repo 权限；**绝不写进仓库/文档/APK**（`BuildConfig` 里也不要） |
| Git 历史 | **不要重写**（维护者明确要求） |
| 构建耗时 | 一次 push 构建 ≈ 19 分钟，一次发布构建 ≈ 18 分钟（只改文档的 push 已被 `paths-ignore` 跳过） |
| 条款文本冻结 | APK 内的条款/声明是打包时冻结的，改条款必须重新构建 |
| `gradle.properties` 位置 | 版本号在 `modules/ZalithLauncher/gradle.properties`，不在根目录 |
| `namespace` | 不要改 `com.movtery.zalithlauncher`，否则要改几百个文件的 package |
| 官网从分支部署 | `Website` 只应在 `main` 上部署；从其它分支 `workflow_dispatch` 时，build + Cloudflare 镜像会成功，但 GitHub Pages deploy 会被 `github-pages` 环境的分支策略拒绝 → **镜像更新了、主站没更新**。分支上只做本地 build 验证，确认后合回 `main` 再部署。 |

## 七、历史决定（避免反复讨论）

完整记录已迁到 [`meta/AGENTS_DETAILS.md`](meta/AGENTS_DETAILS.md) 第七节（原文未删改）。遇到看似可重新讨论的问题，先查那一节是否已拍板。

## 八、给你的建议顺序

1. 读本文件 → `meta/HANDOFF_BRIEF.md` → `meta/HANDOFF.md` 对应章节 → `meta/CHANGELOG.md` 首条 → `docs/zh/README.md`；文件分类见 `meta/REPO_MAP.md`。
2. `git log --oneline -20` 看最近做了什么。
3. 要改功能：先 `grep` 相关 `docs/` 与代码，**改完同步中英文档**。
4. 要发版：严格按第四节，别跳步。
5. 拿不准就问维护者一句，不要猜着改历史/改 tag。
