package com.zynova.python.home

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.zynova.plugin.api.ZyNovaPluginApi
import org.json.JSONObject
import java.util.concurrent.Executors

/**
 * 官方 Python 首界面运行时（实验性），插件全部是 APK 形态，
 * 本工程同时是两种用法的模板：
 *
 * 1. 本地开发预览运行时：宿主发 MSG_PYTHON_HOME_RUN
 *    （script/ctx_json/store_json/allow_network），本服务在自己
 *    进程用 Chaquopy CPython 跑 home_runner.run，把布局 JSON 以
 *    MSG_PYTHON_HOME_RESULT 回宿主校验渲染。本地粘贴/导入的
 *    home.py 只作开发预览调试，不是分发形态。
 * 2. APK 内嵌 Python 分发：作者把 home.py 放进自己插件的
 *    assets/，复制本工程的 Chaquopy 配置、home_runner.py、
 *    zynova.py 与本服务逻辑；宿主发 MSG_REQUEST_HOME_LAYOUT
 *    （声明 state 时带 ctx_json）时加载 assets/home.py 在插件
 *    进程隔离运行，把 build 结果转 shell+layout 以
 *    MSG_REGISTER_HOME_LAYOUT 交宿主。构建签名 APK 后走工坊投稿，
 *    用户侧只装 APK、启用警告+锁屏验密。
 *
 * 按钮点击 MSG_HOME_LAYOUT_BUTTON 到达后，用缓存的上次
 * 脚本/ctx/store 重跑并分发 on_click 回调。
 *
 * 安全：脚本只拿到非敏感 ctx；解释器层默认拦截 socket 与
 * 文件访问（home_runner）。本地预览联网须宿主 allow_network=true
 * （用户单独警告验密后才传）；内嵌分发若要联网，作者须在自己
 * 清单声明 INTERNET 并在插件简介明说，启用批准页会列清能力，
 * 且 EMBEDDED_ALLOW_NETWORK 改 true 前先想清楚——默认 false。
 * 只改首界面，下载/设置不开；拿不到令牌/密钥。
 * 崩溃/超时/坏数据宿主保持上次好布局或默认首界面，连续失败熔断。
 */
class PythonHomeService : Service() {

    private var host: Messenger? = null
    private val executor = Executors.newSingleThreadExecutor()

    //上次运行入参：按钮回调时重跑同一脚本分发 on_click
    @Volatile private var lastScript: String? = null
    @Volatile private var lastCtxJson: String = "{}"
    @Volatile private var lastStoreJson: String = "{}"
    @Volatile private var lastAllowNetwork: Boolean = false
    //true=assets/home.py 内嵌分发模式，回复走 MSG_REGISTER_HOME_LAYOUT；
    //false=宿主本地预览脚本，回复走 MSG_PYTHON_HOME_RESULT
    @Volatile private var embeddedMode: Boolean = false
    @Volatile private var lastRequestId: String? = null

    private val incoming = Messenger(Handler(Looper.getMainLooper()) { message ->
        when (message.what) {
            ZyNovaPluginApi.MSG_HOST_HELLO -> {
                host = message.replyTo
            }
            ZyNovaPluginApi.MSG_REQUEST_HOME_LAYOUT -> {
                //APK 内嵌分发：加载 assets/home.py 运行。
                //官方支持插件不带 assets/home.py 时不响应，
                //避免抢占本地预览脚本的布局。
                val script = loadEmbeddedScript()
                if (script != null) {
                    embeddedMode = true
                    lastScript = script
                    lastCtxJson = message.data
                        ?.getString(ZyNovaPluginApi.KEY_CTX_JSON) ?: "{}"
                    lastRequestId = message.data
                        ?.getString(ZyNovaPluginApi.KEY_REQUEST_ID)
                    lastStoreJson = getSharedPreferences(
                        "python_home_store", MODE_PRIVATE
                    ).getString("store_json", "{}") ?: "{}"
                    lastAllowNetwork = EMBEDDED_ALLOW_NETWORK
                    runScript(clickId = null)
                }
            }
            ZyNovaPluginApi.MSG_PYTHON_HOME_RUN -> {
                host = message.replyTo ?: host
                embeddedMode = false
                val data = message.data ?: Bundle()
                lastScript = data.getString(ZyNovaPluginApi.KEY_SCRIPT)
                lastCtxJson = data.getString(ZyNovaPluginApi.KEY_CTX_JSON) ?: "{}"
                lastStoreJson =
                    data.getString(ZyNovaPluginApi.KEY_STORE_JSON) ?: "{}"
                lastAllowNetwork =
                    data.getBoolean(ZyNovaPluginApi.KEY_ALLOW_NETWORK, false)
                runScript(clickId = null)
            }
            ZyNovaPluginApi.MSG_HOME_LAYOUT_BUTTON -> {
                val buttonId =
                    message.data?.getString(ZyNovaPluginApi.KEY_BUTTON_ID)
                if (buttonId != null && lastScript != null) {
                    runScript(clickId = buttonId)
                }
            }
            ZyNovaPluginApi.MSG_DISABLE -> {
                host = null
                lastScript = null
            }
        }
        true
    })

    override fun onBind(intent: Intent?): IBinder = incoming.binder

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun runScript(clickId: String?) {
        val script = lastScript ?: return
        val ctxJson = lastCtxJson
        val storeJson = lastStoreJson
        val allowNetwork = lastAllowNetwork
        executor.execute {
            val resultJson = try {
                if (!Python.isStarted()) {
                    Python.start(AndroidPlatform(this))
                }
                Python.getInstance()
                    .getModule("home_runner")
                    .callAttr(
                        "run", script, ctxJson, storeJson,
                        allowNetwork, clickId
                    )
                    .toString()
            } catch (t: Throwable) {
                JSONObject().apply {
                    put(
                        "error",
                        "Python 运行时出错：${t.message ?: t.javaClass.simpleName}"
                    )
                    put("error_line", 0)
                }.toString()
            }
            replyResult(resultJson)
        }
    }

    private fun replyResult(resultJson: String) {
        val result = runCatching { JSONObject(resultJson) }.getOrNull()
            ?: JSONObject().apply {
                put("error", "Python 运行时返回了无法解析的结果。")
                put("error_line", 0)
            }
        //store 更新后缓存下来，下次按钮回调重跑接着用
        result.optJSONObject("store")?.let { lastStoreJson = it.toString() }
        val bundle = Bundle().apply {
            result.optJSONObject("layout")?.let {
                putString(ZyNovaPluginApi.KEY_LAYOUT_JSON, it.toString())
            }
            result.optJSONObject("store")?.let {
                putString(ZyNovaPluginApi.KEY_STORE_JSON, it.toString())
            }
            result.optJSONArray("actions")?.let {
                putString(ZyNovaPluginApi.KEY_ACTIONS_JSON, it.toString())
            }
            result.optJSONObject("extensions")?.let {
                putString(ZyNovaPluginApi.KEY_EXTENSIONS_JSON, it.toString())
            }
            result.optString("error").takeIf { it.isNotBlank() }?.let {
                putString(ZyNovaPluginApi.KEY_ERROR, it)
                putInt(ZyNovaPluginApi.KEY_ERROR_LINE, result.optInt("error_line", 0))
            }
        }
        if (embeddedMode) {
            //内嵌分发：store 存插件自己私有存储，布局走注册消息，
            //脚本动作翻译成宿主白名单代办（toast 内嵌模式不支持，
            //请用布局文字或插件自己的页面提示）
            result.optJSONObject("store")?.let {
                getSharedPreferences("python_home_store", MODE_PRIVATE)
                    .edit().putString("store_json", it.toString()).apply()
            }
            val layout = result.optJSONObject("layout")
            if (layout != null) {
                sendToHost(
                    ZyNovaPluginApi.MSG_REGISTER_HOME_LAYOUT,
                    Bundle().apply {
                        putString(
                            ZyNovaPluginApi.KEY_LAYOUT_JSON, layout.toString()
                        )
                        lastRequestId?.let {
                            putString(ZyNovaPluginApi.KEY_REQUEST_ID, it)
                        }
                    }
                )
            }
            result.optJSONArray("actions")?.let { actions ->
                for (i in 0 until minOf(actions.length(), 8)) {
                    val item = actions.optJSONObject(i) ?: continue
                    when (item.optString("action")) {
                        "launch_instance", "launch_recent",
                        "open_instances", "open_download",
                        "open_settings", "open_plugin_page" -> sendToHost(
                            ZyNovaPluginApi.MSG_REQUEST_ACTION,
                            Bundle().apply {
                                putString(
                                    ZyNovaPluginApi.KEY_ACTION,
                                    item.optString("action")
                                )
                                item.optString("instance")
                                    .takeIf { it.isNotBlank() }?.let {
                                        putString(
                                            ZyNovaPluginApi.KEY_INSTANCE, it
                                        )
                                    }
                                item.optString("target")
                                    .takeIf { it.isNotBlank() }?.let {
                                        putString(
                                            ZyNovaPluginApi.KEY_TARGET, it
                                        )
                                    }
                            }
                        )
                        "refresh" -> runScript(clickId = null)
                        //toast 内嵌模式不支持（见上），其余未知动作忽略
                    }
                }
            }
            return
        }
        sendToHost(ZyNovaPluginApi.MSG_PYTHON_HOME_RESULT, bundle)
    }

    private fun sendToHost(what: Int, bundle: Bundle) {
        try {
            host?.send(Message.obtain(null, what).apply { data = bundle })
        } catch (t: Throwable) {
            //宿主已断开时忽略，宿主保持上次好布局或默认首界面
        }
    }

    /** assets/home.py 存在才算内嵌分发插件；读不到返回 null。 */
    private fun loadEmbeddedScript(): String? = try {
        assets.open("home.py").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }.takeIf { it.isNotBlank() }
    } catch (t: Throwable) {
        null
    }

    private companion object {
        //内嵌脚本默认无网络。改 true 前：清单声明 INTERNET、
        //插件简介明说联网用途，用户启用批准时能看清再验密。
        const val EMBEDDED_ALLOW_NETWORK: Boolean = false
    }
}
