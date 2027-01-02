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

import android.os.Build
import android.view.WindowInsets
import android.view.WindowInsetsController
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AdvancedAuthGate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 高级测试与外部认证协议免责声明（真全屏沉浸：隐藏状态栏与导航栏）。
 *
 * 必须滑到最下面、勾选同意后「下一步」才亮起可点；没滑到底连勾选框
 * 都不可勾。同意只看一次，落盘记住由调用方负责（见 [AdvancedAuthGate]）。
 *
 * 门控只有一份状态：滑到底在滚动流里锁存（滑到过末尾就一直算数，
 * 再往上滑不失效），勾选单独一份，「下一步」直接由两者算出。
 * 此前滑到底状态经 LaunchedEffect 二次同步进另一份状态，真机出现
 * 已滑到底且已勾选、按钮仍灰的同步丢失；缓慢滑动时同步写状态还会
 * 反复重组整页造成抽搐。现滚动位置只在 effect 里读、不进组合，
 * 锁存只写一次，滚动过程零重组。
 *
 * @param onCancel 取消并返回正版登录
 * @param onProceed 滑到底 + 勾选后点「下一步」
 */
@Composable
fun AdvancedAuthDisclaimerDialog(
    onCancel: () -> Unit,
    onProceed: () -> Unit,
) {
    var agreed by remember { mutableStateOf(false) }
    var reachedBottom by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState) {
        snapshotFlow {
            val max = scrollState.maxValue
            //maxValue 未布局时为 Int.MAX_VALUE；内容一屏装得下时为 0（算已到底）
            max == 0 || (max != Int.MAX_VALUE && scrollState.value >= max - 8)
        }.distinctUntilChanged().collect { atBottom ->
            if (atBottom) reachedBottom = true
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        )
    ) {
        //真全屏：窗口铺满含刘海区，隐藏状态栏与导航栏，边缘滑动临时唤出
        val view = LocalView.current
        LaunchedEffect(view) {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@LaunchedEffect
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false)
                window.insetsController?.apply {
                    hide(WindowInsets.Type.systemBars())
                    systemBarsBehavior =
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility =
                    android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                    android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            }
        }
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
                        text = if (reachedBottom) stringResource(R.string.onboarding_reached_end)
                        else stringResource(R.string.onboarding_scroll_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (reachedBottom) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = agreed,
                            enabled = AdvancedAuthGate.canAgree(reachedBottom),
                            role = Role.Checkbox,
                            onValueChange = { agreed = it }
                        )
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = agreed,
                        enabled = AdvancedAuthGate.canAgree(reachedBottom),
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
                        enabled = AdvancedAuthGate.canProceed(reachedBottom, agreed),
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
