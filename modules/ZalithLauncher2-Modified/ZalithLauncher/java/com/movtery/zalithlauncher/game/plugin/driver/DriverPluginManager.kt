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

package com.movtery.zalithlauncher.game.plugin.driver

import android.content.Context
import android.content.pm.ApplicationInfo
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.plugin.ApkPlugin
import com.movtery.zalithlauncher.game.plugin.ApkPluginManager
import com.movtery.zalithlauncher.game.plugin.cacheAppIcon
import com.movtery.zalithlauncher.setting.AllSettings

/**
 * FCL 驱动器插件
 * [FCL DriverPlugin.kt](https://github.com/FCL-Team/FoldCraftLauncher/blob/main/FCLauncher/src/main/java/com/tungsten/fclauncher/plugins/DriverPlugin.kt)
 */
object DriverPluginManager: ApkPluginManager() {
    private val driverList: MutableList<Driver> = mutableListOf()

    /**
     * 驱动列表永不为空：插件尚未加载（或加载失败）时回退到
     * 内置 Turnip 占位项，避免设置页列表卡因空列表崩溃
     * （ListSettingsCard 要求 items 非空，驱动卡现已常显）。
     */
    fun getDriverList(): List<Driver> =
        driverList.toList().ifEmpty { listOf(fallbackDriver()) }

    fun getDriver(driverId: String?): Driver =
        //标识符比较空安全：配置/插件给出的 id 可能为 null，绝不 .equals 空指针崩启动
        driverList.find { java.util.Objects.equals(it.id, driverId) }
            ?: driverList.firstOrNull()
            ?: fallbackDriver()

    private fun fallbackDriver(): Driver = Driver(
        id = AllSettings.vulkanDriver.defaultValue,
        appName = "",
        appVersion = "",
        name = "Turnip 24.3.4",
        path = "",
        isLauncher = true
    )

    /**
     * 初始化驱动器
     */
    fun initDriver(context: Context) {
        driverList.clear()
        val applicationInfo = context.applicationInfo
        driverList.add(
            Driver(
                id = AllSettings.vulkanDriver.defaultValue,
                appName = "",
                appVersion = "",
                name = "Turnip 24.3.4",
                path = applicationInfo.nativeLibraryDir,
                isLauncher = true
            )
        )
        //内置 PanVK（Mali，JimVulkan r11 / Mesa 27.0.0-devel，Android 12+）与
        //PurpleVK（Adreno，T-31v2 / Mesa 27.0.0-devel，Android 11+）：
        //仅 arm64 随包，低系统版本不注册，避免选了加载不了；
        //GPU 家族不匹配时原生侧回落系统驱动（见 DriverGpu）。
        val isArm64 = android.os.Build.SUPPORTED_ABIS.any { it.equals("arm64-v8a", ignoreCase = true) }
        if (isArm64 && android.os.Build.VERSION.SDK_INT >= 31) {
            driverList.add(
                Driver(
                    id = "builtin panvk",
                    appName = "",
                    appVersion = "",
                    name = "PanVK r11 (Mali)",
                    summary = context.getString(R.string.settings_renderer_driver_panvk_summary),
                    path = applicationInfo.nativeLibraryDir,
                    isLauncher = true,
                    lib = "libvulkan_panfrost.so",
                    gpu = DriverGpu.MALI
                )
            )
        }
        if (isArm64 && android.os.Build.VERSION.SDK_INT >= 30) {
            driverList.add(
                Driver(
                    id = "builtin purplevk",
                    appName = "",
                    appVersion = "",
                    name = "PurpleVK T-31v2 (Adreno)",
                    summary = context.getString(R.string.settings_renderer_driver_purplevk_summary),
                    path = applicationInfo.nativeLibraryDir,
                    isLauncher = true,
                    lib = "libvulkan_purple.so",
                    gpu = DriverGpu.ADRENO
                )
            )
        }
    }

    /**
     * 通用 FCL 插件
     */
    override fun parseApkPlugin(
        context: Context,
        info: ApplicationInfo,
        loaded: (ApkPlugin) -> Unit
    ) {
        if (info.flags and ApplicationInfo.FLAG_SYSTEM == 0) {
            val metaData = info.metaData ?: return
            if (metaData.getBoolean("fclPlugin", false)) {
                val driver = metaData.getString("driver") ?: return
                val nativeLibraryDir = info.nativeLibraryDir

                val packageManager = context.packageManager
                val packageName = info.packageName
                val appName = info.loadLabel(packageManager).toString()
                val appVersion = packageManager.getPackageInfo(packageName, 0).versionName ?: ""

                // PanVK 等自定义驱动插件可声明自己的驱动库与适配 GPU 家族，
                // 未声明时保持旧口径：Turnip 库 + Adreno（同步上游 d15fbaaca）
                //driver_lib 只许单个 .so 文件名：带路径分隔符/.. 的声明
                //会让原生侧越出插件 native 目录加载任意库，一律回退默认库
                val lib = metaData.getString("driver_lib")
                    ?.trim()
                    ?.takeIf {
                        it.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]*\\.so")) &&
                            ".." !in it
                    }
                    ?: DEFAULT_DRIVER_LIB
                val gpu = DriverGpu.fromMeta(metaData.getString("driver_gpu"))

                val plugin = Driver(
                    id = packageName,
                    appName = appName,
                    appVersion = appVersion,
                    name = driver,
                    summary = context.getString(R.string.settings_renderer_from_plugins, appName),
                    path = nativeLibraryDir,
                    isLauncher = false,
                    lib = lib,
                    gpu = gpu,
                )

                driverList.add(plugin)

                runCatching {
                    cacheAppIcon(context, info)
                    loaded(plugin)
                }
            }
        }
    }
}