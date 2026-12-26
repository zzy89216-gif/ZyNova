package com.example.starlingplugin

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import com.zynova.plugin.api.ZyNovaPluginApi
import java.io.File

/**
 * 真插件页面：包内嵌 Starling 官方构建产物（构建时下载并校验哈希）。
 * 已装 Starling 直接启动；未装解出到 ZyNova/Starling/ 调系统安装器。
 * 账号互通不读密钥：用同一微软账号在 Starling 内登录。
 */
class StarlingPageActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engineId = intent?.getStringExtra(ZyNovaPluginApi.KEY_ENGINE_ID) ?: "starling"
        val dataDir = File("/storage/emulated/0/ZyNova/Starling")
        runCatching { if (!dataDir.exists()) dataDir.mkdirs() }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        layout.addView(TextView(this).apply {
            text = """
                Starling（Rust 重写版）插件

                引擎：$engineId · 只玩 Minecraft 26.3 · 仅 arm64-v8a
                数据目录：ZyNova/Starling/，存档、模组、键位、触控
                独立一套，与 ZyNova 不互通，卸载不删数据。
                首次打开需准备约 2GB 游戏文件。

                账号：用与 ZyNova 相同的微软账号在 Starling 内登录。
                插件读不到 ZyNova 的账号令牌与任何密钥。

                基于 Starling（PolyForm Shield 1.0.0 + Starling
                Additional Terms），非官方，原仓库：
                https://github.com/starling-client/starling
                完全免费、无广告、无付费解锁。
            """.trimIndent()
            textSize = 16f
        })
        layout.addView(Button(this).apply {
            text = if (isStarlingInstalled()) "打开 Starling" else "安装并打开 Starling"
            setOnClickListener { launchOrInstall(dataDir) }
        })
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun isStarlingInstalled(): Boolean =
        runCatching { packageManager.getPackageInfo(STARLING_PACKAGE, 0); true }
            .getOrDefault(false)

    private fun launchOrInstall(dataDir: File) {
        packageManager.getLaunchIntentForPackage(STARLING_PACKAGE)?.let {
            startActivity(it); return
        }
        if (!packageManager.canRequestPackageInstalls()) {
            Toast.makeText(this, "请允许安装未知应用后重试", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:$packageName")))
            return
        }
        runCatching {
            val apk = File(dataDir, ASSET_NAME)
            if (!apk.exists() || apk.length() == 0L) {
                assets.open("starling/$ASSET_NAME").use { input ->
                    apk.outputStream().use { input.copyTo(it) }
                }
            }
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", apk)
            startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }.onFailure {
            Toast.makeText(this, "解出安装包失败：${it.message}", Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        const val STARLING_PACKAGE = "io.github.juanluci.starling"
        const val ASSET_NAME = "starling-0.9.3-arm64-v8a.apk"
    }
}
