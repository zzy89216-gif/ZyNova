/*
 * Provenance: ZyNova （原创新增）
 * Copyright: ZyNova contributors
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * Discord 游戏状态（实验性）：走 Discord 官方 Social SDK 1.10+ 的
 * 安卓免认证 Rich Presence。主界面/其他界面显示「正在 ZyNova Launcher 发呆」，
 * 玩游戏时显示「Playing ZyNova Launcher」+ Minecraft 版本 + 时长。
 * 不拿用户令牌、不绑账号；SDK 本体不进仓库（Discord 条款禁止再分发），
 * 官方构建在 CI 里注入，缺 SDK 的构建本功能自动关闭、不影响启动。
 *
 * ⚠️ SDK 初始化铁律（28.9.6 真机崩溃根因）：创建 Client 前必须先调
 * com.discord.socialsdk.DiscordSocialSdkInit.setEngineActivity(activity)，
 * 否则 SDK 内部 Context 为 null，connect 时在主线程异步抛
 * NullPointerException（getPackageManager on null）直接拖崩启动器，
 * 且异步异常不在调用方 try/catch 范围内。所以这里反射调用初始化、
 * 全程主线程执行、任何失败安静跳过。
 *
 * ⚠️ 状态类型铁律（28.9.7 真机发呆状态不显示根因）：两档都必须用
 * ActivityTypes::Playing（0）。SDK 头文件 discordpp.h 明说
 * 「For the SDK, the only activity type that is really relevant is
 * Playing. The others are provided for completeness.」，
 * CustomStatus（4）是用户自己的自定义状态，应用经 RPC 发 type=4
 * Discord 客户端不渲染（28.9.7 真机实测主界面无状态卡片）。
 * 发呆文案放 details，并用 StatusDisplayType=Details 让状态行
 * 直接显示发呆文案。
 *
 * ⚠️ 跨进程铁律（28.9.8 真机退出游戏回发呆不显示根因）：游戏跑在
 * :game 独立进程，DiscordPresence 单例与 inGame 标记每进程各一份、
 * 互不可见。状态只归主进程管：主进程 onResume 无条件补挂发呆；
 * 游戏进程退出（VMActivity.onDestroy）绝不能 stop()/清状态——它在
 * MainActivity.onResume 之后执行，清掉会抹掉主进程刚挂的发呆状态，
 * 且游戏进程里 lastIdleActivity 恒为 null、补挂必然落到清状态分支。
 * 游戏进程只负责 startGame 切「正在玩」，退出什么都不做。
 * 图标大图直接传官网图标 https URL，不依赖后台 Art Assets 资产。
 * 按钮自己资料页看不到是 Discord 规则，别人看能看到并可点，代码不改。
 */
package com.movtery.zalithlauncher.discord

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.utils.logging.Logger

object DiscordPresence {
    private const val TAG = "DiscordPresence"

    /** Discord 开发者后台注册的 ZyNova Launcher 应用 ID（公开编号，不是密钥） */
    const val APPLICATION_ID = 1588470987093966972L

    private const val DISCORD_PACKAGE = "com.discord"
    private const val WEBSITE_URL = "https://zzy89216-gif.github.io/ZyNova/"
    private const val GITHUB_URL = "https://github.com/zzy89216-gif/ZyNova"

    // discordpp::ActivityTypes：只用 Playing=0（CustomStatus=4 经 RPC 不渲染，见文件头铁律）
    private const val TYPE_PLAYING = 0

    // discordpp::StatusDisplayTypes：Name=0，State=1，Details=2；-1 表示不设置（默认 Name）
    private const val STATUS_DISPLAY_DEFAULT = -1
    private const val STATUS_DISPLAY_DETAILS = 2

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var nativeLoaded = false

    @Volatile
    private var sdkInitialized = false

    @Volatile
    private var running = false


    /** 本构建是否带 Discord SDK（官方构建带，自行编译默认不带） */
    val sdkAvailable: Boolean get() = BuildConfig.DISCORD_SDK_AVAILABLE

    /**
     * 主界面/其他界面：显示「正在 ZyNova Launcher 发呆」。
     * 只在主进程执行、无条件补挂（跨进程铁律见文件头）：退出游戏时
     * MainActivity.onResume 先挂发呆，游戏进程随后退出不许清状态。
     * 失败安静跳过，绝不影响启动器。
     */
    fun startIdle(activity: Activity) {
        if (!isMainProcess(activity)) return
        update(
            activity = activity,
            activityType = TYPE_PLAYING,
            details = "正在 ZyNova Launcher 发呆",
            state = null,
            startEpochMillis = 0L,
            statusDisplayType = STATUS_DISPLAY_DETAILS
        )
    }

    /**
     * 游戏启动时调用：切「Playing ZyNova Launcher」+ 版本 + 时长。
     * @param minecraftVersion 当前 Minecraft 版本，可空
     * @param serverIp 仅当用户单独打开「显示服务器地址」时才带上，默认不显示
     */
    fun startGame(activity: Activity, minecraftVersion: String?, serverIp: String?) {
        val details = minecraftVersion
            ?.takeIf { it.isNotBlank() }
            ?.let { "Minecraft $it" }
            ?: "Minecraft"
        val state = if (runCatching { AllSettings.discordPresenceShowServer.getValue() }
                .getOrDefault(false)
        ) {
            serverIp?.takeIf { it.isNotBlank() }
        } else {
            null
        }
        update(
            activity = activity,
            activityType = TYPE_PLAYING,
            details = details,
            state = state,
            startEpochMillis = System.currentTimeMillis(),
            statusDisplayType = STATUS_DISPLAY_DEFAULT
        )
    }

    /**
     * 游戏退出（VMActivity.onDestroy，:game 进程）时调用：什么都不做。
     * 跨进程铁律（见文件头）：状态只归主进程管，主进程 onResume 已无条件
     * 补挂发呆；游戏进程清状态会把发呆状态抹掉（28.9.8 真机根因）。
     * 保留此入口供 VMActivity 调用，勿改回 stop()/补挂逻辑。
     */
    fun backToIdle() {
        Logger.info(TAG, "Discord presence backToIdle ignored in game process; main process owns idle state")
    }

    /** 关应用时调用（主进程），清掉状态。子进程调用直接忽略。失败安静忽略。 */
    fun stop() {
        if (currentProcessName()?.contains(':') == true) return
        runOnMain {
            runCatching {
                if (!running) return@runCatching
                running = false
                if (nativeLoaded) nativeStop()
            }.onFailure {
                Logger.warning(TAG, "Discord presence stop failed, ignored", it)
            }
        }
    }

    private fun update(
        activity: Activity,
        activityType: Int,
        details: String,
        state: String?,
        startEpochMillis: Long,
        statusDisplayType: Int
    ) {
        runOnMain {
            runCatching {
                if (!AllSettings.discordPresenceEnabled.getValue()) {
                    if (running) {
                        running = false
                        if (nativeLoaded) nativeStop()
                    }
                    return@runCatching
                }
                if (!sdkAvailable) {
                    Logger.info(TAG, "Discord SDK not in this build, presence skipped")
                    return@runCatching
                }
                val appContext = activity.applicationContext
                if (appContext == null || !isDiscordInstalled(appContext)) {
                    Logger.info(TAG, "Discord app not installed, presence skipped")
                    return@runCatching
                }
                if (!initSdk(activity)) return@runCatching
                if (!loadNative()) return@runCatching
                running = nativeStart(
                    APPLICATION_ID,
                    activityType,
                    statusDisplayType,
                    "ZyNova Launcher",
                    details,
                    state,
                    startEpochMillis,
                    "Website",
                    WEBSITE_URL,
                    "GitHub",
                    GITHUB_URL
                )
                Logger.info(TAG, "Discord presence update type=$activityType result=$running")
            }.onFailure {
                Logger.warning(TAG, "Discord presence update failed, ignored", it)
            }
        }
    }

    /**
     * SDK 初始化：反射调 DiscordSocialSdkInit.setEngineActivity(activity)。
     * 类只在注入的 aar 里，无 SDK 构建编译期不存在，所以不能直接引用。
     * 必须在创建 Client（nativeStart）之前、主线程调用。
     */
    private fun initSdk(activity: Activity): Boolean {
        if (sdkInitialized) return true
        return runCatching {
            val clazz = Class.forName("com.discord.socialsdk.DiscordSocialSdkInit")
            val method = clazz.getMethod("setEngineActivity", Activity::class.java)
            method.invoke(null, activity)
            sdkInitialized = true
            true
        }.onFailure {
            Logger.warning(TAG, "Discord SDK init failed, presence skipped", it)
        }.getOrDefault(false)
    }

    /** 当前进程名，取不到返回 null（失败安静跳过判断）。 */
    private fun currentProcessName(): String? = runCatching {
        val clazz = Class.forName("android.app.ActivityThread")
        clazz.getMethod("currentProcessName").invoke(null) as? String
    }.getOrNull()

    /** 是否主进程：进程名等于包名（:game 等子进程带冒号后缀）。 */
    private fun isMainProcess(activity: Activity): Boolean {
        val name = currentProcessName() ?: return true
        return name == activity.packageName
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post { block() }
        }
    }

    private fun isDiscordInstalled(context: Context): Boolean = runCatching {
        context.packageManager.getPackageInfo(DISCORD_PACKAGE, 0)
        true
    }.getOrDefault(false)

    private fun loadNative(): Boolean {
        if (nativeLoaded) return true
        return runCatching {
            System.loadLibrary("zynova_discord")
            nativeLoaded = true
            true
        }.onFailure {
            Logger.warning(TAG, "Discord native bridge unavailable, presence skipped", it)
        }.getOrDefault(false)
    }

    @JvmStatic
    private external fun nativeStart(
        applicationId: Long,
        activityType: Int,
        statusDisplayType: Int,
        name: String,
        details: String,
        state: String?,
        startEpochMillis: Long,
        button1Label: String,
        button1Url: String,
        button2Label: String,
        button2Url: String
    ): Boolean

    @JvmStatic
    private external fun nativeStop()
}
