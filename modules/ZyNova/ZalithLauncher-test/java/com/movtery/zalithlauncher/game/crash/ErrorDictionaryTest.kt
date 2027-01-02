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

package com.movtery.zalithlauncher.game.crash

import com.movtery.zalithlauncher.R
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

/** 报错词典扩面 + 全局入口单测：本地命中、AI 只兜底未命中。 */
class ErrorDictionaryTest {

    private fun titles(raw: String) = ErrorDictionary.explain(raw).map { it.title }

    @Test
    fun networkErrorExplainedLocally() {
        assertTrue(titles("java.net.UnknownHostException: Unable to resolve host")
            .contains(R.string.error_dict_network_title))
        assertFalse(ErrorDictionary.needsAiHelp("SocketTimeoutException: Connection timed out"))
    }

    @Test
    fun sslAndAuthAndDiskExplained() {
        assertTrue(titles("SSLHandshakeException: PKIX path building failed")
            .contains(R.string.error_dict_ssl_title))
        assertTrue(titles("invalid_grant: token expired")
            .contains(R.string.error_dict_auth_title))
        assertTrue(titles("IOException: No space left on device")
            .contains(R.string.error_dict_disk_title))
    }

    @Test
    fun permissionNotFoundHashExplained() {
        assertTrue(titles("Permission denied (EACCES)")
            .contains(R.string.error_dict_permission_title))
        assertTrue(titles("FileNotFoundException: mods/foo.jar (No such file or directory)")
            .contains(R.string.error_dict_notfound_title))
        assertTrue(titles("hash mismatch for library.jar")
            .contains(R.string.error_dict_hash_title))
    }

    @Test
    fun nativeVulkanShaderLoaderStackExplained() {
        assertTrue(titles("UnsatisfiedLinkError: dlopen failed")
            .contains(R.string.error_dict_native_title))
        assertTrue(titles("VK_ERROR_INITIALIZATION_FAILED in vkCreateInstance")
            .contains(R.string.error_dict_vulkan_title))
        assertTrue(titles("Failed to compile shader: GLSL error")
            .contains(R.string.error_dict_shader_title))
        assertTrue(titles("Incompatible mod set: requires fabricloader >=0.15")
            .contains(R.string.error_dict_loader_title))
        assertTrue(titles("java.lang.StackOverflowError")
            .contains(R.string.error_dict_stack_title))
    }

    @Test
    fun existingCrashRulesStillHit() {
        assertTrue(titles("java.lang.OutOfMemoryError: Java heap space")
            .contains(R.string.crash_analysis_memory_title))
        assertTrue(titles("UnsupportedClassVersionError")
            .contains(R.string.crash_analysis_java_title))
    }

    @Test
    fun unknownErrorNeedsAiHelp() {
        val raw = "java.lang.IllegalStateException: something totally novel happened"
        assertEquals(emptyList<Int>(), titles(raw))
        assertTrue(ErrorDictionary.needsAiHelp(raw))
        assertFalse(ErrorDictionary.isExplained(raw))
    }

    @Test
    fun blankErrorNeedsNothing() {
        assertEquals(emptyList<Int>(), titles(""))
        assertFalse(ErrorDictionary.needsAiHelp(""))
        assertFalse(ErrorDictionary.needsAiHelp("   "))
    }
}
