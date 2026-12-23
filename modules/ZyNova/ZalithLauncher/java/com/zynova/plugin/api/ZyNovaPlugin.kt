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
 * ZyNova 代码插件 API（第三层插件）。
 *
 * 插件是一个独立安装的 APK，在 AndroidManifest 中声明 intent-filter
 * action `com.zynova.plugin.EXTENSION`，并用 meta-data 声明
 * `com.zynova.plugin.API_VERSION`、`com.zynova.plugin.ENTRY_CLASS` 与
 * `com.zynova.plugin.CAPABILITIES`。入口类实现本接口、提供无参构造器，
 * 宿主用 DexClassLoader 加载插件 APK 代码后实例化入口类。
 *
 * 审核规则：只有包名 + 签名证书指纹进入宿主审核名单的插件才标「已审核」
 * 并可公开分发；未审核插件默认禁用，用户在插件管理页明确确认风险后
 * 才能启用，且仅供私下使用。详见仓库 docs/zh/plugin.md。
 *
 * 本 API 包（com.zynova.plugin.api）由宿主提供，插件编译时以 provided
 * 方式引用、**不要把 API 类打包进插件 APK**，否则类加载器身份不一致，
 * 宿主会拒绝加载。
 */
interface ZyNovaPlugin {
    /**
     * 插件被启用并加载成功后调用。在这里通过 [context] 注册主页卡片、
     * 主题覆盖等。抛出的异常会被宿主捕获，插件会被禁用并在管理页
     * 显示错误，不会让宿主崩溃。
     */
    fun onLoad(context: PluginContext)

    /** 插件被禁用 / 卸载 / 宿主重载前调用，释放插件自己持有的资源。 */
    fun onUnload()
}

/** 宿主当前支持的插件 API 版本。插件 meta-data 声明的版本高于此值会被拒绝加载。 */
object ZyNovaPluginApi {
    const val API_VERSION: Int = 1

    /** 插件在 AndroidManifest 里声明的 intent-filter action。 */
    const val ACTION_EXTENSION: String = "com.zynova.plugin.EXTENSION"

    const val META_API_VERSION: String = "com.zynova.plugin.API_VERSION"
    const val META_ENTRY_CLASS: String = "com.zynova.plugin.ENTRY_CLASS"
    const val META_CAPABILITIES: String = "com.zynova.plugin.CAPABILITIES"

    /** 能力：注册主页卡片。 */
    const val CAPABILITY_HOME_CARD: String = "home_card"

    /** 能力：注册主题颜色覆盖。 */
    const val CAPABILITY_THEME: String = "theme"

    /** 能力：在插件管理页提供设置入口（预留，当前版本仅声明用途）。 */
    const val CAPABILITY_SETTINGS: String = "settings"
}

/**
 * 插件运行时上下文。所有注册方法都可重复调用，同 id 卡片后注册覆盖先注册；
 * 插件被禁用后，宿主自动撤销该插件注册的全部卡片与主题覆盖。
 */
interface PluginContext {
    /** 插件自己的包名。 */
    val packageName: String

    /** 注册一张主页卡片，渲染在主页「插件卡片」区。 */
    fun registerHomeCard(card: PluginHomeCard)

    /** 注销一张已注册的主页卡片。 */
    fun unregisterHomeCard(cardId: String)

    /**
     * 注册主题颜色覆盖。多个插件同时注册时，后启用的覆盖先启用的；
     * 插件禁用后自动恢复宿主原主题。
     */
    fun registerThemeOverride(override: PluginThemeOverride)

    /** 清除本插件注册的主题覆盖。 */
    fun clearThemeOverride()

    /** 插件私有偏好存储（宿主代管，按插件包名隔离）。 */
    fun preferences(): PluginPreferences

    /** 写一条日志到宿主日志（tag 会自动带插件包名前缀）。 */
    fun log(tag: String, message: String)
}

/**
 * 主页卡片。颜色用 ARGB Long（如 0xFF6750A4）表达，避免插件依赖 Compose。
 *
 * @param id 插件内唯一 id
 * @param title 卡片标题
 * @param subtitle 卡片副标题，可空
 * @param accentColorArgb 强调色（卡片左侧色条），null 用宿主主题色
 * @param onClick 点击回调，在主线程调用；异常会被宿主捕获，不会崩溃
 */
data class PluginHomeCard(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val accentColorArgb: Long? = null,
    val onClick: () -> Unit = {}
)

/**
 * 主题颜色覆盖，均为 ARGB Long，null 表示不覆盖该色。
 * 覆盖会作用到宿主 MaterialTheme 的对应颜色上。
 */
data class PluginThemeOverride(
    val primaryArgb: Long? = null,
    val secondaryArgb: Long? = null,
    val tertiaryArgb: Long? = null
)

/** 插件私有键值存储。 */
interface PluginPreferences {
    fun getString(key: String, defaultValue: String? = null): String?
    fun putString(key: String, value: String?)
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getInt(key: String, defaultValue: Int = 0): Int
    fun putInt(key: String, value: Int)
    fun remove(key: String)
    fun clear()
}
