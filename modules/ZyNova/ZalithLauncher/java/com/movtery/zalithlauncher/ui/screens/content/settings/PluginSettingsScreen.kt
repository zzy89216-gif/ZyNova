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

import com.movtery.zalithlauncher.home.dsl.HomeCustomizationSection
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.Drawable
import android.app.Activity
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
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
import com.movtery.zalithlauncher.plugin.PluginBlocklist
import com.movtery.zalithlauncher.plugin.PluginLoadState
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.plugin.PluginSearch
import com.movtery.zalithlauncher.plugin.PluginStatus
import com.movtery.zalithlauncher.plugin.PluginTrustStore
import com.movtery.zalithlauncher.plugin.PluginWorkshop
import com.movtery.zalithlauncher.plugin.WorkshopInstallState
import com.movtery.zalithlauncher.plugin.WorkshopPlugin
import com.zynova.plugin.api.ZyNovaPluginApi
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import kotlinx.coroutines.CancellationException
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
    //插件管理器静态初始化若失败（如单例初始化 NPE），类会被毒化、
    //每次触碰都抛：这里守住首次触碰，失败就降级为空列表，
    //页面其余部分（工坊/自定义主页/卸载入口）照常打开不崩
    val statusesFlow = remember {
        runCatching { PluginManager.statuses }.getOrNull()
    }
    val statuses by statusesFlow?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf<List<PluginStatus>>(emptyList()) }

    var warningPlugin by remember { mutableStateOf<DiscoveredPlugin?>(null) }
    var showNoLock by remember { mutableStateOf(false) }
    var showCertUnknown by remember { mutableStateOf(false) }
    //正在启停 / 撤销 / 批准中的插件包名：开关连拨直接忽略，
    //防并行启停竞态把状态拨乱
    var busyPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    //默认直接是已安装列表；工坊是入口列表行点进去的子页面
    var showWorkshop by remember { mutableStateOf(false) }
    var showManageDetail by remember { mutableStateOf(false) }
    //已安装 / 工坊各自的关键词搜索，状态放父页面，
    //两个列表来回切不丢输入；实时过滤见 PluginSearch
    var installedQuery by remember { mutableStateOf("") }
    var workshopQuery by remember { mutableStateOf("") }
    //回前台 / 包安装卸载时自增，驱动列表与工坊状态实时刷新，
    //不用退出页面重进（真机反馈：装完插件回来列表还是旧的）
    var resumeTick by remember { mutableIntStateOf(0) }
    var packageTick by remember { mutableIntStateOf(0) }
    var workshopState by remember {
        mutableStateOf<WorkshopUiState>(WorkshopUiState.Loading)
    }
    var workshopTick by remember { mutableIntStateOf(0) }
    //手动刷新/重试置 true 绕过工坊列表 TTL 缓存；回前台自动刷新走缓存（M-16）
    var workshopForceRefresh by remember { mutableStateOf(false) }
    val verifyTitle = stringResource(R.string.plugin_verify_title)
    val verifySubtitle = stringResource(R.string.plugin_verify_subtitle)
    val verifyFailed = stringResource(R.string.plugin_verify_failed)
    val uninstallFailed = stringResource(R.string.plugin_uninstall_failed)
    val identityChangedText = stringResource(R.string.plugin_identity_changed)
    val openPageFailedText = stringResource(R.string.plugin_open_page_failed)
    val opFailedText = stringResource(R.string.plugin_op_failed)
    val blockedText = stringResource(R.string.plugin_error_blocked)
    //警告弹窗里按声明列出的能力文案（顺序固定）
    val capabilityLabels = linkedMapOf(
        ZyNovaPluginApi.CAPABILITY_HOME_CARD to
            stringResource(R.string.plugin_capability_home_card),
        ZyNovaPluginApi.CAPABILITY_THEME to
            stringResource(R.string.plugin_capability_theme),
        ZyNovaPluginApi.CAPABILITY_PAGE to
            stringResource(R.string.plugin_capability_page),
        ZyNovaPluginApi.CAPABILITY_EVENTS to
            stringResource(R.string.plugin_capability_events),
        ZyNovaPluginApi.CAPABILITY_ACTIONS to
            stringResource(R.string.plugin_capability_actions),
        ZyNovaPluginApi.CAPABILITY_STATE to
            stringResource(R.string.plugin_capability_state),
        ZyNovaPluginApi.CAPABILITY_LOG to
            stringResource(R.string.plugin_capability_log),
        ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT to
            stringResource(R.string.plugin_capability_home_layout),
        ZyNovaPluginApi.CAPABILITY_PYTHON_HOME to
            stringResource(R.string.plugin_capability_python_home),
        ZyNovaPluginApi.CAPABILITY_UI_SURFACES to
            stringResource(R.string.plugin_capability_ui_surfaces),
        ZyNovaPluginApi.CAPABILITY_NAV_ENTRIES to
            stringResource(R.string.plugin_capability_nav_entries),
        ZyNovaPluginApi.CAPABILITY_SETTINGS_ENTRIES to
            stringResource(R.string.plugin_capability_settings_entries),
        ZyNovaPluginApi.CAPABILITY_ENGINE to
            stringResource(R.string.plugin_capability_engine),
        ZyNovaPluginApi.CAPABILITY_DOWNLOAD_HOOKS to
            stringResource(R.string.plugin_capability_download_hooks),
        ZyNovaPluginApi.CAPABILITY_LAUNCH_HOOKS to
            stringResource(R.string.plugin_capability_launch_hooks),
        ZyNovaPluginApi.CAPABILITY_NATIVE_CODE to
            stringResource(R.string.plugin_capability_native_code),
        ZyNovaPluginApi.CAPABILITY_PYTHON_EXTENSIONS to
            stringResource(R.string.plugin_capability_python_extensions),
        ZyNovaPluginApi.CAPABILITY_FILE_MANAGER to
            stringResource(R.string.plugin_capability_file_manager),
        ZyNovaPluginApi.CAPABILITY_ACCOUNT_TYPES to
            stringResource(R.string.plugin_capability_account_types),
        ZyNovaPluginApi.CAPABILITY_RENDERER_BACKENDS to
            stringResource(R.string.plugin_capability_renderer_backends),
        ZyNovaPluginApi.CAPABILITY_NETWORK_HOOKS to
            stringResource(R.string.plugin_capability_network_hooks),
        ZyNovaPluginApi.CAPABILITY_VERSION_HOOKS to
            stringResource(R.string.plugin_capability_version_hooks),
        ZyNovaPluginApi.CAPABILITY_STORAGE_ACCESS to
            stringResource(R.string.plugin_capability_storage_access),
        ZyNovaPluginApi.CAPABILITY_SYSTEM to
            stringResource(R.string.plugin_capability_system),
        ZyNovaPluginApi.CAPABILITY_CORE_MODULES to
            stringResource(R.string.plugin_capability_core_modules)
    )
    val capabilityNoneText = stringResource(R.string.plugin_capability_none)

    //进页面 / 回前台（从系统安装器、卸载确认框回来）自动刷新：
    //已安装发现结果 + 工坊上架列表。已有工坊列表时不闪 Loading。
    LaunchedEffect(resumeTick, workshopTick) {
        //刷新异常（含插件管理器静态初始化失败）只提示跳过，
        //绝不让打开插件页直接崩；工坊列表照常继续拉
        try {
            withContext(Dispatchers.IO) { PluginManager.refresh(context) }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Toast.makeText(context, opFailedText, Toast.LENGTH_LONG).show()
        }
        val forceRefresh = workshopForceRefresh
        workshopForceRefresh = false
        workshopState = try {
            val result = withContext(Dispatchers.IO) {
                PluginWorkshop.fetchIndex(context, forceRefresh)
            }
            WorkshopUiState.Loaded(
                plugins = result.plugins,
                failedCount = result.failedCount,
                totalCount = result.totalCount,
                stale = result.stale,
                errorDetail = result.errorDetail
            )
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            if (workshopState is WorkshopUiState.Loaded) workshopState
            else WorkshopUiState.Failed(t.message)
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

    //包安装 / 卸载 / 更新广播：只驱动工坊已安装状态重算。
    //已安装插件列表的实时同步（卸载清批准、换签名断开）由
    //PluginManager 的 Application 级广播负责，不依赖本页打开，
    //任意应用装卸也不会在这里触发全量发现。
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                packageTick++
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

    /** 启停 / 撤销 / 批准的串行执行器：同一插件忙碌时忽略重复操作。 */
    fun runPluginOp(plugin: DiscoveredPlugin, op: () -> Boolean) {
        if (plugin.packageName in busyPackages) return
        busyPackages = busyPackages + plugin.packageName
        scope.launch {
            try {
                val ok = withContext(Dispatchers.IO) { op() }
                if (!ok) {
                    Toast.makeText(context, identityChangedText, Toast.LENGTH_LONG)
                        .show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                //单个插件启停/批准/撤销异常只提示跳过，不崩插件页
                Toast.makeText(context, opFailedText, Toast.LENGTH_LONG).show()
            } finally {
                busyPackages = busyPackages - plugin.packageName
            }
        }
    }

    fun requestEnable(plugin: DiscoveredPlugin) {
        if (plugin.packageName in busyPackages || warningPlugin != null) return
        //已下架熔断的插件不进警告+验密流程，直接写明原因
        if (PluginBlocklist.isBlocked(plugin.packageName)) {
            Toast.makeText(context, blockedText, Toast.LENGTH_LONG).show()
            return
        }
        when {
            //读不到签名指纹：批准无从绑定，明确解释，不进警告循环
            plugin.certSha256.isEmpty() -> showCertUnknown = true
            runCatching { PluginTrustStore(context).isApproved(plugin) }
                .getOrDefault(false) ->
                runPluginOp(plugin) {
                    PluginManager.enable(context, plugin)
                    true
                }
            else -> warningPlugin = plugin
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.plugin_manage_title),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.size(8.dp))
                        ExperimentalBadge()
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { showManageDetail = true }) {
                            Text(stringResource(R.string.plugin_detail))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.plugin_manage_summary),
                        style = MaterialTheme.typography.bodySmall,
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
                            query = workshopQuery,
                            onQueryChange = { workshopQuery = it },
                            installTick = packageTick + resumeTick,
                            onRefresh = {
                                workshopForceRefresh = true
                                workshopTick++
                            }
                        )
                    } else {
                        //工坊入口：一行列表行，点进去才是工坊列表；
                        //默认进来直接是已安装列表，不再有大页签栏。
                        WorkshopEntryCard(
                            pluginCount = (workshopState as? WorkshopUiState.Loaded)
                                ?.plugins?.size,
                            onClick = { showWorkshop = true }
                        )
                        Spacer(Modifier.height(16.dp))

                        //自定义主页与首界面外壳（实验性）：预设一键套用，
                        //导入/导出/编辑 JSON，只改首界面
                        HomeCustomizationSection()
                        Spacer(Modifier.height(16.dp))

                        if (statuses.isEmpty()) {
                            Text(
                                text = stringResource(R.string.plugin_none),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            PluginSearchField(
                                query = installedQuery,
                                onQueryChange = { installedQuery = it },
                                hintRes = R.string.plugin_search_hint
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        val filteredStatuses = PluginSearch.filterInstalled(
                            statuses, installedQuery
                        )
                        if (statuses.isNotEmpty() && filteredStatuses.isEmpty()) {
                            Text(
                                text = stringResource(
                                    R.string.plugin_search_no_results,
                                    installedQuery.trim()
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PluginCardGrid(filteredStatuses) { status, cardModifier ->
                            PluginCard(
                                modifier = cardModifier,
                                status = status,
                                //组合期查询批准状态失败按未批准降级，不崩页面
                                approved = runCatching {
                                    PluginTrustStore(context)
                                        .isApproved(status.plugin)
                                }.getOrDefault(false),
                                actionsEnabled =
                                    status.plugin.packageName !in busyPackages &&
                                        warningPlugin == null,
                                onToggle = { enable ->
                                    if (enable) {
                                        requestEnable(status.plugin)
                                    } else {
                                        runPluginOp(status.plugin) {
                                            PluginManager.disable(
                                                context, status.plugin
                                            )
                                            true
                                        }
                                    }
                                },
                                onOpenPage = {
                                    scope.launch {
                                        val ok = withContext(Dispatchers.IO) {
                                            PluginManager.openPluginPage(
                                                context, status.plugin
                                            )
                                        }
                                        if (!ok) {
                                            Toast.makeText(
                                                context, openPageFailedText,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                },
                                onReload = {
                                    runPluginOp(status.plugin) {
                                        PluginManager.reload(context, status.plugin)
                                        true
                                    }
                                },
                                onRevoke = {
                                    runPluginOp(status.plugin) {
                                        PluginManager.revoke(context, status.plugin)
                                        true
                                    }
                                },
                                onUninstall = {
                                    //直接调系统卸载，确认框由系统弹，不自制二次弹窗；
                                    //需 Manifest 声明 REQUEST_DELETE_PACKAGES，否则新系统静默拦截。
                                    //卸载完成后靠包广播实时从列表消失并清理批准记录
                                    val pkgUri = Uri.parse("package:${status.plugin.packageName}")
                                    val deleteIntent = Intent(Intent.ACTION_DELETE, pkgUri).apply {
                                        if (context !is Activity) {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    }
                                    runCatching { context.startActivity(deleteIntent) }
                                        .onFailure {
                                            //系统卸载打不开就明确提示并回退到应用详情页，
                                            //让用户在系统设置里卸载，不要点了没反应
                                            Toast.makeText(
                                                context, uninstallFailed,
                                                Toast.LENGTH_LONG
                                            ).show()
                                            runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                        pkgUri
                                                    ).apply {
                                                        if (context !is Activity) {
                                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    warningPlugin?.let { plugin ->
        val capabilityText = capabilityLabels.entries
            .filter { it.key in plugin.capabilities }
            .joinToString("\n") { it.value }
            .ifEmpty { capabilityNoneText }
        SimpleAlertDialog(
            title = stringResource(R.string.plugin_warning_title),
            //自报 label 可仿冒：同时展示包名与签名指纹短码供核对，
            //并逐项列出它声明的能力（未声明的不会被放行）
            text = stringResource(
                R.string.plugin_warning_message,
                plugin.label,
                plugin.packageName,
                plugin.certShort
            ) + "\n\n" + stringResource(
                R.string.plugin_warning_declared_capabilities,
                capabilityText
            ) + "\n\n" + stringResource(R.string.plugin_warning_cannot),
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
                        PluginAuth.Result.SUCCESS ->
                            //落批准前由 Manager 重新发现复核指纹/Service，
                            //验密期间换包则不批准并提示重新确认
                            runPluginOp(plugin) {
                                PluginManager.approveAndEnable(context, plugin)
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

    if (showManageDetail) {
        SimpleAlertDialog(
            title = stringResource(R.string.plugin_manage_title),
            text = stringResource(R.string.plugin_manage_detail),
            onDismiss = { showManageDetail = false }
        )
    }

    if (showCertUnknown) {
        SimpleAlertDialog(
            title = stringResource(R.string.plugin_cert_unknown_title),
            text = stringResource(R.string.plugin_cert_unknown_message),
            onDismiss = { showCertUnknown = false }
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

/**
 * 插件关键词搜索框（已安装 / 工坊共用）：与其它界面一致走
 * OwnOutlinedTextField，圆角 12dp，半透明主题色底配玻璃
 * 卡片；输入实时过滤，有内容时右侧 × 一键清空。
 */
@Composable
private fun PluginSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    hintRes: Int
) {
    OwnOutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        placeholder = {
            Text(text = stringResource(hintRes))
        },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = stringResource(R.string.generic_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.generic_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor =
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            unfocusedContainerColor =
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        hidePlaceholderOnFocus = true
    )
}

/** 插件系统实验性小标签（标题旁）。 */
@Composable
private fun ExperimentalBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.plugin_experimental_badge),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

/**
 * 卡片内操作按钮：ZL2 常规 TextButton，不自制胶囊描边；
 * error=true 时错误色区分（卸载），禁用时走默认变灰。
 */
@Composable
private fun PluginActionButton(
    text: String,
    onClick: () -> Unit,
    error: Boolean = false,
    enabled: Boolean = true
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = if (error) {
            ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        } else {
            ButtonDefaults.textButtonColors()
        }
    ) {
        Text(text)
    }
}

/**
 * 已安装 / 工坊共用的紧凑卡片网格：横屏宽屏双列、竖屏单列，
 * 每列最小约 320dp。页面本身是纵向滚动列，嵌 Lazy 网格会拿到
 * 无限高度约束，故用分行 Row 实现同样的自适应列数。
 */
@Composable
private fun <T> PluginCardGrid(
    items: List<T>,
    itemContent: @Composable (T, Modifier) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = ((maxWidth + 12.dp) / 332.dp).toInt().coerceIn(1, 2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.chunked(columns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    rowItems.forEach { item ->
                        Box(modifier = Modifier.weight(1f)) {
                            itemContent(item, Modifier.fillMaxWidth())
                        }
                    }
                    //奇数个时补空位，最后一张不被拉成整行
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PluginCard(
    modifier: Modifier = Modifier,
    status: PluginStatus,
    approved: Boolean,
    actionsEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenPage: () -> Unit,
    onReload: () -> Unit,
    onRevoke: () -> Unit,
    onUninstall: () -> Unit
) {
    val plugin = status.plugin
    val context = LocalContext.current
    val icon: Drawable? = remember(plugin.packageName, plugin.versionName) {
        runCatching { context.packageManager.getApplicationIcon(plugin.packageName) }
            .getOrNull()
    }
    //紧凑规格与工坊卡片统一：12dp 内边距、简介两行省略，
    //玻璃 BackgroundCard 不变。按钮行可换行，保证双列窄卡也点得到。
    BackgroundCard(modifier = modifier) {
        Column(modifier = Modifier.padding(all = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                //坏插件图标转换失败只不显示图标，不带崩插件页
                val iconBitmap = remember(icon) {
                    icon?.let {
                        runCatching { it.toBitmap(96, 96).asImageBitmap() }
                            .getOrNull()
                    }
                }
                iconBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.size(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plugin.label,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${plugin.packageName} · ${plugin.versionName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    //开关认用户启用意愿：重连中也保持开，不因进程被杀自己关掉；
                    //FAILED 且意愿还在时也显示开，用户能拨关清意愿。
                    //操作进行中禁用，防连拨竞态。
                    checked = status.enabled,
                    onCheckedChange = onToggle,
                    enabled = actionsEnabled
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
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            //简介（插件 meta-data 声明）；能力与签名指纹是技术信息，
            //不在卡片展示。没声明简介的插件显示「暂无简介」。
            Spacer(Modifier.height(4.dp))
            Text(
                text = plugin.description.ifEmpty {
                    stringResource(R.string.plugin_no_description)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            status.error?.let { error ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            @OptIn(ExperimentalLayoutApi::class)
            //按钮拉开间距，紧凑但不糊在一起；
            //与上方开关/状态行也留足距离（Spacer 8dp）
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                //未批准 / 未声明 page 能力 / 页面非导出时不给打开入口
                //(Manager 层同样拦截，这里只是不展示注定失败的按钮)
                if (approved && plugin.pageClass.isNotEmpty() && plugin.pageOpenable &&
                    ZyNovaPluginApi.CAPABILITY_PAGE in plugin.capabilities
                ) {
                    PluginActionButton(
                        text = stringResource(R.string.plugin_open_page),
                        onClick = onOpenPage,
                        enabled = actionsEnabled
                    )
                }
                //连接失败/熔断/卡连接中时给一键重新加载：清熔断、
                //解绑、重新激活插件进程，不用拨开关
                if (approved && status.state != PluginLoadState.LOADED &&
                    status.state != PluginLoadState.DISABLED
                ) {
                    PluginActionButton(
                        text = stringResource(R.string.plugin_reload),
                        onClick = onReload,
                        enabled = actionsEnabled
                    )
                }
                if (approved) {
                    PluginActionButton(
                        text = stringResource(R.string.plugin_revoke),
                        onClick = onRevoke,
                        enabled = actionsEnabled
                    )
                }
                PluginActionButton(
                    text = stringResource(R.string.plugin_uninstall),
                    onClick = onUninstall,
                    error = true
                )
            }
            if (!actionsEnabled) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.plugin_busy_reason),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** 工坊列表状态。 */
private sealed interface WorkshopUiState {
    data object Loading : WorkshopUiState
    /** 全源失败且无本地缓存；detail 为各源失败原因汇总（带源名与状态码）。 */
    data class Failed(val detail: String?) : WorkshopUiState
    data class Loaded(
        val plugins: List<WorkshopPlugin>,
        /** 拉取/解析失败被跳过的条数，>0 时明示列表可能不完整（M-16）。 */
        val failedCount: Int,
        val totalCount: Int,
        /** true = 网络全源失败后展示的本地缓存，可能不是最新，必须明示。 */
        val stale: Boolean = false,
        val errorDetail: String? = null
    ) : WorkshopUiState
}

/**
 * 工坊入口列表行（已安装列表上方）：整行可点，写明「插件工坊」+
 * 一句小字与已上架数量（0 条时照实写 0 条），点进去才是工坊列表。
 */
@Composable
private fun WorkshopEntryCard(
    pluginCount: Int?,
    onClick: () -> Unit
) {
    BackgroundCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.plugin_workshop_title),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    pluginCount == 0 ->
                        stringResource(R.string.plugin_workshop_entry_empty)
                    pluginCount != null ->
                        stringResource(R.string.plugin_workshop_entry_count, pluginCount)
                    else ->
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
    query: String,
    onQueryChange: (String) -> Unit,
    installTick: Int,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    //正在下载的包名 -> 进度 0..1
    var downloading by remember { mutableStateOf<Pair<String, Float>?>(null) }
    var showWorkshopDetail by remember { mutableStateOf(false) }
    val installPermissionText = stringResource(R.string.plugin_workshop_install_permission)
    val downloadFailedText = stringResource(R.string.plugin_workshop_download_failed)

    fun download(plugin: WorkshopPlugin) {
        //下载单飞（M-15）：已有下载在跑时其他卡片按钮禁用，这里再守一道，
        //不让并发下载互写缓存文件；后端 PluginWorkshop 同样单飞兜底。
        if (downloading != null) return
        if (!PluginWorkshop.canRequestInstall(context)) {
            Toast.makeText(context, installPermissionText, Toast.LENGTH_LONG).show()
            //部分 ROM 没有该设置页，跳转失败不能崩，提示已给出
            runCatching { PluginWorkshop.openInstallPermissionSettings(context) }
            return
        }
        downloading = plugin.packageName to 0f
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    PluginWorkshop.downloadAndVerify(context, plugin) { progress ->
                        //进度回调在 IO 线程，只更新自己这条的状态
                        if (downloading?.first == plugin.packageName) {
                            downloading = plugin.packageName to progress
                        }
                    }
                }
                PluginWorkshop.launchInstaller(context, file)
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Toast.makeText(
                    context,
                    downloadFailedText.format(t.message ?: t.javaClass.simpleName),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                if (downloading?.first == plugin.packageName) {
                    downloading = null
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.plugin_workshop_title),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.size(8.dp))
            ExperimentalBadge()
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { showWorkshopDetail = true }) {
                Text(stringResource(R.string.plugin_detail))
            }
            PluginActionButton(
                text = stringResource(R.string.plugin_workshop_refresh),
                onClick = onRefresh
            )
        }
        if (showWorkshopDetail) {
            SimpleAlertDialog(
                title = stringResource(R.string.plugin_workshop_title),
                text = stringResource(R.string.plugin_workshop_detail),
                onDismiss = { showWorkshopDetail = false }
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.plugin_workshop_summary),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        when (val current = state) {
            WorkshopUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(12.dp))
                Text(
                    text = stringResource(R.string.plugin_workshop_loading),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is WorkshopUiState.Failed -> Column {
                Text(
                    text = if (current.detail.isNullOrBlank()) {
                        stringResource(R.string.plugin_workshop_failed)
                    } else {
                        stringResource(
                            R.string.plugin_workshop_failed_detail, current.detail
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onRefresh) {
                    Text(stringResource(R.string.plugin_workshop_retry))
                }
            }
            is WorkshopUiState.Loaded -> {
                //本地缓存兜底明示：网络全源失败时展示上次列表，
                //必须说清可能不是最新与失败原因，不装实时
                if (current.stale) {
                    Text(
                        text = stringResource(
                            R.string.plugin_workshop_stale,
                            current.errorDetail ?: ""
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(8.dp))
                }
                //部分条目失败明示（M-16）：不拿残缺列表装完整，
                //用户可点右上角刷新重试
                if (current.failedCount > 0) {
                    Text(
                        text = stringResource(
                            R.string.plugin_workshop_partial_failed,
                            current.failedCount, current.totalCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(8.dp))
                }
                if (current.plugins.isEmpty()) {
                    Text(
                        text = stringResource(R.string.plugin_workshop_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    PluginSearchField(
                        query = query,
                        onQueryChange = onQueryChange,
                        hintRes = R.string.plugin_search_workshop_hint
                    )
                    Spacer(Modifier.height(12.dp))
                }
                val filteredPlugins = PluginSearch.filterWorkshop(
                    current.plugins, query
                )
                if (current.plugins.isNotEmpty() && filteredPlugins.isEmpty()) {
                    Text(
                        text = stringResource(
                            R.string.plugin_search_no_results, query.trim()
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PluginCardGrid(filteredPlugins) { plugin, cardModifier ->
                    WorkshopCard(
                        modifier = cardModifier,
                        plugin = plugin,
                        //包安装/卸载广播与回前台都会让 installTick 变化，
                        //已安装/可更新状态实时重算，不用退出重进
                        installState = remember(plugin.packageName, installTick) {
                            PluginWorkshop.installState(context, plugin)
                        },
                        downloadProgress = downloading
                            ?.takeIf { it.first == plugin.packageName }?.second,
                        //单飞：任一插件下载中，其他卡片的下载按钮禁用（M-15）
                        downloadEnabled = downloading == null,
                        onDownload = { download(plugin) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkshopCard(
    modifier: Modifier = Modifier,
    plugin: WorkshopPlugin,
    installState: WorkshopInstallState,
    downloadProgress: Float?,
    downloadEnabled: Boolean,
    onDownload: () -> Unit
) {
    val context = LocalContext.current
    //紧凑规格与已安装卡片统一：12dp 内边距、简介两行省略，
    //玻璃 BackgroundCard 不变；状态与按钮同一行。
    BackgroundCard(modifier = modifier) {
        Column(modifier = Modifier.padding(all = 12.dp)) {
            Text(
                text = plugin.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${plugin.packageName} · ${plugin.versionName} · " +
                    stringResource(R.string.plugin_workshop_by, plugin.author),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (plugin.description.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = plugin.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                //状态靠左占剩余宽度，按钮靠右且彼此留 8dp 间隔
                Box(modifier = Modifier.weight(1f)) {
                    when {
                        downloadProgress != null -> Text(
                            text = stringResource(
                                R.string.plugin_workshop_downloading,
                                (downloadProgress * 100).toInt()
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        installState == WorkshopInstallState.INSTALLED -> Text(
                            text = stringResource(R.string.plugin_workshop_installed),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        //同包名不同签名（M-13）：不误报已安装/可更新，
                        //系统拒绝覆盖安装，先卸载已装版本才能装工坊版。
                        installState == WorkshopInstallState.SIGNATURE_MISMATCH -> Text(
                            text = stringResource(R.string.plugin_workshop_signature_mismatch),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        !downloadEnabled -> Text(
                            text = stringResource(R.string.plugin_download_busy_reason),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                //homepage 解析时已只留 https（M-14），点击前再核一遍，
                //任意 scheme（intent:// 深链等）绝不进 ACTION_VIEW
                plugin.homepage?.takeIf { PluginWorkshop.isValidHttpsUrl(it) }
                    ?.let { homepage ->
                    PluginActionButton(
                        text = stringResource(R.string.plugin_workshop_homepage),
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(homepage))
                                )
                            }
                        }
                    )
                }
                if (downloadProgress == null &&
                    installState != WorkshopInstallState.INSTALLED &&
                    installState != WorkshopInstallState.SIGNATURE_MISMATCH
                ) {
                    Button(
                        onClick = onDownload,
                        enabled = downloadEnabled
                    ) {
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
        }
    }
}
