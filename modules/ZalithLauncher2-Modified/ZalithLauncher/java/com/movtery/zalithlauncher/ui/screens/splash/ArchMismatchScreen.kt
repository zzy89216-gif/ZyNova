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

package com.movtery.zalithlauncher.ui.screens.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.utils.device.Architecture

/**
 * 设备架构与 APK 构建架构不匹配时拒绝进入（同步上游 #2245）。
 * ZyNova 通用包 BUILD_ARCH=all 不会走到这里。
 */
@Composable
fun ArchMismatchScreen(modifier: Modifier = Modifier) {
    val packageArch = remember { Architecture.archAsStringAndroid(BuildKeys.BUILD_ARCH) }
    val deviceArch = remember {
        Architecture.archAsStringAndroid(Architecture.getDeviceArchitecture())
    }
    Column(
        modifier = modifier.fillMaxSize().padding(all = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.splash_arch_mismatch_title),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(text = stringResource(R.string.splash_arch_mismatch_package_arch, packageArch))
        Text(text = stringResource(R.string.splash_arch_mismatch_device_arch, deviceArch))
        Text(text = stringResource(R.string.splash_arch_mismatch_desc1))
        Text(text = stringResource(R.string.splash_arch_mismatch_desc2, deviceArch))
        Text(
            text = stringResource(R.string.splash_arch_mismatch_footer),
            style = MaterialTheme.typography.bodySmall
        )
    }
}
