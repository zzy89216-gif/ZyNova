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

package com.movtery.zalithlauncher.game.download.assets.platform.bbsmc

import com.movtery.zalithlauncher.game.download.assets.platform.AbstractPlatformSearcher
import com.movtery.zalithlauncher.game.download.assets.platform.Platform
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.assets.platform.UnsupportedClassesException
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.ModrinthFacet
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.ModrinthModLoaderCategory
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.VersionFacet
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.toFacetsString
import com.movtery.zalithlauncher.path.URL_USER_AGENT
import com.movtery.zalithlauncher.utils.network.httpGetJson
import com.movtery.zalithlauncher.utils.string.isNotEmptyOrBlank
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.Parameters
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

/**
 * BBSMC 请求标识。带上启动器名与版本，对方能看出是谁在请求。
 * 复用全局 User-Agent，它已处理版本名里的非 ASCII 字符。
 */
val BBSMC_USER_AGENT: String
    get() = "$URL_USER_AGENT (BBSMC resource search)"

/** 两次 BBSMC 请求的最小间隔。官方限流约 500 次/60 秒，这里留足余量。 */
internal const val BBSMC_MIN_REQUEST_INTERVAL_MS = 200L

/** 搜索与详情缓存时长。短时间重复打开同一页不重复请求。 */
internal const val BBSMC_CACHE_TTL_MS = 5 * 60 * 1000L

/**
 * 组装 BBSMC 搜索参数（纯逻辑，可单测）。
 *
 * 只传项目类型、游戏版本、加载器。BBSMC 类别多为中文自有类别，
 * 与 Modrinth 类别对不上，类别筛选不传，避免搜出空结果误导用户。
 * 存档在 BBSMC 没有对应类型，直接抛不支持。
 */
fun bbsmcSearchParameters(
    query: String,
    searchFilter: PlatformSearchFilter,
    platformClasses: PlatformClasses
): Map<String, String> {
    val projectType = platformClasses.modrinth
        ?: throw UnsupportedClassesException(platformClasses)
    val facets = mutableListOf<ModrinthFacet>(projectType)
    searchFilter.gameVersion.takeIf { it.isNotEmptyOrBlank() }?.let { version ->
        facets += VersionFacet(version.trim())
    }
    (searchFilter.modloader as? ModrinthModLoaderCategory)?.let { facets += it }
    return linkedMapOf(
        "query" to query,
        "facets" to facets.toFacetsString(),
        "index" to searchFilter.sortField.modrinth,
        "offset" to searchFilter.index.toString(),
        "limit" to searchFilter.limit.toString()
    )
}

private fun Map<String, String>.toParameters(): Parameters = Parameters.build {
    forEach { (key, value) -> append(key, value) }
}

/**
 * BBSMC 搜索器。接口与 Modrinth v2 兼容，模型单独一份，
 * 因为多了 disk_only / disk_urls 两个网盘字段。
 *
 * 礼貌请求：固定 User-Agent、请求节流、结果短缓存。
 * 不抓网页，不绕网盘。
 */
class BbsmcSearcher(
    val api: String = BBSMC_API,
    source: String = "BBSMC"
) : AbstractPlatformSearcher(
    platform = Platform.BBSMC,
    source = source
) {
    private class CacheEntry(val value: Any, val expiresAt: Long)

    private val cache = mutableMapOf<String, CacheEntry>()
    private val requestMutex = Mutex()
    private var lastRequestAt = 0L

    /**
     * 带节流与缓存的 GET。缓存命中直接返回，不占请求额度。
     * 节流只串行化「发请求前等待」这一小段，不锁住整个下载。
     */
    private suspend inline fun <reified T : Any> getCached(
        cacheKey: String,
        url: String,
        parameters: Parameters? = null
    ): T {
        val now = System.currentTimeMillis()
        synchronized(cache) {
            val hit = cache[cacheKey]
            if (hit != null && hit.expiresAt > now) {
                @Suppress("UNCHECKED_CAST")
                return hit.value as T
            }
            cache.entries.removeAll { it.value.expiresAt <= now }
        }

        requestMutex.withLock {
            val wait = lastRequestAt + BBSMC_MIN_REQUEST_INTERVAL_MS - System.currentTimeMillis()
            if (wait > 0) delay(wait.milliseconds)
            lastRequestAt = System.currentTimeMillis()
        }

        val result = httpGetJson<T>(
            url = url,
            headers = listOf("User-Agent" to BBSMC_USER_AGENT),
            parameters = parameters
        )
        synchronized(cache) {
            cache[cacheKey] = CacheEntry(result, System.currentTimeMillis() + BBSMC_CACHE_TTL_MS)
        }
        return result
    }

    override suspend fun searchAssets(
        query: String,
        searchFilter: PlatformSearchFilter,
        platformClasses: PlatformClasses
    ): BbsmcSearchResult {
        val params = bbsmcSearchParameters(query, searchFilter, platformClasses)
        val key = "search:" + params.entries.joinToString("&") { "${it.key}=${it.value}" }
        return getCached(key, "$api/search", params.toParameters())
    }

    override suspend fun getProject(projectID: String): BbsmcSingleProject =
        getCached("project:$projectID", "$api/project/$projectID")

    override suspend fun getVersions(
        projectID: String,
        pageCallback: (chunk: Int, page: Int) -> Unit
    ): List<BbsmcVersion> =
        getCached<List<BbsmcVersion>>("versions:$projectID", "$api/project/$projectID/version")

    override suspend fun getVersionByLocalFile(
        file: File,
        sha1: String
    ): BbsmcVersion? {
        //本地文件反查不走 BBSMC，避免拿用户文件哈希去查一个没授权统计的来源。
        return null
    }

    override suspend fun getVersionById(
        versionID: String
    ): BbsmcVersion? {
        val version = try {
            getCached<BbsmcVersion>("version:$versionID", "$api/version/$versionID")
        } catch (_: ClientRequestException) {
            null
        } ?: return null
        return if (version.initFile(version.projectId)) version else null
    }
}
