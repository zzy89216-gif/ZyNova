/*
 * Provenance: original （原创新增）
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

package com.movtery.zalithlauncher.game.renderer

import com.google.gson.reflect.TypeToken
import com.movtery.zalithlauncher.setting.launcherMMKV
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlin.math.roundToInt

private const val TAG = "RendererLaunchHistory"

/**
 * 「渲染器真实启动结果」的持久化历史（[RendererSelector] 用它给候选渲染器加减分）。
 *
 * ## 为什么不写进用户设置
 *
 * 这是**学习数据**，不是用户可调项：写进 `AllSettings` 会让它出现在设置页 / AI 设置清单里，
 * 还会给人一种「启动器偷偷改了渲染器」的错觉。用户手动选择的渲染器**永远优先**，
 * 这里只影响「自动」和「手动选了但跑不了时的回退」。
 *
 * ## 存储
 *
 * - 直接用项目现有的 `launcherMMKV()`（`MULTI_PROCESS_MODE`）：游戏跑在 `:game` 进程，
 *   退出结果由那边写入、主进程下次选渲染器时读取，必须跨进程可见；
 * - 整个列表存成一个 JSON 字符串，**键名带数据格式版本**：字段含义以后变了就换键，
 *   旧数据自然作废，不需要写迁移代码；
 * - 最多 [MAX_ENTRIES] 条、超过 [ENTRY_MAX_AGE_MS] 没再出现的记录清掉，
 *   避免 MMKV 里的 JSON 无限变长。
 *
 * ## 记录的键
 *
 * 设备标识（[RendererDeviceProfile.deviceKey]：机型 + 硬件代号 + Android 大版本）
 * + Minecraft 版本 + 渲染器唯一标识符。换设备 / 换大版本 / 换版本互不干扰。
 */
object RendererLaunchHistory {
    /**
     * MMKV 键名。`v1` 是**数据格式版本**，不是应用版本：
     * 以后 [Entry] 的字段语义变了就换成 `v2`，老键留在那边不用管。
     */
    const val KEY = "renderer.launch_history.v1"

    /** 最多保留多少条（设备 × 版本 × 渲染器的组合），防止 MMKV 里的 JSON 无限变长 */
    private const val MAX_ENTRIES = 64

    /**
     * 失败记录的「有效期」：只有最近 14 天内的失败才扣分。
     *
     * 这是「一次偶然崩溃不能把渲染器永久拉黑」的底线：
     * 超过这个窗口的失败按 0 计，衰减是线性的（见 [signalOf]）。
     */
    const val FAILURE_WINDOW_MS = 14L * 24 * 60 * 60 * 1000

    /** 太久没再出现的记录直接清掉，避免换设备 / 重装后还拿老数据算分 */
    private const val ENTRY_MAX_AGE_MS = 90L * 24 * 60 * 60 * 1000

    /** 单条记录里成功 / 失败次数的存储上限，避免计数器无限增长 */
    private const val MAX_STORED_COUNT = 999

    /** 多条启动结果可能并发写（读-改-写），必须串行 */
    private val lock = Any()

    /**
     * 一条启动结果记录。
     *
     * 字段都带默认值：Gson 反序列化旧数据 / 手工写入的 JSON 缺字段时会落到 0，
     * 不会因为缺一个键就整份历史读不出来。
     */
    data class Entry(
        val deviceKey: String = "",
        val mcVersion: String = "",
        val rendererIdentifier: String = "",
        /** 成功的启动次数 */
        val successCount: Int = 0,
        /** 失败的启动次数（崩溃 / 非零退出码 / 信号终止） */
        val failureCount: Int = 0,
        /** 最近一次成功的时间戳（毫秒）；0 = 从没成功过 */
        val lastSuccessAt: Long = 0L,
        /** 最近一次失败的时间戳（毫秒）；0 = 从没失败过 */
        val lastFailureAt: Long = 0L,
        /** 最近一次启动（无论成败）的时间戳，用于排序与清理 */
        val lastLaunchAt: Long = 0L,
    )

    /**
     * 折算给选择器用的历史信号。
     *
     * 之所以不直接把 [Entry] 给 [RendererSelector]：衰减计算（时间窗口 / 线性衰减）
     * 属于「历史」的职责，选择器只负责把信号换成加减分，两边职责清晰、也方便单测。
     */
    data class HistorySignal(
        val rendererIdentifier: String,
        val successCount: Int,
        val failureCount: Int,
        /**
         * 按 [FAILURE_WINDOW_MS] 线性衰减后的「有效失败次数」：
         * 最近一次失败就在刚才 → 等于 failureCount；越旧越小，超过窗口 → 0。
         */
        val effectiveFailureCount: Double,
        val lastSuccessAt: Long,
        val lastFailureAt: Long,
    ) {
        /** 给日志用的一句话摘要（避免打印原始时间戳） */
        fun describe(): String {
            val effective = (effectiveFailureCount * 10).roundToInt() / 10.0
            return "success=$successCount, failure=$failureCount, effectiveFailure=$effective"
        }
    }

    /**
     * 记录一次真实启动的结果。
     *
     * - 成功：`exitCode == 0` 且不是信号终止；
     * - 失败：其余情况（渲染器初始化崩溃、驱动挂掉、信号终止等）。
     *
     * ⚠️ 只负责记录，**不写用户设置、不弹窗**；任何异常都只写日志，
     * 绝不阻塞或改变游戏退出流程（调用点见 `GameLauncher` 的退出回调）。
     *
     * @param rendererIdentifier 本次实际使用的渲染器唯一标识符
     * @param mcVersion 目标实例的 Minecraft 版本；为空时记成 `unknown`
     * @param success 本次启动是否正常退出
     */
    fun record(rendererIdentifier: String, mcVersion: String?, success: Boolean) {
        //「自动」不是真实渲染器，记进去只会污染匹配；标识符为空同样没有意义
        if (rendererIdentifier.isBlank() || rendererIdentifier == AutoRenderer.IDENTIFIER) return

        runCatching {
            val now = System.currentTimeMillis()
            val deviceKey = RendererDeviceProfile.deviceKey()
            val versionKey = normalizeMcVersion(mcVersion)

            synchronized(lock) {
                val entries = readEntries().toMutableList()
                val index = entries.indexOfFirst {
                    it.deviceKey == deviceKey &&
                            it.mcVersion == versionKey &&
                            it.rendererIdentifier == rendererIdentifier
                }
                val old = entries.getOrNull(index) ?: Entry(
                    deviceKey = deviceKey,
                    mcVersion = versionKey,
                    rendererIdentifier = rendererIdentifier,
                )
                val updated = if (success) {
                    old.copy(
                        successCount = (old.successCount + 1).coerceAtMost(MAX_STORED_COUNT),
                        lastSuccessAt = now,
                        lastLaunchAt = now,
                    )
                } else {
                    //「忘掉」已经过期的那批失败：否则用户隔了几个月再崩一次，
                    //旧计数器会被一起「复活」，一次新失败也扣成屡次失败。
                    val failureBase = if (now - old.lastFailureAt > FAILURE_WINDOW_MS) 0 else old.failureCount
                    old.copy(
                        failureCount = (failureBase + 1).coerceAtMost(MAX_STORED_COUNT),
                        lastFailureAt = now,
                        lastLaunchAt = now,
                    )
                }
                if (index >= 0) entries[index] = updated else entries.add(updated)

                //先按「最后启动时间」清旧记录，再按条数截断
                val pruned = entries
                    .filter { now - it.lastLaunchAt <= ENTRY_MAX_AGE_MS }
                    .sortedByDescending { it.lastLaunchAt }
                    .take(MAX_ENTRIES)
                launcherMMKV().putString(KEY, GSON.toJson(pruned)).apply()
            }

            Logger.info(
                TAG,
                "Launch result recorded: renderer=$rendererIdentifier, mc=$versionKey, " +
                        "success=$success, device=$deviceKey"
            )
        }.onFailure {
            //记录失败绝不能影响游戏退出：这里只留一条警告
            Logger.warning(TAG, "Failed to record the renderer launch result", it)
        }
    }

    /**
     * 读取某个 Minecraft 版本下、**当前设备**所有渲染器的历史信号。
     *
     * 一次选择只读一次存储（[RendererSelector.select] 会对多个候选渲染器打分），
     * 避免每个候选都解析一遍 JSON。
     *
     * @return 渲染器唯一标识符 → 历史信号；没有记录时为空 Map
     */
    fun signalsFor(mcVersion: String?): Map<String, HistorySignal> {
        return runCatching {
            val now = System.currentTimeMillis()
            val deviceKey = RendererDeviceProfile.deviceKey()
            val versionKey = normalizeMcVersion(mcVersion)
            readEntries()
                .filter { it.deviceKey == deviceKey && it.mcVersion == versionKey }
                .mapNotNull { entry -> signalOf(entry, now)?.let { it.rendererIdentifier to it } }
                .toMap()
        }.onFailure {
            Logger.warning(TAG, "Failed to read the renderer launch history", it)
        }.getOrDefault(emptyMap())
    }

    /**
     * 把一条原始记录折算成 [HistorySignal]（**纯函数，不读存储**，方便单测）。
     *
     * 衰减策略（故意做得「忘性大」）：
     * - 只按**最近一次失败**的时间做线性衰减：`effective = failureCount * (1 - age / 14d)`；
     *   `age` 超过 14 天直接归零（此时 lastFailureAt 已经是所有失败里最新的，
     *   它都过期了就意味着这些失败全部过期）；
     * - 有成功记录不会清空失败记录，但会在打分时把扣分减半（见 [RendererSelector]），
     *   这样「崩过一次、后来一直能跑」的组合不会被一直压着。
     *
     * @return `null` 表示没有值得参考的历史（没有成功也没有未过期的失败）
     */
    fun signalOf(entry: Entry?, now: Long = System.currentTimeMillis()): HistorySignal? {
        if (entry == null) return null

        val successCount = entry.successCount.coerceAtLeast(0)
        val failureCount = entry.failureCount.coerceAtLeast(0)
        val effectiveFailures = if (failureCount <= 0 || entry.lastFailureAt <= 0L) {
            0.0
        } else {
            val age = (now - entry.lastFailureAt).coerceAtLeast(0L)
            if (age > FAILURE_WINDOW_MS) 0.0
            else failureCount * (1.0 - age.toDouble() / FAILURE_WINDOW_MS)
        }

        //既没有成功、也没有「还在有效期内」的失败 → 这条历史对打分没有任何贡献，直接忽略
        if (successCount <= 0 && effectiveFailures <= 0.0) return null

        return HistorySignal(
            rendererIdentifier = entry.rendererIdentifier,
            successCount = successCount,
            failureCount = failureCount,
            effectiveFailureCount = effectiveFailures,
            lastSuccessAt = entry.lastSuccessAt,
            lastFailureAt = entry.lastFailureAt,
        )
    }

    /**
     * 把 Minecraft 版本统一成键的一部分。
     *
     * 版本信息缺失（实例 JSON 没有 `inheritsFrom` / 解析失败）时记成 `unknown`：
     * 这类启动结果依然是有意义的（同一台设备的渲染器适配性），只是跟具体版本分开记。
     */
    private fun normalizeMcVersion(mcVersion: String?): String =
        mcVersion?.trim()?.takeIf { it.isNotEmpty() } ?: "unknown"

    /** 读取全部历史；存储损坏 / 类型不对时当作空列表（不抛异常） */
    private fun readEntries(): List<Entry> {
        val raw = launcherMMKV().getString(KEY, null) ?: return emptyList()
        return runCatching {
            GSON.fromJson<List<Entry>>(raw, entryListType)
        }.onFailure {
            Logger.warning(TAG, "Broken renderer launch history, ignoring it", it)
        }.getOrDefault(emptyList())
    }

    private val entryListType = object : TypeToken<List<Entry>>() {}.type
}
