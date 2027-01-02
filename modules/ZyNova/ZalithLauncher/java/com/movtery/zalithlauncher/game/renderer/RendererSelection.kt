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

package com.movtery.zalithlauncher.game.renderer

import com.movtery.zalithlauncher.game.version.installed.utils.isBiggerVer
import com.movtery.zalithlauncher.game.version.installed.utils.isLowerVer

/**
 * 启动前渲染器解析的纯逻辑：**Minecraft 版本兼容 + 设备能力双门控**。
 *
 * 背景：删除「自动」渲染器后，旧配置无条件迁移为 MobileGlues，
 * 回退只看 Minecraft 版本、不看设备能力——MobileGlues 在
 * Minecraft ≥ 26.3 已知必崩、低于 1.17 不支持、且需要 GLES 3.2+；
 * Ironized Zink 需要 Vulkan。任何一层没拦住，表现都是点启动就崩。
 *
 * 这里只做判定与挑选，不读系统 API、不写用户设置：
 * 设备能力由 [RendererDeviceProfile] 探测后以 [DeviceCapabilities] 传入，
 * 因此本文件可单测。挑选结果只决定本次启动实际用哪个渲染器。
 */
object RendererSelection {

    /** 一个候选渲染器的判定所需信息（标识符可能为 null：插件异常时按不可用处理） */
    data class Candidate(
        val identifier: String?,
        val minMCVersion: String? = null,
        val maxMCVersion: String? = null,
        val requiresVulkan: Boolean = false,
        val minGlEsVersionCode: Int = 0,
        val isExperimental: Boolean = false,
        /** 显示名与渲染器 id：插件版渲染器靠它们识别已知必崩名单（议题 #167） */
        val name: String? = null,
        val rendererId: String? = null,
    )

    /**
     * 版本层兼容：声明的 min/max 区间内，且不在 [RendererCompatibility]
     * 的「已知启动即崩」名单里。Minecraft 版本未知时版本层不拦人
     * （设备层仍会拦），避免版本信息缺失时无渲染器可选。
     */
    fun isVersionCompatible(candidate: Candidate, mcVersion: String?): Boolean {
        val normalized = RendererCompatibility.normalizeMcVersion(mcVersion) ?: return true
        val min = candidate.minMCVersion?.takeIf { it.isNotBlank() }
        if (min != null && normalized.isLowerVer(min)) return false
        val max = candidate.maxMCVersion?.takeIf { it.isNotBlank() }
        if (max != null && normalized.isBiggerVer(max)) return false
        return !RendererCompatibility.isKnownToCrash(
            candidate.identifier, normalized, candidate.name, candidate.rendererId
        )
    }

    /**
     * 设备层兼容：需要 Vulkan 而系统明确声明没有、或 GLES 版本明确低于要求时
     * 判定跑不了；探测未知（[DeviceCapabilities] 的未知约定）不拦人。
     */
    fun isDeviceCompatible(candidate: Candidate, capabilities: DeviceCapabilities): Boolean {
        if (candidate.requiresVulkan && capabilities.supportsVulkan == false) return false
        return capabilities.isGlEsAtLeast(candidate.minGlEsVersionCode)
    }

    fun isCompatible(
        candidate: Candidate,
        mcVersion: String?,
        capabilities: DeviceCapabilities,
    ): Boolean = isVersionCompatible(candidate, mcVersion) &&
            isDeviceCompatible(candidate, capabilities)

    /**
     * 挑选本次启动实际使用的渲染器标识符。
     *
     * 顺序：
     * 1. 用户选的（[preferredIdentifier]）版本 + 设备都兼容就用它；
     * 2. 否则按 [fallbackOrder]（Krypton Wrapper → Ironized Zink → GL4ES →
     *    MobileGlues，由调用方传入）挑第一个双兼容的非实验性渲染器；
     * 3. 再挑列表里其它双兼容的非实验性渲染器（插件渲染器）；
     * 4. 仍没有时，只有当用户选的**确定跑不了**（已知必崩或设备能力不满足）
     *    或根本没有明确选择（旧「自动」/空值迁移）时，才用实验性渲染器兜底——
     *    确定崩溃与实验性之间选后者；仅仅是声明区间外（可能还能跑）时
     *    保留用户选择，交给启动前警告弹窗让用户决定；
     * 5. 都不满足时保留原值（可能为 null，调用方再做最后兜底），
     *    不静默换成一个同样跑不了的渲染器。
     *
     * 标识符比较一律空安全：配置里读出的值、插件返回的标识符都可能为 null，
     * 绝不能在这里 `.equals` 空指针（真机崩溃堆栈正是这一类）。
     */
    fun pick(
        preferredIdentifier: String?,
        mcVersion: String?,
        candidates: List<Candidate>,
        capabilities: DeviceCapabilities,
        fallbackOrder: List<String>,
        preferredIsMigratedDefault: Boolean = false,
    ): String? {
        val usable = candidates.filter { !it.identifier.isNullOrBlank() }
        if (usable.isEmpty()) return preferredIdentifier?.takeIf { it.isNotBlank() }

        val preferred = usable.firstOrNull { candidate ->
            candidate.identifier.equals(preferredIdentifier)
        }
        if (preferred != null && isCompatible(preferred, mcVersion, capabilities)) {
            return preferred.identifier
        }

        val compatible = usable.filter { isCompatible(it, mcVersion, capabilities) }

        //第 2 层：按既定回退顺序挑非实验性候选
        for (identifier in fallbackOrder) {
            val candidate = compatible.firstOrNull {
                !it.isExperimental && it.identifier.equals(identifier)
            }
            if (candidate != null) return candidate.identifier
        }
        //第 3 层：其它非实验性候选（插件渲染器）
        compatible.firstOrNull { !it.isExperimental }?.let { return it.identifier }

        //第 4 层：实验性兜底（条件见上方文档）
        val preferredDefinitelyBroken = preferredIsMigratedDefault || preferred == null ||
                RendererCompatibility.isKnownToCrash(
                    preferred.identifier, mcVersion, preferred.name, preferred.rendererId
                ) ||
                !isDeviceCompatible(preferred, capabilities)
        if (preferredDefinitelyBroken) {
            compatible.firstOrNull { it.isExperimental }?.let { return it.identifier }
        }

        return preferredIdentifier?.takeIf { it.isNotBlank() }
            ?: compatible.firstOrNull()?.identifier
            ?: usable.firstOrNull()?.identifier
    }
}
