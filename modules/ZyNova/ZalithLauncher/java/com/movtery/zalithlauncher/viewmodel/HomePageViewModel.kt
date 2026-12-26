/*
 * Provenance: ZyNova （原创新增）
 * Source: ZyNova module file; it also carries an upstream
 * copyright header below — upstream portions remain under their
 * original license (GPL-3.0), ZyNova material under the license below.
 * Copyright: ZyNova contributors for ZyNova material;
 * upstream authors for upstream portions (see header below).
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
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

import androidx.compose.runtime.compositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomePageType
import com.movtery.zalithlauncher.ui.screens.main.home_feed.CustomHomeCardStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 启动器主页状态
 *
 * 用户自己的 Markdown 主页不再是一种「主页类型」：
 * 它被导入成卡片式主页资讯区里的一张卡片（[CustomHomeCardStore]），
 * 所以这里只剩「空白」与「卡片主页」两种状态。
 */
class HomePageViewModel : ViewModel() {
    private val _pageState = MutableStateFlow<HomePageState>(HomePageState.Loading)
    /** 启动器主页状态 */
    val pageState = _pageState.asStateFlow()

    private var reloadJob: Job? = null
    /**
     * 重载主页
     */
    fun reloadPage() {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch {
            _pageState.update { HomePageState.Loading }
            when (AllSettings.homePageType.getValue()) {
                HomePageType.Blank -> {
                    _pageState.update { HomePageState.Blank }
                }
                HomePageType.Cards -> {
                    //卡片主页的数据在进入主页时按需加载
                    _pageState.update { HomePageState.Cards }
                }
            }
            reloadJob = null
        }
    }

    init {
        viewModelScope.launch {
            //28.5.2 → 本版本：旧的「从本地加载 / 从网络加载」主页内容自动转成一张导入卡片，
            //避免用户升级后自己的主页内容凭空消失。迁移是幂等的，没有旧配置时什么都不做。
            withContext(Dispatchers.IO) {
                CustomHomeCardStore.migrateLegacyHomePage()
            }
            reloadPage()
        }
    }

    override fun onCleared() {
        _pageState.value = HomePageState.Blank
        reloadJob?.cancel()
        reloadJob = null
    }
}

/** 启动器主页状态 */
sealed interface HomePageState {
    /** 加载中 */
    data object Loading : HomePageState
    /** 空白主页 */
    data object Blank : HomePageState
    /** 卡片式主页 */
    data object Cards : HomePageState
}

val LocalHomePageViewModel = compositionLocalOf<HomePageViewModel> {
    error("No HomePageViewModel provided")
}
