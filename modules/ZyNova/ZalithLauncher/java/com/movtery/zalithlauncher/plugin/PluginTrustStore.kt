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
 * 插件批准与启用状态的持久化。
 *
 * 规则（无中央审核）：
 * - 所有插件默认禁用。用户在管理页启用时，宿主先弹警告，再要求
 *   锁屏凭据验证（密码 / PIN / 生物识别）；两者都通过才记录批准。
 * - 批准绑定**签名证书指纹**：同包名插件换签名后指纹不匹配，
 *   旧批准自动失效，必须重新警告 + 验密。
 * - 禁用只清启用状态，批准记录保留：同一签名重新启用不再验密；
 *   撤销批准（管理页长按 / 卸载）后重新启用必须再走一遍。
 * - 批准绑定的是签名者指纹**集合**（多签名任一变化都失效）。
 * - 关键操作（批准 / 撤销 / 启用 / 禁用）同步 commit 落盘：
 *   刚禁用就杀进程也不能让旧状态复活。调用方应在后台线程调用。
 */
class PluginTrustStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 该插件当前签名是否已被用户批准（警告 + 验密通过）。 */
    fun isApproved(plugin: DiscoveredPlugin): Boolean {
        if (plugin.certSha256.isEmpty()) return false
        val stored = prefs.getString(approvedKey(plugin.packageName), null) ?: return false
        return stored == PluginDiscovery.normalizeFingerprint(plugin.certSha256)
    }

    /**
     * 记录批准（绑定当前指纹集合）。只应在警告 + 验密通过、且已
     * 复核当前安装包指纹与警告时一致后调用。空指纹拒绝批准。
     * @return 是否已同步落盘
     */
    fun approve(plugin: DiscoveredPlugin): Boolean {
        if (plugin.certSha256.isEmpty()) return false
        return prefs.edit()
            .putString(
                approvedKey(plugin.packageName),
                PluginDiscovery.normalizeFingerprint(plugin.certSha256)
            )
            .commit()
    }

    /** 撤销批准并禁用（同步落盘）。 */
    fun revoke(packageName: String): Boolean =
        prefs.edit()
            .remove(approvedKey(packageName))
            .remove(enabledKey(packageName))
            .commit()

    /** 该插件当前签名是否处于启用状态（批准且未被禁用）。 */
    fun isEnabled(plugin: DiscoveredPlugin): Boolean {
        if (!isApproved(plugin)) return false
        val stored = prefs.getString(enabledKey(plugin.packageName), null) ?: return false
        return stored == PluginDiscovery.normalizeFingerprint(plugin.certSha256)
    }

    /** 记录启用意愿（绑定当前指纹集合，同步落盘）。 */
    fun setEnabled(plugin: DiscoveredPlugin): Boolean {
        if (plugin.certSha256.isEmpty()) return false
        return prefs.edit()
            .putString(
                enabledKey(plugin.packageName),
                PluginDiscovery.normalizeFingerprint(plugin.certSha256)
            )
            .commit()
    }

    /** 有批准 / 启用记录的全部包名（卸载清理时核对用）。 */
    fun knownPackages(): Set<String> =
        prefs.all.keys.mapNotNull { key ->
            when {
                key.startsWith("approved:") -> key.removePrefix("approved:")
                key.startsWith("enabled:") -> key.removePrefix("enabled:")
                else -> null
            }
        }.toSet()

    /** 清除启用意愿（同步落盘，批准记录保留）。 */
    fun setDisabled(packageName: String): Boolean =
        prefs.edit().remove(enabledKey(packageName)).commit()

    private fun approvedKey(packageName: String) = "approved:$packageName"
    private fun enabledKey(packageName: String) = "enabled:$packageName"

    companion object {
        private const val PREFS_NAME = "zynova_plugins"
    }
}
