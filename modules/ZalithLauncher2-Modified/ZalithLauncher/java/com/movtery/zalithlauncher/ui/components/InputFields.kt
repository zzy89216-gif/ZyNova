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

package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.string.toSingleLine

@Composable
fun SimpleTextInputField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    hint: (@Composable () -> Unit)? = null,
    influencedByBackground: Boolean = true,
    color: Color = cardColor(influencedByBackground),
    contentColor: Color = onCardColor(),
    shape: Shape = RoundedCornerShape(percent = 50),
    blur: Int = AllSettings.backgroundBlur.state,
    contextPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    textStyle: TextStyle = TextStyle(color = contentColor).copy(fontSize = 12.sp),
    cursorBrush: Brush = SolidColor(LocalTextSelectionColors.current.handleColor),
    singleLine: Boolean = false,
    imePanEnabled: Boolean = true,
) {
    Surface(
        modifier = if (imePanEnabled) modifier.imePanAnchor() else modifier,
        color = color,
        contentColor = contentColor,
        shape = shape
    ) {
        val focusManager = LocalFocusManager.current

        BasicTextField(
            modifier = Modifier
                .wrapContentHeight()
                .backgroundGlass(blur, color, influencedByBackground)
                .padding(contextPadding),
            value = value,
            onValueChange = { new ->
                onValueChange(
                    if (singleLine) new.toSingleLine() else new
                )
            },
            textStyle = textStyle,
            cursorBrush = cursorBrush,
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus(true)
                }
            ),
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        hint?.invoke()
                    }
                    innerTextField()
                }
            }
        )
    }
}

private class SimpleTextFieldLabelScope(
    override val labelMinimizedProgress: Float
) : TextFieldLabelScope

@Composable
fun SmallOutlinedEditField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    labelPosition: TextFieldLabelPosition = TextFieldLabelPosition.Attached(),
    label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    contentColor: Color? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    textStyle: TextStyle = TextStyle(fontSize = 12.sp),
    cursorBrush: Brush = SolidColor(LocalTextSelectionColors.current.handleColor),
    keyboardOptions: KeyboardOptions? = null,
    keyboardActions: KeyboardActions? = null,
    singleLine: Boolean = false,
    /** 最少显示几行（多行输入框用，保证空内容时高度不塌） */
    minLines: Int = 1,
    /** 最多显示几行；超出后输入框内部自行滚动，不会无限长高 */
    maxLines: Int = Int.MAX_VALUE,
    /** 输入框内部内容与边框的间距（不同场景需要不同密度） */
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    interactionSource: MutableInteractionSource? = null,
    imePanEnabled: Boolean = true,
) {
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusedAsState().value
    val focusManager = LocalFocusManager.current

    val effectiveContentColor = contentColor ?: LocalContentColor.current
    val effectiveTextStyle = textStyle.copy(color = effectiveContentColor)

    val borderWidth by animateDpAsState(
        if (isFocused) 2.dp else 1.dp
    )
    val borderColor by animateColorAsState(
        if (isFocused) colors.focusedIndicatorColor else colors.unfocusedIndicatorColor
    )
    val labelScope = remember(labelPosition) {
        SimpleTextFieldLabelScope(
            if (labelPosition is TextFieldLabelPosition.Attached) 1f else 0f
        )
    }

    BasicTextField(
        modifier = if (imePanEnabled) modifier.imePanAnchor() else modifier,
        value = value,
        onValueChange = { new ->
            onValueChange(
                if (singleLine) new.toSingleLine() else new
            )
        },
        textStyle = effectiveTextStyle,
        cursorBrush = cursorBrush,
        singleLine = singleLine,
        //singleLine 为真时行数固定为 1，避免给底层传「单行 + 多行」这种矛盾参数
        minLines = if (singleLine) 1 else minLines,
        maxLines = if (singleLine) 1 else maxLines,
        keyboardOptions = keyboardOptions
            ?: if (singleLine) KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
            else KeyboardOptions.Default,
        keyboardActions = KeyboardActions(
            onDone = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onDone?.invoke(this@KeyboardActions)
            },
            onGo = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onGo?.invoke(this@KeyboardActions)
            },
            onNext = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onNext?.invoke(this@KeyboardActions)
            },
            onPrevious = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onPrevious?.invoke(this@KeyboardActions)
            },
            onSearch = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onSearch?.invoke(this@KeyboardActions)
            },
            onSend = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onSend?.invoke(this@KeyboardActions)
            }
        ),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .border(width = borderWidth, color = borderColor, shape = shape),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(contentPadding)
                ) {
                    if (label != null) {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            label(labelScope)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        leadingIcon?.invoke()

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty() && label == null) {
                                placeholder?.invoke()
                            }
                            innerTextField()
                        }

                        trailingIcon?.invoke()
                    }
                }
            }
        },
        interactionSource = interactionSource,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions? = null,
    keyboardActions: KeyboardActions? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    imePanEnabled: Boolean = true,
    /**
     * 聚焦时把占位符淡出（默认关闭）。
     *
     * 打开后：输入框为空且没聚焦时显示灰字提示，一点进去灰字就平滑消失，
     * 不会和光标、正在输入的内容挤在一起。
     */
    hidePlaceholderOnFocus: Boolean = false,
) {
    val focusManager = LocalFocusManager.current
    val effectiveInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused = effectiveInteractionSource.collectIsFocusedAsState().value
    val placeholderAlpha by animateFloatAsState(
        targetValue = if (hidePlaceholderOnFocus && isFocused) 0f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "placeholderAlpha"
    )

    OutlinedTextField(
        value = value,
        onValueChange = { string ->
            if (singleLine) {
                onValueChange(string.toSingleLine())
            } else {
                onValueChange(string)
            }
        },
        modifier = if (imePanEnabled) modifier.imePanAnchor() else modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder?.let { content ->
            {
                Box(modifier = Modifier.alpha(placeholderAlpha)) {
                    content()
                }
            }
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions
            ?: if (singleLine) KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
            else KeyboardOptions.Default,
        keyboardActions = KeyboardActions(
            onDone = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onDone?.invoke(this@KeyboardActions)
            },
            onGo = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onGo?.invoke(this@KeyboardActions)
            },
            onNext = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onNext?.invoke(this@KeyboardActions)
            },
            onPrevious = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onPrevious?.invoke(this@KeyboardActions)
            },
            onSearch = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onSearch?.invoke(this@KeyboardActions)
            },
            onSend = {
                focusManager.clearFocus(true)
                (keyboardActions ?: KeyboardActions.Default).onSend?.invoke(this@KeyboardActions)
            }
        ),
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = effectiveInteractionSource,
        shape = shape,
        colors = colors,
    )
}