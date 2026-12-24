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

package com.movtery.zalithlauncher.home.dsl

import com.movtery.zalithlauncher.plugin.PluginWorkshop
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import junit.framework.TestCase.fail
import org.junit.Test

/**
 * 自定义主页 DSL 与工坊汇总索引的纯逻辑单测：
 * 内置模板/预设必须全部能解析、护栏自动修正生效、坏布局人话报错、
 * 工坊索引坏记录只跳过不拖垮整表。真机渲染不在此覆盖。
 */
class HomeDslTest {

    @Test
    fun allTemplatesAndPresetsParse() {
        for ((name, json) in HomeDsl.TEMPLATES) {
            val layout = HomeDsl.parse(json)
            assertTrue("$name 应有组件", layout.nodes.isNotEmpty())
        }
    }

    @Test
    fun shellPresetsHaveExpectedPositions() {
        assertEquals(
            "left",
            HomeDsl.parse(HomeDsl.PRESET_LEFT_SIDEBAR).shell?.sidebar?.position
        )
        assertEquals(
            "bottom",
            HomeDsl.parse(HomeDsl.PRESET_BOTTOM_NAV).shell?.sidebar?.position
        )
        val minimal = HomeDsl.parse(HomeDsl.PRESET_MINIMAL_SHELL)
        assertEquals("hidden", minimal.shell?.sidebar?.position)
        //极简预设顶栏保留 settings，不触发自动保留警告
        assertTrue(minimal.warnings.isEmpty())
    }

    @Test
    fun settingsEntryAutoRetainedWhenAllHidden() {
        val layout = HomeDsl.parse(
            """
            {
              "name": "藏设置测试",
              "shell": {
                "sidebar": { "position": "hidden", "items": [] },
                "launchButton": { "position": "bottom_center" },
                "topBar": { "show": false, "actions": [] }
              },
              "layout": [ { "type": "title", "text": "你好" } ]
            }
            """.trimIndent()
        )
        assertTrue(layout.warnings.any { it.contains("设置入口") })
        assertTrue(layout.shell!!.topBar.show)
        assertTrue(layout.shell.topBar.actions.any { it.nav == "settings" })
    }

    @Test
    fun homeOnlyWithoutLaunchActionWarns() {
        val layout = HomeDsl.parse(
            """
            {
              "shell": {
                "sidebar": { "position": "left", "items": ["home", "settings"] },
                "launchButton": { "position": "home_only" }
              },
              "layout": [ { "type": "text", "text": "没有启动按钮" } ]
            }
            """.trimIndent()
        )
        assertTrue(layout.warnings.any { it.contains("home_only") })
    }

    @Test
    fun unknownComponentErrorIsHumanReadable() {
        try {
            HomeDsl.parse(
                """{ "layout": [ { "type": "banana", "text": "x" } ] }"""
            )
            fail("未知组件应抛错")
        } catch (e: HomeDslException) {
            assertTrue(e.message!!.contains("layout[0].type"))
            assertTrue(e.message!!.contains("banana"))
        }
    }

    @Test
    fun workshopIndexSkipsBadRecords() {
        val good = """
            {
              "file": "好插件.json", "name": "好插件", "description": "d",
              "author": "a", "packageName": "com.example.good",
              "versionName": "1.0", "versionCode": 1,
              "downloadUrl": "https://github.com/a/b/releases/download/v1/b.apk",
              "certSha256": "${"AA:".repeat(31)}AA"
            }
        """.trimIndent()
        val bad = """
            {
              "file": "坏插件.json", "name": "坏插件", "description": "d",
              "author": "a", "packageName": "not a package",
              "versionName": "1.0", "versionCode": 1,
              "downloadUrl": "https://evil.example/b.apk",
              "certSha256": "xyz"
            }
        """.trimIndent()
        val result = PluginWorkshop.parseIndex(
            """{ "version": 1, "plugins": [ $good, $bad ] }"""
        )
        assertEquals(1, result.plugins.size)
        assertEquals("好插件", result.plugins[0].name)
        assertEquals(1, result.failedCount)
        assertEquals(2, result.totalCount)
    }

    @Test
    fun workshopIndexEmptyIsValid() {
        val result = PluginWorkshop.parseIndex(
            """{ "version": 1, "plugins": [] }"""
        )
        assertTrue(result.plugins.isEmpty())
        assertEquals(0, result.totalCount)
    }

    @Test
    fun skinPreviewParsesWithDefaultsAndOptions() {
        val layout = HomeDsl.parse(
            """
            { "layout": [
              { "type": "skin_preview", "height": 320, "animation": "walk",
                "rotate": true, "cape": false },
              { "type": "skin_preview" }
            ] }
            """.trimIndent()
        )
        val first = layout.nodes[0]
        assertEquals("skin_preview", first.type)
        assertEquals(320, first.height)
        assertEquals("walk", first.animation)
        assertEquals(true, first.rotate)
        assertEquals(false, first.cape)
        //缺省动画 idle，rotate/cape 未写为 null（渲染层按 false/true 处理）
        assertEquals("idle", layout.nodes[1].animation)
        assertEquals(null, layout.nodes[1].rotate)
        assertEquals(null, layout.nodes[1].cape)
    }

    @Test
    fun skinPreviewRejectsBadPropsAndOverflow() {
        fun expectFail(json: String, keyword: String) {
            try {
                HomeDsl.parse(json)
                fail("应抛错：$keyword")
            } catch (e: HomeDslException) {
                assertTrue(
                    "报错应含「$keyword」，实际：${e.message}",
                    e.message!!.contains(keyword)
                )
            }
        }
        //坏动画
        expectFail(
            """{ "layout": [ { "type": "skin_preview", "animation": "dance" } ] }""",
            "animation"
        )
        //rotate 写成字符串
        expectFail(
            """{ "layout": [ { "type": "skin_preview", "rotate": "yes" } ] }""",
            "rotate"
        )
        //不许传皮肤地址
        expectFail(
            """{ "layout": [ { "type": "skin_preview", "src": "https://x.example/s.png" } ] }""",
            "src"
        )
        //高度超限（通用 height 校验 24..600）
        expectFail(
            """{ "layout": [ { "type": "skin_preview", "height": 9999 } ] }""",
            "height"
        )
        //一页最多 2 个（含嵌套）
        expectFail(
            """
            { "layout": [
              { "type": "skin_preview" },
              { "type": "column", "children": [
                { "type": "skin_preview" }, { "type": "skin_preview" }
              ] }
            ] }
            """.trimIndent(),
            "上限"
        )
    }
}
