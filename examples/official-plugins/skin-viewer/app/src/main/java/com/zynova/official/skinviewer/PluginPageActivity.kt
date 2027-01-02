package com.zynova.official.skinviewer

import android.app.Activity
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.concurrent.Executors

/**
 * 插件页面：输入正版玩家名 -> 查公开皮肤 -> 显示头像/全身正面/原贴图。
 * 协议不给当前账号信息，所以这里不读你的登录账号，只查你输入的名字。
 */
class PluginPageActivity : Activity() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var status: TextView
    private lateinit var faceView: ImageView
    private lateinit var bodyView: ImageView
    private lateinit var rawView: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        root.addView(TextView(this).apply {
            text = "皮肤查看"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "输入正版玩家名查公开皮肤。插件读不到你当前登录的账号" +
                "（协议永不提供账号名/令牌），离线与第三方皮肤站的皮肤查不到。"
            textSize = 14f
            setPadding(0, 16, 0, 16)
        })
        val input = EditText(this).apply {
            hint = "正版玩家名，如 Notch"
            val last = getSharedPreferences(PluginService.PREFS, Context.MODE_PRIVATE)
                .getString(PluginService.KEY_LAST_NAME, null)
            if (!last.isNullOrEmpty()) setText(last)
        }
        root.addView(input)
        root.addView(Button(this).apply {
            text = "查询皮肤"
            setOnClickListener { query(input.text.toString()) }
        })
        status = TextView(this).apply {
            textSize = 15f
            setPadding(0, 16, 0, 16)
        }
        root.addView(status)
        faceView = ImageView(this)
        bodyView = ImageView(this)
        rawView = ImageView(this)
        root.addView(TextView(this).apply { text = "头像" })
        root.addView(faceView)
        root.addView(TextView(this).apply { text = "全身正面" })
        root.addView(bodyView)
        root.addView(TextView(this).apply { text = "皮肤原贴图" })
        root.addView(rawView)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun query(rawName: String) {
        val name = rawName.trim()
        if (name.isEmpty()) {
            status.text = "先输入正版玩家名。"
            return
        }
        status.text = "正在查询 $name …"
        executor.execute {
            val result = SkinApi.fetch(name)
            if (!result.ok) {
                runOnUiThread {
                    if (!isDestroyed) status.text = result.error
                }
                return@execute
            }
            val bytes = SkinApi.downloadBytes(result.skinUrl)
            val bitmap = bytes?.let {
                BitmapFactory.decodeByteArray(it, 0, it.size)
            }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                if (bitmap == null) {
                    status.text = "皮肤图下载失败，稍后再试。"
                    return@runOnUiThread
                }
                getSharedPreferences(PluginService.PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(PluginService.KEY_LAST_NAME, result.playerName)
                    .apply()
                status.text = result.playerName + " 的皮肤（" +
                    (if (result.slim) "纤细模型 Alex" else "经典模型 Steve") + "）"
                faceView.setImageBitmap(SkinRenderer.face(bitmap))
                bodyView.setImageBitmap(
                    SkinRenderer.bodyFront(bitmap, result.slim)
                )
                rawView.setImageBitmap(SkinRenderer.rawScaled(bitmap))
            }
        }
    }
}
