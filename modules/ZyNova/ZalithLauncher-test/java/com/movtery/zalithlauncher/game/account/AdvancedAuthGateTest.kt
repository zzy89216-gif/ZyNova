/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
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
 */

package com.movtery.zalithlauncher.game.account

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

/** 正版登录优先门控单测。 */
class AdvancedAuthGateTest {

    @Test
    fun addAccountClickGoesStraightToMicrosoft() {
        assertEquals(
            AdvancedAuthGate.EntryAction.MICROSOFT_LOGIN,
            AdvancedAuthGate.onAddAccountClick()
        )
    }

    @Test
    fun advancedEntryHoldThresholdIs500Millis() {
        //0.5 秒，不是 5 秒
        assertEquals(500L, AdvancedAuthGate.ADVANCED_ENTRY_HOLD_MILLIS)
    }

    @Test
    fun advancedEntryShowsDisclaimerOnlyOnce() {
        //没同意过：先看免责声明
        assertEquals(
            AdvancedAuthGate.EntryAction.SHOW_DISCLAIMER,
            AdvancedAuthGate.onAdvancedEntry(disclaimerAccepted = false)
        )
        //同意过一次：之后直接进选择页，不再看
        assertEquals(
            AdvancedAuthGate.EntryAction.SHOW_SELECTION,
            AdvancedAuthGate.onAdvancedEntry(disclaimerAccepted = true)
        )
    }

    @Test
    fun existingAdvancedAccountForcedToReadOnceAfterUpdate() {
        //已有离线/第三方账号、还没同意：强制看一次
        assertTrue(
            AdvancedAuthGate.needsForcedDisclaimer(
                disclaimerAccepted = false, hasAdvancedAccount = true
            )
        )
        //同意过：不再强制
        assertFalse(
            AdvancedAuthGate.needsForcedDisclaimer(
                disclaimerAccepted = true, hasAdvancedAccount = true
            )
        )
        //只有正版账号：不弹
        assertFalse(
            AdvancedAuthGate.needsForcedDisclaimer(
                disclaimerAccepted = false, hasAdvancedAccount = false
            )
        )
    }

    @Test
    fun advancedAccountDetection() {
        //离线账号
        assertTrue(AdvancedAuthGate.isAdvancedAccount("Local", null))
        //第三方账号（带 otherBaseUrl）
        assertTrue(
            AdvancedAuthGate.isAdvancedAccount("SomeServer", "https://example.com/")
        )
        assertTrue(AdvancedAuthGate.isAdvancedAccount(null, "https://example.com/"))
        //正版账号不算，哪怕字段有残留
        assertFalse(AdvancedAuthGate.isAdvancedAccount("Microsoft", null))
        assertFalse(
            AdvancedAuthGate.isAdvancedAccount("Microsoft", "https://example.com/")
        )
        //无账号/字段为空不算
        assertFalse(AdvancedAuthGate.isAdvancedAccount(null, null))
        assertFalse(AdvancedAuthGate.isAdvancedAccount(null, "0"))
        assertFalse(AdvancedAuthGate.isAdvancedAccount(null, ""))
    }

    @Test
    fun proceedRequiresBottomAndAgreement() {
        assertFalse(AdvancedAuthGate.canProceed(scrolledToBottom = false, agreed = false))
        assertFalse(AdvancedAuthGate.canProceed(scrolledToBottom = false, agreed = true))
        assertFalse(AdvancedAuthGate.canProceed(scrolledToBottom = true, agreed = false))
        assertTrue(AdvancedAuthGate.canProceed(scrolledToBottom = true, agreed = true))
    }

    @Test
    fun cannotAgreeBeforeScrollingToBottom() {
        assertFalse(AdvancedAuthGate.canAgree(scrolledToBottom = false))
        assertTrue(AdvancedAuthGate.canAgree(scrolledToBottom = true))
    }

    @Test
    fun disclaimerStateIsFreshEveryTime() {
        val first = AdvancedAuthGate.freshDisclaimerState()
        assertFalse(first.scrolledToBottom)
        assertFalse(first.agreed)
        assertFalse(first.canProceed)
        //上一次同意过也不影响下一次的初始状态
        val agreed = first.copy(scrolledToBottom = true, agreed = true)
        assertTrue(agreed.canProceed)
        assertFalse(AdvancedAuthGate.freshDisclaimerState().canProceed)
    }
}
