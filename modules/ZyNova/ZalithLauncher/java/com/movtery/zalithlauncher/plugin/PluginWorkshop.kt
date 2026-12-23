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
import android.provider.Settings
import androidx.core.content.FileProvider
import com.movtery.zalithlauncher.utils.logging.Logger
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/** 工坊里的一条插件记录（plugins/listings/<插件名>.json，一个插件一个文件）。 */
data class WorkshopPlugin(
    val name: String,
    val description: String,
    val author: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val downloadUrl: String,
    val certSha256: String,
    val iconUrl: String?,
    val homepage: String?
)

/** 工坊条目相对本机的安装状态。 */
enum class WorkshopInstallState {
    NOT_INSTALLED,
    INSTALLED,
    UPDATE_AVAILABLE
}

/**
 * 插件工坊：从仓库拉取上架记录、下载插件 APK、校验后调系统安装器。
 *
 * 上架记录一个插件一个文件：`plugins/listings/<插件名>.json`，
 * 文件名与记录内 name 字段一致（插件名含中文时拉取做 URL 编码）。
 * 拉取先列目录、再逐个拉文件：主源 GitHub API contents 接口列目录 +
 * raw 拉文件，回退源 jsDelivr 数据接口列文件 + CDN 拉文件。
 * 单个文件拉取/解析失败只跳过该条；某源全部文件都失败才切下一源，
 * 两源都失败才报错（GitHub 未授权 API 限流 403 时自动走回退源）。
 *
 * 安全边界：
 * - 下载的 APK 必须与上架记录的包名 + 签名证书 SHA-256 指纹一致，
 *   不一致直接拒绝安装并删文件，防直链被换包投毒。
 * - 文件名必须与记录内 name 一致，不一致的记录直接跳过。
 * - 安装走系统安装器，用户在系统界面确认；安装后启用仍走
 *   警告 + 锁屏验密（见 PluginSettingsScreen），工坊不绕过。
 */
object PluginWorkshop {

    private const val TAG = "PluginWorkshop"

    /** 上架记录目录：一个插件一个 JSON，文件名 = 插件名 + .json。 */
    private const val LISTINGS_DIR = "plugins/listings"

    /** 主源：GitHub API 列目录（未授权限流 403 时切回退源）。 */
    private const val GITHUB_LIST_URL =
        "https://api.github.com/repos/zzy89216-gif/ZyNova/contents/$LISTINGS_DIR?ref=main"

    /** 回退源：jsDelivr 数据接口列文件（flat 结构），文件本体走 CDN。 */
    private const val JSDELIVR_LIST_URL =
        "https://data.jsdelivr.com/v1/packages/gh/zzy89216-gif/ZyNova@main?structure=flat"
    private const val JSDELIVR_FILE_BASE =
        "https://cdn.jsdelivr.net/gh/zzy89216-gif/ZyNova@main/$LISTINGS_DIR/"

    private const val MAX_APK_BYTES = 200L * 1024 * 1024

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private fun httpGet(url: String, accept: String? = null): String {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", "ZyNova-Plugin-Workshop")
        if (accept != null) builder.header("Accept", accept)
        client.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code} $url")
            }
            return response.body?.string()
                ?: throw IllegalStateException("响应为空 $url")
        }
    }

    /**
     * 拉取工坊上架列表。主源失败（含 GitHub API 限流 403）自动切回退源；
     * 单个记录文件失败只跳过该条，全部源都失败时抛最后一个异常，
     * 由 UI 给重试入口。目录为空时返回空列表（不是错误）。
     */
    fun fetchIndex(): List<WorkshopPlugin> {
        var lastError: Throwable? = null
        for (source in listOf(::fetchFromGitHub, ::fetchFromJsDelivr)) {
            try {
                return source()
            } catch (t: Throwable) {
                Logger.warning(TAG, "工坊列表源失败，尝试下一个", t)
                lastError = t
            }
        }
        throw lastError ?: IllegalStateException("工坊列表拉取失败")
    }

    /** 主源：GitHub contents 接口列目录，逐个拉 download_url（接口已编码，中文文件名直接用）。 */
    private fun fetchFromGitHub(): List<WorkshopPlugin> {
        val body = httpGet(GITHUB_LIST_URL, accept = "application/vnd.github+json")
        val array = JSONArray(body)
        val files = mutableListOf<Pair<String, String>>() // 文件名 to 下载地址
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val name = item.optString("name")
            val downloadUrl = item.optString("download_url")
            if (item.optString("type") == "file" && name.endsWith(".json") &&
                downloadUrl.isNotEmpty()
            ) {
                files.add(name to downloadUrl)
            }
        }
        return fetchListings(files)
    }

    /** 回退源：jsDelivr flat 接口列全仓文件，筛 listings 下的 JSON 走 CDN 拉。 */
    private fun fetchFromJsDelivr(): List<WorkshopPlugin> {
        val body = httpGet(JSDELIVR_LIST_URL)
        val array = JSONObject(body).optJSONArray("files") ?: JSONArray()
        val prefix = "/$LISTINGS_DIR/"
        val files = mutableListOf<Pair<String, String>>()
        for (i in 0 until array.length()) {
            val path = array.optJSONObject(i)?.optString("name") ?: continue
            if (!path.startsWith(prefix) || !path.endsWith(".json")) continue
            val name = path.removePrefix(prefix)
            if (name.contains('/')) continue // 只收 listings 直属文件
            //文件名是插件名，可能含中文/空格，拼 CDN 地址必须 URL 编码
            files.add(name to JSDELIVR_FILE_BASE + Uri.encode(name))
        }
        return fetchListings(files)
    }

    /**
     * 逐个拉记录文件并解析。单个失败跳过该条；目录非空但一条都没拉成
     * 时抛异常，让上层切回退源，而不是把空列表当成功展示。
     */
    private fun fetchListings(files: List<Pair<String, String>>): List<WorkshopPlugin> {
        val result = mutableListOf<WorkshopPlugin>()
        val seenPackages = mutableSetOf<String>()
        var lastError: Throwable? = null
        for ((fileName, url) in files) {
            try {
                val plugin = parseListing(httpGet(url), fileName.removeSuffix(".json"))
                if (plugin != null && seenPackages.add(plugin.packageName)) {
                    result.add(plugin)
                }
            } catch (t: Throwable) {
                Logger.warning(TAG, "跳过拉取失败的工坊记录：$fileName", t)
                lastError = t
            }
        }
        if (files.isNotEmpty() && result.isEmpty()) {
            throw lastError ?: IllegalStateException("工坊记录全部解析失败")
        }
        return result.sortedBy { it.name.lowercase() }
    }

    /**
     * 解析单个上架记录。[expectedName] 为文件名去掉 .json，
     * 必须与记录内 name 一致；字段不全或不一致返回 null 跳过，
     * 不让一条坏数据拖垮整个列表。
     */
    internal fun parseListing(json: String, expectedName: String): WorkshopPlugin? {
        val item = JSONObject(json)
        val plugin = WorkshopPlugin(
            name = item.optString("name"),
            description = item.optString("description"),
            author = item.optString("author"),
            packageName = item.optString("packageName"),
            versionName = item.optString("versionName"),
            versionCode = item.optLong("versionCode", 0L),
            downloadUrl = item.optString("downloadUrl"),
            certSha256 = item.optString("certSha256"),
            iconUrl = item.optString("iconUrl").takeIf { it.isNotEmpty() },
            homepage = item.optString("homepage").takeIf { it.isNotEmpty() }
        )
        if (plugin.name.isEmpty() || plugin.packageName.isEmpty() ||
            plugin.downloadUrl.isEmpty() || plugin.certSha256.isEmpty()
        ) {
            Logger.warning(TAG, "跳过字段不全的工坊记录：$expectedName")
            return null
        }
        if (plugin.name != expectedName) {
            Logger.warning(
                TAG,
                "跳过文件名与插件名不一致的工坊记录：$expectedName != ${plugin.name}"
            )
            return null
        }
        return plugin
    }

    /** 本机已装版本与工坊条目比对。 */
    fun installState(context: Context, plugin: WorkshopPlugin): WorkshopInstallState {
        val installedCode = installedVersionCode(context, plugin.packageName)
            ?: return WorkshopInstallState.NOT_INSTALLED
        return if (plugin.versionCode > installedCode) {
            WorkshopInstallState.UPDATE_AVAILABLE
        } else {
            WorkshopInstallState.INSTALLED
        }
    }

    private fun installedVersionCode(context: Context, packageName: String): Long? {
        return try {
            val info = context.packageManager.getPackageInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    /** 是否已获得「安装未知应用」授权（Android 8+ 按应用授权）。 */
    fun canRequestInstall(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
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
     * 下载并校验插件 APK，成功返回缓存文件；校验不一致抛异常并删文件。
     * 应在 IO 线程调用。[onProgress] 回报 0..1，未知总长时不回调。
     */
    fun downloadAndVerify(
        context: Context,
        plugin: WorkshopPlugin,
        onProgress: (Float) -> Unit = {}
    ): File {
        require(plugin.downloadUrl.startsWith("https://")) { "下载直链必须为 https" }
        val dir = File(context.cacheDir, "plugin-workshop").apply { mkdirs() }
        val file = File(dir, "${plugin.packageName}-${plugin.versionCode}.apk")
        try {
            val request = Request.Builder()
                .url(plugin.downloadUrl)
                .header("User-Agent", "ZyNova-Plugin-Workshop")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("下载失败 HTTP ${response.code}")
                }
                val body = response.body ?: throw IllegalStateException("下载响应为空")
                val total = body.contentLength()
                var copied = 0L
                body.byteStream().use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            copied += read
                            if (copied > MAX_APK_BYTES) {
                                throw IllegalStateException("插件 APK 超过大小上限")
                            }
                            output.write(buffer, 0, read)
                            if (total > 0) onProgress((copied.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            verifyApk(context, plugin, file)
            return file
        } catch (t: Throwable) {
            file.delete()
            throw t
        }
    }

    /** 核对 APK 包名与签名指纹与上架记录一致，不一致抛异常（防投毒）。 */
    private fun verifyApk(context: Context, plugin: WorkshopPlugin, file: File) {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
        val archive = pm.getPackageArchiveInfo(file.absolutePath, flags)
            ?: throw IllegalStateException("下载文件不是有效的 APK")
        if (archive.packageName != plugin.packageName) {
            throw IllegalStateException(
                "APK 包名 ${archive.packageName} 与工坊记录 ${plugin.packageName} 不一致，已拒绝安装"
            )
        }
        val actualCert = PluginDiscovery.signingCertSha256(archive)
        if (actualCert.isEmpty() ||
            PluginDiscovery.normalizeFingerprint(actualCert) !=
            PluginDiscovery.normalizeFingerprint(plugin.certSha256)
        ) {
            throw IllegalStateException("APK 签名指纹与工坊记录不一致，已拒绝安装")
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
