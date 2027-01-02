package com.zynova.official.serverlist

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.concurrent.Executors

/**
 * 插件页面：增删服务器 + 点刷新逐台 ping 显示延迟/人数/版本/MOTD。
 * 联网只发生在点「刷新全部」时，直连你填的服务器地址。
 */
class PluginPageActivity : Activity() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var listContainer: LinearLayout
    private lateinit var status: TextView
    private var servers: MutableList<SavedServer> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        servers = ServerStore.load(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        root.addView(TextView(this).apply {
            text = "服务器列表"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "地址填 host 或 host:端口（Java 版；不支持 SRV 记录与基岩版）。" +
                "点刷新才联网 ping，不在后台偷偷发请求。"
            textSize = 14f
            setPadding(0, 16, 0, 16)
        })
        val nameInput = EditText(this).apply { hint = "名字（随便起，可空）" }
        val addressInput = EditText(this).apply { hint = "地址，如 mc.example.com:25565" }
        root.addView(nameInput)
        root.addView(addressInput)
        root.addView(Button(this).apply {
            text = "添加服务器"
            setOnClickListener {
                val address = addressInput.text.toString().trim()
                if (address.isEmpty()) {
                    status.text = "先填服务器地址。"
                    return@setOnClickListener
                }
                val name = nameInput.text.toString().trim().ifEmpty { address }
                servers.add(SavedServer(name, address))
                ServerStore.save(this@PluginPageActivity, servers)
                nameInput.text.clear()
                addressInput.text.clear()
                status.text = "已添加「$name」，点刷新看状态。"
                renderList(emptyMap())
            }
        })
        root.addView(Button(this).apply {
            text = "刷新全部状态"
            setOnClickListener { refreshAll() }
        })
        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, 16, 0, 16)
        }
        root.addView(status)
        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(listContainer)
        setContentView(ScrollView(this).apply { addView(root) })
        renderList(emptyMap())
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun refreshAll() {
        if (servers.isEmpty()) {
            status.text = "列表是空的，先添加一台。"
            return
        }
        status.text = "正在逐台 ping…"
        val snapshot = servers.toList()
        executor.execute {
            val results = mutableMapOf<Int, PingResult>()
            snapshot.forEachIndexed { index, server ->
                results[index] = ServerPing.ping(server.address)
            }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                val online = results.values.count { it.online }
                status.text = "刷新完成：$online / ${snapshot.size} 台在线。"
                renderList(results)
            }
        }
    }

    private fun renderList(results: Map<Int, PingResult>) {
        listContainer.removeAllViews()
        if (servers.isEmpty()) {
            listContainer.addView(TextView(this).apply {
                text = "还没有服务器，在上面添加第一台。"
                textSize = 15f
            })
            return
        }
        servers.forEachIndexed { index, server ->
            val result = results[index]
            val detail = when {
                result == null -> "未刷新"
                !result.online -> "离线：" + result.error
                else -> buildString {
                    append(result.latencyMs).append("ms")
                    if (result.playersOnline >= 0) {
                        append(" · ").append(result.playersOnline)
                        if (result.playersMax >= 0) {
                            append("/").append(result.playersMax)
                        }
                        append(" 人在线")
                    }
                    if (result.version.isNotEmpty()) {
                        append(" · ").append(result.version)
                    }
                    if (result.motd.isNotEmpty()) {
                        append("\n").append(result.motd)
                    }
                }
            }
            listContainer.addView(TextView(this).apply {
                text = server.name + "（" + server.address + "）\n" + detail
                textSize = 15f
                setPadding(0, 20, 0, 4)
            })
            listContainer.addView(Button(this).apply {
                text = "删除「" + server.name + "」"
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setOnClickListener {
                    servers.removeAt(index)
                    ServerStore.save(this@PluginPageActivity, servers)
                    status.text = "已删除「" + server.name + "」。"
                    renderList(emptyMap())
                }
            })
        }
    }
}
