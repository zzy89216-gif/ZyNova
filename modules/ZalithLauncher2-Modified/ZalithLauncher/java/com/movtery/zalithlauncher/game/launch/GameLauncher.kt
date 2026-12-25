/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.game.launch

import android.app.Activity
import android.os.Build
import android.os.Parcelable
import android.widget.Toast
import androidx.annotation.Keep
import androidx.compose.ui.unit.IntSize
import com.movtery.zalithlauncher.utils.string.compareVersion
import com.movtery.zalithlauncher.components.jre.findJnaNativeDir
import com.movtery.zalithlauncher.components.jre.findFallbackJnaNativeDir
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ZLApplication
import com.movtery.zalithlauncher.bridge.LoggerBridge.append
import com.movtery.zalithlauncher.bridge.LoggerBridge.appendTitle
import com.movtery.zalithlauncher.bridge.ZLBridge
import com.movtery.zalithlauncher.components.jre.Jre
import com.movtery.zalithlauncher.context.readAssetFile
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountType
import com.movtery.zalithlauncher.game.account.offline.OfflineYggdrasilServer
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.game.parseLibraryComponents
import com.movtery.zalithlauncher.game.multirt.Runtime
import com.movtery.zalithlauncher.game.multirt.RuntimesManager
import com.movtery.zalithlauncher.game.path.GamePathManager
import com.movtery.zalithlauncher.game.plugin.Plugin
import com.movtery.zalithlauncher.game.plugin.driver.DriverPluginManager
import com.movtery.zalithlauncher.game.plugin.renderer.RendererPluginManager
import com.movtery.zalithlauncher.game.renderer.RendererLaunchHistory
import com.movtery.zalithlauncher.game.renderer.Renderers
import com.movtery.zalithlauncher.game.support.touch_controller.ControllerProxy
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionInfoParser
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.versioninfo.models.GameManifest
import com.movtery.zalithlauncher.path.LibPath
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.device.Architecture
import com.movtery.zalithlauncher.utils.file.child
import com.movtery.zalithlauncher.utils.file.ensureDirectorySilently
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.isBiggerTo
import com.movtery.zalithlauncher.utils.string.isEqualTo
import com.zynova.plugin.api.ZyNovaPluginApi
import kotlinx.parcelize.Parcelize
import org.lwjgl.glfw.CallbackBridge
import java.io.File
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext

private const val TAG = "GameLauncher"

@Keep
@Parcelize
class LaunchConfig(
    val version: Version,
    val account: Account,
): Parcelable

class GameLauncher(
    private val activity: Activity,
    config: LaunchConfig,
    onExit: (code: Int, isSignal: Boolean) -> Unit,
    openPath: (folder: File) -> Unit
) : Launcher(
    //退出回调里补一条「本次渲染器启动结果」的记录，供「自动渲染器」下次选渲染器时参考。
    //放在包一层而不是改 Launcher：JVM 退出时 native 会调用 onExit(exitCode, isSignal)，
    //这里拿到的是真实退出结果；记录失败也绝不能影响游戏退出流程（见 recordLaunchResult）。
    onExit = { code, isSignal ->
        recordLaunchResult(config, code, isSignal)
        //插件事件：游戏退出（失败绝不能影响退出流程）
        runCatching {
            PluginManager.emitEvent(
                ZyNovaPluginApi.EVENT_GAME_EXITED,
                config.version.getVersionName()
            )
        }
        onExit(code, isSignal)
    },
    openPath = openPath
) {
    private lateinit var gameManifest: GameManifest
    private var jnaDir: File? = null
    private val offlineServer = OfflineYggdrasilServer(0)

    private val version = config.version
    private val usingAccount = if (version.offlineAccountLogin) {
        //使用临时离线账号启动游戏
        config.account.copy(
            accountType = AccountType.LOCAL.tag
        )
    } else {
        config.account
    }

    override fun exit() {
        offlineServer.stop()
    }

    override suspend fun launch(screenSize: IntSize): Int {
        //⚠️ 启动前必须先从磁盘重读实例配置：
        //用户可能刚在设置页改过渲染器 / 驱动 / Java 运行时，而这里拿到的 [Version]
        //是版本列表缓存（或导航传参）里的快照，保存后不会自动同步（议题 #104）。
        version.reloadVersionConfig()

        //重读后无条件重新解析一次渲染器：上面那份快照可能已经把旧渲染器设进了
        //[Renderers]，只判断 `isCurrentRendererValid()` 会直接沿用旧值。
        val currentRenderer = Renderers.setCurrentRenderer(version.getRenderer())
        version.setRendererInfo(currentRenderer.getRendererName(), currentRenderer is Plugin)

        val manifest = GSON.fromJson(File(version.getVersionPath(), "${version.getVersionName()}.json").readText(), GameManifest::class.java)
        val clientJar = manifest.inheritsFrom?.let { inheritsFrom ->
            //FIXME: 依赖的是一个原版ID的版本，但这个版本可能是用户自行安装的，只是版本名称与ID一致，不保证客户端真的是对应版本
            VersionsManager.getVersion(inheritsFrom)?.getClientJar()
        } ?: version.getClientJar()

        gameManifest = VersionInfoParser(version)
            .setManifest(manifest)
            .setInheriting()
            .build()

        // 探测版本 JSON 要求的 LWJGL 版本，决定组件与 natives
        lwjglVersion = detectLwjglVersion(gameManifest)
        Logger.info(TAG, "Detected LWJGL requirement version=$lwjglVersion, using component=${getLwjglVersionDir()}")

        //jna：多条声明时取最高版本（同步上游 #2354）；精确目录缺失时回退本地已有版本
        val jnaVersion = gameManifest.libraries
            ?.filter { it.name.startsWith("net.java.dev.jna:jna:") }
            ?.map { parseLibraryComponents(it.name).version }
            ?.maxWithOrNull { a, b -> a.compareVersion(b) }
        jnaDir = jnaVersion?.let { findJnaNativeDir(LibPath.JNA, it) }
            ?: findFallbackJnaNativeDir(LibPath.JNA)

        CallbackBridge.nativeSetUseInputStackQueue(gameManifest.arguments != null)

        val customArgs = version.getJvmArgs().takeIf { it.isNotBlank() } ?: AllSettings.jvmArgs.getValue()
        val javaRuntime = getRuntime()

        printLauncherInfo(
            javaArguments = customArgs.takeIf { it.isNotEmpty() } ?: "NONE",
            javaRuntime = javaRuntime,
        )

        return launchGame(
            screenSize = screenSize,
            clientJar = clientJar,
            javaRuntime = javaRuntime,
            customArgs = customArgs,
        )
    }

    override fun MutableMap<String, String>.putJavaArgs() {
        val versionInfo = version.getVersionInfo()
        //Fix Forge 1.7.2
        val is172 = (versionInfo?.minecraftVersion ?: "0.0").isEqualTo("1.7.2")
        if (is172 && (versionInfo?.loaderInfo?.loader == ModLoader.FORGE)) {
            Logger.debug(TAG, "Is Forge 1.7.2, use the patched sorting method.")
            put("sort.patch", "true")
        }

        //Jna
        jnaDir?.let { dir ->
            val dirPath = dir.absolutePath
            put("jna.boot.library.path", dirPath) //覆盖父类添加的jna路径
        }
    }

    override fun chdir(): String {
        return version.getGameDir().absolutePath
    }

    override fun getLogFile(): File = VersionsManager.getLatestLog(version)

    override fun initEnv(screenSize: IntSize): MutableMap<String, String> {
        val envMap = super.initEnv(screenSize)

        val driver = DriverPluginManager.getDriver(version.getDriver())
        envMap["DRIVER_PATH"] = driver.path
        // PanVK 等自定义驱动插件声明的驱动库与适配 GPU 家族，原生侧据此加载/门控
        // （同步上游 d15fbaaca；未声明时为 Turnip 库 + adreno，行为不变）
        envMap["DRIVER_LIB"] = driver.lib
        envMap["DRIVER_GPU"] = driver.gpu.id
        //版本独立的系统 Vulkan 驱动开关（同步上游 #2324，显式写 0/1 覆盖全局口径）
        envMap["POJAV_ZINK_PREFER_SYSTEM_DRIVER"] = if (version.isZinkPreferSystemDriverEnabled()) "1" else "0"

        checkAndUsedJSPH(envMap, runtime)
        version.getVersionInfo()?.loaderInfo?.getLoaderEnvKey()?.let { loaderKey ->
            envMap[loaderKey] = "1"
        }
        if (Renderers.isCurrentRendererValid()) {
            setRendererEnv(envMap)
        }
        envMap["ZALITH_VERSION_CODE"] = BuildConfig.VERSION_CODE.toString()
        return envMap
    }

    override fun dlopenEngine() {
        super.dlopenEngine()
        appendTitle("DLOPEN Renderer")

        //声音引擎加载后，dlopen渲染器的库
        RendererPluginManager.selectedRendererPlugin?.let { renderer ->
            val libs by renderer.getDlopenLibrary()
            libs.forEach { libPath ->
                ZLBridge.dlopen(libPath)
            }
        }

        val rendererLib = getRendererLibrary() ?: return
        if (!ZLBridge.dlopen(rendererLib) && !ZLBridge.dlopen(findInLdLibPath(rendererLib))) {
            Logger.error(TAG, "Failed to load renderer $rendererLib")
        }
    }

    override fun progressFinalUserArgs(args: MutableList<String>, ramAllocation: Int) {
        super.progressFinalUserArgs(args, version.getRamAllocation(activity))
        if (Renderers.isCurrentRendererValid()) {
            args.add("-Dorg.lwjgl.opengl.libname=${getRendererLibrary()}")
        }
    }

    private suspend fun launchGame(
        screenSize: IntSize,
        clientJar: File,
        javaRuntime: String,
        customArgs: String
    ): Int {
        //即使别的入口绕过 getRuntime() 传进来一个已删除 / 损坏的运行时名字，
        //也给出可读的业务错误，而不是让 native 层在启动时才炸
        if (!RuntimesManager.isRuntimeExists(javaRuntime)) {
            throw RuntimeException("Selected Java runtime is broken or missing: $javaRuntime")
        }
        val runtime = RuntimesManager.forceReload(javaRuntime)

        val gameDirPath = version.getGameDir()

        disableSplash(gameDirPath)

        //初始化运行环境
        this.runtime = runtime
        val launchArgs = LaunchArgs(
            runtimeLibraryPath = getRuntimeLibraryPath(),
            account = usingAccount,
            offlineServer = offlineServer,
            gameDirPath = gameDirPath,
            version = version,
            clientJar = clientJar,
            gameManifest = gameManifest,
            runtime = runtime,
            readAssetsFile = { path -> activity.readAssetFile(path) },
            getCacioJavaArgs = { isJava8 ->
                getCacioJavaArgs(screenSize, isJava8)
            }
        ).getAllArgs()

        tryStartTouchProxy()

        return launchJvm(
            context = activity,
            jvmArgs = launchArgs,
            userHome = GamePathManager.getCurrentPath(),
            userArgs = customArgs,
            screenSize = screenSize
        )
    }

    override fun getRuntimeLibraryPath(): String {
        val parent = super.getRuntimeLibraryPath()
        return jnaDir?.absolutePath?.let { dirPath ->
            "$parent:$dirPath"
        } ?: parent
    }

    private fun tryStartTouchProxy() {
        if (version.enableTouchProxy) {
            ControllerProxy.startProxy(
                context = activity,
                vibrateDuration = version.getTouchVibrateDuration(),
                vibrateKind = version.getTouchVibrateKind(),
            )
        }
    }

    private fun printLauncherInfo(
        javaArguments: String,
        javaRuntime: String,
    ) {
        var mcInfo = version.getVersionName()
        version.getVersionInfo()?.let { info -> mcInfo = info.getInfoString() }
        val renderer = Renderers.getCurrentRenderer()

        appendTitle("Launch Minecraft")
        append("▷ Launcher version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        append("▷ Architecture: ${Architecture.archAsString(ZLApplication.DEVICE_ARCHITECTURE)}")
        append("▷ Device model: ${Build.MANUFACTURER}, ${Build.MODEL}")
        append("▷ API version: ${Build.VERSION.SDK_INT}")
        append("▷ Renderer: ${renderer.getRendererName()}")
        renderer.getRendererSummary()?.let { summary ->
            append("▷ Renderer Summary: $summary")
        }
        append("▷ Selected Minecraft version: ${version.getVersionName()}")
        append("▷ Minecraft Info: $mcInfo")
        append("▷ Game Path: ${version.getGameDir().absolutePath} (Isolation: ${version.isIsolation()})")
        append("▷ Custom Java arguments: $javaArguments")
        append("▷ Java Runtime: $javaRuntime")
        append("▷ Account: ${usingAccount.username} (${usingAccount.accountType})")
    }

    /**
     * 获取Java运行环境名称，
     * 如果版本独立设置了**有效**的运行环境，则直接选定它；
     * 如果版本未设置、或设置的环境已被删除 / 已损坏，则回落到全局设置 → 内置 Internal-8 → 自动挑选。
     *
     * ⚠️ 必须校验目录是否存在：用户清理存储、迁移数据、手动删目录后，
     * 原来会直接把一个空的运行时名字交给 forceReload，启动以看不懂的异常失败，也不会回落到内置环境。
     */
    private fun getRuntime(): String {
        val versionRuntime = version.getJavaRuntime()
        var runtime = versionRuntime.ifEmpty { AllSettings.javaRuntime.getValue() }

        if (!RuntimesManager.isRuntimeExists(runtime)) {
            //全局或版本设置中的环境不存在、已损坏：回落到内置 Internal-8，并沿用下面的自动挑选逻辑
            Logger.warning(TAG, "Java runtime '$runtime' does not exist, falling back to ${Jre.JRE_8.jreName}")
            runtime = Jre.JRE_8.jreName
        } else if (versionRuntime.isNotEmpty()) {
            return runtime
        }

        val pickedRuntime = RuntimesManager.forceReload(runtime)

        if (AllSettings.autoPickJavaRuntime.getValue()) {
            val loaderInfo = version.getVersionInfo()?.loaderInfo
            //开启了自动选择，根据游戏需求的版本做选择
            val targetJavaVersion = when (loaderInfo?.loader) {
                ModLoader.BABRIC -> 17 //Babric 推荐使用 17
                ModLoader.CLEANROOM -> {
                    if (loaderInfo.version.isBiggerTo("0.4.4-alpha")) {
                        25 //0.5.0-alpha 及以上要求使用 25
                    } else {
                        21 //0.4.4-alpha 及以下要求使用 21
                    }
                }
                else -> gameManifest.javaVersion?.majorVersion ?: 8
            }
            if (pickedRuntime.javaVersion == 0 || pickedRuntime.javaVersion < targetJavaVersion) {
                val runtime0 = RuntimesManager.getNearestJreName(targetJavaVersion)
                if (runtime0 != null) {
                    return runtime0
                } else {
                    activity.runOnUiThread {
                        Toast.makeText(activity, activity.getString(R.string.game_auto_pick_runtime_failed), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        return runtime
    }

    /**
     * 禁用Forge的启动屏幕
     * [Modified from PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher/blob/a6f3fc0/app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/Tools.java#L372-L391)
     */
    private fun disableSplash(dir: File) {
        File(dir, "config").let { configDir ->
            if (configDir.ensureDirectorySilently()) {
                val forgeSplashFile = configDir.child("splash.properties")
                runCatching {
                    var forgeSplashContent = "enabled=true"
                    if (forgeSplashFile.exists()) {
                        forgeSplashContent = forgeSplashFile.readText()
                    }
                    if (forgeSplashContent.contains("enabled=true")) {
                        forgeSplashFile.writeText(
                            forgeSplashContent.replace("enabled=true", "enabled=false")
                        )
                    }
                }.onFailure {
                    Logger.warning(TAG, "Could not disable Forge 1.12.2 and below splash screen!", it)
                }
            } else {
                Logger.warning(TAG, "Failed to create the configuration directory")
            }
        }
    }
}

/**
 * 记录一次游戏启动结果，供「自动渲染器」下次选择时参考（见 [RendererLaunchHistory]）。
 *
 * 采集方式：`Launcher.onExit(code, isSignal)` 由 native 退出钩子
 * （`ZLNativeInvoker.jvmExit`）调用，`code == 0 && !isSignal` 才算正常退出（成功），
 * 其余情况（崩溃 / 非零退出码 / 信号终止）记为失败。
 *
 * 三条硬约束：
 * - **只记录，不写用户设置**：用户手动选的渲染器永远优先，历史只影响「自动」；
 * - **失败不弹窗、不打断退出流程**：整个过程没有任何 UI，异常只写日志；
 * - 用的是 `Renderers` 当前实际渲染器（[launch] 里已 `setCurrentRenderer`）；
 *   若当前没有有效渲染器（例如还没走到真正的启动）则跳过，
 *   避免把上一次 / 另一个渲染器的结果记到别人头上。
 */
private fun recordLaunchResult(config: LaunchConfig, exitCode: Int, isSignal: Boolean) {
    runCatching {
        if (!Renderers.isCurrentRendererValid()) return
        val renderer = Renderers.getCurrentRenderer()
        RendererLaunchHistory.record(
            rendererIdentifier = renderer.getUniqueIdentifier(),
            mcVersion = config.version.getVersionInfo()?.minecraftVersion,
            success = exitCode == 0 && !isSignal,
        )
    }.onFailure {
        Logger.warning(TAG, "Failed to record the renderer launch result", it)
    }
}

private fun checkAndUsedJSPH(envMap: MutableMap<String, String>, runtime: Runtime) {
    if (runtime.javaVersion < 11) return //onUseJSPH
    val dir = File(PathManager.DIR_NATIVE_LIB).takeIf { it.isDirectory } ?: return
    val jsphHome = if (runtime.javaVersion == 17) "libjsph17" else "libjsph21"
    dir.listFiles { _, name -> name.startsWith(jsphHome) }?.takeIf { it.isNotEmpty() }?.let {
        val libName = "${PathManager.DIR_NATIVE_LIB}/$jsphHome.so"
        envMap["JSP"] = libName
    }
}

private fun setRendererEnv(envMap: MutableMap<String, String>) {
    val renderer = Renderers.getCurrentRenderer()
    val rendererId = renderer.getRendererId()

    // SDL 环境变量
    //
    //⚠️ 这里要的是「渲染器对应的 GL 库文件名」（libgl4es_114.so / libmobileglues.so …），
    //不是渲染器 id（opengles2 / vulkan_zink）。传 id 会让 SDL 的 SDL_GL_LoadLibrary 加载失败，
    //然后静默回退到系统 GL 解析，SDL 路径下表现为和预期渲染器不一致。
    envMap["SDL_OPENGL_LIBRARY"] = renderer.getRendererLibrary()

    if (rendererId.startsWith("opengles2")) {
        //议题：GL4ES 的这些参数以前写死，现在可以在「设置 → 高级设置」里改。
        //默认值与以前的写死值一致，升级后行为不变。
        envMap["LIBGL_ES"] = "2"
        envMap["LIBGL_MIPMAP"] = AllSettings.gl4esMipmap.getValue().toString()
        if (AllSettings.gl4esNoError.getValue()) envMap["LIBGL_NOERROR"] = "1"
        if (AllSettings.gl4esNoIntOverflowHack.getValue()) envMap["LIBGL_NOINTOVLHACK"] = "1"
        if (AllSettings.gl4esNormalize.getValue()) envMap["LIBGL_NORMALIZE"] = "1"
    }

    envMap += renderer.getRendererEnv().value

    renderer.getRendererEGL()?.let { eglName ->
        envMap["POJAVEXEC_EGL"] = eglName

        //指定 SDL EGL。
        //
        //⚠️ eglName 可能已经是绝对路径：插件渲染器在
        //RendererPluginManager（`progressEglName`）与 RendererConfig（`**|` 前缀）
        //里都已经把库名解析成了完整路径。再拼一次库目录会得到
        //`…/lib/libEGL.so/libEGL.so` 这种根本不存在的路径，SDL 会加载失败。
        //因此：已是绝对路径就直接用，只有裸库名才拼接；并且**校验文件真实存在**，
        //不存在时干脆不设置这个变量，交给 SDL 按自身规则解析。
        val eglPath = if (eglName.startsWith("/")) {
            eglName
        } else {
            val nativeLibPath = if (renderer is Plugin) {
                renderer.getNativeLibPath()
            } else {
                PathManager.DIR_NATIVE_LIB
            }
            "$nativeLibPath/$eglName"
        }
        if (File(eglPath).isFile) {
            envMap["SDL_EGL_LIBRARY"] = eglPath
        } else {
            Logger.warning(TAG, "Renderer EGL library does not exist, leaving SDL_EGL_LIBRARY unset: $eglPath")
        }
    }

    envMap["POJAV_RENDERER"] = rendererId

    if (RendererPluginManager.selectedRendererPlugin != null) return

    // Mesa 系 / Zink 渲染器的环境变量（同步上游 7d92a1562 的拆分口径）：
    // - mesaBased：OSMesa 桥依据 LIB_MESA_NAME 定位 Mesa 库，并需要 GLSL 缓存目录；
    // - needsZinkDriverOverride：额外注入 zink 驱动选择与桌面 GL 版本覆盖。
    // Ironized Zink 自带完整的图形环境变量（含用户可调的 MESA_GL_VERSION_OVERRIDE），
    // 因此这里只补缺失项（putIfAbsent 语义），绝不覆盖渲染器自己的值；
    // 非 Mesa 渲染器（GL4ES / MobileGlues / LTW）不再被误注入 zink 变量。
    fun putEnvIfAbsent(key: String, value: String) {
        if (!envMap.containsKey(key)) envMap[key] = value
    }
    if (renderer.mesaBased) {
        putEnvIfAbsent("LIB_MESA_NAME", getRendererLibrary() ?: "null")
        putEnvIfAbsent("MESA_GLSL_CACHE_DIR", PathManager.DIR_CACHE.absolutePath)
    }
    if (renderer.needsZinkDriverOverride) {
        putEnvIfAbsent("MESA_LOADER_DRIVER_OVERRIDE", "zink")
        putEnvIfAbsent("MESA_GL_VERSION_OVERRIDE", "4.6")
        putEnvIfAbsent("MESA_GLSL_VERSION_OVERRIDE", "460")
        putEnvIfAbsent("force_glsl_extensions_warn", "true")
        putEnvIfAbsent("allow_higher_compat_version", "true")
        putEnvIfAbsent("allow_glsl_extension_directive_midshader", "true")
    }

    if (!envMap.containsKey("LIBGL_ES")) {
        val glesMajor = getDetectedVersion()
        Logger.info(TAG, "GLES version detected: $glesMajor")

        envMap["LIBGL_ES"] = if (glesMajor < 3) {
            //fallback to 2 since it's the minimum for the entire app
            "2"
        } else if (rendererId.startsWith("opengles")) {
            rendererId.replace("opengles", "").replace("_5", "")
        } else {
            // TODO if can: other backends such as Vulkan.
            // Sure, they should provide GLES 3 support.
            "3"
        }
    }
}

private fun getRendererLibrary(): String? {
    return if (!Renderers.isCurrentRendererValid()) null
    else Renderers.getCurrentRenderer().getRendererLibrary()
}

/**
 * [Modified from PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher/blob/98947f2/app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/utils/JREUtils.java#L505-L516)
 */
private fun hasExtension(extensions: String, name: String): Boolean {
    var start = extensions.indexOf(name)
    while (start >= 0) {
        // check that we didn't find a prefix of a longer extension name
        val end = start + name.length
        if (end == extensions.length || extensions[end] == ' ') {
            return true
        }
        start = extensions.indexOf(name, end)
    }
    return false
}

private const val EGL_OPENGL_ES_BIT: Int = 0x0001
private const val EGL_OPENGL_ES2_BIT: Int = 0x0004
private const val EGL_OPENGL_ES3_BIT_KHR: Int = 0x0040

private fun getDetectedVersion(): Int {
    val egl = EGLContext.getEGL() as EGL10
    val display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
    val numConfigs = IntArray(1)
    if (egl.eglInitialize(display, null)) {
        try {
            val checkES3: Boolean = hasExtension(egl.eglQueryString(display, EGL10.EGL_EXTENSIONS), "EGL_KHR_create_context")
            if (egl.eglGetConfigs(display, null, 0, numConfigs)) {
                val configs = arrayOfNulls<EGLConfig>(
                    numConfigs[0]
                )
                if (egl.eglGetConfigs(display, configs, numConfigs[0], numConfigs)) {
                    var highestEsVersion = 0
                    val value = IntArray(1)
                    for (i in 0..<numConfigs[0]) {
                        if (egl.eglGetConfigAttrib(
                                display, configs[i],
                                EGL10.EGL_RENDERABLE_TYPE, value
                            )
                        ) {
                            if (checkES3 && ((value[0] and EGL_OPENGL_ES3_BIT_KHR) == EGL_OPENGL_ES3_BIT_KHR)) {
                                if (highestEsVersion < 3) highestEsVersion = 3
                            } else if ((value[0] and EGL_OPENGL_ES2_BIT) == EGL_OPENGL_ES2_BIT) {
                                if (highestEsVersion < 2) highestEsVersion = 2
                            } else if ((value[0] and EGL_OPENGL_ES_BIT) == EGL_OPENGL_ES_BIT) {
                                if (highestEsVersion < 1) highestEsVersion = 1
                            }
                        } else {
                            Logger.warning(TAG,
                                ("Getting config attribute with "
                                        + "EGL10#eglGetConfigAttrib failed "
                                        + "(" + i + "/" + numConfigs[0] + "): "
                                        + egl.eglGetError())
                            )
                        }
                    }
                    return highestEsVersion
                } else {
                    Logger.error(TAG,
                        "Getting configs with EGL10#eglGetConfigs failed: "
                                + egl.eglGetError()
                    )
                    return -1
                }
            } else {
                Logger.error(TAG,
                    "Getting number of configs with EGL10#eglGetConfigs failed: "
                            + egl.eglGetError()
                )
                return -2
            }
        } finally {
            egl.eglTerminate(display)
        }
    } else {
        Logger.error(TAG, "Couldn't initialize EGL.")
        return -3
    }
}