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
    fun advancedEntryShowsDisclaimerFirst() {
        assertEquals(
            AdvancedAuthGate.EntryAction.SHOW_DISCLAIMER,
            AdvancedAuthGate.onAdvancedEntry()
        )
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
