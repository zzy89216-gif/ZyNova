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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.cardShape
import com.movtery.zalithlauncher.ui.theme.cardTitleColor
import com.movtery.zalithlauncher.ui.theme.onCardColor

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 *
 * @param fillContentWidth 玻璃内容层是否铺满卡片宽度（默认 `true`）。
 * 卡片本身被外部约束成定宽（设置页 / 列表项）时必须保持 `true`，否则短内容的卡片会出现
 * 「玻璃层只铺了一半、右半边露出卡片底色」的接缝。
 * **按内容收缩、居中悬浮的卡片要传 `false`**：内层的 `fillMaxWidth` 会把卡片顶到可用宽度，
 * 看起来就像被异常拉伸（游戏内「游戏正在运行」提示卡，议题 #66）。
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = cardShape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor()
    ),
    elevation: CardElevation = CardDefaults.cardElevation(),
    blur: Int = AllSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    fillContentWidth: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
    ) {
        Column(
            //显式裁到卡片形状：模糊与动态高光都画在这一层上，
            //不能依赖 Card 的裁剪（阴影/elevation 下会出现方角溢出）
            //⚠️ 默认必须 fillMaxWidth：这一层默认按**内容**宽度收缩，
            //「操作审计」这种只有一个短句的卡片会出现「玻璃层只铺了一半、右半边露出卡片底色」的接缝，
            //看起来像卡片宽度不一致 / 文字跑出卡片。铺满后所有卡片宽度一致。
            //只有「卡片本身就该按内容收缩」的场景（居中悬浮的提示卡）才关掉，见参数说明。
            modifier = Modifier
                .then(if (fillContentWidth) Modifier.fillMaxWidth() else Modifier)
                .clip(shape)
                .backgroundGlass(blur, colors.containerColor, influencedByBackground),
            content = content
        )
    }
}

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 *
 * @param fillContentWidth 同另一个重载：玻璃内容层是否铺满卡片宽度（默认 `true`）；
 * 居中悬浮、按内容收缩的卡片要传 `false`。
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = cardShape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor(),
        disabledContainerColor = cardColor(influencedByBackground)
    ),
    elevation: CardElevation = CardDefaults.cardElevation(),
    blur: Int = AllSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    fillContentWidth: Boolean = true,
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    //统一的卡片按压反馈：按下时轻微缩小，抬起后回弹，
    //让「我刚点的这一下已经生效了」有一个直观的视觉回应。
    //开启「减少动态效果」时完全不缩放（不只是把时长改短）。
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = AllSettings.launcherReduceMotion.state
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) 0.97f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "BackgroundCardPressScale"
    )

    Card(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        Column(
            //同上：玻璃层要铺满整张卡片，否则短内容的卡片会出现半宽接缝；
            //居中悬浮、按内容收缩的卡片才传 fillContentWidth = false。
            modifier = Modifier
                .then(if (fillContentWidth) Modifier.fillMaxWidth() else Modifier)
                .clip(shape)
                .backgroundGlass(blur, colors.containerColor, influencedByBackground),
            content = content
        )
    }
}

/**
 * 全局玻璃表面：裸 [Surface] 的统一替代。
 *
 * 背景图只在背景层统一模糊一次（见 `Background`），卡片 / 面板 / 胶囊的玻璃感
 * 由 [backgroundGlass] 的单色渐变 + 1px 亮边表达，深色用白色系、浅色用黑色系，
 * 强度跟随「玻璃强度」设置。以前不少主要界面直接用裸 [Surface] + [cardColor]，
 * 只有半透明底色、没有玻璃层，和 [BackgroundCard] 摆在一起深浅 / 边缘都不一致；
 * 这类位置统一改走本组件，底色仍由调用方传（默认 [cardColor]，跟随背景不透明度，
 * 悬浮胶囊 / 对话框传 `cardColor(false)` 保持可读性），玻璃层恒定叠加。
 *
 * 内容不是 [ColumnScope] 的位置（Row 列表项、胶囊、对话框）用本组件；
 * 纵向卡片继续用 [BackgroundCard]，两者是同一套材质。
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = cardShape,
    color: Color = cardColor(),
    contentColor: Color = onCardColor(),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    blur: Int = AllSettings.backgroundBlur.state,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .backgroundGlass(blur, color, influencedByBackground),
            content = { content() }
        )
    }
}

/** [GlassSurface] 的可点击版本，用法与可点击 [Surface] 一致。 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = cardShape,
    color: Color = cardColor(),
    contentColor: Color = onCardColor(),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    blur: Int = AllSettings.backgroundBlur.state,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border,
        enabled = enabled,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .backgroundGlass(blur, color, influencedByBackground),
            content = { content() }
        )
    }
}

/**
 * 适合在背景卡片组件顶部使用的标题栏Layout
 * @param alpha 组件背景颜色不透明度
 */
@Composable
fun CardTitleLayout(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    alpha: Float = 0.5f,
    color: Color = influencedByBackgroundColor(
        color = cardTitleColor(alpha),
        enabled = influencedByBackground
    ),
    contentColor: Color = onCardColor(),
    blur: Int = AllSettings.backgroundBlur.state,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = color,
            contentColor = contentColor,
        ) {
            Column(
                modifier = Modifier.backgroundGlass(blur, color, influencedByBackground),
                content = content
            )
        }
        HorizontalDivider(modifier = Modifier.fillMaxWidth())
    }
}