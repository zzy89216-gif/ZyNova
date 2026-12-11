/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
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

package com.movtery.zalithlauncher.game.link.hongshi

import com.google.gson.JsonParser
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL

/**
 * 红石联机（Hongshi）节点 —— **实验性 / 待真机验证**。
 *
 * 官方节点列表：`GET https://hongshi.site/api/server/list`，返回一个 JSON 对象
 * （节点展示名 -> 中继域名），例如 `{"成都":"cd.hongshi.site"}`。
 * 列表里还会带一条 `help.hongshi.site` 的迁移提示，它不是可用节点，必须过滤掉。
 *
 * 每个节点用 TCP 连一次 [HongshiProtocol.CONTROL_PORT] 探测可用性与延迟；
 * 所有网络操作都在 IO 线程，调用方（Compose）不会因此阻塞。
 */
data class HongshiNode(
    /** 展示名（节点列表里的键，如「成都」）。 */
    val name: String,
    /** 中继域名（如 `cd.hongshi.site`）。 */
    val address: String,
    /** 探测时 TCP 端口是否可连。 */
    val reachable: Boolean = false,
    /** 探测延迟（毫秒），不可达时为 null。 */
    val latencyMs: Long? = null
)

object HongshiNodes {
    private const val TAG = "HongshiNodes"

    /** 节点列表内存缓存时长：短，只为了避免切换模式时重复请求。 */
    private const val CACHE_TTL_MS = 60_000L
    private const val PROBE_TIMEOUT_MS = 1500
    private const val CONNECT_TIMEOUT_MS = 6000
    private const val READ_TIMEOUT_MS = 8000

    /** 不是节点、只是服务端放在列表里的迁移提示。 */
    private const val MIGRATION_NOTICE_HOST = "help.hongshi.site"

    @Volatile
    private var cache: Pair<Long, List<HongshiNode>>? = null

    /**
     * 拉取节点列表并逐个探测。
     *
     * @param forceRefresh 忽略内存缓存（用户点「刷新」时传 true）。
     */
    suspend fun load(forceRefresh: Boolean = false): List<HongshiNode> {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            cache?.let { (fetchedAt, nodes) ->
                if (now - fetchedAt < CACHE_TTL_MS) return nodes
            }
        }
        return withContext(Dispatchers.IO) {
            val raw = httpGet(HongshiProtocol.NODE_LIST_URL)
            val candidates = parseNodeList(raw).map { (name, address) -> name to address }
            if (candidates.isEmpty()) throw IOException("节点列表为空")
            val nodes = coroutineScope {
                candidates.map { (name, address) ->
                    async(Dispatchers.IO) { probe(name, address) }
                }.awaitAll()
            }.sortedWith(compareBy({ !it.reachable }, { it.latencyMs ?: Long.MAX_VALUE }, { it.name }))
            cache = System.currentTimeMillis() to nodes
            nodes
        }
    }

    /**
     * 解析官方节点列表 JSON。
     *
     * 纯函数，便于单测：过滤迁移提示、过滤非法域名，名字为空时退回用域名当展示名。
     */
    fun parseNodeList(json: String): List<Pair<String, String>> {
        val root = runCatching { JsonParser.parseString(json) }.getOrNull()
        if (root == null || !root.isJsonObject) return emptyList()
        return root.asJsonObject.entrySet().mapNotNull { (rawName, element) ->
            val address = runCatching { element.asString }.getOrNull()?.trim() ?: return@mapNotNull null
            if (address.isEmpty()) return@mapNotNull null
            if (address.equals(MIGRATION_NOTICE_HOST, ignoreCase = true)) return@mapNotNull null
            if (!HongshiProtocol.isValidHost(address)) return@mapNotNull null
            val name = rawName.trim().ifEmpty { address }
            name to address
        }
    }

    /** TCP 探测节点控制端口，返回带延迟的节点信息；连接失败按不可达返回。 */
    private fun probe(name: String, address: String): HongshiNode {
        val started = System.nanoTime()
        return try {
            Socket().use { socket ->
                socket.tcpNoDelay = true
                socket.connect(InetSocketAddress(address, HongshiProtocol.CONTROL_PORT), PROBE_TIMEOUT_MS)
            }
            val latency = (System.nanoTime() - started) / 1_000_000
            HongshiNode(name = name, address = address, reachable = true, latencyMs = latency)
        } catch (e: Exception) {
            Logger.info(TAG, "节点 $name($address) 探测失败：${e.message}")
            HongshiNode(name = name, address = address)
        }
    }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "ZyNova-Launcher-Hongshi")
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("节点列表接口返回 HTTP $code")
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (e: IOException) {
            Logger.warning(TAG, "节点列表请求失败：${e.message}")
            throw e
        } finally {
            connection.disconnect()
        }
    }
}
