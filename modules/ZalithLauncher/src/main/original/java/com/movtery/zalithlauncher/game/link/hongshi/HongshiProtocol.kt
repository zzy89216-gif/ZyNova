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

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.charset.StandardCharsets

/**
 * 红石联机（Hongshi relay）线协议 —— **实验性 / 待真机验证**。
 *
 * 实现依据 `hongshionline/hongshionline-core21`（MIT，基于 bore 的客户端）：
 * Axolotl 的 `hongshi.rs` 只是桌面端拉起内嵌内核，真正的协议在 core21 里。要点：
 *
 * 1. 控制连接：TCP 连到节点控制端口（core21 = 7835；旧版 hongshi21 = 9768，按顺序尝试）。
 * 2. 每一帧是 **NUL 结尾的 JSON**（serde 外部标签风格），例如 `{"Hello":34575}`、`"Heartbeat"`。
 * 3. 首包 `{"uuid":"<uuidv4>"}` 声明身份。relay 用这个 uuid 去 `sign.shithub.site` 查等级，
 *    查不到/失败按普通用户放行，所以任意随机 uuid 都能建房。
 * 4. 第二条发 `{"Hello":0}`（0 = 请 relay 随机分配公网端口），relay 回 `{"Hello":<port>}`。
 * 5. 之后 relay 会推 `{"Heartbeat"}`；有玩家连上 `<节点>:<port>` 时推 `{"Connection":"<访客id>"}`。
 * 6. 客户端收到 `Connection` 后**另开一条 TCP** 连同一节点，重发 uuid 首包，再发
 *    `{"Accept":"<访客id>"}`；这条连接随后变成**原始字节管道**（不加密、不解析游戏协议），
 *    由客户端把它和本地 Minecraft 端口双向转发。
 * 7. 房主进程断开（或 relay 主动关隧道）时隧道结束；访客直接连 `<节点>:<port>`，无需任何客户端。
 *
 * 安全提醒：中继只搬字节，游戏流量在 relay 上是明文（线上模式 MC 自身有加密，
 * 离线模式局域网则本来就是明文）。协议官方也可能调整；失败时按「节点不可用」处理。
 */
object HongshiProtocol {
    /**
     * 红石 relay 的控制端口，按优先级尝试：
     * - 7835：hongshionline-core21（当前开源实现，MIT）的控制端口；
     * - 9768：旧版 hongshi21 内核（Axolotl 桌面端）使用的端口，服务端仍可能兼容。
     *
     * 官方没有冻结端口，节点域名也不带端口，所以这里两个都试；
     * 成功握手后，数据连接必须使用**同一个**端口。
     */
    val CONTROL_PORTS: List<Int> = listOf(7835, 9768)

    /** 官方节点列表（JSON 对象：节点名 -> 域名）。 */
    const val NODE_LIST_URL: String = "https://hongshi.site/api/server/list"

    /** 单帧上限。服务端限制是 256 字节，这里放宽到 4 KiB 以容忍后续版本。 */
    const val MAX_FRAME_LENGTH: Int = 4096

    private val HOST_LABEL = Regex("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$")

    // ------------------------------------------------------------------ 编码

    /** 连接首包：uuid 身份声明。 */
    fun encodeConnHeader(uuid: String): String =
        JsonObject().apply { addProperty("uuid", uuid) }.toString()

    /** 请求建立隧道；[requestedPort] 传 0 表示由 relay 随机分配。 */
    fun encodeHello(requestedPort: Int = 0): String =
        JsonObject().apply { addProperty("Hello", requestedPort) }.toString()

    /** 认领一条访客连接。 */
    fun encodeAccept(connectionId: String): String =
        JsonObject().apply { addProperty("Accept", connectionId) }.toString()

    /** 写一帧（JSON + NUL）并 flush。 */
    @Throws(IOException::class)
    fun writeFrame(output: OutputStream, payload: String) {
        output.write(payload.toByteArray(StandardCharsets.UTF_8))
        output.write(0)
        output.flush()
    }

    // ------------------------------------------------------------------ 解码

    /**
     * 读一帧（NUL 分隔的 JSON）。
     *
     * 只读到 NUL 为止，绝不多读 —— 数据管道接管同一条流时，多读的字节就是玩家的游戏数据。
     *
     * @return 帧内容；流在帧边界结束（EOF）时返回 `null`。
     */
    @Throws(IOException::class)
    fun readFrame(input: InputStream): String? {
        val buffer = java.io.ByteArrayOutputStream(64)
        while (true) {
            val b = input.read()
            if (b == -1) {
                return if (buffer.size() == 0) null
                else throw IOException("帧被截断")
            }
            if (b == 0) {
                return buffer.toString(StandardCharsets.UTF_8.name())
            }
            buffer.write(b)
            if (buffer.size() > MAX_FRAME_LENGTH) {
                throw IOException("帧过长")
            }
        }
    }

    /**
     * 解析 relay 推来的消息。
     *
     * serde 的 unit variant 会序列化成裸字符串（`"Heartbeat"`），newtype variant 序列化成
     * `{"名字": 值}`，所以两种形态都要认。
     */
    fun parseServerMessage(frame: String): HongshiServerMessage {
        val element = runCatching { JsonParser.parseString(frame) }.getOrNull()
            ?: return HongshiServerMessage.Unknown
        if (element.isJsonPrimitive) {
            return if (element.asJsonPrimitive.isString && element.asString == "Heartbeat") {
                HongshiServerMessage.Heartbeat
            } else {
                HongshiServerMessage.Unknown
            }
        }
        if (!element.isJsonObject) return HongshiServerMessage.Unknown
        val json = element.asJsonObject
        return when {
            json.has("Hello") -> {
                val port = runCatching { json.get("Hello").asInt }.getOrNull()
                if (port != null && port in 1..65535) HongshiServerMessage.Hello(port)
                else HongshiServerMessage.Unknown
            }
            json.has("Heartbeat") -> HongshiServerMessage.Heartbeat
            json.has("Connection") -> {
                val id = runCatching { json.get("Connection").asString }.getOrNull()
                if (id.isNullOrBlank()) HongshiServerMessage.Unknown
                else HongshiServerMessage.Connection(id)
            }
            json.has("Error") -> {
                val message = runCatching { json.get("Error").asString }.getOrNull()
                HongshiServerMessage.ServerError(message ?: "节点报告未知错误")
            }
            json.has("Challenge") -> HongshiServerMessage.Challenge
            else -> HongshiServerMessage.Unknown
        }
    }

    // ------------------------------------------------------------------ 地址

    /**
     * 校验类主机名（域名或 IPv4 字面量）。
     *
     * 拒绝空白、路径、端口等字符；relay 节点列表和访客手输地址共用这一套规则。
     */
    fun isValidHost(host: String): Boolean {
        val value = host.trim()
        if (value.isEmpty() || value.length > 253) return false
        if (value.any { it.isWhitespace() || it == '/' || it == '\\' || it == ':' || it == '?' || it == '#' || it == '@' }) return false
        return value.split('.').all { HOST_LABEL.matches(it) }
    }

    /**
     * 解析 `host:port` 形式的中继/隧道地址。
     *
     * @return `host`（原样，保留域名）到端口；格式非法时返回 `null`。
     */
    fun parseRelayAddress(text: String): Pair<String, Int>? {
        val value = text.trim()
        val separator = value.lastIndexOf(':')
        if (separator <= 0 || separator == value.length - 1) return null
        val host = value.substring(0, separator)
        val port = value.substring(separator + 1).toIntOrNull() ?: return null
        if (port !in 1..65535) return null
        if (!isValidHost(host)) return null
        return host to port
    }

    /** 打开到节点的 TCP 连接（控制连接与数据连接共用）。 */
    @Throws(IOException::class)
    fun openSocket(host: String, port: Int, connectTimeoutMs: Int): Socket {
        val socket = Socket()
        try {
            socket.tcpNoDelay = true
            socket.connect(InetSocketAddress(host, port), connectTimeoutMs)
            return socket
        } catch (e: IOException) {
            runCatching { socket.close() }
            throw e
        }
    }
}

/** relay 推来的消息。 */
sealed interface HongshiServerMessage {
    /** 建隧道成功，携带 relay 分配的公网端口。 */
    data class Hello(val port: Int) : HongshiServerMessage

    /** 心跳（服务端每 500ms 一条）；收到即可，不需要回应。 */
    data object Heartbeat : HongshiServerMessage

    /** 有访客连接，需要另开数据连接认领。 */
    data class Connection(val id: String) : HongshiServerMessage

    /** 服务端错误 / 隧道到期。 */
    data class ServerError(val message: String) : HongshiServerMessage

    /** 服务端要求密钥鉴权；hongshi.site 的公共节点没开，遇到说明节点配置变了。 */
    data object Challenge : HongshiServerMessage

    /** 无法识别的帧（可能是协议升级），调用方应忽略。 */
    data object Unknown : HongshiServerMessage
}
