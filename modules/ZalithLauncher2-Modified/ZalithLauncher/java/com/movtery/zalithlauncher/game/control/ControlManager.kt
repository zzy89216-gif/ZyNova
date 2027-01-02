/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.game.control

import android.content.Context
import com.movtery.layer_controller.layout.ControlLayout
import com.movtery.layer_controller.layout.loadLayoutFromFile
import com.movtery.layer_controller.layout.loadLayoutFromFileUncheck
import com.movtery.layer_controller.layout.loadLayoutFromString
import com.movtery.layer_controller.observable.ObservableControlLayout
import com.movtery.layer_controller.utils.newRandomFileName
import com.movtery.layer_controller.utils.saveToFile
import com.movtery.zalithlauncher.context.copyAssetFile
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.utils.file.readString
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import org.apache.commons.io.FileUtils
import java.io.File
import java.io.InputStream

private const val TAG = "ControlManager"

/**
 * 控制布局管理者
 */
object ControlManager {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _dataList = MutableStateFlow<List<ControlData>>(emptyList())
    val dataList = _dataList.asStateFlow()

    private var currentJob: Job? = null

    private val _selectedLayout = MutableStateFlow<ControlData?>(null)
    /** 当前选择的控制布局 */
    val selectedLayout = _selectedLayout.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    /** 是否正在刷新控制布局 */
    val isRefreshing = _isRefreshing.asStateFlow()

    /**
     * 获取一个新的布局文件文件，名称随机
     */
    private fun getNewRandomFile() = File(PathManager.DIR_CONTROL_LAYOUTS, "${newRandomFileName()}.json")

    /**
     * 播种内置按键布局预设后刷新列表。
     *
     * 新用户（布局目录为空）得到全部 9 个内置预设、默认选中生存均衡，
     * 旧的内置默认布局已不再随包提供；老用户已有布局（旧默认、自定义、
     * 导入）一个不删不覆盖、当前选中不切走，只补他还没见过的那批新预设，
     * 删掉的旧预设不会被塞回；内容与上一版随包文件逐字节一致的未改旧
     * 预设自动刷新到新版（如摇杆加大），改过的不碰。规则见
     * [BuiltinControlPresets.plan]。
     *
     * @param context 访问assets的上下文
     */
    fun checkDefaultAndRefresh(context: Context) {
        scope.launch(Dispatchers.IO) {
            val existingFileNames = (PathManager.DIR_CONTROL_LAYOUTS.listFiles() ?: emptyArray())
                .filter { file ->
                    file.isFile && file.exists() && file.extension.equals("json", true)
                }
                .map { it.name }
                .toSet()
            // 已有预设文件算哈希，用来判断旧预设是否未改过（可自动刷新）
            val existingPresetSha256 = BuiltinControlPresets.presets
                .filter { it.fileName in existingFileNames && it.previousContentSha256.isNotEmpty() }
                .mapNotNull { preset ->
                    runCatching {
                        preset.fileName to sha256Hex(
                            File(PathManager.DIR_CONTROL_LAYOUTS, preset.fileName).readBytes()
                        )
                    }.getOrNull()
                }
                .toMap()
            val plan = BuiltinControlPresets.plan(
                existingFileNames = existingFileNames,
                seededVersion = AllSettings.builtinControlPresetsSeededVersion.getValue(),
                selectedFileName = AllSettings.controlLayout.getValue(),
                existingPresetSha256 = existingPresetSha256
            )
            if (plan.toCopy.isNotEmpty()) {
                unpackBuiltinPresets(context, plan.toCopy, overwrite = false)
            }
            if (plan.toRefresh.isNotEmpty()) {
                // 只覆盖哈希确认未改过的旧预设，改过的不在清单里
                unpackBuiltinPresets(context, plan.toRefresh, overwrite = true)
            }
            // 本轮要补/要刷新的都落地了才记播种完成；拷贝失败下次启动再补。
            // 用户删掉的旧预设不在本轮清单里，不会因为它缺席就永远记不上
            // 新版本号、进而把删掉的新预设又塞回来。
            val allSeeded = plan.toCopy.all { preset ->
                File(PathManager.DIR_CONTROL_LAYOUTS, preset.fileName).exists()
            } && plan.toRefresh.all { preset ->
                // 刷新落地后内容哈希不再是上一版的，才算真的刷上了
                runCatching {
                    sha256Hex(
                        File(PathManager.DIR_CONTROL_LAYOUTS, preset.fileName).readBytes()
                    ) != preset.previousContentSha256
                }.getOrDefault(false)
            }
            if (allSeeded) {
                AllSettings.builtinControlPresetsSeededVersion
                    .save(BuiltinControlPresets.SEED_VERSION)
            }
            plan.selectFileName?.let { AllSettings.controlLayout.save(it) }
            refresh()
        }
    }

    fun refresh() {
        currentJob?.cancel()
        currentJob = scope.launch(Dispatchers.IO) {
            _isRefreshing.update { true }

            _dataList.update { emptyList() }
            PathManager.DIR_CONTROL_LAYOUTS.listFiles()?.mapNotNull { file ->
                if (!(file.isFile && file.exists() && file.extension.equals("json", true))) return@mapNotNull null

                var isSupport = true
                val layout: ControlLayout = try {
                    loadLayoutFromFile(file)
                } catch (_: IllegalArgumentException) {
                    isSupport = false
                    runCatching {
                        loadLayoutFromFileUncheck(file)
                    }.onFailure { e ->
                        Logger.warning(TAG, "Failed to load control layout! file = $file", e)
                    }.getOrNull() ?: return@mapNotNull null
                } catch (e: Exception) {
                    Logger.warning(TAG, "Failed to load control layout! file = $file", e)
                    return@mapNotNull null
                }

                ControlData(
                    file = file,
                    controlLayout = ObservableControlLayout(layout),
                    isSupport = isSupport
                )
            }?.let { list ->
                _dataList.update {
                    list.sortedBy {
                        if (it.isSupport) it.controlLayout.info.name.default
                        else it.file.name
                    }
                }
            }
            checkSettings()

            _isRefreshing.update { false }
        }
    }

    /**
     * 检查并更新设置
     */
    private fun checkSettings() {
        val setting = AllSettings.controlLayout.getValue()

        // 选中有效就保持（老用户的旧默认/自定义布局不被切走）；
        // 选中失效时优先生存均衡预设，再退到第一个可用布局
        val chosenFileName = BuiltinControlPresets.chooseSelected(
            selectedFileName = setting,
            supportedFileNamesInOrder = _dataList.value
                .filter { it.isSupport }
                .map { it.file.name }
        )
        val layout = chosenFileName?.let { fileName ->
            _dataList.value.find { it.file.name == fileName && it.isSupport }
        }

        if (layout == null) {
            AllSettings.controlLayout.reset()
        } else if (layout.file.name != setting) {
            AllSettings.controlLayout.save(layout.file.name)
        }

        _selectedLayout.update { layout }
    }

    /**
     * 把内置预设从 assets 拷贝到布局目录。overwrite=false 时同名文件
     * 已存在（包括用户改过的预设）一律不覆盖；overwrite=true 只用于
     * 哈希确认未改过的旧预设刷新。
     */
    private suspend fun unpackBuiltinPresets(
        context: Context,
        presets: List<BuiltinControlPresets.Preset>,
        overwrite: Boolean
    ) = withContext(Dispatchers.IO) {
        presets.forEach { preset ->
            try {
                val file = File(PathManager.DIR_CONTROL_LAYOUTS, preset.fileName)
                context.copyAssetFile(fileName = preset.assetPath, output = file, overwrite = overwrite)
            } catch (e: Exception) {
                Logger.warning(TAG, "Failed to unpack builtin control preset ${preset.fileName}", e)
            }
        }
    }

    /** 内容 SHA-256（小写十六进制），判断旧预设是否未改过用。 */
    private fun sha256Hex(bytes: ByteArray): String =
        java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    /**
     * 选择控制布局
     */
    fun selectControl(data: ControlData) {
        if (!data.file.exists() || !data.isSupport) return
        AllSettings.controlLayout.save(data.file.name)
        _selectedLayout.update { data }
    }

    /**
     * 在协程内删除控制布局
     */
    fun deleteControl(data: ControlData) {
        scope.launch(Dispatchers.IO) {
            if (!data.file.exists()) return@launch
            FileUtils.deleteQuietly(data.file)
            refresh()
        }
    }

    /**
     * 在协程内保存控制布局的数据
     */
    fun saveControl(
        data: ControlData,
        submitError: (Exception) -> Unit
    ) {
        scope.launch(Dispatchers.IO) {
            if (!data.file.exists()) {
                refresh()
                return@launch
            }
            val layout = data.controlLayout.pack()
            try {
                layout.saveToFile(data.file)
            } catch (e: Exception) {
                submitError(e)
                //保存失败时不再删除原有布局文件，避免用户布局直接丢失（上游 5168dc20 修复）
            }
            refresh()
        }
    }

    /**
     * 尝试导入控制布局
     */
    suspend fun importControl(
        inputStream: InputStream,
        onSerializationError: (Exception) -> Unit,
        catchedError: (Exception) -> Unit,
        onFinished: () -> Unit = {},
    ) = withContext(Dispatchers.IO) {
        val file = getNewRandomFile()
        try {
            inputStream.use { stream ->
                val jsonString = stream.readString()
                val layout = loadLayoutFromString(jsonString)
                layout.saveToFile(file)
            }
            onFinished()
        } catch (e: SerializationException) {
            FileUtils.deleteQuietly(file)
            onSerializationError(e)
        } catch (e: Exception) {
            FileUtils.deleteQuietly(file)
            catchedError(e)
        }
    }
}