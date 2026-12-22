/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
package com.movtery.zalithlauncher.ui.base

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RefreshRateSelectorTest {
    private fun mode(id: Int, w: Int = 2400, h: Int = 1080, rate: Float) =
        RefreshRateMode(id, w, h, rate)

    @Test
    fun picksHighestRateAtSameResolution() {
        val modes = listOf(mode(1, rate = 60f), mode(2, rate = 120f), mode(3, rate = 144f))
        assertEquals(3, RefreshRateSelector.pick(modes, 1)?.modeId)
    }

    @Test
    fun doesNotChangeResolutionForHigherRate() {
        val modes = listOf(
            mode(1, 2400, 1080, 60f),
            mode(2, 1920, 864, 144f),
        )
        assertNull(RefreshRateSelector.pick(modes, 1))
    }

    @Test
    fun doesNotDowngradeOrReturnCurrent() {
        val modes = listOf(mode(1, rate = 120f), mode(2, rate = 60f))
        assertNull(RefreshRateSelector.pick(modes, 1))
    }

    @Test
    fun fallsBackToGlobalHighestWhenCurrentUnknown() {
        val modes = listOf(
            mode(1, 2400, 1080, 60f),
            mode(2, 1920, 864, 144f),
        )
        assertEquals(2, RefreshRateSelector.pick(modes, 99)?.modeId)
    }

    @Test
    fun emptyModesReturnsNull() {
        assertNull(RefreshRateSelector.pick(emptyList(), 1))
    }
}
