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

package com.movtery.zalithlauncher.announcement

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

/** 公告解析/过滤纯逻辑单测：模式、已读、窗口、链接安全。 */
class AnnouncementTest {

    private fun json(
        id: String = "a1",
        enabled: Boolean = true,
        mode: String = "once",
        extra: String = ""
    ) = """
        {"id":"$id","enabled":$enabled,"mode":"$mode",
         "title":"标题","body":"正文"$extra}
    """.trimIndent()

    private fun parse(
        raw: String,
        readIds: Collection<String> = emptyList(),
        session: Collection<String> = emptyList(),
        now: Long = 1_800_000_000_000L,
        version: Long = 287900L
    ) = AnnouncementManager.parse(raw, now, version, readIds, session)

    @Test
    fun onceShowsUntilRead() {
        assertEquals("a1", parse(json())?.id)
        assertNull(parse(json(), readIds = listOf("a1")))
        //换新 id 是新公告，已读旧 id 不影响
        assertEquals("a2", parse(json(id = "a2"), readIds = listOf("a1"))?.id)
    }

    @Test
    fun alwaysIgnoresReadButNotSessionDismiss() {
        val raw = json(mode = "always")
        assertEquals("a1", parse(raw, readIds = listOf("a1"))?.id)
        assertNull(parse(raw, session = listOf("a1")))
    }

    @Test
    fun disabledAndBadContentNeverShow() {
        assertNull(parse(json(enabled = false)))
        assertNull(parse(json(mode = "sometimes")))
        assertNull(parse(json(extra = ""","buttonUrl":"http://example.com"""")))
        assertNull(parse("not json"))
        assertNull(parse(json(id = "bad id!")))
    }

    @Test
    fun timeAndVersionWindows() {
        val future = json(
            extra = ""","startsAt":"2999-01-01T00:00:00+08:00""""
        )
        assertNull(parse(future))
        val past = json(
            extra = ""","endsAt":"2000-01-01T00:00:00+08:00""""
        )
        assertNull(parse(past))
        assertNull(parse(json(extra = ""","minVersionCode":999999""")))
        assertNull(parse(json(extra = ""","maxVersionCode":1""")))
        assertEquals(
            "a1",
            parse(json(extra = ""","minVersionCode":287500,"maxVersionCode":999999"""))?.id
        )
    }

    @Test
    fun customFontParsedAndBadFontIgnored() {
        val sha = "a".repeat(64)
        val good = json(
            extra = ",\"font\":{\"family\":\"MyFont\"," +
                "\"url\":\"https://example.com/my.ttf\"," +
                "\"sha256\":\"$sha\"}"
        )
        assertEquals("MyFont", parse(good)?.font?.family)
        assertEquals(sha, parse(good)?.font?.sha256)
        //字体不合规只忽略字体，公告本身照常弹
        val bad = json(
            extra = ",\"font\":{\"family\":\"MyFont\"," +
                "\"url\":\"http://example.com/my.ttf\"," +
                "\"sha256\":\"$sha\"}"
        )
        assertEquals("a1", parse(bad)?.id)
        assertNull(parse(bad)?.font)
    }

    @Test
    fun httpsButtonKept() {
        val parsed = parse(
            json(extra = ""","buttonText":"详情","buttonUrl":"https://example.com/x"""")
        )
        assertEquals("详情", parsed?.buttonText)
        assertEquals("https://example.com/x", parsed?.buttonUrl)
    }
}
