/*
 * Provenance: ZyNova （原创新增）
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
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.utils.logging.Logger

private const val TAG = "RendererDeviceProfile"

/**
 * 设备能力的纯数据快照，供启动前渲染器解析（[RendererSelection]）做双门控。
 *
 * 约定：**探测不到一律记为「未知」，未知不拦人**——
 * 只有系统明确声明「没有 Vulkan」或明确报出低于要求的 GLES 版本时，
 * 才判定某个渲染器在本机跑不了。探测本身失败绝不能让启动崩溃。
 */
data class DeviceCapabilities(
    /**
     * 设备声明的 OpenGL ES 版本，编码同 `ConfigurationInfo.reqGlEsVersion`
     * （例如 GLES 3.2 = `0x00030002`）；`0` 表示未知。
     */
    val glEsVersionCode: Int = 0,
    /**
     * 系统是否声明支持 Vulkan 硬件：`true` 支持、`false` 明确不支持、
     * `null` 探测失败（未知，不拦人）。
     */
    val supportsVulkan: Boolean? = null,
    /**
     * Vulkan 硬件 API 版本，编码同 `VK_MAKE_VERSION`；`0` 表示未知。
     * 目前只用于日志诊断，不参与「能不能跑」的判定。
     */
    val vulkanApiVersion: Int = 0,
) {
    /** 设备 GLES 是否至少达到 [minGlEsVersionCode]；任一未知时返回 `true`（不拦人） */
    fun isGlEsAtLeast(minGlEsVersionCode: Int): Boolean {
        if (minGlEsVersionCode <= 0 || glEsVersionCode <= 0) return true
        return glEsVersionCode >= minGlEsVersionCode
    }

    /** 给日志用的一句话描述 */
    fun describe(): String {
        val gles = glEsVersionCode.takeIf { it > 0 }
            ?.let { "${it shr 16}.${it and 0xFFFF}" }
            ?: "unknown"
        val vulkan = when (supportsVulkan) {
            true -> if (vulkanApiVersion > 0) {
                "${vulkanApiVersion shr 22}.${(vulkanApiVersion shr 12) and 0x3FF}"
            } else "yes"
            false -> "no"
            null -> "unknown"
        }
        return "GLES=$gles, Vulkan=$vulkan"
    }
}

/**
 * 当前设备能力探测：只读系统声明（不创建 EGL/Vulkan 上下文），
 * 结果缓存一次；任何一步失败都降级为「未知」，绝不抛异常。
 *
 * 删除「自动」渲染器时旧的设备能力探测曾被一并删除，
 * 导致回退只看 Minecraft 版本、不看设备：GLES 3.2 以下的设备会被
 * 分到 MobileGlues、没有 Vulkan 的设备会被分到 Ironized Zink，
 * 点启动就崩。本文件恢复这道门控（不恢复自动评分/历史选择）。
 */
object RendererDeviceProfile {

    private val capabilities: DeviceCapabilities by lazy {
        runCatching { probe() }
            .onFailure { Logger.warning(TAG, "Failed to probe device capabilities", it) }
            .getOrDefault(DeviceCapabilities())
            .also { Logger.info(TAG, "Device capabilities: ${it.describe()}") }
    }

    fun capabilities(): DeviceCapabilities = capabilities

    private fun probe(): DeviceCapabilities {
        val glEsVersionCode = runCatching {
            val activityManager = GlobalContext
                .getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            activityManager?.deviceConfigurationInfo?.reqGlEsVersion ?: 0
        }.onFailure {
            Logger.warning(TAG, "Failed to read device OpenGL ES version", it)
        }.getOrDefault(0)

        val supportsVulkan: Boolean? = runCatching {
            GlobalContext.packageManager
                .hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION)
        }.onFailure {
            Logger.warning(TAG, "Failed to query Vulkan hardware feature", it)
        }.getOrNull()

        val vulkanApiVersion = if (supportsVulkan == true) {
            runCatching {
                GlobalContext.packageManager.systemAvailableFeatures
                    ?.firstOrNull { it.name == PackageManager.FEATURE_VULKAN_HARDWARE_VERSION }
                    ?.version ?: 0
            }.getOrDefault(0)
        } else 0

        return DeviceCapabilities(
            glEsVersionCode = glEsVersionCode,
            supportsVulkan = supportsVulkan,
            vulkanApiVersion = vulkanApiVersion,
        )
    }
}
