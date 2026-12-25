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

package com.movtery.zalithlauncher.ui.components

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.yggdrasil.PlayerProfile

/**
 * 当前账号的 3D 人物模型预览（新版主界面启动卡片与插件主页
 * `skin_preview` 共用同一实现）。
 *
 * 渲染走 ZyNova 现有的 [PlayerSkin]（skinview3d WebView），不引入
 * 上游 Zalith Launcher 2 的 PetLib：布局层只能决定动画 / 自转 / 披风
 * 是否展示，拿不到皮肤文件、账号 id 与令牌。无账号、无皮肤文件或
 * 加载失败时 [PlayerSkin] 回退默认 Steve 皮肤，不空白、不崩溃。
 * WebView 安全口径沿用 [PlayerSkin]：只许资产虚拟域名、
 * 关闭 file/content 访问。
 *
 * @param animation 模型动画，null 表示静止（不播放动画）
 * @param autoRotate 是否缓慢自转
 * @param showCape 是否显示当前账号披风（有披风文件时）
 * @param outerLayerVisible 是否显示皮肤外层（第二层）
 * @param animationSpeed 动画速度倍数（1 = 原速）
 * @param autoRotateSpeed 自转速度倍数（默认 1.2，与旧写死值一致）
 * @param tapSquash 点按弹跳压扁（主界面默认开，见 AllSettings）
 * @param modelSound 人物模型音效（点击/压扁/动画配套，默认开）
 * @param onLongPress 长按模型回调（主界面设置面板入口）；
 * null 时不监听长按，短按/拖动/双击行为与原来一致
 */
@Composable
fun PlayerSkinPreview(
    modifier: Modifier = Modifier,
    animation: ModelAnimation? = ModelAnimation.NewIdle,
    autoRotate: Boolean = false,
    showCape: Boolean = true,
    outerLayerVisible: Boolean = true,
    animationSpeed: Float = 1f,
    autoRotateSpeed: Float = 1.2f,
    tapSquash: Boolean = false,
    modelSound: Boolean = true,
    cameraDistance: Int = 60,
    onLongPress: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    //模型/WebView 初始化失败（坏布局、设备 WebView 异常、路径未就绪）
    //只降级为占位提示，不带崩首界面与插件页
    val playerSkin = remember {
        runCatching { PlayerSkin(context) }.getOrNull()
    }
    var pageFinished by remember { mutableStateOf(false) }
    var webViewFailed by remember { mutableStateOf(false) }
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val modelDescription = stringResource(R.string.player_skin_preview_desc)

    DisposableEffect(Unit) {
        onDispose { runCatching { playerSkin?.destroy() } }
    }

    //账号切换 / 衣柜刷新 / 动画属性变化时重新加载；
    //页面未就绪时等 onPageFinished 后由本效应补上
    LaunchedEffect(
        pageFinished,
        account?.uniqueUUID,
        refreshWardrobe,
        animation,
        autoRotate,
        showCape,
        outerLayerVisible,
        animationSpeed,
        autoRotateSpeed,
        tapSquash,
        modelSound,
        cameraDistance
    ) {
        val skin = playerSkin ?: return@LaunchedEffect
        if (!pageFinished) return@LaunchedEffect
        runCatching {
            val current = account
            if (current != null && current.hasSkinFile) {
                skin.loadSkin(current.uniqueUUID, current.skinModelType)
            } else {
                //无账号 / 无皮肤文件：回退默认皮肤，模型类型有账号时仍按账号走
                skin.loadSkin(null as String?, current?.skinModelType ?: SkinModelType.NONE)
            }
            val capeFile = current?.getCapeFile()
            if (showCape && capeFile != null && capeFile.isFile) {
                capeFile.inputStream().use { skin.loadCape(it) }
            } else {
                skin.loadCape(null as PlayerProfile.Cape?)
            }
            skin.setOuterLayerVisible(outerLayerVisible)
            if (animation == null) {
                skin.stopAnim()
            } else {
                skin.startAnim(animation, animationSpeed)
            }
            skin.setAutoRotate(autoRotate, autoRotateSpeed)
            skin.setTapSquash(tapSquash)
            skin.setModelSound(modelSound)
            skin.setAzimuthAndPitch(0, 10, cameraDistance)
        }
    }

    val longPressLabel = stringResource(R.string.player_model_settings_long_press_label)
    Box(
        modifier = modifier.semantics {
            contentDescription = modelDescription
            if (currentOnLongPress != null) {
                onLongClick(label = longPressLabel) {
                    currentOnLongPress?.invoke()
                    true
                }
            }
        },
        contentAlignment = Alignment.Center
    ) {
        val skin = playerSkin
        if (skin == null || webViewFailed) {
            Text(
                text = stringResource(R.string.skin_preview_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            AndroidView(
                modifier = Modifier.matchParentSize(),
                factory = { ctx ->
                    runCatching {
                        skin.loadWebView(
                            context = ctx,
                            onPageFinished = { pageFinished = true },
                            onLongPress = if (currentOnLongPress != null) {
                                { currentOnLongPress?.invoke() }
                            } else {
                                null
                            }
                        )
                    }.getOrElse {
                        //WebView 建不起来时显示占位提示，不留空白块
                        webViewFailed = true
                        View(ctx)
                    }
                }
            )
        }
    }
}
