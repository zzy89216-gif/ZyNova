package com.zynova.official.fpstheme

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * 插件自己的全屏页面：显示面板刷新率（系统真实值）与主题预设列表。
 * 点预设 = 保存偏好 + 通知 Service 重新注册主题；禁用插件后宿主
 * 自动撤销主题覆盖，恢复默认配色。
 */
class PluginPageActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        root.addView(TextView(this).apply {
            text = "帧率主题"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = refreshRateText() +
                "\n插件协议不提供游戏内实时帧率，这里不显示 FPS 数值；" +
                "按你的屏幕档位选一套主题配色即可。"
            textSize = 15f
            setPadding(0, 24, 0, 24)
        })
        status = TextView(this).apply { textSize = 15f }
        root.addView(status)
        for (preset in ThemePresets.PRESETS) {
            root.addView(Button(this).apply {
                text = preset.name + "：" + preset.hint
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setOnClickListener { apply(preset.id, preset.name) }
            })
        }
        root.addView(Button(this).apply {
            text = "恢复默认主题（清除覆盖）"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener { apply(ThemePresets.ID_NONE, "默认主题") }
        })
        setContentView(ScrollView(this).apply { addView(root) })
        refreshStatus()
    }

    private fun apply(id: String, name: String) {
        ThemePresets.save(this, id)
        //通知 Service 立即重新注册主题；插件未启用时只记偏好，
        //下次启用（宿主 HELLO）时自动套用。
        startService(Intent(this, PluginService::class.java).apply {
            action = ThemePresets.ACTION_APPLY
        })
        status.text = "已切换为「$name」，回主页看配色变化。"
    }

    private fun refreshStatus() {
        val preset = ThemePresets.current(this)
        status.text = "当前预设：" + (preset?.name ?: "默认主题（未覆盖）")
    }

    private fun refreshRateText(): String {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        } ?: return "读不到屏幕刷新率。"
        val current = display.refreshRate
        val modes = display.supportedModes
            .map { it.refreshRate }
            .distinct()
            .sorted()
            .joinToString(" / ") { formatHz(it) }
        return "当前屏幕刷新率：" + formatHz(current) +
            "（面板支持：" + modes + "）"
    }

    private fun formatHz(hz: Float): String =
        if (hz % 1f == 0f) hz.toInt().toString() + "Hz"
        else String.format("%.1fHz", hz)
}
