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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.PlayerModelAnimation
import kotlinx.coroutines.delay
import com.movtery.zalithlauncher.ui.components.GlassSurface
import com.movtery.zalithlauncher.ui.components.PlayerSkinPreview
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragExclusion
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor

/**
 * 新版主界面右侧启动区（2026-12-26 全新重写，不套旧实现）。
 *
 * 排布按维护者给的参考图：人物模型居中完整显示，下方账号卡
 * （头像 + 用户名 + 账号类型），再下方一行是版本图标卡与版本卡
 * （版本号 + 摘要 + 右侧圆形启动按钮），版本设置小齿轮叠在
 * 版本图标右下角。玻璃与圆角用 ZyNova 自己的主题。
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
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val refreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()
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
    var versionMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PlayerSkinPreview(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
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

        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            color = itemColor(),
            contentColor = onItemColor(),
            shape = RoundedCornerShape(28.dp),
            onClick = toAccountManageScreen
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val current = account
                if (current != null) {
                    PlayerFace(account = current, avatarSize = 44.dp)
                } else {
                    Icon(
                        modifier = Modifier.size(44.dp),
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account?.username
                            ?: stringResource(R.string.account_add_new_account),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    account?.let {
                        Text(
                            text = getAccountTypeName(it),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.alpha(0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.actionMenuDragExclusion()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassSurface(
                    modifier = Modifier.size(72.dp),
                    color = itemColor(),
                    contentColor = onItemColor(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (refreshing) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            VersionIconImage(
                                version = version,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        version?.takeIf { !refreshing && it.isValid() }?.let {
                            IconButton(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(22.dp),
                                onClick = toVersionSettingsScreen
                            ) {
                                Icon(
                                    modifier = Modifier.size(15.dp),
                                    painter = painterResource(
                                        R.drawable.ic_settings_filled
                                    ),
                                    contentDescription = stringResource(
                                        R.string.versions_manage_settings
                                    )
                                )
                            }
                        }
                    }
                }

                GlassSurface(
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp),
                    color = itemColor(),
                    contentColor = onItemColor(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .combinedClickable(
                                role = Role.Button,
                                onClick = toVersionManageScreen,
                                onLongClick = {
                                    if (version != null) versionMenu = true
                                }
                            )
                            .padding(start = 14.dp, end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val current = version
                            Text(
                                text = current?.getVersionName()
                                    ?: stringResource(
                                        R.string.versions_manage_no_versions
                                    ),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            current?.takeIf { it.isValid() }?.let {
                                Text(
                                    text = it.getVersionSummary(),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.alpha(0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        FilledIconButton(
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            onClick = { onLaunchGame(null) }
                        ) {
                            Icon(
                                modifier = Modifier.size(28.dp),
                                painter = painterResource(
                                    R.drawable.ic_play_arrow_filled
                                ),
                                contentDescription = stringResource(
                                    R.string.main_launch_game
                                )
                            )
                        }
                    }
                }
            }

            DropdownMenu(
                expanded = versionMenu,
                onDismissRequest = { versionMenu = false },
                modifier = Modifier.width(260.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                versions.forEach { item ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CommonVersionInfoLayout(
                                    modifier = Modifier.weight(1f),
                                    version = item,
                                    iconSize = 28.dp
                                )
                                IconButton(
                                    onClick = {
                                        onLaunchGame(item)
                                        versionMenu = false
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
                            if (version != item) VersionsManager.saveVersion(item)
                            versionMenu = false
                        }
                    )
                }
            }
        }
    }
}
