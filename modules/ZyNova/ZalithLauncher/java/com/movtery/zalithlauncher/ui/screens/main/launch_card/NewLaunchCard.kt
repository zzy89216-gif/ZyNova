/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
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

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.PlayerSkinPreview
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragExclusion
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor

/**
 * 新版主界面启动卡片（设置 → 基础设置 → 主页 →「新版主界面」开启时，
 * 替换右侧操作菜单里的旧版启动区；旧版保持原样，见 LauncherScreen）。
 *
 * 布局参考上游 Zalith Launcher 2 的右侧启动区，只搬这一块：
 * 人物模型占上部，下方依次是账号卡、版本行与启动按钮，
 * 主界面其它部分（卡片主页、顶栏、背景等）一律不动。
 * 人物模型不用上游的 PetLib，复用 ZyNova 现有的皮肤预览
 * [PlayerSkinPreview]（与插件主页 `skin_preview` 同一实现），
 * 无皮肤时回退默认皮肤。
 *
 * 数据与动作全部接现有状态与入口，不新增启动路径：
 * - 账号：[AccountsManager.currentAccountFlow]，点账号卡进账号管理；
 * - 版本：[VersionsManager.currentVersion]，版本行单击进版本管理、
 *   长按下拉切换版本（下拉里也可直接启动某个版本，与旧版一致）；
 * - 启动：只调用 [onLaunchGame]（null = 当前版本），最终走
 *   `Launch.Game` 事件，未成年时间锁（allowLaunchUnderAgeRule）
 *   与「游戏在后台时点启动 = 返回游戏」都在那条链上，本卡片不绕过。
 */
@Composable
fun NewLaunchCard(
    modifier: Modifier = Modifier,
    onLaunchGame: (Version?) -> Unit,
    toAccountManageScreen: () -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()
    val reduceMotion = AllSettings.launcherReduceMotion.state

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //人物模型：占启动区上部，可拖动旋转（双击回正，见 skinview.js）。
        //模型区自行处理手势，声明为操作菜单长按拖拽的排除区，
        //避免旋转模型时把整块操作菜单拖走换边；换边仍可从账号卡等区域长按。
        //长按人物模型弹出设置面板（动画/皮肤外层/披风/自转/速度，
        //灵感来自 FCL 皮肤模型设置菜单，ZyNova 改为长按触发）；
        //短按、拖动、双击回正保持原有行为。
        //「减少动态效果」开启时强制静止且不自转，面板选择保留不丢。
        var showPlayerModelSettings by remember { mutableStateOf(false) }
        PlayerSkinPreview(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .actionMenuDragExclusion(),
            animation = if (reduceMotion) {
                null
            } else {
                AllSettings.playerModelAnimation.state.modelAnimation
            },
            autoRotate = !reduceMotion && AllSettings.playerModelAutoRotate.state,
            showCape = AllSettings.playerModelShowCape.state,
            outerLayerVisible = AllSettings.playerModelOuterLayer.state,
            animationSpeed = AllSettings.playerModelAnimationSpeed.state / 100f,
            autoRotateSpeed = AllSettings.playerModelRotateSpeed.state / 10f,
            tapSquash = AllSettings.playerModelTapSquash.state,
            onLongPress = { showPlayerModelSettings = true }
        )
        if (showPlayerModelSettings) {
            PlayerModelSettingsDialog(
                onDismiss = { showPlayerModelSettings = false }
            )
        }

        //账号卡：头像 + 用户名 + 账号类型，单击进账号管理
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = itemColor(),
            contentColor = onItemColor(),
            shape = MaterialTheme.shapes.small,
            onClick = toAccountManageScreen
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val currentAccount = account
                if (currentAccount != null) {
                    PlayerFace(
                        account = currentAccount,
                        avatarSize = 40.dp
                    )
                } else {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            modifier = Modifier.size(28.dp),
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account?.username
                            ?: stringResource(R.string.account_add_new_account),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (currentAccount != null) {
                        Text(
                            text = getAccountTypeName(currentAccount),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.alpha(0.7f)
                        )
                    }
                }
                Icon(
                    modifier = Modifier
                        .size(20.dp)
                        .alpha(0.6f),
                    painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                    contentDescription = null
                )
            }
        }

        //版本行：版本图标卡 + 版本名/摘要 + 版本设置 + 播放启动按钮。
        //单击进版本管理，长按下拉切换版本（与旧版启动区同一套行为）。
        var showList by remember { mutableStateOf(false) }
        var versionRowCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .actionMenuDragExclusion()
                .onGloballyPositioned { coordinates ->
                    versionRowCoordinates = coordinates
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(itemColor())
                    .combinedClickable(
                        role = Role.Button,
                        onClick = toVersionManageScreen,
                        onLongClick = {
                            if (version != null) showList = true
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                //版本图标卡
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                    .background(cardColor()),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp))
                    } else {
                        VersionIconImage(
                            version = version,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    val currentVersion = version
                    if (currentVersion == null) {
                        Text(
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                            text = stringResource(R.string.versions_manage_no_versions),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    } else {
                        Text(
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                            text = currentVersion.getVersionName(),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                        if (currentVersion.isValid()) {
                            Text(
                                modifier = Modifier
                                    .basicMarquee(iterations = Int.MAX_VALUE)
                                    .alpha(0.7f),
                                text = currentVersion.getVersionSummary(),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }

                //当前版本的设置入口（与旧版一致：有效版本才显示）
                version?.takeIf { !isRefreshing && it.isValid() }?.let {
                    IconButton(
                        modifier = Modifier.size(32.dp),
                        onClick = toVersionSettingsScreen
                    ) {
                        Icon(
                            modifier = Modifier.size(18.dp),
                            painter = painterResource(R.drawable.ic_settings_filled),
                            contentDescription = stringResource(
                                R.string.versions_manage_settings
                            )
                        )
                    }
                }

                //播放启动按钮：启动当前版本（与下方启动按钮同一入口）
                FilledIconButton(
                    modifier = Modifier.size(40.dp),
                    onClick = { onLaunchGame(null) }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play_arrow_filled),
                        contentDescription = stringResource(R.string.main_launch_game)
                    )
                }
            }

            //长按下拉切换版本：点条目切换为当前版本，
            //条目右侧播放按钮直接启动该版本（与旧版一致）
            val menuAnchorBounds = versionRowCoordinates?.boundsInParent()
            val menuAnchorX = menuAnchorBounds?.left ?: 0f
            val menuAnchorHeight = menuAnchorBounds?.height ?: 0f
            DropdownMenu(
                expanded = showList && versionRowCoordinates != null,
                onDismissRequest = { showList = false },
                modifier = Modifier.width(260.dp),
                offset = DpOffset(
                    x = with(LocalDensity.current) { menuAnchorX.toDp() },
                    y = with(LocalDensity.current) { (-menuAnchorHeight).toDp() } - 8.dp
                ),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                val versions by VersionsManager.versions.collectAsStateWithLifecycle()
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
                                        showList = false
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            R.drawable.ic_play_arrow_filled
                                        ),
                                        contentDescription = stringResource(
                                            R.string.main_launch_game
                                        ),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        onClick = {
                            if (version == version0) return@DropdownMenuItem
                            VersionsManager.saveVersion(version0)
                            showList = false
                        }
                    )
                }
            }
        }

        //启动按钮：与旧版同一入口（null = 当前版本；
        //游戏在后台时由启动链路转为「返回游戏」）
        ScalingActionButton(
            modifier = Modifier.fillMaxWidth(),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            onClick = { onLaunchGame(null) }
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.ic_play_arrow_filled),
                contentDescription = null
            )
            Spacer(Modifier.width(6.dp))
            MarqueeText(text = stringResource(R.string.main_launch_game))
        }
    }
}
