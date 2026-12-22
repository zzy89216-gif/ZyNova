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

import com.halilibo.richtext.commonmark.CommonMarkdownParseOptions
import com.halilibo.richtext.commonmark.CommonmarkAstNodeParser
import com.halilibo.richtext.markdown.node.AstNode
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.screens.main.custom_home.MarkdownBlock
import com.movtery.zalithlauncher.ui.screens.main.custom_home.parseMarkdownBlocks
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.fetchStringFromUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

private const val TAG = "CustomHomeCardRepo"

/**
 * 自定义卡片的内容加载器
 *
 * - 本地卡片：正文已经存进设置里，直接解析成 Markdown 区块；
 * - 链接卡片：内存缓存 → 磁盘缓存（30 分钟内直接用）→ 网络请求；网络失败时回退旧缓存，
 *   与旧版本「从网络加载」主页的缓存规则保持一致。
 *
 * 解析与网络请求都在 IO 线程，页面只消费 [Result]：失败不能让资讯区块整块消失，
 * 由卡片自己显示加载失败文案。
 */
object CustomHomeCardRepository {
    /** 缓存有效期：30 分钟内不重复请求，避免每次回主页都刷一遍 */
    private const val CACHE_TTL_MS = 30 * 60 * 1000L

    private val nodeParser = CommonmarkAstNodeParser(
        options = CommonMarkdownParseOptions.Default
    )

    private fun parseMarkdown(content: String): AstNode = nodeParser.parse(content)

    /** 内存缓存：同一次启动内反复进出主页不再读磁盘 / 联网 */
    private val memoryCache = mutableMapOf<String, String>()

    /**
     * 加载一张自定义卡片的内容
     *
     * @return 解析好的 Markdown 区块；链接卡片请求失败且有旧缓存时返回旧缓存内容
     */
    suspend fun load(card: CustomHomeCard): Result<List<MarkdownBlock>> = withContext(Dispatchers.IO) {
        runCatching {
            val content = when (card.type) {
                CustomHomeCardType.Local -> card.content
                CustomHomeCardType.Url -> loadRemote(card)
            }
            if (content.isBlank()) {
                emptyList()
            } else {
                parseMarkdownBlocks(content, ::parseMarkdown)
            }
        }
    }

    /**
     * 导入链接卡片前先拉一次内容
     *
     * 拉不到 / 内容为空就返回失败（[com.movtery.zalithlauncher.ui.screens.main.home_feed.CustomHomeCardStore.importUrl] 据此不生成卡片）。
     * 拉到的内容会写进缓存，主页第一次渲染直接命中。
     */
    suspend fun fetchForImport(cardId: String, url: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val content = fetchStringFromUrl(url)
            if (content.isBlank()) throw IOException("the response body is empty")
            writeCache(cardId, content)
            memoryCache[cardId] = content
        }
    }

    /** 链接卡片：缓存 / 网络 / 回退逻辑 */
    private suspend fun loadRemote(card: CustomHomeCard): String {
        val url = card.url.trim()
        if (url.isEmpty()) return ""

        memoryCache[card.id]?.let { return it }

        val cacheFile = cacheFile(card.id)
        val timeFile = cacheTimeFile(card.id)
        val cached = if (cacheFile.exists()) {
            runCatching { cacheFile.readText() }.getOrNull()
        } else {
            null
        }
        val cachedAt = runCatching { timeFile.takeIf { it.exists() }?.readText()?.toLongOrNull() }
            .getOrNull() ?: 0L
        if (cached != null && System.currentTimeMillis() - cachedAt <= CACHE_TTL_MS) {
            memoryCache[card.id] = cached
            return cached
        }

        return runCatching {
            val content = fetchStringFromUrl(url)
            if (content.isNotBlank()) {
                writeCache(card.id, content)
                memoryCache[card.id] = content
            }
            content
        }.getOrElse { e ->
            if (e is CancellationException) throw e
            Logger.warning(TAG, "Failed to retrieve the custom home card, falling back to the cache", e)
            cached ?: ""
        }
    }

    private fun writeCache(cardId: String, content: String) {
        runCatching {
            cacheFile(cardId).writeText(content)
            //同步记录当前的系统时间到时间标识文件
            cacheTimeFile(cardId).writeText(System.currentTimeMillis().toString())
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to cache the custom home card content", e)
        }
    }

    private fun cacheFile(cardId: String): File = File(PathManager.DIR_CACHE_HOME_PAGE, cardId)

    private fun cacheTimeFile(cardId: String): File =
        File(PathManager.DIR_CACHE_HOME_PAGE, "$cardId.time")

}
