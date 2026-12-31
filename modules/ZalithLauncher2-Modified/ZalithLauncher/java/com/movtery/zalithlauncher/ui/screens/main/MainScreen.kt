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

package com.movtery.zalithlauncher.ui.screens.main

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.launcherDisplayTitle
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.ui.activities.isGameProcessAlive
import com.movtery.zalithlauncher.ui.activities.resumeGame
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.PluginSurfaceSection
import com.movtery.zalithlauncher.ui.components.GlassSurface
import com.movtery.zalithlauncher.ui.components.CardTitleLayout
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.TextRailItem
import com.movtery.zalithlauncher.ui.screens.BackStackNavKey
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.canGoBack
import com.movtery.zalithlauncher.ai.AISettings
import com.movtery.zalithlauncher.ai.ui.AIChatScreen
import com.movtery.zalithlauncher.ui.screens.content.AccountManageScreen
import com.movtery.zalithlauncher.ui.screens.content.DownloadScreen
import com.movtery.zalithlauncher.ui.screens.content.FileSelectorScreen
import com.movtery.zalithlauncher.ui.screens.content.FavoritesEntrySource
import com.movtery.zalithlauncher.ui.screens.content.FavoritesScreen
import com.movtery.zalithlauncher.ui.screens.content.FrpScreen
import com.movtery.zalithlauncher.ui.screens.content.HomePageManageScreen
import com.movtery.zalithlauncher.ui.screens.content.LauncherScreen
import com.movtery.zalithlauncher.ui.screens.content.LicenseScreen
import com.movtery.zalithlauncher.ui.screens.content.LogViewScreen
import com.movtery.zalithlauncher.ui.screens.content.MultiplayerScreen
import com.movtery.zalithlauncher.ui.screens.content.music.MusicScreen
import com.movtery.zalithlauncher.ui.screens.content.SettingsScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionExportScreen
import com.movtery.zalithlauncher.ui.screens.content.VersionSettingsScreen
import com.movtery.zalithlauncher.ui.screens.content.navigateToLogView
import com.movtery.zalithlauncher.ui.screens.content.VersionsManageScreen
import com.movtery.zalithlauncher.ui.screens.content.WebViewScreen
import com.movtery.zalithlauncher.ui.screens.content.WorldListScreen
import com.movtery.zalithlauncher.ui.screens.content.assetinfo.AssetInfoScreen
import com.movtery.zalithlauncher.ui.screens.content.navigateToAssetDetail
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.ui.screens.navigateTo
import com.movtery.zalithlauncher.ui.screens.onBack
import com.movtery.zalithlauncher.ui.screens.rememberTransitionSpec
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import com.movtery.zalithlauncher.ui.theme.feativals.FestivalTitleText
import com.movtery.zalithlauncher.ui.theme.onBackgroundColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.utils.festival.LocalFestivals
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.ui.screens.content.download.GameDownloadViewModel
import com.movtery.zalithlauncher.ui.screens.content.download.ModPackViewModel
import com.movtery.zalithlauncher.viewmodel.sendKeepScreen
import kotlinx.coroutines.delay

@Composable
fun MainScreen(
    screenBackStackModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    gameDownloadViewModel: GameDownloadViewModel,
    modPackViewModel: ModPackViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()


    //监控当前是否有任务正在进行
    LaunchedEffect(tasks) {
        if (tasks.isEmpty()) {
            eventViewModel.sendKeepScreen(false)
            //任务全部结束：顺手把详细任务面板收起来。
            //否则面板会一直挂在界面上，下一次点下载又会「自动弹大框」
            if (AllSettings.launcherTaskMenuExpanded.state) {
                AllSettings.launcherTaskMenuExpanded.save(false)
            }
        } else {
            //有任务正在进行，避免熄屏
            eventViewModel.sendKeepScreen(true)
        }
    }

    val isTaskMenuExpanded = AllSettings.launcherTaskMenuExpanded.state

    fun changeTasksExpandedState() {
        AllSettings.launcherTaskMenuExpanded.save(!isTaskMenuExpanded)
    }

    /** 回到主页面通用函数 */
    val toMainScreen: () -> Unit = {
        screenBackStackModel.mainScreen.clearWith(NormalNavKey.LauncherMain)
    }

    /**
     * 切换「标签页」级别的界面（顶部胶囊上的入口：主菜单 / AI / 多人 / 下载 / 设置）
     *
     * 27.10.2 的返回键乱跳根因就是这里：原来用 `removeAndNavigateTo(clearBeforeNavKeys)`，
     * 那个列表只包含 设置 / 下载 / 多人，于是「设置 → 其他标签页 → 返回」会退回到栈里还没被移除的
     * AI 页面，看起来就是「返回键乱跳」。
     *
     * 现在的规则很简单：
     * - **标签页之间平级**：进任何标签页前，先把栈里除主界面以外的页面全部清掉，再压入目标页，
     *   所以任何标签页的返回都严格回到主界面；
     * - **标签页内部逐级**：设置子项、下载子项这些是「上一级」关系，
     *   用普通 navigateTo 追加，返回时逐级回退，不会跨标签跳。
     */
    fun openTab(screenKey: TitledNavKey) {
        val stack = screenBackStackModel.mainScreen.backStack
        stack.removeIf { it !is NormalNavKey.LauncherMain }
        if (stack.isEmpty()) stack.add(NormalNavKey.LauncherMain)
        stack.navigateTo(screenKey)
    }

    val mainScreenKey = screenBackStackModel.mainScreen.currentKey
    val inLauncherScreen = mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain

    val context = LocalContext.current

    //游戏进程（`:game`）是否还活着：决定要不要显示「返回游戏」
    var gameRunning by remember { mutableStateOf(false) }

    //回到前台**立刻**核对一次，不等 2s 轮询：
    //从游戏退出回到启动器时，胶囊最多会残留 2s，用户恰好点下去就会拉起空壳（闪退）。
    //游戏在前台时 MainActivity 处于 stopped，收不到 ON_RESUME，所以这里不会误隐藏胶囊。
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                gameRunning = isGameProcessAlive(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    //维护者要求（28.5.5）：「返回游戏」在任何页面都显示，所以轮询也要在所有页面跑，
    //否则在设置 / 下载页时游戏退出，入口会一直挂着直到回到主界面。
    LaunchedEffect(Unit) {
        while (true) {
            gameRunning = isGameProcessAlive(context)
            delay(2000)
        }
    }

    /**
     * 顶栏「返回游戏」：把后台的游戏会话切回前台，不重新启动。
     *
     * 点击时当场校验（resumeGame 内部会再查一次会话）：会话已经结束就**立即收起入口并提示**，
     * 绝不拉起没有启动参数的空壳（以前点「返回游戏」闪退就是这么来的）。
     */
    val returnToGame: () -> Unit = {
        if (!resumeGame(context)) {
            gameRunning = false
            Toast.makeText(
                context,
                R.string.home_return_to_game_expired,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    //系统返回键 / 手势：只退一层。
    //以前主界面没有注册任何 OnBackPressedCallback，顶栏返回按钮走
    //`onBackPressedDispatcher.onBackPressed()` 时没有回调接住 → 直接 finish 掉
    //整个 MainActivity，看起来就是「点一下返回直接回到主界面/桌面，还得重启启动器」。
    BackHandler(enabled = canGoBack(screenBackStackModel.mainScreen)) {
        onBack(screenBackStackModel.mainScreen)
    }

    //议题 #38：视频背景要等真正出画后才算「可见」，
    //图片背景仍然是文件有效即可见（行为与升级前完全一致）
    val isBackgroundVisible = LocalBackgroundViewModel.current?.isBackgroundVisible == true
    val launcherBackgroundOpacity = AllSettings.launcherBackgroundOpacity.state.toFloat() / 100f

    //从「不透明」到「设置的不透明度」做 220ms 过渡，避免整屏颜色突变
    val backgroundAlpha by animateFloatAsState(
        targetValue = if (isBackgroundVisible) launcherBackgroundOpacity else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "backgroundAlpha"
    )
    val backgroundColor = backgroundColor().copy(alpha = backgroundAlpha)

    // ── 自适应遮罩（议题 #46）────────────────────────────────────
    //壁纸太亮时，浅色文字会「糊在背景上」完全看不清。
    //这里按壁纸**平均亮度**自动压一层 scrim：亮就压深一点，暗就几乎不压，
    //并且 backgroundLuminance 是 Compose 状态，换壁纸会实时跟着变。
    val wallpaperLuminance = LocalBackgroundViewModel.current?.backgroundLuminance
    val contentIsLight = onBackgroundColor().luminance() > 0.5f
    val scrimColor = if (contentIsLight) Color.Black else Color.White
    val scrimAlpha = when {
        !isBackgroundVisible -> 0f          //没有壁纸时不需要
        wallpaperLuminance == null -> 0.12f  //视频壁纸：取一个保守值
        contentIsLight -> (0.03f + 0.22f * wallpaperLuminance).coerceIn(0f, 0.28f)
        else -> (0.03f + 0.22f * (1f - wallpaperLuminance)).coerceIn(0f, 0.28f)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = backgroundColor,
        contentColor = onBackgroundColor()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (scrimAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    scrimColor.copy(alpha = scrimAlpha),
                                    scrimColor.copy(alpha = scrimAlpha * 0.85f)
                                )
                            )
                        )
                )
            }

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LauncherTopBar(
                modifier = Modifier.fillMaxWidth(),
                mainScreenKey = mainScreenKey,
                inLauncherScreen = inLauncherScreen,
                taskRunning = tasks.isEmpty(),
                isTasksExpanded = isTaskMenuExpanded,
                contentColor = onBackgroundColor(),
                //返回：必须弹**栈顶**（Navigation3 里 last 才是当前页），
                //并且与系统返回键走同一个 `onBack()`，
                //否则嵌套屏幕（设置 / 下载 / 版本设置）删的是根节点，
                //表现就是「点了没反应」，随后栈里既没有主界面也没有当前页，
                //NavDisplay 反复重算 → 闪屏 / 卡死。
                //只剩一个页面（主界面）时什么都不做，交给系统返回键退到桌面。
                //顶栏返回：直接走导航返回（一次一层），绝不借道系统返回键 ——
                //借道的后果是没有回调接住时直接结束 Activity
                onScreenBack = { onBack(screenBackStackModel.mainScreen) },
                toMainScreen = toMainScreen,
                toSettingsScreen = { openTab(screenBackStackModel.settingsScreen) },
                toDownloadScreen = {
                    screenBackStackModel.navigateToDownload()
                },
                toMultiplayerScreen = { openTab(NormalNavKey.Multiplayer) },
                //议题 #77：内置音乐播放器（顶部胶囊第 8 个入口）
                toMusic = { openTab(NormalNavKey.Music) },
                openFileManager = {
                    eventViewModel.sendEvent(
                        EventViewModel.Event.OpenFileManager(
                            //游戏数据在公共目录，文件管理器就该从 `/ZyNova` 进去
                            //（私有目录里已经没有用户数据了，指过去只会看到一片空白）
                            rootPath = PathManager.userVisibleRoot().absolutePath
                        )
                    )
                },
                toAIChat = { openTab(NormalNavKey.AIChat) },
                changeExpandedState = {
                    changeTasksExpandedState()
                },
                //游戏还在后台跑时，顶栏标题旁显示「返回游戏」入口（旧版是底部悬浮胶囊）
                gameRunning = gameRunning,
                onReturnToGame = returnToGame,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                NavigationUI(
                    modifier = Modifier.fillMaxSize(),
                    screenBackStackModel = screenBackStackModel,
                    toMainScreen = toMainScreen,
                    eventViewModel = eventViewModel,
                    modpackImportViewModel = modpackImportViewModel,
                    gameDownloadViewModel = gameDownloadViewModel,
                    modPackViewModel = modPackViewModel,
                    submitError = submitError
                )

                //插件全部开放（隐私除外）：当前页面对应的插件界面
                //贡献/条目/引擎/领域扩展统一渲染在页面底部，
                //无贡献时不占位；顶栏与侧边栏入口常显在顶部。
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    PluginSurfaceSection(
                        surface = com.zynova.plugin.api.ZyNovaPluginApi
                            .SURFACE_TOP_BAR
                    )
                    PluginSurfaceSection(
                        surface = com.zynova.plugin.api.ZyNovaPluginApi
                            .SURFACE_SIDEBAR
                    )
                    val pluginSurface = when {
                        inLauncherScreen ->
                            com.zynova.plugin.api.ZyNovaPluginApi.SURFACE_HOME
                        mainScreenKey is NestedNavKey.Download ->
                            com.zynova.plugin.api.ZyNovaPluginApi.SURFACE_DOWNLOAD
                        mainScreenKey is NestedNavKey.Settings ->
                            if (screenBackStackModel.settingsScreen.currentKey
                                is NormalNavKey.Settings.AboutInfo
                            ) {
                                com.zynova.plugin.api.ZyNovaPluginApi
                                    .SURFACE_ABOUT
                            } else {
                                com.zynova.plugin.api.ZyNovaPluginApi
                                    .SURFACE_SETTINGS
                            }
                        mainScreenKey is NormalNavKey.VersionsManager ||
                            mainScreenKey is NestedNavKey.VersionSettings ||
                            mainScreenKey is NormalNavKey.WorldList ->
                            com.zynova.plugin.api.ZyNovaPluginApi
                                .SURFACE_INSTANCES
                        mainScreenKey is NormalNavKey.Multiplayer ||
                            mainScreenKey is NormalNavKey.Frp ->
                            com.zynova.plugin.api.ZyNovaPluginApi
                                .SURFACE_MULTIPLAYER
                        mainScreenKey is NormalNavKey.Music ->
                            com.zynova.plugin.api.ZyNovaPluginApi.SURFACE_MUSIC
                        else -> null
                    }
                    pluginSurface?.let { PluginSurfaceSection(surface = it) }
                }

                TaskMenu(
                    tasks = tasks,
                    isExpanded = isTaskMenuExpanded,
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.3f)
                        .align(Alignment.CenterStart)
                        .padding(all = 6.dp)
                ) {
                    changeTasksExpandedState()
                }
            }
        }
        }
    }
}

@Composable
private fun <E: TitledNavKey> TopBar(
    mainScreenKey: E?,
    inLauncherScreen: Boolean,
    taskRunning: Boolean,
    isTasksExpanded: Boolean,
    modifier: Modifier = Modifier,
    contentColor: Color,
    onScreenBack: () -> Unit,
    toMainScreen: () -> Unit,
    toSettingsScreen: () -> Unit,
    toDownloadScreen: () -> Unit,
    toMultiplayerScreen: () -> Unit,
    openFileManager: () -> Unit,
    toAIChat: () -> Unit,
    changeExpandedState: () -> Unit,
) {
    val festivals = LocalFestivals.current

    val inMultiplayerScreen = mainScreenKey is NormalNavKey.Multiplayer
    val inDownloadScreen = mainScreenKey is NestedNavKey.Download
    val inSettingsScreen = mainScreenKey is NestedNavKey.Settings
    val inAIChatScreen = mainScreenKey is NormalNavKey.AIChat

    CompositionLocalProvider(
        LocalContentColor provides contentColor
    ) {
        ConstraintLayout(modifier = modifier) {
            val (backCenter, title, endButtons) = createRefs()

            Row(
                modifier = Modifier
                    .constrainAs(backCenter) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .fillMaxHeight()
            ) {
                AnimatedVisibility(
                    visible = !inLauncherScreen
                ) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.width(12.dp))

                        IconButton(
                            modifier = Modifier.fillMaxHeight(),
                            onClick = {
                                if (!inLauncherScreen) {
                                    //不在主屏幕时才允许返回：只退一层，退不动就不动
                                    onScreenBack()
                                }
                            }
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.generic_back)
                            )
                        }

                        IconButton(
                            modifier = Modifier.fillMaxHeight(),
                            onClick = {
                                if (!inLauncherScreen) {
                                    //不在主屏幕时才允许回到主页面
                                    toMainScreen()
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_home_filled),
                                contentDescription = stringResource(R.string.generic_main_menu)
                            )
                        }
                    }
                }
            }
            val parentRes = mainScreenKey?.title
            val childRes = (mainScreenKey as? BackStackNavKey<*>)?.currentKey?.title

            Crossfade(
                modifier = Modifier.constrainAs(title) {
                    centerVerticallyTo(parent)
                    start.linkTo(backCenter.end, margin = 16.dp)
                },
                targetState = parentRes to childRes
            ) { (parent, child) ->
                val style = MaterialTheme.typography.titleMedium
                val softWarp = false
                val maxLines = 1

                if (parent == null) {
                    if (festivals.isEmpty()) {
                        Text(
                            //可自定义的标题栏名称（设置 → 启动器 → 启动器名称）；
                            //留空时回退到默认的 launcher_name（议题 #18）
                            text = AllSettings.launcherDisplayTitle,
                            style = style,
                            softWrap = softWarp,
                            maxLines = maxLines
                        )
                    } else {
                        FestivalTitleText(
                            festivals = festivals,
                            style = style,
                            maxLines = maxLines
                        )
                    }
                } else {
                    val titleText = if (child != null) {
                        androidText(parent, androidText(" - "), child)
                    } else {
                        parent
                    }

                    AndroidStringText(
                        text = titleText,
                        style = style,
                        softWrap = softWarp,
                        maxLines = maxLines
                    )
                }
            }

            Row(
                modifier = Modifier
                    .constrainAs(endButtons) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        end.linkTo(parent.end, margin = 12.dp)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = !(isTasksExpanded || taskRunning),
                    enter = slideInVertically(
                        initialOffsetY = { -50 }
                    ) + fadeIn(),
                    exit = slideOutVertically(
                        targetOffsetY = { -50 }
                    ) + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .clip(shape = MaterialTheme.shapes.large)
                            .clickable { changeExpandedState() }
                            .padding(all = 8.dp)
                            .width(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LinearProgressIndicator(modifier = Modifier.weight(1f))
                        Icon(
                            modifier = Modifier.size(22.dp),
                            painter = painterResource(R.drawable.ic_assignment_filled),
                            contentDescription = stringResource(R.string.main_task_menu)
                        )
                    }
                }

                IconButton(
                    onClick = openFileManager
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_folder_filled),
                        contentDescription = null
                    )
                }

                // AI 入口：与「文件」并排，点击直接进入聊天界面（不设独立的 AI 首页）
                // 与「多人游戏 / 下载 / 设置」保持完全一致的交互反馈：
                // 选中后展开深色胶囊背景并把板块文字一起带出来（原先只是一个没有反馈的图标）
                TopBarRailItem(
                    selected = inAIChatScreen,
                    painter = painterResource(R.drawable.ic_ai_filled),
                    text = stringResource(R.string.ai_title),
                    onClick = {
                        if (!inAIChatScreen) toAIChat()
                    },
                )

                TopBarRailItem(
                    selected = inMultiplayerScreen,
                    painter = painterResource(R.drawable.ic_group_filled),
                    text = stringResource(R.string.terracotta),
                    onClick = {
                        if (!inMultiplayerScreen) toMultiplayerScreen()
                    },
                )

                TopBarRailItem(
                    selected = inDownloadScreen,
                    painter = painterResource(R.drawable.ic_download_2_filled),
                    text = stringResource(R.string.generic_download),
                    onClick = {
                        if (!inDownloadScreen) toDownloadScreen()
                    },
                )

                TopBarRailItem(
                    selected = inSettingsScreen,
                    painter = painterResource(R.drawable.ic_settings_filled),
                    text = stringResource(R.string.generic_setting),
                    onClick = {
                        if (!inSettingsScreen) toSettingsScreen()
                    },
                )
            }
        }
    }
}

@Composable
private fun TopBarRailItem(
    selected: Boolean,
    painter: Painter,
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    textStyle: TextStyle = MaterialTheme.typography.labelMedium
) {
    TextRailItem(
        modifier = modifier,
        onClick = onClick,
        text = {
            AnimatedVisibility(visible = selected) {
                Row {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = text,
                        style = textStyle
                    )
                }
            }
        },
        icon = {
            Icon(
                painter = painter,
                contentDescription = text
            )
        },
        selected = selected,
        selectedPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        unSelectedPadding = PaddingValues(all = 8.dp),
    )
}

@Composable
private fun NavigationUI(
    modifier: Modifier = Modifier,
    screenBackStackModel: ScreenBackStackViewModel,
    toMainScreen: () -> Unit,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    gameDownloadViewModel: GameDownloadViewModel,
    modPackViewModel: ModPackViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val backStack = screenBackStackModel.mainScreen.backStack
    val currentKey = backStack.lastOrNull()

    LaunchedEffect(currentKey) {
        screenBackStackModel.mainScreen.currentKey = currentKey
    }

    if (backStack.isNotEmpty()) {
        /** 导航至版本详细信息屏幕 */
        val navigateToVersions: (Version) -> Unit = { version ->
            screenBackStackModel.mainScreen.navigateTo(
                screenKey = NestedNavKey.VersionSettings(version),
                useClassEquality = true
            )
        }
        /** 导航至整合包导出屏幕 */
        val navigateToExport: (Version) -> Unit = { version ->
            screenBackStackModel.mainScreen.removeAndNavigateTo(
                remove = NestedNavKey.VersionSettings::class,
                screenKey = NestedNavKey.VersionExport(version),
                useClassEquality = true
            )
        }

        NavDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = {
                onBack(screenBackStackModel.mainScreen)
            },
            transitionSpec = rememberTransitionSpec(),
            popTransitionSpec = rememberTransitionSpec(),
            entryProvider = entryProvider {
                entry<NormalNavKey.LauncherMain> {
                    LauncherScreen(
                        backStackViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        onLaunchGame = { version ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.Game(version)
                            )
                        },
                        onOpenLink = {
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(it))
                        },
                        onHomePageEvent = { event ->
                            eventViewModel.sendEvent(EventViewModel.Event.HomePage.Event(event))
                        },
                        onPlayWorld = { version, saveName ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.PlaySave(version, saveName)
                            )
                        },
                        onJoinServer = { version, address ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.PlayServer(version, address)
                            )
                        }
                    )
                }
                entry<NestedNavKey.Settings> { key ->
                    SettingsScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        openLicenseScreen = { raw ->
                            backStack.navigateTo(NormalNavKey.License(raw))
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.License> { key ->
                    LicenseScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel
                    )
                }
                entry<NormalNavKey.AccountManager> { key ->
                    AccountManageScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        openLink = { url ->
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url))
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.WebScreen> { key ->
                    WebViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.VersionsManager> {
                    VersionsManageScreen(
                        backScreenViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        navigateToExport = navigateToExport,
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.FileSelector> { key ->
                    FileSelectorScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel
                    ) {
                        backStack.removeLastOrNull()
                    }
                }
                entry<NestedNavKey.VersionSettings> { key ->
                    VersionSettingsScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        onExportModpack = {
                            navigateToExport(key.version)
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.VersionExport> { key ->
                    VersionExportScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        backToMainScreen = toMainScreen
                    )
                }
                entry<NestedNavKey.Download> { key ->
                    DownloadScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        modpackImportViewModel = modpackImportViewModel,
                        gameDownloadViewModel = gameDownloadViewModel,
                        modPackViewModel = modPackViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.AssetInfo> { key ->
                    AssetInfoScreen(
                        key = key,
                        mainScreenKey = screenBackStackModel.mainScreen.currentKey,
                        assetInfoScreenKey = key.currentKey,
                        eventViewModel = eventViewModel,
                        submitError = submitError,
                    )
                }
                entry<NormalNavKey.Multiplayer> {
                    MultiplayerScreen(
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.Frp> {
                    FrpScreen(
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.Favorites> { key ->
                    FavoritesScreen(
                        screenKey = key,
                        currentKey = screenBackStackModel.mainScreen.currentKey,
                        //主页进收藏是「纯浏览」入口：没有实例上下文（installTargetVersion=null），
                        //不显示快捷下载；点卡片直接进附加内容详情页，不跳下载页。
                        //错误提示要接上，否则安装失败只会在页面里留一行字
                        entrySource = FavoritesEntrySource.OTHER,
                        submitError = submitError,
                        onBrowseVersions = { platform, projectId, classes, iconUrl ->
                            screenBackStackModel.navigateToAssetDetail(
                                platform = platform,
                                projectId = projectId,
                                classes = classes,
                                iconUrl = iconUrl
                            )
                        }
                    )
                }
                entry<NormalNavKey.Music> {
                    MusicScreen(
                        backStackViewModel = screenBackStackModel,
                    )
                }
                entry<NormalNavKey.HomePageManage> {
                    //主页管理（28.5.1）：资讯卡片 + 自定义主页的独立全屏页面
                    HomePageManageScreen(
                        backStackViewModel = screenBackStackModel,
                    )
                }
                entry<NormalNavKey.WorldList> { key ->
                    WorldListScreen(
                        screenKey = key,
                        currentKey = screenBackStackModel.mainScreen.currentKey,
                        onPlayWorld = { version, saveName ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.PlaySave(version, saveName)
                            )
                        },
                        //议题 #116：「全部世界」页混排服务器，点击以所属实例快速加入
                        onJoinServer = { version, address ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.PlayServer(version, address)
                            )
                        }
                    )
                }
                entry<NormalNavKey.LogView> { key ->
                    LogViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                    )
                }
                entry<NormalNavKey.AIChat> { key ->
                    AIChatScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        toAIConfig = {
                            //议题 #37 / #41：AI 配置已经并入设置中心，
                            //这里直接把用户送到「设置 → AI 设置」，不再有独立配置页
                            //从 AI 进设置：追加在栈顶，返回时回到 AI 对话（不跨标签跳）
                            screenBackStackModel.settingsScreen.navigateTo(NormalNavKey.Settings.AI)
                            screenBackStackModel.mainScreen.navigateTo(screenBackStackModel.settingsScreen)
                        },
                        // 把启动器的启动链路交给 Agent：
                        // AI 启动游戏与用户点「启动」走的是同一条路径
                        onLaunchGame = { version ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.Game(version)
                            )
                        },
                    )
                }
            }
        )
    } else {
        Box(modifier)
    }
}

@Composable
private fun TaskMenu(
    tasks: List<Task>,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    changeExpandedState: () -> Unit = {}
) {
    val show = isExpanded && tasks.isNotEmpty()

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AnimatedVisibility(
        modifier = modifier,
        enter = slideInHorizontally(
            initialOffsetX = { if (isRtl) it else -it },
            animationSpec = getAnimateTween()
        ) + fadeIn(),
        exit = slideOutHorizontally(
            targetOffsetX = { if (isRtl) it else -it },
            animationSpec = getAnimateTween()
        ) + fadeOut(),
        visible = show
    ) {
        BackgroundCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = 6.dp),
            influencedByBackground = false,
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = backgroundColor(),
                contentColor = onBackgroundColor()
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
        ) {
            Column {
                CardTitleLayout(blur = 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(top = 8.dp, bottom = 4.dp)
                    ) {
                        IconButton(
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.CenterStart),
                            onClick = changeExpandedState
                        ) {
                            Icon(
                                modifier = Modifier.size(28.dp),
                                painter = painterResource(R.drawable.ic_arrow_left_rounded),
                                contentDescription = stringResource(R.string.generic_collapse)
                            )
                        }

                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = stringResource(R.string.main_task_menu)
                        )
                    }
                }

                //任务数量：让用户一眼看出「有几个东西在同时下载」
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    text = stringResource(R.string.main_task_count, tasks.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = onBackgroundColor().copy(alpha = 0.7f)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    items(tasks) { task ->
                        val taskTitle by task.title.collectAsStateWithLifecycle()
                        val taskProgress by task.progress.collectAsStateWithLifecycle()
                        val taskMessage by task.message.collectAsStateWithLifecycle()
                        val rateBytesPerSec by task.rateBytesPerSec.collectAsStateWithLifecycle()

                        TaskItem(
                            taskTitle = taskTitle,
                            taskProgress = taskProgress,
                            taskMessage = taskMessage,
                            rateBytesPerSec = rateBytesPerSec,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            //取消任务
                            TaskSystem.cancelTask(task.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskItem(
    taskProgress: Float,
    taskMessage: AndroidStringText?,
    rateBytesPerSec: Long?,
    modifier: Modifier = Modifier,
    taskTitle: AndroidStringText? = null,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = cardColor(false),
    contentColor: Color = onCardColor(),
    onCancelClick: () -> Unit = {}
) {
    GlassSurface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(all = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.CenterVertically),
                onClick = onCancelClick
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.generic_cancel)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            ) {
                //标题：这条任务到底是什么（多个任务同时跑时全靠它区分）
                AndroidStringText(
                    text = taskTitle ?: taskMessage
                        ?: androidText(stringResource(R.string.main_task_working)),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2
                )

                //当前步骤：标题有了才单独显示，否则上面那行就是步骤本身
                if (taskTitle != null) {
                    taskMessage?.let { message ->
                        AndroidStringText(
                            text = message,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 2
                        )
                    }
                }

                if (taskProgress < 0) { //负数则代表不确定
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { taskProgress },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    taskProgress.takeIf { it >= 0f }?.let { progress ->
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    rateBytesPerSec?.let { bytes ->
                        val text = remember(bytes) { "${formatFileSize(bytes)}/s" }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
