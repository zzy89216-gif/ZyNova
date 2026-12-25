/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — 每次冷启动的开场页（v7）
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 *
 * 纯 Compose 动画，不嵌视频：
 *   ① 图标居中出现，约 0.7 秒；
 *   ② 图标左移、「ZyNova」文字落版，约 0.9 秒；
 * 之后自动进入下一步（条款 / 权限 / 解压 / 主界面，由 SplashScreen 的
 * 流程状态机决定）。全屏任意位置点按可跳过。
 *
 * 配色：浅色用现有默认背景色（[backgroundColor]，即主题 surfaceContainer），
 * 深色纯黑；文字浅色用 onSurface、深色用白色。底部小字为作者署名。
 * 图标用现有 Compose 里的启动器图标资源（关于页同款 R.drawable.img_launcher），
 * 不新增图片资源。
 */
package com.movtery.zalithlauncher.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.isLauncherInDarkTheme
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToInt

/** ① 图标居中出现阶段的总时长 */
private const val APPEAR_PHASE_MS = 700L

/** ② 图标左移 + 文字落版阶段的总时长 */
private const val SETTLE_PHASE_MS = 900L

@Composable
fun OpeningSplashScreen(onFinished: () -> Unit) {
    val dark = isLauncherInDarkTheme()
    val reduceMotion = AllSettings.launcherReduceMotion.state

    // ① 出现进度（淡入 + 轻微放大），② 落版进度（图标左移 + 文字淡入滑入）
    val appear = remember { Animatable(0f) }
    val settle = remember { Animatable(0f) }

    // 跳过与自动播完只允许触发一次，避免点按和计时同时到达时重复推进流程
    var finished by remember { mutableStateOf(false) }
    fun finishOnce() {
        if (finished) return
        finished = true
        onFinished()
    }

    LaunchedEffect(Unit) {
        if (reduceMotion) {
            // 减少动态效果：直接落版，短暂停留后进入下一步，点按仍可跳过
            appear.snapTo(1f)
            settle.snapTo(1f)
            delay(350L)
            finishOnce()
            return@LaunchedEffect
        }
        val easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        // ① 图标居中出现（动画 450ms + 停留，合计约 0.7 秒）
        appear.animateTo(1f, tween(durationMillis = 450, easing = easing))
        delay(APPEAR_PHASE_MS - 450L)
        // ② 图标左移 + 文字落版（动画 600ms + 停留，合计约 0.9 秒）
        settle.animateTo(1f, tween(durationMillis = 600, easing = easing))
        delay(SETTLE_PHASE_MS - 600L)
        finishOnce()
    }

    val contentColor = if (dark) Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (dark) Color.Black else backgroundColor())
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { finishOnce() }
    ) {
        // 图标 + 文字按落版进度测宽：进度为 0 时总宽只有图标（图标居中），
        // 进度增长时总宽随之变宽，整组保持居中，图标自然被推向左侧，
        // 文字在图标右侧淡入落版。settle 在测量阶段读取，只触发重新布局。
        Layout(
            content = {
                Image(
                    painter = painterResource(R.drawable.img_launcher),
                    contentDescription = null,
                    modifier = Modifier
                        .size(108.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .graphicsLayer {
                            alpha = appear.value
                            val scale = 0.92f + 0.08f * appear.value
                            scaleX = scale
                            scaleY = scale
                        }
                )
                Text(
                    text = BuildKeys.LAUNCHER_NAME,
                    color = contentColor,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        alpha = settle.value
                        translationX = (1f - settle.value) * 28.dp.toPx()
                    }
                )
            },
            modifier = Modifier.align(Alignment.Center)
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val icon = measurables[0].measure(loose)
            val gap = 26.dp.roundToPx()
            //窄屏/大字体时文字不能把整组撑出屏幕：给文字留出图标+间距后的剩余宽度
            val textMaxWidth = (constraints.maxWidth - icon.width - gap).coerceAtLeast(0)
            val text = measurables[1].measure(
                loose.copy(maxWidth = minOf(loose.maxWidth, textMaxWidth))
            )
            val width = icon.width + ((gap + text.width) * settle.value).roundToInt()
            val height = max(icon.height, text.height)
            layout(width, height) {
                icon.placeRelative(0, (height - icon.height) / 2)
                text.placeRelative(icon.width + gap, (height - text.height) / 2)
            }
        }

        Text(
            text = "BY：忘れ物_zzy",
            color = contentColor.copy(alpha = 0.75f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .graphicsLayer { alpha = appear.value }
        )
    }
}
