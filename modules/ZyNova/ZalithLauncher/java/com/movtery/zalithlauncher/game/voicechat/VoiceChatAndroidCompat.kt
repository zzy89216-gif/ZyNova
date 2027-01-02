/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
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
 */

package com.movtery.zalithlauncher.game.voicechat

import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/**
 * Simple Voice Chat 安卓适配（启动器侧，**实验性，未真机完整验证**）。
 *
 * 背景（已核实）：
 * - Simple Voice Chat 官方不支持安卓，它自带的桌面 Linux 原生库在安卓上
 *   加载会报 `libm.so.6` 之类的错误；其本体与 opus4j / rnnoise4j / speex4j
 *   没有许可证文件（保留所有权利），ZyNova **不能**分发或改编它的原生库。
 * - ZyNova 自编安卓版原生库（libopus / RNNoise / SpeexDSP 上游源码，
 *   BSD 许可证，JNI 桥为 ZyNova 原创，只对齐公开 native 方法签名）：
 *   启动前把 APK 里的 arm64 库换进模组 jar 的
 *   `natives/linux-aarch64/`（原 jar 备份为 `.zynova-original`），
 *   成功则 `use_natives=true`（降噪 / 自动增益 / MP3 录音，
 *   均未真机全面验证）。
 * - 换库失败或非 arm64 时回退 `use_natives=false` 纯 Java Opus，
 *   代价是降噪、自动增益和语音录音不可用，但不崩。
 * - 麦克风采集 / 扬声器播放靠第三方 Android Audio Shim（Modrinth，MIT，
 *   仅 arm64，AAudio 麦克风 + OpenSL ES 扬声器）：用户自己把它的 jar 放进
 *   实例 mods 文件夹，并在游戏内 Simple Voice Chat 设置里选新的麦克风源。
 *   ZyNova 不把第三方 jar 塞进仓库 / APK 分发，只给明确引导。
 * - 麦克风运行时权限（RECORD_AUDIO）已由 `VMActivity` 在进入游戏前申请，
 *   本文件不重复处理权限。
 *
 * 本文件是纯逻辑（只依赖 java.io），方便单测：
 * 1. [detect]：从 mods 列表判断有没有 Simple Voice Chat / Audio Shim；
 * 2. [installAndroidNatives]：把自编安卓库换进模组 jar；
 * 3. [prepareClientConfig]：按换库结果设置 `use_natives`
 *    （保留其它配置；文件不存在则创建最小配置）。
 */
object VoiceChatAndroidCompat {

    /** 第三方 Android Audio Shim 的 Modrinth 页面（MIT，仅 arm64）。 */
    const val AUDIO_SHIM_MODRINTH_URL = "https://modrinth.com/mod/android-audio-shim"

    /** Simple Voice Chat 的模组 ID（Fabric / Forge / NeoForge 一致）。 */
    const val VOICECHAT_MOD_ID = "voicechat"

    /**
     * 当前 Simple Voice Chat 客户端配置的 `config_version`（2.6.x 为 1）。
     * 创建最小配置时写入它，模组自己的迁移逻辑负责以后版本升级；
     * 其余选项不写，全部走模组默认值，由模组首次运行后自行补全。
     */
    const val CLIENT_CONFIG_VERSION = 1

    /** ZyNova 自编安卓原生库文件名（与模组 jar 内 linux-aarch64 条目同名）。 */
    val NATIVE_LIB_NAMES = listOf(
        "libopus4j.so", "librnnoise4j.so", "libspeex4j.so", "liblame4j.so"
    )

    /** 模组 jar 内原生库目录（安卓 os.name=Linux、os.arch=aarch64 落到这里）。 */
    const val JAR_NATIVES_DIR = "natives/linux-aarch64"

    enum class NativeInstallResult {
        /** 已换入安卓库（或本来就是安卓库）。 */
        INSTALLED,

        /** APK 里没有自编库（非 arm64 包），没动模组 jar。 */
        LIBS_MISSING,

        /** 模组 jar 里没有 linux-aarch64 原生库条目，没动它。 */
        JAR_ENTRIES_MISSING
    }

    /** mods 文件夹里的一个条目：文件名 + 已解析到的模组 ID（没解析到为 null）。 */
    data class ModEntry(
        val fileName: String,
        val modId: String? = null
    )

    data class Detection(
        val hasVoiceChat: Boolean,
        val hasAudioShim: Boolean
    ) {
        /** 有 Simple Voice Chat 但没有 Audio Shim：启动前需要给用户引导。 */
        val needsShimGuidance: Boolean
            get() = hasVoiceChat && !hasAudioShim
    }

    enum class PrepareResult {
        /** 实例里没有 Simple Voice Chat，什么都没做。 */
        NOT_PRESENT,

        /** 配置里 `use_natives` 已经是 false，没有改动文件。 */
        ALREADY_DISABLED,

        /** 已把现有配置的 `use_natives` 改成 false（其它配置保留）。 */
        UPDATED,

        /** 配置文件原本不存在，已创建最小配置。 */
        CREATED
    }

    data class RewriteResult(
        val content: String,
        val changed: Boolean
    )

    /** [prepareWithNativeInstall] 的结果：换库结果、最终开关与配置落盘结果。 */
    data class NativePrepareOutcome(
        val installResult: NativeInstallResult?,
        val useNatives: Boolean,
        val configResult: PrepareResult
    )

    // 官方文件名形如 voicechat-fabric-1.21.1-2.6.16.jar /
    // voicechat-forge-... / voicechat-neoforge-...，也有整合包改名的
    // simple-voice-chat-...。只认这些形态，避免把 voicechat-xxx 这类
    // 附属模组误判成本体；改名到认不出的 jar 靠模组 ID 兜底。
    private val voiceChatFileName = Regex(
        """^(voicechat-(fabric|forge|neoforge|quilt)([-_].*)?|voicechat-\d.*|voicechat|simple[-_]?voice[-_]?chat([-_].*)?)\.jar$"""
    )

    private val audioShimModIds = setOf(
        "audio_shim", "audioshim", "android_audio_shim", "android-audio-shim"
    )

    fun detect(entries: List<ModEntry>): Detection = Detection(
        hasVoiceChat = entries.any { isVoiceChatMod(it) },
        hasAudioShim = entries.any { isAudioShimMod(it) }
    )

    /** 只看文件名时的检测（启动前引导用，不解析每个 jar 的元数据）。 */
    fun detectFromFileNames(fileNames: List<String>): Detection =
        detect(fileNames.map { ModEntry(fileName = it) })

    fun isVoiceChatMod(entry: ModEntry): Boolean {
        if (entry.isDisabled()) return false
        if (entry.modId?.equals(VOICECHAT_MOD_ID, ignoreCase = true) == true) return true
        return voiceChatFileName.matches(entry.fileName.lowercase())
    }

    fun isAudioShimMod(entry: ModEntry): Boolean {
        if (entry.isDisabled()) return false
        if (entry.modId?.lowercase()?.let { it in audioShimModIds } == true) return true
        val name = entry.fileName.lowercase()
        // Shim 官方文件名为 audio-shim.jar，且不会出现在游戏内模组列表里，
        // 元数据解析大概率拿不到 ID，所以以文件名为准。
        return name.endsWith(".jar") && ("audio-shim" in name || "audio_shim" in name)
    }

    private fun ModEntry.isDisabled(): Boolean =
        fileName.endsWith(".disabled", ignoreCase = true)

    /**
     * 把客户端配置内容里的 `use_natives` 设为 `false`。
     *
     * - 已有该键（哪怕写了多遍、等号两边有空格）：逐行改值，
     *   注释和其它键原样保留；
     * - 只有被注释掉的 `#use_natives=...` 不算已有，照样补一行；
     * - 完全没有该键：在文件末尾补 `use_natives=false`；
     * - 已经是 `false`：返回原文且 [RewriteResult.changed] 为 false，
     *   调用方不要重写文件（避免无意义地动用户配置的时间戳）。
     */
    fun ensureUseNativesDisabled(content: String): RewriteResult = ensureUseNatives(content, enabled = false)

    fun ensureUseNatives(content: String, enabled: Boolean): RewriteResult {
        val value = if (enabled) "true" else "false"
        val keyLine = Regex("""^(\s*)use_natives(\s*[=:]\s*|\s+)(.*?)\s*$""")
        val bareKeyLine = Regex("""^(\s*)use_natives\s*$""")
        var found = false
        var changed = false
        val lines = content.split("\n").map { rawLine ->
            val line = rawLine.removeSuffix("\r")
            val match = keyLine.matchEntire(line)
            when {
                match != null -> {
                    found = true
                    if (match.groupValues[3].equals(value, ignoreCase = true)) {
                        rawLine
                    } else {
                        changed = true
                        "${match.groupValues[1]}use_natives=$value"
                    }
                }
                bareKeyLine.matches(line) -> {
                    found = true
                    changed = true
                    "${bareKeyLine.matchEntire(line)!!.groupValues[1]}use_natives=$value"
                }
                else -> rawLine
            }
        }
        if (found) {
            return if (changed) {
                RewriteResult(lines.joinToString("\n"), changed = true)
            } else {
                RewriteResult(content, changed = false)
            }
        }
        val separator = if (content.isEmpty() || content.endsWith("\n")) "" else "\n"
        return RewriteResult(content + separator + "use_natives=$value\n", changed = true)
    }

    /**
     * 配置文件不存在时创建的最小配置：只写 `config_version` 与
     * `use_natives=false`，其余选项走模组默认值、由模组自行补全。
     * 不预填其它键，避免和模组版本默认值漂移。
     */
    fun minimalClientProperties(useNatives: Boolean = false): String = buildString {
        appendLine("# Simple Voice Chat client config")
        appendLine("# Created by ZyNova before first launch so the mod does not try to load")
        appendLine("# desktop native libraries on Android. Other options keep their defaults")
        appendLine("# and are filled in by Simple Voice Chat itself.")
        appendLine("# The config version - Used for migration")
        appendLine("# WARNING: DO NOT CHANGE THIS VALUE")
        appendLine("config_version=$CLIENT_CONFIG_VERSION")
        appendLine("use_natives=$useNatives")
    }

    /**
     * 启动前准备：实例里有 Simple Voice Chat 时，确保
     * `<gameDir>/config/voicechat/voicechat-client.properties` 的
     * `use_natives=false`。没有该模组时不创建任何文件。
     *
     * 失败抛 [IOException]，调用方必须捕获并降级为「照常启动 + 记日志」，
     * 不能因为语音配置写不进去就拦住用户进游戏。
     */
    @Throws(IOException::class)
    fun prepareClientConfig(
        gameDir: File,
        detection: Detection,
        useNatives: Boolean = false
    ): PrepareResult {
        if (!detection.hasVoiceChat) return PrepareResult.NOT_PRESENT
        val configFile = File(gameDir, "config/voicechat/voicechat-client.properties")
        if (configFile.isFile) {
            val rewrite = ensureUseNatives(configFile.readText(Charsets.UTF_8), useNatives)
            if (!rewrite.changed) return PrepareResult.ALREADY_DISABLED
            writeAtomically(configFile, rewrite.content)
            return PrepareResult.UPDATED
        }
        if (configFile.exists()) {
            throw IOException("Voice chat client config path exists but is not a file: $configFile")
        }
        val parent = configFile.parentFile
            ?: throw IOException("Voice chat client config has no parent directory: $configFile")
        if (!parent.isDirectory && !parent.mkdirs() && !parent.isDirectory) {
            throw IOException("Failed to create voice chat config directory: $parent")
        }
        writeAtomically(configFile, minimalClientProperties(useNatives))
        return PrepareResult.CREATED
    }


    /**
     * 把 ZyNova 自编安卓原生库换进 Simple Voice Chat 模组 jar 的
     * `natives/linux-aarch64/`，模组自己的加载器解压后就能在安卓加载。
     *
     * - [nativeLibDir] 是 APK 的 nativeLibraryDir，里面须有 [NATIVE_LIB_NAMES]
     *   四个库（只有 arm64 包带），缺任何一个就不动模组 jar；
     * - jar 里没有对应条目（版本太旧 / 结构变了）也不动；
     * - 首次换库前把原 jar 备份为 `<jar名>.zynova-original`，不覆盖已有备份；
     * - 已经是安卓库时直接返回 INSTALLED，不重复改写；
     * - 失败抛 [IOException]，调用方回退 `use_natives=false` 照常启动。
     */
    @Throws(IOException::class)
    fun installAndroidNatives(modJar: File, nativeLibDir: File): NativeInstallResult {
        val libs = NATIVE_LIB_NAMES.map { File(nativeLibDir, it) }
        if (libs.any { !it.isFile || it.length() == 0L }) {
            return NativeInstallResult.LIBS_MISSING
        }
        val replacements = NATIVE_LIB_NAMES.associateWith { name ->
            File(nativeLibDir, name).readBytes()
        }
        ZipFile(modJar).use { zip ->
            val entries = zip.entries().toList()
            val nativeEntries = entries.filter {
                it.name.startsWith("$JAR_NATIVES_DIR/") &&
                    it.name.removePrefix("$JAR_NATIVES_DIR/") in NATIVE_LIB_NAMES
            }
            if (nativeEntries.size != NATIVE_LIB_NAMES.size) {
                return NativeInstallResult.JAR_ENTRIES_MISSING
            }
            val alreadyInstalled = nativeEntries.all { entry ->
                val name = entry.name.removePrefix("$JAR_NATIVES_DIR/")
                zip.getInputStream(entry).readBytes().contentEquals(replacements.getValue(name))
            }
            if (alreadyInstalled) return NativeInstallResult.INSTALLED
        }
        val backup = File(modJar.parentFile, modJar.name + ".zynova-original")
        if (!backup.exists()) {
            modJar.copyTo(backup)
        }
        val temp = File(modJar.parentFile, modJar.name + ".zynova-tmp")
        try {
            ZipFile(modJar).use { zip ->
                ZipOutputStream(temp.outputStream().buffered()).use { out ->
                    for (entry in zip.entries()) {
                        val name = entry.name.removePrefix("$JAR_NATIVES_DIR/")
                        val replacement = if (entry.name.startsWith("$JAR_NATIVES_DIR/")) {
                            replacements[name]
                        } else {
                            null
                        }
                        out.putNextEntry(ZipEntry(entry.name))
                        if (replacement != null) {
                            out.write(replacement)
                        } else if (!entry.isDirectory) {
                            zip.getInputStream(entry).copyTo(out)
                        }
                        out.closeEntry()
                    }
                }
            }
            if (!temp.renameTo(modJar)) {
                temp.copyTo(modJar, overwrite = true)
                temp.delete()
            }
        } catch (e: IOException) {
            temp.delete()
            throw e
        }
        return NativeInstallResult.INSTALLED
    }

    /**
     * 启动前准备的完整顺序（回退不卡 true）：
     *
     * 1. 先把 `use_natives` 落成 `false`——上次成功留下的 `true`
     *    不能在本次换库失败时残留，否则模组会去加载桌面库崩溃；
     * 2. 再换库（[install] 返回 null 表示没有可换的 jar）；
     * 3. 只有换库成功（[NativeInstallResult.INSTALLED]）才改回
     *    `true`；换库抛错、缺库、jar 无条目都保持 `false`，
     *    回退纯 Java Opus。改 `true` 时落盘失败也会先尽力
     *    落回 `false` 再抛错，调用方记日志照常启动。
     *
     * 降噪 / 自动增益 / 回退效果均未真机全面验证，属实验性。
     */
    @Throws(IOException::class)
    fun prepareWithNativeInstall(
        gameDir: File,
        detection: Detection,
        onInstallFailure: (Throwable) -> Unit = {},
        install: () -> NativeInstallResult?
    ): NativePrepareOutcome {
        if (!detection.hasVoiceChat) {
            return NativePrepareOutcome(null, false, PrepareResult.NOT_PRESENT)
        }
        var configResult = prepareClientConfig(gameDir, detection, useNatives = false)
        val installResult = try {
            install()
        } catch (th: Exception) {
            onInstallFailure(th)
            null
        }
        val useNatives = installResult == NativeInstallResult.INSTALLED
        if (useNatives) {
            try {
                configResult = prepareClientConfig(gameDir, detection, useNatives = true)
            } catch (e: IOException) {
                runCatching { prepareClientConfig(gameDir, detection, useNatives = false) }
                throw e
            }
        }
        return NativePrepareOutcome(installResult, useNatives, configResult)
    }

    /** 先写同目录临时文件再改名，避免写一半进程被杀留下残缺配置。 */
    @Throws(IOException::class)
    private fun writeAtomically(target: File, content: String) {
        val parent = target.parentFile
        if (parent == null) {
            target.writeText(content, Charsets.UTF_8)
            return
        }
        val temp = File(parent, target.name + ".zynova-tmp")
        try {
            temp.writeText(content, Charsets.UTF_8)
            if (!temp.renameTo(target)) {
                // 个别文件系统改名覆盖会失败，退回直写并清掉临时文件
                target.writeText(content, Charsets.UTF_8)
                temp.delete()
            }
        } catch (e: IOException) {
            temp.delete()
            throw e
        }
    }
}

