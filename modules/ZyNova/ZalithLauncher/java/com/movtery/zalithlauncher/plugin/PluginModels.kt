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

/**
 * 已发现的插件 APK 的静态信息（不含运行状态）。
 *
 * @param packageName 插件包名
 * @param label 插件应用名（取插件 APK 的 application label）
 * @param versionName 插件版本名
 * @param versionCode 插件版本号
 * @param apiVersion meta-data 声明的插件 API 版本，缺失为 0
 * @param entryClass meta-data 声明的入口类全名，缺失为空串
 * @param capabilities meta-data 声明的能力集合（home_card / theme / settings）
 * @param certSha256 签名证书 SHA-256 指纹（大写冒号分隔），取不到为空串
 * @param apkPath 插件 APK 路径（applicationInfo.sourceDir）
 * @param nativeLibraryDir 插件原生库目录
 * @param reviewed 是否在宿主审核名单内（包名 + 证书指纹同时匹配）
 */
data class DiscoveredPlugin(
    val packageName: String,
    val label: String,
    val versionName: String,
    val versionCode: Long,
    val apiVersion: Int,
    val entryClass: String,
    val capabilities: Set<String>,
    val certSha256: String,
    val apkPath: String,
    val nativeLibraryDir: String?,
    val reviewed: Boolean
) {
    /** 指纹短码（前 8 + 后 4 个十六进制字符），管理页展示用。 */
    val certShort: String
        get() {
            val hex = certSha256.replace(":", "")
            return if (hex.length >= 12) {
                hex.take(8) + "…" + hex.takeLast(4)
            } else {
                certSha256.ifEmpty { "未知" }
            }
        }
}

/** 插件运行状态。 */
enum class PluginLoadState {
    /** 未启用（默认状态；未审核插件确认前也停在这里）。 */
    DISABLED,

    /** 已启用且加载成功。 */
    LOADED,

    /** 已启用但加载失败，已自动禁用并记录错误。 */
    FAILED
}

/** 管理页展示用：静态信息 + 运行状态 + 错误信息。 */
data class PluginStatus(
    val plugin: DiscoveredPlugin,
    val state: PluginLoadState,
    val error: String? = null
) {
    val enabled: Boolean get() = state == PluginLoadState.LOADED
}
