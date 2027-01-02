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
 * Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.game.download.modpack.doctor

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** 整合包医生纯逻辑单测：Java 推断、缺失/重复、链接探活隔离、格式识别。 */
class ModpackDoctorTest {

    @Test
    fun javaVersionInference() {
        assertEquals(8, ModpackDoctor.requiredJavaForVersion("1.16.5"))
        assertEquals(16, ModpackDoctor.requiredJavaForVersion("1.17.1"))
        assertEquals(17, ModpackDoctor.requiredJavaForVersion("1.18.2"))
        assertEquals(17, ModpackDoctor.requiredJavaForVersion("1.20.4"))
        assertEquals(21, ModpackDoctor.requiredJavaForVersion("1.20.5"))
        assertEquals(21, ModpackDoctor.requiredJavaForVersion("1.21.11"))
        assertNull(ModpackDoctor.requiredJavaForVersion("26.1"))
        assertNull(ModpackDoctor.requiredJavaForVersion("24w14a"))
        assertNull(ModpackDoctor.requiredJavaForVersion(null))
    }

    @Test
    fun cleanPackHasNoIssues() {
        val report = ModpackDoctor.analyze(
            DoctorInput(
                format = "Modrinth",
                gameVersion = "1.21.1",
                loader = "fabric-loader 0.16.0",
                files = listOf(
                    DoctorFile("mods/a.jar", listOf("https://example.com/a.jar"))
                )
            )
        )
        assertEquals(DoctorSeverity.OK, report.verdict)
        assertEquals(21, report.requiredJava)
        assertTrue(report.issues.isEmpty())
    }

    @Test
    fun missingDuplicateAndBadUrlAreReported() {
        val report = ModpackDoctor.analyze(
            DoctorInput(
                format = "CurseForge",
                gameVersion = "1.20.1",
                loader = null,
                files = listOf(
                    DoctorFile("mods/dup.jar", listOf("https://example.com/dup.jar")),
                    DoctorFile("overrides/mods/DUP.jar", emptyList()),
                    DoctorFile("mods/missing.jar", emptyList()),
                    DoctorFile("mods/bad.jar", listOf("ftp://example.com/bad.jar"))
                ),
                bundledPaths = listOf("overrides/mods/dup.jar")
            )
        )
        val codes = report.issues.map { it.code }
        assertTrue(DoctorIssueCode.DUPLICATE_MOD in codes)
        assertTrue(DoctorIssueCode.MISSING_DOWNLOAD in codes)
        assertTrue(DoctorIssueCode.BAD_URL in codes)
        assertTrue(DoctorIssueCode.LOADER_MISSING in codes)
        assertEquals(DoctorSeverity.ERROR, report.verdict)
        assertEquals(17, report.requiredJava)
    }

    @Test
    fun unknownFormatAndVersionAreErrors() {
        val report = ModpackDoctor.analyze(
            DoctorInput(format = null, gameVersion = null, loader = null)
        )
        val codes = report.issues.map { it.code }
        assertTrue(DoctorIssueCode.FORMAT_UNKNOWN in codes)
        assertTrue(DoctorIssueCode.GAME_VERSION_MISSING in codes)
        assertEquals(DoctorSeverity.ERROR, report.verdict)
    }

    @Test
    fun bundledFileIsNotMissing() {
        val report = ModpackDoctor.analyze(
            DoctorInput(
                format = "MCBBS",
                gameVersion = "1.20.1",
                loader = "forge 47.2.0",
                files = listOf(DoctorFile("mods/local.jar", bundled = true)),
                bundledPaths = listOf("mods/local.jar"),
                declaredJava = listOf(17)
            )
        )
        assertTrue(report.issues.none { it.code == DoctorIssueCode.MISSING_DOWNLOAD })
        assertEquals(17, report.requiredJava)
    }

    @Test
    fun probeLinksIsolatesFailuresAndCapsChecks() = runBlocking {
        val urls = (1..10).map { "https://example.com/$it.jar" }
        val (checked, failed) = ModpackDoctor.probeLinks(
            urls = urls,
            maxChecks = 4,
            timeoutMs = 1_000,
            probe = { url -> !url.endsWith("/2.jar") }
        )
        assertEquals(4, checked)
        assertEquals(listOf("https://example.com/2.jar"), failed)
    }

    @Test
    fun inspectDetectsModrinthPack() {
        val dir = Files.createTempDirectory("doctor-test").toFile()
        try {
            File(dir, "modrinth.index.json").writeText(
                """
                {"game":"minecraft","formatVersion":1,"versionId":"1","name":"t",
                 "files":[{"path":"mods/a.jar","hashes":{"sha1":"x","sha512":"y"},
                   "downloads":["https://example.com/a.jar"],"fileSize":1}],
                 "dependencies":{"minecraft":"1.21.1","fabric-loader":"0.16.0"}}
                """.trimIndent()
            )
            val input = ModpackDoctor.inspectPackDir(dir)
            assertEquals("Modrinth", input.format)
            assertEquals("1.21.1", input.gameVersion)
            assertEquals(1, input.files.size)
            assertEquals("https://example.com/a.jar", input.files[0].downloads[0])
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun checkReportsUnreachableLinkWithoutThrowing() = runBlocking {
        val dir = Files.createTempDirectory("doctor-test").toFile()
        try {
            File(dir, "modrinth.index.json").writeText(
                """
                {"game":"minecraft","formatVersion":1,"versionId":"1","name":"t",
                 "files":[{"path":"mods/a.jar","hashes":{"sha1":"x","sha512":"y"},
                   "downloads":["https://example.com/a.jar"],"fileSize":1}],
                 "dependencies":{"minecraft":"1.21.1","fabric-loader":"0.16.0"}}
                """.trimIndent()
            )
            val report = ModpackDoctor.check(dir, probe = { false })
            assertEquals(1, report.checkedLinks)
            assertEquals(1, report.failedLinks)
            assertTrue(report.issues.any { it.code == DoctorIssueCode.LINK_UNREACHABLE })
            assertEquals(DoctorSeverity.WARN, report.verdict)
        } finally {
            dir.deleteRecursively()
        }
    }
}
