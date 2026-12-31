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

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.home.HomeDataProvider
import com.movtery.zalithlauncher.game.home.HomeServer
import com.movtery.zalithlauncher.game.home.HomeWorld
import com.movtery.zalithlauncher.game.home.compareLastPlayed
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.HomeMaterialButton
import com.movtery.zalithlauncher.ui.components.SimpleTextInputField
import com.movtery.zalithlauncher.ui.components.rememberHomeButtonMaterial
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.SortByDropdownMenu
import com.movtery.zalithlauncher.ui.screens.content.elements.SortByEnum
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.ui.theme.onItemColor
import com.movtery.zalithlauncher.utils.formatDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 「全部世界」独立列表页（议题 #91 / #116）
 *
 * 从主页「最近游玩的 4 个世界」区块的第 5 张卡片进入，
 * 展示**全部实例下的全部本地世界与全部已保存服务器**（混排），并支持：
 * - 搜索（世界名 / 存档文件夹名 / 服务器名 / 服务器地址 / 实例名）
 * - 排序（最后游玩 / 名称，可切换升序降序；默认最后游玩倒序，世界用存档的
 *   最后游玩时间、服务器用最近一次从启动器加入的时间，两者混排，
 *   没时间的排在最后）
 * - 筛选（按游戏版本 / 按实例；服务器按其所属实例的游戏版本筛选，
 *   同一服务器在多个实例下各有一条，选哪条就用哪个版本加入）
 *
 * 世界行点击以其所属实例快速进入存档，服务器行点击以其所属实例快速加入，
 * 与卡片式主页的快捷进入走同一条通路。
 *
 * 卡片样式复用卡片式主页的世界条目（同样的卡片背景、玻璃层与文字层级），
 * 不另造一套视觉。
 */
@Composable
fun WorldListScreen(
    screenKey: TitledNavKey,
    currentKey: TitledNavKey?,
    onPlayWorld: (Version, String) -> Unit,
    onJoinServer: (Version, String) -> Unit,
) {
    BaseScreen(screenKey = screenKey, currentKey = currentKey) {
        WorldListContent(onPlayWorld = onPlayWorld, onJoinServer = onJoinServer)
    }
}

/** 列表里的一条：本地世界或已保存服务器，筛选 / 排序 / 搜索统一走这层 */
private sealed interface WorldListEntry {
    val instance: Version
    val name: String
    /** 筛选用游戏版本：世界取存档记录的版本，服务器取所属实例的版本 */
    val minecraftVersion: String?
    /** 最后游玩时间；服务器取最近一次从启动器加入的时间，无记录为 0 */
    val lastPlayedMillis: Long
    /** LazyColumn 的 key，必须全局唯一 */
    val key: String
    /** 搜索额外匹配的文本（存档文件夹名 / 服务器地址） */
    val searchExtra: String

    data class World(val world: HomeWorld) : WorldListEntry {
        override val instance: Version get() = world.instance
        override val name: String get() = world.name
        override val minecraftVersion: String? get() = world.save.levelMCVersion
        override val lastPlayedMillis: Long get() = world.lastPlayedMillis
        //存档目录名在实例内唯一，实例名 + 目录名全局唯一
        override val key: String
            get() = "world#" + world.instance.getVersionName() + "#" + world.save.saveFile.name
        override val searchExtra: String get() = world.save.saveFile.name
    }

    data class Server(
        val server: HomeServer,
        /** 同一实例下同名同地址的服务器可能有多条，用出现序号保证 key 唯一 */
        val occurrence: Int,
    ) : WorldListEntry {
        override val instance: Version get() = server.instance
        override val name: String
            get() = server.server.name.ifBlank { server.server.originIp }
        override val minecraftVersion: String?
            get() = server.instance.getVersionInfo()?.minecraftVersion
        override val lastPlayedMillis: Long get() = server.lastPlayedMillis
        override val key: String
            get() = "server#" + server.instance.getVersionName() + "#" +
                    server.server.originIp + "#" + server.server.name + "#" + occurrence
        override val searchExtra: String get() = server.server.originIp
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WorldListContent(
    onPlayWorld: (Version, String) -> Unit,
    onJoinServer: (Version, String) -> Unit,
) {
    var worlds by remember { mutableStateOf<List<HomeWorld>?>(null) }
    var servers by remember { mutableStateOf<List<HomeServer>?>(null) }

    //按需加载：只有真正进入这个页面才扫描实例、存档与服务器列表
    LaunchedEffect(Unit) {
        worlds = withContext(Dispatchers.IO) { HomeDataProvider.allWorlds() }
        servers = withContext(Dispatchers.IO) { HomeDataProvider.allServers() }
    }

    var search by remember { mutableStateOf("") }
    var sortByEnum by remember { mutableStateOf(SortByEnum.LastPlayed) }
    var isAscending by remember { mutableStateOf(false) }
    var instanceFilter by remember { mutableStateOf<String?>(null) }
    var versionFilter by remember { mutableStateOf<String?>(null) }

    val isLoading = worlds == null || servers == null

    val allEntries = remember(worlds, servers) {
        val entries = mutableListOf<WorldListEntry>()
        worlds.orEmpty().mapTo(entries) { WorldListEntry.World(it) }
        //同一实例下同名同地址的服务器可能重复添加，逐条编号保证列表 key 唯一
        val serverOccurrences = mutableMapOf<String, Int>()
        servers.orEmpty().mapTo(entries) { server ->
            val identity = server.instance.getVersionName() + "#" +
                    server.server.originIp + "#" + server.server.name
            val occurrence = serverOccurrences[identity] ?: 0
            serverOccurrences[identity] = occurrence + 1
            WorldListEntry.Server(server, occurrence)
        }
        entries
    }

    val instanceNames = remember(allEntries) {
        allEntries
            .map { it.instance.getVersionName() }
            .distinct()
            .sorted()
    }
    val versionNames = remember(allEntries) {
        allEntries
            .mapNotNull { it.minecraftVersion?.takeIf(String::isNotBlank) }
            .distinct()
            .sorted()
    }

    val filteredEntries = remember(
        allEntries, search, sortByEnum, isAscending, instanceFilter, versionFilter
    ) {
        allEntries
            .filter { entry ->
                val keyword = search.trim()
                val matchesSearch = keyword.isEmpty() ||
                        entry.name.contains(keyword, ignoreCase = true) ||
                        entry.searchExtra.contains(keyword, ignoreCase = true) ||
                        entry.instance.getVersionName().contains(keyword, ignoreCase = true)
                val matchesInstance = instanceFilter == null ||
                        entry.instance.getVersionName() == instanceFilter
                val matchesVersion = versionFilter == null ||
                        entry.minecraftVersion == versionFilter
                matchesSearch && matchesInstance && matchesVersion
            }
            .sortedWith { left, right ->
                when (sortByEnum) {
                    SortByEnum.Name -> {
                        val value = left.name.compareTo(right.name, ignoreCase = true)
                        if (isAscending) value else -value
                    }
                    //默认就是这一支（最后游玩倒序）：世界与服务器按各自的
                    //最后游玩 / 最近加入时间混排，没时间的排最后
                    else -> compareLastPlayed(
                        leftMillis = left.lastPlayedMillis,
                        leftName = left.name,
                        rightMillis = right.lastPlayedMillis,
                        rightName = right.name,
                        ascending = isAscending
                    )
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //搜索 + 排序
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                var expanded by remember { mutableStateOf(false) }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sort),
                        contentDescription = stringResource(R.string.sort_by)
                    )
                }
                SortByDropdownMenu(
                    expanded = expanded,
                    onClose = { expanded = false },
                    enums = listOf(SortByEnum.LastPlayed, SortByEnum.Name),
                    currentEnum = sortByEnum,
                    onEnumChanged = { sortByEnum = it },
                    isAscending = isAscending,
                    onToggleSortOrder = { isAscending = !isAscending }
                )
            }

            SimpleTextInputField(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp),
                value = search,
                onValueChange = { search = it },
                hint = {
                    Text(
                        text = stringResource(R.string.generic_search),
                        style = TextStyle(color = onItemColor()).copy(fontSize = 12.sp)
                    )
                },
                color = itemColor(),
                contentColor = onItemColor(),
                singleLine = true
            )
        }

        //筛选：实例 / 游戏版本
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            //两个筛选项均分宽度：实例名可能很长，靠 weight + 单行省略避免撑破一行
            Box(modifier = Modifier.weight(1f)) {
                FilterDropdown(
                    label = instanceFilter
                        ?: stringResource(R.string.world_list_all_instances),
                    options = instanceNames,
                    allLabel = stringResource(R.string.world_list_all_instances),
                    onSelected = { instanceFilter = it }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                FilterDropdown(
                    label = versionFilter
                        ?: stringResource(R.string.world_list_all_versions),
                    options = versionNames,
                    allLabel = stringResource(R.string.world_list_all_versions),
                    onSelected = { versionFilter = it }
                )
            }
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator()
                }
            }
            filteredEntries.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.world_list_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filteredEntries,
                        key = { entry -> entry.key }
                    ) { entry ->
                        WorldListRow(
                            entry = entry,
                            onClick = {
                                when (entry) {
                                    is WorldListEntry.World -> onPlayWorld(
                                        entry.world.instance,
                                        entry.world.save.saveFile.name
                                    )
                                    is WorldListEntry.Server -> onJoinServer(
                                        entry.server.instance,
                                        entry.server.server.originIp
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

/** 单个世界 / 服务器卡片：样式与主页条目一致，整行可点直接进入游戏 */
@Composable
private fun WorldListRow(
    entry: WorldListEntry,
    onClick: () -> Unit,
) {
    val material = rememberHomeButtonMaterial()
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(cardColor())
            .backgroundGlass(
                blur = com.movtery.zalithlauncher.setting.AllSettings.backgroundBlur.state,
                color = cardColor()
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleSmall,
                color = onCardColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    when (entry) {
                        is WorldListEntry.World -> {
                            append(entry.instance.getVersionName())
                            entry.minecraftVersion?.takeIf { it.isNotBlank() }?.let {
                                append(" · ").append(it)
                            }
                            val lastPlayed = entry.lastPlayedMillis
                            append(" · ")
                            append(
                                if (lastPlayed > 0L) {
                                    //本地时区的「最后游玩」，和存档管理页口径一致
                                    formatDate(lastPlayed, "yyyy-MM-dd HH:mm")
                                } else {
                                    context.getString(R.string.world_list_never_played)
                                }
                            )
                        }
                        is WorldListEntry.Server -> {
                            //明示这是服务器，并给出地址与所属实例 / 版本，
                            //同一服务器多条时靠实例名区分用哪个版本加入
                            append(context.getString(R.string.world_list_server_label))
                            append(" · ").append(entry.instance.getVersionName())
                            entry.minecraftVersion?.takeIf { it.isNotBlank() }?.let {
                                append(" · ").append(it)
                            }
                            append(" · ").append(entry.server.server.originIp)
                            //有最近加入记录时把时间写出来，混排顺序一眼能对上
                            val lastJoined = entry.lastPlayedMillis
                            if (lastJoined > 0L) {
                                append(" · ").append(
                                    formatDate(lastJoined, "yyyy-MM-dd HH:mm")
                                )
                            }
                        }
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        HomeMaterialButton(
            onClick = onClick,
            text = stringResource(
                when (entry) {
                    is WorldListEntry.World -> R.string.home_instance_launch
                    is WorldListEntry.Server -> R.string.world_list_join_server
                }
            ),
            material = material,
            shape = MaterialTheme.shapes.medium,
            minHeight = 32.dp,
            textStyle = MaterialTheme.typography.labelMedium,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

/** 筛选下拉：显示当前选中项，点开列出全部选项（第一项永远是「全部」） */
@Composable
private fun FilterDropdown(
    label: String,
    options: List<String>,
    allLabel: String,
    onSelected: (String?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(itemColor())
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = onItemColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                modifier = Modifier.size(16.dp),
                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                contentDescription = null,
                tint = onItemColor()
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = MaterialTheme.shapes.large
        ) {
            DropdownMenuItem(
                text = { Text(allLabel) },
                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
