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

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.utils.logging.Logger

private const val TAG = "AutoRenderer"

/**
 * 「自动」渲染器选项。
 *
 * 它**不是**一个真正的渲染器 —— 不会创建 GL 上下文，也不会被 `setCurrentRenderer()` 采用。
 * 它只是渲染器列表里的一个**选择**：选了它就表示「每次启动自己挑一个最合适的」。
 * 真正做事的是 [Renderers.resolveIdentifier]，本对象只负责在设置界面里显示与转交选择。
 *
 * 为什么需要它：内置渲染器的**版本覆盖范围**和**设备要求**都不同
 * （MobileGlues 要求 GLES 3.2+ 且只支持 1.17+；GL4ES 只到 1.21.4；
 * Ironized Zink 不限版本但必须有 Vulkan）。若只能手动指定一个，
 * 「默认值」必然对一部分设备 / 版本是错的 —— 用户什么都没做错，
 * 却要每次启动先吃一次「渲染器可能不兼容」的警告，或者直接黑屏。
 * 自动模式把这个选择交给启动器。
 *
 * ## 选择方式（取代旧的固定偏好列表穷举）
 *
 * 实际打分在 [RendererSelector] 里：对 [Renderers.getRenderers] 的每个版本兼容候选
 * 算一个可解释的分数（渲染器定位 + 设备能力 + 真实启动历史），取最高分；
 * 打分常量与阈值写在 [RendererSelector] 文件顶部的常量表里。
 *
 * 真实启动结果（正常退出 / 崩溃）由 `GameLauncher` 的退出回调记进
 * [RendererLaunchHistory]，下一次自动选择时作为加减分参考 —— 屡次失败的组合会被
 * 自动避开，**但不会写回用户的渲染器设置**，也不会因为单次崩溃就永久拉黑。
 */
object AutoRenderer : RendererInterface {
    /** 存进用户配置的标识符。改动会让老用户的选择失效，**不要改** */
    const val IDENTIFIER = "auto"

    /**
     * 按「版本兼容 → 设备能力评分 → 启动历史」挑一个渲染器。
     *
     * 语义与旧实现保持一致：返回 `null` 表示渲染器列表为空、或没有任何渲染器在
     * 版本上兼容（真正兜底由 [Renderers.resolveIdentifier] 负责，它会退回列表首个真实渲染器）。
     *
     * 为什么这里还要有一层兜底：评分过程依赖设备探测（GLES / Vulkan / 内存），
     * 虽然 [RendererDeviceProfile] 里每个探测都套了 runCatching，但不能假设它永远不抛；
     * 一旦打分链路整体失败，至少要退回「版本兼容的第一个」，
     * **不能因为一次探测失败就让玩家没有渲染器可用**。
     */
    fun pick(mcVersion: String?): RendererInterface? {
        val selection = runCatching { RendererSelector.select(mcVersion) }
            .onFailure {
                Logger.warning(TAG, "Auto selection failed unexpectedly, falling back to a version-compatible renderer", it)
            }
            .getOrNull()

        //选择器成功跑完：结果（包括「没有版本兼容的渲染器」= null）就是最终答案
        if (selection != null) return selection.renderer

        //评分链路本身抛异常：退回「版本兼容的第一个」，并记录警告
        val available = Renderers.getRenderers()
        val fallback = available.firstOrNull { renderer ->
            runCatching { Renderers.isCompatible(renderer, mcVersion) }.getOrDefault(false)
        }
        if (fallback != null) {
            Logger.warning(
                TAG,
                "Auto: falling back to ${fallback.getRendererName()} for MC $mcVersion " +
                        "(${RendererDeviceProfile.describe()})"
            )
        } else {
            Logger.warning(
                TAG,
                "Auto: no renderer compatible with MC $mcVersion " +
                        "(${available.joinToString { it.getRendererName() }})"
            )
        }
        return fallback
    }

    override fun getRendererId(): String = IDENTIFIER

    override fun getUniqueIdentifier(): String = IDENTIFIER

    override fun getRendererName(): String =
        GlobalContext.getString(R.string.settings_renderer_auto_title)

    override fun getRendererSummary(): String =
        GlobalContext.getString(R.string.settings_renderer_auto_summary)

    /**
     * 刻意**不**覆写 `getMinMCVersion()` / `getMaxMCVersion()`：
     * 「自动」对所有版本都成立，如果声明了区间，渲染器列表里会显示一个
     * 对自动模式毫无意义的「>= x」，也会被启动路径的兼容性检查误判。
     */

    /** 自动模式从不直接启动，下面的实现只是为了满足接口 */
    override fun getRendererEnv(): Lazy<Map<String, String>> = lazy { emptyMap() }

    override fun getDlopenLibrary(): Lazy<List<String>> = lazy { emptyList() }

    override fun getRendererLibrary(): String = ""
}
