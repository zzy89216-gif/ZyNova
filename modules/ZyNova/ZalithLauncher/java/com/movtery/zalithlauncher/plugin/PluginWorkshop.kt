/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 ZyNova Contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.plugin

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.FileProvider
import com.movtery.zalithlauncher.utils.logging.Logger
import com.zynova.plugin.api.ZyNovaPluginApi
import kotlinx.coroutines.CancellationException
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock

/**
 * 工坊里的一条插件记录（plugins/listings/<插件名>.json，一个插件一个文件）。
 *
 * 上架记录里的 iconUrl 字段客户端不解析、不展示：远程图标要逐卡抓取
 * 第三方图片（多一份网络与追踪面），工坊卡片也没有图标位；字段在
 * 记录里出现会被忽略，作者不要依赖它展示。
 */
data class WorkshopPlugin(
    val name: String,
    val description: String,
    val author: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val downloadUrl: String,
    val certSha256: String,
    val homepage: String?
)

/** 工坊列表一次拉取的结果：成功条目 + 失败条数（部分失败要明示，不装完整）。 */
data class WorkshopFetchResult(
    val plugins: List<WorkshopPlugin>,
    /** 拉取/解析/校验失败被跳过的条数（含超条目上限被截断的）。 */
    val failedCount: Int,
    /** 目录里记录文件总数（成功 + 失败）。 */
    val totalCount: Int,
    /** true = 全源失败后展示的本地缓存列表，可能不是最新，UI 必须明示。 */
    val stale: Boolean = false,
    /** 本次成功命中的源名称（镜像站/GitHub Pages/jsDelivr/raw/GitHub API）。 */
    val sourceLabel: String = "",
    /** stale 时各源失败原因汇总（人话，带源名与状态码），供 UI 展示。 */
    val errorDetail: String? = null
)

/** 工坊全源拉取失败且无本地缓存时抛出，message 为各源失败原因汇总。 */
class WorkshopFetchException(message: String) : IllegalStateException(message)

/** 工坊条目相对本机的安装状态。 */
enum class WorkshopInstallState {
    NOT_INSTALLED,
    INSTALLED,
    UPDATE_AVAILABLE,

    /** 本机已装同包名应用但签名指纹与工坊记录不一致：不能覆盖安装，须先卸载。 */
    SIGNATURE_MISMATCH
}

/**
 * 插件工坊：从仓库拉取上架记录、下载插件 APK、校验后调系统安装器。
 *
 * 上架记录一个插件一个文件：`plugins/listings/<插件名>.json`，
 * 文件名与记录内 name 字段一致。客户端优先拉汇总索引单文件
 * `plugins/index.json`（由 .github/scripts/build_plugin_index.py 从
 * listings 生成，官网构建时自动刷新发布），源链多镜像：
 * pages.dev 镜像 → GitHub Pages → jsDelivr CDN 单文件 → raw 直链，
 * 最后才用 GitHub API 列目录兜底。旧回退源 jsDelivr 数据接口列全仓
 * 文件在仓库超 50MB 时恒 403，已移除；GitHub API 在国内/VPN 共享
 * 出口常失败或限流，只配当最后兜底。单个记录校验失败只跳过该条；
 * 全源失败时展示上次成功落盘的本地缓存并明示可能不是最新，
 * 无缓存才报错，报错带每个源的名称与失败原因。
 *
 * 安全边界（审查 M-13/M-14/M-15/M-16）：
 * - 客户端镜像 CI（check_plugin_index.py）的记录校验：包名/版本/
 *   指纹格式、字段长度、downloadUrl 只允许 github.com 的 Release
 *   直链、homepage 只允许 https；不合规记录直接跳过，不靠 CI 兜底
 *   （仓库或 CDN 被污染时客户端仍自保）。正则一律全串匹配，
 *   不给尾随换行留绕过口。
 * - 下载的 APK 必须与上架记录的包名 + versionCode + versionName +
 *   签名证书 SHA-256 指纹全部一致，且声明了插件 Service
 *   （exported Service + API_VERSION meta-data；公开 API 读不到
 *   归档包的 intent-filter，EXTENSION action 的确切核对在安装后
 *   由 PluginDiscovery 完成，没声明的包不会出现在已安装列表），
 *   不一致直接拒绝安装并删临时文件，防 Release 资产被换成同签名
 *   旧版/非插件包绕过评审。
 * - 文件名必须与记录内 name 一致，不一致的记录直接跳过。
 * - 下载全局单飞：唯一临时文件落盘、校验通过后原子改名，
 *   并发点击不会互写同一文件（TOCTOU）。
 * - 列表拉取有总超时、响应大小与条目上限、有限并发与 TTL 缓存；
 *   部分条目失败时结果带失败条数，UI 明示列表可能不完整。
 * - 安装走系统安装器，用户在系统界面确认；安装后启用仍走
 *   警告 + 锁屏验密（见 PluginSettingsScreen），工坊不绕过。
 */
object PluginWorkshop {

    private const val TAG = "PluginWorkshop"

    /** 上架记录目录：一个插件一个 JSON，文件名 = 插件名 + .json。 */
    private const val LISTINGS_DIR = "plugins/listings"

    /** 汇总索引多镜像源链（名称 to 地址），按国内可达性排序逐个试。 */
    private val INDEX_SOURCES = listOf(
        "镜像站" to "https://zynova-launcher.pages.dev/plugins/index.json",
        "GitHub Pages" to
            "https://zzy89216-gif.github.io/ZyNova/plugins/index.json",
        "jsDelivr CDN" to
            "https://cdn.jsdelivr.net/gh/zzy89216-gif/ZyNova@main/plugins/index.json",
        "GitHub raw" to
            "https://raw.githubusercontent.com/zzy89216-gif/ZyNova/main/plugins/index.json"
    )

    /** 最后兜底：GitHub API 列目录逐个拉记录（国内/VPN 常失败或限流）。 */
    private const val GITHUB_LIST_URL =
        "https://api.github.com/repos/zzy89216-gif/ZyNova/contents/$LISTINGS_DIR?ref=main"

    /** 本地缓存文件名：上次成功拉到的汇总索引原文，全源失败时兜底展示。 */
    private const val INDEX_CACHE_FILE = "plugin-workshop-index.json"

    private const val MAX_APK_BYTES = 200L * 1024 * 1024

    // ---- 客户端镜像 CI 的记录校验规则（M-14）----
    // 与 .github/scripts/check_plugin_index.py 同口径，个别处更严：
    // 全串匹配（matches）防尾随换行绕过；downloadUrl 文件名只许
    // 单段且不带 query/fragment（CI 的 [^\s]+\.apk 偏松）。
    private val PACKAGE_RE =
        Regex("""[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+""")
    private val VERSION_NAME_RE =
        Regex("""[0-9]+(\.[0-9]+)*([\-+][0-9A-Za-z.\-]+)?""")
    private val FINGERPRINT_RE =
        Regex("""([0-9A-Fa-f]{2}:){31}[0-9A-Fa-f]{2}""")
    private val DOWNLOAD_URL_RE = Regex(
        """https://github\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+""" +
            """/releases/download/[^/\s?#\\]+/[^/\s?#\\]+\.apk"""
    )
    private const val MAX_NAME_LENGTH = 40
    private const val MAX_DESCRIPTION_LENGTH = 120
    private const val MAX_AUTHOR_LENGTH = 40
    private const val MAX_PACKAGE_LENGTH = 255
    private const val MAX_VERSION_NAME_LENGTH = 32

    /** 下载全局单飞锁（M-15）：同一时刻只允许一个工坊下载在跑。 */
    private val downloadLock = ReentrantLock()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            //列表请求总时长封顶，慢滴不能无限拖（M-16）
            .callTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            //https 不许被 302 降级到 http（M-14）；https->https
            //（GitHub raw / Release 资产 CDN）仍允许
            .followSslRedirects(false)
            .build()
    }

    /** APK 下载专用：读超时放宽、总时长给足大包慢网，但仍封顶。 */
    private val downloadClient: OkHttpClient by lazy {
        client.newBuilder()
            .readTimeout(60, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.MINUTES)
            .build()
    }

    // ---- 列表拉取限额（M-16）----
    /** 目录列表响应上限（jsDelivr flat 是全仓文件表，给足余量）。 */
    private const val MAX_LIST_BYTES = 4L * 1024 * 1024

    /** 单条记录文件上限（字段都有长度上限，64KiB 绰绰有余）。 */
    private const val MAX_LISTING_BYTES = 64L * 1024

    /** 工坊条目上限：超出部分截断并计入失败条数明示，不无限拉。 */
    private const val MAX_LISTINGS = 200

    /** 记录文件有限并发拉取，不再 N 条串行。 */
    private const val FETCH_CONCURRENCY = 4

    /** 列表缓存 TTL：回前台/重进页面在 TTL 内不重拉，省 GitHub 未授权配额。 */
    private const val CACHE_TTL_MS = 5L * 60 * 1000

    @Volatile
    private var cachedIndex: Pair<Long, WorkshopFetchResult>? = null

    /** 拉取单飞锁：并发调用串行化，后到者直接吃刚拉好的缓存。 */
    private val fetchLock = Any()

    /**
     * 带大小上限的 GET（M-16）：响应超 [maxBytes] 直接抛异常，
     * 不把无上限 body 读进内存。只许 https，最终落点也必须是 https。
     */
    private fun httpGet(url: String, maxBytes: Long, accept: String? = null): String {
        require(url.startsWith("https://")) { "工坊请求只允许 https：$url" }
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", "ZyNova-Plugin-Workshop")
        if (accept != null) builder.header("Accept", accept)
        client.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code} $url")
            }
            if (!response.request.url.isHttps) {
                throw IllegalStateException("请求被重定向到非 https 地址：$url")
            }
            val body = response.body
                ?: throw IllegalStateException("响应为空 $url")
            if (body.contentLength() > maxBytes) {
                throw IllegalStateException("响应超过大小上限 $url")
            }
            val out = ByteArrayOutputStream()
            body.byteStream().use { input ->
                val buffer = ByteArray(16 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > maxBytes) {
                        throw IllegalStateException("响应超过大小上限 $url")
                    }
                    out.write(buffer, 0, read)
                }
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }

    /**
     * 拉取工坊上架列表。TTL 内直接返回内存缓存；[forceRefresh] 为用户
     * 手动刷新/重试时绕过。源链逐个试汇总索引镜像，最后 GitHub API
     * 列目录兜底；成功即把索引原文落盘。全源失败时优先返回落盘缓存
     * （stale=true，UI 明示可能不是最新），无缓存才抛
     * [WorkshopFetchException]，message 汇总每个源的失败原因。
     */
    fun fetchIndex(context: Context, forceRefresh: Boolean = false): WorkshopFetchResult {
        if (!forceRefresh) {
            cachedIndex?.let { (cachedAt, result) ->
                if (SystemClock.elapsedRealtime() - cachedAt < CACHE_TTL_MS) {
                    return result
                }
            }
        }
        synchronized(fetchLock) {
            if (!forceRefresh) {
                cachedIndex?.let { (cachedAt, result) ->
                    if (SystemClock.elapsedRealtime() - cachedAt < CACHE_TTL_MS) {
                        return result
                    }
                }
            }
            val result = fetchIndexUncached(context)
            //stale 缓存结果不进内存 TTL 缓存，下次触发仍会重试网络
            if (!result.stale) {
                cachedIndex = SystemClock.elapsedRealtime() to result
            }
            return result
        }
    }

    private fun fetchIndexUncached(context: Context): WorkshopFetchResult {
        val errors = mutableListOf<String>()
        for ((label, url) in INDEX_SOURCES) {
            try {
                val body = httpGet(url, MAX_LIST_BYTES)
                val result = parseIndex(body)
                writeDiskCache(context, body)
                return result.copy(sourceLabel = label)
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Logger.warning(TAG, "工坊索引源失败：$label", t)
                errors.add("$label：${shortReason(t)}")
            }
        }
        try {
            return fetchFromGitHub().copy(sourceLabel = "GitHub API")
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Logger.warning(TAG, "工坊索引源失败：GitHub API", t)
            errors.add("GitHub API：${shortReason(t)}")
        }
        val detail = errors.joinToString("；")
        readDiskCache(context)?.let { cached ->
            return cached.copy(stale = true, errorDetail = detail)
        }
        throw WorkshopFetchException(detail)
    }

    /** 把异常压成人话短原因：去掉冗长 URL，保留状态码/异常类型。 */
    private fun shortReason(t: Throwable): String {
        val raw = (t.message ?: t.javaClass.simpleName)
            .replace(Regex("""\s+https://\S+"""), "")
            .trim()
        return if (raw.length > 80) raw.take(80) + "…" else raw
    }

    private fun writeDiskCache(context: Context, body: String) {
        runCatching {
            File(context.filesDir, INDEX_CACHE_FILE).writeText(body)
        }.onFailure { Logger.warning(TAG, "工坊索引落盘缓存失败", it) }
    }

    private fun readDiskCache(context: Context): WorkshopFetchResult? {
        val file = File(context.filesDir, INDEX_CACHE_FILE)
        if (!file.isFile || file.length() > MAX_LIST_BYTES) return null
        return runCatching { parseIndex(file.readText()) }
            .onFailure { Logger.warning(TAG, "工坊索引本地缓存不可用", it) }
            .getOrNull()
    }

    /**
     * 解析汇总索引 `plugins/index.json`：{version, plugins:[记录...]}，
     * 每条记录带 file 字段，继续做「文件名 = 插件名」校验；其余校验
     * 与单文件记录完全同口径（[parseListing]）。单条坏记录跳过计数，
     * 全部坏掉则抛异常让上层换下一个源，不拿空列表装成功；
     * plugins 为空数组是合法的「暂无上架」。
     */
    internal fun parseIndex(body: String): WorkshopFetchResult {
        val root = JSONObject(body)
        val array = root.optJSONArray("plugins")
            ?: throw IllegalStateException("索引格式不对：缺少 plugins 数组")
        val total = array.length()
        val limited = minOf(total, MAX_LISTINGS)
        var failedCount = total - limited
        val result = mutableListOf<WorkshopPlugin>()
        val seenPackages = mutableSetOf<String>()
        for (i in 0 until limited) {
            val item = array.optJSONObject(i)
            val plugin = item?.let {
                val fileName = it.optString("file")
                val expected = if (fileName.endsWith(".json")) {
                    fileName.removeSuffix(".json")
                } else {
                    it.optString("name")
                }
                runCatching { parseListing(it.toString(), expected) }
                    .onFailure { e ->
                        Logger.warning(TAG, "跳过解析失败的工坊记录", e)
                    }
                    .getOrNull()
            }
            when {
                plugin == null -> failedCount++
                seenPackages.add(plugin.packageName) -> result.add(plugin)
                else -> {
                    Logger.warning(TAG, "跳过包名重复的工坊记录：${plugin.packageName}")
                    failedCount++
                }
            }
        }
        if (total > 0 && result.isEmpty()) {
            throw IllegalStateException("索引里 $total 条记录全部校验失败")
        }
        return WorkshopFetchResult(
            plugins = result.sortedBy { it.name.lowercase() },
            failedCount = failedCount,
            totalCount = total
        )
    }

    /** 最后兜底：GitHub contents 接口列目录，逐个拉 download_url。 */
    private fun fetchFromGitHub(): WorkshopFetchResult {
        val body = httpGet(
            GITHUB_LIST_URL, MAX_LIST_BYTES,
            accept = "application/vnd.github+json"
        )
        val array = JSONArray(body)
        val files = mutableListOf<Pair<String, String>>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val name = item.optString("name")
            val downloadUrl = item.optString("download_url")
            if (item.optString("type") == "file" && name.endsWith(".json") &&
                downloadUrl.startsWith("https://")
            ) {
                files.add(name to downloadUrl)
            }
        }
        return fetchListings(files)
    }

    /**
     * 有限并发拉记录文件并解析（M-16）。单个失败（网络/解析/校验/
     * 包名重复）跳过该条并计入失败条数，UI 明示列表可能不完整；
     * 超条目上限的截断部分同样计入。目录非空但一条都没拉成时
     * 抛异常，让上层切回退源，而不是把空列表当成功展示。
     */
    private fun fetchListings(
        files: List<Pair<String, String>>
    ): WorkshopFetchResult {
        val sorted = files.sortedBy { it.first }
        val limited = sorted.take(MAX_LISTINGS)
        var failedCount = sorted.size - limited.size
        if (limited.isEmpty()) {
            return WorkshopFetchResult(emptyList(), failedCount, sorted.size)
        }
        val pool = Executors.newFixedThreadPool(FETCH_CONCURRENCY)
        val result = mutableListOf<WorkshopPlugin>()
        val seenPackages = mutableSetOf<String>()
        var lastError: Throwable? = null
        try {
            val futures = limited.map { (fileName, url) ->
                pool.submit(Callable<WorkshopPlugin?> {
                    try {
                        parseListing(
                            httpGet(url, MAX_LISTING_BYTES),
                            fileName.removeSuffix(".json")
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (t: Throwable) {
                        Logger.warning(TAG, "跳过拉取失败的工坊记录：$fileName", t)
                        null
                    }
                })
            }
            for (future in futures) {
                val plugin = try {
                    future.get()
                } catch (e: ExecutionException) {
                    val cause = e.cause
                    if (cause is CancellationException) throw cause
                    Logger.warning(TAG, "工坊记录拉取任务失败", cause ?: e)
                    lastError = cause ?: e
                    null
                } catch (e: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw CancellationException("工坊列表拉取已取消")
                }
                when {
                    plugin == null -> failedCount++
                    seenPackages.add(plugin.packageName) -> result.add(plugin)
                    else -> {
                        Logger.warning(
                            TAG, "跳过包名重复的工坊记录：${plugin.packageName}"
                        )
                        failedCount++
                    }
                }
            }
        } finally {
            pool.shutdownNow()
        }
        if (result.isEmpty()) {
            throw lastError
                ?: IllegalStateException("工坊记录全部拉取/解析失败")
        }
        return WorkshopFetchResult(
            plugins = result.sortedBy { it.name.lowercase() },
            failedCount = failedCount,
            totalCount = sorted.size
        )
    }

    /**
     * 解析单个上架记录。[expectedName] 为文件名去掉 .json，
     * 必须与记录内 name 一致；字段不全、类型不对或不合规
     * （镜像 CI 规则，见类注释 M-14）返回 null 跳过，
     * 不让一条坏数据拖垮整个列表。homepage 是可选字段：
     * 不合规只丢弃该字段（不展示主页按钮），不拖垮整条记录。
     */
    internal fun parseListing(json: String, expectedName: String): WorkshopPlugin? {
        val item = JSONObject(json)

        fun reject(reason: String): WorkshopPlugin? {
            Logger.warning(TAG, "跳过不合规的工坊记录 $expectedName：$reason")
            return null
        }
        //严格取字符串：数字/布尔等非字符串类型不许被 optString 默默转成文本
        fun stringField(key: String): String? = item.opt(key) as? String

        val name = stringField("name") ?: return reject("name 缺失或非字符串")
        val description = stringField("description")
            ?: return reject("description 缺失或非字符串")
        val author = stringField("author") ?: return reject("author 缺失或非字符串")
        val packageName = stringField("packageName")
            ?: return reject("packageName 缺失或非字符串")
        val versionName = stringField("versionName")
            ?: return reject("versionName 缺失或非字符串")
        val downloadUrl = stringField("downloadUrl")
            ?: return reject("downloadUrl 缺失或非字符串")
        val certSha256 = stringField("certSha256")?.trim()
            ?: return reject("certSha256 缺失或非字符串")
        //versionCode 必须是 JSON 整数（org.json 整数解析为 Int/Long，
        //小数是 Double、字符串是 String，都拒绝，与 CI 类型检查同口径）
        val versionCode = when (val raw = item.opt("versionCode")) {
            is Int -> raw.toLong()
            is Long -> raw
            else -> return reject("versionCode 缺失或非整数")
        }

        if (name != expectedName) {
            return reject("文件名与插件名不一致：$expectedName != $name")
        }
        if (name.isBlank() || name.length > MAX_NAME_LENGTH ||
            name.any { it in "/\\:*?\"<>|" || it.isISOControl() }
        ) {
            return reject("name 不合规")
        }
        if (description.isBlank() || description.length > MAX_DESCRIPTION_LENGTH) {
            return reject("description 不合规")
        }
        if (author.isBlank() || author.length > MAX_AUTHOR_LENGTH) {
            return reject("author 不合规")
        }
        if (packageName.length > MAX_PACKAGE_LENGTH ||
            !PACKAGE_RE.matches(packageName)
        ) {
            return reject("packageName 格式不合法：$packageName")
        }
        //已下架并被宿主熔断的插件：CDN / 本地缓存里的旧索引
        //即使还带着它，也不再展示、不再给下载入口
        if (PluginBlocklist.isBlocked(packageName)) {
            return reject("该插件已下架并被宿主熔断：$packageName")
        }
        if (versionName.length > MAX_VERSION_NAME_LENGTH ||
            !VERSION_NAME_RE.matches(versionName)
        ) {
            return reject("versionName 格式不合法：$versionName")
        }
        if (versionCode <= 0L || versionCode > Int.MAX_VALUE.toLong()) {
            return reject("versionCode 必须为正整数：$versionCode")
        }
        if (!FINGERPRINT_RE.matches(certSha256)) {
            return reject("certSha256 不是冒号分隔的 32 字节指纹")
        }
        if (!isValidDownloadUrl(downloadUrl)) {
            return reject("downloadUrl 只允许 GitHub Release 直链：$downloadUrl")
        }

        val homepage = stringField("homepage")?.takeIf { candidate ->
            isValidHttpsUrl(candidate).also { valid ->
                if (!valid) {
                    Logger.warning(
                        TAG, "工坊记录 $expectedName 的 homepage 非 https，已丢弃"
                    )
                }
            }
        }
        return WorkshopPlugin(
            name = name,
            description = description,
            author = author,
            packageName = packageName,
            versionName = versionName,
            versionCode = versionCode,
            downloadUrl = downloadUrl,
            certSha256 = certSha256,
            homepage = homepage
        )
    }

    /**
     * downloadUrl 校验（M-14）：只允许
     * https://github.com/<owner>/<repo>/releases/download/<tag>/<file>.apk
     * 且无 query/fragment、无 . / .. 路径段、无 userinfo。
     */
    internal fun isValidDownloadUrl(url: String): Boolean {
        if (!DOWNLOAD_URL_RE.matches(url)) return false
        if (url.split('/').any { it == "." || it == ".." }) return false
        val parsed = url.toHttpUrlOrNull() ?: return false
        return parsed.isHttps && parsed.host == "github.com" &&
            parsed.username.isEmpty() && parsed.password.isEmpty()
    }

    /**
     * homepage 等外链校验（M-14）：只允许 https、无 userinfo
     * （防 https://github.com@evil.example 式伪装）、无空白/控制符
     * （防 intent:// 等任意 scheme 进 ACTION_VIEW）。UI 点击时再查一遍。
     */
    internal fun isValidHttpsUrl(url: String): Boolean {
        if (url.any { it.isISOControl() || it.isWhitespace() }) return false
        val parsed = url.toHttpUrlOrNull() ?: return false
        return parsed.isHttps && parsed.host.isNotEmpty() &&
            parsed.username.isEmpty() && parsed.password.isEmpty()
    }

    /**
     * 本机已装版本与工坊条目比对（M-13）：先比签名指纹——同包名
     * 不同签名不是「已安装/可更新」，系统也拒绝覆盖安装，单独报
     * [WorkshopInstallState.SIGNATURE_MISMATCH]，不误报已装。
     */
    fun installState(context: Context, plugin: WorkshopPlugin): WorkshopInstallState {
        //在工坊卡片组合期调用：PackageManager 任何异常都不能带崩页面，
        //按未安装处理，下载时仍有包名/指纹全量校验兜底
        val info = try {
            context.packageManager?.getPackageInfo(
                plugin.packageName, signingFlags()
            ) ?: return WorkshopInstallState.NOT_INSTALLED
        } catch (e: PackageManager.NameNotFoundException) {
            return WorkshopInstallState.NOT_INSTALLED
        } catch (t: Throwable) {
            Logger.warning(TAG, "查询工坊插件安装状态失败：${plugin.packageName}", t)
            return WorkshopInstallState.NOT_INSTALLED
        }
        val installedCert = runCatching {
            PluginDiscovery.signingCertSha256(info)
        }.getOrDefault("")
        if (installedCert.isEmpty() ||
            PluginDiscovery.normalizeFingerprint(installedCert) !=
            PluginDiscovery.normalizeFingerprint(plugin.certSha256)
        ) {
            return WorkshopInstallState.SIGNATURE_MISMATCH
        }
        val installedCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
        return if (plugin.versionCode > installedCode) {
            WorkshopInstallState.UPDATE_AVAILABLE
        } else {
            WorkshopInstallState.INSTALLED
        }
    }

    /** 取签名证书的 PackageManager flags（API 28 前后不同）。 */
    private fun signingFlags(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

    /** 是否已获得「安装未知应用」授权（Android 8+ 按应用授权）。 */
    fun canRequestInstall(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            runCatching {
                context.packageManager?.canRequestPackageInstalls() == true
            }.getOrDefault(false)
    }

    /** 跳系统设置给本应用开「安装未知应用」授权。 */
    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * 下载并校验插件 APK，成功返回缓存文件；校验不一致抛异常并删
     * 临时文件。应在 IO 线程调用。[onProgress] 回报 0..1，
     * 未知总长时不回调。
     *
     * 单飞（M-15）：已有下载在跑时直接抛异常，不排队互写；
     * 落盘先写唯一临时文件，校验通过后原子改名到确定文件名，
     * 校验后文件不会被另一次下载覆盖。失败只删自己的临时文件，
     * 不动已有的已校验文件。
     */
    fun downloadAndVerify(
        context: Context,
        plugin: WorkshopPlugin,
        onProgress: (Float) -> Unit = {}
    ): File {
        //落盘前再验一遍记录（防调用方绕过 parseListing 构造条目，M-14）：
        //包名进缓存文件名，含 ../ 会穿越目录，校验失败时 delete 还会
        //删到穿越目标——这里先把包名/版本/直链全部钉死再拼路径。
        require(PACKAGE_RE.matches(plugin.packageName)) { "包名格式不合法" }
        require(plugin.versionCode in 1..Int.MAX_VALUE.toLong()) {
            "versionCode 必须为正整数"
        }
        require(isValidDownloadUrl(plugin.downloadUrl)) {
            "下载直链只允许 GitHub Release 直链"
        }
        if (!downloadLock.tryLock()) {
            throw IllegalStateException("已有插件正在下载，请等它完成")
        }
        try {
            val dir = File(context.cacheDir, "plugin-workshop")
            if (!dir.isDirectory && !dir.mkdirs()) {
                throw IllegalStateException("无法创建工坊缓存目录")
            }
            //清掉进程被杀时遗留的临时文件（单飞锁内，无并发下载在用）
            dir.listFiles()?.forEach { stale ->
                if (stale.name.startsWith(TEMP_PREFIX) &&
                    stale.name.endsWith(TEMP_SUFFIX)
                ) {
                    stale.delete()
                }
            }
            val target = File(
                dir, "${plugin.packageName}-${plugin.versionCode}.apk"
            )
            //canonical 校验：目标必须直属缓存目录（M-14）
            if (target.canonicalFile.parentFile != dir.canonicalFile) {
                throw IllegalStateException("缓存文件路径不合法")
            }
            val temp = File.createTempFile(TEMP_PREFIX, TEMP_SUFFIX, dir)
            try {
                downloadTo(plugin, temp, onProgress)
                verifyApk(context, plugin, temp)
                moveAtomically(temp, target)
                return target
            } catch (t: Throwable) {
                temp.delete()
                throw t
            }
        } finally {
            downloadLock.unlock()
        }
    }

    private const val TEMP_PREFIX = "dl-"
    private const val TEMP_SUFFIX = ".apk.part"

    /** 把 APK 流式下载到 [temp]，超大小上限/非 https 落点直接抛异常。 */
    private fun downloadTo(
        plugin: WorkshopPlugin,
        temp: File,
        onProgress: (Float) -> Unit
    ) {
        val request = Request.Builder()
            .url(plugin.downloadUrl)
            .header("User-Agent", "ZyNova-Plugin-Workshop")
            .build()
        downloadClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("下载失败 HTTP ${response.code}")
            }
            //重定向后落点仍必须是 https（followSslRedirects=false
            //已拦降级，这里再核一遍最终 URL，M-14）
            if (!response.request.url.isHttps) {
                throw IllegalStateException("下载被重定向到非 https 地址，已拒绝")
            }
            val body = response.body ?: throw IllegalStateException("下载响应为空")
            val total = body.contentLength()
            if (total > MAX_APK_BYTES) {
                throw IllegalStateException("插件 APK 超过大小上限")
            }
            var copied = 0L
            body.byteStream().use { input ->
                temp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        if (Thread.currentThread().isInterrupted) {
                            throw CancellationException("下载已取消")
                        }
                        val read = input.read(buffer)
                        if (read < 0) break
                        copied += read
                        if (copied > MAX_APK_BYTES) {
                            throw IllegalStateException("插件 APK 超过大小上限")
                        }
                        output.write(buffer, 0, read)
                        if (total > 0) {
                            onProgress((copied.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
            }
        }
    }

    /** 校验通过后原子改名；文件系统不支持原子移动时退回普通改名。 */
    private fun moveAtomically(temp: File, target: File) {
        try {
            Files.move(
                temp.toPath(), target.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
        } catch (e: AtomicMoveNotSupportedException) {
            if (!temp.renameTo(target)) {
                throw IllegalStateException("下载文件落盘失败")
            }
        }
    }

    /**
     * 核对 APK 与上架记录全部一致（M-13）：包名、versionCode、
     * versionName、签名指纹，并声明了插件 Service。不一致抛异常
     * （防 Release 资产被换成同签名旧版/非插件包绕过评审）。
     */
    private fun verifyApk(context: Context, plugin: WorkshopPlugin, file: File) {
        val pm = context.packageManager
        val flags = signingFlags() or
            PackageManager.GET_SERVICES or
            PackageManager.GET_META_DATA
        val archive = pm.getPackageArchiveInfo(file.absolutePath, flags)
            ?: throw IllegalStateException("下载文件不是有效的 APK")
        if (archive.packageName != plugin.packageName) {
            throw IllegalStateException(
                "APK 包名 ${archive.packageName} 与工坊记录 ${plugin.packageName} 不一致，已拒绝安装"
            )
        }
        val archiveCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archive.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            archive.versionCode.toLong()
        }
        if (archiveCode != plugin.versionCode) {
            throw IllegalStateException(
                "APK versionCode $archiveCode 与工坊记录 ${plugin.versionCode} 不一致，已拒绝安装"
            )
        }
        if ((archive.versionName ?: "") != plugin.versionName) {
            throw IllegalStateException(
                "APK versionName ${archive.versionName} 与工坊记录 ${plugin.versionName} 不一致，已拒绝安装"
            )
        }
        val actualCert = PluginDiscovery.signingCertSha256(archive)
        if (actualCert.isEmpty() ||
            PluginDiscovery.normalizeFingerprint(actualCert) !=
            PluginDiscovery.normalizeFingerprint(plugin.certSha256)
        ) {
            throw IllegalStateException("APK 签名指纹与工坊记录不一致，已拒绝安装")
        }
        //插件 Service 声明：exported Service + API_VERSION meta-data
        //（service 级优先，application 级也认，与发现层回退口径一致）。
        //公开 API 读不到归档包 intent-filter，EXTENSION action 的
        //确切核对在安装后由 PluginDiscovery 完成。
        val services = archive.services?.toList().orEmpty()
        val appMeta = archive.applicationInfo?.metaData
        val declaresExtension = services.any { service ->
            service.exported &&
                ((service.metaData?.getInt(ZyNovaPluginApi.META_API_VERSION, 0) ?: 0) > 0 ||
                    (appMeta?.getInt(ZyNovaPluginApi.META_API_VERSION, 0) ?: 0) > 0)
        }
        if (!declaresExtension) {
            throw IllegalStateException(
                "APK 未声明 ZyNova 插件 Service（exported Service + API_VERSION），已拒绝安装"
            )
        }
    }

    /** 调系统安装器安装已校验的 APK。 */
    fun launchInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
