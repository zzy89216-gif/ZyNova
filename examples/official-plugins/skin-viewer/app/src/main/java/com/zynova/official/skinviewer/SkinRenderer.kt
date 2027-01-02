package com.zynova.official.skinviewer

import android.graphics.Bitmap
import android.graphics.Canvas

/**
 * 把皮肤贴图（64x64 现代格式 / 64x32 旧格式）拼成正面预览：
 * 头像（脸+帽层）与全身正面（头/躯干/手臂/腿 + 外层）。
 * 纯本地 Bitmap 裁剪合成，不联网。坐标为 Minecraft 皮肤布局标准正面面。
 */
object SkinRenderer {

    fun face(skin: Bitmap, scale: Int = 16): Bitmap {
        val base = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(base)
        canvas.drawBitmap(crop(skin, 8, 8, 8, 8), 0f, 0f, null)
        canvas.drawBitmap(crop(skin, 40, 8, 8, 8), 0f, 0f, null)
        return Bitmap.createScaledBitmap(base, 8 * scale, 8 * scale, false)
    }

    fun bodyFront(skin: Bitmap, slim: Boolean, scale: Int = 12): Bitmap {
        val modern = skin.height >= 64
        val armWidth = if (slim) 3 else 4
        val base = Bitmap.createBitmap(16, 32, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(base)
        //头 + 帽层
        canvas.drawBitmap(crop(skin, 8, 8, 8, 8), 4f, 0f, null)
        canvas.drawBitmap(crop(skin, 40, 8, 8, 8), 4f, 0f, null)
        //躯干 + 外套层
        canvas.drawBitmap(crop(skin, 20, 20, 8, 12), 4f, 8f, null)
        if (modern) canvas.drawBitmap(crop(skin, 20, 36, 8, 12), 4f, 8f, null)
        //右臂（画面左侧）+ 袖层；slim 手臂宽 3，靠躯干对齐
        val rightArmX = (4 - armWidth).toFloat()
        canvas.drawBitmap(crop(skin, 44, 20, armWidth, 12), rightArmX, 8f, null)
        if (modern) {
            canvas.drawBitmap(crop(skin, 44, 36, armWidth, 12), rightArmX, 8f, null)
        }
        //左臂（画面右侧）+ 袖层；旧格式没有左肢，镜像右臂
        if (modern) {
            canvas.drawBitmap(crop(skin, 36, 52, armWidth, 12), 12f, 8f, null)
            canvas.drawBitmap(crop(skin, 52, 52, armWidth, 12), 12f, 8f, null)
        } else {
            canvas.drawBitmap(
                mirror(crop(skin, 44, 20, armWidth, 12)), 12f, 8f, null
            )
        }
        //右腿 + 裤层
        canvas.drawBitmap(crop(skin, 4, 20, 4, 12), 4f, 20f, null)
        if (modern) canvas.drawBitmap(crop(skin, 4, 36, 4, 12), 4f, 20f, null)
        //左腿 + 裤层；旧格式镜像右腿
        if (modern) {
            canvas.drawBitmap(crop(skin, 20, 52, 4, 12), 8f, 20f, null)
            canvas.drawBitmap(crop(skin, 4, 52, 4, 12), 8f, 20f, null)
        } else {
            canvas.drawBitmap(mirror(crop(skin, 4, 20, 4, 12)), 8f, 20f, null)
        }
        return Bitmap.createScaledBitmap(base, 16 * scale, 32 * scale, false)
    }

    fun rawScaled(skin: Bitmap, scale: Int = 6): Bitmap =
        Bitmap.createScaledBitmap(
            skin, skin.width * scale, skin.height * scale, false
        )

    private fun crop(skin: Bitmap, x: Int, y: Int, width: Int, height: Int): Bitmap {
        val safeX = x.coerceIn(0, (skin.width - 1).coerceAtLeast(0))
        val safeY = y.coerceIn(0, (skin.height - 1).coerceAtLeast(0))
        val safeW = width.coerceAtMost(skin.width - safeX).coerceAtLeast(1)
        val safeH = height.coerceAtMost(skin.height - safeY).coerceAtLeast(1)
        return Bitmap.createBitmap(skin, safeX, safeY, safeW, safeH)
    }

    private fun mirror(source: Bitmap): Bitmap {
        val result = Bitmap.createBitmap(
            source.width, source.height, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(result)
        canvas.scale(-1f, 1f, source.width / 2f, 0f)
        canvas.drawBitmap(source, 0f, 0f, null)
        return result
    }
}
