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

package com.movtery.zalithlauncher.setting

import com.movtery.zalithlauncher.game.renderer.renderers.GL4ESRenderer
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

/** 低配一键模式纯逻辑单测：预设推导、快照编解码、恢复不覆盖用户改动。 */
class LowSpecModeTest {

    private val original = LowSpecMode.Snapshot(
        reduceMotion = false,
        animateSpeed = 5,
        animateExtent = 7,
        festivalEffects = true,
        backgroundBlur = 12,
        resolutionRatio = 100,
        renderer = "some-renderer",
        ramAllocation = 4096,
    )

    @Test
    fun presetLowersEverything() {
        val preset = LowSpecMode.presetFor(original)
        assertEquals(true, preset.reduceMotion)
        assertEquals(0, preset.animateSpeed)
        assertEquals(0, preset.animateExtent)
        assertEquals(false, preset.festivalEffects)
        assertEquals(0, preset.backgroundBlur)
        assertEquals(50, preset.resolutionRatio)
        assertEquals(GL4ESRenderer.getUniqueIdentifier(), preset.renderer)
        assertEquals(2048, preset.ramAllocation)
    }

    @Test
    fun presetNeverRaisesResolutionOrRam() {
        val low = original.copy(resolutionRatio = 40, ramAllocation = 1024)
        val preset = LowSpecMode.presetFor(low)
        assertEquals(40, preset.resolutionRatio)
        assertEquals(1024, preset.ramAllocation)
        //原本未手动指定内存时，预设给出上限而不是无限制
        assertEquals(2048, LowSpecMode.presetFor(original.copy(ramAllocation = null)).ramAllocation)
    }

    @Test
    fun snapshotRoundTripsIncludingNullRam() {
        assertEquals(original, LowSpecMode.Snapshot.decode(original.encode()))
        val noRam = original.copy(ramAllocation = null)
        assertEquals(noRam, LowSpecMode.Snapshot.decode(noRam.encode()))
    }

    @Test
    fun corruptSnapshotDecodesToNull() {
        assertNull(LowSpecMode.Snapshot.decode(""))
        assertNull(LowSpecMode.Snapshot.decode("garbage"))
        assertNull(LowSpecMode.Snapshot.decode("true|1|2"))
    }

    @Test
    fun restoreReturnsOriginalWhenUntouched() {
        val current = LowSpecMode.presetFor(original)
        assertEquals(original, LowSpecMode.restored(current, original))
    }

    @Test
    fun restoreKeepsUserChangesMadeWhileEnabled() {
        val current = LowSpecMode.presetFor(original).copy(
            resolutionRatio = 75,
            renderer = "user-picked-renderer",
            ramAllocation = 3072,
        )
        val restored = LowSpecMode.restored(current, original)
        //用户改过的保留
        assertEquals(75, restored.resolutionRatio)
        assertEquals("user-picked-renderer", restored.renderer)
        assertEquals(3072, restored.ramAllocation)
        //没动过的恢复原值
        assertEquals(original.reduceMotion, restored.reduceMotion)
        assertEquals(original.animateSpeed, restored.animateSpeed)
        assertEquals(original.backgroundBlur, restored.backgroundBlur)
    }
}
