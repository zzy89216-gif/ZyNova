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

package com.movtery.zalithlauncher.game.download.assets.favorites

import com.movtery.zalithlauncher.game.download.resources.ResourceMatchException

/**
 * 一条在线收藏与当前实例（游戏版本 + 加载器）的兼容结论
 *
 * 收藏页按这个结论决定显不显示：
 * - [INCOMPATIBLE]：已经查清，这个资源没有适用于当前实例的版本，直接不显示；
 * - [COMPATIBLE] / [UNKNOWN]：照常显示。
 *
 * ⚠️ [UNKNOWN] 必须显示：没网、平台抽风、实例信息读不出来时，
 * 不能把用户的收藏藏起来——查不清不等于没有版本。
 */
enum class FavoriteCompatibility {
    /** 有适用于当前实例的版本 */
    COMPATIBLE,

    /** 查清了：没有适用于当前实例游戏版本 + 加载器的版本 */
    INCOMPATIBLE,

    /** 还没查 / 查不清（网络失败等），不下结论 */
    UNKNOWN
}

/**
 * 把版本匹配的失败原因翻成兼容结论
 *
 * 只有「确实没有兼容版本」才算 [FavoriteCompatibility.INCOMPATIBLE]；
 * 查询失败、实例信息不可用、被锁死的前置 API 都只是查不清，
 * 收藏照常显示，安装时再走原有的错误提示。
 */
fun classifyMatchError(error: Throwable): FavoriteCompatibility =
    if (error is ResourceMatchException.NoCompatibleVersion) {
        FavoriteCompatibility.INCOMPATIBLE
    } else {
        FavoriteCompatibility.UNKNOWN
    }

/** 这条收藏要不要显示：只有查清无兼容版本的才隐藏，不是变灰 */
fun FavoriteCompatibility.shouldShow(): Boolean =
    this != FavoriteCompatibility.INCOMPATIBLE

/**
 * 过滤出要显示的收藏（保持原顺序）
 *
 * @param compatibility 每条收藏的兼容结论；查不到结论的按 [FavoriteCompatibility.UNKNOWN] 显示
 */
fun <T> visibleFavorites(
    entries: List<T>,
    compatibility: (T) -> FavoriteCompatibility
): List<T> = entries.filter { compatibility(it).shouldShow() }

/** 多选勾选切换：已选的取消，没选的加上 */
fun toggleFavoriteSelection(selected: Set<String>, key: String): Set<String> =
    if (key in selected) selected - key else selected + key

/**
 * 把已选集合收敛到当前还显示、还能选的条目上
 *
 * 收藏被取消、或因为换了实例被隐藏之后，旧的选择不能留着，
 * 否则「安装所选」会把看不见的条目也装上。
 */
fun pruneFavoriteSelection(selected: Set<String>, selectableKeys: Set<String>): Set<String> =
    selected intersect selectableKeys
