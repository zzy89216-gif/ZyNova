/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.viewmodel.influencedByBackground

/**
 * 降低颜色的饱和度
 */
fun Color.desaturate(factor: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(this.toArgb(), hsv)
    hsv[1] *= factor.coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

/**
 * 卡片类底色的最低不透明度。
 *
 * 背景图本身照常显示（不透明度 / 模糊设置不动），但卡片底色不能跟着
 * 拉到 20%~80%：那样背景图案会透进卡片、文字发糊，而且有的卡片传
 * `influencedByBackground = false` 是全不透明、有的跟着设置走，
 * 同一页深浅不一。卡片统一至少 94%，只留一点背景感，文字保持清楚。
 */
const val CARD_MIN_ALPHA = 0.94f

/**
 * 受背景内容影响的颜色，设置背景内容时，支持调整不透明度用于适配背景内容画面
 * @param influencedAlpha 受影响时，调整的 alpha 值（不低于 [CARD_MIN_ALPHA]）
 */
@Composable
fun influencedByBackgroundColor(
    color: Color,
    influencedAlpha: Float = AllSettings.launcherBackgroundOpacity.state.toFloat() / 100f,
    enabled: Boolean = true
): Color {
    return influencedByBackground(
        value = color,
        influenced = color.copy(alpha = influencedAlpha.coerceIn(CARD_MIN_ALPHA, 1f)),
        enabled = enabled
    )
}
