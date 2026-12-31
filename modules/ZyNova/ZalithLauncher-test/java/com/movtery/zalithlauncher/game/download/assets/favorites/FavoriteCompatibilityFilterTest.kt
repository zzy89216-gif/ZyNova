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
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.game.download.assets.favorites

import com.movtery.zalithlauncher.game.download.resources.ResourceMatchException
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * 收藏页过滤逻辑单测：没有当前实例版本的收藏不显示，查不清的不能藏。
 */
class FavoriteCompatibilityFilterTest {

    @Test
    fun `no compatible version is the only hidden case`() {
        assertFalse(FavoriteCompatibility.INCOMPATIBLE.shouldShow())
        assertTrue(FavoriteCompatibility.COMPATIBLE.shouldShow())
        assertTrue(FavoriteCompatibility.UNKNOWN.shouldShow())
    }

    @Test
    fun `only proven no-version hides, other failures stay unknown`() {
        assertEquals(
            FavoriteCompatibility.INCOMPATIBLE,
            classifyMatchError(ResourceMatchException.NoCompatibleVersion("1.20.1", "Fabric"))
        )
        //没网 / 平台抽风：查不清，收藏不能因为离线就消失
        assertEquals(
            FavoriteCompatibility.UNKNOWN,
            classifyMatchError(ResourceMatchException.QueryFailed(RuntimeException("offline")))
        )
        assertEquals(
            FavoriteCompatibility.UNKNOWN,
            classifyMatchError(ResourceMatchException.InstanceInfoUnavailable())
        )
        //被锁死的前置 API 不是「没有版本」，照常显示、安装时走原提示
        assertEquals(
            FavoriteCompatibility.UNKNOWN,
            classifyMatchError(ResourceMatchException.Blacklisted())
        )
        assertEquals(
            FavoriteCompatibility.UNKNOWN,
            classifyMatchError(RuntimeException("boom"))
        )
    }

    @Test
    fun `visible favorites drop incompatible and keep order`() {
        val entries = listOf("a", "b", "c", "d")
        val compatibility = mapOf(
            "a" to FavoriteCompatibility.COMPATIBLE,
            "b" to FavoriteCompatibility.INCOMPATIBLE,
            "c" to FavoriteCompatibility.UNKNOWN
            //d 没有结论：按未知处理，显示
        )
        val visible = visibleFavorites(entries) {
            compatibility[it] ?: FavoriteCompatibility.UNKNOWN
        }
        assertEquals(listOf("a", "c", "d"), visible)
    }

    @Test
    fun `toggle selection adds then removes`() {
        val selected = toggleFavoriteSelection(emptySet(), "modrinth_sodium")
        assertEquals(setOf("modrinth_sodium"), selected)
        assertEquals(emptySet<String>(), toggleFavoriteSelection(selected, "modrinth_sodium"))
        assertEquals(
            setOf("modrinth_sodium", "curseforge_jei"),
            toggleFavoriteSelection(selected, "curseforge_jei")
        )
    }

    @Test
    fun `prune selection drops hidden or removed favorites`() {
        val selected = setOf("a", "b", "c")
        //b 被过滤隐藏、c 被取消收藏：只剩 a 还能装
        assertEquals(setOf("a"), pruneFavoriteSelection(selected, setOf("a", "d")))
        assertEquals(emptySet<String>(), pruneFavoriteSelection(selected, emptySet()))
    }
}
