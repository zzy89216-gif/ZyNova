/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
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

package com.movtery.zalithlauncher.ui.screens.main.card_home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.home.HomeDataProvider
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.plugin.PluginRegistry
import com.movtery.zalithlauncher.game.home.HomeInstance
import com.movtery.zalithlauncher.game.home.HomeLayoutStore
import com.movtery.zalithlauncher.game.home.HomeServer
import com.movtery.zalithlauncher.game.home.HomeWorld
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomeButtonMaterial
import com.movtery.zalithlauncher.ui.components.HomeMaterialButton
import com.movtery.zalithlauncher.ui.components.HomeMaterialChip
import com.movtery.zalithlauncher.ui.screens.main.home_feed.HomeFeedSection
import com.movtery.zalithlauncher.ui.screens.main.custom_home.MarkdownBlock
import com.movtery.zalithlauncher.ui.components.homeButtonTextStyle
import com.movtery.zalithlauncher.ui.components.ReorderState
import com.movtery.zalithlauncher.ui.components.rememberHomeButtonMaterial
import com.movtery.zalithlauncher.ui.components.reorderItem
import com.movtery.zalithlauncher.ui.components.rememberReorderState
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.logging.Logger

private const val TAG = "CardHomePage"

/** 主页顶部「最近游玩的 4 个世界」数量 */
private const val RECENT_WORLDS_LIMIT = 4

/**
 * 主页数据的**跨页面内存缓存**。
 *
 * 从其它页面（设置、实例列表、下载页…）回到主页时，`cardHomePage` 的 composition
 * 会被重建，`remember` 里的数据全部丢失；以前重建后立刻回到「整页 Loading」再刷新，
 * 用户看到的就是**每次回主界面都闪一下空白**。
 * 这里把上一次加载好的内容留在内存里：重建后先直接渲染旧内容，再在 IO 线程静默刷新，
 * 只有真正第一次进入（或上次加载失败）时才显示整页 Loading。
 *
 * 只存不可变列表 / 布尔值，主线程读、IO 协程写，不需要加锁。
 * 数据量很小（最多 4 个实例模块 + 4 个世界），不会占用可观内存。
 */
private object HomeCardsCache {
    var instances: List<HomeInstance> = emptyList()
    var recentEntries: List<RecentEntry> = emptyList()
    var loaded: Boolean = false
    var loadFailed: Boolean = false
}

/**
 * 跨实例聚合「最近游玩」的超时（毫秒）
 *
 * allWorlds() 会解析全部实例的存档（有 20 秒内存缓存），
 * 主页不能被它拖住：超时就先用「已加载实例聚合」的兜底数据渲染，
 * 下次刷新或进入「更多世界」页时再从缓存拿到全量结果。
 */
private const val RECENT_WORLDS_LOAD_TIMEOUT_MS = 4_000L

/** 实例卡片在排序中的稳定标识 */
private fun HomeInstance.orderKey(): String = instance.getVersionName()

/** 世界条目在排序中的稳定标识（同一个实例内唯一） */
private fun HomeWorld.orderKey(): String = name

/**
 * 世界里用于「组件状态 / 拖动落点」的标识。
 *
 * 用存档目录名而不是显示名：两个存档可能都叫「新的世界」，用显示名会让它们的
 * 拖动状态互相串位（key 冲突）。落盘顺序仍按 [orderKey] 保存，不影响已记录的排序。
 */
private fun HomeWorld.reorderIdentity(): String = save.saveFile.name

/** 服务器条目在排序中的稳定标识 */
private fun HomeServer.orderKey(): String =
    "${server.name}#${server.originIp}"

/**
 * 拖动换位只与「相邻的一项」交换。
 *
 * [com.movtery.zalithlauncher.ui.components.ReorderState] 的落点按「压住过半」挑出目标，
 * 拖动很快时目标可能离当前位置好几项；如果直接 `move(from, to)` 会一次跨过中间项，
 * 顺序看起来是「跳变」的。这里把落点收敛到相邻一格：
 * 手指连续经过多项时，会随着每次目标变化逐项换位。
 *
 * @param isVisibleItem 该项当前是否真的显示着。被隐藏的实例不算「一步」，
 *   否则拖动会被夹在隐藏项前后，表现成「拖了没反应」。
 */
private fun <T> List<T>.moveToAdjacent(
    from: Int,
    to: Int,
    isVisibleItem: (T) -> Boolean = { true }
): List<T> {
    if (from !in indices || to !in indices || from == to) return this
    val step = if (to > from) {
        (from + 1..to).firstOrNull { isVisibleItem(this[it]) }
    } else {
        (to until from).lastOrNull { isVisibleItem(this[it]) }
    } ?: return this
    return HomeLayoutStore.move(this, from, step)
}

/**
 * 卡片式主页
 *
 * 以「游戏版本」为模块组织内容：每个已安装的实例是一个模块，
 * 模块内部直接展示该实例自己的本地世界与已保存服务器。
 *
 * 26.2.5 起支持**长按拖动排序**：版本卡片之间、以及同一张卡片内的
 * 世界 / 服务器都可以拖动调整顺序，顺序会被记住。
 *
 * 数据按需加载：只有真正进入主页时才读取，且限量扫描，
 * 启动器启动时不会进行一次性的全盘扫描。
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun cardHomePage(
    modifier: Modifier = Modifier,
    onLaunchVersion: (Version) -> Unit = {},
    onPlayWorld: (Version, String) -> Unit = { _, _ -> },
    onJoinServer: (Version, String) -> Unit = { _, _ -> },
    /** 点「下载一个实例」时跳转到下载游戏本体页 */
    onOpenDownload: () -> Unit = {},
    /** 点「最近游玩」区块的「更多」卡片时进入全部世界列表页 */
    onOpenWorldList: () -> Unit = {},
    /** 导入的自定义卡片里的按钮事件，接回主页原有的事件处理 */
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit = {},
) {
    var instances by remember { mutableStateOf(HomeCardsCache.instances) }
    var loaded by remember { mutableStateOf(HomeCardsCache.loaded) }

    //最近游玩的 4 个世界（跨实例聚合，按最后游玩时间倒序）
    var recentEntries by remember { mutableStateOf(HomeCardsCache.recentEntries) }

    //创建世界 / 添加服务器后需要重新读取该实例的世界与服务器列表
    var reloadToken by remember { mutableStateOf(0) }

    //首页按钮材质（议题 #33）：默认透明；液态玻璃在减少动效/关闭玻璃时自动降级
    val material = rememberHomeButtonMaterial()

    //卡片大小（百分比）：100% 与既有外观完全一致，
    //调小可以让更多实例卡片同屏显示，调大则更易点击
    val cardScale = AllSettings.homeCardSize.state.toFloat() / 100f

    //「有时候加载不出来」的根因：HomeDataProvider 要读很多磁盘（实例目录、options.txt、
    //servers.dat、存档列表），以前直接在**主线程**跑；慢的时候界面一直停在 Loading，
    //读失败还会卡死在 Loading（loaded 永远 false）。现在：
    //1) 放到 IO 线程；2) 失败也要把 loaded 置 true 并给出重试按钮。
    var loadFailed by remember { mutableStateOf(HomeCardsCache.loadFailed) }

    //从后台回来 / 装完新实例回到主界面时自动刷新一次
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) reloadToken++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(reloadToken) {
        //⚠️ 这里**不再**把 loaded 置回 false：
        //从后台 / 其它页面回来时保留已加载的内容做「占位」，后台静默刷新即可，
        //否则每次回主界面都会先闪一屏 Loading（用户反馈）。
        //只有确实还没有任何数据（首次进入 / 上次加载失败）时才继续显示 Loading。
        loadFailed = false
        val refreshed = runCatching<List<HomeInstance>> {
            //按用户上次拖动后的顺序恢复；没有记录过就保持默认顺序
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        HomeLayoutStore.sort(
            items = HomeDataProvider.instances(),
            order = HomeLayoutStore.load(HomeLayoutStore.KEY_CARDS),
            keyOf = { it.orderKey() }
        ).map { instance ->
            val name = instance.orderKey()
            instance.copy(
                worlds = HomeLayoutStore.sort(
                    items = instance.worlds,
                    order = HomeLayoutStore.load(HomeLayoutStore.keyWorlds(name)),
                    keyOf = { it.orderKey() }
                ),
                servers = HomeLayoutStore.sort(
                    items = instance.servers,
                    order = HomeLayoutStore.load(HomeLayoutStore.keyServers(name)),
                    keyOf = { it.orderKey() }
                )
            )
        }
            }
        }

        refreshed.onSuccess { list ->
            instances = list
            HomeCardsCache.instances = list
        }.onFailure { e ->
            //有旧数据就继续用旧数据，不把页面清空、不打断用户；
            //一次刷新失败不代表内容失效，下次回前台会自动再试一次。
            if (instances.isEmpty()) {
                loadFailed = true
            } else {
                Logger.warning(TAG, "Failed to refresh the card home page, keeping the cached content", e)
            }
        }

        //「最近游玩的 4 个世界」：按最后游玩时间跨**全部实例**聚合，取前 4 个。
        //
        //数据由 HomeDataProvider.allWorlds() 提供（内部在 IO 线程扫描、有 20 秒内存缓存、
        //结果按 lastPlayedMillis 倒序），这里再套 4 秒超时：
        //扫描慢 / 出错时回退到「刚加载好的实例世界聚合」，保证主页立即有内容、不被拖住。
        //回退数据只覆盖已加载的实例模块（最多 4 个实例），是降级路径而不是常态。
        val fallbackWorlds = instances.flatMap { instance -> instance.worlds }
        val worlds = runCatching {
            kotlinx.coroutines.withTimeout(RECENT_WORLDS_LOAD_TIMEOUT_MS) {
                HomeDataProvider.allWorlds()
            }
        }.getOrElse { e ->
            //只有超时 / 读取失败才降级；页面被关闭导致的协程取消必须继续抛出，不能吞掉
            if (e is kotlinx.coroutines.CancellationException &&
                e !is kotlinx.coroutines.TimeoutCancellationException
            ) throw e
            fallbackWorlds
        }
            .sortedByDescending { world -> world.lastPlayedMillis }
            .take(RECENT_WORLDS_LIMIT)
        //最近游玩含服务器：世界与已保存服务器混排按时间倒序，一行最多 4 个
        val servers = instances.flatMap { it.servers }
            .distinctBy { "${it.instance.getVersionName()}#${it.server.name}#${it.server.originIp}" }
        recentEntries = (worlds.map { RecentEntry.World(it) } +
            servers.map { RecentEntry.Server(it) })
            .sortedByDescending { it.lastPlayedMillis }
            .take(RECENT_WORLDS_LIMIT)

        loaded = true
        HomeCardsCache.recentEntries = recentEntries
        HomeCardsCache.loaded = true
        HomeCardsCache.loadFailed = loadFailed
    }

    //版本卡片之间的拖动排序
    //⚠️ 拖动过程中只改内存里的顺序，**不落盘**：
    //  每帧写一次 MMKV + 整个列表重组，表现就是闪屏和别的卡片跟着抖，
    //  真正保存放到拖动结束（onEnd）一次完成。
    //⚠️ [ReorderState] 只在「压住的目标卡片变化」时才会回调 onMove（换一张卡才换一次位），
    //  这里每次回调只重建一次列表，不做其它多余状态写入。
    val cardReorder = rememberReorderState(
        onMove = { dragged, target ->
            val from = instances.indexOfFirst { it.orderKey() == dragged }
            val to = instances.indexOfFirst { it.orderKey() == target }
            if (from >= 0 && to >= 0 && from != to) {
                //只与相邻卡片交换：快速拖动时逐张换位，不会一次跨过好几张。
                //被隐藏的卡片不算一步（它不参与渲染，也就不在拖动落点里）
                val hidden = AllSettings.hiddenHomeInstances.state.toSet()
                instances = instances.moveToAdjacent(from, to) {
                    it.orderKey() !in hidden
                }
            }
        },
        onEnd = {
            HomeLayoutStore.save(HomeLayoutStore.KEY_CARDS, instances.map { it.orderKey() })
        }
    )

    if (!loaded) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator()
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp * cardScale)
    ) {
        //主页顶部：最近游玩的 4 个世界 + 「更多」卡片（没有世界时整块不显示）
        if (recentEntries.isNotEmpty()) {
            RecentWorldsSection(
                entries = recentEntries,
                scale = cardScale,
                material = material,
                onPlayWorld = onPlayWorld,
                onJoinServer = onJoinServer,
                onOpenWorldList = onOpenWorldList
            )
        }

        if (instances.isEmpty()) {
            //空状态：左边一大片空白很难看，也让人不知道下一步干什么。
            //直接给一个「下载一个实例」的入口，点了就进下载游戏本体页。
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp * cardScale)
            ) {
                Text(
                    text = stringResource(R.string.home_instance_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onOpenDownload) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        painter = painterResource(R.drawable.ic_download_2_filled),
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.home_download_instance))
                }
            }
        }

        //（议题 #100）旧的「按实例分组的世界卡片」已删除：世界统一走顶部「最近游玩 + 查看全部」，
        //主页只保留最近世界与自定义资讯；空状态按「真实是否装过实例」判断（不再受「在主页隐藏」影响）。

        //插件卡片区：已启用插件跨进程注册的声明式卡片，点击转发回插件进程
        PluginCardsSection(scale = cardScale)

        //世界区下方：自定义主页资讯区块（默认开启，设置里可关 / 管理预设卡片与导入卡片）
        HomeFeedSection(
            scale = cardScale,
            onHomePageEvent = onHomePageEvent
        )
    }
}

/**
 * 单个游戏实例模块
 *
 * 顶部是该实例的版本信息与启动入口，
 * 下面按「世界 / 服务器」两组直接列出属于该实例的内容。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InstanceModule(
    instance: HomeInstance,
    /** 卡片大小比例（1f = 100%） */
    scale: Float,
    material: HomeButtonMaterial,
    reorderState: ReorderState,
    reorderKey: String,
    onWorldsReordered: (List<HomeWorld>, Boolean) -> Unit,
    onServersReordered: (List<HomeServer>, Boolean) -> Unit,
    onLaunch: () -> Unit,
    onPlayWorld: (Version, String) -> Unit,
    onJoinServer: (Version, String) -> Unit,
    onWorldCreated: () -> Unit,
    onServerCreated: () -> Unit,
) {
    //该实例内部的世界 / 服务器各自的拖动排序
    //与实例卡片一致：拖动过程只改内存顺序，落盘放到拖动结束（避免每帧写存储导致闪屏）
    val worldReorder = rememberReorderState(
        onMove = { dragged, target ->
            //用存档目录名做落点标识（显示名可能重复）；落盘顺序仍由 orderKey 决定
            val from = instance.worlds.indexOfFirst { it.reorderIdentity() == dragged }
            val to = instance.worlds.indexOfFirst { it.reorderIdentity() == target }
            if (from >= 0 && to >= 0 && from != to) {
                onWorldsReordered(instance.worlds.moveToAdjacent(from, to), false)
            }
        },
        onEnd = { onWorldsReordered(instance.worlds, true) }
    )
    val serverReorder = rememberReorderState(
        onMove = { dragged, target ->
            val from = instance.servers.indexOfFirst { it.orderKey() == dragged }
            val to = instance.servers.indexOfFirst { it.orderKey() == target }
            if (from >= 0 && to >= 0 && from != to) {
                onServersReordered(instance.servers.moveToAdjacent(from, to), false)
            }
        },
        onEnd = { onServersReordered(instance.servers, true) }
    )

    //⚠️ 卡片只有**一层**背景：圆角裁剪 + 卡片色，不叠加描边、不使用阴影。
    //之前用 Surface + shadowElevation + graphicsLayer 缩放时，
    //会在卡片边缘形成一圈可见的「边框」（内边距环与内容区明暗不一致），见反馈。
    Box(
        modifier = Modifier
            .fillMaxWidth()
            //⚠️ 顺序很重要：位移（拖动/让位）必须作用在**最外层**，
            //否则 clip/background 不会跟着移动，卡片背景留在原地、内容被顶下去
            .reorderItem(key = reorderKey, state = reorderState)
            .clip(MaterialTheme.shapes.large)
            .background(cardColor())
            // 动态玻璃：首页卡片此前完全没有走玻璃层，和其它页面观感不一致
            .backgroundGlass(AllSettings.backgroundBlur.state, cardColor())
            .clickable(onClick = onLaunch)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = (14 * scale).dp,
                vertical = (12 * scale).dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp * scale)
        ) {
            //版本标题行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp * scale),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = instance.instance.getVersionName(),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = MaterialTheme.typography.titleMedium.fontSize * scale,
                        color = onCardColor(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (instance.minecraftVersion.isNotBlank()) append(instance.minecraftVersion)
                            instance.loaderName?.takeIf { it.isNotBlank() }?.let {
                                if (isNotEmpty()) append(" · ")
                                append(it)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = MaterialTheme.typography.labelSmall.fontSize * scale,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                //小尺寸幽灵按钮：创建世界 / 添加服务器 / 启动并排放在标题右侧
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp * scale),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeMaterialButton(
                        onClick = onLaunch,
                        text = stringResource(R.string.home_instance_launch),
                        material = material,
                        shape = MaterialTheme.shapes.medium,
                        minHeight = 32.dp,
                        textStyle = MaterialTheme.typography.labelMedium,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            if (instance.isEmpty) {
                Text(
                    text = stringResource(R.string.home_instance_empty),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize * scale,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            //该实例的本地世界
            if (instance.worlds.isNotEmpty()) {
                HomeGroup(titleRes = R.string.home_card_worlds_title, scale = scale) {
                    instance.worlds.forEach { world ->
                        //⚠️ 必须带 key：拖动中列表顺序一变，没有 key 的话
                        //pointerInput(key) 会跟着槽位重启，手势被当场取消（拖动只动一下就停）。
                        //这里用存档目录名（实例内唯一）而不是显示名，避免两个同名世界共用状态。
                        key(world.reorderIdentity()) {
                            HomeEntryChip(
                                title = world.name,
                                subtitle = world.save.levelMCVersion,
                                scale = scale,
                                reorderModifier = Modifier.reorderItem(
                                    key = world.reorderIdentity(),
                                    state = worldReorder
                                ),
                                material = material,
                                onClick = { onPlayWorld(world.instance, world.save.saveFile.name) }
                            )
                        }
                    }
                }
            }

            //该实例的服务器
            if (instance.servers.isNotEmpty()) {
                HomeGroup(titleRes = R.string.home_card_servers_title, scale = scale) {
                    instance.servers.forEach { server ->
                        key(server.orderKey()) {
                            HomeEntryChip(
                                title = server.server.name.ifBlank { server.server.originIp },
                                subtitle = server.server.originIp,
                                scale = scale,
                                reorderModifier = Modifier.reorderItem(
                                    key = server.orderKey(),
                                    state = serverReorder
                                ),
                                material = material,
                                onClick = { onJoinServer(server.instance, server.server.originIp) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 模块内的一组内容（世界 / 服务器）
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeGroup(
    titleRes: Int,
    scale: Float,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp * scale)
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.labelLarge,
            fontSize = MaterialTheme.typography.labelLarge.fontSize * scale,
            color = onCardColor()
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp * scale),
            verticalArrangement = Arrangement.spacedBy(8.dp * scale)
        ) {
            content()
        }
    }
}

/**
 * 世界 / 服务器条目
 *
 * 长按可以拖动排序（关键字见 [reorderModifier]）。
 */
@Composable
internal fun HomeEntryChip(
    title: String,
    subtitle: String?,
    scale: Float,
    reorderModifier: Modifier,
    material: HomeButtonMaterial,
    onClick: () -> Unit,
    /** 一行等宽均分时为 true：去掉最小宽度，否则手机一行 3 个会被撑破 */
    fillWidth: Boolean = false
) {
    HomeMaterialChip(
        modifier = (if (fillWidth) Modifier else Modifier.widthIn(min = (120 * scale).dp, max = (240 * scale).dp))
            .then(reorderModifier),
        material = material,
        onClick = onClick
    ) {
        Text(
            text = title,
            style = homeButtonTextStyle(MaterialTheme.typography.labelLarge, material),
            fontSize = MaterialTheme.typography.labelLarge.fontSize * scale,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = homeButtonTextStyle(MaterialTheme.typography.labelSmall, material),
                fontSize = MaterialTheme.typography.labelSmall.fontSize * scale,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 主页「插件卡片」区：渲染已启用插件注册的声明式卡片。
 * 卡片数据来自插件进程（Messenger），点击只把 card_id 转发回去，
 * 插件在自己进程里决定做什么（开页面、发请求等）。
 */
@Composable
private fun PluginCardsSection(scale: Float) {
    val cards by PluginRegistry.cards.collectAsStateWithLifecycle()
    if (cards.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp * scale)) {
        Text(
            text = stringResource(R.string.plugin_home_section),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        cards.forEach { registered ->
            key(registered.pluginPackage, registered.card.id) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(cardColor())
                        .clickable {
                            PluginManager.onCardClicked(
                                registered.pluginPackage,
                                registered.card.id
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(36.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(
                                registered.card.accentColorArgb?.let {
                                    androidx.compose.ui.graphics.Color(it)
                                } ?: MaterialTheme.colorScheme.primary
                            )
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = registered.card.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = onCardColor(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        registered.card.subtitle?.takeIf { it.isNotEmpty() }?.let { subtitle ->
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = onCardColor().copy(alpha = 0.7f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = stringResource(R.string.plugin_from) + " " +
                                registered.pluginLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = onCardColor().copy(alpha = 0.55f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
