/*
 * Provenance: original （原创新增）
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

package com.movtery.zalithlauncher.game.download.resources

import com.movtery.zalithlauncher.game.download.assets.platform.Platform
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchResult
import com.movtery.zalithlauncher.game.download.assets.platform.getProjectByVersion
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.mod.ModIdentity
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException

private const val TAG = "ResourceManager"

/**
 * ZyNova 资源管理核心（Resource Management Core）
 *
 * 统一处理 Mod、资源包、光影、存档等 Minecraft 资源，
 * 并把它们收敛到同一条流程：
 *
 * 搜索 → 资源详情 → 版本匹配 → 文件选择 → 下载 → 校验 → 安装
 *
 * 上层（UI）只依赖本核心与 [ResourceProvider] 接口，
 * 不再各自实现下载和安装逻辑，也不直接接触具体资源来源。
 */
object ResourceManager {

    /**
     * 搜索资源（统一入口）
     */
    suspend fun search(
        platform: Platform,
        query: String,
        type: ResourceType,
        filter: PlatformSearchFilter = PlatformSearchFilter()
    ): PlatformSearchResult {
        return ResourceProviders.of(platform).search(query, type, filter)
    }

    /**
     * 获取资源详情
     */
    suspend fun resource(
        platform: Platform,
        projectId: String,
        type: ResourceType
    ): Resource {
        return ResourceProviders.of(platform).getResource(projectId, type)
    }

    /**
     * 获取资源的所有可用版本
     */
    suspend fun versions(
        platform: Platform,
        projectId: String,
        type: ResourceType
    ): List<ResourceVersion> {
        return ResourceProviders.of(platform).getVersions(projectId, type)
    }

    /**
     * 探测某个项目在平台上的**真实资源类型**
     *
     * 调用方（尤其是 AI）经常只知道「我要装这个项目」，并不知道它是模组、资源包还是光影。
     * 类型决定了文件往哪个目录装（mods / resourcepacks / shaderpacks / saves），
     * 猜错的结果是「装好了但游戏里看不到」，比安装失败更难排查。
     *
     * 探测失败（网络 / 来源异常）时退回 [fallback]，不阻断安装。
     */
    suspend fun detectType(
        platform: Platform,
        projectId: String,
        fallback: ResourceType = ResourceType.MOD
    ): ResourceType {
        return try {
            val project = getProjectByVersion(projectId = projectId, platform = platform)
            ResourceType.of(project.platformClasses(fallback.classes))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Logger.warning(TAG, "Failed to detect the resource type of $platform:$projectId", e)
            fallback
        }
    }

    /**
     * 版本匹配 + 文件选择
     *
     * 自动挑选与目标实例的游戏版本、加载器都兼容的最新版本，
     * 并要求该版本具备可安装文件。
     *
     * @throws ResourceMatchException 匹配失败时抛出，携带具体原因（实例信息不可用 / 查询失败 / 无兼容版本）
     */
    suspend fun matchVersion(
        platform: Platform,
        projectId: String,
        type: ResourceType,
        instance: Version
    ): ResourceVersion {
        //「模组 API 锁死」开启时，手动下载 Fabric API 一律拒绝（由 Fabric 安装流程自动加入）；
        //关闭后按普通模组处理，允许用户自己安装
        if (ModIdentity.isProjectLocked(platform, projectId)) {
            throw ResourceMatchException.Blacklisted()
        }
        return ResourceInstallManager.resolveCompatibleVersion(
            provider = ResourceProviders.of(platform),
            projectId = projectId,
            type = type,
            instance = instance
        )
    }

    /**
     * 安装一个已确定的资源版本（下载 → 校验 → 安装）
     *
     * @return 安装结果，**包含没能装上的必需前置依赖**
     *
     * ⚠️ 调用方必须检查 [ResourceInstallResult.hasMissingRequiredDependencies]：
     * 主资源装上了、前置没装上时安装不会失败，但如果不说，
     * 用户只会在进游戏时看到崩溃，却完全不知道原因。
     */
    suspend fun installVersion(
        version: ResourceVersion,
        type: ResourceType,
        instance: Version,
        onProgress: (ResourceDownloadProgress) -> Unit = {}
    ): ResourceInstallResult {
        //兜底：即使调用方绕过 matchVersion，也不允许手动安装被锁死的前置 API
        //（关闭「模组 API 锁死」后不再拦截）
        if (ModIdentity.isProjectLocked(version.provider, version.projectId)) {
            throw ResourceMatchException.Blacklisted()
        }
        val plan = ResourceInstallManager.buildInstallPlan(
            version = version,
            type = type,
            instance = instance
        )

        val result = ResourceInstallManager.install(
            plan = plan.entries,
            type = type,
            instance = instance,
            onProgress = onProgress
        )

        //把「解析不到」与「下载失败」合并成一份完整缺失清单
        val missing = (plan.unresolvedRequiredDependencies + result.missingRequiredDependencies)
            .distinctBy { it.key }

        if (missing.isNotEmpty()) {
            //前置依赖缺失不会让安装失败，但必须留下痕迹，
            //否则用户只会看到「装好了」，进游戏却因为缺少前置而崩溃
            Logger.warning(
                TAG,
                "Installed ${version.projectId} but ${missing.size} required dependencies are missing: " +
                        missing.joinToString()
            )
        }

        return result.copy(missingRequiredDependencies = missing)
    }

    /**
     * 极简资源安装：从「资源 + 目标实例」一步完成安装
     *
     * 调用方只需要提供来源、资源 ID 与目标实例，
     * 版本匹配、文件选择、下载、校验、安装全部由核心完成。
     *
     * @return 安装到的资源版本 + 安装结果（含缺失的必需前置依赖）
     * @throws ResourceMatchException 匹配失败时抛出，携带具体原因
     */
    suspend fun installToInstance(
        platform: Platform,
        projectId: String,
        type: ResourceType,
        instance: Version,
        onProgress: (ResourceDownloadProgress) -> Unit = {}
    ): ResourceInstallOutcome {
        val matched = matchVersion(platform, projectId, type, instance)
        val result = installVersion(
            version = matched,
            type = type,
            instance = instance,
            onProgress = onProgress
        )
        return ResourceInstallOutcome(version = matched, result = result)
    }
}

/**
 * 「极简安装」的完整产物
 *
 * @param version 实际安装的资源版本
 * @param result 安装结果（含缺失的必需前置依赖）
 */
data class ResourceInstallOutcome(
    val version: ResourceVersion,
    val result: ResourceInstallResult
)
