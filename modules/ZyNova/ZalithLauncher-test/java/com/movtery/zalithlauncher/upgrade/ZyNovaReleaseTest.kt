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

package com.movtery.zalithlauncher.upgrade

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * 版本号比较单测：日期式新命名（v2-0102 起）必须排在旧 x.y.z
 * 版本之后，同日序号与超大型更新（v 后数字）递增正确，
 * 旧版之间比较不变。
 */
class ZyNovaReleaseTest {

    @Test
    fun dateStyleVersionIsNewerThanOldDottedVersions() {
        // tag 去掉 v 前缀后是 2-0102；应用内版本名是 v2-0102，两种都要认
        assertTrue(ZyNovaRelease.compareVersion("2-0102", "28.9.14") > 0)
        assertTrue(ZyNovaRelease.compareVersion("v2-0102", "28.9.9") > 0)
        assertTrue(ZyNovaRelease.compareVersion("28.9.14", "2-0102") < 0)
        assertTrue(ZyNovaRelease.compareVersion("28.9.9", "v2-0102") < 0)
    }

    @Test
    fun dateStyleVersionsOrderByGenerationDateAndSameDaySuffix() {
        assertTrue(ZyNovaRelease.compareVersion("2-0103", "2-0102") > 0)
        assertTrue(ZyNovaRelease.compareVersion("2-0102-1", "2-0102") > 0)
        assertTrue(ZyNovaRelease.compareVersion("2-0102-2", "2-0102-1") > 0)
        assertTrue(ZyNovaRelease.compareVersion("2-0103", "2-0102-9") > 0)
        // 超大型更新加 v 后数字：v3 排在 v2 全部日期之后
        assertTrue(ZyNovaRelease.compareVersion("3-0101", "2-1231") > 0)
        assertEquals(0, ZyNovaRelease.compareVersion("v2-0102", "2-0102"))
    }

    @Test
    fun oldDottedVersionsStillCompareBySegments() {
        assertTrue(ZyNovaRelease.compareVersion("28.9.14", "28.9.9") > 0)
        assertTrue(ZyNovaRelease.compareVersion("28.9.9", "28.9.14") < 0)
        assertEquals(0, ZyNovaRelease.compareVersion("28.9.9", "28.9.9"))
    }
}
