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

package com.movtery.zalithlauncher.ui.screens.content.multiplayer

import androidx.compose.foundation.layout.Row
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.terracotta.Terracotta
import com.movtery.zalithlauncher.terracotta.TerracottaState
import com.movtery.zalithlauncher.terracotta.fetchPclNodes
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.rememberDialogMaxHeight
import com.movtery.zalithlauncher.ui.screens.content.TerracottaEnableCard
import com.movtery.zalithlauncher.ui.screens.game.multiplayer.MultiplayerMenuSurface
import com.movtery.zalithlauncher.ui.screens.game.multiplayer.TerracottaOperation
import com.movtery.zalithlauncher.ui.screens.game.multiplayer.TerracottaViewModel
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "PclLinkSection"

/**
 * 「PCL 联机」区块（游戏内）。
 *
 * PCL-CE 3.0 的联机使用 **Scaffolding 协议**，房间码 `U/XXXX-XXXX-XXXX-XXXX`；
 * 仓库内的 Terracotta 内核（`libterracotta.so`，Terracotta 050b551）自带
 * EasyTier + Scaffolding 联机中心/房客实现，房间码算法与 PCL-CE 完全一致，
 * 因此这里**不再新增任何二进制**，直接复用同一套内核，只把节点来源换成
 * PCL-CE 公共 EasyTier 节点（`fetchPclNodes()`）。
 *
 * 行为与游戏内陶瓦区块保持一致：
 * - 打开页面才初始化联机核心（[TerracottaViewModel.openMenu] 幂等）；
 * - 关闭页面只销毁 UI，联机与 VPN 继续在 `:game` 进程里跑；
 * - 房主 / 房客走 [MultiplayerMenuSurface] 的同一套状态机，只是 setScanning / setGuesting
 *   传入 PCL-CE 的公共节点列表；
 * - VPN 权限回调由 `GameScreen` 里的 `TerracottaVpnPermissionEffect` 统一接住，本区块不重复注册。
 *
 * @param viewModel 游戏进程内的陶瓦联机 ViewModel（与游戏运行同生命周期）
 * @param onClose 关闭整个联机页面（返回游戏）
 * @param onShowToast 联机失败等提示的统一 Toast 出口
 */
@Composable
fun PclLinkSection(
    viewModel: TerracottaViewModel,
    onClose: () -> Unit,
    onShowToast: (AndroidStringText, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    //与游戏内陶瓦区块一致：先走完「启用多人联机」开关 / 用户须知 / 通知权限流程。
    //本地记一份已启用状态，避免开关保存后把还没确认的须知弹窗顶掉。
    var enabled by remember { mutableStateOf(AllSettings.enableTerracotta.state) }

    if (!enabled) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(0.7f),
                text = stringResource(R.string.pcl_link_disabled_hint),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            TerracottaEnableCard(
                modifier = Modifier.fillMaxWidth(0.6f),
                onEnabled = { enabled = true }
            )
        }
        return
    }

    val scope = rememberCoroutineScope()

    //打开页面就初始化联机核心（重复调用幂等）
    LaunchedEffect(Unit) {
        viewModel.openMenu()
    }

    //页面关掉时复位「菜单已打开」标记；核心、VPN、房间状态都还在 :game 进程里继续跑。
    //「扫描中 / 连接中」这类过渡状态要收回等待菜单，避免下次打开只看到「退出」。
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

    //维护者要求：版式照樱花联机页——左侧教程标签卡，右侧房主/房客操作。
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        LinkTutorialTabs(
            tabs = pclTutorialTabs(),
            modifier = Modifier
                .weight(0.5f)
                .padding(end = 6.dp)
        )
        MultiplayerMenuSurface(
                title = stringResource(R.string.multiplayer_mode_pcl_title),
                hint = stringResource(R.string.pcl_link_intro),
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxHeight()
                    .padding(start = 6.dp),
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

                        //PCL-CE 公共 EasyTier 节点（失败自动回退内置公共节点）
                        val nodeList = fetchPclNodes()

                        try {
                            //setScanning 在原生侧会初始化 EasyTier，放到后台线程避免卡 UI
                            withContext(Dispatchers.Default) {
                                Terracotta.setScanning(null, userName, nodeList)
                            }
                            viewModel.isWaitingInteractive = false
                        } catch (e: Exception) {
                            Logger.warning(TAG, "Error occurred at \"Terracotta.setScanning(null, userName)\", message = ${e.message}")
                            viewModel.isWaitingInteractive = true
                            //失败引导：建房失败最常见的原因是「游戏里还没对局域网开放」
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

                        //PCL-CE 公共 EasyTier 节点（失败自动回退内置公共节点）
                        val nodeList = fetchPclNodes()

                        try {
                            val success = withContext(Dispatchers.Default) {
                                Terracotta.setGuesting(roomCode, userName, nodeList)
                            }
                            viewModel.isWaitingInteractive = false
                            if (!success) {
                                onShowToast(androidText(R.string.terracotta_status_waiting_guest_prompt_invalid), Toast.LENGTH_SHORT)
                            }
                        } catch (e: Exception) {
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
}

/**
 * 「PCL 联机」说明卡（启动器联机页）。
 *
 * 房主 / 房客菜单依赖游戏进程内的 Terracotta 内核状态，因此启动器页只做入口说明。
 */
@Composable
fun PclLinkInfo(
    modifier: Modifier = Modifier
) {
    //同样照樱花版式：左侧教程标签卡，右侧说明（PCL 的房主/房客菜单只能在游戏内用）。
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        LinkTutorialTabs(
            tabs = pclTutorialTabs(),
            modifier = Modifier
                .weight(0.5f)
                .padding(end = 6.dp)
        )
        Column(
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight()
                .padding(start = 6.dp)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.multiplayer_mode_pcl_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(R.string.pcl_link_intro),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = stringResource(R.string.pcl_link_launcher_hint),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            //与游戏内共用同一个启用开关/须知流程，在启动器页就能先打开
            TerracottaEnableCard(modifier = Modifier.fillMaxWidth())
            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pcl_guide_host_2),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = stringResource(R.string.pcl_guide_guest_2),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = stringResource(R.string.pcl_guide_before_3),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/** PCL 联机的四个教程分区（开始之前 / 房主 / 房客 / 出问题）。 */
private fun pclTutorialTabs(): List<LinkTutorialTab> = listOf(
    LinkTutorialTab(
        R.string.link_tab_before,
        listOf(
            R.string.pcl_guide_before_1, R.string.pcl_guide_before_2,
            R.string.pcl_guide_before_3, R.string.pcl_guide_before_4
        )
    ),
    LinkTutorialTab(
        R.string.link_tab_host,
        listOf(
            R.string.pcl_guide_host_1, R.string.pcl_guide_host_2,
            R.string.pcl_guide_host_3, R.string.pcl_guide_host_4,
            R.string.pcl_guide_host_5
        )
    ),
    LinkTutorialTab(
        R.string.link_tab_guest,
        listOf(
            R.string.pcl_guide_guest_1, R.string.pcl_guide_guest_2,
            R.string.pcl_guide_guest_3, R.string.pcl_guide_guest_4,
            R.string.pcl_guide_guest_5
        )
    ),
    LinkTutorialTab(
        R.string.link_tab_trouble,
        listOf(
            R.string.pcl_guide_trouble_1, R.string.pcl_guide_trouble_2,
            R.string.pcl_guide_trouble_3, R.string.pcl_guide_trouble_4,
            R.string.pcl_guide_trouble_5
        )
    )
)
