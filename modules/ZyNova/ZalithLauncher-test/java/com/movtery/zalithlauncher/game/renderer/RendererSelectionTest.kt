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

package com.movtery.zalithlauncher.game.renderer

import com.movtery.zalithlauncher.game.renderer.mobileglues.MOBILE_GLUES_UNIQUE_IDENTIFIER
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * 启动前渲染器双门控（版本兼容 + 设备能力）纯逻辑单测。
 *
 * 背景：点启动全崩——旧「自动」无条件迁 MobileGlues，而 MobileGlues
 * 对 Minecraft ≥ 26.3 已知必崩、低于 1.17 不支持、需要 GLES 3.2+；
 * Ironized Zink 需要 Vulkan。回退必须同时看版本与设备能力。
 *
 * 依赖 GameVersionNumber 静态初始化读 classpath 的
 * `/assets/game/versions.txt`（测试资源里有副本，同 VersionCompareTest）。
 */
class RendererSelectionTest {

    private val mobileGlues = RendererSelection.Candidate(
        identifier = MOBILE_GLUES_UNIQUE_IDENTIFIER,
        minMCVersion = "1.17",
        minGlEsVersionCode = (3 shl 16) or 2,
    )
    private val ironized = RendererSelection.Candidate(
        identifier = "ironized",
        requiresVulkan = true,
    )
    private val gl4es = RendererSelection.Candidate(
        identifier = "gl4es",
        maxMCVersion = "1.21.4",
        minGlEsVersionCode = (2 shl 16),
    )
    private val krypton = RendererSelection.Candidate(
        identifier = "krypton",
        maxMCVersion = "26.3-snapshot-3",
        minGlEsVersionCode = (3 shl 16),
    )
    private val ltw = RendererSelection.Candidate(
        identifier = "ltw",
        minMCVersion = "1.8",
        minGlEsVersionCode = (3 shl 16),
        isExperimental = true,
    )
    private val mobileGl = RendererSelection.Candidate(
        identifier = "mobilegl",
        requiresVulkan = true,
        isExperimental = true,
    )

    private val all = listOf(mobileGlues, ironized, gl4es, ltw, krypton, mobileGl)
    private val fallbackOrder = listOf(
        "krypton", "ironized", "gl4es", MOBILE_GLUES_UNIQUE_IDENTIFIER
    )

    private fun pick(
        preferred: String?,
        mcVersion: String?,
        capabilities: DeviceCapabilities,
        migrated: Boolean = false,
        candidates: List<RendererSelection.Candidate> = all,
    ): String? = RendererSelection.pick(
        preferredIdentifier = preferred,
        mcVersion = mcVersion,
        candidates = candidates,
        capabilities = capabilities,
        fallbackOrder = fallbackOrder,
        preferredIsMigratedDefault = migrated,
    )

    @Test
    fun mc2641WithVulkanNeverPicksMobileGlues() {
        val caps = DeviceCapabilities(
            glEsVersionCode = (3 shl 16) or 2,
            supportsVulkan = true,
        )
        assertEquals(
            "ironized",
            pick(MOBILE_GLUES_UNIQUE_IDENTIFIER, "26.4.1", caps, migrated = true)
        )
        //用户明确选了 MobileGlues 也一样：已知必崩必须回退
        assertEquals(
            "ironized",
            pick(MOBILE_GLUES_UNIQUE_IDENTIFIER, "26.4.1", caps)
        )
    }

    @Test
    fun mc2641WithoutVulkanFallsBackToExperimentalNotMobileGlues() {
        val caps = DeviceCapabilities(
            glEsVersionCode = (3 shl 16) or 2,
            supportsVulkan = false,
        )
        assertEquals(
            "ltw",
            pick(MOBILE_GLUES_UNIQUE_IDENTIFIER, "26.4.1", caps, migrated = true)
        )
    }

    @Test
    fun oldMcWithoutVulkanPicksGl4es() {
        val caps = DeviceCapabilities(
            glEsVersionCode = (2 shl 16),
            supportsVulkan = false,
        )
        assertEquals(
            "gl4es",
            pick(MOBILE_GLUES_UNIQUE_IDENTIFIER, "1.16.5", caps, migrated = true)
        )
    }

    @Test
    fun glesBelow32SkipsMobileGlues() {
        val caps = DeviceCapabilities(
            glEsVersionCode = (3 shl 16) or 1,
            supportsVulkan = true,
        )
        assertEquals(
            "krypton",
            pick(MOBILE_GLUES_UNIQUE_IDENTIFIER, "1.20.4", caps, migrated = true)
        )
    }

    @Test
    fun compatiblePreferredIsKept() {
        val caps = DeviceCapabilities(
            glEsVersionCode = (3 shl 16) or 2,
            supportsVulkan = true,
        )
        assertEquals(
            MOBILE_GLUES_UNIQUE_IDENTIFIER,
            pick(MOBILE_GLUES_UNIQUE_IDENTIFIER, "1.21.4", caps)
        )
    }

    @Test
    fun declaredUnsupportedPreferredIsKeptForWarningWhenOnlyExperimentalLeft() {
        val caps = DeviceCapabilities(
            glEsVersionCode = (3 shl 16) or 2,
            supportsVulkan = true,
        )
        //GL4ES 声明最高 1.21.4，1.21.5 只是声明区间外、未必跑不了：
        //保留用户选择交给启动前警告，不静默换实验性渲染器
        assertEquals(
            "gl4es",
            pick("gl4es", "1.21.5", caps, candidates = listOf(gl4es, ltw))
        )
    }

    @Test
    fun nullIdentifiersNeverCrash() {
        val caps = DeviceCapabilities(supportsVulkan = true)
        val withNull = listOf(
            RendererSelection.Candidate(identifier = null),
            RendererSelection.Candidate(identifier = ""),
            ironized,
        )
        assertEquals("ironized", pick(null, "26.4.1", caps, candidates = withNull))
        assertNull(pick(null, "26.4.1", caps, candidates = emptyList()))
    }

    @Test
    fun unknownDeviceCapabilitiesDoNotBlock() {
        //探测未知不拦人：GLES 未知 + Vulkan 未知时按版本层判定
        val caps = DeviceCapabilities()
        assertTrue(RendererSelection.isCompatible(mobileGlues, "1.21.4", caps))
        assertTrue(RendererSelection.isCompatible(ironized, "26.4.1", caps))
    }

    @Test
    fun normalizeMcVersionExtractsReleasePrefix() {
        assertEquals("26.4.1", RendererCompatibility.normalizeMcVersion("26.4.1"))
        assertEquals("1.21.4", RendererCompatibility.normalizeMcVersion("1.21.4-forge"))
        assertEquals("25w14a", RendererCompatibility.normalizeMcVersion("25w14a"))
        assertNull(RendererCompatibility.normalizeMcVersion("my-custom-instance"))
        assertNull(RendererCompatibility.normalizeMcVersion(null))
        assertNull(RendererCompatibility.normalizeMcVersion("  "))
    }

    @Test
    fun knownCrashRules() {
        assertTrue(
            RendererCompatibility.isKnownToCrash(MOBILE_GLUES_UNIQUE_IDENTIFIER, "26.3")
        )
        assertTrue(
            RendererCompatibility.isKnownToCrash(MOBILE_GLUES_UNIQUE_IDENTIFIER, "26.4.1")
        )
        assertFalse(
            RendererCompatibility.isKnownToCrash(MOBILE_GLUES_UNIQUE_IDENTIFIER, "26.2")
        )
        assertFalse(
            RendererCompatibility.isKnownToCrash(MOBILE_GLUES_UNIQUE_IDENTIFIER, "1.21.4-forge")
        )
        assertFalse(RendererCompatibility.isKnownToCrash(null, "26.4.1"))
        assertFalse(
            RendererCompatibility.isKnownToCrash(MOBILE_GLUES_UNIQUE_IDENTIFIER, null)
        )
    }

    @Test
    fun pluginMobileGluesIsKnownToCrashOn263() {
        //议题 #167：插件版 MobileGlues 唯一标识符是包名，只认内置标识符拦不住，
        //26.3 照样除零崩溃；靠显示名/id 识别后必须拦住并回退
        val pluginMobileGlues = RendererSelection.Candidate(
            identifier = "com.example.mobileglues.plugin",
            name = "MobileGlues",
            rendererId = "mobileglues",
        )
        assertTrue(
            RendererCompatibility.isKnownToCrash(
                pluginMobileGlues.identifier, "26.3",
                pluginMobileGlues.name, pluginMobileGlues.rendererId
            )
        )
        assertFalse(
            RendererCompatibility.isKnownToCrash(
                pluginMobileGlues.identifier, "1.21.4",
                pluginMobileGlues.name, pluginMobileGlues.rendererId
            )
        )
        val caps = DeviceCapabilities(
            glEsVersionCode = (3 shl 16) or 2,
            supportsVulkan = true,
        )
        assertEquals(
            "ironized",
            pick(
                pluginMobileGlues.identifier, "26.3", caps,
                candidates = listOf(pluginMobileGlues, ironized)
            )
        )
        //名字不沾边的插件渲染器不受影响
        val otherPlugin = RendererSelection.Candidate(
            identifier = "com.example.other",
            name = "OtherRenderer",
            rendererId = "other",
        )
        assertFalse(
            RendererCompatibility.isKnownToCrash(
                otherPlugin.identifier, "26.3", otherPlugin.name, otherPlugin.rendererId
            )
        )
        //名字里粘着 mobileglues 的别的插件不误拦，只认独立词
        assertFalse(
            RendererCompatibility.isKnownToCrash(
                "com.example.fix", "26.3", "MobileGluesFix", "mobilegluesfix"
            )
        )
        assertFalse(
            RendererCompatibility.isKnownToCrash(
                "com.example.not", "26.3", "NotMobileGlues", "notmobileglues"
            )
        )
        //带版本号的插件版 MobileGlues 仍拦住
        assertTrue(
            RendererCompatibility.isKnownToCrash(
                "com.example.mg", "26.3", "MobileGlues 2.0.1", "mobileglues-plugin"
            )
        )
    }
}
