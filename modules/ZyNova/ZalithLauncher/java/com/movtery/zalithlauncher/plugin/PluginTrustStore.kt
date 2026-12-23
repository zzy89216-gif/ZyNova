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

/**
 * 插件启用状态与未审核确认的持久化（审核门的核心状态）。
 *
 * 规则：
 * - 所有插件默认禁用，用户在管理页手动启用后才加载。
 * - 未审核插件启用前必须明确确认「了解未审核风险，仅私下使用」。
 * - 启用记录与确认记录都绑定**签名证书指纹**：同包名插件换签名后，
 *   指纹不匹配，旧启用与旧确认自动失效，必须重新确认。
 * - 已审核插件不需要风险确认，但同样要用户手动启用。
 */
class PluginTrustStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 该插件当前签名是否已被用户启用。 */
    fun isEnabled(plugin: DiscoveredPlugin): Boolean {
        val stored = prefs.getString(enabledKey(plugin.packageName), null) ?: return false
        return stored == PluginDiscovery.normalizeFingerprint(plugin.certSha256) &&
            plugin.certSha256.isNotEmpty()
    }

    /** 记录启用（绑定当前指纹）。 */
    fun setEnabled(plugin: DiscoveredPlugin) {
        prefs.edit()
            .putString(
                enabledKey(plugin.packageName),
                PluginDiscovery.normalizeFingerprint(plugin.certSha256)
            )
            .apply()
    }

    /** 取消启用。未审核确认记录保留，重新启用同一签名时不再重复确认。 */
    fun setDisabled(packageName: String) {
        prefs.edit().remove(enabledKey(packageName)).apply()
    }

    /** 用户是否已对该插件当前签名确认过未审核风险。 */
    fun hasAcknowledgedUnreviewed(plugin: DiscoveredPlugin): Boolean {
        val stored = prefs.getString(ackKey(plugin.packageName), null) ?: return false
        return stored == PluginDiscovery.normalizeFingerprint(plugin.certSha256) &&
            plugin.certSha256.isNotEmpty()
    }

    /** 记录未审核风险确认（绑定当前指纹）。 */
    fun acknowledgeUnreviewed(plugin: DiscoveredPlugin) {
        prefs.edit()
            .putString(
                ackKey(plugin.packageName),
                PluginDiscovery.normalizeFingerprint(plugin.certSha256)
            )
            .apply()
    }

    private fun enabledKey(packageName: String) = "enabled:$packageName"
    private fun ackKey(packageName: String) = "unreviewed_ack:$packageName"

    companion object {
        private const val PREFS_NAME = "zynova_plugins"
    }
}
