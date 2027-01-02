/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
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
 */

package com.movtery.zalithlauncher.game.download.assets

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.download.assets.platform.Platform
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.resources.ResourceManager
import com.movtery.zalithlauncher.game.download.resources.ResourceMatchException
import com.movtery.zalithlauncher.game.download.resources.ResourceType
import com.movtery.zalithlauncher.game.download.resources.toResourceVersion
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel

private const val TAG = "QuickInstall"

/**
 * 极简安装资源
 *
 * 上下文优先：目标实例、Minecraft 版本、加载器、资源目录都已经由调用方确定，
 * 因此不再要求用户重复选择「游戏版本 / 实例 / 安装位置」。
 *
 * 实际流程完全交由 ZyNova 统一资源核心执行：
 * 兼容性检查 → 选择兼容文件 → 下载 → 校验 → 安装
 *
 * @param version 用户选中的资源版本
 * @param classes 资源类别（决定安装到 mods / shaderpacks 等目录）
 * @param submitError 错误上报
 * @param projectId 资源项目 ID；缺省时退回使用版本 ID
 * @param targetVersionName 目标游戏实例名称；缺省时安装到当前实例
 */
fun quickInstallAsset(
    version: PlatformVersion,
    classes: PlatformClasses,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    projectId: String? = null,
    targetVersionName: String? = null
) {
    //上下文优先：优先安装到进入资源页面时所在的实例
    val currentVersion = targetVersionName
        ?.let { name -> VersionsManager.versions.value.firstOrNull { it.getVersionName() == name } }
        ?: VersionsManager.currentVersion.value
    if (currentVersion == null || !currentVersion.isValid()) {
        submitError(
            ErrorViewModel.ThrowableMessage(
                title = androidText(R.string.download_assets_install_failed),
                message = androidText(R.string.download_assets_no_installed_versions)
            )
        )
        return
    }

    val type = ResourceType.of(classes)
    //任务 ID 带上实例名：同一个资源安装到不同实例时状态互相独立，
    //否则第二个实例的安装会被当成重复任务直接忽略
    //⚠️ 这里只能用 platformId()：platformSha1() / platformFileName() 需要 initFile 成功，
    //而版本列表里可能残留「被取消 / 没来得及初始化」的项，直接读会把启动器打崩
    //（28.2.0 的 `lateinit property thisPrimaryFile has not been initialized` 崩溃日志）。
    val taskId = "quick_install_${currentVersion.getVersionName()}_${version.platformId()}"

    TaskSystem.submitTask(
        Task.runTask(
            id = taskId,
            task = { task ->
                task.updateProgress(-1f)
                task.updateTitle(
                    androidText(
                        R.string.main_task_install_resource,
                        projectId ?: version.platformFileName()
                    )
                )
                task.updateMessage(androidText(R.string.download_assets_quick_install_resolving))

                //0. 兜底初始化：版本列表里的项可能是「被取消 / 没初始化完」的。
                //   缺文件信息时给用户可操作的提示，不要让它变成后台未捕获异常把启动器打崩。
                if (!version.isFileInitialized &&
                    !version.initFile(projectId ?: version.platformId())
                ) {
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(R.string.download_assets_install_failed),
                            message = androidText(
                                R.string.download_assets_install_query_failed,
                                version.platformId()
                            )
                        )
                    )
                    return@runTask
                }

                //网盘版/空链接不进下载：明说去详情页点地址跳转下载
                if (!version.platformDownloadUrl().startsWith("http")) {
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(R.string.download_assets_install_failed),
                            message = androidText(R.string.download_assets_no_downloadable_file)
                        )
                    )
                    return@runTask
                }

                //1. 统一模型转换
                val resourceVersion = version.toResourceVersion(projectId ?: version.platformId())

                //2. 统一下载 → 校验 → 安装（统一走资源管理核心）
                val result = ResourceManager.installVersion(
                    version = resourceVersion,
                    type = type,
                    instance = currentVersion,
                    onProgress = { progress ->
                        task.updateProgress(progress.fraction)
                        task.updateMessage(
                            androidText(
                                R.string.download_assets_quick_install_progress,
                                (progress.finishedCount + 1).coerceAtMost(progress.totalCount),
                                progress.totalCount,
                                progress.fileName
                            )
                        )
                    }
                )

                //3. 必需前置没装上必须告诉用户：
                //   主资源已经装好，但如果不说，用户进游戏只会看到崩溃
                if (result.hasMissingRequiredDependencies) {
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(R.string.download_assets_missing_dependencies_title),
                            message = androidText(
                                R.string.download_assets_missing_dependencies,
                                result.missingDependenciesText()
                            )
                        )
                    )
                }
            },
            onError = { e ->
                Logger.warning(TAG, "Quick install failed.", e)
                submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.download_assets_install_failed),
                        message = mapExceptionToMessage(e)
                    )
                )
            }
        )
    )
}

/**
 * 从资源 ID 一步安装到当前实例（极简安装）
 *
 * 用于资源**搜索结果**卡片上的快捷安装：用户只需要点一下，
 * 剩下的「版本匹配 → 选兼容文件 → 递归装必需前置 → 下载 → 校验 → 安装」
 * 全部由统一资源核心完成，不需要用户再选择 Minecraft 版本或前置依赖。
 *
 * @param platform 资源来源
 * @param projectId 资源项目 ID
 * @param classes 资源类别（决定安装目录）
 * @param targetVersionName 目标游戏实例名称；为空时使用当前实例
 */
fun quickInstallResource(
    platform: Platform,
    projectId: String,
    classes: PlatformClasses,
    targetVersionName: String?,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val instance = targetVersionName
        ?.let { name -> VersionsManager.versions.value.firstOrNull { it.getVersionName() == name } }
        ?: VersionsManager.currentVersion.value

    if (instance == null || !instance.isValid()) {
        submitError(
            ErrorViewModel.ThrowableMessage(
                title = androidText(R.string.download_assets_install_failed),
                message = androidText(R.string.download_assets_no_installed_versions)
            )
        )
        return
    }

    TaskSystem.submitTask(
        Task.runTask(
            //带上实例名，保证不同实例的安装任务互不影响
            id = "quick_install_${instance.getVersionName()}_${platform.name}_$projectId",
            task = { task ->
                task.updateProgress(-1f)
                task.updateTitle(androidText(R.string.main_task_install_resource, projectId))
                task.updateMessage(androidText(R.string.download_assets_quick_install_resolving))

                val outcome = ResourceManager.installToInstance(
                    platform = platform,
                    projectId = projectId,
                    type = ResourceType.of(classes),
                    instance = instance,
                    onProgress = { progress ->
                        task.updateProgress(progress.fraction)
                        task.updateMessage(
                            androidText(
                                R.string.download_assets_quick_install_progress,
                                (progress.finishedCount + 1).coerceAtMost(progress.totalCount),
                                progress.totalCount,
                                progress.fileName
                            )
                        )
                    }
                )
                task.updateMessage(
                    androidText(
                        R.string.download_assets_quick_install_done,
                        outcome.version.displayName
                    )
                )

                //必需前置没装上必须告诉用户，否则进游戏只会看到崩溃
                if (outcome.result.hasMissingRequiredDependencies) {
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(R.string.download_assets_missing_dependencies_title),
                            message = androidText(
                                R.string.download_assets_missing_dependencies,
                                outcome.result.missingDependenciesText()
                            )
                        )
                    )
                }
            },
            onError = { e ->
                Logger.warning(TAG, "Quick install from search result failed.", e)
                submitError(
                    ErrorViewModel.ThrowableMessage(
                        title = androidText(R.string.download_assets_install_failed),
                        message = e.toInstallMessage(instance)
                    )
                )
            }
        )
    )
}

/**
 * 把安装过程中的异常转换为用户可以理解的提示
 *
 * 版本匹配失败会被拆成「实例信息读不出来 / 查询失败 / 确实没有兼容版本」三种，
 * 并带上本次安装的目标实例信息（Minecraft 版本 + 模组加载器），
 * 用户才能判断是资源本身不兼容，还是网络/来源出了问题。
 */
private fun Throwable.toInstallMessage(instance: Version): AndroidStringText {
    if (this !is ResourceMatchException) return mapExceptionToMessage(this)

    val info = instance.getVersionInfo()
    val target = listOfNotNull(
        info?.minecraftVersion ?: instance.getVersionName(),
        info?.loaderInfo?.loader?.displayName
    ).joinToString(" · ")

    return when (this) {
        is ResourceMatchException.InstanceInfoUnavailable ->
            androidText(R.string.download_assets_install_instance_unavailable, instance.getVersionName())

        is ResourceMatchException.QueryFailed ->
            androidText(
                R.string.download_assets_install_query_failed,
                cause?.localizedMessage ?: message.orEmpty()
            )

        is ResourceMatchException.NoCompatibleVersion ->
            androidText(R.string.download_assets_install_no_compatible_version, target)

        is ResourceMatchException.NoDownloadableFile ->
            androidText(R.string.download_assets_no_downloadable_file)

        is ResourceMatchException.Blacklisted ->
            androidText(R.string.download_assets_install_fabric_api_blacklisted)
    }
}
