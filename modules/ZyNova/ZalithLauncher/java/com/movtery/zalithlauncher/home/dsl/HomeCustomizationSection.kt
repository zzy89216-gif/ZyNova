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

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.fragment.app.FragmentActivity
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.plugin.PluginAuth
import com.movtery.zalithlauncher.plugin.PluginManager
import com.movtery.zalithlauncher.ui.components.BackgroundCard

/**
 * 自定义主页与首界面外壳设置区（实验性，挂在插件设置页）。
 * 普通用户：一键套预设；进阶：导入/导出/粘贴 JSON，保存前可预览。
 * 只改首界面，下载/设置等二级页面保持官方布局。
 */
@Composable
fun HomeCustomizationSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    //存储静态初始化/读盘失败只降级为默认主页，不带崩插件页
    LaunchedEffect(Unit) { runCatching { HomeDslStore.init(context) } }
    val activeFlow = remember {
        runCatching { HomeDslStore.active }.getOrNull()
    }
    val active by activeFlow?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf<ActiveHomeLayout?>(null) }
    val templates = remember {
        runCatching { HomeDsl.TEMPLATES }.getOrDefault(emptyList())
    }
    var showEditor by remember { mutableStateOf(false) }
    var editorText by remember { mutableStateOf("") }
    var editorError by remember { mutableStateOf<String?>(null) }
    var showPreview by remember { mutableStateOf(false) }

    fun apply(json: String) {
        runCatching { HomeDslStore.setUserLayout(context, json) }
            .onSuccess { layout ->
                val warning = layout.warnings.joinToString(" ")
                Toast.makeText(
                    context,
                    context.getString(R.string.home_dsl_applied, layout.name) +
                        if (warning.isNotBlank()) "\n$warning" else "",
                    Toast.LENGTH_LONG
                ).show()
                showEditor = false
                editorError = null
            }
            .onFailure { e ->
                editorError = e.message
                Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
            }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val bytes = input.readBytes()
                require(bytes.size <= HomeDsl.MAX_BYTES) {
                    "文件太大了（上限 ${HomeDsl.MAX_BYTES / 1024}KB）。"
                }
                String(bytes, Charsets.UTF_8)
            } ?: error("打不开这个文件。")
        }.onSuccess { apply(it) }
            .onFailure {
                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
            }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val json = HomeDslStore.currentUserJson() ?: HomeDsl.TEMPLATE_MINIMAL
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("写不了这个文件。")
        }.onFailure {
            Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
    BackgroundCard(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.home_dsl_section_title) +
                    "（实验性）",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = stringResource(R.string.home_dsl_section_summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = when (val current = active) {
                    null -> stringResource(R.string.home_dsl_current_default)
                    is ActiveHomeLayout.Plugin -> stringResource(
                        R.string.home_dsl_plugin_active, current.label
                    )
                    is ActiveHomeLayout.User -> stringResource(
                        R.string.home_dsl_current, current.label
                    )
                },
                style = MaterialTheme.typography.bodySmall
            )
            //预设一键套用：两列按钮，普通用户不用碰 JSON
            templates.chunked(2).forEach { rowTemplates ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowTemplates.forEach { (name, json) ->
                        OutlinedButton(
                            onClick = { apply(json) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(name, maxLines = 1)
                        }
                    }
                    if (rowTemplates.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        importLauncher.launch(
                            arrayOf("application/json", "text/plain", "*/*")
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.home_dsl_import), maxLines = 1) }
                OutlinedButton(
                    onClick = { exportLauncher.launch("zynova-home.json") },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.home_dsl_export), maxLines = 1) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        editorText = HomeDslStore.currentUserJson()
                            ?: HomeDsl.TEMPLATE_MINIMAL
                        editorError = null
                        showPreview = false
                        showEditor = true
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.home_dsl_edit), maxLines = 1) }
                Button(
                    onClick = {
                        HomeDslStore.clearUserLayout(context)
                        Toast.makeText(
                            context,
                            context.getString(R.string.home_dsl_restored),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.home_dsl_restore), maxLines = 1) }
            }
        }
    }
    PythonHomeSection()
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(R.string.home_dsl_edit_title)) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 520.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_dsl_edit_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = editorText,
                        onValueChange = {
                            editorText = it
                            editorError = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 300.dp),
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                    editorError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (showPreview) {
                        //预览用同一渲染器，按钮点了没动作，只看长相
                        DslHomePage(
                            active = ActiveHomeLayout.User(editorText, "预览"),
                            callbacks = HomeDslCallbacks(),
                            fallback = {
                                Text(
                                    text = stringResource(
                                        R.string.home_dsl_broken_generic
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showPreview = !showPreview }) {
                        Text(stringResource(R.string.home_dsl_preview))
                    }
                    Button(onClick = { apply(editorText) }) {
                        Text(stringResource(R.string.home_dsl_save))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text(stringResource(R.string.home_dsl_cancel))
                }
            }
        )
    }
}


    /**
     * Python 高级模式区：编辑/导入/导出 home.py，启用走警告+锁屏验密
     * （联网脚本单独警告），停用即回退默认首界面。
     * 解释器在官方 Python 支持插件进程里，主包不带运行时。
     */
    @Composable
    private fun PythonHomeSection() {
        val context = LocalContext.current
        LaunchedEffect(Unit) { runCatching { PythonHomeStore.init(context) } }
        val stateFlow = remember {
            runCatching { PythonHomeStore.state }.getOrNull()
        }
        if (stateFlow == null) {
            //Python 存储静态初始化失败：只降级这一区，插件页照常打开
            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.plugin_op_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
            return
        }
        val state by stateFlow.collectAsStateWithLifecycle()
        var showEditor by remember { mutableStateOf(false) }
        var editorText by remember { mutableStateOf("") }
        var showWarning by remember { mutableStateOf(false) }

        fun saveAndMaybeRun(script: String) {
            runCatching { PythonHomeStore.saveScript(context, script) }
                .onSuccess {
                    Toast.makeText(
                        context,
                        context.getString(R.string.python_home_saved_toast),
                        Toast.LENGTH_SHORT
                    ).show()
                    showEditor = false
                    if (PythonHomeStore.state.value.enabled) {
                        //脚本改了但联网声明变了：必须重新走警告验密
                        if (PythonHomeStore.declaresNetwork(script) !=
                            PythonHomeStore.state.value.allowNetwork
                        ) {
                            PythonHomeStore.setEnabled(context, false, false)
                            PluginManager.clearPythonHomeLayout()
                            showWarning = true
                        } else {
                            PluginManager.requestPythonHomeRun()
                        }
                    }
                }
                .onFailure {
                    Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                }
        }

        val importLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val bytes = input.readBytes()
                    require(bytes.size <= PythonHomeStore.MAX_SCRIPT_BYTES) {
                        "脚本太大了（上限 ${PythonHomeStore.MAX_SCRIPT_BYTES / 1024}KB）。"
                    }
                    String(bytes, Charsets.UTF_8)
                } ?: error("打不开这个文件。")
            }.onSuccess { saveAndMaybeRun(it) }
                .onFailure {
                    Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                }
        }
        val exportLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/x-python")
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(
                        PythonHomeStore.state.value.script
                            .toByteArray(Charsets.UTF_8)
                    )
                } ?: error("写不了这个文件。")
            }.onFailure {
                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
            }
        }

        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.python_home_title) + "（实验性）",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = stringResource(R.string.python_home_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (state.enabled) {
                        stringResource(
                            R.string.python_home_status_on,
                            if (state.runtimeConnected) {
                                ""
                            } else {
                                stringResource(
                                    R.string.python_home_runtime_missing
                                )
                            }
                        )
                    } else {
                        stringResource(R.string.python_home_status_off)
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                state.lastError?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            editorText = state.script
                            showEditor = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.python_home_edit), maxLines = 1)
                    }
                    if (state.enabled) {
                        Button(
                            onClick = {
                                PythonHomeStore.setEnabled(context, false, false)
                                PluginManager.clearPythonHomeLayout()
                                Toast.makeText(
                                    context,
                                    context.getString(
                                        R.string.python_home_disabled_toast
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                stringResource(R.string.python_home_disable),
                                maxLines = 1
                            )
                        }
                    } else {
                        Button(
                            onClick = { showWarning = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                stringResource(R.string.python_home_enable),
                                maxLines = 1
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            importLauncher.launch(
                                arrayOf("text/x-python", "text/plain", "*/*")
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.python_home_import), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { exportLauncher.launch("home.py") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.python_home_export), maxLines = 1)
                    }
                }
            }
        }

        if (showWarning) {
            val network = PythonHomeStore.declaresNetwork(state.script)
            AlertDialog(
                onDismissRequest = { showWarning = false },
                title = { Text(stringResource(R.string.python_home_warning_title)) },
                text = {
                    Text(
                        stringResource(
                            if (network) {
                                R.string.python_home_warning_network
                            } else {
                                R.string.python_home_warning
                            }
                        )
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        showWarning = false
                        val activity = context as? FragmentActivity
                        if (activity == null) {
                            Toast.makeText(
                                context,
                                "当前页面无法验密，请从设置页重试。",
                                Toast.LENGTH_LONG
                            ).show()
                            return@Button
                        }
                        PluginAuth.authenticate(
                            activity,
                            context.getString(R.string.python_home_verify_title),
                            context.getString(R.string.python_home_verify_subtitle)
                        ) { result ->
                            when (result) {
                                PluginAuth.Result.SUCCESS -> {
                                    PythonHomeStore.setEnabled(
                                        context, true, network
                                    )
                                    Toast.makeText(
                                        context,
                                        context.getString(
                                            R.string.python_home_enabled_toast
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    PluginManager.requestPythonHomeRun()
                                }
                                PluginAuth.Result.NO_LOCK_CREDENTIAL ->
                                    Toast.makeText(
                                        context,
                                        "设备没设锁屏密码，先去系统设置设一个再启用。",
                                        Toast.LENGTH_LONG
                                    ).show()
                                PluginAuth.Result.FAILED ->
                                    Toast.makeText(
                                        context, "验密没通过，未启用。",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            }
                        }
                    }) { Text(stringResource(R.string.python_home_enable)) }
                },
                dismissButton = {
                    TextButton(onClick = { showWarning = false }) {
                        Text(stringResource(R.string.home_dsl_cancel))
                    }
                }
            )
        }

        if (showEditor) {
            AlertDialog(
                onDismissRequest = { showEditor = false },
                title = { Text("home.py") },
                text = {
                    OutlinedTextField(
                        value = editorText,
                        onValueChange = { editorText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 220.dp, max = 420.dp),
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                },
                confirmButton = {
                    Button(onClick = { saveAndMaybeRun(editorText) }) {
                        Text(stringResource(R.string.home_dsl_save))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditor = false }) {
                        Text(stringResource(R.string.home_dsl_cancel))
                    }
                }
            )
        }
    }
