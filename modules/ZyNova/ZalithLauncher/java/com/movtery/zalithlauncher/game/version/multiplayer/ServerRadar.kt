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

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 服务器雷达：已保存（收藏）/ 最近加入服务器的批量 ping 与排序纯逻辑。
 *
 * 列表本身来自各实例的 servers.dat（收藏），最近加入时间来自
 * ServerLastPlayedStore；点选进服仍走现有 quickPlay 链路，这里不碰启动。
 */
enum class ServerSortMode {
    /** 原顺序（servers.dat 里的保存顺序） */
    DEFAULT,
    /** 延迟低的在前，连不上的最后 */
    LATENCY,
    /** 在线人数多的在前 */
    PLAYERS,
    /** 最近加入的在前 */
    RECENT,
    /** 名称 */
    NAME
}

/** 排序用的一行快照：UI 把 ServerData 当前状态填进来，纯逻辑不依赖 Compose。 */
data class RadarEntry<T>(
    val item: T,
    val name: String,
    val address: String,
    /** true=已连上，false=连不上，null=还没 ping 完 */
    val reachable: Boolean?,
    val pingMs: Long?,
    val onlinePlayers: Int?,
    val maxPlayers: Int?,
    val versionName: String?,
    val lastPlayedMillis: Long = 0L
)

object ServerRadar {

    /** 批量 ping 并发上限：一排服务器同时探，但不把网络和线程打爆。 */
    const val BATCH_CONCURRENCY = 8

    /** 雷达单台超时（毫秒）：比单台刷新默认 15 秒短，慢服务器不拖整排。 */
    const val BATCH_TIMEOUT_MS = 6_000L

    /**
     * 按模式排序。连得上的永远排在连不上/未完成前面（延迟/人数模式），
     * 同档按名称稳定排序，避免 ping 结果陆续回来时列表乱跳。
     */
    fun <T> sort(entries: List<RadarEntry<T>>, mode: ServerSortMode): List<RadarEntry<T>> =
        when (mode) {
            ServerSortMode.DEFAULT -> entries
            ServerSortMode.NAME -> entries.sortedWith(
                compareBy({ it.name.lowercase() }, { it.address.lowercase() })
            )
            ServerSortMode.RECENT -> entries.sortedWith(
                compareByDescending<RadarEntry<T>> { it.lastPlayedMillis }
                    .thenBy { it.name.lowercase() }
            )
            ServerSortMode.LATENCY -> entries.sortedWith(
                compareBy<RadarEntry<T>> { reachRank(it) }
                    .thenBy { it.pingMs ?: Long.MAX_VALUE }
                    .thenBy { it.name.lowercase() }
            )
            ServerSortMode.PLAYERS -> entries.sortedWith(
                compareBy<RadarEntry<T>> { reachRank(it) }
                    .thenByDescending { it.onlinePlayers ?: -1 }
                    .thenBy { it.pingMs ?: Long.MAX_VALUE }
                    .thenBy { it.name.lowercase() }
            )
        }

    /** 0=连得上，1=还没结果，2=连不上。 */
    private fun reachRank(entry: RadarEntry<*>): Int = when (entry.reachable) {
        true -> 0
        null -> 1
        false -> 2
    }

    /**
     * 批量执行 ping：并发有限、单台超时、单台失败只记该台。
     * [ping] 返回 true 表示连得上；超时/异常都记 false，不抛给调用方
     *（调用方自己的取消除外）。
     */
    suspend fun <T> pingAll(
        items: List<T>,
        concurrency: Int = BATCH_CONCURRENCY,
        timeoutMs: Long = BATCH_TIMEOUT_MS,
        ping: suspend (T) -> Boolean
    ): Map<T, Boolean> {
        if (items.isEmpty()) return emptyMap()
        val semaphore = Semaphore(concurrency.coerceAtLeast(1))
        return coroutineScope {
            items.map { item ->
                async {
                    val ok = semaphore.withPermit {
                        try {
                            withTimeoutOrNull(timeoutMs) { ping(item) } ?: false
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            false
                        }
                    }
                    item to ok
                }
            }.awaitAll().toMap()
        }
    }
}
