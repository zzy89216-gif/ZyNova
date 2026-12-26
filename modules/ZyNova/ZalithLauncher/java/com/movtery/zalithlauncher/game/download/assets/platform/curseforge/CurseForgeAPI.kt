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

package com.movtery.zalithlauncher.game.download.assets.platform.curseforge

import com.movtery.zalithlauncher.game.download.assets.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.assets.platform.curseforge.models.CurseForgeCategory
import com.movtery.zalithlauncher.game.download.assets.platform.curseforge.models.CurseForgeModLoader
import com.movtery.zalithlauncher.utils.string.isNotEmptyOrBlank

/**
 * CurseForge 平台的 API 链接
 * [CurseForge REST API](https://docs.curseforge.com/rest-api/?shell#base-url)
 */
const val CURSEFORGE_API = "https://api.curseforge.com/v1"

/**
 * MCIM 镜像：CurseForge 平台的 API 链接
 * [MCIM CurseForge API](https://github.com/mcmod-info-mirror/mcim-rust-api?tab=readme-ov-file#curseforge)
 */
const val MCIM_CURSEFORGE_API = "https://mod.mcimirror.top/curseforge/v1"

fun PlatformSearchFilter.toCurseForgeRequest(
    query: String,
    platformClasses: PlatformClasses
): CurseForgeSearchRequest {
    val curseforgeCategories = categories.map { category ->
        category as? CurseForgeCategory
    }.toTypedArray()

    return CurseForgeSearchRequest(
        classId = platformClasses.curseforge.classID,
        categories = setOfNotNull(
            *curseforgeCategories
        ),
        searchFilter = query,
        gameVersion = gameVersion.takeIf { it.isNotEmptyOrBlank() }?.trim(),
        sortField = sortField,
        modLoader = modloader as? CurseForgeModLoader,
        index = index,
        pageSize = limit
    )
}