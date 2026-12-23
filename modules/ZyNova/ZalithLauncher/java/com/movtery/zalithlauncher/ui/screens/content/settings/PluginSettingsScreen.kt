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

package com.movtery.zalithlauncher.ui.screens.content.settings

import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.plugin.DiscoveredPlugin
import com.movtery.zalithlauncher.plugin.PluginAuth
import com.movtery.zalithlauncher.plugin.PluginLoadState
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.plugin.PluginStatus
import com.movtery.zalithlauncher.plugin.PluginTrustStore
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 设置中心 → 插件。
 *
 * 无中央审核：启用流程是警告弹窗 → 锁屏验密 → 记录批准（绑定
 * 签名指纹）→ 跨进程绑定。已批准的同一签名插件重新启用不再
 * 验密；撤销批准后必须重走。设备未设锁屏密码时明确提示，
 * 不静默放行。
 */
@Composable
fun PluginSettingsScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val statuses by PluginManager.statuses.collectAsStateWithLifecycle()

    var warningPlugin by remember { mutableStateOf<DiscoveredPlugin?>(null) }
    var showNoLock by remember { mutableStateOf(false) }
    val verifyTitle = stringResource(R.string.plugin_verify_title)
    val verifySubtitle = stringResource(R.string.plugin_verify_subtitle)
    val verifyFailed = stringResource(R.string.plugin_verify_failed)

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { PluginManager.refresh(context) }
    }

    fun enableApproved(plugin: DiscoveredPlugin) {
        scope.launch {
            withContext(Dispatchers.IO) { PluginManager.enable(context, plugin) }
        }
    }

    fun requestEnable(plugin: DiscoveredPlugin) {
        if (PluginTrustStore(context).isApproved(plugin)) {
            enableApproved(plugin)
        } else {
            warningPlugin = plugin
        }
    }

    BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.Plugins, settingsScreenKey, false)
    ) { isVisible ->
        AnimatedColumn(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScrollWithBar(state = rememberScrollState())
                .padding(all = 12.dp),
            isVisible = isVisible
        ) { scopeAnim ->
            AnimatedItem(scopeAnim) { yOffset ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    Text(
                        text = stringResource(R.string.plugin_manage_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.plugin_manage_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))

                    if (statuses.isEmpty()) {
                        Text(
                            text = stringResource(R.string.plugin_none),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    statuses.forEach { status ->
                        PluginCard(
                            status = status,
                            approved = PluginTrustStore(context).isApproved(status.plugin),
                            onToggle = { enable ->
                                if (enable) {
                                    requestEnable(status.plugin)
                                } else {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            PluginManager.disable(context, status.plugin)
                                        }
                                    }
                                }
                            },
                            onOpenPage = {
                                PluginManager.openPluginPage(context, status.plugin)
                            },
                            onRevoke = {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        PluginManager.revoke(context, status.plugin)
                                    }
                                }
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    warningPlugin?.let { plugin ->
        SimpleAlertDialog(
            title = stringResource(R.string.plugin_warning_title),
            text = stringResource(R.string.plugin_warning_message, plugin.label),
            confirmText = stringResource(R.string.plugin_warning_continue),
            onConfirm = {
                warningPlugin = null
                val activity = context as? FragmentActivity
                if (activity == null) {
                    Toast.makeText(context, verifyFailed, Toast.LENGTH_LONG).show()
                    return@SimpleAlertDialog
                }
                PluginAuth.authenticate(
                    activity = activity,
                    title = verifyTitle,
                    subtitle = verifySubtitle
                ) { result ->
                    when (result) {
                        PluginAuth.Result.SUCCESS -> {
                            PluginTrustStore(context).approve(plugin)
                            enableApproved(plugin)
                        }
                        PluginAuth.Result.NO_LOCK_CREDENTIAL -> showNoLock = true
                        PluginAuth.Result.FAILED ->
                            Toast.makeText(context, verifyFailed, Toast.LENGTH_LONG).show()
                    }
                }
            },
            onDismiss = { warningPlugin = null }
        )
    }

    if (showNoLock) {
        SimpleAlertDialog(
            title = stringResource(R.string.plugin_no_lock_title),
            text = stringResource(R.string.plugin_no_lock_message),
            onDismiss = { showNoLock = false }
        )
    }
}

@Composable
private fun PluginCard(
    status: PluginStatus,
    approved: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenPage: () -> Unit,
    onRevoke: () -> Unit
) {
    val plugin = status.plugin
    val context = LocalContext.current
    val icon: Drawable? = remember(plugin.packageName) {
        runCatching { context.packageManager.getApplicationIcon(plugin.packageName) }
            .getOrNull()
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(all = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                icon?.let {
                    Image(
                        bitmap = remember(it) { it.toBitmap(96, 96).asImageBitmap() },
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(Modifier.size(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plugin.label,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${plugin.packageName} · ${plugin.versionName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = status.state == PluginLoadState.LOADED,
                    onCheckedChange = onToggle
                )
            }
            Spacer(Modifier.height(8.dp))
            val stateText = when (status.state) {
                PluginLoadState.LOADED -> stringResource(R.string.plugin_enabled)
                PluginLoadState.FAILED -> stringResource(R.string.plugin_load_failed)
                PluginLoadState.DISABLED -> stringResource(R.string.plugin_disabled)
            }
            Text(
                text = stateText + " · " + stringResource(
                    if (approved) R.string.plugin_approved else R.string.plugin_not_approved
                ),
                style = MaterialTheme.typography.bodySmall,
                color = if (status.state == PluginLoadState.FAILED) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = stringResource(R.string.plugin_cert) + " " + plugin.certShort,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (plugin.capabilities.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.plugin_capabilities) + " " +
                        plugin.capabilities.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            status.error?.let { error ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (plugin.pageClass.isNotEmpty()) {
                    TextButton(onClick = onOpenPage) {
                        Text(stringResource(R.string.plugin_open_page))
                    }
                }
                if (approved) {
                    TextButton(onClick = onRevoke) {
                        Text(stringResource(R.string.plugin_revoke))
                    }
                }
            }
        }
    }
}
