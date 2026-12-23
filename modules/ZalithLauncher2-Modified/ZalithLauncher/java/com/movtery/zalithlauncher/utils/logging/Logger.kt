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

package com.movtery.zalithlauncher.utils.logging

import android.content.Context
import android.util.Log
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.utils.file.childWithinOrNull
import com.movtery.zalithlauncher.utils.file.zipDirectory
import com.movtery.zalithlauncher.utils.printLauncherInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.commons.io.FileUtils
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.CoroutineContext

/**
 * [Modified from HMCL](https://github.com/HMCL-dev/HMCL/blob/57018bef47417108b75e2298ab61f89a7586b1b9/HMCLCore/src/main/java/org/jackhuang/hmcl/util/logging/Logger.java)
 */
object Logger : CoroutineScope {
    override val coroutineContext: CoroutineContext = Dispatchers.Default + Job()

    private lateinit var PACKAGE_PREFIX: String

    /**
     * 当前进程的标识
     */
    private lateinit var PROCESS_TAG: String
    private val isInitialized = AtomicBoolean(false)
    private val channel = Channel<LogMessage>(Channel.UNLIMITED)

    private val logRetentionDays: Int
        get() = AllSettings.launcherLogRetentionDays.getValue()

    private var currentLogFile: File? = null

    /** 当前这次启动写的日志文件（崩溃提示里「看日志」要用）*/
    fun getCurrentLogFile(): File? = currentLogFile
    private var logWriter: PrintWriter? = null
    private var inMemoryLogs: ByteArrayOutputStream? = null

    /**
     * 初始化日志
     */
    fun initialize(context: Context) {
        PACKAGE_PREFIX = "${context.packageName}."
        PROCESS_TAG = getProcessTag(context)

        if (!isInitialized.compareAndSet(false, true)) return

        launch(Dispatchers.IO) {
            setupLogWriter()

            //由于安卓不存在“退出”这种设置
            //所以清理旧的日志的工作需要放到初始化阶段
            deleteOldLogs()

            printLauncherInfo()

            processEvents()
        }
    }

    /**
     * 获取当前进程标识
     */
    private fun getProcessTag(context: Context): String {
        val processName = context.applicationInfo.processName
        val separatorIndex = processName.lastIndexOf(':')
        return if (separatorIndex < 0) "main" else processName.substring(separatorIndex + 1)
    }

    private suspend fun printLauncherInfo() {
        logWriter?.apply {
            withContext(Dispatchers.IO) {
                println("================ ${BuildKeys.LAUNCHER_IDENTIFIER} Log ================")
                printLauncherInfo { println(redactSecrets(it)) }
                println("====================================================")
                flush()
            }
        }
    }

    private suspend fun setupLogWriter() = withContext(Dispatchers.IO) {
        try {
            currentLogFile = createLogFile()
            logWriter = PrintWriter(currentLogFile!!.writer())
        } catch (e: IOException) {
            val logMessage = LogMessage(
                System.currentTimeMillis(),
                "Logger.setupLogWriter",
                Level.WARNING,
                "Failed to create log file", e
            )
            channel.send(logMessage)
            inMemoryLogs = ByteArrayOutputStream(1024 * 1024) // 1MB buffer
            logWriter = PrintWriter(inMemoryLogs!!)
        }
    }

    private fun createLogFile(): File {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH-mm-ss", Locale.US)
        var file: File
        var counter = 0

        //复用：同一秒内重复初始化时，如果上一个文件还是空的（只有文件头），直接用回它，
        //避免每次启动都多出一个 200 字节的空壳日志
        runCatching {
            val recent = File(PathManager.DIR_LAUNCHER_LOGS, "log_")
            val candidate = File(PathManager.DIR_LAUNCHER_LOGS, "log_${dateFormat.format(Date())}_$PROCESS_TAG.log")
            if (candidate.isFile && candidate.length() in 1..400 &&
                System.currentTimeMillis() - candidate.lastModified() < 5_000) {
                return candidate
            }
        }

        do {
            val suffix = if (counter == 0) "" else ".$counter"
            file = File(PathManager.DIR_LAUNCHER_LOGS, "log_${dateFormat.format(Date())}_$PROCESS_TAG$suffix.log")
            counter++
        } while (!file.createNewFile())

        return file
    }

    private suspend fun processEvents() = withContext(Dispatchers.IO) {
        for (message in channel) {
            handleLogMessage(message)
        }
    }

    private fun handleLogMessage(message: LogMessage) {
        val formatted = formatMessage(message)

        //输出到 Logcat
        printToLogcat(message.level, formatted)

        logWriter?.apply {
            println(formatted)
            message.throwable?.also { th ->
                //M-26：堆栈全文（含异常 message 里可能拼进去的 URL/令牌）同样脱敏，
                //不能只脱敏日志正文却把堆栈原样写进公共目录的日志文件
                val stackTrace = StringWriter().also { th.printStackTrace(PrintWriter(it)) }
                println(redactSecrets(stackTrace.toString()).trimEnd())
                printToLogcat(message.level, th)
            }
            flush()
        }
    }

    private fun printToLogcat(level: Level, message: String) {
        when (level) {
            Level.ERROR -> Log.e("AppLog", message)
            Level.WARNING -> Log.w("AppLog", message)
            Level.INFO -> Log.i("AppLog", message)
            Level.DEBUG -> Log.d("AppLog", message)
            Level.TRACE -> Log.v("AppLog", message)
        }
    }

    private fun printToLogcat(level: Level, throwable: Throwable) {
        val thMessage = redactSecrets(Log.getStackTraceString(throwable))

        when (level) {
            Level.ERROR -> Log.e("AppLog", thMessage)
            Level.WARNING -> Log.w("AppLog", thMessage)
            Level.INFO -> Log.i("AppLog", thMessage)
            Level.DEBUG -> Log.d("AppLog", thMessage)
            Level.TRACE -> Log.v("AppLog", thMessage)
        }
    }

    private fun formatMessage(message: LogMessage): String {
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(message.time)
        return buildString {
            append("[$time] [")
            append(message.tag)
            append("/")
            append(message.level.name)
            append("] ")
            append(message.message)
        }
    }

    private suspend fun deleteOldLogs() = withContext(Dispatchers.IO) {
        PathManager.DIR_LAUNCHER_LOGS.listFiles()?.let { files ->
            val cutoff = System.currentTimeMillis() - logRetentionDays * 86400000L
            //清理遗留的 0kb 空日志
            val emptyLogCutoff = System.currentTimeMillis() - 60 * 1000L
            files.filter {
                it.lastModified() < cutoff ||
                    (it != currentLogFile && it.length() == 0L && it.lastModified() < emptyLogCutoff)
            }.forEach {
                FileUtils.deleteQuietly(it)
            }
        }
    }

    fun error(tag: String, msg: String, t: Throwable? = null) =
        log(Level.ERROR, tag, msg, t)

    fun warning(tag: String, msg: String, t: Throwable? = null) =
        log(Level.WARNING, tag, msg, t)

    fun info(tag: String, msg: String, t: Throwable? = null) =
        log(Level.INFO, tag, msg, t)

    fun debug(tag: String, msg: String, t: Throwable? = null) =
        log(Level.DEBUG, tag, msg, t)

    /**
     * 日志脱敏（安全审计 M-26）。
     *
     * 日志默认写在公共目录 `/ZyNova/logs`（用户反馈问题时能直接找到并发出，
     * 这是刻意保留的习惯，不迁移目录），且有「一键分享/上传」入口，
     * 所以脱敏必须在**写入前**完成，并覆盖正文、异常堆栈、上传与打包分享三条出口。
     *
     * 覆盖形态：`key=value`、`key: value`、JSON `"key": "value"`、
     * `Authorization: Bearer/Basic …`、裸 `Bearer …`、命令行
     * `--accessToken=…` / `--accessToken …` / `--session …`、
     * URL 内嵌密码 `https://user:pass@host`，以及裸的 `sk-…` Key、
     * GitHub token 与 JWT（微软 accessToken 即 JWT 形态）。
     * 宁可多抹（`tokenCount=5` 这类不匹配、普通文本不受影响），不可漏抹。
     */
    private val SECRET_PATTERNS: List<Pair<Regex, (MatchResult) -> String>> = listOf(
        //命令行参数：--accessToken=值 / --accessToken 值 / --session 值
        Regex("(?i)(--(?:access[_-]?token|session|token|api[_-]?key|password|secret)(?:=|\\s+))(\\S+)")
            to { m -> m.groupValues[1] + "***" },
        //Authorization 头（Bearer/Basic/Token 三种写法）
        Regex("(?i)(authorization\\s*[:=]\\s*(?:bearer|basic|token)\\s+)(\\S+)")
            to { m -> m.groupValues[1] + "***" },
        Regex("(?i)(authorization\\s*[:=]\\s*)(\\S+)")
            to { m -> m.groupValues[1] + "***" },
        //裸 Bearer
        Regex("(?i)(bearer\\s+)([A-Za-z0-9._\\-+/=]{8,})")
            to { m -> m.groupValues[1] + "***" },
        //键值对：key=value / key: value / "key": "value"（JSON 形态含引号）
        Regex(
            "(?i)((?:api[_-]?key|apikey|access[_-]?token|refresh[_-]?token|client[_-]?token" +
                "|auth[_-]?token|id[_-]?token|token|secret|password|passwd|pwd)" +
                "[\"']?\\s*[:=]\\s*[\"']?)([^\\s\"',&}\\]\\]]+)"
        ) to { m -> m.groupValues[1] + "***" },
        //URL 内嵌密码 https://user:pass@host
        Regex("(?i)(https?://[^/\\s:@]+:)([^@\\s/]+)(@)")
            to { m -> m.groupValues[1] + "***" + m.groupValues[3] },
        //裸 AI Key（DeepSeek/OpenAI/Anthropic 形态）
        Regex("\\bsk-(?:ant-|proj-)?[A-Za-z0-9_\\-]{16,}\\b")
            to { "***" },
        //裸 GitHub token
        Regex("\\b(?:gh[pousr]_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,})\\b")
            to { "***" },
        //裸 JWT（微软/Minecraft accessToken 形态）
        Regex("\\beyJ[A-Za-z0-9_\\-]{10,}\\.[A-Za-z0-9_\\-]{10,}\\.[A-Za-z0-9_\\-]{5,}\\b")
            to { "***" },
    )

    /** 全文脱敏：日志写入、堆栈、上传、打包分享共用同一套规则 */
    fun redactSecrets(text: String): String {
        var result = text
        SECRET_PATTERNS.forEach { (regex, replacement) ->
            result = regex.replace(result, replacement)
        }
        return result
    }

    fun log(level: Level, tag: String, message: String, throwable: Throwable? = null) {
        if (!isInitialized.get()) return

        val logMessage = LogMessage(
            time = System.currentTimeMillis(),
            tag = tag,
            level = level,
            message = redactSecrets(message),
            throwable = throwable
        )

        launch {
            channel.send(logMessage)
        }
    }

    /**
     * 打包所有日志文件（分享用）。
     *
     * M-26：打包前先把文本日志逐份脱敏到临时目录再压缩——旧版本写下的
     * 历史日志可能含未脱敏内容，原样打包分享等于把它们发出去。
     * 非文本文件（压缩包等）原样复制；临时目录打包后即删。
     */
    suspend fun pack(target: File) {
        withContext(Dispatchers.IO) {
            val sourceDir = PathManager.DIR_LAUNCHER_LOGS
            val staging = File(
                target.parentFile ?: sourceDir,
                target.name + ".redacted.tmp"
            )
            try {
                FileUtils.deleteQuietly(staging)
                staging.mkdirs()
                sourceDir.walkTopDown().forEach { file ->
                    if (!file.isFile) return@forEach
                    val relative = file.relativeTo(sourceDir).path
                    val staged = staging.childWithinOrNull(relative) ?: return@forEach
                    staged.parentFile?.mkdirs()
                    val isTextLog = file.extension.lowercase() in setOf("log", "txt") ||
                        file.name.endsWith(".log", ignoreCase = true)
                    if (isTextLog && file.length() <= 16L * 1024 * 1024) {
                        staged.writeText(redactSecrets(file.readText()))
                    } else {
                        file.copyTo(staged, overwrite = true)
                    }
                }
                zipDirectory(
                    sourceDir = staging,
                    outputZipFile = target
                )
            } finally {
                FileUtils.deleteQuietly(staging)
            }
        }
    }
}