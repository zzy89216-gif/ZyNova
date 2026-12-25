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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.components.InstallableItem
import com.movtery.zalithlauncher.onboarding.OnboardingScreen
import com.movtery.zalithlauncher.onboarding.OnboardingState
import com.movtery.zalithlauncher.onboarding.RegionBlockedScreen
import com.movtery.zalithlauncher.onboarding.RegionGate
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.rememberTransitionSpec
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import com.movtery.zalithlauncher.ui.theme.onBackgroundColor
import com.movtery.zalithlauncher.utils.isStorageReady
import com.movtery.zalithlauncher.viewmodel.SplashBackStackViewModel

/*
 * 冷启动流程状态机（28.7.11 起重排）：
 *
 * 开场页（每次冷启动都展示，可点跳过）
 *   → 地区阻断（仅未开放地区，保持原有优先级：先于条款/权限）
 *   → 初始三页 + 年龄验证（[OnboardingScreen]，仅 [OnboardingState.needsOnboarding] 时；
 *     条款更新的老用户重走三页、年龄不重走，由 OnboardingState 现有逻辑决定）
 *   → 公共目录权限（[StoragePermissionScreen]，仅未授权时）
 *   → 解压（[UnpackScreen]，仅有未完成解压任务时；新用户不再先解压）
 *   → [onFlowFinished]（进主界面或处理导入 intent，由 SplashActivity 决定）
 *
 * 每一步是否需要，都在进入该步的当下重新判断，而不是启动时一次性算好：
 * 例如开场期间权限被授予、条款状态变化，都不会再多走一步。
 * 解压步的完成回调仍走原有路径：用户点「同意并安装」→ [startAllTask] →
 * 全部任务完成 → SplashActivity.finishSplash()，不经过 [onFlowFinished]。
 *
 * @param startAllTask 开启全部的解压任务
 * @param unpackItems 解压任务列表
 * @param needsUnpack 是否存在未完成的解压任务（SplashActivity 启动时检查）
 * @param onFlowFinished 无需解压时流程走完的回调（进主界面 / 导入）
 * @param onStorageGranted 刚拿到公共目录权限时回调（重新解析路径）
 * @param onExit 地区阻断 / 权限门禁里选择退出时回调
 */
private enum class SplashStep {
    Opening,
    RegionBlocked,
    Onboarding,
    Storage,
    Unpack
}

@Composable
fun SplashScreen(
    startAllTask: () -> Unit,
    unpackItems: List<InstallableItem>,
    screenViewModel: SplashBackStackViewModel,
    needsUnpack: Boolean,
    onFlowFinished: () -> Unit,
    onStorageGranted: () -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(SplashStep.Opening) }

    // 权限之后：解压（仅需时）→ 完成
    fun afterStorage() {
        if (needsUnpack) step = SplashStep.Unpack else onFlowFinished()
    }

    // 条款之后：权限（仅需时）→ 解压（仅需时）→ 完成
    fun afterOnboarding() {
        if (!isStorageReady(context)) step = SplashStep.Storage else afterStorage()
    }

    // 开场之后：地区 → 条款（仅需时）→ 权限（仅需时）→ 解压（仅需时）→ 完成
    fun afterOpening() {
        when {
            !RegionGate.isAllowed() -> step = SplashStep.RegionBlocked
            OnboardingState.needsOnboarding() -> step = SplashStep.Onboarding
            else -> afterOnboarding()
        }
    }

    when (step) {
        SplashStep.Opening -> OpeningSplashScreen(
            onFinished = {
                if (step == SplashStep.Opening) afterOpening()
            }
        )

        SplashStep.RegionBlocked -> RegionBlockedScreen(onExit = onExit)

        SplashStep.Onboarding -> OnboardingScreen(
            onDone = {
                if (step == SplashStep.Onboarding) afterOnboarding()
            }
        )

        SplashStep.Storage -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor())
        ) {
            StoragePermissionScreen(
                onGranted = {
                    if (step == SplashStep.Storage) {
                        onStorageGranted()
                        afterStorage()
                    }
                },
                onExit = onExit
            )
        }

        SplashStep.Unpack -> Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            TopBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                contentColor = onBackgroundColor()
            )

            NavigationUI(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                startAllTask = startAllTask,
                unpackItems = unpackItems,
                screenViewModel = screenViewModel
            )
        }
    }
}

@Composable
private fun TopBar(
    modifier: Modifier = Modifier,
    contentColor: Color,
) {
    CompositionLocalProvider(
        LocalContentColor provides contentColor
    ) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                modifier = Modifier.align(Alignment.CenterVertically),
                text = BuildKeys.LAUNCHER_NAME
            )
        }
    }
}

@Composable
private fun NavigationUI(
    modifier: Modifier = Modifier,
    startAllTask: () -> Unit,
    unpackItems: List<InstallableItem>,
    screenViewModel: SplashBackStackViewModel
) {
    val backStack = screenViewModel.splashScreen.backStack

    val currentKey = backStack.lastOrNull()
    LaunchedEffect(currentKey) {
        screenViewModel.splashScreen.currentKey = currentKey
    }

    if (backStack.isNotEmpty()) {
        NavDisplay(
            backStack = backStack,
            modifier = modifier,
            transitionSpec = rememberTransitionSpec(),
            popTransitionSpec = rememberTransitionSpec(),
            entryProvider = entryProvider {
                entry<NormalNavKey.UnpackDeps> {
                    UnpackScreen(unpackItems, screenViewModel) {
                        startAllTask()
                    }
                }
            }
        )
    } else {
        Box(modifier)
    }
}