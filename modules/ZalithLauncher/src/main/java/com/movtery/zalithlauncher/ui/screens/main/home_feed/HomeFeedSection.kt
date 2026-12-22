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

package com.movtery.zalithlauncher.ui.screens.main.home_feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.screens.main.custom_home.MarkdownBlock
import com.movtery.zalithlauncher.ui.screens.main.custom_home.MarkdownBlocksColumn
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** 每张来源卡片最多展示几条资讯：太多会把主页拉得很长 */
private const val ITEMS_PER_CARD = 3

/**
 * 一屏资讯内容的加载结果
 *
 * 预置卡片是「资讯条目列表」，自定义卡片是「Markdown 区块」，
 * 两者加载方式不同，但渲染前都需要一个「加载中 / 已完成」的区分。
 */
private sealed interface HomeFeedContent {
    data class Preset(val result: HomeFeedLoadResult) : HomeFeedContent
    data class Custom(val blocks: List<MarkdownBlock>, val failed: Boolean) : HomeFeedContent
}

/**
 * 主页「自定义主页」资讯区块
 *
 * 位置：主页世界区（最近游玩的 4 个世界）下方；开关与管理入口在「设置 → 基础设置 → 主页」。
 *
 * 设计要求（议题 #91）：
 * - **不阻塞主页**：区块自己异步加载，网络慢/断网时只显示占位，世界卡片照常可用；
 * - **降级可见**：请求失败用磁盘缓存（[HomeFeedRepository]），没有缓存时显示明确的
 *   加载失败文案，不再和「暂时没有内容」共用一句话（议题 #106 第 6 条）；
 * - **不频繁刷新**：仓库层有 30 分钟缓存有效期，同一次启动内内存缓存兜底。
 *
 * 用户导入的自定义卡片（[CustomHomeCard]）与预置资讯卡片混在一起，顺序由 [HomeFeedStore] 统一维护。
 */
@Composable
fun HomeFeedSection(
    modifier: Modifier = Modifier,
    /** 卡片大小比例（与卡片式主页的「卡片大小」设置共用，1f = 100%） */
    scale: Float = 1f,
    /** 自定义 Markdown 卡片里的按钮事件，接回主页原有的事件处理 */
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit = {},
) {
    //读这些设置项，保证在设置里改了开关 / 顺序 / 隐藏 / 导入 / 恢复默认后主页立刻反映
    val enabled = AllSettings.homeFeedEnabled.state
    val cardOrder = AllSettings.homeFeedCardOrder.state
    val hiddenCards = AllSettings.homeFeedHiddenCards.state
    val cardsInitialized = AllSettings.homeFeedCardsInitialized.state
    val customCards = AllSettings.homeCustomCards.state
    val entries = remember(enabled, cardOrder, hiddenCards, cardsInitialized, customCards) {
        HomeFeedStore.visibleEntries()
    }

    if (!enabled || entries.isEmpty()) return

    //null = 还在加载；有值（可能为空列表）= 已经有结果
    var contents by remember { mutableStateOf<Map<String, HomeFeedContent?>>(emptyMap()) }

    LaunchedEffect(entries) {
        contents = entries.associate { it.id to null }
        val loaded = coroutineScope {
            entries.map { entry ->
                async { entry.id to loadContent(entry) }
            }.awaitAll()
        }
        contents = loaded.toMap()
    }

    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp * scale)
    ) {
        entries.forEach { entry ->
            when (entry) {
                is HomeFeedEntry.Preset -> {
                    val result = (contents[entry.id] as? HomeFeedContent.Preset)?.result
                    HomeFeedSourceCard(
                        source = entry.source,
                        result = result,
                        scale = scale,
                        onItemClick = { item ->
                            if (item.url.isNotBlank()) {
                                //打开失败（没有浏览器 / 链接非法）不能崩溃，主页继续可用
                                runCatching { uriHandler.openUri(item.url) }
                            }
                        }
                    )
                }
                is HomeFeedEntry.Custom -> {
                    CustomHomeCardView(
                        card = entry.card,
                        content = contents[entry.id] as? HomeFeedContent.Custom,
                        scale = scale,
                        onEvent = onHomePageEvent
                    )
                }
            }
        }
    }
}

/** 加载一个条目的内容：预置走资讯仓库，自定义走卡片内容仓库 */
private suspend fun loadContent(entry: HomeFeedEntry): HomeFeedContent = when (entry) {
    is HomeFeedEntry.Preset -> HomeFeedContent.Preset(HomeFeedRepository.load(entry.source))
    is HomeFeedEntry.Custom -> {
        CustomHomeCardRepository.load(entry.card).fold(
            onSuccess = { blocks -> HomeFeedContent.Custom(blocks, failed = false) },
            onFailure = { HomeFeedContent.Custom(emptyList(), failed = true) }
        )
    }
}

/**
 * 用户导入的自定义卡片
 *
 * 内容是一份 Markdown 文档，用与自定义主页相同的解析 / 渲染链路
 * （[MarkdownBlocksColumn]），卡片 / 图片 / 按钮都支持；外壳沿用资讯卡片的单层背景 + 玻璃层，
 * 不和其它卡片割裂。
 */
@Composable
private fun CustomHomeCardView(
    card: CustomHomeCard,
    /** null = 加载中 */
    content: HomeFeedContent.Custom?,
    scale: Float,
    onEvent: (MarkdownBlock.Button.Event) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(cardColor())
            //动态玻璃与首页其它卡片走同一层，避免观感割裂
            .backgroundGlass(AllSettings.backgroundBlur.state, cardColor())
            .padding(
                horizontal = (14 * scale).dp,
                vertical = (12 * scale).dp
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp * scale)
    ) {
        //标题行：卡片名（本地文件的名字 / 链接的域名）
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp * scale)
        ) {
            Icon(
                modifier = Modifier.size((16 * scale).dp),
                painter = painterResource(
                    if (card.type == CustomHomeCardType.Url) R.drawable.ic_link
                    else R.drawable.ic_import_contacts_outlined
                ),
                contentDescription = null,
                tint = onCardColor()
            )
            Text(
                modifier = Modifier.weight(1f),
                text = card.title.ifBlank { stringResource(R.string.home_custom_card_untitled) },
                style = MaterialTheme.typography.titleSmall,
                color = onCardColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        when {
            content == null -> {
                Text(
                    text = stringResource(R.string.generic_loading),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content.blocks.isEmpty() -> {
                //失败（且没有缓存）与「确实没有内容」分开提示，避免用户以为卡片坏了
                Text(
                    text = stringResource(
                        if (content.failed) R.string.home_feed_load_failed
                        else R.string.home_custom_card_empty
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> {
                MarkdownBlocksColumn(
                    modifier = Modifier.fillMaxWidth(),
                    blocks = content.blocks,
                    onEvent = onEvent
                )
            }
        }
    }
}

/**
 * 单个来源的资讯卡片
 *
 * 视觉与实例卡片保持一致：单层背景 + 同样的圆角 / 玻璃层 / 内边距，
 * 不额外造一套卡片样式。
 */
@Composable
private fun HomeFeedSourceCard(
    source: HomeFeedSource,
    /** null = 加载中 */
    result: HomeFeedLoadResult?,
    scale: Float,
    onItemClick: (HomeFeedItem) -> Unit,
) {
    val visibleItems = result?.items?.take(ITEMS_PER_CARD).orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(cardColor())
            //动态玻璃与首页其它卡片走同一层，避免观感割裂
            .backgroundGlass(AllSettings.backgroundBlur.state, cardColor())
            .padding(
                horizontal = (14 * scale).dp,
                vertical = (12 * scale).dp
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp * scale)
    ) {
        //标题行：来源名 + 最新一条的日期
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp * scale)
        ) {
            Icon(
                modifier = Modifier.size((16 * scale).dp),
                painter = painterResource(R.drawable.ic_article_outlined),
                contentDescription = null,
                tint = onCardColor()
            )
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(source.titleRes),
                style = MaterialTheme.typography.titleSmall,
                color = onCardColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val date = visibleItems.firstOrNull()?.dateText
            if (!date.isNullOrBlank()) {
                Text(
                    text = date,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        when {
            result == null -> {
                //加载中：只占一条细进度条的位置，不闪烁、不阻塞其它内容
                Text(
                    text = stringResource(R.string.generic_loading),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            visibleItems.isEmpty() -> {
                //失败（且没有缓存）与「确实没有内容」分开提示，避免用户以为真的没资讯
                Text(
                    text = stringResource(
                        if (result.failed) R.string.home_feed_load_failed
                        else R.string.home_feed_empty
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> {
                visibleItems.forEach { item ->
                    HomeFeedItemRow(
                        item = item,
                        scale = scale,
                        onClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}

/** 一条资讯：左图右文，点整行跳来源 */
@Composable
private fun HomeFeedItemRow(
    item: HomeFeedItem,
    scale: Float,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp * scale),
        horizontalArrangement = Arrangement.spacedBy(10.dp * scale),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FeedItemImage(
            imageUrl = item.imageUrl,
            scale = scale
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelLarge,
                color = onCardColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (item.summary.isNotBlank()) {
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** 资讯缩略图；没有图 / 加载失败时给一个静态占位，不留空洞 */
@Composable
private fun FeedItemImage(
    imageUrl: String?,
    scale: Float,
) {
    val imageModifier = Modifier
        .width((96 * scale).dp)
        .height((60 * scale).dp)
        .clip(RoundedCornerShape((8 * scale).dp))

    if (imageUrl.isNullOrBlank()) {
        Box(
            modifier = imageModifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size((20 * scale).dp),
                painter = painterResource(R.drawable.ic_article_outlined),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        AsyncImage(
            modifier = imageModifier,
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    }
}
