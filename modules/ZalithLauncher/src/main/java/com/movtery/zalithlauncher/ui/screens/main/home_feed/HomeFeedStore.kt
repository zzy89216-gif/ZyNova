/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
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

package com.movtery.zalithlauncher.ui.screens.main.home_feed

import com.movtery.zalithlauncher.setting.AllSettings

/**
 * 主页资讯区的一个条目
 *
 * 资讯区里有两类卡片，顺序与隐藏都按 id 统一记录：
 * - [Preset]：内置资讯来源（Minecraft 新闻 / Modrinth …），见 [HomeFeedSource]；
 * - [Custom]：用户从本地文件 / 链接导入的自定义 Markdown 卡片，见 [CustomHomeCard]。
 */
sealed interface HomeFeedEntry {
    val id: String

    data class Preset(val source: HomeFeedSource) : HomeFeedEntry {
        override val id: String get() = source.id
    }

    data class Custom(val card: CustomHomeCard) : HomeFeedEntry {
        override val id: String get() = card.id
    }
}

/**
 * 「自定义主页」卡片配置的持久化读写
 *
 * 只存**卡片 id 的列表**，不存下标：
 * - [AllSettings.homeFeedCardOrder]：已经添加到主页的卡片顺序；空列表 = 全部预设（默认状态）
 * - [AllSettings.homeFeedHiddenCards]：已添加但暂时隐藏的卡片
 *
 * 「添加」= 追加到顺序列表末尾；「删除」= 从顺序列表移除；「隐藏」= 进隐藏集合，
 * 之后还能在管理页重新打开。这样以后新增预设卡片时不会打乱老用户的排序。
 *
 * 导入的自定义卡片不在枚举里，id 存在 [AllSettings.homeCustomCards]；
 * 两类卡片混在同一个顺序列表里，所以可以一起拖动排序。
 *
 * 读取方：主页资讯区块（`HomeFeedSection`）与设置里的管理页
 * （`HomeFeedManageContent`）。
 */
object HomeFeedStore {
    /**
     * 当前用户添加的所有卡片（含隐藏），按用户排序
     *
     * 用户还没配置过时（[AllSettings.homeFeedCardsInitialized] 为 false）返回全部预设，
     * 这样后续版本新增的预设会自动出现在主页；一旦用户改动过排序 / 增删，
     * 就严格按保存的顺序列表展示（空列表 = 用户把卡片删光了，不再自动复活）。
     *
     * 导入的自定义卡片一定在顺序列表里（导入即置顶），即使列表异常缺失也会兜底补到最上方，
     * 避免「明明导入了却看不到」。
     */
    fun orderedEntries(): List<HomeFeedEntry> {
        val customCards = CustomHomeCardStore.cards()
        val presetById = HomeFeedSource.entries.associateBy { it.id }
        val customById = customCards.associateBy { it.id }

        val initialized = AllSettings.homeFeedCardsInitialized.state
        //顺序列表始终生效：这样「恢复默认」保留导入卡片的当前顺序，不会退回按创建时间排
        val order = AllSettings.homeFeedCardOrder.state

        val result = mutableListOf<HomeFeedEntry>()
        order.forEach { id ->
            presetById[id]?.let { result.add(HomeFeedEntry.Preset(it)) }
                ?: customById[id]?.let { result.add(HomeFeedEntry.Custom(it)) }
        }

        if (!initialized) {
            //默认状态：全部预设按默认顺序展示
            HomeFeedSource.entries.forEach { preset ->
                if (result.none { it.id == preset.id }) {
                    result.add(HomeFeedEntry.Preset(preset))
                }
            }
        }

        //兜底：卡片数据还在、但顺序列表里没有（异常写入 / 升级数据），按创建时间倒序补在最上面
        customCards
            .filter { card -> result.none { it.id == card.id } }
            .sortedByDescending { it.createdAt }
            .forEach { card -> result.add(0, HomeFeedEntry.Custom(card)) }

        return result
    }

    /** 已从主页移除（不在顺序列表里）的卡片 */
    fun removedEntries(): List<HomeFeedEntry> {
        val orderedIds = orderedEntries().map { it.id }.toSet()
        val presets = HomeFeedSource.entries
            .filterNot { it.id in orderedIds }
            .map { HomeFeedEntry.Preset(it) }
        val customCards = CustomHomeCardStore.cards()
            .filterNot { it.id in orderedIds }
            .sortedByDescending { it.createdAt }
            .map { HomeFeedEntry.Custom(it) }
        return presets + customCards
    }

    /** 当前会在主页上展示的卡片（添加且未隐藏，且区块开关开着） */
    fun visibleEntries(): List<HomeFeedEntry> {
        if (!AllSettings.homeFeedEnabled.state) return emptyList()
        val hidden = AllSettings.homeFeedHiddenCards.state.toSet()
        return orderedEntries().filterNot { it.id in hidden }
    }

    fun isHidden(id: String): Boolean = id in AllSettings.homeFeedHiddenCards.state

    /** 隐藏 / 显示一张卡片（只影响这一张，不改排序） */
    fun setHidden(id: String, hidden: Boolean) {
        val current = AllSettings.homeFeedHiddenCards.state
        val updated = if (hidden) {
            //保持其它卡片原有的隐藏顺序，避免每次开关都把集合重排
            current + id
        } else {
            current - id
        }
        AllSettings.homeFeedHiddenCards.save(updated.distinct())
    }

    /** 把一张被删除的卡片加回主页（追加在最后，并取消隐藏） */
    fun addEntry(entry: HomeFeedEntry) {
        val current = orderedEntries().map { it.id }
        if (entry.id in current) return
        saveOrderIds(current + entry.id)
        setHidden(entry.id, false)
    }

    /** 从主页删除一张卡片（自定义卡片只是从主页移除，数据保留在「可添加的卡片」里） */
    fun removeEntry(entry: HomeFeedEntry) {
        val current = orderedEntries().map { it.id }
        if (entry.id !in current) return
        saveOrderIds(current - entry.id)
        setHidden(entry.id, false)
    }

    /** 直接保存一整份顺序（管理页拖动结束后调用一次） */
    fun saveOrder(entries: List<HomeFeedEntry>) {
        saveOrderIds(entries.map { it.id })
    }

    /**
     * 把一张卡片固定排到最上方
     *
     * 新导入的卡片统一走这里：不管之前排在第几，插入后永远在第一位。
     */
    fun pinToTop(id: String) {
        val ids = orderedEntries().map { it.id }.toMutableList()
        ids.remove(id)
        ids.add(0, id)
        saveOrderIds(ids)
        setHidden(id, false)
    }

    /**
     * 拖动排序：把 [from] 移到 [to]（按下标），并落盘
     *
     * ⚠️ 只在拖动结束时调用一次（与卡片式主页的拖动排序约定一致），
     * 拖动过程中改内存状态即可，否则每帧写一次 MMKV 会闪屏。
     */
    fun move(from: Int, to: Int) {
        val items = orderedEntries().toMutableList()
        if (from !in items.indices || to !in items.indices || from == to) return
        items.add(to, items.removeAt(from))
        saveOrder(items)
    }

    /**
     * 恢复默认
     *
     * 只重置**预置资讯卡片**的顺序与可见性；用户导入的自定义卡片不删除
     * （它们仍按当前顺序排在资讯区最上方，避免「恢复默认把用户导入的内容弄丢」）。
     */
    fun reset() {
        val customIds = CustomHomeCardStore.cards()
            .sortedByDescending { it.createdAt }
            .map { it.id }
        AllSettings.homeFeedCardOrder.save(customIds)
        AllSettings.homeFeedHiddenCards.save(emptyList())
        AllSettings.homeFeedCardsInitialized.save(false)
    }

    private fun saveOrderIds(ids: List<String>) {
        AllSettings.homeFeedCardOrder.save(ids)
        AllSettings.homeFeedCardsInitialized.save(true)
    }
}
