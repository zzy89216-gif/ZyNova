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

package com.movtery.zalithlauncher.ui.screens.main.launch_card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.PlayerModelAnimation
import com.movtery.zalithlauncher.ui.components.CheckChip
import com.movtery.zalithlauncher.ui.components.DefaultSwitch
import com.movtery.zalithlauncher.ui.components.MarqueeText
import java.util.Locale

/**
 * 人物模型设置面板（长按主界面人物模型弹出）。
 *
 * 灵感来自 Fold Craft Launcher（FCL）主界面皮肤模型的设置菜单
 * （点模型开菜单、选动画、皮肤层开关、选择持久化）；ZyNova 改为
 * 长按触发，面板按 ZyNova 自己的 UI 重写（不透明实色卡片 +
 * 主题圆角 extraLarge + 主题配色），未复制 FCL 代码与界面。
 * 设置项只放 ZyNova 现有皮肤预览真实支持的能力，改动立即生效
 * 并持久化到 [AllSettings]（`playerModel*` 一组）。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerModelSettingsDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            //不透明实色背景（维护者明确要求不要透明）：
            //无半透明、无玻璃透视，底下主界面不透出来，深浅色都清晰
            color = MaterialTheme.colorScheme.surfaceBright,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.player_model_settings_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(R.string.player_model_settings_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                //动画选择（对应 FCL 设置菜单的动画列表，
                //只列 ZyNova 预览真实支持的动画）
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingLabel(
                        title = stringResource(
                            R.string.player_model_settings_animation_title
                        ),
                        summary = stringResource(
                            R.string.player_model_settings_animation_summary
                        )
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        //隐藏动画解锁前不显示条目
                        PlayerModelAnimation.entries.filter { animation ->
                            animation != PlayerModelAnimation.HiddenDance ||
                                AllSettings.playerModelHiddenUnlocked.state
                        }.forEach { animation ->
                            CheckChip(
                                //选项芯片也用不透明实色底，不透面板背景
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor =
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor =
                                        MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor =
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                selected = AllSettings.playerModelAnimation.state == animation,
                                label = {
                                    Text(text = stringResource(animation.textRes))
                                },
                                onClick = {
                                    AllSettings.playerModelAnimation.save(animation)
                                }
                            )
                        }
                    }
                }

                //皮肤外层 / 披风 / 自转 / 点按压扁开关
                SwitchRow(
                    title = stringResource(
                        R.string.player_model_settings_outer_layer_title
                    ),
                    summary = stringResource(
                        R.string.player_model_settings_outer_layer_summary
                    ),
                    checked = AllSettings.playerModelOuterLayer.state,
                    onCheckedChange = { AllSettings.playerModelOuterLayer.save(it) }
                )
                SwitchRow(
                    title = stringResource(R.string.player_model_settings_cape_title),
                    summary = stringResource(
                        R.string.player_model_settings_cape_summary
                    ),
                    checked = AllSettings.playerModelShowCape.state,
                    onCheckedChange = { AllSettings.playerModelShowCape.save(it) }
                )
                SwitchRow(
                    title = stringResource(
                        R.string.player_model_settings_auto_rotate_title
                    ),
                    summary = stringResource(
                        R.string.player_model_settings_auto_rotate_summary
                    ),
                    checked = AllSettings.playerModelAutoRotate.state,
                    onCheckedChange = { AllSettings.playerModelAutoRotate.save(it) }
                )

                //自转速度（十分之一倍，滑杆只在自转开启时可用）
                SpeedSlider(
                    title = stringResource(
                        R.string.player_model_settings_rotate_speed_title
                    ),
                    value = AllSettings.playerModelRotateSpeed.state.toFloat(),
                    valueRange = 5f..30f,
                    steps = 24,
                    enabled = AllSettings.playerModelAutoRotate.state,
                    valueText = { value ->
                        String.format(Locale.US, "×%.1f", value / 10f)
                    },
                    onSave = { AllSettings.playerModelRotateSpeed.save(it) }
                )

                //动画速度（百分比）
                SpeedSlider(
                    title = stringResource(
                        R.string.player_model_settings_animation_speed_title
                    ),
                    value = AllSettings.playerModelAnimationSpeed.state.toFloat(),
                    valueRange = 50f..200f,
                    steps = 29,
                    enabled = AllSettings.playerModelAnimation.state !=
                        PlayerModelAnimation.None,
                    valueText = { value -> "${value.toInt()}%" },
                    onSave = { AllSettings.playerModelAnimationSpeed.save(it) }
                )

                SwitchRow(
                    title = stringResource(
                        R.string.player_model_settings_sound_title
                    ),
                    summary = stringResource(
                        R.string.player_model_settings_sound_summary
                    ),
                    checked = AllSettings.playerModelSound.state,
                    onCheckedChange = { AllSettings.playerModelSound.save(it) }
                )

                SwitchRow(
                    title = stringResource(
                        R.string.player_model_settings_tap_squash_title
                    ),
                    summary = stringResource(
                        R.string.player_model_settings_tap_squash_summary
                    ),
                    checked = AllSettings.playerModelTapSquash.state,
                    onCheckedChange = { AllSettings.playerModelTapSquash.save(it) }
                )

                Text(
                    text = stringResource(R.string.player_model_settings_credit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            AllSettings.playerModelAnimation.save(
                                PlayerModelAnimation.NewIdle
                            )
                            AllSettings.playerModelOuterLayer.save(true)
                            AllSettings.playerModelShowCape.save(true)
                            AllSettings.playerModelAutoRotate.save(false)
                            AllSettings.playerModelRotateSpeed.save(12)
                            AllSettings.playerModelAnimationSpeed.save(100)
                            AllSettings.playerModelTapSquash.save(true)
                            AllSettings.playerModelSound.save(true)
                        }
                    ) {
                        MarqueeText(
                            text = stringResource(R.string.player_model_settings_reset)
                        )
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss
                    ) {
                        MarqueeText(text = stringResource(R.string.generic_done))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingLabel(
    title: String,
    summary: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            SettingLabel(title = title, summary = summary)
        }
        DefaultSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SpeedSlider(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    valueText: (Float) -> String,
    onSave: (Int) -> Unit
) {
    //拖动中只改本地值显示，松手才落盘，避免每帧写 MMKV；
    //外部值变化（恢复默认）时以 key 重新同步本地值
    var localValue by remember(value) { mutableFloatStateOf(value) }
    Column(modifier = Modifier.alpha(if (enabled) 1f else 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText(localValue),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = localValue,
            onValueChange = { localValue = it },
            onValueChangeFinished = { onSave(localValue.toInt()) },
            valueRange = valueRange,
            steps = steps,
            enabled = enabled
        )
    }
}
