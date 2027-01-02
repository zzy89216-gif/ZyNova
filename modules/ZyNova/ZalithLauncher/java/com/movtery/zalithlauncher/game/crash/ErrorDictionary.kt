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

package com.movtery.zalithlauncher.game.crash

/**
 * 报错说人话的全局统一入口。
 *
 * 本地词典（[CrashAnalyzer] 的规则表）先行：崩溃页、全局错误弹窗
 * 都走这里把原始报错翻成「原因 + 修法」，全程本地、无网可用。
 *
 * AI 只处理词典没有的：[needsAiHelp] 为真时界面才提示用户可主动
 * 去问 AI 助手；词典已命中的不再推 AI，也绝不自动联网、不强制联网。
 */
object ErrorDictionary {

    /**
     * 把任意报错文本（异常信息 / 日志尾部）翻成人话结论。
     * 没命中任何规则时返回空列表，调用方按「词典没有」处理。
     */
    fun explain(raw: String): List<CrashFinding> {
        if (raw.isBlank()) return emptyList()
        val findings = CrashAnalyzer.analyze(raw)
        //只有泛用「日志里出现了异常」一条时等于没识别出具体原因，
        //按词典未命中处理，界面才提示可问 AI。
        return findings.filterNot { it.isGeneric }
    }

    /** 词典是否已给出具体结论。 */
    fun isExplained(raw: String): Boolean = explain(raw).isNotEmpty()

    /**
     * 是否需要 AI 兜底：词典没有任何具体结论时才为真。
     * 这只是界面提示的开关，不触发任何网络请求。
     */
    fun needsAiHelp(raw: String): Boolean = raw.isNotBlank() && explain(raw).isEmpty()
}

/** 泛用兜底结论（没匹配到具体原因），不算词典命中。 */
internal val CrashFinding.isGeneric: Boolean
    get() = title == com.movtery.zalithlauncher.R.string.crash_analysis_generic_title
