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

package com.movtery.zalithlauncher.ui.screens.content.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AdvancedAuthGate

/**
 * 高级测试与外部认证协议免责声明（全屏）。
 *
 * 样式与流程跟首次启动三篇条款一致：必须滑到最下面、勾选同意后
 * 「下一步」才亮起可点；没滑到底连勾选框都不可勾。
 * 每次打开都是全新状态，不记住同意（见 [AdvancedAuthGate]）。
 *
 * @param onCancel 取消并返回正版登录
 * @param onProceed 滑到底 + 勾选后点「下一步」，进入选择页
 */
@Composable
fun AdvancedAuthDisclaimerDialog(
    onCancel: () -> Unit,
    onProceed: () -> Unit,
) {
    var state by remember { mutableStateOf(AdvancedAuthGate.freshDisclaimerState()) }
    val scrollState = rememberScrollState()
    val atBottom by remember {
        derivedStateOf {
            scrollState.maxValue == 0 || scrollState.value >= scrollState.maxValue - 8
        }
    }
    //滚动位置是唯一事实来源：滑到底才同步进门控状态
    LaunchedEffect(atBottom) {
        if (atBottom != state.scrolledToBottom) {
            state = state.copy(scrolledToBottom = atBottom)
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.advanced_auth_disclaimer_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DisclaimerSection(
                        title = stringResource(R.string.advanced_auth_section1_title),
                        body = stringResource(R.string.advanced_auth_section1_body)
                    )
                    DisclaimerSection(
                        title = stringResource(R.string.advanced_auth_section2_title),
                        body = stringResource(R.string.advanced_auth_section2_body)
                    )
                    DisclaimerSection(
                        title = stringResource(R.string.advanced_auth_section3_title),
                        body = stringResource(R.string.advanced_auth_section3_body)
                    )
                    DisclaimerSection(
                        title = stringResource(R.string.advanced_auth_section4_title),
                        body = stringResource(R.string.advanced_auth_section4_body)
                    )
                    Text(
                        text = if (atBottom) stringResource(R.string.onboarding_reached_end)
                        else stringResource(R.string.onboarding_scroll_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (atBottom) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = state.agreed,
                            enabled = AdvancedAuthGate.canAgree(atBottom),
                            role = Role.Checkbox,
                            onValueChange = { state = state.copy(agreed = it) }
                        )
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = state.agreed,
                        enabled = AdvancedAuthGate.canAgree(atBottom),
                        onCheckedChange = null
                    )
                    Text(
                        text = stringResource(R.string.advanced_auth_checkbox),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.advanced_auth_cancel))
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = state.canProceed,
                        onClick = onProceed
                    ) {
                        Text(stringResource(R.string.advanced_auth_next))
                    }
                }
            }
        }
    }
}

@Composable
private fun DisclaimerSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
