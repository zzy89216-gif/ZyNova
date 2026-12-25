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

package com.movtery.zalithlauncher.game.plugin.driver

import com.movtery.zalithlauncher.game.plugin.ApkPlugin
import com.movtery.zalithlauncher.game.plugin.Plugin

/** 内置 Turnip 的驱动库文件名 */
const val DEFAULT_DRIVER_LIB = "libvulkan_freedreno.so"

/**
 * 驱动适配的 GPU 家族，原生侧据此门控自定义驱动加载
 * （同步上游 d15fbaaca：支持 PanVK 等自定义 Vulkan 驱动插件）
 */
enum class DriverGpu(val id: String) {
    ADRENO("adreno"),
    MALI("mali"),
    ANY("any");

    companion object {
        /** 插件未声明或声明了无法识别的家族时按 Adreno 处理 */
        fun fromMeta(value: String?): DriverGpu {
            val id = value?.trim()?.lowercase()
            return entries.find { it.id == id } ?: ADRENO
        }
    }
}

class Driver(
    val id: String,
    appName: String,
    appVersion: String,
    val name: String,
    val summary: String? = null,
    val path: String,
    val isLauncher: Boolean,
    /** 驱动库文件名（插件 meta-data `driver_lib`，未声明时为内置 Turnip 库） */
    val lib: String = DEFAULT_DRIVER_LIB,
    /** 适配的 GPU 家族（插件 meta-data `driver_gpu`），与设备不匹配时原生侧回落到系统驱动 */
    val gpu: DriverGpu = DriverGpu.ADRENO,
): ApkPlugin(
    packageName = id,
    appName = appName,
    appVersion = appVersion
), Plugin {
    override fun getIdentifier(): String = id
    override fun getNativeLibPath(): String = path
}
