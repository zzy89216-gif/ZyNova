/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 ZyNova Contributors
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

package com.movtery.zalithlauncher.setting.enums

import androidx.annotation.StringRes
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.ModelAnimation

/**
 * 主界面人物模型动画（长按人物模型弹出的设置面板里选择）。
 *
 * 交互灵感来自 Fold Craft Launcher（FCL）主界面皮肤模型的动画
 * 选择菜单；这里只借鉴「点模型开设置、选动画并持久化」的想法，
 * 动画本身走 ZyNova 现有的 skinview3d 预览，未复制 FCL 代码。
 * 与 FCL 的动画集不完全对应：只列 ZyNova 预览真实支持的动画，
 * 不放选了没效果的假选项。
 */
enum class PlayerModelAnimation(
    @field:StringRes
    val textRes: Int,
    /** 对应的 skinview3d 动画；null = 静止 */
    val modelAnimation: ModelAnimation?
) {
    None(R.string.player_model_animation_none, null),
    NewIdle(R.string.player_model_animation_new_idle, ModelAnimation.NewIdle),
    DefaultIdle(R.string.player_model_animation_default_idle, ModelAnimation.DefaultIdle),
    Walking(R.string.player_model_animation_walking, ModelAnimation.Walking),
    Running(R.string.player_model_animation_running, ModelAnimation.Running),
    Flying(R.string.player_model_animation_flying, ModelAnimation.Flying),
    Wave(R.string.player_model_animation_wave, ModelAnimation.Wave),
    Crouch(R.string.player_model_animation_crouch, ModelAnimation.Crouch),
    Hit(R.string.player_model_animation_hit, ModelAnimation.Hit)
}
