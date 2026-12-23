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

package com.movtery.zalithlauncher.game.version.mod.update

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.assets.platform.mcim.mapMCIMMirrorUrls
import com.movtery.zalithlauncher.game.download.engine.findHttpCode
import com.movtery.zalithlauncher.game.version.download.DEFAULT_DOWNLOAD_THREADS
import com.movtery.zalithlauncher.game.version.download.DownloadTask
import com.movtery.zalithlauncher.game.version.download.runBatchDownloads
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.file.childWithinOrNull
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException
import java.io.File
import java.io.FileNotFoundException

private const val TAG = "ModVersionUpdater"

class ModVersionUpdater(
    val mods: List<PlatformVersion>,
    private val targetDir: File,
    private val maxDownloadThreads: Int = DEFAULT_DOWNLOAD_THREADS
) {
    suspend fun startDownload(task: Task) {
        //M-27 同族：platformFileName 来自平台 API，越界条目跳过不下载
        val tasks = mods.mapNotNull { newVersion ->
            val targetFile = targetDir.childWithinOrNull(newVersion.platformFileName())
                ?: run {
                    Logger.warning(TAG, "Skip illegal platform file name: ${newVersion.platformFileName()}")
                    return@mapNotNull null
                }
            DownloadTask(
                urls = newVersion.platformDownloadUrl().mapMCIMMirrorUrls(),
                verifyIntegrity = true,
                targetFile = targetFile,
                sha1 = newVersion.platformSha1()
            )
        }

        try {
            task.runBatchDownloads(
                tasks = tasks,
                maxConnections = maxDownloadThreads,
                retryRounds = 1,
                onSnapshot = { snapshot ->
                    task.updateSpeed(snapshot.speedBytesPerSec)
                    task.updateMessage(
                        androidText(
                            R.string.mods_update_updating,
                            snapshot.downloadedFiles, snapshot.totalFiles,
                            formatFileSize(snapshot.downloadedBytes)
                        )
                    )
                },
                acceptFailure = { modTask, error ->
                    val skipped = error is FileNotFoundException || error.findHttpCode() == 404
                    if (skipped) {
                        //已上架又下架的资源，直接删除本地旧版并视为完成
                        modTask.targetFile.delete()
                    }
                    skipped
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw e
        }

        task.updateProgress(1f)
        task.updateMessage(null)
    }
}
