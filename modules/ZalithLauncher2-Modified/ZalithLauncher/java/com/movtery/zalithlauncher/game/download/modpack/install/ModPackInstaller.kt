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

package com.movtery.zalithlauncher.game.download.modpack.install

import android.content.Context
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskFlowExecutor
import com.movtery.zalithlauncher.coroutine.TitledTask
import com.movtery.zalithlauncher.coroutine.addTask
import com.movtery.zalithlauncher.coroutine.buildPhase
import com.movtery.zalithlauncher.game.download.InstallHistoryKind
import com.movtery.zalithlauncher.game.download.InstallHistoryResult
import com.movtery.zalithlauncher.game.download.InstallJournal
import com.movtery.zalithlauncher.game.download.InstallTargetRegistry
import com.movtery.zalithlauncher.game.download.engine.PathWriteLock
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.assets.platform.mcim.mapMCIMMirrorUrls
import com.movtery.zalithlauncher.game.download.game.GameDownloadInfo
import com.movtery.zalithlauncher.game.download.game.GameInstaller
import com.movtery.zalithlauncher.game.version.installed.VersionConfig
import com.movtery.zalithlauncher.game.version.installed.VersionFolders
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.file.copyDirectoryContents
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.downloadFile
import com.movtery.zalithlauncher.utils.network.downloadFileFromSources
import com.movtery.zalithlauncher.utils.network.isUsingMobileData
import com.movtery.zalithlauncher.utils.network.withSpeedReport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.apache.commons.io.FileUtils
import java.io.File
import java.util.UUID

private const val TAG = "ModPackInstaller"

/**
 * 在线下载的整合包安装器，仅支持 CurseForge、Modrinth
 * @param version 选中的整合包的版本信息
 * @param iconUrl 整合包的图标链接
 * @param scope 在有生命周期管理的scope中执行安装任务
 * @param waitForVersionName 等待用户输入版本名称
 * @param waitForConfirmMobileData 等待用户确认使用移动网络
 */
class ModPackInstaller(
    private val context: Context,
    private val version: PlatformVersion,
    private val iconUrl: String?,
    private val scope: CoroutineScope,
    private val waitForVersionName: suspend (ModPackInfo) -> String,
    private val waitForConfirmMobileData: suspend () -> Boolean,
) {
    private val taskExecutor = TaskFlowExecutor(scope)
    val tasksFlow: StateFlow<List<TitledTask>> = taskExecutor.tasksFlow

    /**
     * 整合包文件解析出的信息
     */
    private lateinit var modpackInfo: ModPackInfo

    /**
     * 用户指定的预安装版本名称
     */
    private lateinit var targetVersionName: String

    /**
     * 即将下载的游戏版本的信息
     */
    private lateinit var gameDownloadInfo: GameDownloadInfo

    /**
     * 本次安装独占的临时整合包目录（议题 #78）
     *
     * 以前所有整合包安装共用 [PathManager.DIR_CACHE_MODPACK_DOWNLOADER] 一个目录，
     * 安装开头的清理会删掉另一个**并行安装**正在用的整合包文件，
     * 两个整合包同时装必然互相破坏。现在每个安装实例用独立子目录，只清自己的。
     */
    private val tempModPackRoot: File = File(
        PathManager.DIR_CACHE_MODPACK_DOWNLOADER,
        "install_${Integer.toHexString(version.platformId().hashCode())}_${UUID.randomUUID().toString().take(8)}"
    )

    /** 已占用的目标版本名（议题 #78：UI 游戏安装 / AI / 整合包 / 本地导入 跨入口互斥） */
    private val targetReserved = java.util.concurrent.atomic.AtomicBoolean(false)

    /**
     * 本次安装开始时间（议题 #106 第 8 条）
     * 只用于安装结束时写持久化的「最近一次安装记录」，不参与中断续传 / 回滚。
     */
    private val installStartedAt: Long = System.currentTimeMillis()

    /**
     * 历史记录里用的版本名。
     * [targetVersionName] 是 lateinit：整合包解析失败 / 还没问到名字就失败时读它会抛，
     * 这里兜底用平台版本显示名，保证失败也能记下「装的是哪个整合包」。
     */
    private fun historyTargetName(): String =
        if (::targetVersionName.isInitialized) {
            targetVersionName
        } else {
            //平台文件可能还没初始化（例如拿不到下载链接就失败），此时显示名会抛：
            //兜底用平台 id，至少能记下「装的是哪个整合包版本」
            runCatching { version.platformDisplayName() }.getOrDefault(version.platformId())
        }

    private fun releaseTarget() {
        if (targetReserved.compareAndSet(true, false)) {
            InstallTargetRegistry.release(targetVersionName)
        }
    }

    /**
     * 开始安装整合包
     * @param isRunning 正在运行中，拒绝这次安装时
     * @param onInstalled 完成安装时
     * @param onCancelled 内部取消时
     * @param onError 安装时遇到异常
     */
    fun installModPack(
        isRunning: () -> Unit = {},
        onInstalled: (version: String) -> Unit,
        onCancelled: () -> Unit,
        onError: (Throwable) -> Unit
    ) {
        if (taskExecutor.isRunning()) {
            //正在安装中，阻止这次安装请求
            isRunning()
            return
        }

        taskExecutor.executePhasesAsync(
            onStart = {
                val tasks = getTaskPhase()
                taskExecutor.addPhases(tasks)
            },
            onComplete = {
                //先释放目标版本名（成功也不能一直占着），再做收尾
                releaseTarget()
                //安装成功：只清本次安装的落盘记录。
                //⚠️ 不能 clearGameInstall() 清全部：并行安装时会把别人正在进行的游戏安装记录一起清掉。
                //嵌套的游戏安装成功时已经清掉了自己那条记录。
                InstallJournal.clearModpackInstall(tempModPackRoot.absolutePath)
                //安装结束（成功）时写一条持久化历史：重启后仍能回答「最近一次装的是什么、结果如何」
                InstallJournal.recordInstallFinished(
                    targetVersionName = historyTargetName(),
                    kind = InstallHistoryKind.MODPACK,
                    result = InstallHistoryResult.SUCCESS,
                    startedAt = installStartedAt
                )
                onInstalled(targetVersionName)
            },
            onError = { e ->
                releaseTarget()
                //议题 #73：失败/取消时干净回滚，避免留下「能启动但缺模组」的假版本，
                //也避免半成品目录挡住下一次同名词安装
                InstallJournal.rollbackInterruptedModpackInstall(tempModPackRoot.absolutePath)
                if (e is UsingMobileDataException) {
                    //用户不希望使用移动网络：算取消，不算安装失败
                    InstallJournal.recordInstallFinished(
                        targetVersionName = historyTargetName(),
                        kind = InstallHistoryKind.MODPACK,
                        result = InstallHistoryResult.CANCELLED,
                        startedAt = installStartedAt
                    )
                    onCancelled()
                    return@executePhasesAsync
                }
                InstallJournal.recordInstallFinished(
                    targetVersionName = historyTargetName(),
                    kind = InstallHistoryKind.MODPACK,
                    result = InstallHistoryResult.FAILED,
                    startedAt = installStartedAt,
                    reason = e.message ?: e::class.simpleName
                )
                onError(e)
            },
            onCancel = {
                releaseTarget()
                //任务被取消时以前什么都不回调，界面会永远停在「安装中」（议题 #72/#73）
                InstallJournal.rollbackInterruptedModpackInstall(tempModPackRoot.absolutePath)
                InstallJournal.recordInstallFinished(
                    targetVersionName = historyTargetName(),
                    kind = InstallHistoryKind.MODPACK,
                    result = InstallHistoryResult.CANCELLED,
                    startedAt = installStartedAt
                )
                onCancelled()
            }
        )
    }

    private suspend fun getTaskPhase() = withContext(Dispatchers.IO) {
        //⚠️ 兜底初始化：调用方（下载页 / 收藏 / AI 工具）理论上都该先 initFile，
        //但只要漏一次，后面读 platformDisplayName() 就会抛
        //`lateinit property thisPrimaryFile has not been initialized` 并把启动器打崩。
        //这里再确认一次，失败按「拿不到可下载文件」报可读错误，让用户换一个版本。
        if (!version.isFileInitialized && !version.initFile(version.platformId())) {
            throw java.io.IOException(context.getString(R.string.download_modpack_no_version))
        }

        //临时游戏环境目录（本次安装独占，见 [tempModPackRoot]）
        val tempModPackDir = tempModPackRoot
        //议题 #73：整合包安装从开始就落盘记录，进程被杀后下次启动才能判断「没装完」
        InstallJournal.beginModpackInstall(tempModPackDir.absolutePath)
        val tempVersionsDir = File(tempModPackDir, "fkVersion")
        //整合包安装包文件
        val installerFile = File(tempModPackDir, "installer.zip")
        //icon临时文件
        val tempIconFile = File(tempModPackDir, "icon.png")

        listOf(
            buildPhase {
                //清除上一次安装的缓存（如果有的话，可能会影响这次的安装结果）
                addTask(
                    id = "Download.ModPack.ClearTemp",
                    title = androidText(R.string.download_install_clear_temp),
                    icon = R.drawable.ic_auto_delete_outlined
                ) { _ ->
                    clearTempModPackDir()
                    //清理完成缓存目录后，创建新的缓存目录
                    tempModPackDir.createDirAndLog()
                    tempVersionsDir.createDirAndLog()
                    VersionFolders.MOD.getDir(tempVersionsDir).createDirAndLog() //创建临时模组目录

                    //在这个阶段开始检查是否使用移动网络
                    if (isUsingMobileData(context)) {
                        val use = waitForConfirmMobileData()
                        if (!use) {
                            //用户不决定使用移动网络安装，取消导入
                            throw UsingMobileDataException()
                        }
                    }
                }

                //下载整合包安装包
                addTask(
                    id = "Download.ModPack.Installer",
                    title = androidText(R.string.download_game_install_base_download_file2, version.platformDisplayName())
                ) { task ->
                    val totalFileSize = version.platformFileSize().toDouble()
                    var downloadedSize = 0L
                    fun updateProgress() {
                        task.updateProgress((downloadedSize.toDouble() / totalFileSize).toFloat())
                    }
                    withSpeedReport(
                        onSpeedReport = { bytes ->
                            task.updateSpeed(bytes)
                        },
                        onClear = {
                            task.clearSpeed()
                        }
                    ) { report ->
                        //网盘版没有直链（链接为空、大小 0）：别硬下空链接报英文错，
                        //直接告诉用户去网盘。正常入口已分流，这里是最后一道兜底。
                        val downloadUrl = version.platformDownloadUrl()
                        if (!downloadUrl.startsWith("http") || version.platformFileSize() <= 0L) {
                            throw java.io.IOException(
                                context.getString(R.string.download_modpack_no_downloadable_file)
                            )
                        }
                        downloadFileFromSources(
                            urls = downloadUrl.mapMCIMMirrorUrls(),
                            sha1 = version.platformSha1(),
                            expectedSize = version.platformFileSize(),
                            strictSizeCheck = true,
                            requireArchiveHeader = true,
                            outputFile = installerFile,
                            sizeCallback = { size ->
                                downloadedSize += size
                                updateProgress()
                                report(size)
                            }
                        )
                    }
                    //下载icon图片
                    task.updateProgress(-1f)
                    task.updateMessage(null)
                    iconUrl?.let { iconUrl ->
                        downloadFile(
                            url = iconUrl,
                            outputFile = tempIconFile
                        )
                    }
                }

                //解析整合包、解压整合包
                addTask(
                    id = "Parse.ModPack",
                    title = androidText(R.string.download_modpack_install_parse),
                    icon = R.drawable.ic_build_outlined
                ) { task ->
                    modpackInfo = parserModPack(
                        file = installerFile,
                        platform = version.platform(),
                        targetFolder = tempVersionsDir,
                        task = task
                    )
                }

                //等待用户输入预安装版本名称
                addTask(
                    id = "Download.ModPack.WaitUserForVersionName",
                    title = androidText(R.string.download_install_input_version_name),
                    icon = R.drawable.ic_edit_outlined
                ) { task ->
                    task.updateProgress(-1f)
                    val name = waitForVersionName(modpackInfo)
                    //议题 #78：名字一确定就全局占用，避免与 UI 游戏安装 / AI 安装 / 另一个整合包
                    //撞同一个 versions/<同名> 目标目录。占用失败给可读错误，不静默继续。
                    if (!InstallTargetRegistry.reserve(name, "modpack:${version.platformId()}")) {
                        throw IllegalStateException(
                            context.getString(R.string.download_install_target_busy, name)
                        )
                    }
                    targetReserved.set(true)
                    targetVersionName = name
                    //目标版本名确定了：补写记录，恢复时才能定位半成品版本
                    InstallJournal.updateModpackTargetVersion(tempModPackDir.absolutePath, targetVersionName)
                }

                //下载整合包模组文件
                addTask(
                    id = "Download.ModPack.Mods",
                    dispatcher = Dispatchers.IO,
                    title = androidText(R.string.download_modpack_download)
                ) { task ->
                    val downloadTask = ModDownloader(modpackInfo.files)
                    downloadTask.startDownload(task)
                }

                //分析并匹配模组加载器信息，并构造出游戏安装信息
                addTask(
                    id = "ModPack.Retrieve.Loader",
                    title = androidText(R.string.download_modpack_get_loaders),
                    icon = R.drawable.ic_build_outlined
                ) { _ ->
                    //构建游戏安装信息
                    gameDownloadInfo = modpackInfo.retrieveLoaderTask(
                        targetVersionName = targetVersionName
                    )

                    //开始安装游戏！切换到下一阶段！
                    val gameInstaller = GameInstaller(context, gameDownloadInfo, scope)
                    taskExecutor.addPhases(
                        phases = gameInstaller.getTaskPhase(
                            createIsolation = false,
                            onInstalled = { targetClientDir ->
                                //已经完成游戏安装，开始最终任务
                                //整合包临时文件安装任务
                                val finalTask = TitledTask(
                                    title = androidText(R.string.download_modpack_final_move),
                                    runningIcon = R.drawable.ic_build_outlined,
                                    task = createFinalInstallTask(
                                        targetClientDir = targetClientDir,
                                        tempVersionsDir = tempVersionsDir,
                                        tempIconFile = tempIconFile
                                    )
                                )
                                //切换到安装阶段
                                taskExecutor.addPhase(
                                    buildPhase { add(finalTask) }
                                )
                            }
                        )
                    )
                }
            }
        )
    }

    /**
     * 取消安装
     */
    fun cancelInstall() {
        taskExecutor.cancel()
    }

    /**
     * 清理临时整合包版本目录
     */
    private suspend fun clearTempModPackDir() = withContext(Dispatchers.IO) {
        //议题 #78：只清本次安装自己的临时目录，不能碰其它并行安装的
        tempModPackRoot.takeIf { it.exists() }?.let { folder ->
            FileUtils.deleteQuietly(folder)
            Logger.info(TAG, "Temporary modpack directory cleared.")
        }
    }

    /**
     * 创建最终安装任务
     */
    private fun createFinalInstallTask(
        targetClientDir: File,
        tempVersionsDir: File,
        tempIconFile: File
    ) = Task.runTask(
        id = "ModPack.Final.Install",
        dispatcher = Dispatchers.IO,
        task = { task ->
            task.updateProgress(-1f)
            //复制文件（议题 #78：与同目标目录的其它写入按路径锁串行，避免写出截断文件）
            PathWriteLock.withWrite(targetClientDir) {
                copyDirectoryContents(
                    tempVersionsDir,
                    targetClientDir
                ) { percentage ->
                    task.updateProgress(percentage = percentage)
                }
            }

            //复制整合包icon
            if (tempIconFile.exists() && tempIconFile.isFile) {
                val iconFile = VersionsManager.getVersionIconFile(targetClientDir)
                if (iconFile.exists()) FileUtils.deleteQuietly(iconFile)
                tempIconFile.copyTo(iconFile)
            }

            //创建版本信息
            VersionConfig.createIsolation(targetClientDir).apply {
                this.versionSummary = modpackInfo.summary ?: "" //整合包描述
                this.ramAllocation = modpackInfo.ram ?: -1
            }.save()

            //清理临时整合包目录
            task.updateProgress(-1f)
            task.updateMessage(androidText(R.string.download_install_clear_temp))
            clearTempModPackDir()
        }
    )

    private fun File.createDirAndLog(): File {
        this.mkdirs()
        Logger.debug(TAG, "Created directory: $this")
        return this
    }
}
