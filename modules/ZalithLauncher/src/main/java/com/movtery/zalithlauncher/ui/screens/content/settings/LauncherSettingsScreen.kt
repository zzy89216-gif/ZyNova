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
 */

package com.movtery.zalithlauncher.ui.screens.content.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.materialkolor.PaletteStyle
import com.movtery.colorpicker.ColorPickerController
import com.movtery.colorpicker.components.HueBarPicker
import com.movtery.colorpicker.rememberColorPickerController
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.contract.MediaPickerContract
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.home.CustomHomePageStore
import com.movtery.zalithlauncher.game.home.CustomHomePageType
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.AppLanguage
import com.movtery.zalithlauncher.setting.enums.DarkMode
import com.movtery.zalithlauncher.setting.enums.HomeButtonMaterial
import com.movtery.zalithlauncher.setting.enums.HomePageType
import com.movtery.zalithlauncher.setting.enums.MirrorSourceType
import com.movtery.zalithlauncher.setting.enums.UiGeneration
import com.movtery.zalithlauncher.setting.enums.applyLanguage
import com.movtery.zalithlauncher.setting.unit.floatRange
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.RadioCard
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.TitleAndSummary
import com.movtery.zalithlauncher.ui.components.WarningCard
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.rememberDialogMaxHeight
import com.movtery.zalithlauncher.ui.components.toColorOrNull
import com.movtery.zalithlauncher.ui.components.toHex
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.DisabledAlpha
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.EnumSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.IntSliderSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.ListSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.TextInputSettingsCard
import com.movtery.zalithlauncher.ui.theme.ColorThemeType
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.TransitionAnimationType
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.isChinaMainland
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.BackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.LocalHomePageViewModel
import kotlinx.coroutines.Dispatchers
import java.io.File

private const val TAG = "LauncherSettingsScreen"

private sealed interface CustomColorOperation {
    data object None : CustomColorOperation
    /** 展示自定义主题颜色 Dialog */
    data object Dialog: CustomColorOperation
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LauncherSettingsScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
    eventViewModel: EventViewModel,
    toHomePageEditor: () -> Unit,
    /** 跳转到主页管理全屏页（28.5.1：资讯卡片 + 自定义主页管理，原来的弹窗已删除） */
    toHomePageManage: () -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
) {
    val context = LocalContext.current

    BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.Launcher, settingsScreenKey, false)
    ) { isVisible ->
        AnimatedColumn(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScrollWithBar(state = rememberScrollState())
                .padding(all = 12.dp),
            isVisible = isVisible
        ) { scope ->
            AnimatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    var customColorOperation by remember { mutableStateOf<CustomColorOperation>(CustomColorOperation.None) }
                    CustomColorOperation(
                        customColorOperation = customColorOperation,
                        updateOperation = { customColorOperation = it }
                    )

                    EnumSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = AllSettings.launcherColorTheme,
                        title = stringResource(R.string.settings_launcher_color_theme_title),
                        summary = stringResource(R.string.settings_launcher_color_theme_summary),
                        entries = ColorThemeType.entries,
                        getRadioEnable = { enum ->
                            if (enum == ColorThemeType.DYNAMIC) Build.VERSION.SDK_INT >= Build.VERSION_CODES.S else true
                        },
                        getRadioText = { enum ->
                            when (enum) {
                                ColorThemeType.DYNAMIC -> stringResource(R.string.theme_color_dynamic)
                                ColorThemeType.EMBERMIRE -> stringResource(R.string.theme_color_embermire)
                                ColorThemeType.VELVET_ROSE -> stringResource(R.string.theme_color_velvet_rose)
                                ColorThemeType.MISTWAVE -> stringResource(R.string.theme_color_mistwave)
                                ColorThemeType.GLACIER -> stringResource(R.string.theme_color_glacier)
                                ColorThemeType.VERDANTFIELD -> stringResource(R.string.theme_color_verdant_field)
                                ColorThemeType.URBAN_ASH -> stringResource(R.string.theme_color_urban_ash)
                                ColorThemeType.VERDANT_DAWN -> stringResource(R.string.theme_color_verdant_dawn)
                                ColorThemeType.CUSTOM -> stringResource(R.string.generic_custom)
                            }
                        },
                        maxItemsInEachRow = 5,
                        onRadioClick = { enum ->
                            if (enum == ColorThemeType.CUSTOM) customColorOperation = CustomColorOperation.Dialog
                        }
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.launcherDarkMode,
                        items = DarkMode.entries,
                        title = stringResource(R.string.settings_launcher_dark_mode_title),
                        getItemText = { stringResource(it.textRes) }
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.launcherLanguage,
                        //只列出翻译已就绪的语言：半成品语言宁可不给选，也别让人切过去看一屏英文
                        items = AppLanguage.entries.filter { it.selectable },
                        title = stringResource(R.string.settings_launcher_language),
                        getItemText = { stringResource(it.textRes) },
                        onValueChange = {
                            applyLanguage(it)
                        }
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.launcherFestivalEffects,
                        title = stringResource(R.string.settings_launcher_festivals_effects_title),
                        summary = stringResource(R.string.settings_launcher_festivals_effects_summary)
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = AllSettings.launcherFullScreen,
                        title = stringResource(R.string.settings_launcher_full_screen_title),
                        summary = stringResource(R.string.settings_launcher_full_screen_summary)
                    )
                }
            }

            //启动器背景设置板块
            LocalBackgroundViewModel.current?.let { backgroundViewModel ->
                AnimatedItem(scope) { yOffset ->
                    SettingsCardColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                    ) {
                        SettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Top
                        ) {
                            CustomBackground(
                                modifier = Modifier.fillMaxWidth(),
                                backgroundViewModel = backgroundViewModel,
                                submitError = submitError
                            )
                        }

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = AllSettings.launcherBackgroundOpacity,
                            title = stringResource(R.string.settings_launcher_background_opacity_title),
                            summary = stringResource(R.string.settings_launcher_background_opacity_summary),
                            valueRange = AllSettings.launcherBackgroundOpacity.floatRange,
                            suffix = "%",
                            enabled = backgroundViewModel.isValid,
                            fineTuningControl = true
                        )

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = AllSettings.videoBackgroundVolume,
                            title = stringResource(R.string.settings_launcher_background_video_volume_title),
                            summary = stringResource(R.string.settings_launcher_background_video_volume_summary),
                            valueRange = AllSettings.videoBackgroundVolume.floatRange,
                            suffix = "%",
                            enabled = backgroundViewModel.isValid && backgroundViewModel.isVideo,
                            fineTuningControl = true
                        )

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = AllSettings.backgroundBlur,
                            title = stringResource(R.string.settings_title_blur),
                            summary = stringResource(R.string.settings_launcher_background_blur_summary),
                            valueRange = AllSettings.backgroundBlur.floatRange,
                            suffix = "Dp",
                            enabled = backgroundViewModel.isValid,
                            fineTuningControl = true
                        )

                        //玻璃强度：27.10.2 起玻璃不再是一个开关，而是全局统一的单色材质
                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = AllSettings.codexGlassStrength,
                            title = stringResource(R.string.settings_launcher_glass_strength_title),
                            summary = stringResource(R.string.settings_launcher_glass_strength_summary),
                            valueRange = AllSettings.codexGlassStrength.floatRange,
                            suffix = "%",
                            fineTuningControl = true
                        )

                        IntSliderSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Middle,
                            unit = AllSettings.launcherCornerRadius,
                            title = stringResource(R.string.settings_launcher_corner_radius_title),
                            summary = stringResource(R.string.settings_launcher_corner_radius_summary),
                            valueRange = AllSettings.launcherCornerRadius.floatRange,
                            suffix = "Dp",
                            fineTuningControl = true
                        )

                        //议题 #33：首页按钮材质（默认 / 透明 / 液态玻璃）
                        EnumSettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Bottom,
                            unit = AllSettings.homeButtonMaterial,
                            entries = HomeButtonMaterial.entries,
                            title = stringResource(R.string.settings_launcher_home_button_material_title),
                            summary = stringResource(R.string.settings_launcher_home_button_material_summary),
                            getRadioText = { stringResource(it.textRes) },
                            getRadioEnable = { true },
                            maxItemsInEachRow = 3
                        )


                    }
                }
            }

            //议题 #18：标题栏名称 —— 低频，单独放一张卡，不再占着第一眼的位置
            AnimatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    TextInputSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Single,
                        unit = AllSettings.launcherTitle,
                        title = stringResource(R.string.settings_launcher_title_title),
                        summary = stringResource(R.string.settings_launcher_title_summary),
                        label = stringResource(R.string.settings_launcher_title_label)
                    )
                }
            }

            //启动器主页
            AnimatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    val typeUnit = AllSettings.homePageType
                    val urlUnit = AllSettings.homePageURL

                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Single,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(all = 16.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_launcher_home_page_title),
                                style = MaterialTheme.typography.titleSmall
                            )
                            //类型选择
                            FlowRow(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                HomePageType.entries.forEach { type ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = type == typeUnit.state,
                                            onClick = {
                                                //切到「自定义主页」但还一页都没有时，自动建一个空白默认页：
                                                //否则主页是空的、设置页里也没有可编辑 / 可切换的页面
                                                if (type == HomePageType.Custom &&
                                                    CustomHomePageStore.pages().isEmpty()
                                                ) {
                                                    CustomHomePageStore.add(
                                                        name = "",
                                                        type = CustomHomePageType.Local
                                                    )
                                                }
                                                typeUnit.save(type)
                                                eventViewModel.sendEvent(
                                                    EventViewModel.Event.HomePage.Reload
                                                )
                                            }
                                        )
                                        Text(
                                            text = stringResource(type.textRes),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                            //从本地加载
                            AnimatedVisibility(
                                visible = typeUnit.state == HomePageType.FromLocal
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WarningCard(
                                        title = stringResource(R.string.generic_tip),
                                        icon = { innerModifier ->
                                            Icon(
                                                modifier = innerModifier,
                                                painter = painterResource(R.drawable.ic_lightbulb),
                                                contentDescription = null
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = stringResource(R.string.settings_launcher_home_page_type_local_tip),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                text = stringResource(R.string.settings_launcher_home_page_type_warning),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = {
                                                eventViewModel.sendEvent(
                                                    EventViewModel.Event.HomePage.Reload
                                                )
                                            }
                                        ) {
                                            Text(text = stringResource(R.string.generic_refresh))
                                        }
                                        //生成官方主页文档
                                        FilledTonalButton(
                                            onClick = {
                                                eventViewModel.sendEvent(
                                                    EventViewModel.Event.HomePage.GenDocPage
                                                )
                                            }
                                        ) {
                                            Text(text = stringResource(R.string.settings_launcher_home_page_type_local_gen_doc))
                                        }
                                        val viewModel = LocalHomePageViewModel.current
                                        //编辑主页文件
                                        FilledTonalButton(
                                            onClick = {
                                                viewModel.loadLocalEditor()
                                                toHomePageEditor()
                                            }
                                        ) {
                                            Text(text = stringResource(R.string.generic_edit))
                                        }
                                    }
                                }
                            }

                            //从网络加载
                            AnimatedVisibility(
                                visible = typeUnit.state == HomePageType.FromURL
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WarningCard(
                                        title = stringResource(R.string.generic_tip),
                                        icon = { innerModifier ->
                                            Icon(
                                                modifier = innerModifier,
                                                painter = painterResource(R.drawable.ic_lightbulb),
                                                contentDescription = null
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = stringResource(R.string.settings_launcher_home_page_type_url_tip),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                text = stringResource(R.string.settings_launcher_home_page_type_warning),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    )
                                    //主页下载链接
                                    OwnOutlinedTextField(
                                        modifier = Modifier.fillMaxWidth(),
                                        value = urlUnit.state,
                                        onValueChange = { urlUnit.save(it) },
                                        singleLine = true,
                                        label = {
                                            Text(text = stringResource(R.string.settings_launcher_home_page_url))
                                        },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = {
                                                    eventViewModel.sendEvent(
                                                        EventViewModel.Event.HomePage.Reload
                                                    )
                                                }
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_refresh),
                                                    contentDescription = stringResource(R.string.generic_refresh)
                                                )
                                            }
                                        },
                                        shape = MaterialTheme.shapes.large
                                    )
                                }
                            }

                            //自定义主页（28.5.1，多页面）：选择当前页面 + 进入编辑 / 管理
                            AnimatedVisibility(
                                visible = typeUnit.state == HomePageType.Custom
                            ) {
                                val pages = CustomHomePageStore.pages()
                                val currentPage = CustomHomePageStore.currentPage()
                                val currentPageName = if (currentPage == null) {
                                    ""
                                } else if (currentPage.name.isBlank()) {
                                    stringResource(R.string.custom_home_default_page_name)
                                } else {
                                    currentPage.name
                                }
                                var switchPageMenu by remember { mutableStateOf(false) }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WarningCard(
                                        title = stringResource(R.string.generic_tip),
                                        icon = { innerModifier ->
                                            Icon(
                                                modifier = innerModifier,
                                                painter = painterResource(R.drawable.ic_lightbulb),
                                                contentDescription = null
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = stringResource(R.string.settings_launcher_home_page_custom_tip),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    )

                                    if (currentPage == null) {
                                        //还没有任何自定义主页：引导去管理页新建，不做半成品页面
                                        Text(
                                            modifier = Modifier.fillMaxWidth(),
                                            text = stringResource(R.string.settings_launcher_home_page_custom_no_pages),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        //当前页面；有多个页面时点一下可以切换
                                        Box {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = MaterialTheme.shapes.large,
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                                onClick = { switchPageMenu = true }
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        modifier = Modifier.weight(1f),
                                                        text = stringResource(
                                                            R.string.home_page_manage_current_page,
                                                            currentPageName
                                                        ),
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                    if (pages.size > 1) {
                                                        Icon(
                                                            painter = painterResource(R.drawable.ic_keyboard_arrow_down),
                                                            contentDescription = stringResource(R.string.home_page_manage_switch_page)
                                                        )
                                                    }
                                                }
                                            }

                                            DropdownMenu(
                                                expanded = switchPageMenu,
                                                onDismissRequest = { switchPageMenu = false }
                                            ) {
                                                pages.forEach { page ->
                                                    val name = if (page.name.isBlank()) {
                                                        stringResource(R.string.custom_home_default_page_name)
                                                    } else {
                                                        page.name
                                                    }
                                                    DropdownMenuItem(
                                                        text = { Text(text = name) },
                                                        onClick = {
                                                            switchPageMenu = false
                                                            CustomHomePageStore.setCurrent(page.id)
                                                            eventViewModel.sendEvent(
                                                                EventViewModel.Event.HomePage.Reload
                                                            )
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        //CompositionLocal 只能在 @Composable 作用域读取，
                                        //不能写进 onClick 这类普通 lambda（否则编译报错）
                                        val localHomePageViewModel = LocalHomePageViewModel.current
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            //本地 Markdown 页面可以直接进编辑器；网络页面改链接去管理页
                                            if (currentPage.type != CustomHomePageType.Url) {
                                                FilledTonalButton(
                                                    onClick = {
                                                        localHomePageViewModel.loadCustomEditor(currentPage.id)
                                                        toHomePageEditor()
                                                    }
                                                ) {
                                                    Text(text = stringResource(R.string.home_page_manage_edit_current))
                                                }
                                            }
                                            FilledTonalButton(onClick = toHomePageManage) {
                                                Text(text = stringResource(R.string.home_page_manage_entry_title))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        //卡片式主页专属：卡片大小
                        AnimatedVisibility(visible = typeUnit.state == HomePageType.Cards) {
                            IntSliderSettingsCard(
                                modifier = Modifier.fillMaxWidth(),
                                position = CardPosition.Single,
                                unit = AllSettings.homeCardSize,
                                title = stringResource(R.string.settings_launcher_home_card_size_title),
                                summary = stringResource(R.string.settings_launcher_home_card_size_summary),
                                valueRange = AllSettings.homeCardSize.floatRange,
                                suffix = "%"
                            )
                        }
                    }
                }
            }

            //主页管理入口（28.5.1）：资讯卡片 + 自定义主页（多页面）都在独立全屏页里管理
            AnimatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = AllSettings.homeFeedEnabled,
                        title = stringResource(R.string.home_feed_settings_title),
                        summary = stringResource(R.string.home_feed_settings_summary)
                    )

                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        title = stringResource(R.string.home_page_manage_entry_title),
                        summary = stringResource(R.string.home_page_manage_entry_summary),
                        onClick = toHomePageManage,
                        trailingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                                contentDescription = null
                            )
                        }
                    )
                }
            }

            //动画设置板块
            AnimatedItem(scope) { yOffset ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) }
                ) {
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = AllSettings.launcherReduceMotion,
                        title = stringResource(R.string.settings_launcher_reduce_motion_title),
                        summary = stringResource(R.string.settings_launcher_reduce_motion_summary)
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.launcherAnimateSpeed,
                        title = stringResource(R.string.settings_launcher_animate_speed_title),
                        summary = stringResource(R.string.settings_launcher_animate_speed_summary),
                        valueRange = AllSettings.launcherAnimateSpeed.floatRange,
                        suffix = "x"
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = AllSettings.launcherAnimateExtent,
                        title = stringResource(R.string.settings_launcher_animate_extent_title),
                        summary = stringResource(R.string.settings_launcher_animate_extent_summary),
                        valueRange = AllSettings.launcherAnimateExtent.floatRange,
                        suffix = "x"
                    )

                    EnumSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = AllSettings.launcherSwapAnimateType,
                        title = stringResource(R.string.settings_launcher_swap_animate_type_title),
                        summary = stringResource(R.string.settings_launcher_swap_animate_type_summary),
                        entries = TransitionAnimationType.entries,
                        getRadioEnable = { true },
                        getRadioText = { enum ->
                            stringResource(enum.textRes)
                        }
                    )
                }
            }

        }
    }
}

@Composable
private fun CustomColorOperation(
    customColorOperation: CustomColorOperation,
    updateOperation: (CustomColorOperation) -> Unit
) {
    when (customColorOperation) {
        is CustomColorOperation.None -> {}
        is CustomColorOperation.Dialog -> {
            var tempColor by remember {
                mutableStateOf(Color(AllSettings.launcherCustomColor.getValue()))
            }
            //配色主题临时状态
            val originalStyle = remember { AllSettings.launcherCustomPaletteStyle.getValue() }
            var paletteStyle by remember {
                mutableStateOf(originalStyle)
            }

            val colorController = rememberColorPickerController(initialColor = tempColor)
            val currentColor by remember(colorController) { colorController.color }

            CustomThemeDialog(
                colorController = colorController,
                paletteStyle = paletteStyle,
                onPaletteStyleChange = { style ->
                    paletteStyle = style
                    AllSettings.launcherCustomPaletteStyle.updateState(style)
                },
                onChangeFinished = {
                    AllSettings.launcherCustomColor.updateState(currentColor.toArgb())
                },
                onCancel = {
                    //还原颜色、配色主题
                    AllSettings.launcherCustomColor.updateState(colorController.getOriginalColor().toArgb())
                    AllSettings.launcherCustomPaletteStyle.updateState(originalStyle)
                    updateOperation(CustomColorOperation.None)
                },
                onConfirm = { selectedColor ->
                    AllSettings.launcherCustomColor.save(selectedColor.toArgb())
                    AllSettings.launcherCustomPaletteStyle.save(paletteStyle)
                    updateOperation(CustomColorOperation.None)
                },
            )
        }
    }
}

@Composable
private fun CustomThemeDialog(
    colorController: ColorPickerController,
    paletteStyle: PaletteStyle,
    onPaletteStyleChange: (PaletteStyle) -> Unit,
    onChangeFinished: () -> Unit = {},
    onCancel: () -> Unit,
    onConfirm: (Color) -> Unit,
) {
    val selectedColor by colorController.color
    val selectedHex = remember(selectedColor) {
        selectedColor.toHex()
    }

    /**
     * 是否开启编辑Hex对话框
     */
    var editHex by remember {
        mutableStateOf(false)
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .heightIn(max = rememberDialogMaxHeight())
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .padding(all = 16.dp)
                    .heightIn(max = (maxHeight - 32.dp).coerceAtMost(rememberDialogMaxHeight()))
                    .wrapContentHeight(),
                shadowElevation = 3.dp,
                color = cardColor(false),
                contentColor = onCardColor(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.padding(all = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_launcher_color_theme_title),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .wrapContentHeight()
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val scrollState = rememberLazyListState()
                            //颜色风格
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fadeEdge(scrollState)
                                    .nonInteractiveScrollbar(
                                        state = scrollState.scrollIndicatorState!!,
                                        orientation = Orientation.Vertical,
                                    ),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                state = scrollState,
                            ) {
                                //标题
                                item {
                                    Text(
                                        text = stringResource(R.string.settings_launcher_color_theme_style),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                items(PaletteStyle.entries) { style ->
                                    RadioCard(
                                        selected = paletteStyle == style,
                                        text = style.name,
                                        onClick = {
                                            onPaletteStyleChange(style)
                                        }
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScrollWithBar(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HueBarPicker(
                                    modifier = Modifier
                                        .height(30.dp)
                                        .fillMaxWidth(),
                                    controller = colorController,
                                    onChangeFinished = onChangeFinished
                                )

                                //颜色预览
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    val originalColor = remember {
                                        colorController.getOriginalColor()
                                    }

                                    //初始颜色
                                    Text(
                                        text = originalColor.toHex(),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(30.dp)
                                            .background(color = originalColor)
                                    )
                                }

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    //当前颜色
                                    Text(
                                        text = selectedHex,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(30.dp)
                                                .background(color = selectedColor)
                                        )
                                        //手动编辑Hex
                                        IconButton(
                                            modifier = Modifier.size(36.dp),
                                            onClick = { editHex = true }
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_edit_outlined),
                                                contentDescription = stringResource(R.string.theme_color_picker_edit_hex)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilledTonalButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onChangeFinished()
                                onCancel()
                            }
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_cancel))
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onConfirm(selectedColor)
                            }
                        ) {
                            MarqueeText(text = stringResource(R.string.generic_confirm))
                        }
                    }
                }
            }
        }
    }

    if (editHex) {
        var value by remember {
            mutableStateOf(selectedHex)
        }
        val newColor = remember(value) {
            //尝试转换为颜色对象
            value.toColorOrNull()
        }

        SimpleEditDialog(
            title = stringResource(R.string.theme_color_picker_edit_hex),
            value = value,
            onValueChange = { new ->
                value = new
            },
            isError = newColor == null,
            supportingText = {
                if (newColor == null) {
                    Text(text = stringResource(R.string.theme_color_picker_edit_hex_invalid))
                }
            },
            onDismissRequest = { editHex = false },
            onConfirm = {
                if (newColor != null) {
                    colorController.setColor(newColor.copy(alpha = 1f))
                    editHex = false
                }
            }
        )
    }
}

private sealed interface BackgroundOperation {
    data object None : BackgroundOperation
    data object PreReset : BackgroundOperation
    data object Reset : BackgroundOperation
}

@Composable
private fun CustomBackground(
    backgroundViewModel: BackgroundViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var operation by remember { mutableStateOf<BackgroundOperation>(BackgroundOperation.None) }

    BackgroundOperation(
        operation = operation,
        changeOperation = { operation = it },
        backgroundViewModel = backgroundViewModel
    )

    val importErrorText = stringResource(R.string.error_import_image)
    val filePicker = rememberLauncherForActivityResult(
        contract = MediaPickerContract(
            allowImages = true,
            allowVideos = true,
            allowMultiple = false
        )
    ) { result ->
        if (result != null) {
            TaskSystem.submitTask(
                Task.runTask(
                    dispatcher = Dispatchers.IO,
                    task = { task ->
                        task.updateMessage(androidText(R.string.settings_launcher_background_importing))
                        backgroundViewModel.import(context, result[0] /* 取决于上面的allowMultiple，此处一定会是单个元素的列表 */)
                    },
                    onError = { th ->
                        backgroundViewModel.delete()
                        submitError(
                            ErrorViewModel.ThrowableMessage(
                                title = androidText(importErrorText),
                                message = androidText(th.getMessageOrToString())
                            )
                        )
                    }
                )
            )
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { filePicker.launch(Unit) }
                .padding(all = 16.dp),
        ) {
            TitleAndSummary(
                title = stringResource(R.string.settings_launcher_background_title),
                summary = stringResource(R.string.settings_launcher_background_summary),
            )
        }

        AnimatedVisibility(
            modifier = Modifier.padding(horizontal = 16.dp),
            visible = backgroundViewModel.isValid
        ) {
            IconTextButton(
                painter = painterResource(R.drawable.ic_restart_alt),
                text = stringResource(R.string.generic_reset),
                onClick = {
                    if (operation == BackgroundOperation.None) {
                        operation = BackgroundOperation.PreReset
                    }
                }
            )
        }
    }
}

@Composable
private fun BackgroundOperation(
    operation: BackgroundOperation,
    changeOperation: (BackgroundOperation) -> Unit,
    backgroundViewModel: BackgroundViewModel
) {
    when (operation) {
        is BackgroundOperation.None -> {}
        is BackgroundOperation.PreReset -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_reset),
                text = stringResource(R.string.settings_launcher_background_reset_message),
                onConfirm = {
                    changeOperation(BackgroundOperation.Reset)
                },
                onDismiss = {
                    changeOperation(BackgroundOperation.None)
                }
            )
        }
        is BackgroundOperation.Reset -> {
            LaunchedEffect(Unit) {
                backgroundViewModel.delete()
                changeOperation(BackgroundOperation.None)
            }
        }
    }
}