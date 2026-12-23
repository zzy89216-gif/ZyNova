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
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.zynova.plugin.api.ZyNovaPluginApi
import org.json.JSONObject
import java.security.MessageDigest

/**
 * 插件发现与审核名单。
 *
 * 发现方式：查询声明了 intent-filter action
 * [ZyNovaPluginApi.ACTION_EXTENSION] 的 activity（宿主 manifest 的
 * <queries> 保证 Android 11+ 包可见性）。meta-data 优先读 activity 上
 * 的声明，缺失时回退到 application 级声明。
 *
 * 审核名单：assets/plugin_approved.json，条目为包名 + 签名证书
 * SHA-256 指纹。只有两者同时匹配才算「已审核」；同包名换签名
 * （指纹变化）立即失去已审核资格。名单随宿主发版更新，插件作者
 * 提交审核通过后由维护者把条目加进名单（流程见 docs/zh/plugin.md）。
 */
object PluginDiscovery {

    private const val APPROVED_ASSET = "plugin_approved.json"

    /** 发现全部已安装插件。单个插件解析失败只跳过它，不影响其他插件。 */
    fun discover(context: Context): List<DiscoveredPlugin> {
        val pm = context.packageManager
        val approved = loadApproved(context)
        val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION)
        val resolved = try {
            pm.queryIntentActivities(intent, PackageManager.GET_META_DATA)
        } catch (t: Throwable) {
            emptyList()
        }
        val byPackage = LinkedHashMap<String, DiscoveredPlugin>()
        for (info in resolved) {
            val activityInfo = info.activityInfo ?: continue
            val packageName = activityInfo.packageName ?: continue
            if (packageName == context.packageName) continue
            if (byPackage.containsKey(packageName)) continue
            val plugin = runCatching {
                parsePlugin(context, pm, packageName, activityInfo.metaData, approved)
            }.getOrNull() ?: continue
            byPackage[packageName] = plugin
        }
        return byPackage.values.sortedBy { it.label.lowercase() }
    }

    private fun parsePlugin(
        context: Context,
        pm: PackageManager,
        packageName: String,
        activityMeta: android.os.Bundle?,
        approved: Map<String, Set<String>>
    ): DiscoveredPlugin? {
        val pkgInfo = getPackageInfoCompat(pm, packageName) ?: return null
        val appInfo = pkgInfo.applicationInfo ?: return null
        val meta = activityMeta ?: appInfo.metaData
        val cert = signingCertSha256(pkgInfo)
        val reviewed = cert.isNotEmpty() &&
            approved[packageName]?.contains(normalizeFingerprint(cert)) == true
        val capabilities = meta?.getString(ZyNovaPluginApi.META_CAPABILITIES)
            ?.split(',', ';', ' ')
            ?.map { it.trim().lowercase() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()
        return DiscoveredPlugin(
            packageName = packageName,
            label = pm.getApplicationLabel(appInfo).toString(),
            versionName = pkgInfo.versionName ?: "",
            versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            },
            apiVersion = meta?.getInt(ZyNovaPluginApi.META_API_VERSION, 0) ?: 0,
            entryClass = meta?.getString(ZyNovaPluginApi.META_ENTRY_CLASS)?.trim().orEmpty(),
            capabilities = capabilities,
            certSha256 = cert,
            apkPath = appInfo.sourceDir.orEmpty(),
            nativeLibraryDir = appInfo.nativeLibraryDir,
            reviewed = reviewed
        )
    }

    private fun getPackageInfoCompat(pm: PackageManager, packageName: String): PackageInfo? {
        val flags = PackageManager.GET_META_DATA or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
        return try {
            pm.getPackageInfo(packageName, flags)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    /** 第一个签名证书的 SHA-256 指纹（大写冒号分隔），取不到返回空串。 */
    private fun signingCertSha256(pkgInfo: PackageInfo): String {
        val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.signatures?.firstOrNull()?.toByteArray()
        }
        if (certBytes == null) return ""
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        return digest.joinToString(":") { byte -> "%02X".format(byte) }
    }

    /** 指纹归一化：去冒号、转大写，名单与实测指纹比对前统一走这里。 */
    fun normalizeFingerprint(fingerprint: String): String =
        fingerprint.replace(":", "").replace(" ", "").uppercase()

    /**
     * 读取审核名单 assets/plugin_approved.json：
     * {"plugins":[{"packageName":"...","sha256":"AA:BB:..."}]}
     * 文件缺失或损坏时返回空名单（全部插件按未审核处理，fail-closed）。
     */
    private fun loadApproved(context: Context): Map<String, Set<String>> {
        return try {
            val text = context.assets.open(APPROVED_ASSET)
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val array = JSONObject(text).optJSONArray("plugins") ?: return emptyMap()
            val result = HashMap<String, MutableSet<String>>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val pkg = item.optString("packageName").trim()
                val sha = normalizeFingerprint(item.optString("sha256"))
                if (pkg.isEmpty() || sha.isEmpty()) continue
                result.getOrPut(pkg) { mutableSetOf() }.add(sha)
            }
            result
        } catch (t: Throwable) {
            emptyMap()
        }
    }
}
