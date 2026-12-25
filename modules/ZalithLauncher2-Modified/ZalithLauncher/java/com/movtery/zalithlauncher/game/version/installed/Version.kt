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

package com.movtery.zalithlauncher.game.version.installed

import android.content.Context
import android.os.Parcelable
import androidx.annotation.Keep
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.JsonObject
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.game.path.getGameHome
import com.movtery.zalithlauncher.game.renderer.SimpleRendererInfo
import com.movtery.zalithlauncher.game.path.getVersionsHome
import com.movtery.zalithlauncher.game.version.installed.VersionsManager.getZalithVersionPath
import com.movtery.zalithlauncher.game.renderer.Renderers
import com.movtery.zalithlauncher.game.support.touch_controller.VibrationHandler
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.unit.getOrMin
import com.movtery.zalithlauncher.ui.screens.content.elements.QuickPlay
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.file.readText
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.platform.getMaxMemoryForSettings
import com.movtery.zalithlauncher.utils.string.isNotEmptyOrBlank
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import java.io.File
import java.util.zip.ZipFile
import kotlin.math.min

private const val TAG = "Version"

/**
 * Minecraft 版本，由版本名称进行区分
 * @param versionName 版本名称
 * @param versionConfig 独立版本的配置
 * @param versionInfo 版本信息
 * @param isValid 版本的有效性
 * @param versionType 版本的类型
 */
@Keep
@Parcelize
class Version(
    private val versionName: String,
    //⚠️ 必须是 var：[reloadVersionConfig] 会用磁盘上的最新配置替换掉这份缓存快照
    private var versionConfig: VersionConfig,
    private val versionInfo: VersionInfo?,
    private val isValid: Boolean,
    val versionType: VersionType,
    /**
     * 控制是否将当前账号视为离线账号启动游戏
     */
    var offlineAccountLogin: Boolean = false,
    /**
     * 快速启动
     */
    var quickPlaySingle: QuickPlay? = null,
    /**
     * 启用控制代理
     */
    var enableTouchProxy: Boolean = false
): Parcelable {
    /**
     * 当前版本是否被置顶
     */
    @IgnoredOnParcel
    var pinnedState by mutableStateOf(versionConfig.pinned)
        private set

    /** 启动游戏前设置的渲染器信息（同步上游 #2259，不进 Parcel） */
    @IgnoredOnParcel
    var rendererInfo by mutableStateOf<SimpleRendererInfo?>(null)
        private set

    fun setRendererInfo(name: String, isPlugin: Boolean) {
        this.rendererInfo = SimpleRendererInfo(name, isPlugin)
    }

    /**
     * 设置版本的置顶状态并保存
     */
    fun setPinnedAndSave(value: Boolean) {
        this.versionConfig.setPinnedAndSave(value) { state ->
            this.pinnedState = state
        }
    }

    /**
     * @return 获取版本所属的版本文件夹
     */
    fun getVersionsFolder(): String = getVersionsHome()

    /**
     * @return 获取版本文件夹
     */
    fun getVersionPath(): File = File(getVersionsHome(), versionName)

    /**
     * @return 获取版本名称
     */
    fun getVersionName(): String = getVersionPath().name

    override fun toString(): String = getVersionPath().absolutePath

    /**
     * @return 获取客户端 jar 文件
     */
    fun getClientJar(): File = File(getVersionPath(), "$versionName.jar")

    /**
     * @return 获取版本隔离配置
     */
    fun getVersionConfig() = versionConfig

    /**
     * 从磁盘重新读取 `version.config`，覆盖内存里的这份缓存快照。
     *
     * 为什么需要：设置界面（`VersionConfigScreen`）拿到的 [Version] 可能是
     * 导航传参 / 版本列表缓存里的**副本**，用户保存渲染器、驱动、Java 运行时等设置后，
     * 磁盘上的 `version.config` 已是最新，但缓存里这份还是旧值；同一次进程生命周期内
     * 直接启动游戏就会拿旧值拼环境变量（议题 #104：改渲染器后必须重启启动器才生效）。
     * 因此在启动前重读一次，让「刚保存的设置」立即生效。
     *
     * 配置文件不存在时**保持内存值不变**：[VersionConfig.parseConfig] 在文件缺失时会
     * 新建一份并落盘，若这里不判空，一次误调用就会把用户已有配置覆盖成默认值。
     */
    fun reloadVersionConfig() {
        val configFile = File(getZalithVersionPath(getVersionPath()), "version.config")
        if (!configFile.isFile) return
        versionConfig = VersionConfig.parseConfig(getVersionPath())
        //置顶状态同样来自配置文件，一起刷新，避免主页卡片状态和磁盘不一致
        pinnedState = versionConfig.pinned
    }

    /**
     * @return 获取版本信息
     */
    fun getVersionInfo() = versionInfo

    /**
     * @return 版本描述是否可用
     */
    fun isSummaryValid(): Boolean {
        val summary = versionConfig.versionSummary
        return summary.isNotEmptyOrBlank()
    }

    /**
     * @return 获取版本描述
     */
    fun getVersionSummary(): String {
        if (isSummaryValid()) return versionConfig.versionSummary
        //版本信息缺失时退回版本名，绝不 !! 空指针把界面/启动崩掉
        return versionInfo?.getInfoString()?.takeIf { it.isNotBlank() }
            ?: getVersionName()
    }

    /**
     * 本实例的 Minecraft 版本（空安全）：优先版本信息，
     * 缺失时尝试从版本名推导（如实例就叫 `26.4.1`），
     * 都拿不到返回 `null`（未知）。启动前渲染器解析靠它做版本门控，
     * 不能因为版本信息为 null 就跳过已知必崩组合的拦截。
     */
    fun getMinecraftVersionOrNull(): String? {
        val fromInfo = versionInfo?.minecraftVersion?.takeIf { it.isNotBlank() }
        if (fromInfo != null) return fromInfo
        return com.movtery.zalithlauncher.game.renderer.RendererCompatibility
            .normalizeMcVersion(getVersionName())
    }

    /**
     * @return 版本的有效性：是否存在版本JSON文件、版本文件夹是否存在
     */
    fun isValid() = isValid && getVersionPath().exists()

    /**
     * @return 是否开启了版本隔离
     */
    fun isIsolation() = versionConfig.isIsolation()

    /**
     * @return 是否跳过游戏完整性检查
     */
    fun skipGameIntegrityCheck() = versionConfig.skipGameIntegrityCheck()

    /**
     * @return 获取版本的游戏文件夹路径（若开启了版本隔离，则路径为版本文件夹）
     */
    fun getGameDir(): File {
        return if (versionConfig.isIsolation()) versionConfig.getVersionPath()
        //未开启版本隔离可以使用自定义路径，如果自定义路径为空（则为未设置），那么返回默认游戏路径（.minecraft/）
        else if (versionConfig.customPath.isNotEmpty()) File(versionConfig.customPath)
        else File(getGameHome())
    }

    //配置值可能为 null（旧配置/Gson 反序列化缺字段）：一律空安全，绝不 .equals/isEmpty 空指针
    private fun String?.getValueOrDefault(default: String?): String =
        this?.takeIf { it.isNotEmpty() } ?: default.orEmpty()

    /**
     * 本实例实际要使用的渲染器唯一标识符。
     *
     * 优先级：**版本自己的渲染器设置** → 全局渲染器设置 → 都为空则用全局默认。
     *
     * ⚠️ 之后还要过一道**版本兼容 + 设备能力双门控**解析
     * （[Renderers.resolveIdentifier]）：
     * - 旧「自动」/空值迁移为 MobileGlues，但跑不了目标版本或本机时继续回退；
     * - 用户选了具体渲染器但它跑不了这个版本/这台设备 → 回退到双兼容的
     *   （MobileGlues 声明 `minMCVer = 1.17` 且需 GLES 3.2+、Minecraft ≥ 26.3
     *   已知必崩；GL4ES 声明 `maxMCVer = 1.21.4`；Ironized Zink 需要 Vulkan）。
     *
     * 这一步**不会写回设置**，用户的选择原样保留。
     *
     * @param applyVersionResolve 传 `false` 可拿到「用户真正选的那个」而不做解析；
     * 需要展示 / 编辑用户选择的地方应当用 `false`
     */
    fun getRenderer(applyVersionResolve: Boolean = true): String {
        val preferred = versionConfig.renderer
            .getValueOrDefault(runCatching { AllSettings.renderer.getValue() }.getOrNull())
        if (!applyVersionResolve) return preferred
        return Renderers.resolveIdentifier(preferred, getMinecraftVersionOrNull())
    }

    fun isZinkPreferSystemDriverEnabled(): Boolean = versionConfig.isZinkPreferSystemDriverEnabled()

    fun getDriver(): String = versionConfig.driver.getValueOrDefault(AllSettings.vulkanDriver.getValue())

    fun getGraphicsApi(): GraphicsApi = versionConfig.graphicsApi ?: AllSettings.graphicsApi.getValue()

    fun getControlPath(): File? = versionConfig.control
        .getValueOrDefault(AllSettings.controlLayout.getValue())
        .takeIf { it.isNotEmpty() }
        ?.let { fileName -> File(PathManager.DIR_CONTROL_LAYOUTS, fileName) }

    fun getJavaRuntime(): String = versionConfig.javaRuntime

    fun getJvmArgs(): String = versionConfig.jvmArgs

    fun getCustomInfo(): String = versionConfig.customInfo.getValueOrDefault(AllSettings.versionCustomInfo.getValue())
        .replace("[zl_version]", BuildConfig.VERSION_NAME)

    fun getServerIp(): String? = versionConfig.serverIp.takeIf { it.isNotEmptyOrBlank() }

    fun getRamAllocation(context: Context = GlobalContext): Int = versionConfig.ramAllocation.takeIf { it >= 256 }?.let {
        min(it, getMaxMemoryForSettings(context))
    } ?: AllSettings.ramAllocation.getOrMin()

    fun getTouchVibrateDuration(): Int? = versionConfig.touchVibrateDuration.takeIf { it >= 80 }

    fun getTouchVibrateKind(): VibrationHandler.VibrateKind = versionConfig.touchVibrateKind ?: VibrationHandler.VibrateKind.default
}

/** 26.2-snapshot-1 */
private const val VULKAN_RUNTIME_WORLD_VERSION = 4883

/**
 * 游戏是否带有 Vulkan 后端
 */
suspend fun Version.hasVulkanBackend(): Boolean {
    return withContext(Dispatchers.IO) {
        val clientJar = getClientJar()
        if (!clientJar.exists()) return@withContext false
        runCatching {
            //在客户端中读取数据版本
            ZipFile(clientJar).use { zip ->
                val worldVersion = zip.getEntry("version.json")
                    ?.readText(zip)
                    ?.let { GSON.fromJson(it, JsonObject::class.java) }
                    //https://zh.minecraft.wiki/w/%E7%89%88%E6%9C%AC%E4%BF%A1%E6%81%AF%E6%96%87%E4%BB%B6%E6%A0%BC%E5%BC%8F
                    ?.get("world_version")?.asInt
                worldVersion != null && worldVersion >= VULKAN_RUNTIME_WORLD_VERSION
            }
        }.onFailure { e ->
            Logger.warning(TAG, "Unable to determine the data version of this client Jar, possibly due to an outdated version.", e)
        }.getOrDefault(false)
    }
}
