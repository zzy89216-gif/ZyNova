/*
 * Provenance: ZyNova （原创新增）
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
 * Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.game.version.multiplayer

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Test

/** 服务器雷达纯逻辑单测：排序档位、批量 ping 超时隔离。 */
class ServerRadarTest {

    private fun entry(
        name: String,
        reachable: Boolean?,
        pingMs: Long? = null,
        online: Int? = null,
        lastPlayed: Long = 0L
    ) = RadarEntry(
        item = name,
        name = name,
        address = "$name.example.com",
        reachable = reachable,
        pingMs = pingMs,
        onlinePlayers = online,
        maxPlayers = 100,
        versionName = "1.21.1",
        lastPlayedMillis = lastPlayed
    )

    private val entries = listOf(
        entry("slow", true, pingMs = 800, online = 50, lastPlayed = 100),
        entry("fast", true, pingMs = 30, online = 2, lastPlayed = 300),
        entry("dead", false, lastPlayed = 400),
        entry("waiting", null, lastPlayed = 200)
    )

    @Test
    fun latencySortPutsFastestFirstAndDeadLast() {
        val sorted = ServerRadar.sort(entries, ServerSortMode.LATENCY).map { it.name }
        assertEquals(listOf("fast", "slow", "waiting", "dead"), sorted)
    }

    @Test
    fun playersSortPutsBusiestFirst() {
        val sorted = ServerRadar.sort(entries, ServerSortMode.PLAYERS).map { it.name }
        assertEquals(listOf("slow", "fast", "waiting", "dead"), sorted)
    }

    @Test
    fun recentAndNameAndDefaultSort() {
        assertEquals(
            listOf("dead", "fast", "waiting", "slow"),
            ServerRadar.sort(entries, ServerSortMode.RECENT).map { it.name }
        )
        assertEquals(
            listOf("dead", "fast", "slow", "waiting"),
            ServerRadar.sort(entries, ServerSortMode.NAME).map { it.name }
        )
        assertEquals(entries, ServerRadar.sort(entries, ServerSortMode.DEFAULT))
    }

    @Test
    fun pingAllIsolatesTimeoutAndFailure() = runBlocking {
        val result = ServerRadar.pingAll(
            items = listOf("ok", "slow", "boom"),
            concurrency = 3,
            timeoutMs = 100
        ) { item ->
            when (item) {
                "slow" -> {
                    delay(5_000)
                    true
                }
                "boom" -> throw IllegalStateException("nope")
                else -> true
            }
        }
        assertTrue(result["ok"] == true)
        assertTrue(result["slow"] == false)
        assertTrue(result["boom"] == false)
    }

    @Test
    fun pingAllEmptyIsEmpty() = runBlocking {
        val result = ServerRadar.pingAll(emptyList<String>()) { true }
        assertTrue(result.isEmpty())
    }
}
