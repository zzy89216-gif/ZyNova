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

import com.zynova.plugin.api.ZyNovaPluginApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * API v2 全面开放扩展注册表。
 *
 * 开放面：任意界面贡献、导航/设置条目、自带引擎（如 Rust 重写版，
 * 引擎本体在插件进程运行，宿主只负责入口与启动）、下载镜像规则、
 * 游戏启动 JVM 参数钩子。
 *
 * 不开放面（硬边界）：账号令牌、AI 接口密钥、签名材料、宿主私有
 * 目录——插件仍在自己进程运行，本注册表只收校验过的数据，任何
 * 含密钥字样的启动参数一律拒绝。下载规则只追加镜像源、原始源
 * 保留且哈希校验不变，插件改不了校验逻辑本身。
 */
data class PluginSurfaceContribution(
    val pluginPackage: String,
    val pluginLabel: String,
    val surface: String,
    val layoutJson: String
)

data class PluginEngineContribution(
    val pluginPackage: String,
    val pluginLabel: String,
    val engineId: String,
    val title: String,
    val subtitle: String? = null,
    val versionSupport: String? = null
)

data class PluginEntryContribution(
    val pluginPackage: String,
    val pluginLabel: String,
    val entryId: String,
    val title: String,
    val subtitle: String? = null,
    val surface: String? = null,
    val kind: String
)

data class PluginDomainExtension(
    val pluginPackage: String,
    val pluginLabel: String,
    val kind: String,
    val entryId: String,
    val title: String,
    val subtitle: String? = null,
    val target: String? = null
)

data class PluginDownloadRule(
    val pluginPackage: String,
    val urlPrefix: String,
    val mirrorPrefix: String
)

object PluginExtensionValidation {
    val SURFACES = setOf(
        ZyNovaPluginApi.SURFACE_HOME, ZyNovaPluginApi.SURFACE_DOWNLOAD,
        ZyNovaPluginApi.SURFACE_SETTINGS, ZyNovaPluginApi.SURFACE_INSTANCES,
        ZyNovaPluginApi.SURFACE_MULTIPLAYER, ZyNovaPluginApi.SURFACE_MUSIC,
        ZyNovaPluginApi.SURFACE_ABOUT, ZyNovaPluginApi.SURFACE_GAME_OVERLAY,
        ZyNovaPluginApi.SURFACE_TOP_BAR, ZyNovaPluginApi.SURFACE_SIDEBAR
    )
    private val ID_REGEX = Regex("^[A-Za-z0-9._-]{1,64}$")
    private val SECRET_WORDS = listOf(
        "token", "secret", "password", "passwd", "api_key", "apikey",
        "access_key", "private_key", "credential", "refresh_token",
        "auth", "session", "cookie", "bearer"
    )
    //可改变游戏进程代码加载的参数一律拒绝
    private val FORBIDDEN_ARG_PREFIXES = listOf(
        "-javaagent", "-agentlib", "-agentpath", "-cp", "-classpath",
        "--class-path", "-djava.library.path", "-djava.class.path",
        "-djava.system.class.loader", "-djava.security.manager"
    )

    fun validId(id: String?): Boolean = id != null && ID_REGEX.matches(id)
    fun validSurface(surface: String?): Boolean = surface in SURFACES

    /** 下载规则：两端都必须 https、带主机、无用户信息段，防凭据注入与降级。 */
    fun validDownloadRule(urlPrefix: String?, mirrorPrefix: String?): Boolean {
        fun ok(prefix: String?): Boolean {
            if (prefix.isNullOrBlank() || prefix.length > 512) return false
            if (!prefix.startsWith("https://")) return false
            val rest = prefix.removePrefix("https://")
            val host = rest.substringBefore('/')
            return host.isNotBlank() && '@' !in host &&
                !PluginText.hasUnsafe(prefix) && ' ' !in prefix
        }
        return ok(urlPrefix) && ok(mirrorPrefix) && urlPrefix != mirrorPrefix
    }

    /**
     * 启动 JVM 参数校验：长度/数量上限、无换行、拒绝 @argfile 与
     * 含密钥字样的 -D 系统属性（密钥永不经插件参数进游戏进程）。
     */
    fun validJvmArg(arg: String): Boolean {
        if (arg.isBlank() || arg.length > 512) return false
        if (PluginText.hasUnsafe(arg) || '\n' in arg || '\r' in arg) return false
        if (arg.startsWith("@")) return false
        val lower = arg.lowercase()
        if (FORBIDDEN_ARG_PREFIXES.any { lower.startsWith(it) }) return false
        if (SECRET_WORDS.any { it in lower } &&
            (lower.startsWith("-d") || lower.startsWith("--"))) return false
        return true
    }

    fun sanitizeJvmArgs(args: List<String>): List<String> =
        args.filter { validJvmArg(it) }.distinct().take(64)
}

/** 领域扩展 kind -> 渲染所在界面；全部开放不留保留项，隐私除外。 */
object PluginSurfaceMapping {
    fun surfaceForDomainKind(kind: String): String = when (kind) {
        "file_browser", "version_hook", "storage_provider" ->
            ZyNovaPluginApi.SURFACE_INSTANCES
        else -> ZyNovaPluginApi.SURFACE_SETTINGS
    }

    /** 引擎入口渲染在下载页，与版本放在一起。 */
    val ENGINE_SURFACE: String = ZyNovaPluginApi.SURFACE_DOWNLOAD
}

object PluginExtensions {
    private const val MAX_ENGINES_PER_PLUGIN = 4
    private const val MAX_ENTRIES_PER_PLUGIN = 16
    private const val MAX_RULES_PER_PLUGIN = 16
    private const val MAX_SURFACES_PER_PLUGIN = 10

    private val _surfaces =
        MutableStateFlow<List<PluginSurfaceContribution>>(emptyList())
    val surfaces: StateFlow<List<PluginSurfaceContribution>> =
        _surfaces.asStateFlow()

    private val _engines =
        MutableStateFlow<List<PluginEngineContribution>>(emptyList())
    val engines: StateFlow<List<PluginEngineContribution>> =
        _engines.asStateFlow()

    private val _entries =
        MutableStateFlow<List<PluginEntryContribution>>(emptyList())
    val entries: StateFlow<List<PluginEntryContribution>> =
        _entries.asStateFlow()

    val DOMAIN_KINDS = setOf(
        "file_browser", "account_type", "renderer_backend",
        "network_rule", "version_hook", "storage_provider",
        "system_service", "core_module"
    )
    private val _domainExtensions =
        MutableStateFlow<List<PluginDomainExtension>>(emptyList())
    val domainExtensions: StateFlow<List<PluginDomainExtension>> =
        _domainExtensions.asStateFlow()

    @Synchronized
    fun registerDomainExtension(ext: PluginDomainExtension): Boolean {
        if (ext.kind !in DOMAIN_KINDS) return false
        val current = _domainExtensions.value
        val mine = current.count { it.pluginPackage == ext.pluginPackage }
        val exists = current.any {
            it.pluginPackage == ext.pluginPackage &&
                it.kind == ext.kind && it.entryId == ext.entryId
        }
        if (!exists && mine >= 32) return false
        _domainExtensions.value = current.filterNot {
            it.pluginPackage == ext.pluginPackage &&
                it.kind == ext.kind && it.entryId == ext.entryId
        } + ext
        return true
    }

    @Synchronized
    fun unregisterDomainExtension(
        pluginPackage: String, kind: String, entryId: String
    ) {
        _domainExtensions.update { list ->
            list.filterNot {
                it.pluginPackage == pluginPackage &&
                    it.kind == kind && it.entryId == entryId
            }
        }
    }

    private val downloadRules = LinkedHashMap<String, List<PluginDownloadRule>>()
    private val launchArgsByPlugin = LinkedHashMap<String, List<String>>()

    @Synchronized
    fun registerSurface(contribution: PluginSurfaceContribution): Boolean {
        val current = _surfaces.value
        val mine = current.count { it.pluginPackage == contribution.pluginPackage }
        val exists = current.any {
            it.pluginPackage == contribution.pluginPackage &&
                it.surface == contribution.surface
        }
        if (!exists && mine >= MAX_SURFACES_PER_PLUGIN) return false
        _surfaces.value = current.filterNot {
            it.pluginPackage == contribution.pluginPackage &&
                it.surface == contribution.surface
        } + contribution
        return true
    }

    @Synchronized
    fun clearSurface(pluginPackage: String, surface: String) {
        _surfaces.update { list ->
            list.filterNot {
                it.pluginPackage == pluginPackage && it.surface == surface
            }
        }
    }

    @Synchronized
    fun registerEngine(engine: PluginEngineContribution): Boolean {
        val current = _engines.value
        val mine = current.count { it.pluginPackage == engine.pluginPackage }
        val exists = current.any {
            it.pluginPackage == engine.pluginPackage &&
                it.engineId == engine.engineId
        }
        if (!exists && mine >= MAX_ENGINES_PER_PLUGIN) return false
        _engines.value = current.filterNot {
            it.pluginPackage == engine.pluginPackage &&
                it.engineId == engine.engineId
        } + engine
        return true
    }

    @Synchronized
    fun unregisterEngine(pluginPackage: String, engineId: String) {
        _engines.update { list ->
            list.filterNot {
                it.pluginPackage == pluginPackage && it.engineId == engineId
            }
        }
    }

    fun findEngine(pluginPackage: String, engineId: String):
        PluginEngineContribution? = _engines.value.firstOrNull {
        it.pluginPackage == pluginPackage && it.engineId == engineId
    }

    @Synchronized
    fun registerEntry(entry: PluginEntryContribution): Boolean {
        val current = _entries.value
        val mine = current.count { it.pluginPackage == entry.pluginPackage }
        val exists = current.any {
            it.pluginPackage == entry.pluginPackage &&
                it.entryId == entry.entryId && it.kind == entry.kind
        }
        if (!exists && mine >= MAX_ENTRIES_PER_PLUGIN) return false
        _entries.value = current.filterNot {
            it.pluginPackage == entry.pluginPackage &&
                it.entryId == entry.entryId && it.kind == entry.kind
        } + entry
        return true
    }

    @Synchronized
    fun unregisterEntry(pluginPackage: String, entryId: String) {
        _entries.update { list ->
            list.filterNot {
                it.pluginPackage == pluginPackage && it.entryId == entryId
            }
        }
    }

    @Synchronized
    fun registerDownloadRule(rule: PluginDownloadRule): Boolean {
        val mine = downloadRules[rule.pluginPackage].orEmpty()
        if (mine.size >= MAX_RULES_PER_PLUGIN &&
            mine.none { it.urlPrefix == rule.urlPrefix }
        ) return false
        downloadRules[rule.pluginPackage] =
            mine.filterNot { it.urlPrefix == rule.urlPrefix } + rule
        return true
    }

    @Synchronized
    fun clearDownloadRules(pluginPackage: String) {
        downloadRules.remove(pluginPackage)
    }

    /**
     * 下载源扩展：原始源原样保留在前，插件镜像源追加在后。
     * 哈希校验在下载引擎内照常执行，镜像内容不对会被校验拒绝。
     */
    @Synchronized
    fun expandDownloadUrls(urls: List<String>): List<String> {
        if (downloadRules.isEmpty() || urls.isEmpty()) return urls
        val rules = downloadRules.values.flatten()
        if (rules.isEmpty()) return urls
        val expanded = LinkedHashSet(urls)
        for (url in urls) {
            for (rule in rules) {
                val prefix = rule.urlPrefix
                //主机边界：前缀后须是 / ? # 或恰好结束，防 cdn.example.com 匹配 evil 域名
                val boundaryOk = url == prefix ||
                    (url.startsWith(prefix) && url.getOrNull(prefix.length) in listOf('/', '?', '#')) ||
                    prefix.endsWith('/')
                if (boundaryOk && url.startsWith(prefix)) {
                    expanded += rule.mirrorPrefix + url.removePrefix(prefix)
                }
            }
        }
        //原始源永不截断，镜像追加上限 16
        return urls + expanded.filterNot { it in urls }.take(16)
    }

    @Synchronized
    fun registerLaunchHook(pluginPackage: String, args: List<String>) {
        val clean = PluginExtensionValidation.sanitizeJvmArgs(args)
        if (clean.isEmpty()) launchArgsByPlugin.remove(pluginPackage)
        else launchArgsByPlugin[pluginPackage] = clean
    }

    @Synchronized
    fun clearLaunchHook(pluginPackage: String) {
        launchArgsByPlugin.remove(pluginPackage)
    }

    /** 启动链路取插件 JVM 参数（已校验；无插件钩子时为空）。 */
    @Synchronized
    fun launchJvmArgs(): List<String> =
        launchArgsByPlugin.values.flatten().distinct().take(128)

    /** 插件禁用/撤销/卸载时整包撤销全部扩展贡献。 */
    @Synchronized
    fun removePlugin(pluginPackage: String) {
        _surfaces.update { it.filterNot { s -> s.pluginPackage == pluginPackage } }
        _engines.update { it.filterNot { e -> e.pluginPackage == pluginPackage } }
        _entries.update { it.filterNot { e -> e.pluginPackage == pluginPackage } }
        _domainExtensions.update {
            it.filterNot { e -> e.pluginPackage == pluginPackage }
        }
        downloadRules.remove(pluginPackage)
        launchArgsByPlugin.remove(pluginPackage)
    }
}
