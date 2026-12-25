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

package com.movtery.zalithlauncher.viewmodel

import androidx.lifecycle.ViewModel
import com.movtery.zalithlauncher.game.plugin.driver.Driver
import com.movtery.zalithlauncher.game.plugin.driver.DriverPluginManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.launcherMMKV
import com.movtery.zalithlauncher.ui.vulkan_checker.VCOperation
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.device.VulkanCheckResult
import com.movtery.zalithlauncher.utils.device.VulkanChecker
import com.movtery.zalithlauncher.utils.device.VulkanRequirement
import com.movtery.zalithlauncher.utils.device.VulkanRequirements
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume

private const val TAG = "VulkanCheckerViewModel"
private const val KEY_VULKAN_CHECK_RECORD = "vulkanCheckRecord"

data class VulkanCheckRecord(
    val allSupported: Boolean,
    val useTurnip: Boolean,
    val driverPath: String,
    /** 检测所用驱动库文件名，用于区分同目录下换库的插件（旧记录无此字段，解码为 null） */
    val driverLib: String? = null,
    /** 检测所用驱动适配的 GPU 家族（旧记录无此字段，解码为 null） */
    val driverGpu: String? = null,
    /** 检测时使用的 Vulkan 要求档案键（Minecraft 版本标识） */
    val requirementVersion: String? = null,
    /** 写下本记录的检测器版本，版本不一致时缓存失效重新检测（同步上游 9794b9c78） */
    val version: Int = 0
)

class VulkanCheckerViewModel: ViewModel() {
    private val _vcOperation = MutableStateFlow<VCOperation>(VCOperation.None)
    val vcOperation = _vcOperation.asStateFlow()

    private val mutex = Mutex()

    var vulkanCheckerCont: (Continuation<Unit>)? = null
        private set

    fun changeOperation(operation: VCOperation) {
        _vcOperation.update { operation }
    }

    suspend fun waitForVulkanChecker(version: Version) {
        suspendCancellableCoroutine { cont ->
            vulkanCheckerCont = cont
            changeOperation(VCOperation.Tip(version))

            cont.invokeOnCancellation {
                if (vulkanCheckerCont === cont) vulkanCheckerCont = null
            }
        }
    }

    fun resumeCont() {
        //先摘掉再恢复：重复调用/竞态时不会对同一 continuation 二次 resume 抛异常
        val cont = vulkanCheckerCont
        vulkanCheckerCont = null
        runCatching { cont?.resume(Unit) }
            .onFailure { Logger.warning(TAG, "Failed to resume Vulkan checker waiter", it) }
    }

    suspend fun check(version: Version): VulkanCheckResult {
        return mutex.withLock {
            val driver = DriverPluginManager.getDriver(
                runCatching { version.getDriver() }.getOrNull()
            )
            val useTurnip = useCustomDriver(version)
            val requirement = requirementOf(version)
            val result = doCheck(useTurnip, driver, requirement)
            //只有得出明确结论（可用 / 不可用）时才写入缓存。
            //检测失败不代表设备不支持，写入缓存会导致以后再也不重新检测。
            if (result !is VulkanCheckResult.Failed) {
                saveRecord(
                    VulkanCheckRecord(
                        allSupported = result is VulkanCheckResult.Available,
                        useTurnip = useTurnip,
                        driverPath = driverPath(useTurnip, driver),
                        driverLib = driverLib(useTurnip, driver),
                        driverGpu = driverGpu(useTurnip, driver),
                        requirementVersion = requirement.minecraftVersion,
                        version = VulkanRequirements.VULKAN_REQUIREMENTS_VERSION
                    )
                )
            } else {
                Logger.warning(TAG, "Vulkan check did not conclude; result will not be cached.")
            }
            result
        }
    }

    suspend fun ensureSupported(version: Version): Boolean {
        val driver = DriverPluginManager.getDriver(
            runCatching { version.getDriver() }.getOrNull()
        )
        val useCustom = useCustomDriver(version)
        val requirement = requirementOf(version)

        fun VulkanCheckRecord.matchesCurrent(): Boolean =
            //检测器版本不一致则数据失效重新检查（同步上游 9794b9c78）
            this.version == VulkanRequirements.VULKAN_REQUIREMENTS_VERSION &&
            //要求档案不同（不同 Minecraft 版本）结论不可复用
            requirementVersion == requirement.minecraftVersion &&
            //自定义驱动环境不一致（开关/路径/驱动库/GPU 家族）则数据失效
            useTurnip == useCustom &&
            //旧记录缺字段时 Gson 会把声明非空的 driverPath 解成 null，
            //直接 .equals 会空指针（点启动崩溃截图同类问题）：一律 Objects.equals
            java.util.Objects.equals(driverPath, driverPath(useCustom, driver)) &&
            (driverLib ?: "") == driverLib(useCustom, driver) &&
            (driverGpu ?: "") == driverGpu(useCustom, driver)

        loadRecord()?.takeIf { it.matchesCurrent() }?.let {
            return it.allSupported
        }

        //记录不存在或状态不一致时走完整的检测流程，检测完成后结果已保存；
        //检测失败不写缓存，此时不能拿旧记录的结论冒充本次结果
        waitForVulkanChecker(version)
        loadRecord()?.takeIf { it.matchesCurrent() }?.let { return it.allSupported }
        return false
    }

    /**
     * 本次 Vulkan 检测是否应该用自定义驱动（内置 Turnip / 插件驱动）跑。
     *
     * ⚠️ 必须跟随全局「使用系统 Vulkan 驱动」开关：启动时该开关会让 native 跳过自定义驱动——
     * `Launcher.kt` 会设 `POJAV_ZINK_PREFER_SYSTEM_DRIVER=1`，`egl_bridge.c` 的 `load_vulkan()`
     * 在该变量为 "1" 时直接走系统 loader。检测若仍按自定义驱动跑，结论就和实际运行不一致，
     * 会把可用设备判成不支持（拦下启动）或反过来（进去就崩）。
     *
     * 内置 Turnip 同样是启动时实际会加载的驱动（`DRIVER_PATH` 指向启动器原生库目录），
     * 因此不再排除 `isLauncher` 驱动（同步上游 d15fbaaca 的 useCustomDriver 口径）；
     * 设备 GPU 家族不匹配时原生侧会回落系统驱动，检测与启动走同一条回落路径。
     */
    private fun useCustomDriver(version: Version): Boolean {
        //跟随版本独立开关（同步上游 #2324；FOLLOW_GLOBAL 时即全局值）
        return !runCatching { version.isZinkPreferSystemDriverEnabled() }.getOrDefault(true)
    }

    private fun requirementOf(version: Version): VulkanRequirement =
        VulkanRequirements.forMcVersion(
            runCatching { version.getMinecraftVersionOrNull() }.getOrNull()
        )

    private fun driverPath(useTurnip: Boolean, driver: Driver): String {
        return if (useTurnip) driver.path else ""
    }

    private fun driverLib(useTurnip: Boolean, driver: Driver): String {
        return if (useTurnip) driver.lib else ""
    }

    private fun driverGpu(useTurnip: Boolean, driver: Driver): String {
        return if (useTurnip) driver.gpu.id else ""
    }

    private suspend fun doCheck(
        useTurnip: Boolean,
        driver: Driver,
        requirement: VulkanRequirement
    ): VulkanCheckResult {
        return withContext(Dispatchers.IO) {
            VulkanChecker.checkCapabilities(
                useCustomDriver = useTurnip,
                driver = driver.takeIf { useTurnip },
                cacheDir = File(PathManager.DIR_CACHE, "vulkan_temp").takeIf { useTurnip },
                requirement = requirement
            )
        }
    }

    private fun loadRecord(): VulkanCheckRecord? {
        val json = launcherMMKV().getString(KEY_VULKAN_CHECK_RECORD, null) ?: return null
        return runCatching {
            GSON.fromJson(json, VulkanCheckRecord::class.java)
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to read vulkan check record", e)
        }.getOrNull()?.let { record ->
            //旧版本记录可能缺字段，Gson 会把非空字段解成 null：归一化后再用
            if ((record.driverPath as String?) == null) record.copy(driverPath = "") else record
        }
    }

    private fun saveRecord(record: VulkanCheckRecord) {
        runCatching {
            launcherMMKV()
                .putString(KEY_VULKAN_CHECK_RECORD, GSON.toJson(record))
                .apply()
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to save vulkan check record", e)
        }
    }
}