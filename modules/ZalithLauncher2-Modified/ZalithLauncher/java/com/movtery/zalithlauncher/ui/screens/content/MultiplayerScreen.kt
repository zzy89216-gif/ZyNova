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

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.notification.NotificationManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.path.URL_EASYTIER
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.terracotta.Terracotta
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedRow
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.NotificationCheck
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.influencedByBackgroundColor
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.multiplayer.HongshiLinkSection
import com.movtery.zalithlauncher.ui.screens.content.multiplayer.PclLinkInfo
import com.movtery.zalithlauncher.ui.theme.cardTitleColor
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.sendToast

@Composable
fun MultiplayerScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel
) {
    val context = LocalContext.current

    //当前展示哪种联机方式：由屏幕中下方的悬浮菜单决定，**不再跳页**。
    //选择本身写进设置：退出界面、杀掉应用再进来仍停在同一页；
    //而各个弹窗（登录、建房、加房）都是一次性状态，重新进来是干净的。
    var mode by remember { mutableStateOf(AllSettings.multiplayerMode.getValue()) }

    BaseScreen(
        screenKey = NormalNavKey.Multiplayer,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (mode) {
                MultiplayerMode.TERRACOTTA -> {
                    AnimatedRow(
                        //底部留出悬浮菜单的高度，别让最后一行内容被盖住
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 64.dp),
                        isVisible = isVisible,
                        delayIncrement = 0 //同时进行
                    ) { scope ->
                        AnimatedItem(scope) { xOffset ->
                            TutorialMenu(
                                modifier = Modifier
                                    .weight(0.5f)
                                    .offset { IntOffset(x = -xOffset.roundToPx(), y = 0) }
                                    .padding(start = 12.dp)
                            )
                        }

                        AnimatedItem(scope) { xOffset ->
                            MainMenu(
                                modifier = Modifier
                                    .weight(0.5f)
                                    .offset { IntOffset(x = xOffset.roundToPx(), y = 0) }
                                    .padding(end = 12.dp),
                                eventViewModel = eventViewModel,
                                onShareLogs = {
                                    val logFile = PathManager.FILE_TERRACOTTA_LOG
                                    if (logFile.exists()) {
                                        shareFile(context, logFile)
                                    } else {
                                        eventViewModel.sendToast(androidText(R.string.terracotta_export_log_share_null))
                                    }
                                }
                            )
                        }
                    }
                }

                MultiplayerMode.PCL -> {
                    PclLinkInfo(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 64.dp)
                    )
                }

                MultiplayerMode.HONGSHI -> {
                    HongshiLinkSection(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 64.dp)
                    )
                }

                MultiplayerMode.FRP -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 64.dp)
                    ) {
                        FrpContent(isVisible = isVisible)
                    }
                }
            }

            //屏幕中下方的悬浮切换菜单
            MultiplayerModeSwitcher(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                mode = mode,
                onModeChange = {
                    mode = it
                    AllSettings.multiplayerMode.save(it)
                }
            )
        }
    }
}

private sealed interface MultiplayerOperation {
    data object None : MultiplayerOperation
    data object Notice : MultiplayerOperation
    /** 没有通知权限，提醒用户 */
    data object WarningNotification : MultiplayerOperation
}

@Composable
private fun MultiplayerOperation(
    operation: MultiplayerOperation,
    onChange: (MultiplayerOperation) -> Unit,
    onNoticeRead: () -> Unit,
    onNoticeRefused: () -> Unit,
    onNotificationHandled: () -> Unit = {}
) {
    when (operation) {
        is MultiplayerOperation.None -> {}
        is MultiplayerOperation.Notice -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_warning),
                text = stringResource(R.string.terracotta_status_uninitialized_desc),
                dismissByDialog = false,
                onDismiss = onNoticeRefused,
                onConfirm = onNoticeRead
            )
        }
        is MultiplayerOperation.WarningNotification -> {
            NotificationCheck(
                text = stringResource(R.string.notification_data_terracotta_message),
                onGranted = {
                    onChange(MultiplayerOperation.None)
                    onNotificationHandled()
                },
                onIgnore = {
                    onChange(MultiplayerOperation.None)
                    onNotificationHandled()
                },
                onDismiss = {
                    onChange(MultiplayerOperation.None)
                    onNotificationHandled()
                }
            )
        }
    }
}

/**
 * 主菜单：所有主要操作都在这里
 */
@Composable
private fun MainMenu(
    modifier: Modifier = Modifier,
    eventViewModel: EventViewModel,
    onShareLogs: () -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
//        //关于地区的警告
//        BackgroundCard(
//            modifier = Modifier.fillMaxWidth(),
//            colors = CardDefaults.cardColors().copy(
//                containerColor = MaterialTheme.colorScheme.secondaryContainer,
//                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
//            ),
//            shape = MaterialTheme.shapes.extraLarge
//        ) {
//            Text(
//                modifier = Modifier.padding(all = 16.dp),
//                text = stringResource(R.string.terracotta_warning_region),
//                style = MaterialTheme.typography.titleSmall
//            )
//        }

        //与游戏内联机页同步口径：房主/房客在游戏内操作，本页管启用与节点
        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text(
                modifier = Modifier.padding(16.dp),
                text = stringResource(R.string.terracotta_launcher_hint),
                style = MaterialTheme.typography.bodySmall
            )
        }

        //多人联机设置菜单
        SettingsCardColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            //启用多人联机（与游戏内「多人联机」页共用同一份开关 / 同意流程）
            TerracottaEnableCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Top
            )

            // 自定义服务器节点
            SwitchSettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Middle,
                unit = AllSettings.enableTerracottaNodes,
                title = stringResource(R.string.terracotta_custom_note_list),
                verticalAlignment = Alignment.CenterVertically,
                enabled = AllSettings.enableTerracotta.state,
                columnLayout = {
                    AnimatedVisibility(
                        visible = AllSettings.enableTerracotta.state && AllSettings.enableTerracottaNodes.state,
                    ) {
                        OwnOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = AllSettings.terracottaNodes.state,
                            onValueChange = { value ->
                                AllSettings.terracottaNodes.save(value)
                            },
                            label = {
                                Text(text = stringResource(R.string.terracotta_custom_note_list_hint))
                            },
                            textStyle = MaterialTheme.typography.labelMedium,
                            singleLine = true,
                            shape = MaterialTheme.shapes.large,
                        )
                    }
                }
            )

            val terracottaEnabled = AllSettings.enableTerracotta.state

            //分享联机核心日志
            SettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Middle,
                title = stringResource(R.string.terracotta_export_log_share),
                innerPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
                onClick = onShareLogs,
                enabled = terracottaEnabled
            )

            //关于 EasyTier
            SettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Bottom,
                title = stringResource(R.string.terracotta_easytier),
                innerPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
                onClick = {
                    eventViewModel.sendEvent(EventViewModel.Event.OpenLink(URL_EASYTIER))
                }
            )
        }
    }
}

/**
 * 「启用多人联机」开关 + 用户须知 / 通知权限流程。
 *
 * 启动器联机页与游戏内联机页（[com.movtery.zalithlauncher.ui.screens.game.multiplayer.InGameMultiplayerDialog]）
 * 共用这一份：任何入口开启多人联机都必须先读用户须知，不能因为换了个入口就绕过同意流程。
 *
 * @param position 卡片在一组设置卡片中的位置（外侧圆角 / 内侧小圆角）
 * @param onEnabled 用户走完「打开开关 → 读完用户须知 →（如需要）处理通知权限」之后的回调。
 *   游戏内联机页用它把「未启用」的提示卡换成真正的联机菜单；
 *   启动器联机页不需要额外动作（默认空实现）。
 */
@Composable
fun TerracottaEnableCard(
    modifier: Modifier = Modifier,
    position: CardPosition = CardPosition.Top,
    onEnabled: () -> Unit = {}
) {
    val context = LocalContext.current
    var operation by remember { mutableStateOf<MultiplayerOperation>(MultiplayerOperation.None) }

    MultiplayerOperation(
        operation = operation,
        onChange = { operation = it },
        onNoticeRead = {
            AllSettings.terracottaNoticeVer.save(Terracotta.TERRACOTTA_USER_NOTICE_VERSION)
            if (!NotificationManager.checkNotificationEnabled(context)) {
                //还没通知权限：等用户处理完（授权 / 忽略 / 关闭）再算启用完成
                operation = MultiplayerOperation.WarningNotification
            } else {
                operation = MultiplayerOperation.None
                onEnabled()
            }
        },
        onNoticeRefused = {
            AllSettings.enableTerracotta.save(false)
            operation = MultiplayerOperation.None
        },
        onNotificationHandled = {
            operation = MultiplayerOperation.None
            onEnabled()
        }
    )

    SwitchSettingsCard(
        modifier = modifier,
        position = position,
        unit = AllSettings.enableTerracotta,
        title = stringResource(R.string.terracotta_enable),
        verticalAlignment = Alignment.CenterVertically,
        onCheckedChange = { value ->
            if (value) {
                when {
                    AllSettings.terracottaNoticeVer.getValue() < Terracotta.TERRACOTTA_USER_NOTICE_VERSION -> {
                        //未阅读公告
                        operation = MultiplayerOperation.Notice
                    }
                    !NotificationManager.checkNotificationEnabled(context) -> {
                        operation = MultiplayerOperation.WarningNotification
                    }
                    else -> onEnabled()
                }
            }
        }
    )
}

/**
 * 教程Tab分区
 * @param text 板块标题字符串资源
 */
private data class TabItem(
    val text: Int
)

/**
 * 教程菜单
 */
@Composable
fun TutorialMenu(
    modifier: Modifier = Modifier
) {
    BackgroundCard(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 12.dp),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        val tabs = remember {
            listOf(
                TabItem(R.string.terracotta_confirm_title),
                TabItem(R.string.terracotta_tutorial_host_tab),
                TabItem(R.string.terracotta_tutorial_guest_tab)
            )
        }

        val pagerState = rememberPagerState(pageCount = { tabs.size })
        var selectedTabIndex by remember { mutableIntStateOf(0) }

        LaunchedEffect(selectedTabIndex) {
            pagerState.animateScrollToPage(selectedTabIndex)
        }

        //顶贴标签栏
        SecondaryTabRow(
            containerColor = influencedByBackgroundColor(
                color = cardTitleColor(),
                influencedAlpha = 0.5f * (AllSettings.launcherBackgroundOpacity.state.toFloat() / 100f)
            ),
            selectedTabIndex = selectedTabIndex
        ) {
            tabs.forEachIndexed { index, item ->
                Tab(
                    selected = index == selectedTabIndex,
                    onClick = {
                        selectedTabIndex = index
                    },
                    text = {
                        MarqueeText(text = stringResource(item.text))
                    }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            when(page) {
                0 -> {
                    //用户须知
                    SingleTitleColumn(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.terracotta_confirm_title),
                        text = {
                            BodyText(stringResource(R.string.terracotta_confirm_software))
                            BodyText(stringResource(R.string.terracotta_confirm_p2p))
                            BodyText(stringResource(R.string.terracotta_confirm_law))
                        }
                    )
                }
                1 -> {
                    //房主教程
                    DoubleTitleColumn(
                        modifier = Modifier.fillMaxSize(),
                        firstTitle = stringResource(R.string.terracotta_tutorial_host_tip),
                        firstText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_host_1))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_2))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_3))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_4))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_5))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_6))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_7))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_8))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_9))
                            BodyText(stringResource(R.string.terracotta_tutorial_host_10))
                        },
                        secondTitle = stringResource(R.string.terracotta_tutorial_note_title),
                        secondText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_note_1))
                            BodyText(stringResource(R.string.terracotta_tutorial_note_2))
                            BodyText(stringResource(R.string.terracotta_tutorial_note_3))
                        }
                    )
                }
                2 -> {
                    //房客教程
                    DoubleTitleColumn(
                        modifier = Modifier.fillMaxSize(),
                        firstTitle = stringResource(R.string.terracotta_tutorial_guest_tip),
                        firstText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_1))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_2))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_3))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_4))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_5))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_6))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_7))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_8))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_9))
                            BodyText(stringResource(R.string.terracotta_tutorial_guest_10))
                        },
                        secondTitle = stringResource(R.string.terracotta_tutorial_note_title),
                        secondText = {
                            BodyText(stringResource(R.string.terracotta_tutorial_note_1))
                            BodyText(stringResource(R.string.terracotta_tutorial_note_2))
                            BodyText(stringResource(R.string.terracotta_tutorial_note_3))
                        }
                    )
                }
            }
        }
    }
}

/**
 * 单标题文本Column，标题+正文的布局
 */
@Composable
private fun SingleTitleColumn(
    modifier: Modifier = Modifier,
    title: String,
    text: @Composable ColumnScope.() -> Unit,
    scrollState: ScrollState = rememberScrollState()
) {
    TitleTextLayout(
        modifier = modifier
            .verticalScrollWithBar(scrollState)
            .padding(all = 16.dp),
        title = title,
        text = text
    )
}

/**
 * 双标题文本Column，第一个标题+文本+第二个标题+文本
 */
@Composable
private fun DoubleTitleColumn(
    modifier: Modifier = Modifier,
    firstTitle: String,
    secondTitle: String,
    firstText: @Composable ColumnScope.() -> Unit,
    secondText: @Composable ColumnScope.() -> Unit,
    scrollState: ScrollState = rememberScrollState()
) {
    Column(
        modifier = modifier
            .verticalScrollWithBar(scrollState)
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TitleTextLayout(firstTitle, firstText)
        TitleTextLayout(secondTitle, secondText)
    }
}

@Composable
private fun TitleTextLayout(
    title: String,
    text: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            content = text
        )
    }
}

@Composable
private fun BodyText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.bodySmall
    )
}