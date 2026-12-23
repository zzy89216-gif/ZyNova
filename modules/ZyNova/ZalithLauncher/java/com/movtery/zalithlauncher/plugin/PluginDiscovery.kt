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
import java.security.MessageDigest

/**
 * 插件发现：查询声明了 intent-filter action
 * [ZyNovaPluginApi.ACTION_EXTENSION] 的 Service（宿主 manifest 的
 * <queries> 保证 Android 11+ 包可见性），并顺带找同包声明的
 * [ZyNovaPluginApi.ACTION_EXTENSION_PAGE] 全屏页面 Activity。
 * meta-data 优先读 service 上的声明，缺失时回退 application 级。
 *
 * 无中央审核名单：发现只负责「看见」，能不能启用由用户在管理页
 * 警告 + 锁屏验密决定（见 PluginManager / PluginTrustStore）。
 */
object PluginDiscovery {

    /** 发现全部已安装插件。单个插件解析失败只跳过它，不影响其他插件。 */
    fun discover(context: Context): List<DiscoveredPlugin> {
        val pm = context.packageManager
        val services = try {
            pm.queryIntentServices(
                Intent(ZyNovaPluginApi.ACTION_EXTENSION),
                PackageManager.GET_META_DATA
            )
        } catch (t: Throwable) {
            emptyList()
        }
        val pages = try {
            pm.queryIntentActivities(
                Intent(ZyNovaPluginApi.ACTION_EXTENSION_PAGE),
                PackageManager.GET_META_DATA
            )
        } catch (t: Throwable) {
            emptyList()
        }
        val pageByPackage = HashMap<String, String>()
        for (info in pages) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            val name = activityInfo.name ?: continue
            pageByPackage.putIfAbsent(pkg, name)
        }
        val byPackage = LinkedHashMap<String, DiscoveredPlugin>()
        for (info in services) {
            val serviceInfo = info.serviceInfo ?: continue
            val packageName = serviceInfo.packageName ?: continue
            if (packageName == context.packageName) continue
            if (byPackage.containsKey(packageName)) continue
            val plugin = runCatching {
                parsePlugin(
                    pm = pm,
                    packageName = packageName,
                    serviceClass = serviceInfo.name.orEmpty(),
                    pageClass = pageByPackage[packageName].orEmpty(),
                    serviceMeta = serviceInfo.metaData
                )
            }.getOrNull() ?: continue
            byPackage[packageName] = plugin
        }
        return byPackage.values.sortedBy { it.label.lowercase() }
    }

    private fun parsePlugin(
        pm: PackageManager,
        packageName: String,
        serviceClass: String,
        pageClass: String,
        serviceMeta: android.os.Bundle?
    ): DiscoveredPlugin? {
        val pkgInfo = getPackageInfoCompat(pm, packageName) ?: return null
        val appInfo = pkgInfo.applicationInfo ?: return null
        val meta = serviceMeta ?: appInfo.metaData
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
            serviceClass = serviceClass,
            pageClass = pageClass,
            capabilities = capabilities,
            certSha256 = signingCertSha256(pkgInfo),
            description = readDescription(pm, packageName, serviceMeta, appInfo.metaData)
        )
    }

    /**
     * 读一句话简介：service meta-data 优先，缺失回退 application 级。
     * 支持字面量与 @string 资源引用；截断到 120 字防卡片被刷爆。
     */
    private fun readDescription(
        pm: PackageManager,
        packageName: String,
        serviceMeta: android.os.Bundle?,
        appMeta: android.os.Bundle?
    ): String {
        for (meta in listOf(serviceMeta, appMeta)) {
            if (meta == null || !meta.containsKey(ZyNovaPluginApi.META_DESCRIPTION)) continue
            meta.getString(ZyNovaPluginApi.META_DESCRIPTION)
                ?.trim()?.takeIf { it.isNotEmpty() }
                ?.let { return it.take(MAX_DESCRIPTION_LENGTH) }
            val resId = meta.getInt(ZyNovaPluginApi.META_DESCRIPTION, 0)
            if (resId != 0) {
                val text = runCatching {
                    pm.getResourcesForApplication(packageName).getString(resId)
                }.getOrNull()?.trim()
                if (!text.isNullOrEmpty()) return text.take(MAX_DESCRIPTION_LENGTH)
            }
        }
        return ""
    }

    private const val MAX_DESCRIPTION_LENGTH = 120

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

    /** 第一个签名证书的 SHA-256 指纹（大写冒号分隔），取不到返回空串。工坊校验下载 APK 时复用。 */
    internal fun signingCertSha256(pkgInfo: PackageInfo): String {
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

    /** 指纹归一化：去冒号、转大写，比对前统一走这里。 */
    fun normalizeFingerprint(fingerprint: String): String =
        fingerprint.replace(":", "").replace(" ", "").uppercase()
}
