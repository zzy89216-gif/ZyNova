/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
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
 */

package com.movtery.zalithlauncher.game.renderer

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.utils.logging.Logger

private const val TAG = "RendererDeviceProfile"

/**
 * 设备能力的**纯数据快照**，供 [RendererSelector] 打分使用。
 *
 * 单独定义一个 data class 的原因：打分逻辑（[RendererSelector.scoreOf]）不应该直接读系统 API，
 * 否则既没法单测，也容易在「读不到值」时抛异常把渲染器选择搞崩。
 * 这里只负责描述「已知的设备事实」，具体怎么折算成分数由选择器决定。
 *
 * 约定：**所有「读不到」都用 0 / false 表示「未知」**，
 * 打分时「未知」既不能当作「不支持」，也不能当作「支持」，见各字段注释。
 */
data class DeviceCapabilities(
    /**
     * 设备声明的 OpenGL ES 版本，编码方式同 `ConfigurationInfo.reqGlEsVersion`
     * （例如 OpenGL ES 3.2 = `0x00030002`）；`0` 表示读取失败 / 未知。
     */
    val glEsVersionCode: Int = 0,
    /** 系统是否声明支持 Vulkan 硬件；`false` 也可能是探测失败，不一定是真的没有 */
    val supportsVulkan: Boolean = false,
    /**
     * Vulkan 硬件 API 版本，编码同 `VK_MAKE_VERSION`（major << 22 | minor << 12 | patch）；
     * `0` 表示没有 Vulkan 或读不到版本。
     */
    val vulkanApiVersion: Int = 0,
    /** 系统是否把本机判定为低内存设备（`ActivityManager.isLowRamDevice`）；`false` 也可能是读不到 */
    val isLowRamDevice: Boolean = false,
) {
    /** 设备是否至少有指定版本的 OpenGL ES；版本未知时返回 `true`（未知不拦人） */
    fun isGlEsAtLeast(major: Int, minor: Int): Boolean {
        if (glEsVersionCode <= 0) return true
        return glEsVersionCode >= (major shl 16) + minor
    }

    /** Vulkan API 版本是否已知 */
    val isVulkanApiKnown: Boolean get() = vulkanApiVersion > 0

    /** 给日志 / 诊断用的一句话描述 */
    fun describe(): String {
        val gles = glEsVersionCode.takeIf { it > 0 }
            ?.let { "${it shr 16}.${it and 0xFFFF}" }
            ?: "unknown"
        val vulkan = when {
            !supportsVulkan -> "none/unknown"
            vulkanApiVersion > 0 -> "${vulkanApiVersion shr 22}.${(vulkanApiVersion shr 12) and 0x3FF}"
            else -> "unknown"
        }
        return "GLES=$gles, Vulkan=$vulkan, lowRam=$isLowRamDevice"
    }
}

/**
 * 「自动」渲染器用来判断**设备能不能跑某个渲染器**的能力快照。
 *
 * 只回答兼容性问题（OpenGL ES 版本 / Vulkan 支持 / 是否低内存设备），
 * 不回答「哪个更快」—— 排序由 [RendererSelector] 的能力评分负责。
 *
 * 几条约定：
 * - 结果只探测一次并缓存（渲染器选择很频繁，没必要每次启动都问系统）；
 * - **探测失败一律当作「未知」**：读不到 GLES 版本时不能把玩家挡在渲染器外面，
 *   宁可回到通用兜底，也不能因为一次系统 API 失败导致没有渲染器可选。
 */
object RendererDeviceProfile {
    /** 只读的 ActivityManager，拿不到就返回 null（后续都按「未知」处理） */
    private val activityManager: ActivityManager? by lazy {
        runCatching {
            GlobalContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        }.onFailure {
            Logger.warning(TAG, "Failed to get ActivityManager", it)
        }.getOrNull()
    }

    /**
     * 设备声明的 OpenGL ES 版本，编码方式同 `ConfigurationInfo.reqGlEsVersion`
     * （例如 OpenGL ES 3.2 = `0x00030002`）；`0` 表示读取失败。
     */
    val glEsVersionCode: Int by lazy {
        runCatching {
            activityManager?.deviceConfigurationInfo?.reqGlEsVersion ?: 0
        }.onFailure {
            Logger.warning(TAG, "Failed to read device OpenGL ES version", it)
        }.getOrDefault(0)
    }

    /**
     * 系统是否声明支持 Vulkan 硬件。
     *
     * Zink 系渲染器（Ironized Zink 等）底层走 Vulkan，没有这份能力就只能选别的。
     */
    val supportsVulkan: Boolean by lazy {
        runCatching {
            GlobalContext.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION)
        }.onFailure {
            Logger.warning(TAG, "Failed to query Vulkan hardware feature", it)
        }.getOrDefault(false)
    }

    /**
     * Vulkan 硬件 API 版本（编码同 `VK_MAKE_VERSION`）；`0` = 没有 Vulkan 或读不到。
     *
     * 为什么要读**版本**而不只是布尔值：Vulkan 1.0 的驱动（尤其是早期 Mali / Adreno）
     * 跑 Zink 时更容易出现驱动缺陷，而 1.1+ 的验证更充分。版本只作为小幅加减分，
     * 不参与「能不能跑」的判断（那由 [supportsVulkan] 负责）。
     */
    val vulkanApiVersion: Int by lazy {
        runCatching {
            GlobalContext.packageManager.systemAvailableFeatures
                ?.firstOrNull { it.name == PackageManager.FEATURE_VULKAN_HARDWARE_VERSION }
                ?.version ?: 0
        }.onFailure {
            Logger.warning(TAG, "Failed to query Vulkan hardware version", it)
        }.getOrDefault(0)
    }

    /**
     * 系统是否把本机判定为低内存设备。
     *
     * 只用于打分修正：Zink 需要额外的着色器缓存 / Vulkan 内存，低内存设备上更容易卡顿，
     * 而 GL4ES 体积小、开销低，相对更合适。读不到时按「不是低内存」处理（不加不减）。
     */
    val isLowRamDevice: Boolean by lazy {
        runCatching {
            activityManager?.isLowRamDevice ?: false
        }.onFailure {
            Logger.warning(TAG, "Failed to query low RAM flag", it)
        }.getOrDefault(false)
    }

    /** 设备是否至少有指定版本的 OpenGL ES；探测不到版本时返回 `true`（见类注释：未知不拦人） */
    fun isGlEsAtLeast(major: Int, minor: Int): Boolean {
        val code = glEsVersionCode
        if (code <= 0) return true
        return code >= (major shl 16) + minor
    }

    /** 设备主 ABI（部分渲染器只带 arm64 原生库，[RendererInterface.isAvailableOnDevice] 已经拦过一次） */
    val primaryAbi: String? = Build.SUPPORTED_ABIS.firstOrNull()

    /**
     * 生成一份当前设备的能力快照，交给 [RendererSelector] 打分。
     *
     * 所有字段都来自上面的缓存探测，调用本身不会触碰系统 API，也不会抛异常。
     */
    fun capabilities(): DeviceCapabilities = DeviceCapabilities(
        glEsVersionCode = glEsVersionCode,
        supportsVulkan = supportsVulkan,
        vulkanApiVersion = vulkanApiVersion,
        isLowRamDevice = isLowRamDevice,
    )

    /**
     * 「启动结果历史」用的设备标识：机型 + 硬件代号 + Android 大版本。
     *
     * 为什么用这三项而不是 Build.FINGERPRINT：指纹每次系统更新（甚至安全补丁）都会变，
     * 一变历史记录就全部失配、等于白学；机型 + 硬件 + Android 大版本在同一个人的
     * 使用周期内基本稳定，又足以把「换手机 / 大版本升级」区分开。
     *
     * 输出里用 `|` 分隔，因此先把字段里的 `|` 换成 `/`，避免拼接后无法反向解析。
     */
    fun deviceKey(): String {
        val model = runCatching { "${Build.MANUFACTURER} ${Build.MODEL}" }
            .getOrDefault("unknown")
            .replace('|', '/')
        val hardware = runCatching { Build.HARDWARE }
            .getOrDefault("unknown")
            .replace('|', '/')
        val androidMajor = runCatching {
            Build.VERSION.RELEASE.substringBefore('.').takeWhile { it.isDigit() }
        }.getOrDefault("").ifEmpty {
            //极少数定制系统 RELEASE 不是数字开头（如 "S"），退回 SDK_INT 便于区分
            "sdk${Build.VERSION.SDK_INT}"
        }
        return "$model|$hardware|android$androidMajor"
    }

    /** 给日志 / 诊断用的一句话设备快照 */
    fun describe(): String = "${capabilities().describe()}, ABI=${primaryAbi ?: "unknown"}"
}
