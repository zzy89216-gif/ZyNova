/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
package com.movtery.zalithlauncher.ui.control.mouse

import org.junit.Assert.assertEquals
import org.junit.Test

class TouchCoordinateMappingTest {

    @Test
    fun renderSizeAppliesRatioOnce() {
        assertEquals(1200 to 540, TouchCoordinateMapping.renderSize(2400, 1080, 0.5f))
        assertEquals(2400 to 1080, TouchCoordinateMapping.renderSize(2400, 1080, 1f))
        assertEquals(4800 to 2160, TouchCoordinateMapping.renderSize(2400, 1080, 2f))
    }

    @Test
    fun surfaceChangedBufferSizeIsNotScaledAgain() {
        //改分辨率 50% 后：视图 2400x1080，buffer/窗口 1200x540，
        //surfaceChanged 回报的正是 1200x540，不能拿它再乘 50% 变 600x270
        val view = TouchCoordinateMapping.resolveViewSize(
            viewWidth = 2400, viewHeight = 1080,
            knownWidth = 2400, knownHeight = 1080,
            surfaceWidth = 1200, surfaceHeight = 540
        )
        assertEquals(2400 to 1080, view)
        assertEquals(
            1200 to 540,
            TouchCoordinateMapping.renderSize(view.first, view.second, 0.5f)
        )
    }

    @Test
    fun resolveViewSizeFallsBackInOrder() {
        assertEquals(
            2400 to 1080,
            TouchCoordinateMapping.resolveViewSize(0, 0, 2400, 1080, 1200, 540)
        )
        assertEquals(
            1200 to 540,
            TouchCoordinateMapping.resolveViewSize(0, 0, 0, 0, 1200, 540)
        )
    }

    @Test
    fun tapOnMultiplayerDoesNotLandOnSingleplayerAfterResolutionChange() {
        //手指点在视图 62% 高度处（多人游戏一带），50% 分辨率下应落在窗口 62% 处，
        //而不是被旧/错比例压到更靠上的单人游戏一带
        val render = TouchCoordinateMapping.appliedRenderSize(
            viewWidth = 2400, viewHeight = 1080,
            appliedWidth = 1200, appliedHeight = 540,
            resolutionRatioPercent = 50
        )
        val (_, gameY) = TouchCoordinateMapping.toGamePosition(
            x = 1200f, y = 1080f * 0.62f,
            viewWidth = 2400, viewHeight = 1080,
            renderWidth = render.first, renderHeight = render.second
        )
        assertEquals(540f * 0.62f, gameY, 0.01f)
    }

    @Test
    fun appliedSizeWinsWhileSliderDraggedButWindowNotYetApplied() {
        //设置已拖到 50%，窗口实际还是 100%：换算必须跟窗口走，不能跟设置走
        assertEquals(
            2400 to 1080,
            TouchCoordinateMapping.appliedRenderSize(2400, 1080, 2400, 1080, 50)
        )
    }

    @Test
    fun staleAppliedSizeWithWrongAspectFallsBackToSetting() {
        assertEquals(
            1200 to 540,
            TouchCoordinateMapping.appliedRenderSize(2400, 1080, 1080, 2400, 50)
        )
        assertEquals(
            1200 to 540,
            TouchCoordinateMapping.appliedRenderSize(2400, 1080, 0, 0, 50)
        )
    }

    @Test
    fun customHotbarSizeDoesNotFollowRenderScale() {
        //自定义快捷栏是屏幕百分比，改分辨率前后判定框大小不变
        assertEquals(
            1200 to 108,
            TouchCoordinateMapping.customHotbarSize(2400, 1080, 0.5f, 0.1f)
        )
    }
}
