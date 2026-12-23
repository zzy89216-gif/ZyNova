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
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/** 工坊索引里的一条插件记录（plugins/index.json）。 */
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
 * 插件工坊：从仓库拉取索引、下载插件 APK、校验后调系统安装器。
 *
 * 安全边界：
 * - 索引多源回退（GitHub raw → jsDelivr CDN），任一源成功即用。
 * - 下载的 APK 必须与索引的包名 + 签名证书 SHA-256 指纹一致，
 *   不一致直接拒绝安装并删文件，防直链被换包投毒。
 * - 安装走系统安装器，用户在系统界面确认；安装后启用仍走
 *   警告 + 锁屏验密（见 PluginSettingsScreen），工坊不绕过。
 */
object PluginWorkshop {

    private const val TAG = "PluginWorkshop"

    /** 索引源：官方 raw 在前，CDN 镜像兜底（国内网络）。 */
    private val INDEX_URLS = listOf(
        "https://raw.githubusercontent.com/zzy89216-gif/ZyNova/main/plugins/index.json",
        "https://cdn.jsdelivr.net/gh/zzy89216-gif/ZyNova@main/plugins/index.json"
    )

    private const val MAX_APK_BYTES = 200L * 1024 * 1024

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    /** 拉取工坊索引。全部源失败时抛最后一个异常，由 UI 给重试入口。 */
    fun fetchIndex(): List<WorkshopPlugin> {
        var lastError: Throwable? = null
        for (url in INDEX_URLS) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "ZyNova-Plugin-Workshop")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code} $url")
                    }
                    val body = response.body?.string()
                        ?: throw IllegalStateException("索引响应为空 $url")
                    return parseIndex(body)
                }
            } catch (t: Throwable) {
                Logger.warning(TAG, "工坊索引源失败，尝试下一个：$url", t)
                lastError = t
            }
        }
        throw lastError ?: IllegalStateException("工坊索引拉取失败")
    }

    internal fun parseIndex(json: String): List<WorkshopPlugin> {
        val root = JSONObject(json)
        val array = root.optJSONArray("plugins") ?: return emptyList()
        val result = mutableListOf<WorkshopPlugin>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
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
            //字段不全的条目直接跳过，不让一条坏数据拖垮整个列表
            if (plugin.name.isEmpty() || plugin.packageName.isEmpty() ||
                plugin.downloadUrl.isEmpty() || plugin.certSha256.isEmpty()
            ) {
                Logger.warning(TAG, "跳过字段不全的工坊条目：${plugin.packageName}")
                continue
            }
            result.add(plugin)
        }
        return result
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

    /** 核对 APK 包名与签名指纹与索引一致，不一致抛异常（防投毒）。 */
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
                "APK 包名 ${archive.packageName} 与工坊索引 ${plugin.packageName} 不一致，已拒绝安装"
            )
        }
        val actualCert = PluginDiscovery.signingCertSha256(archive)
        if (actualCert.isEmpty() ||
            PluginDiscovery.normalizeFingerprint(actualCert) !=
            PluginDiscovery.normalizeFingerprint(plugin.certSha256)
        ) {
            throw IllegalStateException("APK 签名指纹与工坊索引不一致，已拒绝安装")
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
