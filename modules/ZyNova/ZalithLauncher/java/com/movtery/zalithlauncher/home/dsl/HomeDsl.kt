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

import android.content.Context
import com.movtery.zalithlauncher.plugin.PluginBlocklist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File

/**
 * 自定义主页 DSL（实验性）。
 *
 * 表面语法就是一份普通 JSON，普通人抄模板改文字就能用：
 * ```json
 * {
 *   "name": "我的主页",
 *   "background": "#10131A",
 *   "layout": [
 *     { "type": "title", "text": "晚上好" },
 *     { "type": "recent", "count": 4 },
 *     { "type": "button", "text": "继续游戏", "action": "launch_recent" }
 *   ]
 * }
 * ```
 * 引擎内部负责布局树、样式、数据绑定、动作分发与限额校验；
 * 表面只暴露直观字段。解析失败抛 [HomeDslException]，消息是人话，
 * 指出出错位置（如 layout[2].type），UI 据此回退默认主页并展示原因。
 *
 * 安全边界：布局只是数据，不是代码。动作走白名单，数据只给非敏感项
 * （实例名、最近世界名、收藏名、版本号），图片只许 https，
 * 节点数/深度/文本长度/文件大小都有上限，坏布局卡不死主页。
 */
data class HomeLayout(
    val name: String,
    /** 背景色 #RRGGBB / #AARRGGBB，null 用主题背景。 */
    val background: String?,
    val nodes: List<HomeNode>,
    /** 首界面外壳（侧边栏/启动按钮/顶栏），null 用官方默认外壳。 */
    val shell: HomeShell? = null,
    /** 校验时自动修正的提示（人话），如设置入口被自动保留。 */
    val warnings: List<String> = emptyList()
)

/**
 * 首界面外壳配置。只在首界面（主界面/主页）生效：进入下载、设置等
 * 二级页面恢复官方布局，导航按钮只能跳转官方页面，不能替换、
 * 嵌入或重排其内容。设置页内部布局永远不动。
 */
data class HomeShell(
    val sidebar: ShellSidebar = ShellSidebar(),
    val launchButton: ShellLaunchButton = ShellLaunchButton(),
    val topBar: ShellTopBar = ShellTopBar(),
    /** 外壳背景色，与主页 background 同口径；null 跟随主页背景。 */
    val background: String? = null,
    /** 背景图 https 地址；与 background 可叠加（图在下、色压暗在上）。 */
    val backgroundImage: String? = null,
    /** 背景压暗 0..100。 */
    val backgroundDim: Int = 0,
    /** 背景模糊半径 dp 0..50（系统不支持时自动只压暗）。 */
    val backgroundBlur: Int = 0
)

data class ShellSidebar(
    /** left / right / top / bottom / hidden */
    val position: String = "right",
    /** 侧边栏宽度 dp（横向 top/bottom 时为高度参考），64..320。 */
    val width: Int = 96,
    val items: List<ShellNavItem> = DEFAULT_SIDEBAR_ITEMS,
    val labels: Boolean = true,
    val icons: Boolean = true
) {
    //（items 可带 badge 角标，见 ShellNavItem）
    companion object {
        val DEFAULT_SIDEBAR_ITEMS = listOf(
            ShellNavItem(nav = "home"),
            ShellNavItem(nav = "instances"),
            ShellNavItem(nav = "download"),
            ShellNavItem(nav = "plugins"),
            ShellNavItem(nav = "settings")
        )
    }
}

/** 侧边栏/顶栏一项：官方导航项（nav）或自定义按钮（text+action+id）。 */
data class ShellNavItem(
    /** home/instances/download/plugins/settings/favorites/multiplayer/account */
    val nav: String? = null,
    val text: String? = null,
    val action: String? = null,
    val id: String? = null,
    val instance: String? = null,
    /** 角标文字，如 "3" / "新"，最长 4 字。 */
    val badge: String? = null
)

data class ShellLaunchButton(
    /** bottom_right / bottom_left / bottom_center / sidebar / home_only */
    val position: String = "sidebar",
    val text: String = "启动游戏",
    /** small / medium / large */
    val size: String = "medium",
    val radius: Int = 18,
    val color: String? = null,
    /** launch_recent / launch_instance，缺省启动当前选中实例。 */
    val action: String? = null,
    val instance: String? = null,
    /** 长按启动按钮弹出的菜单项（导航或自定义按钮），最多 8 项。 */
    val longPressItems: List<ShellNavItem> = emptyList()
)

data class ShellTopBar(
    val show: Boolean = false,
    val title: String? = null,
    val actions: List<ShellNavItem> = emptyList()
)

data class HomeNode(
    val type: String,
    val text: String? = null,
    val count: Int? = null,
    val columns: Int? = null,
    val gap: Int? = null,
    val padding: Int? = null,
    val radius: Int? = null,
    val textSize: Int? = null,
    val color: String? = null,
    val background: String? = null,
    /** start / center / end */
    val align: String? = null,
    val children: List<HomeNode> = emptyList(),
    val action: String? = null,
    /** action=launch_instance 时的实例名。 */
    val instance: String? = null,
    /** always / has_recent / has_instances / has_favorites */
    val showWhen: String? = null,
    /** 按钮回调 id：编程模式下插件靠它区分点了哪个按钮。 */
    val id: String? = null,
    /** type=image 时的图片地址，只许 https。 */
    val src: String? = null,
    /** type=progress 时的进度 0..100，缺省显示不确定进度。 */
    val value: Int? = null,
    /** type=canvas 时的绘制指令（坐标为 0..100 归一化）。 */
    val draw: List<HomeDrawCommand> = emptyList(),
    /** type=canvas 时的高度 dp。 */
    val height: Int? = null,
    /** 入场动画：fade / slide，缺省无。 */
    val animate: String? = null,
    /** type=skin_preview 时的模型动画：none/idle/walk/run/fly/wave/crouch/hit。 */
    val animation: String? = null,
    /** type=skin_preview 时是否缓慢自转，缺省 false。 */
    val rotate: Boolean? = null,
    /** type=skin_preview 时是否显示当前账号披风，缺省 true。 */
    val cape: Boolean? = null
)

/** 画布绘制指令：rect/circle/line/path/text/image，坐标 0..100。 */
data class HomeDrawCommand(
    val shape: String,
    val x: Float = 0f,
    val y: Float = 0f,
    val w: Float = 0f,
    val h: Float = 0f,
    val color: String? = null,
    val text: String? = null,
    val src: String? = null,
    val points: List<Pair<Float, Float>> = emptyList(),
    val textSize: Int? = null
)

/** DSL 解析/校验失败，message 为可直接展示给用户的人话。 */
class HomeDslException(message: String) : IllegalArgumentException(message)

object HomeDsl {
    const val MAX_BYTES = 256 * 1024
    const val MAX_NODES = 200
    const val MAX_DEPTH = 8
    const val MAX_CHILDREN = 50
    const val MAX_TEXT_LENGTH = 500
    /** skin_preview 是 WebView 3D 渲染，一页最多 2 个，防性能与内存失控。 */
    const val MAX_SKIN_PREVIEWS = 2

    /** skin_preview 动画白名单（映射宿主 ModelAnimation，idle 为新版待机）。 */
    val SKIN_ANIMATIONS = setOf(
        "none", "idle", "walk", "run", "fly", "wave", "crouch", "hit"
    )

    val COMPONENT_TYPES = setOf(
        "title", "text", "clock", "button", "row", "column", "grid", "card",
        "recent", "instances", "favorites", "search", "spacer", "divider",
        "image", "progress", "canvas", "tabs", "skin_preview"
    )

    val ACTIONS = setOf(
        "launch_recent", "launch_instance", "open_instances", "open_download",
        "open_settings", "open_plugin_page", "refresh", "plugin_callback"
    )

    val SHOW_WHEN = setOf("always", "has_recent", "has_instances", "has_favorites")

    private val COLOR_RE = Regex("#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})")
    private val ID_RE = Regex("[A-Za-z0-9_\\-]{1,64}")

    /** 解析并校验一份主页 JSON。失败抛 [HomeDslException]（人话）。 */
    fun parse(json: String): HomeLayout {
        if (json.toByteArray(Charsets.UTF_8).size > MAX_BYTES) {
            throw HomeDslException("主页文件太大了（上限 ${MAX_BYTES / 1024}KB），删掉一些内容再试。")
        }
        val root = try {
            JSONObject(json)
        } catch (e: JSONException) {
            throw HomeDslException(
                "JSON 格式不对：${e.message ?: "解析失败"}。" +
                    "常见原因：少了逗号、引号没配对、最后一项后面多了逗号。"
            )
        }
        val name = root.optString("name").ifBlank { "自定义主页" }.take(40)
        val background = root.optString("background").ifBlank { null }
        if (background != null && !COLOR_RE.matches(background)) {
            throw HomeDslException(
                "background 颜色写法不对：「$background」。请用 #RRGGBB，例如 #10131A。"
            )
        }
        val layoutArray = root.optJSONArray("layout")
            ?: throw HomeDslException(
                "缺少 layout 数组。主页长什么样写在 \"layout\": [ ... ] 里，" +
                    "可以先抄内置模板再改。"
            )
        val counter = intArrayOf(0)
        val skinCounter = intArrayOf(0)
        val nodes = parseNodes(layoutArray, "layout", depth = 1, counter, skinCounter)
        if (nodes.isEmpty()) {
            throw HomeDslException("layout 是空的，至少放一个组件，例如 { \"type\": \"title\", \"text\": \"你好\" }。")
        }
        val warnings = mutableListOf<String>()
        var shell = root.optJSONObject("shell")?.let { parseShell(it, warnings) }
        if (shell != null) {
            shell = enforceShellGuardrails(shell, nodes, warnings)
        }
        return HomeLayout(
            name = name,
            background = shell?.background ?: background,
            nodes = nodes,
            shell = shell,
            warnings = warnings
        )
    }

    val NAV_ITEMS = setOf(
        "home", "instances", "download", "plugins", "settings",
        "favorites", "multiplayer", "account"
    )
    val SIDEBAR_POSITIONS = setOf("left", "right", "top", "bottom", "hidden")
    val LAUNCH_POSITIONS = setOf(
        "bottom_right", "bottom_left", "bottom_center", "sidebar", "home_only"
    )

    private fun parseShell(obj: JSONObject, warnings: MutableList<String>): HomeShell {
        val sidebarObj = obj.optJSONObject("sidebar")
        val sidebar = if (sidebarObj == null) ShellSidebar() else {
            val position = sidebarObj.optString("position").ifBlank { "right" }
            if (position !in SIDEBAR_POSITIONS) {
                throw HomeDslException(
                    "shell.sidebar.position 只能是 left（左）、right（右）、top（上）、" +
                        "bottom（下）或 hidden（隐藏），现在写的是「$position」。"
                )
            }
            val width = sidebarObj.optInt("width", 96)
            if (width !in 64..320) {
                throw HomeDslException("shell.sidebar.width 应是 64 到 320 之间的整数（单位 dp）。")
            }
            ShellSidebar(
                position = position,
                width = width,
                items = parseNavItems(
                    sidebarObj.optJSONArray("items"), "shell.sidebar.items"
                ) ?: ShellSidebar.DEFAULT_SIDEBAR_ITEMS,
                labels = sidebarObj.optBoolean("labels", true),
                icons = sidebarObj.optBoolean("icons", true)
            )
        }
        val launchObj = obj.optJSONObject("launchButton")
        val launchButton = if (launchObj == null) ShellLaunchButton() else {
            val position = launchObj.optString("position").ifBlank { "sidebar" }
            if (position !in LAUNCH_POSITIONS) {
                throw HomeDslException(
                    "shell.launchButton.position 只能是 bottom_right（右下）、" +
                        "bottom_left（左下）、bottom_center（底部居中）、" +
                        "sidebar（侧边栏里）或 home_only（只在主页布局里），" +
                        "现在写的是「$position」。"
                )
            }
            val size = launchObj.optString("size").ifBlank { "medium" }
            if (size !in setOf("small", "medium", "large")) {
                throw HomeDslException("shell.launchButton.size 只能是 small、medium 或 large。")
            }
            val radius = launchObj.optInt("radius", 18)
            if (radius !in 0..48) {
                throw HomeDslException("shell.launchButton.radius 应是 0 到 48 之间的整数。")
            }
            val color = launchObj.optString("color").ifBlank { null }
            if (color != null && !COLOR_RE.matches(color)) {
                throw HomeDslException("shell.launchButton.color 颜色写法不对：「$color」。请用 #RRGGBB。")
            }
            val action = launchObj.optString("action").ifBlank { null }
            if (action != null && action !in setOf("launch_recent", "launch_instance")) {
                throw HomeDslException(
                    "shell.launchButton.action 只能是 launch_recent（继续最近游玩）" +
                        "或 launch_instance（启动指定实例，配 instance 实例名）。"
                )
            }
            ShellLaunchButton(
                position = position,
                text = launchObj.optString("text").ifBlank { "启动游戏" }.take(24),
                size = size,
                radius = radius,
                color = color,
                action = action,
                instance = launchObj.optString("instance").ifBlank { null }?.take(128),
                longPressItems = parseNavItems(
                    launchObj.optJSONArray("longPressItems"),
                    "shell.launchButton.longPressItems"
                )?.take(8) ?: emptyList()
            )
        }
        val topObj = obj.optJSONObject("topBar")
        val topBar = if (topObj == null) ShellTopBar() else ShellTopBar(
            show = topObj.optBoolean("show", false),
            title = topObj.optString("title").ifBlank { null }?.take(40),
            actions = parseNavItems(
                topObj.optJSONArray("actions"), "shell.topBar.actions"
            ) ?: emptyList()
        )
        val shellBackground = obj.optString("background").ifBlank { null }
        if (shellBackground != null && !COLOR_RE.matches(shellBackground)) {
            throw HomeDslException("shell.background 颜色写法不对：「$shellBackground」。请用 #RRGGBB。")
        }
        val backgroundImage = obj.optString("backgroundImage").ifBlank { null }
        if (backgroundImage != null &&
            (!backgroundImage.startsWith("https://") || backgroundImage.length > 2048)
        ) {
            throw HomeDslException("shell.backgroundImage 只允许 https 开头的图片地址。")
        }
        val backgroundDim = obj.optInt("backgroundDim", 0)
        if (backgroundDim !in 0..100) {
            throw HomeDslException("shell.backgroundDim 应是 0 到 100 之间的整数（压暗百分比）。")
        }
        val backgroundBlur = obj.optInt("backgroundBlur", 0)
        if (backgroundBlur !in 0..50) {
            throw HomeDslException("shell.backgroundBlur 应是 0 到 50 之间的整数（模糊半径）。")
        }
        return HomeShell(
            sidebar = sidebar,
            launchButton = launchButton,
            topBar = topBar,
            background = shellBackground,
            backgroundImage = backgroundImage,
            backgroundDim = backgroundDim,
            backgroundBlur = backgroundBlur
        )
    }

    /** 解析导航项数组：字符串是官方导航项，对象是自定义按钮。null 表示没写。 */
    private fun parseNavItems(array: JSONArray?, path: String): List<ShellNavItem>? {
        if (array == null) return null
        if (array.length() > 12) {
            throw HomeDslException("$path 里项目太多了（上限 12 个），留最常用的就行。")
        }
        return List(array.length()) { i ->
            val itemPath = "$path[$i]"
            val asString = array.optString(i).ifBlank { null }
            if (asString != null) {
                if (asString !in NAV_ITEMS) {
                    throw HomeDslException(
                        "$itemPath 是不认识的导航项「$asString」。可用：" +
                            NAV_ITEMS.sorted().joinToString("、") + "。" +
                            "自定义按钮请写成对象 { \"text\": \"文字\", \"action\": \"refresh\" }。"
                    )
                }
                ShellNavItem(nav = asString)
            } else {
                val obj = array.optJSONObject(i)
                    ?: throw HomeDslException("$itemPath 应是导航项名字或自定义按钮对象。")
                val nav = obj.optString("nav").ifBlank { null }
                if (nav != null && nav !in NAV_ITEMS) {
                    throw HomeDslException("$itemPath.nav 是不认识的导航项「$nav」。")
                }
                val action = obj.optString("action").ifBlank { null }
                if (action != null && action !in ACTIONS) {
                    throw HomeDslException(
                        "$itemPath.action 是不认识的动作「$action」。可用动作：" +
                            ACTIONS.sorted().joinToString("、") + "。"
                    )
                }
                val id = obj.optString("id").ifBlank { null }
                if (id != null && !ID_RE.matches(id)) {
                    throw HomeDslException("$itemPath.id 只能用字母、数字、下划线和连字符。")
                }
                if (nav == null && obj.optString("text").isBlank()) {
                    throw HomeDslException("$itemPath 自定义按钮要写 text 文字。")
                }
                ShellNavItem(
                    nav = nav,
                    text = obj.optString("text").ifBlank { null }?.take(24),
                    action = action,
                    id = id,
                    instance = obj.optString("instance").ifBlank { null }?.take(128),
                    badge = obj.optString("badge").ifBlank { null }?.take(4)
                )
            }
        }
    }

    /**
     * 外壳护栏：设置入口不能被全部藏掉（否则用户进不去设置恢复默认），
     * 缺失时自动保留一个并人话提示；启动按钮 home_only 但主页里没有
     * launch 动作时警告。坏到无法修正的在解析阶段已抛错回退默认。
     */
    private fun enforceShellGuardrails(
        shell: HomeShell,
        nodes: List<HomeNode>,
        warnings: MutableList<String>
    ): HomeShell {
        fun nodeHasAction(list: List<HomeNode>, actions: Set<String>): Boolean =
            list.any { it.action in actions || nodeHasAction(it.children, actions) }
        fun itemIsSettings(item: ShellNavItem) =
            item.nav == "settings" || item.action == "open_settings"

        var result = shell
        val hasSettings = shell.sidebar.items.any(::itemIsSettings) ||
            shell.topBar.actions.any(::itemIsSettings) ||
            nodeHasAction(nodes, setOf("open_settings"))
        if (!hasSettings) {
            result = if (shell.sidebar.position != "hidden") {
                shell.copy(
                    sidebar = shell.sidebar.copy(
                        items = shell.sidebar.items + ShellNavItem(nav = "settings")
                    )
                )
            } else {
                shell.copy(
                    topBar = shell.topBar.copy(
                        show = true,
                        actions = shell.topBar.actions + ShellNavItem(nav = "settings")
                    )
                )
            }
            warnings.add("设置入口不能全部藏掉，已自动保留一个，免得你进不去设置恢复默认。")
        }
        if (shell.launchButton.position == "home_only" &&
            !nodeHasAction(nodes, setOf("launch_recent", "launch_instance"))
        ) {
            warnings.add(
                "启动按钮设成了 home_only（只在主页里），但主页布局里没有启动动作，" +
                    "这样会没法启动游戏。给某个按钮加上 action: launch_recent，或改启动按钮位置。"
            )
        }
        return result
    }

    private fun parseNodes(
        array: JSONArray,
        path: String,
        depth: Int,
        counter: IntArray,
        skinCounter: IntArray
    ): List<HomeNode> {
        if (depth > MAX_DEPTH) {
            throw HomeDslException("$path 嵌套太深了（上限 $MAX_DEPTH 层），把里面的组件往外挪一挪。")
        }
        if (array.length() > MAX_CHILDREN) {
            throw HomeDslException("$path 里组件太多了（上限 $MAX_CHILDREN 个），拆成几个 card 分组放。")
        }
        return List(array.length()) { i ->
            parseNode(array.optJSONObject(i), "$path[$i]", depth, counter, skinCounter)
        }
    }

    private fun parseNode(
        obj: JSONObject?,
        path: String,
        depth: Int,
        counter: IntArray,
        skinCounter: IntArray
    ): HomeNode {
        if (obj == null) {
            throw HomeDslException("$path 不是一个组件对象，应写成 { \"type\": \"text\", \"text\": \"...\" } 这样。")
        }
        counter[0]++
        if (counter[0] > MAX_NODES) {
            throw HomeDslException("组件总数超过上限 $MAX_NODES 个，主页会卡。删掉一些再试。")
        }
        val type = obj.optString("type")
        if (type.isBlank()) {
            throw HomeDslException("$path 缺少 type。每个组件都要写类型，例如 \"type\": \"button\"。")
        }
        if (type !in COMPONENT_TYPES) {
            throw HomeDslException(
                "$path.type 是不认识的组件「$type」。可用组件：" +
                    COMPONENT_TYPES.sorted().joinToString("、") + "。"
            )
        }

        fun textField(key: String): String? {
            val value = obj.optString(key).ifBlank { null } ?: return null
            if (value.length > MAX_TEXT_LENGTH) {
                throw HomeDslException("$path.$key 太长了（上限 $MAX_TEXT_LENGTH 字）。")
            }
            return value
        }

        fun intField(key: String, range: IntRange): Int? {
            if (!obj.has(key) || obj.isNull(key)) return null
            val value = obj.optInt(key, Int.MIN_VALUE)
            if (value == Int.MIN_VALUE || value !in range) {
                throw HomeDslException(
                    "$path.$key 应是 ${range.first} 到 ${range.last} 之间的整数，" +
                        "现在写的是「${obj.opt(key)}」。"
                )
            }
            return value
        }

        fun colorField(key: String): String? {
            val value = obj.optString(key).ifBlank { null } ?: return null
            if (!COLOR_RE.matches(value)) {
                throw HomeDslException("$path.$key 颜色写法不对：「$value」。请用 #RRGGBB，例如 #FFFFFF。")
            }
            return value
        }

        val action = obj.optString("action").ifBlank { null }
        if (action != null && action !in ACTIONS) {
            throw HomeDslException(
                "$path.action 是不认识的动作「$action」。可用动作：" +
                    ACTIONS.sorted().joinToString("、") + "。"
            )
        }
        val showWhen = obj.optString("showWhen").ifBlank { null }
        if (showWhen != null && showWhen !in SHOW_WHEN) {
            throw HomeDslException(
                "$path.showWhen 只能是 always（一直显示）、has_recent（有最近游玩才显示）、" +
                    "has_instances（有实例才显示）、has_favorites（有收藏才显示），" +
                    "现在写的是「$showWhen」。"
            )
        }
        val align = obj.optString("align").ifBlank { null }
        if (align != null && align !in setOf("start", "center", "end")) {
            throw HomeDslException("$path.align 只能是 start（靠左）、center（居中）或 end（靠右）。")
        }
        val id = obj.optString("id").ifBlank { null }
        if (id != null && !ID_RE.matches(id)) {
            throw HomeDslException("$path.id 只能用字母、数字、下划线和连字符，最长 64 个字符。")
        }
        val src = obj.optString("src").ifBlank { null }
        if (type == "image") {
            if (src == null) {
                throw HomeDslException("$path 是图片组件，但没写 src 图片地址。")
            }
            if (!src.startsWith("https://") || src.length > 2048) {
                throw HomeDslException("$path.src 只允许 https 开头的图片地址。")
            }
        }
        if (action == "launch_instance" && obj.optString("instance").isBlank()) {
            throw HomeDslException(
                "$path 的动作是 launch_instance（启动指定实例），" +
                    "还要写 instance 实例名，例如 \"instance\": \"我的世界\"。"
            )
        }

        val animate = obj.optString("animate").ifBlank { null }
        if (animate != null && animate !in setOf("fade", "slide")) {
            throw HomeDslException("$path.animate 只能是 fade（淡入）或 slide（上滑入场）。")
        }
        val draw = if (type == "canvas") {
            parseDrawCommands(obj.optJSONArray("draw"), "$path.draw")
        } else {
            emptyList()
        }
        if (type == "canvas" && draw.isEmpty()) {
            throw HomeDslException(
                "$path 是画布组件，要写 draw 数组，例如 " +
                    "[ { \"shape\": \"rect\", \"x\": 0, \"y\": 0, \"w\": 100, \"h\": 40, \"color\": \"#223344\" } ]，" +
                    "坐标是 0 到 100 的百分比。"
            )
        }
        val childrenArray = obj.optJSONArray("children")
        val children = if (childrenArray != null) {
            parseNodes(childrenArray, "$path.children", depth + 1, counter, skinCounter)
        } else {
            emptyList()
        }
        if (type in setOf("row", "column", "grid", "card", "tabs") && children.isEmpty()) {
            throw HomeDslException(
                "$path 是 $type 容器，里面要放 children 数组，" +
                    "例如 \"children\": [ { \"type\": \"text\", \"text\": \"你好\" } ]。"
            )
        }

        // skin_preview：宿主渲染当前账号 3D 皮肤模型。插件只能声明样式，
        // 不能传皮肤地址/文件/账号 id（src/children 一律拒绝），
        // 皮肤文件与账号数据永远不进插件与布局数据。
        var skinAnimation: String? = null
        var skinRotate: Boolean? = null
        var skinCape: Boolean? = null
        if (type == "skin_preview") {
            skinCounter[0]++
            if (skinCounter[0] > MAX_SKIN_PREVIEWS) {
                throw HomeDslException(
                    "皮肤模型组件太多了（上限 $MAX_SKIN_PREVIEWS 个）：" +
                        "每个都是一个 3D 渲染，放太多首界面会卡。删掉多余的 skin_preview。"
                )
            }
            if (src != null) {
                throw HomeDslException(
                    "$path 是皮肤模型组件，不能写 src。皮肤由宿主按当前账号渲染，" +
                        "插件拿不到也传不了皮肤文件；没账号时自动显示默认 Steve。"
                )
            }
            if (children.isNotEmpty()) {
                throw HomeDslException("$path 是皮肤模型组件，里面不能放 children。")
            }
            skinAnimation = obj.optString("animation").ifBlank { "idle" }
            if (skinAnimation !in SKIN_ANIMATIONS) {
                throw HomeDslException(
                    "$path.animation 只能是 none（静止）、idle（待机）、walk（走路）、" +
                        "run（跑步）、fly（飞行）、wave（挥手）、crouch（蹲下）或 " +
                        "hit（受击），现在写的是「$skinAnimation」。"
                )
            }
            fun boolField(key: String): Boolean? {
                if (!obj.has(key) || obj.isNull(key)) return null
                val value = obj.opt(key)
                if (value !is Boolean) {
                    throw HomeDslException(
                        "$path.$key 应是 true 或 false（不要加引号），现在写的是「$value」。"
                    )
                }
                return value
            }
            skinRotate = boolField("rotate")
            skinCape = boolField("cape")
        }

        return HomeNode(
            type = type,
            text = textField("text"),
            count = intField("count", 1..24),
            columns = intField("columns", 1..6),
            gap = intField("gap", 0..64),
            padding = intField("padding", 0..64),
            radius = intField("radius", 0..48),
            textSize = intField("textSize", 10..48),
            color = colorField("color"),
            background = colorField("background"),
            align = align,
            children = children,
            action = action,
            instance = obj.optString("instance").ifBlank { null }?.take(128),
            showWhen = showWhen,
            id = id,
            src = src,
            value = intField("value", 0..100),
            draw = draw,
            height = intField("height", 24..600),
            animate = animate,
            animation = skinAnimation,
            rotate = skinRotate,
            cape = skinCape
        )
    }

    private fun parseDrawCommands(
        array: JSONArray?,
        path: String
    ): List<HomeDrawCommand> {
        if (array == null) return emptyList()
        if (array.length() > 200) {
            throw HomeDslException("$path 绘制指令太多了（上限 200 条）。")
        }
        fun coord(obj: JSONObject, key: String, itemPath: String): Float {
            val value = obj.optDouble(key, 0.0)
            if (value.isNaN() || value < -50.0 || value > 150.0) {
                throw HomeDslException("$itemPath.$key 坐标应在 0 到 100 之间（百分比）。")
            }
            return value.toFloat()
        }
        return List(array.length()) { i ->
            val itemPath = "$path[$i]"
            val obj = array.optJSONObject(i)
                ?: throw HomeDslException("$itemPath 应是绘制指令对象。")
            val shape = obj.optString("shape")
            if (shape !in setOf("rect", "circle", "line", "path", "text", "image")) {
                throw HomeDslException(
                    "$itemPath.shape 只能是 rect（矩形）、circle（圆）、line（线）、" +
                        "path（折线）、text（文字）或 image（图片）。"
                )
            }
            val color = obj.optString("color").ifBlank { null }
            if (color != null && !COLOR_RE.matches(color)) {
                throw HomeDslException("$itemPath.color 颜色写法不对：「$color」。请用 #RRGGBB。")
            }
            val src = obj.optString("src").ifBlank { null }
            if (shape == "image" && (src == null || !src.startsWith("https://"))) {
                throw HomeDslException("$itemPath 图片指令要写 https 的 src。")
            }
            val pointsArray = obj.optJSONArray("points")
            val points = if (pointsArray != null) {
                if (pointsArray.length() > 200) {
                    throw HomeDslException("$itemPath.points 点太多了（上限 200）。")
                }
                List(pointsArray.length()) { j ->
                    val pair = pointsArray.optJSONArray(j)
                    if (pair == null || pair.length() < 2) {
                        throw HomeDslException("$itemPath.points[$j] 应写成 [x, y]，例如 [10, 20]。")
                    }
                    pair.optDouble(0).toFloat() to pair.optDouble(1).toFloat()
                }
            } else {
                emptyList()
            }
            if ((shape == "path" || shape == "line") && points.size < 2) {
                throw HomeDslException("$itemPath 是 $shape，要写 points 至少两个点，例如 [[0,50],[100,50]]。")
            }
            HomeDrawCommand(
                shape = shape,
                x = coord(obj, "x", itemPath),
                y = coord(obj, "y", itemPath),
                w = coord(obj, "w", itemPath),
                h = coord(obj, "h", itemPath),
                color = color,
                text = obj.optString("text").ifBlank { null }?.take(200),
                src = src,
                points = points,
                textSize = obj.optInt("textSize", 14).takeIf { it in 8..72 }
            )
        }
    }

    /** 文本变量替换：{{version}} / {{instance_count}} / {{recent_name}}。 */
    fun renderText(template: String, vars: Map<String, String>): String {
        var result = template
        for ((key, value) in vars) {
            result = result.replace("{{$key}}", value)
        }
        return result
    }

    /** 内置模板一：极简启动页。抄去改文字就能用。 */
    val TEMPLATE_MINIMAL = """
        {
          "name": "极简启动页",
          "layout": [
            { "type": "spacer", "padding": 24 },
            { "type": "clock", "align": "center" },
            { "type": "title", "text": "准备好出发了吗", "align": "center" },
            { "type": "text", "text": "上次玩的是 {{recent_name}} · 共 {{instance_count}} 个实例", "align": "center", "showWhen": "has_recent" },
            { "type": "spacer", "padding": 12 },
            { "type": "button", "text": "继续游戏", "action": "launch_recent", "showWhen": "has_recent" },
            { "type": "button", "text": "下载一个实例", "action": "open_download", "showWhen": "always" },
            { "type": "row", "gap": 12, "children": [
              { "type": "button", "text": "我的实例", "action": "open_instances" },
              { "type": "button", "text": "设置", "action": "open_settings" }
            ] },
            { "type": "text", "text": "ZyNova {{version}}", "align": "center", "textSize": 12 }
          ]
        }
    """.trimIndent()

    /** 内置模板二：游戏库墙。最近游玩 + 实例网格 + 收藏。 */
    val TEMPLATE_LIBRARY = """
        {
          "name": "游戏库",
          "layout": [
            { "type": "row", "gap": 12, "children": [
              { "type": "title", "text": "我的游戏库" },
              { "type": "clock" }
            ] },
            { "type": "search", "text": "搜索游戏、模组、整合包" },
            { "type": "title", "text": "最近游玩", "textSize": 18, "showWhen": "has_recent" },
            { "type": "recent", "count": 4, "showWhen": "has_recent" },
            { "type": "title", "text": "全部实例（{{instance_count}}）", "textSize": 18 },
            { "type": "instances", "count": 12, "columns": 3 },
            { "type": "title", "text": "我的收藏", "textSize": 18, "showWhen": "has_favorites" },
            { "type": "favorites", "count": 6, "showWhen": "has_favorites" },
            { "type": "row", "gap": 12, "children": [
              { "type": "button", "text": "下载", "action": "open_download" },
              { "type": "button", "text": "插件", "action": "open_plugin_page" },
              { "type": "button", "text": "刷新", "action": "refresh" }
            ] }
          ]
        }
    """.trimIndent()

    /** 预设一：左侧栏经典。导航在左，启动按钮在侧边栏。 */
    val PRESET_LEFT_SIDEBAR = """
        {
          "name": "左侧栏经典",
          "shell": {
            "sidebar": { "position": "left", "width": 96,
              "items": ["home", "instances", "download", "plugins", "settings"],
              "labels": true, "icons": true },
            "launchButton": { "position": "sidebar", "text": "启动游戏" },
            "topBar": { "show": false }
          },
          "layout": [
            { "type": "title", "text": "我的世界" },
            { "type": "text", "text": "上次玩的是 {{recent_name}} · 共 {{instance_count}} 个实例", "showWhen": "has_recent" },
            { "type": "recent", "count": 4, "showWhen": "has_recent" },
            { "type": "instances", "count": 9, "columns": 3 }
          ]
        }
    """.trimIndent()

    /** 预设二：右侧栏。接近官方默认，但导航顺序与文字可改。 */
    val PRESET_RIGHT_SIDEBAR = """
        {
          "name": "右侧栏",
          "shell": {
            "sidebar": { "position": "right", "width": 96,
              "items": ["home", "download", "instances", "favorites", "plugins", "settings"],
              "labels": true, "icons": true },
            "launchButton": { "position": "sidebar", "text": "开始游戏", "size": "large" },
            "topBar": { "show": true, "title": "ZyNova", "actions": ["settings"] }
          },
          "layout": [
            { "type": "clock" },
            { "type": "title", "text": "准备好出发了吗" },
            { "type": "search", "text": "搜索游戏、模组、整合包" },
            { "type": "recent", "count": 4, "showWhen": "has_recent" },
            { "type": "instances", "count": 6, "columns": 3 }
          ]
        }
    """.trimIndent()

    /** 预设三：底部导航。像手机 App 一样底部一排，启动按钮右下悬浮。 */
    val PRESET_BOTTOM_NAV = """
        {
          "name": "底部导航",
          "shell": {
            "sidebar": { "position": "bottom",
              "items": ["home", "instances", "download", "plugins", "settings"],
              "labels": true, "icons": true },
            "launchButton": { "position": "bottom_right", "text": "▶ 启动", "size": "large", "radius": 24 },
            "topBar": { "show": true, "title": "我的启动器", "actions": ["account", "settings"] }
          },
          "layout": [
            { "type": "title", "text": "晚上好" },
            { "type": "text", "text": "继续上次的冒险：{{recent_name}}", "showWhen": "has_recent" },
            { "type": "button", "text": "继续游戏", "action": "launch_recent", "showWhen": "has_recent" },
            { "type": "recent", "count": 4, "columns": 2, "showWhen": "has_recent" },
            { "type": "instances", "count": 6, "columns": 3 }
          ]
        }
    """.trimIndent()

    /** 预设四：极简无侧栏。只剩主页内容与底部居中启动按钮，设置在顶栏。 */
    val PRESET_MINIMAL_SHELL = """
        {
          "name": "极简无侧栏",
          "shell": {
            "sidebar": { "position": "hidden", "items": [] },
            "launchButton": { "position": "bottom_center", "text": "启动游戏", "size": "large", "radius": 28 },
            "topBar": { "show": true, "title": "ZyNova", "actions": ["download", "settings"] }
          },
          "layout": [
            { "type": "spacer", "padding": 24 },
            { "type": "clock", "align": "center" },
            { "type": "title", "text": "准备好出发了吗", "align": "center" },
            { "type": "text", "text": "上次玩的是 {{recent_name}}", "align": "center", "showWhen": "has_recent" },
            { "type": "recent", "count": 4, "columns": 2, "showWhen": "has_recent" }
          ]
        }
    """.trimIndent()

    /** 全部内置模板/预设（名称 to JSON），设置页一键套用。 */
    val TEMPLATES: List<Pair<String, String>> = listOf(
        "极简启动页" to TEMPLATE_MINIMAL,
        "游戏库" to TEMPLATE_LIBRARY,
        "左侧栏经典" to PRESET_LEFT_SIDEBAR,
        "右侧栏" to PRESET_RIGHT_SIDEBAR,
        "底部导航" to PRESET_BOTTOM_NAV,
        "极简无侧栏" to PRESET_MINIMAL_SHELL
    )
}

/** 当前生效的自定义主页来源。插件布局只存内存，禁用/断开即撤销。 */
sealed interface ActiveHomeLayout {
    val json: String
    val label: String

    data class User(override val json: String, override val label: String) :
        ActiveHomeLayout

    data class Plugin(
        override val json: String,
        override val label: String,
        val pluginPackage: String
    ) : ActiveHomeLayout
}

/**
 * 自定义主页存储：用户布局落盘（filesDir/home-dsl/active.json），
 * 插件首界面布局只在内存（后注册者胜，撤销回退用户布局）。
 * 两者都没有时主页走默认卡片主页；布局解析失败由渲染层回退并报错，
 * 存储层不吞坏数据，用户能一键恢复默认清掉它。
 */
object HomeDslStore {
    private const val DIR_NAME = "home-dsl"
    private const val FILE_NAME = "active.json"

    private val _active = MutableStateFlow<ActiveHomeLayout?>(null)
    val active: StateFlow<ActiveHomeLayout?> = _active.asStateFlow()

    @Volatile
    private var initialized = false
    private var userLayout: ActiveHomeLayout.User? = null
    private val pluginLayouts = LinkedHashMap<String, ActiveHomeLayout.Plugin>()

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        //filesDir 是平台类型，极端情况下可为 null：守卫住，
        //不置 initialized，下次进首界面/插件页还能重试
        val filesDir = context.filesDir ?: return
        initialized = true
        val file = File(File(filesDir, DIR_NAME), FILE_NAME)
        if (file.isFile && file.length() in 1..HomeDsl.MAX_BYTES) {
            runCatching {
                val json = file.readText()
                val layout = HomeDsl.parse(json)
                userLayout = ActiveHomeLayout.User(json, layout.name)
            }
            //坏文件不删：渲染层会回退默认并提示，用户在插件页一键恢复
            if (userLayout == null) {
                runCatching {
                    userLayout = ActiveHomeLayout.User(file.readText(), "自定义主页")
                }
            }
        }
        publish()
    }

    /** 应用本地布局（预设/开发预览导入/编辑）。先校验，坏布局不落盘。 */
    @Synchronized
    fun setUserLayout(context: Context, json: String): HomeLayout {
        val layout = HomeDsl.parse(json)
        val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
        File(dir, FILE_NAME).writeText(json)
        userLayout = ActiveHomeLayout.User(json, layout.name)
        publish()
        return layout
    }

    /** 恢复默认主页：清用户布局落盘；插件布局仍按其启用状态生效。 */
    @Synchronized
    fun clearUserLayout(context: Context) {
        runCatching { File(File(context.filesDir, DIR_NAME), FILE_NAME).delete() }
        userLayout = null
        publish()
    }

    fun currentUserJson(): String? = userLayout?.json

    /**
     * 插件编程模式注册布局（已通过宿主校验）。后注册者胜。
     * 已下架熔断的插件一律拒绝注册：升级后主页自动回退用户布局/
     * 默认主页，任何残留连接都不能把熔断插件的主页重新顶上来。
     */
    @Synchronized
    fun setPluginLayout(pluginPackage: String, label: String, json: String) {
        if (PluginBlocklist.isBlocked(pluginPackage)) return
        pluginLayouts.remove(pluginPackage)
        pluginLayouts[pluginPackage] =
            ActiveHomeLayout.Plugin(json, label, pluginPackage)
        publish()
    }

    @Synchronized
    fun clearPluginLayout(pluginPackage: String) {
        if (pluginLayouts.remove(pluginPackage) != null) publish()
    }

    private fun publish() {
        _active.value = pluginLayouts.values.lastOrNull() ?: userLayout
    }
}
