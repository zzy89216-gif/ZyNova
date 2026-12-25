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

package com.movtery.zalithlauncher.game.renderer.renderers

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.game.renderer.RendererInterface
import com.movtery.zalithlauncher.setting.AllSettings
import java.io.File

/**
 * MobileGL（实验性）
 *
 * OpenGL 4.6 渲染器，Vulkan / OpenGL ES 双后端，与 MobileGlues 并存、不替代。
 * 许可：LGPL-3.0。随包仅 arm64-v8a 预编译库（社区打包 tfgh6/MobileGL-Android-Plugin
 * v26.0.28，MobileGL 核心 26.12-dev）：`libRendererProxy.so` 为分发入口，
 * 运行时按 /sdcard/MobileGL/runtime.conf 加载 `libMobileGL.so` 或 SimpleFPEWrapper。
 * 无官方正式版与兼容承诺，仅建议愿意承担崩溃风险的用户手动选择。
 */
object MobileGLRenderer : RendererInterface {
    override fun isAvailableOnDevice(): Boolean =
        android.os.Build.SUPPORTED_ABIS.any { it.equals("arm64-v8a", ignoreCase = true) }

    override val isExperimental: Boolean = true

    /** 默认 DirectVulkan 后端：设备没有 Vulkan 时启动前解析不会自动选中它 */
    override val requiresVulkan: Boolean = true

    override fun getRendererId(): String = "opengles3"

    override fun getUniqueIdentifier(): String = "9d2e5b84-6a7c-4d3f-8b1e-5c9a0d2f6e48"

    override fun getRendererName(): String =
        GlobalContext.getString(R.string.settings_renderer_mobilegl_name)

    override fun getRendererSummary(): String =
        GlobalContext.getString(R.string.settings_renderer_mobilegl_summary)

    override fun getRendererEnv(): Lazy<Map<String, String>> = lazy {
        //分发入口 libRendererProxy.so 按 /sdcard/MobileGL/runtime.conf 决定加载模式
        runCatching {
            val dir = File("/sdcard/MobileGL").apply { mkdirs() }
            File(dir, "runtime.conf").writeText(
                if (AllSettings.mobileGlSfpewMode.state) "RENDERER_MODE=sfpew\n"
                else "RENDERER_MODE=direct\n"
            )
        }
        linkedMapOf(
            "LIBGL_ES" to "3",
            "POJAV_RENDERER" to getRendererId(),
            "POJAVEXEC_EGL" to getRendererLibrary(),
            "LIBGL_EGL" to getRendererLibrary(),
            "MOBILEGL_BACKEND_TYPE" to "DirectVulkan",
        ).apply {
            if (AllSettings.mobileGlSfpewMode.state) put("SFPEW_EGL", "libMobileGL.so")
        }
    }

    override fun getDlopenLibrary(): Lazy<List<String>> = lazy { listOf(getRendererLibrary()) }

    override fun getRendererLibrary(): String = "libRendererProxy.so"

    override fun getRendererEGL(): String = getRendererLibrary()
}
