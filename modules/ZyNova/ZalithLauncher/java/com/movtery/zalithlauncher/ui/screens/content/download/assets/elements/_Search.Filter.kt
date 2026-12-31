/*
 * Provenance: ZyNova （原创新增）
 * Source: ZyNova module file; it also carries an upstream
 * copyright header below — upstream portions remain under their
 * original license (GPL-3.0), ZyNova material under the license below.
 * Copyright: ZyNova contributors for ZyNova material;
 * upstream authors for upstream portions (see header below).
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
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

package com.movtery.zalithlauncher.ui.screens.content.download.assets.elements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.layer_controller.utils.animateShapeAsState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.assets.platform.SearchPlatform
import com.movtery.zalithlauncher.game.download.assets.platform.Platform
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformFilterCode
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSortField
import com.movtery.zalithlauncher.game.download.assets.utils.ModTranslations
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.LittleTextLabel
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.screens.content.elements.DisabledAlpha
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween

/**
 * 搜索资源过滤器UI
 * @param enablePlatform 是否允许更改目标平台
 * @param searchPlatform 目标平台
 * @param searchName 搜索名称
 * @param searchedMcMods 搜索得到的 MCMOD 项目
 * @param searchedVersions 搜索得到的Minecraft版本号
 * @param gameVersion 游戏版本
 * @param sortField 排序方式
 * @param allCategories 可用资源类别列表
 * @param categorySourceName 类别列表的来源名；非空时在标题中标注，说明类别只作用于该来源
 * @param categories 已选择的资源类别
 * @param enableModLoader 是否启用模组加载器过滤
 * @param modloaders 可用模组加载器列表
 * @param modloader 模组加载器
 * @param onModLoaderChange 模组加载器变更时
 * @param extraFilter 额外的过滤器UI
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchFilter(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    enablePlatform: Boolean = true,
    searchPlatform: SearchPlatform,
    onPlatformChange: (SearchPlatform) -> Unit = {},
    /** 平台选择是否包含「所有」 */
    includeAllPlatform: Boolean = true,
    searchName: String,
    onSearchNameChange: (String) -> Unit = {},
    onSearch: () -> Unit,
    searchedMcMods: List<ModTranslations.McMod>,
    searchedVersions: List<String>,
    gameVersion: String,
    onGameVersionChange: (String) -> Unit = {},
    sortField: PlatformSortField,
    onSortFieldChange: (PlatformSortField) -> Unit = {},
    allCategories: List<PlatformFilterCode>,
    categorySourceName: String? = null,
    categories: List<PlatformFilterCode>,
    onCategoryChanged: (List<PlatformFilterCode>) -> Unit = {},
    enableModLoader: Boolean = true,
    modloaders: List<PlatformDisplayLabel> = emptyList(),
    modloader: PlatformDisplayLabel? = null,
    onModLoaderChange: (PlatformDisplayLabel?) -> Unit = {},
    extraFilter: (LazyListScope.() -> Unit)? = null
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SuggestionsText(
                value = searchName,
                onValueChange = onSearchNameChange,
                label = stringResource(R.string.download_assets_filter_search_name),
                onSearch = onSearch,
                suggestions = searchedMcMods,
                suggestionLabel = { item ->
                    Text(
                        item.name,
                        style = MaterialTheme.typography.labelMedium
                    )
                    //英文名/次要名称
                    if (item.subname.isNotBlank()) {
                        Text(
                            modifier = Modifier.alpha(0.7f),
                            text = item.subname,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                onSuggestionClick = { item ->
                    onSearchNameChange(
                        item.subname.ifEmpty { item.abbr }
                    )
                    onSearch()
                    onSearch()
                }
            )
        }

        item {
            SuggestionsText(
                value = gameVersion,
                onValueChange = onGameVersionChange,
                label = stringResource(R.string.download_assets_filter_game_version),
                onSearch = onSearch,
                suggestions = searchedVersions,
                suggestionLabel = { item ->
                    Text(
                        text = item,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                onSuggestionClick = { item ->
                    onGameVersionChange(item)
                    onSearch()
                }
            )
        }

        extraFilter?.invoke(this@LazyColumn)

        if (enablePlatform) {
            item {
                PlatformListLayout(
                    modifier = Modifier.fillMaxWidth(),
                    searchPlatform = searchPlatform,
                    onPlatformChange = onPlatformChange,
                    includeAll = includeAllPlatform,
                )
            }
        }

        item {
            FilterListLayout(
                modifier = Modifier.fillMaxWidth(),
                items = PlatformSortField.entries,
                selectionMode = FilterSelectionMode.Single,
                selectedItems = listOfNotNull(sortField),
                onSelectionChange = { new ->
                    new.first().takeIf { it != sortField }?.let { value ->
                        onSortFieldChange(value)
                    }
                },
                getItemLabel = { item ->
                    stringResource(item.getDisplayName())
                },
                itemLayout = { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(item.getDisplayName()),
                            style = MaterialTheme.typography.labelMedium
                        )
                        //默认排序标在选项旁
                        if (item == PlatformSortField.DOWNLOADS) {
                            LittleTextLabel(
                                text = stringResource(R.string.download_assets_filter_default),
                                shape = MaterialTheme.shapes.small
                            )
                        }
                    }
                },
                title = stringResource(R.string.sort_by),
                cancelable = false
            )
        }

        item {
            FilterListLayout(
                modifier = Modifier.fillMaxWidth(),
                items = allCategories,
                selectionMode = FilterSelectionMode.Multiple,
                selectedItems = categories,
                onSelectionChange = { news ->
                    news.takeIf { it.toSet() != categories.toSet() }?.let { value ->
                        onCategoryChanged(value)
                    }
                },
                getItemLabel = { item ->
                    stringResource(item.getDisplayName())
                },
                //类别 ID 是来源特有的：只作用于一个来源时无需标注；
                //多来源（「所有」）时类别只下发给参照来源，标题中标明该来源
                title = categorySourceName?.let { source ->
                    stringResource(
                        R.string.download_assets_filter_category_with_source,
                        stringResource(R.string.download_assets_filter_category),
                        source
                    )
                } ?: stringResource(R.string.download_assets_filter_category),
                enabled = allCategories.isNotEmpty(),
                disabledReason = stringResource(R.string.download_assets_filter_category_unavailable)
            )
        }

        if (enableModLoader) {
            item {
                FilterListLayout(
                    modifier = Modifier.fillMaxWidth(),
                    items = modloaders,
                    selectionMode = FilterSelectionMode.Single,
                    selectedItems = listOfNotNull(modloader),
                    onSelectionChange = { new ->
                        val value = new.firstOrNull()
                        if (value != modloader) onModLoaderChange(value)
                    },
                    getItemLabel = { item ->
                        item.getDisplayName()
                    },
                    title = stringResource(R.string.download_assets_filter_modloader)
                )
            }
        }
    }
}



enum class FilterSelectionMode {
    /**
     * 一次性只能选择一个项
     */
    Single,

    /**
     * 支持选择更多项
     */
    Multiple
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <E> SuggestionsText(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    onSearch: () -> Unit,
    suggestions: List<E>,
    suggestionLabel: @Composable FlowRowScope.(E) -> Unit,
    onSuggestionClick: (E) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusedAsState().value
    val showSuggestions = isFocused && suggestions.isNotEmpty()
    ExposedDropdownMenuBox(
        expanded = showSuggestions,
        onExpandedChange = {
            focusManager.clearFocus(false)
        }
    ) {
        val fieldShape by animateShapeAsState(
            if (showSuggestions) RoundedCornerShape(
                topStart = 12.dp, topEnd = 12.dp,
                bottomStart = 0.dp, bottomEnd = 0.dp
            )
            else RoundedCornerShape(12.dp)
        )
        OwnOutlinedTextField(
            modifier = modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            value = value,
            onValueChange = onValueChange,
            shape = fieldShape,
            label = {
                Text(text = label)
            },
            trailingIcon = {
                IconButton(
                    onClick = onSearch
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = stringResource(R.string.generic_search)
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    onSearch()
                }
            ),
            interactionSource = interactionSource
        )

        ExposedDropdownMenu(
            expanded = showSuggestions,
            onDismissRequest = {
                focusManager.clearFocus(false)
            },
            shape = RoundedCornerShape(
                topStart = 0.dp, topEnd = 0.dp,
                bottomStart = 12.dp, bottomEnd = 12.dp,
            )
        ) {
            suggestions.forEach { item ->
                DropdownMenuItem(
                    text = {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            suggestionLabel(item)
                        }
                    },
                    onClick = {
                        onSuggestionClick(item)
                        focusManager.clearFocus(false)
                    }
                )
            }
        }
    }
}

/**
 * 基础过滤器UI，已经配置好合适的颜色和形状
 */
@Composable
fun BaseFilterLayout(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    influencedByBackground: Boolean = true,
    color: Color = cardColor(influencedByBackground),
    contentColor: Color = onCardColor(),
    blur: Int = AllSettings.backgroundBlur.state,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    @Composable
    fun Content() {
        Column(
            modifier = Modifier.backgroundGlass(blur, color, influencedByBackground)
        ) { content() }
    }

    if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
            onClick = onClick,
        ) { Content() }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
        ) { Content() }
    }
}

/**
 * 列表过滤器UI
 */
@Composable
fun <E> FilterListLayout(
    title: String,
    items: List<E>,
    selectionMode: FilterSelectionMode,
    selectedItems: List<E>,
    onSelectionChange: (List<E>) -> Unit,
    getItemLabel: @Composable (E) -> String,
    modifier: Modifier = Modifier,
    selectedLabel: @Composable FlowRowScope.(E) -> Unit = { item ->
        LittleTextLabel(
            text = getItemLabel(item),
            shape = MaterialTheme.shapes.small
        )
    },
    itemLayout: @Composable (E) -> Unit = { item ->
        Text(
            text = getItemLabel(item),
            style = MaterialTheme.typography.labelMedium
        )
    },
    cancelable: Boolean = true,
    maxListHeight: Dp = 200.dp,
    enabled: Boolean = true,
    disabledReason: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    val selected = selectedItems.isNotEmpty()
    val isSingle = selectionMode == FilterSelectionMode.Single

    BaseFilterLayout(modifier = modifier.alpha(if (enabled) 1f else DisabledAlpha)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FilterHeader(
                title = title,
                expanded = expanded,
                selected = selected,
                selectedLabels = {
                    if (selectedItems.isEmpty()) {
                        LittleTextLabel(
                            text = stringResource(R.string.download_assets_filter_none),
                            shape = MaterialTheme.shapes.small
                        )
                    } else {
                        selectedItems.forEach { item ->
                            selectedLabel(item)
                        }
                    }
                },
                cancelable = cancelable && enabled,
                onExpandToggle = { if (enabled) expanded = !expanded },
                onClear = { onSelectionChange(emptyList()) }
            )
            if (!enabled && disabledReason != null) {
                Text(
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                    text = disabledReason,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = getAnimateTween()),
                exit = shrinkVertically(animationSpec = getAnimateTween()) + fadeOut()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxListHeight)
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(items) { item ->
                        val isSelected = selectedItems.contains(item)
                        FilterListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(all = 4.dp),
                            selected = isSelected,
                            selectionMode = selectionMode,
                            onCheckedChange = { checked ->
                                val newSelection = when {
                                    isSingle && checked -> listOf(item)
                                    !isSingle && checked -> selectedItems + item
                                    !isSingle && !checked -> selectedItems - item
                                    else -> emptyList()
                                }
                                onSelectionChange(newSelection)
                            },
                            itemLayout = {
                                itemLayout(item)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlatformListLayout(
    searchPlatform: SearchPlatform,
    onPlatformChange: (SearchPlatform) -> Unit,
    modifier: Modifier = Modifier,
    /** 是否包含「所有」选项；按 ID 搜索等场景只需要具体来源 */
    includeAll: Boolean = true
) {
    FilterListLayout(
        modifier = modifier,
        items = if (includeAll) SearchPlatform.entries else SearchPlatform.entries.filter { !it.isAll },
        selectionMode = FilterSelectionMode.Single,
        selectedItems = listOfNotNull(searchPlatform),
        onSelectionChange = { new ->
            new.first().takeIf { it != searchPlatform }?.let { value ->
                onPlatformChange(value)
            }
        },
        getItemLabel = { item ->
            item.displayName
        },
        selectedLabel = { item ->
            val concrete = item.platform
            if (concrete == null) {
                //「所有」没有具体的平台标识，直接显示文字
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        text = stringResource(item.textRes),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            } else {
                PlatformIdentifier(
                    platform = concrete,
                    shape = MaterialTheme.shapes.small
                )
            }
        },
        itemLayout = { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item.platform?.let { concrete ->
                    Icon(
                        modifier = Modifier.size(14.dp),
                        painter = painterResource(concrete.getDrawable()),
                        contentDescription = concrete.displayName
                    )
                }
                Text(
                    text = stringResource(item.textRes),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        title = stringResource(R.string.download_assets_filter_search_platform),
        cancelable = false,
        maxListHeight = 320.dp
    )
}

@Composable
private fun FilterHeader(
    title: String,
    expanded: Boolean,
    selected: Boolean,
    selectedLabels: @Composable FlowRowScope.() -> Unit,
    cancelable: Boolean,
    onExpandToggle: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onExpandToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                modifier = Modifier.animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = selectedLabels
            )
        }

        Row(
            modifier = Modifier.padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val rotation by animateFloatAsState(
                targetValue = if (expanded) -180f else 0f,
                animationSpec = getAnimateTween()
            )
            Icon(
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotation),
                painter = painterResource(R.drawable.ic_arrow_drop_down_rounded),
                contentDescription = stringResource(
                    if (expanded) R.string.generic_collapse else R.string.generic_expand
                )
            )
            AnimatedVisibility(
                visible = selected && cancelable
            ) {
                IconButton(
                    onClick = {
                        if (selected && cancelable) onClear()
                    }
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.ic_deselect),
                        contentDescription = stringResource(R.string.generic_clear)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterListItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    selectionMode: FilterSelectionMode,
    itemLayout: @Composable () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    val onClick = {
        val newValue = if (selectionMode == FilterSelectionMode.Multiple) !selected else true
        onCheckedChange(newValue)
    }

    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (selectionMode) {
            FilterSelectionMode.Single -> RadioButton(selected = selected, onClick = onClick)
            FilterSelectionMode.Multiple -> Checkbox(checked = selected, onCheckedChange = onCheckedChange)
        }
        itemLayout()
    }
}
