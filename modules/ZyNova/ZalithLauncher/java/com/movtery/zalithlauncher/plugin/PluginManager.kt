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

    // ---- IPC 输入校验上限（插件传来的 Bundle 一律不可信）----
    private const val MAX_CARD_ID_LENGTH = 64
    private const val MAX_TITLE_LENGTH = 80
    private const val MAX_SUBTITLE_LENGTH = 160
    private const val MAX_LOG_TAG_LENGTH = 32
    private const val MAX_LOG_MESSAGE_LENGTH = 500
    private const val MAX_INSTANCE_LENGTH = 128
    private const val MAX_TARGET_LENGTH = 64
    private const val MAX_CARDS_PER_PLUGIN = 8
    private val CARD_ID_REGEX = Regex("^[A-Za-z0-9._-]{1,$MAX_CARD_ID_LENGTH}$")

    /** 事件白名单：只允许协议定义的四类，未订阅 / 非白名单不推送。 */
    private val ALLOWED_EVENTS = setOf(
        ZyNovaPluginApi.EVENT_GAME_LAUNCHED,
        ZyNovaPluginApi.EVENT_GAME_EXITED,
        ZyNovaPluginApi.EVENT_INSTANCE_CHANGED,
        ZyNovaPluginApi.EVENT_DOWNLOAD_FINISHED
    )

    /** 代办动作白名单。 */
    private val ALLOWED_ACTIONS = setOf(
        ZyNovaPluginApi.ACTION_LAUNCH_INSTANCE,
        ZyNovaPluginApi.ACTION_OPEN_SETTINGS,
        ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE
    )

    // ---- 频率限制 ----
    /** 全部消息：每插件滑动窗口上限，防刷屏拖垮宿主主线程。 */
    private const val MESSAGE_WINDOW_MS = 10_000L
    private const val MESSAGE_MAX_PER_WINDOW = 60
    /** 代办动作：最小间隔 + 相同动作去重窗口，防骚扰。 */
    private const val ACTION_MIN_INTERVAL_MS = 2_000L
    private const val ACTION_DEDUPE_MS = 5_000L

    private val _statuses = MutableStateFlow<List<PluginStatus>>(emptyList())
    val statuses: StateFlow<List<PluginStatus>> = _statuses.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** 重连退避间隔（毫秒）：2s / 5s / 15s，之后封顶 30s 持续重试。 */
    private val RECONNECT_DELAYS_MS = longArrayOf(2_000L, 5_000L, 15_000L, 30_000L)

    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * 连接表，key 为包名。断开时连接对象**保留**（只清远端引用），
     * 靠它排重连；只有用户禁用 / 撤销 / 插件消失才移除。
     */
    private val connections = HashMap<String, PluginConnection>()

    /** 最近一次发现结果，状态发布时复用，避免回调里再查 PackageManager。 */
    private var lastDiscovered: List<DiscoveredPlugin> = emptyList()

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
        lastDiscovered = discovered
        val discoveredPackages = discovered.map { it.packageName }.toSet()
        connections.keys.filter { it !in discoveredPackages }.toList().forEach { pkg ->
            //插件已卸载 / 不再声明接口：取消重连、解绑、撤销注册
            unbindPlugin(appContext, pkg)
        }
        errors.keys.retainAll(discoveredPackages)
        //宿主不在时被卸载的插件：包已不存在，批准与启用记录一并清掉，
        //重装同签名也不能跳过警告 + 验密（与管理页卸载同一口径）
        trust.knownPackages()
            .filter { it !in discoveredPackages }
            .filter { pkg ->
                runCatching { appContext.packageManager.getPackageInfo(pkg, 0) }
                    .isFailure
            }
            .forEach { pkg ->
                trust.revoke(pkg)
                PluginRegistry.removePlugin(pkg)
            }
        for (plugin in discovered) {
            val existing = connections[plugin.packageName]
            if (!trust.isEnabled(plugin)) {
                //签名变化导致批准失效等：启用意愿已不成立，彻底断开
                if (existing != null) unbindPlugin(appContext, plugin.packageName)
                continue
            }
            when {
                existing == null -> bindPlugin(appContext, plugin)
                //宿主回到前台 / 管理页刷新：别等退避计时，立即重试一次
                !existing.connected -> existing.reconnectNow()
            }
        }
        publishStatuses()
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
     * 宿主回到前台时调用：已启用但断开的插件立即重试绑定，
     * 不等退避计时（后台期间 Handler 计时可能被系统推迟）。
     * 宿主进程被杀后重启则走 initialize，按持久化的启用意愿恢复。
     */
    @Synchronized
    fun onHostForeground(context: Context) {
        appContextRef = context.applicationContext
        connections.values.filter { !it.connected }.forEach { it.reconnectNow() }
    }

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
        val existing = connections[plugin.packageName]
        when {
            existing == null -> bindPlugin(appContext, plugin)
            !existing.connected -> existing.reconnectNow()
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

    /**
     * 插件被卸载（包广播 ACTION_PACKAGE_REMOVED 且非更新替换时调用）：
     * 撤销批准与启用记录、断开连接、撤销卡片与主题，并刷新列表，
     * 管理页靠状态流实时消失，不用退出重进。
     */
    @Synchronized
    fun onPluginUninstalled(context: Context, packageName: String) {
        val appContext = context.applicationContext
        PluginTrustStore(appContext).revoke(packageName)
        unbindPlugin(appContext, packageName)
        errors.remove(packageName)
        publishStatuses(PluginDiscovery.discover(appContext))
    }

    /** 主页卡片点击：转发给对应插件进程。 */
    fun onCardClicked(pluginPackage: String, cardId: String) {
        val connection = synchronized(this) { connections[pluginPackage] } ?: return
        if (!connection.connected) {
            //断开期间保留的卡片被点：先触发重连，这次点击不排队
            connection.reconnectNow()
            return
        }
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
        if (event !in ALLOWED_EVENTS) return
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
        val connection = connections[plugin.packageName]
        return PluginStatus(
            plugin = plugin,
            state = when {
                connection?.connected == true -> PluginLoadState.LOADED
                //连接对象还在 = 用户启用意愿未变，只是暂时断开 / 正在绑
                connection != null && connection.everConnected ->
                    PluginLoadState.RECONNECTING
                connection != null -> PluginLoadState.CONNECTING
                error != null -> PluginLoadState.FAILED
                else -> PluginLoadState.DISABLED
            },
            //重连中不展示红色错误，断开是常态不是故障
            error = error.takeIf { connection == null }
        )
    }

    private fun publishStatuses(discovered: List<DiscoveredPlugin>) {
        lastDiscovered = discovered
        publishStatuses()
    }

    private fun publishStatuses() {
        _statuses.value = lastDiscovered.map { statusOf(it) }
    }

    /**
     * 首次绑定：配置性错误（API 版本 / 无 Service）是永久失败；
     * bindService 返回 false 等暂时性失败进入重连退避，不关开关。
     */
    private fun bindPlugin(context: Context, plugin: DiscoveredPlugin) {
        if (plugin.apiVersion !in 1..ZyNovaPluginApi.API_VERSION ||
            plugin.serviceClass.isEmpty()
        ) {
            val reason = if (plugin.serviceClass.isEmpty()) {
                "未找到插件 Service（intent-filter action ${ZyNovaPluginApi.ACTION_EXTENSION}）"
            } else {
                "插件 API 版本 ${plugin.apiVersion} 不受支持" +
                    "（宿主支持 1..${ZyNovaPluginApi.API_VERSION}）"
            }
            PluginRegistry.removePlugin(plugin.packageName)
            errors[plugin.packageName] = reason
            Logger.error(TAG, "插件无法绑定：${plugin.packageName} $reason")
            return
        }
        val connection = PluginConnection(context, plugin)
        connections[plugin.packageName] = connection
        errors.remove(plugin.packageName)
        connection.attemptBind()
    }

    /**
     * 彻底断开（用户禁用 / 撤销 / 插件消失）：取消重连、通知插件、
     * 解绑、撤销卡片与主题。断开重连不走这里。
     */
    private fun unbindPlugin(context: Context, packageName: String) {
        connections.remove(packageName)?.let { connection ->
            if (connection.connected) {
                connection.send(ZyNovaPluginApi.MSG_DISABLE, Bundle())
            }
            connection.close()
            connection.unbindFrom(context)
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
    private class PluginConnection(
        private val context: Context,
        val plugin: DiscoveredPlugin
    ) : ServiceConnection {

        @Volatile
        private var remote: Messenger? = null

        @Volatile
        var subscribedEvents: Set<String> = emptySet()
            private set

        @Volatile
        private var closed = false

        /** 当前是否已连上插件进程。断开后为 false，连接对象保留待重连。 */
        @Volatile
        var connected = false
            private set

        /** 是否曾经连上过（区分首次连接中与断开重连中）。 */
        @Volatile
        var everConnected = false
            private set

        /** bindService 是否已生效且尚未解绑（防重复绑定 / 解绑未绑定连接）。 */
        @Volatile
        private var bound = false

        private var reconnectAttempt = 0
        private var reconnectRunnable: Runnable? = null

        private var deathRecipient: IBinder.DeathRecipient? = null

        //频率限制状态（只在宿主主线程 Handler 里访问）
        private val messageTimestamps = ArrayDeque<Long>()
        private var lastActionAt = 0L
        private var lastActionKey: String? = null
        private var lastActionKeyAt = 0L
        private var rateLimitLogged = false

        /** 彻底关闭（用户禁用 / 撤销 / 插件消失）：取消重连并清理，不残留。 */
        fun close() {
            closed = true
            connected = false
            cancelReconnect()
            clearRemote()
        }

        /** 只清远端引用与订阅，保留连接对象与已注册卡片 / 主题待重连。 */
        private fun clearRemote() {
            subscribedEvents = emptySet()
            try {
                deathRecipient?.let { remote?.binder?.unlinkToDeath(it, 0) }
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 ${plugin.packageName} 撤销死亡回调异常", t)
            }
            deathRecipient = null
            remote = null
        }

        fun unbindFrom(context: Context) {
            if (!bound) return
            bound = false
            try {
                context.unbindService(this)
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 ${plugin.packageName} 解绑异常", t)
            }
        }

        /**
         * 发起一次绑定。重绑前先解旧绑定：进程死亡后旧绑定可能还挂在
         * 系统里，不解就重复 bind 会叠加连接、回调重复。
         * BIND_IMPORTANT 让插件进程重要性跟随宿主，降低后台被杀概率；
         * 不做前台服务常驻保活，被杀了靠自动重连恢复。
         */
        fun attemptBind() {
            synchronized(this@PluginManager) {
                if (closed || connected) return
                //重连前复核启用意愿：签名变化 / 已禁用就停，不再打扰
                val trust = PluginTrustStore(context)
                if (!trust.isEnabled(plugin)) {
                    Logger.info(TAG, "插件 ${plugin.packageName} 已不再启用，停止重连")
                    close()
                    connections.remove(plugin.packageName)
                    PluginRegistry.removePlugin(plugin.packageName)
                    publishStatuses()
                    return
                }
                unbindFrom(context)
                val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION).apply {
                    component = ComponentName(plugin.packageName, plugin.serviceClass)
                }
                val ok = try {
                    context.bindService(
                        intent,
                        this,
                        Context.BIND_AUTO_CREATE or Context.BIND_IMPORTANT
                    )
                } catch (t: Throwable) {
                    Logger.warning(TAG, "插件 ${plugin.packageName} 绑定异常", t)
                    false
                }
                bound = ok
                if (ok) {
                    Logger.info(TAG, "插件绑定已发起：${plugin.label} (${plugin.packageName})")
                } else {
                    Logger.warning(TAG, "插件 ${plugin.packageName} 绑定未成功，排队重连")
                    scheduleReconnectLocked()
                }
                publishStatuses()
            }
        }

        /** 立即重试（回到前台 / 管理页刷新 / 用户重新拨开关时）。 */
        fun reconnectNow() {
            synchronized(this@PluginManager) {
                if (closed || connected) return
                cancelReconnect()
                reconnectAttempt = 0
            }
            attemptBind()
        }

        /** 退避排队重连：2s / 5s / 15s / 30s 封顶持续重试。调用方须持锁。 */
        private fun scheduleReconnectLocked() {
            if (closed || connected) return
            cancelReconnect()
            val delay = RECONNECT_DELAYS_MS[
                reconnectAttempt.coerceAtMost(RECONNECT_DELAYS_MS.lastIndex)
            ]
            reconnectAttempt++
            val runnable = Runnable { attemptBind() }
            reconnectRunnable = runnable
            mainHandler.postDelayed(runnable, delay)
            Logger.info(
                TAG,
                "插件 ${plugin.packageName} 将在 ${delay / 1000}s 后重连" +
                    "（第 $reconnectAttempt 次）"
            )
        }

        private fun cancelReconnect() {
            reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
            reconnectRunnable = null
        }

        private val hostMessenger = Messenger(
            Handler(Looper.getMainLooper()) { message ->
                handlePluginMessage(message)
                true
            }
        )

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (closed) return
            synchronized(this@PluginManager) {
                connected = true
                everConnected = true
                reconnectAttempt = 0
                cancelReconnect()
                errors.remove(plugin.packageName)
                publishStatuses()
            }
            remote = service?.let { Messenger(it) }
            //插件进程异常退出时立即清理注册，不等系统回调
            try {
                val recipient = IBinder.DeathRecipient { onPluginDied() }
                deathRecipient = recipient
                service?.linkToDeath(recipient, 0)
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 ${plugin.packageName} 注册死亡回调失败", t)
            }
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
            Logger.warning(TAG, "插件进程断开，将自动重连：${plugin.packageName}")
            onPluginDied()
        }

        override fun onBindingDied(name: ComponentName?) {
            Logger.warning(TAG, "插件绑定已死亡，将自动重连：${plugin.packageName}")
            //绑定已死，系统侧记录作废，重绑前不必再解绑
            bound = false
            onPluginDied()
        }

        override fun onNullBinding(name: ComponentName?) {
            Logger.warning(TAG, "插件返回空绑定，将自动重连：${plugin.packageName}")
            onPluginDied()
        }

        /**
         * 插件进程死亡 / 断开（多为后台被系统或 OEM 杀掉）：
         * 不改用户启用意愿、不关开关、不撤销卡片与主题（保留最后
         * 注册内容防闪烁，重连后插件收到 HELLO 重新注册覆盖）；
         * 只清远端引用并按退避自动重连。幂等。
         */
        private fun onPluginDied() {
            synchronized(this@PluginManager) {
                if (closed) return
                val wasConnected = connected
                connected = false
                clearRemote()
                if (wasConnected) reconnectAttempt = 0
                scheduleReconnectLocked()
                publishStatuses()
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
                //远端已死但死亡回调还没到：主动走断开重连，别一直假装连着
                if (connected) onPluginDied()
            }
        }

        private fun handlePluginMessage(message: Message) {
            if (closed) return
            if (!checkMessageRate()) return
            val data = message.data ?: Bundle()
            try {
                when (message.what) {
                    ZyNovaPluginApi.MSG_REGISTER_CARD -> {
                        val cardId = data.getString(ZyNovaPluginApi.KEY_CARD_ID)
                            ?.takeIf { CARD_ID_REGEX.matches(it) } ?: return
                        val title = data.getString(ZyNovaPluginApi.KEY_TITLE)
                            ?.trim()?.take(MAX_TITLE_LENGTH)
                            ?.takeIf { it.isNotEmpty() } ?: return
                        val existing = PluginRegistry.cards.value.count {
                            it.pluginPackage == plugin.packageName
                        }
                        val isUpdate = PluginRegistry.cards.value.any {
                            it.pluginPackage == plugin.packageName && it.card.id == cardId
                        }
                        if (!isUpdate && existing >= MAX_CARDS_PER_PLUGIN) return
                        PluginRegistry.registerCard(
                            plugin,
                            PluginHomeCard(
                                id = cardId,
                                title = title,
                                subtitle = data.getString(ZyNovaPluginApi.KEY_SUBTITLE)
                                    ?.trim()?.take(MAX_SUBTITLE_LENGTH)
                                    ?.takeIf { it.isNotEmpty() },
                                accentColorArgb = data.validColorOrNull(
                                    ZyNovaPluginApi.KEY_ACCENT_ARGB
                                )
                            )
                        )
                    }
                    ZyNovaPluginApi.MSG_UNREGISTER_CARD -> {
                        data.getString(ZyNovaPluginApi.KEY_CARD_ID)
                            ?.takeIf { CARD_ID_REGEX.matches(it) }
                            ?.let { cardId ->
                                PluginRegistry.unregisterCard(plugin.packageName, cardId)
                            }
                    }
                    ZyNovaPluginApi.MSG_REGISTER_THEME -> {
                        PluginRegistry.registerTheme(
                            plugin.packageName,
                            PluginThemeOverride(
                                primaryArgb = data.validColorOrNull(
                                    ZyNovaPluginApi.KEY_PRIMARY_ARGB
                                ),
                                secondaryArgb = data.validColorOrNull(
                                    ZyNovaPluginApi.KEY_SECONDARY_ARGB
                                ),
                                tertiaryArgb = data.validColorOrNull(
                                    ZyNovaPluginApi.KEY_TERTIARY_ARGB
                                )
                            )
                        )
                    }
                    ZyNovaPluginApi.MSG_CLEAR_THEME -> {
                        PluginRegistry.clearTheme(plugin.packageName)
                    }
                    ZyNovaPluginApi.MSG_SUBSCRIBE_EVENTS -> {
                        //只接受白名单内的事件名，其余丢弃
                        subscribedEvents = data.getString(ZyNovaPluginApi.KEY_EVENTS)
                            ?.take(256)
                            ?.split(',', ';', ' ')
                            ?.map { it.trim() }
                            ?.filter { it in ALLOWED_EVENTS }
                            ?.toSet()
                            ?: emptySet()
                    }
                    ZyNovaPluginApi.MSG_REQUEST_STATE -> {
                        sendState(this, ZyNovaPluginApi.MSG_STATE)
                    }
                    ZyNovaPluginApi.MSG_REQUEST_ACTION -> {
                        val action = data.getString(ZyNovaPluginApi.KEY_ACTION)
                            ?.take(MAX_TARGET_LENGTH).orEmpty()
                        val instance = data.getString(ZyNovaPluginApi.KEY_INSTANCE)
                            ?.take(MAX_INSTANCE_LENGTH)
                        val target = data.getString(ZyNovaPluginApi.KEY_TARGET)
                            ?.take(MAX_TARGET_LENGTH)
                        val rejectReason = actionRejectReason(action, instance, target)
                        val ok = rejectReason == null &&
                            handleAction(action = action, instance = instance, target = target)
                        send(ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                            putString(ZyNovaPluginApi.KEY_ACTION, action)
                            putBoolean(ZyNovaPluginApi.KEY_OK, ok)
                            if (!ok) putString(
                                ZyNovaPluginApi.KEY_MESSAGE,
                                rejectReason ?: "宿主未受理该动作"
                            )
                        })
                    }
                    ZyNovaPluginApi.MSG_LOG -> {
                        Logger.info(
                            "Plugin:${plugin.packageName}:" +
                                (data.getString(ZyNovaPluginApi.KEY_TAG)
                                    ?.take(MAX_LOG_TAG_LENGTH) ?: ""),
                            data.getString(ZyNovaPluginApi.KEY_MESSAGE)
                                ?.take(MAX_LOG_MESSAGE_LENGTH) ?: ""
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

        /** 全部消息滑动窗口限流：超限丢弃，只记一次日志防日志刷屏。 */
        private fun checkMessageRate(): Boolean {
            val now = System.currentTimeMillis()
            while (messageTimestamps.isNotEmpty() &&
                now - messageTimestamps.first() > MESSAGE_WINDOW_MS
            ) {
                messageTimestamps.removeFirst()
            }
            if (messageTimestamps.size >= MESSAGE_MAX_PER_WINDOW) {
                if (!rateLimitLogged) {
                    rateLimitLogged = true
                    Logger.warning(
                        TAG,
                        "插件 ${plugin.packageName} 消息频率超限（" +
                            "${MESSAGE_WINDOW_MS / 1000} 秒内超过 $MESSAGE_MAX_PER_WINDOW 条），" +
                            "超限消息已丢弃"
                    )
                }
                return false
            }
            messageTimestamps.addLast(now)
            return true
        }

        /**
         * 代办动作节流与授权校验，返回拒绝原因（null 表示放行）：
         * - 动作必须在白名单内；
         * - 每插件最小间隔 [ACTION_MIN_INTERVAL_MS]；
         * - 相同动作+参数 [ACTION_DEDUPE_MS] 内去重。
         */
        private fun actionRejectReason(
            action: String,
            instance: String?,
            target: String?
        ): String? {
            if (action !in ALLOWED_ACTIONS) return "未知动作：$action"
            val now = System.currentTimeMillis()
            val key = "$action|${instance.orEmpty()}|${target.orEmpty()}"
            if (key == lastActionKey && now - lastActionKeyAt < ACTION_DEDUPE_MS) {
                return "相同动作过于频繁，已去重（${ACTION_DEDUPE_MS / 1000} 秒内只执行一次）"
            }
            if (now - lastActionAt < ACTION_MIN_INTERVAL_MS) {
                return "代办动作过于频繁（最小间隔 ${ACTION_MIN_INTERVAL_MS / 1000} 秒）"
            }
            lastActionAt = now
            lastActionKey = key
            lastActionKeyAt = now
            return null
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

        /** 颜色值校验：必须是 32 位 ARGB 范围，越界视为未提供。 */
        private fun Bundle.validColorOrNull(key: String): Long? {
            if (!containsKey(key)) return null
            val value = getLong(key)
            return value.takeIf { it in 0L..0xFFFF_FFFFL }
        }
    }
}
