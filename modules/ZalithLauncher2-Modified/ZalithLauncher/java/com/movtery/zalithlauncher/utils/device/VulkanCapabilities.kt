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

package com.movtery.zalithlauncher.utils.device

import androidx.annotation.Keep
import com.movtery.zalithlauncher.game.plugin.driver.Driver
import com.movtery.zalithlauncher.utils.logging.Logger
import org.apache.commons.io.FileUtils
import java.io.File

private const val TAG = "VulkanCapabilities"

/**
 * 设备实际枚举出来的 Vulkan 能力
 *
 * 注意：构造器签名由 native 层反射调用，不能修改参数列表。
 */
@Keep
data class VulkanCapabilities(
    val apiVersionMajor: Int,
    val apiVersionMinor: Int,
    val apiVersionPatch: Int,
    val extensions: List<String>,
    val features: Map<String, Boolean>,
    /** 本次枚举是否实际来自所选自定义驱动（false 表示已回落系统驱动） */
    val usedCustomDriver: Boolean = false
) {
    /** Vulkan 版本字符串 */
    val versionString: String
        get() = "$apiVersionMajor.$apiVersionMinor.$apiVersionPatch"

    /**
     * 在指定要求档案下，Vulkan 版本是否达标
     */
    fun isVersionSupportedFor(requirement: VulkanRequirement): Boolean =
        apiVersionMajor > requirement.minApiMajor ||
            (apiVersionMajor == requirement.minApiMajor && apiVersionMinor >= requirement.minApiMinor)

    /**
     * 在指定要求档案下缺失的必要扩展
     */
    fun missingExtensionsFor(requirement: VulkanRequirement): List<String> =
        requirement.requiredExtensions.filter { it !in extensions }

    /**
     * 在指定要求档案下缺失的必要功能
     */
    fun missingFeaturesFor(requirement: VulkanRequirement): List<String> =
        requirement.requiredFeatures.filter { features[it] != true }

    /**
     * 是否满足指定要求档案
     */
    fun isAllSupportedFor(requirement: VulkanRequirement): Boolean =
        isVersionSupportedFor(requirement) &&
            missingExtensionsFor(requirement).isEmpty() &&
            missingFeaturesFor(requirement).isEmpty()

    // ===== 以下为使用当前要求档案的便捷属性 =====

    /** 检查 Vulkan 版本是否满足当前要求 */
    val isVersionSupported: Boolean
        get() = isVersionSupportedFor(VulkanRequirements.CURRENT)

    /** 返回设备缺失的必要扩展 */
    val missingExtensions: List<String>
        get() = missingExtensionsFor(VulkanRequirements.CURRENT)

    /** 返回设备不支持的必要功能 */
    val missingFeatures: List<String>
        get() = missingFeaturesFor(VulkanRequirements.CURRENT)

    /** 设备是否满足当前所有要求 */
    val isAllSupported: Boolean
        get() = isAllSupportedFor(VulkanRequirements.CURRENT)

    companion object {
        /** 当前要求的必要扩展 */
        val REQUIRED_EXTENSIONS: List<String>
            get() = VulkanRequirements.CURRENT.requiredExtensions

        /** 当前要求的必要功能 */
        val REQUIRED_FEATURES: List<String>
            get() = VulkanRequirements.CURRENT.requiredFeatures
    }
}

@Keep
fun interface VulkanLogCallback {
    fun log(level: String, message: String)
}

/**
 * Vulkan 检测器
 *
 * 检测结果明确区分「可用 / 不可用 / 检测失败」三种状态，
 * 并且给出失败的具体原因，而不是笼统地返回"不支持"。
 */
@Keep
object VulkanChecker {
    /** 原生检测库是否加载成功；失败时检测直接降级为 Failed，绝不崩 */
    @Volatile
    private var nativeAvailable: Boolean = false

    init {
        try {
            System.loadLibrary("vulkan_check")
            nativeAvailable = true
            nativeSetLogCallback { level, msg ->
                when (level) {
                    "INFO" -> Logger.info(TAG, msg)
                    "WARN" -> Logger.warning(TAG, msg)
                    "ERROR" -> Logger.error(TAG, msg)
                    else -> Logger.debug(TAG, msg)
                }
            }
        } catch (th: Throwable) {
            nativeAvailable = false
            Logger.error(TAG, "Failed to load vulkan_check library", th)
        }
    }

    /**
     * 检测设备的 Vulkan 能力
     *
     * @param useCustomDriver 是否经 [driver] 声明的自定义驱动检测
     *   （内置 Turnip / 插件驱动，如 PanVK；同步上游 d15fbaaca）
     * @param driver 所选驱动，[useCustomDriver] 为 true 时必填
     * @param cacheDir 驱动补丁文件等操作使用的临时目录
     * @param requirement 本次检测对应的 Minecraft Vulkan 要求档案
     */
    fun checkCapabilities(
        useCustomDriver: Boolean,
        driver: Driver?,
        cacheDir: File?,
        requirement: VulkanRequirement = VulkanRequirements.CURRENT
    ): VulkanCheckResult {
        //驱动路径为空/库文件不存在时不走自定义驱动检测，直接按系统驱动降级，
        //避免原生侧先做 GPU 探测再失败（甚至在坏驱动里崩）
        val driverUsable = driver != null && driver.path.isNotBlank() &&
                java.io.File(driver.path, driver.lib).isFile
        val customDriver = useCustomDriver && driverUsable
        if (useCustomDriver && !driverUsable) {
            Logger.warning(TAG, "Custom Vulkan driver unavailable, checking system driver instead")
        }
        val driverName = driver?.name?.takeIf { customDriver }
        val deviceInfo = runCatching {
            VulkanDeviceInfo.collect(driver?.path?.takeIf { customDriver })
        }.getOrElse { th ->
            Logger.warning(TAG, "Failed to collect Vulkan device info", th)
            VulkanDeviceInfo.collect(null)
        }

        if (!nativeAvailable) {
            return VulkanCheckResult.Failed(
                message = "Vulkan checker native library unavailable",
                deviceInfo = deviceInfo,
                useCustomDriver = customDriver,
                driverName = driverName
            )
        }
        return try {
            // 原生侧把该目录作为驱动补丁文件的输出目录，不存在时 dlopen 补丁会直接失败
            cacheDir?.mkdirs()
            val caps = nativeCheckVulkan(
                useCustomDriver = customDriver,
                nativeDir = driver?.path?.takeIf { customDriver },
                driverLib = driver?.lib?.takeIf { customDriver },
                driverGpu = driver?.gpu?.id?.takeIf { customDriver },
                cacheDir = cacheDir?.absolutePath,
            )

            if (caps == null) {
                //检测顺利完成，但没能拿到可用的 Vulkan 设备
                Logger.warning(TAG, "No usable Vulkan device found (custom driver: $customDriver)")
                VulkanCheckResult.Unavailable(
                    capabilities = null,
                    issues = listOf(
                        if (customDriver) VulkanIssue.DRIVER_ABNORMAL else VulkanIssue.NO_VULKAN_DEVICE
                    ),
                    missingExtensions = requirement.requiredExtensions,
                    missingFeatures = requirement.requiredFeatures,
                    requiredApiVersion = requirement.minApiVersionString,
                    deviceInfo = deviceInfo,
                    useCustomDriver = customDriver,
                    driverName = driverName
                )
            } else {
                logCapabilities(caps, requirement)

                val issues = buildList {
                    if (!caps.isVersionSupportedFor(requirement)) add(VulkanIssue.API_VERSION_TOO_LOW)
                    if (caps.missingExtensionsFor(requirement).isNotEmpty()) add(VulkanIssue.MISSING_EXTENSIONS)
                    if (caps.missingFeaturesFor(requirement).isNotEmpty()) add(VulkanIssue.MISSING_FEATURES)
                }

                if (issues.isEmpty()) {
                    VulkanCheckResult.Available(
                        capabilities = caps,
                        deviceInfo = deviceInfo,
                        useCustomDriver = customDriver,
                        driverName = driverName
                    )
                } else {
                    VulkanCheckResult.Unavailable(
                        capabilities = caps,
                        issues = issues,
                        missingExtensions = caps.missingExtensionsFor(requirement),
                        missingFeatures = caps.missingFeaturesFor(requirement),
                        requiredApiVersion = requirement.minApiVersionString,
                        deviceInfo = deviceInfo,
                        useCustomDriver = customDriver,
                        driverName = driverName
                    )
                }
            }
        } catch (e: UnsatisfiedLinkError) {
            //检测库本身不可用：无法得出任何结论
            Logger.error(TAG, "Native library or method not found", e)
            VulkanCheckResult.Failed(
                message = e.message ?: e::class.qualifiedName,
                deviceInfo = deviceInfo,
                useCustomDriver = customDriver,
                driverName = driverName
            )
        } catch (th: Throwable) {
            //检测失败一律降级为 Failed（不写缓存、不拦启动），绝不把异常抛给启动链路
            Logger.error(TAG, "Native check failed", th)
            val e = th
            VulkanCheckResult.Failed(
                message = e.message ?: e::class.qualifiedName,
                deviceInfo = deviceInfo,
                useCustomDriver = customDriver,
                driverName = driverName
            )
        } finally {
            FileUtils.deleteQuietly(cacheDir)
        }
    }

    /**
     * 输出检测日志，便于排查设备兼容问题
     */
    private fun logCapabilities(caps: VulkanCapabilities, requirement: VulkanRequirement) {
        Logger.info(TAG, "Target Minecraft: ${requirement.minecraftVersion}")
        Logger.info(TAG, "Vulkan version: ${caps.versionString}")
        Logger.info(TAG, "Version >= ${requirement.minApiVersionString}: ${caps.isVersionSupportedFor(requirement)}")
        if (caps.missingExtensionsFor(requirement).isNotEmpty()) {
            Logger.warning(TAG, "Missing required extensions: ${caps.missingExtensionsFor(requirement)}")
        }
        if (caps.missingFeaturesFor(requirement).isNotEmpty()) {
            Logger.warning(TAG, "Missing required features: ${caps.missingFeaturesFor(requirement)}")
        }
        Logger.info(TAG, "All requirements satisfied: ${caps.isAllSupportedFor(requirement)}")
    }

    @Keep
    @JvmStatic
    private external fun nativeSetLogCallback(callback: VulkanLogCallback)

    @Keep
    @JvmStatic
    private external fun nativeCheckVulkan(
        useCustomDriver: Boolean,
        nativeDir: String?,
        driverLib: String?,
        driverGpu: String?,
        cacheDir: String?
    ): VulkanCapabilities?
}
