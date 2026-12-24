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

package com.movtery.zalithlauncher.announcement

import android.content.Context
import com.movtery.zalithlauncher.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.OffsetDateTime
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 公告通知（下一版实验性）：公告源是仓库根目录 announcement.json，
 * 维护者改那一个文件发公告。客户端启动后异步拉取，不阻塞首屏；
 * 源链与工坊相同多镜像：pages.dev → GitHub Pages → jsDelivr 单文件
 * → raw → GitHub API 兜底。超时/失败静默用上次缓存或不弹，
 * 绝不因公告拉取失败卡首屏或报错打扰用户。
 *
 * 两种模式：
 * - mode=always：每次打开启动器（进程启动）都弹，点空白处/返回键/
 *   关闭只关本次，不记已读，下次打开再弹；
 * - mode=once：只弹一次，用户点忽略、知道了、点空白处或返回键
 *   退出都按公告 id 记本地已读，永不再弹；维护者换新 id 才算新公告。
 *
 * 内容安全：body 支持 HTML 子集原生渲染（不用 WebView、无脚本面，
 * 见 AnnouncementHtml 净化规则），链接/图片只许 https；
 * 标题/正文/按钮文字有长度限额，buttonUrl 只许 https。
 * 可选 font{family,url,sha256} 自定义字体：https 下载限大小、
 * 校验 sha256、本地缓存、失败回退系统字体。
 * startsAt/endsAt 时间窗口与 min/maxVersionCode 版本窗口可选过滤。
 */
data class AnnouncementFont(
    val family: String,
    val url: String,
    val sha256: String
)

data class Announcement(
    val id: String,
    val mode: String,
    val title: String,
    val body: String,
    val buttonText: String?,
    val buttonUrl: String?,
    val font: AnnouncementFont? = null
) {
    val isAlways: Boolean get() = mode == MODE_ALWAYS

    companion object {
        const val MODE_ALWAYS = "always"
        const val MODE_ONCE = "once"
    }
}

object AnnouncementManager {

    private const val CACHE_FILE = "announcement-cache.json"
    private const val PREFS = "announcement"
    private const val KEY_READ_IDS = "read_ids"
    private const val MAX_BYTES = 64 * 1024
    private const val MAX_READ_IDS = 100

    private val ID_RE = Regex("[A-Za-z0-9._-]{1,64}")

    /** 公告多镜像源链，与工坊汇总索引同口径，按国内可达性排序。 */
    private val SOURCES = listOf(
        "https://zynova-launcher.pages.dev/announcement.json",
        "https://zzy89216-gif.github.io/ZyNova/announcement.json",
        "https://cdn.jsdelivr.net/gh/zzy89216-gif/ZyNova@main/announcement.json",
        "https://raw.githubusercontent.com/zzy89216-gif/ZyNova/main/announcement.json",
        //最后兜底：GitHub API contents，Accept raw 直接拿文件原文
        "https://api.github.com/repos/zzy89216-gif/ZyNova/contents/announcement.json?ref=main"
    )

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .callTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(false)
            .build()
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val started = AtomicBoolean(false)

    /** always 模式本次进程已关掉的 id：只关本次，下次打开再弹。 */
    private val sessionDismissed = mutableSetOf<String>()

    private val _current = MutableStateFlow<Announcement?>(null)
    val current: StateFlow<Announcement?> = _current.asStateFlow()

    /**
     * 启动后调用一次：异步拉取公告，成功后评估是否展示。
     * 不阻塞首屏，失败静默用缓存评估，缓存也没有就不弹。
     */
    fun refreshAsync(context: Context) {
        if (!started.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        scope.launch {
            val raw = fetchFirstAvailable() ?: readCache(appContext)
                ?: return@launch
            evaluate(appContext, raw)
        }
    }

    private fun fetchFirstAvailable(): String? {
        for (url in SOURCES) {
            val raw = runCatching {
                val request = Request.Builder().url(url)
                    .header("Accept", "application/vnd.github.raw+json")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val body = response.body ?: return@use null
                    if (body.contentLength() > MAX_BYTES) return@use null
                    body.string().takeIf {
                        it.toByteArray(Charsets.UTF_8).size <= MAX_BYTES
                    }
                }
            }.getOrNull()
            //拉到且能解析才算成功并落缓存；坏内容换下一个源
            if (raw != null && runCatching { JSONObject(raw) }.isSuccess) {
                return raw
            }
        }
        return null
    }

    private fun evaluate(context: Context, raw: String) {
        //先落缓存：下次全源失败时用这份评估（仍过启用/窗口/已读过滤）
        runCatching {
            File(context.filesDir, CACHE_FILE).writeText(raw)
        }
        val announcement = parse(
            raw = raw,
            nowMillis = System.currentTimeMillis(),
            versionCode = BuildConfig.VERSION_CODE.toLong(),
            readIds = readIds(context),
            sessionDismissed = synchronized(sessionDismissed) {
                sessionDismissed.toSet()
            }
        )
        _current.value = announcement
    }

    private fun readCache(context: Context): String? = runCatching {
        File(context.filesDir, CACHE_FILE)
            .takeIf { it.isFile && it.length() in 1..MAX_BYTES.toLong() }
            ?.readText()
    }.getOrNull()

    /**
     * 关闭当前公告。点空白处、返回键、关闭、忽略、知道了、点链接
     * 按钮后都走这里：once 记已读永不再弹，always 只关本次。
     */
    fun dismiss(context: Context) {
        val announcement = _current.value ?: return
        _current.value = null
        if (announcement.isAlways) {
            synchronized(sessionDismissed) {
                sessionDismissed.add(announcement.id)
            }
        } else {
            val ids = (readIds(context) + announcement.id)
                .takeLast(MAX_READ_IDS)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putStringSet(KEY_READ_IDS, ids.toSet()).apply()
        }
    }

    private fun readIds(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_READ_IDS, emptySet())
            ?.toList() ?: emptyList()

    /**
     * 解析并过滤一份公告 JSON。任何不合规（字段/长度/链接/窗口/
     * 已读/本次已关）都返回 null 不弹，绝不抛错打扰启动。
     * 纯函数，便于单测。
     */
    fun parse(
        raw: String,
        nowMillis: Long,
        versionCode: Long,
        readIds: Collection<String>,
        sessionDismissed: Collection<String>
    ): Announcement? {
        val obj = runCatching { JSONObject(raw) }.getOrNull() ?: return null
        if (!obj.optBoolean("enabled", false)) return null
        val id = obj.optString("id")
        if (!ID_RE.matches(id)) return null
        val mode = obj.optString("mode", Announcement.MODE_ONCE)
        if (mode !in setOf(Announcement.MODE_ALWAYS, Announcement.MODE_ONCE)) {
            return null
        }
        if (mode == Announcement.MODE_ONCE && id in readIds) return null
        if (mode == Announcement.MODE_ALWAYS && id in sessionDismissed) {
            return null
        }
        val title = obj.optString("title").trim()
        val body = obj.optString("body").trim()
        if (title.isEmpty() || title.length > 80) return null
        if (body.isEmpty() || body.length > 16000) return null
        val buttonText = obj.optString("buttonText").trim()
            .takeIf { it.isNotEmpty() && it.length <= 24 }
        val buttonUrl = obj.optString("buttonUrl").trim()
            .takeIf { it.isNotEmpty() }
        if (buttonUrl != null &&
            (!buttonUrl.startsWith("https://") || buttonUrl.length > 2048)
        ) {
            return null
        }
        val startsAt = parseTime(obj.opt("startsAt")) ?: Long.MIN_VALUE
        val endsAt = parseTime(obj.opt("endsAt")) ?: Long.MAX_VALUE
        if (nowMillis < startsAt || nowMillis > endsAt) return null
        val minVersion = obj.optLong("minVersionCode", 0)
        val maxVersion = obj.optLong("maxVersionCode", 0)
        if (minVersion > 0 && versionCode < minVersion) return null
        if (maxVersion > 0 && versionCode > maxVersion) return null
        return Announcement(
            id = id,
            mode = mode,
            title = title,
            body = body,
            buttonText = if (buttonUrl != null) buttonText else null,
            buttonUrl = buttonUrl,
            font = parseFont(obj.optJSONObject("font"))
        )
    }

    /**
     * 自定义字体字段：family 供 body 的 font-family 引用，
     * url 只许 https 字体文件（ttf/otf/woff2），sha256 必须
     * 64 位十六进制。任一不合规整份字体忽略回退系统字体，
     * 不因此吞掉公告本身。
     */
    private fun parseFont(obj: JSONObject?): AnnouncementFont? {
        obj ?: return null
        val family = obj.optString("family").trim()
        val url = obj.optString("url").trim()
        val sha256 = obj.optString("sha256").trim().lowercase()
        if (family.isEmpty() || family.length > 64) return null
        if (!url.startsWith("https://") || url.length > 2048) return null
        val ext = url.substringBefore("?").substringAfterLast(".", "")
            .lowercase()
        if (ext !in setOf("ttf", "otf", "woff2")) return null
        if (!Regex("[0-9a-f]{64}").matches(sha256)) return null
        return AnnouncementFont(family, url, sha256)
    }

    /**
     * 时间字段：空/缺省表示不限；数字按 epoch 毫秒；
     * 字符串按 ISO-8601 带时区（如 2026-12-25T00:00:00+08:00）
     * 或 UTC Instant 解析。写错视为不限，不因笔误吞掉公告窗口外
     * 的判断——维护者发公告前用 check_announcement.py 与预览核对。
     */
    private fun parseTime(value: Any?): Long? = when (value) {
        null, JSONObject.NULL -> null
        is Number -> value.toLong().takeIf { it > 0 }
        is String -> value.trim().takeIf { it.isNotEmpty() }?.let { text ->
            runCatching { OffsetDateTime.parse(text).toInstant().toEpochMilli() }
                .recoverCatching { Instant.parse(text).toEpochMilli() }
                .getOrNull()
        }
        else -> null
    }
}
