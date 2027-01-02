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
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.assets.platform.SearchPlatform
import com.movtery.zalithlauncher.game.download.assets.platform.UnsupportedClassesException
import com.movtery.zalithlauncher.game.download.engine.downloadContentMismatch
import com.movtery.zalithlauncher.game.download.engine.hasArchiveHeader
import com.movtery.zalithlauncher.game.download.engine.isArchiveFileName
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.serialization.json.Json
import org.junit.Test

/**
 * BBSMC 纯逻辑单测：直链/网盘分流、网盘名、搜索参数、
 * 聚合搜索不含 BBSMC、真实接口样本解析。
 * 样本取自 2026-12-31 api.bbsmc.net 实测返回并裁剪。
 */
class BbsmcTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun disk(platform: String, url: String) = BbsmcDiskUrl(platform, url)
    private fun file(name: String, size: Long, url: String, primary: Boolean = true) =
        BbsmcFile(url = url, fileName = name, primary = primary, size = size)

    @Test
    fun diskOnlyGoesToDiskEvenThoughFilesContainDiskLink() {
        val result = classifyBbsmcDownload(
            diskOnly = true,
            diskUrls = listOf(
                disk("quark", "https://pan.quark.cn/s/abc"),
                disk("xunlei", "https://pan.xunlei.com/s/xyz?pwd=1234")
            ),
            files = listOf(file("", 0L, "https://pan.quark.cn/s/abc", primary = false))
        )
        assertTrue(result is BbsmcDownload.Disk)
        assertEquals(2, (result as BbsmcDownload.Disk).links.size)
        assertEquals("夸克网盘", result.links[0].displayName())
        assertEquals("迅雷网盘", result.links[1].displayName())
    }

    @Test
    fun directFileWinsWhenNotDiskOnly() {
        val result = classifyBbsmcDownload(
            diskOnly = false,
            diskUrls = listOf(disk("quark", "https://pan.quark.cn/s/abc")),
            files = listOf(file("pack.zip", 1024L, "https://cdn.bbsmc.net/pack.zip"))
        )
        assertTrue(result is BbsmcDownload.Direct)
        assertEquals("pack.zip", (result as BbsmcDownload.Direct).file.fileName)
    }

    @Test
    fun emptyFileNameOrZeroSizeIsNotDirect() {
        val result = classifyBbsmcDownload(
            diskOnly = false,
            diskUrls = emptyList(),
            files = listOf(
                file("", 1024L, "https://cdn.bbsmc.net/pack.zip"),
                file("pack.zip", 0L, "https://cdn.bbsmc.net/pack.zip")
            )
        )
        assertEquals(BbsmcDownload.Unavailable, result)
    }

    @Test
    fun diskUrlsUsedWhenNoDirectFile() {
        val result = classifyBbsmcDownload(
            diskOnly = false,
            diskUrls = listOf(disk("baidu", "https://pan.baidu.com/s/abc")),
            files = emptyList()
        )
        assertTrue(result is BbsmcDownload.Disk)
        assertEquals("百度网盘", (result as BbsmcDownload.Disk).links.first().displayName())
    }

    @Test
    fun unknownDiskKeepsOriginalName() {
        assertEquals("somepan", bbsmcDiskDisplayName("somepan"))
        assertEquals("网盘", bbsmcDiskDisplayName(""))
    }

    @Test
    fun aggregateSearchExcludesBbsmc() {
        assertFalse(Platform.BBSMC in SearchPlatform.ALL_PLATFORMS)
        assertEquals(SearchPlatform.BBSMC, SearchPlatform.of(Platform.BBSMC))
    }

    @Test
    fun searchParametersCarryTypeVersionAndPaging() {
        val params = bbsmcSearchParameters(
            query = "乌托邦",
            searchFilter = PlatformSearchFilter(
                searchName = "乌托邦",
                gameVersion = "1.20.1",
                index = 20,
                limit = 20
            ),
            platformClasses = PlatformClasses.MOD_PACK
        )
        assertEquals("乌托邦", params["query"])
        assertTrue(params["facets"]!!.contains("project_type:modpack"))
        assertTrue(params["facets"]!!.contains("versions:1.20.1"))
        assertEquals("20", params["offset"])
        assertEquals("20", params["limit"])
    }

    @Test(expected = UnsupportedClassesException::class)
    fun savesAreUnsupported() {
        bbsmcSearchParameters(
            query = "",
            searchFilter = PlatformSearchFilter(),
            platformClasses = PlatformClasses.SAVES
        )
    }

    @Test
    fun parsesRealSearchSample() {
        val sample = """
            {"hits":[{"project_id":"1p2TFl6X","project_type":"modpack","slug":"utopia-journey",
            "author":"Limit小火柴","title":"乌托邦探险之旅","description":"简介",
            "categories":["fabric","任务","冒险"],"versions":["1.20.1"],
            "downloads":2478782,"follows":2231,
            "icon_url":"https://cdn.bbsmc.net/icon.webp","license":"LicenseRef-All-Rights-Reserved"}],
            "offset":0,"limit":20,"total_hits":2121}
        """.trimIndent()
        val result = json.decodeFromString<BbsmcSearchResult>(sample)
        assertEquals(2121, result.totalHits)
        val hit = result.hits.first()
        assertEquals(Platform.BBSMC, hit.platform())
        assertEquals("乌托邦探险之旅", hit.platformTitle())
        assertEquals("Limit小火柴", hit.platformAuthor())
        assertEquals(2478782L, hit.platformDownloadCount())
    }

    @Test
    fun parsesRealDiskVersionSample() {
        val sample = """
            {"name":"乌托邦探险之旅3.5.2","version_number":"3.5.2","dependencies":[],
            "game_versions":["1.20.1"],"version_type":"beta","loaders":["fabric"],
            "featured":false,"status":"listed","id":"Vt03UhFi","project_id":"1p2TFl6X",
            "author_id":"someone","date_published":"2026-02-26T16:24:58.070251Z",
            "downloads":673498,
            "files":[{"hashes":{},"url":"https://pan.quark.cn/s/76148f08445c",
            "filename":"","primary":false,"size":0,"file_type":null}],
            "disk_only":true,
            "disk_urls":[{"platform":"quark","url":"https://pan.quark.cn/s/76148f08445c","display":"default"},
            {"platform":"xunlei","url":"https://pan.xunlei.com/s/VNwsxF?pwd=32zd","display":"default"}]}
        """.trimIndent()
        val version = json.decodeFromString<BbsmcVersion>(sample)
        assertTrue(version.isDiskOnly())
        val download = version.download()
        assertTrue(download is BbsmcDownload.Disk)
        assertEquals(2, (download as BbsmcDownload.Disk).links.size)
        assertEquals("", version.platformFileName())
        assertEquals("", version.platformDownloadUrl())
    }

    @Test
    fun parsesDirectVersionSample() {
        val sample = """
            {"name":"pack 1.0","version_number":"1.0","game_versions":["1.21.1"],
            "version_type":"release","loaders":["neoforge"],"id":"v1","project_id":"p1",
            "date_published":"2026-01-01T00:00:00Z","downloads":10,
            "files":[{"hashes":{"sha1":"abc"},"url":"https://cdn.bbsmc.net/pack.zip",
            "filename":"pack.zip","primary":true,"size":2048}],
            "disk_only":false,"disk_urls":[]}
        """.trimIndent()
        val version = json.decodeFromString<BbsmcVersion>(sample)
        assertFalse(version.isDiskOnly())
        assertEquals("pack.zip", version.platformFileName())
        assertEquals(2048L, version.platformFileSize())
        assertEquals(null, version.platformSha1())
    }

    @Test
    fun emptyUrlVersionFallsBackToDetailPage() {
        //光影手动选版曾报空 URL：没直链没网盘链接也要分流到详情页，不能硬下空链接
        val sample = """
            {"name":"shader 1.0","version_number":"1.0","game_versions":["26.3"],
            "loaders":["iris"],"id":"v2","project_id":"p2",
            "files":[{"url":"","filename":"","primary":true,"size":0}],
            "disk_only":false,"disk_urls":[]}
        """.trimIndent()
        val version = json.decodeFromString<BbsmcVersion>(sample)
        val download = version.download()
        assertTrue(download is BbsmcDownload.Disk)
        assertEquals("https://bbsmc.net/project/p2", (download as BbsmcDownload.Disk).links.first().url)
        assertEquals("", version.platformDownloadUrl())
    }

    @Test
    fun blankFilenameWithSizeIsStillDirect() {
        val result = classifyBbsmcDownload(
            diskOnly = false,
            diskUrls = emptyList(),
            files = listOf(file("", 2048L, "https://cdn.bbsmc.net/shader.zip"))
        )
        assertTrue(result is BbsmcDownload.Direct)
    }

    @Test
    fun guardPage55BytesIsRejected() {
        //BBSMC CDN 直链实测返回 55B 验证码拦截页，不是真文件
        val guard = "<script src=\"/_guard/html.js?js=captcha_html\"></script>"
        assertEquals(55, guard.toByteArray().size)
        val mismatch = downloadContentMismatch(
            fileName = "shader.zip",
            expectedSize = 1_000_000L,
            strictSizeCheck = true,
            downloadedBytes = 55L,
            header = guard.toByteArray().copyOf(4),
            requireArchiveHeader = true
        )
        assertTrue(mismatch != null && mismatch.contains("55"))
    }

    @Test
    fun sizeMismatchIsRejectedEvenWithZipHeader() {
        val mismatch = downloadContentMismatch(
            fileName = "pack.zip",
            expectedSize = 2048L,
            strictSizeCheck = true,
            downloadedBytes = 1024L,
            header = byteArrayOf('P'.code.toByte(), 'K'.code.toByte(), 3, 4),
            requireArchiveHeader = true
        )
        assertTrue(mismatch != null)
    }

    @Test
    fun realArchivePasses() {
        assertTrue(hasArchiveHeader(byteArrayOf('P'.code.toByte(), 'K'.code.toByte(), 3, 4)))
        assertFalse(hasArchiveHeader("<scr".toByteArray()))
        assertTrue(isArchiveFileName("a.mrpack"))
        assertTrue(isArchiveFileName("a.jar"))
        assertFalse(isArchiveFileName("a.png"))
        assertEquals(
            null,
            downloadContentMismatch(
                fileName = "pack.zip",
                expectedSize = 2048L,
                strictSizeCheck = true,
                downloadedBytes = 2048L,
                header = byteArrayOf('P'.code.toByte(), 'K'.code.toByte(), 3, 4),
                requireArchiveHeader = true
            )
        )
    }
}

