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
import com.movtery.zalithlauncher.game.renderer.renderers.LTWRenderer
import com.movtery.zalithlauncher.game.renderer.renderers.MobileGluesRenderer
import com.movtery.zalithlauncher.game.version.installed.utils.isBiggerVer
import com.movtery.zalithlauncher.game.version.installed.utils.isLowerVer
import com.movtery.zalithlauncher.utils.logging.Logger

private const val TAG = "Renderers"

/**
 * 启动器所有渲染器总管理者，启动器内置的渲染器与渲染器插件加载的渲染器，都会加载到这里
 *
 * 内置渲染器：**MobileGlues（默认）**、Ironized Zink、GL4ES、LTW（实验性，自动模式不会选它）。
 *
 * ⚠️ **列表顺序有意义**：`setCurrentRenderer()` 在找不到已保存的渲染器时
 * （例如用户存过已被删除的渲染器 UUID）会回退到**列表首个**。
 * 因此列表首个必须是那个「万一出问题也最可能跑得起来」的渲染器 ——
 * MobileGlues 直接跑在设备自身的 OpenGL ES 上、不需要 Vulkan，所以放在首位。
 */
object Renderers {
    private val renderers: MutableList<RendererInterface> = mutableListOf()
    private var currentRenderer: RendererInterface? = null
    private var isInitialized: Boolean = false

    fun init(
        reset: Boolean = false
    ) {
        if (isInitialized && !reset) return
        isInitialized = true

        if (reset) {
            renderers.clear()
            currentRenderer = null
        }

        addRenderers(
            MobileGluesRenderer,
            IronizedZinkRenderer,
            GL4ESRenderer
        )

        //LTW 自带 ABI 判断（isAvailableOnDevice），其他架构上会被 addRenderer 跳过后不显示
        addRenderer(LTWRenderer)
    }

    /**
     * 获取当前的渲染器列表
     */
    fun getRenderers(): List<RendererInterface> = renderers

    /**
     * 设置界面里供用户选择的渲染器列表：**「自动」在最前，其余内置渲染器依次在后**。
     *
     * 只用于界面展示。[getRenderers] 仍然只返回真正的渲染器
     * （所以「回退到列表首个」这条路径不会被「自动」污染）。
     */
    fun getRenderersForSelection(): List<RendererInterface> = listOf(AutoRenderer) + renderers

    /**
     * 挑选一个「在指定 Minecraft 版本上可用」的渲染器唯一标识符。
     *
     * 存在两层理由：
     *
     * 1. **用户显式选择了「自动」**（[AutoRenderer.IDENTIFIER]）：交给 [AutoRenderer]
     *    （内部是 `RendererSelector` 的能力评分 + 启动结果学习）挑一个；
     * 2. **用户选了某个具体渲染器，但它跑不了这个版本**：回退到列表里第一个支持该版本的，
     *    免得每次启动都弹一次「渲染器可能不兼容」的警告 —— 用户什么都没做错，
     *    却要为默认值的选择买单。
     *
     * ⚠️ 这里**只决定本次启动实际用哪个**，绝不写回用户设置 ——
     * 用户的选择原样保留，换个实例 / 换个版本仍然按他选的那个走。
     *
     * @param preferredIdentifier 用户实际选择（版本设置里的值，或全局设置的值）
     * @param mcVersion 目标实例的 Minecraft 版本
     * @return **一定是一个真实存在的渲染器标识符**，绝不会是 `"auto"`
     */
    fun resolveIdentifier(preferredIdentifier: String, mcVersion: String?): String {
        if (preferredIdentifier != AutoRenderer.IDENTIFIER) {
            return findCompatibleIdentifier(preferredIdentifier, mcVersion)
        }

        AutoRenderer.pick(mcVersion)?.let { return it.getUniqueIdentifier() }

        //⚠️ 走到这里说明一个都没挑出来（渲染器列表为空，或极端情况下全都不兼容）。
        //此时**必须回退到一个真实的渲染器**：把 `"auto"` 原样返回出去，
        //`setCurrentRenderer()` 会找不到它并回退到列表首个，而调用方
        //（`GameLauncher.setRendererEnv`）却会按「auto」去取 env ——
        //`AutoRenderer.getRendererEnv()` 是空表、库名是空串，会把游戏启动搞坏。
        return renderers.firstOrNull()?.getUniqueIdentifier() ?: preferredIdentifier
    }

    /**
     * 判断某个渲染器是否支持指定的 Minecraft 版本
     *
     * 判据有两层：
     * 1. 渲染器自己声明的 `minMCVer / maxMCVer`（例如 GL4ES 只到 1.21.4）；
     * 2. [RendererCompatibility] 里记录的「已知启动即崩」的上游缺陷组合
     *    （例如 MobileGlues × MC 26.3 初始化除零）。
     *
     * 第 2 层必须算进兼容性：否则自动模式会把必崩的渲染器选出来（议题 #106 第 3 条），
     * 用户手动选了它也不会触发回退。没有声明 min / max 的渲染器视为不限制版本。
     */
    fun isCompatible(renderer: RendererInterface, mcVersion: String?): Boolean {
        if (mcVersion.isNullOrBlank()) return true
        val min = renderer.getMinMCVersion()
        if (min != null && mcVersion.isLowerVer(min)) return false
        val max = renderer.getMaxMCVersion()
        if (max != null && mcVersion.isBiggerVer(max)) return false
        return !RendererCompatibility.isKnownToCrash(renderer.getUniqueIdentifier(), mcVersion)
    }

    /**
     * 在**具体渲染器**之间做版本兼容回退（不处理「自动」，那由 [resolveIdentifier] 负责）。
     *
     * 选择顺序：
     * 1. [preferredIdentifier] 能跑就用它；
     * 2. 否则回退到列表里**第一个声明支持该版本**的渲染器
     *    （列表首个是 MobileGlues，兼容性过滤后通常落到不限制版本的 Ironized Zink）；
     * 3. 都不满足时保留原值，交回启动路径去弹那个警告（不做静默的错事）。
     */
    fun findCompatibleIdentifier(preferredIdentifier: String, mcVersion: String?): String {
        val preferred = renderers.find { it.getUniqueIdentifier() == preferredIdentifier }
            ?: return preferredIdentifier
        if (isCompatible(preferred, mcVersion)) return preferredIdentifier

        //回退也走「自动」的同一套逻辑（能力评分 + 历史结果），而不是简单拿列表首个：
        //列表首个是 MobileGlues，在 GLES 3.2 以下的设备上选它等于必黑屏。
        val fallback = AutoRenderer.pick(mcVersion)
            ?: renderers.firstOrNull { isCompatible(it, mcVersion) }
        if (fallback != null) {
            Logger.info(
                TAG,
                "Renderer ${preferred.getRendererName()} does not support MC $mcVersion, " +
                        "using ${fallback.getRendererName()} for this launch"
            )
            return fallback.getUniqueIdentifier()
        }
        return preferredIdentifier
    }

    /**
     * 加入一些渲染器
     */
    fun addRenderers(vararg renderers: RendererInterface) {
        renderers.forEach { renderer ->
            addRenderer(renderer)
        }
    }

    /**
     * 加入单个渲染器
     */
    fun addRenderer(renderer: RendererInterface): Boolean {
        //本机架构跑不了的渲染器直接不注册：设置里不出现，避免「选了才发现起不来」
        if (!renderer.isAvailableOnDevice()) {
            Logger.info(TAG, "Renderer skipped (unsupported ABI on this device): ${renderer.getRendererName()}")
            return false
        }
        return if (renderers.any { it.getUniqueIdentifier() == renderer.getUniqueIdentifier() }) {
            Logger.warning(TAG, "The unique identifier of this renderer (${renderer.getRendererName()} - ${renderer.getUniqueIdentifier()}) conflicts with an already loaded renderer. " +
                    "Normally, this shouldn't happen. You deliberately caused this conflict, didn't you, user?")
            false
        } else {
            renderers.add(renderer)
            Logger.info(TAG, "Renderer loaded: ${renderer.getRendererName()} (${renderer.getRendererId()} - ${renderer.getUniqueIdentifier()})")
            true
        }
    }

    /**
     * 设置当前的渲染器
     * @param uniqueIdentifier 渲染器的唯一标识符，用于找到当前想要设置的渲染器
     * @param retryToFirstOnFailure 如果未找到匹配的渲染器，是否跳回渲染器列表的首个渲染器
     */
    fun setCurrentRenderer(uniqueIdentifier: String, retryToFirstOnFailure: Boolean = true): RendererInterface {
        if (!isInitialized) throw IllegalStateException("Uninitialized renderer!")
        currentRenderer = renderers.find { it.getUniqueIdentifier() == uniqueIdentifier } ?: run {
            if (retryToFirstOnFailure) {
                val renderer = renderers[0]
                Logger.warning(TAG, "Incompatible renderer $uniqueIdentifier will be replaced with ${renderer.getUniqueIdentifier()} (${renderer.getRendererName()})")
                renderer
            } else null
        }
        return getCurrentRenderer()
    }

    /**
     * 获取当前的渲染器
     */
    fun getCurrentRenderer(): RendererInterface {
        if (!isInitialized) throw IllegalStateException("Uninitialized renderer!")
        return currentRenderer ?: throw IllegalStateException("Current renderer not set")
    }

    /**
     * 当前是否设置了渲染器
     */
    fun isCurrentRendererValid(): Boolean = isInitialized && currentRenderer != null
}