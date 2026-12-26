package com.example.starlingplugin

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import com.zynova.plugin.api.ZyNovaPluginApi

/**
 * Starling Rust 版示范插件 Service：运行在插件自己的进程。
 *
 * 宿主只负责入口与启动：本插件注册 starling 引擎（入口在
 * ZyNova 下载页、与 Minecraft 26.3 放在一起）、下载页导航
 * 入口与说明卡片、账户类型入口。引擎本体在插件进程运行，
 * 数据独立在公共目录 ZyNova/Starling/，存档/模组/键位/
 * 触控全是 Starling 独立一套。
 *
 * 账号互通、不读密钥：宿主只给 logged_in 布尔，永不给令牌。
 * 插件据此提示用同一微软账号在 Starling 内登录，令牌在
 * 插件/引擎自己进程内 Keystore 密封保管，两边互不读取。
 */
class StarlingPluginService : Service() {

    private var host: Messenger? = null

    private val incoming = Messenger(Handler(Looper.getMainLooper()) { message ->
        when (message.what) {
            ZyNovaPluginApi.MSG_HOST_HELLO -> {
                host = message.replyTo
                val loggedIn = message.data
                    ?.getBoolean(ZyNovaPluginApi.STATE_LOGGED_IN) ?: false
                registerEngine(loggedIn)
                registerDownloadEntry()
                registerVersionEntry()
                registerDownloadSurface(loggedIn)
                registerAccountType()
                send(ZyNovaPluginApi.MSG_SUBSCRIBE_EVENTS, Bundle().apply {
                    putString(
                        ZyNovaPluginApi.KEY_EVENTS,
                        ZyNovaPluginApi.EVENT_ACCOUNT_CHANGED
                    )
                })
            }
            ZyNovaPluginApi.MSG_EVENT -> {
                //账号状态变化只刷新文案，不读任何令牌
                send(ZyNovaPluginApi.MSG_REQUEST_STATE, Bundle())
            }
            ZyNovaPluginApi.MSG_STATE -> {
                val loggedIn = message.data
                    ?.getBoolean(ZyNovaPluginApi.STATE_LOGGED_IN) ?: false
                registerEngine(loggedIn)
                registerDownloadSurface(loggedIn)
            }
            ZyNovaPluginApi.MSG_SURFACE_BUTTON -> {
                //下载页说明卡片按钮：请求宿主打开插件页面
                if (message.data?.getString(ZyNovaPluginApi.KEY_BUTTON_ID) ==
                    "starling_open"
                ) {
                    send(ZyNovaPluginApi.MSG_REQUEST_ACTION, Bundle().apply {
                        putString(
                            ZyNovaPluginApi.KEY_ACTION,
                            ZyNovaPluginApi.ACTION_LAUNCH_ENGINE
                        )
                        putString(ZyNovaPluginApi.KEY_TARGET, ENGINE_ID)
                    })
                }
            }
            ZyNovaPluginApi.MSG_DISABLE -> host = null
        }
        true
    })

    override fun onBind(intent: Intent?): IBinder = incoming.binder

    private fun registerEngine(loggedIn: Boolean) {
        send(ZyNovaPluginApi.MSG_REGISTER_ENGINE, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_ENGINE_ID, ENGINE_ID)
            putString(ZyNovaPluginApi.KEY_TITLE, "Starling（Rust 重写版）")
            putString(
                ZyNovaPluginApi.KEY_SUBTITLE,
                if (loggedIn) {
                    "非官方插件 · 只玩 26.3 · 数据独立 ZyNova/Starling/"
                } else {
                    "非官方插件 · 只玩 26.3 · 请先在 ZyNova 登录微软账号"
                }
            )
            putString(ZyNovaPluginApi.KEY_VERSION_SUPPORT, "Minecraft 26.3")
        })
    }

    private fun registerDownloadEntry()
                registerVersionEntry() {
        send(ZyNovaPluginApi.MSG_REGISTER_NAV_ENTRY, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_ENTRY_ID, "starling_download")
            putString(ZyNovaPluginApi.KEY_TITLE, "Starling Rust 版")
            putString(
                ZyNovaPluginApi.KEY_SUBTITLE,
                "下载页入口 · 只玩 26.3 · arm64-v8a"
            )
            putString(ZyNovaPluginApi.KEY_SURFACE, ZyNovaPluginApi.SURFACE_DOWNLOAD)
        })
    }

    private fun registerVersionEntry() {
        //版本管理直接看到 Rust 版条目，可选择启动
        send(ZyNovaPluginApi.MSG_REGISTER_NAV_ENTRY, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_ENTRY_ID, "starling_version")
            putString(ZyNovaPluginApi.KEY_TITLE, "Starling Rust 版 26.3")
            putString(
                ZyNovaPluginApi.KEY_SUBTITLE,
                "版本管理条目 · 只玩 26.3 · arm64-v8a · 点击启动"
            )
            putString(ZyNovaPluginApi.KEY_SURFACE, ZyNovaPluginApi.SURFACE_INSTANCES)
        })
    }

    private fun registerDownloadSurface(loggedIn: Boolean) {
        //布局只是数据，宿主校验渲染；按钮点击回调 button_id
        val accountLine = if (loggedIn) {
            "已检测到 ZyNova 登录态，打开后用同一微软账号登录。"
        } else {
            "尚未登录：先在 ZyNova 登录微软账号，再打开。"
        }
        val layoutJson = """
            {
              "name": "Starling Rust 版",
              "layout": [
                { "type": "title", "text": "Starling（Rust 重写版）" },
                { "type": "text", "text": "非官方插件，只玩 Minecraft 26.3，首次打开需准备约 2GB 游戏文件。$accountLine 数据独立在 ZyNova/Starling/，存档模组键位不互通。完全免费、无广告。" },
                { "type": "button", "text": "打开 Starling", "id": "starling_open",
                  "action": "plugin_callback" }
              ]
            }
        """.trimIndent()
        send(ZyNovaPluginApi.MSG_REGISTER_SURFACE, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_SURFACE, ZyNovaPluginApi.SURFACE_DOWNLOAD)
            putString(ZyNovaPluginApi.KEY_LAYOUT_JSON, layoutJson)
        })
    }

    private fun registerAccountType() {
        //只注册账户类型与登录入口，永不读取密钥/令牌
        send(ZyNovaPluginApi.MSG_REGISTER_DOMAIN_EXTENSION, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_KIND, "account_type")
            putString(ZyNovaPluginApi.KEY_ENTRY_ID, "starling_microsoft")
            putString(ZyNovaPluginApi.KEY_TITLE, "Starling 微软账号")
            putString(
                ZyNovaPluginApi.KEY_SUBTITLE,
                "与 ZyNova 同一账号在引擎内登录，令牌互不读取"
            )
            putString(ZyNovaPluginApi.KEY_TARGET, ENGINE_ID)
        })
    }

    private fun send(what: Int, data: Bundle) {
        try {
            host?.send(Message.obtain(null, what).apply { this.data = data })
        } catch (t: Throwable) {
            //宿主已断开时忽略
        }
    }

    companion object {
        const val ENGINE_ID: String = "starling"
    }
}
