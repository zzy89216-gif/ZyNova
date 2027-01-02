# 上游 ZalithLauncher2 → ZyNova 28.5.4 移植评估（代码级）

> 已归档入仓（`meta/research/`）：2026-12-11 前后研究快照，参考用，非现行规则；与现行口径冲突时以 AGENTS.md / 交接为准。

> **只读研究**：本文件在仓库外（`/root/workspace/research/`），未修改 ZyNova 任何文件，未做 git 操作。
>
> - 上游基线：`github.com/ZalithLauncher/ZalithLauncher2` main = `a9d21a81`（Merge #2416，2026-12-11），
>   versionCode/Name 由 `ea0a8a64c` 升到 **2.9.2**。评估窗口 **2026-12-02 ~ 2026-12-11**（117 个提交，其中 34 个非合并、非 i18n 的实质提交）。
> - 本地基线：`/root/workspace/ZyNova` main = `8a514ac9`（28.5.3 已发布 2026-12-05；该提交之后 main 上已包含议题 #107 的修复，尚未发版）。
> - 数据来源：GitHub API `commits/{sha}`（含 files/patch）、`contents/{path}?ref=main`（拉上游当前文件做逐行 diff）、本地 `grep`/`read`；
>   议题 #107 的 `launcher_crash.log` 从 issue 附件取回分析。
> - 结论按「是否值得进 28.5.4」分 P0/P1/P2/N-A 四档；**每条都给了本地对应文件的当前行号**。
> - 行号基准是**已提交的 `8a514ac9` 内容**。研究期间工作区有其他协作成员在改 UI/文案（19 个文件），本文引用的文件（`NetWorkUtils.kt`、
>   `GameLauncher.kt`、`ZLApplication.kt`、`AccountManageViewModel.kt`、`AndroidManifest.xml`、`VulkanCheckerViewModel.kt`、`sdl_hook.c`）
>   当时**未**被改动，因此行号可直接对照 `git show 8a514ac9:<path>`。

---

## 0. 结论摘要（先看这个）

### 0.1 一句话

上游 12 月这波提交里，**真正与 ZyNova 现有代码同源、且会直接影响用户的可移植修复只有 4 条（全部 < 30 行）**：
下载超时被当成「用户取消」而卡住任务、离线账号改皮肤把 UUID 改掉、整合包导入 intent-filter 抢占全部 `application/*`、
Java 环境被删/损坏后启动直接失败且不回退。其余大部分要么本地**已经同步**、要么**本地架构已分叉**（SDL、PetLib、NoteWeaver、账号报错重构）、
要么是**新功能**（PanVK 驱动插件、Gitee 镜像、LocalImage 图片刷新体系），不建议塞进 28.5.4 这个热修版本。

### 0.2 强烈建议进 28.5.4（P0，合计约 60 行改动，无 native 改动）

| # | 上游提交 | 问题（用户可见） | 本地文件 | 改动量 |
|---|---|---|---|---|
| P0-1 | `b65ed575b` fix: 下载文件超时时无法中断任务 | 单文件下载超时后 `TimeoutCancellationException` 被 `TaskSystem` 当成「用户取消」**静默吞掉**，任务永远停在 RUNNING：下载面板一直显示下载中、按钮不恢复、也没报错 | `utils/network/NetWorkUtils.kt:93-112` | +12/-4 |
| P0-2 | `62c97169` fix: 变更离线账号的皮肤后 UUID 重生成 | 换一次皮肤模型（经典↔纤细）离线账号的 UUID 就变了 → 服务器白名单/领地/玩家数据把同一个人当成新玩家 | `viewmodel/AccountManageViewModel.kt:848,887` | -2 行 |
| P0-3 | `c2a2a68cc` fix: 收窄整合包导入的 intent-filter | 启动器在「打开方式 / 分享」里抢注了**所有** `application/*`（APK、PDF、任意文件都能被 ZyNova 接走，且接走后导入失败） | `src/main/AndroidManifest.xml:77-88` | +16/-2 |
| P0-4 | `8e46711c6` fix: Java 环境不存在、已损坏时回落到可用环境 | 用户删了运行时目录 / 运行时损坏后启动，`getRuntime()` 直接把空目录名交给 `forceReload`，启动以看不懂的异常失败，也不回落到内置 JRE | `game/launch/GameLauncher.kt:316-348`、`game/multirt/RuntimesManager.kt` | +21/-7 |

### 0.3 建议同版一起做（P1，都是小改动，但收益/风险需权衡）

| # | 上游提交 | 要点 | 本地落点 |
|---|---|---|---|
| P1-1 | `f6436a441`（只取 2 处，不取整套） | ①`SDL_OPENGL_LIBRARY` 错传了渲染器 **id**（`opengles2`/`vulkan_zink`）而不是**库名**，SDL 加载失败静默回退系统 GL；②`sdl_hook.c` 里 `EGL_CONTEXT_MAJOR/MINOR_VERSION_KHR` 两个常量写错（0x30FB/0x30FC），剔除逻辑认错了属性 | `game/launch/GameLauncher.kt:422`、`jni/sdl_hook.c:72-73` |
| P1-2 | `a2e3ef5bd` update: 更新内建游戏版本列表 | 少 `26.4` 正式版 / `26.4-rc-1/-2`/`26.4-pre-3`、`2.0_purple/red/blue`；多一个上游已删的 `26.3-pre-4`；`popularVersions` 没 `26.3/26.4` | `assets/game/versions.txt`、`game/versioninfo/_MinecraftVersionCatalog.kt` |
| P1-3 | `658543b75` 的同类问题（本地版本更简单） | 「检测 Vulkan 支持」用的驱动与**实际启动时**的驱动可能不一致：本地开了全局「使用系统 Vulkan 驱动」时，检测仍按插件驱动/Turnip 检测 → 结论与实际相反，白屏/闪退排查被误导 | `viewmodel/VulkanCheckerViewModel.kt:82-110`（+2/-2） |
| P1-4 | `672947e67`（只取 1 行） | 版本图标/背景替换后不刷新：coil3 的磁盘缓存键只有路径。加 `.addLastModifiedToFileCacheKey(true)` 即可修 90% 场景；完整 `LocalImage` 体系（20 文件）不建议本版做 | `ZLApplication.kt` `newImageLoader()`（+1 行） |
| P1-5 | `e9fa96a9`（只取「错误路径鲁棒性」） | 启动初始化失败时，崩溃处理路径自身依赖 `PathManager.FILE_CRASH_REPORT` 这个 `lateinit`，可能二次抛 `UninitializedPropertyAccessException`，用户既看不到报告也看不到界面 | `ZLApplication.kt:58-108`、`path/PathManager.kt:81,123` |

### 0.4 明确不建议（理由见第 4 节）

`d15fbaaca` PanVK 整套（需要 NDK 重编 + 真机 + 依赖版本级驱动开关）· `c33cff53f`/`96b1eeab` SDL 上下文解绑（依赖本地不存在的 SDL 主窗口桥接与新版 SDL aar）·
`c6e233d82` SDL aar+JNI 更新（本地用 aar 里的 `org.libsdl.app`，没有 vendored 源码）· `58bc12ba6` RtL 版本图标（本地无该组件）·
`0bb193348` 主页卡片工具条（本地主页已重写）· `ee645ce3a` NeoForge BMCLAPI（**本地已同步且更完整**）· `892987fbe` 对话框高度（**已同步**）·
`8fa7dd521` JNA 下载回退（本地 JNA 是随包 zip，架构不同）· `5f61672fa`/`94b6badeb`/`fe1427a4c` 账号报错重构（与本地架构冲突）·
`e27303b3a`/`923e65fc3` PetLib · `1613a8abd`/`28dfda2e6` NoteWeaver · `e3516e18e` GLFW Functions（上游自己已 revert：`6d0d288d4`）·
`038cb02fd` 版本 ViewModel 存储 · `1789971be`/`0fe07ee41`/`86466b4a4` & UI 调整 · `b975c06f5` Gitee 镜像（新功能）· 14 个 i18n 提交。

---

## 1. 方法与同步基线

### 1.1 本地真实的「已同步到哪」

`meta/HANDOFF.md` 记录了 ZyNova 的上游同步历史（28.5.0 的议题 #102、28.5.1 的低风险项）。据此：
28.5.1 已同步 `892987fb`（对话框高度）、`314c2a24`（版本列表补 26.4 系列）、`3ba63170`（披风翻译）、`31145c17` 的 C 部分（`egl_bridge.c` 的 `"0"` 误判）；
**未同步**：上游 39 文件协程取消大扫（只按需补了主要路径）、Java 环境回落（`8e46711c`）、版本级「使用系统 Vulkan 驱动」整套、GLFW Functions 重构、依赖大版本升级。

本次逐条核对后的差异：

- 28.5.1 声称已同步的 `892987fb` ✅ 确实在（`ui/components/Dialogs.kt:88-92` 的 `rememberDialogMaxHeight()`）。
- `314c2a24` 只补到 `26.4-pre-2`，**正式版 26.4 仍缺**（见 P1-2）。
- 协程取消（`8e56de3a9`）本地 76 个文件已有处理，但上游那份清单里**仍有 21 个本地文件没补**（见 P2-2）。
- 28.5.0 曾说「账号报错重构 / NoteWeaver / 样式收藏柜」不移植 —— 核对后仍然成立（本地无 `note_weaver/`、无 `StyleCabinet.kt`）。

### 1.2 议题 #107 与 `e9fa96a9` 的关系（结论：不同源，部分可借鉴）

issue #107（2026-12-06，华为 vp002 / Android 10）附件中的 `launcher_crash.log`：

```
java.lang.RuntimeException: Unable to instantiate activity ... MainActivity
Caused by: java.lang.NullPointerException: Attempt to invoke virtual method
  'int android.content.Context.checkPermission(java.lang.String, int, int)' on a null object reference
    at android.content.ContextWrapper.checkPermission
    at com.movtery.zalithlauncher.ui.activities.MainActivity.<init>(Unknown Source:169)
```

即 **Activity 构造期（字段初始化）**做权限检查，此时 base context 还没挂上，`checkSelfPermission` NPE。
本地 main 上**已经修好**（`MainActivity.kt:168-174` 注释 + `:241` 把首次求值挪到 `super.onCreate()` 之后，
`storageGrantedState` 初始值固定 `false`）。所以：

- #107 不需要再"移植上游"，本地修法比上游更贴题（上游 `e9fa96a9` 修的是 `ZLApplication` 初始化时序 + 崩溃文件惰性解析，与本 crash 不是同一条路径）。
- 但 `e9fa96a9` 里「崩溃文件路径按 Context 惰性解析」这一半对本地**仍然有意义**（见 P1-5），因为本地 `ZLApplication` 的错误处理路径同样依赖 `lateinit`。

---

## 2. 逐条分析表

「本地状态」列的判定依据是本地源码（行号见第 3 节）与上游 patch 的逐行比对。

| 上游提交 | 内容 | 上游改动文件 | 本地对应 & 状态 | 结论 |
|---|---|---|---|---|
| `e9fa96a98` | 启动器初始化时序 | `ZLApplication.kt`、`PathManager.kt`、`ErrorActivity.kt`、`MainActivity.kt`、`LauncherSettingsScreen.kt`、`Logger.kt`、`NoteWeaverViewModel.kt` | `ZLApplication.kt:58-108`、`PathManager.kt:81/123` 同构；#107 的构造期 NPE 已单独修 | ⚠️ 部分移植（P1-5） |
| `f6436a441` | SDL OpenGL ES 上下文兼容 | `GameLauncher.kt`（2 处）、`jni/sdl_hook.c`（EGL 常量/属性/版本兜底） | `GameLauncher.kt:421-422` 同构（错传 id）；`sdl_hook.c:72-73` 常量同样写错 | ⚠️ 部分移植（P1-1） |
| `c33cff53f` | 防止 GLFW 解绑 SDL 渲染上下文 | `jni/egl_bridge.c`、`jni/input_bridge_v3.c` | 本地 `input_bridge_v3.c` 无 `sSdlPrimaryWindow`/`sdlBridgeSetPrimaryWindow`（SDLBridge 比上游老一代） | ❌ 不移植（P2-1 只取 NULL 检查） |
| `96b1eeab4` | Merge #2400（= 上两条） | — | — | ❌ 同上 |
| `b65ed575b` | 下载超时无法中断 | `utils/network/NetWorkUtils.kt` | 完全同构（`NetWorkUtils.kt:93-112` 原样是旧代码） | ✅ **P0-1** |
| `62c971696` | 离线皮肤改 UUID | `viewmodel/AccountManageViewModel.kt`（-3 行） | 本地同样 2 处赋值（`:848`、`:887`），`Account.kt:55` 默认值也在 | ✅ **P0-2** |
| `58bc12ba6` | RtL 版本图标 | `ui/components/CutoutBox.kt`（`placeRelative`→`place`） | 本地**没有** `CutoutBox.kt`，全仓库无 `placeRelative`；主页/版本卡已重写 | ❌ 不适用 |
| `ee645ce3a` | NeoForge BMCLAPI 镜像 | `game/addons/mirror/BMCLAPI.kt`、测试 | 本地已映射**整个** `https://maven.neoforged.net/releases`（带详细注释，覆盖 cpw/mods、org/ow2 等子树），比上游更完整 | ✅ 已同步（本地更优） |
| `d15fbaaca` | PanVK 等自定义 Vulkan 驱动插件 | 23 文件（`Driver.kt`、`DriverPluginManager.kt`、`driver_helper.c`、`vulkan_checker.c`、`egl_bridge.c`、`Android.mk`、`VulkanCheckerViewModel.kt`、字符串） | 本地有 FCL 驱动插件框架（`game/plugin/driver`）但驱动库名写死 `libvulkan_freedreno.so`、原生 `ADRENO_POSSIBLE` 只认 Adreno | ❌ 不移植（新功能，需 native） |
| `672947e67`（合并点 `2cad36baf`） | 图片变更后不刷新 | 新增 `ui/components/LocalImage.kt`(+192)、`LocalFileRevisions`，19 处调用点替换；`ZLApplication` 加 `addLastModifiedToFileCacheKey` | 本地无 `LocalImage`/`LocalFileRevisions`；`ZLApplication.newImageLoader()` 无 `addLastModifiedToFileCacheKey` | ⚠️ 只取 1 行（P1-4） |
| `658543b75` | 版本配置页 Vulkan 检测未用新配置 | 11 文件（`GameLaunchFlow`、`MainActivity`、`VersionConfigScreen`、`VulkanCheckerViewModel`、`VCOperation`、`VulkanChecker`、`EventViewModel`、`LaunchGameViewModel`、`LauncherElements`、新增 `VulkanCheckRequest.kt`） | 本地配置页**是即时保存**（改一项就 `config.saveOrShowError`），不存在「页面里的新配置没被检测读到」这个前提；但本地存在同类不一致（全局系统驱动开关） | ⚠️ 改造为 P1-3 |
| `8e56de3a9` | 不吞协程 CancellationException | 39 文件（`.onFailure { if (e is CancellationException) throw e }` 等） | 本地 76 文件已有；上游清单里仍有 21 个本地文件缺 | ⚠️ 补齐（P2-2） |
| `0bb193348` | 主页卡片工具条点击失效 | `ui/screens/content/home/HomeGrid.kt`（删 `barGuard()`） | 本地主页已重写，`home/` 目录只有 `ActionMenuDrag.kt`，无 `pointerInput` 全消费守卫 | ❌ 不适用 |
| `c2a2a68cc` | 收窄整合包 intent-filter | `src/main/AndroidManifest.xml` | 本地同构且仍是 `application/*`（`:77-88`） | ✅ **P0-3** |
| `c6e233d82` | 更新 SDL + JNI 注册/设备枚举 | `libs/SDL-release.aar`(二进制)、`SdlBridge.kt`、`org/libsdl/app/*.java`(6 个，+1033) | 本地**没有** vendored `org/libsdl/app/`，SDL 来自 aar；本地 `SdlBridge.kt` 是上一代（无 HID 管理器/设备同步） | ❌ 不移植（需整套 SDL 升级） |
| `8e46711c6` | Java 环境回落 | `GameLauncher.kt`、`RuntimesManager.kt` | 同构（本地 `:316-348`、`RuntimesManager.kt` 无 `isRuntimeExists`） | ✅ **P0-4** |
| `892987fbe` | 对话框高度超屏 | `ui/components/Dialogs.kt` | `Dialogs.kt:88-92` 已有 `rememberDialogMaxHeight()`（28.5.1 同步） | ✅ 已同步 |
| `8fa7dd521` | JNA 原生库下载与回退 | `JnaNativeDownloader.kt`(+160)、`JnaNatives.kt`(+31)、`GameLauncher.kt`、`LibPath.kt`、`MinecraftDownloader.kt`、测试 | 本地 JNA 是 `assets/runtimes/jna/jna-arm64.zip`（4.4.0~5.18.0 全版本随包）由 `UnpackJnaTask` 解包，不走网络下载 | ❌ 不适用（可顺手修 `-mojang` 后缀，P2-3） |
| `b975c06f5` | 更新检查/赞助名单接 Gitee 镜像 | `Internal.kt`、`UrlManager.kt`、`NetWorks.kt`、两个 ViewModel、测试 | 本地无 `Internal.kt`，更新检查是自有实现 | ❌ 新功能，不进热修 |
| `e3516e18e` | GLFW 走 Functions 函数指针 | 9 文件 | 上游已于 `6d0d288d4`（12-06）**自己 revert** | ❌ 不要跟 |
| `a2e3ef5bd` | 内建游戏版本列表 | `assets/game/versions.txt`、`_MinecraftVersionCatalog.kt` | 本地同构但落后（见 P1-2 的精确 diff） | ✅ P1-2 |
| `345054017` | 日志输出 libpojavexec 完整路径 | `jni/...` 日志 | 纯日志，收益极低 | ❌ |
| `1789971be` | 整合包导出改 `CreateDocument` | 19 文件 | 本地导出流程已重写，`FavoritesScreen` 已用 `CreateDocument` | ❌ |
| `0fe07ee41`/`86466b4a4` | Addon 下载/收藏页 UI 调整 | 各 1 文件（大范围重组） | 本地对应页面已重写，照抄会冲突 | ❌ |
| `5f61672fa`/`94b6badeb`/`fe1427a4c` | 账号登录报错重构（29+4+2 文件） | — | 与本地 `AccountUtils` / UI 副作用架构冲突（28.5.0 已决定不跟） | ❌ |
| `e27303b3a`/`923e65fc3` | PetLib GPU 加速 / 移除性能诊断 | 13+5 文件 | 本地无 PetLib | ❌ 不适用 |
| `1613a8abd` 等 5 个 NoteWeaver 提交 + `28dfda2e6` 帮助对话框 | NoteWeaver 独立库 | — | 本地无 `note_weaver/` | ❌ 不适用 |
| `038cb02fd` | 从主界面版本卡进模组管理丢状态 | `VersionViewModelStores.kt` | 本地无此文件 | ❌ 不适用 |
| i18n 14 个提交（`6986a7763`… `83003bde6`） | 越/维/土/泰/俄/葡/韩/日/意/印尼/菲/西/阿 翻译修正 | `res/values-*` | ZyNova 自己有翻译体系与法务本地化，逐条挑拣成本 > 收益 | ❌ 不合入（如需可单挑「前台服务」误译这类） |

---

## 3. 建议移植清单（文件级改法）

> 所有片段都可直接贴进对应文件；行号基于 `8a514ac9`。

### P0-1 `b65ed575b` 下载超时应报错而不是静默取消

**上游改了什么**：`ZalithLauncher/.../utils/network/NetWorkUtils.kt`，把两个带 `withTimeout` 的下载函数包一层
`catch (TimeoutCancellationException) → throw TimeoutException(...)`（+12/-4）。

**问题是什么**：`withTimeout` 超时抛的是 `kotlinx.coroutines.TimeoutCancellationException`，它是 `CancellationException` 的子类。
`TaskSystem.submitTask`（`coroutine/TaskSystem.kt:56-65`）对 `CancellationException` 是**直接 return**：

```kotlin
try {
    task.updateStage(TaskStage.RUNNING)
    task.task(this@launch, task)
    task.updateStage(TaskStage.COMPLETED)
} catch (th: Throwable) {
    if (th is CancellationException || th.isInterruptedIOException()) return@launch   // ← 超时在这里被吞掉
    task.onError(th)
} finally { task.onFinally() }
```

于是：阶段停在 `RUNNING`、`onError` 不触发、界面既不报错也不恢复 —— 就是「下载超时后一直显示下载中、点取消也没反应」。
（`TaskFlowExecutor.kt:150-163` 有专门的 `TimeoutCancellationException` 分支，说明本地团队早就认识到「超时≠取消」，只是下载函数这一层没把类型转换好。）

**本地现状**（`utils/network/NetWorkUtils.kt`）：

```kotlin
// :93-99
suspend fun downloadFile(
    url: String, outputFile: File, sha1: String? = null, sizeCallback: (Long) -> Unit = {}
): Unit = withTimeout(DOWNLOAD_PER_FILE_TIMEOUT.milliseconds) {
    DownloadEngine.download(DownloadRequest(listOf(url), outputFile, sha1), sizeCallback = sizeCallback)
}

// :106-112
suspend fun downloadFileFromSources(
    urls: List<String>, outputFile: File, sha1: String? = null, sizeCallback: (Long) -> Unit = {}
): Unit = withTimeout(DOWNLOAD_SOURCES_TIMEOUT.milliseconds) {
    DownloadEngine.download(DownloadRequest(urls, outputFile, sha1), sizeCallback = sizeCallback)
}
```

注意：这两处的 KDoc 已经写了 `@throws TimeoutException 整体超时`，但代码并没有做到；
而同文件 `fetchStringFromUrl`（`:186-193`）**已经**是这个写法（`catch (_: TimeoutCancellationException) { throw TimeoutException(...) }`），
所以这次移植是「让下载函数遵守自己文件里已有的约定」，不是引入新风格。

**改法**（照抄上游即可；`TimeoutCancellationException` 与 `java.util.concurrent.TimeoutException` 本地已 import）：

```kotlin
suspend fun downloadFile(
    url: String,
    outputFile: File,
    sha1: String? = null,
    sizeCallback: (Long) -> Unit = {}
): Unit = try {
    withTimeout(DOWNLOAD_PER_FILE_TIMEOUT.milliseconds) {
        DownloadEngine.download(DownloadRequest(listOf(url), outputFile, sha1), sizeCallback = sizeCallback)
    }
} catch (_: TimeoutCancellationException) {
    throw TimeoutException("Download timed out after ${DOWNLOAD_PER_FILE_TIMEOUT}ms: $url")
}

suspend fun downloadFileFromSources(
    urls: List<String>,
    outputFile: File,
    sha1: String? = null,
    sizeCallback: (Long) -> Unit = {}
): Unit = try {
    withTimeout(DOWNLOAD_SOURCES_TIMEOUT.milliseconds) {
        DownloadEngine.download(DownloadRequest(urls, outputFile, sha1), sizeCallback = sizeCallback)
    }
} catch (_: TimeoutCancellationException) {
    throw TimeoutException("Download timed out after ${DOWNLOAD_SOURCES_TIMEOUT}ms: $outputFile")
}
```

**影响面（需回归的调用点）**：`game/download/assets/_Download.Single.Tasks.kt:166`、`GameInstaller.kt:607,1184`、
`cleanroom/Download.Cleanroom.kt:46`、`forge/Download.ForgeLike.kt:64`、`optifine/Download.OptiFine.kt:80,116`、
`modpack/install/ModPackInstaller.kt:274,291`、`WardrobeDownloader.kt:53`。
这些大多包在 `TaskSystem` / `TaskFlow` 里，改完会走 `onError` → 正常弹错误 + 按钮恢复。

**风险 / 注意**：
- 用户主动取消时抛的是外层 `JobCancellationException`，**不是** `TimeoutCancellationException`，不会被误转成超时错误，语义安全（与上游一致）。
- `DownloadEngine`/`FileDownloader` 内部没有依赖「超时即取消」的分支，转异常不会破坏分块重试。
- 改完建议在测试里加一条：mock 一个 `delay` 超过超时的下载，断言抛 `TimeoutException` 且任务阶段是失败而非 RUNNING。

---

### P0-2 `62c971696` 改皮肤不要把离线账号 UUID 改掉

**上游改了什么**：`viewmodel/AccountManageViewModel.kt` 删掉 2 行 `profileId = getLocalUUIDWithSkinModel(...)` 和 1 行 import（-3）。

**问题是什么**：原逻辑为了让原版客户端按 UUID 奇偶渲染「纤细/经典」模型，故意在换皮肤时换一个 UUID
（`game/account/wardrobe/LocalSkinUtils.kt:58` 的 `getLocalUUIDWithSkinModel` 就是在翻 UUID 最后几位的奇偶）。
后果：同一个离线玩家，只要换过一次皮肤模型，UUID 就变成"另一个人"——服务器白名单、领地、经济插件、玩家数据全部对不上。

**本地现状**：

```kotlin
// viewmodel/AccountManageViewModel.kt:846-849（saveLocalSkin）
if (validateSkinFile(file)) {
    account.skinModelType = model
    account.profileId = getLocalUUIDWithSkinModel(account.username, model)   // ← 删
    file.copyTo(skinFile, true)

// :884-888（resetSkin）
account.apply {
    FileUtils.deleteQuietly(getSkinFile())
    skinModelType = SkinModelType.NONE
    profileId = getLocalUUIDWithSkinModel(username, skinModelType)           // ← 删
    AccountsManager.suspendSaveAccount(this)
```

**改法**：删掉上面两行赋值（`import com.movtery.zalithlauncher.game.account.wardrobe.getLocalUUIDWithSkinModel` 在这两个位置就用不到了，
但 `Account.kt:55` 的默认值**继续保留** `getLocalUUIDWithSkinModel(username, SkinModelType.NONE)`，上游也是这么留的）。

**风险 / 注意**：
- 这是**行为变更**：已经换过皮肤的账号，其 `profileId` 现在停在"被改过的值"上，删代码不会自动改回去。上游没做迁移，本地也**不建议**做自动重置（那会让再变一次 UUID）。建议在 CHANGELOG 里写清：「以后换皮肤不再影响账号 UUID」。
- `skinModelType` 仍然照常保存，皮肤显示不受影响（客户端会用皮肤文件本身的格式判断，而不是 UUID）。
- 顺手可加一个「重置账号 UUID 为原始值」的显式入口（可选，不属于本移植）。

---

### P0-3 `c2a2a68cc` 收窄整合包导入的 intent-filter

**上游改了什么**：`src/main/AndroidManifest.xml` 里 `ImportModpackActivity` 的 `application/*` → zip 系列 4 种 MIME，
并新增一个只看扩展名的 `pathPattern=".*\\.mrpack"` filter（+16/-2）。

**问题是什么**：`application/*` 会把「用其它应用打开 / 分享」里**所有**二进制文件都列成「导入整合包」入口，
包括 APK（`application/vnd.android.package-archive`）、PDF、任意 bin。用户误点后 ZyNova 被拉起、导入失败、还被顶到前台。
Android 12+ 上这还影响「打开方式」列表的体验。

**本地现状**（`modules/ZalithLauncher/src/main/AndroidManifest.xml:67-89`）：

```xml
<activity-alias android:label="@string/import_modpack"
    android:name="com.movtery.activity.ImportModpackActivity"
    android:exported="true" android:targetActivity=".ui.activities.SplashActivity">
    <meta-data android:name="import_type" android:value="modpack" />
    <intent-filter>
        <category android:name="android.intent.category.DEFAULT"/>
        <action android:name="android.intent.action.VIEW"/>
        <data android:scheme="file"/><data android:scheme="content"/>
        <data android:mimeType="application/*"/>        <!-- ← 太宽 -->
    </intent-filter>
    <intent-filter>
        <category android:name="android.intent.category.DEFAULT"/>
        <action android:name="android.intent.action.SEND"/>
        <data android:mimeType="application/*"/>        <!-- ← 太宽 -->
    </intent-filter>
</activity-alias>
```

**改法**：按上游替换为（本地 `SplashActivity` 靠 `meta-data import_type` 判断类型，`EXTRA_IMPORT_TYPE` 逻辑无需改）：

```xml
<intent-filter>
    <category android:name="android.intent.category.DEFAULT"/>
    <action android:name="android.intent.action.VIEW"/>
    <data android:scheme="file"/>
    <data android:scheme="content"/>
    <data android:mimeType="application/zip"/>
    <data android:mimeType="application/x-zip-compressed"/>
    <data android:mimeType="application/x-zip"/>
    <data android:mimeType="application/octet-stream"/>
</intent-filter>
<intent-filter>
    <category android:name="android.intent.category.DEFAULT"/>
    <action android:name="android.intent.action.SEND"/>
    <data android:mimeType="application/zip"/>
    <data android:mimeType="application/x-zip-compressed"/>
    <data android:mimeType="application/x-zip"/>
    <data android:mimeType="application/octet-stream"/>
</intent-filter>
<!-- 文件管理器给出的 MIME 经常是 octet-stream 或干脆是 */*，靠扩展名兜住 .mrpack -->
<intent-filter>
    <category android:name="android.intent.category.DEFAULT"/>
    <action android:name="android.intent.action.VIEW"/>
    <data android:scheme="file"/>
    <data android:scheme="content"/>
    <data android:host="*"/>
    <data android:pathPattern=".*\\.mrpack"/>
</intent-filter>
```

**风险 / 注意**：
- 极少数文件管理器对 `.zip` 报 `application/octet-stream` 已在列表里；若报 `*/*`，`VIEW` 会走系统「打开方式」，用户仍能选 ZyNova（不会丢入口）。
- 新增的 pathPattern filter **不要**加 `SEND`（SEND 的 data 只有 MIME，没有 path，加了无效）。
- 回归点：文件管理器点 `.mrpack` / `.zip`、浏览器下载完成后点打开、其它应用分享 zip 给 ZyNova；APK 不再出现在列表里即达标。
- 顺带：`ImportControlsActivity` 也是 `application/json`，无需动。

---

### P0-4 `8e46711c6` Java 环境被删/损坏时回落到可用环境

**上游改了什么**：`GameLauncher.kt`（`getRuntime()` 重写 + `launchGame()` 前置校验）、`RuntimesManager.kt`（新增 `isRuntimeExists()`），+21/-7。

**问题是什么**：版本独立设置的运行时 / 全局运行时对应的目录被用户清掉（清理垃圾、迁移存储、应用被"精简"）后，
`RuntimesManager.forceReload(name)` 会拿到一个空 `Runtime`（`release` 文件不存在时 `loadRuntime` 返回 `Runtime(name)`，`javaVersion=0`），
启动以 `Unable to launch: ...` 之类的晦涩错误失败，而且**不会**回落到内置 `Internal-8` 或其它可用环境，用户只能自己去猜。

**本地现状**：

```kotlin
// game/launch/GameLauncher.kt:314-321
private fun getRuntime(): String {
    val versionRuntime = version.getJavaRuntime().takeIf { it.isNotEmpty() } ?: ""
    if (versionRuntime.isNotEmpty()) return versionRuntime          // ← 不校验目录是否存在
    val runtime = AllSettings.javaRuntime.getValue()
    val pickedRuntime = RuntimesManager.loadRuntime(runtime)        // ← 不校验，loadRuntime 不抛

// game/launch/GameLauncher.kt:235
val runtime = RuntimesManager.forceReload(javaRuntime)              // ← 没有 isRuntimeExists 前置校验
```

**改法①**：`game/multirt/RuntimesManager.kt`，在 `isRuntimeUsable` 旁边加：

```kotlin
/** @return 运行时目录是否存在（存在不等于可用，见 [isRuntimeUsable]） */
fun isRuntimeExists(name: String): Boolean {
    return name.isNotEmpty() && File(RUNTIME_FOLDER, name).isDirectory
}
```

（`RUNTIME_FOLDER` 是本文件里已有的字段，直接复用。）

**改法②**：`GameLauncher.getRuntime()` 按上游思路改写（本地变量名/设置名不同，已适配；`Jre.JRE_8.jreName == "Internal-8"`）：

```kotlin
/**
 * 获取 Java 运行环境名称
 * 版本独立设置了**有效**的运行环境 → 直接用它；
 * 否则（未设置 / 目录不存在 / 已损坏）→ 全局设置 → 内置 Internal-8 → 自动挑选
 */
private fun getRuntime(): String {
    val versionRuntime = version.getJavaRuntime()
    var runtime = versionRuntime.ifEmpty { AllSettings.javaRuntime.getValue() }

    if (!RuntimesManager.isRuntimeExists(runtime)) {
        // 全局或版本设置里的环境不存在 / 已损坏：回落到内置 Internal-8，并继续走下面的自动挑选
        runtime = Jre.JRE_8.jreName
    } else if (versionRuntime.isNotEmpty()) {
        return runtime
    }

    val pickedRuntime = RuntimesManager.forceReload(runtime)
    if (AllSettings.autoPickJavaRuntime.getValue()) {
        /* ……以下保持本地现有逻辑不动（Babric=17 / Cleanroom 25/21 / gameManifest.javaVersion 兜底 8）…… */
    }
    return runtime
}
```

**改法③**（可选但推荐，对应上游 `launchGame()` 前置校验）：`GameLauncher.kt:235` 前加

```kotlin
if (!RuntimesManager.isRuntimeExists(javaRuntime)) {
    throw RuntimeException("Selected runtime is broken: $javaRuntime")
}
```

这样即使别的入口绕过 `getRuntime()` 传进来一个坏名字，也能得到一条明确的业务错误，而不是 native 层的怪崩溃。

**风险 / 注意**：
- 本地 `getRuntime()` 后面还有 `pickedRuntime.javaVersion == 0` 的判空式自动挑选逻辑；回落到 `Internal-8` 后 `javaVersion=8`，
  自动挑选仍会把它换到满足游戏要求的最近版本，行为与"用户什么都没设置"一致，是期望结果。
- `Jre` 需要 import：`com.movtery.zalithlauncher.components.jre.Jre`（本地已在同包内多处使用）。
- 回归点：①版本指定一个已删除的运行时 → 应正常启动并回落；②全局运行时被删 → 应回落；③正常指定有效运行时 → 仍用它（不受影响）。
- 建议加单测：`isRuntimeExists` 对不存在名字返回 false（`RuntimesManager` 有既存测试目录 `src/test`）。

---

### P1-1 `f6436a441` 只取「SDL 渲染器库名」与「EGL 常量/ES 版本」

> **不取整套**：完整提交里 `sdl_hook.c` 的改动依赖 `sdlBridgeSetPrimaryWindow`/`sdl_hook.h`/`injectEglProxy` 等
> 本地还没有的 SDL 主窗口桥接（本地 `input_bridge_v3.c` 691 行里没有任何 SDL 窗口状态），整套贴进来编译不过。

**(a) `GameLauncher.kt:421-422`：`SDL_OPENGL_LIBRARY` 传错了东西**（真 bug，1 行）

```kotlin
// 本地现状
val rendererId = renderer.getRendererId()
envMap["SDL_OPENGL_LIBRARY"] = rendererId        // "opengles2" / "vulkan_zink" / "opengles3" —— 不是 .so 名字
```

SDL 用这个变量决定 `SDL_GL_LoadLibrary` 加载哪个 GL 库；传 id 必然加载失败（日志里是 `Could not load OpenGL library`），
然后走 SDL 默认解析。改成渲染器声明的库名（本地 `RendererInterface:87` 已有该方法，各渲染器都实现了：

`GL4ESRenderer → libgl4es_114.so`、`IronizedZinkRenderer → Zink.GL_NAME`、`MobileGluesRenderer → libmobileglues.so`、`LTWRenderer → libltw_turbo.so`）：

```kotlin
// 上游 f6436a441 的改法
envMap["SDL_OPENGL_LIBRARY"] = renderer.getRendererLibrary()
```

若同时想跟上游统一写法（可读性），把后面的 `if (renderer is ConfigurableRenderer)` 段改成 `envMap += if (...) {...} else {...}`
——**本地没有 `ConfigurableRenderer`/`configuredRenderer`**，所以只改赋值这一行，`envMap += renderer.getRendererEnv().value` 保持不变。

**(b) `jni/sdl_hook.c:71-73`：两个 EGL 常量写错**

```c
// 本地现状（也是上游修之前的样子）
#define EGL_CONTEXT_CLIENT_VERSION    0x3098
#define EGL_CONTEXT_MAJOR_VERSION_KHR 0x30FB   // ← 错：EGL_KHR_create_context 里 MAJOR 与 CLIENT_VERSION 同值 0x3098
#define EGL_CONTEXT_MINOR_VERSION_KHR 0x30FC   // ← 错：MINOR 才是 0x30FB
```

后果：`normalizeEglContextAttribs()`（`:139`）按 `EGL_CONTEXT_MAJOR_VERSION_KHR(0x30FB)` 去匹配属性，
实际匹配到的是**MINOR** 属性，于是"剔除不兼容 KHR 版本属性、再补 CLIENT_VERSION"的兼容重试在部分宿主 EGL 上等于没做
（SDL + 移动 ES 渲染器下 `eglCreateContext` 失败 → 黑屏/退出）。

```c
// 上游改法
#define EGL_CONTEXT_MAJOR_VERSION_KHR 0x3098
#define EGL_CONTEXT_MINOR_VERSION_KHR 0x30FB
```

建议**同时**把常量名/magic number 语义化的部分抄过来（不影响编译，纯可读性），并让 ES2 兜底使用渲染器声明的 ES 主版本：

```c
// 上游新增：使用渲染器声明的 ES 主版本，避免把桌面 GL 版本塞进 ES 请求
static int sdlGlesMajorVersion(void) {
    const char *value = getenv("LIBGL_ES");
    int version = value != NULL ? (int) strtol(value, NULL, 0) : 2;
    return version >= 2 && version <= 3 ? version : 2;
}
```

```c
// 本地 sdl_hook.c:226 现状：ES3 渲染器也被硬编码降到 CV=2
EGLint es2[3] = {EGL_CONTEXT_CLIENT_VERSION, 2, EGL_NONE};
return sOrigEglCreateContext(dpy, config, share, es2);

// 上游改法
int fallbackVersion = sdlGlesMajorVersion();
LOG_TO_W("SDL_Hook: retrying eglCreateContext with renderer ES version CV=%d after CV=%d failed", fallbackVersion, version);
EGLint fallback[3] = {EGL_CONTEXT_CLIENT_VERSION, fallbackVersion, EGL_NONE};
return sOrigEglCreateContext(dpy, config, share, fallback);
```

以及 `forceEglProfileEs()`（`:399`）里把 `20/4` 魔法数换成 SDL 枚举、并按渲染器 ES 版本设置 MAJOR/MINOR、剔除 forward-compatible 标志
（需要多 dlsym 一个 `SDL_GL_GetAttribute`，上游就是这么做的；如果不想动 dlsym 表，**可只抄 MAJOR 版本 + 常量**，
`SDL_GL_GetAttribute` 那段是可选的加固）。

**风险**：`sdl_hook.c` 是 native，改完必须真机验证：GL4ES（ES2）、MobileGlues（ES3）各启动一次；
失败时回退路径（宿主拒绝后 CV=渲染器版本）要能从日志确认。**没有 native 构建/真机条件的版本不要动这部分。**

---

### P1-2 `a2e3ef5bd` 内建游戏版本列表补齐

**精确 diff（本地 vs 上游 main）**：

```diff
--- assets/game/versions.txt
+2.0_purple
+2.0_red
+2.0_blue
 1.5.2
 ...
-26.3-pre-4                     # 上游已删（不存在的版本号）
 ...
 26.4-pre-2
+26.4-pre-3
+26.4-rc-1
+26.4-rc-2
+26.4                           # ← 正式版 26.4

--- game/versioninfo/_MinecraftVersionCatalog.kt
-val popularVersions = listOf("26.2", "26.1", ...)
+val popularVersions = listOf("26.4", "26.3", "26.2", "26.1", ...)
```

**改法**：`assets/game/versions.txt` **直接用上游 main 的文件整体覆盖**（本地该文件与上游只差上面这些行，没有本地私有内容），
`_MinecraftVersionCatalog.kt` 的 `popularVersions` 同步加 `"26.4", "26.3"`。
**注意**：不要手工只加 26.4 而保留 `26.3-pre-4` —— 那个版本号上游判定为错误数据已删。
`meta/CHANGELOG.md` 里 28.5.1 写的「内置版本列表补 26.4 系列」需要在本版补一句"补到 26.4 正式版"。
**风险**：极低；唯一影响是「下载游戏」页可选版本列表与首页热门版本。

---

### P1-3`658543b75` 的本地等价问题：检测用的驱动 ≠ 启动时真正用的驱动

**上游的问题**：版本配置页里改了驱动/系统驱动开关后点「检测 Vulkan 支持」，检测读的是**已保存**的配置（旧值），
于是结论与实际启动不一致。上游改成把当前页面状态打成 `VulkanCheckRequest(driverId, useCustomDriver)` 再传下去。

**本地为什么不是同一个 bug**：本地配置页是**即时保存**（`VersionConfigScreen.kt:145-147` → `config.xxx = ...; config.saveOrShowError(...)`），
`version.getDriver()` 读的就是同一个 `versionConfig` 对象，所以「页面值没生效」不存在。

**但本地有另一条同类不一致（真 bug）**：开了全局「使用系统 Vulkan 驱动」（`AllSettings.zinkPreferSystemDriver`）时，
- 启动路径：`game/launch/Launcher.kt:457` 设 `POJAV_ZINK_PREFER_SYSTEM_DRIVER=1`，native `egl_bridge.c:load_vulkan()`
  在该变量为 `1` 时**不加载**自定义驱动，直接用系统 loader；
- 检测路径：`viewmodel/VulkanCheckerViewModel.kt:85`、`:106` 却是 `val useTurnip = !driver.isLauncher`，
  只看驱动是不是插件，**完全无视那个开关**。

结果：用户选了插件驱动 + 打开"用系统驱动"时，检测用插件驱动跑、实际用系统驱动跑，检测结论可能反着报（判为不支持 → 拦下启动；或判为支持 → 进去崩）。

**改法**（2 处 + 1 个新函数，共 +6/-2）：

```kotlin
// viewmodel/VulkanCheckerViewModel.kt
private fun useCustomDriver(driver: Driver): Boolean {
    // 开了「使用系统 Vulkan 驱动」时，启动侧不会加载自定义驱动（Launcher.kt:457 → egl_bridge load_vulkan）
    return !driver.isLauncher && !AllSettings.zinkPreferSystemDriver.getValue()
}

suspend fun check(version: Version): VulkanCheckResult = mutex.withLock {
    val driver = DriverPluginManager.getDriver(version.getDriver())
    val useCustomDriver = useCustomDriver(driver)          // 原：val useTurnip = !driver.isLauncher
    val result = doCheck(useCustomDriver, driver)
    ...
}

suspend fun ensureSupported(version: Version): Boolean {
    val driver = DriverPluginManager.getDriver(version.getDriver())
    val useCustomDriver = useCustomDriver(driver)          // 同上
    val path = driverPath(useCustomDriver, driver)
    ...
}
```

（`AllSettings` 需 import：`com.movtery.zalithlauncher.setting.AllSettings`；`zinkPreferSystemDriver` 定义在 `setting/AllSettings.kt:140`。）
缓存记录里的 `useTurnip` 字段名可以不动，它已经参与 `record` 一致性判定，值语义变化会自动使旧记录失效 —— 这正是想要的。

**如果以后要移植上游「版本级使用系统 Vulkan 驱动」整套**（`31145c17a` + `716078caa` + 本条的 `VulkanCheckRequest`）：
文件清单是 `VersionConfig.kt`(加字段)、`Version.kt`(加 `isZinkPreferSystemDriverEnabled()`)、`RendererSettingsScreen.kt`、
`GameLaunchFlow.kt`、`LaunchGameViewModel.kt`、`MainActivity.kt`、`EventViewModel.kt`、`VersionConfigScreen.kt`、
`LauncherElements.kt`、`VCOperation.kt`、`VulkanChecker.kt`、`VulkanCheckerViewModel.kt` + 新增 `utils/device/VulkanCheckRequest.kt`，
再配一条 `SettingDescriptions` 文案 —— 这是**成套**改动，28.5.4 不建议，留到下一个功能版。

---

### P1-4 `672947e67` 只取 coil3 的一行（图片变更后不刷新）

**上游改了什么**：新增 `ui/components/LocalImage.kt`（192 行，自带 `LocalFileRevisions` 版本总线）+ 19 处调用点从 `Image` 换成 `LocalImage`
+ `ZLApplication` 加 `.addLastModifiedToFileCacheKey(true)`。总量 20 文件 +380/-165。

**问题是什么**：coil3 的内存/磁盘缓存键默认只有 Uri/文件路径。同一路径的图片被**覆盖**（整合包装完写入 `VersionIcon.png`、
换背景图、换皮肤、截图管理刷新）后，coil 仍返回旧图 —— 表现是"换了图标/背景，界面没变，重启才变"。

**本地现状**：`ZLApplication.newImageLoader()`（`ZLApplication.kt:114-150`）没有这一行；也没有 `LocalImage`/`LocalFileRevisions`。
关键写入点本地同样存在：`ModPackInstaller.kt:425`（写 `VersionIcon.png`）、`MultiMCPack.kt:110`（复制图标）。

**改法（最小、值得本版做）**：

```kotlin
// ZLApplication.kt newImageLoader() 里，加一行 import
import coil3.request.addLastModifiedToFileCacheKey
// ...
return ImageLoader.Builder(context)
    // ... memoryCache/diskCache/components 保持原样
    .addLastModifiedToFileCacheKey(true)   // ← 新增：文件 mtime 进缓存键，覆盖写后自动失效
    .crossfade(true)
    .build()
```

（coil 版本 `3.6.1`（`gradle/libs.versions.toml:7`）已提供该 API。）这一行能覆盖「版本图标、背景图、收藏夹图标、截图缩略图」等绝大多数"文件被覆盖"的场景。
**剩余需要 `LocalImage` 的只有「同一文件在 UI 已显示时被原地改写且 mtime 不变/精度不足」的极端场景**（如某些 ROM 上 `lastModified` 秒级），
如果 28.5.4 之后仍有用户反馈，再整体移植 `LocalImage.kt` + 19 处调用点（工作量 20 文件，建议单开一版）。

**风险**：磁盘缓存条目会因 mtime 变化而略增（同一文件多份），可忽略；`SvgDecoder`/`GifDecoder` 不受影响。

---

### P1-5 `e9fa96a9` 只取「启动失败时错误处理路径自身不崩」

**上游改了什么**：①把 `Fishnet.init/MMKV.initialize/loadAllSettings/Logger.initialize` 从第二个 `runCatching` 提前到第一个，
用统一 `onLaunchFailed()` 出口；②`PathManager` 删掉 `DIR_LAUNCHER_LOGS`/`FILE_CRASH_REPORT` 两个 `lateinit`，
改成 `ensureExternalFilesDir(context)` / `getLauncherLogsDir(context)` / `getLauncherCrashFile(context)` 按 Context **惰性**解析并 `ensureDirExists`；
③`Logger` 的日志目录改为从外部传入，`Logger.pack` 删除、分享日志改调 `zipDirectory`。

**本地为什么还需要（部分）**：`ZLApplication.kt` 里 `writeCrashFile(file = PathManager.FILE_CRASH_REPORT)`（`ZLApplication.kt:70`、`:99`）
以及 `ErrorActivity.kt:123`、AI 工具 `ai/agent/tools/LogTools.kt:207` 都直接用这个 `lateinit`。
只要 `PathManager.refreshPaths()` 在 `FILE_CRASH_REPORT = ...`（`PathManager.kt:123`）之前抛异常，
崩溃处理路径自己就会再抛 `UninitializedPropertyAccessException`，用户看到的是"启动就闪退、没有报告、日志目录里什么都没有"。
（`refreshPaths` 里 `migrateRuntimesToPrivate`/`migratePublicFlatLayout` 都包了 `runCatching`，但 `resolveLauncherLogsDir()`、
`publicRootDir()` 等仍可能因为异常的存储状态抛。）

**建议改法（本地版，改动小、不动 Logger 结构）**：

```kotlin
// path/PathManager.kt：保留 lateinit 兼容既有调用方，但给错误处理路径一个不依赖初始化的兜底
fun getLauncherCrashFile(context: Context): File {
    val dir = if (::FILE_CRASH_REPORT.isInitialized) FILE_CRASH_REPORT.parentFile
              else File(context.filesDir, "logs").also { it.mkdirs() }   // 私有目录一定可写
    return File(dir, "launcher_crash.log")
}
```

```kotlin
// ZLApplication.kt onCreate()：把 init 整体包起来，失败也能落地崩溃报告
override fun onCreate() {
    super.onCreate()

    // 崩溃处理器先装、且路径不依赖 PathManager 是否初始化成功
    Thread.setDefaultUncaughtExceptionHandler { _, th ->
        TaskSystem.stopAll()
        val throwable = if (th is SplashException) th.cause!! else th
        runCatching { Logger.error("Startup", "An exception occurred", throwable) }
        writeCrashFile(file = PathManager.getLauncherCrashFile(this), throwable = throwable) {
            Log.w("ZLApplication", "An exception occurred while saving the crash report", it)
        }
        showLauncherCrash(this, throwable, th !is SplashException)
        Process.killProcess(Process.myPid())
    }

    runCatching {
        refreshContext(this)                 // ← 原来在 handler 之前，异常时连报告都没有
        Fishnet.init(this, PathManager.DIR_NATIVE_LOGS.absolutePath)
        MMKV.initialize(this)
        loadAllSettings(this)
        Logger.initialize(this)
        initializeData()
        PathManager.DIR_FILES_PRIVATE = getDir("files", MODE_PRIVATE)
        DEVICE_ARCHITECTURE = Architecture.getDeviceArchitecture()
        /* x86 目录修正保持不变 */
    }.onFailure { launchTh ->
        writeCrashFile(file = PathManager.getLauncherCrashFile(this), throwable = launchTh) {
            Log.w("ZLApplication", "An exception occurred while saving the crash report", it)
        }
        showFatalError(this, launchTh)
    }
}
```

**风险 / 注意**：
- 这是**防御性**改动，不是已知崩溃的修复（#107 已单独修好，见 1.2）。收益是"以后安装包在奇怪 ROM 上初始化失败时，用户能拿到一份 log 发出来"。
- 如果要更彻底（像上游一样删掉两个 lateinit），会牵动 `ErrorActivity.kt`、`LogTools.kt`、`LauncherSettingsScreen` 的日志打包，改动面偏大，**28.5.4 不做**。
- 注意 `Logger.error` 在 `Logger.initialize` 之前调用是否安全：本地 `Logger` 内部有 `isInitialized` 保护/缓冲（`Logger.kt`），所以套 `runCatching` 兜一下即可。

---

### P2-1 `c33cff53f` 里唯一能独立移植的 1 行

`jni/egl_bridge.c:86-92`（本地）：

```c
EXTERNAL_API void* pojavGetCurrentContext() {
    if (pojav_environ->config_renderer == RENDERER_VIRGL)
        return virglGetCurrentContext();
    return br_get_current();          // ← br_get_current 可能为 NULL（bridge 未初始化 / 该渲染器未注册）
}
```

上游在本提交里加了 `if (br_get_current == NULL) return NULL;`。**建议抄这 1 行**（纯防御，零风险，
避免渲染器初始化失败时在 native 里解引用空函数指针，变成 SIGSEGV 而不是可读的 Java 异常）。
`pojavMakeCurrent()` 里的 `sdlBridgeIsRenderActive()` 守卫**不要抄**：本地没有 SDL 主窗口桥接（`input_bridge_v3.c` 无 `sSdlPrimaryWindow`），抄了编译不过。

### P2-2 `8e56de3a9` 剩余 21 个文件补 `CancellationException` 重抛

上游模式（39 文件统一是这一个写法，本地已有 76 个文件这么做）：

```kotlin
}.onFailure { e ->
    if (e is CancellationException) throw e      // 先重抛，再记录
    Logger.error(TAG, "...", e)
}
```

**本地仍缺的 21 个文件**（逐个核对过，本地存在但对 `CancellationException` 不做特判）：

```
filemanager/viewmodel/controllers/ExtractController.kt
filemanager/viewmodel/controllers/TrashController.kt
game/account/Account.kt
game/account/AccountsManager.kt
game/account/offline/OfflineYggdrasilServer.kt
game/download/jvm_server/JvmService.kt
game/download/modpack/install/_ParserModPack.kt
game/download/modpack/platform/mcbbs/MCBBSPackMetaParser.kt
game/version/export/platform/ModrinthPackExporter.kt
game/version/mod/update/ModData.kt
game/version/mod/update/ModUpdater.kt
game/version/multiplayer/ServerData.kt
game/version/multiplayer/ServerPinger.kt
game/version/multiplayer/ServerRedirect.kt
terracotta/TerracottaNodeList.kt
ui/activities/MainActivity.kt              (catch 顺序里漏 CancellationException 分支，导致「取消」走 onError)
ui/activities/SplashActivity.kt
ui/screens/main/control_editor/edit_layer/EditControlLayerDialog.kt
ui/screens/main/control_editor/edit_widget/CloneWidgetDialog.kt
viewmodel/AccountManageViewModel.kt
viewmodel/LauncherUpgradeViewModel.kt
```

另 8 个上游文件本地不存在（`StyleCabinet.kt`、`_PlatformSearch.kt`、`CurseForgePackExporter.kt`、`DownloadAddonScreen.kt`、
`_Download.Single.kt`、`SearchAddonScreen.kt`、`ServerCardManager.kt`、`SponsorsViewModel.kt`），N/A。
**风险**：极低，但**别机械替换**——只改「catch/onFailure 里记日志或吞异常」的位置；`invokeOnCompletion`/`finally` 里不要加重抛（会变成未捕获异常）。
建议拆成 2~3 个提交，各自跑单测。

### P2-3 `8e46711c6` 附带：JNA 版本名带 `-mojang` 后缀时找不到目录（可选，1 行）

本地 `GameLauncher.kt:140-145` 用版本 JSON 里的 jna 版本号直接拼目录：

```kotlin
jnaDir = gameManifest.libraries?.find { it.name.startsWith("net.java.dev.jna:jna:") }
    ?.let { parseLibraryComponents(it.name).version }
    ?.let { jnaVersion -> File(LibPath.JNA, jnaVersion) }
    ?.takeIf { it.exists() }
```

本地随包 JNA 目录是纯版本号（`assets/runtimes/jna/*.zip` 里是 `jna/4.4.0 … jna/5.18.0`）。
若某个 MC 版本的库名是 `net.java.dev.jna:jna:5.17.0-mojang`（Mojang 打过补丁的 JNA），这里会 `takeIf { it.exists() }` 失败 → `jnaDir = null`，
不会崩，但会丢掉 JNA 路径优化（`jna.boot.library.path` 不设）。上游的修法是 `resolveJnaNativeVersion(v) = v.removeSuffix("-mojang")`。
**建议**：加一行 `.let { it.removeSuffix("-mojang") }` 就好；**不要**移植上游那套 `JnaNativeDownloader`（本地 JNA 是随包 zip，架构不同）。

### P2-4（可选）`b975c06f5` Gitee 镜像回退

新功能：更新检查 / 赞助名单在 GitHub 不通时回退 Gitee 镜像（`Internal.kt`、`UrlManager.kt`、`NetWorks.kt`、两个 ViewModel、2 个单测）。
本地更新检查是自有实现（无 `Internal.kt`），无法直接抄；对国内用户确实有价值，但属于功能而非修复。**建议 28.5.4 不做，登记为后续待办**。

---

## 4. 明确不建议项及原因

| 项 | 原因 | 若强行移植的风险 |
|---|---|---|
| `d15fbaaca` PanVK 自定义 Vulkan 驱动插件（23 文件） | 这是**新功能**不是修复。核心在 native：`driver_helper.c` 的 `loadTurnipVulkan`→`loadCustomVulkan(driver_lib, gpu_family)`、`vulkan_checker.c` JNI 签名变更（新增 `jboolean jUseCustomDriver` + `driverLib`/`driverGpu`）、`Android.mk` 把 `-DADRENO_POSSIBLE` 改名 `-DCUSTOM_VKDRIVER_POSSIBLE`；Kotlin 侧要给 `Driver` 加 `lib`/`gpu` 元数据并改 `VulkanCheckerViewModel`/`VulkanCapabilities`（构造签名 `(IIILjava/util/List;Ljava/util/Map;Z)V` 变了，JNI 与 Kotlin 必须同时改）。 | NDK 重编 + 4 ABI + 真机（Mali/PanVK 设备）验证缺一不可；`CUSTOM_VKDRIVER_POSSIBLE` 上游默认是**注释掉/仅 arm64**，没有 PanVK 插件时行为不变但多一层 native 风险；且它依赖 P1-3 那套「版本级系统驱动」语义，单独搬会语义错乱。**登记为 28.6 功能项。** |
| `c33cff53f` / `96b1eeab` 整套 SDL 上下文兼容 | 依赖本地**不存在**的 SDL 主窗口桥接：`input_bridge_v3.c` 的 `sSdlPrimaryWindow`/`sdlBridgeSetPrimaryWindow`、`sdl_hook.c` 的 `sdl_hook.h`/`injectEglProxy`/窗口复用引用计数。上游 `sdl_hook.c`（HEAD）与本地差 200+ 行，是**两代实现**。 | 直接贴 patch 编译失败；硬造一套窗口状态又没人验证过，比不修更危险（SDL 路径黑屏/文本输入失效）。只取 P1-1 与 P2-1 的隔离改动。 |
| `c6e233d82` SDL aar + JNI 注册/设备枚举 | 上游把 `SDL-release.aar` 换成新版并**同步改 vendored 的 `org/libsdl/app/*.java`**（+1033/-254）；本地没有 `java/org/libsdl/app/` 源码（直接用 aar 里的类）。 | 只换 aar 不同步 Java：`SDL.setupJNI`/`SDLControllerManager` 行为不匹配，手柄枚举/文本输入会坏；全量同步则等于整套 SDL 升级，需要真机手柄回归。 |
| `58bc12ba6` RtL 主界面版本图标 | 修的是 `ui/components/CutoutBox.kt` 里 `placeRelative`→`place`。本地**没有** `CutoutBox.kt`，全仓库 `placeRelative` 出现 0 次；主页/版本卡是本地重写的组件。 | 无可改之处；若为"对齐"新建一个 CutoutBox 反而引入新代码。 |
| `0bb193348` 主页卡片工具条点击失效 | 修的是上游 `HomeGrid.kt` 里 `barGuard()` 消费全部指针事件。本地主页已重写（`ui/screens/content/home/` 只有 `ActionMenuDrag.kt`），无 `pointerInput` 全消费守卫，`awaitEachGesture` 全仓库 0 处。 | 无对应问题；照抄会与本地拖拽排序实现冲突。 |
| `ee645ce3a` NeoForge BMCLAPI | **本地已同步且更完整**：本地把 `https://maven.neoforged.net/releases` 整段映射到 `BMCLAPI.MAVEN`，并注释说明 `cpw/mods`、`org/ow2` 等子树也不再走国外源（上游只改了映射写法，效果相同）。 | 无收益，改了反而可能丢掉本地更宽的覆盖。 |
| `892987fbe` 对话框高度超屏 | 28.5.1 已同步（`ui/components/Dialogs.kt:88-92`）。 | 无。 |
| `8fa7dd521` JNA 原生库下载与回退 | 本地 JNA 是**随包 zip**（`assets/runtimes/jna/jna-arm64.zip`，覆盖 4.4.0~5.18.0）由 `UnpackJnaTask` 解包，不存在"按 ABI 下载"的场景。 | 引入一个永远用不到的下载器 + 160 行代码 + 测试；还会和 `UnpackJnaTask` 抢目录。只保留 P2-3 的一行后缀处理。 |
| `5f61672fa`/`94b6badeb`/`fe1427a4c` 账号报错重构 | 与本地 `AccountUtils`/账号 UI 副作用架构冲突（28.5.0 已决定不跟），且是 29 文件重构。 | 冲突解决成本远超收益，容易把登录路径改回归。 |
| `e27303b3a`/`923e65fc3` PetLib | 本地无 PetLib（0 处引用）。 | 不适用。 |
| `1613a8abd` 等 NoteWeaver 5 提交 + `28dfda2e6` 帮助对话框 | 本地无 `note_weaver/`。 | 不适用。 |
| `e3516e18e` GLFW Functions 重构 | 上游自己在 `6d0d288d4`（12-06）**revert 了 PR#2346**。 | 跟着改就是跟着回滚。 |
| `038cb02fd` 模组管理状态丢失 | 修的是上游 `VersionViewModelStores.kt`，本地无此文件（导航状态存储方式不同）。 | 不适用。 |
| `1789971be`/`0fe07ee41`/`86466b4a4` | 分别是大范围 UI/导出重构（19/1/1 文件），本地对应页面已重写；`CreateDocument` 本地收藏页已用。 | 冲突多、收益低。 |
| 14 个 i18n 提交 | ZyNova 有自己的翻译体系 + 法务本地化（`LegalBodies*.kt`），逐条挑选成本高；其中有价值的只有「前台服务被误译成后台」一类语义错误。 | 大范围覆盖 `res/values-*` 会冲掉本地文案。 |
| `345054017` 日志路径 | 纯日志增强。 | 无。 |

---

## 5. 本地已同步项核对（避免重复劳动）

| 上游提交 | 本地证据 |
|---|---|
| `892987fbe` 对话框高度 | `ui/components/Dialogs.kt:88-92` `rememberDialogMaxHeight()` + `heightIn(max = ...)` |
| `ee645ce3a` NeoForge 镜像 | `game/addons/mirror/BMCLAPI.kt:46-63`（整段 `maven.neoforged.net/releases` 映射） |
| `8e56de3a9`（部分） | 76 个文件已含 `CancellationException` 处理；剩 21 个见 P2-2 |
| `314c2a24`（部分） | `versions.txt` 到 `26.4-pre-2`，缺正式版（P1-2） |
| `31145c17a` C 部分 | `egl_bridge.c` 已有 `"0"` 判断（28.5.1 同步记录） |
| #107（等于上游 `e9fa96a98` 的动机） | `MainActivity.kt:168-174` 注释 + `:241` 首次求值挪到 `super.onCreate()` 后（本地修法） |

---

## 6. 验证建议（给 28.5.4 的验收清单）

**P0（必测）**
1. 断网/限速到超时（可把 `DOWNLOAD_PER_FILE_TIMEOUT` 临时改 5s）：下载游戏库文件 → 应在 5s 后**弹错误**、任务面板显示失败、按钮恢复可点（改前：永远停在下中）。
2. 离线账号：换皮肤模型（经典→纤细）→ 记下启动日志里的 `--uuid`，确认换皮肤前后 **UUID 不变**、皮肤外观正常变化。
3. 在文件管理器点一个 APK → "打开方式"里**不再**出现 ZyNova；点 `.mrpack` / `.zip` → 仍能正常导入。
4. 把 `files/runtimes/Internal-8`（或实例指定的运行时目录）改名 → 启动实例应回落到可用运行时并进入游戏，日志有回落记录。

**P1（建议测）**
5. SDL 渲染路径（若本版会启用）：GL4ES + MobileGlues 各启动一次，日志中不再有 `SDL_OPENGL_LIBRARY` 相关加载失败；`sdl_hook.c` 改动需 native 构建。
6. 下载页版本列表出现 `26.4`；首页热门版本出现 26.3/26.4。
7. 开「使用系统 Vulkan 驱动」+ 选一个插件驱动 → 点「检测 Vulkan 支持」，结论应与实际启动一致（改动前后对比日志里的 `custom driver: true/false`）。
8. 换实例图标（整合包安装）→ 主界面图标立即刷新（不需要重启）。
9. 人为让初始化失败（临时在 `ZLApplication` 抛异常）→ 能得到 `launcher_crash.log` 而不是二次崩溃。

**通用**
10. `./gradlew ZalithLauncher:test` 必须绿（`build_apk.yml` 会先跑单测）；新增 `NetWorkUtils` 超时测试与 `isRuntimeExists` 测试建议放进 `src/test`。
11. 若有新增用户可见错误提示，`res/values/strings.xml`（英文）与 `res/values-zh-rCN/strings.xml`（中文）必须成对补。

---

## 附录 A：上游 12-02 ~ 12-11 全部实质提交与结论

（34 个非合并、非 i18n 提交；合并提交 `96b1eeab`(=#2400)、`a9d21a81`(=#2416)、`d92187c42`(=#2401) 的内容已并入其子提交。）

| 提交 | 日期 | 标题 | 结论 |
|---|---|---|---|
| `658543b75` | 12-09 | fix: 版本配置页内 Vulkan 检测未使用新配置 | ⚠️ 本地前提不同；改做 P1-3 |
| `d15fbaaca` | 12-09 | feat: 支持 PanVK 等自定义 Vulkan 驱动插件 | ❌ 功能项，28.6 |
| `a2e3ef5bd` | 12-09 | update: 更新内建游戏版本列表 | ✅ P1-2 |
| `62c971696` | 12-08 | fix: 变更离线账号的皮肤后 UUID 重生成 | ✅ P0-2 |
| `c33cff53f` | 12-08 | fix: 防止 GLFW 解绑 SDL 渲染上下文 | ❌ 整套不移植；只取 P2-1 一行 |
| `f6436a441` | 12-08 | fix: 修复 SDL OpenGL ES 上下文兼容性 | ⚠️ P1-1（只取 2 处） |
| `ea0a8a64c` / `e83af6736` | 12-06/05 | bump 2.9.2 / 2.9.1 | — |
| `58bc12ba6` | 12-06 | fix: RtL 主界面版本图标 | ❌ 本地无该组件 |
| `e9fa96a98` | 12-06 | fix: 处理启动器初始化的时序问题 | ⚠️ P1-5（部分） |
| `672947e67`（合并 `2cad36baf`） | 12-05 | fix: 图片文件变更后未刷新 | ⚠️ P1-4（1 行） |
| `ee645ce3a` | 12-05 | fix: NeoForge 支持库启用 BMCLAPI 镜像 | ✅ 已同步 |
| `b65ed575b` | 12-05 | fix: 下载文件超时时无法中断任务 | ✅ **P0-1** |
| `923e65fc3` / `e27303b3a` | 12-05 | PetLib 移除诊断 / GPU 加速 | ❌ 本地无 PetLib |
| `c6e233d82` | 12-04 | fix: 更新 SDL 并修复 JNI 注册与设备枚举 | ❌ 需整套 SDL 升级 |
| `1789971be` | 12-03 | chore: 整合包导出改 CreateDocument | ❌ 本地已重写 |
| `8e46711c6` | 12-03 | fix: Java 环境不存在/损坏时回落 | ✅ **P0-4** |
| `892987fbe` | 12-03 | fix: 对话框高度超屏 | ✅ 已同步 |
| `8fa7dd521` | 12-03 | fix: JNA 原生库下载与回退 | ❌ 架构不同（可选 P2-3 一行） |
| `b975c06f5` | 12-03 | feat: 更新检查/赞助名单接 Gitee 镜像 | ❌ 功能项 |
| `345054017` | 12-03 | chore: 日志输出 libpojavexec 路径 | ❌ 收益极低 |
| `e3516e18e` | 12-02 | refactor: GLFW 走 Functions 函数指针 | ❌ 上游已 revert |
| `8e56de3a9` | 12-02 | fix: 不应吞掉 CancellationException | ⚠️ 补 21 文件（P2-2） |
| `94b6badeb`/`fe1427a4c`/`5f61672fa` | 12-02 | 账号登录报错重构 3 连 | ❌ 架构冲突 |
| `0bb193348` | 12-02 | fix: 主页卡片工具条点击失效 | ❌ 本地主页已重写 |
| `c2a2a68cc` | 12-02 | fix: 收窄整合包导入 intent-filter | ✅ **P0-3** |
| `6d0d288d4` | 12-06 | revert PR#2346 | ℹ️ 说明上游放弃了 GLFW Functions |
| `0fe07ee41`/`86466b4a4`/`3ba63170c`/`a2111ff27` | 12-02~06 | Addon UI 调整 / 翻译 | ❌ 收益低或本地无对应 |

---

## 附录 B：本次可复现的核对命令

```bash
# 上游某提交改了哪些文件
API="https://api.github.com/repos/ZalithLauncher/ZalithLauncher2/commits/<sha>"

# 上游当前文件（用于逐行 diff）
API="https://api.github.com/repos/ZalithLauncher/ZalithLauncher2/contents/<path>?ref=main"

# 本地核对示例
grep -n "SDL_OPENGL_LIBRARY" modules/ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/launch/GameLauncher.kt
grep -rn "addLastModifiedToFileCacheKey" modules/ZalithLauncher/src/main/java/   # 当前应为 0 处
grep -rn "placeRelative\|CutoutBox\|HomeGrid" modules/ZalithLauncher/src/main/java/  # 当前应为 0 处
grep -n "EGL_CONTEXT_MAJOR_VERSION_KHR" modules/ZalithLauncher/src/main/jni/sdl_hook.c
grep -c "CancellationException" modules/ZalithLauncher/src/main/java/com/movtery/zalithlauncher/game/account/Account.kt  # 当前 0
```

> 说明：GitHub token 仅用于本研究的 API 调用（只发 `api.github.com`），未写入仓库、未写入本报告。
