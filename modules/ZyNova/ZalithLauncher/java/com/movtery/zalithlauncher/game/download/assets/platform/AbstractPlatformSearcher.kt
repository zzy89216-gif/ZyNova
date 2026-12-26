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

package com.movtery.zalithlauncher.game.download.assets.platform

import java.io.File

/**
 * 平台资源搜索抽象类
 * @param platform 目标平台类型（仅作标识）
 * @param source 源（区分官方源、镜像源）名称，仅日志需要
 */
abstract class AbstractPlatformSearcher(
    val platform: Platform,
    val source: String
) {
    /**
     * 搜索资源结果列表
     */
    abstract suspend fun searchAssets(
        query: String,
        searchFilter: PlatformSearchFilter,
        platformClasses: PlatformClasses
    ): PlatformSearchResult

    /**
     * 获取单个项目的信息
     */
    abstract suspend fun getProject(
        projectID: String,
    ): PlatformProject

    /**
     * 获取单个项目的所有版本信息
     */
    abstract suspend fun getVersions(
        projectID: String,
        pageCallback: (chunk: Int, page: Int) -> Unit = { _, _ -> },
    ): List<PlatformVersion>

    /**
     * 通过本地文件的sha值尝试找到对应的版本信息
     */
    abstract suspend fun getVersionByLocalFile(
        file: File,
        sha1: String,
    ): PlatformVersion?

    /**
     * 通过版本ID获取单个版本的完整信息
     * @return 对应版本；若该平台不支持或未找到则返回 null
     */
    abstract suspend fun getVersionById(
        versionID: String,
    ): PlatformVersion?
}