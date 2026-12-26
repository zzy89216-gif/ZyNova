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

import java.time.Instant

/**
 * 平台版本项实现，使用前，需要注意使用[initFile]函数进行初始化
 */
interface PlatformVersion {
    /**
     * 初始化版本数据，一些版本可能需要额外的操作来完成初始化
     * @param currentProjectId 当前版本所属的项目Id，辅助完成初始化
     * @return 是否初始化成功，若未成功可以考虑跳过该版本
     */
    suspend fun initFile(currentProjectId: String): Boolean

    /**
     * 该版本的完整文件信息是否已就绪（[initFile] 成功后为 true）。
     *
     * ⚠️ 版本列表里可能残留「被取消 / 网络失败 / 翻页丢弃」而没初始化完的项。
     * 使用 [platformFileName] / [platformDownloadUrl] / [platformSha1] / [platformFileSize]
     * 之前应确认本属性为 true；实现类在未就绪时也必须返回安全降级值，**不允许抛异常**
     * （未捕获的 `UninitializedPropertyAccessException` 会直接把启动器打崩）。
     */
    val isFileInitialized: Boolean get() = true

    /**
     * 所属平台
     */
    fun platform(): Platform

    /**
     * 该版本在平台上的Id
     */
    fun platformId(): String

    /**
     * 该版本在平台上的显示名称
     */
    fun platformDisplayName(): String

    /**
     * 该版本的文件名称
     */
    fun platformFileName(): String

    /**
     * 该版本兼容的游戏主版本
     */
    fun platformGameVersion(): Array<String>

    /**
     * 该版本在平台上标注的支持的加载器列表
     */
    fun platformLoaders(): List<PlatformDisplayLabel>

    /**
     * 该版本在平台上的发布类型
     */
    fun platformReleaseType(): PlatformReleaseType

    /**
     * 该版本在平台上所依赖的项目
     */
    fun platformDependencies(): List<PlatformDependency>

    /**
     * 该版本在平台上的总下载量
     */
    fun platformDownloadCount(): Long

    /**
     * 该版本的下载链接
     */
    fun platformDownloadUrl(): String

    /**
     * 该版本在平台上的发布日期
     */
    fun platformDatePublished(): Instant

    /**
     * 该版本的文件sha1值
     */
    fun platformSha1(): String?

    /**
     * 该版本的文件总大小
     */
    fun platformFileSize(): Long

    /**
     * 该版本在平台上标注的版本号名称
     */
    fun platformVersion(): String

    /**
     * 平台版本依赖项目类，保存依赖项关键信息
     * @param type 依赖类型
     * @param versionId 依赖的精确版本 ID，作者在平台上指定的版本（如 Modrinth 的 version_id），可为 null
     */
    class PlatformDependency(
        val platform: Platform,
        val projectId: String,
        val type: PlatformDependencyType,
        val versionId: String? = null
    )
}