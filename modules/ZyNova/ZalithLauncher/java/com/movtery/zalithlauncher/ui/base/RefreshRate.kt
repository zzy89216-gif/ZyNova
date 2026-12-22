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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.base

import android.app.Activity
import android.os.Build
import android.view.Display

/**
 * 一个显示模式（只保留挑高刷需要的信息，方便单测）。
 */
data class RefreshRateMode(
    val modeId: Int,
    val width: Int,
    val height: Int,
    val refreshRate: Float,
)

/**
 * 在屏幕支持的显示模式里挑一个刷新率更高的模式。
 *
 * 规则：
 * - 只在**当前分辨率**的候选里挑，避免为了高刷悄悄改变分辨率/布局；
 * - 刷新率必须比当前模式高才算值得切换；
 * - 当前模式找不到时退回全局最高刷新率模式。
 */
object RefreshRateSelector {
    private const val EPSILON = 0.01f

    fun pick(modes: List<RefreshRateMode>, currentModeId: Int): RefreshRateMode? {
        if (modes.isEmpty()) return null
        val current = modes.firstOrNull { it.modeId == currentModeId }
            ?: return modes.maxByOrNull { it.refreshRate }
        val higherSameResolution = modes
            .filter { it.width == current.width && it.height == current.height }
            .filter { it.refreshRate > current.refreshRate + EPSILON }
        return higherSameResolution.maxByOrNull { it.refreshRate }
    }
}

/**
 * 按设置请求窗口使用屏幕支持的最高刷新率。
 *
 * Android 只是「声明偏好」，最终是否采用仍由系统/OEM 的省电与刷新率策略决定；
 * 关闭开关时清掉偏好，交回系统默认。
 */
@Suppress("DEPRECATION")
fun Activity.applyPreferredRefreshRate(enabled: Boolean) {
    val currentDisplay: Display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        display ?: windowManager.defaultDisplay
    } else {
        windowManager.defaultDisplay
    }
    val modes = currentDisplay.supportedModes.map {
        RefreshRateMode(it.modeId, it.physicalWidth, it.physicalHeight, it.refreshRate)
    }
    val target = if (enabled) {
        RefreshRateSelector.pick(modes, currentDisplay.mode.modeId)
    } else {
        null
    }
    val targetModeId = target?.modeId ?: 0
    val params = window.attributes
    if (params.preferredDisplayModeId != targetModeId) {
        params.preferredDisplayModeId = targetModeId
        window.attributes = params
    }
}
