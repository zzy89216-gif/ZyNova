/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — 首次启动引导状态
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 */
package com.movtery.zalithlauncher.onboarding

import com.movtery.zalithlauncher.setting.AllSettings

/**
 * 首次启动引导（EULA / 隐私政策 / 第三方声明 / 教程 / 年龄确认）状态。
 *
 * 需要重新同意的条件（任一）：
 * 1. 从未同意过；
 * 2. **条款内容版本变化**（[CURRENT_LEGAL_VERSION]，只有法律文本实质变更时才提升）；
 * 3. 从未确认过年龄段。
 *
 * ⚠️ 与 28.1.0 的行为差异（维护者 2026-11 明确要求）：
 * - 以前 `CURRENT_LEGAL_VERSION` 直接取 `BuildConfig.VERSION_NAME`，**每次发版**都强制所有用户
 *   重读三份条款。用户反馈这是纯打扰：应用升级 ≠ 政策更新。
 * - 现在条款版本**独立于应用版本**，只在法律文本真的改了才手动提升；
 * - 系统语言 / 时区变化**不再**触发重新同意（只记录签名，用于选择哪一种语言/地区的文本）。
 *
 * ⚠️ 条款更新时老用户的路径（维护者 2026-12-22 明确要求）：
 * - 条款版本变化 → 老用户升级后**重新走一遍三个初始页面**（三份条款逐份确认）；
 * - **年龄验证不重走**：已确认过年龄段的老用户跳过年龄选择，保留原年龄段
 *   （[needsAgeConfirmation] 为 false，[recordAcceptance] 传入原 [isMinor] 值）；
 * - 只有新用户（从未确认过年龄段）才走年龄验证，流程为三份条款 + 年龄选择；
 * - 已确认当前版本条款的用户不再重复弹出。
 */
object OnboardingState {

    /**
     * 当前生效的条款版本。
     *
     * 规则：
     * - **不要**改回 `BuildConfig.VERSION_NAME`；
     * - 只有 EULA / 隐私政策 / 第三方声明 / 地区条款发生**实质变更**时才提升这里；
     * - 提升后所有用户会被强制重新阅读并同意三份文档（这是预期行为），
     *   但已确认过年龄段的老用户**不**再走年龄验证。
     *
     * `GPL-3.0-AT-2026-12-22` 是 2026-12-22 许可证变更为 GPL-3.0 + 第七条附加条款（删除 NO CLAUDE/GPLNC）时的条款版本：
     * 老用户（存量版本 `28.1.0`）升级后重新确认三份条款，年龄段保留。
     */
    const val CURRENT_LEGAL_VERSION: String = "GPL-3.0-AT-2026-12-22"

    /**
     * 是否需要展示引导（纯逻辑，便于单测）：
     * 未同意、未确认年龄、或已同意的条款版本不是当前版本，任一成立即需要。
     */
    fun needsOnboarding(
        accepted: Boolean,
        ageConfirmed: Boolean,
        acceptedLegalVersion: String
    ): Boolean {
        if (!accepted) return true
        if (!ageConfirmed) return true
        if (acceptedLegalVersion != CURRENT_LEGAL_VERSION) return true
        return false
    }

    fun needsOnboarding(): Boolean = needsOnboarding(
        accepted = AllSettings.onboardingAccepted.getValue(),
        ageConfirmed = AllSettings.onboardingAgeConfirmed.getValue(),
        acceptedLegalVersion = AllSettings.onboardingLegalVersion.getValue()
    )

    /**
     * 是否需要走年龄验证步（纯逻辑，便于单测）：
     * 只有从未确认过年龄段的新用户需要；老用户条款重确认时跳过，年龄段保留。
     */
    fun needsAgeConfirmation(ageConfirmed: Boolean): Boolean = !ageConfirmed

    fun needsAgeConfirmation(): Boolean =
        needsAgeConfirmation(AllSettings.onboardingAgeConfirmed.getValue())

    /**
     * 本机是否已有「老用户」记录（纯逻辑，便于单测）。
     *
     * 判据（任一成立即老用户）：
     * - 已同意过条款（[accepted]）；
     * - 已确认过年龄段（[ageConfirmed]）；
     * - 存有已同意的条款版本记录（[acceptedLegalVersion] 非空）；
     * - 启动器设置存储里已有其它键（[hasOtherStoredSettings]）——
     *   兜底条款流程上线前就装过、或备份恢复带回设置的老用户，
     *   他们没有 onboarding 记录，但显然不是新装。
     *
     * 全新安装在首次启动、任何设置落盘之前，四项皆空。
     */
    fun hasExistingUserRecord(
        accepted: Boolean,
        ageConfirmed: Boolean,
        acceptedLegalVersion: String,
        hasOtherStoredSettings: Boolean
    ): Boolean {
        if (accepted) return true
        if (ageConfirmed) return true
        if (acceptedLegalVersion.isNotBlank()) return true
        return hasOtherStoredSettings
    }

    /**
     * 「新版主界面」开关的首次默认值（纯逻辑，便于单测）：
     * 新用户（无既有记录）默认开，老用户升级默认关、保持旧版不变。
     * 只在该设置键尚不存在时算一次并落盘，之后以用户选择为准。
     */
    fun defaultUseNewMainInterface(
        accepted: Boolean,
        ageConfirmed: Boolean,
        acceptedLegalVersion: String,
        hasOtherStoredSettings: Boolean
    ): Boolean = !hasExistingUserRecord(
        accepted = accepted,
        ageConfirmed = ageConfirmed,
        acceptedLegalVersion = acceptedLegalVersion,
        hasOtherStoredSettings = hasOtherStoredSettings
    )

    /** 已确认的年龄段是否为未成年（老用户重确认条款时原样保留，不重置） */
    fun isMinor(): Boolean = AllSettings.onboardingIsMinor.getValue()

    /**
     * 是否受未成年时段限制：仅自报未成年且所在地区启用时段规则
     * （中国大陆，[LegalRegion.playTimeWindow]）时限制；地区判定
     * 失败（null）时保守按限制处理。其他地区按当地法律需监护人
     * 同意，不设时段限制，与法律正文口径一致。
     */
    fun needsTimeLimit(): Boolean {
        if (!AllSettings.onboardingIsMinor.getValue()) return false
        val region = RegionGate.region() ?: return true
        return region.playTimeWindow
    }

    /**
     * 用户点击进入时调用：把当前条款版本与语言/时区签名落盘。
     *
     * 老用户重确认条款时传入原 [isMinor] 值，年龄段与年龄确认状态原样保留；
     * 新用户传入其在年龄步选择的年龄段。
     */
    fun recordAcceptance(isMinor: Boolean) {
        // 只写下面 5 个引导状态字段：重走三页不清除、不重置任何用户配置，
        // 账号、实例、按键映射及其余设置原样保留（老用户迁移兜底）。
        // 触发条件只看已确认条款版本标记：等于当前版本永不重弹，
        // 仅当 CURRENT_LEGAL_VERSION 实质提升（已确认版本低于当前）才重走。
        AllSettings.onboardingAccepted.save(true)
        AllSettings.onboardingIsMinor.save(isMinor)
        AllSettings.onboardingAgeConfirmed.save(true)
        AllSettings.onboardingLegalVersion.save(CURRENT_LEGAL_VERSION)
        // 只做记录：用于下次展示时选对应语言/地区的文本，不再作为「重新同意」的触发条件
        AllSettings.onboardingLocaleSignature.save(RegionGate.signature())
    }
}
