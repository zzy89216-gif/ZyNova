# ZyNova 内置依赖审计 + MobileGlues「MC 26.3 进不去」是否已修

> 已归档入仓（`meta/research/`）：2026-12-11 前后研究快照，参考用，非现行规则；与现行口径冲突时以 AGENTS.md / 交接为准。

> 只读研究任务（task-2）。研究时间：**2026-12-11（Asia/Shanghai）**。
> 审计对象：仓库 `ZyNova` @ `8a514ac`（`main`，版本 28.5.3 / versionCode 285003）里随包分发的预编译二进制与 AAR。
> 本文件不是仓库文档；**本任务未对 ZyNova 仓库做任何写入**，也未执行 `git add/commit/push`。
> 所有 GitHub API 调用均只发往 `api.github.com`；token 未写入本文件或任何报告。

---

## 0. 结论速览

| 问题 | 结论 | 置信度 |
|---|---|---|
| MobileGlues 是否已修「MC ≥ 26.3 启动即崩（对齐查询返回 0 → 除零）」 | **没有修。** 上游截至 2026-12-11 的正式发布 V2.0.1 / V2.0.1.1 与 `main`/`dev` 最新代码都不含该修复；维护者自己的 issue #70 仍 open 且无上游回复 | **高（~95%）** |
| 我们包内的 MG 是不是旧版本、要不要升 | 是 2.0.1-dev（构建戳 2026-11-01）；**上游 ZL2 至今没更新 AAR**，MG 官方 2.0.1 的 `glGetIntegerv` 与我们这份**逐指令一致**，升级收益为零 | 高 |
| 28.5.4 推荐动作 | **MG 不升**，保留 `RendererCompatibility` 已知崩溃规则；**唯一值得考虑的是 SDL AAR**（ZL2 2.9.1 已更新），但需连带移植 3 个提交并真机验证，建议放独立分支/28.6，**不建议塞进 28.5.4** | 中高 |
| 其他依赖（Ironized Zink / GL4ES / LTW / frpc / Terracotta / LWJGL / ANGLE / shaderc …） | **全部没有值得升级的新版本**（详见第 3 节），多数与上游 ZL2 当前字节一致；frpc 已是最新官方构建；Terracotta 我们的比官方最新 tag 还新 | 高 |

---

## 1. 审计范围与方法

### 1.1 范围

`ZyNova/modules/` 下随包分发的预编译依赖：

- 渲染器二进制：`libmobileglues.so`、`libgl4es_114.so`（4 ABI）、`libltw_turbo.so`（仅 arm64）、
  `modules/ZalithLauncher/libs/kopper-zink-release.aar`（Ironized Zink / Mesa Zink+Kopper）
- 运行时/运行时原生库：`modules/LWJGL/3.3.3`、`modules/LWJGL/3.4.1`、`libs/lwjgl-*-natives-release.aar`、
  `libs/SDL-release.aar`、`libs/openal-soft-release.aar`、`libs/spirv-cross-natives.aar`
- 其他二进制：`libEGL_angle.so`、`libGLESv2_angle.so`、`libvulkan_freedreno.so`、`libshaderconv.so`、
  `libunpack200.so`、`libjnidispatch.so`、`libVkLayer_khronos_timeline_semaphore.so`
- 联机/工具：`libfrpc.so`（樱花 frp）、`modules/Terracotta/src/main/jniLibs/libterracotta.so`、
  `modules/LWJGL/3.4.1` 内 `libshaderc.so`（由 LWJGL natives AAR 提供）

### 1.2 方法

1. **本地取证**：`sha256sum` / ELF 节区 / `readelf -sW` / `objdump -d` / `strings`，
   并把本地文件的 **git blob sha1** 与上游仓库 tree 里的 blob sha 对齐（byte 级判定"是不是同一份"）。
2. **上游取证**：GitHub REST API v3（token 仅经环境变量传入）拉取
   `MobileGL-Dev/MobileGlues`、`MobileGlues-release`、`ZalithLauncher/ZalithLauncher2`、
   `GoyDevv/IronizedZink`、`gaowan-u/LTW-Turbo`、`burningtnt/Terracotta`、`PojavLauncherTeam/gl4es_extra_extra`、
   `LWJGL/lwjgl3` 的 releases / tags / commits / issues / PRs / git trees。
3. **二进制交叉验证**：下载上游 ZL2 2.9.2 的 `MobileGlues-release.aar`、MG V2.0.1 APK，
   抽出 `jni/arm64-v8a/libmobileglues.so` 与我们包内的做 sha256 + 反汇编比对；
   樱花 frpc 直接下载官方清单里的 arm64 构建做 hash 全等比对。
4. **社区旁证**：`Dap-boss/MobileGlues-MC26.3-patch`（社区 26.3 适配补丁）的 README 与 patch 全文。

---

## 2. MobileGlues：MC 26.3 到底修没修

### 2.1 我们包里到底是什么版本（二进制证据）

`modules/ZalithLauncher/src/main/jniLibs/arm64-v8a/libmobileglues.so`

| 项 | 值 |
|---|---|
| 大小 | **6,168,912** B |
| sha256 | `2c89538c4ece0e4ac8dfd66ff0476eee15bb478b87d5ccab3b2341cea85c0074` |
| 二进制内嵌构建戳（`strings` 提取） | `Git commit: 57e4efc+ Timestamp: 2026-11-01T13:17:35`；另有 `MobileGlues with glslang and SPIRV-Cross` 等标记 |
| 版本声明 | `RendererVersions.kt:42` `MOBILE_GLUES = "2.0.1-dev"`（与上游 ZL2 2.8.1 内置一致） |
| 来源声明 | `meta/THIRD_PARTY_NOTICES.md:47`：取自上游 ZalithLauncher2 **2.8.1** 的 `libs/MobileGlues-release.aar` 的 `jni/<abi>/libmobileglues.so` |

> ⚠️ 文档小出入（仅记录，不在本任务改）：`meta/HANDOFF.md:2542` 写「二进制对应 MobileGlues 提交 `97558a69`」，
> 但二进制内嵌构建戳是 **2026-11-01（57e4efc+）**。`97558a69`（2026-09-22）应只是"包含的最新 multidraw 修复"，
> 不是构建 commit。以后写声明建议以内嵌戳为准。

### 2.2 上游 ZalithLauncher2 当前 bundled 的 AAR / 与我们的比对

| 项 | 值 |
|---|---|
| 路径（上游仓库根，无 `modules/` 层） | `ZalithLauncher/libs/MobileGlues-release.aar` |
| 大小 | **8,521,952** B |
| git blob sha1 | `912b0c01c4df7fb0f3cb13839d391f631c58b57a` |
| **2.8.1 / 2.9.2 / main 三个 ref 是否同一份** | **是，三者 blob sha 完全相同**（AAR 自 2026-10-28 引入、2026-11-01 后未再变；`libs/MobileGlues-release.aar` 的提交历史只有 2 条：`737252b2` 2026-10-28 引入、`8a42b094` 2026-11-01） |
| AAR 内 `jni/arm64-v8a/libmobileglues.so` | 大小 **6,168,912**、sha256 `2c89538c…c0074` |
| 与 ZyNova 包内 `.so` 比对 | **逐字节相同（sha256 全等）** |

**结论 2.2**：ZyNova 的 MG 二进制 = **上游 ZalithLauncher2 最新 main 的同一份**。上游自己也没有跟进 MG 的 2.0.1 正式版。

### 2.3 上游 MobileGlues 2026-11 之后的提交 / Release / issue / PR

#### Release（`MobileGL-Dev/MobileGlues-release`）

| tag | 发布时间（UTC） | 资产 | 与 26.3 相关的内容 |
|---|---|---|---|
| **V2.0.1.1** | 2026-12-05 02:05 | `MobileGlues_2.0.1.1.apk` 11,524,835 B（sha256 `63dce6e9…f76a0`） | release note 明说「**same renderer as v2.0.1**」，只刷新了插件里的贡献者列表 |
| **V2.0.1** | 2026-12-05 01:22 | `MobileGlues_2.0.1.apk` 11,519,502 B（sha256 `4a4604fe…f4590b`） | 见下方完整条目，**没有任何 alignment / glGetIntegerv / 26.3 修复** |
| V2.0.0 | 2026-08-09 | — | （基线） |
| V1.3.5 | 2026-07-11 | — | 注：「`Ignore shader/program error` 必须开启才能跑 MC 26.3-snapshot-3+」（shader 层面，非对齐问题） |

V2.0.1 release note 的 MobileGlues 部分（原文要点）：
- Fixed: GLSL shader translation 保留 uniform 声明、link 时应用 shader 定义的初始值
- Fixed: **Renderer queries can now run without a current OpenGL ES context.** EGL context 失败会有更清晰诊断
- Fixed: ANGLE 加载失败时 EGL/GLES 回退系统驱动
- Added: `GL_EXT_clip_cull_distance`（backend 支持时）
- Improved: 间接 multi-draw 复用 staging buffer
- Fixed: iOS 构建

→ 其中与「查询」沾边的是第 2 条，但它针对的是**没有 current context 时**的 renderer 查询（对应 `fcdf9145`，**2026-09-06** 已进代码），
不是「有 context 时 `GL_UNIFORM_BUFFER_OFFSET_ALIGNMENT` 返回 0」。且 `MobileGL-Dev/MobileGlues` 的 `dev`/`main` 在
2026-10-11 之后除 2.0.1 发布 commit 外**没有任何新提交**，与对齐/查询有关的补丁并不存在。

#### 提交（`MobileGL-Dev/MobileGlues`，默认 `main`）

- 默认分支 `main` 头部 = `e341beb8`（2026-12-05，Merge PR #71，把 `dev` 的 2.0.1 合进 main）
- `dev` 分支头部 = `99c5dbf6`（"[Chore] (release): 2.0.1"）
- `dev` 自 2026-09-01 起（截至 2026-12-11）只有 9 条提交，其中 8 条在 2026-12-05 的发布 commit 之前：
  `0c27a3a8`(10-11, clip_cull_distance)、`18b34b07`(10-11)、`97558a69`/`0f1e10b5`(09-22 multidraw staging)、
  `fcdf9145`(09-06 getter/GL_RENDERER)、`c07ae39b`/`8bcf28aa`(09-06 iOS 构建)、`7bb2325b`(09-06 GLSL uniform)。
  **没有一条涉及 `glGetIntegerv` 对齐查询或 26.3 启动崩溃。**
- **`MobileGlues-cpp/gl/getter.cpp`（`glGetIntegerv` 实现所在文件）提交历史：最后一次修改是 2026-09-06 `fcdf9145`，
  2026-09-06 之后没有任何提交。** `buffer.cpp` 同样没有与对齐查询相关的改动。

#### 源码核查：`glGetIntegerv` 根本没有处理对齐 pname（2.0.1 tag 与 main 一致）

在 tag `99c5dbf6`（=2.0.1 发布点）与 `main` 的 `MobileGlues-cpp/gl/getter.cpp`（25,557 B）里：

- 全文搜索 `ALIGN` / `0x8A34` / `GL_UNIFORM_BUFFER_OFFSET_ALIGNMENT` / `MIN_MAP_BUFFER` → **0 命中**
- `default` 分支只有：enable 表查询 → pixel-store 表查询 → 其余**原样透传**给 `GLES.glGetIntegerv(pname, params)`；
  而 `glGetError()` 被实现成**永远返回 `GL_NO_ERROR` 并吞掉后端错误**
  （源码注释原文："GL_NO_ERROR, always, in every configuration"）。
  → 透传失败时调用方拿到 0、还检测不到错误，这正好解释 MC 26.3 `Mth.positiveCeilDiv(size, 0)` → `Math.floorDiv` 除零。

#### 决定性证据：2.0.1 的 `glGetIntegerv` 与我们这份**逐指令相同**

把 MG V2.0.1 APK 里的 `lib/arm64-v8a/libmobileglues.so`（6,168,656 B，sha256 `5b7316a606342c1be3ea8cf5e72170d1a74e7b0177bd44cae509d0a9599d59a8`）抽出来，
与 ZyNova 包内 2.0.1-dev（6,168,912 B）对比：

- ELF `.text`：3,475,840 B vs 3,475,772 B（差 68 B；`.rodata` 差 8 B；`.dynsym`/`.data`/`.data.rel.ro` 完全同尺寸）
- `glGetIntegerv` 导出符号：两边都是 **2056 B**，起始地址仅整体平移（`0x58da1c` vs `0x58d9fc`）
- 对 2056 B 反汇编后按"去掉绝对地址/符号"归一化比对：**514 条指令，只有 25 条"结构体字段偏移不同"**
  （如 `[x22,#864]` → `[x22,#768]`、`[x8,#1232]` → `[x8,#1136]`），**没有任何控制流/分支/新增 case 的差异**；
  `glGetInteger64v`（436 B）同样只有 3 条字段偏移差异。
- 二进制内嵌戳：新版 = `Git commit: a0fba56 Timestamp: 2026-12-05T01:12:59`（构建串里的 SHA 在公开仓库中查无此提交，
  应是 CI/已删除发布分支的检出，不作为源码依据）。

→ **MG 官方 2.0.1 相对我们这份 2.0.1-dev，`glGetIntegerv` 逻辑完全没变；`glGetError` 吞错行为也没变。**
V2.0.1 里 2.0.1 发布说明列的绝大多数条目（uniform、无 context 查询、clip_cull_distance、multidraw staging）对应 9 月/10 月旧提交，
我们 11-01 的构建本来就已包含，所以两个二进制才这么接近。

#### Issue / PR（`MobileGL-Dev/MobileGlues`）

| # | 标题 | 状态 | 时间 | 与本问题关系 |
|---|---|---|---|---|
| **#70** | `[Bug] MC 26.3 + MobileGlues 2.0.1·Dev1：启动时 DynamicGpuDataStorageMapped 除零（疑似缓冲对齐查询返回 0）` | **open** | 2026-12-04 由 **zzy89216-gif（本项目维护者）** 提交 | 就是本问题；**截止 2026-12-11 无上游任何回复**（只有提交者自己 2 条补充评论），未关闭、未关联修复 commit |
| #64 | 安卓自写启动器跑 MC 26.3 卡在 `glTexImage2D(tex=NULL)` | open | 2026-11-07 | **独立复现同一根因**：作者实测 `glGetInteger(GL_UNIFORM_BUFFER_OFFSET_ALIGNMENT=0x8A34)` **返回 0**，只能靠 javaagent 把 0→256 才过初始化；另外还记录 MG 的 `glMapBufferRange(PERSISTENT\|COHERENT)` 返回 NULL |
| #65 | `Fix Minecraft 26.3 shader translation on GLES`（PR） | **open / 未合并** | 2026-11-11 | 只修 shader（`_uniform` token 边界 + 输出数组动态下标），**不涉及对齐查询**；有真机测试（小米 14T / Mali-G615） |
| #66 | MC 26.3 terrain shader 编译失败（Adreno 710） | closed（2026-11-27） | 2026-11-22 | shader 问题；提到社区补丁 `Dap-boss/MobileGlues-MC26.3-patch` |
| #72 | `[Fix] Resolve MobileGlues GL symbols locally first`（PR） | open | 2026-12-07 | GL 符号解析顺序，未合并 |
| #67 / #68 / #69 | PowerVR multidraw 花屏 / 多输出 shader location / `glBindFragDataLocation` | open/open/closed | 2026-11/12 | 与 26.3 启动崩无关 |

#### 社区 26.3 补丁也没有修对齐问题

`Dap-boss/MobileGlues-MC26.3-patch`（基线 MG main `97558a69`，2026-10-22）README + patch 全文（12,477 B）：
补丁内容共 5 个文件 157 行，分别是 `glsl_for_es.cpp`（uniform token 边界、输出数组动态下标合法化）、
`framebuffer.cpp`（冗余 FBO 绑定消除）、`config/settings.cpp`（multidraw 后端首选 compute）、
`multidraw.cpp`/`shader.cpp`（诊断）。**没有一处涉及 `glGetIntegerv` / 对齐 / `DynamicGpuDataStorageMapped`。**

### 2.4 结论（MG 26.3 修没修）

> **没有修，而且上游现在没有"修了"的任何迹象。**

证据链（4 条相互独立、方向一致）：

1. **发布物**：V2.0.1 / V2.0.1.1 的 release note 列举了全部变更，无 alignment / glGetIntegerv / 26.3 修复；
   V2.0.1.1 明说"同一渲染器"。
2. **源码**：2.0.1 tag（`99c5dbf6`）与 main 的 `gl/getter.cpp` 完全没有对齐 pname 的处理；
   该文件自 2026-09-06 后无提交；`glGetError` 永远吞错的行为仍在。
3. **二进制**：2.0.1 正式构建与我们的 2.0.1-dev 的 `glGetIntegerv` 归一化反汇编只有结构体偏移差异（逻辑逐指令相同）。
4. **issue 状态**：维护者自己的 #70 仍 open、上游零回复；另一个独立启动器作者在 #64 里给出同样"返回 0"的实测；
   能修 26.3 的 PR #65 只碰 shader、且至今未合并。

**置信度：高（~95%）。** 剩余 5% 不确定性来自：
(a) 本机没有 Minecraft 26.3 + 真机 Vulkan/GLES 环境，无法做"换 2.0.1 二进制再跑一次 26.3"的实测；
(b) MC 26.3 到底查的是 `GL_UNIFORM_BUFFER_OFFSET_ALIGNMENT`(#64 实测) 还是别的桌面独有 alignment pname，
    我们只能从 #64/#70 的崩溃栈与实测间接确认，没法看 MC 混淆源码；
(c) 理论上 2.0.1 里"无 current context 的查询"或 ANGLE 回退等改动可能间接改变某台设备上的查询时机/结果——
    但 `glGetIntegerv` 本身逻辑未变，且该 pname 是**透传后端**的，间接修复可能性极低。

**升级到 V2.0.1 / V2.0.1.1 不会让 MC 26.3 进得去。**

---

## 3. 其他依赖逐项审计

判定基准：上游"是否有更新的 release/tag/提交" + "二进制是否与上游最新分发物一致" + "替换可行性/收益"。
「与上游 ZL2 main 比对」一栏用的是本地文件 git blob sha 与上游 tree blob sha 的比对结果（byte 级）。

| 依赖 | ZyNova 现状（大小 / 标识） | 与上游 ZL2 main 比对 | 上游最新可用版本 | 结论 |
|---|---|---|---|---|
| **MobileGlues** | `libmobileglues.so` 6,168,912 B / sha256 `2c89538c…` / 声明 `2.0.1-dev` | **完全相同**（=2.9.2/main AAR 内同份） | MG V2.0.1.1（2026-12-05）；**ZL2 未跟** | **不升**（见第 2 节，不修 26.3） |
| **SDL（SDL3 + SDL2compat AAR）** | `libs/SDL-release.aar` 4,064,412 B / blob `4b83457a4772`（=**ZL2 2.8.1**） | 比 main **旧**（main 4,217,563 B / blob `0a329c1d`） | ZL2 **2.9.1**（2026-12-04 提交 `c6e233d8`「更新 SDL 并修复 JNI 注册与设备枚举问题」） | **唯一真实可升级项**；需连带移植提交，见 4.2 |
| Ironized Zink（kopper-zink AAR） | 16,002,238 B / blob `3810944fbb4f` / 声明 `1.1.0` | **完全相同**（AAR 自 2026-07-13 后未变） | 上游 `GoyDevv/IronizedZink` **v1.1.0（2026-07-15）已是最新** | 不升 |
| GL4ES | `libgl4es_114.so` 2,649,480 B / blob `53e795282115` / 声明 `1.1.4` | **完全相同** | `PojavLauncherTeam/gl4es_extra_extra` 无 release，最后提交 **2022** | 不升 |
| LTW-Turbo | `libltw_turbo.so` 10,870,920 B（仅 arm64）/ 声明 `1.0.3-preview.1` | ZL2 无此文件（ZyNova 自行加入） | 上游 **v1.0.3-preview.1（2026-08-10）就是最新** | 不升 |
| 樱花 frpc | `libfrpc.so` 6,267,348 B / sha256 `1d93ec62…d9de0` | ZL2 无此文件（ZyNova 自行加入） | 官方清单 `api.natfrp.com/v4/system/clients` 当前 `frpc: 0.51.0-sakura-15.1`（arm64 6,267,348 B） | **已是最新**；下载官方 arm64 构建实测 **sha256 全等** |
| Terracotta | `libterracotta.so` 7,781,192 B / blob `9ae7483f0328` | **完全相同**（=ZL2 2.8.1/2.9.2/main） | 官方最新 tag **v0.4.2（2026-02-09）**，asset 7,767,544 B | **不升**：我们这份比官方最新 tag 还新（含 `chrono 0.4.44`、`Easytier v2.5.0-terracotta.2`；v0.4.2 是 `chrono 0.4.43`）。改回官方 tag 反而是降级 |
| LWJGL 3.4.1 natives AAR | 17,119,989 B / blob `4c7e7a7f4b5d` | **完全相同**（含 ZL2 `0570d599` 2026-11-21「补齐 LWJGL 3.4.1 shaderc 的 SPV 符号」） | LWJGL 上游已有 3.4.2（2026-07-13）/ **3.4.3（2026-08-23）**，但 ZL2 仍固定在 3.4.1 | **不升**：动 LWJGL 要 Java jar + natives 整套对齐 + MC 兼容验证，不属于依赖热修 |
| LWJGL 3.3.3 natives AAR | 16,269,860 B / blob `58e399912506` | **完全相同** | 同上（3.3.x 老线） | 不升 |
| shaderc | 随 `libs/lwjgl-3.4.1-natives-release.aar`（`libshaderc.so` 8.95 MB/arm64） | 跟随 LWJGL AAR | 由 LWJGL/AngelAuraMC `shaderc` 构建，无独立版本号 | **随 LWJGL**，不动 |
| SPIRV-Cross natives | `libs/spirv-cross-natives.aar` 31,824,343 B / blob `7f11bf60aa1c` | **完全相同** | ZL2 未更新 | 不升 |
| OpenAL Soft AAR | 3,620,056 B / blob `e2c4e3f639b0` | **完全相同** | ZL2 未更新 | 不升 |
| ANGLE（`libEGL_angle.so` / `libGLESv2_angle.so`） | 297,352 / 5,717,200 B，blob 一致 | **完全相同** | ZL2 最后更新 **2026-07-11** | 不升 |
| `libvulkan_freedreno.so`（Turnip） | 10,394,432 B / blob `ddae51a240` | **完全相同** | ZL2 未更新 | 不升 |
| `libshaderconv.so` | 8,017,720 B / blob `12e2669440ff` | **完全相同** | ZL2 自 **2025-04-13** 未更新 | 不升 |
| `libunpack200.so` / `libjnidispatch.so` / `libVkLayer_khronos_timeline_semaphore.so` | 均与上游 blob 一致 | **完全相同** | ZL2 未更新 | 不升 |
| Terracotta Java/JNI 代码（`TerracottaAndroidAPI.java` 等） | 只含上游自带接口 | — | 跟随 `libterracotta.so`，同上 | 不升 |

补充（不算依赖升级）：上游 ZL2 2.9.x 还新增了 `NG-GL4ES-release.aar`、`SimpleFPEWrapper-release.aar`、
OSMesa/virgl 等渲染器资产，以及 `feat/panvk-supp`（2026-12-11 自定义 Vulkan 驱动插件）。
这些是**新功能/新渲染器**，不是现有依赖的版本更新，建议单独评估，不混进"依赖升级"。

---

## 4. 28.5.4 建议

### 4.1 MobileGlues：**不升**，保持现状

- 继续用现有 `libmobileglues.so`（2.0.1-dev）与 `RendererVersions.MOBILE_GLUES = "2.0.1-dev"`。
- 继续保留 `RendererCompatibility.KNOWN_CRASHES` 里 `MG × MC ≥ 26.3` 的拦截（`RendererCompatibility.kt:57-68`），
  以及配套文案（`res/values*/strings_285_renderer.xml` 的 `renderer_known_crash_mobileglues_263`）与中英文档
  （`docs/zh|en` 的 `mobileglues.md` / `known-issues.md` / `renderers.md` / `renderers-overview.md` / `renderer-auto.md` / `install-shader.md`）。
- **不建议**把 MG V2.0.1 APK 里的 `.so` 抽出来塞进 28.5.4：
  1. 它不修 26.3（第 2.3/2.4 节）；
  2. 官方没有发 AAR，从 APK 抽二进制会破坏现有声明「取自上游 ZalithLauncher2 AAR、未修改、对应源码见 LGPL 声明」；
  3. 升版本号要连带改 `RendererVersions` + 两份 `THIRD_PARTY_NOTICES` + HANDOFF/CHANGELOG/文档，成本不低、收益为零。
- 跟踪点：MG issue **#70**（有修复再动）、PR **#65**（shader 26.3，未合并）、PR **#72**（GL 符号解析，未合并）。
  一旦上游合并并重新发版，再按 4.3 的清单做一次完整替换 + 真机验证（这次有理由升）。

### 4.2 SDL：唯一可考虑的升级，但**不建议进 28.5.4**

现状：我们的 `SDL-release.aar`（4,064,412 B，blob `4b83457a`）是 **ZL2 2.8.1** 那一版；上游 2.9.1（2026-12-04）把它换成了
4,217,563 B（blob `0a329c1d`），`libSDL3.so` arm64 由 2,040,128 B → 2,140,256 B，并同时改了 9 个 `org/libsdl/app/*.java`
和 `SdlBridge.kt`（提交 `c6e233d8`「更新 SDL 并修复 JNI 注册与设备枚举问题」）。之后 2.9.2 还有两个与 SDL/GLES 上下文相关的修复：
`f6436a44`（`sdl_hook.c` + `GameLauncher.kt`，修复 SDL OpenGL ES 上下文兼容性）、`c33cff53`（`egl_bridge.c`/`input_bridge_v3.c`，防止 GLFW 解绑 SDL 上下文）。
其中 2.9.2 还 revert 了 2.9.1 的 `refactor/glfw-pojav-functions`（PR #2346，因部分机型崩溃）——说明这条线本身还在收敛。

风险/成本：
- SDL3 的 JNI 注册签名在 `org/libsdl/app` 与 `libSDL3.so` 之间是**成对**的，只换 AAR 不换 Java 可能直接启动崩/手柄失效；
- ZyNova 的启动链与 ZL2 不同（自写 JVM 启动流程），`sdl_hook.c`/`GameLauncher.kt` 不能整段照抄；
- 必须真机验证：触摸/输入法、手柄（Controlify 类模组）、GLES context 复用、Vulkan 帧率回调、全屏切换。
- 收益偏向输入/手柄/设备枚举的健壮性，**与 MC 26.3 进不进得去无关**（26.3 挡在 MG 对齐查询，不是 SDL）。

**建议**：28.5.4 不带；要升就开独立分支（28.6.0 或 `feat/sdl-2.9.1`），按"替换 AAR + 移植 `c6e233d8` 的 Java 部分 + 移植
`f6436a44`/`c33cff53` 的 native 部分 + 真机回归"四步做，跑通云端构建再合。若 28.5.4 只是 bug 修复版，保持现状最稳。

### 4.3 如果将来替换二进制，需要同步的版本声明 / 文件清单

**换 MobileGlues 时**（一次真实升级需要全部对齐）：
1. `modules/ZalithLauncher/src/main/jniLibs/<abi>/libmobileglues.so`（4 个 ABI）
2. `modules/ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/renderer/RendererVersions.kt`（`MOBILE_GLUES`，:42）
3. 如果修好了 26.3：删 `game/renderer/RendererCompatibility.kt:57-68` 的 KnownCrash 条目，
   并处理 `res/values/strings_285_renderer.xml` 与 `res/values-zh-rCN/strings_285_renderer.xml` 的
   `renderer_known_crash_mobileglues_263`（两语言），以及 `docs/zh|en` 里所有"26.3 不可用"的表述（各 6 篇，见 4.1）
4. **两份** `THIRD_PARTY_NOTICES.md`（`meta/` 仓库版 + `modules/ZalithLauncher/src/main/assets/licenses/` APK 内版，:44/:54 的版本与来源行）
5. `meta/CHANGELOG.md`（首条）、`meta/HANDOFF.md`（:642、:2542、:2559 相关段落）、`AGENTS.md` 第二节/三节提到 MG×26.3 的两处
6. 若新二进制来自官方 APK 而非 AAR：还要补 LGPL-2.1 对应源码说明（现有声明写的是"取自上游 AAR、未修改"）

**换 SDL 时**：无版本声明文件（`THIRD_PARTY_NOTICES.md:177` 只在"其余依赖"里列了 SDL3，无版本号），
需同步的只有 `libs/SDL-release.aar` + `game/sdl/SdlBridge.kt` + `org/libsdl/app/*.java` + `jni/sdl_hook.c`/`egl_bridge.c`/`input_bridge_v3.c`，
以及 `meta/CHANGELOG.md`/`HANDOFF.md` 的行为说明（无需改许可文本）。

**其他依赖**：本次审计没有发现需要替换的项，无需同步任何声明。

---

## 5. 关键事实速查（供引用）

| 事实 | 值 |
|---|---|
| ZyNova 包内 MG `.so` | 6,168,912 B，sha256 `2c89538c4ece0e4ac8dfd66ff0476eee15bb478b87d5ccab3b2341cea85c0074`，内嵌 `Git commit: 57e4efc+ Timestamp: 2026-11-01T13:17:35` |
| ZL2 main `MobileGlues-release.aar` | 8,521,952 B，git blob `912b0c01c4df7fb0f3cb13839d391f631c58b57a`；**2.8.1/2.9.2/main 三 ref 相同** |
| 该 AAR 内 arm64 `.so` | 6,168,912 B，sha256 与 ZyNova 包内**完全相同** |
| MG 官方 V2.0.1 APK 内 arm64 `.so` | 6,168,656 B，sha256 `5b7316a606342c1be3ea8cf5e72170d1a74e7b0177bd44cae509d0a9599d59a8`；内嵌 `Git commit: a0fba56 Timestamp: 2026-12-05T01:12:59` |
| MG 官方 Release | V2.0.1 2026-12-05T01:22:38Z；V2.0.1.1 2026-12-05T02:05:36Z（同渲染器） |
| MG 关键 issue | #70（open，2026-12-04 由维护者报告，零上游回复）、#64（open，独立实测 `glGetInteger(0x8A34)==0`） |
| MG 关键 PR | #65 shader 26.3（open，未合并）、#72 GL 符号解析（open） |
| MG 源码事实 | `MobileGlues-cpp/gl/getter.cpp` 最后修改 2026-09-06；全文无对齐 pname 处理；`glGetError()` 恒返回 `GL_NO_ERROR` 并吞错 |
| 二进制比对 | 2.0.1 vs 2.0.1-dev：`glGetIntegerv` 均 2056 B，归一化反汇编仅结构体偏移差异（0 控制流差异）；`glGetInteger64v` 同样 |
| SDL AAR | ZyNova 4,064,412 B（=ZL2 2.8.1）；ZL2 2.9.1/2.9.2 为 4,217,563 B（2026-12-04 `c6e233d8`） |
| frpc | `0.51.0-sakura-15.1`，官方 arm64 构建与包内 **sha256 全等**，已是最新 |
| Terracotta | 包内 = ZL2 main（`9ae7483f0328`），比官方最新 tag v0.4.2 还新（chrono 0.4.44 / easytier 2.5.0-terracotta.2） |
| Ironized Zink / LTW / GL4ES | 分别是 v1.1.0 / v1.0.3-preview.1 / gl4es_extra_extra（2022 年后无提交），**都已是上游最新或与上游一致** |
| LWJGL natives | 3.4.1 AAR 与 ZL2 main 完全一致（含 2026-11-21 shaderc SPV 符号补齐）；上游 3.4.3 存在但 ZL2 未跟 |

### 5.1 参考链接

- MobileGlues issue #70 <https://github.com/MobileGL-Dev/MobileGlues/issues/70>
- MobileGlues issue #64 <https://github.com/MobileGL-Dev/MobileGlues/issues/64>
- MobileGlues PR #65 <https://github.com/MobileGL-Dev/MobileGlues/pull/65>
- MobileGlues release V2.0.1 <https://github.com/MobileGL-Dev/MobileGlues-release/releases/tag/V2.0.1>
- MobileGlues release V2.0.1.1 <https://github.com/MobileGL-Dev/MobileGlues-release/releases/tag/V2.0.1.1>
- 社区 26.3 补丁 <https://github.com/Dap-boss/MobileGlues-MC26.3-patch>
- 上游启动器 ZalithLauncher2 <https://github.com/ZalithLauncher/ZalithLauncher2>（2.9.2 / main）
- Ironized Zink v1.1.0 <https://github.com/GoyDevv/IronizedZink/releases/tag/v1.1.0>
- LTW-Turbo v1.0.3-preview.1 <https://github.com/gaowan-u/LTW-Turbo/releases/tag/v1.0.3-preview.1>
- GL4ES extra extra <https://github.com/PojavLauncherTeam/gl4es_extra_extra>
- Terracotta v0.4.2 <https://github.com/burningtnt/Terracotta/releases/tag/v0.4.2>
- 樱花 frpc 官方清单 <https://api.natfrp.com/v4/system/clients>
- LWJGL 3.4.3 <https://github.com/LWJGL/lwjgl3/releases/tag/3.4.3>

---

## 6. 局限与未验证项

1. **没有真机 MC 26.3 实测**：本机（Android proot 容器）没有 Minecraft Java 26.3 / 真机 GPU 环境，
   "换 MG 2.0.1 二进制后 26.3 能不能进"只能靠二进制逐指令比对 + 上游 issue/源码推断，不能给 100%。
2. **MG 构建串 SHA 查无此提交**：`57e4efc`（我们这份）与 `a0fba56`（2.0.1）在公开的 `MobileGlues` / `MobileGlues-plugin` /
   `MobileGL` 仓库都返回 422/404，应是 CI 检出或已删除的发布分支，无法把二进制精确映射到某个公开 commit；
   因此本次改用"二进制内嵌戳 + 逐指令比对 + 文件历史"三重证据，结论不受影响。
3. **未逐个 ABI 验证**：本次二进制比对主要针对 arm64-v8a（ZyNova 发行版 4 ABI 共用同一 AAR；ark 侧同理，未逐 ABI 复测）。
4. **限制遵守**：未修改 ZyNova 仓库任何文件，未执行 `git add/commit/push`；本报告仅落在 `/root/workspace/research/`。
