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

package com.movtery.zalithlauncher.game.crash

import com.movtery.zalithlauncher.game.renderer.DeviceCapabilities
import com.movtery.zalithlauncher.game.renderer.RendererSelection
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile

/**
 * 崩溃兜底纯逻辑单测：选下一个渲染器、限次、防重复、分类不误导，
 * 以及诊断包不带账号 / 密钥。
 */
class CrashRendererFallbackTest {

    private val capable = DeviceCapabilities(
        glEsVersionCode = (3 shl 16) or 2,
        supportsVulkan = true,
    )
    private val noVulkan = DeviceCapabilities(
        glEsVersionCode = (3 shl 16) or 2,
        supportsVulkan = false,
    )

    private val mobileGlues = RendererSelection.Candidate(
        identifier = "mobileglues",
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
    )
    private val krypton = RendererSelection.Candidate(identifier = "krypton")
    private val ltw = RendererSelection.Candidate(
        identifier = "ltw",
        isExperimental = true,
    )
    private val all = listOf(mobileGlues, ironized, gl4es, ltw, krypton)
    private val fallbackOrder = listOf("krypton", "ironized", "gl4es", "mobileglues")

    private fun next(
        tried: List<String>,
        mcVersion: String? = "1.21.1",
        capabilities: DeviceCapabilities = capable,
        candidates: List<RendererSelection.Candidate> = all,
    ): String? = CrashRendererFallback.nextRenderer(
        candidates = candidates,
        fallbackOrder = fallbackOrder,
        triedRendererIds = tried,
        mcVersion = mcVersion,
        capabilities = capabilities,
    )?.identifier

    @Test
    fun `next follows fallback order and skips tried`() {
        assertEquals("krypton", next(listOf("mobileglues")))
        assertEquals("ironized", next(listOf("mobileglues", "krypton")))
        //已试过的不重复选，哪怕它排在回退顺序最前面
        assertEquals("gl4es", next(listOf("krypton", "ironized")))
    }

    @Test
    fun `retry limit stops after two retries`() {
        //最初崩溃 + 2 次重试 = 链上 3 个，再崩不再提供
        assertNull(next(listOf("mobileglues", "krypton", "ironized")))
        assertEquals(2, CrashRendererFallback.retriesUsed(
            listOf("mobileglues", "krypton", "ironized")
        ))
        assertFalse(CrashRendererFallback.hasRetryLeft(
            listOf("mobileglues", "krypton", "ironized")
        ))
        assertTrue(CrashRendererFallback.hasRetryLeft(listOf("mobileglues")))
    }

    @Test
    fun `incompatible candidates are skipped`() {
        //无 Vulkan 设备跳过 Ironized Zink
        assertEquals(
            "gl4es",
            next(listOf("mobileglues", "krypton"), capabilities = noVulkan)
        )
        //MC 版本超出 GL4ES 上限时跳过它
        assertEquals(
            "ironized",
            next(listOf("krypton"), mcVersion = "1.21.8")
        )
    }

    @Test
    fun `experimental renderer is last resort only`() {
        val onlyExperimentalLeft = listOf(mobileGlues, ltw)
        assertEquals(
            "ltw",
            next(listOf("mobileglues"), candidates = onlyExperimentalLeft)
        )
        //有非实验性候选时不选实验性
        assertEquals("krypton", next(listOf("mobileglues")))
    }

    @Test
    fun `unknown current renderer offers nothing`() {
        assertNull(next(emptyList()))
        assertNull(next(listOf("")))
    }

    @Test
    fun `classify explicit non renderer wins over renderer hints`() {
        val missing = CrashFinding(1, 2, 3, kind = CrashFindingKind.NON_RENDERER)
        val renderer = CrashFinding(4, 5, 6, kind = CrashFindingKind.RENDERER)
        assertEquals(
            CrashRendererRelation.NON_RENDERER,
            CrashRendererFallback.classify(
                listOf(missing, renderer), isSignal = true, logText = "GLFW error"
            )
        )
        assertFalse(CrashRendererFallback.shouldOfferRetry(
            CrashRendererRelation.NON_RENDERER
        ))
    }

    @Test
    fun `classify renderer and unknown graphics`() {
        val renderer = CrashFinding(1, 2, 3, kind = CrashFindingKind.RENDERER)
        assertEquals(
            CrashRendererRelation.RENDERER_RELATED,
            CrashRendererFallback.classify(listOf(renderer), false, "")
        )
        //原生信号退出、无明确原因：未知图形崩溃
        assertEquals(
            CrashRendererRelation.UNKNOWN_GRAPHICS,
            CrashRendererFallback.classify(emptyList(), isSignal = true, logText = "")
        )
        //日志带图形栈痕迹
        assertEquals(
            CrashRendererRelation.UNKNOWN_GRAPHICS,
            CrashRendererFallback.classify(
                emptyList(), isSignal = false, logText = "loading libEGL.so failed"
            )
        )
        //什么痕迹都没有：不提供入口
        assertEquals(
            CrashRendererRelation.UNKNOWN,
            CrashRendererFallback.classify(
                emptyList(), isSignal = false, logText = "some exception"
            )
        )
    }

    @Test
    fun `analyzer marks finding kinds`() {
        val memory = CrashAnalyzer.analyze("java.lang.OutOfMemoryError: Java heap space")
        assertTrue(memory.any { it.kind == CrashFindingKind.NON_RENDERER })
        val graphics = CrashAnalyzer.analyze("GLFW error 65542: Failed to create window")
        assertTrue(graphics.any { it.kind == CrashFindingKind.RENDERER })
    }

    @Test
    fun `effective tried resets for other instance and long session`() {
        val state = RendererRetryState(
            instanceName = "pack-a",
            triedRendererIds = listOf("mobileglues", "krypton"),
        )
        assertEquals(
            listOf("mobileglues", "krypton", "ironized"),
            CrashRendererFallback.effectiveTried(state, "pack-a", "ironized", 60_000)
        )
        assertEquals(
            listOf("ironized"),
            CrashRendererFallback.effectiveTried(state, "pack-b", "ironized", 60_000)
        )
        //跑了很久才崩：新链，不被旧记录挡住
        assertEquals(
            listOf("ironized"),
            CrashRendererFallback.effectiveTried(
                state, "pack-a", "ironized",
                CrashRendererFallback.LONG_SESSION_MILLIS + 1
            )
        )
        assertEquals(
            emptyList<String>(),
            CrashRendererFallback.effectiveTried(state, "pack-a", null, null)
        )
    }

    @Test
    fun `retry state encode decode round trip`() {
        val state = RendererRetryState(
            instanceName = "我的 整合包 (1.21)",
            pendingRendererId = "krypton",
            triedRendererIds = listOf("mobileglues"),
            updatedAtMillis = 123456789L,
        )
        assertEquals(state, CrashRendererFallback.decode(
            CrashRendererFallback.encode(state)
        ))
        assertNull(CrashRendererFallback.decode("not a state"))
        assertNull(CrashRendererFallback.decode(""))
    }

    @Test
    fun `pending override expires and is instance scoped`() {
        val state = RendererRetryState(
            instanceName = "pack-a",
            pendingRendererId = "krypton",
            updatedAtMillis = 1_000L,
        )
        assertEquals(
            "krypton",
            CrashRendererFallback.pendingOverride(state, "pack-a", 2_000L)
        )
        assertNull(CrashRendererFallback.pendingOverride(state, "pack-b", 2_000L))
        assertNull(
            CrashRendererFallback.pendingOverride(
                state, "pack-a",
                1_000L + CrashRendererFallback.PENDING_TTL_MILLIS + 1
            )
        )
    }

    @Test
    fun `diagnostic bundle redacts and strips account`() {
        val dir = Files.createTempDirectory("zynova-diagnostic-test").toFile()
        try {
            val gameLog = File(dir, "latest.log").apply {
                writeText(
                    "▷ Account: someplayer (microsoft)\n" +
                        "token=should-not-appear\n" +
                        "GLFW error\n"
                )
            }
            val launcherDir = File(dir, "launcher").apply { mkdirs() }
            File(launcherDir, "log_main.log").writeText("launcher token=also-hidden\n")
            val modsDir = File(dir, "mods").apply { mkdirs() }
            File(modsDir, "example.jar").writeText("jar")
            val zip = File(dir, "bundle.zip")

            val result = DiagnosticBundle.create(
                targetZip = zip,
                device = DiagnosticBundle.DeviceInfo("Test Phone", "Android 14", "test"),
                context = CrashLaunchContext(
                    instanceName = "pack-a",
                    minecraftVersion = "1.21.1",
                    rendererId = "mobileglues",
                    rendererName = "MobileGlues",
                    gameDirPath = dir.absolutePath,
                ),
                exitDescription = "exit code 1",
                analysisLines = listOf("Graphics failed — retry"),
                gameLogFile = gameLog,
                launcherLogDir = launcherDir,
                modsDir = modsDir,
                generatedAt = "2027-01-02 00:00:00",
                redact = { it.replace(Regex("token=\\S+"), "token=***") },
            )

            assertTrue(result.includedEntries.contains("summary.txt"))
            assertTrue(result.includedEntries.contains("game-log.txt"))
            assertTrue(result.includedEntries.contains("mods.txt"))
            ZipFile(zip).use { zipFile ->
                val names = zipFile.entries().toList().map { it.name }
                assertFalse(names.any { it.contains("account", ignoreCase = true) })
                val gameText = zipFile.getInputStream(
                    zipFile.getEntry("game-log.txt")
                ).readBytes().decodeToString()
                assertFalse(gameText.contains("someplayer"))
                assertFalse(gameText.contains("should-not-appear"))
                val summary = zipFile.getInputStream(
                    zipFile.getEntry("summary.txt")
                ).readBytes().decodeToString()
                assertTrue(summary.contains("instance: pack-a"))
                assertTrue(summary.contains("renderer: MobileGlues (mobileglues)"))
                //拿不到的字段明说，不编造
                assertTrue(summary.contains("java runtime: unknown (not captured)"))
                val mods = zipFile.getInputStream(
                    zipFile.getEntry("mods.txt")
                ).readBytes().decodeToString()
                assertTrue(mods.contains("example.jar"))
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `diagnostic bundle notes missing pieces`() {
        val dir = Files.createTempDirectory("zynova-diagnostic-missing").toFile()
        try {
            val result = DiagnosticBundle.create(
                targetZip = File(dir, "bundle.zip"),
                device = DiagnosticBundle.DeviceInfo("d", "a", "l"),
                context = null,
                exitDescription = "signal 11",
                analysisLines = emptyList(),
                gameLogFile = File(dir, "nope.log"),
                launcherLogDir = null,
                modsDir = null,
                generatedAt = "2027-01-02 00:00:00",
                redact = { it },
            )
            assertEquals(listOf("summary.txt"), result.includedEntries)
            assertTrue(result.missingNotes.size >= 3)
        } finally {
            dir.deleteRecursively()
        }
    }
}
