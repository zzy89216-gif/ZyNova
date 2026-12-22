/*
 * Provenance: original （原创新增）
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

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.ReorderState
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.reorderItem
import com.movtery.zalithlauncher.ui.components.rememberReorderState
import com.movtery.zalithlauncher.ui.screens.main.home_feed.CustomHomeCardStore
import com.movtery.zalithlauncher.ui.screens.main.home_feed.CustomHomeCardType
import com.movtery.zalithlauncher.ui.screens.main.home_feed.HomeFeedEntry
import com.movtery.zalithlauncher.ui.screens.main.home_feed.HomeFeedStore
import com.movtery.zalithlauncher.ui.theme.onCardColor
import kotlinx.coroutines.launch

/**
 * 导入卡片时允许选择的文件类型
 *
 * Markdown 文件在不同文件管理器里可能被识别成纯文本或二进制，这里都放行，
 * 真正的 Markdown 内容由主页解析器处理。
 */
private val HomeFeedImportMimeTypes = arrayOf(
    "text/*",
    "text/markdown",
    "text/x-markdown",
    "application/octet-stream"
)

/**
 * 「资讯卡片」管理区块（设置 → 基础设置 → 主页 → 主页管理全屏页里的内容）
 *
 * 支持：
 * - **导入**：从本地文件 / 链接导入一份 Markdown 内容，生成一张自定义卡片并排到最上方；
 * - **拖动排序**：长按左侧手柄上下拖，顺序持久化到 `homeFeedCardOrder`；
 * - **隐藏 / 显示**：开关只影响这一张卡片，之后还能再打开（`homeFeedHiddenCards`）；
 * - **删除 / 添加**：删除只是从主页移除，可以在下方「可添加的卡片」里加回来。
 *
 * 这里只负责区块内容本身，不自带 Dialog 外壳 / 固定高度 / 内部滚动，
 * 由 [HomePageManageScreen] 统一排版与滚动。
 */
@Composable
internal fun HomeFeedManageContent(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    //本地状态：拖动过程中只改这里，拖动结束才落盘（避免每帧写存储）
    var added by remember { mutableStateOf(HomeFeedStore.orderedEntries()) }
    var hidden by remember { mutableStateOf(AllSettings.homeFeedHiddenCards.state.toSet()) }
    var removed by remember { mutableStateOf(HomeFeedStore.removedEntries()) }

    //导入进行中：避免重复点按 / 重复弹文件选择
    var importing by remember { mutableStateOf(false) }

    //从链接导入
    var showImportUrlDialog by remember { mutableStateOf(false) }
    var importUrlValue by remember { mutableStateOf("") }
    var importUrlIsError by remember { mutableStateOf(false) }

    fun refreshLocalState() {
        added = HomeFeedStore.orderedEntries()
        hidden = AllSettings.homeFeedHiddenCards.state.toSet()
        removed = HomeFeedStore.removedEntries()
    }

    fun showImportResult(result: Result<Unit>, successRes: Int) {
        result.fold(
            onSuccess = {
                refreshLocalState()
                Toast.makeText(context, successRes, Toast.LENGTH_SHORT).show()
            },
            onFailure = { e ->
                Toast.makeText(
                    context,
                    context.getString(
                        R.string.home_custom_card_import_failed,
                        e.message ?: e.javaClass.simpleName
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    //从本地导入：选一个 Markdown 文件 → 生成一张卡片并置顶
    val localCardPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                val result = CustomHomeCardStore.importLocal(context, uri)
                importing = false
                showImportResult(result, R.string.home_custom_card_import_local_done)
            }
        }
    }

    //重新进入页面时按当前配置同步一次
    LaunchedEffect(Unit) {
        refreshLocalState()
    }

    val reorderState = rememberReorderState(
        onMove = { dragged, target ->
            val from = added.indexOfFirst { it.id == dragged }
            val to = added.indexOfFirst { it.id == target }
            if (from >= 0 && to >= 0 && from != to) {
                added = added.toMutableList().apply { add(to, removeAt(from)) }
            }
        },
        onEnd = {
            HomeFeedStore.saveOrder(added)
        }
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_feed_manage_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        //导入入口：从本地文件 / 从链接（导入成功后新卡片固定排在最上方）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ImportEntryRow(
                iconRes = R.drawable.ic_import_contacts_outlined,
                title = stringResource(R.string.home_custom_card_import_local_title),
                summary = stringResource(R.string.home_custom_card_import_local_summary),
                enabled = !importing,
                onClick = {
                    localCardPicker.launch(HomeFeedImportMimeTypes)
                }
            )
            ImportEntryRow(
                iconRes = R.drawable.ic_link,
                title = stringResource(R.string.home_custom_card_import_url_title),
                summary = stringResource(R.string.home_custom_card_import_url_summary),
                enabled = !importing,
                onClick = {
                    importUrlValue = ""
                    importUrlIsError = false
                    showImportUrlDialog = true
                }
            )
            Text(
                text = stringResource(R.string.home_custom_card_import_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            added.forEach { entry ->
                ManagedCardRow(
                    entry = entry,
                    hidden = entry.id in hidden,
                    reorderState = reorderState,
                    onHiddenChange = { isHidden ->
                        HomeFeedStore.setHidden(entry.id, isHidden)
                        hidden = AllSettings.homeFeedHiddenCards.state.toSet()
                    },
                    onRemove = {
                        HomeFeedStore.removeEntry(entry)
                        refreshLocalState()
                    }
                )
            }

            if (added.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_feed_manage_none_added),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (removed.isNotEmpty()) {
                Text(
                    modifier = Modifier.padding(top = 8.dp),
                    text = stringResource(R.string.home_feed_manage_available),
                    style = MaterialTheme.typography.labelLarge,
                    color = onCardColor()
                )
                removed.forEach { entry ->
                    RemovedCardRow(
                        entry = entry,
                        onAdd = {
                            HomeFeedStore.addEntry(entry)
                            refreshLocalState()
                        }
                    )
                }
            }
        }

        //底部操作：只保留「恢复默认」，不再需要弹窗的「完成」按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    HomeFeedStore.reset()
                    refreshLocalState()
                }
            ) {
                Text(text = stringResource(R.string.home_feed_manage_reset))
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }

    //从链接导入：先真的把内容拉一次，拉不到就不生成卡片
    if (showImportUrlDialog) {
        SimpleEditDialog(
            title = stringResource(R.string.home_custom_card_import_url_title),
            value = importUrlValue,
            onValueChange = {
                importUrlValue = it
                importUrlIsError = false
            },
            label = { Text(text = stringResource(R.string.home_custom_card_import_url_label)) },
            isError = importUrlIsError,
            supportingText = {
                if (importUrlIsError) {
                    Text(text = stringResource(R.string.home_custom_card_import_url_required))
                }
            },
            singleLine = true,
            onDismissRequest = { showImportUrlDialog = false },
            onConfirm = {
                val url = importUrlValue.trim()
                if (url.isEmpty()) {
                    importUrlIsError = true
                } else {
                    showImportUrlDialog = false
                    importing = true
                    scope.launch {
                        val result = CustomHomeCardStore.importUrl(context, url)
                        importing = false
                        showImportResult(result, R.string.home_custom_card_import_url_done)
                    }
                }
            }
        )
    }
}

/** 导入入口行：图标 + 标题 + 说明 + 箭头，点整行触发导入 */
@Composable
private fun ImportEntryRow(
    iconRes: Int,
    title: String,
    summary: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = onCardColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(R.drawable.ic_keyboard_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** 已添加的卡片：拖动排序 + 隐藏开关 + 删除 */
@Composable
private fun ManagedCardRow(
    entry: HomeFeedEntry,
    hidden: Boolean,
    reorderState: ReorderState,
    onHiddenChange: (Boolean) -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .reorderItem(key = entry.id, state = reorderState)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        //长按手柄拖动排序（与卡片式主页的拖动交互一致）
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(R.drawable.ic_drag_handle),
            contentDescription = stringResource(R.string.home_feed_manage_drag_hint),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Icon(
            modifier = Modifier
                .padding(start = 4.dp)
                .size(18.dp),
            painter = painterResource(entry.iconRes()),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            text = entry.title(),
            style = MaterialTheme.typography.labelLarge,
            color = onCardColor(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            modifier = Modifier.size(18.dp),
            painter = painterResource(
                if (hidden) R.drawable.ic_visibility_off_outlined
                else R.drawable.ic_visibility_outlined
            ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Switch(
            checked = !hidden,
            onCheckedChange = { visible -> onHiddenChange(!visible) }
        )
        IconButton(onClick = onRemove) {
            Icon(
                painter = painterResource(R.drawable.ic_delete_outlined),
                contentDescription = stringResource(R.string.home_feed_manage_remove),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

/** 已删除的卡片：一键加回主页 */
@Composable
private fun RemovedCardRow(
    entry: HomeFeedEntry,
    onAdd: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = entry.title(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        IconButton(onClick = onAdd) {
            Icon(
                painter = painterResource(R.drawable.ic_add_box_outlined),
                contentDescription = stringResource(R.string.home_feed_manage_add),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** 卡片标题：预置卡片用本地化名称，导入卡片用文件名 / 域名 */
@Composable
private fun HomeFeedEntry.title(): String = when (this) {
    is HomeFeedEntry.Preset -> stringResource(source.titleRes)
    is HomeFeedEntry.Custom -> card.title.ifBlank {
        stringResource(R.string.home_custom_card_untitled)
    }
}

/** 卡片图标：预置资讯 / 本地导入 / 链接导入 */
private fun HomeFeedEntry.iconRes(): Int = when (this) {
    is HomeFeedEntry.Preset -> R.drawable.ic_article_outlined
    is HomeFeedEntry.Custom -> when (card.type) {
        CustomHomeCardType.Local -> R.drawable.ic_import_contacts_outlined
        CustomHomeCardType.Url -> R.drawable.ic_link
    }
}
