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

package com.movtery.zalithlauncher.plugin

/**
 * 已发现的插件 APK 的静态信息（不含运行状态）。
 *
 * @param packageName 插件包名
 * @param label 插件应用名（取插件 APK 的 application label，已清洗截断）
 * @param versionName 插件版本名
 * @param versionCode 插件版本号
 * @param apiVersion meta-data 声明的插件 API 版本，缺失为 0
 * @param serviceClass 插件 Service 类全名（跨进程绑定目标）
 * @param pageClass 插件全屏页面 Activity 类全名，无页面为空串
 * @param capabilities meta-data 声明的能力集合（只保留宿主认识的能力名）
 * @param certSha256 签名证书 SHA-256 指纹集合：单签名为大写冒号分隔
 *   指纹，多签名为多个指纹排序后以 "+" 连接；取不到为空串。
 *   批准绑定的是整个集合，任一签名者变化都使批准失效。
 * @param description meta-data 声明的一句话简介，未声明为空串
 * @param serviceBindable Service 是否可被宿主绑定（exported 且无权限保护）；
 *   false 时启用会明确失败，不进入无限重连
 * @param pageOpenable 页面 Activity 是否可被宿主拉起（exported 且无权限保护）
 */
data class DiscoveredPlugin(
    val packageName: String,
    val label: String,
    val versionName: String,
    val versionCode: Long,
    val apiVersion: Int,
    val serviceClass: String,
    val pageClass: String,
    val capabilities: Set<String>,
    val certSha256: String,
    val description: String = "",
    val serviceBindable: Boolean = true,
    val pageOpenable: Boolean = true,
) {
    /** 指纹短码（首个签名者前 8 + 后 4 个十六进制字符），警告弹窗展示用。 */
    val certShort: String
        get() {
            val parts = certSha256.split('+').filter { it.isNotEmpty() }
            if (parts.isEmpty()) return ""
            val hex = parts.first().replace(":", "")
            val short = if (hex.length >= 12) {
                hex.take(8) + "…" + hex.takeLast(4)
            } else {
                parts.first()
            }
            return if (parts.size > 1) "$short (+${parts.size - 1})" else short
        }
}

/** 插件运行状态。 */
enum class PluginLoadState {
    /** 未启用（默认状态；警告 + 锁屏验密通过前停在这里）。 */
    DISABLED,

    /** 用户已启用，正在首次绑定插件进程。 */
    CONNECTING,

    /** 已启用且已绑定插件进程。 */
    LOADED,

    /**
     * 用户已启用但连接暂时断开（插件进程被系统 / OEM 后台杀掉等），
     * 宿主正在自动重连。启用意愿不变，开关保持开。
     */
    RECONNECTING,

    /** 已启用但存在无法靠重连解决的错误（如 API 版本不受支持）。 */
    FAILED
}

/** 管理页展示用：静态信息 + 运行状态 + 错误信息。 */
data class PluginStatus(
    val plugin: DiscoveredPlugin,
    val state: PluginLoadState,
    val error: String? = null,
    /**
     * 持久化的用户启用意愿（批准且未禁用，签名匹配时为 true）。
     * FAILED 时开关按意愿显示，用户能拨关清掉意愿，
     * 不会卡在「显示关但意愿开、每次刷新重试」的状态。
     */
    val enabledIntent: Boolean = false
) {
    /** 开关显示：有启用意愿，或连接对象存在（连接中 / 已连接 / 重连中）。 */
    val enabled: Boolean
        get() = enabledIntent ||
            state == PluginLoadState.LOADED ||
            state == PluginLoadState.CONNECTING ||
            state == PluginLoadState.RECONNECTING
}

/**
 * 插件文本清洗：插件传来的卡片 / 日志文本与插件自报的 label / 简介
 * 一律不可信。去掉控制字符、双向控制符（bidi 仿冒）、零宽字符与
 * BOM，换行 / 制表折成空格，再截断到上限。
 */
internal object PluginText {

    fun sanitize(input: String?, maxLength: Int): String {
        if (input.isNullOrEmpty() || maxLength <= 0) return ""
        val source = input.trim()
        val builder = StringBuilder(minOf(source.length, maxLength))
        for (ch in source) {
            if (builder.length >= maxLength) break
            when {
                ch == '\n' || ch == '\r' || ch == '\t' -> builder.append(' ')
                ch.isISOControl() -> Unit
                isInvisibleOrBidi(ch) -> Unit
                else -> builder.append(ch)
            }
        }
        var result = builder.toString().trim()
        //截断可能把代理对劈成一半，尾部孤立的高代理直接去掉
        if (result.isNotEmpty() && result.last().isHighSurrogate()) {
            result = result.dropLast(1).trimEnd()
        }
        return result
    }

    /** 是否含控制符 / 双向控制符（实例名等需精确匹配的字段用它拒绝而非清洗）。 */
    fun hasUnsafe(input: String): Boolean =
        input.any { it.isISOControl() || isInvisibleOrBidi(it) }

    private fun isInvisibleOrBidi(ch: Char): Boolean =
        ch in '\u200B'..'\u200F' || //零宽空格 / 连接符 / LRM / RLM
            ch in '\u202A'..'\u202E' || //双向嵌入 / 覆盖控制符
            ch in '\u2066'..'\u2069' || //双向隔离控制符
            ch == '\uFEFF' || //BOM / 零宽不换行空格
            ch == '\u2028' || ch == '\u2029' || //行 / 段分隔符
            ch == '\u00AD' //软连字符
}

/**
 * 已确认会把宿主带崩、已从工坊下架的插件熔断名单。
 *
 * 工坊下架只让新用户装不到；已经装在设备上、且此前已批准启用的
 * 插件升级宿主后仍会被自动激活。名单内的包名宿主一律不再绑定 /
 * 激活、不再请求首界面布局，管理页保留条目并写明原因，用户能
 * 拨关、撤销或卸载；工坊解析也跳过名单内条目，CDN / 本地缓存
 * 里的旧索引不会把它重新推给用户。
 *
 * 名单只按包名精确匹配（包名大小写敏感）：空 / 空白包名不命中，
 * 不误伤其他插件。新增条目必须有真机崩溃证据并同步工坊下架。
 */
internal object PluginBlocklist {

    private val BLOCKED_PACKAGES = setOf(
        //「ZL2 风格主页（非官方）」1.0：打开插件界面即崩，已下架。
        "com.zynova.plugin.zl2home"
    )

    /** 熔断包名集合（升级迁移检测已装用户、清残留主页布局用）。 */
    val packages: Set<String> get() = BLOCKED_PACKAGES

    fun isBlocked(packageName: String?): Boolean =
        !packageName.isNullOrBlank() && packageName in BLOCKED_PACKAGES
}

/**
 * 单插件失败隔离：加载 / 激活单个插件时抛出的异常只跳过该插件，
 * 不拖垮插件页、首界面或其他插件。
 *
 * 静态初始化失败（[ExceptionInInitializerError] /
 * [NoClassDefFoundError]，如单例初始化里对 null 调 getClass()）
 * 必须被隔离——这类类初始化失败后已被毒化，后续触碰还会再抛，
 * 放行它等于打开插件页必崩。取消与真正的虚拟机错误
 * （OOM、栈溢出等）不吞，照常上抛。
 *
 * @return 成功时返回 [block] 的结果，失败时回调 [onFailure]
 *   记录原因并返回 null；[onFailure] 自己抛异常也不会二次崩溃。
 */
internal object PluginFailureIsolation {

    fun <T> runOrNull(onFailure: (Throwable) -> Unit, block: () -> T): T? =
        try {
            block()
        } catch (t: Throwable) {
            if (t is java.util.concurrent.CancellationException ||
                t is ThreadDeath ||
                (t is VirtualMachineError &&
                    t !is ExceptionInInitializerError &&
                    t !is NoClassDefFoundError)
            ) {
                throw t
            }
            try {
                onFailure(t)
            } catch (_: Throwable) {
                //记录失败本身不能再把宿主带崩
            }
            null
        }
}
