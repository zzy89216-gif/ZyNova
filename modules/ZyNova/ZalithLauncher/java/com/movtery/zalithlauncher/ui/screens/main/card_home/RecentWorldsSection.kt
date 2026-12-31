/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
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

package com.movtery.zalithlauncher.ui.screens.main.card_home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.home.HomeRecentEntry
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomeButtonMaterial
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor

/**
 * 主页顶部的「最近游玩」一行（世界与服务器混排，手机3个平板4个）
 *
 * - 数据由 `CardHomePage` 从已加载的实例世界数据聚合（多实例、按最后游玩时间倒序），
 *   这里只负责展示，不自己扫描文件系统；
 * - 标题右侧「更多」点进全部世界列表页；
 * - 视觉复用实例卡片：同样的单层背景 + 玻璃层 + 世界条目 chip（[HomeEntryChip]），不另造一套。
 *
 * 没有世界时整个区块不显示（由调用方判断列表是否为空）。
 */
@Composable
fun RecentWorldsSection(
    entries: List<HomeRecentEntry>,
    scale: Float,
    material: HomeButtonMaterial,
    onPlayWorld: (Version, String) -> Unit,
    onJoinServer: (Version, String) -> Unit,
    onOpenWorldList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(cardColor())
            .backgroundGlass(AllSettings.backgroundBlur.state, cardColor())
            .padding(horizontal = (14 * scale).dp, vertical = (12 * scale).dp),
        verticalArrangement = Arrangement.spacedBy(8.dp * scale)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.home_recent_worlds_title),
                style = MaterialTheme.typography.labelLarge,
                color = onCardColor(),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.home_recent_worlds_more),
                style = MaterialTheme.typography.labelLarge,
                color = onCardColor(),
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onOpenWorldList() }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        //一行混排：手机3个、平板4个由调用方按宽度截好，这里等宽排满一行
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp * scale)
        ) {
            entries.forEach { entry ->
                Box(modifier = Modifier.weight(1f)) {
                    when (entry) {
                        is HomeRecentEntry.World -> HomeEntryChip(
                            title = entry.world.name,
                            subtitle = entry.world.instance.getVersionName(),
                            scale = scale,
                            reorderModifier = Modifier.fillMaxWidth(),
                            material = material,
                            onClick = {
                                onPlayWorld(entry.world.instance, entry.world.save.saveFile.name)
                            }
                        )
                        is HomeRecentEntry.Server -> HomeEntryChip(
                            title = entry.server.server.name,
                            subtitle = entry.server.instance.getVersionName(),
                            scale = scale,
                            reorderModifier = Modifier.fillMaxWidth(),
                            material = material,
                            onClick = {
                                onJoinServer(entry.server.instance, entry.server.server.originIp)
                            }
                        )
                    }
                }
            }
        }
    }
}
