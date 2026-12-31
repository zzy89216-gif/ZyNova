/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 ZyNova Contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7
 * (see LICENSE): the GPL-3.0 terms below apply together with the Additional
 * Terms in the LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.game.home

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * 「全部世界」世界 / 服务器按最近游玩混排的纯逻辑单测：
 * 默认倒序最近的在前，没时间的无论升序降序都排最后。
 */
class ServerLastPlayedTest {

    private data class Entry(val name: String, val millis: Long)

    private fun sorted(entries: List<Entry>, ascending: Boolean): List<String> =
        entries.sortedWith { left, right ->
            compareLastPlayed(left.millis, left.name, right.millis, right.name, ascending)
        }.map { it.name }

    @Test
    fun `default descending mixes worlds and servers by recency`() {
        val entries = listOf(
            Entry("old world", 100L),
            Entry("never server", 0L),
            Entry("recent server", 300L),
            Entry("mid world", 200L),
            Entry("never world", 0L)
        )
        assertEquals(
            listOf("recent server", "mid world", "old world", "never server", "never world"),
            sorted(entries, ascending = false)
        )
    }

    @Test
    fun `ascending still puts entries without time last`() {
        val entries = listOf(
            Entry("recent server", 300L),
            Entry("never server", 0L),
            Entry("old world", 100L)
        )
        assertEquals(
            listOf("old world", "recent server", "never server"),
            sorted(entries, ascending = true)
        )
    }

    @Test
    fun `equal times fall back to name`() {
        val entries = listOf(
            Entry("beta", 200L),
            Entry("Alpha", 200L)
        )
        assertEquals(listOf("Alpha", "beta"), sorted(entries, ascending = false))
        assertEquals(listOf("Alpha", "beta"), sorted(entries, ascending = true))
    }

    @Test
    fun `store key normalizes address and separates instances`() {
        assertEquals(
            ServerLastPlayedStore.key("1.21", " Play.Example.com:25565 "),
            ServerLastPlayedStore.key("1.21", "play.example.com:25565")
        )
        assertTrue(
            ServerLastPlayedStore.key("1.21", "play.example.com") !=
                ServerLastPlayedStore.key("1.20", "play.example.com")
        )
    }
}
