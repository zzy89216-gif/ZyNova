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
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.home.dsl

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.movtery.zalithlauncher.ui.components.BackgroundCard

/**
 * 首界面外壳 UI（实验性）：侧边栏、顶栏、悬浮启动按钮。
 * 只在首界面渲染；进入下载/设置等二级页面由导航切走，天然恢复官方布局。
 * 导航项只能跳转官方页面，不能替换或嵌入其内容。
 */
data class ShellCallbacks(
    val onNav: (String) -> Unit = {},
    val onAction: (action: String, instance: String?, id: String?) -> Unit = { _, _, _ -> },
    val onLaunch: () -> Unit = {}
)

private val NAV_LABELS = mapOf(
    "home" to "主页",
    "instances" to "实例",
    "download" to "下载",
    "plugins" to "插件",
    "settings" to "设置",
    "favorites" to "收藏",
    "multiplayer" to "联机",
    "account" to "账号"
)

private val NAV_GLYPHS = mapOf(
    "home" to "⌂",
    "instances" to "▦",
    "download" to "↓",
    "plugins" to "✦",
    "settings" to "⚙",
    "favorites" to "★",
    "multiplayer" to "◎",
    "account" to "◉"
)

@Composable
private fun ShellNavItemView(
    item: ShellNavItem,
    labels: Boolean,
    icons: Boolean,
    modifier: Modifier = Modifier,
    callbacks: ShellCallbacks
) {
    val label = item.text ?: item.nav?.let { NAV_LABELS[it] } ?: "按钮"
    val glyph = item.nav?.let { NAV_GLYPHS[it] }
    Box(modifier = modifier) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                when {
                    item.action != null ->
                        callbacks.onAction(item.action, item.instance, item.id)
                    item.nav != null -> callbacks.onNav(item.nav)
                    item.id != null ->
                        callbacks.onAction("plugin_callback", null, item.id)
                }
            }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icons && glyph != null) {
            Text(text = glyph, fontSize = 20.sp, textAlign = TextAlign.Center)
        }
        if (labels || glyph == null || !icons) {
            Text(
                text = label,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
    item.badge?.let { badge ->
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.error)
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = badge,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onError,
                maxLines = 1
            )
        }
    }
    }
}

/** 侧边栏：left/right 竖排，top/bottom 横排，hidden 不渲染（调用方控制）。 */
@Composable
fun ShellSidebarBar(
    sidebar: ShellSidebar,
    callbacks: ShellCallbacks,
    modifier: Modifier = Modifier
) {
    val horizontal = sidebar.position == "top" || sidebar.position == "bottom"
    BackgroundCard(
        modifier = modifier.then(
            if (horizontal) Modifier.fillMaxWidth()
            else Modifier.width(sidebar.width.dp).fillMaxHeight()
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        if (horizontal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                sidebar.items.forEach { item ->
                    ShellNavItemView(
                        item, sidebar.labels, sidebar.icons,
                        Modifier.weight(1f), callbacks
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 12.dp, horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                sidebar.items.forEach { item ->
                    ShellNavItemView(
                        item, sidebar.labels, sidebar.icons,
                        Modifier.fillMaxWidth(), callbacks
                    )
                }
            }
        }
    }
}

/** 顶栏：标题 + 右侧动作项（导航或自定义按钮）。 */
@Composable
fun ShellTopBarView(
    topBar: ShellTopBar,
    callbacks: ShellCallbacks,
    modifier: Modifier = Modifier
) {
    if (!topBar.show) return
    BackgroundCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topBar.title ?: "ZyNova",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            topBar.actions.forEach { item ->
                ShellNavItemView(item, labels = true, icons = true, callbacks = callbacks)
            }
        }
    }
}

/** 悬浮启动按钮（bottom_right/bottom_left/bottom_center 时叠在首界面上）。 */
@Composable
fun ShellLaunchButtonView(
    launchButton: ShellLaunchButton,
    callbacks: ShellCallbacks,
    modifier: Modifier = Modifier
) {
    val height = when (launchButton.size) {
        "small" -> 44.dp
        "large" -> 68.dp
        else -> 56.dp
    }
    val fontSize = when (launchButton.size) {
        "small" -> 15.sp
        "large" -> 20.sp
        else -> 17.sp
    }
    var menuExpanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
    Button(
        onClick = {
            when (launchButton.action) {
                "launch_instance" -> callbacks.onAction(
                    "launch_instance", launchButton.instance, null
                )
                "launch_recent" -> callbacks.onAction("launch_recent", null, null)
                else -> callbacks.onLaunch()
            }
        },
        shape = RoundedCornerShape(launchButton.radius.dp),
        colors = launchButton.color?.let {
            ButtonDefaults.buttonColors(containerColor = parseColor(it))
        } ?: ButtonDefaults.buttonColors(),
        modifier = Modifier
            .height(height)
            .combinedClickable(
                onClick = {
                    when (launchButton.action) {
                        "launch_instance" -> callbacks.onAction(
                            "launch_instance", launchButton.instance, null
                        )
                        "launch_recent" ->
                            callbacks.onAction("launch_recent", null, null)
                        else -> callbacks.onLaunch()
                    }
                },
                onLongClick = {
                    if (launchButton.longPressItems.isNotEmpty()) {
                        menuExpanded = true
                    }
                }
            )
    ) {
        Text(
            text = launchButton.text,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
    }
    DropdownMenu(
        expanded = menuExpanded,
        onDismissRequest = { menuExpanded = false }
    ) {
        launchButton.longPressItems.forEach { item ->
            DropdownMenuItem(
                text = {
                    Text(item.text ?: item.nav?.let { NAV_LABELS[it] } ?: "按钮")
                },
                onClick = {
                    menuExpanded = false
                    when {
                        item.action != null -> callbacks.onAction(
                            item.action, item.instance, item.id
                        )
                        item.nav != null -> callbacks.onNav(item.nav)
                        item.id != null -> callbacks.onAction(
                            "plugin_callback", null, item.id
                        )
                    }
                }
            )
        }
    }
    }
}

/**
 * 外壳宿主：按 shell 配置组装顶栏/侧边栏/内容/悬浮启动按钮。
 * [sidebarContent] 是官方操作卡（账号/版本/启动），仅在启动按钮
 * 位置为 sidebar 时保留；home_only 与悬浮位置时不渲染它，
 * 首界面只剩用户外壳 + 主页布局（设置入口由校验护栏保证存在）。
 */
@Composable
fun HomeShellHost(
    shell: HomeShell,
    callbacks: ShellCallbacks,
    modifier: Modifier = Modifier,
    sidebarContent: @Composable (Modifier) -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Box(
        modifier = modifier.then(
            shell.background?.let { Modifier.background(parseColor(it)) }
                ?: Modifier
        )
    ) {
        shell.backgroundImage?.let { imageUrl ->
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (shell.backgroundBlur > 0) {
                            Modifier.blur(shell.backgroundBlur.dp)
                        } else {
                            Modifier
                        }
                    )
            )
        }
        if (shell.backgroundDim > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = shell.backgroundDim / 100f))
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            if (shell.topBar.show) {
                ShellTopBarView(
                    shell.topBar, callbacks,
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            if (shell.sidebar.position == "top") {
                ShellSidebarBar(
                    shell.sidebar, callbacks,
                    Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (shell.sidebar.position == "left") {
                    ShellSidebarBar(
                        shell.sidebar, callbacks,
                        Modifier.padding(vertical = 8.dp)
                    )
                }
                content(Modifier.weight(1f).fillMaxHeight())
                if (shell.sidebar.position == "right") {
                    ShellSidebarBar(
                        shell.sidebar, callbacks,
                        Modifier.padding(vertical = 8.dp)
                    )
                }
                if (shell.launchButton.position == "sidebar") {
                    sidebarContent(
                        Modifier
                            .width(300.dp)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp)
                    )
                }
            }
            if (shell.sidebar.position == "bottom") {
                ShellSidebarBar(
                    shell.sidebar, callbacks,
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            } else {
                Spacer(Modifier.height(4.dp))
            }
        }
        when (shell.launchButton.position) {
            "bottom_right" -> ShellLaunchButtonView(
                shell.launchButton, callbacks,
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 20.dp,
                        bottom = if (shell.sidebar.position == "bottom") 96.dp else 24.dp
                    )
            )
            "bottom_left" -> ShellLaunchButtonView(
                shell.launchButton, callbacks,
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = 20.dp,
                        bottom = if (shell.sidebar.position == "bottom") 96.dp else 24.dp
                    )
            )
            "bottom_center" -> ShellLaunchButtonView(
                shell.launchButton, callbacks,
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        bottom = if (shell.sidebar.position == "bottom") 96.dp else 24.dp
                    )
            )
        }
    }
}
