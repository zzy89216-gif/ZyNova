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

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.home.dsl.PluginSurfaceLayout
import com.movtery.zalithlauncher.plugin.PluginExtensions
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.plugin.PluginSurfaceMapping

/**
 * 插件全部开放界面区块（隐私除外）：把某界面（surface）的插件
 * 布局贡献、导航/设置条目、引擎入口、领域扩展统一渲染出来。
 * 无贡献时完全不占位，官方页面原样；有贡献时以玻璃卡片区
 * 呈现，点击只转发 id 给插件进程，密钥永不进插件。
 */
@Composable
fun PluginSurfaceSection(
    surface: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val surfaces by PluginExtensions.surfaces.collectAsStateWithLifecycle()
    val entries by PluginExtensions.entries.collectAsStateWithLifecycle()
    val engines by PluginExtensions.engines.collectAsStateWithLifecycle()
    val domains by PluginExtensions.domainExtensions.collectAsStateWithLifecycle()

    val mySurfaces = surfaces.filter { it.surface == surface }
    val myEntries = entries.filter {
        it.surface == surface ||
            (it.surface == null && it.kind == "settings" &&
                surface == com.zynova.plugin.api.ZyNovaPluginApi.SURFACE_SETTINGS)
    }
    //引擎入口在下载页与版本管理（instances）都显示：
    //启用插件后版本管理直接看到版本条目，点击选择启动。
    val myEngines = if (surface == PluginSurfaceMapping.ENGINE_SURFACE ||
        surface == com.zynova.plugin.api.ZyNovaPluginApi.SURFACE_INSTANCES
    ) {
        engines
    } else {
        emptyList()
    }
    val myDomains = domains.filter {
        PluginSurfaceMapping.surfaceForDomainKind(it.kind) == surface
    }
    if (mySurfaces.isEmpty() && myEntries.isEmpty() &&
        myEngines.isEmpty() && myDomains.isEmpty()
    ) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.plugin_surface_section),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        mySurfaces.forEach { contribution ->
            BackgroundCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 16.dp, vertical = 14.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PluginSurfaceLayout(
                        layoutJson = contribution.layoutJson,
                        onButton = { buttonId ->
                            PluginManager.onSurfaceButtonClicked(
                                contribution.pluginPackage, surface, buttonId
                            )
                        }
                    )
                    Text(
                        text = stringResource(R.string.plugin_from) + " " +
                            contribution.pluginLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        myEntries.forEach { entry ->
            PluginEntryCard(
                title = entry.title,
                subtitle = entry.subtitle,
                pluginLabel = entry.pluginLabel
            ) {
                PluginManager.onEntryClicked(
                    context, entry.pluginPackage, entry.entryId
                )
            }
        }
        myEngines.forEach { engine ->
            PluginEntryCard(
                title = engine.title,
                subtitle = listOfNotNull(
                    engine.subtitle, engine.versionSupport
                ).joinToString(" · ").ifEmpty { null },
                pluginLabel = engine.pluginLabel
            ) {
                PluginManager.onEngineClicked(
                    context, engine.pluginPackage, engine.engineId
                )
            }
        }
        myDomains.forEach { domain ->
            PluginEntryCard(
                title = domain.title,
                subtitle = domain.subtitle,
                pluginLabel = domain.pluginLabel
            ) {
                PluginManager.onEntryClicked(
                    context, domain.pluginPackage, domain.entryId
                )
            }
        }
    }
}

@Composable
private fun PluginEntryCard(
    title: String,
    subtitle: String?,
    pluginLabel: String,
    onClick: () -> Unit
) {
    BackgroundCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            subtitle?.takeIf { it.isNotEmpty() }?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = stringResource(R.string.plugin_from) + " " + pluginLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
