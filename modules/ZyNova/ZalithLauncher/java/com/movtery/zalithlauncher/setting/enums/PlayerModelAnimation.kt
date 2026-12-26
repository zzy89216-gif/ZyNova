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
 * 动画选择菜单与动画参数参考 Fold Craft Launcher（FCL，
 * GPL-3.0）主界面皮肤模型；动画走 ZyNova 现有的 skinview3d
 * 预览，全部在 skinview.js 里借鉴重写，未复制 FCL 代码。
 * 动画集与 FCL 对齐（游泳/举手奔跑/举手跳跃/「邦友的酒」
 * 等）；「邦友的酒」即 FCL 的 spin_jump：坐姿抖动 + 匀速
 * 自转 + 果冻压扁同一动画。FCL 没有单独的坐姿条目，也没有
 * 另一个旋转跳条目，这里同样不列；旧版本存下的 SpinJump /
 * Sitting 设置值解析不到时回退默认待机。只列真实支持的
 * 动画，不放假选项。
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
    Hit(R.string.player_model_animation_hit, ModelAnimation.Hit),
    Swimming(R.string.player_model_animation_swimming, ModelAnimation.Swimming),
    HandsUpRunning(
        R.string.player_model_animation_hands_up_running,
        ModelAnimation.HandsUpRunning
    ),
    HandsUpJumping(
        R.string.player_model_animation_hands_up_jumping,
        ModelAnimation.HandsUpJumping
    ),
    //「邦友的酒」：坐姿抖动 + 匀速自转 + 果冻压扁（参数参考 FCL spin_jump，借鉴重写）
    FriendWine(R.string.player_model_animation_friend_wine, ModelAnimation.FriendWine),
    IdleVariants(
        R.string.player_model_animation_idle_variants,
        ModelAnimation.IdleVariants
    ),
    //隐藏动画：「邦友的酒」连续播放满 1 分钟解锁，解锁前不在面板显示
    HiddenDance(
        R.string.player_model_animation_hidden_dance,
        ModelAnimation.HiddenDance
    )
}
