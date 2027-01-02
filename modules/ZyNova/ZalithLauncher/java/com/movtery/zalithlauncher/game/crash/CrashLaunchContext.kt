/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.game.crash

import android.content.Context
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File

private const val TAG = "CrashLaunchContext"

/**
 * 一次游戏启动的崩溃上下文：崩溃页做「换渲染器重试」和「一键诊断包」需要的最小信息。
 *
 * ⚠️ 这里**只有**实例与运行环境信息，绝不放账号、令牌、AI 密钥或签名：
 * 启动链路的 `LaunchConfig` 带账号对象，不能原样转发到崩溃页或诊断包，
 * 所以在游戏进程内单独摘一份无敏感字段的快照，退出时随 Intent 传给崩溃页。
 * 拿不到的字段一律留 null / 0，界面与诊断包里明说「未获取到」，不编造。
 */
data class CrashLaunchContext(
    val instanceName: String? = null,
    val minecraftVersion: String? = null,
    val loaderInfo: String? = null,
    val rendererId: String? = null,
    val rendererName: String? = null,
    val javaRuntime: String? = null,
    val ramAllocationMb: Int = 0,
    val gameDirPath: String? = null,
    val startedAtMillis: Long = 0L,
)

/**
 * 游戏进程（`:game`）内的当前启动上下文。
 *
 * GameLauncher 在真正选定渲染器后写入、补齐 Java 运行时后更新；
 * VMActivity 在游戏退出时读出并转发给崩溃页。进程内单例即可，
 * 跨进程靠 Intent 字段，不落盘（落盘的只有重试链状态，见 [RendererRetryStore]）。
 */
object CrashContextStore {
    @Volatile
    var current: CrashLaunchContext? = null
        private set

    fun record(context: CrashLaunchContext) {
        current = context
    }

    fun updateJavaRuntime(javaRuntime: String) {
        current = current?.copy(javaRuntime = javaRuntime)
    }

    fun clear() {
        current = null
    }
}

/**
 * 崩溃重试链状态的落盘（应用私有目录单文件）。
 *
 * 为什么用「一次性覆盖」而不是直接改用户设置：
 * - 用户选的渲染器是他的决定，崩溃兜底只该帮他试一次，
 *   试成功了他自己去设置里改，试失败也不污染原配置；
 * - 覆盖只对指定实例的下一次启动生效、启动时即消费，
 *   不会出现「改完忘了改回来」的隐形状态；
 * - 状态文件只含实例名与渲染器标识符，不含任何账号 / 密钥信息。
 *
 * 所有读写都吞异常：状态坏了最多是没有重试入口，绝不能拖崩启动或崩溃页。
 */
object RendererRetryStore {
    private const val FILE_NAME = "crash_renderer_retry.txt"

    private fun file(context: Context): File = File(context.filesDir, FILE_NAME)

    fun read(context: Context): RendererRetryState? = runCatching {
        val file = file(context)
        if (!file.isFile) null else CrashRendererFallback.decode(file.readText())
    }.onFailure {
        Logger.warning(TAG, "Failed to read renderer retry state", it)
    }.getOrNull()

    fun write(context: Context, state: RendererRetryState): Boolean = runCatching {
        file(context).writeText(CrashRendererFallback.encode(state))
        true
    }.onFailure {
        Logger.warning(TAG, "Failed to write renderer retry state", it)
    }.getOrDefault(false)

    /** 只清指定实例的状态；别的实例的重试链不动。 */
    fun clearForInstance(context: Context, instanceName: String?) {
        if (instanceName.isNullOrBlank()) return
        runCatching {
            val state = read(context)
            if (state?.instanceName == instanceName) {
                file(context).delete()
            }
        }.onFailure {
            Logger.warning(TAG, "Failed to clear renderer retry state", it)
        }
    }

    /**
     * 启动时消费待生效的一次性覆盖（GameLauncher 调用）。
     *
     * 命中时把该渲染器记入已试列表并清掉 pending 后回写，
     * 这样这次启动若再崩溃，崩溃页能看到完整尝试链并继续限次；
     * 未命中 / 已过期返回 null，走用户原设置。
     */
    fun consumePending(context: Context, instanceName: String): String? {
        val state = read(context) ?: return null
        val pending = CrashRendererFallback.pendingOverride(
            state = state,
            instanceName = instanceName,
            nowMillis = System.currentTimeMillis(),
        ) ?: return null
        write(
            context,
            state.copy(
                pendingRendererId = null,
                triedRendererIds = (state.triedRendererIds + pending).distinct(),
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
        return pending
    }
}
