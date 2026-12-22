/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.theme.showThemed
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File

private const val TAG = "StorageUtils"

private const val REQUEST_CODE_PERMISSIONS: Int = 0
/** 是否有存储权限 */
var hasStoragePermission: Boolean = false
    private set
/** 是否可以处理存储权限申请 */
var canHandlePermission: Boolean = false
    private set

/**
 * 「现在能不能用游戏目录」的统一判断。
 *
 * - Android 11+：必须拿到「所有文件访问」（`MANAGE_EXTERNAL_STORAGE`）；
 * - Android 8–10：用运行时读写存储权限。
 *
 * 启动页的存储门禁、以及 `PathManager` 的公共目录写入判断都以它为准，
 * 避免出现「以为有权限、其实写不进去」的半残状态。
 */
fun isStorageReady(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        runCatching { Environment.isExternalStorageManager() }.getOrDefault(false)
    } else {
        hasStoragePermissions(context)
    }
}

/**
 * 检查存储权限，并检查是否能够处理存储权限申请
 * @return 是否拥有存储权限
 */
fun checkStoragePermissionsForInit(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val intent = getPermissionSettingsAndroid11AndAbove(context)
        canHandlePermission = intent.resolveActivity(context.packageManager) != null
        hasStoragePermission = checkPermissionsForAndroid11AndAbove()
    } else {
        canHandlePermission = true
        hasStoragePermission = hasStoragePermissions(context)
    }
}

/**
 * 检查存储权限，如果没有存储权限，则弹出弹窗向用户申请
 */
fun checkStoragePermissions(
    activity: Activity,
    title: Int = R.string.generic_warning,
    message: String,
    messageSdk30: String = message,
    hasPermission: () -> Unit = {},
    onDialogCancel: () -> Unit = {}
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        handlePermissionsForAndroid11AndAbove(activity, title, messageSdk30, hasPermission, onDialogCancel)
    } else {
        handlePermissionsForAndroid10AndBelow(activity, title, message, hasPermission, onDialogCancel)
    }
}

/**
 * 适用于安卓10及一下的存储权限检查
 */
fun hasStoragePermissions(context: Context): Boolean {
    return ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
}

@RequiresApi(api = Build.VERSION_CODES.R)
private fun checkPermissionsForAndroid11AndAbove() = Environment.isExternalStorageManager()

@RequiresApi(api = Build.VERSION_CODES.R)
fun getPermissionSettingsAndroid11AndAbove(context: Context): Intent {
    return Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
        data = ("package:${context.packageName}").toUri()
    }
}

@RequiresApi(api = Build.VERSION_CODES.R)
private fun handlePermissionsForAndroid11AndAbove(
    activity: Activity,
    title: Int,
    message: String,
    hasPermission: () -> Unit = {},
    onDialogCancel: () -> Unit = {}
) {
    if (!checkPermissionsForAndroid11AndAbove()) {
        showPermissionRequestDialog(activity, title, message, object : RequestPermissions {
            override fun onRequest() {
                val intent = getPermissionSettingsAndroid11AndAbove(activity)

                //先检查系统是否有 Activity 能处理
                if (intent.resolveActivity(activity.packageManager) != null) {
                    try {
                        activity.startActivityForResult(intent, REQUEST_CODE_PERMISSIONS)
                    } catch (e: Exception) {
                        Logger.warning(TAG, "Failed to start MANAGE_APP_ALL_FILES_ACCESS_PERMISSION activity", e)
                        onDialogCancel()
                    }
                } else {
                    Logger.warning(TAG, "The current device doesn't support the \"Manage all files\" setting.")
                    onDialogCancel()
                }
            }

            override fun onCancel() {
                onDialogCancel()
            }
        })
    } else {
        hasPermission()
    }
}

private fun handlePermissionsForAndroid10AndBelow(
    activity: Activity,
    title: Int,
    message: String,
    hasPermission: () -> Unit = {},
    onDialogCancel: () -> Unit = {}
) {
    if (!hasStoragePermissions(activity)) {
        showPermissionRequestDialog(activity, title, message, object : RequestPermissions {
            override fun onRequest() {
                ActivityCompat.requestPermissions(
                    activity, arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ), REQUEST_CODE_PERMISSIONS
                )
            }

            override fun onCancel() {
                onDialogCancel()
            }
        })
    } else {
        hasPermission()
    }
}

private fun showPermissionRequestDialog(
    context: Context,
    title: Int,
    message: String,
    requestPermissions: RequestPermissions
) {
    MaterialAlertDialogBuilder(context)
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton(R.string.generic_authorization) { _, _ -> requestPermissions.onRequest() }
        .setNegativeButton(R.string.generic_ignore) { _, _ -> requestPermissions.onCancel() }
        .setCancelable(false)
        .showThemed()
}

private interface RequestPermissions {
    fun onRequest()
    fun onCancel()
}

/**
 * @return 获取所有可插拔的外置 SD卡路径
 */
fun getExternalSDCardPaths(context: Context): List<SDCardInfo>? {
    return runCatching {
        val storageManager = context.getSystemService(Context.STORAGE_SERVICE) as StorageManager
        val storageVolumeClazz = Class.forName("android.os.storage.StorageVolume")

        storageManager.getStorageVolumes().mapNotNull { volume ->
            val path = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                //SDK 30+有一个官方推荐的 API，可以直接用
                volume.directory ?: return@mapNotNull null
            } else {
                //其他情况需要进行反射
                val getPathMethod = storageVolumeClazz.getMethod("getPath")
                val path = getPathMethod.invoke(volume) as String
                File(path)
            }

            val state = volume.state

            if (
                //已挂载，且可读/写
                state == Environment.MEDIA_MOUNTED &&
                //必须为可拔出的卡
                volume.isRemovable
            ) {
                val description = volume.getDescription(context)
                SDCardInfo(
                    path = path.absolutePath,
                    description = description
                )
            } else null
        }
    }.onFailure { e ->
        Logger.warning(TAG, "Failed to get external SD Card paths.", e)
    }.getOrNull()
}

data class SDCardInfo(
    val path: String,
    val description: String?,
    val isSDCard: Boolean = true
)