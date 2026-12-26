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
                registerExtensions()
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
            ZyNovaPluginApi.MSG_REQUEST_HOME_LAYOUT -> {
                //编程模式：用代码动态生成首界面布局（与用户 DSL 同构 JSON，
                //可含 shell 段）。宿主校验后渲染，按钮点击回调 button_id。
                //注意：启用本示例会接管首界面布局，禁用插件即回退。
                registerHomeLayout(
                    message.data?.getString(ZyNovaPluginApi.KEY_REQUEST_ID)
                )
            }
            ZyNovaPluginApi.MSG_HOME_LAYOUT_BUTTON -> {
                val buttonId = message.data
                    ?.getString(ZyNovaPluginApi.KEY_BUTTON_ID)
                if (buttonId == "sample_hello") {
                    clickCount++
                    registerCard("主页按钮已点 $clickCount 次")
                    registerHomeLayout(null)
                }
            }
            ZyNovaPluginApi.MSG_DISABLE -> {
                host = null
            }
        }
        true
    })

    override fun onBind(intent: Intent?): IBinder = incoming.binder

    /** API v2 全面开放示范：Java 注册 + C/C++ / Rust 原生信息。 */
    private fun registerExtensions() {
        send(ZyNovaPluginApi.MSG_REGISTER_ENGINE, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_ENGINE_ID, "native_sample")
            putString(ZyNovaPluginApi.KEY_TITLE, "原生引擎示范")
            putString(
                ZyNovaPluginApi.KEY_SUBTITLE,
                NativeBridge.engineInfoOrFallback()
            )
        })
        send(ZyNovaPluginApi.MSG_REGISTER_ENGINE, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_ENGINE_ID, "rust_sample")
            putString(ZyNovaPluginApi.KEY_TITLE, "Rust 引擎示范")
            putString(
                ZyNovaPluginApi.KEY_SUBTITLE,
                RustBridge.engineInfoOrFallback()
            )
        })
        send(ZyNovaPluginApi.MSG_REGISTER_NAV_ENTRY, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_ENTRY_ID, "sample_nav")
            putString(ZyNovaPluginApi.KEY_TITLE, "示例入口")
            putString(ZyNovaPluginApi.KEY_SURFACE, ZyNovaPluginApi.SURFACE_DOWNLOAD)
        })
        send(ZyNovaPluginApi.MSG_REGISTER_SETTINGS_ENTRY, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_ENTRY_ID, "sample_settings")
            putString(ZyNovaPluginApi.KEY_TITLE, "示例设置条目")
        })
        //下载钩子示范（注释掉的镜像请换成你自己的 https 镜像）：
        //send(MSG_REGISTER_DOWNLOAD_RULE, Bundle().apply {
        //    putString(KEY_URL_PREFIX, "https://libraries.minecraft.net/")
        //    putString(KEY_MIRROR_PREFIX, "https://mirror.example.com/libraries/")
        //})
        //启动钩子示范：含密钥字样的参数会被宿主拒绝
        //send(MSG_REGISTER_LAUNCH_HOOK, Bundle().apply {
        //    putString(KEY_JVM_ARGS_JSON, "[\"-Dexample.flag=1\"]")
        //})
    }

    private fun registerCard(subtitle: String) {
        send(ZyNovaPluginApi.MSG_REGISTER_CARD, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_CARD_ID, "sample_card")
            putString(ZyNovaPluginApi.KEY_TITLE, "示例插件")
            putString(ZyNovaPluginApi.KEY_SUBTITLE, subtitle)
            putLong(ZyNovaPluginApi.KEY_ACCENT_ARGB, 0xFF6750A4)
        })
    }

    private fun registerHomeLayout(requestId: String?) {
        //布局只是数据：组件/动作白名单与用户 DSL 完全一致，
        //设置入口护栏同样生效（这里侧边栏保留了 settings）。
        val layoutJson = """
            {
              "name": "示例插件主页",
              "shell": {
                "sidebar": { "position": "bottom",
                  "items": ["home", "instances", "download", "plugins", "settings"] },
                "launchButton": { "position": "bottom_right", "text": "▶ 启动" },
                "topBar": { "show": true, "title": "示例插件", "actions": ["settings"] }
              },
              "layout": [
                { "type": "title", "text": "插件生成的主页" },
                { "type": "text", "text": "这份布局由示例插件代码动态生成，已点 $clickCount 次。" },
                { "type": "button", "text": "点我计数", "id": "sample_hello",
                  "action": "plugin_callback" },
                { "type": "recent", "count": 4, "showWhen": "has_recent" },
                { "type": "instances", "count": 6, "columns": 3 }
              ]
            }
        """.trimIndent()
        send(ZyNovaPluginApi.MSG_REGISTER_HOME_LAYOUT, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_LAYOUT_JSON, layoutJson)
            requestId?.let { putString(ZyNovaPluginApi.KEY_REQUEST_ID, it) }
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
