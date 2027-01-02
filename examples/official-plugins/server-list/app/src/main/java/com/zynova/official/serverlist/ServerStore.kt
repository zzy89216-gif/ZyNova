package com.zynova.official.serverlist

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 一台已保存的服务器：名字随便起，地址填 host 或 host:端口。 */
data class SavedServer(val name: String, val address: String)

/**
 * 服务器列表存插件自己的 SharedPreferences，不进宿主、不上云。
 * 抄改提示：想加「最近加入/收藏置顶」就在这里加字段，
 * 页面与卡片只读 [load] 的结果。
 */
object ServerStore {
    private const val PREFS = "server_list"
    private const val KEY_SERVERS = "servers_json"

    fun load(context: Context): MutableList<SavedServer> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_SERVERS, null) ?: return mutableListOf()
        val result = mutableListOf<SavedServer>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val name = item.optString("name").trim()
                val address = item.optString("address").trim()
                if (address.isNotEmpty()) {
                    result.add(SavedServer(name.ifEmpty { address }, address))
                }
            }
        } catch (t: Throwable) {
            //本地数据损坏时按空列表处理，不拖崩插件
        }
        return result
    }

    fun save(context: Context, servers: List<SavedServer>) {
        val array = JSONArray()
        for (server in servers) {
            array.put(JSONObject().apply {
                put("name", server.name)
                put("address", server.address)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_SERVERS, array.toString()).apply()
    }
}
