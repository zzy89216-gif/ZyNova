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
 */

package com.movtery.zalithlauncher.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.halilibo.richtext.commonmark.CommonMarkdownParseOptions
import com.halilibo.richtext.commonmark.CommonmarkAstNodeParser
import com.halilibo.richtext.markdown.node.AstNode
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.copyAssetFile
import com.movtery.zalithlauncher.game.home.CustomHomePageStore
import com.movtery.zalithlauncher.game.home.CustomHomePageType
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomePageType
import com.movtery.zalithlauncher.ui.code_editor.EditorState
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.screens.main.custom_home.MarkdownBlock
import com.movtery.zalithlauncher.ui.screens.main.custom_home.parseMarkdownBlocks
import com.movtery.zalithlauncher.utils.isInGreaterChina
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.fetchStringFromUrl
import com.movtery.zalithlauncher.utils.string.isEmptyOrBlank
import com.movtery.zalithlauncher.utils.string.toUuid
import io.github.rosemoe.sora.text.Content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.commons.io.FileUtils
import java.io.File
import java.util.concurrent.TimeUnit

private const val TAG = "HomePageVM"

class HomePageViewModel : ViewModel() {
    private val nodeParser = CommonmarkAstNodeParser(
        options = CommonMarkdownParseOptions.Default
    )
    private fun parseMarkdown(content: String): AstNode {
        return nodeParser.parse(content)
    }

    private val _pageState = MutableStateFlow<HomePageState>(HomePageState.Loading)
    /** 启动器主页状态 */
    val pageState = _pageState.asStateFlow()

    private val _pageOp = MutableStateFlow<HomePageOperation>(HomePageOperation.None)
    /** 启动器主页操作流 */
    val pageOp = _pageOp.asStateFlow()

    private val _editorState = MutableStateFlow<EditorState>(EditorState.Loading)
    /** 主页编辑器状态 */
    val editorState = _editorState.asStateFlow()

    fun updateOperation(
        operation: HomePageOperation
    ) {
        _pageOp.update { operation }
    }

    private var reloadJob: Job? = null
    /**
     * 重载主页
     */
    fun reloadPage(force: Boolean = false) {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch {
            _pageState.update { HomePageState.Loading }
            val type = AllSettings.homePageType.getValue()
            when (type) {
                HomePageType.Blank -> {
                    _pageState.update { HomePageState.Blank }
                }
                HomePageType.Cards -> {
                    //卡片主页的数据在进入主页时按需加载
                    _pageState.update { HomePageState.Cards }
                }
                HomePageType.FromLocal -> {
                    val page = reloadPageFromLocal()
                    _pageState.update { HomePageState.None(page) }
                }
                HomePageType.FromURL -> {
                    val page = reloadPageFromURL(force)
                    _pageState.update { HomePageState.None(page) }
                }
                HomePageType.Custom -> {
                    //多页面自定义主页：渲染「当前页面」，形式与旧的本地 / 网络主页完全一致
                    val page = CustomHomePageStore.currentPage()
                    val blocks = when {
                        page == null -> emptyList()
                        page.type == CustomHomePageType.Url -> reloadMarkdownFromURL(page.url, force)
                        else -> withContext(Dispatchers.IO) {
                            runCatching {
                                parseMarkdownBlocks(page.content, ::parseMarkdown)
                            }.onFailure { e ->
                                if (e is CancellationException) throw e
                                Logger.warning(TAG, "Failed to parse the custom home page content!", e)
                            }.getOrDefault(emptyList())
                        }
                    }
                    _pageState.update { HomePageState.None(blocks) }
                }
            }
            reloadJob = null
        }
    }

    private val localPageFile: File get() = File(PathManager.DIR_FILES_EXTERNAL, "home_page.md")
    /** 本地主页文件是否存在 */
    fun isLocalExists(): Boolean = localPageFile.exists()

    /**
     * 从本地文件加载主页内容
     */
    private suspend fun reloadPageFromLocal(): List<MarkdownBlock> {
        val file = localPageFile
        return if (file.exists() && file.isFile) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val content = file.readText()
                    parseMarkdownBlocks(content, ::parseMarkdown)
                }.onFailure { e ->
                    if (e is CancellationException) return@onFailure
                    Logger.warning(TAG, "Failed to load the homepage from the local device!", e)
                }.getOrDefault(emptyList())
            }
        } else {
            emptyList()
        }
    }

    private var genJob: Job? = null
    /** 生成示例文档主页 */
    fun genDocPage(
        context: Context
    ) {
        genJob?.cancel()
        genJob = viewModelScope.launch(Dispatchers.IO) {
            _pageState.update { HomePageState.Loading }
            runCatching {
                if (localPageFile.exists()) {
                    //删除本地的主页文件后，再解压
                    FileUtils.deleteQuietly(localPageFile)
                }
                val isChinese = isInGreaterChina()
                context.copyAssetFile(
                    fileName = if (isChinese) {
                        "home_page/doc_page_zh.md"
                    } else {
                        "home_page/doc_page_en.md"
                    },
                    output = localPageFile,
                    overwrite = true //以防解压失败
                )
            }.onFailure { e ->
                Logger.warning(TAG, "Failed to extract the document homepage from Assets!", e)
            }
            genJob = null
            reloadPage(true)
        }
    }

    private var localEditorJob: Job? = null

    /**
     * 编辑器当前编辑的目标页面 id。
     *
     * - `null`：编辑旧版单页本地主页 `home_page.md`（FromLocal 选项继续可用）；
     * - 非空：编辑「自定义主页（多页面）」里的这一页，保存时写回 `CustomHomePageStore`。
     */
    private var editorCustomPageId: String? = null

    /**
     * 加载本地主页编辑器（旧版单页 home_page.md）
     */
    fun loadLocalEditor() {
        editorCustomPageId = null
        localEditorJob?.cancel()
        localEditorJob = viewModelScope.launch {
            _editorState.update { EditorState.Loading }
            //加载本地主页文件
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    if (localPageFile.exists()) {
                        localPageFile.readText()
                    } else {
                        ""
                    }
                }.getOrDefault("")
            }
            val soraContent = Content(content)
            _editorState.update {
                EditorState.Success(soraContent)
            }
        }
    }

    /**
     * 加载「自定义主页（多页面）」的编辑器
     *
     * @param pageId 目标页面 id；不传时使用当前选中的页面
     */
    fun loadCustomEditor(pageId: String? = null) {
        val page = CustomHomePageStore.page(pageId) ?: CustomHomePageStore.currentPage() ?: return
        //网络链接类型的内容由网络提供，不在本地编辑器里改（改链接去主页管理页）
        if (page.type == CustomHomePageType.Url) return

        editorCustomPageId = page.id
        localEditorJob?.cancel()
        localEditorJob = viewModelScope.launch {
            _editorState.update { EditorState.Loading }
            _editorState.update {
                EditorState.Success(Content(page.content))
            }
        }
    }

    private var saveEditorJob: Job? = null

    /**
     * 保存编辑器内容
     *
     * 按进入编辑器时的目标写回：旧版单页写到 `home_page.md`，
     * 自定义主页写到对应的页面条目。页面在编辑期间被删除时不会凭空写回。
     */
    fun saveEditor(
        context: Context
    ) {
        val targetPageId = editorCustomPageId
        if (targetPageId == null) {
            localEditorSave(context)
            return
        }

        val state = _editorState.value
        if (state !is EditorState.Success) return
        val content = state.content.toString()
        saveEditorJob?.cancel()
        saveEditorJob = viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                if (CustomHomePageStore.page(targetPageId) == null) {
                    Logger.warning(TAG, "The custom home page being edited no longer exists: $targetPageId")
                } else {
                    CustomHomePageStore.updateContent(targetPageId, content)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            context,
                            R.string.generic_saved,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    reloadPage(true)
                }
            }.onFailure { e ->
                Logger.warning(TAG, "Failed to save the custom home page!", e)
            }

            saveEditorJob = null
        }
    }

    /**
     * 保存编辑器内主页到本地文件（旧版单页）
     */
    fun localEditorSave(
        context: Context
    ) {
        val state = _editorState.value
        if (state !is EditorState.Success) return
        val content = state.content.toString()
        saveEditorJob?.cancel()
        saveEditorJob = viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                localPageFile.writeText(content)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        R.string.generic_saved,
                        Toast.LENGTH_SHORT
                    ).show()
                }
                reloadPage(true)
            }.onFailure { e ->
                Logger.warning(TAG, "Failed to save the homepage to the local file!", e)
            }

            saveEditorJob = null
        }
    }

    /**
     * 从网络地址加载旧版单页主页（[AllSettings.homePageURL]）
     * @param force 是否强制重新缓存远端主页
     */
    private suspend fun reloadPageFromURL(
        force: Boolean = false
    ): List<MarkdownBlock> = reloadMarkdownFromURL(AllSettings.homePageURL.getValue(), force)

    /**
     * 从指定的网络地址加载 Markdown 主页
     *
     * 旧版单页（FromURL）与自定义主页里的网络类型页面共用这一条链路，
     * 缓存键仍然按「链接」生成，所以两种入口的内容互不干扰。
     *
     * @param url Markdown 内容地址
     * @param force 是否强制重新缓存远端主页
     */
    private suspend fun reloadMarkdownFromURL(
        url: String,
        force: Boolean = false
    ): List<MarkdownBlock> = withContext(Dispatchers.IO) {
        if (url.isEmptyOrBlank()) return@withContext emptyList()

        val url0 = url.trim()
        val localUuid = url0.toUuid().toString().replace("-", "")
        val localFile = File(PathManager.DIR_CACHE_HOME_PAGE, localUuid)

        //使用特定的文件来记录缓存时间
        val timeFile = File(PathManager.DIR_CACHE_HOME_PAGE, "$localUuid.time")

        runCatching {
            if (!force && localFile.exists() && timeFile.exists()) {
                val localTime = timeFile.readText().toLongOrNull() ?: 0L
                val currentTime = System.currentTimeMillis()
                if (currentTime - localTime <= TimeUnit.MINUTES.toMillis(30L)) {
                    //若时间未超过半小时，则不刷新缓存
                    //直接读取文件
                    val content = localFile.readText()
                    return@withContext parseMarkdownBlocks(content, ::parseMarkdown)
                }
            }

            val content = fetchStringFromUrl(url)
            //缓存主页文件
            runCatching {
                localFile.writeText(content)
                //同步记录当前的系统时间到时间标识文件
                timeFile.writeText(System.currentTimeMillis().toString())
            }.onFailure { e ->
                Logger.warning(TAG, "Failed to cache to local file!", e)
            }

            parseMarkdownBlocks(content, ::parseMarkdown)
        }.getOrElse { e ->
            if (e is CancellationException) throw e
            Logger.warning(TAG, "Failed to retrieve the homepage from the network!", e)

            //如果远端加载失败，尝试回退到本地已有的缓存
            if (localFile.exists()) {
                runCatching {
                    val content = localFile.readText()
                    parseMarkdownBlocks(content, ::parseMarkdown)
                }.onFailure { e ->
                    Logger.warning(TAG, "Failed to load the homepage from the cache!", e)
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }
        }
    }

    init {
        //旧版单页配置迁移成「默认主页」条目（只做一次，旧文件与旧设置保持原样）
        runCatching { CustomHomePageStore.ensureMigrated() }
            .onFailure { e ->
                Logger.warning(TAG, "Failed to migrate the legacy home page configuration", e)
            }
        reloadPage(false)
    }

    override fun onCleared() {
        _pageState.value = HomePageState.Blank
        reloadJob?.cancel()
        reloadJob = null
        genJob?.cancel()
        genJob = null
        localEditorJob?.cancel()
        localEditorJob = null
        saveEditorJob?.cancel()
        saveEditorJob = null
    }
}

/** 启动器主页状态 */
sealed interface HomePageState {
    /** 加载中 */
    data object Loading : HomePageState
    /** 加载完成，展示主页 */
    data class None(val page: List<MarkdownBlock>) : HomePageState
    /** 空白主页 */
    data object Blank : HomePageState
    /** 卡片式主页 */
    data object Cards : HomePageState
}

/** 启动器主页操作状态 */
sealed interface HomePageOperation {
    data object None : HomePageOperation
    /** 警告用户将要覆盖本地已有的主页文件 */
    data object WarningOverwrite : HomePageOperation
}

/**
 * 启动器主页操作流程
 * @param onGenDocPage 用户确定要覆盖本地主页
 */
@Composable
fun HomePageOperation(
    operation: HomePageOperation,
    onChange: (HomePageOperation) -> Unit,
    onGenDocPage: () -> Unit
) {
    when (operation) {
        HomePageOperation.None -> {}
        HomePageOperation.WarningOverwrite -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_warning),
                text = stringResource(R.string.settings_launcher_home_page_type_local_gen_doc_exists),
                onDismiss = {
                    onChange(HomePageOperation.None)
                },
                onConfirm = {
                    onGenDocPage()
                    onChange(HomePageOperation.None)
                }
            )
        }
    }
}

val LocalHomePageViewModel = compositionLocalOf<HomePageViewModel> {
    error("No HomePageViewModel provided")
}