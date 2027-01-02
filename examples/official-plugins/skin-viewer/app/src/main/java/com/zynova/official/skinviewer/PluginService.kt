package com.zynova.official.skinviewer

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import com.zynova.plugin.api.ZyNovaPluginApi

/**
 * 皮肤查看插件 Service：只注册主页卡片，不联网、不读账号。
 * 卡片显示上次查询的玩家名（存插件自己偏好里），点按打开页面。
 */
class PluginService : Service() {

    private var host: Messenger? = null

    private val incoming = Messenger(Handler(Looper.getMainLooper()) { message ->
        when (message.what) {
            ZyNovaPluginApi.MSG_HOST_HELLO -> {
                host = message.replyTo
                registerCard()
            }
            ZyNovaPluginApi.MSG_CARD_CLICKED -> {
                send(ZyNovaPluginApi.MSG_REQUEST_ACTION, Bundle().apply {
                    putString(
                        ZyNovaPluginApi.KEY_ACTION,
                        ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE
                    )
                })
            }
            ZyNovaPluginApi.MSG_DISABLE -> host = null
        }
        true
    })

    override fun onBind(intent: Intent?): IBinder = incoming.binder

    private fun registerCard() {
        val last = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LAST_NAME, null)
        val subtitle = if (last.isNullOrEmpty()) {
            "点按输入正版玩家名查皮肤"
        } else {
            "上次查询：$last（点按再查）"
        }
        send(ZyNovaPluginApi.MSG_REGISTER_CARD, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_CARD_ID, "skin_viewer_card")
            putString(ZyNovaPluginApi.KEY_TITLE, "皮肤查看")
            putString(ZyNovaPluginApi.KEY_SUBTITLE, subtitle)
            putLong(ZyNovaPluginApi.KEY_ACCENT_ARGB, 0xFF7B1FA2)
        })
    }

    private fun send(what: Int, data: Bundle) {
        try {
            host?.send(Message.obtain(null, what).apply { this.data = data })
        } catch (t: Throwable) {
            //宿主已断开时忽略，下次 HELLO 会重新注册
        }
    }

    companion object {
        const val PREFS = "skin_viewer"
        const val KEY_LAST_NAME = "last_player_name"
    }
}
