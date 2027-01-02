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
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.game.download.assets.platform.bbsmc

import com.movtery.zalithlauncher.game.download.assets.platform.Platform
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformDependencyType
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformFilterCode
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformProject
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformReleaseType
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchResult
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.assets.platform.UnsupportedClassesException
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.ModrinthModLoaderCategory
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.mapModrinthCategory
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.mapModrinthType
import com.movtery.zalithlauncher.game.download.assets.platform.searchRankWithChineseBias
import com.movtery.zalithlauncher.game.download.assets.utils.getTranslations
import com.movtery.zalithlauncher.ui.screens.content.download.assets.elements.AssetsPage
import com.movtery.zalithlauncher.utils.string.parseInstantOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * BBSMC 接口地址。引擎 fork 自 Modrinth，接口与 Modrinth v2 兼容。
 * 只走官方接口，不抓网页。
 */
const val BBSMC_API = "https://api.bbsmc.net/v2"

/** BBSMC 项目原页。只作来源标注与外链，不写成推荐或授权。 */
fun bbsmcProjectUrl(slugOrId: String): String = "https://bbsmc.net/project/$slugOrId"

/**
 * 一个网盘链接。
 * @param platform 网盘标识，如 quark、xunlei
 * @param url 直达网盘的链接
 */
@Serializable
class BbsmcDiskUrl(
    @SerialName("platform")
    val platform: String = "",
    @SerialName("url")
    val url: String = "",
    @SerialName("display")
    val display: String? = null
) {
    /** 给用户看的网盘名。认不出的就显示原标识，不编名字。 */
    fun displayName(): String = bbsmcDiskDisplayName(platform)
}

/** 网盘标识转大白话名字。 */
fun bbsmcDiskDisplayName(platform: String): String = when (platform.trim().lowercase()) {
    "quark" -> "夸克网盘"
    "xunlei" -> "迅雷网盘"
    "baidu" -> "百度网盘"
    "aliyun", "alipan" -> "阿里云盘"
    "lanzou", "lanzoui", "lanzoux" -> "蓝奏云"
    "123pan", "123" -> "123云盘"
    "uc" -> "UC网盘"
    "tianyi", "189" -> "天翼云盘"
    "weiyun" -> "微云"
    "onedrive" -> "OneDrive"
    "google", "googledrive" -> "Google Drive"
    else -> platform.trim().ifBlank { "网盘" }
}

/** BBSMC 版本文件。网盘包这里通常是空文件名、大小 0、链接指向网盘。 */
@Serializable
class BbsmcFile(
    @SerialName("hashes")
    val hashes: Hash = Hash(),
    @SerialName("url")
    val url: String = "",
    @SerialName("filename")
    val fileName: String = "",
    @SerialName("primary")
    val primary: Boolean = false,
    @SerialName("size")
    val size: Long = 0L,
    @SerialName("file_type")
    val fileType: String? = null
) {
    @Serializable
    class Hash(
        @SerialName("sha1")
        val sha1: String? = null,
        @SerialName("sha512")
        val sha512: String? = null
    )

    /** 是不是能直接下载的文件：有文件名、有大小、链接是 http。 */
    fun isDirect(): Boolean =
        size > 0L && (url.startsWith("https://") || url.startsWith("http://"))
}

/**
 * 版本下载方式分流。
 * 有直链文件就走启动器内下载；没有就去网盘。
 */
sealed interface BbsmcDownload {
    /** 启动器内直接下载这个文件。 */
    data class Direct(val file: BbsmcFile) : BbsmcDownload

    /** 去网盘下载，[links] 至少一个。 */
    data class Disk(val links: List<BbsmcDiskUrl>) : BbsmcDownload

    /** 既没直链也没网盘链接，这个版本没法下。 */
    data object Unavailable : BbsmcDownload
}

/**
 * 分流判据（纯逻辑，可单测）：
 * - disk_only 为 true 时以网盘为准，哪怕 files 里塞了网盘链接也不当直链；
 * - 否则有直链文件就直链；
 * - 再没有就看 disk_urls；
 * - 都没有就是不可用。
 */
fun classifyBbsmcDownload(
    diskOnly: Boolean,
    diskUrls: List<BbsmcDiskUrl>,
    files: List<BbsmcFile>
): BbsmcDownload {
    val links = diskUrls.filter { it.url.isNotBlank() }.ifEmpty {
        // disk_only 但 disk_urls 为空时，files 里塞的网盘链接就是网盘入口，不能当直链下空文件
        if (diskOnly) files.filter { it.url.startsWith("http") && !it.isDirect() }
            .map { BbsmcDiskUrl("", it.url) } else emptyList()
    }
    val direct = files.firstOrNull { it.primary && it.isDirect() }
        ?: files.firstOrNull { it.isDirect() }
    return when {
        diskOnly && links.isNotEmpty() -> BbsmcDownload.Disk(links)
        direct != null -> BbsmcDownload.Direct(direct)
        links.isNotEmpty() -> BbsmcDownload.Disk(links)
        else -> BbsmcDownload.Unavailable
    }
}

/** BBSMC 搜索结果。字段与 Modrinth 一致，缺字段给默认值，不因单个字段缺失整页失败。 */
@Serializable
class BbsmcSearchResult(
    @SerialName("hits")
    val hits: Array<BbsmcProject> = emptyArray(),
    @SerialName("offset")
    val offset: Int = 0,
    @SerialName("limit")
    val limit: Int = 20,
    @SerialName("total_hits")
    val totalHits: Int = 0
) : PlatformSearchResult {
    @Serializable
    class BbsmcProject(
        @SerialName("project_id")
        val projectId: String = "",
        @SerialName("project_type")
        val projectType: String = "",
        @SerialName("slug")
        val slug: String? = null,
        @SerialName("author")
        val author: String = "",
        @SerialName("title")
        val title: String? = null,
        @SerialName("description")
        val description: String? = null,
        @SerialName("categories")
        val categories: Array<String>? = null,
        @SerialName("display_categories")
        val displayCategories: Array<String>? = null,
        @SerialName("versions")
        val versions: Array<String> = emptyArray(),
        @SerialName("downloads")
        val downloads: Long = 0L,
        @SerialName("follows")
        val follows: Long = 0L,
        @SerialName("icon_url")
        val iconUrl: String? = null
    ) : PlatformSearchData {
        override fun platform(): Platform = Platform.BBSMC
        override fun platformId(): String = projectId
        override fun platformTitle(): String = title ?: ""
        override fun platformDescription(): String = description ?: ""
        override fun platformAuthor(): String = author
        override fun platformIconUrl(): String? = iconUrl
        override fun platformDownloadCount(): Long = downloads
        override fun platformFollows(): Long = follows

        override fun platformModLoaders(): List<PlatformDisplayLabel>? {
            val loaders = (displayCategories ?: categories)
                ?.mapNotNull { name ->
                    ModrinthModLoaderCategory.entries.find { it.facetValue() == name }
                }
                ?.toSet()
                ?.takeIf { it.isNotEmpty() }
            return loaders?.sortedWith { o1, o2 -> o1.index() - o2.index() }
        }

        override fun platformCategories(classes: PlatformClasses): List<PlatformFilterCode>? {
            //BBSMC 类别多为中文自有类别，认不出的直接不显示，不硬套 Modrinth 类别。
            val mapped = (displayCategories ?: categories)
                ?.mapNotNull { it.mapModrinthCategory(classes) }
                ?.toSet()
                ?.takeIf { it.isNotEmpty() }
            return mapped?.sortedWith { o1, o2 -> o1.index() - o2.index() }
        }
    }

    override fun getAssetsPage(classes: PlatformClasses): AssetsPage {
        val safeLimit = limit.coerceAtLeast(1)
        return AssetsPage(
            pageNumber = offset / safeLimit + 1,
            pageIndex = offset,
            totalPage = (totalHits + safeLimit - 1) / safeLimit,
            isLastPage = (offset + safeLimit) >= totalHits,
            data = hits.map { it to classes.getTranslations().getModBySlugId(it.slug) }
        )
    }

    override fun processChineseSearchResults(
        searchFilter: String,
        classes: PlatformClasses
    ): PlatformSearchResult {
        val newHits = hits.toList()
            .searchRankWithChineseBias(searchFilter, classes) { it.slug }
            .toTypedArray()
        return BbsmcSearchResult(newHits, offset, limit, totalHits)
    }
}

/** BBSMC 单个项目详情。详情页复用现有布局，这里只供数据。 */
@Serializable
class BbsmcSingleProject(
    @SerialName("slug")
    val slug: String = "",
    @SerialName("title")
    val title: String = "",
    @SerialName("description")
    val description: String = "",
    @SerialName("categories")
    val categories: Array<String> = emptyArray(),
    @SerialName("body")
    val body: String = "",
    @SerialName("status")
    val status: String = "",
    @SerialName("additional_categories")
    val additionalCategories: Array<String> = emptyArray(),
    @SerialName("issues_url")
    val issuesUrl: String? = null,
    @SerialName("source_url")
    val sourceUrl: String? = null,
    @SerialName("wiki_url")
    val wikiUrl: String? = null,
    @SerialName("project_type")
    val projectType: String = "",
    @SerialName("downloads")
    val downloads: Long = 0L,
    @SerialName("icon_url")
    val iconUrl: String? = null,
    @SerialName("id")
    val id: String = "",
    @SerialName("followers")
    val followers: Long = 0L,
    @SerialName("game_versions")
    val gameVersions: Array<String> = emptyArray(),
    @SerialName("loaders")
    val loaders: Array<String> = emptyArray(),
    @SerialName("gallery")
    val gallery: Array<Gallery> = emptyArray()
) : PlatformProject {
    @Serializable
    class Gallery(
        @SerialName("url")
        val url: String = "",
        @SerialName("featured")
        val featured: Boolean = false,
        @SerialName("title")
        val title: String? = null,
        @SerialName("description")
        val description: String? = null
    )

    override fun platform(): Platform = Platform.BBSMC
    override fun platformId(): String = id

    override fun platformClasses(defaultClasses: PlatformClasses): PlatformClasses =
        projectType.mapModrinthType()?.platform ?: defaultClasses

    override fun platformSlug(): String = slug
    override fun platformIconUrl(): String? = iconUrl
    override fun platformTitle(): String = title
    override fun platformSummary(): String = description

    //详情接口不带作者名，搜索结果里有。详情页来源行只写 BBSMC 与原页链接，不编作者。
    override fun platformAuthor(): String? = null

    override fun platformDownloadCount(): Long = downloads
    override fun platformFollows(): Long = followers

    override fun platformModLoaders(): List<PlatformDisplayLabel>? {
        val mapped = loaders
            .mapNotNull { name ->
                ModrinthModLoaderCategory.entries.find { it.facetValue() == name }
            }
            .toSet()
            .takeIf { it.isNotEmpty() }
        return mapped?.sortedWith { o1, o2 -> o1.index() - o2.index() }
    }

    override fun checkClasses() {
        if (projectType.mapModrinthType() == null) throw UnsupportedClassesException(projectType)
    }

    override fun platformCategories(classes: PlatformClasses): List<PlatformFilterCode>? {
        val mapped = categories.take(4)
            .mapNotNull { it.mapModrinthCategory(classes) }
            .toSet()
            .takeIf { it.isNotEmpty() }
        return mapped?.sortedWith { o1, o2 -> o1.index() - o2.index() }
    }

    override fun platformUrls(defaultClasses: PlatformClasses): PlatformProject.Urls {
        return PlatformProject.Urls(
            projectUrl = bbsmcProjectUrl(slug.ifBlank { id }),
            sourceUrl = sourceUrl,
            issuesUrl = issuesUrl,
            wikiUrl = wikiUrl
        )
    }

    override fun platformScreenshots(): List<PlatformProject.Screenshot> =
        gallery.map { PlatformProject.Screenshot(it.url, it.title, it.description) }
}

/** BBSMC 版本。网盘包与直链包都在这里分流。 */
@Serializable
class BbsmcVersion(
    @SerialName("name")
    val name: String = "",
    @SerialName("version_number")
    val versionNumber: String = "",
    @SerialName("dependencies")
    val dependencies: Array<Dependency> = emptyArray(),
    @SerialName("game_versions")
    val gameVersions: Array<String> = emptyArray(),
    @SerialName("version_type")
    val versionType: PlatformReleaseType = PlatformReleaseType.RELEASE,
    @SerialName("loaders")
    val loaders: Array<String> = emptyArray(),
    @SerialName("featured")
    val featured: Boolean = false,
    @SerialName("status")
    val status: String = "",
    @SerialName("id")
    val id: String = "",
    @SerialName("project_id")
    val projectId: String = "",
    @SerialName("author_id")
    val authorId: String = "",
    @SerialName("date_published")
    val datePublished: String = "",
    @SerialName("downloads")
    val downloads: Long = 0L,
    @SerialName("files")
    val files: Array<BbsmcFile> = emptyArray(),
    /** 是否只有网盘。BBSMC 自有字段。 */
    @SerialName("disk_only")
    val diskOnly: Boolean = false,
    /** 网盘链接列表。BBSMC 自有字段。 */
    @SerialName("disk_urls")
    val diskUrls: Array<BbsmcDiskUrl> = emptyArray()
) : PlatformVersion {
    @Serializable
    class Dependency(
        @SerialName("version_id")
        val versionId: String? = null,
        @SerialName("project_id")
        val projectId: String? = null,
        @SerialName("file_name")
        val fileName: String? = null,
        @SerialName("dependency_type")
        val dependencyType: PlatformDependencyType = PlatformDependencyType.REQUIRED
    )

    /** 这个版本怎么下：直链、网盘、或不可用。 */
    fun download(): BbsmcDownload =
        when (val result = classifyBbsmcDownload(diskOnly, diskUrls.toList(), files.toList())) {
            //既没直链也没网盘链接（空链接/大小 0）：不能让安装器硬下空链接报英文错，
            //统一分流到详情页地址，用户点旁边的地址跳转进去下载。
            BbsmcDownload.Unavailable -> BbsmcDownload.Disk(
                listOf(BbsmcDiskUrl("", bbsmcProjectUrl(projectId)))
            )
            else -> result
        }

    /** 是不是网盘包。界面标「网盘」用。 */
    fun isDiskOnly(): Boolean = download() is BbsmcDownload.Disk

    private val directFile: BbsmcFile?
        get() = (download() as? BbsmcDownload.Direct)?.file

    //网盘包也要留在版本列表里让用户点，不能因为没直链文件就被过滤掉。
    override suspend fun initFile(currentProjectId: String): Boolean =
        download() !is BbsmcDownload.Unavailable

    override val isFileInitialized: Boolean get() = true

    override fun platform(): Platform = Platform.BBSMC
    override fun platformId(): String = id
    override fun platformDisplayName(): String = name.ifBlank { versionNumber }
    override fun platformFileName(): String = directFile?.let { file ->
        file.fileName.ifBlank {
            // 文件名缺失时从直链取，别让下载器拿 hash 当文件名
            java.net.URLDecoder.decode(file.url.substringAfterLast('/').substringBefore('?'), "UTF-8")
        }
    } ?: ""
    override fun platformGameVersion(): Array<String> = gameVersions

    override fun platformLoaders(): List<PlatformDisplayLabel> =
        loaders.mapNotNull { name ->
            ModrinthModLoaderCategory.entries.find { it.facetValue() == name }
        }

    override fun platformReleaseType(): PlatformReleaseType = versionType

    override fun platformDependencies(): List<PlatformVersion.PlatformDependency> =
        dependencies.mapNotNull { dependency ->
            PlatformVersion.PlatformDependency(
                platform = Platform.BBSMC,
                projectId = dependency.projectId ?: return@mapNotNull null,
                type = dependency.dependencyType,
                versionId = dependency.versionId
            )
        }

    override fun platformDownloadCount(): Long = downloads
    override fun platformDownloadUrl(): String = directFile?.url ?: ""
    override fun platformDatePublished(): Instant =
        parseInstantOrNull(datePublished) ?: Instant.EPOCH
    // BBSMC 直链 sha1 与 CDN 实际文件对不上（真机整合包/光影均复现校验失败），
    // 不能拿它拦截下载；大小校验仍在。等官方字段可信后再恢复。
    override fun platformSha1(): String? = null
    override fun platformFileSize(): Long = directFile?.size ?: 0L
    override fun platformVersion(): String = versionNumber
}
