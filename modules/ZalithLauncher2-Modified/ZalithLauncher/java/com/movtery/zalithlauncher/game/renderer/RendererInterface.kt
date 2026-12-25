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

/**
 * 启动器渲染器实现
 */
interface RendererInterface {
    /**
     * 获取渲染器的ID
     */
    fun getRendererId(): String

    /**
     * 获取渲染器的唯一标识ID
     */
    fun getUniqueIdentifier(): String

    /**
     * 当前设备上这个渲染器是否可用。
     *
     * 默认 `true`；**依赖特定 ABI 原生库的渲染器必须重写**。
     * 返回 `false` 时，[com.movtery.zalithlauncher.game.renderer.Renderers] 不会把它注册进列表，
     * 用户在设置里**根本看不到这个选项**——而不是选了之后启动才失败。
     */
    fun isAvailableOnDevice(): Boolean = true

    /**
     * 获取渲染器的名称
     */
    fun getRendererName(): String

    /**
     * 获取渲染器的描述
     */
    fun getRendererSummary(): String? = null

    /**
     * 获取渲染器最低兼容版本
     */
    fun getMinMCVersion(): String? = null

    /**
     * 获取渲染器最高兼容版本
     */
    fun getMaxMCVersion(): String? = null

    /**
     * 获取渲染器最低兼容版本的展示用版本号
     */
    fun getDisplayMinMCVersion(): String? = getMinMCVersion()

    /**
     * 获取渲染器最高兼容版本的展示用版本号
     */
    fun getDisplayMaxMCVersion(): String? = getMaxMCVersion()

    /**
     * 渲染器是否基于 Mesa（OSMesa 桥需要 LIB_MESA_NAME 定位 Mesa 库）
     * （同步上游 7d92a1562）
     */
    val mesaBased: Boolean get() = false

    /**
     * 渲染器是否依赖 Mesa zink 驱动，需要启动时注入驱动选择与桌面 GL 版本覆盖
     * （同步上游 7d92a1562）
     */
    val needsZinkDriverOverride: Boolean get() = false

    /**
     * 渲染器是否依赖设备 Vulkan（Zink / DirectVulkan 后端）。
     *
     * 启动前解析渲染器时与 Minecraft 版本兼容性一起做双门控：
     * 系统明确声明没有 Vulkan 硬件时，这类渲染器不会被自动选中，
     * 避免删「自动」后把跑不了的渲染器塞给用户、点启动就崩。
     * 插件渲染器默认 `false`（未知不拦人），走 Vulkan 的插件应自行声明。
     */
    val requiresVulkan: Boolean get() = false

    /**
     * 渲染器要求的最低 OpenGL ES 版本，编码同
     * `ConfigurationInfo.reqGlEsVersion`（major shl 16 | minor，
     * 例如 GLES 3.2 = `0x00030002`）；`0` 表示不要求 / 未知。
     * 设备声明的 GLES 版本低于此值时，启动前解析不会自动选中它。
     */
    val minGlEsVersionCode: Int get() = 0

    /**
     * 是否为实验性渲染器（LTW-Turbo / MobileGL）。
     *
     * 实验性渲染器只在「用户选的渲染器确定跑不了（已知必崩或设备能力不满足）、
     * 且没有非实验性候选」时才作为最后兜底被自动选中，
     * 不会抢在稳定渲染器前面。
     */
    val isExperimental: Boolean get() = false

    /**
     * 获取渲染器的环境变量
     */
    fun getRendererEnv(): Lazy<Map<String, String>>

    /**
     * 获取需要dlopen的库
     */
    fun getDlopenLibrary(): Lazy<List<String>>

    /**
     * 获取渲染器的库
     */
    fun getRendererLibrary(): String

    /**
     * 获取EGL名称
     */
    fun getRendererEGL(): String? = null
}