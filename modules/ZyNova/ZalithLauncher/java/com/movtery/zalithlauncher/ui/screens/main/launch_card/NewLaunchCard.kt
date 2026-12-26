/*
 * Provenance: ZyNova （原创新增，界面结构移植自上游）
 * Source: launch-area UI structure ported from ZalithLauncher2
 * upstream LauncherScreen (ActionMenuContent / AccountAvatarRow /
 * VersionsContent / VersionListMenu), adapted to ZyNova: the pet
 * model area uses ZyNova's PlayerSkinPreview (animations, long-press
 * settings, easter eggs), cards use ZyNova's glass BackgroundCard
 * and theme corner radius, and upstream guide/drag anchors are
 * dropped. Launch behaviour is unchanged.
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 ZyNova Contributors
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

package com.movtery.zalithlauncher.ui.screens.main.launch_card

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.PlayerModelAnimation
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.CutoutBox
import com.movtery.zalithlauncher.ui.components.PlayerSkinPreview
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragExclusion
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.rememberSettingsCardShape
import com.movtery.zalithlauncher.ui.theme.cardColor
import kotlinx.coroutines.delay

/**
 * 新版主界面右侧启动区：人物模型 + 账号卡 + 版本卡 + 圆形启动按钮。
 *
 * 界面结构直接移植 Zalith Launcher 2 上游 LauncherScreen 的
 * ActionMenuContent（ConstraintLayout 人物区占满上部、底部卡片组
 * 2dp 间距、账号卡上圆角、版本行下圆角、版本图标卡带齿轮缺口、
 * 版本名/摘要跑马灯、长按版本区弹出版本选择菜单、圆形缩放启动
 * 按钮），做 ZyNova 适配：
 * - 人物区用 ZyNova 自己的 [PlayerSkinPreview]（动画预设、长按
 *   设置面板、彩蛋、隐藏动画解锁），不用上游 PetLib；
 * - 卡片用 ZyNova 玻璃 [BackgroundCard]，圆角走主题
 *   [rememberSettingsCardShape]（同步自己的圆角设置）；
 * - 上游的新手引导锚点与拖拽停泊不搬（ZyNova 启动区固定右侧）。
 *
 * 启动按钮只换外观：点击仍调用 [onLaunchGame]（null = 当前版本），
 * 走原有已修复的启动链路（年龄门禁、后台返回游戏、渲染器
 * 版本与设备双门控回退、异常转错误提示），本文件不新增启动路径。
 */
@Composable
fun NewLaunchCard(
    modifier: Modifier = Modifier,
    onLaunchGame: (Version?) -> Unit,
    toAccountManageScreen: () -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit
) {
    val reduceMotion = AllSettings.launcherReduceMotion.state
    var modelSettings by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val unlockedText = stringResource(R.string.player_model_hidden_unlocked)

    //彩蛋：「邦友的酒」在主界面连续播放满 1 分钟，解锁隐藏动画。
    //切走动画/开减少动态效果/离开主界面都会取消计时，不碰启动路径。
    val currentAnimation = AllSettings.playerModelAnimation.state
    val hiddenUnlocked = AllSettings.playerModelHiddenUnlocked.state
    LaunchedEffect(currentAnimation, reduceMotion, hiddenUnlocked) {
        if (currentAnimation == PlayerModelAnimation.FriendWine &&
            !reduceMotion && !hiddenUnlocked
        ) {
            delay(60_000)
            AllSettings.playerModelHiddenUnlocked.save(true)
            Toast.makeText(context, unlockedText, Toast.LENGTH_LONG).show()
        }
    }

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .padding(bottom = 10.dp)
    ) {
        val (versionLayout, petModel) = createRefs()

        PlayerSkinPreview(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(petModel) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(anchor = versionLayout.top)
                    height = Dimension.fillToConstraints
                }
                .actionMenuDragExclusion(),
            animation = if (reduceMotion) null
            else AllSettings.playerModelAnimation.state.modelAnimation,
            autoRotate = !reduceMotion && AllSettings.playerModelAutoRotate.state,
            showCape = AllSettings.playerModelShowCape.state,
            outerLayerVisible = AllSettings.playerModelOuterLayer.state,
            animationSpeed = AllSettings.playerModelAnimationSpeed.state / 100f,
            autoRotateSpeed = AllSettings.playerModelRotateSpeed.state / 10f,
            tapSquash = AllSettings.playerModelTapSquash.state,
            modelSound = !reduceMotion && AllSettings.playerModelSound.state,
            cameraDistance = 42,
            onLongPress = { modelSettings = true }
        )
        if (modelSettings) {
            PlayerModelSettingsDialog(onDismiss = { modelSettings = false })
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(versionLayout) {
                    bottom.linkTo(anchor = parent.bottom)
                },
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val accShape = rememberSettingsCardShape(CardPosition.Top)
            val bottomShape = rememberSettingsCardShape(CardPosition.Bottom)

            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                shape = accShape,
                onClick = toAccountManageScreen,
            ) {
                AccountAvatarRow(
                    modifier = Modifier.fillMaxWidth(),
                    avatarSize = 38.dp,
                    placeholderSize = 34.dp,
                    textSpacer = 0.dp,
                )
            }

            val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()
            val version0 by VersionsManager.currentVersion.collectAsStateWithLifecycle()
            val version = version0

            // 版本行彻底重写（28.8.8）：此前三版（IntrinsicSize、
            // 定高 Row、内容定高）真机右侧整块仍空白，说明问题在
            // BackgroundCard 的 ColumnScope 内容层 / 跑马灯 / 缩放
            // 按钮 / 菜单占位这一组嵌套里，继续猜单点没有意义。
            // 本版把可疑层全部去掉：版本行只用定高 Row + 定宽/定高
            // Box（clip + background）+ 普通 Text + 定尺寸圆形
            // Box 启动按钮；不用 BackgroundCard、不用 basicMarquee、
            // 不用 ScalingIconButton、DropdownMenu 不进布局行、
            // 内容层不用 fillMaxHeight/fillMaxSize。每一层尺寸都
            // 显式写死，版本名、长按选版本、启动按钮无处可塌。
            Row(
                modifier = Modifier
                    .height(72.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isRefreshing) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
                            .clip(bottomShape)
                            .background(cardColor()),
                        contentAlignment = Alignment.Center
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                        )
                    }
                } else {
                    // 版本图标（定宽定高，点击进版本设置）
                    if (version != null) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(72.dp)
                                .clip(rememberSettingsCardShape(CardPosition.BottomStart))
                                .background(cardColor())
                                .clickable(onClick = toVersionSettingsScreen),
                            contentAlignment = Alignment.Center
                        ) {
                            CutoutBox(
                                modifier = Modifier.size(38.dp),
                                cutoutRadius = 20.dp,
                                overlayAlignment = Alignment.BottomEnd,
                                overlay = {
                                    Icon(
                                        modifier = Modifier.size(16.dp),
                                        painter = painterResource(R.drawable.ic_settings_filled),
                                        contentDescription = stringResource(R.string.versions_manage_settings)
                                    )
                                }
                            ) {
                                VersionIconImage(
                                    modifier = Modifier.size(38.dp),
                                    version = version,
                                )
                            }
                        }
                    }

                    // 版本名 + 长按选版本 + 圆形启动按钮
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
                            .clip(
                                if (version == null) bottomShape
                                else rememberSettingsCardShape(CardPosition.BottomEnd)
                            )
                            .background(cardColor())
                    ) {
                        VersionsContent(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp),
                            version = version,
                            onLaunchGame = onLaunchGame,
                            toVersionManageScreen = toVersionManageScreen,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountAvatarRow(
    modifier: Modifier = Modifier,
    avatarSize: Dp = 48.dp,
    placeholderSize: Dp = 40.dp,
    textSpacer: Dp = 4.dp,
    refreshKey: Any? = null,
) {
    val account0 by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val account = account0

    Row(
        modifier = modifier.padding(all = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (account != null) {
            PlayerFace(
                modifier = Modifier.padding(horizontal = 4.dp),
                account = account,
                avatarSize = avatarSize,
                refreshKey = refreshKey
            )
        } else {
            Icon(
                modifier = Modifier
                    .padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                    .size(placeholderSize),
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null
            )
        }

        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(textSpacer)
        ) {
            Text(
                text = account?.username ?: stringResource(R.string.account_add_new_account),
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall
            )
            if (account != null) {
                Text(
                    text = getAccountTypeName(account),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun VersionListMenu(
    show: Boolean,
    versions: List<Version>,
    menuAnchor: LayoutCoordinates?,
    version: Version?,
    onLaunchGame: (Version?) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val menuAnchorBounds = menuAnchor?.boundsInParent()
    val menuAnchorX = menuAnchorBounds?.left ?: 0f
    val menuAnchorHeight = menuAnchorBounds?.height ?: 0f

    DropdownMenu(
        expanded = show && menuAnchor != null && versions.isNotEmpty(),
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(260.dp),
        offset = DpOffset(
            x = with(LocalDensity.current) { menuAnchorX.toDp() },
            y = with(LocalDensity.current) { (-menuAnchorHeight).toDp() } - 8.dp
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        versions.forEach { version0 ->
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CommonVersionInfoLayout(
                            modifier = Modifier.weight(1f),
                            version = version0,
                            iconSize = 28.dp
                        )
                        IconButton(
                            onClick = {
                                onLaunchGame(version0)
                                onDismissRequest()
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_play_arrow_filled),
                                contentDescription = stringResource(R.string.main_launch_game),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                onClick = {
                    if (version == version0) return@DropdownMenuItem
                    VersionsManager.saveVersion(version0)
                    onDismissRequest()
                }
            )
        }
    }
}

/**
 * 版本名 / 摘要 / 长按选版本 / 圆形启动按钮。
 *
 * 28.8.8 彻底重写：只用定高 Row、weight 文字列、普通 Text
 * （单行省略，不用 basicMarquee）、定尺寸圆形 Box 启动按钮
 * （不用 Button / graphicsLayer 缩放）。版本选择菜单是弹窗，
 * 放在布局行之外，不参与 Row 测量。启动仍走 [onLaunchGame]
 * 原链路（null = 当前版本）。
 */
@Composable
private fun VersionsContent(
    version: Version?,
    onLaunchGame: (Version?) -> Unit,
    toVersionManageScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showList by remember { mutableStateOf(false) }
    var versionManagerRow by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()

    Box(modifier = modifier) {
        if (version != null) {
            VersionListMenu(
                show = showList,
                versions = versions,
                menuAnchor = versionManagerRow,
                version = version,
                onLaunchGame = onLaunchGame,
                onDismissRequest = { showList = false },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (version == null) {
                Text(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = toVersionManageScreen)
                        .padding(vertical = 12.dp),
                    text = stringResource(R.string.versions_manage_no_versions),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right_rounded),
                    contentDescription = stringResource(R.string.versions_manage_install_new),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            } else {
                // 版本名称/描述：点按进版本管理，长按弹出版本选择
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .combinedClickable(
                            role = Role.Button,
                            onClick = toVersionManageScreen,
                            onLongClick = { showList = versions.isNotEmpty() },
                        )
                        .padding(horizontal = 4.dp, vertical = 10.dp)
                        .onGloballyPositioned { coordinates ->
                            versionManagerRow = coordinates
                        },
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = version.getVersionName(),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (version.isValid()) {
                        Text(
                            text = version.getVersionSummary(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // 启动游戏按钮：定尺寸圆形，恒显示
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(role = Role.Button) { onLaunchGame(null) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(28.dp),
                        painter = painterResource(R.drawable.ic_play_arrow_filled),
                        contentDescription = stringResource(R.string.main_launch_game),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}
