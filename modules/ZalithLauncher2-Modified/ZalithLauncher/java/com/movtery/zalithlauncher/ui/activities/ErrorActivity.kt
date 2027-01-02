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

package com.movtery.zalithlauncher.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.jakewharton.processphoenix.ProcessPhoenix
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.COPY_LABEL_LINK
import com.movtery.zalithlauncher.game.crash.CrashAnalyzer
import com.movtery.zalithlauncher.game.crash.CrashFinding
import com.movtery.zalithlauncher.game.crash.CrashLaunchContext
import com.movtery.zalithlauncher.game.crash.CrashRendererFallback
import com.movtery.zalithlauncher.game.crash.DiagnosticBundle
import com.movtery.zalithlauncher.game.crash.RendererRetryState
import com.movtery.zalithlauncher.game.crash.RendererRetryStore
import com.movtery.zalithlauncher.game.renderer.DeviceCapabilities
import com.movtery.zalithlauncher.game.renderer.RendererDeviceProfile
import com.movtery.zalithlauncher.game.renderer.Renderers
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.base.BaseAppCompatActivity
import com.movtery.zalithlauncher.ui.screens.main.ErrorScreen
import com.movtery.zalithlauncher.ui.screens.main.crashlogs.CrashAnalysisCard
import com.movtery.zalithlauncher.ui.screens.main.crashlogs.CrashRecoveryCard
import com.movtery.zalithlauncher.ui.screens.main.crashlogs.ShareLinkOperation
import com.movtery.zalithlauncher.ui.theme.ZalithLauncherTheme
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import com.movtery.zalithlauncher.ui.theme.onBackgroundColor
import com.movtery.zalithlauncher.utils.copyText
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.getParcelableSafely
import com.movtery.zalithlauncher.utils.getSerializableSafely
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.openLink
import com.movtery.zalithlauncher.utils.string.throwableToString
import com.movtery.zalithlauncher.viewmodel.LogsUploadViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import java.io.File
import java.io.RandomAccessFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val BUNDLE_EXIT_TYPE = "BUNDLE_EXIT_TYPE"
private const val BUNDLE_THROWABLE = "BUNDLE_THROWABLE"
private const val BUNDLE_JVM_CRASH = "BUNDLE_JVM_CRASH"
private const val BUNDLE_CAN_RESTART = "BUNDLE_CAN_RESTART"
private const val EXIT_JVM = "EXIT_JVM"
private const val EXIT_LAUNCHER = "EXIT_LAUNCHER"

fun showExitMessage(
    context: Context,
    code: Int,
    isSignal: Boolean,
    logPath: String,
    crashContext: CrashLaunchContext? = null
) {
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_JVM)
        putExtra(
            BUNDLE_JVM_CRASH,
            JvmCrash(
                code = code,
                isSignal = isSignal,
                logPath = logPath,
                instanceName = crashContext?.instanceName,
                minecraftVersion = crashContext?.minecraftVersion,
                loaderInfo = crashContext?.loaderInfo,
                rendererId = crashContext?.rendererId,
                rendererName = crashContext?.rendererName,
                javaRuntime = crashContext?.javaRuntime,
                ramAllocationMb = crashContext?.ramAllocationMb ?: 0,
                gameDirPath = crashContext?.gameDirPath,
                startedAtMillis = crashContext?.startedAtMillis ?: 0L,
            )
        )
    }
    context.startActivity(intent)
}

/**
 * 游戏崩溃信息。实例 / 渲染器字段来自 [CrashLaunchContext] 的无敏感快照，
 * 拿不到时为 null，崩溃页据此决定要不要出现换渲染器入口、诊断包里明说未获取到。
 * ⚠️ 绝不往这里加账号或令牌字段。
 */
@Parcelize
private data class JvmCrash(
    val code: Int,
    val isSignal: Boolean,
    val logPath: String,
    val instanceName: String? = null,
    val minecraftVersion: String? = null,
    val loaderInfo: String? = null,
    val rendererId: String? = null,
    val rendererName: String? = null,
    val javaRuntime: String? = null,
    val ramAllocationMb: Int = 0,
    val gameDirPath: String? = null,
    val startedAtMillis: Long = 0L,
): Parcelable {
    fun toCrashContext(): CrashLaunchContext = CrashLaunchContext(
        instanceName = instanceName,
        minecraftVersion = minecraftVersion,
        loaderInfo = loaderInfo,
        rendererId = rendererId,
        rendererName = rendererName,
        javaRuntime = javaRuntime,
        ramAllocationMb = ramAllocationMb,
        gameDirPath = gameDirPath,
        startedAtMillis = startedAtMillis,
    )
}

@AndroidEntryPoint
class ErrorActivity : BaseAppCompatActivity() {

    /**
     * 游戏崩溃日志上传逻辑管理 ViewModel
     */
    private val viewModel: LogsUploadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val extras = intent.extras ?: return runFinish()
        extras.classLoader = javaClass.classLoader

        val exitType = extras.getString(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)

        val errorMessage = when (exitType) {
            EXIT_JVM -> {
                val jvmCrash = extras.getParcelableSafely(BUNDLE_JVM_CRASH, JvmCrash::class.java) ?: return runFinish()
                val messageResId = if (jvmCrash.isSignal) R.string.crash_singnal_message else R.string.crash_exit_message
                val message = getString(messageResId, jvmCrash.code)
                val messageBody = getString(R.string.crash_exit_note)
                ErrorMessage(
                    message = message,
                    messageBody = messageBody,
                    crashType = CrashType.GAME_CRASH,
                    logFile = File(jvmCrash.logPath).also { file ->
                        //检查日志文件是否适合上传
                        viewModel.check(file)
                    },
                    jvmCrash = jvmCrash
                )
            }
            else -> {
                val throwable = extras.getSerializableSafely(BUNDLE_THROWABLE, Throwable::class.java) ?: return runFinish()
                val message = getString(R.string.crash_launcher_message)
                val messageBody = throwableToString(throwable)
                ErrorMessage(
                    message = message,
                    messageBody = messageBody,
                    crashType = CrashType.LAUNCHER_CRASH,
                    logFile = PathManager.getLauncherCrashFile(this)
                )
            }
        }

        val logFile = errorMessage.logFile
        val canRestart: Boolean = extras.getBoolean(BUNDLE_CAN_RESTART, true)
        val logExists = logFile.exists() && logFile.isFile

        val jvmCrash = errorMessage.jvmCrash
        val crashContext = jvmCrash?.toCrashContext()

        setContent {
            ZalithLauncherTheme {
                //崩溃分析 + 换渲染器判定统一在这里读一次日志尾部，
                //结论同时喂给分析卡片与恢复卡片，不重复读文件。
                var recovery by remember { mutableStateOf<RecoveryUi?>(null) }
                var diagnosticBusy by remember { mutableStateOf(false) }
                LaunchedEffect(logFile) {
                    if (errorMessage.crashType == CrashType.GAME_CRASH && jvmCrash != null) {
                        recovery = withContext(Dispatchers.IO) {
                            runCatching {
                                buildRecoveryUi(jvmCrash, logFile)
                            }.onFailure {
                                Logger.warning("ErrorActivity", "Crash recovery check failed", it)
                            }.getOrDefault(RecoveryUi())
                        }
                    }
                }

                ShareLinkOperation(
                    operation = viewModel.operation,
                    onChange = { viewModel.operation = it },
                    onUploadChancel = { viewModel.cancel() },
                    onUpload = {
                        viewModel.upload(logFile) { link ->
                            openLink(link)
                            copyText(COPY_LABEL_LINK, link, this@ErrorActivity)
                        }
                    }
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = backgroundColor(),
                    contentColor = onBackgroundColor()
                ) {
                    ErrorScreen(
                        crashType = errorMessage.crashType,
                        shareLogs = logExists,
                        canUpload = viewModel.canUpload,
                        canRestart = canRestart,
                        onShareLogsClick = {
                            if (logExists) {
                                shareFile(this@ErrorActivity, logFile)
                            }
                        },
                        onUploadClick = {
                            viewModel.operation = ShareLinkOperation.Tip
                        },
                        onRestartClick = {
                            ProcessPhoenix.triggerRebirth(this@ErrorActivity)
                        },
                        onExitClick = { finish() },
                        onOrientationChanged = {
                            this@ErrorActivity.requestedOrientation = it
                        },
                    ) {
                        Text(
                            text = errorMessage.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = errorMessage.messageBody,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (errorMessage.crashType == CrashType.GAME_CRASH && logExists) {
                            CrashAnalysisCard(
                                logFile = logFile,
                                precomputedFindings = recovery?.findings
                            )
                        }
                        if (errorMessage.crashType == CrashType.GAME_CRASH && jvmCrash != null) {
                            val ui = recovery
                            CrashRecoveryCard(
                                currentRendererName = crashContext?.rendererName
                                    ?: crashContext?.rendererId,
                                nextRendererName = ui?.nextRendererName,
                                nextRendererExperimental = ui?.nextRendererExperimental == true,
                                triedRendererNames = ui?.triedRendererNames.orEmpty(),
                                retriesLeft = ui?.retriesLeft ?: 0,
                                retryLimitReached = ui?.retryLimitReached == true,
                                noRendererLeft = ui?.noRendererLeft == true,
                                diagnosticBusy = diagnosticBusy,
                                onRetryClick = {
                                    if (ui?.nextRendererId != null) {
                                        retryWithRenderer(jvmCrash, ui)
                                    }
                                },
                                onDiagnosticClick = {
                                    if (!diagnosticBusy) {
                                        diagnosticBusy = true
                                        createAndShareDiagnostic(
                                            jvmCrash = jvmCrash,
                                            logFile = logFile,
                                            findings = ui?.findings.orEmpty(),
                                            onDone = { diagnosticBusy = false }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * 分析崩溃日志并判定换渲染器入口：明确非渲染器崩溃不给入口，
     * 渲染器相关 / 未知图形崩溃按既有回退顺序选下一个没试过的，
     * 同实例最多重试 [CrashRendererFallback.MAX_RETRIES] 个。
     */
    private fun buildRecoveryUi(jvmCrash: JvmCrash, logFile: File): RecoveryUi {
        val logText = readLogTail(logFile, 512 * 1024)
        val findings = CrashAnalyzer.analyze(logText)
        val relation = CrashRendererFallback.classify(
            findings = findings,
            isSignal = jvmCrash.isSignal,
            logText = logText,
        )
        if (!CrashRendererFallback.shouldOfferRetry(relation)) {
            return RecoveryUi(findings = findings)
        }
        val instanceName = jvmCrash.instanceName?.takeIf { it.isNotBlank() }
        val currentRendererId = jvmCrash.rendererId?.takeIf { it.isNotBlank() }
        if (instanceName == null || currentRendererId == null) {
            //不知道是哪个实例 / 本次用的哪个渲染器，就不猜、不给入口；
            //诊断包仍可用，摘要里会明说未获取到。
            return RecoveryUi(findings = findings)
        }
        val sessionMillis = jvmCrash.startedAtMillis.takeIf { it > 0 }
            ?.let { System.currentTimeMillis() - it }
        val tried = CrashRendererFallback.effectiveTried(
            state = RendererRetryStore.read(this),
            instanceName = instanceName,
            currentRendererId = currentRendererId,
            sessionMillis = sessionMillis,
        )
        val retriesLeft = (CrashRendererFallback.MAX_RETRIES -
            CrashRendererFallback.retriesUsed(tried)).coerceAtLeast(0)
        runCatching { Renderers.init() }
            .onFailure { Logger.warning("ErrorActivity", "Renderer init failed", it) }
        val capabilities = runCatching { RendererDeviceProfile.capabilities() }
            .getOrDefault(DeviceCapabilities())
        val next = CrashRendererFallback.nextRenderer(
            candidates = Renderers.candidatesForCrashFallback(),
            fallbackOrder = Renderers.fallbackOrderIdentifiers(),
            triedRendererIds = tried,
            mcVersion = jvmCrash.minecraftVersion,
            capabilities = capabilities,
        )
        return RecoveryUi(
            findings = findings,
            nextRendererId = next?.identifier,
            nextRendererName = next?.identifier?.let { Renderers.rendererNameOf(it) },
            nextRendererExperimental = next?.isExperimental == true,
            triedRendererIds = tried,
            triedRendererNames = tried.map { Renderers.rendererNameOf(it) },
            retriesLeft = retriesLeft,
            retryLimitReached = next == null && retriesLeft <= 0,
            noRendererLeft = next == null && retriesLeft > 0,
        )
    }

    /**
     * 换渲染器重试：只排队一次性覆盖（不写用户设置），然后回主界面
     * 走正常启动流程（账号刷新、年龄规则、启动检查一律不绕过），
     * 由 MainActivity 消费重试请求启动同一实例。
     */
    private fun retryWithRenderer(jvmCrash: JvmCrash, ui: RecoveryUi) {
        val instanceName = jvmCrash.instanceName ?: return
        val nextRendererId = ui.nextRendererId ?: return
        val saved = RendererRetryStore.write(
            this,
            RendererRetryState(
                instanceName = instanceName,
                pendingRendererId = nextRendererId,
                triedRendererIds = ui.triedRendererIds,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
        if (!saved) {
            Toast.makeText(
                this, R.string.crash_recovery_retry_failed, Toast.LENGTH_LONG
            ).show()
            return
        }
        Toast.makeText(
            this,
            getString(
                R.string.crash_recovery_retry_queued,
                ui.nextRendererName ?: nextRendererId
            ),
            Toast.LENGTH_LONG
        ).show()
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(MainActivity.EXTRA_RETRY_INSTANCE, instanceName)
        }
        runCatching { startActivity(intent) }
            .onFailure {
                Logger.warning("ErrorActivity", "Failed to return to main for retry", it)
                Toast.makeText(
                    this, R.string.crash_recovery_retry_failed, Toast.LENGTH_LONG
                ).show()
            }
        finish()
    }

    /**
     * 一键诊断包：游戏日志 + 启动器日志（均脱敏）+ 实例摘要 + 分析结论，
     * 打成一个 zip 走系统分享；不含账号令牌 / AI 密钥 / 签名。
     */
    private fun createAndShareDiagnostic(
        jvmCrash: JvmCrash,
        logFile: File,
        findings: List<CrashFinding>,
        onDone: () -> Unit,
    ) {
        lifecycleScope.launch {
            val zipFile = withContext(Dispatchers.IO) {
                runCatching {
                    val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US)
                        .format(Date())
                    val target = File(
                        File(cacheDir, "diagnostic"),
                        "zynova-diagnostic-$stamp.zip"
                    )
                    val analysisLines = findings.map { finding ->
                        val args = finding.args
                            .map { it.take(80) }
                            .toTypedArray()
                        getString(finding.title, *args) + " — " +
                            getString(finding.action, *args)
                    }
                    DiagnosticBundle.create(
                        targetZip = target,
                        device = DiagnosticBundle.DeviceInfo(
                            device = "${Build.MANUFACTURER} ${Build.MODEL}",
                            androidVersion = "Android ${Build.VERSION.RELEASE} " +
                                "(API ${Build.VERSION.SDK_INT})",
                            launcherVersion = "${BuildConfig.VERSION_NAME} " +
                                "(${BuildConfig.VERSION_CODE})",
                        ),
                        context = jvmCrash.toCrashContext(),
                        exitDescription = if (jvmCrash.isSignal) {
                            "signal ${jvmCrash.code}"
                        } else {
                            "exit code ${jvmCrash.code}"
                        },
                        analysisLines = analysisLines,
                        gameLogFile = logFile,
                        launcherLogDir = PathManager.getLauncherLogsDir(this@ErrorActivity),
                        modsDir = jvmCrash.gameDirPath?.let { File(it, "mods") },
                        generatedAt = SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss", Locale.US
                        ).format(Date()),
                        redact = Logger::redactSecrets,
                    ).zipFile
                }.onFailure {
                    Logger.warning("ErrorActivity", "Diagnostic bundle failed", it)
                }.getOrNull()
            }
            onDone()
            if (zipFile != null && zipFile.isFile) {
                shareFile(this@ErrorActivity, zipFile) {
                    Toast.makeText(
                        this@ErrorActivity,
                        R.string.crash_recovery_diagnostic_failed,
                        Toast.LENGTH_LONG
                    ).show()
                }
            } else {
                Toast.makeText(
                    this@ErrorActivity,
                    R.string.crash_recovery_diagnostic_failed,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun readLogTail(file: File, maxBytes: Int): String {
        if (!file.isFile) return ""
        val length = file.length()
        if (length <= 0L) return ""
        val start = maxOf(0L, length - maxBytes)
        val size = (length - start).toInt()
        val bytes = ByteArray(size)
        RandomAccessFile(file, "r").use { raf ->
            raf.seek(start)
            raf.readFully(bytes)
        }
        return String(bytes, Charsets.UTF_8)
    }

    private data class ErrorMessage(
        val message: String,
        val messageBody: String,
        val crashType: CrashType,
        val logFile: File,
        val jvmCrash: JvmCrash? = null
    )

    /** 崩溃页恢复卡片的展示状态（分析完成后在 IO 线程算好）。 */
    private data class RecoveryUi(
        val findings: List<CrashFinding> = emptyList(),
        val nextRendererId: String? = null,
        val nextRendererName: String? = null,
        val nextRendererExperimental: Boolean = false,
        val triedRendererIds: List<String> = emptyList(),
        val triedRendererNames: List<String> = emptyList(),
        val retriesLeft: Int = 0,
        val retryLimitReached: Boolean = false,
        val noRendererLeft: Boolean = false,
    )
}

/**
 * 崩溃类型
 */
enum class CrashType(val textRes: Int) {
    /**
     * 启动器崩溃
     */
    LAUNCHER_CRASH(R.string.crash_type_launcher),

    /**
     * 游戏运行崩溃
     */
    GAME_CRASH(R.string.crash_type_game)
}

/**
 * 启动软件崩溃信息页面
 */
fun showLauncherCrash(context: Context, throwable: Throwable, canRestart: Boolean = true) {
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)
        putExtra(BUNDLE_THROWABLE, throwable)
        putExtra(BUNDLE_CAN_RESTART, canRestart)
    }
    context.startActivity(intent)
}