/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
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
 * along with this program. If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.AllSettings

/**
 * 按「卡片圆角」设置生成新版形状体系
 *
 * 27.10.2 起圆角不再是写死的常量，而是外观相关设置暴露给用户的参数
 * （[AllSettings.launcherCornerRadius]，12~36dp，默认 36dp）。
 * 其余槽位按固定比例跟随主圆角，保证「卡片圆了、对话框还是方的」不会出现：
 *
 * | 槽位 | 与主圆角的关系 |
 * |---|---|
 * | extraSmall | ×0.60 |
 * | small | ×0.85 |
 * | medium（卡片）| ×1.00 |
 * | large（按钮/菜单项等大控件）| ×1.20 |
 * | extraLarge（面板/对话框/胶囊）| ×1.45 |
 *
 * 卡片圆角就是设置值本身（medium 槽位）：设置文案「卡片与面板圆角」承诺的
 * 数值与实际卡片一致。所有卡片（启动 / 收藏 / 设置 / 列表项等）统一走
 * [cardShape] / [cardCornerRadius]，不要在界面里写死 dp 或借用 large/extraLarge，
 * 否则用户改了圆角设置，只有部分界面跟随。
 */
@Composable
fun modernShapes(radius: Int = AllSettings.launcherCornerRadius.state): Shapes {
    val card = radius.dp
    return Shapes(
        extraSmall = RoundedCornerShape(card * 0.60f),
        small = RoundedCornerShape(card * 0.85f),
        medium = RoundedCornerShape(card),
        large = RoundedCornerShape(card * 1.20f),
        extraLarge = RoundedCornerShape(card * 1.45f)
    )
}

/**
 * 全局卡片形状：唯一规范入口（= [modernShapes] 的 medium 槽位）。
 * BackgroundCard / GlassSurface 的默认形状即此值；界面里需要显式传
 * shape 时也传它，不要写死 RoundedCornerShape(xx.dp)。
 */
val cardShape: RoundedCornerShape
    @Composable get() = RoundedCornerShape(cardCornerRadius)

/** 全局卡片圆角半径（分段拼接卡片的外角等需要 Dp 的场景用）。 */
val cardCornerRadius: androidx.compose.ui.unit.Dp
    @Composable get() = AllSettings.launcherCornerRadius.state.dp

/**
 * ZyNova 经典形状体系（界面世代 = 旧版）
 *
 * 与 27.3.0 之前完全一致：Material 默认圆角。
 * 用户切到「旧版」界面时圆角会回到这里，**可以随时切回新版**。
 */
val ClassicShapes = Shapes()
