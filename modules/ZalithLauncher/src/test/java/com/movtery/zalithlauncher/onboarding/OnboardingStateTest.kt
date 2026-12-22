/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — 条款版本与年龄验证路径：纯 JVM 单测
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 */
package com.movtery.zalithlauncher.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingStateTest {

    @Test
    fun legalVersionIsCurrent() {
        assertEquals("GPL-3.0-AT-2026-12-22", OnboardingState.CURRENT_LEGAL_VERSION)
    }

    /** 老用户升级：已同意旧条款（28.1.0）且已确认年龄 → 重新走三份条款，但不重走年龄验证 */
    @Test
    fun existingUserReconfirmsTermsButSkipsAge() {
        assertTrue(
            OnboardingState.needsOnboarding(
                accepted = true,
                ageConfirmed = true,
                acceptedLegalVersion = "28.1.0"
            )
        )
        assertFalse(OnboardingState.needsAgeConfirmation(ageConfirmed = true))
    }

    /** 新用户：从未同意、从未确认年龄 → 三份条款 + 年龄验证都要走 */
    @Test
    fun newUserDoesTermsAndAge() {
        assertTrue(
            OnboardingState.needsOnboarding(
                accepted = false,
                ageConfirmed = false,
                acceptedLegalVersion = ""
            )
        )
        assertTrue(OnboardingState.needsAgeConfirmation(ageConfirmed = false))
    }

    /** 中途退出：同意过条款但没确认年龄 → 仍需引导，且要走年龄验证 */
    @Test
    fun acceptedButAgeNotConfirmedStillNeedsAge() {
        assertTrue(
            OnboardingState.needsOnboarding(
                accepted = true,
                ageConfirmed = false,
                acceptedLegalVersion = OnboardingState.CURRENT_LEGAL_VERSION
            )
        )
        assertTrue(OnboardingState.needsAgeConfirmation(ageConfirmed = false))
    }

    /** 已确认当前版本条款 → 不再重复弹出 */
    @Test
    fun currentVersionAcceptedDoesNotRepeat() {
        assertFalse(
            OnboardingState.needsOnboarding(
                accepted = true,
                ageConfirmed = true,
                acceptedLegalVersion = OnboardingState.CURRENT_LEGAL_VERSION
            )
        )
        assertFalse(OnboardingState.needsAgeConfirmation(ageConfirmed = true))
    }

    /** 兜底：已确认版本等于当前标记时永不重弹；小改文案不提升标记即不折磨老用户 */
    @Test
    fun confirmedCurrentMarkerNeverReprompts() {
        assertFalse(
            OnboardingState.needsOnboarding(
                accepted = true,
                ageConfirmed = true,
                acceptedLegalVersion = OnboardingState.CURRENT_LEGAL_VERSION
            )
        )
    }
}
