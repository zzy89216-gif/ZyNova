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

package com.movtery.zalithlauncher.home.dsl

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Python 高级模式脚本存储（实验性）。
 *
 * 路线选择：解释器不进主包。官方 Python 支持插件（独立 APK，
 * 内置 Chaquopy 运行时，见 examples/python-home-support）声明
 * python_home 能力，在它自己的进程里执行用户 home.py，
 * 把生成的布局 JSON 回给宿主校验渲染。主包体积零增长、
 * 签名与升级路径不变；代价是用户要多装一个支持插件，
 * 没装时 Python 模式明确报错并回退默认首界面，不假装能跑。
 *
 * 安全：脚本只拿到非敏感 ctx 数据，拿不到账号令牌/AI 密钥，
 * 默认无文件、无网络；脚本头写 `# zynova: network` 声明联网时，
 * 启用走单独警告 + 锁屏验密，宿主把 allow_network 标志传给
 * 运行时插件，由它在解释器层放行/拦截 socket。
 */
object PythonHomeStore {
    const val MAX_SCRIPT_BYTES = 256 * 1024
    const val MAX_STORE_BYTES = 64 * 1024

    private const val DIR_NAME = "home-dsl"
    private const val SCRIPT_FILE = "home.py"
    private const val META_FILE = "python-home.meta"
    private const val STORE_FILE = "python-home-store.json"

    //必须排在 _state 之前初始化：State 的默认 script 读它，
    //放后面时对象初始化顺序会让初始 State.script 实际为 null。
    /** 空白起步最小示例：改文字就能跑，不依赖模板。 */
    val DEFAULT_SCRIPT = """
        # home.py —— Python 高级模式（实验性，只改首界面）
        # 需要联网时把下一行取消注释，启用时会单独警告并验密：
        # zynova: network
        from zynova import home, ui

        home.sidebar(position="bottom",
                     items=["home", "instances", "download", "plugins", "settings"])
        home.launch_button(position="bottom_right", text="▶ 启动")

        @home.on_click("hello")
        def hello(ctx):
            home.store.set("clicks", home.store.get("clicks", 0) + 1)
            home.toast("点了 %d 次" % home.store.get("clicks", 0))

        def build(ctx):
            return ui.column([
                ui.title(ctx.greeting),
                ui.text("共 %d 个实例 · ZyNova %s" % (len(ctx.instances), ctx.version)),
                ui.button("点我计数", id="hello"),
                ui.recent(count=4),
                ui.instances(count=6, columns=3),
            ])

        home.page(build)
    """.trimIndent()

    data class State(
        val script: String = DEFAULT_SCRIPT,
        val enabled: Boolean = false,
        val allowNetwork: Boolean = false,
        /** 最近一次运行错误（人话，含行号），null 表示正常/未运行。 */
        val lastError: String? = null,
        /** 运行时插件是否已连接（由 PluginManager 回报）。 */
        val runtimeConnected: Boolean = false
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    @Volatile
    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        //filesDir 是平台类型，极端情况下可为 null：守卫住，
        //不置 initialized，下次进页面还能重试，不带崩插件页
        val filesDir = context.filesDir ?: return
        initialized = true
        val dir = File(filesDir, DIR_NAME)
        val scriptFile = File(dir, SCRIPT_FILE)
        val script = if (scriptFile.isFile &&
            scriptFile.length() in 1..MAX_SCRIPT_BYTES
        ) {
            runCatching { scriptFile.readText() }.getOrDefault(DEFAULT_SCRIPT)
        } else {
            DEFAULT_SCRIPT
        }
        val meta = runCatching {
            File(dir, META_FILE).readText().lines()
        }.getOrDefault(emptyList())
        _state.value = State(
            script = script,
            enabled = meta.getOrNull(0) == "1",
            allowNetwork = meta.getOrNull(1) == "1"
        )
    }

    /** 脚本是否声明联网：首行附近写 `# zynova: network`。 */
    fun declaresNetwork(script: String): Boolean =
        script.lineSequence().take(5).any {
            it.trim().lowercase().startsWith("# zynova:") &&
                it.contains("network", ignoreCase = true)
        }

    @Synchronized
    fun saveScript(context: Context, script: String) {
        require(script.toByteArray(Charsets.UTF_8).size <= MAX_SCRIPT_BYTES) {
            "脚本太大了（上限 ${MAX_SCRIPT_BYTES / 1024}KB）。"
        }
        val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
        File(dir, SCRIPT_FILE).writeText(script)
        _state.value = _state.value.copy(script = script, lastError = null)
    }

    @Synchronized
    fun setEnabled(context: Context, enabled: Boolean, allowNetwork: Boolean) {
        val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
        File(dir, META_FILE).writeText(
            "${if (enabled) 1 else 0}\n${if (allowNetwork) 1 else 0}\n"
        )
        _state.value = _state.value.copy(
            enabled = enabled,
            allowNetwork = allowNetwork,
            lastError = if (enabled) _state.value.lastError else null
        )
        if (!enabled) {
            //停用即撤销 Python 布局，回退用户 JSON 布局/默认首界面
            HomeDslStore.clearPluginLayout(PYTHON_RUNTIME_PACKAGE_HINT)
        }
    }

    fun setLastError(error: String?) {
        _state.value = _state.value.copy(lastError = error)
    }

    fun setRuntimeConnected(connected: Boolean) {
        _state.value = _state.value.copy(runtimeConnected = connected)
    }

    /** home.store 的持久化小状态（JSON 对象字符串），宿主保管、限大小。 */
    @Synchronized
    fun readStoreJson(context: Context): String {
        val file = File(File(context.filesDir, DIR_NAME), STORE_FILE)
        if (!file.isFile || file.length() > MAX_STORE_BYTES) return "{}"
        return runCatching { file.readText() }.getOrDefault("{}")
    }

    @Synchronized
    fun writeStoreJson(context: Context, json: String) {
        if (json.toByteArray(Charsets.UTF_8).size > MAX_STORE_BYTES) return
        val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
        runCatching { File(dir, STORE_FILE).writeText(json) }
    }

    /**
     * 运行时插件包名提示：停用时按此清布局。实际布局以运行时插件
     * 真实包名注册，PluginManager 停用/断开时也会清，这里是兜底。
     */
    const val PYTHON_RUNTIME_PACKAGE_HINT = "com.zynova.python.home"

}
