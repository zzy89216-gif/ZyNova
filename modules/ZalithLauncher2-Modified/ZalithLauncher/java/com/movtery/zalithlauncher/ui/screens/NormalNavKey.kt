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
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.screens.content.FirstLoginMenu
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

/**
 * 普通的屏幕
 */
sealed interface NormalNavKey : TitledNavKey {
    @Contextual override val title: AndroidStringText?
        get() = null

    /** 解压依赖内容屏幕（启动屏幕） */
    @Serializable data object UnpackDeps: NormalNavKey
    /** 启动器主页屏幕 */
    @Serializable data object LauncherMain : NormalNavKey

    /**
     * AI 聊天屏幕
     *
     * 它同时就是 Agent 界面：聊天与 Agent 是同一个入口，
     * 用户可以先让 AI 分析问题，再直接让它动手修。
     */
    @Serializable data object AIChat : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.ai_title)
    }
    /** 收藏与本地归档屏幕（议题 #39） */
    @Serializable data object Favorites : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.favorites_title)
    }
    /**
     * 内置音乐播放器屏幕（议题 #77）
     *
     * 顶部胶囊的「音乐」入口直接落到这里；游戏内启动器菜单打开的是同一份
     * 播放界面（`MusicPlayerDialog`），两边共用 `MusicPlayerController` 单例。
     */
    @Serializable data object Music : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.music_title)
    }
    /** 账号管理屏幕 */
    @Serializable data class AccountManager(
        val loginMenu: FirstLoginMenu = FirstLoginMenu.NONE
    ) : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.page_title_account_list)
    }
    /**
     * 主页管理屏幕
     *
     * 管理卡片式主页上的资讯卡片：拖动排序 / 隐藏 / 删除 / 加回。
     * 入口只有一个：设置 → 基础设置 → 主页（卡片式主页顶部不再有入口）。
     */
    @Serializable data object HomePageManage : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.home_feed_manage_title)
    }
    /**
     * 全部世界列表屏幕（议题 #91）
     *
     * 从卡片式主页「最近游玩的 4 个世界」区块的第 5 张「更多」卡片进入，
     * 展示全部实例下的所有本地世界，支持搜索 / 排序 / 按版本与实例筛选。
     */
    @Serializable data object WorldList : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.world_list_title)
    }
    /** Web屏幕 */
    @Serializable data class WebScreen(val url: String) : NormalNavKey
    /** 版本管理屏幕 */
    @Serializable data object VersionsManager : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.page_title_version_list)
    }
    /** 文件选择屏幕 */
    @Serializable data class FileSelector(
        val startPath: String,
        val selectFile: Boolean,
        val saveKey: TitledNavKey,
        val onSelected: (path: String) -> Unit
    ) : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.page_title_select_files)
    }
    /**
     * 多人联机屏幕
     *
     * 标题直接用顶部页签 / 底部入口共用的「多人联机」（`terracotta`）。
     * 这个页面里已经有「陶瓦联机 / 樱花内网穿透」两个模式（底部悬浮菜单就地切换），
     * 再用「Terracotta | 陶瓦联机」当页面标题会和模式切换菜单混在一起，
     * 所以页面标题统一叫「多人联机」（议题 #68）。
     */
    @Serializable data object Multiplayer: NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.terracotta)
    }

    /** 樱花内网穿透屏幕 */
    @Serializable data object Frp : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.frp_title)
    }

    /** 查看日志屏幕 */
    @Serializable data class LogView(
        val logPath: String
    ) : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.versions_overview_log)
    }

    /** 设置嵌套子屏幕 */
    sealed interface Settings : NormalNavKey {
        /** 渲染器设置屏幕 */
        @Serializable data object Renderer : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_renderer)
        }
        /** 游戏设置屏幕 */
        @Serializable data object Game : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_game)
        }
        /** 控制设置屏幕 */
        @Serializable data object Control : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_control)
        }
        /** 手柄设置屏幕 */
        @Serializable data object Gamepad : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_gamepad)
        }
        /** 基础设置屏幕（原「启动器设置」，议题 #41 起改为基础设置） */
        @Serializable data object Launcher : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_basic)
        }
        /** Java管理屏幕 */
        @Serializable data object JavaManager : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_java_manage)
        }
        /** 控制管理屏幕 */
        @Serializable data object ControlManager : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_control_manage)
        }
        /** 网络与下载屏幕（议题 #37 / #41 新增） */
        @Serializable data object Network : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_network)
        }
        /** AI 设置屏幕（议题 #37 / #41：AI 配置并入设置中心） */
        @Serializable data object AI : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_ai)
        }
        /** MobileGlues 详细参数（独立页面） */
        @Serializable data object RendererAdvancedMobileGlues : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_advanced_renderer_mg)
        }
        /** Ironized Zink 详细参数（独立页面） */
        @Serializable data object RendererAdvancedZink : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_advanced_renderer_zink)
        }
        /** LTW（实验性）详细参数（独立页面） */
        @Serializable data object RendererAdvancedLtw : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_advanced_renderer_ltw)
        }
        /** GL4ES 详细参数（独立页面） */
        @Serializable data object RendererAdvancedGl4es : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_advanced_renderer_gl4es)
        }
        /** Krypton Wrapper 详细参数（独立页面） */
        @Serializable data object RendererAdvancedKrypton : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_advanced_renderer_krypton)
        }
        /** MobileGL（实验性）详细参数（独立页面） */
        @Serializable data object RendererAdvancedMobileGl : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_advanced_renderer_mobilegl)
        }
        /** 高级设置屏幕（议题 #37 / #41 新增） */
        @Serializable data object Advanced : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_advanced)
        }
        /** 插件管理屏幕 */
        @Serializable data object Plugins : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_plugins)
        }
        /** 关于屏幕 */
        @Serializable data object AboutInfo : Settings {
            @Contextual override val title: AndroidStringText = androidText(R.string.settings_tab_info_about)
        }
    }

    /** 版本详细设置嵌套子屏幕 */
    sealed interface Versions : NormalNavKey {
        /** 版本概览屏幕 */
        @Serializable data object OverView : Versions {
            @Contextual override val title: AndroidStringText = androidText(R.string.versions_settings_overview)
        }
        /** 版本配置屏幕 */
        @Serializable data object Config : Versions {
            @Contextual override val title: AndroidStringText = androidText(R.string.versions_settings_config)
        }
        /** 更新版本的模组加载器 */
        @Serializable data object UpdateLoader : Versions {
            @Contextual override var title: AndroidStringText = androidText(R.string.versions_update_loader)
        }
        /** 模组管理屏幕 */
        @Serializable data object ModsManager : Versions {
            @Contextual override var title: AndroidStringText = androidText(R.string.mods_manage)
        }
        /** 存档管理屏幕 */
        @Serializable data object SavesManager : Versions {
            @Contextual override var title: AndroidStringText = androidText(R.string.saves_manage)
        }
        /** 资源包管理屏幕 */
        @Serializable data object ResourcePackManager : Versions {
            @Contextual override var title: AndroidStringText = androidText(R.string.resource_pack_manage)
        }
        /** 光影包管理屏幕 */
        @Serializable data object ShadersManager : Versions {
            @Contextual override var title: AndroidStringText = androidText(R.string.shader_pack_manage)
        }
        /** 截屏管理屏幕 */
        @Serializable data object ScreenshotsManager : Versions {
            @Contextual override var title: AndroidStringText = androidText(R.string.screenshots_manage)
        }
        /** 服务器列表屏幕 */
        @Serializable data object ServerList : Versions {
            @Contextual override val title: AndroidStringText = androidText(R.string.servers_list)
        }
    }

    /** 导出整合包屏幕 */
    sealed interface VersionExports : NormalNavKey {
        /** 选择导出格式 */
        @Serializable data object SelectType : VersionExports
        /** 编辑整合包导出配置 */
        @Serializable data object EditInfo : VersionExports
        /** 选择要导出的文件 */
        @Serializable data object SelectFiles : VersionExports
    }

    /** 下载游戏嵌套子屏幕 */
    sealed interface DownloadGame : NormalNavKey {
        /** 选择游戏版本屏幕 */
        @Serializable data object SelectGameVersion : Versions
        /** 选择附加内容屏幕 */
        @Serializable data class Addons(val gameVersion: String) : Versions
    }

    /** 搜索整合包屏幕 */
    @Serializable data object SearchModPack : NormalNavKey
    /** 搜索模组屏幕 */
    @Serializable data object SearchMod : NormalNavKey
    /** 搜索资源包屏幕 */
    @Serializable data object SearchResourcePack : NormalNavKey
    /** 搜索存档屏幕 */
    @Serializable data object SearchSaves : NormalNavKey
    /** 搜索光影包屏幕 */
    @Serializable data object SearchShaders : NormalNavKey
    /** 搜索ID屏幕 */
    @Serializable data object SearchId : NormalNavKey {
        @Contextual override val title: AndroidStringText = androidText(R.string.download_category_by_id)
    }

    /** 下载资源屏幕 */
    @Serializable data class DownloadAssets(
        val platform: Platform,
        val projectId: String,
        val classes: PlatformClasses,
        val iconUrl: String? = null
    ) : NormalNavKey

    /** 协议展示屏幕 */
    @Serializable data class License(
        val raw: Int
    ): NormalNavKey
}