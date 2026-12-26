package com.example.starlingplugin

import android.app.Activity
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import com.zynova.plugin.api.ZyNovaPluginApi
import java.io.File

/**
 * 插件全屏页面：引擎入口点击打开（带 engine_id）。
 * 正式插件在这里拉起 Starling 引擎自己的界面（插件进程内），
 * 键位/触控保持 Starling 原生适配；示范版只显示状态与声明，
 * 不随包分发 Starling 本体。
 */
class StarlingPageActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engineId = intent?.getStringExtra(ZyNovaPluginApi.KEY_ENGINE_ID)
        //数据独立：公共目录 ZyNova/Starling/，与 .Minecraft 并列。
        //只建目录不删任何用户文件，卸载插件数据保留。
        val dataDir = File("/storage/emulated/0/ZyNova/Starling")
        val dirState = runCatching {
            if (!dataDir.exists()) dataDir.mkdirs()
            if (dataDir.isDirectory) "已就绪" else "未就绪（检查存储权限）"
        }.getOrDefault("未就绪（检查存储权限）")

        val text = TextView(this).apply {
            text = """
                Starling（Rust 重写版）示范插件

                引擎：${engineId ?: "starling"} · 只玩 Minecraft 26.3
                数据目录：ZyNova/Starling/（$dirState）
                存档、模组、键位、触控独立一套，与 ZyNova 不互通。
                首次打开需准备约 2GB 游戏文件，仅 arm64-v8a。

                账号：用与 ZyNova 相同的微软账号在 Starling 内登录。
                插件读不到 ZyNova 的账号令牌与任何密钥，两边令牌
                各自密封保管、互不读取。

                示范版未随包分发 Starling 本体：正式插件把官方构建
                产物放进插件包后，在此拉起引擎界面。

                基于 Starling（PolyForm Shield 1.0.0 + Starling
                Additional Terms），非官方，原仓库：
                https://github.com/starling-client/starling
                完全免费、无广告、无付费解锁。
            """.trimIndent()
            textSize = 16f
            setPadding(48, 48, 48, 48)
        }
        setContentView(ScrollView(this).apply { addView(text) })
    }
}
