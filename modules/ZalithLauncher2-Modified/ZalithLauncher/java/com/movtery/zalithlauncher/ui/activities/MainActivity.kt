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

package com.movtery.zalithlauncher.ui.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.COPY_LABEL_LINK
import com.movtery.zalithlauncher.game.download.InstallJournal
import com.movtery.zalithlauncher.game.download.InstallRecoveryResult
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.discord.DiscordPresence
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.filemanager.FileManagerLauncher
import com.movtery.zalithlauncher.filemanager.events.FileManagerEvent
import com.movtery.zalithlauncher.filemanager.events.FileManagerEventRegistrar
import com.movtery.zalithlauncher.game.control.ControlManager
import com.movtery.zalithlauncher.game.path.getVersionsHome
import com.movtery.zalithlauncher.game.plugin.PluginLoader
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.plugin.PluginActionHandler
import com.movtery.zalithlauncher.ui.screens.navigateOnce
import com.movtery.zalithlauncher.ui.screens.navigateTo
import com.zynova.plugin.api.ZyNovaPluginApi
import com.movtery.zalithlauncher.game.renderer.Renderers
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.notification.NotificationManager
import com.movtery.zalithlauncher.onboarding.MinorTimeGate
import com.movtery.zalithlauncher.onboarding.OnboardingState
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.path.URL_SUPPORT
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseAppCompatActivity
import com.movtery.zalithlauncher.ui.base.ObserveFullScreenSetting
import com.movtery.zalithlauncher.ui.buildAppendedText
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.ui.screens.content.download.GameDownloadInstallDialogs
import com.movtery.zalithlauncher.ui.screens.content.download.GameDownloadViewModel
import com.movtery.zalithlauncher.ui.screens.content.download.ModPackDownloadInstallDialogs
import com.movtery.zalithlauncher.ui.screens.content.download.ModPackViewModel
import com.movtery.zalithlauncher.ui.screens.content.elements.Background
import com.movtery.zalithlauncher.ui.screens.content.elements.LaunchGameOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.TitleTaskFlowDialog
import com.movtery.zalithlauncher.ui.screens.content.navigateToLogView
import com.movtery.zalithlauncher.ui.screens.content.navigateToWeb
import com.movtery.zalithlauncher.ui.screens.main.MainScreen
import com.movtery.zalithlauncher.announcement.AnnouncementHost
import com.movtery.zalithlauncher.ui.screens.main.crashlogs.LogShareMenu
import com.movtery.zalithlauncher.ui.screens.main.crashlogs.LogShareMenuOperation
import com.movtery.zalithlauncher.ui.screens.main.crashlogs.ShareLinkOperation
import com.movtery.zalithlauncher.ui.theme.ZalithLauncherTheme
import com.movtery.zalithlauncher.ui.theme.feativals.FestivalEffects
import com.movtery.zalithlauncher.ui.theme.showThemed
import com.movtery.zalithlauncher.ui.toAndroidString
import com.movtery.zalithlauncher.ui.vulkan_checker.VCOperation
import com.movtery.zalithlauncher.ui.vulkan_checker.VulkanChecker
import com.movtery.zalithlauncher.upgrade.TooFrequentOperationException
import com.movtery.zalithlauncher.upgrade.UpgradeNoticeHost
import com.movtery.zalithlauncher.utils.compareLangTag
import com.movtery.zalithlauncher.utils.copyText
import com.movtery.zalithlauncher.utils.festival.getTodayFestivals
import com.movtery.zalithlauncher.utils.file.childWithinOrNull
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.file.toSafeFileNameOrNull
import com.movtery.zalithlauncher.utils.isChinese
import com.movtery.zalithlauncher.context.copyLocalFile
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.security.IntegrityHooks
import com.movtery.zalithlauncher.utils.network.openLink
import com.movtery.zalithlauncher.utils.network.openLinkInternal
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.BackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.HomePageViewModel
import com.movtery.zalithlauncher.viewmodel.LaunchGameViewModel
import com.movtery.zalithlauncher.viewmodel.LauncherUpgradeOperation
import com.movtery.zalithlauncher.viewmodel.LauncherUpgradeViewModel
import com.movtery.zalithlauncher.viewmodel.LocalHomePageViewModel
import com.movtery.zalithlauncher.viewmodel.LogShareViewModel
import com.movtery.zalithlauncher.viewmodel.LogsUploadViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackConfirmUseMobileDataOperation
import com.movtery.zalithlauncher.viewmodel.ModpackDoctorReportDialog
import com.movtery.zalithlauncher.viewmodel.ModpackImportOperation
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackVersionNameOperation
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.VulkanCheckerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private const val TAG = "MainActivity"

@AndroidEntryPoint
class MainActivity : BaseAppCompatActivity() {
    override fun isIgnoreNotch(): Boolean = AllSettings.launcherFullScreen.getValue()

    /**
     * 屏幕堆栈管理ViewModel
     */
    private val screenBackStackModel: ScreenBackStackViewModel by viewModels()

    /**
     * 启动游戏ViewModel
     */
    private val launchGameViewModel: LaunchGameViewModel by viewModels()

    /**
     * 错误信息ViewModel
     */
    private val errorViewModel: ErrorViewModel by viewModels()

    /**
     * 与Compose交互的事件ViewModel
     */
    val eventViewModel: EventViewModel by viewModels()

    /**
     * 启动器背景内容管理 ViewModel
     */
    val backgroundViewModel: BackgroundViewModel by viewModels()

    /**
     * 「所有文件访问」是否已授予。
     *
     * 运行中可能被用户在系统设置里关掉，所以不能只在组合里记一次：
     * onResume 会重新求值，值变了就重新走权限门禁 / 重新解析路径。
     *
     * ⚠️ 初始值必须是 `false`，第一次求值放在 [onCreate] 的 `super.onCreate()` 之后。
     * 字段初始化跑在 Activity 构造期，此时还没有 `attachBaseContext`，`this` 的 base context 为 null：
     * Android 8–10 上 `isStorageReady(this)` 会走 `ActivityCompat.checkSelfPermission()` →
     * `Context.checkPermission()`，直接 `NullPointerException`，表现为「打开启动器就崩」（议题 #107）。
     * Android 11+ 走 `Environment.isExternalStorageManager()` 不使用 context，所以只有旧系统会中招。
     */
    private val storageGrantedState = androidx.compose.runtime.mutableStateOf(false)

    /**
     * 游戏内菜单点了「多人联机」：请求已收到、还没被 Compose 消费掉。
     *
     * 游戏界面跑在 `:game` 进程，读不到启动器的导航栈，只能靠 Intent extra 把「意图」带回来；
     * 而导航栈要等 `MainScreen` 组合出来之后才存在，所以先在这个标记里中转，
     * 由 setContent 内 composition 之后的 `LaunchedEffect` 消费并清标记。
     *
     * 必须是 Compose 状态：`onNewIntent` 时界面的组合已经存在，只有改状态才能触发重组去消费。
     */
    private val openMultiplayerRequest = mutableStateOf(false)

    /**
     * 崩溃页点了「换一个渲染器重试」：要重新启动的实例名。
     * 一次性渲染器覆盖已由崩溃页排队落盘，这里只负责走正常启动流程
     * 把同一实例拉起来（账号刷新 / 年龄规则 / 启动检查一律不绕过）。
     * 与 [openMultiplayerRequest] 同理必须是 Compose 状态，消费后立即清掉。
     */
    private val retryInstanceRequest = mutableStateOf<String?>(null)

    /**
     * 整合包导入 ViewModel
     */
    val modpackImportViewModel: ModpackImportViewModel by viewModels()

    /**
     * 游戏版本下载安装 ViewModel（Activity 级：离开下载页也不中断，弹窗全局可见）
     */
    val gameDownloadViewModel: GameDownloadViewModel by viewModels()

    /**
     * 整合包下载安装 ViewModel（Activity 级：同上）
     */
    val modPackViewModel: ModPackViewModel by viewModels()

    /**
     * 启动器更新状态 ViewModel
     */
    val launcherUpgradeViewModel: LauncherUpgradeViewModel by viewModels()

    /**
     * 启动器自定义主页 ViewModel
     */
    val homePageViewModel: HomePageViewModel by viewModels()

    /**
     * 游戏日志分享菜单 ViewModel
     */
    private val logShareViewModel: LogShareViewModel by viewModels()

    /**
     * 游戏日志上传 ViewModel
     */
    private val logsUploadViewModel: LogsUploadViewModel by viewModels()

    /**
     * Vulkan检测状态 ViewModel
     */
    private val vulkanCheckerViewModel: VulkanCheckerViewModel by viewModels()

    /**
     * 是否开启捕获按键模式
     */
    private var isCaptureKey = false

    /**
     * 文件管理器事件监听
     */
    private var fmEventRegistrar: FileManagerEventRegistrar? = null

    /**
     * 独立进程插件的代办处理器（启动实例 / 打开设置页），由宿主以
     * 自己身份执行。onCreate 注册、onDestroy 按身份注销（防单例
     * 捕获已销毁 Activity 泄漏 + 代办假成功）；执行前查 Activity
     * 状态，已销毁 / 正在结束直接回 false。
     * launch_instance 具名找不到实例回 false，绝不改启当前实例；
     * 游戏已在运行 / 启动流程进行中也回 false，不假装受理。
     * game_launched 只在启动请求真被受理（进入 TryLaunch）时发，
     * 已运行被改成「返回游戏」、被拒、快速加入等路径口径一致。
     */
    private val pluginActionHandler: PluginActionHandler = handler@{ _, action, instance, target ->
        if (isFinishing || isDestroyed) return@handler false
        when (action) {
            ZyNovaPluginApi.ACTION_LAUNCH_INSTANCE,
            ZyNovaPluginApi.ACTION_LAUNCH_RECENT -> {
                if (!allowLaunchUnderAgeRule()) {
                    false
                } else {
                    val version = if (
                        action == ZyNovaPluginApi.ACTION_LAUNCH_INSTANCE &&
                        instance != null
                    ) {
                        VersionsManager.versions.value.firstOrNull {
                            it.getVersionName() == instance
                        }
                    } else {
                        VersionsManager.currentVersion.value
                    }
                    when {
                        version == null -> false
                        isGameProcessAlive(this@MainActivity) -> false
                        launchGameViewModel.launchGameOperation.value !=
                            LaunchGameOperation.None -> false
                        launchGameViewModel.launchFlow.value != null -> false
                        else -> {
                            lifecycleScope.launch {
                                com.movtery.zalithlauncher.path.GameDirMigration
                                    .ensureStorageAccess(this@MainActivity)
                                val before =
                                    launchGameViewModel.launchGameOperation.value
                                launchGameViewModel.tryLaunch(version)
                                emitGameLaunchedIfAccepted(
                                    before, version.getVersionName()
                                )
                            }
                            true
                        }
                    }
                }
            }
            ZyNovaPluginApi.ACTION_OPEN_SETTINGS -> {
                val settingsKey = when (target) {
                    "basic" -> NormalNavKey.Settings.Launcher
                    "game" -> NormalNavKey.Settings.Game
                    "renderer" -> NormalNavKey.Settings.Renderer
                    "network" -> NormalNavKey.Settings.Network
                    "ai" -> NormalNavKey.Settings.AI
                    "advanced" -> NormalNavKey.Settings.Advanced
                    "plugins" -> NormalNavKey.Settings.Plugins
                    "about" -> NormalNavKey.Settings.AboutInfo
                    else -> null
                }
                if (settingsKey == null) {
                    false
                } else {
                    lifecycleScope.launch {
                        screenBackStackModel.mainScreen.navigateTo(
                            screenBackStackModel.settingsScreen
                        )
                        screenBackStackModel.settingsScreen.backStack
                            .navigateOnce(settingsKey)
                    }
                    true
                }
            }
            ZyNovaPluginApi.ACTION_OPEN_INSTANCES -> {
                lifecycleScope.launch {
                    screenBackStackModel.mainScreen.navigateTo(
                        NormalNavKey.VersionsManager
                    )
                }
                true
            }
            ZyNovaPluginApi.ACTION_OPEN_DOWNLOAD -> {
                lifecycleScope.launch {
                    screenBackStackModel.navigateToDownload()
                }
                true
            }
            else -> false
        }
    }

    /**
     * 启动请求真被受理（操作状态从 None 进入 TryLaunch）才发
     * game_launched：已运行改返回游戏、流程进行中被忽略、
     * 年龄规则拦截等情况都不发，避免插件收到假事件。
     * 注：TryLaunch 之后仍可能被启动前检查（渲染器不支持等）
     * 拦下，事件语义是「启动流程已受理」，文档需按此口径写。
     */
    private fun emitGameLaunchedIfAccepted(
        before: LaunchGameOperation,
        instanceName: String?
    ) {
        if (before == LaunchGameOperation.None &&
            launchGameViewModel.launchGameOperation.value is
            LaunchGameOperation.TryLaunch
        ) {
            PluginManager.emitEvent(
                ZyNovaPluginApi.EVENT_GAME_LAUNCHED,
                instanceName
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //每次进入主界面再核一次签名（分散校验点）
        if (!IntegrityHooks.sanity(this)) return
        //⚠️ 必须在这里才第一次求值存储状态：super.onCreate() 之后 base context 才挂上，
        //放到字段初始化里会在 Android 8–10 上构造期空指针（议题 #107）。
        storageGrantedState.value = com.movtery.zalithlauncher.utils.isStorageReady(this)
        //处理外部导入
        val isImporting = handleImportIfNeeded(intent)
        //处理「游戏内菜单 → 多人联机」的跨进程请求（进程被杀后从游戏返回时走这里）
        handleOpenMultiplayerIfNeeded(intent)
        //崩溃页换渲染器重试：进程重建后从这里消费
        handleRetryInstanceIfNeeded(intent)

        //加载渲染器/插件失败隔离：任一失败只记日志，不崩主进程、不挡另一项
        runCatching { Renderers.init() }
            .onFailure { Logger.error("MainActivity", "Failed to init renderers", it) }
        runCatching { PluginLoader.loadAllPlugins(this, false) }
            .onFailure { Logger.error("MainActivity", "Failed to load plugins", it) }
        //独立进程插件：发现并绑定已批准启用的扩展 APP（后台线程），
        //代办动作（启动实例 / 打开设置页）由宿主以自己身份执行。
        PluginManager.actionHandler = pluginActionHandler
        lifecycleScope.launch(Dispatchers.IO) {
            PluginManager.initialize(this@MainActivity)
        }
        refreshData()

        //注册文件管理器事件监听
        fmEventRegistrar = FileManagerEventRegistrar(this, ::onFileManagerEvent).also { it.start() }

        //初始化通知管理（创建渠道）
        NotificationManager.initManager(this)

        //检查更新
        if (!isImporting && launcherUpgradeViewModel.operation == LauncherUpgradeOperation.None) {
            lifecycleScope.launch {
                launcherUpgradeViewModel.checkOnAppStart()
            }
        }

        //错误信息展示
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                errorViewModel.errorEvents.collect { tm ->
                    errorViewModel.showErrorDialog(
                        context = this@MainActivity,
                        tm = tm
                    )
                }
            }
        }

        //事件处理
        lifecycleScope.launch {
            eventViewModel.events.collect { event ->
                when (event) {
                    is EventViewModel.Event.Key.StartKeyCapture -> {
                        Logger.info("CollectEvent", "Start key capture!")
                        isCaptureKey = true
                    }
                    is EventViewModel.Event.Key.StopKeyCapture -> {
                        Logger.info("CollectEvent", "Stop key capture!")
                        isCaptureKey = false
                    }
                    is EventViewModel.Event.OpenLink -> {
                        val url = event.url
                        withContext(Dispatchers.Main) {
                            this@MainActivity.openLink(url)
                        }
                    }
                    is EventViewModel.Event.CheckUpdate -> {
                        checkUpdate()
                    }
                    is EventViewModel.Event.KeepScreen -> {
                        keepScreen(event.on)
                    }
                    is EventViewModel.Event.ImportControls -> {
                        importControlFiles(event.uris)
                    }
                    is EventViewModel.Event.DownloadPlugins -> {
                        showDownloadPlugins(event.link)
                    }
                    is EventViewModel.Event.Launch.Game -> {
                        if (allowLaunchUnderAgeRule()) {
                            com.movtery.zalithlauncher.path.GameDirMigration.ensureStorageAccess(this@MainActivity)
                            val before = launchGameViewModel.launchGameOperation.value
                            launchGameViewModel.tryLaunch(event.version)
                            emitGameLaunchedIfAccepted(
                                before,
                                event.version?.getVersionName()
                                    ?: VersionsManager.currentVersion.value
                                        ?.getVersionName()
                            )
                        }
                    }
                    is EventViewModel.Event.Launch.PlayServer -> {
                        if (allowLaunchUnderAgeRule()) {
                            com.movtery.zalithlauncher.path.GameDirMigration.ensureStorageAccess(this@MainActivity)
                            val before = launchGameViewModel.launchGameOperation.value
                            launchGameViewModel.quickPlayServer(event.version, event.address)
                            emitGameLaunchedIfAccepted(
                                before, event.version.getVersionName()
                            )
                        }
                    }
                    is EventViewModel.Event.Launch.PlaySave -> {
                        if (allowLaunchUnderAgeRule()) {
                            com.movtery.zalithlauncher.path.GameDirMigration.ensureStorageAccess(this@MainActivity)
                            val before = launchGameViewModel.launchGameOperation.value
                            launchGameViewModel.quickPlaySave(event.version, event.saveName)
                            emitGameLaunchedIfAccepted(
                                before, event.version.getVersionName()
                            )
                        }
                    }
                    is EventViewModel.Event.LogShare.ShareGameLog -> {
                        val file = event.logFile
                        if (file.exists()) {
                            logsUploadViewModel.check(file)
                            logShareViewModel.openMenu(file)
                        }
                    }
                    is EventViewModel.Event.HomePage.Reload -> {
                        homePageViewModel.reloadPage()
                    }
                    is EventViewModel.Event.HomePage.Event -> {
                        val event0 = event.event
                        handleHomePageEvent(event0.key, event0.data)
                    }
                    is EventViewModel.Event.VulkanCheck -> {
                        checkVulkan(event.version)
                    }
                    is EventViewModel.Event.ShowToast -> {
                        Toast.makeText(
                            this@MainActivity,
                            event.text.toAndroidString(this@MainActivity),
                            event.duration
                        ).show()
                    }
                    is EventViewModel.Event.OpenFileManager -> {
                        FileManagerLauncher.launch(
                            context = this@MainActivity,
                            rootPath = event.rootPath,
                            currentPath = event.currentPath,
                            logsDir = PathManager.DIR_LAUNCHER_LOGS.absolutePath
                        )
                    }
                    else -> {
                        //忽略
                    }
                }
            }
        }

        val finishedGame = AllSettings.finishedGame
        val showSponsorship = AllSettings.showSponsorship

        val festivals = getTodayFestivals(
            containsChinese = isChinese(this@MainActivity)
        )

        setContent {
            ZalithLauncherTheme(
                backgroundViewModel = backgroundViewModel,
                festivals = festivals
            ) {
                //地区检查：放行 onboarding/LegalRegions.ALL 里的开放地区；
                //判定失败（拿不到国家且时区反查异常）时默认放行，避免误拦（见 RegionGate.decision）
                if (!com.movtery.zalithlauncher.onboarding.RegionGate.isAllowed()) {
                    com.movtery.zalithlauncher.onboarding.RegionBlockedScreen(
                        onExit = {
                            //安全退出：不伪造崩溃，先结束任务栈再结束进程
                            finishAffinity()
                            android.os.Process.killProcess(android.os.Process.myPid())
                        }
                    )
                    return@ZalithLauncherTheme
                }

                //冷启动的条款/权限门禁已前移到 SplashActivity 的流程状态机
                //（开场 → 条款/年龄 → 公共目录权限 → 解压 → 主界面），正常冷启动
                //走到这里时两关都已通过、状态已落盘，下面两道门禁不会重复展示。
                //这里保留它们只作兜底：MainActivity 被直接拉起（不经 Splash）、
                //或运行中途权限被收回时，仍能拦住；顺序与 Splash 保持一致
                //（先条款、后权限），迁移门禁仍在最后。
                //
                //首次启动：先看 3 份合并文档（每份滑到底并勾选）+ 选年龄，完成后才进主界面
                val onboardingDone = androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(!OnboardingState.needsOnboarding())
                }
                if (!onboardingDone.value) {
                    com.movtery.zalithlauncher.onboarding.OnboardingScreen(
                        onDone = { onboardingDone.value = true }
                    )
                    return@ZalithLauncherTheme
                }

                //存储权限门禁：没有「所有文件访问」就没法读写 /ZyNova。
                //⚠️ P0：这个状态挂在 Activity 上（不是 remember），并在 onResume 里重新求值——
                //用户运行中途把权限关掉时，回到前台必须**重新弹出这一页**，
                //否则整个界面还在用已经读不到的路径，看起来就是"数据全没了"。
                if (!storageGrantedState.value) {
                    com.movtery.zalithlauncher.ui.screens.splash.StoragePermissionScreen(
                        onGranted = {
                            //刚拿到权限：重新解析路径，这次才会真正切到公共目录 /ZyNova，
                            //并让游戏目录管理器重读一遍（否则实例列表还停在私有目录）
                            runCatching {
                                com.movtery.zalithlauncher.context.refreshContext(this@MainActivity)
                                refreshData()
                            }
                            storageGrantedState.value = true
                        },
                        onExit = {
                            finishAffinity()
                            android.os.Process.killProcess(android.os.Process.myPid())
                        }
                    )
                    return@ZalithLauncherTheme
                }

                //老用户升级：私有目录里还有游戏数据时，**强制**迁到公共目录（/ZyNova）
                var migrationPending by remember {
                    mutableStateOf(com.movtery.zalithlauncher.path.GameDirMigration.needsMigration())
                }
                if (migrationPending) {
                    com.movtery.zalithlauncher.ui.screens.splash.GameDataMigrationScreen(
                        onDone = { migrationPending = false }
                    )
                    return@ZalithLauncherTheme
                }
                ObserveFullScreenSetting(AllSettings.launcherFullScreen.state)
                Box {
                    Background(
                        modifier = Modifier.fillMaxSize(),
                        viewModel = backgroundViewModel
                    )

                    CompositionLocalProvider(
                        LocalHomePageViewModel provides homePageViewModel
                    ) {
                        MainScreen(
                            screenBackStackModel = screenBackStackModel,
                            eventViewModel = eventViewModel,
                            modpackImportViewModel = modpackImportViewModel,
                            gameDownloadViewModel = gameDownloadViewModel,
                            modPackViewModel = modPackViewModel,
                            submitError = {
                                errorViewModel.showError(it)
                            }
                        )
                    }

                    //节日彩蛋效果层
                    FestivalEffects(
                        modifier = Modifier.fillMaxSize(),
                        festivals = festivals
                    )

                    //公告通知：异步拉取不阻塞首屏，点空白处/返回键关闭
                    AnnouncementHost()

                    //升级迁移一次性提示（熔断插件建议卸载/旧曲库已导出），
                    //公告在场时排队等公告关闭后再弹，只弹一次
                    UpgradeNoticeHost()

                    //启动游戏操作流程
                    LaunchGameOperation(
                        activity = this@MainActivity,
                        eventViewModel = eventViewModel,
                        launchGameViewModel = launchGameViewModel,
                        exitActivity = {
                            this@MainActivity.finish()
                        },
                        ensureVulkanSupported = vulkanCheckerViewModel::ensureSupported,
                        submitError = {
                            errorViewModel.showError(it)
                        },
                        toAccountManageScreen = { menu ->
                            screenBackStackModel.mainScreen.navigateTo(
                                screenKey = NormalNavKey.AccountManager(menu)
                            )
                        },
                        toVersionManageScreen = {
                            screenBackStackModel.mainScreen.removeAndNavigateTo(
                                remove = NestedNavKey.VersionSettings::class,
                                screenKey = NormalNavKey.VersionsManager
                            )
                        },
                        navigateToWeb = { url ->
                            screenBackStackModel.mainScreen.backStack.navigateToWeb(url)
                        },
                        backToMain = {
                            screenBackStackModel.mainScreen.clearWith(NormalNavKey.LauncherMain)
                        },
                        checkIfInWebScreen = {
                            screenBackStackModel.mainScreen.currentKey is NormalNavKey.WebScreen
                        }
                    )

                    //启动游戏流程展示
                    val launchFlow by launchGameViewModel.launchFlow.collectAsStateWithLifecycle()
                    val flow = launchFlow
                    if (flow != null) {
                        val launchTasks by flow.tasksFlow.collectAsStateWithLifecycle()
                        TitleTaskFlowDialog(
                            title = stringResource(R.string.main_launch_game),
                            tasks = launchTasks,
                            onCancel = {
                                launchGameViewModel.cancel()
                            }
                        )
                    }
                }

                //28.2.4 新需求：游戏内菜单点了「多人联机」→ 落到启动器的「多人联机」页。
                //⚠️ 必须放在 composition 之后的 LaunchedEffect 里改导航栈（不能直接在组合期间改）：
                //MainScreen 组合出来时栈里只有 LauncherMain（NestedNavKey.Main 的 init），
                //而 NavigationUI 自己的 `LaunchedEffect(currentKey)` 也会同步一次 currentKey；
                //放在 MainScreen 之后注册，保证我们的改动是「最后写入」，不会被它覆盖。
                //改法与顶部胶囊的 openTab(NormalNavKey.Multiplayer) 一致：
                //先把栈清成只有主界面，再压入多人联机页 → 返回键严格回到主界面。
                if (openMultiplayerRequest.value) {
                    LaunchedEffect(Unit) {
                        runCatching {
                            val mainScreen = screenBackStackModel.mainScreen
                            mainScreen.clearWith(NormalNavKey.LauncherMain)
                            mainScreen.navigateTo(NormalNavKey.Multiplayer)
                        }
                        //无论成功与否都清掉标记：否则一旦出错，每次重组都会重试导航
                        openMultiplayerRequest.value = false
                    }
                }

                //崩溃页换渲染器重试：等版本列表刷新完，按实例名找到版本后
                //走正常启动流程；找不到 / 被年龄规则拦下就停在主界面，
                //一次性覆盖仍在有效期内，用户手动点启动同样生效。
                val retryInstance = retryInstanceRequest.value
                if (retryInstance != null) {
                    LaunchedEffect(retryInstance) {
                        runCatching {
                            //版本列表刷新是异步链（reloadPath → refresh），
                            //waitForRefresh 在刷新还没开始时会立刻返回，
                            //所以限时轮询等实例出现；超时就停在主界面，
                            //一次性覆盖仍在有效期内，手动点启动同样生效。
                            var version = VersionsManager.versions.value.firstOrNull {
                                it.getVersionName() == retryInstance
                            }
                            var waitedMillis = 0L
                            while (version == null && waitedMillis < 15_000L) {
                                delay(250L)
                                waitedMillis += 250L
                                VersionsManager.waitForRefresh()
                                version = VersionsManager.versions.value.firstOrNull {
                                    it.getVersionName() == retryInstance
                                }
                            }
                            if (version == null) {
                                Logger.warning(
                                    "MainActivity",
                                    "Crash retry instance not found: $retryInstance"
                                )
                            } else if (allowLaunchUnderAgeRule()) {
                                com.movtery.zalithlauncher.path.GameDirMigration
                                    .ensureStorageAccess(this@MainActivity)
                                launchGameViewModel.tryLaunch(version)
                            }
                        }.onFailure {
                            Logger.warning("MainActivity", "Crash retry launch failed", it)
                        }
                        retryInstanceRequest.value = null
                    }
                }

                //显示赞助支持的小弹窗
                if (!isImporting && finishedGame.state >= 100 && showSponsorship.state) {
                    SimpleAlertDialog(
                        title = stringResource(R.string.about_sponsor),
                        text = stringResource(R.string.game_saponsorship_finished_game, finishedGame.state),
                        dismissText = stringResource(R.string.generic_close),
                        onDismiss = {
                            showSponsorship.save(false)
                        },
                        onConfirm = {
                            showSponsorship.save(false)
                            eventViewModel.sendEvent(
                                EventViewModel.Event.OpenLink(URL_SUPPORT)
                            )
                        }
                    )
                }

                ModpackImportOperation(
                    operation = modpackImportViewModel.importOperation,
                    changeOperation = { modpackImportViewModel.importOperation = it },
                    importer = modpackImportViewModel.importer,
                    onCancel = {
                        modpackImportViewModel.cancel()
                        lifecycleScope.launch {
                            keepScreen(false)
                        }
                    }
                )

                //用户确认版本名称 操作流程
                ModpackVersionNameOperation(
                    operation = modpackImportViewModel.versionNameOperation,
                    onConfirmVersionName = { name ->
                        modpackImportViewModel.confirmVersionName(name)
                    },
                    onCancel = {
                        modpackImportViewModel.cancel()
                    }
                )

                //用户确认使用移动网络 操作流程
                ModpackConfirmUseMobileDataOperation(
                    operation = modpackImportViewModel.confirmMobileDataOperation,
                    onConfirmUse = { use ->
                        modpackImportViewModel.confirmUseMobileData(use)
                    }
                )

                //整合包医生体检报告：解析后、安装前等用户决定继续
                ModpackDoctorReportDialog(
                    report = modpackImportViewModel.doctorReport,
                    onConfirm = { continueImport ->
                        modpackImportViewModel.confirmDoctorReport(continueImport)
                    }
                )

                //游戏版本 / 整合包下载安装的弹窗宿主（议题 #72）：
                //放在 Activity 顶层，无论用户当前在哪个页面，「安装成功」「输入版本名」都能正常弹出并完成
                GameDownloadInstallDialogs(
                    viewModel = gameDownloadViewModel,
                    eventViewModel = eventViewModel
                )

                ModPackDownloadInstallDialogs(
                    viewModel = modPackViewModel,
                    eventViewModel = eventViewModel
                )

                //游戏日志分享菜单
                val logFile = logShareViewModel.currentLogFile
                if (logShareViewModel.showMenu && logFile != null) {
                    LogShareMenu(
                        operation = LogShareMenuOperation.ShowMenu,
                        onChange = { operation ->
                            if (operation == LogShareMenuOperation.None) {
                                logShareViewModel.closeMenu()
                            }
                        },
                        onView = {
                            screenBackStackModel.mainScreen.backStack.navigateToLogView(
                                logPath = logFile.absolutePath
                            )
                            logShareViewModel.closeMenu()
                        },
                        onShare = {
                            shareFile(this@MainActivity, logFile)
                            logShareViewModel.closeMenu()
                        },
                        canUpload = logsUploadViewModel.canUpload,
                        onUpload = {
                            logsUploadViewModel.operation = ShareLinkOperation.Tip
                            logShareViewModel.closeMenu()
                        }
                    )
                }

                ShareLinkOperation(
                    operation = logsUploadViewModel.operation,
                    onChange = { logsUploadViewModel.operation = it },
                    onUploadChancel = { logsUploadViewModel.cancel() },
                    onUpload = {
                        logFile?.let { file ->
                            logsUploadViewModel.upload(file) { link ->
                                openLink(link)
                                copyText(COPY_LABEL_LINK, link, this@MainActivity)
                            }
                        }
                    }
                )

                //检查更新操作流程
                LauncherUpgradeOperation(
                    operation = launcherUpgradeViewModel.operation,
                    onChanged = { launcherUpgradeViewModel.operation = it },
                    onIgnoredClick = { ver ->
                        AllSettings.lastIgnoredVersionName.save(ver)
                    },
                    onLinkClick = { eventViewModel.sendEvent(EventViewModel.Event.OpenLink(it)) }
                )

                val vcOperation by vulkanCheckerViewModel.vcOperation.collectAsStateWithLifecycle()
                VulkanChecker(
                    operation = vcOperation,
                    onChange = {
                        vulkanCheckerViewModel.changeOperation(it)
                    },
                    startCheck = { version ->
                        eventViewModel.sendEvent(
                            EventViewModel.Event.VulkanCheck(version)
                        )
                    },
                    confirmResult = {
                        vulkanCheckerViewModel.resumeCont()
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleImportIfNeeded(intent)
        //从游戏里点「多人联机」回来时，MainActivity 往往还活着（singleTop + REORDER_TO_FRONT）
        handleOpenMultiplayerIfNeeded(intent)
        handleRetryInstanceIfNeeded(intent)
        runCatching { Renderers.init(true) }
            .onFailure { Logger.error("MainActivity", "Failed to reload renderers", it) }
        runCatching { PluginLoader.loadAllPlugins(this, true) }
            .onFailure { Logger.error("MainActivity", "Failed to reload plugins", it) }
    }

    override fun onDestroy() {
        //关应用清 Discord 状态；旋转等重建不清（onResume 会重新挂发呆状态）
        if (isFinishing) DiscordPresence.stop()
        //注销自己注册的插件代办处理器，防单例捕获已销毁 Activity
        PluginManager.clearActionHandler(pluginActionHandler)
        fmEventRegistrar?.stop()
        fmEventRegistrar = null
        super.onDestroy()
    }

    /**
     * 文件管理器文件变更事件处理
     */
    private fun onFileManagerEvent(event: FileManagerEvent) {
        val versionsHome = File(getVersionsHome()).absolutePath
        val touchesVersions = event.changedDirs.any { dir ->
            val normalized = File(dir).absolutePath
            normalized == versionsHome || normalized.startsWith("$versionsHome${File.separator}")
        }
        if (touchesVersions) {
            VersionsManager.refresh("[FileManager] ${event.type.name}")
        }
    }

    /**
     * 检查设备 Vulkan 支持情况
     */
    private suspend fun checkVulkan(version: Version) {
        //Vulkan 检测失败降级为 Failed 结果页，绝不抛异常崩主进程，
        //也绝不让等待检测的启动协程悬空
        val result = try {
            vulkanCheckerViewModel.check(version)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (th: Throwable) {
            Logger.error("MainActivity", "Vulkan check failed", th)
            com.movtery.zalithlauncher.utils.device.VulkanCheckResult.Failed(
                message = th.message ?: th.javaClass.simpleName,
                deviceInfo = com.movtery.zalithlauncher.utils.device.VulkanDeviceInfo.collect(null),
                useCustomDriver = false,
                driverName = null
            )
        }
        withContext(Dispatchers.Main) {
            runCatching {
                vulkanCheckerViewModel.changeOperation(VCOperation.Result(result, version))
            }.onFailure {
                Logger.error("MainActivity", "Failed to show Vulkan check result", it)
                vulkanCheckerViewModel.resumeCont()
            }
        }
    }

    /**
     * 检查启动器更新
     */
    private fun checkUpdate() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val success = launcherUpgradeViewModel.checkManually(
                    onInProgress = {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, getString(R.string.generic_in_progress), Toast.LENGTH_SHORT).show()
                        }
                    },
                    onIsLatest = {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, getString(R.string.upgrade_is_latest), Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                if (!success) throw RuntimeException()
            } catch (_: TooFrequentOperationException) {
                //太频繁了
                return@launch
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, getString(R.string.upgrade_get_remote_failed), Toast.LENGTH_SHORT).show()
                }
                return@launch
            }
        }
    }

    /**
     * 处理自定义主页的事件
     */
    private suspend fun handleHomePageEvent(
        key: String,
        data: String?
    ) {
        runCatching {
            when (key) {
                //浏览器内打开指定链接
                "url" -> {
                    data?.let { url ->
                        val trimmed = url.trim()
                        //防止 file://、intent:// 等危险 scheme
                        if (trimmed.startsWith("http://", ignoreCase = true) ||
                            trimmed.startsWith("https://", ignoreCase = true)
                        ) {
                            withContext(Dispatchers.Main) {
                                this@MainActivity.openLink(trimmed)
                            }
                        } else {
                            Logger.warning("HomePage", "Blocked unsafe URL from homepage event: $trimmed")
                        }
                    }
                }
                //检查启动器更新
                "check_update" -> checkUpdate()
                //启动当前选中的游戏版本
                "launch_game" -> {
                    //与其它启动入口一致：年龄门禁 + 存储访问，不得绕过
                    if (!allowLaunchUnderAgeRule()) return@runCatching
                    com.movtery.zalithlauncher.path.GameDirMigration.ensureStorageAccess(this@MainActivity)
                    val serverIp = data?.let { raw ->
                        runCatching {
                            val parms = raw.split("=", limit = 2)
                            if (parms.size == 2 && parms[0] == "server") {
                                parms[1].trim()
                            } else null
                        }.onFailure { e ->
                            Logger.warning("HomePage", "Failed to parse quick join server parameters: $raw", e)
                        }.getOrNull()
                    }
                    if (!serverIp.isNullOrEmpty()) {
                        //禁止控制字符与换行，防止注入命令行参数或配置文件
                        if (serverIp.none { it.code < 32 }) {
                            val before = launchGameViewModel.launchGameOperation.value
                            launchGameViewModel.tryPlayServer(serverIp)
                            emitGameLaunchedIfAccepted(
                                before,
                                VersionsManager.currentVersion.value?.getVersionName()
                            )
                        } else {
                            Logger.warning("HomePage", "Invalid server address from homepage event: $serverIp")
                        }
                    } else {
                        val before = launchGameViewModel.launchGameOperation.value
                        launchGameViewModel.tryLaunch()
                        emitGameLaunchedIfAccepted(
                            before,
                            VersionsManager.currentVersion.value?.getVersionName()
                        )
                    }
                }
                //复制指定文本
                "copy" -> {
                    data?.let { text ->
                        val trimmed = text.trim()
                        withContext(Dispatchers.Main) {
                            copyText(
                                null,
                                trimmed.take(10_000), //限制复制内容长度
                                this@MainActivity,
                                showToast = true
                            )
                        }
                    }
                }
                //刷新主页
                "refresh_page" -> homePageViewModel.reloadPage()
                //分享游戏日志
                "share_game_log" -> {
                    VersionsManager.currentVersion.value?.let { version ->
                        VersionsManager.getLatestLog(version).takeIf { it.exists() }
                    }?.let { logFile ->
                        withContext(Dispatchers.Main) {
                            logsUploadViewModel.check(logFile)
                            logShareViewModel.openMenu(logFile)
                        }
                    }
                }
                else -> {
                    Logger.warning("HomePage", "Unknown homepage event: key=$key, data=$data")
                }
            }
        }.onFailure { e ->
            Logger.warning("HomePage", "Failed to handle homepage event: key=$key, data=$data", e)
        }
    }

    /**
     * 是否保持屏幕不熄屏
     */
    private suspend fun keepScreen(on: Boolean) {
        withContext(Dispatchers.Main) {
            window?.apply {
                if (on) {
                    addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
    }

    /**
     * 弹出下载插件的链接提示对话框
     */
    private suspend fun showDownloadPlugins(link: EventViewModel.Event.DownloadPlugins.Links) {
        //匹配当前系统语言可见的网盘链接
        val locale = Locale.getDefault()
        val cloudDrive = link.cloudDrives.sortedByDescending {
            it.language.contains("_")
        }.find { drive ->
            locale.compareLangTag(drive.language)
        }

        withContext(Dispatchers.Main) {
            val builder = MaterialAlertDialogBuilder(this@MainActivity)
                .setTitle(R.string.plugin_download_title)
                .setMessage(R.string.plugin_download_summary)
                .setPositiveButton("Github") { dialog, _ ->
                    openLinkInternal(link.github)
                    dialog.dismiss()
                }

            cloudDrive?.link?.let { link ->
                builder.setNegativeButton(R.string.upgrade_cloud_drive) { dialog, _ ->
                    openLinkInternal(link)
                    dialog.dismiss()
                }
            }

            builder.showThemed()
        }
    }

    /**
     * 导入控制布局
     */
    private fun importControlFiles(uris: List<Uri>) {
        fun showError(
            title: AndroidStringText = androidText(R.string.control_manage_import_failed),
            message: AndroidStringText
        ) {
            errorViewModel.showError(
                ErrorViewModel.ThrowableMessage(
                    title = title,
                    message = message
                )
            )
        }
        TaskSystem.submitTask(
            Task.runTask(
                dispatcher = Dispatchers.IO,
                task = {
                    var done = false
                    uris.forEach { uri ->
                        val inputStream = contentResolver.openInputStream(uri) ?: run {
                            showError(message = androidText(R.string.multirt_runtime_import_failed_input_stream))
                            return@forEach
                        }
                        ControlManager.importControl(
                            inputStream = inputStream,
                            onSerializationError = {
                                showError(
                                    message = buildAppendedText {
                                        append(R.string.control_manage_import_failed_to_parse)
                                        append("\n")
                                        append(it.getMessageOrToString())
                                    }
                                )
                            },
                            catchedError =  {
                                showError(message = androidText(it.getMessageOrToString()))
                            },
                            onFinished = {
                                done = true
                            }
                        )
                    }
                    ControlManager.refresh()
                    if (done) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@MainActivity,
                                getString(R.string.generic_done),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )
        )
    }

    /**
     * 处理外部导入
     * @return 是否有导入任务正在进行中
     */
    /**
     * 未成年人游玩时段校验：未满 18 周岁时，只允许周五/周六/周日 20:00–21:00 启动游戏。
     *
     * @return true 允许启动
     */
    private fun allowLaunchUnderAgeRule(): Boolean {
        if (!OnboardingState.needsTimeLimit()) return true
        if (MinorTimeGate.isAllowedNow()) return true
        val reason = MinorTimeGate.blockReason()
        android.widget.Toast.makeText(
            this,
            getString(R.string.onboarding_minor_blocked, reason),
            android.widget.Toast.LENGTH_LONG
        ).show()
        return false
    }

    /**
     * 处理「游戏内菜单 → 多人联机」的跨进程请求。
     *
     * 游戏界面在 `:game` 进程，只能靠 Intent extra 表达「回来之后要打开哪个页面」：
     * - 启动器进程还活着（用户之前用「返回游戏」回去过）→ `REORDER_TO_FRONT | SINGLE_TOP` 触发 [onNewIntent]；
     * - 启动器进程已经结束（正常启动游戏后 MainActivity 会 finish）→ 新建实例走 [onCreate]。
     * 两条路都读同一个 extra，交给 Compose 侧消费。
     *
     * ⚠️ 读完立刻 `removeExtra`：Activity 因内存回收 / 「不保留活动」重建时会把原始 intent 再投递一次，
     * 不删的话用户明明已经离开多人联机页，屏幕一转又被弹回去。
     */
    private fun handleOpenMultiplayerIfNeeded(intent: Intent?) {
        if (intent == null) return
        if (!intent.getBooleanExtra(EXTRA_OPEN_MULTIPLAYER, false)) return
        intent.removeExtra(EXTRA_OPEN_MULTIPLAYER)
        openMultiplayerRequest.value = true
    }

    /**
     * 处理崩溃页的换渲染器重试请求（[EXTRA_RETRY_INSTANCE]）。
     * 读完立刻 `removeExtra`，理由同 [handleOpenMultiplayerIfNeeded]：
     * Activity 重建时原始 intent 会再投递一次，不能重复自动启动。
     */
    private fun handleRetryInstanceIfNeeded(intent: Intent?) {
        if (intent == null) return
        val instance = intent.getStringExtra(EXTRA_RETRY_INSTANCE)
            ?.takeIf { it.isNotBlank() } ?: return
        intent.removeExtra(EXTRA_RETRY_INSTANCE)
        retryInstanceRequest.value = instance
    }

    private fun handleImportIfNeeded(intent: Intent?): Boolean {
        if (intent == null) return false

        val type = intent.getStringExtra(EXTRA_IMPORT_TYPE) ?: return false

        val importing = when (type) {
            IMPORT_TYPE_MODPACK -> handleModpackImport(intent)
            IMPORT_TYPE_CONTROLS -> handleControlsImport(intent)
            //其它类型的文件（分享/打开方式进来的）统一「自动导入」到 App 私有目录
            else -> handleGenericImport(intent)
        }

        intent.removeExtra(EXTRA_IMPORT_TYPE)
        return importing
    }

    /**
     * @return 是否已经触发了整合包导入程序
     */
    private fun handleModpackImport(intent: Intent): Boolean {
        val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_IMPORT_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_IMPORT_URI)
        }
        if (uri != null) {
            modpackImportViewModel.import(
                context = this@MainActivity,
                uri = uri,
                onStart = {
                    lifecycleScope.launch {
                        keepScreen(true)
                    }
                },
                onStop = {
                    lifecycleScope.launch {
                        keepScreen(false)
                    }
                }
            )
        }
        return uri != null
    }

    /**
     * 任意文件的「自动导入」：分享 / 用 ZyNova 打开某个文件时，
     * 直接把它复制进 App 私有目录 `imported/`，用户之后可以从文件管理里找到。
     */
    private fun handleGenericImport(intent: Intent): Boolean {
        val uri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_IMPORT_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_IMPORT_URI)
        } ?: return false

        //DISPLAY_NAME 是外部提供者可控的：清洗成单个文件名并 canonical 校验，
        //防 `../../` 把导入文件写到 imported/ 之外覆盖已有文件
        val name = queryDisplayName(uri)?.toSafeFileNameOrNull()
            ?: ("imported_" + System.currentTimeMillis())
        val dir = java.io.File(PathManager.DIR_FILES_EXTERNAL, "imported").apply { mkdirs() }
        val target = dir.childWithinOrNull(name) ?: return false
        return runCatching {
            copyLocalFile(uri, target)
            Toast.makeText(this, getString(R.string.imported_to_private, target.absolutePath), Toast.LENGTH_LONG).show()
            Logger.info(TAG, "Imported external file to ${target.absolutePath}")
            true
        }.getOrElse { e ->
            Logger.warning(TAG, "Unable to import $uri", e)
            Toast.makeText(this, getString(R.string.import_failed, e.message ?: ""), Toast.LENGTH_LONG).show()
            false
        }
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }.getOrNull()

    /**
     * @return 是否已经触发了控制布局导入程序
     */
    private fun handleControlsImport(intent: Intent): Boolean {
        val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_IMPORT_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_IMPORT_URI)
        }
        if (uri != null) {
            importControlFiles(listOf(uri))
        }
        return uri != null
    }

    override fun onResume() {
        super.onResume()
        //Discord 状态（实验性）：主界面/其他界面显示「正在 ZyNova Launcher 发呆」，
        //失败/没装 Discord 安静跳过，绝不影响启动器
        DiscordPresence.startIdle(this)
        ControlManager.checkDefaultAndRefresh(this@MainActivity)
        //回到前台：已启用但后台被杀断开的插件立即重连，不等退避计时
        PluginManager.onHostForeground(this@MainActivity)

        //回到前台重新核对一次「所有文件访问」：用户可能刚从系统设置里关掉或打开
        val granted = com.movtery.zalithlauncher.utils.isStorageReady(this)
        if (storageGrantedState.value != granted) {
            storageGrantedState.value = granted
            //两个方向都要重算：
            //- 被收回：PathManager 会保持在公共目录（不再悄悄退回私有目录），界面切回权限门禁页；
            //- 重新授予：立刻把路径与游戏目录刷新回来，不用杀进程重启。
            runCatching {
                com.movtery.zalithlauncher.context.refreshContext(this@MainActivity)
                if (granted) refreshData()
            }
        }

        //议题 #73：进程启动后处理上次被杀留下的中断下载/安装。
        //只在进程内第一次 onResume 且存储权限就绪时执行（InstallJournal 内部静态标记防旋转重复回滚）。
        recoverInterruptedInstallsOnce()
    }

    /**
     * 启动恢复：清理/回滚上次被进程被杀打断的安装，并把结果用 Toast 告诉用户。
     *
     * 只做一次（进程内），恢复本身在 IO 线程、内部全程 try/catch，任何失败都只记日志，
     * 绝不影响启动；恢复结束后刷新一次版本列表。
     */
    private fun recoverInterruptedInstallsOnce() {
        if (!com.movtery.zalithlauncher.utils.isStorageReady(this)) {
            //没有存储权限时什么也删不掉，等拿到了再试（下次 onResume）
            return
        }
        lifecycleScope.launch {
            val results = withContext(Dispatchers.IO) {
                InstallJournal.recoverOncePerProcess()
            }
            if (results.isEmpty()) return@launch

            val messages = results.distinct().map { result ->
                when (result) {
                    InstallRecoveryResult.GAME_CLEANED ->
                        getString(R.string.download_recovery_game_cleaned)
                    InstallRecoveryResult.GAME_RESTORED ->
                        getString(R.string.download_recovery_game_restored)
                    InstallRecoveryResult.GAME_RESTORE_FAILED ->
                        getString(R.string.download_recovery_game_restore_failed)
                    InstallRecoveryResult.MODPACK_CLEANED ->
                        getString(R.string.download_recovery_modpack_cleaned)
                }
            }.distinct()
            Toast.makeText(
                this@MainActivity,
                messages.joinToString(separator = "\n"),
                Toast.LENGTH_LONG
            ).show()
            VersionsManager.refresh("[InstallRecovery] interrupted downloads/installs recovered")
        }
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (isCaptureKey) {
            Logger.info(TAG, "Capture key event: $event")
            eventViewModel.sendEvent(EventViewModel.Event.Key.OnKeyDown(event))
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    companion object {
        /**
         * 游戏内菜单 → 启动器「多人联机」页。
         *
         * 游戏界面跑在 `:game` 进程，看不到主进程的导航栈，所以只传一个「意图」：
         * MainActivity 收到后由 Compose 侧的 LaunchedEffect 消费，导航到 `NormalNavKey.Multiplayer`
         * （那一页同时有陶瓦 / 樱花内网穿透两种联机模式）。
         */
        const val EXTRA_OPEN_MULTIPLAYER = "EXTRA_OPEN_MULTIPLAYER"

        /**
         * 崩溃页「换一个渲染器重试」→ 回主界面重新启动指定实例。
         * 只带实例名；换哪个渲染器由一次性覆盖状态决定，不经 Intent 传，
         * 更不带账号信息。
         */
        const val EXTRA_RETRY_INSTANCE = "EXTRA_RETRY_INSTANCE"
    }
}