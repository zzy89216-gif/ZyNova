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
import android.app.ActivityOptions
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.movtery.zalithlauncher.utils.device.Architecture
import com.movtery.zalithlauncher.ui.screens.splash.ArchMismatchScreen
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.SplashException
import com.movtery.zalithlauncher.components.Components
import com.movtery.zalithlauncher.components.InstallableItem
import com.movtery.zalithlauncher.components.UnpackComponentsTask
import com.movtery.zalithlauncher.components.jre.Jre
import com.movtery.zalithlauncher.components.jre.UnpackJnaTask
import com.movtery.zalithlauncher.components.jre.UnpackJreTask
import com.movtery.zalithlauncher.context.refreshContext
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.base.BaseAppCompatActivity
import com.movtery.zalithlauncher.ui.screens.splash.SplashScreen
import com.movtery.zalithlauncher.ui.theme.ZalithLauncherTheme
import com.movtery.zalithlauncher.utils.security.IntegrityHooks
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import com.movtery.zalithlauncher.ui.theme.onBackgroundColor
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.viewmodel.SplashBackStackViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

private const val TAG = "SplashActivity"

const val EXTRA_IMPORT_ACTION = "EXTRA_IMPORT_ACTION"
const val EXTRA_IMPORT_URI    = "EXTRA_IMPORT_URI"
const val EXTRA_IMPORT_TYPE   = "EXTRA_IMPORT_TYPE"

const val IMPORT_TYPE_MODPACK = "modpack"
const val IMPORT_TYPE_CONTROLS = "controls"
const val IMPORT_TYPE_UNKNOWN = "unknown"

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : BaseAppCompatActivity() {
    private val unpackItems: MutableList<InstallableItem> = ArrayList()
    private val finishedTaskCount = AtomicInteger(0)

    /**
     * 待处理的外部导入（整合包 / 按键映射）。
     *
     * 冷启动流程（开场 → 条款 → 权限 → 解压）走完之前收到的导入都先暂存在这里，
     * 流程结束时由 [finishSplash] 转交 MainActivity，不打断正在走的步骤、也不丢失。
     * 冷启动本身就是导入 intent 时同样先暂存：之后即使用户点桌面图标
     * （onNewIntent 换成 launcher intent），导入也不会被覆盖掉。
     */
    private var pendingImportIntent: Intent? = null

    /** 冷启动流程是否已经结束（已转交主界面 / 导入），防止重复跳转 */
    private var flowFinished = false

    /** 解压任务是否已经启动过，防止重复启动 */
    private var unpackStarted = false

    private val backStackViewModel: SplashBackStackViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        //启动完整性检查：本地签名是主判据；GitHub 指纹异步核对（失败不阻塞离线启动）。
        if (!IntegrityHooks.sanity(this)) {
            finish()
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            if (IntegrityHooks.sanityWithRemote(this@SplashActivity) == false) {
                withContext(Dispatchers.Main) {
                    IntegrityHooks.report(this@SplashActivity)
                    finish()
                }
            }
        }

        //架构不匹配拒绝进入（同步上游 #2245；通用包 BUILD_ARCH=all 不触发）
        if (!Architecture.isBuildArchCompatible(BuildKeys.BUILD_ARCH, Architecture.getDeviceArchitecture())) {
            setContent {
                ZalithLauncherTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = backgroundColor(),
                        contentColor = onBackgroundColor()
                    ) {
                        ArchMismatchScreen()
                    }
                }
            }
            return
        }

        //只检查解压状态、不真正解压：新用户先走开场 → 条款 → 权限，
        //解压排在最后且仅在有未完成任务时才展示（见 SplashScreen 流程状态机）。
        initUnpackItems()
        checkAllTask()
        if (areAllTasksFinished()) {
            Logger.info(TAG, "All content that needs to be extracted is already the latest version!")
        }

        //冷启动就是导入 intent：先暂存，流程走完再转交（开场可点跳过，导入不丢失）
        if (isImportIntent(intent) && !isLauncherIntent(intent)) {
            pendingImportIntent = intent
        }

        //每次冷启动都先展示开场页：即使解压已全部完成、条款/权限都不需要，
        //也不能再像以前那样直接跳 MainActivity 绕过开场。
        setContent {
            ZalithLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = backgroundColor(),
                    contentColor = onBackgroundColor()
                ) {
                    SplashScreen(
                        startAllTask = { startAllTask() },
                        unpackItems = unpackItems,
                        screenViewModel = backStackViewModel,
                        needsUnpack = !areAllTasksFinished(),
                        onFlowFinished = { finishSplash() },
                        onStorageGranted = {
                            //刚拿到公共目录权限：重新解析路径切到 /ZyNova，
                            //与 MainActivity 权限门禁里的做法一致
                            runCatching { refreshContext(this@SplashActivity) }
                        },
                        onExit = {
                            //安全退出：不伪造崩溃，先结束任务栈再结束进程
                            finishAffinity()
                            android.os.Process.killProcess(android.os.Process.myPid())
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        //流程进行中（开场 / 条款 / 权限 / 解压任一步）收到的外部导入一律暂存，
        //等流程走完由 finishSplash() 转交：不打断用户正在走的步骤，
        //也不因为解压恰好已完成就绕过条款/权限直接进主界面。
        //流程已结束时本 Activity 正在 finish，后续导入会以新的冷启动进来，
        //同样先走开场（可点跳过）再转交。
        if (isImportIntent(intent) && !isLauncherIntent(intent)) {
            pendingImportIntent = intent
            Logger.info(TAG, "Import intent received during startup flow, deferring until flow finishes.")
        }
    }

    private fun initUnpackItems() {
        Components.entries.forEach { component ->
            val task = UnpackComponentsTask(this@SplashActivity, component)
            if (!task.isCheckFailed()) {
                unpackItems.add(
                    InstallableItem(
                        component.displayName,
                        getString(component.summary),
                        task
                    )
                )
            }
        }
        Jre.entries.forEach { jre ->
            val task = UnpackJreTask(this@SplashActivity, jre)
            if (!task.isCheckFailed()) {
                unpackItems.add(
                    InstallableItem(
                        jre.jreName,
                        getString(jre.summary),
                        task
                    )
                )
            }
        }
        val jnaTask = UnpackJnaTask(this@SplashActivity)
        if (!jnaTask.isCheckFailed()) {
            unpackItems.add(
                InstallableItem(
                    "JNA",
                    getString(R.string.unpack_screen_jna),
                    jnaTask
                )
            )
        }
        unpackItems.sort()
    }

    private fun checkAllTask() {
        //检查应用 assets 目录
        listAssetsPath("runtimes").forEach { filePath ->
            Logger.info(TAG, "The launcher contains the runtime environment: $filePath")
        }

        unpackItems.forEach { item ->
            val state = item.task.checkState()
            item.updateState(state)
            if (state == InstallableItem.State.FINISHED) {
                finishedTaskCount.incrementAndGet()
            }
        }
    }

    private fun listAssetsPath(root: String): List<String> {
        return buildList {
            val rootFiles = runCatching {
                assets.list(root)?.takeIf { it.isNotEmpty() }
            }.getOrNull()
            if (rootFiles != null) {
                rootFiles.forEach { child ->
                    val childPath = "$root/$child"
                    val childFiles = runCatching {
                        assets.list(childPath)?.takeIf { it.isNotEmpty() }
                    }.getOrNull()

                    if (childFiles != null) {
                        addAll(listAssetsPath(childPath))
                    } else {
                        add(childPath)
                    }
                }
            } else {
                add(root)
            }
        }
    }

    private fun startAllTask() {
        if (unpackStarted) return
        unpackStarted = true
        lifecycleScope.launch {
            val jobs = unpackItems
                .filter {
                    val state = it.state.value
                    state == InstallableItem.State.NOT_STARTED ||
                    state == InstallableItem.State.PENDING
                }
                .map { item ->
                    launch(Dispatchers.IO) {
                        item.updateState(InstallableItem.State.RUNNING)
                        runCatching {
                            item.task.run()
                        }.onFailure {
                            throw SplashException(it)
                        }
                        finishedTaskCount.incrementAndGet()
                        item.updateState(InstallableItem.State.FINISHED)
                    }
                }
            jobs.joinAll()
        }.invokeOnCompletion { cause ->
            //解压失败时异常走崩溃处理，这里绝不能再跳主界面，
            //否则失败与进主界面同时发生、缺组件还继续跑
            if (cause != null) return@invokeOnCompletion
            AllSettings.javaRuntime.apply {
                //检查并设置默认的Java环境
                if (getValue().isEmpty()) save(Jre.JRE_8.jreName)
            }
            finishSplash()
        }
    }

    /**
     * 冷启动流程结束的唯一出口：无需解压时由 SplashScreen 状态机回调，
     * 需要解压时由解压任务全部完成回调。有暂存导入就转交导入，
     * 否则进主界面。只执行一次，重复回调（点跳过与计时同时到达等）直接忽略。
     */
    private fun finishSplash() {
        if (flowFinished) return
        flowFinished = true

        val import = pendingImportIntent
            ?.takeIf { isImportIntent(it) && !isLauncherIntent(it) }
            ?: intent.takeIf { isImportIntent(it) && !isLauncherIntent(it) }
        pendingImportIntent = null

        if (import != null && handleImportIntent(import)) {
            finish()
        } else {
            swapToMain()
        }
    }

    private fun swapToMain() {
        val forward = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        //给「启动页 → 主界面」这一步加上淡入淡出：
        //此前完全使用系统默认的 Activity 动画，是启动过程中最明显的一次画面跳变
        val options = ActivityOptions.makeCustomAnimation(
            this,
            android.R.anim.fade_in,
            android.R.anim.fade_out
        )
        startActivity(forward, options.toBundle())
        finish()
    }



    private fun handleImportIntent(source: Intent): Boolean {
        if (!isImportIntent(source)) return false

        val uri: Uri? = when (source.action) {
            Intent.ACTION_SEND -> {
                source.clipData?.getItemAt(0)?.uri
                    ?: source.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            Intent.ACTION_VIEW -> source.data
            else -> null
        }

        if (uri == null) {
            Logger.warning(TAG, "No valid import Uri found")
            return false
        } else {
            try {
                //可持久化访问授权
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
                Logger.warning(TAG, "No persistable permission granted for $uri")
            }
        }

        val forward = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

            putExtra(EXTRA_IMPORT_ACTION, source.action)
            putExtra(EXTRA_IMPORT_URI, uri)
            putExtra(EXTRA_IMPORT_TYPE, resolveImportType(source))
        }

        startActivity(forward)
        return true
    }

    /**
     * 根据 AndroidManifest 内为 activity-alias 配置的 meta-data 来判断导入类型
     */
    private fun resolveImportType(intent: Intent): String {
        val comp = intent.component ?: return IMPORT_TYPE_UNKNOWN
        val info = packageManager.getActivityInfo(comp, PackageManager.GET_META_DATA)
        return info.metaData?.getString("import_type") ?: IMPORT_TYPE_UNKNOWN
    }

    private fun isLauncherIntent(intent: Intent?): Boolean {
        if (intent == null) return false
        return intent.action == Intent.ACTION_MAIN &&
                intent.categories?.contains(Intent.CATEGORY_LAUNCHER) == true
    }

    private fun isImportIntent(intent: Intent?): Boolean {
        val comp = intent?.component ?: return false
        val info = packageManager.getActivityInfo(comp, PackageManager.GET_META_DATA)
        return info.metaData?.getString("import_type") != null
    }

    private fun areAllTasksFinished(): Boolean {
        return finishedTaskCount.get() >= unpackItems.size
    }
}