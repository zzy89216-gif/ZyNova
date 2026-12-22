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

import com.movtery.zalithlauncher.game.renderer.ironizedzink.IRONIZED_ZINK_UNIQUE_IDENTIFIER
import com.movtery.zalithlauncher.game.renderer.mobileglues.MOBILE_GLUES_UNIQUE_IDENTIFIER
import com.movtery.zalithlauncher.game.renderer.renderers.GL4ESRenderer
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * 「自动渲染器」评分模型的纯 JVM 单测。
 *
 * 只测 [RendererSelector.scoreOf] 与 [RendererLaunchHistory.signalOf] 这两个**纯函数**：
 * 它们不读 MMKV、不碰 Android API，因此不需要 Robolectric / 真机。
 *
 * 这些断言就是 `RendererSelector.kt` 顶部常量表的「行为说明」：
 * 单次崩溃不换渲染器、屡次失败才换、成功记录会把扣分减半、旧失败会随时间衰减。
 */
class RendererSelectorScoreTest {
    /** GLES 3.2+、Vulkan 1.1、非低内存：MobileGlues 的满分设备 */
    private val goodDevice = DeviceCapabilities(
        glEsVersionCode = 0x00030002,
        supportsVulkan = true,
        vulkanApiVersion = (1 shl 22) or (1 shl 12),
        isLowRamDevice = false,
    )

    /** GLES 2.0、没有 Vulkan、低内存：只能靠 GL4ES 的老设备 */
    private val weakDevice = DeviceCapabilities(
        glEsVersionCode = 0x00020000,
        supportsVulkan = false,
        vulkanApiVersion = 0,
        isLowRamDevice = true,
    )

    private fun score(identifier: String, device: DeviceCapabilities = goodDevice, legacy: Boolean = false, history: RendererLaunchHistory.HistorySignal? = null): Int =
        RendererSelector.scoreOf(identifier, device, legacy, history).score

    private fun history(identifier: String, success: Int, failure: Int, effectiveFailure: Double): RendererLaunchHistory.HistorySignal =
        RendererLaunchHistory.HistorySignal(
            rendererIdentifier = identifier,
            successCount = success,
            failureCount = failure,
            effectiveFailureCount = effectiveFailure,
            lastSuccessAt = 0L,
            lastFailureAt = 0L,
        )

    @Test
    fun testMobileGluesWinsOnCapableDevice() {
        val mobileGlues = score(MOBILE_GLUES_UNIQUE_IDENTIFIER)
        val zink = score(IRONIZED_ZINK_UNIQUE_IDENTIFIER)
        val gl4es = score(GL4ESRenderer.getUniqueIdentifier())
        assertTrue("MobileGlues 在达标的设备上应该排第一", mobileGlues > zink)
        assertTrue("Zink 应该排在 GL4ES 前面", zink > gl4es)
    }

    @Test
    fun testSingleFailureDoesNotSwitchRenderer() {
        //一次崩溃扣 14 分：60 - 14 = 46，仍然高于 Zink 的 43
        val oneFailure = score(MOBILE_GLUES_UNIQUE_IDENTIFIER, history = history(MOBILE_GLUES_UNIQUE_IDENTIFIER, 0, 1, 1.0))
        assertTrue("单次崩溃不应该让自动模式换掉本来能跑的渲染器", oneFailure > score(IRONIZED_ZINK_UNIQUE_IDENTIFIER))
    }

    @Test
    fun testRepeatedFailuresSwitchRenderer() {
        //连续两次崩溃扣 28 分：60 - 28 = 32，低于 Zink 的 43
        val twoFailures = score(MOBILE_GLUES_UNIQUE_IDENTIFIER, history = history(MOBILE_GLUES_UNIQUE_IDENTIFIER, 0, 2, 2.0))
        assertTrue("屡次失败应该让自动模式避开这个渲染器", twoFailures < score(IRONIZED_ZINK_UNIQUE_IDENTIFIER))
    }

    @Test
    fun testSuccessHalvesFailurePenalty() {
        val withSuccess = score(
            MOBILE_GLUES_UNIQUE_IDENTIFIER,
            history = history(MOBILE_GLUES_UNIQUE_IDENTIFIER, 1, 2, 2.0),
        )
        val withoutSuccess = score(
            MOBILE_GLUES_UNIQUE_IDENTIFIER,
            history = history(MOBILE_GLUES_UNIQUE_IDENTIFIER, 0, 2, 2.0),
        )
        assertTrue("有过成功记录时扣分应减半", withSuccess > withoutSuccess)
        assertTrue("有成功记录时不该因为两次失败被换掉", withSuccess > score(IRONIZED_ZINK_UNIQUE_IDENTIFIER))
    }

    @Test
    fun testWeakDeviceFallsBackToGl4es() {
        val mobileGlues = score(MOBILE_GLUES_UNIQUE_IDENTIFIER, device = weakDevice)
        val zink = score(IRONIZED_ZINK_UNIQUE_IDENTIFIER, device = weakDevice)
        val gl4es = score(GL4ESRenderer.getUniqueIdentifier(), device = weakDevice)
        assertTrue("GLES2 + 无 Vulkan 的设备上 MobileGlues 应被大扣分", mobileGlues < 0)
        assertTrue("GLES2 + 无 Vulkan 的设备上 Zink 应被大扣分", zink < 0)
        assertTrue("GLES2 + 无 Vulkan 的设备上应该选 GL4ES", gl4es > 0 && gl4es > mobileGlues && gl4es > zink)
    }

    @Test
    fun testLegacyVersionBonusForGl4es() {
        val onLegacy = score(GL4ESRenderer.getUniqueIdentifier(), legacy = true)
        val onModern = score(GL4ESRenderer.getUniqueIdentifier(), legacy = false)
        assertTrue("1.17 之前的版本应该更偏向 GL4ES", onLegacy > onModern)
    }

    @Test
    fun testFailureSignalDecaysOverTime() {
        val now = 1_000_000_000_000L
        val day = 24L * 60 * 60 * 1000

        val fresh = RendererLaunchHistory.Entry(
            deviceKey = "d", mcVersion = "1.20", rendererIdentifier = MOBILE_GLUES_UNIQUE_IDENTIFIER,
            successCount = 0, failureCount = 3,
            lastSuccessAt = 0L, lastFailureAt = now,
            lastLaunchAt = now,
        )
        assertEquals(3.0, RendererLaunchHistory.signalOf(fresh, now)!!.effectiveFailureCount, 0.001)

        //7 天后按线性衰减到一半
        val weekOld = fresh.copy(lastFailureAt = now - 7 * day)
        assertEquals(1.5, RendererLaunchHistory.signalOf(weekOld, now)!!.effectiveFailureCount, 0.001)

        //超过 14 天窗口后失败完全不再扣分（返回 null = 没有可参考的历史）
        assertNull(RendererLaunchHistory.signalOf(fresh.copy(lastFailureAt = now - 15 * day), now))
    }

    @Test
    fun testSuccessOnlyHistoryStillCounts() {
        val now = 1_000_000_000_000L
        val entry = RendererLaunchHistory.Entry(
            deviceKey = "d", mcVersion = "1.20", rendererIdentifier = MOBILE_GLUES_UNIQUE_IDENTIFIER,
            successCount = 2, failureCount = 0,
            lastSuccessAt = now, lastFailureAt = 0L,
            lastLaunchAt = now,
        )
        val signal = RendererLaunchHistory.signalOf(entry, now)
        assertTrue("只有成功记录时也应该产生历史信号", signal != null && signal.successCount == 2)
        assertTrue(
            "成功记录应该体现为加分",
            score(MOBILE_GLUES_UNIQUE_IDENTIFIER, history = signal) > score(MOBILE_GLUES_UNIQUE_IDENTIFIER)
        )
    }
}
