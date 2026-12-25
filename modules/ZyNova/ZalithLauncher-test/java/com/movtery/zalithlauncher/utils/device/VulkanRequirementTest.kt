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

package com.movtery.zalithlauncher.utils.device

import com.movtery.zalithlauncher.game.plugin.driver.DriverGpu
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * Vulkan 要求档案纯逻辑单测：按 Minecraft 版本分档
 * （同步上游 94d72191d / 9794b9c78 的依赖口径）与驱动 GPU 家族解析
 * （同步上游 d15fbaaca）。
 */
class VulkanRequirementTest {

    @Test
    fun profileSelectionByMcVersion() {
        assertEquals(VulkanRequirements.MC_26_2, VulkanRequirements.forMcVersion("26.2"))
        assertEquals(VulkanRequirements.MC_26_3, VulkanRequirements.forMcVersion("26.3"))
        assertEquals(
            VulkanRequirements.MC_26_4_SNAPSHOT_1,
            VulkanRequirements.forMcVersion("26.4")
        )
        assertEquals(
            VulkanRequirements.MC_26_4_SNAPSHOT_1,
            VulkanRequirements.forMcVersion("26.5")
        )
        assertEquals(
            VulkanRequirements.MC_26_4_SNAPSHOT_1,
            VulkanRequirements.forMcVersion("27.1")
        )
    }

    @Test
    fun prereleaseVersionsNormalizeToTargetProfile() {
        assertEquals(
            VulkanRequirements.MC_26_4_SNAPSHOT_1,
            VulkanRequirements.forMcVersion("26.4-snapshot-1")
        )
        assertEquals(VulkanRequirements.MC_26_3, VulkanRequirements.forMcVersion("26.3-pre-2"))
        assertEquals(VulkanRequirements.MC_26_2, VulkanRequirements.forMcVersion("26.2-rc-1"))
        assertEquals("26.4", normalizeMcVersionForVulkan("26.4-snapshot-1"))
        assertEquals("26.4", normalizeMcVersionForVulkan(" 26.4 "))
    }

    @Test
    fun unknownOrOldVersionsFallBackToCurrentProfile() {
        assertEquals(VulkanRequirements.CURRENT, VulkanRequirements.forMcVersion(null))
        assertEquals(VulkanRequirements.CURRENT, VulkanRequirements.forMcVersion(""))
        assertEquals(VulkanRequirements.CURRENT, VulkanRequirements.forMcVersion("1.21.4"))
        assertEquals(VulkanRequirements.CURRENT, VulkanRequirements.forMcVersion("26.1"))
        assertEquals(VulkanRequirements.CURRENT, VulkanRequirements.forMcVersion("not-a-version"))
    }

    @Test
    fun dynamicRenderingOnlyRequiredBefore26_4() {
        for (profile in listOf(VulkanRequirements.MC_26_2, VulkanRequirements.MC_26_3)) {
            assertTrue("VK_KHR_dynamic_rendering" in profile.requiredExtensions)
            assertTrue("VK_KHR_push_descriptor" in profile.requiredExtensions)
            assertTrue("dynamicRendering" in profile.requiredFeatures)
        }
        val current = VulkanRequirements.MC_26_4_SNAPSHOT_1
        assertFalse("VK_KHR_dynamic_rendering" in current.requiredExtensions)
        assertFalse("VK_KHR_push_descriptor" in current.requiredExtensions)
        assertFalse("dynamicRendering" in current.requiredFeatures)
    }

    @Test
    fun fillModeAndDrawIndirectFirstInstanceBoundaries() {
        assertTrue("fillModeNonSolid" in VulkanRequirements.MC_26_2.requiredFeatures)
        assertFalse("fillModeNonSolid" in VulkanRequirements.MC_26_3.requiredFeatures)
        assertFalse("fillModeNonSolid" in VulkanRequirements.MC_26_4_SNAPSHOT_1.requiredFeatures)

        assertFalse(
            "drawIndirectFirstInstance" in VulkanRequirements.MC_26_2.requiredFeatures
        )
        assertTrue("drawIndirectFirstInstance" in VulkanRequirements.MC_26_3.requiredFeatures)
        assertTrue(
            "drawIndirectFirstInstance" in
                VulkanRequirements.MC_26_4_SNAPSHOT_1.requiredFeatures
        )
    }

    @Test
    fun baseRequirementsPresentInEveryProfile() {
        val profiles = listOf(
            VulkanRequirements.MC_26_2,
            VulkanRequirements.MC_26_3,
            VulkanRequirements.MC_26_4_SNAPSHOT_1
        )
        for (profile in profiles) {
            assertEquals(1, profile.minApiMajor)
            assertEquals(2, profile.minApiMinor)
            assertTrue("VK_KHR_swapchain" in profile.requiredExtensions)
            assertTrue("VK_KHR_synchronization2" in profile.requiredExtensions)
            assertTrue("timelineSemaphore" in profile.requiredFeatures)
            assertTrue("vertexAttributeInstanceRateDivisor" in profile.requiredFeatures)
        }
    }

    @Test
    fun driverGpuFromMeta() {
        assertEquals(DriverGpu.MALI, DriverGpu.fromMeta("mali"))
        assertEquals(DriverGpu.MALI, DriverGpu.fromMeta(" Mali "))
        assertEquals(DriverGpu.ANY, DriverGpu.fromMeta("any"))
        assertEquals(DriverGpu.ADRENO, DriverGpu.fromMeta("adreno"))
        //未声明或无法识别时按 Adreno 处理，保持旧插件行为
        assertEquals(DriverGpu.ADRENO, DriverGpu.fromMeta(null))
        assertEquals(DriverGpu.ADRENO, DriverGpu.fromMeta(""))
        assertEquals(DriverGpu.ADRENO, DriverGpu.fromMeta("powervr"))
    }
}
