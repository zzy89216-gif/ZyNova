package com.example.zynovaplugin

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
 * 示例插件 Service：运行在插件自己的进程。
 * 宿主绑定后发 MSG_HOST_HELLO（replyTo = 宿主 Messenger），
 * 本插件随后注册主页卡片、主题覆盖并订阅事件。
 */
class PluginService : Service() {

    private var host: Messenger? = null
    private var clickCount = 0

    private val incoming = Messenger(Handler(Looper.getMainLooper()) { message ->
        when (message.what) {
            ZyNovaPluginApi.MSG_HOST_HELLO -> {
                host = message.replyTo
                val instance = message.data
                    ?.getString(ZyNovaPluginApi.STATE_CURRENT_INSTANCE) ?: "未选择"
                registerCard("当前实例：$instance（点我计数）")
                send(ZyNovaPluginApi.MSG_REGISTER_THEME, Bundle().apply {
                    putLong(ZyNovaPluginApi.KEY_PRIMARY_ARGB, 0xFF6750A4)
                })
                send(ZyNovaPluginApi.MSG_SUBSCRIBE_EVENTS, Bundle().apply {
                    putString(
                        ZyNovaPluginApi.KEY_EVENTS,
                        ZyNovaPluginApi.EVENT_INSTANCE_CHANGED + "," +
                            ZyNovaPluginApi.EVENT_GAME_LAUNCHED
                    )
                })
            }
            ZyNovaPluginApi.MSG_CARD_CLICKED -> {
                clickCount++
                registerCard("已点击 $clickCount 次（长按无用，点开页面看）")
                if (clickCount >= 3) {
                    //请求宿主打开插件自己的全屏页面
                    send(ZyNovaPluginApi.MSG_REQUEST_ACTION, Bundle().apply {
                        putString(
                            ZyNovaPluginApi.KEY_ACTION,
                            ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE
                        )
                    })
                    clickCount = 0
                }
            }
            ZyNovaPluginApi.MSG_EVENT -> {
                val event = message.data?.getString(ZyNovaPluginApi.KEY_EVENT)
                val instance = message.data?.getString(ZyNovaPluginApi.KEY_INSTANCE)
                registerCard("事件：$event ${instance ?: ""}")
            }
            ZyNovaPluginApi.MSG_DISABLE -> {
                host = null
            }
        }
        true
    })

    override fun onBind(intent: Intent?): IBinder = incoming.binder

    private fun registerCard(subtitle: String) {
        send(ZyNovaPluginApi.MSG_REGISTER_CARD, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_CARD_ID, "sample_card")
            putString(ZyNovaPluginApi.KEY_TITLE, "示例插件")
            putString(ZyNovaPluginApi.KEY_SUBTITLE, subtitle)
            putLong(ZyNovaPluginApi.KEY_ACCENT_ARGB, 0xFF6750A4)
        })
    }

    private fun send(what: Int, data: Bundle) {
        try {
            host?.send(Message.obtain(null, what).apply { this.data = data })
        } catch (t: Throwable) {
            //宿主已断开时忽略
        }
    }
}
