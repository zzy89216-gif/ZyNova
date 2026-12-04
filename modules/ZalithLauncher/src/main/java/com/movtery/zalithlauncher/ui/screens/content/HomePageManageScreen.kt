/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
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

package com.movtery.zalithlauncher.ui.screens.content

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.getFileName
import com.movtery.zalithlauncher.context.readAssetFile
import com.movtery.zalithlauncher.game.home.CustomHomePage
import com.movtery.zalithlauncher.game.home.CustomHomePageStore
import com.movtery.zalithlauncher.game.home.CustomHomePageType
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomePageType
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.SimpleListDialog
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.navigateTo
import com.movtery.zalithlauncher.utils.isInGreaterChina
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.viewmodel.LocalHomePageViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

private const val TAG = "HomePageManageScreen"

/** 新建自定义主页的三种来源 */
private enum class CreateSource(
    val titleRes: Int,
    val descRes: Int
) {
    File(R.string.home_page_manage_source_file, R.string.home_page_manage_source_file_desc),
    Url(R.string.home_page_manage_source_url, R.string.home_page_manage_source_url_desc),
    Blank(R.string.home_page_manage_source_blank, R.string.home_page_manage_source_blank_desc)
}

/** 自定义主页行上的操作 */
private enum class PageAction {
    SetCurrent,
    EditContent,
    EditUrl,
    ImportFile,
    CopyDoc,
    Rename,
    Delete
}

/** 从文件导入的目标：已有页面，或导入成一个新页面 */
private sealed interface FileImportTarget {
    /** 重新导入到已有页面（覆盖该页内容） */
    data class Existing(val pageId: String) : FileImportTarget

    /** 导入后按文件名新建一个页面 */
    data object NewPage : FileImportTarget
}

/**
 * 主页管理页（独立全屏页面）
 *
 * 28.5.1 起原来的「资讯卡片管理弹窗」搬到这里，同时新增了自定义主页（多页面）管理：
 * - 资讯卡片：复用 [HomeFeedManageContent]（拖动排序 / 隐藏 / 删除 / 加回）；
 * - 自定义主页：新增（文件导入 / 链接导入 / 空白）、重命名、删除、设为当前、
 *   编辑内容（本地 Markdown）、复制示例文档、修改链接。
 *
 * 入口有两个：设置 → 基础设置 → 主页，以及卡片式主页顶部的入口卡片。
 * 页面用 `NormalNavKey.HomePageManage` 走主界面导航栈，返回键回到进入前的页面。
 */
@Composable
fun HomePageManageScreen(
    backStackViewModel: ScreenBackStackViewModel,
) {
    val context = LocalContext.current
    val homePageViewModel = LocalHomePageViewModel.current
    val scope = rememberCoroutineScope()

    //兜底：正常情况下 HomePageViewModel 初始化时已经迁移过旧版单页配置
    LaunchedEffect(Unit) {
        CustomHomePageStore.ensureMigrated()
    }

    /** 主页数据变化后重新渲染主页（当前页可能被改掉） */
    fun reloadHome() {
        homePageViewModel.reloadPage()
    }

    /** 设为当前页面并让主页立即切换 */
    fun setCurrent(page: CustomHomePage) {
        CustomHomePageStore.setCurrent(page.id)
        reloadHome()
    }

    /** 打开本地 Markdown 编辑器编辑这一页 */
    fun openEditor(page: CustomHomePage) {
        if (page.type == CustomHomePageType.Url) return
        setCurrent(page)
        homePageViewModel.loadCustomEditor(page.id)
        backStackViewModel.mainScreen.navigateTo(NormalNavKey.HomePageEditor)
    }

    //新增方式选择 / 各类对话框状态
    var showCreateChooser by remember { mutableStateOf(false) }
    var createBlankDialog by remember { mutableStateOf(false) }
    var createUrlDialog by remember { mutableStateOf(false) }
    var blankName by remember { mutableStateOf("") }
    var blankUseSample by remember { mutableStateOf(false) }
    var urlName by remember { mutableStateOf("") }
    var urlValue by remember { mutableStateOf("") }
    var urlIsError by remember { mutableStateOf(false) }

    var renameTarget by remember { mutableStateOf<CustomHomePage?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<CustomHomePage?>(null) }
    var copyDocTarget by remember { mutableStateOf<CustomHomePage?>(null) }
    var urlEditTarget by remember { mutableStateOf<CustomHomePage?>(null) }
    var urlEditValue by remember { mutableStateOf("") }
    var urlEditIsError by remember { mutableStateOf(false) }
    var menuPageId by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<FileImportTarget?>(null) }

    val defaultPageName = stringResource(R.string.custom_home_default_page_name)

    /** 把选中的 Markdown 文件内容写进目标页面（导入时即复制内容，之后原文件删了也不影响） */
    fun handlePickedFile(uri: Uri) {
        val target = pendingImport
        pendingImport = null
        if (target == null) return

        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        ?: throw IOException("failed to open the selected file")
                    if (text.isBlank()) {
                        throw IOException(context.getString(R.string.home_page_manage_import_empty))
                    }
                    text
                }
            }

            result.onSuccess { text ->
                when (target) {
                    is FileImportTarget.Existing -> {
                        CustomHomePageStore.updateContent(target.pageId, text)
                        val name = CustomHomePageStore.page(target.pageId)?.name
                            ?.ifBlank { defaultPageName }
                            ?: defaultPageName
                        Toast.makeText(
                            context,
                            context.getString(R.string.home_page_manage_import_success, name),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is FileImportTarget.NewPage -> {
                        val pickedName = context.getFileName(uri)?.trim().orEmpty()
                        val pageName = if (pickedName.isNotBlank()) {
                            pickedName.substringBeforeLast('.', pickedName)
                        } else {
                            defaultPageName
                        }
                        val page = CustomHomePageStore.add(
                            name = pageName,
                            type = CustomHomePageType.Local,
                            content = text
                        )
                        CustomHomePageStore.setCurrent(page.id)
                        Toast.makeText(
                            context,
                            context.getString(R.string.home_page_manage_import_success, pageName),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                reloadHome()
            }.onFailure { e ->
                Logger.warning(TAG, "Failed to import the Markdown file", e)
                Toast.makeText(
                    context,
                    context.getString(
                        R.string.home_page_manage_import_failed,
                        e.message ?: e.javaClass.simpleName
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    //系统文件选择器：不申请存储权限，只拿用户选中的那一个文件的读权限
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) {
            pendingImport = null
        } else {
            handlePickedFile(uri)
        }
    }

    /** 打开 Markdown 文件选择器 */
    fun pickMarkdownFile(target: FileImportTarget) {
        pendingImport = target
        filePicker.launch(
            arrayOf(
                "text/*",
                "text/markdown",
                "text/x-markdown",
                "application/octet-stream"
            )
        )
    }

    /** 复制内置示例文档到这一页 */
    fun copySampleDoc(page: CustomHomePage) {
        copyDocTarget = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val assetName = if (isInGreaterChina()) {
                        "home_page/doc_page_zh.md"
                    } else {
                        "home_page/doc_page_en.md"
                    }
                    context.readAssetFile(assetName)
                }
            }
            result.onSuccess { content ->
                CustomHomePageStore.updateContent(page.id, content)
                Toast.makeText(
                    context,
                    R.string.home_page_manage_copy_doc_done,
                    Toast.LENGTH_SHORT
                ).show()
                reloadHome()
            }.onFailure { e ->
                Logger.warning(TAG, "Failed to read the sample home page document", e)
                Toast.makeText(
                    context,
                    context.getString(
                        R.string.home_page_manage_import_failed,
                        e.message ?: e.javaClass.simpleName
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    BaseScreen(
        screenKey = NormalNavKey.HomePageManage,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        AnimatedColumn(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScrollWithBar(state = rememberScrollState())
                .padding(all = 12.dp),
            isVisible = isVisible
        ) { columnScope ->
            //资讯卡片管理
            AnimatedItem(columnScope) { yOffset ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_page_manage_section_feed),
                        style = MaterialTheme.typography.titleMedium
                    )
                    SettingsCardColumn(modifier = Modifier.fillMaxWidth()) {
                        SettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Single
                        ) {
                            Column(modifier = Modifier.padding(all = 16.dp)) {
                                HomeFeedManageContent()
                            }
                        }
                    }
                }
            }

            //自定义主页（多页面）
            AnimatedItem(columnScope) { yOffset ->
                val pages = CustomHomePageStore.pages()
                val currentId = CustomHomePageStore.currentId()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_page_manage_section_custom),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.home_page_manage_section_custom_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    //启动器主页类型还不是「自定义主页」时，给一个一步切换的入口，
                    //否则用户建好页面回到主界面还是卡片主页，会以为没生效
                    if (AllSettings.homePageType.state != HomePageType.Custom) {
                        SettingsCardColumn(modifier = Modifier.fillMaxWidth()) {
                            SettingsCard(
                                modifier = Modifier.fillMaxWidth(),
                                position = CardPosition.Single
                            ) {
                                Column(
                                    modifier = Modifier.padding(all = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_page_manage_use_as_home_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FilledTonalButton(
                                        onClick = {
                                            AllSettings.homePageType.save(HomePageType.Custom)
                                            reloadHome()
                                        }
                                    ) {
                                        Text(text = stringResource(R.string.home_page_manage_use_as_home))
                                    }
                                }
                            }
                        }
                    }

                    if (pages.isEmpty()) {
                        Text(
                            modifier = Modifier.padding(top = 4.dp),
                            text = stringResource(R.string.home_page_manage_no_pages),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        SettingsCardColumn(modifier = Modifier.fillMaxWidth()) {
                            pages.forEachIndexed { index, page ->
                                val position = when {
                                    pages.size == 1 -> CardPosition.Single
                                    index == 0 -> CardPosition.Top
                                    index == pages.lastIndex -> CardPosition.Bottom
                                    else -> CardPosition.Middle
                                }
                                CustomPageRow(
                                    page = page,
                                    isCurrent = page.id == currentId,
                                    position = position,
                                    menuExpanded = menuPageId == page.id,
                                    onMenuExpandChange = { expanded ->
                                        menuPageId = if (expanded) page.id else null
                                    },
                                    onSetCurrent = {
                                        menuPageId = null
                                        setCurrent(page)
                                    },
                                    onAction = { action ->
                                        menuPageId = null
                                        when (action) {
                                            PageAction.SetCurrent -> setCurrent(page)
                                            PageAction.EditContent -> openEditor(page)
                                            PageAction.EditUrl -> {
                                                urlEditValue = page.url
                                                urlEditIsError = false
                                                urlEditTarget = page
                                            }
                                            PageAction.ImportFile -> {
                                                pickMarkdownFile(FileImportTarget.Existing(page.id))
                                            }
                                            PageAction.CopyDoc -> {
                                                if (page.content.isBlank()) {
                                                    copySampleDoc(page)
                                                } else {
                                                    copyDocTarget = page
                                                }
                                            }
                                            PageAction.Rename -> {
                                                renameValue = page.name
                                                renameTarget = page
                                            }
                                            PageAction.Delete -> deleteTarget = page
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    SettingsCardColumn(modifier = Modifier.fillMaxWidth()) {
                        SettingsCard(
                            modifier = Modifier.fillMaxWidth(),
                            position = CardPosition.Single,
                            title = stringResource(R.string.home_page_manage_add),
                            summary = stringResource(R.string.home_page_manage_add_summary),
                            onClick = { showCreateChooser = true },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_add),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    //新建方式选择
    if (showCreateChooser) {
        SimpleListDialog(
            title = stringResource(R.string.home_page_manage_choose_source),
            items = CreateSource.entries,
            onItemSelected = { source ->
                when (source) {
                    CreateSource.File -> pickMarkdownFile(FileImportTarget.NewPage)
                    CreateSource.Url -> {
                        urlName = ""
                        urlValue = ""
                        urlIsError = false
                        createUrlDialog = true
                    }
                    CreateSource.Blank -> {
                        blankName = ""
                        blankUseSample = false
                        createBlankDialog = true
                    }
                }
            },
            onDismissRequest = { showCreateChooser = false },
            itemLayout = { source, _, onClick ->
                SimpleListDialogItem(
                    title = stringResource(source.titleRes),
                    description = stringResource(source.descRes),
                    onClick = onClick
                )
            }
        )
    }

    //空白新建（可以顺手用示例文档填充内容）
    if (createBlankDialog) {
        SimpleEditDialog(
            title = stringResource(R.string.home_page_manage_create_blank_title),
            value = blankName,
            onValueChange = { blankName = it },
            label = { Text(stringResource(R.string.home_page_manage_name_label)) },
            singleLine = true,
            extraContent = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = blankUseSample,
                        onCheckedChange = { blankUseSample = it }
                    )
                    Text(
                        text = stringResource(R.string.home_page_manage_source_blank_sample),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            onDismissRequest = { createBlankDialog = false },
            onConfirm = {
                val page = CustomHomePageStore.add(
                    name = blankName,
                    type = CustomHomePageType.Local
                )
                setCurrent(page)
                createBlankDialog = false
                blankName = ""
                if (blankUseSample) {
                    blankUseSample = false
                    copySampleDoc(page)
                }
            }
        )
    }

    //从链接新建
    if (createUrlDialog) {
        SimpleEditDialog(
            title = stringResource(R.string.home_page_manage_create_url_title),
            value = urlName,
            onValueChange = { urlName = it },
            label = { Text(stringResource(R.string.home_page_manage_name_label)) },
            singleLine = true,
            extraContent = {
                OwnOutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    value = urlValue,
                    onValueChange = {
                        urlValue = it
                        urlIsError = false
                    },
                    label = { Text(stringResource(R.string.home_page_manage_url_label)) },
                    isError = urlIsError,
                    supportingText = {
                        if (urlIsError) {
                            Text(text = stringResource(R.string.home_page_manage_url_required))
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large
                )
            },
            onDismissRequest = { createUrlDialog = false },
            onConfirm = {
                if (urlValue.isBlank()) {
                    urlIsError = true
                } else {
                    val page = CustomHomePageStore.add(
                        name = urlName,
                        type = CustomHomePageType.Url,
                        url = urlValue
                    )
                    setCurrent(page)
                    createUrlDialog = false
                    urlName = ""
                    urlValue = ""
                }
            }
        )
    }

    //重命名
    renameTarget?.let { page ->
        SimpleEditDialog(
            title = stringResource(R.string.home_page_manage_rename_title),
            value = renameValue,
            onValueChange = { renameValue = it },
            label = { Text(stringResource(R.string.home_page_manage_name_label)) },
            singleLine = true,
            onDismissRequest = { renameTarget = null },
            onConfirm = {
                CustomHomePageStore.rename(page.id, renameValue)
                renameTarget = null
                reloadHome()
            }
        )
    }

    //修改链接
    urlEditTarget?.let { page ->
        SimpleEditDialog(
            title = stringResource(R.string.home_page_manage_edit_url_title),
            value = urlEditValue,
            onValueChange = {
                urlEditValue = it
                urlEditIsError = false
            },
            label = { Text(stringResource(R.string.home_page_manage_url_label)) },
            isError = urlEditIsError,
            supportingText = {
                if (urlEditIsError) {
                    Text(text = stringResource(R.string.home_page_manage_url_required))
                }
            },
            singleLine = true,
            onDismissRequest = { urlEditTarget = null },
            onConfirm = {
                if (urlEditValue.isBlank()) {
                    urlEditIsError = true
                } else {
                    CustomHomePageStore.updateUrl(page.id, urlEditValue)
                    urlEditTarget = null
                    reloadHome()
                }
            }
        )
    }

    //删除确认
    deleteTarget?.let { page ->
        SimpleAlertDialog(
            title = stringResource(R.string.home_page_manage_delete),
            text = stringResource(
                R.string.home_page_manage_delete_confirm,
                page.name.ifBlank { defaultPageName }
            ),
            onDismiss = { deleteTarget = null },
            onConfirm = {
                CustomHomePageStore.delete(page.id)
                deleteTarget = null
                reloadHome()
            }
        )
    }

    //复制示例文档前确认覆盖
    copyDocTarget?.let { page ->
        SimpleAlertDialog(
            title = stringResource(R.string.home_page_manage_copy_doc),
            text = stringResource(R.string.home_page_manage_copy_doc_confirm),
            onDismiss = { copyDocTarget = null },
            onConfirm = { copySampleDoc(page) }
        )
    }
}

/** 单独一行自定义主页：点击设为当前，右侧菜单放其它操作 */
@Composable
private fun CustomPageRow(
    page: CustomHomePage,
    isCurrent: Boolean,
    position: CardPosition,
    menuExpanded: Boolean,
    onMenuExpandChange: (Boolean) -> Unit,
    onSetCurrent: () -> Unit,
    onAction: (PageAction) -> Unit,
) {
    val typeLabel = stringResource(
        if (page.type == CustomHomePageType.Url) {
            R.string.home_page_manage_type_url
        } else {
            R.string.home_page_manage_type_local
        }
    )
    val detail = if (page.type == CustomHomePageType.Url) {
        page.url
    } else {
        stringResource(R.string.home_page_manage_content_chars, page.content.length)
    }
    val summary = if (isCurrent) {
        "${stringResource(R.string.home_page_manage_current_badge)} · $typeLabel · $detail"
    } else {
        "$typeLabel · $detail"
    }

    val displayName = if (page.name.isBlank()) {
        stringResource(R.string.custom_home_default_page_name)
    } else {
        page.name
    }

    SettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = position,
        title = displayName,
        summary = summary,
        onClick = onSetCurrent,
        trailingIcon = {
            Box {
                IconButton(onClick = { onMenuExpandChange(true) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert),
                        contentDescription = null
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { onMenuExpandChange(false) }
                ) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.home_page_manage_set_current)) },
                        enabled = !isCurrent,
                        onClick = { onAction(PageAction.SetCurrent) }
                    )
                    if (page.type == CustomHomePageType.Url) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.home_page_manage_edit_url)) },
                            onClick = { onAction(PageAction.EditUrl) }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.home_page_manage_edit_content)) },
                            onClick = { onAction(PageAction.EditContent) }
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.home_page_manage_import_file)) },
                            onClick = { onAction(PageAction.ImportFile) }
                        )
                        DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.home_page_manage_copy_doc)) },
                            onClick = { onAction(PageAction.CopyDoc) }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.home_page_manage_rename)) },
                        onClick = { onAction(PageAction.Rename) }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.home_page_manage_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = { onAction(PageAction.Delete) }
                    )
                }
            }
        }
    )
}

/** 新建方式选择里的单行：标题 + 说明 */
@Composable
private fun SimpleListDialogItem(
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(all = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = title,
                    style = MaterialTheme.typography.titleSmall
                )
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
