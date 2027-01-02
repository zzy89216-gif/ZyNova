package com.zynova.official.fpstheme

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
 * 帧率主题插件 Service：运行在插件自己的进程。
 * 宿主绑定后发 MSG_HOST_HELLO，本插件随即注册主页卡片、套用已保存的
 * 主题预设并订阅实例/游戏事件刷新卡片副标题。
 * 页面里换预设后会 startService 发 ACTION_APPLY，本 Service 收到后
 * 重新注册主题与卡片；宿主未绑定时只记偏好，下次 HELLO 时生效。
 */
class PluginService : Service() {

    private var host: Messenger? = null
    private var currentInstance: String? = null
    private var note: String? = null

    private val incoming = Messenger(Handler(Looper.getMainLooper()) { message ->
        when (message.what) {
            ZyNovaPluginApi.MSG_HOST_HELLO -> {
                host = message.replyTo
                currentInstance =
                    message.data?.getString(ZyNovaPluginApi.STATE_CURRENT_INSTANCE)
                applyTheme()
                registerCard()
                send(ZyNovaPluginApi.MSG_SUBSCRIBE_EVENTS, Bundle().apply {
                    putString(
                        ZyNovaPluginApi.KEY_EVENTS,
                        ZyNovaPluginApi.EVENT_INSTANCE_CHANGED + "," +
                            ZyNovaPluginApi.EVENT_GAME_LAUNCHED + "," +
                            ZyNovaPluginApi.EVENT_GAME_EXITED
                    )
                })
            }
            ZyNovaPluginApi.MSG_CARD_CLICKED -> {
                send(ZyNovaPluginApi.MSG_REQUEST_ACTION, Bundle().apply {
                    putString(
                        ZyNovaPluginApi.KEY_ACTION,
                        ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE
                    )
                })
            }
            ZyNovaPluginApi.MSG_EVENT -> {
                when (message.data?.getString(ZyNovaPluginApi.KEY_EVENT)) {
                    ZyNovaPluginApi.EVENT_INSTANCE_CHANGED -> {
                        currentInstance =
                            message.data?.getString(ZyNovaPluginApi.KEY_INSTANCE)
                        note = null
                    }
                    ZyNovaPluginApi.EVENT_GAME_LAUNCHED -> note = "游戏运行中"
                    ZyNovaPluginApi.EVENT_GAME_EXITED -> note = "游戏已退出"
                }
                registerCard()
            }
            ZyNovaPluginApi.MSG_DISABLE -> host = null
        }
        true
    })

    override fun onBind(intent: Intent?): IBinder = incoming.binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ThemePresets.ACTION_APPLY) {
            applyTheme()
            registerCard()
        }
        return START_NOT_STICKY
    }

    private fun applyTheme() {
        val preset = ThemePresets.current(this)
        if (preset == null) {
            send(ZyNovaPluginApi.MSG_CLEAR_THEME, Bundle())
            return
        }
        send(ZyNovaPluginApi.MSG_REGISTER_THEME, Bundle().apply {
            putLong(ZyNovaPluginApi.KEY_PRIMARY_ARGB, preset.primaryArgb)
            putLong(ZyNovaPluginApi.KEY_SECONDARY_ARGB, preset.secondaryArgb)
            putLong(ZyNovaPluginApi.KEY_TERTIARY_ARGB, preset.tertiaryArgb)
        })
    }

    private fun registerCard() {
        val preset = ThemePresets.current(this)
        val presetText = preset?.name ?: "默认主题"
        val instanceText = currentInstance ?: "未选择实例"
        val subtitle = if (note != null) {
            "$presetText · $instanceText · $note（点按换主题）"
        } else {
            "$presetText · $instanceText（点按换主题）"
        }
        send(ZyNovaPluginApi.MSG_REGISTER_CARD, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_CARD_ID, "fps_theme_card")
            putString(ZyNovaPluginApi.KEY_TITLE, "帧率主题")
            putString(ZyNovaPluginApi.KEY_SUBTITLE, subtitle)
            putLong(
                ZyNovaPluginApi.KEY_ACCENT_ARGB,
                preset?.primaryArgb ?: 0xFF546E7A
            )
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
