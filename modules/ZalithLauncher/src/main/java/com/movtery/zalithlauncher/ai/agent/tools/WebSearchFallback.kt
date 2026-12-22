/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 */

package com.movtery.zalithlauncher.ai.agent.tools

import androidx.annotation.StringRes
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ai.aiString
import com.movtery.zalithlauncher.utils.logging.Logger
import okhttp3.Request
import java.io.IOException
import java.io.InterruptedIOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * 联网搜索的多引擎兜底链（议题 #106 第 1 条）。
 *
 * 背景：`web_search` 原先只打 DuckDuckGo HTML 端点，真机上该端点 100% 返回人机校验页，
 * 而旧实现单点失败就等于整体失败 —— 用户看到的现象是「联网搜索从来没成功过」。
 *
 * 现在的策略：
 * 1. **单点失败不再等于整体失败**：按顺序尝试多个公开结果页
 *    （DuckDuckGo HTML、DuckDuckGo Lite、Bing、Mojeek；中文关键词额外插一条百度），
 *    任意一级拿到结果就返回；
 * 2. **每级失败都有分类**：网络异常 / 被风控拦截 / 无结果 / 解析失败，
 *    逐级写进日志与返回文本，模型和用户都能看出卡在哪一级、为什么；
 * 3. **总时长有预算**：整条链共用一个总超时，剩余时间不够就跳过后续引擎并注明，
 *    避免一次搜索把 AI 工具调用拖到一两分钟；
 * 4. **解析分层**：先按各引擎的结构化选择器解析，失败再退回「扫所有外链」的通用解析，
 *    页面小改版不至于直接全灭。
 *
 * 只复用项目已有的 OkHttp（[httpClient]），不新增第三方搜索 SDK。
 * 这里只依赖 HTML 结构，不保证各家站点长期不变；解析器都留了通用兜底。
 */
private const val TAG = "AIToolWebSearch"

/** 整条兜底链的总时间预算：用光后不再开新请求，避免工具调用长时间无响应 */
private const val TOTAL_BUDGET_MS = 35_000L

/** 单个引擎的请求超时上限；实际取「剩余总预算」与它的较小值 */
private const val PER_ENGINE_TIMEOUT_MS = 9_000L

/** 剩余预算低于这个值就不再开新请求，直接记为「预算用尽、跳过」 */
private const val MIN_ENGINE_BUDGET_MS = 1_500L

/** 单个引擎最多保留多少条结果（web_search 的 limit 上限是 10，留同样的上限即可） */
private const val MAX_HITS_PER_ENGINE = 10

/** 结果链接里排除静态资源，避免把脚本 / 图标 / 字体当成搜索结果 */
private val SKIP_LINK_SUFFIXES = listOf(
    ".css", ".js", ".png", ".jpg", ".jpeg", ".gif", ".svg", ".ico",
    ".woff", ".woff2", ".webp", ".mp4", ".apk", ".zip"
)

/** DuckDuckGo 的风控页 / 人机校验页标记（HTML 版与 Lite 版共用） */
private val DDG_BLOCKED_MARKERS = listOf("anomaly", "captcha", "challenge", "unusual traffic")

/** DuckDuckGo 明确表示「没有结果」的文案 */
private val DDG_NO_RESULT_MARKERS = listOf("no results", "did not match any documents", "没有找到")

/** Bing 的验证页 / 限流页标记 */
private val BING_BLOCKED_MARKERS = listOf("captcha", "unusual traffic", "verify you are human", "正在验证")

/** Bing 明确表示「没有结果」的文案 */
private val BING_NO_RESULT_MARKERS = listOf("there are no results for", "没有与此相关的结果")

/** Mojeek 的验证页标记 */
private val MOJEEK_BLOCKED_MARKERS = listOf("captcha", "unusual traffic", "verify you are human")

/** Mojeek 明确表示「没有结果」的文案 */
private val MOJEEK_NO_RESULT_MARKERS = listOf("no results", "nothing found")

/** 百度的安全验证页标记 */
private val BAIDU_BLOCKED_MARKERS = listOf("安全验证", "网络不给力", "captcha")

/** 百度明确表示「没有结果」的文案 */
private val BAIDU_NO_RESULT_MARKERS = listOf("没有找到相关的", "很抱歉，没有找到", "没有找到与")

/** 一条搜索结果 */
private data class SearchHit(val title: String, val link: String)

/** 失败分类：既用于日志，也用于回给模型 / 用户的可读说明 */
private enum class SearchFailure(@StringRes val labelRes: Int, val logName: String) {
    /** 网络不通、DNS 失败、连接被重置、超时 */
    NETWORK(R.string.ai_web_search_fail_network, "network"),

    /** 被风控 / 人机校验 / 限流挡住（HTTP 202 / 403 / 429 / 503 或页面里带验证标记） */
    BLOCKED(R.string.ai_web_search_fail_blocked, "blocked"),

    /** 页面正常返回，但引擎明确说没有结果 */
    NO_RESULT(R.string.ai_web_search_fail_no_result, "no-result"),

    /** 页面正常返回，但按现有结构一条都没解析出来（多半是页面改版） */
    PARSE(R.string.ai_web_search_fail_parse, "parse-failed"),

    /** 总时间预算用尽，根本没发请求 */
    SKIPPED(R.string.ai_web_search_fail_skipped, "skipped"),
}

/** 一次引擎尝试的结果 */
private data class Attempt(
    val engine: SearchEngine,
    val hits: List<SearchHit>,
    val failure: SearchFailure?,
    val detail: String
) {
    val ok: Boolean get() = failure == null && hits.isNotEmpty()
}

/**
 * 一个搜索引擎端点的定义。
 *
 * @param id 日志里用的稳定标识
 * @param nameRes 回给用户的引擎名（要本地化）
 * @param queryUrl 用关键词拼出结果页地址
 * @param blockedMarkers 命中这些词就判定为「被风控拦截」
 * @param noResultMarkers 命中这些词就判定为「无结果」（仅在解析不到结果时使用）
 * @param parse 从 HTML 里抽结果；必须自己对页面结构做分层兜底
 */
private class SearchEngine(
    val id: String,
    @StringRes val nameRes: Int,
    val queryUrl: (String) -> String,
    val blockedMarkers: List<String>,
    val noResultMarkers: List<String>,
    val parse: (String) -> List<SearchHit>
)

// ---------------------------------------------------------------------------
// 引擎清单
// ---------------------------------------------------------------------------

private val DDG_HTML_ENGINE = SearchEngine(
    id = "ddg-html",
    nameRes = R.string.ai_web_search_engine_ddg_html,
    queryUrl = { "https://html.duckduckgo.com/html/?q=" + encodeQuery(it) },
    blockedMarkers = DDG_BLOCKED_MARKERS,
    noResultMarkers = DDG_NO_RESULT_MARKERS,
    parse = ::parseDuckDuckGo
)

private val DDG_LITE_ENGINE = SearchEngine(
    id = "ddg-lite",
    nameRes = R.string.ai_web_search_engine_ddg_lite,
    queryUrl = { "https://lite.duckduckgo.com/lite/?q=" + encodeQuery(it) },
    blockedMarkers = DDG_BLOCKED_MARKERS,
    noResultMarkers = DDG_NO_RESULT_MARKERS,
    parse = ::parseDuckDuckGo
)

private val BING_ENGINE = SearchEngine(
    id = "bing",
    nameRes = R.string.ai_web_search_engine_bing,
    queryUrl = { "https://www.bing.com/search?q=" + encodeQuery(it) + "&form=QBLH" },
    blockedMarkers = BING_BLOCKED_MARKERS,
    noResultMarkers = BING_NO_RESULT_MARKERS,
    parse = ::parseBing
)

private val MOJEEK_ENGINE = SearchEngine(
    id = "mojeek",
    nameRes = R.string.ai_web_search_engine_mojeek,
    queryUrl = { "https://www.mojeek.com/search?q=" + encodeQuery(it) },
    blockedMarkers = MOJEEK_BLOCKED_MARKERS,
    noResultMarkers = MOJEEK_NO_RESULT_MARKERS,
    parse = ::parseMojeek
)

private val BAIDU_ENGINE = SearchEngine(
    id = "baidu",
    nameRes = R.string.ai_web_search_engine_baidu,
    queryUrl = { "https://www.baidu.com/s?ie=utf-8&wd=" + encodeQuery(it) },
    blockedMarkers = BAIDU_BLOCKED_MARKERS,
    noResultMarkers = BAIDU_NO_RESULT_MARKERS,
    parse = ::parseBaidu
)

/**
 * 按关键词决定尝试顺序。
 *
 * 顺序原则：先 DuckDuckGo（两个端点结果质量最稳、页面最好解析），再 Bing / Mojeek；
 * 中文关键词额外插一条百度，因为 Bing 与 Mojeek 对中文长尾词覆盖较差。
 */
private fun enginesFor(query: String): List<SearchEngine> {
    val engines = mutableListOf(DDG_HTML_ENGINE, DDG_LITE_ENGINE, BING_ENGINE)
    if (query.any { it.code > 0x2E80 }) engines += BAIDU_ENGINE
    engines += MOJEEK_ENGINE
    return engines
}

// ---------------------------------------------------------------------------
// 对外入口
// ---------------------------------------------------------------------------

/**
 * 多引擎搜索入口：依次尝试，第一个拿到结果的引擎胜出。
 *
 * 无论成功还是失败，返回文本开头都会写明「哪个引擎命中 / 试过哪些引擎、各自失败原因」，
 * 模型据此可以把真实原因转述给用户，而不是笼统回一句「搜索失败」。
 *
 * 该方法会阻塞到拿到结果或预算用尽，调用方必须放在 IO 线程。
 */
internal fun webSearchFallback(query: String, limit: Int): String {
    val engines = enginesFor(query)
    val deadline = System.currentTimeMillis() + TOTAL_BUDGET_MS
    val attempts = mutableListOf<Attempt>()

    engines.forEach { engine ->
        val remaining = deadline - System.currentTimeMillis()
        if (remaining < MIN_ENGINE_BUDGET_MS) {
            attempts += Attempt(engine, emptyList(), SearchFailure.SKIPPED, "")
            Logger.info(TAG, "web_search skip ${engine.id}: overall budget exhausted")
            return@forEach
        }
        val timeout = minOf(PER_ENGINE_TIMEOUT_MS, remaining)
        val startedAt = System.currentTimeMillis()
        val page = fetchSearchPage(engine.queryUrl(query), timeout)
        val attempt = classify(engine, page, limit)
        val cost = System.currentTimeMillis() - startedAt
        attempts += attempt
        if (attempt.ok) {
            Logger.info(TAG, "web_search ok via ${engine.id} in ${cost}ms, hits=${attempt.hits.size}")
            return formatSuccess(query, attempt, attempts)
        }
        Logger.warning(
            TAG,
            "web_search ${engine.id} failed in ${cost}ms: " +
                    "${attempt.failure?.logName} ${attempt.detail}".trim()
        )
    }

    Logger.warning(TAG, "web_search all ${attempts.size} engines failed for query length=${query.length}")
    return formatFailure(query, attempts)
}

// ---------------------------------------------------------------------------
// 请求与失败分类
// ---------------------------------------------------------------------------

/** 单次请求的结果；失败时 [error] 非空，HTTP 非 2xx 时 [httpCode] 保留状态码 */
private class PageFetch(
    val body: String? = null,
    val httpCode: Int = 0,
    val error: Throwable? = null,
    val timedOut: Boolean = false
)

/**
 * 抓一次结果页。
 *
 * 每次请求单独构建一个带 callTimeout 的客户端（newBuilder 会复用连接池与线程池，开销很小），
 * 这样整条链的总预算才能真正生效，单点不会无限等。
 */
private fun fetchSearchPage(url: String, timeoutMs: Long): PageFetch {
    val request = Request.Builder()
        .url(url)
        .header("User-Agent", USER_AGENT)
        .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
        .header("Accept-Language", acceptLanguage())
        .header("Cache-Control", "no-cache")
        .build()
    val client = httpClient.newBuilder()
        .callTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .connectTimeout(minOf(timeoutMs, 8_000L), TimeUnit.MILLISECONDS)
        .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .build()
    return try {
        client.newCall(request).execute().use { response ->
            PageFetch(body = response.body?.string().orEmpty(), httpCode = response.code)
        }
    } catch (e: InterruptedIOException) {
        PageFetch(error = e, timedOut = true)
    } catch (e: IOException) {
        PageFetch(error = e)
    }
}

/** 按系统语言发 Accept-Language，让引擎返回对应语言的结果页 */
private fun acceptLanguage(): String {
    val tag = runCatching { java.util.Locale.getDefault().toLanguageTag() }.getOrNull()
        ?.takeIf { it.isNotBlank() } ?: "zh-CN"
    return "$tag,$tag;q=0.9,en;q=0.8"
}

/**
 * 把一次 [PageFetch] 归类成 [Attempt]。
 *
 * 分类顺序很重要：先看请求是否直接失败，再看 HTTP 状态是不是被风控 / 限流，
 * 最后才解析页面 —— 否则验证页也会被当成「解析失败」，用户就看不出真正原因。
 */
private fun classify(engine: SearchEngine, page: PageFetch, limit: Int): Attempt {
    page.error?.let { error ->
        val detail = when {
            page.timedOut || error is InterruptedIOException ->
                aiString(R.string.ai_web_search_detail_timeout).ifBlank { "timeout" }
            else -> error.message?.take(120)?.takeIf { it.isNotBlank() }
                ?: error::class.simpleName.orEmpty()
        }
        return Attempt(engine, emptyList(), SearchFailure.NETWORK, detail)
    }

    val body = page.body.orEmpty()
    when (page.httpCode) {
        //202 是 DuckDuckGo 风控页的常见状态码；403 / 429 / 503 各家都可能用来挡爬取
        202, 403, 429, 503 -> return Attempt(
            engine, emptyList(), SearchFailure.BLOCKED, "HTTP ${page.httpCode}"
        )
    }
    if (page.httpCode !in 200..299) {
        return Attempt(engine, emptyList(), SearchFailure.NETWORK, "HTTP ${page.httpCode}")
    }
    if (engine.blockedMarkers.any { body.contains(it, ignoreCase = true) }) {
        return Attempt(engine, emptyList(), SearchFailure.BLOCKED, "")
    }

    val hits = engine.parse(body).take(limit.coerceAtLeast(1))
    if (hits.isNotEmpty()) return Attempt(engine, hits, null, "")

    val noResult = engine.noResultMarkers.any { body.contains(it, ignoreCase = true) }
    return Attempt(
        engine,
        emptyList(),
        if (noResult) SearchFailure.NO_RESULT else SearchFailure.PARSE,
        ""
    )
}

// ---------------------------------------------------------------------------
// 结果格式化
// ---------------------------------------------------------------------------

private fun engineName(engine: SearchEngine): String =
    aiString(engine.nameRes).ifBlank { engine.id }

/** 失败分类 + 附加细节（HTTP 状态码 / 异常信息）拼成一句可读原因 */
private fun failureText(failure: SearchFailure, detail: String): String {
    val label = aiString(failure.labelRes).ifBlank { failure.logName }
    if (detail.isBlank()) return label
    return label + aiString(R.string.ai_web_search_attempt_detail, detail)
}

/**
 * 成功：开头写「哪个引擎命中 + 依次试过哪些引擎」，让降级过程对模型和用户都可见。
 *
 * 第一级就命中时不铺开尝试列表（只试过一个引擎，写出来是废话），
 * 只有真的降级过才列出前面各级的失败原因。
 */
private fun formatSuccess(query: String, winner: Attempt, attempts: List<Attempt>): String {
    val header = if (attempts.size <= 1) {
        aiString(R.string.ai_web_search_header_simple, engineName(winner.engine), query)
            .ifBlank { "Search (${engineName(winner.engine)}): $query" }
    } else {
        val separator = aiString(R.string.ai_web_search_attempt_separator).ifBlank { "; " }
        val tried = attempts.joinToString(separator) { attempt ->
            val name = engineName(attempt.engine)
            if (attempt.ok) {
                aiString(R.string.ai_web_search_attempt_ok, name).ifBlank { "$name ok" }
            } else {
                val reason = failureText(attempt.failure ?: SearchFailure.PARSE, attempt.detail)
                aiString(R.string.ai_web_search_attempt_failed, name, reason).ifBlank { "$name: $reason" }
            }
        }
        aiString(R.string.ai_web_search_header_ok, engineName(winner.engine), tried, query)
            .ifBlank { "Search (${engineName(winner.engine)}; tried: $tried): $query" }
    }
    return buildString {
        append(header).append('\n')
        winner.hits.forEach { hit ->
            append("- ").append(hit.title).append('\n')
            append("  ").append(hit.link).append('\n')
        }
    }.trimEnd()
}

/** 全部失败：逐条列出每个引擎的失败分类，并给出下一步建议 */
private fun formatFailure(query: String, attempts: List<Attempt>): String {
    val sampleUrl = attempts.firstOrNull()?.engine?.queryUrl(query).orEmpty()
    return buildString {
        append(aiString(R.string.ai_web_search_all_failed, attempts.size, query)).append('\n')
        attempts.forEach { attempt ->
            val name = engineName(attempt.engine)
            val reason = if (attempt.ok) {
                aiString(R.string.ai_web_search_attempt_ok, name).ifBlank { "$name ok" }
            } else {
                failureText(attempt.failure ?: SearchFailure.PARSE, attempt.detail)
            }
            append(aiString(R.string.ai_web_search_attempt_line, name, reason).ifBlank { "- $name: $reason" })
                .append('\n')
        }
        append(aiString(R.string.ai_web_search_all_failed_hint, sampleUrl).ifBlank {
            "Try fetch_webpage on a result page such as $sampleUrl, or retry later."
        })
    }.trimEnd()
}

// ---------------------------------------------------------------------------
// 各引擎的结果页解析（都要有分层兜底）
// ---------------------------------------------------------------------------

/**
 * DuckDuckGo：HTML 版与 Lite 版共用。
 *
 * 分层：
 * 1. 先认 `result__a`（HTML 版）与 `result-link`（Lite 版）这两个官方类名；
 * 2. 再扫所有 `uddg=` 跳转链接（DDG 结果链接的真实形态，即使类名改版也还在）；
 * 3. 最后扫普通外链，保底不至于一条都拿不到。
 */
private fun parseDuckDuckGo(html: String): List<SearchHit> {
    val hits = linkedMapOf<String, SearchHit>()

    fun add(title: String, link: String) {
        if (link.isBlank() || hits.containsKey(link)) return
        hits[link] = SearchHit(title.ifBlank { link }, link)
    }

    //① 结构化标题链接：<a class="result__a" href="...">标题</a>（Lite 版用 result-link）
    Regex(
        """<a\b[^>]*class=["'][^"']*(?:result__a|result-link)[^"']*["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    ).findAll(html).forEach { match ->
        val href = Regex("""href=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(match.value)?.groupValues?.get(1) ?: return@forEach
        val link = decodeDdg(href) ?: return@forEach
        add(cleanText(match.groupValues[1]), link)
    }

    //② uddg 跳转链接：没有标题时先用链接本身占位，保证至少能读到地址
    if (hits.size < MAX_HITS_PER_ENGINE) {
        Regex("""href=["']([^"']*uddg=[^"']+)["']""", RegexOption.IGNORE_CASE)
            .findAll(html).forEach { match ->
                val link = decodeDdg(match.groupValues[1]) ?: return@forEach
                add("", link)
            }
    }

    //③ 通用外链
    if (hits.size < MAX_HITS_PER_ENGINE) {
        parseAnchors(
            html = html,
            excludeHosts = listOf("duckduckgo.com"),
            max = MAX_HITS_PER_ENGINE
        ).forEach { add(it.title, it.link) }
    }
    return hits.values.toList()
}

/**
 * Bing：结果标题在 `<h2><a href="...">标题</a></h2>`。
 *
 * Bing 有时把结果链接包成 `https://www.bing.com/ck/a?...&u=a1<base64url>`，
 * 先还原成真实地址，否则返回给模型的会是一串跳转链接。
 */
private fun parseBing(html: String): List<SearchHit> {
    val hits = linkedMapOf<String, SearchHit>()

    fun add(title: String, link: String) {
        if (link.isBlank() || hits.containsKey(link)) return
        hits[link] = SearchHit(title.ifBlank { link }, link)
    }

    Regex(
        """<h2[^>]*>\s*<a\b[^>]*href=["']([^"']+)["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    ).findAll(html).forEach { match ->
        val link = decodeBingLink(unescapeEntities(match.groupValues[1]))
        add(cleanText(match.groupValues[2]), link)
    }

    if (hits.size < MAX_HITS_PER_ENGINE) {
        parseAnchors(
            html = html,
            excludeHosts = listOf("bing.com", "microsoft.com", "msn.com", "live.com"),
            max = MAX_HITS_PER_ENGINE
        ).forEach { add(it.title, it.link) }
    }
    return hits.values.toList()
}

/**
 * Mojeek：结果标题锚点带 `class="title"`，属性顺序不固定，两种写法都要试；
 * 再退回通用外链解析。
 */
private fun parseMojeek(html: String): List<SearchHit> {
    val hits = linkedMapOf<String, SearchHit>()

    fun add(title: String, link: String) {
        if (link.isBlank() || hits.containsKey(link)) return
        hits[link] = SearchHit(title.ifBlank { link }, link)
    }

    val titlePatterns = listOf(
        """<a\b[^>]*class=["'][^"']*title[^"']*["'][^>]*href=["']([^"']+)["'][^>]*>(.*?)</a>""",
        """<a\b[^>]*href=["']([^"']+)["'][^>]*class=["'][^"']*title[^"']*["'][^>]*>(.*?)</a>"""
    )
    titlePatterns.forEach { pattern ->
        Regex(pattern, setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .findAll(html).forEach { match ->
                add(cleanText(match.groupValues[2]), unescapeEntities(match.groupValues[1]))
            }
    }

    if (hits.size < MAX_HITS_PER_ENGINE) {
        parseAnchors(
            html = html,
            excludeHosts = listOf("mojeek.com"),
            max = MAX_HITS_PER_ENGINE
        ).forEach { add(it.title, it.link) }
    }
    return hits.values.toList()
}

/**
 * 百度：结果标题在 `<h3 class="t"><a href="...">标题</a></h3>`。
 *
 * 百度的结果链接基本都是 `www.baidu.com/link?url=` 跳转，跳转地址本身就是用户能点的结果，
 * 因此这里不做域名排除（排除就一条都不剩），只做结构化解析。
 */
private fun parseBaidu(html: String): List<SearchHit> {
    val hits = linkedMapOf<String, SearchHit>()
    Regex(
        """<h3[^>]*>.*?<a\b[^>]*href=["']([^"']+)["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    ).findAll(html).forEach { match ->
        val link = unescapeEntities(match.groupValues[1])
        if (!link.startsWith("http")) return@forEach
        if (hits.containsKey(link)) return@forEach
        val title = cleanText(match.groupValues[2])
        if (title.isBlank()) return@forEach
        hits[link] = SearchHit(title, link)
    }
    return hits.values.toList()
}

// ---------------------------------------------------------------------------
// 通用解析与链接处理
// ---------------------------------------------------------------------------

/**
 * 通用锚点解析：从任意结果页里抓「链接 + 锚文本」，作为各引擎结构化解析失败后的保底。
 *
 * @param excludeHosts 结果页自己的域名（导航、搜索框、页脚链接都挂在上面，必须排掉）
 */
private fun parseAnchors(html: String, excludeHosts: List<String>, max: Int): List<SearchHit> {
    val hits = linkedMapOf<String, SearchHit>()
    Regex(
        """<a\b[^>]*href=["'](https?://[^"']+)["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    ).findAll(html).forEach { match ->
        if (hits.size >= max) return@forEach
        val link = unescapeEntities(match.groupValues[1])
        if (!isPlausibleResultLink(link, excludeHosts)) return@forEach
        val title = cleanText(match.groupValues[2])
        //纯数字 / 纯符号的锚文本没有信息量（页码、箭头之类），直接丢掉
        if (title.length < 2) return@forEach
        if (title.all { it.isDigit() || it.isWhitespace() || !it.isLetterOrDigit() }) return@forEach
        if (!hits.containsKey(link)) hits[link] = SearchHit(title, link)
    }
    return hits.values.toList()
}

/** 判断一个链接是否像「搜索结果条目」：排除本引擎域名、静态资源、站点自身页面 */
private fun isPlausibleResultLink(link: String, excludeHosts: List<String>): Boolean {
    val path = link.lowercase().substringBefore('?').substringBefore('#')
    if (SKIP_LINK_SUFFIXES.any { path.endsWith(it) }) return false
    val host = runCatching { java.net.URL(link).host?.lowercase() }.getOrNull()
        ?: return false
    if (host.isBlank()) return false
    return excludeHosts.none { host == it || host.endsWith(".$it") }
}

/**
 * 还原 Bing 的跳转链接：`https://www.bing.com/ck/a?...&u=a1<base64url>`。
 *
 * `u` 参数去掉前缀 `a1` 后是 URL 的 base64url 编码（无填充）。
 * 解析失败时原样返回，至少不会丢链接。
 */
private fun decodeBingLink(href: String): String {
    val encoded = Regex("""[?&]u=a1([^&]+)""").find(href)?.groupValues?.get(1)
        ?: return href
    return runCatching {
        val padded = encoded + "=".repeat((4 - encoded.length % 4) % 4)
        String(java.util.Base64.getUrlDecoder().decode(padded), Charsets.UTF_8)
    }.getOrNull()?.takeIf { it.startsWith("http") } ?: href
}

/** 关键词 URL 编码（UTF-8，与既有 JSON / 页面请求的编码方式一致） */
private fun encodeQuery(query: String): String = URLEncoder.encode(query, "UTF-8")
