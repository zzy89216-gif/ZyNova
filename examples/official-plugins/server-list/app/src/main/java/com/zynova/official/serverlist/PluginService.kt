package com.zynova.official.serverlist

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
 * 服务器列表插件 Service：只注册主页卡片，不在后台联网 ping
 * （省电、也不偷偷发请求；ping 只在用户打开页面点刷新时发生）。
 * 卡片副标题显示已保存台数，点按打开插件页面。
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
        val count = ServerStore.load(this).size
        val subtitle = if (count == 0) {
            "还没有保存服务器，点按添加"
        } else {
            "已保存 $count 台服务器，点按查看在线状态"
        }
        send(ZyNovaPluginApi.MSG_REGISTER_CARD, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_CARD_ID, "server_list_card")
            putString(ZyNovaPluginApi.KEY_TITLE, "服务器列表")
            putString(ZyNovaPluginApi.KEY_SUBTITLE, subtitle)
            putLong(ZyNovaPluginApi.KEY_ACCENT_ARGB, 0xFF00897B)
        })
    }

    private fun send(what: Int, data: Bundle) {
        try {
            host?.send(Message.obtain(null, what).apply { this.data = data })
        } catch (t: Throwable) {
            //宿主已断开时忽略，下次 HELLO 会重新注册
        }
    }
}
