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

package com.movtery.zalithlauncher.ui.screens.game.multiplayer

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.components.rememberDialogMaxHeight
import com.movtery.zalithlauncher.ui.components.GlassSurface
import com.movtery.zalithlauncher.ui.screens.content.FrpContent
import com.movtery.zalithlauncher.ui.screens.content.MultiplayerMode
import com.movtery.zalithlauncher.ui.screens.content.MultiplayerModeSwitcher
import com.movtery.zalithlauncher.ui.screens.content.TutorialMenu
import com.movtery.zalithlauncher.ui.screens.content.multiplayer.HongshiLinkSection
import com.movtery.zalithlauncher.ui.screens.content.multiplayer.PclLinkSection
import com.movtery.zalithlauncher.ui.screens.content.TerracottaEnableCard
import com.movtery.zalithlauncher.ui.theme.cardColor

/**
 * 游戏内「多人联机」独立页面（维护者需求 5）。
 *
 * 以前侧边栏的「多人联机」会把启动器进程排到前台、跨进程打开启动器的联机页，
 * 用户想回游戏还得在启动器里绕一圈；现在改成跟「音乐」一样：**在游戏内直接弹一个全屏页面**。
 *
 * 关键点：
 * - 用 [Dialog] 而不是往游戏画面里叠 Compose 层：Dialog 是**独立窗口**，触摸不会穿透到
 *   `ControlBoxLayout` / 虚拟鼠标层，不影响输入映射；返回键由 Dialog 自己处理，一步关闭回游戏。
 * - 页面里两种联机方式与启动器联机页完全一致（底部悬浮菜单）：陶瓦联机 / 樱花内网穿透。
 * - 陶瓦用 `:game` 进程内的 [TerracottaViewModel]（[TerracottaMenuSection]），
 *   樱花直接复用启动器联机页的 [FrpContent]（状态来自进程内的 `FrpManager`），没有第二份状态源。
 * - 关闭页面只销毁 UI：陶瓦核心 / VPN / 樱花隧道都还在 `:game` 进程里继续跑，
 *   重新打开页面不会重建联机状态，退出游戏前才会随进程结束。
 *
 * @param viewModel 游戏进程内的陶瓦联机 ViewModel（与游戏运行同生命周期）
 * @param onDismiss 关闭页面（返回键 / 顶栏关闭 / 陶瓦区块的关闭都走这里）
 * @param onShowToast 联机失败等提示的统一 Toast 出口
 */
@Composable
fun InGameMultiplayerDialog(
    viewModel: TerracottaViewModel,
    onDismiss: () -> Unit,
    onShowToast: (AndroidStringText, Int) -> Unit
) {
    //当前展示哪种联机方式：与启动器联机页共用同一个设置项，
    //退出页面 / 下次从侧边栏进来仍停在同一页
    var mode by remember { mutableStateOf(AllSettings.multiplayerMode.getValue()) }

    Dialog(
        //返回键 = 关闭页面 = 一步回到游戏
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            //全屏显示：联机页需要比系统默认对话框宽得多的空间
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        //字号与启动器联机页一致：不再额外放大 fontScale，
        //放大后卡片被挤出屏幕、按钮裁切（维护者真机反馈）。
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, density.fontScale)
        ) {
        GlassSurface(
            modifier = Modifier.fillMaxSize(),
            shape = RectangleShape,
            color = cardColor(influencedByBackground = false)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    //维护者要求：删掉顶部「多人联机」大标题，把空间全部让给内容。
                    //关闭按钮悬浮在右上角，不占布局高度。
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            //底部给悬浮切换菜单留出高度，别让最后一排内容被盖住
                            .padding(bottom = 76.dp)
                    ) {
                        when (mode) {
                            MultiplayerMode.TERRACOTTA -> TerracottaInGameContent(
                                viewModel = viewModel,
                                onClose = onDismiss,
                                onShowToast = onShowToast
                            )
                            MultiplayerMode.PCL -> PclLinkSection(
                                viewModel = viewModel,
                                onClose = onDismiss,
                                onShowToast = onShowToast,
                                modifier = Modifier.fillMaxSize()
                            )
                            MultiplayerMode.HONGSHI -> HongshiLinkSection(
                                modifier = Modifier.fillMaxSize()
                            )
                            MultiplayerMode.FRP -> FrpInGameContent()
                        }
                    }
                }

                //右上角悬浮关闭按钮（替代原来的顶部标题行）
                IconButton(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(44.dp),
                    onClick = onDismiss
                ) {
                    Icon(
                        modifier = Modifier.size(26.dp),
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.generic_close)
                    )
                }

                //屏幕中下方的悬浮切换菜单（与启动器联机页同一组件，两处交互保持一致）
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
    }
}

/**
 * 「陶瓦联机」区块。
 *
 * 未开启多人联机时先让用户在这里打开开关（复用启动器联机页的 [TerracottaEnableCard]，
 * 包括用户须知与通知权限流程）；开启后直接展示房主 / 房客菜单。
 */
@Composable
private fun TerracottaInGameContent(
    viewModel: TerracottaViewModel,
    onClose: () -> Unit,
    onShowToast: (AndroidStringText, Int) -> Unit
) {
    //本地记一份「启用已完成」状态：
    //用户打开开关后要先走完用户须知 /（必要时）通知权限流程，页面才切换到联机菜单。
    //如果直接按 AllSettings.enableTerracotta.state 切换，开关一保存就会把还没确认的须知弹窗顶掉。
    var enabled by remember { mutableStateOf(AllSettings.enableTerracotta.state) }

    if (!enabled) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(0.7f),
                text = stringResource(R.string.igmp_terracotta_disabled_hint),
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

    //维护者要求：游戏内陶瓦直接搬启动器主界面的那一套（左侧教程 + 右侧操作），
    //和樱花联机页保持同样的版式。
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        TutorialMenu(
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight()
                .padding(end = 6.dp)
        )
        TerracottaMenuSection(
            viewModel = viewModel,
            onClose = onClose,
            onShowToast = onShowToast,
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight()
                .padding(start = 6.dp)
        )
    }
}

/**
 * 「樱花内网穿透」区块，直接复用启动器联机页的内容。
 */
@Composable
private fun FrpInGameContent() {
    Column(modifier = Modifier.fillMaxSize()) {
        //游戏进程内的隧道跟随游戏进程：退出游戏前不用了就先停掉，避免留下无人托管的进程
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            text = stringResource(R.string.igmp_frp_process_hint),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            FrpContent(isVisible = true)
        }
    }
}
