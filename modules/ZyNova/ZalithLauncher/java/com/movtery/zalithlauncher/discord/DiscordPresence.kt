/*
 * Provenance: ZyNova （原创新增）
 * Copyright: ZyNova contributors
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * Discord 游戏状态（实验性）：走 Discord 官方 Social SDK 1.10+ 的
 * 安卓免认证 Rich Presence。用户手机装有 Discord 并已登录时，
 * 用 ZyNova 玩游戏会在其 Discord 资料上显示「Playing ZyNova Launcher」。
 * 不拿用户令牌、不绑账号；SDK 本体不进仓库（Discord 条款禁止再分发），
 * 官方构建在 CI 里注入，缺 SDK 的构建本功能自动关闭、不影响启动。
 */
package com.movtery.zalithlauncher.discord

import android.content.Context
import android.content.pm.PackageManager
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

    @Volatile
    private var nativeLoaded = false

    @Volatile
    private var running = false

    /** 本构建是否带 Discord SDK（官方构建带，自行编译默认不带） */
    val sdkAvailable: Boolean get() = BuildConfig.DISCORD_SDK_AVAILABLE

    /**
     * 游戏启动时调用。任何一步不满足（开关关、构建无 SDK、没装 Discord）
     * 都安静跳过，绝不影响游戏启动。
     *
     * @param minecraftVersion 当前 Minecraft 版本，如 "1.21.1"，可空
     * @param serverIp 当前版本配置的服务器地址；仅当用户单独打开
     *                 「显示服务器地址」时才带上，默认不显示
     */
    fun start(context: Context, minecraftVersion: String?, serverIp: String?) {
        runCatching {
            if (running) return
            if (!AllSettings.discordPresenceEnabled.getValue()) return
            if (!sdkAvailable) {
                Logger.info(TAG, "Discord SDK not in this build, presence skipped")
                return
            }
            if (!isDiscordInstalled(context)) {
                Logger.info(TAG, "Discord app not installed, presence skipped")
                return
            }
            if (!loadNative()) return
            val details = minecraftVersion
                ?.takeIf { it.isNotBlank() }
                ?.let { "Minecraft $it" }
                ?: "Minecraft"
            val state = if (AllSettings.discordPresenceShowServer.getValue()) {
                serverIp?.takeIf { it.isNotBlank() }
            } else {
                null
            }
            running = nativeStart(
                APPLICATION_ID,
                "ZyNova Launcher",
                details,
                state,
                System.currentTimeMillis(),
                "Website",
                WEBSITE_URL,
                "GitHub",
                GITHUB_URL
            )
            Logger.info(TAG, "Discord presence start result: $running")
        }.onFailure {
            Logger.warning(TAG, "Discord presence start failed, ignored", it)
        }
    }

    /** 游戏退出时调用，清掉状态。失败同样安静忽略。 */
    fun stop() {
        runCatching {
            if (!running) return
            running = false
            if (nativeLoaded) nativeStop()
        }.onFailure {
            Logger.warning(TAG, "Discord presence stop failed, ignored", it)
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
