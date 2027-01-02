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

package com.movtery.zalithlauncher.ui.screens.main

import android.content.Intent
import android.net.Uri
import android.widget.Toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.launcherDisplayTitle
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.screens.BackStackNavKey
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.theme.feativals.FestivalTitleText
import com.movtery.zalithlauncher.utils.festival.LocalFestivals
import kotlin.random.Random

/**
 * 顶部栏：标题在左，入口图标在右（ZL2 式单行布局，无居中胶囊容器）。
 *
 * - 左侧：标题（子页面时前面多一个返回键），占满剩余宽度、过长省略；
 * - 右侧：顺序为 返回游戏（游戏会话存活时）→ 主菜单 → AI → 多人联机 →
 *   下载 → 音乐 → 文件管理 → 设置，末尾是有任务且任务面板收起时的小圆环。
 *   选中入口展开文字，未选中只显示图标。
 *
 * 顶栏下方还会挂一条 [MusicMiniPlayer]，只在**不是音乐页**且**有当前曲目**时出现，
 * 单独占一行，不挤占上面这条 64dp 顶栏。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherTopBar(
    mainScreenKey: TitledNavKey?,
    inLauncherScreen: Boolean,
    taskRunning: Boolean,
    isTasksExpanded: Boolean,
    modifier: Modifier = Modifier,
    contentColor: Color,
    onScreenBack: () -> Unit,
    toMainScreen: () -> Unit,
    toSettingsScreen: () -> Unit,
    toDownloadScreen: () -> Unit,
    toMultiplayerScreen: () -> Unit,
    toMusic: () -> Unit,
    openFileManager: () -> Unit,
    toAIChat: () -> Unit,
    changeExpandedState: () -> Unit,
    //游戏（`:game` 进程）还在后台跑时，入口行最前面显示「返回游戏」。
    //默认值让旧调用方保持原样；MainScreen 传 [gameRunning] 与点击回调。
    gameRunning: Boolean = false,
    onReturnToGame: () -> Unit = {},
    //带默认值，调用方（MainScreen）保持原样即可；将来要全局关掉迷你条也只传一个 false
    showMusicMiniPlayer: Boolean = true,
) {
    val festivals = LocalFestivals.current
    val topBarContext = LocalContext.current

    val inMultiplayerScreen = mainScreenKey is NormalNavKey.Multiplayer
    val inDownloadScreen = mainScreenKey is NestedNavKey.Download
    val inSettingsScreen = mainScreenKey is NestedNavKey.Settings
    val inAIChatScreen = mainScreenKey is NormalNavKey.AIChat
    val inMusicScreen = mainScreenKey is NormalNavKey.Music

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Column(modifier = modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // ── 左侧：返回 + 标题 ───────────────────────────────────────
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!inLauncherScreen) {
                        IconButton(
                            modifier = Modifier.size(36.dp),
                            onClick = onScreenBack
                        ) {
                            Icon(
                                modifier = Modifier.size(22.dp),
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.generic_back)
                            )
                        }
                    }

                    val parentRes = mainScreenKey?.title
                    val childRes = (mainScreenKey as? BackStackNavKey<*>)?.currentKey?.title

                    Crossfade(
                        targetState = parentRes to childRes
                    ) { (parent, child) ->
                        val style = MaterialTheme.typography.titleMedium

                        if (parent == null) {
                            //小彩蛋：连点标题，次数随机（1–5 下），到数直接打开链接，不弹确认。
                            val context = LocalContext.current
                            var eggClicks by remember { mutableIntStateOf(0) }
                            var eggTarget by remember { mutableIntStateOf(Random.nextInt(1, 6)) }
                            Box(
                                modifier = Modifier.combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onLongClick = {
                                        val lines = listOf(
                                            "别戳了，标题也是有尊严的",
                                            "你发现了什么？什么都没有🌚",
                                            "再戳下去要收费了",
                                            "懂的都懂",
                                            "这都被你发现了"
                                        )
                                        Toast.makeText(context, lines.random(), Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    eggClicks++
                                    if (eggClicks >= eggTarget) {
                                        eggClicks = 0
                                        eggTarget = Random.nextInt(1, 6)
                                        //中文跳哔哩哔哩，其他语言跳 YouTube 官方 MV。懂的都懂🌚
                                        val eggUrl = if (
                                            context.resources.configuration.locales[0].language == "zh"
                                        ) {
                                            "https://b23.tv/2oxw9Rp"
                                        } else {
                                            "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
                                        }
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(eggUrl))
                                            )
                                        }
                                    }
                                }
                            ) {
                                if (festivals.isEmpty()) {
                                    Text(
                                        text = AllSettings.launcherDisplayTitle,
                                        style = style,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    FestivalTitleText(
                                        festivals = festivals,
                                        style = style,
                                        maxLines = 1
                                    )
                                }
                            }
                        } else {
                            AndroidStringText(
                                text = if (child != null) {
                                    androidText(parent, androidText(" - "), child)
                                } else {
                                    parent
                                },
                                style = style,
                                softWrap = false,
                                maxLines = 1
                            )
                        }
                    }
                }

                // ── 右侧：返回游戏 + 七个入口 + 任务圆环 ─────────────────────
                //维护者要求：「返回游戏」放在「主界面」入口旁边，并且任何页面都显示。
                ReturnToGameChip(
                    visible = gameRunning,
                    compact = LocalConfiguration.current.screenWidthDp < 720,
                    onClick = onReturnToGame
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 顺序：主菜单 → AI → 多人 → 下载 → 音乐 → 文件 → 设置
                    TopBarItem(
                        selected = inLauncherScreen,
                        painter = painterResource(R.drawable.ic_home_filled),
                        label = stringResource(R.string.generic_main_menu),
                        onClick = { if (!inLauncherScreen) toMainScreen() }
                    )
                    TopBarItem(
                        selected = inAIChatScreen,
                        painter = painterResource(R.drawable.ic_ai_filled),
                        label = stringResource(R.string.ai_title),
                        onClick = { if (!inAIChatScreen) toAIChat() },
                        onLongClick = {
                            Toast.makeText(topBarContext, "别戳了，AI 正在想了", Toast.LENGTH_SHORT).show()
                        }
                    )
                    TopBarItem(
                        selected = inMultiplayerScreen,
                        painter = painterResource(R.drawable.ic_group_filled),
                        label = stringResource(R.string.terracotta),
                        onClick = { if (!inMultiplayerScreen) toMultiplayerScreen() }
                    )
                    TopBarItem(
                        selected = inDownloadScreen,
                        painter = painterResource(R.drawable.ic_download_2_filled),
                        label = stringResource(R.string.generic_download),
                        onClick = { if (!inDownloadScreen) toDownloadScreen() }
                    )
                    TopBarItem(
                        selected = inMusicScreen,
                        painter = painterResource(R.drawable.ic_music_filled),
                        label = stringResource(R.string.music_title),
                        onClick = { if (!inMusicScreen) toMusic() }
                    )
                    TopBarItem(
                        selected = false,
                        painter = painterResource(R.drawable.ic_folder_filled),
                        label = stringResource(R.string.fm_activity_name),
                        onClick = openFileManager
                    )
                    TopBarItem(
                        selected = inSettingsScreen,
                        painter = painterResource(R.drawable.ic_settings_filled),
                        label = stringResource(R.string.generic_setting),
                        onClick = { if (!inSettingsScreen) toSettingsScreen() },
                        onLongClick = {
                            Toast.makeText(topBarContext, "设置里没有彩蛋，真的🌚", Toast.LENGTH_SHORT).show()
                        }
                    )

                    // 任务小圆环：有任务且面板收起时出现
                    AnimatedVisibility(visible = !(isTasksExpanded || taskRunning)) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = changeExpandedState)
                                .padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            }

            //顶栏下方一条「正在播放」（歌名 + 播放/暂停 + 切歌）。
            //条件判断放在这个组件内部（是否音乐页由顶栏自己知道），调用方 MainScreen 不用改。
            MusicMiniPlayer(
                visible = showMusicMiniPlayer && !inMusicScreen,
                onOpenMusic = toMusic,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * 入口行里的单个入口：未选中只显示图标，选中时展开文字。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TopBarItem(
    selected: Boolean,
    painter: Painter,
    label: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val horizontalPadding by animateDpAsState(
        targetValue = if (selected) 12.dp else 8.dp,
        label = "topBarItemPadding"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else Color.Transparent
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = horizontalPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painter,
            contentDescription = label
        )
        AnimatedVisibility(visible = selected) {
            Row {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 顶栏「主界面」入口旁的「返回游戏」。
 *
 * 游戏（`:game` 进程）只是退到了后台，并没有退出：点一下直接把它拉回前台
 * （`REORDER_TO_FRONT`），不会重新启动、不会丢进度。
 *
 * 放在「主界面」入口旁边，而不是启动器名字旁边；并且**任何页面都显示**
 * （下载、设置、音乐等页面同样可以一键回游戏）。
 * 窄屏（< 720dp）只显示图标，避免和入口行挤在一起。
 *
 * 点击行为由调用方负责：点的时候当场校验会话，失效就收起入口并 Toast 提示，
 * 绝不拉起没有启动参数的 `VMActivity` 空壳（以前点「返回游戏」闪退就是这么来的）。
 *
 * @param visible 游戏会话仍存活时显示
 * @param compact 窄屏模式：只显示手柄图标
 */
@Composable
private fun ReturnToGameChip(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                .height(40.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(R.drawable.ic_sports_esports_filled),
                contentDescription = stringResource(R.string.main_return_to_game),
                tint = MaterialTheme.colorScheme.primary
            )
            if (!compact) {
                Text(
                    text = stringResource(R.string.main_return_to_game),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}
