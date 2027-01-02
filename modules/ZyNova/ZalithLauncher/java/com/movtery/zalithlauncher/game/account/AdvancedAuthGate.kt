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

/**
 * 正版登录优先：添加账号的默认动作与高级入口门控（纯逻辑，供单测）。
 *
 * - 默认动作永远是 Microsoft 正版登录；
 * - 高级入口每次都必须先完整阅读免责声明：滑到底部并勾选同意，
 *   「下一步」才可用；同意状态不保存、不记住，下次重新走。
 */
object AdvancedAuthGate {

    /** 高级入口的按住门槛：500 毫秒（0.5 秒）。 */
    const val ADVANCED_ENTRY_HOLD_MILLIS: Long = 500L

    enum class EntryAction {
        /** 直接进入 Microsoft 正版登录 */
        MICROSOFT_LOGIN,

        /** 先展示免责声明，确认后才显示选择页 */
        SHOW_DISCLAIMER,
    }

    /** 普通点击添加账号：直接正版登录。 */
    fun onAddAccountClick(): EntryAction = EntryAction.MICROSOFT_LOGIN

    /** 高级入口：先免责声明，不直接显示选择页。 */
    fun onAdvancedEntry(): EntryAction = EntryAction.SHOW_DISCLAIMER

    /** 免责声明「下一步」是否可用：必须滑到底且已勾选同意，缺一不可。 */
    fun canProceed(scrolledToBottom: Boolean, agreed: Boolean): Boolean =
        scrolledToBottom && agreed

    /** 勾选框是否可勾：没滑到底不允许勾选（与首次启动条款一致）。 */
    fun canAgree(scrolledToBottom: Boolean): Boolean = scrolledToBottom

    /**
     * 每次打开免责声明的初始状态：未滑到底、未勾选。
     * 不读取任何已保存的同意记录。
     */
    data class DisclaimerState(
        val scrolledToBottom: Boolean = false,
        val agreed: Boolean = false,
    ) {
        val canProceed: Boolean get() = AdvancedAuthGate.canProceed(scrolledToBottom, agreed)
    }

    fun freshDisclaimerState(): DisclaimerState = DisclaimerState()
}
