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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * 红石联机协议的纯逻辑单测（不碰网络、不碰 Android 运行时）。
 *
 * 帧格式依据 hongshionline-core21：NUL 分隔 JSON、serde 外部标签枚举。
 */
class HongshiProtocolTest {

    @Test
    fun `encodes client frames as nullable json`() {
        assertEquals(
            "{\"uuid\":\"550e8400-e29b-41d4-a716-446655440000\"}",
            HongshiProtocol.encodeConnHeader("550e8400-e29b-41d4-a716-446655440000")
        )
        assertEquals("{\"Hello\":0}", HongshiProtocol.encodeHello())
        assertEquals("{\"Hello\":25565}", HongshiProtocol.encodeHello(25565))
        assertEquals("{\"Accept\":\"abc-123\"}", HongshiProtocol.encodeAccept("abc-123"))
    }

    @Test
    fun `parses relay messages`() {
        assertEquals(
            HongshiServerMessage.Hello(34575),
            HongshiProtocol.parseServerMessage("{\"Hello\":34575}")
        )
        assertEquals(
            HongshiServerMessage.Heartbeat,
            HongshiProtocol.parseServerMessage("\"Heartbeat\"")
        )
        assertEquals(
            HongshiServerMessage.Heartbeat,
            HongshiProtocol.parseServerMessage("{\"Heartbeat\":null}")
        )
        assertEquals(
            HongshiServerMessage.Connection("0b9f0a4c-3b1e-4f4e-9a1a-6f6b2c3d4e5f"),
            HongshiProtocol.parseServerMessage("{\"Connection\":\"0b9f0a4c-3b1e-4f4e-9a1a-6f6b2c3d4e5f\"}")
        )
        assertEquals(
            HongshiServerMessage.ServerError("tunnel expired"),
            HongshiProtocol.parseServerMessage("{\"Error\":\"tunnel expired\"}")
        )
        assertEquals(
            HongshiServerMessage.Challenge,
            HongshiProtocol.parseServerMessage("{\"Challenge\":\"8a1c2d3e-4f50-4a6b-8c7d-9e0f1a2b3c4d\"}")
        )
        assertEquals(HongshiServerMessage.Unknown, HongshiProtocol.parseServerMessage("\"Nope\""))
        assertEquals(HongshiServerMessage.Unknown, HongshiProtocol.parseServerMessage("not json"))
        assertEquals(HongshiServerMessage.Unknown, HongshiProtocol.parseServerMessage("{\"Hello\":0}"))
    }

    @Test
    fun `reads frames without consuming bytes beyond the delimiter`() {
        val input = ByteArrayInputStream("{\"Hello\":1}\u0000RAW-GAME-BYTES".toByteArray())
        assertEquals("{\"Hello\":1}", HongshiProtocol.readFrame(input))
        // 数据管道会继续从同一个流里读原始字节；这里证明分隔符后的字节没被吃掉。
        val rest = input.readBytes().toString(Charsets.UTF_8)
        assertEquals("RAW-GAME-BYTES", rest)
    }

    @Test
    fun `read frame returns null at clean eof and fails on truncated frame`() {
        assertNull(HongshiProtocol.readFrame(ByteArrayInputStream(ByteArray(0))))
        try {
            HongshiProtocol.readFrame(ByteArrayInputStream("{\"Hello\":".toByteArray()))
        } catch (e: IOException) {
            return
        }
        throw AssertionError("truncated frame should throw")
    }

    @Test
    fun `write frame appends nul terminator`() {
        val output = ByteArrayOutputStream()
        HongshiProtocol.writeFrame(output, "{\"Hello\":0}")
        assertEquals("{\"Hello\":0}\u0000", output.toString("UTF-8"))
    }

    @Test
    fun `validates relay addresses`() {
        assertEquals("cd.hongshi.site" to 34575, HongshiProtocol.parseRelayAddress("cd.hongshi.site:34575"))
        assertEquals("1.2.3.4" to 9768, HongshiProtocol.parseRelayAddress(" 1.2.3.4:9768 "))
        assertNull(HongshiProtocol.parseRelayAddress("cd.hongshi.site"))
        assertNull(HongshiProtocol.parseRelayAddress("cd.hongshi.site:0"))
        assertNull(HongshiProtocol.parseRelayAddress("cd.hongshi.site:65536"))
        assertNull(HongshiProtocol.parseRelayAddress("http://cd.hongshi.site:80"))
        assertNull(HongshiProtocol.parseRelayAddress(":25565"))
        assertNull(HongshiProtocol.parseRelayAddress("bad host:25565"))
    }

    @Test
    fun `node list ignores migration notice and invalid hosts`() {
        val json = """
            {
              "成都": "cd.hongshi.site",
              "更多服务器已迁移至hongshi 2.1": "help.hongshi.site",
              "坏节点": "bad host"
            }
        """.trimIndent()
        assertEquals(listOf("成都" to "cd.hongshi.site"), HongshiNodes.parseNodeList(json))
        assertTrue(HongshiProtocol.isValidHost("cd.hongshi.site"))
        assertFalse(HongshiProtocol.isValidHost("-bad.example.com"))
        assertFalse(HongshiProtocol.isValidHost("bad_host.example.com"))
    }
}
