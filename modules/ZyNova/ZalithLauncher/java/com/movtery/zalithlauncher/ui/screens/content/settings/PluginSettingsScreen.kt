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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.plugin.DiscoveredPlugin
import com.movtery.zalithlauncher.plugin.PluginAuth
import com.movtery.zalithlauncher.plugin.PluginLoadState
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.plugin.PluginStatus
import com.movtery.zalithlauncher.plugin.PluginTrustStore
import com.movtery.zalithlauncher.plugin.PluginWorkshop
import com.movtery.zalithlauncher.plugin.WorkshopInstallState
import com.movtery.zalithlauncher.plugin.WorkshopPlugin
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.BackgroundCard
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
    //默认直接是已安装列表；工坊是左上角小卡片点进去的子页面
    var showWorkshop by remember { mutableStateOf(false) }
    //回前台 / 包安装卸载时自增，驱动列表与工坊状态实时刷新，
    //不用退出页面重进（真机反馈：装完插件回来列表还是旧的）
    var resumeTick by remember { mutableIntStateOf(0) }
    var packageTick by remember { mutableIntStateOf(0) }
    var workshopState by remember {
        mutableStateOf<WorkshopUiState>(WorkshopUiState.Loading)
    }
    var workshopTick by remember { mutableIntStateOf(0) }
    val verifyTitle = stringResource(R.string.plugin_verify_title)
    val verifySubtitle = stringResource(R.string.plugin_verify_subtitle)
    val verifyFailed = stringResource(R.string.plugin_verify_failed)
    val uninstallFailed = stringResource(R.string.plugin_uninstall_failed)

    //进页面 / 回前台（从系统安装器、卸载确认框回来）自动刷新：
    //已安装发现结果 + 工坊上架列表。已有工坊列表时不闪 Loading。
    LaunchedEffect(resumeTick, workshopTick) {
        withContext(Dispatchers.IO) { PluginManager.refresh(context) }
        workshopState = try {
            val plugins = withContext(Dispatchers.IO) { PluginWorkshop.fetchIndex() }
            WorkshopUiState.Loaded(plugins)
        } catch (t: Throwable) {
            if (workshopState is WorkshopUiState.Loaded) workshopState
            else WorkshopUiState.Failed
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resumeTick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    //包安装 / 卸载 / 更新广播：实时更新已安装列表与工坊已安装状态；
    //真卸载（非更新替换）时连批准记录与注册内容一起清理。
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                val pkg = intent.data?.schemeSpecificPart
                val replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                val removed = intent.action == Intent.ACTION_PACKAGE_REMOVED ||
                    intent.action == Intent.ACTION_PACKAGE_FULLY_REMOVED
                scope.launch {
                    withContext(Dispatchers.IO) {
                        if (removed && !replacing && pkg != null) {
                            PluginManager.onPluginUninstalled(context, pkg)
                        } else if (!replacing) {
                            PluginManager.refresh(context)
                        }
                    }
                    packageTick++
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context, receiver, filter, ContextCompat.RECEIVER_EXPORTED
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    BackHandler(enabled = showWorkshop) { showWorkshop = false }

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

                    if (showWorkshop) {
                        TextButton(onClick = { showWorkshop = false }) {
                            Text(stringResource(R.string.plugin_workshop_back))
                        }
                        Spacer(Modifier.height(8.dp))
                        PluginWorkshopSection(
                            state = workshopState,
                            installTick = packageTick + resumeTick,
                            onRefresh = { workshopTick++ }
                        )
                    } else {
                        //工坊小分区：左上角一张小玻璃卡片，点进去才是工坊列表；
                        //默认进来直接是已安装列表，不再有大页签栏。
                        WorkshopEntryCard(
                            pluginCount = (workshopState as? WorkshopUiState.Loaded)
                                ?.plugins?.size,
                            onClick = { showWorkshop = true }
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
                                approved = PluginTrustStore(context)
                                    .isApproved(status.plugin),
                                onToggle = { enable ->
                                    if (enable) {
                                        requestEnable(status.plugin)
                                    } else {
                                        scope.launch {
                                            withContext(Dispatchers.IO) {
                                                PluginManager.disable(
                                                    context, status.plugin
                                                )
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
                                },
                                onUninstall = {
                                    //直接调系统卸载，确认框由系统弹，不自制二次弹窗；
                                    //卸载完成后靠包广播实时从列表消失并清理批准记录
                                    val intent = Intent(
                                        Intent.ACTION_DELETE,
                                        Uri.parse("package:${status.plugin.packageName}")
                                    )
                                    runCatching { context.startActivity(intent) }
                                        .onFailure {
                                            Toast.makeText(
                                                context, uninstallFailed,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }
                            )
                            Spacer(Modifier.height(12.dp))
                        }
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
    onRevoke: () -> Unit,
    onUninstall: () -> Unit
) {
    val plugin = status.plugin
    val context = LocalContext.current
    val icon: Drawable? = remember(plugin.packageName, plugin.versionName) {
        runCatching { context.packageManager.getApplicationIcon(plugin.packageName) }
            .getOrNull()
    }
    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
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
                    //开关认用户启用意愿：重连中也保持开，不因进程被杀自己关掉
                    checked = status.enabled,
                    onCheckedChange = onToggle
                )
            }
            Spacer(Modifier.height(8.dp))
            val stateText = when (status.state) {
                PluginLoadState.LOADED -> stringResource(R.string.plugin_enabled)
                PluginLoadState.CONNECTING -> stringResource(R.string.plugin_connecting)
                PluginLoadState.RECONNECTING -> stringResource(R.string.plugin_reconnecting)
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
            //简介（插件 meta-data 声明）；能力与签名指纹是技术信息，
            //不在卡片展示。没声明简介的插件显示「暂无简介」。
            Spacer(Modifier.height(4.dp))
            Text(
                text = plugin.description.ifEmpty {
                    stringResource(R.string.plugin_no_description)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                TextButton(
                    onClick = onUninstall,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.plugin_uninstall))
                }
            }
        }
    }
}

/** 工坊列表状态。 */
private sealed interface WorkshopUiState {
    data object Loading : WorkshopUiState
    data object Failed : WorkshopUiState
    data class Loaded(val plugins: List<WorkshopPlugin>) : WorkshopUiState
}

/**
 * 工坊入口小卡片（已安装列表左上角）：玻璃卡片风格与全局一致
 * （BackgroundCard），写明「插件工坊」+ 一句小字与已上架数量，
 * 点进去才是工坊列表子页面。
 */
@Composable
private fun WorkshopEntryCard(
    pluginCount: Int?,
    onClick: () -> Unit
) {
    //fillContentWidth=false：小卡片按内容收缩靠左，不被玻璃层撑成整行
    BackgroundCard(fillContentWidth = false, onClick = onClick) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.plugin_workshop_title),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (pluginCount != null) {
                    stringResource(R.string.plugin_workshop_entry_count, pluginCount)
                } else {
                    stringResource(R.string.plugin_workshop_entry_summary)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 插件工坊子页面：拉取仓库上架记录展示，下载校验后调系统安装器。
 * 列表状态由父页面持有（入口卡片要显示数量），这里只渲染与下载；
 * 安装完成靠包广播 + 回前台刷新实时同步到已安装列表，
 * 启用仍走警告 + 锁屏验密。
 */
@Composable
private fun PluginWorkshopSection(
    state: WorkshopUiState,
    installTick: Int,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    //正在下载的包名 -> 进度 0..1
    var downloading by remember { mutableStateOf<Pair<String, Float>?>(null) }
    val installPermissionText = stringResource(R.string.plugin_workshop_install_permission)
    val downloadFailedText = stringResource(R.string.plugin_workshop_download_failed)

    fun download(plugin: WorkshopPlugin) {
        if (!PluginWorkshop.canRequestInstall(context)) {
            Toast.makeText(context, installPermissionText, Toast.LENGTH_LONG).show()
            PluginWorkshop.openInstallPermissionSettings(context)
            return
        }
        downloading = plugin.packageName to 0f
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    PluginWorkshop.downloadAndVerify(context, plugin) { progress ->
                        downloading = plugin.packageName to progress
                    }
                }
                PluginWorkshop.launchInstaller(context, file)
            } catch (t: Throwable) {
                Toast.makeText(
                    context,
                    downloadFailedText.format(t.message ?: t.javaClass.simpleName),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                downloading = null
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.plugin_workshop_title),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.plugin_workshop_summary),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onRefresh) {
                Text(stringResource(R.string.plugin_workshop_refresh))
            }
        }
        when (val current = state) {
            WorkshopUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(12.dp))
                Text(
                    text = stringResource(R.string.plugin_workshop_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            WorkshopUiState.Failed -> Column {
                Text(
                    text = stringResource(R.string.plugin_workshop_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onRefresh) {
                    Text(stringResource(R.string.plugin_workshop_retry))
                }
            }
            is WorkshopUiState.Loaded -> {
                if (current.plugins.isEmpty()) {
                    Text(
                        text = stringResource(R.string.plugin_workshop_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                current.plugins.forEach { plugin ->
                    WorkshopCard(
                        plugin = plugin,
                        //包安装/卸载广播与回前台都会让 installTick 变化，
                        //已安装/可更新状态实时重算，不用退出重进
                        installState = remember(plugin.packageName, installTick) {
                            PluginWorkshop.installState(context, plugin)
                        },
                        downloadProgress = downloading
                            ?.takeIf { it.first == plugin.packageName }?.second,
                        onDownload = { download(plugin) }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun WorkshopCard(
    plugin: WorkshopPlugin,
    installState: WorkshopInstallState,
    downloadProgress: Float?,
    onDownload: () -> Unit
) {
    val context = LocalContext.current
    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(all = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plugin.name,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${plugin.packageName} · ${plugin.versionName} · " +
                            stringResource(R.string.plugin_workshop_by, plugin.author),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when {
                    downloadProgress != null -> Text(
                        text = stringResource(
                            R.string.plugin_workshop_downloading,
                            (downloadProgress * 100).toInt()
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    installState == WorkshopInstallState.INSTALLED -> Text(
                        text = stringResource(R.string.plugin_workshop_installed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> Button(onClick = onDownload) {
                        Text(
                            stringResource(
                                if (installState == WorkshopInstallState.UPDATE_AVAILABLE) {
                                    R.string.plugin_workshop_update
                                } else {
                                    R.string.plugin_workshop_download
                                }
                            )
                        )
                    }
                }
            }
            if (plugin.description.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = plugin.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            plugin.homepage?.let { homepage ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(homepage))
                            )
                        }
                    }) {
                        Text(stringResource(R.string.plugin_workshop_homepage))
                    }
                }
            }
        }
    }
}
