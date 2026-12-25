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
 * 插件界面关键词搜索的纯过滤逻辑（已安装列表 + 工坊列表共用）。
 *
 * 规则：查询按空白拆成多个关键词，全部关键词都必须命中
 * （AND），每个关键词只要在任一字段里出现即算命中；
 * 匹配不分大小写、子串包含。空查询（或纯空白）不过滤，
 * 原样返回全部。纯函数无 Android 依赖，可单测。
 */
internal object PluginSearch {

    fun matches(query: String, fields: List<String>): Boolean {
        val tokens = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return true
        return tokens.all { token ->
            fields.any { field -> field.contains(token, ignoreCase = true) }
        }
    }

    /**
     * 已安装列表过滤：名称 / 简介 / 包名 / 版本名。
     * 已安装插件没有作者字段（插件 meta-data 未声明），不搜作者。
     */
    fun filterInstalled(statuses: List<PluginStatus>, query: String): List<PluginStatus> =
        statuses.filter { status ->
            val plugin = status.plugin
            matches(
                query,
                listOf(plugin.label, plugin.description, plugin.packageName, plugin.versionName)
            )
        }

    /** 工坊列表过滤：名称 / 简介 / 作者 / 包名 / 版本名。 */
    fun filterWorkshop(plugins: List<WorkshopPlugin>, query: String): List<WorkshopPlugin> =
        plugins.filter { plugin ->
            matches(
                query,
                listOf(
                    plugin.name, plugin.description, plugin.author,
                    plugin.packageName, plugin.versionName
                )
            )
        }
}
