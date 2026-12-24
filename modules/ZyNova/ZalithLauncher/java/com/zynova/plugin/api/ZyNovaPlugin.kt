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

package com.zynova.plugin.api

/**
 * ZyNova 插件协议（第三层插件，独立进程版）。
 *
 * 插件是独立安装的 APK，在自己的进程里运行。宿主绑定插件声明的
 * Service，用 Messenger + Bundle 通信；插件代码永不进入宿主进程，
 * 账号令牌、AI API Key、签名等敏感数据永不进入本协议，插件进程
 * 也读不到宿主私有目录。这是「能力给满但碰不到密钥」的根基。
 *
 * 插件 manifest 声明：
 * - 一个 exported Service，intent-filter action = [ACTION_EXTENSION]，
 *   meta-data 声明 API_VERSION / CAPABILITIES（可放在 service 或
 *   application 上）；
 * - 可选：一个 exported Activity，intent-filter action =
 *   [ACTION_EXTENSION_PAGE]，作为插件独立全屏页面，宿主从插件
 *   管理页 / 主页卡片点击时拉起。
 *
 * 启用门槛：无中央审核。用户启用插件时宿主弹警告并要求锁屏凭据
 * 验证（密码 / PIN / 生物识别）；批准绑定插件签名指纹集合，签名
 * 变化必须重新警告 + 验密。
 *
 * 能力声明是强制门控，不是装饰：未声明对应 CAPABILITY_* 的消息
 * 宿主直接丢弃（代办动作回 ok=false 说明原因）。插件应把用到的
 * 能力全部声明，警告弹窗会把声明的能力列给用户看。
 *
 * 本文件是协议常量的唯一定义处。插件工程把本文件复制进自己的源码
 * 即可（见 examples/plugin-sample），不需要依赖宿主的任何类。
 */
object ZyNovaPluginApi {
    const val API_VERSION: Int = 1

    /** 插件 Service 的 intent-filter action。 */
    const val ACTION_EXTENSION: String = "com.zynova.plugin.EXTENSION"

    /** 插件全屏页面 Activity 的 intent-filter action（可选）。 */
    const val ACTION_EXTENSION_PAGE: String = "com.zynova.plugin.EXTENSION_PAGE"

    const val META_API_VERSION: String = "com.zynova.plugin.API_VERSION"
    const val META_CAPABILITIES: String = "com.zynova.plugin.CAPABILITIES"

    /** 可选：一句话插件简介（字面量或 @string 资源），管理页卡片展示。 */
    const val META_DESCRIPTION: String = "com.zynova.plugin.DESCRIPTION"

    /** 注册 / 注销主页卡片（MSG_REGISTER_CARD / MSG_UNREGISTER_CARD）。 */
    const val CAPABILITY_HOME_CARD: String = "home_card"

    /** 注册 / 清除主题覆盖（MSG_REGISTER_THEME / MSG_CLEAR_THEME）。 */
    const val CAPABILITY_THEME: String = "theme"

    /** 打开插件自己的全屏页面（代办动作 open_plugin_page）。 */
    const val CAPABILITY_PAGE: String = "page"

    /** 订阅宿主事件（MSG_SUBSCRIBE_EVENTS）。 */
    const val CAPABILITY_EVENTS: String = "events"

    /** 请求宿主代办 launch_instance / open_settings。 */
    const val CAPABILITY_ACTIONS: String = "actions"

    /**
     * 读取非敏感状态：MSG_HOST_HELLO 附带状态字段，
     * MSG_REQUEST_STATE 得到状态回复。未声明时 HELLO / STATE
     * 只带 api_version，实例名 / 版本 / 登录态 / 最近世界名一律不给。
     */
    const val CAPABILITY_STATE: String = "state"

    /** 写宿主日志（MSG_LOG）。 */
    const val CAPABILITY_LOG: String = "log"

    /**
     * 编程模式自定义主页（实验性）：插件用代码动态生成主页布局
     * （JSON 布局数据，含 shell 外壳段；也可由插件内嵌 Python 生成），宿主校验后渲染；
     * 按钮点击以 MSG_HOME_LAYOUT_BUTTON 回调插件。布局只是数据，
     * 插件代码永不进入宿主进程，也碰不到令牌/密钥。
     * 只改首界面，下载/设置等二级页面不受影响。
     */
    const val CAPABILITY_HOME_LAYOUT: String = "home_layout"

    /**
     * 首界面能力别名：manifest 里写 home 与 home_layout 等价，
     * 宿主发现时统一归一为 home_layout。推荐新插件直接写
     * home_layout，写 home 也能用。插件全部是 APK 形态，
     * JSON/Python 只是 APK 内部生成布局的两种写法。
     */
    const val CAPABILITY_HOME: String = "home"

    /**
     * Python 高级模式运行时（实验性，官方支持插件专用）：
     * 宿主把本地预览的 home.py 脚本与非敏感 ctx 发给运行时插件，
     * 它在自己进程的解释器里执行，返回布局 JSON。
     * 脚本拿不到令牌/密钥，默认无文件无网络；联网须用户单独
     * 警告验密后宿主才传 allow_network=true。
     */
    const val CAPABILITY_PYTHON_HOME: String = "python_home"

    // ---- 宿主 -> 插件 ----
    /** 绑定成功后宿主发的第一条：data 带 api_version 与非敏感状态；replyTo 是宿主 Messenger。 */
    const val MSG_HOST_HELLO: Int = 1001
    /** 主页卡片被点击：data 带 card_id。 */
    const val MSG_CARD_CLICKED: Int = 1002
    /** 宿主事件：data 带 event 与可选 instance。 */
    const val MSG_EVENT: Int = 1003
    /** 状态查询回复：data 为非敏感状态。 */
    const val MSG_STATE: Int = 1004
    /** 代办动作结果：data 带 action / ok / message。 */
    const val MSG_ACTION_RESULT: Int = 1005
    /** 插件被禁用，宿主即将解绑。 */
    const val MSG_DISABLE: Int = 1006
    /**
     * 请求首界面布局：宿主在 HELLO 后、刷新时向声明了 home_layout
     * （或别名 home）的插件发送，data 带 request_id；插件同时声明
     * state 时还带 ctx_json 非敏感数据（实例/最近/收藏/问候/版本），
     * 供动态生成 JSON 或插件内嵌 Python 的 build(ctx) 使用。
     * 插件以 MSG_REGISTER_HOME_LAYOUT
     * 回复布局 JSON。宿主不阻塞等待：超时/不回就保持用户布局或默认
     * 主页，迟到回复仍可生效（代次校验通过时）。
     */
    const val MSG_REQUEST_HOME_LAYOUT: Int = 1007
    /** 主页布局按钮被点击：data 带 button_id（布局里按钮的 id）。 */
    const val MSG_HOME_LAYOUT_BUTTON: Int = 1008
    /**
     * 运行本地预览的 Python 主页脚本：data 带 script / ctx_json /
     * store_json / allow_network / request_id。运行时插件以
     * MSG_PYTHON_HOME_RESULT 回复。宿主不阻塞等待，超时/崩溃
     * 回退默认首界面并人话报错（含脚本行号）。
     */
    const val MSG_PYTHON_HOME_RUN: Int = 1009

    // ---- 插件 -> 宿主 ----
    /** 注册 / 更新主页卡片：card_id / title / subtitle / accent_argb。 */
    const val MSG_REGISTER_CARD: Int = 2001
    /** 注销主页卡片：card_id。 */
    const val MSG_UNREGISTER_CARD: Int = 2002
    /** 注册主题覆盖：primary_argb / secondary_argb / tertiary_argb（缺省不覆盖）。 */
    const val MSG_REGISTER_THEME: Int = 2003
    /** 清除主题覆盖。 */
    const val MSG_CLEAR_THEME: Int = 2004
    /** 订阅事件：events 为逗号分隔的事件名。 */
    const val MSG_SUBSCRIBE_EVENTS: Int = 2005
    /** 查询非敏感状态，宿主以 MSG_STATE 回复到 replyTo。 */
    const val MSG_REQUEST_STATE: Int = 2006
    /** 请求宿主代办动作：action / instance / target。 */
    const val MSG_REQUEST_ACTION: Int = 2007
    /** 写宿主日志：tag / message。 */
    const val MSG_LOG: Int = 2008
    /**
     * 注册/更新首界面布局：layout_json 为 JSON 布局
     * JSON 字符串（可含 shell 段），可选 request_id 回填请求号。
     * 宿主校验通过才渲染，失败以 MSG_ACTION_RESULT 回 ok=false
     * 与人话原因，主页保持原样不崩。
     */
    const val MSG_REGISTER_HOME_LAYOUT: Int = 2009
    /** 清除编程模式主页布局，回退用户布局或默认主页。 */
    const val MSG_CLEAR_HOME_LAYOUT: Int = 2010
    /**
     * Python 脚本运行结果：layout_json（成功时）/ store_json /
     * actions_json（待宿主执行的白名单动作数组）/
     * error + error_line（失败时，行号指向 home.py）。
     */
    const val MSG_PYTHON_HOME_RESULT: Int = 2011

    // ---- Bundle 键 ----
    const val KEY_API_VERSION: String = "api_version"
    const val KEY_CARD_ID: String = "card_id"
    const val KEY_TITLE: String = "title"
    const val KEY_SUBTITLE: String = "subtitle"
    const val KEY_ACCENT_ARGB: String = "accent_argb"
    const val KEY_PRIMARY_ARGB: String = "primary_argb"
    const val KEY_SECONDARY_ARGB: String = "secondary_argb"
    const val KEY_TERTIARY_ARGB: String = "tertiary_argb"
    const val KEY_EVENT: String = "event"
    const val KEY_EVENTS: String = "events"
    const val KEY_ACTION: String = "action"
    const val KEY_INSTANCE: String = "instance"
    const val KEY_TARGET: String = "target"
    const val KEY_OK: String = "ok"
    const val KEY_MESSAGE: String = "message"
    const val KEY_TAG: String = "tag"
    const val KEY_LAYOUT_JSON: String = "layout_json"
    const val KEY_BUTTON_ID: String = "button_id"
    const val KEY_REQUEST_ID: String = "request_id"
    const val KEY_SCRIPT: String = "script"
    const val KEY_CTX_JSON: String = "ctx_json"
    const val KEY_STORE_JSON: String = "store_json"
    const val KEY_ACTIONS_JSON: String = "actions_json"
    const val KEY_ALLOW_NETWORK: String = "allow_network"
    const val KEY_ERROR: String = "error"
    const val KEY_ERROR_LINE: String = "error_line"

    // ---- 非敏感状态键（MSG_HOST_HELLO / MSG_STATE 的 data）----
    /** 当前选中实例名，无则缺省。 */
    const val STATE_CURRENT_INSTANCE: String = "current_instance"
    /** 当前实例的 Minecraft 版本，无则缺省。 */
    const val STATE_MINECRAFT_VERSION: String = "minecraft_version"
    /** 是否已登录账号（只给布尔，永不给令牌与账号标识）。 */
    const val STATE_LOGGED_IN: String = "logged_in"
    /** 最近游玩世界名列表（StringArrayList，最多 4 个）。 */
    const val STATE_RECENT_WORLDS: String = "recent_worlds"

    // ---- 事件名 ----
    const val EVENT_GAME_LAUNCHED: String = "game_launched"
    const val EVENT_GAME_EXITED: String = "game_exited"
    const val EVENT_INSTANCE_CHANGED: String = "instance_changed"
    const val EVENT_DOWNLOAD_FINISHED: String = "download_finished"

    // ---- 代办动作 ----
    /** 启动实例：instance 为实例名，缺省启动当前选中实例。 */
    const val ACTION_LAUNCH_INSTANCE: String = "launch_instance"
    /** 打开设置页：target 为 basic/game/renderer/network/ai/advanced/plugins/about。 */
    const val ACTION_OPEN_SETTINGS: String = "open_settings"
    /** 打开插件自己的全屏页面（需 page 能力；与布局动作 open_plugin_page 打开设置插件页不同）。 */
    const val ACTION_OPEN_PLUGIN_PAGE: String = "open_plugin_page"
    /** 继续最近游玩/当前选中实例（等价 launch_instance 不带 instance）。 */
    const val ACTION_LAUNCH_RECENT: String = "launch_recent"
    /** 打开实例列表（官方页，只能跳转）。 */
    const val ACTION_OPEN_INSTANCES: String = "open_instances"
    /** 打开下载页（官方页，只能跳转）。 */
    const val ACTION_OPEN_DOWNLOAD: String = "open_download"
}

/** 主页卡片的声明式描述（跨进程传递，不含回调；点击走 MSG_CARD_CLICKED）。 */
data class PluginHomeCard(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val accentColorArgb: Long? = null
)

/** 主题颜色覆盖，ARGB Long，null 表示不覆盖该色。 */
data class PluginThemeOverride(
    val primaryArgb: Long? = null,
    val secondaryArgb: Long? = null,
    val tertiaryArgb: Long? = null
)
