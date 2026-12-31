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

package com.movtery.zalithlauncher.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.game.home.ServerLastPlayedStore
import com.movtery.zalithlauncher.game.launch.GameLaunchFlow
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.activities.isGameProcessAlive
import com.movtery.zalithlauncher.ui.activities.resumeGame
import com.movtery.zalithlauncher.ui.screens.content.elements.LaunchGameOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.QuickPlay
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "LaunchGameVM"

class LaunchGameViewModel : ViewModel() {
    private val _launchFlow = MutableStateFlow<GameLaunchFlow?>(null)
    /**
     * 游戏启动流程
     */
    val launchFlow = _launchFlow.asStateFlow()

    private val _launchGameOperation = MutableStateFlow<LaunchGameOperation>(LaunchGameOperation.None)
    /**
     * 启动游戏操作状态
     */
    val launchGameOperation = _launchGameOperation.asStateFlow()

    fun start(
        activity: Activity,
        version: Version,
        exitActivity: () -> Unit,
        submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
        quickPlay: QuickPlay?,
        skipAccountRefresh: Boolean
    ) {
        runCatching {
        _launchFlow.update {
            GameLaunchFlow(viewModelScope).also {
                it.launch(
                    context = activity,
                    version = version,
                    exitActivity = exitActivity,
                    submitError = submitError,
                    onReloginRequired = { account ->
                        activity.runOnUiThread {
                            updateOperation(
                                LaunchGameOperation.AccountRelogin(account, version, quickPlay)
                            )
                        }
                        cancel()
                    },
                    onRefreshFailed = { account, th ->
                        activity.runOnUiThread {
                            updateOperation(
                                LaunchGameOperation.AccountRefreshFailed(account, th, version, quickPlay)
                            )
                        }
                        cancel()
                    },
                    onComplete = {
                        _launchFlow.update { null }
                    },
                    skipAccountRefresh = skipAccountRefresh
                )
            }
        }
        }.onFailure { th ->
            Logger.error(TAG, "Failed to start game launch flow", th)
            _launchFlow.update { null }
            submitError(
                ErrorViewModel.ThrowableMessage(
                    title = com.movtery.zalithlauncher.ui.androidText(
                        com.movtery.zalithlauncher.R.string.game_launch_failed_title
                    ),
                    message = com.movtery.zalithlauncher.ui.androidText(
                        com.movtery.zalithlauncher.R.string.game_launch_failed_message,
                        th.message ?: th.javaClass.simpleName
                    )
                )
            )
        }
    }

    fun cancel() {
        _launchFlow.value?.cancel()
        _launchFlow.update { null }
    }

    /**
     * 游戏会话还在后台跑时，把「启动游戏」改成「返回游戏」。
     *
     * 维护者需求（2026-12）：在游戏内回到主界面之后，再点「启动游戏」，
     * 不该重新开一局把正在运行的游戏窗口顶掉，而应该直接切回后台那个会话。
     * 主界面的启动卡片、版本列表的启动、AI / 网页卡片的启动最终都走 [tryLaunch]，
     * 所以只在 [tryLaunch] 这一层拦截，调用方（事件链、AI 工具、网页卡片）不用各自判断。
     *
     * ⚠️ **不拦截**「快速加入服务器 / 快速游玩存档」（[quickPlaySave] / [quickPlayServer] / [tryPlayServer]）：
     * 那些是用户主动切到别的服务器 / 存档，语义不是「返回游戏」；拦成 resume 会让人以为点了没反应。
     *
     * 判据复用 [isGameProcessAlive]（心跳 + `:game` 进程），与顶栏「返回游戏」入口完全一致：
     * 只有会话**确实已经结束**（心跳过期 / 进程没了）时才放行正常启动流程。
     *
     * @return true = 已经按「返回游戏」处理，调用方不要再继续启动流程
     */
    private fun resumeRunningGameIfAlive(): Boolean {
        //GlobalContext 由 MainActivity 在 onCreate 里写入；取不到就退回正常启动，绝不因此丢启动能力
        val context = runCatching { GlobalContext }.getOrNull() ?: return false
        //探测失败按「可能还活着」处理：宁可不新开，也不顶掉正在跑的游戏
        val alive = runCatching { isGameProcessAlive(context) }
            .onFailure { Logger.warning(TAG, "Failed to check game process state", it) }
            .getOrDefault(true)
        if (!alive) return false
        //会话仍在：即使这一瞬间拉起失败也**不要**继续新开一局，否则会把正在跑的游戏窗口顶掉。
        //拉起失败（例如权限异常）只记日志，用户切回启动器后会看到顶栏「返回游戏」入口仍然在。
        if (!resumeGame(context)) {
            Logger.warning(TAG, "Game session is alive but resuming it failed; skip launching a new one")
        } else {
            Logger.info(TAG, "Game session is alive, resume it instead of starting a new game")
        }
        return true
    }

    /**
     * 尝试启动游戏
     */
    fun tryLaunch(
        version: Version? = null
    ) {
        //点启动入口全段守卫：任何异常只记日志，不崩主进程
        runCatching {
            if (resumeRunningGameIfAlive()) return
            if (launchGameOperation.value == LaunchGameOperation.None && _launchFlow.value == null) {
                updateOperation(
                    LaunchGameOperation.TryLaunch(
                        version ?: VersionsManager.currentVersion.value
                    )
                )
            }
        }.onFailure { Logger.error(TAG, "tryLaunch failed", it) }
    }

    /**
     * 快速启动（通过存档管理快速游玩存档）
     * @param saveName 存档文件名称
     */
    fun quickPlaySave(
        version: Version,
        saveName: String
    ) {
        if (launchGameOperation.value == LaunchGameOperation.None && _launchFlow.value == null) {
            updateOperation(
                LaunchGameOperation.TryLaunch(
                    version = version,
                    quickPlay = QuickPlay.Save(saveName),
                )
            )
        }
    }

    /**
     * 尝试启动游戏快速游玩服务器
     * @param address 服务器地址
     */
    fun tryPlayServer(address: String) {
        val version = VersionsManager.currentVersion.value ?: return
        quickPlayServer(version, address)
    }

    /**
     * 通过服务器列表快速游玩服务器
     * @param address 服务器地址
     */
    fun quickPlayServer(
        version: Version,
        address: String
    ) {
        if (launchGameOperation.value == LaunchGameOperation.None && _launchFlow.value == null) {
<<<<<<< HEAD
=======
            //启动被接受才记「最近加入」：全部世界页、主页、版本设置等入口都走这里，
            //记一处即可；记录失败不挡启动（store 内部已兜底）。
>>>>>>> cec3cdc (feat: 全部世界与服务器默认按最近游玩混排)
            ServerLastPlayedStore.recordJoined(version.getVersionName(), address)
            updateOperation(
                LaunchGameOperation.TryLaunch(
                    version = version,
                    quickPlay = QuickPlay.Server(address),
                )
            )
        }
    }

    fun updateOperation(operation: LaunchGameOperation) {
        this._launchGameOperation.update { operation }
    }
}