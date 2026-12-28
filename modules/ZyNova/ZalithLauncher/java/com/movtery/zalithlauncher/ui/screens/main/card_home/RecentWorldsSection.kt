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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.home.HomeServer
import com.movtery.zalithlauncher.game.home.HomeWorld
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomeButtonMaterial
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor

/** 最近游玩条目：本地世界与服务器混排，按最后游玩时间倒序 */
sealed interface RecentEntry {
    val lastPlayedMillis: Long
    data class World(val world: HomeWorld) : RecentEntry {
        override val lastPlayedMillis get() = world.lastPlayedMillis
    }
    data class Server(val server: HomeServer) : RecentEntry {
        override val lastPlayedMillis get() = server.lastPlayedMillis
    }
}

/**
 * 主页顶部「最近游玩」：世界 + 服务器混排，**只显示一行**。
 * 手机一行 3 个、平板（宽 >= 600dp）一行 4 个，等宽均分，
 * 名称过长省略号截断，不换行不撑高（维护者要求）。
 * 「查看全部」移到标题行右侧，不占条目位置。
 */
@Composable
fun RecentWorldsSection(
    entries: List<RecentEntry>,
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.home_recent_worlds_title),
                style = MaterialTheme.typography.labelLarge,
                color = onCardColor()
            )
            Text(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onOpenWorldList)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                text = stringResource(R.string.home_recent_worlds_more),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val count = if (maxWidth >= 600.dp) 4 else 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp * scale)
            ) {
                entries.take(count).forEach { entry ->
                    when (entry) {
                        is RecentEntry.World -> HomeEntryChip(
                            title = entry.world.name,
                            subtitle = entry.world.instance.getVersionName(),
                            scale = scale,
                            reorderModifier = Modifier.weight(1f),
                            material = material,
                            fillWidth = true,
                            onClick = { onPlayWorld(entry.world.instance, entry.world.save.saveFile.name) }
                        )
                        is RecentEntry.Server -> HomeEntryChip(
                            title = entry.server.server.name.ifBlank { entry.server.server.originIp },
                            subtitle = entry.server.server.originIp,
                            scale = scale,
                            reorderModifier = Modifier.weight(1f),
                            material = material,
                            fillWidth = true,
                            onClick = { onJoinServer(entry.server.instance, entry.server.server.originIp) }
                        )
                    }
                }
            }
        }
    }
}
