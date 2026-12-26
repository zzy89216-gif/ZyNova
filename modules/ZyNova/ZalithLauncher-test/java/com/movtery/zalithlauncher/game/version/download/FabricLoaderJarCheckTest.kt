/*
 * Provenance: ZyNova （原创新增）
 * Source: ZyNova module file; it also carries an upstream
 * copyright header below — upstream portions remain under their
 * original license (GPL-3.0), ZyNova material under the license below.
 * Copyright: ZyNova contributors for ZyNova material;
 * upstream authors for upstream portions (see header below).
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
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

package com.movtery.zalithlauncher.game.version.download

import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class FabricLoaderJarCheckTest {
    private fun tempJar(vararg entries: Pair<String, String>): File {
        val file = File.createTempFile("fabric-loader-", ".jar")
        file.deleteOnExit()
        ZipOutputStream(file.outputStream()).use { out ->
            entries.forEach { (name, content) ->
                out.putNextEntry(ZipEntry(name))
                out.write(content.toByteArray())
                out.closeEntry()
            }
        }
        return file
    }

    @Test
    fun testCompleteLoaderJarWithMixinExtrasIsAccepted() {
        val jar = tempJar(
            "net/fabricmc/loader/impl/launch/knot/Knot.class" to "x",
            "META-INF/jars/mixinextras-fabric-0.5.5.jar" to "x",
        )
        assertTrue(isFabricLoaderJarComplete(jar, "0.20.1"))
    }

    @Test
    fun testLoaderJarMissingMixinExtrasIsRejected() {
        val jar = tempJar(
            "net/fabricmc/loader/impl/launch/knot/Knot.class" to "x",
        )
        assertFalse(isFabricLoaderJarComplete(jar, "0.20.1"))
    }

    @Test
    fun testOldLoaderWithoutBundledMixinExtrasIsAccepted() {
        val jar = tempJar(
            "net/fabricmc/loader/impl/launch/knot/Knot.class" to "x",
        )
        assertTrue(isFabricLoaderJarComplete(jar, "0.14.25"))
    }

    @Test
    fun testNotAJarIsRejected() {
        val file = File.createTempFile("fabric-loader-bad-", ".jar")
        file.deleteOnExit()
        file.writeText("not a zip")
        assertFalse(isFabricLoaderJarComplete(file, "0.20.1"))
    }
}
