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
import com.movtery.zalithlauncher.game.renderer.AutoRenderer
import com.movtery.zalithlauncher.game.renderer.Renderers
import com.movtery.zalithlauncher.game.version.installed.GraphicsApi
import com.movtery.zalithlauncher.game.version.installed.SettingState
import com.movtery.zalithlauncher.game.version.installed.VersionConfig
import java.io.File

/**
 * 实例配置工具：**结构化地**读写「这个实例怎么启动」以及「这个实例的游戏设置」。
 *
 * 为什么要单独做，而不是让模型直接 `write_file` 改 JSON：
 * 1. 直接写 JSON 极易把整份 `version.config` 写坏（少一个字段、枚举拼错），
 *    启动器读不出来就退回默认值，用户会以为「AI 乱改设置」；
 * 2. `options.txt` 是逐行的 `键:值`，让模型整份重写等于赌它不漏行；
 * 3. 这里每一处修改都是**先读 → 只改指定项 → 备份 → 写回 → 再读校验**。
 *
 * 参数一律使用「人话键名」（renderer / ram_mb / isolation …），
 * 底层仍然落到启动器现有的 [VersionConfig] 与 `options.txt`。
 *
 * ⚠️ 输出里**每个字段都带一句说明**（合法取值 / 单位 / 什么时候该改），
 * 因为模型看不到设置界面，光给一个字段名它只能猜。
 */
internal fun instanceConfigTools(): List<AITool> = listOf(
    getInstanceConfigTool(),
    setInstanceConfigTool(),
    setGameOptionTool(),
)

/** 版本配置（启动方式）里允许被 Agent 修改的键 */
private val VERSION_CONFIG_KEYS = listOf(
    "renderer", "driver", "graphics_api", "java_runtime", "jvm_args",
    "ram_mb", "isolation", "skip_integrity_check", "control_layout",
    "custom_game_path", "server_ip", "summary",
)

private fun getInstanceConfigTool() = aiTool(
    name = "get_instance_config",
    description = """
        读取某个实例的**启动配置**与**游戏设置**（人话版，不是原始 JSON）：
        渲染器、驱动、图形 API、Java 运行时、JVM 参数、内存分配、版本隔离、
        完整性检查、控制布局、自定义游戏目录、自动进服地址，
        以及游戏内常用设置（options.txt 里的语言、视距、GUI 缩放、FOV、全屏等）。

        每个字段都会附**说明与合法取值**（渲染器标识符、内存单位 MB、图形 API 可选值、
        隔离的 follow/on/off 等）。回答「我这个实例是什么设置」「为什么跑成这个样」之前先调用它；
        改设置之前先看这里的取值说明，改完再调用一次复查是否真的生效。
    """.trimIndent(),
    parameters = AIToolSchema.objectSchema(
        properties = mapOf(
            "instance" to AIToolSchema.string("实例名称；不传则使用当前选中的实例"),
        ),
    ),
) { args, ctx ->
    val version = AIToolSupport.resolveVersion(args.str("instance"), ctx)
    val config = VersionConfig.parseConfig(version.getVersionPath())
    val gameDir = version.getGameDir()

    buildString {
        append("实例：").append(version.getVersionName()).append('\n')
        append("版本目录：").append(version.getVersionPath().absolutePath).append('\n')
        append("游戏目录：").append(gameDir.absolutePath).append('\n')
        append('\n')
        append("【启动配置】（每项都只影响当前实例；标「跟随全局」的表示该字段为空，用启动器全局设置）\n")
        appendConfigLine("渲染器", config.renderer.ifBlank { "（跟随全局设置）" },
            "渲染器标识符；空 = 跟随全局。可选值见下面一行")
        append("      可选：").append(rendererChoices().joinToString("、") { "${it.second}（${it.first}）" }).append('\n')
        appendConfigLine("驱动", config.driver.ifBlank { "（跟随全局设置）" },
            "Vulkan 驱动；只对 Ironized Zink / 走 Vulkan 的渲染器插件有意义，空 = 跟随全局；值必须是已安装驱动插件的 id，不确定不要动")
        appendConfigLine("图形 API", graphicsApiText(config),
            "旧的手动图形 API 选项，可选 default / opengl / vulkan；空 = 跟随全局。启动流程已自动处理图形 API，一般不用改")
        appendConfigLine("Java 运行时", config.javaRuntime.ifBlank { "（跟随全局设置）" },
            "Java 运行时目录名（如 jre8 / jre17）；空 = 跟随全局；不确定时交给全局的自动选择，不要手填")
        appendConfigLine("JVM 参数", config.jvmArgs.ifBlank { "（跟随全局设置）" },
            "空格分隔的 JVM 参数（支持引号），如 -XX:+UseSerialGC；空 = 跟随全局；格式错会导致游戏起不来")
        appendConfigLine("内存分配", if (config.ramAllocation <= 0) "（跟随全局设置）" else "${config.ramAllocation} MB",
            "单位 MB（256 ~ 65536）；-1 = 跟随全局。改之前先看设备总内存，太大反而卡")
        appendConfigLine("版本隔离", settingStateText(config.isolationType),
            "follow = 跟随全局 versionIsolation；on = 强制隔离；off = 强制共用 game 目录")
        appendConfigLine("跳过完整性检查", settingStateText(config.skipGameIntegrityCheck),
            "follow = 跟随全局；on = 跳过检查；off = 检查")
        appendConfigLine("控制布局", config.control.ifBlank { "（跟随全局设置）" },
            "布局文件名（含 .json）；空 = 跟随全局 controlLayout")
        appendConfigLine("自定义游戏目录", config.customPath.ifBlank { "（未设置）" },
            "绝对路径；空 = 未设置（用全局游戏目录）")
        appendConfigLine("自动进服地址", config.serverIp.ifBlank { "（未设置）" },
            "服务器地址 host:port；空 = 不自动进服")
        if (config.versionSummary.isNotBlank()) {
            appendConfigLine("备注", config.versionSummary, "实例备注，自由文本")
        }
        append('\n')
        append("【游戏设置 options.txt】\n")
        append(describeOptionsFile(File(gameDir, "options.txt")))
        append('\n')
        append("要改这些值，用 set_instance_config（启动配置）或 set_game_option（游戏设置）；")
        append("取值都以上面的说明为准，不要猜。")
    }
}

private fun setInstanceConfigTool() = aiTool(
    name = "set_instance_config",
    description = """
        修改某个实例的**启动配置**（人话键名，只改你指定的那一项，其它项原样保留）。

        ⚠️ 动手前先 `get_instance_config` 看这个实例的当前值和字段说明（合法取值 / 单位），
        不要凭印象填值；改完它会自动回读校验。

        可用键与合法取值：
        - renderer：渲染器标识符。auto = 自动；其它值必须用 get_instance_config 里列出的标识符，不要编造
        - driver：Vulkan 驱动 id（只对 Ironized Zink / 走 Vulkan 的渲染器插件有意义；空字符串 = 跟随全局；
          不确定就不要改，填错可能导致 Zink 跑不起来）
        - graphics_api：图形 API，default（跟随游戏设定）/ opengl（强制 OpenGL）/ vulkan（强制 Vulkan）；
          这是旧的手动选项，启动流程已自动处理图形 API，一般不用改
        - java_runtime：Java 运行时目录名（如 jre8 / jre17）；空字符串 = 跟随全局
        - jvm_args：JVM 参数，空格分隔并支持引号，例如 -XX:+UseSerialGC；空字符串 = 跟随全局
        - ram_mb：给这个实例分配的内存，正整数（单位 MB，256 ~ 65536）；-1 = 跟随全局
        - isolation：版本隔离，follow / on / off（也接受 跟随 / 开 / 关）
        - skip_integrity_check：跳过完整性检查，follow / on / off
        - control_layout：控制布局文件名（含 .json）；空字符串 = 跟随全局
        - custom_game_path：自定义游戏目录的绝对路径；空字符串 = 取消
        - server_ip：启动后自动进入的服务器地址 host:port；空字符串 = 取消
        - summary：实例备注，任意文本（空字符串 = 清空）

        改完会自动保存并回读校验；回读和修改前一样时会提示可能没生效。
    """.trimIndent(),
    parameters = AIToolSchema.objectSchema(
        properties = mapOf(
            "instance" to AIToolSchema.string("实例名称；不传则使用当前选中的实例"),
            "key" to AIToolSchema.string("要修改的配置项", enumValues = VERSION_CONFIG_KEYS),
            "value" to AIToolSchema.string("新的值；数字 / 开关也按字符串传，例如 4096、on、auto"),
        ),
        required = listOf("key", "value"),
    ),
    risk = AIToolRisk.WRITE,
) { args, ctx ->
    val version = AIToolSupport.resolveVersion(args.str("instance"), ctx)
    val key = args.str("key") ?: throw IllegalArgumentException("缺少 key")
    //value 允许是空字符串（表示「取消该项」），所以不能用 str()（它会把空串当 null 丢掉）
    val value = args.strOrEmpty("value") ?: throw IllegalArgumentException("缺少 value")

    val versionPath = version.getVersionPath()
    val config = VersionConfig.parseConfig(versionPath)
    val before = describeKey(config, key)

    when (key) {
        "renderer" -> {
            val trimmed = value.trim()
            if (trimmed.isNotEmpty()) {
                val choices = rendererChoices()
                require(choices.any { it.first == trimmed }) {
                    "渲染器「$trimmed」不存在。可用值：${choices.joinToString("、") { "${it.first}（${it.second}）" }}"
                }
            }
            config.renderer = trimmed
        }

        "driver" -> config.driver = value.trim()

        "graphics_api" -> {
            config.graphicsApi = when (value.trim().lowercase()) {
                "", "default", "none" -> GraphicsApi.DEFAULT
                "opengl", "gl" -> GraphicsApi.OPENGL
                "default_opengl" -> GraphicsApi.DEFAULT_OPENGL
                "vulkan", "vk" -> GraphicsApi.VULKAN
                else -> throw IllegalArgumentException("图形 API 只能是 default / opengl / vulkan（旧手动选项，一般不用改）")
            }
        }

        "java_runtime" -> config.javaRuntime = value.trim()
        "jvm_args" -> config.jvmArgs = value.trim()

        "ram_mb" -> {
            val mb = value.trim().toIntOrNull()
                ?: throw IllegalArgumentException("ram_mb 需要整数（单位 MB），例如 4096")
            require(mb == -1 || mb in 256..65536) { "ram_mb 超出合理范围（256 ~ 65536，或 -1 表示跟随全局）" }
            config.ramAllocation = mb
        }

        "isolation" -> config.isolationType = parseSettingState(value)
        "skip_integrity_check" -> config.skipGameIntegrityCheck = parseSettingState(value)
        "control_layout" -> config.control = value.trim()
        "custom_game_path" -> config.customPath = value.trim()
        "server_ip" -> config.serverIp = value.trim()
        "summary" -> config.versionSummary = value

        else -> throw IllegalArgumentException(
            "不认识的配置项「$key」。可用：${VERSION_CONFIG_KEYS.joinToString("、")}"
        )
    }

    config.saveWithThrowable()

    //回读校验：确认真的落下去了
    val reloaded = VersionConfig.parseConfig(versionPath)
    val after = describeKey(reloaded, key)
    buildString {
        append("已修改实例「").append(version.getVersionName()).append("」的 ").append(key).append("。\n")
        append("修改前：").append(before).append('\n')
        append("修改后：").append(after)
        if (before == after && key != "summary") {
            append("\n⚠️ 回读结果与修改前相同，修改可能没有生效，请用 get_instance_config 再确认一次。")
        }
    }
}

private fun setGameOptionTool() = aiTool(
    name = "set_game_option",
    description = """
        修改某个实例的**游戏内设置**（就是 options.txt 里的那些键），只动你指定的那一行。

        常见键名（区分大小写，值按游戏真实格式写；不确定就先 get_instance_config 看当前值）：
        - 语言 lang（例如 "zh_cn" / "en_us"）
        - 视距 renderDistance（2 ~ 32 个区块）
        - GUI 缩放 guiScale（0 = 自动，1 ~ 4）
        - 视角 fov（归一化值；1.0 = 默认 70°，范围约 0.5 ~ 2.0）
        - 帧率上限 maxFps（例如 60、120、260）
        - 全屏 fullscreen（true / false）
        - 分辨率 overrideWidth / overrideHeight（像素）
        - 自动跳跃 autoJump（true / false）
        - 粒子效果 particles（"all" / "decreased" / "minimal"）
        - 图形模式 graphics（"fancy" / "fast" / "fabulous"）
          —— 内部会写成游戏真实键 `graphicsMode`（fancy=0 / fast=1 / fabulous=2）

        不想改值、只是想删掉某一项（恢复到游戏默认）时，把 value 传空字符串。
        修改前会自动备份为 options.txt.bak，改完会回读校验。
    """.trimIndent(),
    parameters = AIToolSchema.objectSchema(
        properties = mapOf(
            "instance" to AIToolSchema.string("实例名称；不传则使用当前选中的实例"),
            "key" to AIToolSchema.string("options.txt 里的键名，例如 renderDistance"),
            "value" to AIToolSchema.string("新的值；传空字符串表示删除该键（恢复默认）"),
        ),
        required = listOf("key", "value"),
    ),
    risk = AIToolRisk.WRITE,
) { args, ctx ->
    val version = AIToolSupport.resolveVersion(args.str("instance"), ctx)
    val key = args.str("key") ?: throw IllegalArgumentException("缺少 key")
    require(key.matches(Regex("^[A-Za-z0-9_.-]+$"))) {
        "键名只能包含字母、数字、下划线、点和短横线：$key"
    }
    val rawValue = args.strOrEmpty("value")
        ?: throw IllegalArgumentException("缺少 value（要删除请传空字符串）")

    val file = File(version.getGameDir(), "options.txt")
    val existing = if (file.exists()) file.readLines() else emptyList()
    val oldLine = existing.firstOrNull { it.substringBefore(':') == key }

    val result = if (rawValue.isEmpty()) {
        if (oldLine == null) return@aiTool "options.txt 里本来就没有 $key，不需要删除。"
        existing.filterNot { it.substringBefore(':') == key }
    } else {
        val newLine = "$key:$rawValue"
        if (oldLine == null) existing + newLine
        else existing.map { if (it.substringBefore(':') == key) newLine else it }
    }

    //备份原文件（只留一份，避免把目录塞满）
    if (file.exists()) {
        runCatching { file.copyTo(File(file.parentFile, "options.txt.bak"), overwrite = true) }
    }
    file.parentFile?.mkdirs()
    file.writeText(result.joinToString("\n").let { if (it.isEmpty()) it else "$it\n" })

    //回读校验
    val reloaded = file.readLines().firstOrNull { it.substringBefore(':') == key }
    buildString {
        append("已修改实例「").append(version.getVersionName()).append("」的 options.txt：").append(key).append('\n')
        append("修改前：").append(oldLine ?: "（不存在）").append('\n')
        append("修改后：").append(reloaded ?: "（已删除，游戏会使用默认值）").append('\n')
        append("文件：").append(file.absolutePath)
        append("\n注意：游戏运行中修改，退出游戏后可能被游戏自己的设置覆盖；建议在没进游戏时改。")
    }
}

// ─────────────────────────────────────────────────────────────

/** 往「启动配置」里追加一行：`  标签：值  —— 说明` */
private fun StringBuilder.appendConfigLine(label: String, value: String, note: String) {
    append("  ").append(label).append("：").append(value)
    if (note.isNotBlank()) append("  —— ").append(note)
    append('\n')
}

/** 图形 API 的人话值：既显示当前值也带上取值说明用的机器名 */
private fun graphicsApiText(config: VersionConfig): String {
    val api = config.graphicsApi ?: return "（跟随全局设置）"
    return when (api) {
        GraphicsApi.DEFAULT -> "default（跟随游戏设定）"
        GraphicsApi.OPENGL -> "opengl（强制 OpenGL）"
        GraphicsApi.VULKAN -> "vulkan（强制 Vulkan）"
        //DEFAULT_OPENGL 与 OPENGL 共用 displayName，但存储名不同，分开写清楚
        GraphicsApi.DEFAULT_OPENGL -> "default_opengl（默认 OpenGL，游戏设过就不覆盖）"
    }
}

private fun rendererChoices(): List<Pair<String, String>> {
    runCatching { Renderers.init() }
    val real = runCatching {
        Renderers.getRenderers().map { it.getUniqueIdentifier() to it.getRendererName() }
    }.getOrElse { emptyList() }
    return listOf(AutoRenderer.IDENTIFIER to "自动") + real
}

private fun settingStateText(state: SettingState?): String = when (state) {
    SettingState.ENABLE -> "开启（on）"
    SettingState.DISABLE -> "关闭（off）"
    else -> "跟随全局（follow）"
}

private fun parseSettingState(value: String): SettingState = when (value.trim().lowercase()) {
    "follow", "follow_global", "global", "默认", "跟随" -> SettingState.FOLLOW_GLOBAL
    "on", "true", "enable", "enabled", "开", "开启" -> SettingState.ENABLE
    "off", "false", "disable", "disabled", "关", "关闭" -> SettingState.DISABLE
    else -> throw IllegalArgumentException("只接受 follow / on / off（也接受 跟随 / 开 / 关）")
}

/** 只读地描述某个键的当前值，用于「修改前 / 修改后」对比 */
private fun describeKey(config: VersionConfig, key: String): String = when (key) {
    "renderer" -> config.renderer.ifBlank { "（空 = 跟随全局）" }
    "driver" -> config.driver.ifBlank { "（空 = 跟随全局）" }
    "graphics_api" -> config.graphicsApi?.name ?: "（未设置）"
    "java_runtime" -> config.javaRuntime.ifBlank { "（空 = 跟随全局）" }
    "jvm_args" -> config.jvmArgs.ifBlank { "（空 = 跟随全局）" }
    "ram_mb" -> config.ramAllocation.toString()
    "isolation" -> settingStateText(config.isolationType)
    "skip_integrity_check" -> settingStateText(config.skipGameIntegrityCheck)
    "control_layout" -> config.control.ifBlank { "（空 = 跟随全局）" }
    "custom_game_path" -> config.customPath.ifBlank { "（空 = 未设置）" }
    "server_ip" -> config.serverIp.ifBlank { "（空 = 未设置）" }
    "summary" -> config.versionSummary.ifBlank { "（空）" }
    else -> "（未知）"
}

/** options.txt 的常用设置摘要 */
private fun describeOptionsFile(file: File): String {
    if (!file.exists()) return "  （还没有 options.txt：这个实例要么没进过游戏，要么游戏目录不是这个）\n"
    val lines = runCatching { file.readLines() }.getOrElse {
        return "  （读取 options.txt 失败：${it.message}）\n"
    }
    //⚠️ 这里必须用 **游戏真实键名**：图形模式是 `graphicsMode`（0=fancy/1=fast/2=fabulous），
    //`particles` 与 `fov` 也都是数字/归一化浮点，不是人话字符串。
    val want = listOf(
        "lang", "renderDistance", "guiScale", "fov", "maxFps", "fullscreen",
        "graphicsMode", "particles", "overrideWidth", "overrideHeight", "autoJump",
    )
    val map = lines.mapNotNull { line ->
        val idx = line.indexOf(':')
        if (idx <= 0) null else line.substring(0, idx) to line.substring(idx + 1)
    }.toMap()

    //每个键一句说明：改之前知道单位与合法值，别照抄人话（例如 graphics 不是真实键）
    val notes = mapOf(
        "lang" to "语言代码",
        "renderDistance" to "视距，2~32 区块",
        "guiScale" to "GUI 缩放，0=自动，1~4",
        "fov" to "视角，归一化，1.0=默认 70°",
        "maxFps" to "帧率上限",
        "fullscreen" to "全屏 true/false",
        "graphicsMode" to "图形模式 0=fancy / 1=fast / 2=fabulous",
        "particles" to "粒子 0=all / 1=decreased / 2=minimal",
        "overrideWidth" to "渲染宽度（像素）",
        "overrideHeight" to "渲染高度（像素）",
        "autoJump" to "自动跳跃 true/false",
    )

    return buildString {
        for (key in want) {
            val raw = map[key]
            val pretty = when {
                raw == null -> "（默认）"
                key == "graphicsMode" -> when (raw.trim()) {
                    "0" -> "0（fancy 精美）"
                    "1" -> "1（fast 流畅）"
                    "2" -> "2（fabulous 极致）"
                    else -> raw
                }
                key == "particles" -> when (raw.trim()) {
                    "0" -> "0（all 全部）"
                    "1" -> "1（decreased 减少）"
                    "2" -> "2（minimal 最少）"
                    else -> raw
                }
                key == "fov" -> raw + "（归一化，1.0 = 默认 70°）"
                else -> raw
            }
            append("  ").append(key).append(" = ").append(pretty)
            notes[key]?.let { append("  —— ").append(it) }
            append('\n')
        }
        append("  （共 ").append(lines.size).append(" 行，文件：").append(file.absolutePath).append("）")
    }
}
