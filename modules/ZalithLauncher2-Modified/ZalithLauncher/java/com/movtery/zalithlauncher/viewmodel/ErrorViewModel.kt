/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.crash.ErrorDictionary
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.theme.showThemed
import com.movtery.zalithlauncher.ui.toAndroidString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ErrorViewModel : ViewModel() {
    private val _errorEvents = MutableSharedFlow<ThrowableMessage>()
    val errorEvents: SharedFlow<ThrowableMessage> = _errorEvents

    fun showError(message: ThrowableMessage) {
        viewModelScope.launch {
            _errorEvents.emit(message)
        }
    }

    /**
     * 通用的错误信息展示对话框（全局统一入口）。
     *
     * 原始报错先过本地词典（[ErrorDictionary]，无网可用）：命中就把
     * 「原因 + 修法」附在原文下面；词典没有才提示可主动去问 AI 助手，
     * 不自动联网、不强制联网。
     */
    suspend fun showErrorDialog(
        context: Context,
        tm: ThrowableMessage
    ) {
        withContext(Dispatchers.Main) {
            val rawMessage = tm.message.toAndroidString(context).toString()
            val findings = runCatching { ErrorDictionary.explain(rawMessage) }
                .getOrDefault(emptyList())
            val explained = if (findings.isNotEmpty()) {
                buildString {
                    append(rawMessage)
                    append("\n\n")
                    append(context.getString(R.string.error_dict_title))
                    findings.forEach { finding ->
                        append("\n• ")
                        append(context.getString(finding.title, *finding.args.toTypedArray()))
                        append("\n  ")
                        append(context.getString(finding.detail, *finding.args.toTypedArray()))
                        append("\n  ")
                        append(context.getString(finding.action, *finding.args.toTypedArray()))
                    }
                }
            } else if (rawMessage.isNotBlank()) {
                rawMessage + "\n\n" + context.getString(R.string.error_dict_ai_hint)
            } else {
                rawMessage
            }
            //展示一个一次性的错误信息对话框
            MaterialAlertDialogBuilder(context)
                .setTitle(tm.title.toAndroidString(context))
                .setMessage(explained)
                .setPositiveButton(R.string.generic_confirm) { dialog, _ ->
                    dialog.dismiss()
                }.setCancelable(false)
                .showThemed()
        }
    }

    data class ThrowableMessage(val title: AndroidStringText, val message: AndroidStringText)
}