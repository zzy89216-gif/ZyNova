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

/** API v2 全面开放校验单测：密钥硬边界与下载/启动钩子。 */
class PluginExtensionsTest {

    @Test
    fun downloadRuleRequiresHttpsBothEnds() {
        assertTrue(
            PluginExtensionValidation.validDownloadRule(
                "https://libraries.minecraft.net/",
                "https://mirror.example.com/libraries/"
            )
        )
        assertFalse(
            PluginExtensionValidation.validDownloadRule(
                "http://libraries.minecraft.net/",
                "https://mirror.example.com/"
            )
        )
        assertFalse(
            PluginExtensionValidation.validDownloadRule(
                "https://user:pass@evil.example.com/",
                "https://mirror.example.com/"
            )
        )
    }

    @Test
    fun jvmArgsRejectSecretBearingProperties() {
        assertTrue(PluginExtensionValidation.validJvmArg("-Xmx2G"))
        assertTrue(PluginExtensionValidation.validJvmArg("-Dexample.flag=1"))
        assertFalse(
            PluginExtensionValidation.validJvmArg("-Daccess_token=abc")
        )
        assertFalse(
            PluginExtensionValidation.validJvmArg("-Dapi_key=abc")
        )
        assertFalse(PluginExtensionValidation.validJvmArg("@args.txt"))
        assertFalse(PluginExtensionValidation.validJvmArg("-Xmx2G\n-evil"))
    }

    @Test
    fun expandDownloadUrlsKeepsOriginalFirst() {
        PluginExtensions.removePlugin("com.example.test")
        try {
            PluginExtensions.registerDownloadRule(
                PluginDownloadRule(
                    "com.example.test",
                    "https://libraries.minecraft.net/",
                    "https://mirror.example.com/libraries/"
                )
            )
            val expanded = PluginExtensions.expandDownloadUrls(
                listOf("https://libraries.minecraft.net/a.jar")
            )
            assertEquals(
                listOf(
                    "https://libraries.minecraft.net/a.jar",
                    "https://mirror.example.com/libraries/a.jar"
                ),
                expanded
            )
        } finally {
            PluginExtensions.removePlugin("com.example.test")
        }
    }

    @Test
    fun everyDomainKindMapsToARenderedSurface() {
        //全部开放不留保留项：每个领域 kind 都必须有渲染界面，
        //且落在白名单内；隐私面（keystore 等）不在白名单。
        PluginExtensions.DOMAIN_KINDS.forEach { kind ->
            val surface = PluginSurfaceMapping.surfaceForDomainKind(kind)
            assertTrue(
                "$kind -> $surface",
                PluginExtensionValidation.validSurface(surface)
            )
        }
        assertEquals(
            "download", PluginSurfaceMapping.ENGINE_SURFACE
        )
    }

    @Test
    fun surfacesAreWhitelisted() {
        assertTrue(PluginExtensionValidation.validSurface("download"))
        assertTrue(PluginExtensionValidation.validSurface("game_overlay"))
        assertFalse(PluginExtensionValidation.validSurface("keystore"))
    }
}
