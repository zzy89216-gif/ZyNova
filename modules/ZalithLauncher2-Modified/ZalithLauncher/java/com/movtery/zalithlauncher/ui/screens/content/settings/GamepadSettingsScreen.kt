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

package com.movtery.zalithlauncher.ui.screens.content.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.GamepadInputMode
import com.movtery.zalithlauncher.setting.unit.floatRange
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedLazyColumn
import com.movtery.zalithlauncher.ui.components.CheckChip
import com.movtery.zalithlauncher.ui.components.LittleTextLabel
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.control.GamepadBindingKeyboard
import com.movtery.zalithlauncher.ui.control.gamepad.GamepadMap
import com.movtery.zalithlauncher.ui.control.gamepad.JoystickMode
import com.movtery.zalithlauncher.ui.control.gamepad.getNameByGamepadEvent
import com.movtery.zalithlauncher.ui.control.gamepad.remapperMMKV
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.IntSliderSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.ListSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.isEmptyOrBlank
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.GAMEPAD_CONFIG_NAME_LENGTH
import com.movtery.zalithlauncher.viewmodel.GamepadViewModel
import com.movtery.zalithlauncher.viewmodel.sendToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private sealed interface BindKeyOperation {
    data object None : BindKeyOperation
    /** 展示键值绑定对话框，开始绑定键值 */
    data class OnBind(val map: GamepadMap) : BindKeyOperation
}

private sealed interface CreateNewConfigOperation {
    data object None : CreateNewConfigOperation
    /** 创建新的映射配置 */
    data object Create : CreateNewConfigOperation
    /** 删除当前映射配置 */
    data object Delete : CreateNewConfigOperation
}

@Composable
fun GamepadSettingsScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
    eventViewModel: EventViewModel,
) {
    val viewModel: GamepadViewModel = viewModel()

    var bindKeyOperation by remember { mutableStateOf<BindKeyOperation>(BindKeyOperation.None) }
    var createConfigOperation by remember {
        mutableStateOf<CreateNewConfigOperation>(CreateNewConfigOperation.None)
    }

    /**
     * 编辑手柄按键绑定：true为游戏内，false为菜单内
     */
    var editKeyInGame by remember { mutableStateOf(true) }

    /**
     * 用于更新列表
     */
    var refreshed by remember { mutableStateOf(false) }

    val currentMapping = remember(refreshed) {
        viewModel.currentMapping
    }
    /**
     * 根据当前是否拥有配置，决定是否可以展示绑定页
     */
    val canShowBind = remember(currentMapping) {
        currentMapping != null
    }

    BindKeyOperation(
        operation = bindKeyOperation,
        changeOperation = { bindKeyOperation = it },
        viewModel = viewModel,
        editKeyInGame = editKeyInGame,
        onRefresh = { refreshed = refreshed.not() }
    )

    CreateNewConfigOperation(
        operation = createConfigOperation,
        onChange = { createConfigOperation = it },
        checkContains = { name ->
            viewModel.containsConfig(name)
        },
        onCreateConfig = { name ->
            viewModel.createNewConfig(
                name = name,
                onContainsConfig = {
                    Logger.warning("GamepadSettings", "There is already a configuration with the same name")
                },
                onFinished = {
                    refreshed = refreshed.not()
                }
            )
        },
        onDeleteCurrent = {
            if (currentMapping != null) {
                viewModel.deleteConfig(
                    name = currentMapping.name,
                    onFinished = {
                        refreshed = refreshed.not()
                    }
                )
            }
        }
    )

BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.Gamepad, settingsScreenKey, false)
    ) { isVisible ->
        //重映射相关设置仅在映射模式下可用
        val remapEnabled = AllSettings.gamepadControl.state &&
            AllSettings.gamepadInputMode.state == GamepadInputMode.Mapped

        AnimatedLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            isVisible = isVisible
        ) { scope ->
            animatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = AllSettings.gamepadControl,
                        title = stringResource(R.string.settings_gamepad_title),
                        summary = stringResource(R.string.settings_gamepad_summary),
                        influencedByBackground = false
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = AllSettings.gamepadInputMode,
                        items = GamepadInputMode.entries,
                        title = stringResource(R.string.settings_gamepad_input_mode_title),
                        summary = stringResource(if (AllSettings.gamepadControl.state) R.string.hint_gamepad_input_mode else R.string.settings_gamepad_inactive),
                        getItemText = { mode ->
                            stringResource(mode.titleRes)
                        },
                        getItemSummary = { mode ->
                            Text(
                                modifier = Modifier.alpha(0.7f),
                                text = stringResource(mode.summaryRes),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        enabled = AllSettings.gamepadControl.state,
                        influencedByBackground = false
                    )
                }
            }

            animatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    val scope = rememberCoroutineScope()

                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        title = stringResource(R.string.settings_gamepad_remapping_reset_title),
                        summary = stringResource(if (remapEnabled) R.string.settings_gamepad_remapping_reset_summary else R.string.settings_gamepad_remap_inactive),
                        enabled = remapEnabled,
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                val mmkv = remapperMMKV()
                                mmkv.clearAll()
                                eventViewModel.sendToast(
                                    androidText(R.string.settings_gamepad_remapping_reset_finished)
                                )
                            }
                        },
                        influencedByBackground = false
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.gamepadDeadZoneScale,
                        title = stringResource(R.string.settings_gamepad_deadzone_title),
                        summary = stringResource(if (remapEnabled) R.string.hint_gamepad_deadzone else R.string.settings_gamepad_remap_inactive),
                        valueRange = AllSettings.gamepadDeadZoneScale.floatRange,
                        suffix = "%",
                        enabled = remapEnabled,
                        fineTuningControl = true,
                        influencedByBackground = false
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.gamepadCursorSensitivity,
                        title = stringResource(R.string.settings_gamepad_cursor_sensitivity_title),
                        summary = stringResource(if (remapEnabled) R.string.settings_gamepad_cursor_sensitivity_summary else R.string.settings_gamepad_remap_inactive),
                        valueRange = AllSettings.gamepadCursorSensitivity.floatRange,
                        suffix = "%",
                        enabled = remapEnabled,
                        fineTuningControl = true,
                        influencedByBackground = false
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.gamepadCameraSensitivity,
                        title = stringResource(R.string.settings_gamepad_camera_sensitivity_title),
                        summary = stringResource(if (remapEnabled) R.string.settings_gamepad_camera_sensitivity_summary else R.string.settings_gamepad_remap_inactive),
                        valueRange = AllSettings.gamepadCameraSensitivity.floatRange,
                        suffix = "%",
                        enabled = remapEnabled,
                        fineTuningControl = true,
                        influencedByBackground = false
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = AllSettings.joystickControlMode,
                        items = JoystickMode.entries,
                        title = stringResource(R.string.settings_gamepad_joystick_mode_title),
                        summary = stringResource(if (remapEnabled) R.string.settings_gamepad_joystick_mode_summary else R.string.settings_gamepad_remap_inactive),
                        getItemText = { mode ->
                            stringResource(mode.titleRes)
                        },
                        getItemSummary = { mode ->
                            Text(
                                modifier = Modifier.alpha(0.7f),
                                text = stringResource(mode.summaryRes),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        enabled = remapEnabled,
                        influencedByBackground = false
                    )
                }
            }

            animatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    val list = remember(refreshed) {
                        viewModel.getAllConfigKeys()
                    }
                    val isCreateOnly = remember(list, currentMapping) {
                        list.isEmpty() && currentMapping == null
                    }

                    if (list.isNotEmpty()) {
                        ListSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Top,
                            unit = AllSettings.gamepadMappingConfig,
                            items = list,
                            getItemText = { it },
                            getItemId = { it },
                            title = stringResource(R.string.settings_gamepad_config_title),
                            summary = stringResource(if (remapEnabled) R.string.settings_gamepad_config_summary else R.string.settings_gamepad_remap_inactive),
                            enabled = remapEnabled,
                            onValueChange = {
                                viewModel.reloadAllMappings()
                                refreshed = refreshed.not()
                            },
                            influencedByBackground = false
                        )
                    }

                    if (currentMapping != null) {
                        SettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.settings_gamepad_config_delete),
                            summary = stringResource(if (remapEnabled) R.string.hint_gamepad_config_delete else R.string.settings_gamepad_remap_inactive),
                                                        enabled = remapEnabled,
                            onClick = {
                                createConfigOperation = CreateNewConfigOperation.Delete
                            },
                            influencedByBackground = false
                        )
                    }

                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = if (isCreateOnly) CardPosition.Single else CardPosition.Bottom,
                        title = stringResource(R.string.settings_gamepad_config_create),
                        summary = stringResource(if (remapEnabled) R.string.hint_gamepad_config_create else R.string.settings_gamepad_remap_inactive),
                                                enabled = remapEnabled,
                        onClick = {
                            createConfigOperation = CreateNewConfigOperation.Create
                        },
                        influencedByBackground = false
                    )
                }
            }

            if (canShowBind) {
                animatedItem(scope) { yOffset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        //游戏内
                        CheckChip(
                            selected = editKeyInGame,
                            label = {
                                Text(text = stringResource(R.string.settings_gamepad_mapping_in_game))
                            },
                            onClick = {
                                editKeyInGame = true
                            },
                            enabled = remapEnabled
                        )

                        //菜单内
                        CheckChip(
                            selected = editKeyInGame.not(),
                            label = {
                                Text(text = stringResource(R.string.settings_gamepad_mapping_in_menu))
                            },
                            onClick = {
                                editKeyInGame = false
                            },
                            enabled = remapEnabled
                        )
                    }
                }

                animatedItems(
                    lazyListScope = scope,
                    items = GamepadMap.entries,
                    key = { it.identifier }
                ) { _, item, yOffset ->
                    SettingsCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                        position = CardPosition.Single,
                        enabled = remapEnabled,
                        onClick = {
                            bindKeyOperation = BindKeyOperation.OnBind(item)
                        },
                        influencedByBackground = false
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(all = 16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Image(
                                modifier = Modifier
                                    .padding(all = 6.dp)
                                    .size(32.dp),
                                painter = painterResource(item.getIconRes()),
                                contentDescription = null,
                                contentScale = ContentScale.Fit
                            )

                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val codes = remember(item, editKeyInGame, refreshed) {
                                    viewModel.currentMapping?.findByMap(item, inGame = editKeyInGame)?.toList() ?: emptyList()
                                }

                                Text(
                                    text = if (codes.isNotEmpty()) {
                                        stringResource(R.string.settings_gamepad_mapping_bound)
                                    } else {
                                        stringResource(R.string.settings_gamepad_mapping_unbound)
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .basicMarquee(Int.MAX_VALUE),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    codes.forEach { code ->
                                        LittleTextLabel(
                                            text = getNameByGamepadEvent(code)
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        viewModel.currentMapping?.resetMapping(item, editKeyInGame)
                                        refreshed = refreshed.not()
                                    },
                                    enabled = remapEnabled
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_restart_alt),
                                        contentDescription = stringResource(R.string.generic_reset)
                                    )
                                }

                                Icon(
                                    modifier = Modifier.size(28.dp),
                                    painter = painterResource(R.drawable.ic_arrow_right_rounded),
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BindKeyOperation(
    operation: BindKeyOperation,
    changeOperation: (BindKeyOperation) -> Unit,
    viewModel: GamepadViewModel,
    editKeyInGame: Boolean,
    onRefresh: () -> Unit
) {
    when (operation) {
        is BindKeyOperation.None -> {}
        is BindKeyOperation.OnBind -> {
            val gamepad = operation.map

            val selectedKeys = remember(gamepad, editKeyInGame) {
                val mapList = viewModel.currentMapping?.findByMap(gamepad, inGame = editKeyInGame)?.toList() ?: emptyList()
                mapList.toMutableList()
            }

            GamepadBindingKeyboard(
                selectedKeys = selectedKeys,
                onKeyAdd = { key ->
                    selectedKeys.add(key)
                    viewModel.currentMapping?.saveMapping(gamepad, selectedKeys.toSet(), editKeyInGame)
                    onRefresh()
                },
                onKeyRemove = { key ->
                    selectedKeys.remove(key)
                    viewModel.currentMapping?.saveMapping(gamepad, selectedKeys.toSet(), editKeyInGame)
                    onRefresh()
                },
                onDismissRequest = {
                    changeOperation(BindKeyOperation.None)
                }
            )
        }
    }
}

@Composable
private fun CreateNewConfigOperation(
    operation: CreateNewConfigOperation,
    onChange: (CreateNewConfigOperation) -> Unit,
    checkContains: (name: String) -> Boolean,
    onCreateConfig: (name: String) -> Unit,
    onDeleteCurrent: () -> Unit
) {
    when (operation) {
        is CreateNewConfigOperation.None -> {}
        is CreateNewConfigOperation.Create -> {
            var name by remember { mutableStateOf("") }
            val isContains = remember(name) {
                if (!name.isEmptyOrBlank()) {
                    checkContains(name)
                } else {
                    false
                }
            }
            val isNameEmpty = remember(name) {
                name.isEmptyOrBlank()
            }

            SimpleEditDialog(
                title = stringResource(R.string.settings_gamepad_config_create),
                value = name,
                onValueChange = { name = it.take(GAMEPAD_CONFIG_NAME_LENGTH) },
                label = {
                    val text = stringResource(R.string.settings_gamepad_config_create_name)
                    Text(
                        text = "$text (${name.length}/$GAMEPAD_CONFIG_NAME_LENGTH)"
                    )
                },
                isError = isContains || isNameEmpty,
                supportingText = {
                    if (isContains) {
                        Text(stringResource(R.string.settings_gamepad_config_create_contains))
                    } else if (isNameEmpty) {
                        Text(stringResource(R.string.generic_cannot_empty))
                    }
                },
                singleLine = true,
                onConfirm = {
                    if (!isContains && !isNameEmpty) {
                        onCreateConfig(name)
                        onChange(CreateNewConfigOperation.None)
                    }
                },
                onDismissRequest = {
                    onChange(CreateNewConfigOperation.None)
                }
            )
        }
        is CreateNewConfigOperation.Delete -> {
            SimpleAlertDialog(
                title = stringResource(R.string.settings_gamepad_config_delete),
                text = stringResource(R.string.settings_gamepad_config_delete_message),
                onDismiss = {
                    onChange(CreateNewConfigOperation.None)
                },
                onConfirm = {
                    onDeleteCurrent()
                    onChange(CreateNewConfigOperation.None)
                }
            )
        }
    }
}