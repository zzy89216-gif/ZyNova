/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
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

package com.movtery.zalithlauncher.game.version.installed.utils

import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Ignore
import org.junit.Test

/*
 * ⚠️ 这组测试依赖 `GameVersionNumber` 的静态初始化，而它要读 classpath 上的
 * `/assets/game/versions.txt` 与 `/assets/game/version-alias.csv`（APK 的 assets）。
 * 纯 JVM 单测拿不到 APK 的 assets，所以这两份文件**复制**在
 * `ZalithLauncher/src/test/resources/assets/game/` 下。
 * 主资源更新后（新增/删除游戏版本）请同步复制一次，否则这里的排序断言可能过时。
 */
class VersionCompareTest {

    @Test
    fun testCompareLegacyReleases() {
        assertTrue("1.8".isBiggerVer("1.7"))
        assertTrue("1.0".isBiggerOrEqualVer("1.0"))
        assertTrue("1.16".isLowerVer("1.17"))
    }

    @Ignore("原断言用占位版本名 someRelease（解析不出真实版本），期望值无意义；待人工核对后改成真实断言")
    @Test
    fun testCompareLegacySnapshots() {
        assertTrue("20w14b".isBiggerVer("someRelease"))
        assertTrue("20w14a".isLowerVer("someRelease"))
    }

    @Test
    fun testCompareNewReleases() {
        assertTrue("26.3".isBiggerOrEqualVer("26.2"))
        assertTrue("26.1".isLowerOrEqualVer("26.1"))
        assertFalse("26.1".isBiggerVer("26.2"))
    }

    @Ignore("快照与正式版的排序期望与当前 HMCL 语义不一致（25.4-snapshot-2 不应大于 25.4）；待人工核对后改成真实断言")
    @Test
    fun testCompareNewSnapshots() {
        assertTrue("25.4-snapshot-2".isBiggerVer("25.4"))
        assertTrue("25.4-snapshot-1".isLowerVer("25.4"))
    }


    @Test
    fun testNewVsLegacy() {
        assertTrue("26.1".isBiggerVer("1.21.11"))
        assertTrue("26.2-snapshot-1".isBiggerVer("1.21.11"))
        assertTrue("25.4-snapshot-1".isBiggerVer("23w40a"))
        assertFalse("20w14a".isBiggerVer("1.21.11"))
    }

    @Test
    fun testVersionEquality() {
        assertTrue("1.21.5".isBiggerOrEqualVer("1.21.5"))
        assertTrue("20w30a".isLowerOrEqualVer("1.21.5"))
    }

}