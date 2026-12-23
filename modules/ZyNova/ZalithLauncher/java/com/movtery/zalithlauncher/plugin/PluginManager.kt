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

import android.content.Context
import com.movtery.zalithlauncher.utils.logging.Logger
import com.zynova.plugin.api.PluginContext
import com.zynova.plugin.api.PluginHomeCard
import com.zynova.plugin.api.PluginPreferences
import com.zynova.plugin.api.PluginThemeOverride
import com.zynova.plugin.api.ZyNovaPlugin
import com.zynova.plugin.api.ZyNovaPluginApi
import dalvik.system.DexClassLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * 插件管理器：发现、审核门校验、DexClassLoader 加载、启停。
 *
 * 安全边界（务必理解）：代码插件与宿主同进程运行，拥有宿主的全部
 * 权限与数据访问能力，**没有沙箱**。审核门（已审核名单 / 未审核
 * 确认）是分发与信任机制，不是隔离机制。未审核插件只能由用户
 * 确认风险后私下使用，公开分发必须先经维护者审核进名单。
 *
 * 加载失败（入口类缺失、API 版本过高、onLoad 抛异常等）一律捕获：
 * 撤销该插件已注册内容、记录错误、在管理页展示，绝不让宿主崩溃。
 */
object PluginManager {

    private const val TAG = "PluginManager"

    private val _statuses = MutableStateFlow<List<PluginStatus>>(emptyList())
    val statuses: StateFlow<List<PluginStatus>> = _statuses.asStateFlow()

    /** 已加载插件实例，key 为包名。 */
    private val loaded = HashMap<String, ZyNovaPlugin>()

    /** 加载错误记录，key 为包名。 */
    private val errors = HashMap<String, String>()

    @Volatile
    private var initialized = false

    /**
     * 初始化：发现插件并加载用户此前已启用（且签名未变、未审核已确认）
     * 的插件。重复调用只刷新发现结果，不重复加载已加载插件。
     * 应在后台线程调用（PackageManager 查询 + dex 加载）。
     */
    @Synchronized
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        val trust = PluginTrustStore(appContext)
        val discovered = PluginDiscovery.discover(appContext)
        //已卸载插件：卸载其实例并撤销注册
        val discoveredPackages = discovered.map { it.packageName }.toSet()
        loaded.keys.filter { it !in discoveredPackages }.toList().forEach { pkg ->
            unloadPlugin(pkg)
        }
        errors.keys.retainAll(discoveredPackages)
        for (plugin in discovered) {
            if (loaded.containsKey(plugin.packageName)) continue
            if (!trust.isEnabled(plugin)) continue
            if (!plugin.reviewed && !trust.hasAcknowledgedUnreviewed(plugin)) {
                //签名变化后旧确认失效：不加载，等用户重新确认
                Logger.warning(TAG, "插件 ${plugin.packageName} 未审核确认已失效（签名变化？），跳过加载")
                continue
            }
            loadPlugin(appContext, plugin)
        }
        publishStatuses(discovered)
        initialized = true
    }

    /** 重新发现并刷新状态（管理页打开 / 插件安装卸载后调用）。 */
    @Synchronized
    fun refresh(context: Context) {
        initialize(context)
    }

    fun isInitialized(): Boolean = initialized

    /**
     * 启用插件。未审核插件必须先 [acknowledgeUnreviewed] 为 true
     * （用户已在管理页确认风险），否则拒绝启用。
     * @return 启用后的状态（LOADED 或 FAILED，错误在 status.error）
     */
    @Synchronized
    fun enable(
        context: Context,
        plugin: DiscoveredPlugin,
        acknowledgeUnreviewed: Boolean
    ): PluginStatus {
        val appContext = context.applicationContext
        val trust = PluginTrustStore(appContext)
        if (!plugin.reviewed) {
            if (!acknowledgeUnreviewed && !trust.hasAcknowledgedUnreviewed(plugin)) {
                return statusOf(plugin).copy(
                    state = PluginLoadState.FAILED,
                    error = "未审核插件需要先确认风险才能启用"
                )
            }
            trust.acknowledgeUnreviewed(plugin)
        }
        trust.setEnabled(plugin)
        errors.remove(plugin.packageName)
        if (!loaded.containsKey(plugin.packageName)) {
            loadPlugin(appContext, plugin)
        }
        val discovered = PluginDiscovery.discover(appContext)
        publishStatuses(discovered)
        return _statuses.value.firstOrNull { it.plugin.packageName == plugin.packageName }
            ?: statusOf(plugin)
    }

    /** 禁用插件：调用 onUnload、撤销注册、清除启用记录。 */
    @Synchronized
    fun disable(context: Context, plugin: DiscoveredPlugin) {
        val appContext = context.applicationContext
        PluginTrustStore(appContext).setDisabled(plugin.packageName)
        unloadPlugin(plugin.packageName)
        errors.remove(plugin.packageName)
        publishStatuses(PluginDiscovery.discover(appContext))
    }

    private fun statusOf(plugin: DiscoveredPlugin): PluginStatus {
        val error = errors[plugin.packageName]
        return PluginStatus(
            plugin = plugin,
            state = when {
                loaded.containsKey(plugin.packageName) -> PluginLoadState.LOADED
                error != null -> PluginLoadState.FAILED
                else -> PluginLoadState.DISABLED
            },
            error = error
        )
    }

    private fun publishStatuses(discovered: List<DiscoveredPlugin>) {
        _statuses.value = discovered.map { statusOf(it) }
    }

    /**
     * 用 DexClassLoader 加载插件 APK 并实例化入口类。
     * 父加载器是宿主类加载器，插件看到的 com.zynova.plugin.api 与
     * 宿主是同一份类；插件若把 API 类打包进自己的 APK，会因类身份
     * 不一致在强转时失败并被捕获为加载错误。
     */
    private fun loadPlugin(context: Context, plugin: DiscoveredPlugin) {
        try {
            require(plugin.entryClass.isNotEmpty()) {
                "meta-data 缺少 ${ZyNovaPluginApi.META_ENTRY_CLASS}"
            }
            require(plugin.apiVersion in 1..ZyNovaPluginApi.API_VERSION) {
                "插件 API 版本 ${plugin.apiVersion} 不受支持（宿主支持 1..${ZyNovaPluginApi.API_VERSION}）"
            }
            require(plugin.apkPath.isNotEmpty() && File(plugin.apkPath).exists()) {
                "插件 APK 路径不存在：${plugin.apkPath}"
            }
            val optimizedDir = File(context.codeCacheDir, "plugin_dex/${plugin.packageName}")
            optimizedDir.mkdirs()
            val classLoader = DexClassLoader(
                plugin.apkPath,
                optimizedDir.absolutePath,
                plugin.nativeLibraryDir,
                javaClass.classLoader
            )
            val entryClass = classLoader.loadClass(plugin.entryClass)
            val instance = entryClass.getDeclaredConstructor().newInstance()
            val pluginInstance = instance as? ZyNovaPlugin
                ?: throw IllegalStateException(
                    "入口类 ${plugin.entryClass} 未实现 com.zynova.plugin.api.ZyNovaPlugin" +
                        "（注意不要把 API 类打包进插件 APK）"
                )
            pluginInstance.onLoad(HostPluginContext(context, plugin))
            loaded[plugin.packageName] = pluginInstance
            errors.remove(plugin.packageName)
            Logger.info(
                TAG,
                "插件已加载：${plugin.label} (${plugin.packageName}) " +
                    if (plugin.reviewed) "[已审核]" else "[未审核·私下使用]"
            )
        } catch (t: Throwable) {
            //回滚半成品注册，记录错误，宿主继续运行
            PluginRegistry.removePlugin(plugin.packageName)
            loaded.remove(plugin.packageName)
            val message = generateSequence(t) { it.cause }
                .joinToString(" <- ") { cause ->
                    "${cause.javaClass.simpleName}: ${cause.message ?: ""}"
                }
            errors[plugin.packageName] = message
            Logger.error(TAG, "插件加载失败：${plugin.packageName}，$message", t)
        }
    }

    private fun unloadPlugin(packageName: String) {
        loaded.remove(packageName)?.let { instance ->
            try {
                instance.onUnload()
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 $packageName onUnload 异常", t)
            }
        }
        PluginRegistry.removePlugin(packageName)
    }

    /** 宿主侧 PluginContext 实现，按插件包名隔离注册与偏好。 */
    private class HostPluginContext(
        private val context: Context,
        private val plugin: DiscoveredPlugin
    ) : PluginContext {

        override val packageName: String get() = plugin.packageName

        override fun registerHomeCard(card: PluginHomeCard) {
            PluginRegistry.registerCard(plugin, card)
        }

        override fun unregisterHomeCard(cardId: String) {
            PluginRegistry.unregisterCard(plugin.packageName, cardId)
        }

        override fun registerThemeOverride(override: PluginThemeOverride) {
            PluginRegistry.registerTheme(plugin.packageName, override)
        }

        override fun clearThemeOverride() {
            PluginRegistry.clearTheme(plugin.packageName)
        }

        override fun preferences(): PluginPreferences =
            HostPluginPreferences(context, plugin.packageName)

        override fun log(tag: String, message: String) {
            Logger.info("Plugin:${plugin.packageName}:$tag", message)
        }
    }

    /** 插件私有偏好：宿主 SharedPreferences 按包名分文件隔离。 */
    private class HostPluginPreferences(
        context: Context,
        pluginPackage: String
    ) : PluginPreferences {

        private val prefs = context.applicationContext.getSharedPreferences(
            "zynova_plugin_prefs_$pluginPackage",
            Context.MODE_PRIVATE
        )

        override fun getString(key: String, defaultValue: String?): String? =
            prefs.getString(key, defaultValue)

        override fun putString(key: String, value: String?) {
            prefs.edit().apply {
                if (value == null) remove(key) else putString(key, value)
            }.apply()
        }

        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            prefs.getBoolean(key, defaultValue)

        override fun putBoolean(key: String, value: Boolean) {
            prefs.edit().putBoolean(key, value).apply()
        }

        override fun getInt(key: String, defaultValue: Int): Int =
            prefs.getInt(key, defaultValue)

        override fun putInt(key: String, value: Int) {
            prefs.edit().putInt(key, value).apply()
        }

        override fun remove(key: String) {
            prefs.edit().remove(key).apply()
        }

        override fun clear() {
            prefs.edit().clear().apply()
        }
    }
}
