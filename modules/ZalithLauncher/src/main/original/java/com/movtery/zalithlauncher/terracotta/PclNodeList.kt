/*
 * Provenance: original （原创新增）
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

package com.movtery.zalithlauncher.terracotta

import com.movtery.zalithlauncher.path.GLOBAL_CLIENT
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.safeBodyAsJson
import com.movtery.zalithlauncher.utils.string.isNotEmptyOrBlank
import io.ktor.client.request.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val TAG = "PclNodeList"

/**
 * PCL-CE 联机使用的公共 EasyTier 节点列表。
 *
 * PCL-CE 3.0 的 Scaffolding 联机对底层网络没有特殊要求，只要能连上同一批
 * EasyTier 公共中继即可；它自己从 EasyTier 的公共节点接口拉取：
 * `https://uptime.easytier.cn/api/nodes?page=1&per_page=50&is_active=true`
 * （字段见 PCL-CE `PublicNodeDto`：`success` / `data.items[{address, allow_relay, is_active}]`）。
 *
 * 这里复用同一接口，但只取 **is_active 且 allow_relay** 的 address；失败时回退到
 * EasyTier 官方公共节点（与 PCL-CE 内置 fallback 一致）。原生核 `libterracotta.so`
 * 自己还会再追加 4 个内置节点，所以这里的列表只是"额外节点"，不是唯一来源。
 *
 * ⚠️ 节点列表是第三方运营的服务（随时可能变更/下线），因此：
 * - 10 分钟内只拉一次，避免每次建房/加房都请求；
 * - 拉取失败不能阻断联机，直接使用 fallback；
 * - 用户显式配置的自定义节点优先（沿用联机页现有的「自定义 EasyTier 服务器节点」设置）。
 */
private const val NODE_LIST_URL =
    "https://uptime.easytier.cn/api/nodes?page=1&per_page=50&is_active=true"

/** 与 PCL-CE 内置 fallback 对齐；原生核还会追加自己的公共节点 */
private val FALLBACK_NODES = listOf(
    "tcp://public.easytier.top:11010",
    "tcp://public2.easytier.cn:54321",
    "https://etnode.zkitefly.eu.org/node1",
    "https://etnode.zkitefly.eu.org/node2"
)

@Serializable
private data class PclNodeResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("data") val data: PclNodeData? = null
)

@Serializable
private data class PclNodeData(
    @SerialName("items") val items: List<PclNodeItem?>? = null
)

@Serializable
private data class PclNodeItem(
    @SerialName("address") val address: String? = null,
    @SerialName("allow_relay") val allowRelay: Boolean = false,
    @SerialName("is_active") val isActive: Boolean = false
)

@Volatile
private var nodeList: List<String>? = null

/** 缓存写入时间（毫秒）；0 表示没有缓存 */
@Volatile
private var nodeListFetchedAt: Long = 0L

private const val NODE_CACHE_TTL_MS = 10 * 60 * 1000L

private val fetchMutex = Mutex()

private fun isCacheValid(): Boolean {
    val cached = nodeList ?: return false
    if (cached.isEmpty()) return false
    return System.currentTimeMillis() - nodeListFetchedAt < NODE_CACHE_TTL_MS
}

/**
 * 获取一次联机要用的 EasyTier 公共节点（URL 字符串列表）。
 *
 * 优先级：
 * 1. 用户在联机页显式配置的自定义节点（复用陶瓦联机的同一份设置）；
 * 2. PCL-CE 同款公共节点接口（is_active && allow_relay）；
 * 3. 内置 fallback（接口不可用时）。
 *
 * 本方法是挂起函数，内部切换到 IO 线程；调用方可在主线程协程中直接调用。
 */
suspend fun fetchPclNodes(): List<String> {
    if (isCacheValid()) return nodeList!!

    return fetchMutex.withLock {
        if (isCacheValid()) return nodeList!!

        if (AllSettings.enableTerracottaNodes.getValue()) {
            //用户显式指定了节点：与陶瓦联机保持一致，只使用自定义节点
            val url = AllSettings.terracottaNodes.getValue()
            if (url.isNotEmptyOrBlank()) {
                val tempList = listOf(url.trim())
                nodeList = tempList
                nodeListFetchedAt = System.currentTimeMillis()
                return tempList
            }
            //为空则继续走默认节点逻辑
        }

        val result = withContext(Dispatchers.IO) {
            fetchNodesFromRemote()
        }.ifEmpty { FALLBACK_NODES }

        nodeList = result
        nodeListFetchedAt = System.currentTimeMillis()
        result
    }
}

/**
 * 拉取 PCL-CE 公共节点；任何失败都返回空列表，由调用方回退到 fallback。
 */
private suspend fun fetchNodesFromRemote(): List<String> {
    return runCatching {
        val response = GLOBAL_CLIENT
            .get(NODE_LIST_URL)
            .safeBodyAsJson<PclNodeResponse?>()

        val items = response?.data?.items
        if (items.isNullOrEmpty()) {
            Logger.info(TAG, "No available PCL nodes found")
            emptyList()
        } else {
            items.asSequence()
                .mapNotNull { item ->
                    if (item == null) return@mapNotNull null
                    if (!item.isActive || !item.allowRelay) return@mapNotNull null

                    val address = item.address?.trim().orEmpty()
                    if (address.isEmpty() || !isValidNodeUrl(address)) return@mapNotNull null

                    address
                }
                .distinct()
                .toList()
        }
    }.onFailure {
        Logger.warning(TAG, "Failed to fetch PCL node list", it)
    }.getOrDefault(emptyList())
}

private fun isValidNodeUrl(address: String): Boolean {
    //PCL-CE 自己的 `_GetPublicNodeAsync()` 对 address 不做格式校验，直接交给 EasyTier；
    //这里只挡掉明显无效的值（空白 / 带空格），避免把坏地址塞给原生核。
    return address.isNotEmpty() && !address.any { it.isWhitespace() }
}
