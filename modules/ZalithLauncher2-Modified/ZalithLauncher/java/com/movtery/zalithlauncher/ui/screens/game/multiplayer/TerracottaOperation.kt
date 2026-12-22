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

package com.movtery.zalithlauncher.ui.screens.game.multiplayer

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.terracotta.Terracotta
import com.movtery.zalithlauncher.terracotta.TerracottaVPNService
import com.movtery.zalithlauncher.terracotta.fetchNodes
import com.movtery.zalithlauncher.terracotta.TerracottaState
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.burningtnt.terracotta.TerracottaAndroidAPI

private const val TAG = "TerracottaOperation"

/**
 * 陶瓦联机状态操作
 */
sealed interface TerracottaOperation {
    data object None: TerracottaOperation
    /** 打开陶瓦联机菜单 */
    data object ShowMenu: TerracottaOperation
}

/**
 * 陶瓦联机 VPN 权限申请 / 授权结果处理。
 *
 * 与页面分开、由 `GameScreen` 在游戏运行期间**一直挂着**：
 * 联机核心任何时候请求 VPN 权限（含页面关闭后重连）都能被接住，
 * 和旧游戏内联机弹窗的做法一致。授权被取消 / 失败时会拒绝挂起的请求、
 * 退回等待状态并提示用户（[R.string.terracotta_permission_vpn]），这条提示不能丢。
 */
@Composable
fun TerracottaVpnPermissionEffect(
    viewModel: TerracottaViewModel,
    onShowToast: (AndroidStringText, Int) -> Unit = { _, _ -> }
) {
    val vpnLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val context = viewModel.gameHandler.activity
        if (result.resultCode == Activity.RESULT_OK) {
            val vpnIntent = Intent(context, TerracottaVPNService::class.java).apply {
                action = TerracottaVPNService.ACTION_START
            }
            ContextCompat.startForegroundService(context, vpnIntent)
        } else {
            TerracottaAndroidAPI.getPendingVpnServiceRequest().reject()
            Terracotta.setWaiting(true)
            onShowToast(androidText(R.string.terracotta_permission_vpn), Toast.LENGTH_SHORT)
        }
    }

    DisposableEffect(Unit) {
        viewModel.vpnLauncher = vpnLauncher
        onDispose {
            viewModel.vpnLauncher = null
        }
    }
}

/**
 * 游戏内「多人联机」页面的「陶瓦联机」区块：状态面板 + 全部操作胶水。
 *
 * 需求 5：以前这里是「再套一层 Dialog」的游戏内联机弹窗（`TerracottaOperation` composable），
 * 现在整个页面是游戏内独立的联机页（[InGameMultiplayerDialog]），陶瓦区块直接内嵌渲染。
 * 状态源仍是 [TerracottaViewModel] / [Terracotta]（都在 `:game` 进程内），没有第二份状态。
 *
 * - 打开页面只做一次初始化（[TerracottaViewModel.openMenu] 内部对 initialized / jobs 幂等）；
 * - 关闭页面只销毁 UI，联机与 VPN 继续在 `:game` 进程里跑，重新打开不会重建状态。
 *
 * @param onClose 关闭整个联机页面（返回游戏）；陶瓦区块底部的「关闭」与页面顶栏关闭一致
 * @param onShowToast 联机失败 / 提示的统一 Toast 出口
 */
@Composable
fun TerracottaMenuSection(
    viewModel: TerracottaViewModel,
    onClose: () -> Unit,
    onShowToast: (AndroidStringText, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    //像旧弹窗一样，打开页面就初始化陶瓦联机核心（重复调用是幂等的）
    LaunchedEffect(Unit) {
        viewModel.openMenu()
    }

    //页面关掉时复位「菜单已打开」标记；核心、VPN、房间状态都还在 :game 进程里继续跑。
    //但「扫描中 / 连接中」这类过渡状态要收回等待菜单：否则关页面再进来只会看到「退出」，
    //用户以为联机页坏了（截图反馈就是这个）。
    DisposableEffect(Unit) {
        onDispose {
            if (viewModel.operation is TerracottaOperation.ShowMenu) {
                viewModel.operation = TerracottaOperation.None
            }
            val state = viewModel.dialogState
            if (state is TerracottaState.HostScanning ||
                state is TerracottaState.HostStarting ||
                state is TerracottaState.GuestConnecting ||
                state is TerracottaState.GuestStarting
            ) {
                Terracotta.setWaiting(true)
            }
        }
    }

    val anonymousString = stringResource(R.string.terracotta_player_anonymous)
    val userName: String = remember(viewModel) {
        viewModel.getUserName()
    } ?: anonymousString //未设置，使用“匿名玩家”

    //支持任何房间，实时展示所有玩家配置
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()

    MultiplayerMenuSurface(
        title = stringResource(R.string.multiplayer_mode_terracotta_title),
        modifier = modifier,
        onClose = onClose,
        dialogState = viewModel.dialogState,
        logOperation = viewModel.dialogLogOperation,
        onShowLog = { viewModel.showLog() },
        onHideLog = { viewModel.hideLog() },
        isWaitingInteractive = viewModel.isWaitingInteractive,
        terracottaVer = viewModel.terracottaVer,
        easyTierVer = viewModel.easyTierVer,
        profiles = profiles,
        onHostRoleClick = {
            scope.launch(Dispatchers.Main) {
                viewModel.isWaitingInteractive = false

                val nodes = fetchNodes()
                val nodeList = withContext(Dispatchers.Default) {
                    nodes.map { node ->
                        node.toString()
                    }
                }

                runCatching {
                    Terracotta.setScanning(null, userName, nodeList)
                    viewModel.isWaitingInteractive = false
                }.onFailure { e ->
                    Logger.warning(TAG, "Error occurred at \"Terracotta.setScanning(null, userName)\", message = ${e.message}")
                    viewModel.isWaitingInteractive = true
                    //失败引导：陶瓦建房失败最常见的原因就是「游戏里还没对局域网开放」，
                    //只弹一句原始异常用户根本不知道该干什么
                    onShowToast(androidText(R.string.terracotta_error_host_hint), Toast.LENGTH_LONG)
                }
            }
        },
        onHostCopyCode = { state ->
            viewModel.copyInviteCode(state)
        },
        onGuestPositive = { roomCode ->
            scope.launch(Dispatchers.Main) {
                viewModel.isWaitingInteractive = false

                val nodes = fetchNodes()
                val nodeList = withContext(Dispatchers.Default) {
                    nodes.map { node ->
                        node.toString()
                    }
                }

                runCatching {
                    val success = Terracotta.setGuesting(roomCode, userName, nodeList)
                    viewModel.isWaitingInteractive = false
                    if (!success) {
                        onShowToast(androidText(R.string.terracotta_status_waiting_guest_prompt_invalid), Toast.LENGTH_SHORT)
                    }
                }.onFailure { e ->
                    Logger.warning(TAG, "Error occurred at \"Terracotta.setGuesting(roomCode, userName)\", message = ${e.message}")
                    viewModel.isWaitingInteractive = true
                    onShowToast(androidText(R.string.terracotta_error_guest_hint), Toast.LENGTH_LONG)
                }
            }
        },
        onGuestCopyUrl = { state ->
            viewModel.copyServerAddress(state)
        },
        onBack = {
            Terracotta.setWaiting(true)
        },
        onShowToast = { text -> onShowToast(androidText(text), Toast.LENGTH_SHORT) }
    )
}
