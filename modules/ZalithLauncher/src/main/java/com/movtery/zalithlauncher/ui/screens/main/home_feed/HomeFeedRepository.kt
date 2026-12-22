/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.main.home_feed

import android.util.Xml
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.path.DownloadUrls
import com.movtery.zalithlauncher.path.GLOBAL_CLIENT
import com.movtery.zalithlauncher.path.GLOBAL_JSON
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.httpGetJson
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.StringReader
import java.net.URI
import java.nio.charset.Charset
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val TAG = "HomeFeed"

/**
 * 主页「自定义主页」资讯卡片的来源
 *
 * 所有来源都是**公开且无需用户配置**（CurseForge 例外：它需要构建期写入的 API Key）：
 * - Minecraft 新闻 / Java 版本更新 / Minecraft 社区活动：Mojang 官方启动器内容与官网 RSS
 * - Modrinth 动态：Modrinth 官方开放接口
 * - CurseForge 资讯：CurseForge 官方接口（未配置 Key 时静默返回空）
 *
 * ⚠️ 这些来源都是**可失败**的：任何请求异常、断网、返回体格式变化都只能影响这一张卡片，
 * 不能抛到主页上（见 [HomeFeedRepository.load]）。
 */
enum class HomeFeedSource(val id: String, val titleRes: Int) {
    MINECRAFT_NEWS("minecraft_news", R.string.home_feed_source_minecraft_news),
    JAVA_UPDATES("java_updates", R.string.home_feed_source_java_updates),
    MODRINTH("modrinth", R.string.home_feed_source_modrinth),
    CURSEFORGE("curseforge", R.string.home_feed_source_curseforge),
    MINECRAFT_EVENTS("minecraft_events", R.string.home_feed_source_minecraft_events);

    companion object {
        fun fromId(id: String): HomeFeedSource? = entries.firstOrNull { it.id == id }
    }
}

/**
 * 一条资讯
 *
 * 只保留卡片真正要展示的字段；解析失败/缺图都允许为空，
 * 页面会退化为「无图占位 + 文字」，而不是整张卡片消失。
 */
@Serializable
data class HomeFeedItem(
    val id: String = "",
    val sourceId: String = "",
    val title: String = "",
    val summary: String = "",
    val imageUrl: String? = null,
    /** 点击卡片要打开的来源地址 */
    val url: String = "",
    /** 已格式化好的日期文本（各来源格式不一致，统一在解析时处理） */
    val dateText: String = ""
)

/**
 * 单个来源的加载结果
 *
 * [items] 可能来自本次网络请求，也可能来自磁盘缓存；
 * [failed] 为 true 表示本次请求/解析失败（此时 [items] 若有内容就是旧缓存）。
 * 卡片据此区分「真的没有内容」和「加载失败」，不再静默显示同一句空态。
 */
data class HomeFeedLoadResult(
    val items: List<HomeFeedItem> = emptyList(),
    /** 本次加载是否失败；为 true 且 [items] 为空时，卡片显示明确的失败文案 */
    val failed: Boolean = false
)

/** 某个来源的缓存（内存 + 磁盘共用同一份结构） */
@Serializable
private data class HomeFeedCache(
    val items: List<HomeFeedItem> = emptyList(),
    /** 落缓存的时间戳，用于判断缓存是否还有效 */
    val fetchedAt: Long = 0L
)

/** 主页资讯来源的加载器：网络请求、格式探测、解析、缓存全都在这个文件里 */
object HomeFeedRepository {
    /** 缓存有效期：30 分钟内不重复请求，避免每次回主页都刷一遍资讯 */
    private const val CACHE_TTL_MS = 30 * 60 * 1000L

    /** 单个来源最多保留多少条（卡片只展示前几条，留一点余量） */
    private const val MAX_ITEMS = 6

    /** 单个请求的超时：主页资讯是装饰性内容，宁可空着也不能卡住界面 */
    private const val REQUEST_TIMEOUT_MS = 10_000L

    /** 响应体最多只读这么多字节：错误页可能很大，解析与日志都只需要开头 */
    private const val MAX_RESPONSE_BYTES = 256 * 1024

    /** 一份响应里最多解析多少条原始条目，防止异常页面把内存吃满 */
    private const val MAX_RAW_ENTRIES = 100

    /** 日志里正文预览的最大长度：能看出对方返回的是 JSON / HTML / 错误页就够了，不写整页 */
    private const val LOG_BODY_PREVIEW_LENGTH = 300

    /** JSON 递归查找条目的最大深度（来源接口可能把数组包在任意层字段里） */
    private const val MAX_JSON_DEPTH = 6

    /** 内存缓存：同一次启动内反复进出主页不再读磁盘 */
    private val memoryCache = mutableMapOf<String, HomeFeedCache>()

    /**
     * 已经打过 WARNING 的来源
     *
     * 资讯卡片会在每次进入主页 / 回前台时刷新，网络长期不可用时如果每次都打 WARNING，
     * 一次会话能刷出几十行。这里同一来源连续失败只记一次 WARNING（其余降为 DEBUG），
     * 下一次抓取成功后再恢复，保证「新出现的问题」仍然能在日志里看到。
     */
    private val failureWarnedSources = mutableSetOf<String>()

    /**
     * 加载某个来源的资讯
     *
     * 顺序：内存缓存 → 磁盘缓存（仍然新鲜就直接用）→ 网络请求。
     * 网络 / 解析失败时**返回旧的磁盘缓存**（哪怕是过期的）并标记 `failed`；
     * 没有缓存则返回空列表 + `failed`，由卡片显示明确的失败文案。
     * 这个函数不会抛异常（协程取消除外），调用方不需要 try/catch。
     *
     * @param force 忽略缓存有效期，强制刷新（下拉刷新等场景用）
     */
    suspend fun load(
        source: HomeFeedSource,
        force: Boolean = false
    ): HomeFeedLoadResult = withContext(Dispatchers.IO) {
        val cached = memoryCache[source.id]
            ?: readCache(source.id)?.also { memoryCache[source.id] = it }

        val fresh = cached != null &&
                System.currentTimeMillis() - cached.fetchedAt < CACHE_TTL_MS
        if (!force && fresh) return@withContext HomeFeedLoadResult(cached!!.items)

        val fetched: List<HomeFeedItem> = try {
            withTimeout(REQUEST_TIMEOUT_MS) { fetch(source) }
        } catch (e: TimeoutCancellationException) {
            //withTimeout 的超时也是 CancellationException，必须单独接住，不能当成页面被取消
            logFetchFailure(source, e)
            return@withContext HomeFeedLoadResult(
                items = cached?.items ?: emptyList(),
                failed = true
            )
        } catch (e: CancellationException) {
            //页面被关掉 / 切走的正常取消，不能吞掉
            throw e
        } catch (e: Exception) {
            logFetchFailure(source, e)
            return@withContext HomeFeedLoadResult(
                items = cached?.items ?: emptyList(),
                failed = true
            )
        }

        //成功一次就清掉「本次失败已提示过」的记录：之后真再失败还能看到 WARNING
        synchronized(failureWarnedSources) { failureWarnedSources.remove(source.id) }

        //请求成功但没有任何条目（例如全部被过滤）：保留旧缓存，不要把缓存覆盖成空
        if (fetched.isEmpty()) {
            return@withContext HomeFeedLoadResult(cached?.items ?: emptyList())
        }

        val newCache = HomeFeedCache(
            items = fetched,
            fetchedAt = System.currentTimeMillis()
        )
        memoryCache[source.id] = newCache
        writeCache(source.id, newCache)
        HomeFeedLoadResult(newCache.items)
    }

    /** 清空某个来源的缓存（管理页「刷新」或调试用） */
    fun clearCache(source: HomeFeedSource) {
        memoryCache.remove(source.id)
        runCatching { cacheFile(source.id).delete() }
    }

    // ── 各来源的抓取 ────────────────────────────────────────────────────────

    private suspend fun fetch(source: HomeFeedSource): List<HomeFeedItem> = when (source) {
        HomeFeedSource.MINECRAFT_NEWS -> fetchMinecraftNews()
        HomeFeedSource.JAVA_UPDATES -> fetchJavaUpdates()
        HomeFeedSource.MODRINTH -> fetchModrinth()
        HomeFeedSource.CURSEFORGE -> fetchCurseForge()
        HomeFeedSource.MINECRAFT_EVENTS -> fetchMinecraftEvents()
    }

    /**
     * Minecraft 新闻：官方启动器使用的 `launchercontent.mojang.com` 新闻 JSON
     *
     * v2 接口更新更及时；失败时回退到旧的 v1 地址（字段结构一致）。
     */
    private suspend fun fetchMinecraftNews(): List<HomeFeedItem> {
        val response = runCatching {
            httpGetJson<MojangNewsResponse>(MOJANG_NEWS_URL_V2)
        }.getOrElse {
            httpGetJson<MojangNewsResponse>(MOJANG_NEWS_URL)
        }
        return response.entries.mapNotNull { entry ->
            val title = entry.title.orEmpty().trim()
            val link = entry.readMoreLink.orEmpty().trim()
            if (title.isEmpty() || link.isEmpty()) return@mapNotNull null
            HomeFeedItem(
                id = entry.id ?: link,
                sourceId = HomeFeedSource.MINECRAFT_NEWS.id,
                title = title,
                summary = entry.text.orEmpty().trim(),
                imageUrl = entry.playPageImage?.url?.let(::mojangImageUrl),
                url = link,
                dateText = formatDateText(entry.date)
            )
        }.take(MAX_ITEMS)
    }

    /**
     * Java 版本更新：官方启动器的 Java 补丁说明 JSON
     *
     * 条目本身没有网页链接，这里按官方文章地址规则拼接：
     * - 正式版：`article/minecraft-java-edition-<版本号>`
     * - 快照 / 预发布：`article/minecraft-<id>`
     * 个别尚未生成文章的条目可能 404，属于已知限制。
     */
    private suspend fun fetchJavaUpdates(): List<HomeFeedItem> {
        val response = httpGetJson<JavaPatchNotesResponse>(MOJANG_JAVA_PATCH_NOTES_URL)
        return response.entries.mapNotNull { entry ->
            val title = entry.title.orEmpty().trim()
            if (title.isEmpty()) return@mapNotNull null
            val version = entry.version.orEmpty().trim()
            val isRelease = entry.type.equals("release", ignoreCase = true)
            val url = if (isRelease && version.isNotEmpty()) {
                "https://www.minecraft.net/en-us/article/minecraft-java-edition-" +
                        version.replace('.', '-')
            } else {
                val id = entry.id.orEmpty()
                if (id.isEmpty()) "https://www.minecraft.net/en-us/download"
                else "https://www.minecraft.net/en-us/article/minecraft-$id"
            }
            HomeFeedItem(
                id = entry.id ?: title,
                sourceId = HomeFeedSource.JAVA_UPDATES.id,
                title = title,
                summary = entry.shortText.orEmpty().trim(),
                imageUrl = entry.image?.url?.let(::mojangImageUrl),
                url = url,
                dateText = formatDateText(entry.date)
            )
        }.take(MAX_ITEMS)
    }

    /** Modrinth 动态：官方搜索接口按「最新创建」排序 */
    private suspend fun fetchModrinth(): List<HomeFeedItem> {
        val response = httpGetJson<ModrinthSearchResponse>(
            url = "${DownloadUrls.modrinthApi()}/search",
            parameters = Parameters.build {
                append("limit", MAX_ITEMS.toString())
                append("index", "newest")
                append("facets", """[["project_type:mod"]]""")
            }
        )
        return response.hits.mapNotNull { hit ->
            val title = hit.title.orEmpty().trim()
            val slug = hit.slug.orEmpty().trim().ifEmpty { hit.projectId.orEmpty() }
            if (title.isEmpty() || slug.isEmpty()) return@mapNotNull null
            HomeFeedItem(
                id = hit.projectId ?: slug,
                sourceId = HomeFeedSource.MODRINTH.id,
                title = title,
                summary = hit.description.orEmpty().trim(),
                imageUrl = hit.iconUrl,
                url = "https://modrinth.com/project/$slug",
                dateText = formatIsoDate(hit.dateCreated)
            )
        }.take(MAX_ITEMS)
    }

    /**
     * CurseForge 资讯：官方接口按「最新创建」排序的模组
     *
     * ⚠️ CurseForge 官方接口需要 API Key（构建期从 `.curseforge_api.txt` /
     * `curseforge_api_key` 注入，由 `GLOBAL_CLIENT` 自动加 `x-api-key` 头）。
     * 没 Key 的构建会收到 403，这里静默退化为空列表（卡片显示占位文案），
     * 不影响其它来源，也不影响主页。
     */
    private suspend fun fetchCurseForge(): List<HomeFeedItem> {
        val response = httpGetJson<CurseForgeSearchResponse>(
            url = "${DownloadUrls.curseForgeApi()}/mods/search",
            parameters = Parameters.build {
                append("gameId", "432") // Minecraft
                append("classId", "6") // Mods
                append("sortField", "11") // 最新创建
                append("sortOrder", "desc")
                append("pageSize", MAX_ITEMS.toString())
            }
        )
        return response.data.mapNotNull { mod ->
            val title = mod.name.orEmpty().trim()
            val slug = mod.slug.orEmpty().trim()
            if (title.isEmpty()) return@mapNotNull null
            HomeFeedItem(
                id = mod.id?.toString() ?: slug,
                sourceId = HomeFeedSource.CURSEFORGE.id,
                title = title,
                summary = mod.summary.orEmpty().trim(),
                imageUrl = mod.logo?.thumbnailUrl,
                url = mod.links?.websiteUrl?.takeIf { it.isNotBlank() }
                    ?: "https://www.curseforge.com/minecraft/mc-mods/$slug",
                dateText = formatIsoDate(mod.dateCreated)
            )
        }.take(MAX_ITEMS)
    }

    /**
     * Minecraft 活动：Minecraft 官网的官方 RSS
     *
     * 该 RSS 里混着快照 / 预发布 / 更新日志，这里按标题关键字过滤掉纯版本公告，
     * 只留下活动、社区与公告类文章（没有配图，卡片用无图占位）。
     *
     * ⚠️ 这个接口的响应**不可信**：可能返回 RSS，也可能返回 JSON / HTML 错误页、
     * 重定向后的网页、甚至编码不正确的文本（见 [decodeText]）。所以不能把正文直接
     * 交给 XmlPullParser，必须先由 [parseFeedPayload] 探测格式，再按 XML / JSON / HTML
     * 依次容错解析；都无法识别时抛 [HomeFeedParseException]（带 HTTP 状态、Content-Type
     * 与正文前缀），由 [load] 记 WARNING 并退回磁盘缓存。
     */
    private suspend fun fetchMinecraftEvents(): List<HomeFeedItem> {
        val response = fetchText(MINECRAFT_COMMUNITY_RSS)
        val entries = parseFeedPayload(response)
        return entries.mapNotNull { raw ->
            val title = raw.title.toPlainText()
            if (title.isEmpty()) return@mapNotNull null
            val link = resolveLink(raw.link) ?: return@mapNotNull null
            if (link == MINECRAFT_COMMUNITY_RSS) return@mapNotNull null
            if (VERSION_ANNOUNCEMENT_REGEX.containsMatchIn(title)) return@mapNotNull null
            HomeFeedItem(
                id = link,
                sourceId = HomeFeedSource.MINECRAFT_EVENTS.id,
                title = title,
                summary = raw.summary.toPlainText(),
                imageUrl = null,
                url = link,
                dateText = formatFlexibleDate(raw.date)
            )
        }.distinctBy { it.url }.take(MAX_ITEMS)
    }

    // ── 网络请求 ────────────────────────────────────────────────────────────

    /** 解析过程中的响应元信息，只用于日志与格式判断 */
    private data class FeedTextResponse(
        val text: String,
        val status: Int,
        val contentType: String?
    )

    /**
     * 取纯文本响应（用于 RSS）
     *
     * 不能走 `safeBodyAsText()`：它固定按 UTF-8 解码，而官网 RSS 是 UTF-16
     * （2026-12 实测：声明 `charset=utf-16`，正文却是**没有 BOM** 的 UTF-16LE，
     * 按 UTF-8 读出来是 `"<\u0000?\u0000x\u0000..."`，XmlPullParser 直接报
     * `name expected (position:START_TAG <null>@1:2)`）。这里先拿字节，再按
     * BOM / Content-Type / NUL 字节分布解码，见 [decodeText]。
     */
    private suspend fun fetchText(url: String): FeedTextResponse {
        val response = GLOBAL_CLIENT.get(url) {
            // ⚠️ 显式关闭全局的 expectSuccess：异常页（403 / 404 / 5xx 的 JSON / HTML）
            // 需要先拿到状态码和正文才能写进日志；依赖 expectSuccess 抛异常时正文可能已经被消费
            // （MicrosoftAuthenticator 里有同样的处理）。
            expectSuccess = false
        }
        val contentType = response.headers[HttpHeaders.ContentType]
        val bytes = response.bodyAsChannel().toInputStream().use { readLimited(it) }
        val text = decodeText(bytes, contentType)

        if (response.status.value !in 200..299) {
            throw HomeFeedFetchException(
                "http=${response.status.value}, content-type=${contentType ?: "unknown"}, " +
                        "body=${bodyPreview(text)}"
            )
        }
        if (text.isBlank()) {
            throw HomeFeedFetchException(
                "http=${response.status.value}, content-type=${contentType ?: "unknown"}, body=empty"
            )
        }
        return FeedTextResponse(text, response.status.value, contentType)
    }

    /** 只读响应开头一段：错误页天然不需要完整读入 */
    private fun readLimited(input: InputStream): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        while (output.size() < MAX_RESPONSE_BYTES) {
            val remaining = MAX_RESPONSE_BYTES - output.size()
            val read = input.read(buffer, 0, minOf(buffer.size, remaining))
            if (read < 0) break
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    /**
     * 把响应字节解码成文本
     *
     * 优先级：BOM → Content-Type 声明的 charset → 字节特征猜测 → UTF-8。
     * 无 BOM 的 UTF-16 是这次问题的根因：声明里有 charset，但通用 UTF-16 解码器
     * 没有 BOM 时按大端处理，会解出乱码，所以要按 NUL 字节的分布判断字节序。
     */
    private fun decodeText(bytes: ByteArray, contentType: String?): String {
        if (bytes.isEmpty()) return ""

        //1) BOM 最可靠
        if (bytes.size >= 2) {
            if (bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
                return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE).trimBom()
            }
            if (bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
                return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE).trimBom()
            }
            if (bytes.size >= 3 &&
                bytes[0] == 0xEF.toByte() &&
                bytes[1] == 0xBB.toByte() &&
                bytes[2] == 0xBF.toByte()
            ) {
                return String(bytes, 3, bytes.size - 3, Charsets.UTF_8).trimBom()
            }
        }

        //2) 按 Content-Type 的 charset 解码
        val declared = charsetFromContentType(contentType)
        if (declared != null) {
            val declaredName = declared.name().lowercase(Locale.ROOT)
            if (declaredName == "utf-16" || declaredName == "utf16" || declaredName == "ucs-2") {
                //泛 UTF-16 需要自己定字节序（BOM 已在上面处理掉）
                return String(bytes, sniffUtf16Charset(bytes) ?: Charsets.UTF_16BE).trimBom()
            }
            val decoded = runCatching { String(bytes, declared) }.getOrNull()
            //声明与实际内容不符时（比如声明 UTF-8 但正文是 UTF-16，解出来全是 \u0000）继续往下探测
            if (decoded != null && '\u0000' !in decoded) return decoded.trimBom()
        }

        //3) 没有可信 charset：按 NUL 字节分布识别无 BOM 的 UTF-16，否则按 UTF-8
        sniffUtf16Charset(bytes)?.let { return String(bytes, it).trimBom() }
        return String(bytes, Charsets.UTF_8).trimBom()
    }

    /** 只取 Content-Type 里的 charset 参数（避免依赖各版本 ktor 的 ContentType 解析 API） */
    private fun charsetFromContentType(contentType: String?): Charset? {
        if (contentType.isNullOrBlank()) return null
        val name = CONTENT_TYPE_CHARSET_REGEX.find(contentType)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.trim('"', '\'')
            ?.takeIf { it.isNotEmpty() }
            ?: return null
        return runCatching { Charset.forName(name) }.getOrNull()
    }

    /**
     * 识别没有 BOM 的 UTF-16 字节序
     *
     * 正文通常以 ASCII 开头（`<` / `{` / `[`），UTF-16 会把这些字符的高字节固定成 0：
     * 奇数位是 0 就是小端，偶数位是 0 就是大端。开头看不出来时再看前 64 字节的 NUL 分布。
     */
    private fun sniffUtf16Charset(bytes: ByteArray): Charset? {
        if (bytes.size < 4) return null
        if (bytes[0] == 0.toByte() && bytes[1] != 0.toByte()) return Charsets.UTF_16BE
        if (bytes[1] == 0.toByte() && bytes[0] != 0.toByte()) return Charsets.UTF_16LE

        val limit = minOf(bytes.size, 64)
        var evenNul = 0
        var oddNul = 0
        for (index in 0 until limit) {
            if (bytes[index] != 0.toByte()) continue
            if (index % 2 == 0) evenNul++ else oddNul++
        }
        //正常 UTF-8 文本（含中文）几乎没有 NUL，只有 UTF-16 才会占掉将近一半
        if (evenNul + oddNul < limit / 3) return null
        return if (oddNul >= evenNul) Charsets.UTF_16LE else Charsets.UTF_16BE
    }

    /** 去掉字符串开头的 BOM / 零宽字符：StringReader 交给 XmlPullParser 时 BOM 会被当成非法名字 */
    private fun String.trimBom(): String = trimStart('\uFEFF', '\u200B')

    // ── 响应格式探测与解析 ──────────────────────────────────────────────────

    /** 响应正文的格式，只用于选择解析器，不对外暴露 */
    private enum class FeedPayloadFormat { XML, JSON, HTML, UNKNOWN }

    /** 一条解析出来的原始条目，字段在 [fetchMinecraftEvents] 里映射成 [HomeFeedItem] */
    private data class RawFeedEntry(
        val title: String = "",
        val summary: String = "",
        val link: String = "",
        val date: String = ""
    )

    /**
     * 探测格式并容错解析
     *
     * 先按首个非空白字符判断主格式（内容优先于 Content-Type：错误页经常挂着
     * `application/rss+xml` 之类不可信的声明），再按「主格式 → 其它格式」依次尝试。
     * 任意一种格式解析出条目就采用；全部失败时抛可读异常（带状态码、Content-Type、
     * 探测结果、正文前缀与最后一个解析错误），供上层写日志。
     */
    private fun parseFeedPayload(response: FeedTextResponse): List<RawFeedEntry> {
        val format = detectPayloadFormat(response.text, response.contentType)
        val candidates = when (format) {
            FeedPayloadFormat.XML -> listOf(
                FeedPayloadFormat.XML, FeedPayloadFormat.HTML, FeedPayloadFormat.JSON
            )
            FeedPayloadFormat.JSON -> listOf(
                FeedPayloadFormat.JSON, FeedPayloadFormat.HTML, FeedPayloadFormat.XML
            )
            FeedPayloadFormat.HTML -> listOf(
                FeedPayloadFormat.HTML, FeedPayloadFormat.XML, FeedPayloadFormat.JSON
            )
            FeedPayloadFormat.UNKNOWN -> listOf(
                FeedPayloadFormat.XML, FeedPayloadFormat.JSON, FeedPayloadFormat.HTML
            )
        }

        var primaryError: Throwable? = null
        var lastError: Throwable? = null
        for (candidate in candidates) {
            val entries = runCatching { parseAs(candidate, response.text) }
                .getOrElse { error ->
                    if (primaryError == null) primaryError = error
                    lastError = error
                    emptyList()
                }
            if (entries.isNotEmpty()) return entries
        }

        //优先报主格式的错误：主格式是 XML 时，它的异常最能说明「正文根本不像 XML」
        val errorText = (primaryError ?: lastError)?.message.orEmpty()
        val errorSuffix = if (errorText.isNotEmpty()) ", error=$errorText" else ""
        throw HomeFeedParseException(
            "unrecognized payload (http=${response.status}, " +
                    "content-type=${response.contentType ?: "unknown"}, " +
                    "detected=${format.name.lowercase(Locale.ROOT)}, " +
                    "body=${bodyPreview(response.text)}$errorSuffix"
        )
    }

    private fun detectPayloadFormat(text: String, contentType: String?): FeedPayloadFormat {
        when (text.firstOrNull { !it.isWhitespace() }) {
            '{', '[' -> return FeedPayloadFormat.JSON
            '<' -> {
                val head = text.take(512).lowercase(Locale.ROOT)
                return if (looksLikeHtml(head)) FeedPayloadFormat.HTML else FeedPayloadFormat.XML
            }
        }
        val type = contentType.orEmpty().lowercase(Locale.ROOT)
        return when {
            "html" in type -> FeedPayloadFormat.HTML
            "json" in type -> FeedPayloadFormat.JSON
            "xml" in type || "rss" in type || "atom" in type -> FeedPayloadFormat.XML
            else -> FeedPayloadFormat.UNKNOWN
        }
    }

    private fun looksLikeHtml(head: String): Boolean =
        "<!doctype html" in head || "<html" in head || "<head" in head || "<body" in head

    private fun parseAs(format: FeedPayloadFormat, text: String): List<RawFeedEntry> =
        when (format) {
            FeedPayloadFormat.XML -> parseXmlEntries(text)
            FeedPayloadFormat.JSON -> parseJsonEntries(text)
            FeedPayloadFormat.HTML -> parseHtmlEntries(text)
            FeedPayloadFormat.UNKNOWN -> emptyList()
        }

    // ── XML（RSS / Atom）────────────────────────────────────────────────────

    /**
     * 极简 XML 解析：兼容 RSS 的 `<item>` 与 Atom 的 `<entry>`
     *
     * 只关心卡片真正用到的字段（标题、摘要、链接、日期），不做完整规范实现；
     * 任何解析异常都向上抛，由 [parseFeedPayload] 尝试下一种格式。
     */
    private fun parseXmlEntries(xml: String): List<RawFeedEntry> {
        val normalized = stripXmlEncodingDeclaration(xml.trimStart())
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        //RSS 用不到 DOCTYPE；关掉还能避免网页里的实体声明拖慢解析
        runCatching { parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false) }
        parser.setInput(StringReader(normalized))

        val items = mutableListOf<RawFeedEntry>()
        var title = ""
        var summary = ""
        var link = ""
        var date = ""
        var inEntry = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && items.size < MAX_RAW_ENTRIES) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name?.substringAfter(':')?.lowercase(Locale.ROOT).orEmpty()
                    when {
                        name == "item" || name == "entry" -> {
                            inEntry = true
                            title = ""
                            summary = ""
                            link = ""
                            date = ""
                        }
                        inEntry && name == "title" -> title = readText(parser)
                        inEntry && (name == "description" || name == "summary" || name == "content") ->
                            summary = readText(parser)
                        inEntry && name == "link" ->
                            link = parser.getAttributeValue(null, "href") ?: readText(parser)
                        inEntry && (name == "pubdate" || name == "published" ||
                                name == "updated" || name == "date") ->
                            date = readText(parser)
                    }
                }
                XmlPullParser.END_TAG -> {
                    val name = parser.name?.substringAfter(':')?.lowercase(Locale.ROOT)
                    if (inEntry && (name == "item" || name == "entry")) {
                        inEntry = false
                        items.add(RawFeedEntry(title, summary, link, date))
                    }
                }
            }
            event = parser.next()
        }
        return items
    }

    /**
     * 已解码成 String 后再交给 XmlPullParser 时，XML 声明里的 encoding 属性没有意义，
     * 个别解析实现会据此校验输入，这里先统一去掉。
     */
    private fun stripXmlEncodingDeclaration(xml: String): String =
        XML_DECLARATION_REGEX.replaceFirst(xml, "<?xml version=\"1.0\"?>")

    /** 读当前标签的文本；空标签（`<description />`）不抛异常，返回空串 */
    private fun readText(parser: XmlPullParser): String = runCatching {
        parser.nextText() ?: ""
    }.getOrDefault("")

    // ── JSON ────────────────────────────────────────────────────────────────

    /**
     * JSON 容错解析
     *
     * 不依赖固定结构（来源接口可能把数组包在 `items` / `data` / `entries` 等任意字段里），
     * 递归查找「同时带标题与链接」的对象；字段名做归一化匹配（大小写、下划线都容忍）。
     */
    private fun parseJsonEntries(json: String): List<RawFeedEntry> {
        val root = GLOBAL_JSON.parseToJsonElement(json)
        val entries = mutableListOf<RawFeedEntry>()
        collectJsonEntries(root, entries, depth = 0)
        return entries.distinctBy { it.link }
    }

    private fun collectJsonEntries(
        element: JsonElement,
        out: MutableList<RawFeedEntry>,
        depth: Int
    ) {
        if (depth > MAX_JSON_DEPTH || out.size >= MAX_RAW_ENTRIES) return
        when (element) {
            is JsonArray -> element.forEach { child ->
                if (out.size < MAX_RAW_ENTRIES) collectJsonEntries(child, out, depth + 1)
            }
            is JsonObject -> {
                toRawFeedEntry(element)?.let { entry -> out.add(entry) }
                element.values.forEach { child ->
                    if (out.size < MAX_RAW_ENTRIES) collectJsonEntries(child, out, depth + 1)
                }
            }
            else -> Unit
        }
    }

    private fun toRawFeedEntry(element: JsonObject): RawFeedEntry? {
        val title = element.fieldValue(JSON_TITLE_KEYS)?.jsonText()?.toPlainText().orEmpty()
        val link = element.fieldValue(JSON_LINK_KEYS)?.jsonLink()
        if (title.isEmpty() || link.isNullOrEmpty()) return null
        val url = resolveLink(link) ?: return null
        if (!isPlausibleArticleUrl(url)) return null
        return RawFeedEntry(
            title = title,
            summary = element.fieldValue(JSON_SUMMARY_KEYS)?.jsonText().orEmpty().toPlainText(),
            link = url,
            date = element.fieldValue(JSON_DATE_KEYS)?.jsonText().orEmpty()
        )
    }

    /** 字段名归一化：`readMoreLink` / `read_more_link` / `ReadMoreLink` 都按 `readmorelink` 匹配 */
    private fun JsonObject.fieldValue(keys: List<String>): JsonElement? {
        val normalized = entries.associate { (key, value) -> normalizeJsonKey(key) to value }
        return keys.firstNotNullOfOrNull { key -> normalized[normalizeJsonKey(key)] }
    }

    private fun normalizeJsonKey(key: String): String =
        key.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }

    /** 取 JSON 文本字段；兼容 `{ "text": "..." }` / `{ "value": ... }` 这类对象写法 */
    private fun JsonElement?.jsonText(): String? = when (this) {
        null -> null
        is JsonPrimitive -> if (this is JsonNull || !isString) null else content.takeIf { it.isNotBlank() }
        is JsonObject -> {
            val obj = this
            JSON_TEXT_VALUE_KEYS.firstNotNullOfOrNull { key -> obj[key]?.jsonText() }
        }
        else -> null
    }

    /** 取 JSON 链接字段；兼容 `{ "url": "..." }` / `{ "href": "..." }` 这类对象写法 */
    private fun JsonElement?.jsonLink(): String? = when (this) {
        null -> null
        is JsonPrimitive -> if (this is JsonNull || !isString) null else content.takeIf { it.isNotBlank() }
        is JsonObject -> {
            val obj = this
            JSON_LINK_VALUE_KEYS.firstNotNullOfOrNull { key -> obj[key]?.jsonLink() }
        }
        else -> null
    }

    // ── HTML ────────────────────────────────────────────────────────────────

    /**
     * HTML 兜底解析：按 `<a href>` 的链接与文字提取条目
     *
     * 只在拿到的不是 RSS / JSON 而是网页（CDN 错误页、被重定向到官网页面等）时使用。
     * 结果宁缺毋滥：只收 minecraft.net 站内链接，并过滤导航、登录、图片这类噪音，
     * 避免把错误页上的导航链接当成资讯展示给用户。
     */
    private fun parseHtmlEntries(html: String): List<RawFeedEntry> {
        val entries = LinkedHashMap<String, RawFeedEntry>()
        for (match in HTML_ANCHOR_REGEX.findAll(html)) {
            if (entries.size >= MAX_RAW_ENTRIES) break
            val url = resolveLink(match.groupValues[1]) ?: continue
            val title = match.groupValues[2].toPlainText()
            if (!isPlausibleEventLink(url, title)) continue
            entries.getOrPut(url) {
                RawFeedEntry(title = title, summary = "", link = url, date = "")
            }
        }
        return entries.values.toList()
    }

    private fun isPlausibleEventLink(url: String, title: String): Boolean {
        if (title.length !in MIN_HTML_TITLE_LENGTH..MAX_HTML_TITLE_LENGTH) return false
        if (title.lowercase(Locale.ROOT) in HTML_NOISE_TITLES) return false
        if (!isPlausibleArticleUrl(url)) return false
        return runCatching {
            val uri = URI(url)
            val host = uri.host?.lowercase(Locale.ROOT) ?: return@runCatching false
            if (host != "minecraft.net" && !host.endsWith(".minecraft.net")) return@runCatching false
            val path = uri.path.orEmpty()
            path.isNotEmpty() && path != "/"
        }.getOrDefault(false)
    }

    /** 兜底解析时的链接过滤：图片、静态资源、RSS 自身都不算资讯条目 */
    private fun isPlausibleArticleUrl(url: String): Boolean {
        if (url == MINECRAFT_COMMUNITY_RSS) return false
        val lower = url.lowercase(Locale.ROOT)
        if ("/feeds/" in lower) return false
        if ("/images/" in lower || "/assets/" in lower) return false
        return !IMAGE_EXTENSION_REGEX.containsMatchIn(lower)
    }

    private fun resolveLink(raw: String): String? {
        val value = decodeHtmlEntities(raw).trim()
        if (value.isEmpty()) return null
        return when {
            value.startsWith("https://") || value.startsWith("http://") -> value
            value.startsWith("//") -> "https:$value"
            value.startsWith("/") -> MINECRAFT_ORIGIN + value
            else -> null
        }
    }

    // ── 文本与日志工具 ──────────────────────────────────────────────────────

    /** 把带 HTML 标签 / 实体的文本压成单行纯文本（卡片最多显示两行，不能露出标签） */
    private fun String.toPlainText(): String = decodeHtmlEntities(
        replace(HTML_TAG_REGEX, " ")
    ).replace(WHITESPACE_REGEX, " ").trim()

    private fun decodeHtmlEntities(raw: String): String {
        if ('&' !in raw) return raw
        return HTML_ENTITY_REGEX.replace(raw) { match ->
            val entity = match.groupValues[1]
            when {
                entity.startsWith("#x", ignoreCase = true) ->
                    entity.drop(2).toIntOrNull(16)?.let(::codePointToString) ?: match.value
                entity.startsWith('#') ->
                    entity.drop(1).toIntOrNull()?.let(::codePointToString) ?: match.value
                else -> HTML_NAMED_ENTITIES[entity.lowercase(Locale.ROOT)] ?: match.value
            }
        }
    }

    private fun codePointToString(codePoint: Int): String? =
        runCatching { String(Character.toChars(codePoint)) }.getOrNull()

    /** 日志里只保留正文开头一小段：能看出对方返回的是 JSON / HTML / 错误页就够了 */
    private fun bodyPreview(
        text: String,
        limit: Int = LOG_BODY_PREVIEW_LENGTH
    ): String {
        val singleLine = text.replace(WHITESPACE_REGEX, " ").trim()
        return if (singleLine.length <= limit) singleLine else singleLine.take(limit) + "…"
    }

    /**
     * 抓取失败日志
     *
     * 同一来源连续失败只记一次 WARNING（其余降为 DEBUG），直到下一次成功。
     * 失败详情里带 HTTP 状态、Content-Type 与正文前缀（见 [fetchText] /
     * [parseFeedPayload] 构造的异常信息），方便用户反馈时定位「返回的到底是什么」。
     */
    private fun logFetchFailure(source: HomeFeedSource, error: Throwable) {
        val detail = describeFetchFailure(error)
        val firstFailure = synchronized(failureWarnedSources) {
            failureWarnedSources.add(source.id)
        }
        if (firstFailure) {
            Logger.warning(TAG, "Failed to fetch ${source.id}: $detail")
        } else {
            Logger.debug(TAG, "Failed to fetch ${source.id} again: $detail")
        }
    }

    private fun describeFetchFailure(error: Throwable): String = when (error) {
        is HomeFeedFetchException, is HomeFeedParseException ->
            error.message ?: error::class.simpleName.orEmpty()
        is ResponseException -> buildString {
            append("http=").append(error.response.status.value)
            append(", content-type=")
            append(error.response.headers[HttpHeaders.ContentType] ?: "unknown")
            append(", error=").append(error.message ?: error::class.simpleName.orEmpty())
        }
        else -> "${error::class.simpleName}: ${error.message}"
    }

    /** 网络层失败（非 2xx / 空响应），信息只写日志，不展示给用户 */
    private class HomeFeedFetchException(message: String) : Exception(message)

    /** 响应格式无法识别或解析失败 */
    private class HomeFeedParseException(message: String) : Exception(message)

    // ── 日期格式化 ──────────────────────────────────────────────────────────

    /** Mojang 内容里的日期是 `yyyy-MM-dd` */
    private fun formatDateText(raw: String?): String {
        val value = raw.orEmpty().trim()
        if (value.isEmpty()) return ""
        return runCatching {
            LocalDate.parse(value).format(FEED_DATE_FORMATTER)
        }.getOrDefault(value.take(10))
    }

    /** ISO-8601（Modrinth / CurseForge 的 `dateCreated`） */
    private fun formatIsoDate(raw: String?): String {
        val value = raw.orEmpty().trim()
        if (value.isEmpty()) return ""
        //带时区的 ISO-8601 用 Instant；带数字偏移（+08:00）的要走 OffsetDateTime
        runCatching {
            Instant.parse(value)
                .atZone(ZoneId.systemDefault())
                .format(FEED_DATE_FORMATTER)
        }.getOrNull()?.let { return it }
        return runCatching {
            java.time.OffsetDateTime.parse(value)
                .atZoneSameInstant(ZoneId.systemDefault())
                .format(FEED_DATE_FORMATTER)
        }.getOrDefault("")
    }

    /** RFC-1123（官网 RSS 的 pubDate，如 `Tue, 24 Nov 2026 20:00:20 Z`） */
    private fun formatRssDate(raw: String): String {
        val value = raw.trim()
        if (value.isEmpty()) return ""
        //SimpleDateFormat 的 `z` 不认 RFC-822 的 `Z`，先补成 GMT 再解析
        val normalized = if (value.endsWith(" Z", ignoreCase = true)) {
            value.dropLast(1) + "GMT"
        } else {
            value
        }
        runCatching {
            val parser = java.text.SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US)
            parser.parse(normalized)?.let { date ->
                java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
            }
        }.getOrNull()?.let { return it }
        return runCatching {
            java.time.OffsetDateTime.parse(normalized, DateTimeFormatter.RFC_1123_DATE_TIME)
                .format(FEED_DATE_FORMATTER)
        }.getOrDefault("")
    }

    /**
     * JSON / HTML 兜底解析时的日期：来源格式未知，依次尝试 `yyyy-MM-dd`、ISO-8601、RFC-1123；
     * 都认不出来就留空（宁可不显示日期，也不要显示半截时间戳）。
     */
    private fun formatFlexibleDate(raw: String): String {
        val value = raw.trim()
        if (value.isEmpty()) return ""
        if (DATE_ONLY_REGEX.matches(value)) return formatDateText(value)
        if (value.contains('T')) {
            return formatIsoDate(value).ifEmpty { formatRssDate(value) }
        }
        return formatRssDate(value)
    }

    // ── 磁盘缓存 ────────────────────────────────────────────────────────────

    private fun cacheDir(): File = File(PathManager.DIR_CACHE, "home_feed")

    private fun cacheFile(sourceId: String): File = File(cacheDir(), "$sourceId.json")

    private fun readCache(sourceId: String): HomeFeedCache? = runCatching {
        val file = cacheFile(sourceId)
        if (!file.isFile) return null
        GLOBAL_JSON.decodeFromString(
            HomeFeedCache.serializer(),
            file.readText()
        )
    }.getOrElse { e ->
        Logger.debug(TAG, "Failed to read cache of $sourceId: ${e.message}")
        null
    }

    private fun writeCache(sourceId: String, cache: HomeFeedCache) {
        runCatching {
            cacheDir().mkdirs()
            cacheFile(sourceId).writeText(
                GLOBAL_JSON.encodeToString(HomeFeedCache.serializer(), cache)
            )
        }.onFailure { e ->
            Logger.debug(TAG, "Failed to write cache of $sourceId: ${e.message}")
        }
    }
}

/** 资讯卡片日期统一显示成 `yyyy-MM-dd`，跨来源对齐，减少视觉噪音 */
private val FEED_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.getDefault())

/** 纯版本公告（快照 / 预发布 / 预览版更新日志）不算「活动」 */
private val VERSION_ANNOUNCEMENT_REGEX =
    Regex("(snapshot|pre-release|pre release|preview|changelog)", RegexOption.IGNORE_CASE)

/** 响应头里 `charset=...` 参数的取值 */
private val CONTENT_TYPE_CHARSET_REGEX =
    Regex("""charset\s*=\s*"?([^";\s]+)""", RegexOption.IGNORE_CASE)

/** 已经解码成 String 的 XML：规则只用来看开头那一段，不会匹配正文中间 */
private val XML_DECLARATION_REGEX = Regex("""^\s*<\?xml[^>]*\?>""")

/** HTML 标签：只保留文字，标签整体换成一个空格 */
private val HTML_TAG_REGEX = Regex("<[^>]+>")

/** 连续空白（含换行）：卡片和日志都只显示单行 */
private val WHITESPACE_REGEX = Regex("\\s+")

/** HTML 实体，如 `&amp;` / `&#39;` / `&#x27;` */
private val HTML_ENTITY_REGEX = Regex("""&(#[xX]?[0-9a-fA-F]+|[a-zA-Z]+);""")

/** HTML 兜底解析用的锚点：href 可能在任意属性位置 */
private val HTML_ANCHOR_REGEX = Regex(
    """<a\b[^>]*?\bhref\s*=\s*["']([^"']+)["'][^>]*>(.*?)</a>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
)

/** `yyyy-MM-dd` 形式的日期（其它格式交给 ISO / RFC 解析） */
private val DATE_ONLY_REGEX = Regex("""^\d{4}-\d{2}-\d{2}$""")

/** 图片 / 图标扩展名：兜底解析时这类链接不是资讯 */
private val IMAGE_EXTENSION_REGEX = Regex("""\.(png|jpe?g|webp|gif|svg|ico)(\?.*)?$""")

/** HTML 兜底解析时过滤的导航类链接文字 */
private val HTML_NOISE_TITLES = setOf(
    "home", "menu", "search", "log in", "sign in", "sign up", "download",
    "get minecraft", "read more", "learn more", "more", "next", "previous",
    "back", "here", "visit", "skip to content"
)

/** HTML 兜底解析时条目标题的合理长度 */
private const val MIN_HTML_TITLE_LENGTH = 4
private const val MAX_HTML_TITLE_LENGTH = 200

/** 常见 HTML 命名实体（只收资讯标题里会出现的几个，其余保留原样） */
private val HTML_NAMED_ENTITIES = mapOf(
    "amp" to "&",
    "lt" to "<",
    "gt" to ">",
    "quot" to "\"",
    "apos" to "'",
    "nbsp" to " ",
    "ndash" to "–",
    "mdash" to "—",
    "lsquo" to "‘",
    "rsquo" to "’",
    "ldquo" to "“",
    "rdquo" to "”",
    "hellip" to "…",
    "copy" to "©",
    "reg" to "®",
    "trade" to "™"
)

/** JSON 容错解析时用于匹配条目的字段名（会先做归一化，大小写 / 下划线都容忍） */
private val JSON_TITLE_KEYS = listOf("title", "headline", "subject", "name")
private val JSON_LINK_KEYS = listOf(
    "link", "url", "href", "permalink", "webUrl", "readMoreLink", "externalUrl"
)
private val JSON_SUMMARY_KEYS = listOf(
    "description", "summary", "excerpt", "text", "shortText", "body", "content"
)
private val JSON_DATE_KEYS = listOf(
    "date", "pubDate", "published", "publishedAt", "datePublished",
    "updated", "updatedAt", "created", "dateCreated"
)

/** JSON 字段值是对象时，从这些键里取文本 / 链接 */
private val JSON_TEXT_VALUE_KEYS = listOf("text", "value", "content", "rendered", "title", "name")
private val JSON_LINK_VALUE_KEYS = listOf("url", "href", "link", "value")

private const val MOJANG_CONTENT_BASE = "https://launchercontent.mojang.com"

private const val MOJANG_NEWS_URL_V2 = "$MOJANG_CONTENT_BASE/v2/news.json"
private const val MOJANG_NEWS_URL = "$MOJANG_CONTENT_BASE/news.json"
private const val MOJANG_JAVA_PATCH_NOTES_URL = "$MOJANG_CONTENT_BASE/v2/javaPatchNotes.json"

/** 官网域名：JSON / HTML 兜底解析时用来补全站内相对链接、过滤站外链接 */
private const val MINECRAFT_ORIGIN = "https://www.minecraft.net"
private const val MINECRAFT_COMMUNITY_RSS = "$MINECRAFT_ORIGIN/en-us/feeds/community-content/rss"

/** Mojang 内容里的图片是站内绝对路径（`/v2/images/...`），需要补全域名 */
private fun mojangImageUrl(raw: String?): String? {
    val value = raw.orEmpty().trim()
    if (value.isEmpty()) return null
    return if (value.startsWith("http://") || value.startsWith("https://")) {
        value
    } else {
        MOJANG_CONTENT_BASE + value
    }
}

// ── 各来源的响应模型（只声明用到的字段，未知字段交给 GLOBAL_JSON 忽略） ──────

@Serializable
private data class MojangNewsResponse(
    val entries: List<MojangNewsEntry> = emptyList()
)

@Serializable
private data class MojangNewsEntry(
    val title: String? = null,
    val id: String? = null,
    val date: String? = null,
    val text: String? = null,
    val readMoreLink: String? = null,
    @SerialName("playPageImage") val playPageImage: MojangImage? = null
)

@Serializable
private data class JavaPatchNotesResponse(
    val entries: List<JavaPatchNote> = emptyList()
)

@Serializable
private data class JavaPatchNote(
    val title: String? = null,
    val version: String? = null,
    val type: String? = null,
    val id: String? = null,
    val date: String? = null,
    @SerialName("shortText") val shortText: String? = null,
    val image: MojangImage? = null
)

@Serializable
private data class MojangImage(
    val url: String? = null
)

@Serializable
private data class ModrinthSearchResponse(
    val hits: List<ModrinthHit> = emptyList()
)

@Serializable
private data class ModrinthHit(
    @SerialName("project_id") val projectId: String? = null,
    val slug: String? = null,
    val title: String? = null,
    val description: String? = null,
    @SerialName("icon_url") val iconUrl: String? = null,
    @SerialName("date_created") val dateCreated: String? = null
)

@Serializable
private data class CurseForgeSearchResponse(
    val data: List<CurseForgeMod> = emptyList()
)

@Serializable
private data class CurseForgeMod(
    val id: Int? = null,
    val name: String? = null,
    val slug: String? = null,
    val summary: String? = null,
    @SerialName("dateCreated") val dateCreated: String? = null,
    val links: CurseForgeLinks? = null,
    val logo: CurseForgeLogo? = null
)

@Serializable
private data class CurseForgeLinks(
    @SerialName("websiteUrl") val websiteUrl: String? = null
)

@Serializable
private data class CurseForgeLogo(
    @SerialName("thumbnailUrl") val thumbnailUrl: String? = null
)
