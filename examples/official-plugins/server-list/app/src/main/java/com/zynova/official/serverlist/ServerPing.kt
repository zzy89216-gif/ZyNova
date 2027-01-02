package com.zynova.official.serverlist

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.Socket

/** 一次 ping 的结果；失败时 [error] 给人话原因，其余字段为空。 */
data class PingResult(
    val online: Boolean,
    val latencyMs: Long = -1,
    val version: String = "",
    val playersOnline: Int = -1,
    val playersMax: Int = -1,
    val motd: String = "",
    val error: String = ""
)

/**
 * Minecraft Java 版服务器状态 ping（Server List Ping 协议，1.7+ 通用）。
 * 在插件自己进程里直连用户填的地址，不经宿主、不带任何账号信息。
 * 限制（写清不装）：不支持 SRV 记录解析（填直连地址或带端口）、
 * 不支持基岩版服务器；地址解析/连接/读取各 5 秒超时封顶。
 */
object ServerPing {
    private const val TIMEOUT_MS = 5000
    private const val DEFAULT_PORT = 25565

    fun ping(address: String): PingResult {
        val (host, port) = parseAddress(address)
            ?: return PingResult(false, error = "地址格式不对，填 host 或 host:端口")
        val start = System.currentTimeMillis()
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), TIMEOUT_MS)
                socket.soTimeout = TIMEOUT_MS
                val out = DataOutputStream(socket.getOutputStream())
                val input = DataInputStream(socket.getInputStream())
                //握手包：协议版本填 47（1.8），状态查询各版本通用
                val handshake = ByteArrayOutputStream()
                val handshakeOut = DataOutputStream(handshake)
                writeVarInt(handshakeOut, 0)
                writeVarInt(handshakeOut, 47)
                writeString(handshakeOut, host)
                handshakeOut.writeShort(port)
                writeVarInt(handshakeOut, 1)
                writeVarInt(out, handshake.size())
                out.write(handshake.toByteArray())
                //状态请求包
                writeVarInt(out, 1)
                writeVarInt(out, 0)
                out.flush()
                //状态响应：包长 + 包 id(0) + JSON 字符串
                readVarInt(input)
                val packetId = readVarInt(input)
                if (packetId != 0) {
                    return PingResult(false, error = "服务器回了看不懂的响应")
                }
                val jsonLength = readVarInt(input)
                if (jsonLength <= 0 || jsonLength > 1024 * 1024) {
                    return PingResult(false, error = "服务器响应过大或为空")
                }
                val bytes = ByteArray(jsonLength)
                input.readFully(bytes)
                parseStatus(String(bytes, Charsets.UTF_8),
                    System.currentTimeMillis() - start)
            }
        } catch (t: Throwable) {
            PingResult(false, error = "连不上（超时/拒绝/地址错），检查地址与网络")
        }
    }

    private fun parseStatus(json: String, latencyMs: Long): PingResult {
        return try {
            val root = JSONObject(json)
            val version = root.optJSONObject("version")
                ?.optString("name").orEmpty()
            val players = root.optJSONObject("players")
            PingResult(
                online = true,
                latencyMs = latencyMs,
                version = version,
                playersOnline = players?.optInt("online", -1) ?: -1,
                playersMax = players?.optInt("max", -1) ?: -1,
                motd = flattenMotd(root.opt("description"))
            )
        } catch (t: Throwable) {
            PingResult(false, error = "服务器响应不是标准状态 JSON")
        }
    }

    /** MOTD 可能是字符串，也可能是 {text, extra:[...]} 嵌套；剥掉 § 颜色码。 */
    private fun flattenMotd(node: Any?): String {
        val text = when (node) {
            is String -> node
            is JSONObject -> {
                val builder = StringBuilder(node.optString("text"))
                val extra = node.optJSONArray("extra")
                if (extra != null) {
                    for (i in 0 until extra.length()) {
                        builder.append(flattenMotd(extra.opt(i)))
                    }
                }
                builder.toString()
            }
            else -> ""
        }
        return text.replace(Regex("§."), "").trim()
    }

    private fun parseAddress(address: String): Pair<String, Int>? {
        val trimmed = address.trim()
        if (trimmed.isEmpty()) return null
        //IPv6 写法 [::1]:25565
        if (trimmed.startsWith("[")) {
            val close = trimmed.indexOf(']')
            if (close <= 1) return null
            val host = trimmed.substring(1, close)
            val rest = trimmed.substring(close + 1)
            val port = if (rest.startsWith(":")) {
                rest.substring(1).toIntOrNull() ?: return null
            } else {
                DEFAULT_PORT
            }
            return if (port in 1..65535) host to port else null
        }
        val colon = trimmed.lastIndexOf(':')
        if (colon > 0) {
            val port = trimmed.substring(colon + 1).toIntOrNull() ?: return null
            val host = trimmed.substring(0, colon)
            return if (host.isNotEmpty() && port in 1..65535) host to port else null
        }
        return trimmed to DEFAULT_PORT
    }

    private fun writeVarInt(out: DataOutputStream, value: Int) {
        var remaining = value
        while (true) {
            if (remaining and 0x7F.inv() == 0) {
                out.writeByte(remaining)
                return
            }
            out.writeByte(remaining and 0x7F or 0x80)
            remaining = remaining ushr 7
        }
    }

    private fun readVarInt(input: DataInputStream): Int {
        var result = 0
        var shift = 0
        while (true) {
            val byte = input.readByte().toInt()
            result = result or (byte and 0x7F shl shift)
            if (byte and 0x80 == 0) return result
            shift += 7
            if (shift >= 35) throw IllegalStateException("VarInt 过长")
        }
    }

    private fun writeString(out: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        writeVarInt(out, bytes.size)
        out.write(bytes)
    }
}
