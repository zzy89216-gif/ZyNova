/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.path

import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.utils.network.ResilientDns
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestPipeline
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.ConnectionPool
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody
import java.util.concurrent.TimeUnit

/**
 * 版本名可能带中文后缀（如 `28.1.1 测试版`），而 HTTP 头只允许 ASCII。
 *
 * 直接把它拼进 User-Agent 会让 OkHttp 抛
 * `Unexpected char 0xe6 ... in User-Agent value`，登录、下载、搜索全部失败。
 * 所以这里只保留可打印 ASCII：中文去掉，空格换成下划线；
 * 万一清空了就退回 `unknown`，绝不产生非法头。
 */
private val SAFE_VERSION_NAME: String = BuildConfig.VERSION_NAME
    .replace(Regex("[^\\x20-\\x7E]"), "")
    .trim()
    .replace(' ', '_')
    .ifBlank { "unknown" }

val URL_USER_AGENT: String = "${BuildKeys.LAUNCHER_SHORT_NAME}/Android_$SAFE_VERSION_NAME"
val TIME_OUT = TimeUnit.SECONDS.toMillis(30L)

/** 海量小文件多路复用客户端的读超时：比大文件更短，尽快触发换源 */
const val SMALL_FILE_READ_TIMEOUT_MS = 5_000L

const val HOST_CURSEFORGE_API = "api.curseforge.com"
const val HOST_CURSEFORGE_EDGE = "edge.forgecdn.net"

const val URL_MCMOD: String = "https://www.mcmod.cn/"
const val URL_MINECRAFT_VERSION_REPOS: String = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
const val URL_MINECRAFT_ASSETS_INDEX: String = "https://launchermeta.mojang.com/v1/packages"
const val URL_MINECRAFT_PURCHASE = "https://www.xbox.com/games/store/minecraft-java-bedrock-edition-for-pc/9nxp44l49shj"
const val URL_PROJECT: String = "https://github.com/zzy89216-gif/ZyNova"
/**
 * ZyNova 社区 Discord 服务器
 *
 * ⚠️ 必须使用**永久**邀请链接（不过期、无使用次数上限）。
 * 历史上更换过两次：`Tbn8Bqg2Yp` 与 `QwPpZQHrTa` 均已失效
 * （Discord API 返回 `50270 Invite is expired`）；当前 `dbHTApYNYJ`
 * 经 `curl https://discord.com/api/v10/invites/dbHTApYNYJ` 校验为 `expires_at = null`。
 * 若以后再次失效，请到「服务器设置 → 邀请」重新生成永久邀请，
 * 并同步更新 README（`README.md` / `README_EN.md` 与各语言 `i18n/<语言>/README.md`）
 * 与 HANDOFF 中的同一链接。
 */
const val URL_COMMUNITY: String = "https://discord.gg/dbHTApYNYJ"
const val URL_DISCORD: String = "https://discord.gg/dbHTApYNYJ"

/**
 * ZyNova 自己的更新体系：版本信息与安装包全部来自本项目的 GitHub Releases
 */
/**
 * 开源合规入口（关于页使用）
 *
 * 本项目按 GPL-3.0 分发，随包内置 LGPL / Apache-2.0 / MIT / AGPL-3.0 等第三方组件，
 * 依据各自许可证，**分发时必须让用户能拿到源码与完整声明**，
 * 所以「关于」页要把这两个地址直接摆出来，不能只写进仓库文档。
 */
const val URL_ZY_NOVA_LICENSE: String = "$URL_PROJECT/blob/main/LICENSE"
const val URL_ZY_NOVA_NOTICES: String = "$URL_PROJECT/blob/main/meta/THIRD_PARTY_NOTICES.md"

/**
 * 上游项目 Zalith Launcher 2（ZalithLauncher2）的仓库。
 * ZyNova 是其非官方修改版；关于页「开源与合规」的上游署名条目用此链接，
 * 不要当作 ZyNova 自己的项目地址或更新源。
 */
const val URL_UPSTREAM_ZL2_PROJECT: String = "https://github.com/ZalithLauncher/ZalithLauncher2"
const val URL_TERRACOTTA_SOURCE: String = "https://github.com/burningtnt/Terracotta"
const val URL_ZY_NOVA_RELEASES: String = "$URL_PROJECT/releases"
const val URL_ZY_NOVA_RELEASE_LATEST: String = "https://api.github.com/repos/zzy89216-gif/ZyNova/releases/latest"

/** Releases 列表（含 prerelease）：当前版本高于最新正式版时查这里，见 LauncherUpgradeViewModel */
const val URL_ZY_NOVA_RELEASES_LIST: String = "https://api.github.com/repos/zzy89216-gif/ZyNova/releases?per_page=30"

/**
 * ZyNova 自己的赞助入口（爱发电）
 *
 * ⚠️ 不要和 [URL_SUPPORT] 混用：
 * - 本常量 = **ZyNova 项目维护者**的赞助页面，用在「关于 → 项目维护者（zzy）」条目
 * - [URL_SUPPORT] = **上游作者 MovTery** 的赞助页面，用在「关于 → 致谢 → 上游作者」条目，
 *   属于必须保留的上游署名信息，**不要改成下面这个链接**
 */
const val URL_ZY_NOVA_SUPPORT: String = "https://afdian.com/a/hizzy"

const val URL_SUPPORT: String = "https://ifdian.net/a/MovTery"
const val URL_EASYTIER: String = "https://easytier.cn/"

const val URL_GITHUB_RENDERER_PLUGINS = "https://github.com/ShirosakiMio/FCLRendererPlugin/releases/tag/Renderer"
const val URL_GITHUB_DRIVER_PLUGINS = "https://github.com/FCL-Team/FCLDriverPlugin/releases/tag/Turnip"
const val URL_GITHUB_NATIVE_LIB_PLUGINS = "https://github.com/ZalithLauncher/NativeLibPlugin/releases"

const val URL_CLOUD_RENDERER_PLUGINS = "https://www.123865.com/s/YLIUVv-hae0v"
const val URL_CLOUD_DRIVE_DRIVER_PLUGINS = "https://www.123865.com/s/YLIUVv-3ae0v"
const val URL_CLOUD_NATIVE_LIB_PLUGINS = "https://www.123865.com/s/YLIUVv-Hae0v"

/**
 * CurseForge API Key 注入拦截器。
 *
 * 必须注册为**网络拦截器**（addNetworkInterceptor）：它在每次重定向的每一跳
 * 都会执行。低危汇总指出旧实现是应用拦截器，只在首跳注入，
 * OkHttp 跟随跨 host 重定向时只摘 Authorization、不摘 x-api-key，
 * 内置 Key 会被带去第三方 host。现在每一跳都重新判断：
 * - 目标是 CurseForge 官方 host 且 https → 注入；
 * - 其它 host（含跨 host 重定向、降级 http）→ 若带着我们的 Key 就摘掉。
 * Ktor 管线里那份注入（GLOBAL_CLIENT）只负责首跳，最终以这里为准。
 */
private val CURSEFORGE_INTERCEPTOR = Interceptor { chain ->
    val request = chain.request()
    val host = request.url.host
    val isCurseForgeHost = host == HOST_CURSEFORGE_API || host == HOST_CURSEFORGE_EDGE
    val apiKey = BuildKeys.CURSEFORGE_API
    val newRequest = when {
        isCurseForgeHost && request.url.scheme == "https" && apiKey.isNotBlank() ->
            request.newBuilder().header("x-api-key", apiKey).build()
        apiKey.isNotBlank() && request.header("x-api-key") == apiKey ->
            request.newBuilder().removeHeader("x-api-key").build()
        else -> request
    }
    chain.proceed(newRequest)
}

/**
 * An [Interceptor] that ensures the [URL_USER_AGENT] header is present on every request.
 *
 * If a request already carries a User-Agent header (set by [createRequestBuilder] or
 * similar), this interceptor is a no-op — avoiding duplicate headers.
 */
private val USER_AGENT_INTERCEPTOR = Interceptor { chain ->
    val request = chain.request()
    if (request.header("User-Agent") != null) {
        chain.proceed(request)
    } else {
        val newRequest = request.newBuilder()
            .header("User-Agent", URL_USER_AGENT)
            .build()
        chain.proceed(newRequest)
    }
}

val GLOBAL_JSON = Json {
    ignoreUnknownKeys = true
    explicitNulls = true
    coerceInputValues = true
}

val GLOBAL_CLIENT = HttpClient(OkHttp) {
    install(HttpTimeout) {
        requestTimeoutMillis = TIME_OUT
    }
    install(ContentNegotiation) {
        json(GLOBAL_JSON)
    }
    expectSuccess = true

    defaultRequest {
        header(HttpHeaders.UserAgent, URL_USER_AGENT)
    }
    engine {
        // 使用内置的 OkHttp 客户端
        preconfigured = createOkHttpClientBuilder().build()
    }
}.apply {
    requestPipeline.intercept(HttpRequestPipeline.State) {
        // 检查 host 是否为 CurseForge
        // 自动添加 CurseForge 的 api 密钥
        val host = context.url.host
        if (host == HOST_CURSEFORGE_API || host == HOST_CURSEFORGE_EDGE) {
            val apiKey = BuildKeys.CURSEFORGE_API
            if (apiKey.isNotBlank()) {
                context.header("x-api-key", apiKey)
            }
        }
    }
}

fun createRequestBuilder(url: String): Request.Builder {
    return createRequestBuilder(url, null)
}

fun createRequestBuilder(url: String, body: RequestBody?): Request.Builder {
    val request = Request.Builder().url(url).header("User-Agent", URL_USER_AGENT)
    body?.let{ request.post(it) }
    return request
}

/**
 * 创建一个OkHttpClient，可自定义一些内容
 */
fun createOkHttpClientBuilder(action: (OkHttpClient.Builder) -> Unit = { }): OkHttpClient.Builder {
    return OkHttpClient.Builder()
        .dns(ResilientDns) //系统 DNS 解析失败时，自动回退到 DoH 解析
        .protocols(listOf(Protocol.HTTP_1_1))
        .callTimeout(TIME_OUT, TimeUnit.MILLISECONDS)
        .addNetworkInterceptor(CURSEFORGE_INTERCEPTOR)
        .addInterceptor(USER_AGENT_INTERCEPTOR)
        .apply(action)
}

/**
 * 创建用于文件下载的 OkHttpClient。
 * 与普通 API 调用不同，文件下载需要更长的超时配置，且不设 callTimeout
 * （因为文件大小差异很大，不能用一个固定值限制整体下载时间）。
 *
 * 使用 OkHttp 替代 HttpURLConnection 的主要原因是：
 * OkHttp 使用自实现的 AsyncTimeout 机制，比依赖操作系统 socket 超时的
 * HttpURLConnection 在 Android 上更加可靠，能有效避免"卡 0b/s"问题。
 */
val DOWNLOAD_OKHTTP_CLIENT: OkHttpClient
    get() = downloadClient(listOf(Protocol.HTTP_1_1), readTimeoutOverrideMs = null)

/**
 * 支持 HTTP/2 多路复用的孪生客户端：用于海量小文件场景，
 * 数千次请求共享少数几条连接，消除逐文件 TCP+TLS 握手风暴。
 * 大文件的分段并发仍走强制 HTTP/1.1 的 [DOWNLOAD_OKHTTP_CLIENT]。
 *
 * 读超时较大文件客户端更短：小文件的读停摆几乎必然意味着源/链路出问题，
 * 尽早超时才能尽快轮转到镜像源，而不是整批停在 0B/s。
 * 因此这里**固定**用 [SMALL_FILE_READ_TIMEOUT_MS]，不跟随设置里的「读超时」。
 */
val DOWNLOAD_OKHTTP_CLIENT_MULTIPLEX: OkHttpClient
    get() = downloadClient(allowedProtocols = null, readTimeoutOverrideMs = SMALL_FILE_READ_TIMEOUT_MS)

/** 已构建的下载客户端缓存：key = 协议 + 连接超时 + 读超时 */
private val downloadClientCache = java.util.concurrent.ConcurrentHashMap<String, OkHttpClient>()

/**
 * 按当前「网络与下载」设置取下载客户端。
 *
 * ⚠️ 27.7.0 起连接 / 读超时是可配置的，所以客户端**不能**再写成 `by lazy` 单例，
 * 否则用户改完设置要重启才生效。这里按「协议 + 超时」做缓存：
 * 配置没变时复用同一个实例（不会每次下载都新建连接池）。
 */
private fun downloadClient(
    allowedProtocols: List<Protocol>?,
    readTimeoutOverrideMs: Long?
): OkHttpClient {
    val connectTimeoutMs = TimeUnit.SECONDS.toMillis(
        AllSettings.downloadConnectTimeout.getValue().toLong()
    )
    val readTimeoutMs = readTimeoutOverrideMs ?: TimeUnit.SECONDS.toMillis(
        AllSettings.downloadReadTimeout.getValue().toLong()
    )
    val cacheKey = buildString {
        append(allowedProtocols?.joinToString(",") ?: "multiplex")
        append('|').append(connectTimeoutMs)
        append('|').append(readTimeoutMs)
    }
    return downloadClientCache.getOrPut(cacheKey) {
        buildDownloadClient(allowedProtocols, connectTimeoutMs, readTimeoutMs)
    }
}

private fun buildDownloadClient(
    allowedProtocols: List<Protocol>?,
    connectTimeoutMillis: Long,
    readTimeoutMillis: Long
): OkHttpClient {
    return OkHttpClient.Builder()
        .dns(ResilientDns) //系统 DNS 解析失败时，自动回退到 DoH 解析
        .apply { allowedProtocols?.let { protocols(it) } } //不指定时默认协商 h2：单条多路复用连接承载海量小请求
        .connectionPool(ConnectionPool(64, 5, TimeUnit.MINUTES))
        .connectTimeout(connectTimeoutMillis, TimeUnit.MILLISECONDS)
        .readTimeout(readTimeoutMillis, TimeUnit.MILLISECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addNetworkInterceptor(CURSEFORGE_INTERCEPTOR)
        .addInterceptor(USER_AGENT_INTERCEPTOR)
        .build()
        // 注意：不设置 callTimeout，因为文件大小差异极大
        // 协程层的 withTimeout 提供整体兜底保护
}