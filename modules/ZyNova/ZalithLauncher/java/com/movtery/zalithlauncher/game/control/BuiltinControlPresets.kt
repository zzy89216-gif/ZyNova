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

package com.movtery.zalithlauncher.game.control

/**
 * 内置按键布局预设（手机横屏、拇指活动区排布，创作者 zzy）。
 *
 * 播种规则（纯逻辑，单测覆盖）：
 * - 新用户（布局目录为空）：只播种这 4 个预设，默认选中生存均衡，
 *   旧的内置默认布局不再随包提供，新用户不会看到它。
 * - 老用户（目录里已有布局，包括旧默认布局和自定义/导入布局）：
 *   已有文件一个不删、不覆盖、当前选中不强制切走，只把缺失的
 *   4 个预设补进去，让用户自己选。播种只做一次（版本号标记），
 *   之后用户删掉某个预设不会被重新塞回来；用户改过的同名预设
 *   文件已存在，也不会被覆盖。
 * - 选中记录指向不存在的文件时回退到生存均衡（没有则退到第一个
 *   可用布局），不会选到不存在的布局，也不会崩。
 */
object BuiltinControlPresets {

    /** 播种版本号：将来新增内置预设时递增，老用户会再补一轮缺失的。 */
    const val SEED_VERSION = 1

    data class Preset(
        /** APK assets 内的路径 */
        val assetPath: String,
        /** 播种到用户布局目录后的文件名（固定名，靠它识别是否已播种） */
        val fileName: String
    )

    val presets: List<Preset> = listOf(
        Preset("control_layouts/zynova_survival_balanced.json", "zynova_survival_balanced.json"),
        Preset("control_layouts/zynova_pvp_quick.json", "zynova_pvp_quick.json"),
        Preset("control_layouts/zynova_building.json", "zynova_building.json"),
        Preset("control_layouts/zynova_left_handed.json", "zynova_left_handed.json")
    )

    /** 新用户默认选中的预设：生存均衡。 */
    val defaultPreset: Preset = presets.first()

    data class SeedPlan(
        /** 需要从 assets 拷贝到布局目录的预设（已存在的一律不在内） */
        val toCopy: List<Preset>,
        /** 需要写入选中设置的文件名；null 表示保持现有选中不变 */
        val selectFileName: String?
    )

    /**
     * @param existingFileNames 布局目录里已有的 .json 文件名
     * @param seededVersion 已记录的播种版本号（0 表示从未播种）
     * @param selectedFileName 当前选中设置里存的文件名（空表示未选）
     */
    fun plan(
        existingFileNames: Set<String>,
        seededVersion: Int,
        selectedFileName: String
    ): SeedPlan {
        val isFreshInstall = existingFileNames.isEmpty()
        val missing = presets.filter { it.fileName !in existingFileNames }
        val toCopy = when {
            // 新用户，或用户把布局全删了：播种全部预设，保证进游戏有布局可用
            isFreshInstall -> missing
            // 老用户首次升级到带预设的版本：只补缺失的，已有文件不动
            seededVersion < SEED_VERSION -> missing
            // 已播种过：尊重用户删除，不再塞回
            else -> emptyList()
        }
        val availableAfterCopy = existingFileNames + toCopy.map { it.fileName }
        val selectFileName = when {
            isFreshInstall -> defaultPreset.fileName
            // 老用户选中还有效（旧默认/自定义/预设都算）：不强制切走
            selectedFileName.isNotBlank() && selectedFileName in availableAfterCopy -> null
            // 选中记录失效：回退生存均衡
            defaultPreset.fileName in availableAfterCopy -> defaultPreset.fileName
            else -> null
        }
        return SeedPlan(toCopy = toCopy, selectFileName = selectFileName)
    }

    /**
     * 在可用布局里挑当前选中：选中有效就用它；失效时优先生存均衡；
     * 再没有就用列表第一个；一个都没有返回 null。
     *
     * @param supportedFileNamesInOrder 可用（版本支持）布局文件名，按展示顺序
     */
    fun chooseSelected(
        selectedFileName: String,
        supportedFileNamesInOrder: List<String>
    ): String? = when {
        selectedFileName in supportedFileNamesInOrder -> selectedFileName
        defaultPreset.fileName in supportedFileNamesInOrder -> defaultPreset.fileName
        else -> supportedFileNamesInOrder.firstOrNull()
    }
}
