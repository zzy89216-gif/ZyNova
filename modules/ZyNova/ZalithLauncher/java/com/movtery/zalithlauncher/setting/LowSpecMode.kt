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

package com.movtery.zalithlauncher.setting

import com.movtery.zalithlauncher.game.renderer.renderers.GL4ESRenderer

/**
 * 低配一键模式。
 *
 * 开启时先把会被改动的原设置整份快照下来，再套用轻量预设：
 * 关启动器动画与节日效果、背景模糊清零、游戏分辨率降到 50%、
 * 全局渲染器换 GL4ES、Java 内存上限压到 2048MB（原本更低则保持原值）。
 *
 * 关闭时按快照恢复。恢复不是无条件覆盖：开启期间用户自己改过的项
 * （当前值已经不等于预设值）保留用户的新值，只恢复没被动过的项，
 * 不毁配置。快照损坏 / 缺失时关闭只清标记、不乱改任何设置。
 *
 * 注意：只动全局设置。实例级单独指定的渲染器 / 内存 / 分辨率不受影响，
 * 仍以实例设置为准。
 */
object LowSpecMode {

    const val LOW_RESOLUTION_RATIO = 50
    const val LOW_RAM_CAP_MB = 2048

    /** 被低配预设改动的全部设置，一份快照。ramAllocation 为 null 表示原本未手动指定。 */
    data class Snapshot(
        val reduceMotion: Boolean,
        val animateSpeed: Int,
        val animateExtent: Int,
        val festivalEffects: Boolean,
        val backgroundBlur: Int,
        val resolutionRatio: Int,
        val renderer: String,
        val ramAllocation: Int?,
    ) {
        /** 单行编码存进一个字符串设置，避免为快照再开一串设置键。 */
        fun encode(): String = listOf(
            reduceMotion.toString(),
            animateSpeed.toString(),
            animateExtent.toString(),
            festivalEffects.toString(),
            backgroundBlur.toString(),
            resolutionRatio.toString(),
            renderer,
            ramAllocation?.toString() ?: "",
        ).joinToString(SEPARATOR)

        companion object {
            private const val SEPARATOR = "|"

            fun decode(raw: String): Snapshot? {
                val parts = raw.split(SEPARATOR)
                if (parts.size != 8) return null
                return runCatching {
                    Snapshot(
                        reduceMotion = parts[0].toBooleanStrict(),
                        animateSpeed = parts[1].toInt(),
                        animateExtent = parts[2].toInt(),
                        festivalEffects = parts[3].toBooleanStrict(),
                        backgroundBlur = parts[4].toInt(),
                        resolutionRatio = parts[5].toInt(),
                        renderer = parts[6],
                        ramAllocation = parts[7].takeIf { it.isNotEmpty() }?.toInt(),
                    )
                }.getOrNull()
            }
        }
    }

    /** 低配预设值：由原设置推导（内存只压不抬、分辨率只降不升）。 */
    fun presetFor(original: Snapshot): Snapshot = original.copy(
        reduceMotion = true,
        animateSpeed = 0,
        animateExtent = 0,
        festivalEffects = false,
        backgroundBlur = 0,
        resolutionRatio = minOf(original.resolutionRatio, LOW_RESOLUTION_RATIO),
        renderer = GL4ESRenderer.getUniqueIdentifier(),
        ramAllocation = minOf(original.ramAllocation ?: LOW_RAM_CAP_MB, LOW_RAM_CAP_MB),
    )

    /**
     * 关闭时的恢复结果：当前值仍等于预设值的项恢复原值；
     * 开启期间被用户改过的项（当前值 != 预设值）保留当前值。
     */
    fun restored(current: Snapshot, original: Snapshot): Snapshot {
        val preset = presetFor(original)
        fun <T> pick(cur: T, pre: T, orig: T): T = if (cur == pre) orig else cur
        return Snapshot(
            reduceMotion = pick(current.reduceMotion, preset.reduceMotion, original.reduceMotion),
            animateSpeed = pick(current.animateSpeed, preset.animateSpeed, original.animateSpeed),
            animateExtent = pick(current.animateExtent, preset.animateExtent, original.animateExtent),
            festivalEffects = pick(current.festivalEffects, preset.festivalEffects, original.festivalEffects),
            backgroundBlur = pick(current.backgroundBlur, preset.backgroundBlur, original.backgroundBlur),
            resolutionRatio = pick(current.resolutionRatio, preset.resolutionRatio, original.resolutionRatio),
            renderer = pick(current.renderer, preset.renderer, original.renderer),
            ramAllocation = pick(current.ramAllocation, preset.ramAllocation, original.ramAllocation),
        )
    }

    private fun currentSnapshot(): Snapshot = Snapshot(
        reduceMotion = AllSettings.launcherReduceMotion.getValue(),
        animateSpeed = AllSettings.launcherAnimateSpeed.getValue(),
        animateExtent = AllSettings.launcherAnimateExtent.getValue(),
        festivalEffects = AllSettings.launcherFestivalEffects.getValue(),
        backgroundBlur = AllSettings.backgroundBlur.getValue(),
        resolutionRatio = AllSettings.resolutionRatio.getValue(),
        renderer = AllSettings.renderer.getValue(),
        ramAllocation = AllSettings.ramAllocation.getValue(),
    )

    private fun applySnapshot(snapshot: Snapshot) {
        AllSettings.launcherReduceMotion.save(snapshot.reduceMotion)
        AllSettings.launcherAnimateSpeed.save(snapshot.animateSpeed)
        AllSettings.launcherAnimateExtent.save(snapshot.animateExtent)
        AllSettings.launcherFestivalEffects.save(snapshot.festivalEffects)
        AllSettings.backgroundBlur.save(snapshot.backgroundBlur)
        AllSettings.resolutionRatio.save(snapshot.resolutionRatio)
        AllSettings.renderer.save(snapshot.renderer)
        AllSettings.ramAllocation.save(snapshot.ramAllocation)
    }

    /**
     * 开 / 关低配模式。重复开启不会覆盖最初的快照；
     * 未开启时关闭是空操作。
     */
    fun setEnabled(enabled: Boolean) {
        if (enabled) {
            if (AllSettings.lowSpecMode.getValue()) return
            val original = currentSnapshot()
            AllSettings.lowSpecSnapshot.save(original.encode())
            applySnapshot(presetFor(original))
            AllSettings.lowSpecMode.save(true)
        } else {
            if (!AllSettings.lowSpecMode.getValue()) return
            val original = Snapshot.decode(AllSettings.lowSpecSnapshot.getValue())
            if (original != null) {
                applySnapshot(restored(currentSnapshot(), original))
            }
            AllSettings.lowSpecSnapshot.save("")
            AllSettings.lowSpecMode.save(false)
        }
    }
}
