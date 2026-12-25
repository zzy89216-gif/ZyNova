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

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.assets.platform.Platform
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformClasses
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.androidText
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

/**
 * 嵌套NavDisplay的屏幕
 */
sealed interface NestedNavKey {
    /** 启动屏幕 */
    @Serializable class Splash : BackStackNavKey<TitledNavKey>() {
        init {
            backStack.addIfEmpty(NormalNavKey.UnpackDeps)
        }
    }
    /** 主屏幕 */
    @Serializable class Main : BackStackNavKey<TitledNavKey>() {
        init {
            backStack.addIfEmpty(NormalNavKey.LauncherMain)
        }
    }
    /** 设置屏幕 */
    @Serializable class Settings : BackStackNavKey<TitledNavKey>(androidText(R.string.generic_setting)) {
        init {
            //议题 #41：默认落在第一个分类「基础设置」，与左侧栏顺序一致
            backStack.addIfEmpty(NormalNavKey.Settings.Launcher)
        }
    }
    /** 版本详细设置屏幕 */
    @Serializable
    class VersionSettings(@Contextual val version: Version) : BackStackNavKey<TitledNavKey>(
        androidText(R.string.page_title_version_manage)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.Versions.OverView)
        }
    }
    /** 导出整合包屏幕 */
    @Serializable
    class VersionExport(@Contextual val version: Version) : BackStackNavKey<TitledNavKey>(
        androidText(R.string.versions_export)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.VersionExports.SelectType)
        }
    }
    /** 下载屏幕 */
    @Serializable class Download : BackStackNavKey<TitledNavKey>(
        androidText(R.string.generic_download)
    )

    //下载嵌套子屏幕
    /** 下载游戏屏幕 */
    @Serializable class DownloadGame : BackStackNavKey<TitledNavKey>(
        androidText(R.string.download_category_game)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.DownloadGame.SelectGameVersion)
        }
    }
    /** 下载整合包屏幕 */
    @Serializable class DownloadModPack : BackStackNavKey<TitledNavKey>(
        androidText(R.string.download_category_modpack)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.SearchModPack)
        }
    }
    /** 下载模组屏幕 */
    @Serializable class DownloadMod : BackStackNavKey<TitledNavKey>(
        androidText(R.string.download_category_mod)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.SearchMod)
        }
    }
    /** 下载资源包屏幕 */
    @Serializable class DownloadResourcePack : BackStackNavKey<TitledNavKey>(
        androidText(R.string.download_category_resource_pack)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.SearchResourcePack)
        }
    }
    /** 下载存档屏幕 */
    @Serializable class DownloadSaves : BackStackNavKey<TitledNavKey>(
        androidText(R.string.download_category_saves)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.SearchSaves)
        }
    }
    /** 下载光影包屏幕 */
    @Serializable class DownloadShaders : BackStackNavKey<TitledNavKey>(
        androidText(R.string.download_category_shaders)
    ) {
        init {
            backStack.addIfEmpty(NormalNavKey.SearchShaders)
        }
    }
    /**
     * 附加内容详情屏幕：独立于下载分类页的导航栈，
     * 从收藏卡片 / 版本管理的「更多信息」直接进入，返回回到进入前的位置。
     *
     * @param iconUrl 已知图标时带上，详情页首帧不用等远端数据
     * @param installTargetVersion 从版本管理进来时的目标实例名称；
     * 为 null 表示纯浏览，详情页不提供快捷安装、选版本时再选实例
     */
    @Serializable
    class AssetInfo(
        val platform: Platform,
        val projectId: String,
        val classes: PlatformClasses,
        val iconUrl: String? = null,
        val installTargetVersion: String? = null
    ) : BackStackNavKey<TitledNavKey>(
        androidText(R.string.asset_detail_title)
    ) {
        init {
            backStack.addIfEmpty(
                NormalNavKey.DownloadAssets(platform, projectId, classes, iconUrl)
            )
        }
    }
}