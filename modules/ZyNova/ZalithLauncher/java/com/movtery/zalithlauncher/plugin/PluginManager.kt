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

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.os.Binder
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Parcel
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.movtery.zalithlauncher.home.dsl.HomeDsl
import android.widget.Toast
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.game.favorites.FavoriteStore
import com.movtery.zalithlauncher.home.dsl.HomeDslStore
import com.movtery.zalithlauncher.home.dsl.PythonHomeStore
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.home.HomeDataProvider
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.utils.logging.Logger
import com.zynova.plugin.api.PluginHomeCard
import com.zynova.plugin.api.PluginThemeOverride
import com.zynova.plugin.api.ZyNovaPluginApi
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

/** 代办动作处理器类型（MainActivity 注册，销毁时按身份注销）。 */
typealias PluginActionHandler =
    (plugin: DiscoveredPlugin, action: String, instance: String?, target: String?) -> Boolean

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
 *   批准绑定签名指纹集合（见 PluginTrustStore）。
 * - **每次绑定与连接成功后都按包名重新发现并比对指纹集合 +
 *   Service 类**，不拿旧快照自证：换签名重装、卸载重装、警告
 *   验密期间换包都绑不上，必须重新走警告 + 验密。包安装 / 卸载
 *   广播在 Application 级监听（不依赖插件设置页是否打开），
 *   回前台节流全量刷新。
 * - 宿主侧 Messenger 的底层 Binder 由宿主自实现（兼容 Messenger
 *   协议）：入口处校验调用方 UID 属于该插件包、连接代次与
 *   connected 状态，并做限流与有界排队。插件把 Messenger 转交
 *   第三方也冒充不了（UID 不符直接丢弃），断开后旧 Messenger
 *   因代次失效而作废。
 * - capabilities 声明强制门控：未声明对应能力的消息直接丢弃，
 *   状态字段只给声明了 state 能力的插件。
 * - 绑定 / 通信失败一律捕获：撤销注册、记录错误、管理页展示，
 *   绝不让宿主崩溃。崩溃循环有退避 + 连续失败上限熔断。
 *
 * 线程模型：[refreshLock] 串行化发现 / 启停等管理操作（内部做
 * PackageManager 查询与同步落盘，调用方应在后台线程）；[lock]
 * 只保护内存状态、绝不持锁做发现查询，主线程路径（卡片点击、
 * 事件分发、连接回调）只短暂持 [lock]。锁序 refreshLock -> lock。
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
        ZyNovaPluginApi.EVENT_DOWNLOAD_FINISHED,
        ZyNovaPluginApi.EVENT_DOWNLOAD_STARTED,
        ZyNovaPluginApi.EVENT_SETTINGS_CHANGED,
        ZyNovaPluginApi.EVENT_ACCOUNT_CHANGED,
        ZyNovaPluginApi.EVENT_RENDERER_CHANGED,
        ZyNovaPluginApi.EVENT_VERSION_INSTALLED,
        ZyNovaPluginApi.EVENT_PLUGIN_REGISTERED
    )

    /** 代办动作白名单。 */
    private val ALLOWED_ACTIONS = setOf(
        ZyNovaPluginApi.ACTION_LAUNCH_INSTANCE,
        ZyNovaPluginApi.ACTION_OPEN_SETTINGS,
        ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE,
        ZyNovaPluginApi.ACTION_LAUNCH_RECENT,
        ZyNovaPluginApi.ACTION_OPEN_INSTANCES,
        ZyNovaPluginApi.ACTION_OPEN_DOWNLOAD,
        ZyNovaPluginApi.ACTION_LAUNCH_ENGINE
    )

    // ---- 频率限制（入口计数：Binder 线程上先限流再排队）----
    /** 全部消息：每插件滑动窗口上限，防洪泛堆积主线程队列。 */
    private const val MESSAGE_WINDOW_MS = 10_000L
    private const val MESSAGE_MAX_PER_WINDOW = 60

    /** 全部消息：所有插件合计上限，防多插件一起洪泛。 */
    private const val GLOBAL_MESSAGE_MAX_PER_WINDOW = 300

    /** 单连接待处理消息上限，超限在入口直接丢弃。 */
    private const val MAX_PENDING_MESSAGES = 32

    /** 代办动作：每插件最小间隔 + 相同动作多 key 去重窗口，防骚扰。 */
    private const val ACTION_MIN_INTERVAL_MS = 2_000L
    private const val ACTION_DEDUPE_MS = 5_000L
    private const val ACTION_DEDUPE_MAX_KEYS = 32

    /** 代办动作：所有插件合计上限（滑动窗口同消息窗口）。 */
    private const val GLOBAL_ACTION_MAX_PER_WINDOW = 20

    /** 状态查询最小间隔，间隔内 / 处理中的重复查询合并丢弃。 */
    private const val STATE_MIN_INTERVAL_MS = 1_000L

    // ---- 连接状态机 ----
    /** 重连退避间隔（毫秒）：2s / 5s / 15s，之后封顶 30s。 */
    private val RECONNECT_DELAYS_MS = longArrayOf(2_000L, 5_000L, 15_000L, 30_000L)

    /** bindService 后等回调的上限，超时按失败退避重连。 */
    private const val BIND_TIMEOUT_MS = 15_000L

    /** Python 脚本运行超时：没回结果回退默认首界面。 */
    private const val PYTHON_RUN_TIMEOUT_MS = 5_000L

    /** 稳定存活这么久才清连续失败计数（连上就崩不清退避）。 */
    private const val STABLE_CONNECTED_MS = 30_000L

    /** 连续失败（绑定失败 / 快速断开）上限，达到后熔断为 FAILED。 */
    private const val MAX_CONSECUTIVE_FAILURES = 5

    /** 回前台全量刷新的节流间隔，间隔内只立即重连不断开的插件。 */
    private const val FOREGROUND_REFRESH_INTERVAL_MS = 15_000L

    //Messenger 协议的 Binder 接口标识与 send 事务号（FIRST_CALL_TRANSACTION）。
    //宿主自实现该 Binder 以便在入口拿到调用方 UID；插件侧仍是标准
    //Messenger(replyTo)，协议兼容。解析对 AIDL 的参数存在标志做容错。
    private const val IMESSENGER_DESCRIPTOR = "android.os.IMessenger"
    private const val IMESSENGER_SEND_TRANSACTION = IBinder.FIRST_CALL_TRANSACTION

    private val _statuses = MutableStateFlow<List<PluginStatus>>(emptyList())
    val statuses: StateFlow<List<PluginStatus>> = _statuses.asStateFlow()

    //SupervisorJob 只防兄弟协程连带取消，launch 里未捕获的异常
    //仍会走未捕获异常处理把宿主带崩（如静态初始化失败）。
    //插件相关后台任务一律只记日志、降级跳过，绝不崩宿主。
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main +
            CoroutineExceptionHandler { _, t ->
                Logger.error(TAG, "插件后台任务异常，已跳过，不影响宿主", t)
            }
    )
    private val mainHandler = Handler(Looper.getMainLooper())

    /** 内存状态锁：只做短临界区，绝不持锁做发现 / 落盘 / 绑定 IPC。 */
    private val lock = Any()

    /** 管理操作串行锁：发现、批准、启停在锁内做查询与同步落盘。 */
    private val refreshLock = Any()

    /**
     * 连接表，key 为包名。断开时连接对象**保留**（只清远端引用），
     * 靠它排重连；用户禁用 / 撤销 / 插件消失 / 身份变化 / 熔断才移除。
     * 由 [lock] 保护。
     */
    private val connections = HashMap<String, PluginConnection>()

    /** 最近一次发现结果，状态发布时复用，避免回调里再查 PackageManager。由 [lock] 保护。 */
    private var lastDiscovered: List<DiscoveredPlugin> = emptyList()

    /** 加载 / 绑定错误记录，key 为包名。由 [lock] 保护。 */
    private val errors = HashMap<String, String>()

    /**
     * 熔断记录：包名 -> 熔断时的身份键（指纹+Service+API+versionCode）。
     * 同一身份不再自动重试；插件更新（身份键变化）或用户重新拨开关后恢复。
     * 由 [lock] 保护。
     */
    private val permanentFailures = HashMap<String, String>()

    @Volatile
    private var initialized = false

    @Volatile
    private var appContextRef: Context? = null

    private var trustStoreRef: PluginTrustStore? = null
    private var packageReceiverRegistered = false
    private var lastFullRefreshAtElapsed = 0L

    //全局限流状态（各自的锁，入口在 Binder 线程 / 主线程访问）
    private val globalMessageTimestamps = ArrayDeque<Long>()
    private val globalActionTimestamps = ArrayDeque<Long>()

    /**
     * 代办动作处理器，由 MainActivity 注册（启动实例 / 打开设置页
     * 需要 UI 层配合）。返回 true 表示已受理。插件只发请求，
     * 动作由宿主以自己的身份执行，凭据不外泄。Activity 销毁时
     * 必须用 [clearActionHandler] 按身份注销，防泄漏与假成功。
     */
    @Volatile
    var actionHandler: PluginActionHandler? = null

    /** 只注销自己注册的那个 handler（新 Activity 已注册时不误清）。 */
    fun clearActionHandler(handler: PluginActionHandler) {
        synchronized(lock) {
            if (actionHandler === handler) actionHandler = null
        }
    }

    private fun trustStore(context: Context): PluginTrustStore =
        synchronized(lock) {
            trustStoreRef ?: PluginTrustStore(
                context.applicationContext ?: context
            ).also { trustStoreRef = it }
        }

    /** 异常压成人话短原因（管理页卡片展示用，已清洗截断）。 */
    private fun shortFailureReason(t: Throwable): String =
        PluginText.sanitize(t.message ?: t.javaClass.simpleName, 120)
            .ifEmpty { t.javaClass.simpleName }

    /**
     * 初始化：发现插件并绑定用户此前已批准且启用的插件。
     * 重复调用只刷新发现结果。应在后台线程调用（PackageManager 查询）。
     */
    fun initialize(context: Context) {
        //刷新失败只跳过本次刷新：调用方有主界面启动、插件页
        //LaunchedEffect、包广播与回前台，任何一处抛出去都会
        //表现为「打开插件界面/启动器直接崩」。单插件失败在
        //doInitialize 内逐个隔离，这里兜住发现/信任存储等
        //整体失败（含静态初始化失败），状态保持上次结果。
        val appContext = context.applicationContext ?: context
        PluginFailureIsolation.runOrNull(
            onFailure = { t ->
                Logger.error(TAG, "插件初始化/刷新失败，已跳过本次刷新", t)
                runCatching { publishStatuses() }
            }
        ) {
            synchronized(refreshLock) { doInitialize(appContext) }
        }
    }

    /** 重新发现并刷新状态（管理页打开 / 插件安装卸载后调用）。后台线程调用。 */
    fun refresh(context: Context) {
        initialize(context)
    }

    private fun doInitialize(appContext: Context) {
        appContextRef = appContext
        ensurePackageReceiver(appContext)
        val trust = trustStore(appContext)
        //发现查询在 refreshLock 内、lock 外：主线程路径不会被它堵住
        val discovered = PluginDiscovery.discover(appContext)
        val discoveredPackages = discovered.map { it.packageName }.toSet()

        //宿主不在时被卸载的插件：包已不存在，批准与启用记录一并清掉，
        //重装同签名也不能跳过警告 + 验密（与管理页卸载同一口径）
        if (appContext.packageManager != null) {
            trust.knownPackages()
                .filter { it !in discoveredPackages }
                .filter { pkg ->
                    runCatching {
                        appContext.packageManager.getPackageInfo(pkg, 0)
                    }.isFailure
                }
                .forEach { pkg ->
                    //单个残留记录清理失败只跳过它，不拖垮整次刷新
                    PluginFailureIsolation.runOrNull(
                        onFailure = { t ->
                            Logger.warning(TAG, "清理已卸载插件记录失败：$pkg", t)
                        }
                    ) {
                        trust.revoke(pkg)
                        PluginRegistry.removePlugin(pkg)
                    }
                }
        }

        val toUnbind = ArrayList<String>()
        val toRevoke = ArrayList<String>()
        val toClearIntent = ArrayList<String>()
        synchronized(lock) {
            lastDiscovered = discovered
            lastFullRefreshAtElapsed = SystemClock.elapsedRealtime()
            errors.keys.retainAll(discoveredPackages)
            permanentFailures.keys.retainAll(discoveredPackages)
            for ((pkg, connection) in connections) {
                val current = discovered.firstOrNull { it.packageName == pkg }
                when {
                    //已下架熔断的插件：已有连接也立即断开清注册
                    PluginBlocklist.isBlocked(pkg) -> toUnbind.add(pkg)
                    current == null -> toUnbind.add(pkg)
                    !sameIdentity(connection.plugin, current) -> {
                        //已连接 / 待重连的插件被换包：立即断开清注册。
                        //换签名撤销批准（必须重新警告+验密）；同签名换
                        //Service 清启用意愿（用户重新拨开关确认）；
                        //变不可用（API 不支持 / 非导出 / 无指纹）保留
                        //意愿走 FAILED，开关能拨关。
                        toUnbind.add(pkg)
                        when {
                            certChanged(connection.plugin, current) ->
                                toRevoke.add(pkg)
                            unsupportedReason(appContext, current) != null ->
                                Unit
                            else -> toClearIntent.add(pkg)
                        }
                    }
                    !trust.isEnabled(current) -> toUnbind.add(pkg)
                    else -> connection.plugin = current
                }
            }
        }
        toRevoke.forEach { pkg ->
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.warning(TAG, "撤销插件批准失败：$pkg", t)
                }
            ) { trust.revoke(pkg) }
        }
        toClearIntent.forEach { pkg ->
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.warning(TAG, "清除插件启用意愿失败：$pkg", t)
                }
            ) {
                trust.setDisabled(pkg)
                synchronized(lock) {
                    errors[pkg] =
                        appContext.getString(R.string.plugin_error_identity_changed)
                }
            }
        }
        toUnbind.forEach { pkg ->
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.warning(TAG, "断开插件连接失败：$pkg", t)
                }
            ) { unbindPlugin(pkg) }
        }

        for (plugin in discovered) {
            //单插件激活失败只跳过它并在卡片写明原因，
            //其他插件与插件页本身不受影响
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.error(
                        TAG, "插件加载/激活失败，已跳过：${plugin.packageName}", t
                    )
                    runCatching { unbindPlugin(plugin.packageName) }
                    synchronized(lock) {
                        errors[plugin.packageName] = appContext.getString(
                            R.string.plugin_error_load_failed,
                            shortFailureReason(t)
                        )
                    }
                }
            ) {
                if (PluginBlocklist.isBlocked(plugin.packageName)) {
                    //已下架熔断：永不激活，清掉它注册的卡片/主题/布局；
                    //此前已启用时卡片写明原因，用户能拨关或卸载
                    unbindPlugin(plugin.packageName)
                    if (trust.isEnabled(plugin)) {
                        synchronized(lock) {
                            errors[plugin.packageName] = appContext.getString(
                                R.string.plugin_error_blocked
                            )
                        }
                    }
                    return@runOrNull
                }
                if (!trust.isEnabled(plugin)) return@runOrNull
                val existing =
                    synchronized(lock) { connections[plugin.packageName] }
                when {
                    existing == null -> startConnection(appContext, plugin)
                    !existing.isConnectedOrBinding() -> existing.reconnectNow()
                }
            }
        }
        publishStatuses()
        val firstInit = synchronized(lock) {
            if (initialized) false else {
                initialized = true
                true
            }
        }
        if (firstInit) watchInstanceChanges()
    }

    /**
     * 宿主回到前台时调用：节流全量刷新（发现身份变化 / 卸载残留），
     * 间隔内只让已启用但断开的插件立即重试绑定，不等退避计时。
     * 宿主进程被杀后重启则走 initialize，按持久化的启用意愿恢复。
     */
    fun onHostForeground(context: Context) {
        val appContext = context.applicationContext ?: context
        appContextRef = appContext
        ensurePackageReceiver(appContext)
        val now = SystemClock.elapsedRealtime()
        val needRefresh = synchronized(lock) {
            now - lastFullRefreshAtElapsed >= FOREGROUND_REFRESH_INTERVAL_MS
        }
        //每次打开/回到启动器都主动激活已启用插件进程：断开的立即
        //重绑，不等退避计时；全量发现刷新仍节流，避免频繁查包。
        val targets = synchronized(lock) { connections.values.toList() }
        targets.filter {
            !PluginBlocklist.isBlocked(it.plugin.packageName) &&
                !it.isConnectedOrBinding()
        }.forEach { connection ->
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.warning(
                        TAG,
                        "回前台重连插件失败：${connection.plugin.packageName}",
                        t
                    )
                }
            ) { connection.reconnectNow() }
        }
        if (needRefresh) {
            scope.launch(Dispatchers.IO) { initialize(appContext) }
        }
    }

    /**
     * Application 级包广播：插件在设置页外被卸载 / 换签名重装时
     * 也能实时断开清注册，不靠用户打开插件页。只处理已知插件与
     * 新装的插件包，任意应用装卸不触发全量发现。
     */
    private fun ensurePackageReceiver(appContext: Context) {
        synchronized(lock) {
            if (packageReceiverRegistered) return
            packageReceiverRegistered = true
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                val pkg = intent.data?.schemeSpecificPart ?: return
                if (pkg == appContext.packageName) return
                val replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                val removed = intent.action == Intent.ACTION_PACKAGE_REMOVED ||
                    intent.action == Intent.ACTION_PACKAGE_FULLY_REMOVED
                scope.launch(Dispatchers.IO) {
                    val known = synchronized(lock) {
                        connections.containsKey(pkg) ||
                            lastDiscovered.any { it.packageName == pkg }
                    } || trustStore(appContext).knownPackages().contains(pkg)
                    when {
                        removed -> {
                            if (!replacing && known) onPluginUninstalled(appContext, pkg)
                        }
                        //插件更新/重装：旧进程已死，强制解绑后重新发现
                        //并绑新进程，不用重启启动器（热加载）
                        intent.action == Intent.ACTION_PACKAGE_REPLACED && known -> {
                            unbindPlugin(pkg)
                            initialize(appContext)
                        }
                        known -> initialize(appContext)
                        //新装应用：定向查是不是插件，是才全量刷新
                        PluginDiscovery.discoverOne(appContext, pkg) != null ->
                            initialize(appContext)
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED)
            addDataScheme("package")
        }
        try {
            ContextCompat.registerReceiver(
                appContext, receiver, filter, ContextCompat.RECEIVER_EXPORTED
            )
        } catch (t: Throwable) {
            synchronized(lock) { packageReceiverRegistered = false }
            Logger.warning(TAG, "注册插件包广播失败，回前台刷新仍可兜底", t)
        }
    }

    /**
     * 启用插件。调用前 UI 必须已完成警告 + 锁屏验密（或插件此前
     * 已批准）；本方法重新发现当前安装包并复核身份与批准记录，
     * 未批准 / 身份已变 / 不可用一律拒绝且不落启用意愿。
     * 应在后台线程调用。
     */
    fun enable(context: Context, plugin: DiscoveredPlugin): PluginStatus =
        synchronized(refreshLock) { enableLocked(context.applicationContext, plugin) }

    /**
     * 警告 + 验密通过后记录批准并启用：落盘前重新发现当前安装包，
     * 指纹 / Service 与警告时不一致（期间被换包）则不批准，
     * 返回 false 让 UI 提示重新确认。应在后台线程调用。
     */
    fun approveAndEnable(context: Context, expected: DiscoveredPlugin): Boolean {
        val appContext = context.applicationContext
        return synchronized(refreshLock) {
            val current = PluginDiscovery.discoverOne(appContext, expected.packageName)
            if (current == null || current.certSha256.isEmpty() ||
                !sameIdentity(expected, current)
            ) {
                updateDiscovered(current, expected.packageName)
                synchronized(lock) {
                    errors[expected.packageName] =
                        appContext.getString(R.string.plugin_error_identity_changed)
                }
                publishStatuses()
                return@synchronized false
            }
            if (!trustStore(appContext).approve(current)) return@synchronized false
            enableLocked(appContext, current)
            true
        }
    }

    /** enable 主体，调用方须持 [refreshLock]。 */
    private fun enableLocked(
        appContext: Context,
        snapshot: DiscoveredPlugin
    ): PluginStatus {
        appContextRef = appContext
        ensurePackageReceiver(appContext)
        val trust = trustStore(appContext)
        val current = PluginDiscovery.discoverOne(appContext, snapshot.packageName)
        if (current == null) {
            updateDiscovered(null, snapshot.packageName)
            unbindPlugin(snapshot.packageName)
            publishStatuses()
            return PluginStatus(
                plugin = snapshot,
                state = PluginLoadState.FAILED,
                error = appContext.getString(R.string.plugin_error_not_installed)
            )
        }
        updateDiscovered(current, current.packageName)
        fun fail(reason: String): PluginStatus {
            synchronized(lock) { errors[current.packageName] = reason }
            publishStatuses()
            return statusOf(current)
        }
        if (!sameIdentity(snapshot, current)) {
            //UI 拿的是旧快照（期间换包）：不按旧身份启用，刷新后重走流程
            if (certChanged(snapshot, current)) trust.revoke(current.packageName)
            unbindPlugin(current.packageName)
            return fail(appContext.getString(R.string.plugin_error_identity_changed))
        }
        if (!trust.isApproved(current)) {
            return fail(appContext.getString(R.string.plugin_error_not_approved))
        }
        //已下架熔断的插件：不落启用意愿、不绑定，卡片写明原因
        if (PluginBlocklist.isBlocked(current.packageName)) {
            unbindPlugin(current.packageName)
            return fail(appContext.getString(R.string.plugin_error_blocked))
        }
        //不可用（API 不支持 / 非导出 / 无指纹）先验再落意愿：
        //不落意愿就不会每次刷新重试、日后更新又自动启用
        unsupportedReason(appContext, current)?.let { return fail(it) }
        if (!trust.setEnabled(current)) {
            return fail(appContext.getString(R.string.plugin_error_not_approved))
        }
        synchronized(lock) {
            permanentFailures.remove(current.packageName)
            errors.remove(current.packageName)
        }
        val existing = synchronized(lock) { connections[current.packageName] }
        when {
            existing == null -> startConnection(appContext, current)
            sameIdentity(existing.plugin, current) -> {
                existing.plugin = current
                if (!existing.isConnectedOrBinding()) existing.reconnectNow()
            }
            else -> {
                unbindPlugin(current.packageName)
                startConnection(appContext, current)
            }
        }
        publishStatuses()
        return statusOf(current)
    }

    /** 禁用插件：通知插件、解绑、撤销注册。批准记录保留。后台线程调用。 */
    fun disable(context: Context, plugin: DiscoveredPlugin) {
        val appContext = context.applicationContext
        synchronized(refreshLock) {
            trustStore(appContext).setDisabled(plugin.packageName)
            synchronized(lock) {
                permanentFailures.remove(plugin.packageName)
                errors.remove(plugin.packageName)
            }
            unbindPlugin(plugin.packageName)
            publishStatuses()
        }
    }

    /** 撤销批准并禁用：下次启用必须重新警告 + 验密。后台线程调用。 */
    fun revoke(context: Context, plugin: DiscoveredPlugin) {
        val appContext = context.applicationContext
        synchronized(refreshLock) {
            trustStore(appContext).revoke(plugin.packageName)
            synchronized(lock) {
                permanentFailures.remove(plugin.packageName)
                errors.remove(plugin.packageName)
            }
            unbindPlugin(plugin.packageName)
            publishStatuses()
        }
    }

    /**
     * 插件被卸载（包广播 ACTION_PACKAGE_REMOVED 且非更新替换时调用）：
     * 撤销批准与启用记录、断开连接、撤销卡片与主题，并刷新列表，
     * 管理页靠状态流实时消失，不用退出重进。后台线程调用。
     */
    fun onPluginUninstalled(context: Context, packageName: String) {
        val appContext = context.applicationContext
        synchronized(refreshLock) {
            trustStore(appContext).revoke(packageName)
            synchronized(lock) {
                permanentFailures.remove(packageName)
                errors.remove(packageName)
                lastDiscovered = lastDiscovered.filterNot { it.packageName == packageName }
            }
            unbindPlugin(packageName)
            publishStatuses()
        }
    }

    /**
     * 手动重新加载：清熔断与错误、解绑旧连接、重新绑定激活插件
     * 进程。连接失败/熔断后用户点「重新加载」走这里，不用拨开关。
     * 未批准或未启用时只清状态不绑定。后台线程调用。
     */
    fun reload(context: Context, plugin: DiscoveredPlugin) {
        val appContext = context.applicationContext
        synchronized(refreshLock) {
            synchronized(lock) {
                permanentFailures.remove(plugin.packageName)
                errors.remove(plugin.packageName)
            }
            unbindPlugin(plugin.packageName)
            val trust = trustStore(appContext)
            val current = PluginDiscovery.discoverOne(appContext, plugin.packageName)
            if (current != null && trust.isApproved(current) && trust.isEnabled(current)) {
                enableLocked(appContext, current)
            } else {
                initialize(appContext)
            }
            publishStatuses()
        }
    }

    /** 编程模式主页按钮点击：把 button_id 转发给提供布局的插件进程。 */
    fun onHomeLayoutButtonClicked(pluginPackage: String, buttonId: String) {
        val connection = synchronized(lock) { connections[pluginPackage] } ?: return
        if (!connection.isConnected()) {
            connection.reconnectNow()
            return
        }
        connection.sendMessage(
            ZyNovaPluginApi.MSG_HOME_LAYOUT_BUTTON, Bundle().apply {
                putString(ZyNovaPluginApi.KEY_BUTTON_ID, buttonId)
            }
        )
    }

    /**
     * 刷新首界面布局：向所有已连接且声明首界面能力的 APK 插件
     * 重新请求 shell+layout；本地 Python 预览已启用时也重跑脚本。
     * 宿主不阻塞等待，坏数据/超时保持上次好布局或默认首界面。
     * 进入首界面、用户点刷新、相关事件后可调用。
     */
    fun requestHomeLayouts() {
        val targets = synchronized(lock) {
            connections.values.filter {
                !PluginBlocklist.isBlocked(it.plugin.packageName) &&
                    ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT in it.plugin.capabilities
            }
        }
        targets.forEach { connection ->
            //单个首界面插件激活失败只跳过它，首界面保持上次好布局/默认
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.warning(
                        TAG,
                        "请求首界面布局失败，已跳过：${connection.plugin.packageName}",
                        t
                    )
                }
            ) {
                if (connection.isConnected()) {
                    connection.requestHomeLayout()
                } else {
                    //热加载：进首界面发现插件没连上，立即主动激活进程
                    //重绑，连上后 sendHello 会自动请求布局，不等退避
                    connection.reconnectNow()
                }
            }
        }
        val pythonEnabled = PluginFailureIsolation.runOrNull(
            onFailure = { t ->
                Logger.warning(TAG, "读取 Python 首界面状态失败，已跳过", t)
            }
        ) { PythonHomeStore.state.value.enabled } ?: false
        if (pythonEnabled) requestPythonHomeRun()
    }

    /**
     * 请求 Python 运行时插件执行本地预览 home.py（启用/保存脚本后调用）。
     * 正式分发给别人的 Python 首界面必须打包进 APK 插件走工坊，
     * 本地脚本只作开发预览调试。
     * @return 是否找到已连接的运行时插件；false 时 UI 应提示先安装并
     * 启用官方 Python 支持插件，首界面保持默认不假装能跑。
     */
    fun requestPythonHomeRun(): Boolean {
        val connection = synchronized(lock) {
            connections.values.firstOrNull {
                ZyNovaPluginApi.CAPABILITY_PYTHON_HOME in it.plugin.capabilities &&
                    it.isConnected()
            }
        } ?: run {
            PythonHomeStore.setRuntimeConnected(false)
            PythonHomeStore.setLastError(
                "还没装或没启用官方 Python 支持插件，脚本没法运行。" +
                    "去插件工坊安装并启用它（警告+锁屏验密）后再试，首界面先保持默认。"
            )
            return false
        }
        connection.requestPythonRun()
        return true
    }

    /** 停用 Python 模式时清掉运行时插件注册的布局，回退默认首界面。 */
    fun clearPythonHomeLayout() {
        val packages = synchronized(lock) {
            connections.values
                .filter {
                    ZyNovaPluginApi.CAPABILITY_PYTHON_HOME in it.plugin.capabilities
                }
                .map { it.plugin.packageName }
        }
        packages.forEach { HomeDslStore.clearPluginLayout(it) }
        HomeDslStore.clearPluginLayout(PythonHomeStore.PYTHON_RUNTIME_PACKAGE_HINT)
    }

    /** 任意界面贡献按钮点击：转发 surface + button_id 给插件进程。 */
    fun onSurfaceButtonClicked(
        pluginPackage: String, surface: String, buttonId: String
    ) {
        val connection = synchronized(lock) { connections[pluginPackage] } ?: return
        if (!connection.isConnected()) {
            connection.reconnectNow()
            return
        }
        connection.sendMessage(
            ZyNovaPluginApi.MSG_SURFACE_BUTTON, Bundle().apply {
                putString(ZyNovaPluginApi.KEY_SURFACE, surface)
                putString(ZyNovaPluginApi.KEY_BUTTON_ID, buttonId)
            }
        )
    }

    /** 导航/设置条目点击：转发 entry_id，并尝试打开插件全屏页面。 */
    fun onEntryClicked(context: Context, pluginPackage: String, entryId: String) {
        onSurfaceButtonClicked(pluginPackage, "entry", entryId)
        val plugin = PluginFailureIsolation.runOrNull(
            onFailure = { t ->
                Logger.warning(TAG, "打开插件条目页面前复核失败：$pluginPackage", t)
            }
        ) { PluginDiscovery.discoverOne(context.applicationContext, pluginPackage) }
            ?: return
        openPluginPage(context, plugin, entryId = entryId)
    }

    /** 引擎入口点击：打开插件页面并带 engine_id，引擎在插件进程运行。 */
    fun onEngineClicked(context: Context, pluginPackage: String, engineId: String) {
        if (PluginExtensions.findEngine(pluginPackage, engineId) == null) return
        val plugin = PluginFailureIsolation.runOrNull(
            onFailure = { t ->
                Logger.warning(TAG, "打开插件引擎前复核失败：$pluginPackage", t)
            }
        ) { PluginDiscovery.discoverOne(context.applicationContext, pluginPackage) }
            ?: return
        openPluginPage(context, plugin, engineId = engineId)
    }

    /** 主页卡片点击：转发给对应插件进程。 */
    fun onCardClicked(pluginPackage: String, cardId: String) {
        val connection = synchronized(lock) { connections[pluginPackage] } ?: return
        if (!connection.isConnected()) {
            //断开期间保留的卡片被点：先触发重连，这次点击不排队
            connection.reconnectNow()
            return
        }
        connection.sendMessage(ZyNovaPluginApi.MSG_CARD_CLICKED, Bundle().apply {
            putString(ZyNovaPluginApi.KEY_CARD_ID, cardId)
        })
    }

    /**
     * 打开插件全屏页面。未批准（按当前安装包指纹核对）或未声明
     * page 能力、页面非导出时一律拒绝——拿旧快照也绕不过。
     */
    fun openPluginPage(
        context: Context,
        plugin: DiscoveredPlugin,
        engineId: String? = null,
        entryId: String? = null
    ): Boolean {
        if (PluginBlocklist.isBlocked(plugin.packageName)) return false
        val appContext = context.applicationContext ?: context
        val current = PluginFailureIsolation.runOrNull(
            onFailure = { t ->
                Logger.warning(TAG, "打开插件页面前复核失败：${plugin.packageName}", t)
            }
        ) { PluginDiscovery.discoverOne(appContext, plugin.packageName) }
            ?: return false
        if (current.pageClass.isEmpty() || !current.pageOpenable) return false
        if (ZyNovaPluginApi.CAPABILITY_PAGE !in current.capabilities) return false
        val approved = PluginFailureIsolation.runOrNull(
            onFailure = { t ->
                Logger.warning(TAG, "打开插件页面前核对批准失败：${plugin.packageName}", t)
            }
        ) { trustStore(appContext).isApproved(current) } ?: false
        if (!approved) return false
        return try {
            val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION_PAGE).apply {
                component = ComponentName(current.packageName, current.pageClass)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                engineId?.let {
                    putExtra(ZyNovaPluginApi.KEY_ENGINE_ID, it)
                }
                entryId?.let {
                    putExtra(ZyNovaPluginApi.KEY_ENTRY_ID, it)
                }
            }
            context.startActivity(intent)
            true
        } catch (t: Throwable) {
            Logger.warning(TAG, "打开插件页面失败：${current.packageName}", t)
            false
        }
    }

    /** 向订阅了该事件的已绑定插件分发宿主事件。 */
    fun emitEvent(event: String, instance: String? = null) {
        if (event !in ALLOWED_EVENTS) return
        val targets = synchronized(lock) { connections.values.toList() }
        for (connection in targets) {
            if (PluginBlocklist.isBlocked(connection.plugin.packageName)) continue
            if (event !in connection.subscribedEvents) continue
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.warning(
                        TAG,
                        "向插件分发事件失败，已跳过：${connection.plugin.packageName}",
                        t
                    )
                }
            ) {
                connection.sendMessage(ZyNovaPluginApi.MSG_EVENT, Bundle().apply {
                    putString(ZyNovaPluginApi.KEY_EVENT, event)
                    instance?.let { putString(ZyNovaPluginApi.KEY_INSTANCE, it) }
                })
            }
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

    /** 身份比对：指纹集合 + Service 类（API 版本只校验支持范围，不算身份）。 */
    private fun sameIdentity(a: DiscoveredPlugin, b: DiscoveredPlugin): Boolean =
        a.packageName == b.packageName &&
            a.serviceClass == b.serviceClass &&
            PluginDiscovery.normalizeFingerprint(a.certSha256) ==
            PluginDiscovery.normalizeFingerprint(b.certSha256)

    private fun certChanged(a: DiscoveredPlugin, b: DiscoveredPlugin): Boolean =
        PluginDiscovery.normalizeFingerprint(a.certSha256) !=
            PluginDiscovery.normalizeFingerprint(b.certSha256)

    private fun identityKey(plugin: DiscoveredPlugin): String =
        PluginDiscovery.normalizeFingerprint(plugin.certSha256) + "|" +
            plugin.serviceClass + "|" + plugin.apiVersion + "|" + plugin.versionCode

    /** 不可用原因（本地化），可用返回 null。启用落意愿前与绑定前都查。 */
    private fun unsupportedReason(
        context: Context,
        plugin: DiscoveredPlugin
    ): String? = when {
        plugin.certSha256.isEmpty() ->
            context.getString(R.string.plugin_error_cert_unknown)
        plugin.serviceClass.isEmpty() ->
            context.getString(R.string.plugin_error_no_service)
        plugin.apiVersion !in 1..ZyNovaPluginApi.API_VERSION ->
            context.getString(
                R.string.plugin_error_api_unsupported,
                plugin.apiVersion,
                ZyNovaPluginApi.API_VERSION
            )
        !plugin.serviceBindable ->
            context.getString(R.string.plugin_error_service_not_exported)
        else -> null
    }

    /** 用定向发现结果更新列表快照（current 为 null 表示包已消失）。 */
    private fun updateDiscovered(current: DiscoveredPlugin?, packageName: String) {
        synchronized(lock) {
            lastDiscovered = if (current == null) {
                lastDiscovered.filterNot { it.packageName == packageName }
            } else if (lastDiscovered.any { it.packageName == packageName }) {
                lastDiscovered.map { if (it.packageName == packageName) current else it }
            } else {
                lastDiscovered + current
            }
        }
    }

    private fun statusOf(plugin: DiscoveredPlugin): PluginStatus =
        synchronized(lock) { statusOfLocked(plugin) }

    /** 调用方须持 [lock]。 */
    private fun statusOfLocked(plugin: DiscoveredPlugin): PluginStatus {
        val connection = connections[plugin.packageName]
        val error = errors[plugin.packageName]
        val state = when {
            connection?.connected == true -> PluginLoadState.LOADED
            //连接对象还在 = 用户启用意愿未变，只是暂时断开 / 正在绑
            connection != null && connection.everConnected ->
                PluginLoadState.RECONNECTING
            connection != null -> PluginLoadState.CONNECTING
            error != null -> PluginLoadState.FAILED
            else -> PluginLoadState.DISABLED
        }
        return PluginStatus(
            plugin = plugin,
            state = state,
            //重连中不展示红色错误，断开是常态不是故障；
            //无指纹时常驻解释，避免用户反复点开关只看到警告循环
            error = when {
                connection != null -> null
                error != null -> error
                plugin.certSha256.isEmpty() -> appContextRef?.getString(
                    R.string.plugin_error_cert_unknown
                )
                else -> null
            },
            enabledIntent = trustStoreRef?.isEnabled(plugin) ?: false
        )
    }

    private fun publishStatuses() {
        synchronized(lock) {
            _statuses.value = lastDiscovered.map { statusOfLocked(it) }
        }
    }

    /**
     * 为已启用插件建连接并首次绑定。配置性错误（API / 非导出 /
     * 无指纹）与熔断身份直接记 FAILED，不建连接、不无限重试；
     * 启用意愿保留，开关按意愿显示，用户能拨关。
     */
    private fun startConnection(context: Context, plugin: DiscoveredPlugin) {
        //熔断名单最后一道闸：任何入口（刷新/启用/重新加载）
        //走到这里都不绑定已下架的坏插件
        if (PluginBlocklist.isBlocked(plugin.packageName)) {
            PluginRegistry.removePlugin(plugin.packageName)
            synchronized(lock) {
                errors[plugin.packageName] =
                    context.getString(R.string.plugin_error_blocked)
            }
            Logger.warning(TAG, "插件已下架熔断，拒绝激活：${plugin.packageName}")
            publishStatuses()
            return
        }
        val reason = unsupportedReason(context, plugin)
        if (reason != null) {
            PluginRegistry.removePlugin(plugin.packageName)
            synchronized(lock) { errors[plugin.packageName] = reason }
            Logger.error(TAG, "插件无法绑定：${plugin.packageName} $reason")
            publishStatuses()
            return
        }
        val fused = synchronized(lock) {
            permanentFailures[plugin.packageName] == identityKey(plugin)
        }
        if (fused) {
            synchronized(lock) {
                errors[plugin.packageName] =
                    context.getString(R.string.plugin_error_too_many_failures)
            }
            publishStatuses()
            return
        }
        val connection = PluginConnection(context, plugin)
        val inserted = synchronized(lock) {
            if (connections.containsKey(plugin.packageName)) {
                false
            } else {
                connections[plugin.packageName] = connection
                errors.remove(plugin.packageName)
                true
            }
        }
        if (inserted) connection.attemptBind()
        publishStatuses()
    }

    /**
     * 彻底断开（用户禁用 / 撤销 / 插件消失 / 身份变化）：取消重连、
     * 通知插件、解绑、撤销卡片与主题。断开重连不走这里。
     */
    private fun unbindPlugin(packageName: String) {
        val connection = synchronized(lock) { connections.remove(packageName) }
        connection?.closeAndUnbind(sendDisable = true)
        PluginRegistry.removePlugin(packageName)
    }

    /**
     * 连接自检发现身份问题时终止连接：按情况撤销批准 / 清启用
     * 意愿，并更新列表快照。信任存储变更与批准流程同走
     * [refreshLock] 串行化，避免刚批准新签名又被旧连接撤销。
     */
    private fun terminateConnection(
        connection: PluginConnection,
        current: DiscoveredPlugin?,
        revokeTrust: Boolean,
        clearIntent: Boolean,
        error: String?
    ) {
        val packageName = connection.plugin.packageName
        synchronized(refreshLock) {
            val appContext = appContextRef ?: connection.context
            val trust = trustStore(appContext)
            when {
                //刚批准的新签名不能被旧连接的终止误撤
                revokeTrust && (current == null || !trust.isApproved(current)) ->
                    trust.revoke(packageName)
                clearIntent -> trust.setDisabled(packageName)
            }
            //已被新连接取代时（用户已重新启用），旧连接的终止不能
            //误删新连接的卡片 / 主题，也不能留下过期错误
            val superseded = synchronized(lock) {
                val existing = connections[packageName]
                val replaced = existing != null && existing !== connection
                if (!replaced) {
                    if (existing === connection) connections.remove(packageName)
                    if (error != null) errors[packageName] = error
                }
                replaced
            }
            updateDiscovered(current, packageName)
            connection.closeAndUnbind(sendDisable = false)
            if (!superseded) PluginRegistry.removePlugin(packageName)
            publishStatuses()
        }
    }

    /**
     * 非敏感状态快照。未声明 state 能力时只给 api_version；
     * 声明了才给当前实例 / MC 版本 / 是否已登录 / 最近世界名。
     * 账号标识与令牌永不进入协议。
     */
    private fun stateBundle(plugin: DiscoveredPlugin, recentWorlds: List<String>): Bundle {
        val bundle = Bundle().apply {
            putInt(ZyNovaPluginApi.KEY_API_VERSION, ZyNovaPluginApi.API_VERSION)
        }
        if (ZyNovaPluginApi.CAPABILITY_STATE !in plugin.capabilities) return bundle
        val current = VersionsManager.currentVersion.value
        bundle.apply {
            current?.getVersionName()?.let {
                putString(ZyNovaPluginApi.STATE_CURRENT_INSTANCE, it)
            }
            current?.getVersionInfo()?.minecraftVersion?.let {
                putString(ZyNovaPluginApi.STATE_MINECRAFT_VERSION, it)
            }
            putBoolean(
                ZyNovaPluginApi.STATE_LOGGED_IN,
                AccountsManager.currentAccountFlow.value != null
            )
            putStringArrayList(
                ZyNovaPluginApi.STATE_RECENT_WORLDS,
                ArrayList(
                    recentWorlds.take(4)
                        .map { PluginText.sanitize(it, MAX_INSTANCE_LENGTH) }
                        .filter { it.isNotEmpty() }
                )
            )
        }
        return bundle
    }

    private suspend fun recentWorldNames(): List<String> = runCatching {
        HomeDataProvider.allWorlds()
            .sortedByDescending { it.lastPlayedMillis }
            .take(4)
            .map { it.name }
    }.getOrDefault(emptyList())

    /** 全局消息限流（入口计数），超限返回 false。 */
    private fun tryAcquireGlobalMessageSlot(): Boolean =
        synchronized(globalMessageTimestamps) {
            val now = SystemClock.elapsedRealtime()
            while (globalMessageTimestamps.isNotEmpty() &&
                now - globalMessageTimestamps.first() > MESSAGE_WINDOW_MS
            ) {
                globalMessageTimestamps.removeFirst()
            }
            if (globalMessageTimestamps.size >= GLOBAL_MESSAGE_MAX_PER_WINDOW) {
                false
            } else {
                globalMessageTimestamps.addLast(now)
                true
            }
        }

    /** 全局代办限流，超限返回 false；放行才计数。 */
    private fun tryAcquireGlobalActionSlot(): Boolean =
        synchronized(globalActionTimestamps) {
            val now = SystemClock.elapsedRealtime()
            while (globalActionTimestamps.isNotEmpty() &&
                now - globalActionTimestamps.first() > MESSAGE_WINDOW_MS
            ) {
                globalActionTimestamps.removeFirst()
            }
            if (globalActionTimestamps.size >= GLOBAL_ACTION_MAX_PER_WINDOW) {
                false
            } else {
                globalActionTimestamps.addLast(now)
                true
            }
        }

    /**
     * 单个插件的跨进程连接。状态机：closed / binding / connected
     * 三态互斥推进，每次绑定尝试一个代次（generation），回调、
     * 死亡通知、宿主 Messenger 都绑定代次，旧代次一律作废。
     * 全部状态字段由 [lock] 保护（plugin / subscribedEvents /
     * authorizedUid 为 volatile 快照）。
     */
    private class PluginConnection(
        rawContext: Context,
        initialPlugin: DiscoveredPlugin
    ) {
        val context: Context = rawContext.applicationContext ?: rawContext

        /** 当前已核实身份的插件快照（同签名更新时刷新能力 / 页面等字段）。 */
        @Volatile
        var plugin: DiscoveredPlugin = initialPlugin

        @Volatile
        var subscribedEvents: Set<String> = emptySet()
            private set

        //以下字段由 PluginManager.lock 保护
        var closed = false
            private set
        var connected = false
            private set
        var everConnected = false
            private set
        private var binding = false
        private var bound = false
        private var generation = 0L
        private var remote: Messenger? = null
        private var remoteBinder: IBinder? = null
        private var deathRecipient: IBinder.DeathRecipient? = null
        private var serviceConnection: ServiceConnection? = null
        private var hostMessenger: Messenger? = null
        private var consecutiveFailures = 0
        private var connectedAtElapsed = 0L
        private var reconnectRunnable: Runnable? = null
        private var bindTimeoutRunnable: Runnable? = null
        private var stableRunnable: Runnable? = null
        private var pythonRunRequestedAt = 0L
        private var pythonRunAnsweredAt = 0L
        //首界面布局连续校验失败次数：达 3 次熔断后续布局更新，
        //保持上次好布局（没有则默认首界面），重连 HELLO 时清零
        private var homeLayoutFailures = 0
        /** 最近一次连接失败的人话原因，熔断时展示给用户。 */
        @Volatile
        private var lastFailureReason: String? = null
        private var stateInFlight = false
        private var statePending = false
        private var lastStateAtElapsed = 0L

        /** 本代次已核实的插件 UID，首条消息核实后钉住，后续必须一致。 */
        @Volatile
        private var authorizedUid = -1

        //入口限流状态（Binder 线程访问，rateLock 保护）
        private val rateLock = Any()
        private val messageTimestamps = ArrayDeque<Long>()
        private var rateLimitLogged = false
        private val pendingMessages = AtomicInteger(0)

        //代办节流与日志去重（只在主线程 handlePluginMessage 访问）
        private var lastActionAtElapsed = 0L
        private val actionDedupe = HashMap<String, Long>()
        private var capabilityDeniedLogged = false
        private var unknownMessageLogged = false

        fun isConnected(): Boolean = synchronized(lock) { connected && !closed }

        fun isConnectedOrBinding(): Boolean =
            synchronized(lock) { !closed && (connected || binding) }

        /**
         * 发起一次绑定（绑定中 / 已连接 / 已关闭直接返回，防重复
         * 解绑重绑）。身份复核与 bindService 在 IO 线程做，
         * 不堵主线程、不持锁查 PackageManager。
         */
        fun attemptBind() {
            val gen = synchronized(lock) {
                if (closed || connected || binding) return
                binding = true
                generation++
                authorizedUid = -1
                subscribedEvents = emptySet()
                capabilityDeniedLogged = false
                unknownMessageLogged = false
                generation
            }
            scope.launch(Dispatchers.IO) { attemptBindVerified(gen) }
        }

        /** 立即重试（回到前台 / 管理页刷新 / 用户重新拨开关时）。不重置失败计数。 */
        fun reconnectNow() {
            synchronized(lock) {
                if (closed || connected || binding) return
                cancelReconnectLocked()
            }
            attemptBind()
        }

        private fun attemptBindVerified(gen: Long) {
            //未知异常（含静态初始化失败）按绑定失败退避熔断，
            //不卡在 CONNECTING、更不把宿主带崩
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.error(TAG, "插件绑定异常，已退避：${plugin.packageName}", t)
                    onRemoteDied(
                        gen, null, unbind = true,
                        reason = "插件加载异常：${shortFailureReason(t)}"
                    )
                }
            ) { attemptBindVerifiedInternal(gen) }
        }

        private fun attemptBindVerifiedInternal(gen: Long) {
            //H-1 根治：每次绑定前按包名重新发现，比对当前安装包的
            //指纹集合 + Service 类，绝不拿连接持有的旧快照自证批准。
            val current = PluginDiscovery.discoverOne(context, plugin.packageName)
            if (current == null) {
                //卸载（含卸载后未重装）：撤销批准清注册，不再无限重连
                terminateConnection(
                    this, current = null, revokeTrust = true,
                    clearIntent = false, error = null
                )
                return
            }
            if (!sameIdentity(plugin, current)) {
                when {
                    certChanged(plugin, current) -> terminateConnection(
                        this, current = current, revokeTrust = true,
                        clearIntent = false,
                        error = context.getString(
                            R.string.plugin_error_identity_changed
                        )
                    )
                    unsupportedReason(context, current) != null ->
                        failPermanently(gen, current)
                    else -> terminateConnection(
                        this, current = current, revokeTrust = false,
                        clearIntent = true,
                        error = context.getString(
                            R.string.plugin_error_identity_changed
                        )
                    )
                }
                return
            }
            plugin = current
            if (!trustStore(context).isEnabled(current)) {
                //禁用 / 撤销与重连竞态：启用意愿已不成立，停
                terminateConnection(
                    this, current = current, revokeTrust = false,
                    clearIntent = false, error = null
                )
                return
            }
            unsupportedReason(context, current)?.let {
                failPermanently(gen, current)
                return
            }

            val conn = PluginServiceConnection(gen)
            val messenger = Messenger(HostMessengerBinder(gen))
            var oldConnection: ServiceConnection? = null
            synchronized(lock) {
                if (closed || gen != generation || !binding) return
                //重绑前先解旧绑定：进程死亡后旧绑定可能还挂在系统里，
                //不解就重复 bind 会叠加连接、回调重复
                if (bound) oldConnection = serviceConnection
                bound = false
                serviceConnection = conn
                hostMessenger = messenger
            }
            oldConnection?.let { unbindQuietly(it) }

            val intent = Intent(ZyNovaPluginApi.ACTION_EXTENSION).apply {
                component = ComponentName(current.packageName, current.serviceClass)
                //主动激活：插件应用处于停止状态（刚安装/长期未打开/
                //被 OEM 后台管理停住）时也尝试拉起进程绑定
                addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
            }
            //BIND_IMPORTANT 让插件进程重要性跟随宿主，降低后台被杀概率；
            //不做前台服务常驻保活，被杀了靠自动重连恢复
            val ok = try {
                context.bindService(
                    intent, conn,
                    Context.BIND_AUTO_CREATE or Context.BIND_IMPORTANT
                )
            } catch (e: SecurityException) {
                //非导出 / 权限保护：永久失败，不无限重连
                Logger.warning(TAG, "插件 ${current.packageName} 绑定被拒绝（非导出或权限保护）", e)
                failPermanently(gen, current)
                return
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 ${current.packageName} 绑定异常", t)
                false
            }
            var unbindNow: ServiceConnection? = null
            synchronized(lock) {
                when {
                    closed || gen != generation -> {
                        //绑定期间被禁用：刚绑上的立刻解掉
                        if (ok) unbindNow = conn
                    }
                    ok -> {
                        bound = true
                        scheduleBindTimeoutLocked(gen)
                        Logger.info(
                            TAG,
                            "插件绑定已发起：${current.label} (${current.packageName})"
                        )
                    }
                    else -> {
                        binding = false
                        if (serviceConnection === conn) serviceConnection = null
                        unbindNow = scheduleReconnectLocked()
                    }
                }
            }
            unbindNow?.let { unbindQuietly(it) }
            publishStatuses()
        }

        /** 绑定回调永不到时的超时兜底：按失败退避，不永远 CONNECTING。 */
        private fun scheduleBindTimeoutLocked(gen: Long) {
            bindTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            val runnable = Runnable {
                var unbindNow: ServiceConnection? = null
                synchronized(lock) {
                    if (closed || gen != generation || !binding || connected) {
                        return@Runnable
                    }
                    lastFailureReason = "绑定超时，插件进程没被系统拉起来（可能被后台限制拦住，先打开一次插件页面再重试）"
                    Logger.warning(TAG, "插件 ${plugin.packageName} 绑定超时，退避重连")
                    binding = false
                    generation++
                    if (bound) unbindNow = serviceConnection
                    bound = false
                    serviceConnection = null
                    hostMessenger = null
                    val fusedUnbind = scheduleReconnectLocked()
                    if (unbindNow == null) unbindNow = fusedUnbind
                }
                unbindNow?.let { unbindQuietly(it) }
                publishStatuses()
            }
            bindTimeoutRunnable = runnable
            mainHandler.postDelayed(runnable, BIND_TIMEOUT_MS)
        }

        /**
         * 退避排队重连并计一次连续失败；达到上限熔断为 FAILED
         * （移除连接、清卡片主题、记错误，启用意愿保留可拨关）。
         * 调用方须持 [lock]；返回需要锁外解绑的旧 ServiceConnection。
         */
        private fun scheduleReconnectLocked(): ServiceConnection? {
            if (closed || connected || binding) return null
            consecutiveFailures++
            if (consecutiveFailures >= MAX_CONSECUTIVE_FAILURES) {
                Logger.warning(
                    TAG,
                    "插件 ${plugin.packageName} 连续失败 $consecutiveFailures 次，熔断停止重连"
                )
                permanentFailures[plugin.packageName] = identityKey(plugin)
                errors[plugin.packageName] =
                    context.getString(R.string.plugin_error_too_many_failures) +
                        (lastFailureReason?.let {
                            context.getString(R.string.plugin_error_last_failure, it)
                        } ?: "")
                if (connections[plugin.packageName] === this) {
                    connections.remove(plugin.packageName)
                }
                PluginRegistry.removePlugin(plugin.packageName)
                val toUnbind = if (bound) serviceConnection else null
                bound = false
                serviceConnection = null
                closed = true
                generation++
                cancelAllRunnablesLocked()
                clearRemoteLocked()
                return toUnbind
            }
            cancelReconnectLocked()
            val delay = RECONNECT_DELAYS_MS[
                (consecutiveFailures - 1).coerceAtMost(RECONNECT_DELAYS_MS.lastIndex)
            ]
            val runnable = Runnable { attemptBind() }
            reconnectRunnable = runnable
            mainHandler.postDelayed(runnable, delay)
            Logger.info(
                TAG,
                "插件 ${plugin.packageName} 将在 ${delay / 1000}s 后重连" +
                    "（连续失败 $consecutiveFailures 次）"
            )
            return null
        }

        private fun cancelReconnectLocked() {
            reconnectRunnable?.let { mainHandler.removeCallbacks(it) }
            reconnectRunnable = null
        }

        private fun cancelAllRunnablesLocked() {
            cancelReconnectLocked()
            bindTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            bindTimeoutRunnable = null
            stableRunnable?.let { mainHandler.removeCallbacks(it) }
            stableRunnable = null
        }

        /** 只清远端引用与订阅，保留连接对象与已注册卡片 / 主题待重连。须持 [lock]。 */
        private fun clearRemoteLocked() {
            subscribedEvents = emptySet()
            authorizedUid = -1
            try {
                deathRecipient?.let { remoteBinder?.unlinkToDeath(it, 0) }
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 ${plugin.packageName} 撤销死亡回调异常", t)
            }
            deathRecipient = null
            remote = null
            remoteBinder = null
            hostMessenger = null
        }

        /**
         * 彻底关闭：取消重连、（可选）通知插件、解绑、清远端。
         * 代次递增使已转交出去的旧宿主 Messenger 立即作废。
         */
        fun closeAndUnbind(sendDisable: Boolean) {
            var notifyRemote: Messenger? = null
            var unbindNow: ServiceConnection? = null
            synchronized(lock) {
                if (closed) return
                if (sendDisable && connected) notifyRemote = remote
                if (bound) unbindNow = serviceConnection
                bound = false
                serviceConnection = null
                closed = true
                connected = false
                binding = false
                generation++
                cancelAllRunnablesLocked()
                clearRemoteLocked()
            }
            notifyRemote?.let { target ->
                try {
                    target.send(
                        Message.obtain(null, ZyNovaPluginApi.MSG_DISABLE)
                            .apply { data = Bundle() }
                    )
                } catch (t: Throwable) {
                    Logger.warning(TAG, "通知插件 ${plugin.packageName} 禁用失败", t)
                }
            }
            unbindNow?.let { unbindQuietly(it) }
        }

        private fun unbindQuietly(conn: ServiceConnection) {
            try {
                context.unbindService(conn)
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 ${plugin.packageName} 解绑异常", t)
            }
        }

        /** 配置性永久失败：记错误、移除连接、清注册，启用意愿保留。 */
        private fun failPermanently(gen: Long, current: DiscoveredPlugin) {
            var unbindNow: ServiceConnection? = null
            synchronized(lock) {
                if (closed || gen != generation) return
                binding = false
                connected = false
                generation++
                cancelAllRunnablesLocked()
                clearRemoteLocked()
                if (bound) unbindNow = serviceConnection
                bound = false
                serviceConnection = null
                closed = true
                permanentFailures[current.packageName] = identityKey(current)
                errors[current.packageName] =
                    unsupportedReason(context, current)
                        ?: context.getString(R.string.plugin_error_service_not_exported)
                if (connections[current.packageName] === this) {
                    connections.remove(current.packageName)
                }
            }
            updateDiscovered(current, current.packageName)
            val superseded = synchronized(lock) {
                connections[current.packageName] != null
            }
            if (!superseded) PluginRegistry.removePlugin(current.packageName)
            unbindNow?.let { unbindQuietly(it) }
            publishStatuses()
        }

        /** 每代次一个 ServiceConnection，回调自带代次，旧绑定回调不误伤新连接。 */
        private inner class PluginServiceConnection(
            private val gen: Long
        ) : ServiceConnection {

            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                if (service == null || name?.packageName != plugin.packageName) {
                    //空绑定 / 组件不符按断开处理，退避重连，不假装 LOADED
                    Logger.warning(TAG, "插件 ${plugin.packageName} 返回空绑定或组件不符")
                    onRemoteDied(gen, null, unbind = true, reason = "插件返回空绑定")
                    return
                }
                synchronized(lock) {
                    if (closed || gen != generation || !binding || connected) return
                }
                //连接成功后再复核一次当前安装身份，复核通过前不发
                //HELLO、不受理消息，堵住绑定期间换包的窗口
                scope.launch(Dispatchers.IO) { verifyConnected(gen, service) }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                Logger.warning(TAG, "插件进程断开，将自动重连：${plugin.packageName}")
                onRemoteDied(gen, null, unbind = false)
            }

            override fun onBindingDied(name: ComponentName?) {
                Logger.warning(TAG, "插件绑定已死亡，将自动重连：${plugin.packageName}")
                onRemoteDied(gen, null, unbind = true, reason = "插件绑定已死亡（进程被系统杀掉）")
            }

            override fun onNullBinding(name: ComponentName?) {
                Logger.warning(TAG, "插件返回空绑定，将自动重连：${plugin.packageName}")
                onRemoteDied(gen, null, unbind = true, reason = "插件返回空绑定")
            }
        }

        private fun verifyConnected(gen: Long, service: IBinder) {
            PluginFailureIsolation.runOrNull(
                onFailure = { t ->
                    Logger.error(
                        TAG, "插件连接复核异常，已退避：${plugin.packageName}", t
                    )
                    //binder 传 null：复核早期 remoteBinder 还没赋值，
                    //传 service 会被死亡通知的身份核对挡下不退避
                    onRemoteDied(
                        gen, null, unbind = true,
                        reason = "插件加载异常：${shortFailureReason(t)}"
                    )
                }
            ) { verifyConnectedInternal(gen, service) }
        }

        private fun verifyConnectedInternal(gen: Long, service: IBinder) {
            val current = PluginDiscovery.discoverOne(context, plugin.packageName)
            if (current == null) {
                terminateConnection(
                    this, current = null, revokeTrust = true,
                    clearIntent = false, error = null
                )
                return
            }
            if (!sameIdentity(plugin, current)) {
                when {
                    certChanged(plugin, current) -> terminateConnection(
                        this, current = current, revokeTrust = true,
                        clearIntent = false,
                        error = context.getString(
                            R.string.plugin_error_identity_changed
                        )
                    )
                    unsupportedReason(context, current) != null ->
                        failPermanently(gen, current)
                    else -> terminateConnection(
                        this, current = current, revokeTrust = false,
                        clearIntent = true,
                        error = context.getString(
                            R.string.plugin_error_identity_changed
                        )
                    )
                }
                return
            }
            if (!trustStore(context).isEnabled(current)) {
                terminateConnection(
                    this, current = current, revokeTrust = false,
                    clearIntent = false, error = null
                )
                return
            }
            var linkFailed = false
            synchronized(lock) {
                if (closed || gen != generation || !binding || connected) return
                plugin = current
                bindTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                bindTimeoutRunnable = null
                remote = Messenger(service)
                remoteBinder = service
                val recipient = IBinder.DeathRecipient { onRemoteDied(gen, service, false) }
                deathRecipient = recipient
                try {
                    service.linkToDeath(recipient, 0)
                } catch (t: Throwable) {
                    //Binder 已死：不置 connected，走断开退避
                    Logger.warning(TAG, "插件 ${plugin.packageName} 注册死亡回调失败", t)
                    linkFailed = true
                }
                if (linkFailed) {
                    binding = false
                    generation++
                    clearRemoteLocked()
                } else {
                    connected = true
                    binding = false
                    everConnected = true
                    connectedAtElapsed = SystemClock.elapsedRealtime()
                    errors.remove(plugin.packageName)
                    scheduleStableLocked(gen)
                }
            }
            if (linkFailed) {
                val unbindNow = synchronized(lock) { scheduleReconnectLocked() }
                unbindNow?.let { unbindQuietly(it) }
                publishStatuses()
                return
            }
            publishStatuses()
            sendHello(gen)
        }

        /** 稳定存活满 [STABLE_CONNECTED_MS] 才清连续失败计数。须持 [lock]。 */
        private fun scheduleStableLocked(gen: Long) {
            stableRunnable?.let { mainHandler.removeCallbacks(it) }
            val runnable = Runnable {
                synchronized(lock) {
                    if (!closed && gen == generation && connected) {
                        consecutiveFailures = 0
                    }
                }
            }
            stableRunnable = runnable
            mainHandler.postDelayed(runnable, STABLE_CONNECTED_MS)
        }

        /**
         * 插件进程死亡 / 断开（多为后台被系统或 OEM 杀掉）：
         * 不改用户启用意愿、不关开关、不撤销卡片与主题（保留最后
         * 注册内容防闪烁，重连后插件收到 HELLO 重新注册覆盖）；
         * 代次递增使旧宿主 Messenger 作废，按退避自动重连。
         * 幂等：旧代次 / 旧 Binder 的死亡通知不误杀新连接，
         * 重复通知不重复推高退避。
         */
        private fun onRemoteDied(
            gen: Long,
            binder: IBinder?,
            unbind: Boolean,
            reason: String = "插件进程断开或崩溃"
        ) {
            lastFailureReason = reason
            var unbindNow: ServiceConnection? = null
            var changed = false
            synchronized(lock) {
                if (closed || gen != generation) return
                if (binder != null && remoteBinder !== binder) return
                if (!connected && !binding) return
                val wasConnected = connected
                val stableLongEnough = wasConnected &&
                    SystemClock.elapsedRealtime() - connectedAtElapsed >=
                    STABLE_CONNECTED_MS
                connected = false
                binding = false
                generation++
                bindTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                bindTimeoutRunnable = null
                stableRunnable?.let { mainHandler.removeCallbacks(it) }
                stableRunnable = null
                clearRemoteLocked()
                if (unbind) {
                    if (bound) unbindNow = serviceConnection
                    bound = false
                    serviceConnection = null
                }
                if (stableLongEnough) consecutiveFailures = 0
                val fusedUnbind = scheduleReconnectLocked()
                if (unbindNow == null) unbindNow = fusedUnbind
                changed = true
            }
            if (!changed) return
            unbindNow?.let { unbindQuietly(it) }
            publishStatuses()
        }

        /** 打招呼并把宿主 Messenger 交给插件（replyTo），附按能力裁剪的状态。 */
        private fun sendHello(gen: Long) {
            if (ZyNovaPluginApi.CAPABILITY_STATE in plugin.capabilities) {
                scope.launch(Dispatchers.IO) {
                    sendMessage(
                        ZyNovaPluginApi.MSG_HOST_HELLO,
                        stateBundle(plugin, recentWorldNames()),
                        withReplyTo = true,
                        gen = gen
                    )
                }
            } else {
                sendMessage(
                    ZyNovaPluginApi.MSG_HOST_HELLO,
                    stateBundle(plugin, emptyList()),
                    withReplyTo = true,
                    gen = gen
                )
            }
            //首界面能力：声明了 home_layout（或别名 home）就请求布局。
            //宿主不阻塞等待回复，超时/不回保持上次好布局或默认首界面，
            //插件也可不等请求、主动发 MSG_REGISTER_HOME_LAYOUT。
            homeLayoutFailures = 0
            if (ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT in plugin.capabilities) {
                requestHomeLayout(gen)
            }
            //Python 高级模式：运行时插件连上且用户脚本已启用就跑一次。
            //脚本在运行时插件自己的进程执行，宿主只收布局 JSON。
            if (ZyNovaPluginApi.CAPABILITY_PYTHON_HOME in plugin.capabilities) {
                PythonHomeStore.init(context)
                PythonHomeStore.setRuntimeConnected(true)
                if (PythonHomeStore.state.value.enabled) {
                    requestPythonRun(gen)
                }
            }
        }

        /**
         * 向插件请求一次首界面 shell+layout（不阻塞，迟到回复可生效）。
         * 声明了 state 能力的插件附带 ctx_json 非敏感数据
         * （实例/最近/收藏/问候/版本，供 JSON 动态生成或插件内嵌
         * Python 的 build(ctx) 使用）；未声明 state 只给 request_id。
         */
        fun requestHomeLayout(gen: Long? = null) {
            if (ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT !in plugin.capabilities) return
            val requestId = SystemClock.elapsedRealtime().toString()
            if (ZyNovaPluginApi.CAPABILITY_STATE in plugin.capabilities) {
                scope.launch(Dispatchers.IO) {
                    sendMessage(
                        ZyNovaPluginApi.MSG_REQUEST_HOME_LAYOUT,
                        Bundle().apply {
                            putString(ZyNovaPluginApi.KEY_REQUEST_ID, requestId)
                            putString(
                                ZyNovaPluginApi.KEY_CTX_JSON, buildHomeCtxJson()
                            )
                        },
                        gen = gen
                    )
                }
            } else {
                sendMessage(
                    ZyNovaPluginApi.MSG_REQUEST_HOME_LAYOUT,
                    Bundle().apply {
                        putString(ZyNovaPluginApi.KEY_REQUEST_ID, requestId)
                    },
                    gen = gen
                )
            }
        }

        /** 把本地预览 home.py + 非敏感 ctx 发给 Python 运行时插件执行。 */
        fun requestPythonRun(gen: Long? = null) {
            PythonHomeStore.init(context)
            val state = PythonHomeStore.state.value
            if (!state.enabled) return
            val requestedAt = SystemClock.elapsedRealtime()
            synchronized(lock) { pythonRunRequestedAt = requestedAt }
            scope.launch(Dispatchers.IO) {
                val ctxJson = buildHomeCtxJson()
                sendMessage(
                    ZyNovaPluginApi.MSG_PYTHON_HOME_RUN,
                    Bundle().apply {
                        putString(ZyNovaPluginApi.KEY_SCRIPT, state.script)
                        putString(ZyNovaPluginApi.KEY_CTX_JSON, ctxJson)
                        putString(
                            ZyNovaPluginApi.KEY_STORE_JSON,
                            PythonHomeStore.readStoreJson(context)
                        )
                        putBoolean(
                            ZyNovaPluginApi.KEY_ALLOW_NETWORK, state.allowNetwork
                        )
                        putString(
                            ZyNovaPluginApi.KEY_REQUEST_ID, requestedAt.toString()
                        )
                    },
                    gen = gen
                )
            }
            //超时看门狗：5 秒没回结果视为死循环/崩溃，回退默认首界面
            mainHandler.postDelayed({
                val timedOut = synchronized(lock) {
                    pythonRunRequestedAt == requestedAt &&
                        pythonRunAnsweredAt < requestedAt
                }
                if (timedOut && PythonHomeStore.state.value.enabled) {
                    //保持上次好布局（没有则默认首界面），不因一次超时闪回
                    PythonHomeStore.setLastError(
                        "home.py 运行超时（5 秒没回结果），可能死循环或运行时崩溃，" +
                            "已保持上次好布局（没有则默认首界面）。检查脚本后重新启用。"
                    )
                    Logger.warning(TAG, "Python 主页脚本运行超时：${plugin.packageName}")
                }
            }, PYTHON_RUN_TIMEOUT_MS)
        }

        /** ctx 数据：只给非敏感字段，令牌/密钥/账号标识永不进入。 */
        private suspend fun buildHomeCtxJson(): String {
            val instances = runCatching { HomeDataProvider.instances() }
                .getOrDefault(emptyList())
            val recent = runCatching {
                HomeDataProvider.allWorlds()
                    .sortedByDescending { it.lastPlayedMillis }.take(12)
            }.getOrDefault(emptyList())
            val favorites = runCatching { FavoriteStore.list() }
                .getOrDefault(emptyList())
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val greeting = when (hour) {
                in 5..10 -> "早上好"
                in 11..13 -> "中午好"
                in 14..18 -> "下午好"
                else -> "晚上好"
            }
            return JSONObject().apply {
                put("version", BuildConfig.VERSION_NAME)
                put("greeting", greeting)
                put("instances", JSONArray().apply {
                    instances.forEach { item ->
                        put(JSONObject().apply {
                            put("id", item.instance.getVersionName())
                            put("name", item.instance.getVersionName())
                            put("version", item.minecraftVersion)
                            put("loader", item.loaderName ?: "")
                            put(
                                "last_played",
                                item.worlds.maxOfOrNull { it.lastPlayedMillis } ?: 0L
                            )
                        })
                    }
                })
                put("recent", JSONArray().apply {
                    recent.forEach { world ->
                        put(JSONObject().apply {
                            put("name", world.name)
                            put("instance", world.instance.getVersionName())
                            put("last_played", world.lastPlayedMillis)
                        })
                    }
                })
                put("favorites", JSONArray().apply {
                    favorites.take(50).forEach { entry ->
                        put(JSONObject().apply {
                            put("name", entry.name)
                            put("type", entry.type.name.lowercase())
                            put("source", entry.source)
                        })
                    }
                })
                //首版不提供实时下载状态，如实给 active=false，不编进度
                put("download", JSONObject().apply {
                    put("active", false)
                    put("progress", 0)
                })
            }.toString()
        }

        fun sendMessage(
            what: Int,
            data: Bundle,
            withReplyTo: Boolean = false,
            gen: Long? = null
        ) {
            var target: Messenger? = null
            var replyMessenger: Messenger? = null
            var targetBinder: IBinder? = null
            var targetGen = 0L
            synchronized(lock) {
                if (closed || !connected) return
                if (gen != null && gen != generation) return
                target = remote
                targetBinder = remoteBinder
                replyMessenger = hostMessenger
                targetGen = generation
            }
            val messenger = target ?: return
            try {
                val message = Message.obtain(null, what).apply {
                    this.data = data
                    if (withReplyTo) replyTo = replyMessenger
                }
                messenger.send(message)
            } catch (t: Throwable) {
                Logger.warning(TAG, "向插件 ${plugin.packageName} 发送消息失败 what=$what", t)
                //远端已死但死亡回调还没到：主动走断开重连，别一直假装连着
                onRemoteDied(targetGen, targetBinder, unbind = false)
            }
        }

        /**
         * 宿主侧 Messenger 的底层 Binder（兼容 Messenger 协议）：
         * 在 Binder 入口就能拿到调用方 UID 并限流，消息还没进
         * 主线程队列就完成来源校验与洪泛丢弃。插件把 replyTo
         * 转交第三方时 UID 不属于插件包，直接丢弃；断开 / 重连
         * 后代次变化，旧 Messenger 同样作废。
         */
        private inner class HostMessengerBinder(
            private val gen: Long
        ) : Binder() {
            override fun onTransact(
                code: Int,
                data: Parcel,
                reply: Parcel?,
                flags: Int
            ): Boolean {
                if (code != IMESSENGER_SEND_TRANSACTION) {
                    return super.onTransact(code, data, reply, flags)
                }
                val callingUid = Binder.getCallingUid()
                return try {
                    data.enforceInterface(IMESSENGER_DESCRIPTOR)
                    val message = readMessageParcel(data)
                    if (message != null) dispatchFromPlugin(gen, callingUid, message)
                    true
                } catch (t: Throwable) {
                    Logger.warning(TAG, "插件 ${plugin.packageName} 消息解析失败，已丢弃", t)
                    true
                }
            }
        }

        /**
         * 解析 IMessenger.send 的参数。AIDL 生成代码在 Parcelable 前
         * 写存在标志（1/0）；做容错：首个 int 不是 0/1 时视为
         * Message 本体（what 值）并回退重读，两种格式都能解。
         */
        private fun readMessageParcel(data: Parcel): Message? {
            val start = data.dataPosition()
            val first = data.readInt()
            if (first == 0) return null
            if (first != 1) data.setDataPosition(start)
            return Message.CREATOR.createFromParcel(data)
        }

        /** Binder 入口分发：代次 / connected / UID / 限流 / 有界队列，全过才进主线程。 */
        private fun dispatchFromPlugin(gen: Long, callingUid: Int, message: Message) {
            synchronized(lock) {
                if (closed || gen != generation || !connected) {
                    message.recycle()
                    return
                }
            }
            if (callingUid != authorizedUid) {
                val packages = runCatching {
                    context.packageManager.getPackagesForUid(callingUid)?.toList()
                }.getOrNull()
                if (packages == null || plugin.packageName !in packages) {
                    Logger.warning(
                        TAG,
                        "丢弃冒充插件 ${plugin.packageName} 的消息（调用方 UID $callingUid 不属于该包）"
                    )
                    message.recycle()
                    return
                }
                synchronized(lock) {
                    if (closed || gen != generation || !connected) {
                        message.recycle()
                        return
                    }
                    //钉住本代次的插件 UID：同包名换签名重装的新进程
                    //UID 不同，拿旧 Messenger 也发不进来
                    authorizedUid = callingUid
                }
            }
            if (!tryAcquireMessageSlot()) {
                message.recycle()
                return
            }
            if (pendingMessages.incrementAndGet() > MAX_PENDING_MESSAGES) {
                pendingMessages.decrementAndGet()
                message.recycle()
                return
            }
            val posted = mainHandler.post {
                pendingMessages.decrementAndGet()
                try {
                    handlePluginMessage(gen, message)
                } finally {
                    message.recycle()
                }
            }
            if (!posted) {
                pendingMessages.decrementAndGet()
                message.recycle()
            }
        }

        /** 每插件 + 全局滑动窗口限流，在 Binder 入口计数，洪泛不进主线程队列。 */
        private fun tryAcquireMessageSlot(): Boolean {
            synchronized(rateLock) {
                val now = SystemClock.elapsedRealtime()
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
                                "${MESSAGE_WINDOW_MS / 1000} 秒内超过 " +
                                "$MESSAGE_MAX_PER_WINDOW 条），超限消息已在入口丢弃"
                        )
                    }
                    return false
                }
                if (!tryAcquireGlobalMessageSlot()) return false
                messageTimestamps.addLast(now)
                rateLimitLogged = false
                return true
            }
        }

        private fun hasCapability(capability: String): Boolean {
            if (capability in plugin.capabilities) return true
            if (!capabilityDeniedLogged) {
                capabilityDeniedLogged = true
                Logger.warning(
                    TAG,
                    "插件 ${plugin.packageName} 未声明能力 $capability，相关消息已丢弃"
                )
            }
            return false
        }

        private fun handlePluginMessage(gen: Long, message: Message) {
            synchronized(lock) {
                if (closed || gen != generation || !connected) return
            }
            val data = try {
                message.data ?: Bundle()
            } catch (t: Throwable) {
                Logger.warning(TAG, "插件 ${plugin.packageName} 消息 Bundle 解析失败", t)
                return
            }
            try {
                when (message.what) {
                    ZyNovaPluginApi.MSG_REGISTER_CARD -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_HOME_CARD)) return
                        val cardId = data.getString(ZyNovaPluginApi.KEY_CARD_ID)
                            ?.takeIf { CARD_ID_REGEX.matches(it) } ?: return
                        val title = PluginText.sanitize(
                            data.getString(ZyNovaPluginApi.KEY_TITLE),
                            MAX_TITLE_LENGTH
                        ).takeIf { it.isNotEmpty() } ?: return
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
                                subtitle = PluginText.sanitize(
                                    data.getString(ZyNovaPluginApi.KEY_SUBTITLE),
                                    MAX_SUBTITLE_LENGTH
                                ).takeIf { it.isNotEmpty() },
                                accentColorArgb = data.validColorOrNull(
                                    ZyNovaPluginApi.KEY_ACCENT_ARGB
                                )
                            )
                        )
                    }
                    ZyNovaPluginApi.MSG_UNREGISTER_CARD -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_HOME_CARD)) return
                        data.getString(ZyNovaPluginApi.KEY_CARD_ID)
                            ?.takeIf { CARD_ID_REGEX.matches(it) }
                            ?.let { cardId ->
                                PluginRegistry.unregisterCard(plugin.packageName, cardId)
                            }
                    }
                    ZyNovaPluginApi.MSG_REGISTER_THEME -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_THEME)) return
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
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_THEME)) return
                        PluginRegistry.clearTheme(plugin.packageName)
                    }
                    ZyNovaPluginApi.MSG_SUBSCRIBE_EVENTS -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_EVENTS)) {
                            subscribedEvents = emptySet()
                            return
                        }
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
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_STATE)) {
                            //未声明 state：只回 api_version，状态字段一律不给
                            sendMessage(
                                ZyNovaPluginApi.MSG_STATE,
                                stateBundle(plugin, emptyList()),
                                gen = gen
                            )
                            return
                        }
                        requestState(gen)
                    }
                    ZyNovaPluginApi.MSG_REQUEST_ACTION ->
                        handleActionRequest(gen, data)
                    ZyNovaPluginApi.MSG_REGISTER_HOME_LAYOUT -> {
                        //编程模式：插件代码动态生成布局 JSON，宿主校验后渲染。
                        //布局只是数据，代码不进宿主进程；坏布局拒绝并回人话原因，
                        //主页保持原样。未声明 home_layout 能力直接丢弃并回执。
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT)) {
                            sendMessage(
                                ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                                    putString(
                                        ZyNovaPluginApi.KEY_ACTION,
                                        "register_home_layout"
                                    )
                                    putBoolean(ZyNovaPluginApi.KEY_OK, false)
                                    putString(
                                        ZyNovaPluginApi.KEY_MESSAGE,
                                        "未声明 home_layout 能力，布局已拒绝。" +
                                            "请在 manifest CAPABILITIES 里加上 home_layout。"
                                    )
                                }, gen = gen
                            )
                            return
                        }
                        if (homeLayoutFailures >= 3) {
                            sendMessage(
                                ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                                    putString(
                                        ZyNovaPluginApi.KEY_ACTION,
                                        "register_home_layout"
                                    )
                                    putBoolean(ZyNovaPluginApi.KEY_OK, false)
                                    putString(
                                        ZyNovaPluginApi.KEY_MESSAGE,
                                        "首界面布局连续 3 次校验失败，已熔断后续更新，" +
                                            "保持上次好布局（没有则默认首界面）。" +
                                            "请更新或禁用该插件后重新启用。"
                                    )
                                }, gen = gen
                            )
                            return
                        }
                        val json = data.getString(ZyNovaPluginApi.KEY_LAYOUT_JSON)
                        val result = runCatching {
                            require(!json.isNullOrBlank()) { "layout_json 是空的。" }
                            require(
                                json.toByteArray(Charsets.UTF_8).size <=
                                    HomeDsl.MAX_BYTES
                            ) { "布局太大了（上限 ${HomeDsl.MAX_BYTES / 1024}KB）。" }
                            HomeDsl.parse(json)
                        }
                        result.onSuccess { layout ->
                            homeLayoutFailures = 0
                            HomeDslStore.setPluginLayout(
                                plugin.packageName, plugin.label, json!!
                            )
                            sendMessage(
                                ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                                    putString(
                                        ZyNovaPluginApi.KEY_ACTION,
                                        "register_home_layout"
                                    )
                                    putBoolean(ZyNovaPluginApi.KEY_OK, true)
                                    putString(
                                        ZyNovaPluginApi.KEY_MESSAGE,
                                        (listOf("布局「${layout.name}」已生效。") +
                                            layout.warnings).joinToString(" ")
                                    )
                                }, gen = gen
                            )
                        }.onFailure { e ->
                            homeLayoutFailures++
                            Logger.warning(
                                TAG,
                                "插件 ${plugin.packageName} 首界面布局校验失败" +
                                    "（连续 $homeLayoutFailures 次）：${e.message}"
                            )
                            sendMessage(
                                ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                                    putString(
                                        ZyNovaPluginApi.KEY_ACTION,
                                        "register_home_layout"
                                    )
                                    putBoolean(ZyNovaPluginApi.KEY_OK, false)
                                    putString(
                                        ZyNovaPluginApi.KEY_MESSAGE,
                                        (e.message ?: "布局校验失败。") +
                                            "已保持上次好布局（没有则默认首界面）。" +
                                            if (homeLayoutFailures >= 3) {
                                                "连续失败已熔断，请更新或禁用该插件后重新启用。"
                                            } else ""
                                    )
                                }, gen = gen
                            )
                        }
                    }
                    ZyNovaPluginApi.MSG_CLEAR_HOME_LAYOUT -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_HOME_LAYOUT)) return
                        HomeDslStore.clearPluginLayout(plugin.packageName)
                    }
                    ZyNovaPluginApi.MSG_PYTHON_HOME_RESULT -> {
                        if (!hasCapability(
                                ZyNovaPluginApi.CAPABILITY_PYTHON_HOME
                            )
                        ) return
                        synchronized(lock) {
                            pythonRunAnsweredAt = SystemClock.elapsedRealtime()
                        }
                        val error = data.getString(ZyNovaPluginApi.KEY_ERROR)
                        if (!error.isNullOrBlank()) {
                            //脚本报错/崩溃：保持上次好布局，人话报错带行号
                            homeLayoutFailures++
                            val line = data.getInt(
                                ZyNovaPluginApi.KEY_ERROR_LINE, 0
                            )
                            PythonHomeStore.setLastError(
                                if (line > 0) {
                                    "home.py 第 $line 行出错：$error" +
                                        "已保持上次好布局（没有则默认首界面），改好后重新启用。"
                                } else {
                                    "home.py 运行出错：$error" +
                                        "已保持上次好布局（没有则默认首界面），改好后重新启用。"
                                }
                            )
                            return
                        }
                        data.getString(ZyNovaPluginApi.KEY_STORE_JSON)
                            ?.takeIf { it.isNotBlank() }
                            ?.let { PythonHomeStore.writeStoreJson(context, it) }
                        val layoutJson =
                            data.getString(ZyNovaPluginApi.KEY_LAYOUT_JSON)
                        if (!layoutJson.isNullOrBlank()) {
                            val parsed = runCatching { HomeDsl.parse(layoutJson) }
                            parsed.onSuccess {
                                homeLayoutFailures = 0
                                HomeDslStore.setPluginLayout(
                                    plugin.packageName, plugin.label, layoutJson
                                )
                                PythonHomeStore.setLastError(
                                    it.warnings.joinToString(" ")
                                        .ifBlank { null }
                                )
                            }.onFailure { e ->
                                homeLayoutFailures++
                                PythonHomeStore.setLastError(
                                    "home.py 生成的布局没通过校验：${e.message}" +
                                        "已保持上次好布局（没有则默认首界面）。" +
                                        if (homeLayoutFailures >= 3) {
                                            "连续失败已熔断，请改好脚本后重新启用。"
                                        } else ""
                                )
                            }
                        }
                        //Python 全开放扩展声明：逐项能力门控+校验注册
                        data.getString(ZyNovaPluginApi.KEY_EXTENSIONS_JSON)
                            ?.takeIf { it.isNotBlank() }
                            ?.let { applyPythonExtensions(it) }
                        //脚本请求的宿主动作：白名单 + 原有代办节流/能力门控
                        val actionsJson =
                            data.getString(ZyNovaPluginApi.KEY_ACTIONS_JSON)
                        if (!actionsJson.isNullOrBlank()) {
                            runCatching { JSONArray(actionsJson) }
                                .getOrNull()?.let { actions ->
                                    for (i in 0 until minOf(actions.length(), 8)) {
                                        val item = actions.optJSONObject(i)
                                            ?: continue
                                        val action = item.optString("action")
                                        if (action == "toast") {
                                            val text = PluginText.sanitize(
                                                item.optString("text"), 120
                                            )
                                            if (text.isNotEmpty()) {
                                                Toast.makeText(
                                                    context, text, Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        } else if (action == "refresh") {
                                            requestPythonRun(gen)
                                        } else {
                                            handleActionRequest(
                                                gen, Bundle().apply {
                                                    putString(
                                                        ZyNovaPluginApi.KEY_ACTION,
                                                        action
                                                    )
                                                    item.optString("instance")
                                                        .ifBlank { null }?.let {
                                                            putString(
                                                                ZyNovaPluginApi.KEY_INSTANCE,
                                                                it
                                                            )
                                                        }
                                                    item.optString("target")
                                                        .ifBlank { null }?.let {
                                                            putString(
                                                                ZyNovaPluginApi.KEY_TARGET,
                                                                it
                                                            )
                                                        }
                                                }
                                            )
                                        }
                                    }
                                }
                        }
                    }
                    ZyNovaPluginApi.MSG_REGISTER_SURFACE -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_UI_SURFACES)) return
                        val surface = data.getString(ZyNovaPluginApi.KEY_SURFACE)
                        val json = data.getString(ZyNovaPluginApi.KEY_LAYOUT_JSON)
                        val ok = PluginExtensionValidation.validSurface(surface) &&
                            !json.isNullOrBlank() &&
                            json.toByteArray(Charsets.UTF_8).size <= HomeDsl.MAX_BYTES &&
                            runCatching { HomeDsl.parse(json) }.isSuccess &&
                            PluginExtensions.registerSurface(
                                PluginSurfaceContribution(
                                    plugin.packageName, plugin.label,
                                    surface!!, json!!
                                )
                            )
                        sendExtensionResult(gen, "register_surface", ok)
                    }
                    ZyNovaPluginApi.MSG_CLEAR_SURFACE -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_UI_SURFACES)) return
                        data.getString(ZyNovaPluginApi.KEY_SURFACE)?.let {
                            PluginExtensions.clearSurface(plugin.packageName, it)
                        }
                    }
                    ZyNovaPluginApi.MSG_REGISTER_ENGINE -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_ENGINE)) return
                        val engineId = data.getString(ZyNovaPluginApi.KEY_ENGINE_ID)
                        val title = PluginText.sanitize(
                            data.getString(ZyNovaPluginApi.KEY_TITLE), MAX_TITLE_LENGTH
                        )
                        val ok = PluginExtensionValidation.validId(engineId) &&
                            title.isNotEmpty() &&
                            PluginExtensions.registerEngine(
                                PluginEngineContribution(
                                    plugin.packageName, plugin.label, engineId!!, title,
                                    PluginText.sanitize(
                                        data.getString(ZyNovaPluginApi.KEY_SUBTITLE),
                                        MAX_SUBTITLE_LENGTH
                                    ).takeIf { it.isNotEmpty() },
                                    PluginText.sanitize(
                                        data.getString(ZyNovaPluginApi.KEY_VERSION_SUPPORT),
                                        MAX_SUBTITLE_LENGTH
                                    ).takeIf { it.isNotEmpty() }
                                )
                            )
                        sendExtensionResult(gen, "register_engine", ok)
                    }
                    ZyNovaPluginApi.MSG_UNREGISTER_ENGINE -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_ENGINE)) return
                        data.getString(ZyNovaPluginApi.KEY_ENGINE_ID)?.let {
                            PluginExtensions.unregisterEngine(plugin.packageName, it)
                        }
                    }
                    ZyNovaPluginApi.MSG_REGISTER_DOWNLOAD_RULE -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_DOWNLOAD_HOOKS)) return
                        val prefix = data.getString(ZyNovaPluginApi.KEY_URL_PREFIX)
                        val mirror = data.getString(ZyNovaPluginApi.KEY_MIRROR_PREFIX)
                        val ok = PluginExtensionValidation
                            .validDownloadRule(prefix, mirror) &&
                            PluginExtensions.registerDownloadRule(
                                PluginDownloadRule(plugin.packageName, prefix!!, mirror!!)
                            )
                        sendExtensionResult(gen, "register_download_rule", ok)
                    }
                    ZyNovaPluginApi.MSG_CLEAR_DOWNLOAD_RULES -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_DOWNLOAD_HOOKS)) return
                        PluginExtensions.clearDownloadRules(plugin.packageName)
                    }
                    ZyNovaPluginApi.MSG_REGISTER_LAUNCH_HOOK -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_LAUNCH_HOOKS)) return
                        val argsJson =
                            data.getString(ZyNovaPluginApi.KEY_JVM_ARGS_JSON)
                        val args = runCatching {
                            val array = JSONArray(argsJson.orEmpty())
                            (0 until minOf(array.length(), 64)).map {
                                array.optString(it)
                            }
                        }.getOrDefault(emptyList())
                        PluginExtensions.registerLaunchHook(plugin.packageName, args)
                        sendExtensionResult(
                            gen, "register_launch_hook",
                            PluginExtensionValidation.sanitizeJvmArgs(args).isNotEmpty()
                        )
                    }
                    ZyNovaPluginApi.MSG_CLEAR_LAUNCH_HOOK -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_LAUNCH_HOOKS)) return
                        PluginExtensions.clearLaunchHook(plugin.packageName)
                    }
                    ZyNovaPluginApi.MSG_REGISTER_SETTINGS_ENTRY,
                    ZyNovaPluginApi.MSG_REGISTER_NAV_ENTRY -> {
                        val isSettings =
                            message.what == ZyNovaPluginApi.MSG_REGISTER_SETTINGS_ENTRY
                        val capability = if (isSettings) {
                            ZyNovaPluginApi.CAPABILITY_SETTINGS_ENTRIES
                        } else {
                            ZyNovaPluginApi.CAPABILITY_NAV_ENTRIES
                        }
                        if (!hasCapability(capability)) return
                        val entryId = data.getString(ZyNovaPluginApi.KEY_ENTRY_ID)
                        val title = PluginText.sanitize(
                            data.getString(ZyNovaPluginApi.KEY_TITLE), MAX_TITLE_LENGTH
                        )
                        val surface = data.getString(ZyNovaPluginApi.KEY_SURFACE)
                        val ok = PluginExtensionValidation.validId(entryId) &&
                            title.isNotEmpty() &&
                            (surface == null ||
                                PluginExtensionValidation.validSurface(surface)) &&
                            PluginExtensions.registerEntry(
                                PluginEntryContribution(
                                    plugin.packageName, plugin.label, entryId!!, title,
                                    PluginText.sanitize(
                                        data.getString(ZyNovaPluginApi.KEY_SUBTITLE),
                                        MAX_SUBTITLE_LENGTH
                                    ).takeIf { it.isNotEmpty() },
                                    surface,
                                    if (isSettings) "settings" else "nav"
                                )
                            )
                        sendExtensionResult(gen, "register_entry", ok)
                    }
                    ZyNovaPluginApi.MSG_UNREGISTER_ENTRY -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_SETTINGS_ENTRIES) &&
                            !hasCapability(ZyNovaPluginApi.CAPABILITY_NAV_ENTRIES)
                        ) return
                        data.getString(ZyNovaPluginApi.KEY_ENTRY_ID)?.let {
                            PluginExtensions.unregisterEntry(plugin.packageName, it)
                        }
                    }
                    ZyNovaPluginApi.MSG_REGISTER_DOMAIN_EXTENSION -> {
                        val kind = data.getString(ZyNovaPluginApi.KEY_KIND)
                        val capability = when (kind) {
                            "file_browser" ->
                                ZyNovaPluginApi.CAPABILITY_FILE_MANAGER
                            "account_type" ->
                                ZyNovaPluginApi.CAPABILITY_ACCOUNT_TYPES
                            "renderer_backend" ->
                                ZyNovaPluginApi.CAPABILITY_RENDERER_BACKENDS
                            "network_rule" ->
                                ZyNovaPluginApi.CAPABILITY_NETWORK_HOOKS
                            "version_hook" ->
                                ZyNovaPluginApi.CAPABILITY_VERSION_HOOKS
                            "storage_provider" ->
                                ZyNovaPluginApi.CAPABILITY_STORAGE_ACCESS
                            "system_service" ->
                                ZyNovaPluginApi.CAPABILITY_SYSTEM
                            "core_module" ->
                                ZyNovaPluginApi.CAPABILITY_CORE_MODULES
                            else -> null
                        }
                        if (capability == null || !hasCapability(capability)) {
                            sendExtensionResult(gen, "register_domain_extension", false)
                            return
                        }
                        val entryId = data.getString(ZyNovaPluginApi.KEY_ENTRY_ID)
                        val title = PluginText.sanitize(
                            data.getString(ZyNovaPluginApi.KEY_TITLE), MAX_TITLE_LENGTH
                        )
                        //账户类型扩展只注册入口，target 含密钥字样直接拒绝
                        val target = data.getString(ZyNovaPluginApi.KEY_TARGET)
                        val targetOk = target == null ||
                            (target.length <= 256 && !PluginText.hasUnsafe(target) &&
                                listOf("token", "secret", "password", "api_key")
                                    .none { it in target.lowercase() })
                        val ok = PluginExtensionValidation.validId(entryId) &&
                            title.isNotEmpty() && targetOk &&
                            PluginExtensions.registerDomainExtension(
                                PluginDomainExtension(
                                    plugin.packageName, plugin.label, kind!!,
                                    entryId!!, title,
                                    PluginText.sanitize(
                                        data.getString(ZyNovaPluginApi.KEY_SUBTITLE),
                                        MAX_SUBTITLE_LENGTH
                                    ).takeIf { it.isNotEmpty() },
                                    target
                                )
                            )
                        sendExtensionResult(gen, "register_domain_extension", ok)
                    }
                    ZyNovaPluginApi.MSG_UNREGISTER_DOMAIN_EXTENSION -> {
                        val kind = data.getString(ZyNovaPluginApi.KEY_KIND)
                        val entryId = data.getString(ZyNovaPluginApi.KEY_ENTRY_ID)
                        if (kind != null && entryId != null) {
                            PluginExtensions.unregisterDomainExtension(
                                plugin.packageName, kind, entryId
                            )
                        }
                    }
                    ZyNovaPluginApi.MSG_LOG -> {
                        if (!hasCapability(ZyNovaPluginApi.CAPABILITY_LOG)) return
                        val tag = PluginText.sanitize(
                            data.getString(ZyNovaPluginApi.KEY_TAG),
                            MAX_LOG_TAG_LENGTH
                        )
                        val text = PluginText.sanitize(
                            data.getString(ZyNovaPluginApi.KEY_MESSAGE),
                            MAX_LOG_MESSAGE_LENGTH
                        )
                        if (text.isNotEmpty()) {
                            Logger.info("Plugin:${plugin.packageName}:$tag", text)
                        }
                    }
                    else -> {
                        if (!unknownMessageLogged) {
                            unknownMessageLogged = true
                            Logger.warning(
                                TAG,
                                "插件 ${plugin.packageName} 发来未知消息 " +
                                    "what=${message.what}，已忽略"
                            )
                        }
                    }
                }
            } catch (t: Throwable) {
                Logger.warning(TAG, "处理插件 ${plugin.packageName} 消息异常 what=${message.what}", t)
            }
        }

        /** 状态查询节流合并：处理中 / 间隔内的重复查询只保留一次待办。 */
        private fun requestState(gen: Long) {
            val now = SystemClock.elapsedRealtime()
            synchronized(lock) {
                if (closed || gen != generation || !connected) return
                if (stateInFlight) {
                    statePending = true
                    return
                }
                if (now - lastStateAtElapsed < STATE_MIN_INTERVAL_MS) {
                    if (!statePending) {
                        statePending = true
                        val delay = STATE_MIN_INTERVAL_MS - (now - lastStateAtElapsed)
                        mainHandler.postDelayed({
                            val shouldRun = synchronized(lock) {
                                val pending = statePending
                                statePending = false
                                pending
                            }
                            if (shouldRun) requestState(gen)
                        }, delay)
                    }
                    return
                }
                stateInFlight = true
                lastStateAtElapsed = now
            }
            scope.launch(Dispatchers.IO) {
                try {
                    sendMessage(
                        ZyNovaPluginApi.MSG_STATE,
                        stateBundle(plugin, recentWorldNames()),
                        gen = gen
                    )
                } finally {
                    val rerun = synchronized(lock) {
                        stateInFlight = false
                        val pending = statePending
                        statePending = false
                        pending && !closed && gen == generation && connected
                    }
                    if (rerun) {
                        mainHandler.postDelayed(
                            { requestState(gen) },
                            STATE_MIN_INTERVAL_MS
                        )
                    }
                }
            }
        }

        /** Python extensions 解析：每段都要对应能力，校验同自研接口。 */
        private fun applyPythonExtensions(json: String) {
            if (!hasCapability(ZyNovaPluginApi.CAPABILITY_PYTHON_EXTENSIONS)) return
            val root = runCatching { JSONObject(json) }.getOrNull() ?: return
            if (hasCapability(ZyNovaPluginApi.CAPABILITY_UI_SURFACES)) {
                root.optJSONObject("surfaces")?.let { surfaces ->
                    val names = surfaces.keys()
                    while (names.hasNext()) {
                        val surface = names.next()
                        val layout = surfaces.optJSONObject(surface)?.toString()
                        if (PluginExtensionValidation.validSurface(surface) &&
                            !layout.isNullOrBlank() &&
                            layout.toByteArray(Charsets.UTF_8).size <=
                                HomeDsl.MAX_BYTES &&
                            runCatching { HomeDsl.parse(layout) }.isSuccess
                        ) {
                            PluginExtensions.registerSurface(
                                PluginSurfaceContribution(
                                    plugin.packageName, plugin.label,
                                    surface, layout
                                )
                            )
                        }
                    }
                }
            }
            if (hasCapability(ZyNovaPluginApi.CAPABILITY_ENGINE)) {
                root.optJSONArray("engines")?.let { engines ->
                    for (i in 0 until minOf(engines.length(), 4)) {
                        val item = engines.optJSONObject(i) ?: continue
                        val id = item.optString("id")
                        val title = PluginText.sanitize(
                            item.optString("title"), MAX_TITLE_LENGTH
                        )
                        if (PluginExtensionValidation.validId(id) &&
                            title.isNotEmpty()
                        ) {
                            PluginExtensions.registerEngine(
                                PluginEngineContribution(
                                    plugin.packageName, plugin.label, id, title,
                                    PluginText.sanitize(
                                        item.optString("subtitle"),
                                        MAX_SUBTITLE_LENGTH
                                    ).takeIf { it.isNotEmpty() },
                                    PluginText.sanitize(
                                        item.optString("version_support"),
                                        MAX_SUBTITLE_LENGTH
                                    ).takeIf { it.isNotEmpty() }
                                )
                            )
                        }
                    }
                }
            }
            if (hasCapability(ZyNovaPluginApi.CAPABILITY_DOWNLOAD_HOOKS)) {
                root.optJSONArray("download_rules")?.let { rules ->
                    for (i in 0 until minOf(rules.length(), 16)) {
                        val item = rules.optJSONObject(i) ?: continue
                        val prefix = item.optString("url_prefix")
                        val mirror = item.optString("mirror_prefix")
                        if (PluginExtensionValidation
                                .validDownloadRule(prefix, mirror)
                        ) {
                            PluginExtensions.registerDownloadRule(
                                PluginDownloadRule(
                                    plugin.packageName, prefix, mirror
                                )
                            )
                        }
                    }
                }
            }
            if (hasCapability(ZyNovaPluginApi.CAPABILITY_LAUNCH_HOOKS)) {
                root.optJSONArray("launch_args")?.let { args ->
                    PluginExtensions.registerLaunchHook(
                        plugin.packageName,
                        (0 until minOf(args.length(), 64)).map {
                            args.optString(it)
                        }
                    )
                }
            }
            root.optJSONArray("entries")?.let { entries ->
                for (i in 0 until minOf(entries.length(), 16)) {
                    val item = entries.optJSONObject(i) ?: continue
                    val kind = item.optString("kind")
                    val capability = if (kind == "settings") {
                        ZyNovaPluginApi.CAPABILITY_SETTINGS_ENTRIES
                    } else {
                        ZyNovaPluginApi.CAPABILITY_NAV_ENTRIES
                    }
                    if (!hasCapability(capability)) continue
                    val id = item.optString("id")
                    val title = PluginText.sanitize(
                        item.optString("title"), MAX_TITLE_LENGTH
                    )
                    val surface = item.optString("surface")
                        .takeIf { it.isNotBlank() }
                    if (PluginExtensionValidation.validId(id) &&
                        title.isNotEmpty() &&
                        (surface == null ||
                            PluginExtensionValidation.validSurface(surface))
                    ) {
                        PluginExtensions.registerEntry(
                            PluginEntryContribution(
                                plugin.packageName, plugin.label, id, title,
                                PluginText.sanitize(
                                    item.optString("subtitle"),
                                    MAX_SUBTITLE_LENGTH
                                ).takeIf { it.isNotEmpty() },
                                surface, kind
                            )
                        )
                    }
                }
            }
            root.optJSONArray("domain")?.let { domain ->
                for (i in 0 until minOf(domain.length(), 32)) {
                    val item = domain.optJSONObject(i) ?: continue
                    val kind = item.optString("kind")
                    val capability = when (kind) {
                        "file_browser" -> ZyNovaPluginApi.CAPABILITY_FILE_MANAGER
                        "account_type" -> ZyNovaPluginApi.CAPABILITY_ACCOUNT_TYPES
                        "renderer_backend" ->
                            ZyNovaPluginApi.CAPABILITY_RENDERER_BACKENDS
                        "network_rule" -> ZyNovaPluginApi.CAPABILITY_NETWORK_HOOKS
                        "version_hook" -> ZyNovaPluginApi.CAPABILITY_VERSION_HOOKS
                        "storage_provider" ->
                            ZyNovaPluginApi.CAPABILITY_STORAGE_ACCESS
                        "system_service" -> ZyNovaPluginApi.CAPABILITY_SYSTEM
                        "core_module" -> ZyNovaPluginApi.CAPABILITY_CORE_MODULES
                        else -> null
                    } ?: continue
                    if (!hasCapability(capability)) continue
                    val id = item.optString("id")
                    val title = PluginText.sanitize(
                        item.optString("title"), MAX_TITLE_LENGTH
                    )
                    if (PluginExtensionValidation.validId(id) &&
                        title.isNotEmpty()
                    ) {
                        PluginExtensions.registerDomainExtension(
                            PluginDomainExtension(
                                plugin.packageName, plugin.label, kind, id,
                                title,
                                PluginText.sanitize(
                                    item.optString("subtitle"),
                                    MAX_SUBTITLE_LENGTH
                                ).takeIf { it.isNotEmpty() },
                                item.optString("target")
                                    .takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            }
        }

        private fun sendExtensionResult(gen: Long, action: String, ok: Boolean) {
            sendMessage(ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                putString(ZyNovaPluginApi.KEY_ACTION, action)
                putBoolean(ZyNovaPluginApi.KEY_OK, ok)
                if (!ok) putString(
                    ZyNovaPluginApi.KEY_MESSAGE,
                    "注册被拒绝：能力未声明、参数不合法或已达上限。"
                )
            }, gen = gen)
        }

        private fun handleActionRequest(gen: Long, data: Bundle) {
            val action = data.getString(ZyNovaPluginApi.KEY_ACTION).orEmpty()
            val instance = data.getString(ZyNovaPluginApi.KEY_INSTANCE)
            val target = data.getString(ZyNovaPluginApi.KEY_TARGET)
            //超长 / 含控制符直接拒绝，不截断后拿截断值去匹配实例
            val rejectReason = when {
                action.length > MAX_TARGET_LENGTH || PluginText.hasUnsafe(action) ||
                    action !in ALLOWED_ACTIONS ->
                    context.getString(
                        R.string.plugin_action_unknown,
                        PluginText.sanitize(action, MAX_TARGET_LENGTH)
                    )
                instance != null && (instance.length > MAX_INSTANCE_LENGTH ||
                    PluginText.hasUnsafe(instance)) ->
                    context.getString(R.string.plugin_action_instance_invalid)
                target != null && (target.length > MAX_TARGET_LENGTH ||
                    PluginText.hasUnsafe(target)) ->
                    context.getString(R.string.plugin_action_unknown, "")
                !hasCapabilityForAction(action) ->
                    context.getString(R.string.plugin_action_capability_denied)
                else -> actionThrottleReason(action, instance, target)
            }
            val ok = rejectReason == null && when (action) {
                ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE ->
                    openPluginPage(context, plugin)
                ZyNovaPluginApi.ACTION_LAUNCH_ENGINE -> {
                    val engineId = target.orEmpty()
                    PluginExtensions.findEngine(plugin.packageName, engineId) != null &&
                        openPluginPage(context, plugin, engineId)
                }
                else -> actionHandler?.invoke(plugin, action, instance, target) ?: false
            }
            sendMessage(ZyNovaPluginApi.MSG_ACTION_RESULT, Bundle().apply {
                putString(
                    ZyNovaPluginApi.KEY_ACTION,
                    PluginText.sanitize(action, MAX_TARGET_LENGTH)
                )
                putBoolean(ZyNovaPluginApi.KEY_OK, ok)
                if (!ok) putString(
                    ZyNovaPluginApi.KEY_MESSAGE,
                    rejectReason
                        ?: context.getString(R.string.plugin_action_not_accepted)
                )
            }, gen = gen)
        }

        private fun hasCapabilityForAction(action: String): Boolean =
            when (action) {
                ZyNovaPluginApi.ACTION_OPEN_PLUGIN_PAGE ->
                    hasCapability(ZyNovaPluginApi.CAPABILITY_PAGE)
                ZyNovaPluginApi.ACTION_LAUNCH_ENGINE ->
                    hasCapability(ZyNovaPluginApi.CAPABILITY_ENGINE) &&
                        hasCapability(ZyNovaPluginApi.CAPABILITY_PAGE)
                else -> hasCapability(ZyNovaPluginApi.CAPABILITY_ACTIONS)
            }

        /**
         * 代办节流，返回拒绝原因（null 表示放行）：
         * - 每插件最小间隔 [ACTION_MIN_INTERVAL_MS]；
         * - 相同动作+参数 [ACTION_DEDUPE_MS] 内去重（多 key 记录，
         *   交替发两个动作也绕不过）；
         * - 所有插件合计 [GLOBAL_ACTION_MAX_PER_WINDOW] / 窗口。
         * 只在主线程调用。
         */
        private fun actionThrottleReason(
            action: String,
            instance: String?,
            target: String?
        ): String? {
            val now = SystemClock.elapsedRealtime()
            val key = "$action|${instance.orEmpty()}|${target.orEmpty()}"
            actionDedupe.entries.removeAll { now - it.value >= ACTION_DEDUPE_MS }
            if (actionDedupe.containsKey(key)) {
                return context.getString(
                    R.string.plugin_action_dedupe,
                    (ACTION_DEDUPE_MS / 1000).toInt()
                )
            }
            if (now - lastActionAtElapsed < ACTION_MIN_INTERVAL_MS) {
                return context.getString(
                    R.string.plugin_action_too_frequent,
                    (ACTION_MIN_INTERVAL_MS / 1000).toInt()
                )
            }
            if (actionDedupe.size >= ACTION_DEDUPE_MAX_KEYS ||
                !tryAcquireGlobalActionSlot()
            ) {
                return context.getString(
                    R.string.plugin_action_too_frequent,
                    (ACTION_MIN_INTERVAL_MS / 1000).toInt()
                )
            }
            lastActionAtElapsed = now
            actionDedupe[key] = now
            return null
        }

        /**
         * 颜色值校验：必须是 32 位 ARGB（Long 或 Int 都接受，
         * 类型不对视为未提供，不再因 getLong 类型错误变透明黑）；
         * alpha=0 视为未提供，避免透明色遮蔽主题 / 卡片。
         */
        @Suppress("DEPRECATION")
        private fun Bundle.validColorOrNull(key: String): Long? {
            val value = when (val raw = get(key)) {
                is Long -> raw
                is Int -> raw.toLong() and 0xFFFF_FFFFL
                else -> return null
            }
            if (value !in 0L..0xFFFF_FFFFL) return null
            val alpha = (value ushr 24) and 0xFFL
            return value.takeIf { alpha != 0L }
        }
    }
}
