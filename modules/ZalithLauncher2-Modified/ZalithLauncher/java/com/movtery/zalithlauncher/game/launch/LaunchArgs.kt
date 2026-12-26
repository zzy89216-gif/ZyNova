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

import androidx.collection.ArrayMap
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.bridge.LoggerBridge
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.isAuthServerAccount
import com.movtery.zalithlauncher.game.account.isLocalAccount
import com.movtery.zalithlauncher.game.account.offline.OfflineYggdrasilServer
import com.movtery.zalithlauncher.game.multirt.Runtime
import com.movtery.zalithlauncher.game.path.getAssetsHome
import com.movtery.zalithlauncher.game.path.getLibrariesHome
import com.movtery.zalithlauncher.game.plugin.natives.NativePluginManager
import com.movtery.zalithlauncher.game.version.download.artifactToPath
import com.movtery.zalithlauncher.game.version.download.filterLibrary
import com.movtery.zalithlauncher.game.version.download.getLibraryReplacement
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionInfo
import com.movtery.zalithlauncher.game.version.installed.VersionInfoParser
import com.movtery.zalithlauncher.game.versioninfo.models.GameManifest
import com.movtery.zalithlauncher.path.LibPath
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.screens.content.elements.QuickPlay
import com.movtery.zalithlauncher.utils.file.child
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.ServerAddress
import com.movtery.zalithlauncher.utils.string.insertJSONValueList
import com.movtery.zalithlauncher.utils.string.isBiggerOrEqualTo
import com.movtery.zalithlauncher.utils.string.isEmptyOrBlank
import com.movtery.zalithlauncher.utils.string.isLowerTo
import com.movtery.zalithlauncher.utils.string.isNotEmptyOrBlank
import java.io.File
import java.nio.ByteBuffer
import java.util.jar.JarFile

private const val TAG = "LaunchArgs"

class LaunchArgs(
    private val runtimeLibraryPath: String,
    private val account: Account,
    private val offlineServer: OfflineYggdrasilServer,
    private val gameDirPath: File,
    private val version: Version,
    private val clientJar: File,
    private val gameManifest: GameManifest,
    private val runtime: Runtime,
    private val readAssetsFile: (path: String) -> String,
    /** 按运行时 JDK 主版本（[Runtime.javaVersion]）生成 caciocavallo 参数 */
    private val getCacioJavaArgs: (javaVersion: Int) -> List<String>
) {
    fun getAllArgs(): List<String> {
        val argsList: MutableList<String> = ArrayList()

        argsList.addAll(getJavaArgs())
        val minecraftJvmArgs = getMinecraftJVMArgs()
        argsList.addAll(minecraftJvmArgs)
        argsList.addAll(NativePluginManager.getJVMEnv())
        //插件启动钩子（API v2，已校验、密钥字样参数已被拒绝）
        argsList.addAll(
            com.movtery.zalithlauncher.plugin.PluginExtensions.launchJvmArgs()
        )

        // 只有主类确实由命名模块加载时才补 --add-exports，见 [getMainClassExportsArgs]
        argsList.addAll(getMainClassExportsArgs(minecraftJvmArgs.toList()))

        argsList.add(gameManifest.mainClass)
        argsList.addAll(getMinecraftClientArgs())

        version.getVersionInfo()?.let { info ->
            val quickPlay = version.quickPlaySingle
            if (quickPlay != null) {
                when (quickPlay) {
                    is QuickPlay.Save -> {
                        if (quickPlay.saveName.isEmptyOrBlank()) return@let

                        if (info.quickPlay.isQuickPlaySingleplayer) {
                            //⚠️ 必须原样传存档文件夹名，不要做任何转义：
                            //Minecraft 把 --quickPlaySingleplayer 的值直接当作 saves/ 下的**文件夹名**拼路径，
                            //没有反解 \uXXXX 的步骤；参数也是经 JNI 传给 JVM 的 argv（不经过 shell）。
                            //以前这里的 toUnicodeEscaped 会把「新的世界」变成字面量
                            //"\u65b0\u7684\u4e16\u754c"，MC 按这个字面量找不到存档文件夹，
                            //quick play 失败，表现就是没能快捷进入对应存档。
                            //中文等 BMP 字符经 JNI 的 modified UTF-8 与标准 UTF-8 编码一致，
                            //而实例目录 / 离线用户名等中文参数本来就是这样原样传的，可以直接使用。
                            argsList.apply {
                                add("--quickPlaySingleplayer")
                                add(quickPlay.saveName)
                            }
                        } else {
                            val msg = "Quick Play for singleplayer is not supported and has been skipped."
                            LoggerBridge.append(msg)
                            Logger.warning(TAG, msg)
                        }
                    }
                    is QuickPlay.Server -> {
                        argsList.addQuickPlayServer(
                            address = quickPlay.serverAddress,
                            quickPlay = info.quickPlay
                        )
                    }
                }
            } else {
                version.getServerIp()?.let { address ->
                    argsList.addQuickPlayServer(
                        address = address,
                        quickPlay = info.quickPlay
                    )
                }
            }
        }

        return argsList
    }

    private fun MutableList<String>.addQuickPlayServer(
        address: String,
        quickPlay: VersionInfo.QuickPlay
    ) {
        runCatching {
            ServerAddress.parse(address)
        }.onFailure {
            val msg = "Unable to resolve the server address: $address. The automatic server join feature is unavailable."
            LoggerBridge.append(msg)
            Logger.warning(TAG, msg, it)
        }.getOrNull()?.let { parsed ->
            val args = if (quickPlay.isQuickPlayMultiplayer) {
                val port = if (parsed.port < 0) {
                    ServerAddress.DEFAULT_PORT
                } else {
                    parsed.port
                }

                listOf(
                    "--quickPlayMultiplayer",
                    "${parsed.getASCIIHost()}:$port"
                )
            } else {
                val port = parsed.port.takeIf { it >= 0 } ?: ServerAddress.DEFAULT_PORT
                listOf("--server", parsed.getASCIIHost(), "--port", port.toString())
            }

            addAll(args)
        }
    }

    /**
     * 组装 LWJGL 组件 classpath
     * 版本 >= 3.4.1 -> 使用 3.4.1 组件；否则使用 3.3.3 组件。
     * LWJGL2 时代（版本 <= 299）额外加入 lwjgl-lwjglx.jar 桥接层。
     * lwjgl.jar 核心优先 -> merged-modules -> 其余模块。
     */
    private fun getLWJGL3ClassPath(lwjglVersion: Int): String {
        val versionDir = lwjglVersionDir(lwjglVersion)
        val dir = File(PathManager.DIR_COMPONENTS, "lwjgl/$versionDir")
        val isLwjgl2 = lwjglVersion in 1..299
        return dir.listFiles { file -> file.name.endsWith(".jar") }
            ?.sortedBy { file -> lwjglJarOrder(file.name, versionDir, isLwjgl2) }
            ?.filter { file -> isLwjgl2 || file.name != "lwjgl-lwjglx.jar" }
            ?.joinToString(":") { it.absolutePath }
            ?: ""
    }

    private fun lwjglJarOrder(name: String, versionDir: String, isLwjgl2: Boolean): Int = when (name) {
        "lwjgl.jar" -> 0
        "lwjgl-$versionDir-merged-modules.jar" -> 1
        "lwjgl-lwjglx.jar" -> 3 // 桥接层放最后，仅 LWJGL2 使用
        else -> 2
    }

    private fun getJavaArgs(): List<String> {
        val argsList: MutableList<String> = ArrayList()

        if (account.isLocalAccount()) {
            if (account.hasSkinFile) {
                //该离线账号拥有本地皮肤，启用离线yggdrasil服务器
                offlineServer.start()
                offlineServer.addCharacter(account)
                offlineServer.getPort()?.let { port ->
                    val msg = "Using offline Yggdrasil server on port $port"
                    LoggerBridge.append(msg)
                    Logger.info(TAG, msg)
                    argsList.add("-javaagent:${LibPath.AUTHLIB_INJECTOR.absolutePath}=http://localhost:$port")
                    argsList.add("-Dauthlibinjector.side=client")
                } ?: run {
                    //无法获取端口号，说明服务器未成功启动
                    val msg = "Failed to start offline Yggdrasil server!"
                    LoggerBridge.append(msg)
                    Logger.warning(TAG, msg)
                    //本次启动将被忽略，为避免浪费性能，关停服务器
                    offlineServer.stop()
                }
            }
        } else if (account.isAuthServerAccount()) {
            if (account.otherBaseUrl!!.contains("auth.mc-user.com")) {
                argsList.add("-javaagent:${LibPath.NIDE_8_AUTH.absolutePath}=${account.otherBaseUrl!!.replace("https://auth.mc-user.com:233/", "")}")
                argsList.add("-Dnide8auth.client=true")
            } else {
                argsList.add("-javaagent:${LibPath.AUTHLIB_INJECTOR.absolutePath}=${account.otherBaseUrl}")
                argsList.add("-Dauthlibinjector.side=client")
            }
        }

        argsList.addAll(getCacioJavaArgs(runtime.javaVersion))

        val configFilePath = version.getVersionPath().child("log4j2.xml")
        if (!configFilePath.exists()) {
            val is7 = (version.getVersionInfo()?.minecraftVersion ?: "0.0").isLowerTo("1.12")
            runCatching {
                val content = if (is7) {
                    readAssetsFile("components/log4j-1.7.xml")
                } else {
                    readAssetsFile("components/log4j-1.12.xml")
                }
                configFilePath.writeText(content)
            }.onFailure {
                Logger.warning(TAG, "Failed to write fallback Log4j configuration autonomously!", it)
            }
        }
        argsList.add("-Dlog4j.configurationFile=${configFilePath.absolutePath}")
        argsList.add("-Dminecraft.client.jar=${clientJar.absolutePath}")
        argsList.add("-Dminecraft.launcher.brand=${BuildKeys.LAUNCHER_NAME}")
        argsList.add("-Dminecraft.launcher.version=${BuildConfig.VERSION_NAME}")

        // CVE-2026-114938：受影响的游戏运行时（x86_64 上的部分 JDK 版本）须关闭 Base64 intrinsic，
        // 否则运行时可能因 intrinsics 缺陷而崩溃。判定逻辑见文件末尾的 shouldDisableBase64Intrinsics()，
        // 与上游 ZalithLauncher2 提交 f57fb243 保持一致（判定依据引自 HMCL 的 Base64Utils）。
        if (runtime.shouldDisableBase64Intrinsics()) {
            argsList.add("-XX:-UseBASE64Intrinsics")
        }

        return argsList
    }

    private fun getMinecraftJVMArgs(): Array<String> {
        val gameManifest1 = VersionInfoParser(version).build()

//        // Parse Forge 1.17+ additional JVM Arguments
//        if (versionInfo.inheritsFrom == null || versionInfo.arguments == null || versionInfo.arguments.jvm == null) {
//            return emptyArray()
//        }

        val varArgMap: MutableMap<String, String> = android.util.ArrayMap()
        val lwjglVersion = detectLwjglVersion(gameManifest)
        Logger.info(TAG, "Detected LWJGL requirement version=$lwjglVersion")
        val launchClassPath = "${getLWJGL3ClassPath(lwjglVersion)}:${generateLaunchClassPath(gameManifest)}"
        var hasClasspath = false //是否已经在jvm参数中包含 ${classpath} 配置

        varArgMap["classpath_separator"] = ":"
        varArgMap["library_directory"] = getLibrariesHome()
        varArgMap["version_name"] = gameManifest1.id
        varArgMap["natives_directory"] = runtimeLibraryPath
        setLauncherInfo(varArgMap)

        fun Any.processJvmArg(): String? = (this as? String)?.let { argument ->
            if (argument.startsWith("-Djava.library.path=")) {
                //26.2+ Mojang 更改到了具体的路径，需要手动重定向
                return@let $$"-Djava.library.path=${natives_directory}"
            }
            when {
                argument.startsWith("-DignoreList=") -> {
                    "$argument,${version.getVersionName()}.jar"
                }
                argument.contains("-Dio.netty.native.workdir") ||
                argument.contains("-Djna.tmpdir") ||
                argument.contains("-Dorg.lwjgl.system.SharedLibraryExtractPath") -> {
                    //使用一个可读的目录
                    argument.replace($$"${natives_directory}", PathManager.DIR_CACHE.absolutePath)
                }
                argument == $$"${classpath}" -> {
                    hasClasspath = true
                    launchClassPath
                }
                else -> argument
            }
        }

        val jvmArgs = gameManifest1.arguments?.jvm
            ?.mapNotNull { it.processJvmArg() }
            ?.toTypedArray()
            ?: emptyArray()

        val replacedArgs = insertJSONValueList(jvmArgs, varArgMap)
        return if (hasClasspath) {
            replacedArgs
        } else {
            //不包含 ${classpath} 配置，则需要手动添加
            replacedArgs + arrayOf("-cp", launchClassPath)
        }
    }

    /**
     * [Modified from PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher/blob/a6f3fc0/app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/Tools.java#L572-L592)
     */
    private fun generateLaunchClassPath(gameManifest: GameManifest): String {
        val classpathList = mutableListOf<String>()
        val classpath: Array<String> = generateLibClasspath(gameManifest)

        for (jarFile in classpath) {
            val jarFileObj = File(jarFile)
            if (!jarFileObj.exists()) {
                Logger.debug(TAG, "Ignored non-exists file: $jarFile")
                continue
            }
            classpathList.add(jarFile)
        }
        if (clientJar.exists()) {
            classpathList.add(clientJar.absolutePath)
        }

        return classpathList.joinToString(":")
    }

    /**
     * [Modified from PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher/blob/a6f3fc0/app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/Tools.java#L871-L882)
     */
    private fun generateLibClasspath(gameManifest: GameManifest): Array<String> {
        val libSortFix = LibSortFix(version.getVersionInfo())
        val libs = LinkedHashMap<GameManifest.Library, String>()

        for (libItem in gameManifest.libraries) {
            if (!(GameManifest.Rule.checkRules(libItem.rules) && !libItem.isNative)) continue
            val path = libItem.progressLibrary() ?: continue
            with(libSortFix) {
                libs.insertLib(libItem, getLibrariesHome() + "/" + path)
            }
        }

        return libs.values.toTypedArray<String>()
    }


    /**
     * @return 库相对路径
     */
    private fun GameManifest.Library.progressLibrary(): String? {
        if (filterLibrary()) return null

        var path = artifactToPath(this)

        val versionSegment = name.split(":").getOrNull(2) ?: return path
        val versionParts = versionSegment.split(".")

        getLibraryReplacement(name, versionParts)?.let { replacement ->
            Logger.debug(TAG, "Library ${this.name} has been changed to version ${replacement.newName.split(":").last()}")
            path = replacement.newPath
        }

        return path
    }

    private fun getMinecraftClientArgs(): Array<String> {
        val varArgMap: MutableMap<String, String> = ArrayMap()
        varArgMap["auth_session"] = account.accessToken
        varArgMap["auth_access_token"] = account.accessToken
        varArgMap["auth_player_name"] = account.username
        varArgMap["auth_uuid"] = account.profileId.replace("-", "")
        varArgMap["auth_xuid"] = account.xUid ?: ""
        varArgMap["assets_root"] = getAssetsHome()
        varArgMap["assets_index_name"] = gameManifest.assetIndex.id
        varArgMap["game_assets"] = getAssetsHome()
        varArgMap["game_directory"] = gameDirPath.absolutePath
        varArgMap["user_properties"] = "{}"
        varArgMap["user_type"] = "msa"
        varArgMap["version_name"] = gameManifest.id

        setLauncherInfo(varArgMap)

        val minecraftArgs: MutableList<String> = ArrayList()
        gameManifest.arguments?.apply {
            // Support Minecraft 1.13+
            game.forEach { if (it is String) minecraftArgs.add(it) }
        }

        return insertJSONValueList(
            splitAndFilterEmpty(
                gameManifest.minecraftArguments ?:
                minecraftArgs.toTypedArray().joinToString(" ")
            ), varArgMap
        )
    }

    private fun setLauncherInfo(verArgMap: MutableMap<String, String>) {
        verArgMap["launcher_name"] = BuildKeys.LAUNCHER_NAME
        verArgMap["launcher_version"] = BuildConfig.VERSION_NAME
        verArgMap["version_type"] = version.getCustomInfo()
            .takeIf { it.isNotEmptyOrBlank() }
            ?: gameManifest.type
    }

    private fun splitAndFilterEmpty(arg: String): Array<String> {
        val list: MutableList<String> = ArrayList()
        arg.split(" ").forEach {
            if (it.isNotEmpty()) list.add(it)
        }
        return list.toTypedArray()
    }

    /**
     * 组装主类的 `--add-exports` 参数，只在主类确实由命名模块加载时才添加。
     *
     * Forge / NeoForge 1.17+ 的主类 `cpw.mods.bootstraplauncher.BootstrapLauncher` 由 module path 加载，
     * 其 jar 的 module-info.class 里模块名与主类包名一致，这时补 `--add-exports 包/包=ALL-UNNAMED`
     * 是有效参数；而 Fabric / Quilt / 原版的主类在 classpath 上，不存在同名模块，
     * 硬加只会让 JVM 打印
     * `WARNING: Unknown module: net.fabricmc.loader.impl.launch.knot specified to --add-exports`。
     *
     * @param jvmArgs 已替换过占位符的 JVM 参数，用其中的 module path 校验模块是否存在
     */
    private fun getMainClassExportsArgs(jvmArgs: List<String>): List<String> {
        // JDK 8 及以下没有模块系统，保持原有行为（不加）
        if (runtime.javaVersion <= 8) return emptyList()

        val packageName = gameManifest.mainClass.substringBeforeLast('.', "")
        if (packageName.isEmpty()) return emptyList()

        val modulePath = findModulePath(jvmArgs)
        if (modulePath.none { readModuleName(it) == packageName }) {
            Logger.debug(TAG, "主类包 $packageName 不是模块路径上的命名模块，跳过 --add-exports")
            return emptyList()
        }
        return listOf("--add-exports", "$packageName/$packageName=ALL-UNNAMED")
    }

    /**
     * 从 JVM 参数中取出 module path 条目。
     * 兼容 `-p <path>` / `--module-path <path>` / `--module-path=<path>` 三种写法，
     * 条目之间按当前平台的 path 分隔符拆分（游戏运行在 Android 上，即 `:`）。
     */
    private fun findModulePath(jvmArgs: List<String>): List<File> {
        val values = mutableListOf<String>()
        var index = 0
        while (index < jvmArgs.size) {
            val arg = jvmArgs[index]
            when {
                arg == "-p" || arg == "--module-path" -> {
                    jvmArgs.getOrNull(index + 1)?.let { values += it }
                    index += 2
                    continue
                }
                arg.startsWith("--module-path=") -> values += arg.substringAfter('=')
            }
            index++
        }
        return values.flatMap { value -> value.split(File.pathSeparatorChar) }
            .filter { it.isNotEmpty() }
            .map(::File)
    }

    /**
     * 读取 module path 条目的模块名，无法判定时返回 null。
     * 支持 jar（module-info.class，退而读 MANIFEST 的 Automatic-Module-Name）与解包形式的模块目录。
     */
    private fun readModuleName(entry: File): String? {
        if (entry.isDirectory) {
            // 解包形式：目录本身或其一级子目录下直接放 module-info.class
            return listOf(entry).plus(entry.listFiles()?.toList().orEmpty())
                .firstNotNullOfOrNull { dir ->
                    File(dir, "module-info.class").takeIf { it.isFile }?.let { info ->
                        runCatching { readModuleName(info.readBytes()) }.getOrNull()
                    }
                }
        }
        if (!entry.isFile) return null
        return runCatching {
            JarFile(entry).use { jar ->
                val moduleInfo = jar.getJarEntry("module-info.class")
                if (moduleInfo != null) {
                    jar.getInputStream(moduleInfo).use { stream -> readModuleName(stream.readBytes()) }
                } else {
                    // 没有 module-info 的 jar 在 module path 上是自动模块，模块名写在 MANIFEST 里
                    jar.manifest?.mainAttributes?.getValue("Automatic-Module-Name")
                }
            }
        }.getOrNull()
    }

    /**
     * 解析 module-info.class 的模块名。
     * 只读类文件的常量池与顶层 Module 属性，不依赖 java.lang.module（Android 运行时没有该模块 API）。
     */
    private fun readModuleName(bytes: ByteArray): String? = runCatching {
        val buffer = ByteBuffer.wrap(bytes)
        // 类文件头：magic、minor_version、major_version
        if (buffer.int != 0xCAFEBABE.toInt()) return@runCatching null
        buffer.short
        buffer.short

        val constantPoolCount = buffer.short.toInt() and 0xFFFF
        val utf8Pool = HashMap<Int, String>()
        val modulePool = HashMap<Int, Int>()
        var index = 1
        while (index < constantPoolCount) {
            when (buffer.get().toInt() and 0xFF) {
                1 -> { // CONSTANT_Utf8
                    val length = buffer.short.toInt() and 0xFFFF
                    val data = ByteArray(length)
                    buffer.get(data)
                    utf8Pool[index] = String(data, Charsets.UTF_8)
                }
                19 -> modulePool[index] = buffer.short.toInt() and 0xFFFF // CONSTANT_Module
                7, 8, 16, 20 -> buffer.short
                15 -> { // CONSTANT_MethodHandle
                    buffer.get()
                    buffer.short
                }
                9, 10, 11, 12, 17, 18 -> {
                    buffer.short
                    buffer.short
                }
                3, 4 -> buffer.int
                5, 6 -> { // Long / Double 各占两个常量池槽位
                    buffer.long
                    index++
                }
                else -> return@runCatching null
            }
            index++
        }

        // 跳过类文件头的 access_flags、this_class、super_class 与 interfaces 表
        buffer.short
        buffer.short
        buffer.short
        repeat(buffer.short.toInt() and 0xFFFF) { buffer.short }
        // 跳过字段表与方法表
        repeat(buffer.short.toInt() and 0xFFFF) { skipMember(buffer) }
        repeat(buffer.short.toInt() and 0xFFFF) { skipMember(buffer) }

        // 在类级属性里找 Module 属性：module_name_index 紧跟 attribute_length
        repeat(buffer.short.toInt() and 0xFFFF) {
            val nameIndex = buffer.short.toInt() and 0xFFFF
            val length = buffer.int
            if (utf8Pool[nameIndex] == "Module" && length >= 6) {
                val moduleNameIndex = buffer.short.toInt() and 0xFFFF
                return@runCatching modulePool[moduleNameIndex]?.let(utf8Pool::get)
            }
            buffer.position(buffer.position() + length)
        }
        null
    }.getOrNull()

    /**
     * 跳过字段或方法结构：access_flags、name_index、descriptor_index 与属性表
     */
    private fun skipMember(buffer: ByteBuffer) {
        buffer.short
        buffer.short
        buffer.short
        repeat(buffer.short.toInt() and 0xFFFF) {
            buffer.short
            val attributeLength = buffer.int
            buffer.position(buffer.position() + attributeLength)
        }
    }
}

/**
 * 从版本清单中探测要求的 LWJGL 主版本
 * 解析 `org.lwjgl:lwjgl:X.Y.Z` / `org.lwjgl.lwjgl:lwjgl:X.Y.Z` 坐标，
 * 返回去掉句点后的整数（如 3.3.3→333、3.4.1→341、2.9.9→299）
 * @return 无法确定时返回 0（默认按 LWJGL3 处理）
 */
fun detectLwjglVersion(manifest: GameManifest): Int {
    for (lib in manifest.libraries) {
        val name = lib.name ?: continue
        val versionPrefix = when {
            name.startsWith("org.lwjgl.lwjgl:lwjgl:") -> "org.lwjgl.lwjgl:lwjgl:"
            name.startsWith("org.lwjgl:lwjgl:") -> "org.lwjgl:lwjgl:"
            else -> continue
        }
        val intVersion = name.substring(versionPrefix.length)
            .takeWhile { it.isDigit() || it == '.' }
            .filter { it != '.' }
            .toIntOrNull()
        if (intVersion != null && intVersion in 200..999) return intVersion
    }
    return 0
}

/**
 * LWJGL 版本整数 -> 组件目录名。
 * 版本 >= 3.4.1 -> 3.4.1 组件；否则（含 LWJGL2 桥接场景）-> 3.3.3 组件
 */
fun lwjglVersionDir(lwjglVersion: Int): String = if (lwjglVersion >= 341) "3.4.1" else "3.3.3"

/**
 * 判断该运行时是否需要禁用 JVM 的 Base64 intrinsic（CVE-2026-114938）。
 *
 * 移植自上游 ZalithLauncher2 提交 f57fb243（fix: 为受 CVE-2026-114938 影响的游戏运行时禁用
 * Base64 intrinsics），版本区间判定依据与其注释的 HMCL Base64Utils 一致：
 * https://github.com/HMCL-dev/HMCL/blob/ade3d687bf435f593c05a0f8ac364b147c7827dc/HMCLCore/src/main/java/org/jackhuang/hmcl/util/Base64Utils.java
 *
 * - 仅有 x86_64 / amd64 受该 intrinsic 影响，arm / aarch64 / x86 不加参数；
 * - JDK 8 没有该 intrinsic 也没有此开关，不加参数；
 * - 无修复版本的受影响版本线（18 / 19 / 20 / 22 / 23 / 24 / 26）整条线受影响；
 * - 其余版本线以修复版本为界，取到运行时的 java.version 判断。
 */
fun Runtime.shouldDisableBase64Intrinsics(): Boolean {
    val arch = arch ?: return false
    // JDK 8 无该 intrinsic 也无此 flag，arm/aarch64 不受影响，均不添加
    return !(arch != "x86_64" && arch != "amd64") && when (javaVersion) {
        // 无修复版本的受影响版本线，全部受影响
        18, 19, 20, 22, 23, 24, 26 -> true
        // 17.0.6 才引入该 intrinsic，17.0.21.1 起修复
        17 -> versionString != null &&
                versionString.isBiggerOrEqualTo("17.0.6") &&
                versionString.isLowerTo("17.0.21.1")
        // 21.0.13.1 起修复
        21 -> versionString != null && versionString.isLowerTo("21.0.13.1")
        // 25.0.5.1 起修复
        25 -> versionString != null && versionString.isLowerTo("25.0.5.1")
        // 27.0.1.1 起修复
        27 -> versionString != null && versionString.isLowerTo("27.0.1.1")
        else -> false
    }
}