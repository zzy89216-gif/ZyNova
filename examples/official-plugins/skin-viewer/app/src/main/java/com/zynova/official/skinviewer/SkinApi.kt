package com.zynova.official.skinviewer

import android.util.Base64
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** 查询结果：成功带皮肤图直链与模型类型，失败带人话原因。 */
data class SkinResult(
    val ok: Boolean,
    val playerName: String = "",
    val skinUrl: String = "",
    val slim: Boolean = false,
    val error: String = ""
)

/**
 * 正版玩家皮肤公开查询（Mojang 官方公开接口，无需登录、不带令牌）：
 * 名字 -> UUID（Minecraft Services lookup）-> 资料 textures
 * （sessionserver）-> 皮肤 PNG 直链。
 *
 * 为什么要手动输入名字：插件协议永不提供账号名/UUID/令牌
 * （防钓鱼与泄漏），所以本插件读不到你当前登录账号的皮肤，
 * 只能查你输入的正版玩家名的公开资料。离线账号、第三方皮肤站
 * 的皮肤查不到，这是边界不是 bug。
 */
object SkinApi {
    private const val TIMEOUT_MS = 8000
    private val NAME_REGEX = Regex("[A-Za-z0-9_]{3,16}")

    fun fetch(playerName: String): SkinResult {
        val name = playerName.trim()
        if (!NAME_REGEX.matches(name)) {
            return SkinResult(false, error = "玩家名只许 3~16 位字母/数字/下划线")
        }
        return try {
            val encoded = URLEncoder.encode(name, "UTF-8")
            val lookup = getJson(
                "https://api.minecraftservices.com/minecraft/profile/lookup/name/" + encoded
            ) ?: return SkinResult(false, error = "没找到这个正版玩家名（或接口限流，稍后再试）")
            val uuid = lookup.optString("id")
            val realName = lookup.optString("name").ifEmpty { name }
            if (uuid.isEmpty()) {
                return SkinResult(false, error = "没找到这个正版玩家名")
            }
            val profile = getJson(
                "https://sessionserver.mojang.com/session/minecraft/profile/" + uuid
            ) ?: return SkinResult(false, error = "查到了玩家，但拉不到皮肤资料，稍后再试")
            val properties = profile.optJSONArray("properties")
            var texturesJson: JSONObject? = null
            if (properties != null) {
                for (i in 0 until properties.length()) {
                    val property = properties.optJSONObject(i) ?: continue
                    if (property.optString("name") == "textures") {
                        val decoded = String(
                            Base64.decode(property.optString("value"), Base64.DEFAULT),
                            Charsets.UTF_8
                        )
                        texturesJson = JSONObject(decoded).optJSONObject("textures")
                    }
                }
            }
            val skin = texturesJson?.optJSONObject("SKIN")
                ?: return SkinResult(
                    false, playerName = realName,
                    error = "这个玩家没有自定义皮肤（默认 Steve/Alex）"
                )
            val skinUrl = skin.optString("url")
            if (!skinUrl.startsWith("https://")) {
                return SkinResult(false, playerName = realName, error = "皮肤直链异常")
            }
            val slim = skin.optJSONObject("metadata")
                ?.optString("model") == "slim"
            SkinResult(true, playerName = realName, skinUrl = skinUrl, slim = slim)
        } catch (t: Throwable) {
            SkinResult(false, error = "网络失败，检查连接后重试")
        }
    }

    fun downloadBytes(url: String): ByteArray? {
        return try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("User-Agent", "ZyNovaOfficialSkinViewer/1.0")
            if (connection.responseCode != 200) {
                connection.disconnect()
                null
            } else {
                val bytes = connection.inputStream.use { it.readBytes() }
                connection.disconnect()
                bytes
            }
        } catch (t: Throwable) {
            null
        }
    }

    private fun getJson(url: String): JSONObject? {
        val bytes = downloadBytes(url) ?: return null
        return try {
            JSONObject(String(bytes, Charsets.UTF_8))
        } catch (t: Throwable) {
            null
        }
    }
}
