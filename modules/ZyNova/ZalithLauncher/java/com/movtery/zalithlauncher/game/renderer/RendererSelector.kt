/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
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

package com.movtery.zalithlauncher.game.renderer

import com.movtery.zalithlauncher.game.renderer.ironizedzink.IRONIZED_ZINK_UNIQUE_IDENTIFIER
import com.movtery.zalithlauncher.game.renderer.mobileglues.MOBILE_GLUES_UNIQUE_IDENTIFIER
import com.movtery.zalithlauncher.game.renderer.renderers.GL4ESRenderer
import com.movtery.zalithlauncher.game.renderer.renderers.LTWRenderer
import com.movtery.zalithlauncher.game.version.installed.utils.isLowerVer
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlin.math.roundToInt

private const val TAG = "RendererSelector"

// ─────────────────────────────────────────────────────────────────────────────
// 评分常量表
//
// 设计原则：**先排除「根本不可能」的，再用分数决定「哪个更合适」**。
// 版本兼容（含「已知必崩」）是硬条件，由 [Renderers.isCompatible] 统一判定，不在这里重复写；
// 设备能力不达标则用一个大负数（而不是直接排除），保证极端情况下仍然有渲染器可选。
//
// 分数只是相对大小的加权，没有「及格线」；改任何一项前先想清楚它相对其它项意味着什么。
// ─────────────────────────────────────────────────────────────────────────────

// ── 渲染器自身定位（与设备无关的基础分）────────────────────────────────────
// MobileGlues：直接跑设备自身的 OpenGL ES，不需要 Vulkan / 完整转译层，
// 初始化最轻、兼容面最广，所以基础分最高。
private const val BASE_MOBILE_GLUES = 50
// Ironized Zink：GL → Vulkan 的完整转译（Mesa Zink + Kopper），需要 Vulkan、
// 初始化与着色器编译都更重；但它是新版本 MC 上唯一能提供完整桌面 GL 的方案，
// 基础分不能太低，否则在 MobileGlues 不兼容的版本上会被 GL4ES 无脑压过。
private const val BASE_IRONIZED_ZINK = 35
// GL4ES：面向 GLES2 时代 / 老版本的固定管线转译，开销低但能力有限；
// 对旧版本（< 1.17）另有加成，见 BONUS_GL4ES_LEGACY_MC。
private const val BASE_GL4ES = 30
// LTW（实验性）：AGENTS 明确「自动模式不选」。这里不直接把它从候选里剔除，
// 而是给一个远低于最大设备扣分（-1000）的分数：
// 只要还有任何一个渲染器在能力/版本上可用，就不会轮到它；实在没得选时它仍能兜底。
private const val BASE_LTW = -2000
// 插件 / 未知渲染器：没有内置定位信息，给中立略低的分，主要靠设备能力与历史记录决定。
private const val BASE_UNKNOWN = 10

// ── 设备能力修正 ─────────────────────────────────────────────────────────
// 「设备跑不了」用 -1000 而不是直接排除：渲染器列表可能被插件改过，
// 极端情况下（只剩一个候选）仍然要能选出东西，不能让玩家没有渲染器可选。
private const val PENALTY_DEVICE_UNSUPPORTED = -1000
// MobileGlues 达到 GLES 3.2 只是「能用」；版本已知且达标时给一点余量加成。
// （版本探测失败时 [DeviceCapabilities.isGlEsAtLeast] 返回 true，但不会给这份加成。）
private const val BONUS_MOBILE_GLUES_GLES32 = 10
// Zink 需要 Vulkan；驱动声明 Vulkan 1.1+ 通常验证更充分，给一点加成。
// 没有 Vulkan → -1000；Vulkan 版本未知 → 不加不减；Vulkan 1.0（< 1.1，早期驱动）→ 扣分。
private const val BONUS_ZINK_VULKAN_1_1 = 8
private const val PENALTY_ZINK_VULKAN_LEGACY = -15
// 低内存设备：Zink 需要额外的 Vulkan / 着色器缓存内存，更容易卡顿或 OOM；
// GL4ES 体积小、开销低，相对更合适。读不到低内存标记时两者都不加减。
private const val PENALTY_LOW_RAM_ZINK = -15
private const val BONUS_LOW_RAM_GL4ES = 8
// GL4ES 在 GLES2 设备上是「正牌」选择（MobileGlues 要 3.2、Zink 要 Vulkan），给一点加成。
private const val BONUS_GL4ES_GLES2_DEVICE = 10
// 1.17 之前的版本是 GL4ES 的主场（MobileGlues 从 1.17 起才支持）：
// 这个加成足以让 GL4ES 在该版本段压过 Zink，与旧偏好顺序（GL4ES → Zink）保持一致。
private const val BONUS_GL4ES_LEGACY_MC = 15
private const val LEGACY_GL4ES_MC_BOUNDARY = "1.17"
// Vulkan 1.1 的版本编码（VK_MAKE_VERSION：major << 22 | minor << 12 | patch）
private const val VULKAN_VERSION_1_1 = (1 shl 22) or (1 shl 12)

// ── 真实启动结果历史修正 ───────────────────────────────────────────────────
// 历史只做「加减分」，**绝不做一票否决**：最大扣分 40，远小于设备不达标的 -1000，
// 也小于渲染器基础分之间的差距，因此单次崩溃不会直接改变选择，避免「反复切换渲染器」。
//
// 阈值依据（以 GLES 3.2+ / Vulkan 1.1 设备上 MobileGlues(60) vs Zink(43) 为例）：
// - 失败 1 次：60 - 14 = 46 > 43 → 不换（一次偶然崩溃不拉黑）；
// - 失败 2 次：60 - 28 = 32 < 43 → 自动改用 Zink（「屡次失败才避开」）；
// - 有成功记录时扣分减半：2 次失败只扣 14 → 46，仍然保留原本能跑的渲染器。
private const val BONUS_PER_SUCCESS = 5
private const val MAX_SUCCESS_BONUS = 15
private const val PENALTY_PER_FAILURE = 14.0
private const val MAX_FAILURE_PENALTY = 40.0
private const val SUCCESS_HALVES_FAILURE_PENALTY = 0.5

/** 同分时的固定偏好顺序（与旧 AUTO_PREFERENCE 的定位一致，仅用于打破平局） */
private val PREFERENCE_TIE_BREAK: List<String> = listOf(
    MOBILE_GLUES_UNIQUE_IDENTIFIER,
    IRONIZED_ZINK_UNIQUE_IDENTIFIER,
    GL4ESRenderer.getUniqueIdentifier(),
    LTWRenderer.getUniqueIdentifier(),
)

/**
 * 一个候选渲染器的评分结果。
 *
 * [reasons] 是给日志 / 排障看的分项说明（例如 `"gles>=3.2:+10"`、`"history(...):-14"`），
 * 以后用户反馈「为什么自动选了这个」时，直接看启动日志即可复现结论。
 */
data class ScoredRenderer(
    val renderer: RendererInterface,
    val score: Int,
    val reasons: List<String>,
)

/**
 * 一次自动选择的结果。
 *
 * @param renderer 选中的渲染器；`null` 表示**没有任何版本兼容的渲染器**（调用方回退）
 * @param candidates 所有版本兼容的候选（已按分数从高到低排序）
 * @param skipped 因版本 / 已知崩溃被跳过的渲染器说明（用于补全日志）
 */
data class RendererSelection(
    val renderer: RendererInterface?,
    val candidates: List<ScoredRenderer>,
    val skipped: List<String>,
)

/**
 * 「自动渲染器」的选择器：**能力评分 + 真实启动结果学习**。
 *
 * 取代旧的「固定偏好列表逐个试」：
 * - 候选来自 [Renderers.getRenderers]（内置 + 插件），版本兼容统一走 [Renderers.isCompatible]；
 * - 对每个兼容候选算一个可解释的分数（基础定位 + 设备能力 + 真实启动历史），取最高分；
 * - 同分时按 [PREFERENCE_TIE_BREAK] 固定顺序选择，保证结果稳定可复现。
 *
 * ⚠️ 只决定「本次启动实际用哪个」，**不写回任何用户设置**（见 [RendererLaunchHistory] 注释）。
 */
object RendererSelector {
    /**
     * 为指定的 Minecraft 版本选择渲染器，并输出完整的评分日志。
     *
     * 日志分两类，全部是 `Logger.info`，可在启动日志里直接看到：
     * - 每个候选一行：`Auto candidate MobileGlues: score=60 (base=50, gles>=3.2:+10)`
     * - 最终结果一行：`Auto renderer picked MobileGlues for MC 1.20.1 (score=60, ...)`
     *
     * 探测失败 / 未知不会让候选消失：设备能力未知时不扣分，版本兼容仍以
     * [Renderers.isCompatible] 为准；所有候选都不兼容时返回 `renderer = null`，
     * 由 [Renderers.resolveIdentifier] 做最后兜底。
     */
    fun select(mcVersion: String?): RendererSelection {
        val available = Renderers.getRenderers()
        if (available.isEmpty()) {
            Logger.warning(TAG, "Auto: no renderer loaded at all, cannot select for MC $mcVersion")
            return RendererSelection(renderer = null, candidates = emptyList(), skipped = emptyList())
        }

        val device = RendererDeviceProfile.capabilities()
        val skipped = mutableListOf<String>()
        val compatible = mutableListOf<RendererInterface>()

        available.forEach { renderer ->
            //版本 / 「已知必崩」统一走 isCompatible：这里不重复实现判断，只负责说明跳过原因
            if (Renderers.isCompatible(renderer, mcVersion)) {
                compatible.add(renderer)
            } else {
                val knownCrash = RendererCompatibility.findKnownCrash(renderer.getUniqueIdentifier(), mcVersion)
                val reason = if (knownCrash != null) {
                    "known crash on MC $mcVersion"
                } else {
                    "MC $mcVersion not supported"
                }
                skipped.add("${renderer.getRendererName()} ($reason)")
                Logger.info(TAG, "Auto: skip ${renderer.getRendererName()} ($reason)")
            }
        }

        if (compatible.isEmpty()) {
            Logger.warning(
                TAG,
                "Auto: no renderer compatible with MC $mcVersion " +
                        "(${available.joinToString { it.getRendererName() }}), giving up to caller fallback"
            )
            return RendererSelection(renderer = null, candidates = emptyList(), skipped = skipped)
        }

        //1.17 之前是 GL4ES 的主场；版本比较只在这里做一次，打分函数保持纯函数便于单测
        val legacyMcVersion = mcVersion != null && mcVersion.isLowerVer(LEGACY_GL4ES_MC_BOUNDARY)
        //一次选择只读一次历史（同设备同版本），避免每个候选都解析一遍 MMKV JSON
        val historySignals = RendererLaunchHistory.signalsFor(mcVersion)

        val scored = compatible.map { renderer ->
            val identifier = renderer.getUniqueIdentifier()
            val result = scoreOf(
                rendererIdentifier = identifier,
                device = device,
                legacyMcVersion = legacyMcVersion,
                history = historySignals[identifier],
            )
            ScoredRenderer(renderer = renderer, score = result.score, reasons = result.reasons)
        }.sortedWith(
            compareByDescending<ScoredRenderer> { it.score }
                .thenBy { tieBreakRank(it.renderer.getUniqueIdentifier()) }
                .thenBy { it.renderer.getUniqueIdentifier() }
        )

        //每个候选一行，方便用户反馈「为什么自动选了这个」时直接对照
        scored.forEach { candidate ->
            Logger.info(
                TAG,
                "Auto candidate ${candidate.renderer.getRendererName()} (MC $mcVersion): " +
                        "score=${candidate.score} [${candidate.reasons.joinToString(", ")}]"
            )
        }

        val best = scored.first()
        val runnerUp = scored.getOrNull(1)
        Logger.info(
            TAG,
            "Auto renderer picked ${best.renderer.getRendererName()} for MC $mcVersion " +
                    "(score=${best.score}" +
                    (runnerUp?.let { ", runnerUp=${it.renderer.getRendererName()}:${it.score}" } ?: "") +
                    ", ${device.describe()})"
        )

        return RendererSelection(renderer = best.renderer, candidates = scored, skipped = skipped)
    }

    /**
     * 给**单个**渲染器打分（纯函数：不读存储、不碰系统 API，便于单测与复现）。
     *
     * 分项构成（详见文件顶部的常量表）：
     * 1. 基础定位分：MobileGlues 50 / Zink 35 / GL4ES 30 / LTW -2000 / 插件未知 10；
     * 2. 设备能力修正：
     *    - MobileGlues：GLES 已知且 < 3.2 → -1000（跑不起来）；GLES 3.2+ → +10；
     *    - Zink：无 Vulkan → -1000；Vulkan 1.1+ → +8；Vulkan 1.0（< 1.1）→ -15；
     *      低内存设备 → -15；
     *    - GL4ES：已知 GLES2 设备 → +10；低内存设备 → +8；MC < 1.17 → +15；
     * 3. 历史修正：成功次数 ×5（封顶 +15）；有效失败次数 ×14（封顶 -40，
     *    有过成功记录时减半）。失败次数已按 14 天窗口衰减，见 [RendererLaunchHistory.signalOf]。
     *
     * @param rendererIdentifier 渲染器唯一标识符
     * @param device 设备能力快照（未知值不会导致扣分）
     * @param legacyMcVersion 目标 MC 版本是否 < 1.17（GL4ES 主场）
     * @param history 该渲染器在本设备 / 本版本上的历史信号，没有记录时传 `null`
     */
    fun scoreOf(
        rendererIdentifier: String,
        device: DeviceCapabilities,
        legacyMcVersion: Boolean,
        history: RendererLaunchHistory.HistorySignal?,
    ): ScoreResult {
        var score = baseScoreOf(rendererIdentifier)
        val reasons = mutableListOf("base=$score")

        when (rendererIdentifier) {
            MOBILE_GLUES_UNIQUE_IDENTIFIER -> {
                if (!device.isGlEsAtLeast(3, 2)) {
                    score += PENALTY_DEVICE_UNSUPPORTED
                    reasons += "gles<3.2:$PENALTY_DEVICE_UNSUPPORTED"
                } else if (device.glEsVersionCode > 0) {
                    //版本未知（=0）时 isGlEsAtLeast 返回 true，但这里不给加成：未知不该被当成「确认达标」
                    score += BONUS_MOBILE_GLUES_GLES32
                    reasons += "gles>=3.2:+$BONUS_MOBILE_GLUES_GLES32"
                }
            }

            IRONIZED_ZINK_UNIQUE_IDENTIFIER -> {
                if (!device.supportsVulkan) {
                    //可能是真的没有 Vulkan，也可能是探测失败；两种情况都先当成「跑不了」，
                    //若它是唯一候选，最终仍会因为负分最高被选中，不会出现「没有渲染器」
                    score += PENALTY_DEVICE_UNSUPPORTED
                    reasons += "no-vulkan:$PENALTY_DEVICE_UNSUPPORTED"
                } else {
                    when {
                        !device.isVulkanApiKnown -> reasons += "vulkan-api=unknown:+0"
                        device.vulkanApiVersion >= VULKAN_VERSION_1_1 -> {
                            score += BONUS_ZINK_VULKAN_1_1
                            reasons += "vulkan>=1.1:+$BONUS_ZINK_VULKAN_1_1"
                        }
                        else -> {
                            score += PENALTY_ZINK_VULKAN_LEGACY
                            reasons += "vulkan<1.0:$PENALTY_ZINK_VULKAN_LEGACY"
                        }
                    }
                    if (device.isLowRamDevice) {
                        score += PENALTY_LOW_RAM_ZINK
                        reasons += "low-ram:$PENALTY_LOW_RAM_ZINK"
                    }
                }
            }

            GL4ESRenderer.getUniqueIdentifier() -> {
                if (!device.isGlEsAtLeast(3, 0)) {
                    score += BONUS_GL4ES_GLES2_DEVICE
                    reasons += "gles2-device:+$BONUS_GL4ES_GLES2_DEVICE"
                }
                if (device.isLowRamDevice) {
                    score += BONUS_LOW_RAM_GL4ES
                    reasons += "low-ram:+$BONUS_LOW_RAM_GL4ES"
                }
                if (legacyMcVersion) {
                    score += BONUS_GL4ES_LEGACY_MC
                    reasons += "mc<1.17:+$BONUS_GL4ES_LEGACY_MC"
                }
            }

            LTWRenderer.getUniqueIdentifier() -> {
                reasons += "experimental:$BASE_LTW (auto prefers anything else)"
            }

            else -> reasons += "plugin/unknown:+$BASE_UNKNOWN"
        }

        if (history != null) {
            val adjustment = historyAdjustmentOf(history)
            score += adjustment.delta
            reasons += "history(${history.describe()}):${signed(adjustment.delta)}"
        }

        return ScoreResult(score = score, reasons = reasons)
    }

    /**
     * 历史信号 → 分数修正。
     *
     * 失败扣分按 [RendererLaunchHistory.HistorySignal.effectiveFailureCount]（已按 14 天衰减）
     * 折算，并封顶 [MAX_FAILURE_PENALTY]；有成功记录时再减半 ——
     * 「崩过一次、后来一直能跑」的组合不会被历史一直压着。
     */
    private fun historyAdjustmentOf(history: RendererLaunchHistory.HistorySignal): HistoryAdjustment {
        val successBonus = (history.successCount * BONUS_PER_SUCCESS).coerceAtMost(MAX_SUCCESS_BONUS)
        val rawPenalty = (history.effectiveFailureCount * PENALTY_PER_FAILURE)
            .coerceAtMost(MAX_FAILURE_PENALTY)
        val penalty = if (history.successCount > 0) {
            rawPenalty * SUCCESS_HALVES_FAILURE_PENALTY
        } else {
            rawPenalty
        }.roundToInt()
        return HistoryAdjustment(delta = successBonus - penalty)
    }

    private data class HistoryAdjustment(val delta: Int)

    /** 基础分：渲染器自身定位，见文件顶部常量表 */
    private fun baseScoreOf(rendererIdentifier: String): Int = when (rendererIdentifier) {
        MOBILE_GLUES_UNIQUE_IDENTIFIER -> BASE_MOBILE_GLUES
        IRONIZED_ZINK_UNIQUE_IDENTIFIER -> BASE_IRONIZED_ZINK
        GL4ESRenderer.getUniqueIdentifier() -> BASE_GL4ES
        LTWRenderer.getUniqueIdentifier() -> BASE_LTW
        else -> BASE_UNKNOWN
    }

    /** 同分时的固定偏好排名；插件 / 未知渲染器排在所有内置渲染器之后 */
    private fun tieBreakRank(rendererIdentifier: String): Int {
        val index = PREFERENCE_TIE_BREAK.indexOf(rendererIdentifier)
        return if (index >= 0) index else PREFERENCE_TIE_BREAK.size
    }

    /** 日志里带符号的分数修正，例如 `+10` / `-14` */
    private fun signed(value: Int): String = if (value >= 0) "+$value" else value.toString()
}

/**
 * 单个渲染器的评分结果（[RendererSelector.scoreOf] 的返回值）。
 *
 * @param score 总分（越高越优先）
 * @param reasons 分项说明，直接写进日志
 */
data class ScoreResult(
    val score: Int,
    val reasons: List<String>,
)
