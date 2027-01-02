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
 * 内置按键布局预设（手机横屏、拇指活动区排布，创作者 zzy），共 9 个：
 * 生存均衡（新用户默认）、PVP 快捷、建筑建造、左手模式、大型整合包、
 * 模组探索、红石工程、疾跑探索、全键位。所有预设摇杆都加大
 * （屏高 33%–35%）。
 *
 * 播种规则（纯逻辑，单测覆盖）：
 * - 新用户（布局目录为空）：播种全部 9 个预设，默认选中生存均衡，
 *   旧的内置默认布局不再随包提供，新用户不会看到它。
 * - 老用户（目录里已有布局，包括旧默认布局和自定义/导入布局）：
 *   已有文件一个不删、不覆盖、当前选中不强制切走，只把他还没见过
 *   的那批预设补进去（按每个预设的引入播种版本判断），让用户自己选。
 * - 删掉不塞回：用户删掉某个预设后，后续升级只补引入版本比他已
 *   播种版本更新的预设，已删的旧预设不会被重新塞回来；用户改过的
 *   同名预设文件已存在，也不会被覆盖。
 * - 未改过的旧预设自动刷新：旧预设内容更新（如摇杆加大）时，只刷新
 *   内容与上一版随包文件逐字节一致的预设（哈希比对）；用户改过哪怕
 *   一点就视为自己的布局，永不覆盖。
 * - 选中记录指向不存在的文件时回退到生存均衡（没有则退到第一个
 *   可用布局），不会选到不存在的布局，也不会崩。
 */
object BuiltinControlPresets {

    /** 播种版本号：新增内置预设或刷新未改旧预设时递增。 */
    const val SEED_VERSION = 2

    data class Preset(
        /** APK assets 内的路径 */
        val assetPath: String,
        /** 播种到用户布局目录后的文件名（固定名，靠它识别是否已播种） */
        val fileName: String,
        /** 该预设首次引入的播种版本；只补给已播种版本比它旧的用户 */
        val introducedInSeedVersion: Int,
        /**
         * 上一版随包文件的 SHA-256（小写十六进制）；用户文件与它逐字节
         * 一致才算未改过、可以自动刷新到新版内容。空表示无上一版。
         */
        val previousContentSha256: String = ""
    )

    val presets: List<Preset> = listOf(
        Preset(
            "control_layouts/zynova_survival_balanced.json", "zynova_survival_balanced.json", 1,
            "a1f07290f984b2f182b718e84f935c8b32e20728fe7468e55ab84c3fa2119f73"
        ),
        Preset(
            "control_layouts/zynova_pvp_quick.json", "zynova_pvp_quick.json", 1,
            "5daf3fca75c1ef3a1175bab1cab8445c444829615f0b33005a5bb79dd22c7cc7"
        ),
        Preset(
            "control_layouts/zynova_building.json", "zynova_building.json", 1,
            "6f2538da5a33acb1c876422cc96f5e2e3d3fea7addb4c2f5eeca908f49895dc2"
        ),
        Preset(
            "control_layouts/zynova_left_handed.json", "zynova_left_handed.json", 1,
            "17703066f9432e31722c9d1a1b83828082261f2072fbb23e8d52a1310b7309ad"
        ),
        Preset("control_layouts/zynova_large_modpack.json", "zynova_large_modpack.json", 2),
        Preset("control_layouts/zynova_mod_explore.json", "zynova_mod_explore.json", 2),
        Preset("control_layouts/zynova_redstone.json", "zynova_redstone.json", 2),
        Preset("control_layouts/zynova_sprint_explore.json", "zynova_sprint_explore.json", 2),
        Preset("control_layouts/zynova_full_keys.json", "zynova_full_keys.json", 2)
    )

    /** 新用户默认选中的预设：生存均衡。 */
    val defaultPreset: Preset = presets.first()

    data class SeedPlan(
        /** 需要从 assets 拷贝到布局目录的预设（已存在的一律不在内） */
        val toCopy: List<Preset>,
        /** 需要用新版随包内容覆盖的未改旧预设（改过的永不在内） */
        val toRefresh: List<Preset>,
        /** 需要写入选中设置的文件名；null 表示保持现有选中不变 */
        val selectFileName: String?
    )

    /**
     * @param existingFileNames 布局目录里已有的 .json 文件名
     * @param seededVersion 已记录的播种版本号（0 表示从未播种）
     * @param selectedFileName 当前选中设置里存的文件名（空表示未选）
     * @param existingPresetSha256 已有预设文件的内容哈希（文件名 -> SHA-256），
     *   只用来判断旧预设是否未改过；没有哈希就不刷新
     */
    fun plan(
        existingFileNames: Set<String>,
        seededVersion: Int,
        selectedFileName: String,
        existingPresetSha256: Map<String, String> = emptyMap()
    ): SeedPlan {
        val isFreshInstall = existingFileNames.isEmpty()
        val toCopy = when {
            // 新用户，或用户把布局全删了：播种全部预设，保证进游戏有布局可用
            isFreshInstall -> presets.filter { it.fileName !in existingFileNames }
            // 老用户升级：只补引入版本比已播种版本更新的预设，
            // 之前删掉的旧预设（引入版本不更新）不会被塞回来
            seededVersion < SEED_VERSION -> presets.filter {
                it.fileName !in existingFileNames && it.introducedInSeedVersion > seededVersion
            }
            // 已播种到最新：尊重用户删除，不再塞回
            else -> emptyList()
        }
        // 未改过的旧预设刷新到新版内容（如摇杆加大）；改过的不碰。
        // 只在跨播种版本升级时做一次，刷新完记录新版本号，不会反复覆盖。
        val toRefresh = if (!isFreshInstall && seededVersion < SEED_VERSION) {
            presets.filter { preset ->
                preset.previousContentSha256.isNotEmpty() &&
                    preset.fileName in existingFileNames &&
                    existingPresetSha256[preset.fileName] == preset.previousContentSha256
            }
        } else {
            emptyList()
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
        return SeedPlan(toCopy = toCopy, toRefresh = toRefresh, selectFileName = selectFileName)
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
