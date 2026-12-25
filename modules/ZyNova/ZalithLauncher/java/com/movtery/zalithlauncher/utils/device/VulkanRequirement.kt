/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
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

package com.movtery.zalithlauncher.utils.device

/**
 * Minecraft 对 Vulkan 的能力要求档案
 *
 * 把「Minecraft 需要什么」与「怎样检测」分开：
 * Minecraft 更新渲染要求时，只需要新增或调整档案，
 * 不需要改动 Vulkan 检测逻辑本身。
 *
 * @param minecraftVersion 该要求对应的 Minecraft 版本标识（档案键，写入检测缓存）
 * @param minApiMajor 最低 Vulkan API 主版本
 * @param minApiMinor 最低 Vulkan API 次版本
 * @param requiredExtensions 必要的 Vulkan 扩展
 * @param requiredFeatures 必要的 Vulkan 功能
 */
data class VulkanRequirement(
    val minecraftVersion: String,
    val minApiMajor: Int,
    val minApiMinor: Int,
    val requiredExtensions: List<String>,
    val requiredFeatures: List<String>
) {
    /** 最低 API 版本字符串，例如 1.2 */
    val minApiVersionString: String get() = "$minApiMajor.$minApiMinor"
}

/**
 * Minecraft 各版本的 Vulkan 要求
 *
 * 判断依据始终是设备**实际枚举出来的** Vulkan 能力，
 * 而不是设备在 PackageManager 中声明的 Vulkan 支持情况。
 *
 * 档案口径同步自上游 ZalithLauncher2 的 VulkanDependency 依赖表
 * （94d72191d 更新 26.4-snapshot-1 检测、9794b9c78 检测器版本号）：
 * - `VK_KHR_dynamic_rendering` / `VK_KHR_push_descriptor` 扩展与
 *   `dynamicRendering` 功能仅 26.2–26.3 需要，26.4 起不再要求；
 * - `fillModeNonSolid` 仅 26.2 必需，26.3 起可选；
 * - `drawIndirectFirstInstance` 自 26.3 起必需。
 */
object VulkanRequirements {
    /**
     * 当前 Vulkan 检测器版本。要求档案或检测口径变化时递增，
     * 旧版本写下的检测缓存据此失效并重新检测（同步上游 9794b9c78）。
     */
    const val VULKAN_REQUIREMENTS_VERSION = 1

    /** 首个提供 Vulkan 后端的 Minecraft 版本 */
    const val MIN_MC_VERSION = "26.2"

    private val BASE_EXTENSIONS = listOf(
        "VK_KHR_synchronization2",
        "VK_EXT_vertex_attribute_divisor",
        "VK_KHR_swapchain"
    )

    private val BASE_FEATURES = listOf(
        "multiDrawIndirect",
        "samplerAnisotropy",
        "shaderDrawParameters",
        "timelineSemaphore",
        "hostQueryReset",
        "synchronization2",
        "vertexAttributeInstanceRateDivisor"
    )

    /** Minecraft 26.2 的 Vulkan 要求 */
    val MC_26_2 = VulkanRequirement(
        minecraftVersion = "26.2",
        minApiMajor = 1,
        minApiMinor = 2,
        requiredExtensions = listOf(
            "VK_KHR_dynamic_rendering",
            "VK_KHR_push_descriptor"
        ) + BASE_EXTENSIONS,
        requiredFeatures = BASE_FEATURES + listOf(
            "fillModeNonSolid",
            "dynamicRendering"
        )
    )

    /** Minecraft 26.3 的 Vulkan 要求 */
    val MC_26_3 = VulkanRequirement(
        minecraftVersion = "26.3",
        minApiMajor = 1,
        minApiMinor = 2,
        requiredExtensions = listOf(
            "VK_KHR_dynamic_rendering",
            "VK_KHR_push_descriptor"
        ) + BASE_EXTENSIONS,
        requiredFeatures = BASE_FEATURES + listOf(
            "drawIndirectFirstInstance",
            "dynamicRendering"
        )
    )

    /**
     * Minecraft 26.4 Snapshot 1 起的 Vulkan 要求
     *
     * 26.4 起不再要求 dynamic rendering / push descriptor，
     * 档案适用于 26.4 及之后版本，直到上游再次调整依赖表。
     */
    val MC_26_4_SNAPSHOT_1 = VulkanRequirement(
        minecraftVersion = "26.4",
        minApiMajor = 1,
        minApiMinor = 2,
        requiredExtensions = BASE_EXTENSIONS,
        requiredFeatures = BASE_FEATURES + listOf(
            "drawIndirectFirstInstance"
        )
    )

    /** 当前 Minecraft 的 Vulkan 要求（无法识别版本时的默认档案） */
    val CURRENT: VulkanRequirement get() = MC_26_4_SNAPSHOT_1

    /**
     * 按 Minecraft 版本挑选要求档案。
     *
     * 快照 / pre / rc 先归一化到目标正式版本（如 `26.4-snapshot-1` → `26.4`）；
     * 低于首个 Vulkan 后端版本或无法识别时返回 [CURRENT]，
     * 避免用过宽松的档案放行实际跑不了的设备。
     */
    fun forMcVersion(mcVersion: String?): VulkanRequirement {
        val normalized = mcVersion?.let(::normalizeMcVersionForVulkan) ?: return CURRENT
        val parts = normalized.split('.').map { it.toIntOrNull() ?: return CURRENT }
        if (parts.size < 2) return CURRENT
        val major = parts[0]
        val minor = parts[1]
        return when {
            major > 26 || (major == 26 && minor >= 4) -> MC_26_4_SNAPSHOT_1
            major == 26 && minor == 3 -> MC_26_3
            major == 26 && minor == 2 -> MC_26_2
            else -> CURRENT
        }
    }
}

/** 快照、pre、rc 版本的编号后缀 */
private val PRERELEASE_SUFFIX = Regex("^(.+)-(?:snapshot|pre|rc)-\\d+$")

/**
 * 将快照、pre、rc 版本归一化为对应的目标正式版本
 */
fun normalizeMcVersionForVulkan(mcVersion: String): String {
    return PRERELEASE_SUFFIX.find(mcVersion.trim())?.groupValues?.get(1) ?: mcVersion.trim()
}
