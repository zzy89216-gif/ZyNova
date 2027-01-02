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

package com.movtery.zalithlauncher.game.renderer

import com.movtery.zalithlauncher.game.renderer.renderers.GL4ESRenderer
import com.movtery.zalithlauncher.game.renderer.renderers.IronizedZinkRenderer
import com.movtery.zalithlauncher.game.renderer.renderers.KryptonWrapperRenderer
import com.movtery.zalithlauncher.game.renderer.renderers.LTWRenderer
import com.movtery.zalithlauncher.game.renderer.renderers.MobileGLRenderer
import com.movtery.zalithlauncher.game.renderer.renderers.MobileGluesRenderer
import com.movtery.zalithlauncher.utils.logging.Logger
import java.util.Objects

private const val TAG = "Renderers"

/** 旧「自动」渲染器的标识符（已删除，仅用于迁移旧配置） */
private const val LEGACY_AUTO_IDENTIFIER = "auto"

/**
 * 渲染器走 Vulkan 的 rendererId 集合（插件渲染器未声明
 * [RendererInterface.requiresVulkan] 时按 id 兜底判定）。
 */
private val VULKAN_RENDERER_IDS = setOf(
    "vulkan_zink",
    "custom_gallium",
    "gallium_freedreno",
    "opengles3_desktopgl_zink_kopper",
)

/**
 * 启动器所有渲染器总管理者，启动器内置的渲染器与渲染器插件加载的渲染器，都会加载到这里
 *
 * 内置 6 个渲染器：**MobileGlues（默认）**、Ironized Zink、GL4ES、
 * LTW-Turbo（实验性）、Krypton Wrapper、MobileGL（实验性），后三者仅 arm64。
 *
 * 启动前解析（[resolveIdentifier]）做**版本兼容 + 设备能力双门控**
 * （见 [RendererSelection]）：所选渲染器跑不了目标 Minecraft 版本、
 * 或设备 GLES/Vulkan 能力不满足时，按 Krypton Wrapper → Ironized Zink →
 * GL4ES → MobileGlues 的顺序回退到双兼容的渲染器（只决定本次启动，
 * 不写回用户设置）。例如 Minecraft 26.4.1 绝不会选到已知必崩的
 * MobileGlues；没有 Vulkan 的设备不会被分到 Ironized Zink；
 * GLES 3.2 以下的设备不会被分到 MobileGlues。
 *
 * ⚠️ 本对象所有入口都必须**空安全且不抛异常**：配置里读出的标识符、
 * 插件返回的标识符都可能为 null，初始化中途失败也不能留下空列表——
 * 真机曾出现点启动即因标识符 `.equals` 空指针 / 列表为空崩溃。
 */
object Renderers {
    private val lock = Any()
    private val renderers: MutableList<RendererInterface> = mutableListOf()
    private var currentRenderer: RendererInterface? = null
    private var isInitialized: Boolean = false

    /**
     * 初始化内置渲染器列表。单个渲染器注册失败只跳过它自己；
     * 全部失败时保留旧列表且不标记已初始化，下次调用可重试，
     * 绝不留下「已初始化但列表为空」的死状态。
     */
    fun init(
        reset: Boolean = false
    ) {
        synchronized(lock) {
            if (isInitialized && !reset) return

            val built = mutableListOf<RendererInterface>()
            listOf(
                MobileGluesRenderer,
                IronizedZinkRenderer,
                GL4ESRenderer,
                //LTW-Turbo / Krypton Wrapper / MobileGL 随包仅 arm64-v8a，
                //自带 ABI 判断，其他架构上会被跳过后不显示
                LTWRenderer,
                KryptonWrapperRenderer,
                MobileGLRenderer,
            ).forEach { renderer ->
                runCatching {
                    if (renderer.isAvailableOnDevice() &&
                        !renderer.getUniqueIdentifier().isNullOrBlank() &&
                        built.none {
                            it.getUniqueIdentifier().equals(renderer.getUniqueIdentifier())
                        }
                    ) {
                        built.add(renderer)
                        Logger.info(
                            TAG,
                            "Renderer loaded: ${renderer.getRendererName()} " +
                                    "(${renderer.getRendererId()} - ${renderer.getUniqueIdentifier()})"
                        )
                    } else {
                        Logger.info(
                            TAG,
                            "Renderer skipped (unsupported ABI or invalid identifier): " +
                                    runCatching { renderer.getRendererName() }.getOrDefault("unknown")
                        )
                    }
                }.onFailure { e ->
                    Logger.warning(TAG, "Failed to register a built-in renderer, skipping it", e)
                }
            }

            if (built.isEmpty()) {
                Logger.error(TAG, "No built-in renderer could be registered; keeping previous list")
                isInitialized = renderers.isNotEmpty()
                return
            }

            //重置时保留插件渲染器（不在内置名单里的），避免 onNewIntent 重载后插件渲染器消失
            val pluginRenderers = if (reset) {
                renderers.filter { existing ->
                    built.none {
                        it.getUniqueIdentifier().equals(existing.getUniqueIdentifier())
                    }
                }
            } else emptyList()

            renderers.clear()
            renderers.addAll(built)
            renderers.addAll(pluginRenderers)
            if (reset) {
                val currentId = currentRenderer?.let {
                    runCatching { it.getUniqueIdentifier() }.getOrNull()
                }
                currentRenderer = renderers.firstOrNull {
                    Objects.equals(it.getUniqueIdentifier(), currentId)
                }
            }
            isInitialized = true
        }
    }

    /** 获取当前的渲染器列表（副本，调用方修改不影响内部列表） */
    fun getRenderers(): List<RendererInterface> = synchronized(lock) { renderers.toList() }

    /**
     * 设置界面里供用户选择的渲染器列表（内置 6 个 + 插件渲染器）。
     * 「自动」已删除，旧配置迁移为 MobileGlues（再按双门控回退）。
     */
    fun getRenderersForSelection(): List<RendererInterface> = getRenderers()

    private fun RendererInterface.toCandidate(): RendererSelection.Candidate =
        RendererSelection.Candidate(
            identifier = runCatching { getUniqueIdentifier() }.getOrNull(),
            minMCVersion = runCatching { getMinMCVersion() }.getOrNull(),
            maxMCVersion = runCatching { getMaxMCVersion() }.getOrNull(),
            requiresVulkan = runCatching { requiresVulkan }.getOrDefault(false) ||
                    runCatching { getRendererId() }.getOrNull()
                        ?.let { it in VULKAN_RENDERER_IDS } == true,
            minGlEsVersionCode = runCatching { minGlEsVersionCode }.getOrDefault(0),
            isExperimental = runCatching { isExperimental }.getOrDefault(false),
            //插件版渲染器唯一标识符是包名，已知必崩名单靠名字/id 识别（议题 #167）
            name = runCatching { getRendererName() }.getOrNull(),
            rendererId = runCatching { getRendererId() }.getOrNull(),
        )

    /** 回退顺序：Krypton Wrapper → Ironized Zink → GL4ES → MobileGlues（再按双门控过滤） */
    fun fallbackOrderIdentifiers(): List<String> = fallbackOrder()

    /**
     * 崩溃后换渲染器重试用的候选快照（与启动前解析同一套双门控数据）。
     * 只读：不改当前渲染器、不写用户设置。
     */
    fun candidatesForCrashFallback(): List<RendererSelection.Candidate> {
        ensureInitialized()
        return getRenderers().map { it.toCandidate() }
    }

    /** 按唯一标识符查渲染器显示名；查不到返回标识符本身，界面不显示空白。 */
    fun rendererNameOf(identifier: String?): String {
        if (identifier.isNullOrBlank()) return identifier.orEmpty()
        ensureInitialized()
        return getRenderers().firstOrNull {
            identifier.equals(it.getUniqueIdentifier())
        }?.let { runCatching { it.getRendererName() }.getOrNull() } ?: identifier
    }

    private fun fallbackOrder(): List<String> = listOf(
        KryptonWrapperRenderer.getUniqueIdentifier(),
        IronizedZinkRenderer.getUniqueIdentifier(),
        GL4ESRenderer.getUniqueIdentifier(),
        MobileGluesRenderer.getUniqueIdentifier(),
    )

    /**
     * 挑选本次启动实际使用的渲染器唯一标识符（版本 + 设备双门控，
     * 规则见 [RendererSelection.pick]）。
     *
     * 旧「自动」/空值不再无条件塞 MobileGlues：先按迁移默认值
     * （MobileGlues）尝试，跑不了目标版本或本机时继续回退到
     * Krypton Wrapper / Ironized Zink / GL4ES 等双兼容渲染器。
     *
     * ⚠️ 这里**只决定本次启动实际用哪个**，绝不写回用户设置。
     *
     * @param preferredIdentifier 用户实际选择（可能为 null/空/旧 "auto"，一律空安全处理）
     * @param mcVersion 目标实例的 Minecraft 版本（未知时只做设备门控）
     * @return 一个真实存在的渲染器标识符；列表为空等极端情况返回内置 GL4ES 标识符兜底
     */
    fun resolveIdentifier(preferredIdentifier: String?, mcVersion: String?): String {
        ensureInitialized()
        val capabilities = runCatching { RendererDeviceProfile.capabilities() }
            .getOrDefault(DeviceCapabilities())
        val candidates = getRenderers().map { it.toCandidate() }

        val trimmed = preferredIdentifier?.trim()
        val isMigratedDefault = trimmed.isNullOrEmpty() ||
                LEGACY_AUTO_IDENTIFIER.equals(trimmed)
        val preferred = if (isMigratedDefault) {
            MobileGluesRenderer.getUniqueIdentifier()
        } else trimmed

        val picked = RendererSelection.pick(
            preferredIdentifier = preferred,
            mcVersion = mcVersion,
            candidates = candidates,
            capabilities = capabilities,
            fallbackOrder = fallbackOrder(),
            preferredIsMigratedDefault = isMigratedDefault,
        )
        val result = picked?.takeIf { it.isNotBlank() }
            ?: GL4ESRenderer.getUniqueIdentifier()
        if (!result.equals(preferred)) {
            Logger.info(
                TAG,
                "Renderer $preferred unavailable or incompatible with MC $mcVersion " +
                        "on this device (${capabilities.describe()}), using $result for this launch"
            )
        }
        return result
    }

    /**
     * 判断某个渲染器在指定 Minecraft 版本 + 当前设备上是否可用。
     *
     * 判据三层：声明的 min/max 区间、[RendererCompatibility] 已知必崩名单、
     * 设备 GLES/Vulkan 能力（见 [RendererSelection.isCompatible]）。
     */
    fun isCompatible(renderer: RendererInterface, mcVersion: String?): Boolean {
        val capabilities = runCatching { RendererDeviceProfile.capabilities() }
            .getOrDefault(DeviceCapabilities())
        return RendererSelection.isCompatible(renderer.toCandidate(), mcVersion, capabilities)
    }

    /**
     * 在具体渲染器之间做双门控回退（旧「自动」值由 [resolveIdentifier] 先迁移）。
     * 保留此入口兼容既有调用，内部统一走 [RendererSelection.pick]。
     */
    fun findCompatibleIdentifier(preferredIdentifier: String?, mcVersion: String?): String {
        ensureInitialized()
        val capabilities = runCatching { RendererDeviceProfile.capabilities() }
            .getOrDefault(DeviceCapabilities())
        return RendererSelection.pick(
            preferredIdentifier = preferredIdentifier?.trim(),
            mcVersion = mcVersion,
            candidates = getRenderers().map { it.toCandidate() },
            capabilities = capabilities,
            fallbackOrder = fallbackOrder(),
        )?.takeIf { it.isNotBlank() } ?: GL4ESRenderer.getUniqueIdentifier()
    }

    /** 加入一些渲染器（单个失败不影响其它） */
    fun addRenderers(vararg renderers: RendererInterface) {
        renderers.forEach { renderer -> addRenderer(renderer) }
    }

    /**
     * 加入单个渲染器。标识符为空、架构不支持或插件实现抛异常时跳过并记日志，
     * 绝不让一个坏插件拖垮整个渲染器列表。
     */
    fun addRenderer(renderer: RendererInterface): Boolean {
        return runCatching {
            if (!renderer.isAvailableOnDevice()) {
                Logger.info(
                    TAG,
                    "Renderer skipped (unsupported ABI on this device): ${renderer.getRendererName()}"
                )
                return@runCatching false
            }
            val identifier = renderer.getUniqueIdentifier()
            if (identifier.isNullOrBlank()) {
                Logger.warning(TAG, "Renderer skipped (blank unique identifier)")
                return@runCatching false
            }
            synchronized(lock) {
                if (renderers.any { identifier.equals(it.getUniqueIdentifier()) }) {
                    Logger.warning(
                        TAG,
                        "The unique identifier of this renderer " +
                                "(${renderer.getRendererName()} - $identifier) conflicts with an already loaded renderer."
                    )
                    false
                } else {
                    renderers.add(renderer)
                    Logger.info(
                        TAG,
                        "Renderer loaded: ${renderer.getRendererName()} " +
                                "(${renderer.getRendererId()} - $identifier)"
                    )
                    true
                }
            }
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to add renderer, skipping it", e)
        }.getOrDefault(false)
    }

    private fun ensureInitialized() {
        if (!isInitialized) {
            runCatching { init() }
                .onFailure { Logger.warning(TAG, "Renderer init failed", it) }
        }
    }

    /**
     * 设置当前的渲染器。找不到时回退到列表首个；列表为空时回退到内置
     * GL4ES 兜底。**永不抛异常**（旧实现未初始化/空列表直接崩溃）。
     *
     * @param uniqueIdentifier 渲染器的唯一标识符（可能为 null，空安全处理）
     * @param retryToFirstOnFailure 如果未找到匹配的渲染器，是否跳回渲染器列表的首个渲染器
     */
    fun setCurrentRenderer(
        uniqueIdentifier: String?,
        retryToFirstOnFailure: Boolean = true
    ): RendererInterface {
        ensureInitialized()
        synchronized(lock) {
            val found = renderers.firstOrNull {
                Objects.equals(it.getUniqueIdentifier(), uniqueIdentifier)
            }
            currentRenderer = found ?: if (retryToFirstOnFailure) {
                val fallback = renderers.firstOrNull() ?: GL4ESRenderer
                Logger.warning(
                    TAG,
                    "Incompatible renderer $uniqueIdentifier will be replaced with " +
                            "${fallback.getUniqueIdentifier()} (${fallback.getRendererName()})"
                )
                fallback
            } else null
        }
        return getCurrentRenderer()
    }

    /**
     * 获取当前的渲染器。未设置时自动初始化并取列表首个，
     * 列表为空时返回内置 GL4ES 兜底。**永不抛异常**。
     */
    fun getCurrentRenderer(): RendererInterface {
        currentRenderer?.let { return it }
        ensureInitialized()
        synchronized(lock) {
            currentRenderer?.let { return it }
            val fallback = renderers.firstOrNull() ?: GL4ESRenderer
            currentRenderer = fallback
            return fallback
        }
    }

    /** 当前是否设置了渲染器 */
    fun isCurrentRendererValid(): Boolean = isInitialized && currentRenderer != null
}
