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

package com.movtery.zalithlauncher.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import com.movtery.zalithlauncher.ui.AndroidStringText
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlin.reflect.KClass

@Serializable
abstract class BackStackNavKey<E: TitledNavKey>(
    @Transient private val initTitle: AndroidStringText? = null
) : TitledNavKey {
    override var title by mutableStateOf(initTitle)

    /** 当前屏幕正在使用的堆栈 */
    @Contextual
    val backStack: NavBackStack<E> = NavBackStack()
    /** 当前屏幕的Key */
    var currentKey by mutableStateOf<E?>(null)

    @Suppress("unused")
    fun navigateOnce(key: E) {
        backStack.navigateOnce(key)
    }

    /**
     * 导航到子屏幕。
     *
     * ⚠️ 这里必须**同步**更新 [currentKey]：`NavBackStack` 是普通 ArrayList，
     * 改它本身不会触发重组；如果只依赖 `LaunchedEffect(stackTopKey)` 去同步，
     * 有些路径（尤其是返回时）会因为「没有任何 state 变化」而拿不到新值，
     * 表现就是「返回到处跳 / 回到主界面后进不去下载」。
     */
    fun navigateTo(screenKey: E, useClassEquality: Boolean = false) {
        backStack.navigateTo(screenKey, useClassEquality)
        currentKey = backStack.lastOrNull()
    }

    fun removeAndNavigateTo(remove: KClass<*>, screenKey: E, useClassEquality: Boolean = false) {
        backStack.removeAndNavigateTo(remove, screenKey, useClassEquality)
        currentKey = backStack.lastOrNull()
    }

    fun removeAndNavigateTo(removes: List<KClass<*>>, screenKey: E, useClassEquality: Boolean = false) {
        backStack.removeAndNavigateTo(removes, screenKey, useClassEquality)
        currentKey = backStack.lastOrNull()
    }

    fun clearWith(navKey: E) {
        backStack.clearWith(navKey)
        currentKey = backStack.lastOrNull()
    }
}