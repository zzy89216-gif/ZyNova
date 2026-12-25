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

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.AccountAvatar
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.main.custom_home.MarkdownBlock
import com.movtery.zalithlauncher.ui.screens.main.card_home.cardHomePage
import com.movtery.zalithlauncher.ui.screens.main.launch_card.NewLaunchCard
import android.widget.Toast
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.movtery.zalithlauncher.home.dsl.ActiveHomeLayout
import com.movtery.zalithlauncher.home.dsl.DslHomePage
import com.movtery.zalithlauncher.home.dsl.HomeDsl
import com.movtery.zalithlauncher.home.dsl.HomeDslCallbacks
import com.movtery.zalithlauncher.home.dsl.HomeDslStore
import com.movtery.zalithlauncher.home.dsl.HomeShellHost
import com.movtery.zalithlauncher.home.dsl.ShellCallbacks
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.utils.animation.swapAnimateDpAsState
import com.movtery.zalithlauncher.viewmodel.HomePageState
import com.movtery.zalithlauncher.viewmodel.LocalHomePageViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.movtery.zalithlauncher.setting.enums.ActionMenuSide
import com.movtery.zalithlauncher.ui.screens.content.home.LocalActionMenuDrag
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragAnchor
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragExclusion
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.screens.content.home.rememberActionMenuDragState
import kotlin.math.roundToInt

@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onOpenLink: (String) -> Unit,
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit,
    onPlayWorld: (Version, String) -> Unit = { _, _ -> },
    onJoinServer: (Version, String) -> Unit = { _, _ -> },
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val dockedSide = AllSettings.launcherActionMenuSide.state
        val dragState = rememberActionMenuDragState(
            onCommit = { side -> AllSettings.launcherActionMenuSide.save(side) }
        )
        dragState.dockedSide = dockedSide
        dragState.isRtl = isRtl

        //自定义主页/首界面外壳（实验性）：只在首界面生效，
        //进入下载/设置等二级页面即恢复官方布局（本屏被切走）。
        val context = LocalContext.current
        val homePageViewModel = LocalHomePageViewModel.current
        LaunchedEffect(Unit) { HomeDslStore.init(context) }
        val activeHomeLayout by HomeDslStore.active.collectAsStateWithLifecycle()
        val homeShell = remember(activeHomeLayout?.json) {
            activeHomeLayout?.let {
                runCatching { HomeDsl.parse(it.json) }.getOrNull()?.shell
            }
        }

        LaunchedEffect(isVisible) {
            //屏幕切走时打断进行中的拖拽
            if (!isVisible) dragState.onDragCancel()
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coordinates ->
                    dragState.parentOrigin = coordinates.positionInRoot()
                }
        ) {
            val parentWidthPx = constraints.maxWidth.toFloat()
            dragState.parentWidthPx = parentWidthPx
            dragState.outerPaddingPx = with(LocalDensity.current) { ActionMenuOuterPadding.toPx() }
            dragState.menuSpanPx = parentWidthPx * (ActionMenuWeight / (ActionMenuWeight + ContentWeight))

            //拖拽期间以预览停泊侧为准
            val effectiveSide = dragState.previewSide ?: dockedSide

            //卡片尺寸与停泊槽一致
            val cardWidth = maxWidth * (ActionMenuWeight / (ActionMenuWeight + ContentWeight)) - ActionMenuOuterPadding
            val cardHeight = maxHeight - ActionMenuOuterPadding * 2

            val toAccountManageScreen: () -> Unit = {
                backStackViewModel.mainScreen.navigateTo(
                    screenKey = NormalNavKey.AccountManager(FirstLoginMenu.NONE)
                )
            }
            val toVersionManageScreen: () -> Unit = {
                backStackViewModel.mainScreen.removeAndNavigateTo(
                    remove = NestedNavKey.VersionSettings::class,
                    screenKey = NormalNavKey.VersionsManager
                )
            }
            val toVersionSettingsScreen: () -> Unit = {
                VersionsManager.currentVersion.value?.let { version ->
                    navigateToVersions(version)
                }
            }
            //首界面外壳回调：导航只能跳转官方页面，不能改其内容
            val shellCallbacks = ShellCallbacks(
                onNav = { nav ->
                    when (nav) {
                        "home" -> backStackViewModel.mainScreen.navigateTo(
                            NormalNavKey.LauncherMain
                        )
                        "instances" -> toVersionManageScreen()
                        "download" -> backStackViewModel.navigateToDownload()
                        "plugins" -> backStackViewModel.mainScreen.navigateTo(
                            NormalNavKey.Settings.Plugins
                        )
                        "settings" -> backStackViewModel.mainScreen.navigateTo(
                            NormalNavKey.Settings.Launcher
                        )
                        "favorites" -> backStackViewModel.mainScreen.navigateTo(
                            NormalNavKey.Favorites
                        )
                        "multiplayer" -> backStackViewModel.mainScreen.navigateTo(
                            NormalNavKey.Multiplayer
                        )
                        "account" -> toAccountManageScreen()
                    }
                },
                onAction = { action, instance, id ->
                    when (action) {
                        "launch_recent" -> onLaunchGame(null)
                        "launch_instance" -> onLaunchGame(
                            VersionsManager.versions.value.firstOrNull {
                                it.getVersionName() == instance
                            }
                        )
                        "open_instances" -> toVersionManageScreen()
                        "open_download" -> backStackViewModel.navigateToDownload()
                        "open_settings" -> backStackViewModel.mainScreen.navigateTo(
                            NormalNavKey.Settings.Launcher
                        )
                        "open_plugin_page" -> backStackViewModel.mainScreen.navigateTo(
                            NormalNavKey.Settings.Plugins
                        )
                        "refresh" -> {
                            homePageViewModel.reloadPage()
                            //刷新同时向首界面插件重新请求布局
                            PluginManager.requestHomeLayouts()
                        }
                        "plugin_callback" -> {
                            val active = activeHomeLayout
                            if (active is ActiveHomeLayout.Plugin && id != null) {
                                PluginManager.onHomeLayoutButtonClicked(
                                    active.pluginPackage, id
                                )
                            }
                        }
                    }
                },
                onLaunch = { onLaunchGame(null) }
            )
            val restoreDefaultHome: () -> Unit = {
                when (val active = activeHomeLayout) {
                    is ActiveHomeLayout.User -> {
                        HomeDslStore.clearUserLayout(context)
                        Toast.makeText(
                            context,
                            context.getString(R.string.home_dsl_restored),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is ActiveHomeLayout.Plugin -> Toast.makeText(
                        context,
                        context.getString(R.string.home_dsl_plugin_active, active.label),
                        Toast.LENGTH_LONG
                    ).show()
                    null -> {}
                }
            }
            val openSettingsHome: () -> Unit = {
                backStackViewModel.mainScreen.navigateTo(NormalNavKey.Settings.Launcher)
            }
            val openPluginsHome: () -> Unit = {
                backStackViewModel.mainScreen.navigateTo(NormalNavKey.Settings.Plugins)
            }

            if (homeShell == null) {
            //内容区域：默认主页 / 卡片主页 都在 ContentMenu 内部，此处不做任何裁剪
            Row(modifier = Modifier.fillMaxSize()) {
                if (dockedSide == ActionMenuSide.START) {
                    Spacer(modifier = Modifier.weight(ActionMenuWeight))
                }

                CompositionLocalProvider(
                    LocalUriHandler provides object : UriHandler {
                        override fun openUri(uri: String) {
                            onOpenLink(uri)
                        }
                    }
                ) {
                    ContentMenu(
                        modifier = Modifier
                            .weight(ContentWeight)
                            .offset { IntOffset(x = dragState.previewShift.value.roundToInt(), y = 0) },
                        isVisible = isVisible,
                        onHomePageEvent = onHomePageEvent,
                        onLaunchGame = onLaunchGame,
                        onPlayWorld = onPlayWorld,
                        onJoinServer = onJoinServer,
                        onOpenDownload = { backStackViewModel.navigateToDownload() },
                        //主页「最近游玩的 4 个世界」区块的「更多」→ 全部世界列表页
                        onOpenWorldList = {
                            backStackViewModel.mainScreen.navigateTo(NormalNavKey.WorldList)
                        },
                        onOpenInstances = toVersionManageScreen,
                        onOpenSettings = openSettingsHome,
                        onOpenPluginPage = openPluginsHome,
                        onRestoreDefault = restoreDefaultHome,
                        activeHomeLayout = activeHomeLayout
                    )
                }

                if (dockedSide == ActionMenuSide.END) {
                    Spacer(modifier = Modifier.weight(ActionMenuWeight))
                }
            }

            //操作菜单：长按整块可以拖到屏幕另一侧
            CompositionLocalProvider(LocalActionMenuDrag provides dragState) {
                Box(
                    modifier = Modifier
                        .offset {
                            val translation = if (dragState.floating) {
                                dragState.cardPosition
                            } else {
                                dragState.landingOf(effectiveSide) + dragState.settleOffset.value
                            }
                            val x = if (isRtl) {
                                parentWidthPx - cardWidth.toPx() - translation.x
                            } else {
                                translation.x
                            }
                            IntOffset(x.roundToInt(), translation.y.roundToInt())
                        }
                        .size(cardWidth, cardHeight)
                ) {
                    RightMenu(
                        isVisible = isVisible,
                        modifier = Modifier.fillMaxSize(),
                        swapTargetValue = if (dockedSide == ActionMenuSide.END) 40.dp else (-40).dp,
                        pickUpScale = { dragState.scale },
                        onLaunchGame = onLaunchGame,
                        toAccountManageScreen = toAccountManageScreen,
                        toVersionManageScreen = toVersionManageScreen,
                        toVersionSettingsScreen = toVersionSettingsScreen
                    )
                }
            }
            } else {
                //用户外壳：顶栏/侧边栏/启动按钮按 shell 配置组装，
                //坏配置时 homeShell 为 null 走上面的官方布局，不崩
                HomeShellHost(
                    shell = homeShell,
                    callbacks = shellCallbacks,
                    modifier = Modifier.fillMaxSize(),
                    sidebarContent = { menuModifier ->
                        RightMenu(
                            isVisible = isVisible,
                            modifier = menuModifier,
                            swapTargetValue = 0.dp,
                            onLaunchGame = onLaunchGame,
                            toAccountManageScreen = toAccountManageScreen,
                            toVersionManageScreen = toVersionManageScreen,
                            toVersionSettingsScreen = toVersionSettingsScreen
                        )
                    },
                    content = { contentModifier ->
                        CompositionLocalProvider(
                            LocalUriHandler provides object : UriHandler {
                                override fun openUri(uri: String) {
                                    onOpenLink(uri)
                                }
                            }
                        ) {
                            ContentMenu(
                                modifier = contentModifier,
                                isVisible = isVisible,
                                onHomePageEvent = onHomePageEvent,
                                onLaunchGame = onLaunchGame,
                                onPlayWorld = onPlayWorld,
                                onJoinServer = onJoinServer,
                                onOpenDownload = {
                                    backStackViewModel.navigateToDownload()
                                },
                                onOpenWorldList = {
                                    backStackViewModel.mainScreen.navigateTo(
                                        NormalNavKey.WorldList
                                    )
                                },
                                onOpenInstances = toVersionManageScreen,
                                onOpenSettings = openSettingsHome,
                                onOpenPluginPage = openPluginsHome,
                                onRestoreDefault = restoreDefaultHome,
                                activeHomeLayout = activeHomeLayout
                            )
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContentMenu(
    isVisible: Boolean,
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit,
    modifier: Modifier = Modifier,
    onLaunchGame: (Version?) -> Unit = {},
    onPlayWorld: (Version, String) -> Unit = { _, _ -> },
    onJoinServer: (Version, String) -> Unit = { _, _ -> },
    onOpenDownload: () -> Unit = {},
    onOpenWorldList: () -> Unit = {},
    onOpenInstances: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenPluginPage: () -> Unit = {},
    onRestoreDefault: () -> Unit = {},
    activeHomeLayout: ActiveHomeLayout? = null,
) {
    val yOffset by swapAnimateDpAsState(
        targetValue = (-40).dp,
        swapIn = isVisible
    )

    val homePageViewModel = LocalHomePageViewModel.current
    val pageState by homePageViewModel.pageState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
        contentPadding = PaddingValues(all = 12.dp)
    ) {
        if (BuildConfig.DEBUG) {
            item {
                //debug版本关不掉的警告，防止有人把测试版当正式版用 XD
                BackgroundCard(
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.generic_warning),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.launcher_version_debug_warning, BuildKeys.LAUNCHER_NAME),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            modifier = Modifier
                                .alpha(0.8f)
                                .align(Alignment.End),
                            text = stringResource(R.string.launcher_version_debug_warning_cant_close),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        when (val state = pageState) {
            is HomePageState.Blank -> {}
            is HomePageState.Loading -> {
                item(key = "homepage_loading_box") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(all = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LoadingIndicator()
                            Text(
                                text = stringResource(R.string.settings_launcher_home_page_loading),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
            is HomePageState.Cards -> {
                item(key = "homepage_cards") {
                    val active = activeHomeLayout
                    if (active == null) {
                        cardHomePage(
                            modifier = Modifier.fillMaxWidth(),
                            onLaunchVersion = { version -> onLaunchGame(version) },
                            onPlayWorld = onPlayWorld,
                            onJoinServer = onJoinServer,
                            //空状态里的「下载一个实例」：直接进下载 → 游戏本体
                            onOpenDownload = onOpenDownload,
                            onOpenWorldList = onOpenWorldList,
                            //导入的自定义卡片里的按钮事件接回主页原有处理
                            onHomePageEvent = onHomePageEvent
                        )
                    } else {
                        //自定义主页（实验性）：坏布局在 DslHomePage 内回退默认卡片主页
                        DslHomePage(
                            modifier = Modifier.fillMaxWidth(),
                            active = active,
                            callbacks = HomeDslCallbacks(
                                onLaunchVersion = { version -> onLaunchGame(version) },
                                onPlayWorld = onPlayWorld,
                                onOpenInstances = onOpenInstances,
                                onOpenDownload = onOpenDownload,
                                onOpenSettings = onOpenSettings,
                                onOpenPluginPage = onOpenPluginPage,
                                onRestoreDefault = onRestoreDefault
                            ),
                            fallback = {
                                cardHomePage(
                                    modifier = Modifier.fillMaxWidth(),
                                    onLaunchVersion = { version ->
                                        onLaunchGame(version)
                                    },
                                    onPlayWorld = onPlayWorld,
                                    onJoinServer = onJoinServer,
                                    onOpenDownload = onOpenDownload,
                                    onOpenWorldList = onOpenWorldList,
                                    onHomePageEvent = onHomePageEvent
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

/** 主界面内容区与操作菜单的宽度权重（与上游 ZalithLauncher2 保持一致） */
private const val ContentWeight = 7f
private const val ActionMenuWeight = 3f
private val ActionMenuOuterPadding = 12.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RightMenuContent(
    modifier: Modifier = Modifier,
    onLaunchGame: (Version?) -> Unit,
    toAccountManageScreen: () -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit,
    launchButton: @Composable (
        innerModifier: Modifier,
        onClick: () -> Unit,
        text: @Composable RowScope.() -> Unit
    ) -> Unit,
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

    ConstraintLayout(
        modifier = modifier
    ) {
        val (accountAvatar, versionManagerLayout, launchButton) = createRefs()

        AccountAvatar(
            modifier = Modifier
                .constrainAs(accountAvatar) {
                    top.linkTo(parent.top)
                    bottom.linkTo(versionManagerLayout.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
            account = account,
            onClick = toAccountManageScreen
        )

        var showList by remember { mutableStateOf(false) }
        var versionManagerRow by remember { mutableStateOf<LayoutCoordinates?>(null) }
        Box(
            modifier = Modifier.constrainAs(versionManagerLayout) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(launchButton.top)
            },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .actionMenuDragExclusion()
                        .onGloballyPositioned { coordinates ->
                            versionManagerRow = coordinates
                        }
                ) {
                    VersionManagerLayout(
                        isRefreshing = isRefreshing,
                        version = version,
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth(),
                        swapToVersionManage = toVersionManageScreen,
                        openListMenu = { showList = true },
                    )
                }
                version?.takeIf { !isRefreshing && it.isValid() }?.let {
                    IconButton(
                        modifier = Modifier.padding(end = 8.dp),
                        onClick = toVersionSettingsScreen
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings_filled),
                            contentDescription = stringResource(R.string.versions_manage_settings)
                        )
                    }
                }
            }

            val menuAnchor = versionManagerRow
            val menuAnchorBounds = menuAnchor?.boundsInParent()
            val menuAnchorX = menuAnchorBounds?.left ?: 0f
            val menuAnchorHeight = menuAnchorBounds?.height ?: 0f

            DropdownMenu(
                expanded = showList && menuAnchor != null,
                onDismissRequest = { showList = false },
                modifier = Modifier.width(260.dp),
                offset = DpOffset(
                    x = with(LocalDensity.current) { menuAnchorX.toDp() },
                    y = with(LocalDensity.current) { (-menuAnchorHeight).toDp() } - 8.dp
                ),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                val versions by VersionsManager.versions.collectAsStateWithLifecycle()
                versions.forEach { version0 ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CommonVersionInfoLayout(
                                    modifier = Modifier.weight(1f),
                                    version = version0,
                                    iconSize = 28.dp
                                )
                                IconButton(
                                    onClick = {
                                        onLaunchGame(version0)
                                        showList = false
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_play_arrow_filled),
                                        contentDescription = stringResource(R.string.main_launch_game),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        onClick = {
                            if (version == version0) return@DropdownMenuItem
                            VersionsManager.saveVersion(version0)
                            showList = false
                        }
                    )
                }
            }
        }

        launchButton(
            Modifier
                .fillMaxWidth()
                .constrainAs(launchButton) {
                    bottom.linkTo(parent.bottom, margin = 8.dp)
                }
                .padding(PaddingValues(horizontal = 12.dp)),
            {
                onLaunchGame(null)
            },
            {
                MarqueeText(text = stringResource(R.string.main_launch_game))
            }
        )
    }
}

@Composable
private fun RightMenu(
    isVisible: Boolean,
    onLaunchGame: (Version?) -> Unit,
    swapTargetValue: Dp = 40.dp,
    pickUpScale: () -> Float = { 1f },
    modifier: Modifier = Modifier,
    toAccountManageScreen: () -> Unit = {},
    toVersionManageScreen: () -> Unit = {},
    toVersionSettingsScreen: () -> Unit = {}
) {
    val xOffset by swapAnimateDpAsState(
        targetValue = swapTargetValue,
        swapIn = isVisible,
        isHorizontal = true
    )

    //新版/旧版主界面开关（设置 → 基础设置 → 主页）：
    //新版右侧大人物裸站（脱离 BackgroundCard，人物不被卡片裁切，
    //下方账号卡/版本卡自带玻璃圆角）；旧版保持 BackgroundCard 原样。
    //拖拽锚点挂在外层 Box 上，两版长按拖动换边行为一致；
    //两边接同一套账号/版本状态与启动入口（年龄门禁与
    //「返回游戏」都在 onLaunchGame 的事件链上，不受开关影响）。
    //新用户首次默认新版、老用户升级默认旧版，见
    //AllSettings.initializeNewMainInterfaceDefault。
    Box(
        modifier = modifier
            //长按整块操作菜单可以拖动换边（未提供 LocalActionMenuDrag 时该修饰符无副作用）
            .actionMenuDragAnchor()
            .graphicsLayer {
                val scale = pickUpScale()
                scaleX = scale
                scaleY = scale
            }
            .offset { IntOffset(x = xOffset.roundToPx(), y = 0) }
    ) {
        if (AllSettings.newMainInterface.state) {
            NewLaunchCard(
                modifier = Modifier.fillMaxSize(),
                onLaunchGame = onLaunchGame,
                toAccountManageScreen = toAccountManageScreen,
                toVersionManageScreen = toVersionManageScreen,
                toVersionSettingsScreen = toVersionSettingsScreen
            )
        } else {
            BackgroundCard(
                modifier = Modifier.fillMaxSize()
            ) {
                RightMenuContent(
                    modifier = Modifier.fillMaxSize(),
                    onLaunchGame = onLaunchGame,
                    toAccountManageScreen = toAccountManageScreen,
                    toVersionManageScreen = toVersionManageScreen,
                    toVersionSettingsScreen = toVersionSettingsScreen
                ) { innerModifier, onClick, text ->
                    ScalingActionButton(
                        modifier = innerModifier,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
                        onClick = onClick,
                        content = text
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VersionManagerLayout(
    isRefreshing: Boolean,
    version: Version?,
    swapToVersionManage: () -> Unit,
    openListMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(shape = MaterialTheme.shapes.small)
            .combinedClickable(
                role = Role.Button,
                onClick = swapToVersionManage,
                onLongClick = {
                    if (version != null) openListMenu()
                }
            )
            .padding(PaddingValues(all = 8.dp))
    ) {
        if (isRefreshing) {
            Box(modifier = Modifier.fillMaxWidth()) {
                LoadingIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.Center)
                )
            }
        } else {
            VersionIconImage(
                version = version,
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.width(8.dp))

            if (version == null) {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .basicMarquee(iterations = Int.MAX_VALUE),
                    text = stringResource(R.string.versions_manage_no_versions),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically)
                ) {
                    Text(
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                        text = version.getVersionName(),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                    if (version.isValid()) {
                        Text(
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                            text = version.getVersionSummary(),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}