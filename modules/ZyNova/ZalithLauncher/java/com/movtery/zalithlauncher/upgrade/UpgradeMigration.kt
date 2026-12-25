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
 * (see LICENSE): the GPL-3.0 terms below apply together with the
 * Additional Terms in the LICENSE file and NOTICE (Additional Terms 1-6
 * under GPLv3 Section 7; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.upgrade

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.announcement.AnnouncementManager
import com.movtery.zalithlauncher.home.dsl.HomeDslStore
import com.movtery.zalithlauncher.plugin.PluginBlocklist
import com.movtery.zalithlauncher.setting.launcherMMKV
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "UpgradeMigration"

/**
 * 升级迁移（28.7.11）：已下架熔断插件（如 ZL2 风格主页
 * `com.zynova.plugin.zl2home`）的兜底：插件主页布局只存内存、
 * 从不落盘（[HomeDslStore]），熔断后宿主不再绑定它，
 * [com.movtery.zalithlauncher.plugin.PluginManager] 解绑时清掉其
 * 布局，主页自动回退用户自己的自定义布局、没有则默认卡片主页，
 * 不崩不空白。这里再补一层：启动检查时主动清掉熔断包名的残留
 * 布局，并对仍装着该插件的用户弹一次提示建议卸载（持久化标记，
 * 点掉后不再弹；插件已卸载则不弹）。
 */
object UpgradeMigration {

    /** 一次性升级提示。 */
    sealed interface Notice {
        data class BlockedPlugin(val packageName: String) : Notice
    }

    private fun blockedNoticeKey(packageName: String) =
        "upgrade.notice.blockedPlugin.$packageName.v1.shown"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val checked = AtomicBoolean(false)

    private val _notices = MutableStateFlow<List<Notice>>(emptyList())
    val notices: StateFlow<List<Notice>> = _notices.asStateFlow()

    /** 启动后调用一次（IO 线程执行，不阻塞首屏）。重复调用无副作用。 */
    fun checkAsync(context: Context) {
        if (!checked.compareAndSet(false, true)) return
        val appContext = context.applicationContext ?: context
        scope.launch {
            runCatching { check(appContext) }
                .onFailure { Logger.warning(TAG, "升级迁移检查失败，已跳过", it) }
        }
    }

    private fun check(context: Context) {
        val pending = mutableListOf<Notice>()

        //熔断插件：先清残留布局保证回退，再看是否需要提示卸载
        for (pkg in PluginBlocklist.packages) {
            HomeDslStore.clearPluginLayout(pkg)
            if (isInstalled(context, pkg) && !isShown(blockedNoticeKey(pkg))) {
                pending += Notice.BlockedPlugin(pkg)
            }
        }

        if (pending.isNotEmpty()) _notices.value = pending
    }

    /** 用户点掉提示：先落持久化标记再出队，保证只弹一次。 */
    fun dismiss(notice: Notice) {
        val key = when (notice) {
            is Notice.BlockedPlugin -> blockedNoticeKey(notice.packageName)
        }
        runCatching { launcherMMKV().encode(key, true) }
        _notices.value = _notices.value - notice
    }

    private fun isShown(key: String): Boolean =
        runCatching { launcherMMKV().decodeBool(key, false) }.getOrDefault(false)

    private fun isInstalled(context: Context, packageName: String): Boolean =
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, 0)
        }.isSuccess

}

/**
 * 一次性升级提示宿主：挂在主界面，公告弹窗在场时先让公告，
 * 公告关掉后再弹。点按钮才关闭（点空白/返回不关，避免误触后
 * 再也看不到说明），关闭即落持久化标记，只弹一次。
 */
@Composable
fun UpgradeNoticeHost() {
    val context = LocalContext.current
    val notices by UpgradeMigration.notices.collectAsStateWithLifecycle()
    val announcement by AnnouncementManager.current.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { UpgradeMigration.checkAsync(context) }

    val notice = notices.firstOrNull() ?: return
    if (announcement != null) return

    when (notice) {
        is UpgradeMigration.Notice.BlockedPlugin -> AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.upgrade_blocked_plugin_title)) },
            text = { Text(stringResource(R.string.upgrade_blocked_plugin_body)) },
            confirmButton = {
                TextButton(onClick = {
                    openUninstall(context, notice.packageName)
                    UpgradeMigration.dismiss(notice)
                }) {
                    Text(stringResource(R.string.upgrade_blocked_plugin_uninstall))
                }
            },
            dismissButton = {
                TextButton(onClick = { UpgradeMigration.dismiss(notice) }) {
                    Text(stringResource(R.string.announcement_know))
                }
            }
        )
    }
}

/** 拉起系统卸载确认；拉不起来退到应用详情页让用户手动卸载。 */
private fun openUninstall(context: Context, packageName: String) {
    val uninstall = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName"))
    if (runCatching { context.startActivity(uninstall) }.isSuccess) return
    runCatching {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")
            )
        )
    }.onFailure { Logger.warning(TAG, "拉起卸载界面失败：$packageName", it) }
}
