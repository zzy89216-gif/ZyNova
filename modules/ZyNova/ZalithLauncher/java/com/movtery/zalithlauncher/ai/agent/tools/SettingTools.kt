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

package com.movtery.zalithlauncher.ai.agent.tools

import com.movtery.zalithlauncher.ai.agent.AITool
import com.movtery.zalithlauncher.ai.agent.AIToolRisk
import com.movtery.zalithlauncher.ai.agent.AIToolSchema
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.SettingDescriptions
import com.movtery.zalithlauncher.setting.unit.AbstractSettingUnit
import com.movtery.zalithlauncher.setting.unit.BooleanSettingUnit
import com.movtery.zalithlauncher.setting.unit.FloatSettingUnit
import com.movtery.zalithlauncher.setting.unit.IntSettingUnit
import com.movtery.zalithlauncher.setting.unit.LongSettingUnit
import com.movtery.zalithlauncher.setting.unit.NullableIntSettingUnit
import com.movtery.zalithlauncher.setting.unit.OffsetSettingUnit
import com.movtery.zalithlauncher.setting.unit.ParcelableSettingUnit

/**
 * 启动器设置读写工具。
 *
 * 覆盖 Java/JVM（`jvmArgs`、`ramAllocation`）、渲染器（`renderer`、各 zink 开关）、
 * 游戏行为（`versionIsolation`、`resolutionRatio` …）等 `AllSettings.units()` 里的全部设置项
 * （约 180 项，随注册表自动增减）。
 *
 * 每一项的「说明 + 类型 + 合法取值/范围 + 使用提示」都来自 [SettingDescriptions]：
 * - `list_settings` 在每行值后面带一句说明与取值范围（keyword 同时匹配键名与说明）；
 * - `get_setting` 返回完整说明；
 * - `set_setting` 校验失败时**直接把该设置的全部合法取值列出来**，避免模型猜值。
 *
 * ⚠️ 安全约定：
 * - 值以字符串读写，底层再按各自类型解析；解析失败会明确报错，不会写入脏值
 * - 命中 [SENSITIVE_KEY_HINTS] 的键**拒绝读写**（当前 AllSettings 里没有这类键，
 *   但留一层防御，避免以后加了令牌类设置被 Agent 顺手读走）
 */
internal fun settingTools(): List<AITool> = listOf(

    aiTool(
        name = "list_settings",
        description = """
            列出启动器的全部可配置项（键名 + 当前值 + 说明 + 取值范围）。
            支持用 keyword 过滤（同时匹配键名与说明），例如 keyword="jvm" 只看 Java 相关、
            keyword="渲染器" / "renderer" 只看渲染器相关、keyword="下载源" 只看下载源。
            改设置之前**先用它确认键名并读说明**，不要凭猜测调用 set_setting。
            每项完整说明（含什么时候该改、注意事项）用 get_setting 查。
        """.trimIndent(),
        parameters = AIToolSchema.objectSchema(
            properties = mapOf(
                "keyword" to AIToolSchema.string("过滤词（不区分大小写，同时匹配键名与说明），不传则列出全部"),
            ),
        ),
    ) { args, _ ->
        val keyword = args.str("keyword")
        val units = AllSettings.units()
            .filter { !isSensitive(it.key) }
            .filter { keyword == null || matchesKeyword(it, keyword) }

        if (units.isEmpty()) return@aiTool "没有匹配「$keyword」的设置项（试试 list_settings 不带 keyword 看全部）。"

        buildString {
            append("共 ").append(units.size).append(" 项")
            if (keyword != null) append("（过滤：").append(keyword).append("）")
            append("。格式：key = 当前值 — 说明（合法取值/范围）；布尔值只能是 true / false。\n\n")
            units.sortedBy { it.key }.forEach { unit ->
                append(settingLine(unit)).append('\n')
            }
        }
    },

    aiTool(
        name = "get_setting",
        description = """
            读取单个设置项的**当前值 + 完整说明 + 类型/合法取值 + 使用提示**。
            改设置之前先用它（或 list_settings），按说明里的合法值来，不要猜。
        """.trimIndent(),
        parameters = AIToolSchema.objectSchema(
            properties = mapOf("key" to AIToolSchema.string("设置键名（可在 list_settings 里查到）")),
            required = listOf("key"),
        ),
    ) { args, _ ->
        val key = args.str("key")!!
        if (isSensitive(key)) return@aiTool "拒绝读取该设置项（敏感键名）。"
        val unit = AllSettings.findUnit(key) ?: return@aiTool unknownKeyMessage(key)
        describeUnit(unit)
    },

    aiTool(
        name = "set_setting",
        description = """
            修改一个启动器设置项。

            **动手前先 `get_setting` / `list_settings` 读说明**：键名、枚举可用值、数值范围、单位都在说明里，
            不要猜；`list_settings` 里同名项后面的括号就是合法取值。
            value 用字符串表示：布尔写 true / false，数字直接写，枚举写枚举名（区分大小写的名字见说明）。
            修改后**务必再 get_setting 一次确认**。
            典型场景：调大内存分配（ramAllocation，单位 MB）、追加 JVM 参数（jvmArgs）、切换渲染器（renderer）、
            切换下载源（gameDownloadSource / assetPlatformSource）、调分辨率比例（resolutionRatio）。
        """.trimIndent(),
        parameters = AIToolSchema.objectSchema(
            properties = mapOf(
                "key" to AIToolSchema.string("设置键名（先用 list_settings / get_setting 确认）"),
                "value" to AIToolSchema.string("新的值（字符串形式；合法取值见该设置的说明）"),
            ),
            required = listOf("key", "value"),
        ),
        risk = AIToolRisk.WRITE,
    ) { args, _ ->
        val key = args.str("key")!!
        //value 允许是空字符串（例如把字符串项清空），所以不能用 str()（它会把空串当 null 丢掉）
        val value = args.strOrEmpty("value") ?: ""
        if (isSensitive(key)) return@aiTool "拒绝修改该设置项（敏感键名）。"

        val unit = AllSettings.findUnit(key) ?: return@aiTool unknownKeyMessage(key)

        val before = readValue(unit)
        val error = writeUnit(unit, value)
        if (error != null) return@aiTool error
        val after = readValue(unit)

        buildString {
            append("已修改 ").append(key).append("：").append(before).append(" → ").append(after).append('\n')
            append("类型/合法取值：").append(SettingDescriptions.typeAndLegal(unit))
            SettingDescriptions.get(key)?.hint?.takeIf { it.isNotBlank() }?.let {
                append('\n').append("提示：").append(it)
            }
        }
    },
)

// ─────────────────────────────────────────────────────────────
//  列表 / 详情输出
// ─────────────────────────────────────────────────────────────

/**
 * `list_settings` 里的一行：`key = 当前值 — 说明（合法取值/范围）`。
 *
 * 刻意保持一行：不带完整提示，避免列全部设置时刷屏；完整说明用 `get_setting` 查。
 */
private fun settingLine(unit: AbstractSettingUnit<*>): String {
    val desc = SettingDescriptions.get(unit.key)
    val legal = SettingDescriptions.compactLegal(unit)
    return buildString {
        append(unit.key).append(" = ").append(readValue(unit))
        desc?.summary?.takeIf { it.isNotBlank() }?.let { append(" — ").append(it) }
        if (legal.isNotBlank()) append("（").append(legal).append("）")
    }
}

/** `get_setting` 的完整输出：当前值 / 说明 / 类型与合法取值 / 提示 */
private fun describeUnit(unit: AbstractSettingUnit<*>): String {
    val desc = SettingDescriptions.get(unit.key)
    return buildString {
        append(unit.key).append(" = ").append(readValue(unit)).append('\n')
        desc?.summary?.takeIf { it.isNotBlank() }?.let { append("说明：").append(it).append('\n') }
        append("类型/合法取值：").append(SettingDescriptions.typeAndLegal(unit))
        desc?.hint?.takeIf { it.isNotBlank() }?.let { append('\n').append("提示：").append(it) }
        if (unit is ParcelableSettingUnit<*> || unit is OffsetSettingUnit) {
            append('\n').append("注意：这一项是坐标/对象数据，只能读，AI 不能修改（请在启动器界面里调整）。")
        }
    }
}

/** 安全读值：读失败不要抛异常打断工具调用 */
private fun readValue(unit: AbstractSettingUnit<*>): String =
    runCatching { unit.valueAsString() }.getOrElse { "<读取失败>" }

// ─────────────────────────────────────────────────────────────
//  写入与校验
// ─────────────────────────────────────────────────────────────

/**
 * 按设置单元类型解析并写入。
 *
 * 数值 / 枚举类在这里**先校验再写**（底层 `save` 会静默把越界值夹到范围内，
 * 那样 AI 会以为改成功了，其实值被改成了别的东西，必须提前拦住）。
 *
 * @return null 表示写入成功；否则返回给模型看的错误文本（含合法取值）
 */
private fun writeUnit(unit: AbstractSettingUnit<*>, rawValue: String): String? {
    val key = unit.key
    if (unit is ParcelableSettingUnit<*> || unit is OffsetSettingUnit) {
        return "不能修改 $key：这一项是坐标/对象数据，只能用启动器界面调整。\n" +
                "类型/合法取值：" + SettingDescriptions.typeAndLegal(unit)
    }

    val value = rawValue.trim()
    return when (unit) {
        is NullableIntSettingUnit -> {
            // null / 空 / auto = 清空该项（恢复「未设置」语义，例如内存分配恢复自动推荐值）
            val target: Int? = when {
                value.isEmpty() || value.equals("null", ignoreCase = true) || value.equals("auto", ignoreCase = true) -> null
                else -> value.toIntOrNull() ?: return invalidValue(unit, rawValue)
            }
            if (target != null && target !in unit.valueRange) return invalidValue(unit, rawValue)
            unit.save(target)
            null
        }

        is IntSettingUnit -> {
            val target = value.toIntOrNull() ?: return invalidValue(unit, rawValue)
            if (target !in unit.valueRange) return invalidValue(unit, rawValue)
            unit.save(target)
            null
        }

        is LongSettingUnit -> {
            val target = value.toLongOrNull() ?: return invalidValue(unit, rawValue)
            if (target < unit.valueRange.first || target > unit.valueRange.last) return invalidValue(unit, rawValue)
            unit.save(target)
            null
        }

        is FloatSettingUnit -> {
            val target = value.toFloatOrNull() ?: return invalidValue(unit, rawValue)
            if (target < unit.valueRange.start || target > unit.valueRange.endInclusive) return invalidValue(unit, rawValue)
            unit.save(target)
            null
        }

        //布尔 / 枚举 / 字符串 / 字符串列表：交给单元自己的 setFromString 解析
        else -> {
            val ok = runCatching { unit.setFromString(rawValue) }.getOrDefault(false)
            if (ok) null else invalidValue(unit, rawValue)
        }
    }
}

/** 值非法时的统一报错：直接把这项设置的全部合法取值/范围列出来 */
private fun invalidValue(unit: AbstractSettingUnit<*>, rawValue: String): String = buildString {
    append("修改失败：值「").append(rawValue).append("」不是 ").append(unit.key).append(" 的合法取值。\n")
    append("当前值：").append(readValue(unit)).append('\n')
    SettingDescriptions.get(unit.key)?.summary?.takeIf { it.isNotBlank() }?.let {
        append("说明：").append(it).append('\n')
    }
    append("合法取值/范围：").append(SettingDescriptions.typeAndLegal(unit))
    if (unit is BooleanSettingUnit) {
        append('\n').append("（布尔值也接受 1 / 0、yes / no、on / off）")
    }
    SettingDescriptions.get(unit.key)?.hint?.takeIf { it.isNotBlank() }?.let {
        append('\n').append("提示：").append(it)
    }
}

/** keyword 过滤：同时匹配键名与说明（说明包含用户会说的词，例如「下载源」「渲染器」） */
private fun matchesKeyword(unit: AbstractSettingUnit<*>, keyword: String): Boolean {
    if (unit.key.contains(keyword, ignoreCase = true)) return true
    val desc = SettingDescriptions.get(unit.key) ?: return false
    return desc.summary.contains(keyword, ignoreCase = true) ||
            desc.hint.contains(keyword, ignoreCase = true)
}

/** 键名写错时给出提示：列出相近的键，帮模型自我纠正，别反复猜 */
private fun unknownKeyMessage(key: String): String = buildString {
    append("没有名为「").append(key).append("」的设置项。")
    val candidates = if (key.length >= 2) {
        AllSettings.units().map { it.key }
            .filter { it.contains(key, ignoreCase = true) || key.contains(it, ignoreCase = true) }
            .take(8)
    } else {
        emptyList()
    }
    if (candidates.isNotEmpty()) {
        append("相近的键：").append(candidates.joinToString("、")).append('。')
    }
    append("用 list_settings 可以查看全部键名与说明。")
}

/**
 * 敏感键名黑名单
 *
 * 当前 AllSettings 中没有此类设置项，但保留这层防御：
 * 以后若加入令牌 / 账号类设置，Agent 也不会顺手读走。
 */
private val SENSITIVE_KEY_HINTS = listOf(
    "token", "password", "passwd", "secret", "apikey", "api_key",
    "credential", "cookie", "session", "refresh", "clientsecret",
)

private fun isSensitive(key: String): Boolean =
    SENSITIVE_KEY_HINTS.any { key.contains(it, ignoreCase = true) }
