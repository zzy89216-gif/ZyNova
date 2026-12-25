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

import com.movtery.zalithlauncher.home.dsl.PythonHomeStore
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import junit.framework.TestCase.fail
import org.junit.Test
import java.util.concurrent.CancellationException

/**
 * 插件审查修复的纯逻辑单测：文本清洗（控制符 / bidi / 零宽）、
 * 多签名指纹集合归一化与短码。IPC / 连接状态机需真机验证，
 * 不在此覆盖。
 */
class PluginSecurityTest {

    @Test
    fun sanitizeStripsControlBidiAndZeroWidth() {
        val dirty = "标\u0000题\u202Eevil\u2066x\u200B\uFEFF\n第二行\t制表"
        assertEquals("标题evilx 第二行 制表", PluginText.sanitize(dirty, 80))
    }

    @Test
    fun sanitizeTruncatesAndTrims() {
        assertEquals("abc", PluginText.sanitize("  abcdef  ", 3))
        assertEquals("", PluginText.sanitize(null, 80))
        assertEquals("", PluginText.sanitize("\u0001\u202E", 80))
    }

    @Test
    fun hasUnsafeDetectsControlAndBidi() {
        assertTrue(PluginText.hasUnsafe("instance\u202Ename"))
        assertTrue(PluginText.hasUnsafe("instance\nname"))
        assertFalse(PluginText.hasUnsafe("正常实例-1.21"))
    }

    @Test
    fun normalizeFingerprintComparesSignerSets() {
        val a = "AA:BB:CC"
        val b = "dd:ee:ff"
        //集合顺序 / 大小写 / 冒号不同判等
        assertEquals(
            PluginDiscovery.normalizeFingerprint("$a+$b"),
            PluginDiscovery.normalizeFingerprint("DDEEFF+AABBCC")
        )
        //任一签名者不同判不等；单签名与多签名判不等
        assertFalse(
            PluginDiscovery.normalizeFingerprint("$a+$b") ==
                PluginDiscovery.normalizeFingerprint("$a+11:22:33")
        )
        assertFalse(
            PluginDiscovery.normalizeFingerprint(a) ==
                PluginDiscovery.normalizeFingerprint("$a+$b")
        )
        assertEquals("", PluginDiscovery.normalizeFingerprint(""))
    }

    @Test
    fun certShortShowsFirstSignerAndCount() {
        val plugin = DiscoveredPlugin(
            packageName = "com.example.plugin",
            label = "示例",
            versionName = "1.0",
            versionCode = 1,
            apiVersion = 1,
            serviceClass = "com.example.plugin.Service",
            pageClass = "",
            capabilities = emptySet(),
            certSha256 = "AA:BB:CC:DD:EE:FF:00:11:22:33:44:55+66:77:88:99"
        )
        assertEquals("AABBCCDD…4455 (+1)", plugin.certShort)
        assertEquals("", plugin.copy(certSha256 = "").certShort)
    }

    @Test
    fun blocklistOnlyMatchesRemovedCrashPlugin() {
        //已下架的 ZL2 风格主页熔断；空/空白/其他包名不误伤
        assertTrue(PluginBlocklist.isBlocked("com.zynova.plugin.zl2home"))
        assertFalse(PluginBlocklist.isBlocked("com.zynova.plugin.sample"))
        assertFalse(PluginBlocklist.isBlocked("com.zynova.plugin.zl2home2"))
        assertFalse(PluginBlocklist.isBlocked(""))
        assertFalse(PluginBlocklist.isBlocked("  "))
        assertFalse(PluginBlocklist.isBlocked(null))
    }

    @Test
    fun isolationSkipsStaticInitFailureAndKeepsOthers() {
        //复现崩溃形态：静态初始化里对 null 调 getClass() 的 NPE
        val failures = mutableListOf<Throwable>()
        val results = listOf("bad", "good").mapNotNull { name ->
            PluginFailureIsolation.runOrNull(
                onFailure = { failures.add(it) }
            ) {
                if (name == "bad") {
                    throw ExceptionInInitializerError(
                        NullPointerException(
                            "Attempt to invoke virtual method " +
                                "'java.lang.Class java.lang.Object.getClass()' " +
                                "on a null object reference"
                        )
                    )
                }
                name
            }
        }
        //坏插件被跳过并记录原因，好插件照常加载
        assertEquals(listOf("good"), results)
        assertEquals(1, failures.size)
        assertTrue(failures[0] is ExceptionInInitializerError)

        //类已被毒化后后续触碰的 NoClassDefFoundError 同样隔离
        assertNull(
            PluginFailureIsolation.runOrNull(onFailure = {}) {
                throw NoClassDefFoundError("com.example.Poisoned")
            }
        )
        //记录原因的回调自己抛异常也不能二次崩溃
        assertNull(
            PluginFailureIsolation.runOrNull(
                onFailure = { throw IllegalStateException("log failed") }
            ) { throw IllegalStateException("plugin failed") }
        )
    }

    @Test
    fun isolationRethrowsCancellationAndVmErrors() {
        try {
            PluginFailureIsolation.runOrNull(onFailure = {}) {
                throw CancellationException("cancelled")
            }
            fail("取消必须上抛")
        } catch (_: CancellationException) {
            //预期
        }
        try {
            PluginFailureIsolation.runOrNull(onFailure = {}) {
                throw StackOverflowError()
            }
            fail("真正的虚拟机错误必须上抛")
        } catch (_: StackOverflowError) {
            //预期
        }
    }

    @Test
    fun workshopIndexSkipsBlockedPluginFromStaleCache() {
        //CDN/本地缓存旧索引仍带着已下架插件时，解析直接跳过它，
        //只剩测试插件，工坊不再给它下载入口
        fun record(file: String, name: String, pkg: String) = """
            {
              "file": "$file", "name": "$name", "description": "d",
              "author": "a", "packageName": "$pkg",
              "versionName": "1.0", "versionCode": 1,
              "downloadUrl": "https://github.com/a/b/releases/download/v1/b.apk",
              "certSha256": "${"AA:".repeat(31)}AA"
            }
        """.trimIndent()
        val result = PluginWorkshop.parseIndex(
            """{ "version": 1, "plugins": [
                ${record("ZL2.json", "ZL2", "com.zynova.plugin.zl2home")},
                ${record("好插件.json", "好插件", "com.zynova.plugin.sample")}
            ] }"""
        )
        assertEquals(1, result.plugins.size)
        assertEquals("com.zynova.plugin.sample", result.plugins[0].packageName)
        assertEquals(1, result.failedCount)
        assertEquals(2, result.totalCount)
    }

    @Test
    fun pythonHomeInitialScriptIsNotNull() {
        //对象初始化顺序回归：初始 State.script 必须是默认脚本，
        //不能因为 DEFAULT_SCRIPT 排在 _state 后面而实际为 null
        assertTrue(PythonHomeStore.DEFAULT_SCRIPT.isNotEmpty())
        assertEquals(
            PythonHomeStore.DEFAULT_SCRIPT,
            PythonHomeStore.state.value.script
        )
    }
}
