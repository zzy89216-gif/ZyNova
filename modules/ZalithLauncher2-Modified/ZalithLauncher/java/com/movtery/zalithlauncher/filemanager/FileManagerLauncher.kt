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

package com.movtery.zalithlauncher.filemanager

import android.content.Context
import android.content.Intent
import com.movtery.zalithlauncher.filemanager.ui.FileManagerActivity

/**
 * 文件管理器启动接口
 */
object FileManagerLauncher {
    /**
     * “可访问范围目录”绝对路径
     */
    const val EXTRA_ROOT_PATH = "fm.extra.ROOT_PATH"
    /**
     * “当前访问目录”，需位于“可访问范围目录”之下
     */
    const val EXTRA_CURRENT_PATH = "fm.extra.CURRENT_PATH"
    /**
     * 日志根目录
     */
    const val EXTRA_LOGS_DIR = "fm.extra.LOGS_DIR"

    /**
     * 启动文件管理器
     * @param rootPath “可访问范围目录”绝对路径
     * @param currentPath “当前访问目录”，非法时回退根目录
     * @param logsDir 日志根目录
     */
    fun launch(
        context: Context,
        rootPath: String,
        currentPath: String? = null,
        logsDir: String? = null
    ) {
        require(rootPath.isNotBlank()) { "rootPath must not be blank" }

        val intent = Intent(context, FileManagerActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(EXTRA_ROOT_PATH, rootPath)
            currentPath?.let { putExtra(EXTRA_CURRENT_PATH, it) }
            logsDir?.let { putExtra(EXTRA_LOGS_DIR, it) }
        }
        context.startActivity(intent)
    }
}