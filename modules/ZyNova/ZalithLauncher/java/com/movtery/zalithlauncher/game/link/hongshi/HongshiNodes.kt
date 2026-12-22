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
 * 每个节点依次尝试 [HongshiProtocol.CONTROL_PORTS] 里的控制端口，探测可用性与延迟；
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
    val latencyMs: Long? = null,
    /** 域名被代理/VPN 解析成 fake-IP（198.18.0.0/15）——这种网络下裸 TCP 隧道连不上。 */
    val fakeIp: Boolean = false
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
        val fakeIp = HongshiDns.isFakeIp(address)
        val realIp = HongshiDns.resolveRealIp(address)
        for (port in HongshiProtocol.CONTROL_PORTS) {
            try {
                Socket().use { socket ->
                    socket.tcpNoDelay = true
                    socket.connect(
                        InetSocketAddress(realIp ?: address, port),
                        PROBE_TIMEOUT_MS
                    )
                }
                val latency = (System.nanoTime() - started) / 1_000_000
                return HongshiNode(
                    name = name,
                    address = address,
                    reachable = true,
                    latencyMs = latency
                )
            } catch (_: Exception) {
                // 换下一个控制端口
            }
        }
        Logger.info(TAG, "节点 $name($address) 所有控制端口探测失败")
        return HongshiNode(name = name, address = address, fakeIp = fakeIp)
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

/**
 * 红石联机用的最小 DNS 解析器。
 *
 * 很多代理 / VPN 客户端会把所有域名解析成 198.18.0.0/15 的 fake-IP；这种地址上
 * 直接跑裸 TCP（红石 relay 的控制端口）会被代理层 reset，表现就是「Connection reset」。
 * 这里先看系统解析结果，若是 fake-IP 就绕过系统 DNS，直接向公共 DNS（223.5.5.5 /
 * 119.29.29.29）发一次 UDP A 查询，拿到真实 IP 后直连。
 *
 * 只解析 A 记录、只用于红石节点；失败时返回 null，由调用方回退到原域名。
 */
}

object HongshiDns {
    private const val TAG = "HongshiDns"
    private const val DNS_TIMEOUT_MS = 2000
    private val SERVERS = listOf("223.5.5.5", "119.29.29.29")

    private data class Entry(val ip: String, val at: Long)
    private val cache = java.util.concurrent.ConcurrentHashMap<String, Entry>()
    private const val TTL_MS = 10 * 60 * 1000L

    fun isFakeIp(host: String): Boolean {
        val ip = runCatching { java.net.InetAddress.getByName(host).hostAddress }.getOrNull() ?: return false
        return isFakeIpAddress(ip)
    }

    private fun isFakeIpAddress(ip: String): Boolean {
        // 198.18.0.0/15（RFC 2544 基准测试网段，常见 fake-IP 实现使用）
        val parts = ip.split('.').mapNotNull { it.toIntOrNull() }
        if (parts.size != 4) return false
        return parts[0] == 198 && (parts[1] == 18 || parts[1] == 19)
    }

    /** 返回真实 IP；系统解析不是 fake-IP 时直接用它，是 fake-IP 时走 UDP DNS。 */
    fun resolveRealIp(host: String): String? {
        val cached = cache[host]
        if (cached != null && System.currentTimeMillis() - cached.at < TTL_MS) return cached.ip
        val system = runCatching { java.net.InetAddress.getByName(host).hostAddress }.getOrNull()
        if (system != null && !isFakeIpAddress(system)) {
            cache[host] = Entry(system, System.currentTimeMillis())
            return system
        }
        for (server in SERVERS) {
            val ip = queryA(host, server) ?: continue
            cache[host] = Entry(ip, System.currentTimeMillis())
            return ip
        }
        return null
    }

    private fun queryA(host: String, server: String): String? = runCatching {
        java.net.DatagramSocket().use { socket ->
            socket.soTimeout = DNS_TIMEOUT_MS
            val query = buildQuery(host)
            socket.send(java.net.DatagramPacket(query, query.size, java.net.InetAddress.getByName(server), 53))
            val buf = ByteArray(1500)
            val packet = java.net.DatagramPacket(buf, buf.size)
            socket.receive(packet)
            parseFirstA(buf, packet.length)
        }
    }.onFailure { Logger.info(TAG, "UDP DNS 查询 $host@$server 失败：${it.message}") }.getOrNull()

    private fun buildQuery(host: String): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val id = (System.currentTimeMillis() and 0xFFFF).toInt()
        out.write(id shr 8); out.write(id and 0xFF)
        out.write(0x01); out.write(0x00) // RD
        out.write(0); out.write(1) // QDCOUNT
        repeat(6) { out.write(0) }
        for (label in host.trim('.').split('.')) {
            val bytes = label.toByteArray(Charsets.US_ASCII)
            out.write(bytes.size); out.write(bytes)
        }
        out.write(0)
        out.write(0); out.write(1) // A
        out.write(0); out.write(1) // IN
        return out.toByteArray()
    }

    private fun parseFirstA(data: ByteArray, length: Int): String? {
        if (length < 12) return null
        val qd = ((data[4].toInt() and 0xFF) shl 8) or (data[5].toInt() and 0xFF)
        val an = ((data[6].toInt() and 0xFF) shl 8) or (data[7].toInt() and 0xFF)
        var pos = 12
        repeat(qd) {
            pos = skipName(data, pos) ?: return null
            pos += 4 // type + class
            if (pos > length) return null
        }
        repeat(an) {
            pos = skipName(data, pos) ?: return null
            if (pos + 10 > length) return null
            val type = ((data[pos].toInt() and 0xFF) shl 8) or (data[pos + 1].toInt() and 0xFF)
            val rdLength = ((data[pos + 8].toInt() and 0xFF) shl 8) or (data[pos + 9].toInt() and 0xFF)
            pos += 10
            if (type == 1 && rdLength == 4) {
                return "${data[pos].toInt() and 0xFF}.${data[pos + 1].toInt() and 0xFF}." +
                        "${data[pos + 2].toInt() and 0xFF}.${data[pos + 3].toInt() and 0xFF}"
            }
            pos += rdLength
        }
        return null
    }

    private fun skipName(data: ByteArray, start: Int): Int? {
        var pos = start
        while (pos < data.size) {
            val len = data[pos].toInt() and 0xFF
            if (len == 0) return pos + 1
            if (len and 0xC0 == 0xC0) return pos + 2 // compression pointer
            pos += 1 + len
        }
        return null
    }
}
