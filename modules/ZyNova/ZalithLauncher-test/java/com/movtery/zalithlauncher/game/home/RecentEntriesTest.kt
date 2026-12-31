package com.movtery.zalithlauncher.game.home

import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionConfig
import com.movtery.zalithlauncher.game.version.installed.VersionType
import com.movtery.zalithlauncher.game.version.multiplayer.ServerData
import com.movtery.zalithlauncher.game.version.saves.SaveData
import junit.framework.TestCase.assertEquals
import org.junit.Test
import java.io.File

/** 最近游玩混排：服务器不能被世界挤掉（真机反馈不显示服务器）。 */
class RecentEntriesTest {
    private val instance = Version(
        "1.21.1", VersionConfig(File("/tmp")), null, true, VersionType.VANILLA
    )
    private fun world(name: String, time: Long) = HomeWorld(
        instance, SaveData(File("/tmp/$name"), true, levelName = name, lastPlayed = time), time
    )
    private fun server(name: String, time: Long) =
        HomeServer(instance, ServerData(name, "example.com"), time)

    @Test fun serverNewerThanWorldsShowsFirst() {
        val result = mergeRecentEntries(
            listOf(world("w1", 300), world("w2", 200), world("w3", 100)),
            listOf(server("s1", 400)), limit = 3
        )
        assertEquals(listOf("s1", "w1", "w2"), result.map { it.name })
    }

    @Test fun tabletLimitFourMixed() {
        val result = mergeRecentEntries(
            listOf(world("w1", 500), world("w2", 300)),
            listOf(server("s1", 400), server("s2", 200)), limit = 4
        )
        assertEquals(listOf("w1", "s1", "w2", "s2"), result.map { it.name })
    }

    @Test fun untimedServerAfterTimed() {
        val result = mergeRecentEntries(
            listOf(world("w1", 100)), listOf(server("s1", 0)), limit = 3
        )
        assertEquals(listOf("w1", "s1"), result.map { it.name })
    }
}
