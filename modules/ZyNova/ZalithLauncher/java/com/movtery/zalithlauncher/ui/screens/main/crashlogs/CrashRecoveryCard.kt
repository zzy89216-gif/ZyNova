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

package com.movtery.zalithlauncher.ui.screens.main.crashlogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.ScalingActionButton

/**
 * 崩溃页恢复卡片：「换一个渲染器重试」+「一键诊断包」。
 *
 * 本卡片只负责展示与回调，判定逻辑在崩溃页与
 * [com.movtery.zalithlauncher.game.crash.CrashRendererFallback]：
 * - 明确的非渲染器崩溃（缺前置 / 内存等）不传 [nextRendererName]，
 *   这里就不会出现换渲染器入口，避免误导；
 * - 换哪个、已试过哪些、还剩几次都在卡片上明示，
 *   并写清只生效一次、不改用户设置。
 */
@Composable
fun CrashRecoveryCard(
    currentRendererName: String?,
    nextRendererName: String?,
    nextRendererExperimental: Boolean,
    triedRendererNames: List<String>,
    retriesLeft: Int,
    retryLimitReached: Boolean,
    noRendererLeft: Boolean = false,
    diagnosticBusy: Boolean,
    onRetryClick: () -> Unit,
    onDiagnosticClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackgroundCard(
        modifier = modifier.fillMaxWidth(),
        influencedByBackground = false,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.crash_recovery_title),
                style = MaterialTheme.typography.titleMedium
            )

            if (nextRendererName != null) {
                Text(
                    text = stringResource(
                        R.string.crash_recovery_retry_detail,
                        currentRendererName.orEmpty(),
                        nextRendererName,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (nextRendererExperimental) {
                    Text(
                        text = stringResource(R.string.crash_recovery_experimental_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (triedRendererNames.isNotEmpty()) {
                    Text(
                        text = stringResource(
                            R.string.crash_recovery_tried,
                            triedRendererNames.joinToString(" → "),
                            retriesLeft,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ScalingActionButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRetryClick
                ) {
                    MarqueeText(
                        text = stringResource(
                            R.string.crash_recovery_retry_button,
                            nextRendererName,
                        )
                    )
                }
            } else if (noRendererLeft) {
                Text(
                    text = stringResource(R.string.crash_recovery_no_candidate),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (retryLimitReached) {
                Text(
                    text = stringResource(
                        R.string.crash_recovery_limit,
                        triedRendererNames.joinToString(" → "),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = stringResource(R.string.crash_recovery_diagnostic_detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ScalingActionButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onDiagnosticClick,
                enabled = !diagnosticBusy
            ) {
                MarqueeText(
                    text = stringResource(
                        if (diagnosticBusy) {
                            R.string.crash_recovery_diagnostic_busy
                        } else {
                            R.string.crash_recovery_diagnostic_button
                        }
                    )
                )
            }
        }
    }
}
