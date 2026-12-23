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
}
