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
 * @param serviceClass 插件 Service 类全名（跨进程绑定目标）
 * @param pageClass 插件全屏页面 Activity 类全名，无页面为空串
 * @param capabilities meta-data 声明的能力集合（home_card / theme / settings）
 * @param certSha256 签名证书 SHA-256 指纹（大写冒号分隔），取不到为空串
 */
data class DiscoveredPlugin(
    val packageName: String,
    val label: String,
    val versionName: String,
    val versionCode: Long,
    val apiVersion: Int,
    val serviceClass: String,
    val pageClass: String,
    val capabilities: Set<String>,
    val certSha256: String,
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
    /** 未启用（默认状态；警告 + 锁屏验密通过前停在这里）。 */
    DISABLED,

    /** 已启用且已绑定插件进程。 */
    LOADED,

    /** 已启用但绑定 / 通信失败，已记录错误。 */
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
