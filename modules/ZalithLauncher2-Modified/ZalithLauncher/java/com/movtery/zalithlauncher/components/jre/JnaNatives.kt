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

package com.movtery.zalithlauncher.components.jre

import java.io.File

/**
 * JNA 本地库目录解析（同步上游 #2354 的本地回退部分；
 * 联网下载缺失版本未同步，见 CHANGELOG 未发布节说明）。
 */
internal fun resolveJnaNativeVersion(libraryVersion: String): String =
    // Mojang 暂时只对 Windows 平台的库打补丁，其余库暂不影响
    libraryVersion.removeSuffix("-mojang")

internal fun findJnaNativeDir(rootDir: File, libraryVersion: String): File? {
    val directory = File(rootDir, resolveJnaNativeVersion(libraryVersion))
    val library = File(directory, "libjnidispatch.so")
    return directory.takeIf { library.isFile && library.length() > 0L }
}

/**
 * 精确版本目录缺失/损坏时，回退到本地已有的任一可用 JNA 本地库目录
 * （优先版本号最高者），避免 jna.boot.library.path 指向不存在的目录。
 */
internal fun findFallbackJnaNativeDir(rootDir: File): File? {
    val candidates = rootDir.listFiles()?.filter { it.isDirectory } ?: return null
    return candidates
        .mapNotNull { dir -> findJnaNativeDir(rootDir, dir.name)?.let { dir.name to it } }
        .maxWithOrNull { a, b ->
            //简单数字段比较，避免引入版本比较依赖到 components 层
            val pa = a.first.split('.', '-').map { it.toIntOrNull() ?: 0 }
            val pb = b.first.split('.', '-').map { it.toIntOrNull() ?: 0 }
            var result = 0
            for (i in 0 until maxOf(pa.size, pb.size)) {
                result = (pa.getOrNull(i) ?: 0).compareTo(pb.getOrNull(i) ?: 0)
                if (result != 0) break
            }
            result
        }?.second
}
