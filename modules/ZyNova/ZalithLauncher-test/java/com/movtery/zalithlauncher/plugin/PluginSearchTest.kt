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

package com.movtery.zalithlauncher.plugin

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

/**
 * 插件搜索纯逻辑单测：空查询不过滤、名称 / 简介 / 作者 / 包名
 * 命中、不分大小写、多关键词 AND、中文关键词、无命中为空。
 */
class PluginSearchTest {

    private fun installed(
        label: String,
        packageName: String,
        description: String = ""
    ) = PluginStatus(
        plugin = DiscoveredPlugin(
            packageName = packageName,
            label = label,
            versionName = "1.0",
            versionCode = 1,
            apiVersion = 1,
            serviceClass = "$packageName.Service",
            pageClass = "",
            capabilities = emptySet(),
            certSha256 = "",
            description = description
        ),
        state = PluginLoadState.DISABLED
    )

    private fun workshop(
        name: String,
        packageName: String,
        author: String,
        description: String = ""
    ) = WorkshopPlugin(
        name = name,
        description = description,
        author = author,
        packageName = packageName,
        versionName = "2.0",
        versionCode = 2,
        downloadUrl = "https://example.com/plugin.apk",
        certSha256 = "",
        homepage = null
    )

    private val installedList = listOf(
        installed("星空主页", "com.example.starhome", "给首界面换上星空背景"),
        installed("Weather Card", "com.example.weather", "Shows the weather"),
        installed("皮肤预览", "org.sample.skin", "")
    )

    private val workshopList = listOf(
        workshop("星空主页", "com.example.starhome", "zzy", "给首界面换上星空背景"),
        workshop("Weather Card", "com.example.weather", "Alice", "Shows the weather")
    )

    @Test
    fun emptyOrBlankQueryKeepsEverything() {
        assertEquals(installedList, PluginSearch.filterInstalled(installedList, ""))
        assertEquals(installedList, PluginSearch.filterInstalled(installedList, "   "))
        assertEquals(workshopList, PluginSearch.filterWorkshop(workshopList, ""))
        assertTrue(PluginSearch.matches("", listOf("anything")))
    }

    @Test
    fun installedMatchesNameDescriptionAndPackage() {
        assertEquals(
            listOf(installedList[0]),
            PluginSearch.filterInstalled(installedList, "星空")
        )
        assertEquals(
            listOf(installedList[0]),
            PluginSearch.filterInstalled(installedList, "背景")
        )
        assertEquals(
            listOf(installedList[2]),
            PluginSearch.filterInstalled(installedList, "org.sample")
        )
    }

    @Test
    fun matchingIsCaseInsensitiveSubstring() {
        assertEquals(
            listOf(installedList[1]),
            PluginSearch.filterInstalled(installedList, "WEATHER")
        )
        assertEquals(
            listOf(workshopList[1]),
            PluginSearch.filterWorkshop(workshopList, "eath")
        )
    }

    @Test
    fun workshopAlsoMatchesAuthor() {
        assertEquals(
            listOf(workshopList[1]),
            PluginSearch.filterWorkshop(workshopList, "alice")
        )
        assertEquals(
            listOf(workshopList[0]),
            PluginSearch.filterWorkshop(workshopList, "zzy")
        )
    }

    @Test
    fun multipleTokensMustAllMatchAcrossFields() {
        //名称命中一个词、作者命中另一个词，合起来才算命中
        assertEquals(
            listOf(workshopList[1]),
            PluginSearch.filterWorkshop(workshopList, "weather alice")
        )
        assertTrue(PluginSearch.filterWorkshop(workshopList, "weather zzy").isEmpty())
        assertTrue(PluginSearch.filterInstalled(installedList, "星空 weather").isEmpty())
    }

    @Test
    fun noMatchReturnsEmpty() {
        assertTrue(PluginSearch.filterInstalled(installedList, "不存在的插件").isEmpty())
        assertTrue(PluginSearch.filterWorkshop(workshopList, "不存在的插件").isEmpty())
        assertFalse(PluginSearch.matches("xyz", listOf("abc", "def")))
    }
}
