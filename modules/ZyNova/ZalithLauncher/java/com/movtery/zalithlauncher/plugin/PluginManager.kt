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

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.home.HomeDataProvider
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.utils.logging.Logger
import com.zynova.plugin.api.PluginHomeCard
import com.zynova.plugin.api.PluginThemeOverride
import com.zynova.plugin.api.ZyNovaPluginApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 插件管理器：发现、批准校验、跨进程绑定、启停、事件分发。
 *
 * 安全边界（核心设计）：
 * - 插件在**自己的进程**运行，宿主只绑定它的 Service，用
 *   Messenger + Bundle 通信。插件代码永不进入宿主进程。
 * - 协议里只有声明式数据（卡片 / 主题 / 事件 / 非敏感状态 /
 *   代办动作请求）。账号令牌、AI API Key、签名等敏感数据
 *   **永不进入接口**，插件进程也读不到宿主私有目录。
 * - 无中央审核。启用门槛是用户侧的：警告弹窗 + 锁屏凭据验证，
 *   批准绑定签名指纹（见 PluginTrustStore）。
 * - 每条连接的 Messenger 只属于一个插件包，消息归属由连接决定，
 *   插件无法冒充其他插件注册内容。
 * - 绑定 / 通信失败一律捕获：撤销注册、记录错误、管理页展示，
 *   绝不让宿主崩溃。
 */
object PluginManager {

    private const val TAG = "PluginManager"

    private val _statuses = MutableStateFlow<List<PluginStatus>>(emptyList())
    val statuses: StateFlow<List<PluginStatus>> = _statuses.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** 已绑定连接，key 为包名。 */
    private val connections = HashMap<String, PluginConnection>()

    /** 加载 / 绑定错误记录，key 为包名。 */
    private val errors = HashMap<String, String>()

    @Volatile
    private var initialized = false

    @Volatile
    private var appContextRef: Context? = null

    /**
     * 代办动作处理器，由 MainActivity 注册（启动实例 / 打开设置页
     * 需要 UI 层配合）。返回 true 表示已受理。插件只发请求，
     * 动作由宿主以自己的身份执行，凭据不外泄。
     */
    @Volatile
    var actionHandler: ((plugin: DiscoveredPlugin, action: String, instance: String?, target: String?) -> Boolean)? = null

    /**
     * 初始化：发现插件并绑定用户此前已批准且启用的插件。
     * 重复调用只刷新发现结果。应在后台线程调用（PackageManager 查询）。
     */
    @Synchronized
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        val trust = PluginTrustStore(appContext)
        val discovered = PluginDiscovery.discover(appContext)
        val discoveredPackages = discovered.map { it.packageName }.toSet()
        connections.keys.filter { it !in discoveredPackages }.toList().forEach { pkg ->
            unbindPlugin(appContext, pkg)
        }
        errors.keys.retainAll(discoveredPackages)
        for (plugin in discovered) {
            if (connections.containsKey(plugin.packageName)) continue
            if (!trust.isEnabled(plugin)) continue
            bindPlugin(appContext, plugin)
        }
        publishStatuses(discovered)
        if (!initialized) {
            initialized = true
            watchInstanceChanges()
        }
    }

    /** 重新发现并刷新状态（管理页打开 / 插件安装卸载后调用）。 */
    @Synchronized
    fun refresh(context: Context) {
        initialize(context)
    }

    fun isInitialized(): Boolean = initialized

    /**
     * 启用插件。调用前 UI 必须已完成警告 + 锁屏验密（或插件此前
     * 已批准）；本方法只认批准记录，未批准直接拒绝，防 UI 绕过。
     */
    @Synchronized
    fun enable(context: Context, plugin: DiscoveredPlugin): PluginStatus {
        val appContext = context.applicationContext
        val trust = PluginTrustStore(appContext)
        if (!trust.isApproved(plugin)) {
            return statusOf(plugin).copy(
                state = PluginLoadState.FAILED,
                error = "插件尚未通过警告与锁屏验证，拒绝启用"
            )
        }
        trust.setEnabled(plugin)
        errors.remove(plugin.packageName)
        if (!connections.containsKey(plugin.packageName)) {
            bindPlugin(appContext, plugin)
        }
        publishStatuses(PluginDiscovery.discover(appContext))
        return _statuses.value.firstOrNull { it.plugin.packageName == plugin.packageName }
            ?: statusOf(plugin)
    }

    /** 禁用插件：通知插件、解绑、撤销注册。批准记录保留。 */
    @Synchronized
    fun disable(context: Context, plugin: DiscoveredPlugin) {
        val appContext = context.applicationContext
        PluginTrustStore(appContext).setDisabled(plugin.packageName)
        unbindPlugin(appContext, plugin.packageName)
        errors.remove(plugin.packageName)
        publishStatuses(PluginDiscovery.discover(appContext))
    }

    /** 撤销批准并禁用：下次启用必须重新警告 + 验密。 */
    @Synchronized
    fun revoke(context: Context, plugin: DiscoveredPlugin) {
        val appContext = context.applicationContext
        PluginTrustStore(appContext).revoke(plugin.packageName)
        unbindPlugin(appContext, plugin.packageName)
        errors.remove(plugin.packageName)
        publishStatuses(PluginDiscovery.discover(appContext))
    }

    /** 主页卡片点击：转发给对应插件进程。 */
    fun onCardClicked(pluginPackage: String, cardId: String) {
        val connection = synchronized(this) { connections[pluginPackage] } ?: return
        connection.send(ZyNovaPluginApi.MSG_CARD_CLICKED, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_CARD_ID, cardId)
        })
    }

    /** 打开插件全屏页面（插件声明了 EXTENSION_PAGE Activity 时）。 */
    fun openPluginPage(context: Context, plugin: DiscoveredPlugin): Boolean {
        if (plugin.pageClass.isEmpty()) return false
        return try {
            val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION_PAGE).apply {
                component = ComponentName(plugin.packageName, plugin.pageClass)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (t: Throwable) {
            Logger.warning(TAG, "打开插件页面失败：${plugin.packageName}", t)
            false
        }
    }

    /** 向订阅了该事件的已绑定插件分发宿主事件。 */
    fun emitEvent(event: String, instance: String? = null) {
        val targets = synchronized(this) { connections.values.toList() }
        for (connection in targets) {
            if (event !in connection.subscribedEvents) continue
            connection.send(ZyNovaPluginApi.MSG_EVENT, Bundle().apply {
                putString(ZyNovaPluginApi.KEY_EVENT, event)
                instance?.let { putString(ZyNovaPluginApi.KEY_INSTANCE, it) }
            })
        }
    }

    private fun watchInstanceChanges() {
        scope.launch {
            var first = true
            VersionsManager.currentVersion.collect { version ->
                if (first) {
                    first = false
                    return@collect
                }
                emitEvent(
                    ZyNovaPluginApi.EVENT_INSTANCE_CHANGED,
                    version?.getVersionName()
                )
            }
        }
    }

    private fun statusOf(plugin: DiscoveredPlugin): PluginStatus {
        val error = errors[plugin.packageName]
        return PluginStatus(
            plugin = plugin,
            state = when {
                connections.containsKey(plugin.packageName) -> PluginLoadState.LOADED
                error != null -> PluginLoadState.FAILED
                else -> PluginLoadState.DISABLED
            },
            error = error
        )
    }

    private fun publishStatuses(discovered: List<DiscoveredPlugin>) {
        _statuses.value = discovered.map { statusOf(it) }
    }

    private fun bindPlugin(context: Context, plugin: DiscoveredPlugin) {
        try {
            require(plugin.apiVersion in 1..ZyNovaPluginApi.API_VERSION) {
                "插件 API 版本 ${plugin.apiVersion} 不受支持（宿主支持 1..${ZyNovaPluginApi.API_VERSION}）"
            }
            require(plugin.serviceClass.isNotEmpty()) {
                "未找到插件 Service（intent-filter action ${ZyNovaPluginApi.ACTION_EXTENSION}）"
            }
            val connection = PluginConnection(context, plugin)
            val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION).apply {
                component = ComponentName(plugin.packageName, plugin.serviceClass)
            }
            val bound = context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
            if (!bound) {
                throw IllegalStateException("绑定插件 Service 失败：${plugin.serviceClass}")
            }
            connections[plugin.packageName] = connection
            errors.remove(plugin.packageName)
            Logger.info(TAG, "插件已绑定：${plugin.label} (${plugin.packageName})")
        } catch (t: Throwable) {
            PluginRegistry.removePlugin(plugin.packageName)
            connections.remove(plugin.packageName)
            errors[plugin.packageName] = "${t.javaClass.simpleName}: ${t.message ?: ""}"
            Logger.error(TAG, "插件绑定失败：${plugin.packageName}", t)
        }
    }

    private fun unbindPlugin(context: Context, packageName: String) {
        connections.remove(packageName)?.let { connection ->
            connection.send(ZyNovaPluginApi.MSG_DISABLE, Bundle())
            try {
                context.unbindService(connection)
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 $packageName 解绑异常", t)
            }
        }
        PluginRegistry.removePlugin(packageName)
    }

    /** 非敏感状态快照：当前实例 / MC 版本 / 是否已登录 / 最近世界名。 */
    private fun stateBundle(recentWorlds: List<String>): Bundle {
        val current = VersionsManager.currentVersion.value
        return Bundle().apply {
            putInt(ZyNovaPluginApi.KEY_API_VERSION, ZyNovaPluginApi.API_VERSION)
            current?.getVersionName()?.let {
                putString(ZyNovaPluginApi.STATE_CURRENT_INSTANCE, it)
            }
            current?.getVersionInfo()?.minecraftVersion?.let {
                putString(ZyNovaPluginApi.STATE_MINECRAFT_VERSION, it)
            }
            //只给布尔：账号标识与令牌永不进入协议
            putBoolean(
                ZyNovaPluginApi.STATE_LOGGED_IN,
                AccountsManager.currentAccountFlow.value != null
            )
            putStringArrayList(
                ZyNovaPluginApi.STATE_RECENT_WORLDS,
                ArrayList(recentWorlds.take(4))
            )
        }
    }

    private fun sendState(connection: PluginConnection, what: Int) {
        scope.launch {
            val recent = runCatching {
                HomeDataProvider.allWorlds()
                    .sortedByDescending { it.lastPlayedMillis }
                    .take(4)
                    .map { it.name }
            }.getOrDefault(emptyList())
            connection.send(what, stateBundle(recent))
        }
    }

    /**
     * 单个插件的跨进程连接。宿主侧 Messenger 的 Handler 只处理
     * 这一个插件的消息，归属由连接决定，无法冒充。
     */
    private inner class PluginConnection(
        private val context: Context,
        val plugin: DiscoveredPlugin
    ) : ServiceConnection {

        @Volatile
        private var remote: Messenger? = null

        @Volatile
        var subscribedEvents: Set<String> = emptySet()
            private set

        private val hostMessenger = Messenger(
            Handler(Looper.getMainLooper()) { message ->
                handlePluginMessage(message)
                true
            }
        )

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            remote = service?.let { Messenger(it) }
            //打招呼并把宿主 Messenger 交给插件（replyTo），附非敏感状态
            scope.launch {
                val recent = runCatching {
                    HomeDataProvider.allWorlds()
                        .sortedByDescending { it.lastPlayedMillis }
                        .take(4)
                        .map { it.name }
                }.getOrDefault(emptyList())
                send(ZyNovaPluginApi.MSG_HOST_HELLO, stateBundle(recent), withReplyTo = true)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            remote = null
            Logger.warning(TAG, "插件进程断开：${plugin.packageName}")
            synchronized(this@PluginManager) {
                errors[plugin.packageName] = "插件进程已断开"
                PluginRegistry.removePlugin(plugin.packageName)
                appContextRef?.let { publishStatuses(PluginDiscovery.discover(it)) }
            }
        }

        fun send(what: Int, data: Bundle, withReplyTo: Boolean = false) {
            val target = remote ?: return
            try {
                val message = Message.obtain(null, what).apply {
                    this.data = data
                    if (withReplyTo) replyTo = hostMessenger
                }
                target.send(message)
            } catch (t: Throwable) {
                Logger.warning(TAG, "向插件 ${plugin.packageName} 发送消息失败 what=$what", t)
            }
        }

        private fun handlePluginMessage(message: Message) {
            val data = message.data ?: Bundle()
            try {
                when (message.what) {
                    ZyNovaPluginApi.MSG_REGISTER_CARD -> {
                        val cardId = data.getString(ZyNovaPluginApi.KEY_CARD_ID)
                            ?.takeIf { it.isNotEmpty() } ?: return
                        val title = data.getString(ZyNovaPluginApi.KEY_TITLE)
                            ?.takeIf { it.isNotEmpty() } ?: return
                        PluginRegistry.registerCard(
                            plugin,
                            PluginHomeCard(
                                id = cardId,
                                title = title,
                                subtitle = data.getString(ZyNovaPluginApi.KEY_SUBTITLE),
                                accentColorArgb = if (data.containsKey(ZyNovaPluginApi.KEY_ACCENT_ARGB)) {
                                    data.getLong(ZyNovaPluginApi.KEY_ACCENT_ARGB)
                                } else {
                                    null
                                }
                            )
                        )
                    }
                    ZyNovaPluginApi.MSG_UNREGISTER_CARD -> {
                        data.getString(ZyNovaPluginApi.KEY_CARD_ID)?.let { cardId ->
                            PluginRegistry.unregisterCard(plugin.packageName, cardId)
                        }
                    }
                    ZyNovaPluginApi.MSG_REGISTER_THEME -> {
                        PluginRegistry.registerTheme(
                            plugin.packageName,
                            PluginThemeOverride(
                                primaryArgb = data.longOrNull(ZyNovaPluginApi.KEY_PRIMARY_ARGB),
                                secondaryArgb = data.longOrNull(ZyNovaPluginApi.KEY_SECONDARY_ARGB),
                                tertiaryArgb = data.longOrNull(ZyNovaPluginApi.KEY_TERTIARY_ARGB)
                            )
                        )
                    }
                    ZyNovaPluginApi.MSG_CLEAR_THEME -> {
                        PluginRegistry.clearTheme(plugin.packageName)
                    }
                    ZyNovaPluginApi.MSG_SUBSCRIBE_EVENTS -> {
                        subscribedEvents = data.getString(ZyNovaPluginApi.KEY_EVENTS)
                            ?.split(',', ';', ' ')
                            ?.map { it.trim() }
                            ?.filter { it.isNotEmpty() }
                            ?.toSet()
                            ?: emptySet()
                    }
                    ZyNovaPluginApi.MSG_REQUEST_STATE -> {
                        sendState(this, ZyNovaPluginApi.MSG_STATE)
                    }
                    ZyNovaPluginApi.MSG_REQUEST_ACTION -> {
                        val action = data.getString(ZyNovaPluginApi.KEY_ACTION).orEmpty()
                        val ok = handleAction(
                            action = action,
                            instance = data.getString(ZyNovaPluginApi.KEY_INSTANCE),
                            target = data.getString(ZyNovaPluginApi.KEY_TARGET)
                        )
                        send(ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                            putString(ZyNovaPluginApi.KEY_ACTION, action)
                            putBoolean(ZyNovaPluginApi.KEY_OK, ok)
                            if (!ok) putString(ZyNovaPluginApi.KEY_MESSAGE, "宿主未受理该动作")
                        })
                    }
                    ZyNovaPluginApi.MSG_LOG -> {
                        Logger.info(
                            "Plugin:${plugin.packageName}:${data.getString(ZyNovaPluginApi.KEY_TAG) ?: ""}",
                            data.getString(ZyNovaPluginApi.KEY_MESSAGE) ?: ""
                        )
                    }
                    else -> Logger.warning(
                        TAG,
                        "插件 ${plugin.packageName} 发来未知消息 what=${message.what}，已忽略"
                    )
                }
            } catch (t: Throwable) {
                Logger.warning(TAG, "处理插件 ${plugin.packageName} 消息异常 what=${message.what}", t)
            }
        }

        private fun handleAction(action: String, instance: String?, target: String?): Boolean {
            return when (action) {
                ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE -> openPluginPage(context, plugin)
                ZyNovaPluginApi.ACTION_LAUNCH_INSTANCE,
                ZyNovaPluginApi.ACTION_OPEN_SETTINGS ->
                    actionHandler?.invoke(plugin, action, instance, target) ?: false
                else -> false
            }
        }

        private fun Bundle.longOrNull(key: String): Long? =
            if (containsKey(key)) getLong(key) else null
    }
}
