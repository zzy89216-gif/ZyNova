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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.yggdrasil.PlayerProfile
import com.movtery.zalithlauncher.game.favorites.FavoriteEntry
import com.movtery.zalithlauncher.game.favorites.FavoriteStore
import com.movtery.zalithlauncher.game.home.HomeDataProvider
import com.movtery.zalithlauncher.game.home.HomeInstance
import com.movtery.zalithlauncher.game.home.HomeWorld
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.plugin.PluginRegistry
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.ModelAnimation
import com.movtery.zalithlauncher.ui.components.PlayerSkin
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** DSL 主页动作回调：全部由宿主实现，布局数据只能选白名单动作。 */
data class HomeDslCallbacks(
    val onLaunchVersion: (Version?) -> Unit = {},
    val onPlayWorld: (Version, String) -> Unit = { _, _ -> },
    val onOpenInstances: () -> Unit = {},
    val onOpenDownload: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onOpenPluginPage: () -> Unit = {},
    val onPluginCallback: (String) -> Unit = {},
    /** 长按主页空白恢复默认（用户布局时清掉，插件布局时由宿主提示）。 */
    val onRestoreDefault: () -> Unit = {}
)

private data class HomeDslData(
    val instances: List<HomeInstance> = emptyList(),
    val recent: List<HomeWorld> = emptyList(),
    val favorites: List<FavoriteEntry> = emptyList(),
    val loaded: Boolean = false
)

/**
 * DSL 主页渲染入口。解析失败不崩：展示人话错误卡 + [fallback] 默认主页。
 * 数据只取非敏感项；插件卡片区保留在布局下方，旧插件不受影响。
 */
@Composable
fun DslHomePage(
    modifier: Modifier = Modifier,
    active: ActiveHomeLayout,
    callbacks: HomeDslCallbacks,
    fallback: @Composable () -> Unit
) {
    val parsed = remember(active.json) {
        runCatching { HomeDsl.parse(active.json) }
    }
    val layout = parsed.getOrNull()
    if (layout == null) {
        Column(modifier = modifier.fillMaxWidth()) {
            BackgroundCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.home_dsl_broken_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = parsed.exceptionOrNull()?.message
                            ?: stringResource(R.string.home_dsl_broken_generic),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.home_dsl_broken_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            fallback()
        }
        return
    }

    var reloadToken by remember { mutableIntStateOf(0) }
    var data by remember { mutableStateOf(HomeDslData()) }
    LaunchedEffect(reloadToken) {
        val instances = runCatching { HomeDataProvider.instances() }
            .getOrDefault(emptyList())
        val recent = runCatching {
            HomeDataProvider.allWorlds().sortedByDescending { it.lastPlayedMillis }
                .take(24)
        }.getOrDefault(emptyList())
        val favorites = runCatching { FavoriteStore.list() }
            .getOrDefault(emptyList())
        data = HomeDslData(instances, recent, favorites, loaded = true)
    }

    val vars = mapOf(
        "version" to BuildConfig.VERSION_NAME,
        "instance_count" to data.instances.size.toString(),
        "recent_name" to (data.recent.firstOrNull()?.name ?: "还没有")
    )
    val effectiveCallbacks = callbacks.copy(
        onPluginCallback = { id ->
            if (active is ActiveHomeLayout.Plugin) {
                PluginManager.onHomeLayoutButtonClicked(active.pluginPackage, id)
            } else {
                callbacks.onPluginCallback(id)
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                layout.background?.let { Modifier.background(parseColor(it)) }
                    ?: Modifier
            )
            .combinedClickable(
                onClick = {},
                onLongClick = callbacks.onRestoreDefault
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        layout.warnings.forEach { warning ->
            Text(
                text = "⚠ $warning",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        layout.nodes.forEach { node ->
            RenderNode(node, data, vars, effectiveCallbacks) { reloadToken++ }
        }
        PluginCardsCompatSection()
    }
}

@Composable
private fun RenderNode(
    node: HomeNode,
    data: HomeDslData,
    vars: Map<String, String>,
    callbacks: HomeDslCallbacks,
    onRefresh: () -> Unit
) {
    val visible = when (node.showWhen) {
        null, "always" -> true
        "has_recent" -> data.recent.isNotEmpty()
        "has_instances" -> data.instances.isNotEmpty()
        "has_favorites" -> data.favorites.isNotEmpty()
        else -> true
    }
    if (!visible) return

    fun dispatch(action: String?, instance: String? = null, id: String? = null) {
        when (action) {
            "launch_recent" -> data.recent.firstOrNull()?.let {
                callbacks.onPlayWorld(it.instance, it.save.saveFile.name)
            } ?: callbacks.onLaunchVersion(null)
            "launch_instance" -> {
                val version = VersionsManager.versions.value.firstOrNull {
                    it.getVersionName() == instance
                }
                callbacks.onLaunchVersion(version)
            }
            "open_instances" -> callbacks.onOpenInstances()
            "open_download" -> callbacks.onOpenDownload()
            "open_settings" -> callbacks.onOpenSettings()
            "open_plugin_page" -> callbacks.onOpenPluginPage()
            "refresh" -> onRefresh()
            "plugin_callback" -> id?.let { callbacks.onPluginCallback(it) }
            null -> id?.let { callbacks.onPluginCallback(it) }
        }
    }

    val align = when (node.align) {
        "center" -> Alignment.CenterHorizontally
        "end" -> Alignment.End
        else -> Alignment.Start
    }
    val textAlign = when (node.align) {
        "center" -> TextAlign.Center
        "end" -> TextAlign.End
        else -> TextAlign.Start
    }
    val gap = (node.gap ?: 12).dp
    val padding = (node.padding ?: 0).dp

    @Composable
    fun Children() {
        node.children.forEach { child ->
            RenderNode(child, data, vars, callbacks, onRefresh)
        }
    }

    if (node.animate != null) {
        var shown by remember(node) { mutableStateOf(false) }
        LaunchedEffect(node) { shown = true }
        AnimatedVisibility(
            visible = shown,
            enter = if (node.animate == "slide") {
                fadeIn() + slideInVertically { it / 3 }
            } else {
                fadeIn()
            }
        ) {
            RenderNode(node.copy(animate = null), data, vars, callbacks, onRefresh)
        }
        return
    }

    when (node.type) {
        "title", "text" -> Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = align
        ) {
            Text(
                text = HomeDsl.renderText(node.text ?: "", vars),
                style = if (node.type == "title") {
                    MaterialTheme.typography.headlineSmall
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                fontSize = node.textSize?.sp
                    ?: if (node.type == "title") 24.sp else 15.sp,
                fontWeight = if (node.type == "title") FontWeight.Bold else null,
                color = node.color?.let { parseColor(it) }
                    ?: MaterialTheme.colorScheme.onSurface,
                textAlign = textAlign,
                modifier = Modifier.padding(padding)
            )
        }
        "clock" -> {
            var now by remember { mutableStateOf(Date()) }
            LaunchedEffect(Unit) {
                while (true) {
                    now = Date()
                    delay(20_000)
                }
            }
            val time = remember(now) {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            }
            val date = remember(now) {
                SimpleDateFormat("M月d日 EEEE", Locale.getDefault()).format(now)
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = align
            ) {
                Text(
                    text = time,
                    fontSize = (node.textSize ?: 40).sp,
                    fontWeight = FontWeight.Bold,
                    color = node.color?.let { parseColor(it) }
                        ?: MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = node.text?.let { HomeDsl.renderText(it, vars) } ?: date,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        "button" -> Button(
            onClick = { dispatch(node.action, node.instance, node.id) },
            shape = RoundedCornerShape((node.radius ?: 14).dp),
            colors = node.background?.let {
                ButtonDefaults.buttonColors(containerColor = parseColor(it))
            } ?: ButtonDefaults.buttonColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
        ) {
            Text(
                text = HomeDsl.renderText(node.text ?: "按钮", vars),
                fontSize = (node.textSize ?: 16).sp,
                color = node.color?.let { parseColor(it) } ?: Color.Unspecified
            )
        }
        "column" -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(node.background?.let {
                    Modifier.background(parseColor(it), RoundedCornerShape((node.radius ?: 0).dp))
                } ?: Modifier)
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(gap),
            horizontalAlignment = align
        ) { Children() }
        "row" -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            node.children.forEach { child ->
                Box(modifier = Modifier.weight(1f)) {
                    RenderNode(child, data, vars, callbacks, onRefresh)
                }
            }
        }
        "grid" -> {
            val columns = node.columns ?: 2
            Column(
                modifier = Modifier.fillMaxWidth().padding(padding),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                node.children.chunked(columns).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        rowItems.forEach { child ->
                            Box(modifier = Modifier.weight(1f)) {
                                RenderNode(child, data, vars, callbacks, onRefresh)
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        "card" -> BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape((node.radius ?: 16).dp)
        ) {
            Column(
                modifier = Modifier.padding((node.padding ?: 16).dp),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                node.text?.let {
                    Text(
                        text = HomeDsl.renderText(it, vars),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Children()
            }
        }
        "recent" -> ItemGrid(
            items = data.recent.take(node.count ?: 4).map {
                it.name to it.instance.getVersionName()
            },
            columns = node.columns ?: 2,
            emptyText = "还没有最近游玩，启动一次游戏后这里会出现。",
            onClick = { index ->
                data.recent.getOrNull(index)?.let {
                    callbacks.onPlayWorld(it.instance, it.save.saveFile.name)
                }
            }
        )
        "instances" -> ItemGrid(
            items = data.instances.take(node.count ?: 12).map {
                it.instance.getVersionName() to
                    listOfNotNull(it.minecraftVersion, it.loaderName)
                        .joinToString(" · ")
            },
            columns = node.columns ?: 3,
            emptyText = "还没有实例，点下载装一个吧。",
            onClick = { index ->
                data.instances.getOrNull(index)?.let {
                    callbacks.onLaunchVersion(it.instance)
                }
            }
        )
        "favorites" -> ItemGrid(
            items = data.favorites.take(node.count ?: 6).map {
                it.name to it.source
            },
            columns = node.columns ?: 2,
            emptyText = "收藏还是空的。",
            onClick = { callbacks.onOpenDownload() }
        )
        "search" -> {
            var query by remember { mutableStateOf("") }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(HomeDsl.renderText(node.text ?: "搜索游戏、模组、整合包", vars))
                },
                singleLine = true,
                shape = RoundedCornerShape((node.radius ?: 14).dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { callbacks.onOpenDownload() }
            )
        }
        "spacer" -> Spacer(Modifier.height((node.padding ?: 12).dp))
        "divider" -> HorizontalDivider(
            color = node.color?.let { parseColor(it) }
                ?: MaterialTheme.colorScheme.outlineVariant
        )
        "image" -> AsyncImage(
            model = node.src,
            contentDescription = node.text,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape((node.radius ?: 16).dp))
        )
        "tabs" -> {
            //首界面内页签：children 每个是一页，text 是页签标题
            var selected by remember(node) { mutableIntStateOf(0) }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    node.children.forEachIndexed { index, child ->
                        val isSelected = index == selected
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .clickable { selected = index }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = HomeDsl.renderText(
                                    child.text ?: "页签${index + 1}", vars
                                ),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                node.children.getOrNull(selected)?.let { page ->
                    //页签页本身是 card/column 时渲染其 children，避免标题重复
                    if (page.children.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                            page.children.forEach { child ->
                                RenderNode(child, data, vars, callbacks, onRefresh)
                            }
                        }
                    } else {
                        RenderNode(page.copy(text = null), data, vars, callbacks, onRefresh)
                    }
                }
            }
        }
        "canvas" -> DslCanvas(node, vars)
        "skin_preview" -> SkinPreviewNode(node)
        "progress" -> Column(modifier = Modifier.fillMaxWidth()) {
            node.text?.let {
                Text(
                    text = HomeDsl.renderText(it, vars),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(6.dp))
            }
            if (node.value != null) {
                LinearProgressIndicator(
                    progress = { node.value / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ItemGrid(
    items: List<Pair<String, String>>,
    columns: Int,
    emptyText: String,
    onClick: (Int) -> Unit
) {
    if (items.isEmpty()) {
        Text(
            text = emptyText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.withIndex().chunked(columns).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { (index, item) ->
                    BackgroundCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        onClick = { onClick(index) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = item.first,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.second.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.second,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** 旧插件主页卡片兼容区：DSL 主页下方照常展示，不因换主页丢插件。 */
@Composable
private fun PluginCardsCompatSection() {
    val cards by PluginRegistry.cards.collectAsStateWithLifecycle()
    if (cards.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.plugin_home_section),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        cards.forEach { registered ->
            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                onClick = {
                    PluginManager.onCardClicked(
                        registered.pluginPackage, registered.card.id
                    )
                }
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = registered.card.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    registered.card.subtitle?.takeIf { it.isNotEmpty() }?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = stringResource(R.string.plugin_from) + " " +
                            registered.pluginLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 画布组件：绘制指令坐标 0..100 归一化到画布宽高。
 * rect/circle/line/path/text 走 Canvas，image 叠加 AsyncImage 定位。
 */
@Composable
private fun DslCanvas(node: HomeNode, vars: Map<String, String>) {
    val textMeasurer = rememberTextMeasurer()
    val defaultColor = MaterialTheme.colorScheme.primary
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height((node.height ?: 180).dp)
            .clip(RoundedCornerShape((node.radius ?: 16).dp))
            .then(node.background?.let { Modifier.background(parseColor(it)) }
                ?: Modifier)
    ) {
        val canvasWidth = maxWidth
        Canvas(modifier = Modifier.fillMaxWidth().height((node.height ?: 180).dp)) {
            fun px(x: Float) = size.width * x / 100f
            fun py(y: Float) = size.height * y / 100f
            node.draw.forEach { cmd ->
                val color = cmd.color?.let { parseColor(it) } ?: defaultColor
                when (cmd.shape) {
                    "rect" -> drawRect(
                        color = color,
                        topLeft = Offset(px(cmd.x), py(cmd.y)),
                        size = Size(px(cmd.w), py(cmd.h))
                    )
                    "circle" -> drawCircle(
                        color = color,
                        radius = px(cmd.w) / 2f,
                        center = Offset(px(cmd.x), py(cmd.y))
                    )
                    "line", "path" -> {
                        if (cmd.points.size >= 2) {
                            val path = Path().apply {
                                moveTo(px(cmd.points[0].first), py(cmd.points[0].second))
                                cmd.points.drop(1).forEach {
                                    lineTo(px(it.first), py(it.second))
                                }
                            }
                            drawPath(path, color, style = Stroke(width = 3f))
                        }
                    }
                    "text" -> cmd.text?.let { raw ->
                        val layout = textMeasurer.measure(
                            text = HomeDsl.renderText(raw, vars),
                            style = androidx.compose.ui.text.TextStyle(
                                color = color,
                                fontSize = (cmd.textSize ?: 14).sp
                            )
                        )
                        drawText(layout, topLeft = Offset(px(cmd.x), py(cmd.y)))
                    }
                }
            }
        }
        node.draw.filter { it.shape == "image" }.forEach { cmd ->
            AsyncImage(
                model = cmd.src,
                contentDescription = cmd.text,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(
                        start = canvasWidth * cmd.x / 100f,
                        top = ((node.height ?: 180) * cmd.y / 100f).dp
                    )
                    .size(
                        width = canvasWidth * cmd.w / 100f,
                        height = ((node.height ?: 180) * cmd.h / 100f).dp
                    )
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

/**
 * 皮肤 3D 模型组件（skin_preview）：宿主用现成 PlayerSkin（skinview3d
 * WebView）渲染当前选中账号的皮肤与披风。插件/布局只能声明
 * height/animation/rotate/cape 样式，拿不到皮肤文件、账号 id 与令牌；
 * 无账号、无皮肤文件或加载失败时 PlayerSkin 回退默认 Steve，不空白不崩。
 * 只在首界面布局流内渲染，不绝对定位，不盖侧边栏/启动按钮/设置入口。
 * WebView 安全口径沿用 PlayerSkin：只许资产虚拟域名、关 file/content 访问。
 */
@Composable
private fun SkinPreviewNode(node: HomeNode) {
    val context = LocalContext.current
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val playerSkin = remember { PlayerSkin(context) }
    var pageFinished by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { playerSkin.destroy() }
    }

    //账号切换/衣柜刷新/布局属性变化时重新加载；页面未就绪时等 onPageFinished 后由本效应补上
    LaunchedEffect(
        pageFinished,
        account?.uniqueUUID,
        refreshWardrobe,
        node.animation,
        node.rotate,
        node.cape
    ) {
        if (!pageFinished) return@LaunchedEffect
        runCatching {
            val current = account
            if (current != null && current.hasSkinFile) {
                playerSkin.loadSkin(current.uniqueUUID, current.skinModelType)
            } else {
                playerSkin.loadSkin(null as String?, current?.skinModelType ?: SkinModelType.NONE)
            }
            val capeFile = current?.getCapeFile()
            if (node.cape != false && capeFile != null && capeFile.isFile) {
                capeFile.inputStream().use { playerSkin.loadCape(it) }
            } else {
                playerSkin.loadCape(null as PlayerProfile.Cape?)
            }
            when (node.animation ?: "idle") {
                "none" -> playerSkin.stopAnim()
                "walk" -> playerSkin.startAnim(ModelAnimation.Walking)
                "run" -> playerSkin.startAnim(ModelAnimation.Running)
                "fly" -> playerSkin.startAnim(ModelAnimation.Flying)
                "wave" -> playerSkin.startAnim(ModelAnimation.Wave)
                "crouch" -> playerSkin.startAnim(ModelAnimation.Crouch)
                "hit" -> playerSkin.startAnim(ModelAnimation.Hit)
                else -> playerSkin.startAnim(ModelAnimation.NewIdle)
            }
            playerSkin.setAutoRotate(node.rotate == true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((node.height ?: 300).dp)
            .clip(RoundedCornerShape((node.radius ?: 16).dp))
            .then(node.background?.let { Modifier.background(parseColor(it)) }
                ?: Modifier)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth().height((node.height ?: 300).dp),
            factory = { ctx ->
                playerSkin.loadWebView(ctx) { pageFinished = true }
            }
        )
    }
}

internal fun parseColor(hex: String): Color {
    val clean = hex.removePrefix("#")
    val value = clean.toLong(16)
    return if (clean.length == 6) {
        Color(0xFF000000 or value)
    } else {
        Color(value)
    }
}
