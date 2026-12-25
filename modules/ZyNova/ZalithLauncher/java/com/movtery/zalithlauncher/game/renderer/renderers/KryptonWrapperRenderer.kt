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

/**
 * Krypton Wrapper 0.4.5（NG-GL4ES）
 *
 * 兼容优先的 OpenGL 包装渲染器，ZalithLauncher2 / FoldCraftLauncher 的默认兜底。
 * 许可：MIT。随包仅 arm64-v8a 的未修改预编译 `libng_gl4es.so`
 * （取自 Krypton Wrapper 0.4.5 官方插件包）。
 * 环境变量与 FoldCraftLauncher 内置口径一致。
 */
object KryptonWrapperRenderer : RendererInterface {
    override fun isAvailableOnDevice(): Boolean =
        android.os.Build.SUPPORTED_ABIS.any { it.equals("arm64-v8a", ignoreCase = true) }

    override fun getRendererId(): String = "opengles3"

    override fun getUniqueIdentifier(): String = "7c4a91e2-3b6d-4f8a-9e1c-2d5a6b8c0f73"

    override fun getRendererName(): String =
        GlobalContext.getString(R.string.settings_renderer_krypton_name)

    override fun getRendererSummary(): String =
        GlobalContext.getString(R.string.settings_renderer_krypton_summary)

    override val minGlEsVersionCode: Int = (3 shl 16) or 0

    override fun getMaxMCVersion(): String = "26.3-snapshot-3"

    override fun getDisplayMaxMCVersion(): String = "26.2"

    override fun getRendererEnv(): Lazy<Map<String, String>> = lazy {
        linkedMapOf(
            "LIBGL_ES" to "3",
            "POJAV_RENDERER" to getRendererId(),
            "LIBGL_USE_MC_COLOR" to "1",
            "LIBGL_GL" to "31",
            "LIBGL_NORMALIZE" to "1",
            "POJAVEXEC_EGL" to "libEGL.so",
        ).apply {
            put("LIBGL_NOERROR", if (AllSettings.kryptonWrapperNoError.state) "1" else "0")
        }
    }

    override fun getDlopenLibrary(): Lazy<List<String>> = lazy { listOf(getRendererLibrary()) }

    override fun getRendererLibrary(): String = "libng_gl4es.so"
}
