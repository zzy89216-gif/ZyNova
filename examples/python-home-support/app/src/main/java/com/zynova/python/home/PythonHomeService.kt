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
 * 官方 Python 主页运行时（实验性）：独立进程执行用户 home.py。
 *
 * 宿主发 MSG_PYTHON_HOME_RUN（script/ctx_json/store_json/
 * allow_network），本服务在后台线程用 Chaquopy CPython 跑
 * home_runner.run，把布局 JSON 以 MSG_PYTHON_HOME_RESULT 回给宿主
 * 校验渲染。按钮点击 MSG_HOME_LAYOUT_BUTTON 到达后，用缓存的
 * 上次脚本/ctx/store 重跑并分发 on_click 回调。
 *
 * 安全：脚本只拿到非敏感 ctx；解释器层默认拦截 socket 与
 * 文件访问（home_runner），联网须宿主 allow_network=true
 * （用户单独警告验密后才传）。崩溃/超时由宿主看门狗回退默认首界面。
 */
class PythonHomeService : Service() {

    private var host: Messenger? = null
    private val executor = Executors.newSingleThreadExecutor()

    //上次运行入参：按钮回调时重跑同一脚本分发 on_click
    @Volatile private var lastScript: String? = null
    @Volatile private var lastCtxJson: String = "{}"
    @Volatile private var lastStoreJson: String = "{}"
    @Volatile private var lastAllowNetwork: Boolean = false

    private val incoming = Messenger(Handler(Looper.getMainLooper()) { message ->
        when (message.what) {
            ZyNovaPluginApi.MSG_HOST_HELLO -> {
                host = message.replyTo
            }
            ZyNovaPluginApi.MSG_PYTHON_HOME_RUN -> {
                host = message.replyTo ?: host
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
            result.optString("error").takeIf { it.isNotBlank() }?.let {
                putString(ZyNovaPluginApi.KEY_ERROR, it)
                putInt(ZyNovaPluginApi.KEY_ERROR_LINE, result.optInt("error_line", 0))
            }
        }
        try {
            host?.send(
                Message.obtain(null, ZyNovaPluginApi.MSG_PYTHON_HOME_RESULT)
                    .apply { data = bundle }
            )
        } catch (t: Throwable) {
            //宿主已断开时忽略，宿主看门狗会回退默认首界面
        }
    }
}
