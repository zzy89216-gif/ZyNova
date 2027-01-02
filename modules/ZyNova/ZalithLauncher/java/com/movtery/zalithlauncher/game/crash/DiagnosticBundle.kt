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
 * Section 7; trademark reserved, see TRADEMARK.md).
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

package com.movtery.zalithlauncher.game.crash

import java.io.File
import java.io.RandomAccessFile
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * 一键诊断包：把排查崩溃需要的材料打成一个 zip，走系统分享。
 *
 * 包内只有四类东西，全部在摘要里逐项列明，拿不到的明说：
 * 1. `summary.txt`：设备 / 安卓 / 启动器版本、实例配置摘要、崩溃分析结论、包内容清单；
 * 2. `game-log.txt`：本次游戏崩溃日志（脱敏后）；
 * 3. `launcher-logs/`：最近几份启动器日志（脱敏后）；
 * 4. `mods.txt`：实例 mods 文件夹清单（只有文件名与大小，不打包模组本体）。
 *
 * ⚠️ 绝不包含账号令牌、AI 密钥、签名文件与账号信息：
 * - 日志写入前统一过调用方传入的脱敏函数（复用 Logger 现有脱敏逻辑）；
 * - 游戏日志头里的账号名一行额外整行抹掉（脱敏规则只管密钥形态，不管用户名）；
 * - 摘要只写 [CrashLaunchContext] 的无敏感字段。
 *
 * 高级设置原有的「打包启动器日志」不动，本文件只服务崩溃页。
 */
object DiagnosticBundle {

    /** 单份日志进包上限：超过只取尾部（崩溃栈在末尾），并在摘要里注明截断。 */
    const val MAX_LOG_BYTES = 4 * 1024 * 1024

    /** 启动器日志最多带最近几份（主进程 + 游戏进程各一份为常态，多带一份容错）。 */
    const val MAX_LAUNCHER_LOGS = 3

    /** 模组清单上限，防超大整合包把摘要撑爆；超过注明只列前 N 个。 */
    const val MAX_MODS_LISTED = 500

    data class DeviceInfo(
        val device: String,
        val androidVersion: String,
        val launcherVersion: String,
    )

    data class Result(
        val zipFile: File,
        val includedEntries: List<String>,
        val missingNotes: List<String>,
    )

    private val accountLine = Regex("""(?im)^.*▷\s*Account:.*$""")

    /** 抹掉游戏日志头里的账号名整行；其余内容不动。 */
    fun stripAccountLines(text: String): String =
        accountLine.replace(text, "▷ Account: (removed from diagnostic bundle)")

    /**
     * 模组清单文本：文件名 + 大小，含 `.jar.disabled` 这类被禁用的；
     * 目录不存在 / 读不到时返回 null，由调用方在摘要里明说。
     */
    fun modsListing(modsDir: File?): String? {
        if (modsDir == null || !modsDir.isDirectory) return null
        val files = modsDir.listFiles()
            ?.filter { it.isFile }
            ?.sortedBy { it.name.lowercase() }
            ?: return null
        if (files.isEmpty()) return "(mods folder is empty)"
        val shown = files.take(MAX_MODS_LISTED)
        return buildString {
            appendLine("mods folder: ${modsDir.absolutePath}")
            appendLine("total files: ${files.size}")
            shown.forEach { appendLine("${it.name}\t${it.length()} bytes") }
            if (files.size > shown.size) {
                appendLine("... and ${files.size - shown.size} more (truncated)")
            }
        }.trimEnd()
    }

    /**
     * 摘要文本。字段拿不到写 `unknown (not captured)`，
     * 绝不拿猜测值填充——诊断包的价值就在于可信。
     */
    fun buildSummary(
        device: DeviceInfo,
        context: CrashLaunchContext?,
        exitDescription: String,
        analysisLines: List<String>,
        includedEntries: List<String>,
        missingNotes: List<String>,
        generatedAt: String,
    ): String {
        fun value(raw: String?): String =
            raw?.takeIf { it.isNotBlank() } ?: "unknown (not captured)"
        return buildString {
            appendLine("ZyNova diagnostic bundle")
            appendLine("generated: $generatedAt")
            appendLine()
            appendLine("== Device / launcher ==")
            appendLine("device: ${device.device}")
            appendLine("android: ${device.androidVersion}")
            appendLine("launcher: ${device.launcherVersion}")
            appendLine()
            appendLine("== Crash ==")
            appendLine("exit: $exitDescription")
            appendLine()
            appendLine("== Instance ==")
            appendLine("instance: ${value(context?.instanceName)}")
            appendLine("minecraft: ${value(context?.minecraftVersion)}")
            appendLine("loader: ${value(context?.loaderInfo)}")
            appendLine(
                "renderer: ${value(context?.rendererName)}" +
                    (context?.rendererId?.takeIf { it.isNotBlank() }
                        ?.let { " ($it)" } ?: "")
            )
            appendLine("java runtime: ${value(context?.javaRuntime)}")
            appendLine(
                "ram allocation: " +
                    (context?.ramAllocationMb?.takeIf { it > 0 }
                        ?.let { "$it MB" } ?: "unknown (not captured)")
            )
            appendLine("game dir: ${value(context?.gameDirPath)}")
            appendLine()
            appendLine("== Crash analysis (heuristic, log is authoritative) ==")
            if (analysisLines.isEmpty()) {
                appendLine("no obvious cause recognized")
            } else {
                analysisLines.forEach { appendLine("- $it") }
            }
            appendLine()
            appendLine("== Bundle contents ==")
            includedEntries.forEach { appendLine("- $it") }
            if (missingNotes.isNotEmpty()) {
                appendLine()
                appendLine("== Not included ==")
                missingNotes.forEach { appendLine("- $it") }
            }
            appendLine()
            appendLine(
                "note: account tokens, AI keys and signing material are never " +
                    "included; logs were redacted before packing."
            )
        }
    }

    /** 读日志尾部并脱敏；文件缺失返回 null。 */
    fun readLogRedacted(
        file: File?,
        redact: (String) -> String,
        stripAccount: Boolean = false,
    ): Pair<String, Boolean>? {
        if (file == null || !file.isFile) return null
        val length = file.length()
        val truncated = length > MAX_LOG_BYTES
        val text = if (!truncated) {
            file.readText()
        } else {
            RandomAccessFile(file, "r").use { raf ->
                raf.seek(length - MAX_LOG_BYTES)
                val bytes = ByteArray(MAX_LOG_BYTES)
                raf.readFully(bytes)
                String(bytes, Charsets.UTF_8)
            }
        }
        val cleaned = redact(text).let { if (stripAccount) stripAccountLines(it) else it }
        return cleaned to truncated
    }

    /**
     * 生成诊断包 zip。
     *
     * @param redact 脱敏函数，调用方传 Logger 现有脱敏逻辑；本文件不自带第二套规则
     * @param launcherLogDir 启动器日志目录，取最近 [MAX_LAUNCHER_LOGS] 份
     */
    fun create(
        targetZip: File,
        device: DeviceInfo,
        context: CrashLaunchContext?,
        exitDescription: String,
        analysisLines: List<String>,
        gameLogFile: File?,
        launcherLogDir: File?,
        modsDir: File?,
        generatedAt: String,
        redact: (String) -> String,
    ): Result {
        val entries = linkedMapOf<String, String>()
        val missing = mutableListOf<String>()

        val gameLog = runCatching {
            readLogRedacted(gameLogFile, redact, stripAccount = true)
        }.getOrNull()
        if (gameLog != null) {
            entries["game-log.txt"] = gameLog.first
            if (gameLog.second) {
                missing += "game log truncated to last ${MAX_LOG_BYTES / 1024 / 1024} MB"
            }
        } else {
            missing += "game log (file not found or unreadable)"
        }

        val launcherLogs = launcherLogDir
            ?.takeIf { it.isDirectory }
            ?.listFiles()
            ?.filter { it.isFile && it.extension.equals("log", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.take(MAX_LAUNCHER_LOGS)
            .orEmpty()
        if (launcherLogs.isEmpty()) {
            missing += "launcher logs (none found)"
        } else {
            launcherLogs.forEach { log ->
                val content = runCatching { readLogRedacted(log, redact) }.getOrNull()
                if (content != null) {
                    entries["launcher-logs/${log.name}"] = content.first
                    if (content.second) {
                        missing += "launcher log ${log.name} truncated to last " +
                            "${MAX_LOG_BYTES / 1024 / 1024} MB"
                    }
                }
            }
            if (entries.keys.none { it.startsWith("launcher-logs/") }) {
                missing += "launcher logs (unreadable)"
            }
        }

        val mods = runCatching { modsListing(modsDir) }.getOrNull()
        if (mods != null) {
            entries["mods.txt"] = mods
        } else {
            missing += "mods list (mods folder not found or unreadable)"
        }

        val included = listOf("summary.txt") + entries.keys.toList()
        val summary = buildSummary(
            device = device,
            context = context,
            exitDescription = exitDescription,
            analysisLines = analysisLines,
            includedEntries = included,
            missingNotes = missing,
            generatedAt = generatedAt,
        )

        targetZip.parentFile?.mkdirs()
        ZipOutputStream(targetZip.outputStream()).use { zip ->
            fun put(name: String, text: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            put("summary.txt", summary)
            entries.forEach { (name, text) -> put(name, text) }
        }
        return Result(
            zipFile = targetZip,
            includedEntries = included,
            missingNotes = missing,
        )
    }
}
