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

import com.zynova.plugin.api.PluginHomeCard
import com.zynova.plugin.api.PluginThemeOverride
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 插件注册的主页卡片（带来源插件包名与审核状态，UI 标注用）。 */
data class RegisteredPluginCard(
    val pluginPackage: String,
    val pluginLabel: String,
    val reviewed: Boolean,
    val card: PluginHomeCard
)

/**
 * 插件注册表：已启用插件注册的主页卡片与主题覆盖的内存状态。
 * 主页与主题通过 StateFlow 订阅；插件禁用时整包撤销。
 */
object PluginRegistry {

    private val _cards = MutableStateFlow<List<RegisteredPluginCard>>(emptyList())
    val cards: StateFlow<List<RegisteredPluginCard>> = _cards.asStateFlow()

    /** 当前生效的主题覆盖（后注册的插件覆盖先注册的），无覆盖为 null。 */
    private val _themeOverride = MutableStateFlow<PluginThemeOverride?>(null)
    val themeOverride: StateFlow<PluginThemeOverride?> = _themeOverride.asStateFlow()

    //主题覆盖按插件保存，生效值取最后注册的一个；撤销后回退到上一个。
    private val themeByPlugin = LinkedHashMap<String, PluginThemeOverride>()

    @Synchronized
    fun registerCard(plugin: DiscoveredPlugin, card: PluginHomeCard) {
        _cards.update { current ->
            current.filterNot {
                it.pluginPackage == plugin.packageName && it.card.id == card.id
            } + RegisteredPluginCard(
                pluginPackage = plugin.packageName,
                pluginLabel = plugin.label,
                reviewed = plugin.reviewed,
                card = card
            )
        }
    }

    @Synchronized
    fun unregisterCard(pluginPackage: String, cardId: String) {
        _cards.update { current ->
            current.filterNot { it.pluginPackage == pluginPackage && it.card.id == cardId }
        }
    }

    @Synchronized
    fun registerTheme(pluginPackage: String, override: PluginThemeOverride) {
        themeByPlugin.remove(pluginPackage)
        themeByPlugin[pluginPackage] = override
        publishTheme()
    }

    @Synchronized
    fun clearTheme(pluginPackage: String) {
        themeByPlugin.remove(pluginPackage)
        publishTheme()
    }

    /** 撤销某插件的全部注册（禁用 / 卸载 / 加载失败回滚时调用）。 */
    @Synchronized
    fun removePlugin(pluginPackage: String) {
        _cards.update { current -> current.filterNot { it.pluginPackage == pluginPackage } }
        themeByPlugin.remove(pluginPackage)
        publishTheme()
    }

    private fun publishTheme() {
        _themeOverride.value = themeByPlugin.values.lastOrNull()
    }
}
