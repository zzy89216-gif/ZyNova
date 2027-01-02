/*
 * Provenance: ZyNova （原创新增）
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

package com.movtery.zalithlauncher.game.crash

import com.movtery.zalithlauncher.game.renderer.DeviceCapabilities
import com.movtery.zalithlauncher.game.renderer.RendererSelection
import java.util.Base64

/**
 * 崩溃后「换一个渲染器重试」的纯逻辑：分类、选下一个、限次、防重复。
 *
 * 这里不读系统 API、不写文件、不改用户设置，因此可单测：
 * - 候选与设备能力由调用方传入（与启动前 [RendererSelection] 同一套双门控）；
 * - 重试状态的落盘在 [RendererRetryStore]，本文件只负责编解码与判定；
 * - 选中的渲染器只作为**一次性覆盖**用于下一次启动该实例，
 *   绝不写回实例 / 全局渲染器设置（理由见 [RendererRetryStore]）。
 */

/** 崩溃与渲染器的关系判定，决定崩溃页要不要出现换渲染器重试入口。 */
enum class CrashRendererRelation {
    /** 日志明确指向图形 / 渲染器初始化失败。 */
    RENDERER_RELATED,

    /**
     * 未知图形崩溃：原生信号退出，或日志带图形栈痕迹但没有明确原因。
     * 这类崩溃常见于 GPU 驱动 / 渲染器，但不保证换渲染器能解决，文案须明说「可能」。
     */
    UNKNOWN_GRAPHICS,

    /** 明确的非渲染器崩溃（缺前置、内存、Java 版本等），换渲染器只会误导，不提供入口。 */
    NON_RENDERER,

    /** 原因不明且没有图形痕迹，不提供入口，先看诊断包 / 日志。 */
    UNKNOWN,
}

/**
 * 一次崩溃重试链的状态（同实例）。
 *
 * @param instanceName 实例名（版本文件夹名）
 * @param pendingRendererId 已排队、尚未真正启动过的一次性覆盖渲染器；null = 没有待生效的覆盖
 * @param triedRendererIds 已经真正启动过并崩溃的渲染器（按尝试顺序，含最初崩的那个）
 * @param updatedAtMillis 状态最后更新时间，用于过期清理，避免几天后突然套用旧覆盖
 */
data class RendererRetryState(
    val instanceName: String,
    val pendingRendererId: String? = null,
    val triedRendererIds: List<String> = emptyList(),
    val updatedAtMillis: Long = 0L,
)

object CrashRendererFallback {

    /** 同实例最多自动重试的渲染器个数（不含最初崩溃的那次启动）。 */
    const val MAX_RETRIES = 2

    /** 待生效的一次性覆盖有效期：超过后不再套用，避免旧状态在不相关的一次启动里生效。 */
    const val PENDING_TTL_MILLIS = 24L * 60 * 60 * 1000

    /**
     * 一局游戏正常跑满这个时长后才崩溃，不再算同一条重试链：
     * 已经证明该渲染器能进游戏，链上旧记录不该挡住新的重试机会。
     */
    const val LONG_SESSION_MILLIS = 10L * 60 * 1000

    private val graphicsHints = Regex(
        """(GLFW|EGL|OpenGL|Vulkan|libGL|libEGL|mesa|gl4es|mobileglues|zink|krypton|""" +
            """SIGSEGV|SIGABRT|native crash|gpu driver|graphics driver)""",
        RegexOption.IGNORE_CASE
    )

    /**
     * 按崩溃分析结论分类。
     *
     * 优先级：明确的非渲染器原因（缺前置 / 内存 / Java 等）一律压过渲染器提示——
     * 日志里同时出现图形报错时，多半是连带现象，先让用户修明确原因；
     * 其次是明确的渲染器失败；再其次是原生信号 / 图形痕迹的未知图形崩溃。
     */
    fun classify(
        findings: List<CrashFinding>,
        isSignal: Boolean,
        logText: String,
    ): CrashRendererRelation {
        if (findings.any { it.kind == CrashFindingKind.NON_RENDERER }) {
            return CrashRendererRelation.NON_RENDERER
        }
        if (findings.any { it.kind == CrashFindingKind.RENDERER }) {
            return CrashRendererRelation.RENDERER_RELATED
        }
        if (isSignal) return CrashRendererRelation.UNKNOWN_GRAPHICS
        if (graphicsHints.containsMatchIn(logText)) {
            return CrashRendererRelation.UNKNOWN_GRAPHICS
        }
        return CrashRendererRelation.UNKNOWN
    }

    fun shouldOfferRetry(relation: CrashRendererRelation): Boolean =
        relation == CrashRendererRelation.RENDERER_RELATED ||
            relation == CrashRendererRelation.UNKNOWN_GRAPHICS

    /**
     * 本次崩溃实际生效的「已试」列表。
     *
     * 状态属于别的实例、当前渲染器不在链上、或这一局跑了很久才崩，
     * 都按新链处理（只含本次崩溃的渲染器），不让旧记录误伤。
     */
    fun effectiveTried(
        state: RendererRetryState?,
        instanceName: String?,
        currentRendererId: String?,
        sessionMillis: Long?,
    ): List<String> {
        val current = currentRendererId?.takeIf { it.isNotBlank() } ?: return emptyList()
        if (state == null || instanceName.isNullOrBlank() || state.instanceName != instanceName) {
            return listOf(current)
        }
        if (sessionMillis != null && sessionMillis >= LONG_SESSION_MILLIS) {
            return listOf(current)
        }
        val tried = state.triedRendererIds.filter { it.isNotBlank() }.distinct()
        return if (current in tried) tried else tried + current
    }

    /** 已用掉的重试次数：链上除最初那次启动外，每多一个渲染器算一次重试。 */
    fun retriesUsed(triedRendererIds: List<String>): Int =
        (triedRendererIds.filter { it.isNotBlank() }.distinct().size - 1).coerceAtLeast(0)

    fun hasRetryLeft(triedRendererIds: List<String>): Boolean =
        retriesUsed(triedRendererIds) < MAX_RETRIES

    /**
     * 按既有回退顺序选下一个没试过的渲染器。
     *
     * 顺序与启动前解析一致：[fallbackOrder]（Krypton Wrapper → Ironized Zink →
     * GL4ES → MobileGlues）→ 其它非实验性候选（插件渲染器）→ 实验性候选最后兜底。
     * 全程过版本 + 设备双门控（[RendererSelection.isCompatible]），
     * 已试过的一律跳过；重试次数用完或没有可用候选时返回 null。
     */
    fun nextRenderer(
        candidates: List<RendererSelection.Candidate>,
        fallbackOrder: List<String>,
        triedRendererIds: List<String>,
        mcVersion: String?,
        capabilities: DeviceCapabilities,
    ): RendererSelection.Candidate? {
        val tried = triedRendererIds.filter { it.isNotBlank() }.toSet()
        if (tried.isEmpty() || !hasRetryLeft(triedRendererIds)) return null

        val usable = candidates.filter { candidate ->
            val id = candidate.identifier
            !id.isNullOrBlank() && id !in tried &&
                RendererSelection.isCompatible(candidate, mcVersion, capabilities)
        }
        if (usable.isEmpty()) return null

        for (identifier in fallbackOrder) {
            usable.firstOrNull { !it.isExperimental && it.identifier == identifier }
                ?.let { return it }
        }
        usable.firstOrNull { !it.isExperimental }?.let { return it }
        return usable.firstOrNull()
    }

    /** 待生效覆盖是否还有效：同实例、未过期、标识符非空。 */
    fun pendingOverride(
        state: RendererRetryState?,
        instanceName: String,
        nowMillis: Long,
    ): String? {
        if (state == null || state.instanceName != instanceName) return null
        val pending = state.pendingRendererId?.takeIf { it.isNotBlank() } ?: return null
        if (nowMillis - state.updatedAtMillis > PENDING_TTL_MILLIS) return null
        return pending
    }

    /**
     * 状态编解码：逐行 `key=base64url(value)`，实例名含空格 / 中文 / 特殊字符也不怕，
     * 不引入 JSON 依赖；解析失败一律返回 null（按没有状态处理，绝不崩启动链路）。
     */
    fun encode(state: RendererRetryState): String {
        fun enc(value: String): String =
            Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.toByteArray(Charsets.UTF_8))
        return buildString {
            appendLine("v=1")
            appendLine("instance=${enc(state.instanceName)}")
            appendLine("pending=${enc(state.pendingRendererId.orEmpty())}")
            appendLine("updatedAt=${state.updatedAtMillis}")
            state.triedRendererIds.forEach { appendLine("tried=${enc(it)}") }
        }
    }

    fun decode(text: String): RendererRetryState? {
        fun dec(value: String): String? = runCatching {
            String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
        }.getOrNull()

        var instance: String? = null
        var pending: String? = null
        var updatedAt = 0L
        val tried = mutableListOf<String>()
        for (line in text.lineSequence()) {
            val key = line.substringBefore('=', "")
            val value = line.substringAfter('=', "")
            when (key) {
                "instance" -> instance = dec(value)
                "pending" -> pending = dec(value)?.takeIf { it.isNotBlank() }
                "updatedAt" -> updatedAt = value.toLongOrNull() ?: 0L
                "tried" -> dec(value)?.takeIf { it.isNotBlank() }?.let { tried += it }
            }
        }
        val name = instance?.takeIf { it.isNotBlank() } ?: return null
        return RendererRetryState(
            instanceName = name,
            pendingRendererId = pending,
            triedRendererIds = tried.distinct(),
            updatedAtMillis = updatedAt,
        )
    }
}
