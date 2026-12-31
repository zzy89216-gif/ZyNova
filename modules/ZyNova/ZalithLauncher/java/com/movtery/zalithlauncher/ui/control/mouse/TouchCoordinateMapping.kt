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
 * Section 7; trademark reserved). See the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.control.mouse

import kotlin.math.abs

/**
 * 游戏内触摸坐标换算（纯逻辑，方便单测）。
 *
 * 一条铁律：分辨率比例只能乘一次。
 * 视图尺寸（手指所在的坐标系）× 比例 = 渲染/窗口尺寸（游戏收到的坐标系）。
 * SurfaceView 的 surfaceChanged 回调给的是已经乘过比例的 buffer 尺寸，
 * 不能再拿它当视图尺寸乘第二次，否则窗口越缩越小、点击整体往左上偏。
 */
object TouchCoordinateMapping {

    /** 视图尺寸按比例换算成渲染尺寸（偶数截断，和原来 getDisplayFriendlyRes 一致） */
    fun renderSize(viewWidth: Int, viewHeight: Int, scale: Float): Pair<Int, Int> {
        fun friendly(pixels: Int): Int {
            var display = (pixels * scale).toInt()
            if (display % 2 != 0) display--
            return display
        }
        return friendly(viewWidth) to friendly(viewHeight)
    }

    /**
     * 当前实际生效的渲染尺寸：优先用已经应用到窗口的尺寸，
     * 还没应用（为 0）或宽高比对不上（上一局残留）时才退回设置比例。
     * 拖动分辨率滑杆时设置先变、窗口后变，按设置换算就会点偏。
     */
    fun appliedRenderSize(
        viewWidth: Int,
        viewHeight: Int,
        appliedWidth: Int,
        appliedHeight: Int,
        resolutionRatioPercent: Int
    ): Pair<Int, Int> {
        if (appliedWidth > 0 && appliedHeight > 0 && viewWidth > 0 && viewHeight > 0) {
            val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
            val renderAspect = appliedWidth.toFloat() / appliedHeight.toFloat()
            if (abs(renderAspect - viewAspect) <= 0.02f) return appliedWidth to appliedHeight
        }
        return renderSize(viewWidth, viewHeight, resolutionRatioPercent / 100f)
    }

    /** 手指在视图里的坐标 → 游戏窗口坐标（逐轴按渲染尺寸 / 视图尺寸换算） */
    fun toGamePosition(
        x: Float,
        y: Float,
        viewWidth: Int,
        viewHeight: Int,
        renderWidth: Int,
        renderHeight: Int
    ): Pair<Float, Float> {
        val scaleX = if (viewWidth > 0) renderWidth.toFloat() / viewWidth.toFloat() else 1f
        val scaleY = if (viewHeight > 0) renderHeight.toFloat() / viewHeight.toFloat() else 1f
        return (x * scaleX) to (y * scaleY)
    }

    /**
     * SurfaceView 尺寸变化时真正该用的视图尺寸。
     * surfaceChanged 的 width/height 是 buffer（已乘比例）尺寸，只作最后兜底；
     * 优先用 View 本身的布局尺寸，其次用已知的屏幕尺寸。
     */
    fun resolveViewSize(
        viewWidth: Int,
        viewHeight: Int,
        knownWidth: Int,
        knownHeight: Int,
        surfaceWidth: Int,
        surfaceHeight: Int
    ): Pair<Int, Int> {
        if (viewWidth > 0 && viewHeight > 0) return viewWidth to viewHeight
        if (knownWidth > 0 && knownHeight > 0) return knownWidth to knownHeight
        return surfaceWidth to surfaceHeight
    }

    /**
     * 自定义快捷栏判定框大小：百分比本来就是相对视图（屏幕）的，
     * 不能再乘渲染拉伸系数，否则改分辨率后判定框跟着放大/缩小、格子对不上。
     */
    fun customHotbarSize(
        viewWidth: Int,
        viewHeight: Int,
        widthPercentage: Float,
        heightPercentage: Float
    ): Pair<Int, Int> {
        return (viewWidth * widthPercentage).toInt() to (viewHeight * heightPercentage).toInt()
    }
}
