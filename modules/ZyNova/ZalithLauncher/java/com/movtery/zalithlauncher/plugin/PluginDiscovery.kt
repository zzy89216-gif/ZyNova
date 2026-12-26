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
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import com.zynova.plugin.api.ZyNovaPluginApi
import java.security.MessageDigest

/**
 * 插件发现：查询声明了 intent-filter action
 * [ZyNovaPluginApi.ACTION_EXTENSION] 的 Service（宿主 manifest 的
 * <queries> 保证 Android 11+ 包可见性），并顺带找同包声明的
 * [ZyNovaPluginApi.ACTION_EXTENSION_PAGE] 全屏页面 Activity。
 * meta-data 逐键读取：service 级声明了该键就用 service 的，
 * 没声明才回退 application 级（service 上放了任意 meta 不再
 * 把 application 级的 API_VERSION / CAPABILITIES 整个遮蔽）。
 *
 * 无中央审核名单：发现只负责「看见」，能不能启用由用户在管理页
 * 警告 + 锁屏验密决定（见 PluginManager / PluginTrustStore）。
 * 非导出 / 权限保护的 Service 照常列出但标注不可绑定，启用时
 * 明确失败，不走完警告验密才在绑定时抛 SecurityException 无限重连。
 */
object PluginDiscovery {

    private const val MAX_LABEL_LENGTH = 60
    private const val MAX_VERSION_NAME_LENGTH = 40
    private const val MAX_DESCRIPTION_LENGTH = 120

    /** 宿主认识的能力名全集；meta-data 里写的不认识的能力直接忽略。 */
    private val KNOWN_CAPABILITIES = setOf(
        ZyNovaPluginApi.CAPABILITY_HOME_CARD,
        ZyNovaPluginApi.CAPABILITY_THEME,
        ZyNovaPluginApi.CAPABILITY_PAGE,
        ZyNovaPluginApi.CAPABILITY_EVENTS,
        ZyNovaPluginApi.CAPABILITY_ACTIONS,
        ZyNovaPluginApi.CAPABILITY_STATE,
        ZyNovaPluginApi.CAPABILITY_LOG,
        ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT,
        ZyNovaPluginApi.CAPABILITY_HOME,
        ZyNovaPluginApi.CAPABILITY_PYTHON_HOME,
        ZyNovaPluginApi.CAPABILITY_UI_SURFACES,
        ZyNovaPluginApi.CAPABILITY_NAV_ENTRIES,
        ZyNovaPluginApi.CAPABILITY_SETTINGS_ENTRIES,
        ZyNovaPluginApi.CAPABILITY_ENGINE,
        ZyNovaPluginApi.CAPABILITY_DOWNLOAD_HOOKS,
        ZyNovaPluginApi.CAPABILITY_LAUNCH_HOOKS,
        ZyNovaPluginApi.CAPABILITY_NATIVE_CODE,
        ZyNovaPluginApi.CAPABILITY_PYTHON_EXTENSIONS,
        ZyNovaPluginApi.CAPABILITY_FILE_MANAGER,
        ZyNovaPluginApi.CAPABILITY_ACCOUNT_TYPES,
        ZyNovaPluginApi.CAPABILITY_RENDERER_BACKENDS,
        ZyNovaPluginApi.CAPABILITY_NETWORK_HOOKS,
        ZyNovaPluginApi.CAPABILITY_VERSION_HOOKS,
        ZyNovaPluginApi.CAPABILITY_STORAGE_ACCESS,
        ZyNovaPluginApi.CAPABILITY_SYSTEM,
        ZyNovaPluginApi.CAPABILITY_CORE_MODULES
    )

    /** 发现全部已安装插件。单个插件解析失败只跳过它，不影响其他插件。 */
    fun discover(context: Context): List<DiscoveredPlugin> {
        //packageManager 是平台类型，极端情况下可为 null：当作没发现
        val pm = context.packageManager ?: return emptyList()
        val services = queryServices(pm, null)
        val pageByPackage = queryPages(pm, null)
        val byPackage = LinkedHashMap<String, DiscoveredPlugin>()
        for (serviceInfo in services) {
            val packageName = serviceInfo.packageName ?: continue
            if (packageName == context.packageName) continue
            if (byPackage.containsKey(packageName)) continue
            val plugin = runCatching {
                parsePlugin(pm, serviceInfo, pageByPackage[packageName])
            }.getOrNull() ?: continue
            byPackage[packageName] = plugin
        }
        return byPackage.values.sortedBy { it.label.lowercase() }
    }

    /**
     * 定向重新发现单个插件（绑定 / 批准 / 打开页面前复核当前安装
     * 状态用）：包已卸载、不再声明接口时返回 null。只查这一个包，
     * 不做全量发现。应在后台线程调用。
     */
    fun discoverOne(context: Context, packageName: String): DiscoveredPlugin? {
        if (packageName == context.packageName) return null
        val pm = context.packageManager ?: return null
        val serviceInfo = queryServices(pm, packageName)
            .firstOrNull { it.packageName == packageName } ?: return null
        val page = queryPages(pm, packageName)[packageName]
        return runCatching { parsePlugin(pm, serviceInfo, page) }.getOrNull()
    }

    private fun queryServices(
        pm: PackageManager,
        packageName: String?
    ): List<ServiceInfo> {
        val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION)
        if (packageName != null) intent.setPackage(packageName)
        return try {
            pm.queryIntentServices(intent, PackageManager.GET_META_DATA)
                .mapNotNull { it.serviceInfo }
        } catch (t: Throwable) {
            emptyList()
        }
    }

    /** 包名 -> (页面 Activity 类名, 是否可被宿主拉起)。 */
    private fun queryPages(
        pm: PackageManager,
        packageName: String?
    ): Map<String, Pair<String, Boolean>> {
        val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION_PAGE)
        if (packageName != null) intent.setPackage(packageName)
        val activities = try {
            pm.queryIntentActivities(intent, PackageManager.GET_META_DATA)
        } catch (t: Throwable) {
            emptyList()
        }
        val pageByPackage = HashMap<String, Pair<String, Boolean>>()
        for (info in activities) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            val name = activityInfo.name ?: continue
            val openable = activityInfo.exported && activityInfo.permission == null
            pageByPackage.putIfAbsent(pkg, name to openable)
        }
        return pageByPackage
    }

    private fun parsePlugin(
        pm: PackageManager,
        serviceInfo: ServiceInfo,
        page: Pair<String, Boolean>?
    ): DiscoveredPlugin? {
        val packageName = serviceInfo.packageName ?: return null
        val pkgInfo = getPackageInfoCompat(pm, packageName) ?: return null
        val appInfo = pkgInfo.applicationInfo ?: return null
        val serviceMeta = serviceInfo.metaData
        val appMeta = appInfo.metaData
        val capabilities = metaString(serviceMeta, appMeta, ZyNovaPluginApi.META_CAPABILITIES)
            ?.split(',', ';', ' ')
            ?.map { it.trim().lowercase() }
            ?.filter { it in KNOWN_CAPABILITIES }
            //home 是 home_layout 的别名，统一归一，后续门控只认一个名字
            ?.map {
                if (it == ZyNovaPluginApi.CAPABILITY_HOME) {
                    ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT
                } else it
            }
            ?.toSet()
            ?: emptySet()
        val label = PluginText.sanitize(
            runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrNull(),
            MAX_LABEL_LENGTH
        ).ifEmpty { packageName }
        return DiscoveredPlugin(
            packageName = packageName,
            label = label,
            versionName = PluginText.sanitize(
                pkgInfo.versionName, MAX_VERSION_NAME_LENGTH
            ),
            versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            },
            apiVersion = metaInt(serviceMeta, appMeta, ZyNovaPluginApi.META_API_VERSION),
            serviceClass = serviceInfo.name.orEmpty(),
            pageClass = page?.first.orEmpty(),
            capabilities = capabilities,
            certSha256 = signingCertSha256(pkgInfo),
            description = readDescription(pm, packageName, serviceMeta, appMeta),
            serviceBindable = serviceInfo.exported && serviceInfo.permission == null,
            pageOpenable = page?.second ?: false
        )
    }

    /** 逐键回退：service meta 声明了该键用 service 的，否则用 application 的。 */
    private fun metaString(serviceMeta: Bundle?, appMeta: Bundle?, key: String): String? {
        if (serviceMeta != null && serviceMeta.containsKey(key)) {
            serviceMeta.getString(key)?.let { return it }
        }
        return appMeta?.getString(key)
    }

    private fun metaInt(serviceMeta: Bundle?, appMeta: Bundle?, key: String): Int {
        if (serviceMeta != null && serviceMeta.containsKey(key)) {
            return serviceMeta.getInt(key, 0)
        }
        return appMeta?.getInt(key, 0) ?: 0
    }

    /**
     * 读一句话简介：service meta-data 优先，缺失回退 application 级。
     * 支持字面量与 @string 资源引用；清洗控制符并截断防卡片被刷爆。
     */
    private fun readDescription(
        pm: PackageManager,
        packageName: String,
        serviceMeta: Bundle?,
        appMeta: Bundle?
    ): String {
        for (meta in listOf(serviceMeta, appMeta)) {
            if (meta == null || !meta.containsKey(ZyNovaPluginApi.META_DESCRIPTION)) continue
            val literal = PluginText.sanitize(
                meta.getString(ZyNovaPluginApi.META_DESCRIPTION),
                MAX_DESCRIPTION_LENGTH
            )
            if (literal.isNotEmpty()) return literal
            val resId = meta.getInt(ZyNovaPluginApi.META_DESCRIPTION, 0)
            if (resId != 0) {
                val text = PluginText.sanitize(
                    runCatching {
                        pm.getResourcesForApplication(packageName).getString(resId)
                    }.getOrNull(),
                    MAX_DESCRIPTION_LENGTH
                )
                if (text.isNotEmpty()) return text
            }
        }
        return ""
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

    /**
     * 全部签名者证书的 SHA-256 指纹集合（大写冒号分隔，多个签名者
     * 排序后以 "+" 连接），取不到返回空串。工坊校验下载 APK 时复用：
     * 多签名 APK 只有工坊记录写全集合指纹才能通过，单签名与旧记录一致。
     * 只看 apkContentsSigners（当前 APK 的实际签名者），不含轮换历史。
     */
    internal fun signingCertSha256(pkgInfo: PackageInfo): String {
        val certs: List<ByteArray> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.signingInfo?.apkContentsSigners
                ?.map { it.toByteArray() }
                ?: emptyList()
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.signatures?.map { it.toByteArray() } ?: emptyList()
        }
        if (certs.isEmpty()) return ""
        val digest = MessageDigest.getInstance("SHA-256")
        return certs
            .map { bytes ->
                digest.digest(bytes).joinToString(":") { byte -> "%02X".format(byte) }
            }
            .distinct()
            .sorted()
            .joinToString("+")
    }

    /**
     * 指纹集合归一化：逐个去冒号 / 空格、转大写，去重排序后以 "+"
     * 连接。比对前统一走这里，集合顺序不同也判等、任一签名者不同判不等。
     */
    fun normalizeFingerprint(fingerprint: String): String =
        fingerprint.split('+')
            .map { it.replace(":", "").replace(" ", "").uppercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .joinToString("+")
}
