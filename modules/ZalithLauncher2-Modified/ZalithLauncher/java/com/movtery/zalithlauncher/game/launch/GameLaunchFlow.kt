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

import android.content.Context
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskFlowExecutor
import com.movtery.zalithlauncher.coroutine.TitledTask
import com.movtery.zalithlauncher.coroutine.addTask
import com.movtery.zalithlauncher.coroutine.buildPhase
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.auth_server.AuthServerHelper
import com.movtery.zalithlauncher.game.account.isAuthServerAccount
import com.movtery.zalithlauncher.game.account.isLocalAccount
import com.movtery.zalithlauncher.game.account.isMicrosoftAccount
import com.movtery.zalithlauncher.game.account.isReloginRequired
import com.movtery.zalithlauncher.game.account.microsoft.validateAccessToken
import com.movtery.zalithlauncher.game.account.refreshMicrosoft
import com.movtery.zalithlauncher.game.version.download.DownloadMode
import com.movtery.zalithlauncher.game.version.download.MinecraftDownloader
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionFolders
import com.movtery.zalithlauncher.game.version.mod.AllModReader
import com.movtery.zalithlauncher.game.voicechat.VoiceChatAndroidCompat
import com.movtery.zalithlauncher.ui.activities.runGame
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.network.isNetworkAvailable
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.StateFlow

private const val TAG = "GameLaunchFlow"

/** 账号凭据已被服务端拒绝 */
private class LaunchReloginRequired(
    val account: Account
) : RuntimeException()

/** 账号校验或刷新失败时抛出 */
private class LaunchCheckFailed(
    val account: Account,
    cause: Throwable
) : RuntimeException(cause)


/**
 * 游戏启动器
 */
class GameLaunchFlow(scope: CoroutineScope) {
    private val taskExecutor = TaskFlowExecutor(scope)
    val tasksFlow: StateFlow<List<TitledTask>> = taskExecutor.tasksFlow

    /**
     * 启动游戏
     * @param version 指定版本
     * @param skipAccountRefresh 跳过启动前的账号校验，直接使用现有凭据
     */
    fun launch(
        context: Context,
        version: Version,
        skipAccountRefresh: Boolean = false,
        exitActivity: () -> Unit,
        submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
        onReloginRequired: (Account) -> Unit = {},
        onRefreshFailed: (Account, Throwable) -> Unit = { _, _ -> },
        isRunning: () -> Unit = {},
        onComplete: () -> Unit,
    ) {
        if (taskExecutor.isRunning()) {
            //正在启动中，阻止这次启动请求
            isRunning()
            return
        }

        val account = AccountsManager.currentAccountFlow.value ?: return

        taskExecutor.executePhasesAsync(
            onStart = {
                taskExecutor.addPhases(
                    listOf(
                        buildLaunchPhases(
                            context = context,
                            version = version,
                            account = account,
                            skipAccountRefresh = skipAccountRefresh,
                            exitActivity = exitActivity,
                            submitError = submitError
                        )
                    )
                )
            },
            onComplete = onComplete,
            onError = { th ->
                when (th) {
                    is LaunchReloginRequired -> onReloginRequired(th.account)
                    is LaunchCheckFailed -> onRefreshFailed(th.account, th.cause ?: th)
                    //其它启动失败必须让用户看到原因，不再静默吞掉（表现为点了没反应/闪退）
                    else -> {
                        com.movtery.zalithlauncher.utils.logging.Logger.error(
                            TAG, "Game launch flow failed", th
                        )
                        submitError(
                            ErrorViewModel.ThrowableMessage(
                                title = androidText(R.string.game_launch_failed_title),
                                message = androidText(
                                    R.string.game_launch_failed_message,
                                    th.message ?: th.javaClass.simpleName
                                )
                            )
                        )
                    }
                }
            },
        )
    }

    /**
     * 取消当前的启动流程
     */
    fun cancel() {
        taskExecutor.cancel()
    }

    private fun buildLaunchPhases(
        context: Context,
        version: Version,
        account: Account,
        skipAccountRefresh: Boolean,
        exitActivity: () -> Unit,
        submitError: (ErrorViewModel.ThrowableMessage) -> Unit
    ): TaskFlowExecutor.TaskPhase {
        //检查是否联网，根据这个条件决定是否校验账号
        //以及，没有联网时，让微软账号、外置账号作为离线账号登录
        val hasNetwork = isNetworkAvailable(context)
        if (!hasNetwork && !account.isLocalAccount()) {
            version.offlineAccountLogin = true
        }

        return buildPhase {
            if (hasNetwork && !skipAccountRefresh && AccountsManager.isLaunchCheckNeeded(account)) {
                //账号管理页正在刷新该账号时，直接使用现有凭据启动
                addTask(
                    icon = R.drawable.ic_login,
                    title = androidText(R.string.account_logging_in, account.username),
                    dispatcher = Dispatchers.IO
                ) { task ->
                    try {
                        if (account.isMicrosoftAccount()) {
                            checkMicrosoftAccount(task, account)
                        } else if (account.isAuthServerAccount()) {
                            checkOtherAccount(task, context, account)
                        }
                        //else：既不是微软账号、也没有完整外置登录信息的历史账号（otherBaseUrl 为 null / "0"）。
                        //以前这里无条件进 checkOtherAccount，字段上的 !! 会抛 NPE，再被包成「账号刷新失败」；
                        //现在按离线账号直接启动，不再给出误导性报错（安全审计 F-12）
                        AccountsManager.markSessionValidated(account)
                        AccountsManager.suspendSaveAccount(account)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Throwable) {
                        if (e.isReloginRequired()) throw LaunchReloginRequired(account)
                        throw LaunchCheckFailed(account, e)
                    }
                }
            }

            if (!version.skipGameIntegrityCheck()) {
                //校验并修复游戏文件
                addTask(
                    icon = R.drawable.ic_assignment_filled,
                    title = androidText(R.string.minecraft_download_stat_verify_task),
                    task = createGameDownloadTask(
                        context = context,
                        version = version,
                        submitError = submitError
                    )
                )
            }

            //启动游戏
            addTask(
                icon = R.drawable.ic_rocket_launch_filled,
                title = androidText(R.string.main_launch_game)
            ) { task ->
                checkEnableTouchProxy(context, version)

                runGame(context, version, account)
                exitActivity()
            }
        }
    }

    /**
     * 微软账号：向服务端校验缓存的凭据，被拒绝或已临近过期时静默刷新
     */
    private suspend fun checkMicrosoftAccount(task: Task, account: Account) {
        val expired = System.currentTimeMillis() > account.expiresAt - 5 * 60 * 1000
        if (expired || !validateAccessToken(account)) {
            account.refreshMicrosoft(task, currentCoroutineContext())
        }
    }

    /**
     * 外置账号：依次尝试 validate 与 refresh，均被服务端拒绝时再用账号密码重新登录
     */
    private suspend fun checkOtherAccount(task: Task, context: Context, account: Account) {
        val baseUrl = account.otherBaseUrl
        val serverName = account.accountType
        val email = account.otherAccount
        val password = account.otherPassword
        if (baseUrl.isNullOrBlank() || serverName.isNullOrBlank() ||
            email.isNullOrBlank() || password.isNullOrBlank()
        ) {
            //历史残留账号：外置登录字段不完整。以前这里直接 !! 抛 NPE，再被包成
            //「账号刷新失败」，用户完全看不出真实原因；现在按离线账号启动（安全审计 F-12）
            return
        }
        task.updateMessage(androidText(R.string.account_logging_in, account.username))
        val helper = AuthServerHelper(
            baseUrl = baseUrl,
            serverName = serverName,
            email = email,
            password = password,
        )
        if (!helper.validateOrRefresh(context, account)) {
            helper.passwordLogin(context, account)
        }
    }

    private fun createGameDownloadTask(
        context: Context,
        version: Version,
        submitError: (ErrorViewModel.ThrowableMessage) -> Unit
    ): Task {
        return MinecraftDownloader(
            context = context,
            version = version.getVersionInfo()?.minecraftVersion ?: version.getVersionName(),
            customName = version.getVersionName(),
            mode = DownloadMode.VERIFY_AND_REPAIR,
            onError = { message ->
                submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.minecraft_download_failed),
                        message = androidText(message)
                    )
                )
            }
        ).getDownloadTask()
    }

    /**
     * 检查是否安装了 TouchController，安装后开启控制代理；
     * 顺带做 Simple Voice Chat 安卓适配的配置准备（共用同一次模组扫描，
     * 不为语音模组再把 mods 文件夹解析第二遍）。
     */
    private suspend fun checkEnableTouchProxy(context: Context, version: Version) {
        val modsDir = VersionFolders.MOD.getDir(version.getGameDir())
        val reader = AllModReader(modsDir)
        val mods = reader.readAllLocals()
        for (mod in mods) {
            if (mod.id == "touchcontroller") {
                version.enableTouchProxy = true
                break
            }
        }
        prepareVoiceChatAndroidCompat(
            context = context,
            version = version,
            entries = mods.map {
                VoiceChatAndroidCompat.ModEntry(fileName = it.file.name, modId = it.id)
            },
            modFiles = mods.map { it.file }
        )
    }

    /**
     * Simple Voice Chat 安卓适配（实验性，未真机完整验证）：
     * 实例里有该模组时，启动前把 ZyNova 自编安卓原生库换进模组 jar
     * （原 jar 备份），成功则 `use_natives=true`；换库失败 / 非 arm64
     * 回退 `use_natives=false` 纯 Java Opus，不加载桌面库不崩。
     * 麦克风 / 扬声器靠用户自装第三方 Android Audio Shim，缺 Shim 时
     * 的引导弹窗在启动前检查（LauncherElements）里。麦克风运行时权限
     * 已由 VMActivity 进入游戏前申请，这里不重复处理。
     *
     * 准备失败只记日志、照常启动，绝不拦住用户进游戏。
     */
    private fun prepareVoiceChatAndroidCompat(
        context: Context,
        version: Version,
        entries: List<VoiceChatAndroidCompat.ModEntry>,
        modFiles: List<java.io.File>
    ) {
        runCatching {
            val detection = VoiceChatAndroidCompat.detect(entries)
            if (!detection.hasVoiceChat) return
            val modJar = entries.zip(modFiles)
                .firstOrNull { (entry, _) -> VoiceChatAndroidCompat.isVoiceChatMod(entry) }
                ?.second
            // 顺序在 prepareWithNativeInstall 内保证：先落 use_natives=false
            // 再换库，成功才改 true，换库失败不残留上次的 true。
            val outcome = VoiceChatAndroidCompat.prepareWithNativeInstall(
                gameDir = version.getGameDir(),
                detection = detection,
                onInstallFailure = { th ->
                    com.movtery.zalithlauncher.utils.logging.Logger.warning(
                        TAG, "Failed to install Simple Voice Chat Android natives, " +
                                "falling back to pure Java Opus", th
                    )
                }
            ) {
                modJar?.let { jar ->
                    VoiceChatAndroidCompat.installAndroidNatives(
                        modJar = jar,
                        nativeLibDir = java.io.File(context.applicationInfo.nativeLibraryDir)
                    )
                }
            }
            val installResult = outcome.installResult
            val useNatives = outcome.useNatives
            val result = outcome.configResult
            com.movtery.zalithlauncher.utils.logging.Logger.info(
                TAG,
                "Simple Voice Chat Android compat: natives=$installResult, " +
                        "useNatives=$useNatives, config=$result, " +
                        "audioShim=${detection.hasAudioShim} (experimental)"
            )
        }.onFailure { th ->
            com.movtery.zalithlauncher.utils.logging.Logger.warning(
                TAG, "Failed to prepare Simple Voice Chat Android config", th
            )
        }
    }
}

