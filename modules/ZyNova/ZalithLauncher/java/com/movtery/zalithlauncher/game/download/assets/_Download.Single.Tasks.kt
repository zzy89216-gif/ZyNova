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

package com.movtery.zalithlauncher.game.download.assets

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.assets.platform.mcim.mapMCIMMirrorUrls
import com.movtery.zalithlauncher.game.download.engine.DownloadFailureReason
import com.movtery.zalithlauncher.game.download.engine.downloadFailureReason
import com.movtery.zalithlauncher.game.download.engine.findHttpCode
import com.movtery.zalithlauncher.game.download.engine.isTimeoutError
import com.movtery.zalithlauncher.game.download.engine.AllSourcesFailedException
import com.movtery.zalithlauncher.game.download.resources.ResourceMatchException
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.file.childWithinOrNull
import com.movtery.zalithlauncher.utils.file.ensureParentDirectory
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.downloadFileFromSources
import com.movtery.zalithlauncher.utils.network.toLocal
import com.movtery.zalithlauncher.utils.network.withSpeedReport
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import okio.IOException
import org.apache.commons.io.FileUtils
import java.io.File
import java.net.ConnectException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException

private const val TAG = "DownloadSingle"

/**
 * 为一些版本下载单独的资源文件
 * @param version 要下载单独资源版本信息
 * @param versions 为哪些游戏版本下载
 * @param folder 版本游戏目录下的相对路径
 * @param onFileCopied 文件已成功复制到版本游戏目录后 单独回调
 * @param onFileCancelled 文件安装已取消 单独回调
 */
fun downloadSingleForVersions(
    version: PlatformVersion,
    versions: List<Version>,
    folder: String,
    onFileCopied: suspend (zip: File, folder: File) -> Unit = { _, _ -> },
    onFileCancelled: (zip: File, folder: File) -> Unit = { _, _ -> },
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    //网盘版/空链接不进下载：明说去详情页点地址跳转下载，别硬下空链接报英文错
    if (!version.platformDownloadUrl().startsWith("http")) {
        submitError(
            ErrorViewModel.ThrowableMessage(
                title = androidText(R.string.download_assets_install_failed),
                message = androidText(R.string.download_assets_no_downloadable_file)
            )
        )
        return
    }
    //M-27：platformFileName/platformSha1 来自平台 API，是不可信输入，
    //拼路径前必须 canonical 落在目标目录内，越界直接放弃这次下载
    val cacheFile = File(PathManager.DIR_CACHE, "assets")
        .childWithinOrNull(version.platformSha1() ?: version.platformFileName())
        ?: run {
            Logger.warning(TAG, "Illegal platform file name: ${version.platformFileName()}")
            return
        }

    downloadSingleFile(
        version = version,
        file = cacheFile,
        onDownloaded = { task ->
            task.updateProgress(-1f)
            task.updateMessage(androidText(R.string.download_assets_install_progress_installing, version.platformFileName()))
            versions.forEach { ver ->
                val targetFolder = ver.getGameDir().childWithinOrNull(folder)
                    ?: return@forEach
                val targetFile = targetFolder.childWithinOrNull(version.platformFileName())
                    ?: run {
                        Logger.warning(TAG, "Skip illegal platform file name: ${version.platformFileName()}")
                        return@forEach
                    }
                //议题 #73：先写 `.part` 再改名，进程在复制途中被杀也不会留下半截文件
                val tempFile = targetFolder.childWithinOrNull("${version.platformFileName()}.part")
                    ?: return@forEach
                try {
                    cacheFile.copyTo(tempFile, overwrite = true)
                    if (targetFile.exists() && !targetFile.delete()) {
                        throw IOException("Failed to properly delete the existing target file.")
                    }
                    if (!tempFile.renameTo(targetFile)) {
                        tempFile.copyTo(targetFile, overwrite = true)
                        FileUtils.deleteQuietly(tempFile)
                    }
                } catch (e: Throwable) {
                    FileUtils.deleteQuietly(tempFile)
                    throw e
                }
                onFileCopied(targetFile, targetFolder) //文件已复制回调
            }
        },
        onError = { e ->
            Logger.warning(TAG, "An error occurred while downloading the resource files.", e)

            submitError(
                ErrorViewModel.ThrowableMessage(
                    title = androidText(R.string.download_assets_install_failed),
                    message = mapExceptionToMessage(e)
                )
            )
        },
        onCancel = {
            FileUtils.deleteQuietly(cacheFile)
            versions.forEach { ver ->
                val targetFolder = ver.getGameDir().childWithinOrNull(folder)
                    ?: return@forEach
                val targetFile = targetFolder.childWithinOrNull(version.platformFileName())
                    ?: return@forEach
                if (targetFile.exists()) FileUtils.deleteQuietly(targetFile)
                //连带清掉可能残留的 .part（同样只删目标目录内的）
                targetFolder.childWithinOrNull("${version.platformFileName()}.part")
                    ?.let { FileUtils.deleteQuietly(it) }
                onFileCancelled(targetFile, targetFolder) //文件已取消回调
            }
        },
        onFinally = {
            Logger.info(TAG, "Attempting to clear cached resource files.")
            FileUtils.deleteQuietly(cacheFile)
        }
    )
}

private fun downloadSingleFile(
    version: PlatformVersion,
    file: File,
    onDownloaded: suspend (Task) -> Unit,
    onError: (Throwable) -> Unit = {},
    onCancel: () -> Unit = {},
    onFinally: () -> Unit = {}
) {
    TaskSystem.submitTask(
        Task.runTask(
            id = version.platformSha1() ?: version.platformFileName(),
            task = { task ->
                val totalFileSize = version.platformFileSize()
                var downloadedSize = 0L

                //更新下载任务进度
                fun updateProgress() {
                    task.updateProgress(
                        (downloadedSize.toDouble() / totalFileSize.toDouble()).toFloat()
                    )
                    task.updateMessage(
                        androidText(
                            R.string.download_assets_install_progress_downloading,
                            version.platformFileName(),
                            formatFileSize(downloadedSize),
                            formatFileSize(totalFileSize),
                        )
                    )
                }
                updateProgress()

                withSpeedReport(
                    onSpeedReport = { bytes ->
                        task.updateSpeed(bytes)
                    },
                    onClear = {
                        task.clearSpeed()
                    }
                ) { report ->
                    downloadFileFromSources(
                        urls = version
                            .platformDownloadUrl()
                            .mapMCIMMirrorUrls(),
                        sha1 = version.platformSha1(),
                        expectedSize = version.platformFileSize(),
                        strictSizeCheck = version.platformFileSize() > 0L,
                        requireArchiveHeader =
                            com.movtery.zalithlauncher.game.download.engine
                                .isArchiveFileName(version.platformFileName()),
                        outputFile = file.ensureParentDirectory(),
                        sizeCallback = { size ->
                            downloadedSize += size
                            updateProgress()
                            report(size)
                        }
                    )
                }

                onDownloaded(task)
            },
            onError = onError,
            onCancel = onCancel,
            onFinally = onFinally
        )
    )
}

fun mapExceptionToMessage(e: Throwable): AndroidStringText {
    val reason = e.downloadFailureReason
    val code = e.findHttpCode()

    return when {
        //Fabric API 手动下载黑名单
        e is ResourceMatchException.NoDownloadableFile ->
            androidText(R.string.download_assets_no_downloadable_file)

        e is ResourceMatchException.Blacklisted ->
            androidText(R.string.download_assets_install_fabric_api_blacklisted)

        //超时：既包括 ktor 的请求超时，也包括 OkHttp 的 SocketTimeout / InterruptedIOException("timeout")
        reason == DownloadFailureReason.TIMEOUT ||
                e is HttpRequestTimeoutException ||
                e.isTimeoutError() -> androidText(R.string.error_timeout)

        reason == DownloadFailureReason.FORBIDDEN || code == 403 ->
            androidText(R.string.error_forbidden, "403")

        reason == DownloadFailureReason.NOT_FOUND || code == 404 || code == 410 ->
            androidText(R.string.error_notfound, (code ?: 404).toString())

        //镜像/官方源整体不可用（502/503/504），与普通的单次服务器错误区分开
        reason == DownloadFailureReason.SOURCE_UNAVAILABLE ->
            androidText(R.string.error_download_source_unavailable)

        reason == DownloadFailureReason.NETWORK ->
            androidText(R.string.error_connection_failed)

        reason == DownloadFailureReason.SERVER_ERROR && code != null ->
            androidText(R.string.error_internal_server_error, code.toString())

        reason == DownloadFailureReason.CLIENT_ERROR && code != null ->
            androidText(R.string.error_bad_request, code.toString())

        //所有下载源都失败：真实原因在日志与异常 message 里，界面用本地化文案，避免中文串到非中文界面
        e is AllSourcesFailedException -> androidText(R.string.error_download_all_sources_failed)

        e is ResponseException -> e.toLocal()
        e is UnknownHostException || e is UnresolvedAddressException ->
            androidText(R.string.error_network_unreachable)
        e is ConnectException -> androidText(R.string.error_connection_failed)
        code != null && code in 500..599 ->
            androidText(R.string.error_internal_server_error, code.toString())
        code != null && code in 400..499 ->
            androidText(R.string.error_bad_request, code.toString())
        else -> {
            androidText(e.localizedMessage ?: e::class.simpleName ?: "Unknown error")
        }
    }
}
