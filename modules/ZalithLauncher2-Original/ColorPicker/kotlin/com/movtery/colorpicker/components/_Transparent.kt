/*
 * Provenance: ZalithLauncher2-Original （上游原样）
 * Source: ZalithLauncher2 upstream, unmodified except this provenance header.
 * Copyright: upstream authors (see original header below, if any).
 * License: GPL-3.0. ZyNova Additional Terms do not apply to this file.
 */
package com.movtery.colorpicker.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect

/**
 * 绘制透明棋盘格背景。
 * @param width 宽度
 * @param height 高度
 * @param gridSize 网格大小 Px
 */
internal fun DrawScope.transparentCheckerBackground(
    width: Float,
    height: Float,
    gridSize: Float = 20f
) {
    val numCols = (width / gridSize).toInt() + 1
    val numRows = (height / gridSize).toInt() + 1

    clipRect(0f, 0f, width, height) {
        for (row in 0 until numRows) {
            for (col in 0 until numCols) {
                val isGray = (row + col) % 2 == 0
                drawRect(
                    color = if (isGray) Color(0xFFE0E0E0) else Color.White,
                    topLeft = Offset(col * gridSize, row * gridSize),
                    size = Size(gridSize, gridSize)
                )
            }
        }
    }
}