package com.zynova.official.fpstheme

import android.content.Context

/**
 * 主题预设表：抄改入口。加一套配色 = 在 [PRESETS] 里加一行，
 * 页面按钮与卡片强调色会自动跟上，不用改 Service。
 *
 * 说明白一件事：插件协议不提供游戏内实时帧率（宿主状态只有实例名 /
 * 版本 / 登录布尔 / 最近世界），所以本插件不显示、也不伪造 FPS 数值；
 * 「帧率」指的是按屏幕刷新率档位选一套顺眼的主题配色，页面里显示的
 * 刷新率来自系统 Display，是面板真实值。
 */
data class ThemePreset(
    val id: String,
    val name: String,
    val primaryArgb: Long,
    val secondaryArgb: Long,
    val tertiaryArgb: Long,
    val hint: String
)

object ThemePresets {
    const val ID_NONE = "none"
    const val PREFS = "fps_theme"
    const val KEY_PRESET = "preset_id"
    const val ACTION_APPLY = "com.zynova.official.fpstheme.APPLY"

    val PRESETS: List<ThemePreset> = listOf(
        ThemePreset("esports", "电竞绿", 0xFF00C853, 0xFF69F0AE, 0xFF00BFA5, "高刷屏首选，启动按钮最醒目"),
        ThemePreset("deepblue", "深空蓝", 0xFF2962FF, 0xFF82B1FF, 0xFF00B0FF, "冷静耐看，夜间不刺眼"),
        ThemePreset("lava", "熔岩橙", 0xFFFF6D00, 0xFFFFAB40, 0xFFFF3D00, "暖色高对比，低刷屏也精神"),
        ThemePreset("sakura", "樱粉", 0xFFEC407A, 0xFFF48FB1, 0xFFAB47BC, "柔和粉紫，配浅色背景"),
        ThemePreset("graphite", "石墨灰", 0xFF546E7A, 0xFF90A4AE, 0xFF78909C, "克制灰调，不抢截图风头")
    )

    fun currentId(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PRESET, PRESETS[0].id) ?: PRESETS[0].id

    fun current(context: Context): ThemePreset? =
        PRESETS.firstOrNull { it.id == currentId(context) }

    fun save(context: Context, id: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_PRESET, id).apply()
    }
}
