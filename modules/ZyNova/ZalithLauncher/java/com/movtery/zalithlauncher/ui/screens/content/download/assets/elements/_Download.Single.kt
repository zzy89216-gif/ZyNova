/*
 * Provenance: ZyNova （原创新增）
 * Source: ZyNova module file; it also carries an upstream
 * copyright header below — upstream portions remain under their
 * original license (GPL-3.0), ZyNova material under the license below.
 * Copyright: ZyNova contributors for ZyNova material;
 * upstream authors for upstream portions (see header below).
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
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

package com.movtery.zalithlauncher.ui.screens.content.download.assets.elements

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.assets.platform.bbsmc.BbsmcDiskUrl
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformDependencyType
import com.movtery.zalithlauncher.game.version.mod.ModIdentity
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformProject
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformVersion
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.GlassSurface
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.rememberDialogMaxHeight
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.ui.theme.onItemColor

/**
 * 操作状态：下载单个资源文件
 */
sealed interface DownloadSingleOperation {
    data object None : DownloadSingleOperation
    /** 警告用户正在使用移动网络 */
    data class WarningForMobileData(
        val classes: PlatformClasses,
        val version: PlatformVersion,
        val dependencyProjects: List<Pair<PlatformVersion.PlatformDependency, PlatformProject>>
    ) : DownloadSingleOperation
    /** 选择版本 */
    data class SelectVersion(
        val classes: PlatformClasses,
        val version: PlatformVersion,
        val dependencyProjects: List<Pair<PlatformVersion.PlatformDependency, PlatformProject>>
    ) : DownloadSingleOperation
    /** 快捷安装：直接安装到已确定的实例，跳过版本选择 */
    data class QuickInstall(
        val classes: PlatformClasses,
        val version: PlatformVersion,
        /** 目标游戏实例名称；为空表示安装到当前实例 */
        val targetVersionName: String? = null,
    ) : DownloadSingleOperation
    /** BBSMC 网盘包：去网盘下载，下载完回来导入 */
    data class DiskDownload(
        val links: List<BbsmcDiskUrl>
    ) : DownloadSingleOperation
    /** 安装 */
    data class Install(
        val classes: PlatformClasses,
        val version: PlatformVersion,
        val versions: List<Version>
    ) : DownloadSingleOperation
}

@Composable
fun DownloadSingleOperation(
    operation: DownloadSingleOperation,
    changeOperation: (DownloadSingleOperation) -> Unit,
    doInstall: (PlatformClasses, PlatformVersion, List<Version>) -> Unit,
    onDependencyClicked: (PlatformVersion.PlatformDependency, PlatformClasses) -> Unit = { _, _ -> },
    doQuickInstall: (PlatformClasses, PlatformVersion, String?) -> Unit = { _, _, _ -> },
    /** 打开外链（网盘包直达网盘用） */
    openLink: (String) -> Unit = {}
) {
    when (operation) {
        DownloadSingleOperation.None -> {}
        is DownloadSingleOperation.WarningForMobileData -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_warning),
                text = stringResource(R.string.download_install_warning_mobile_data),
                confirmText = stringResource(R.string.generic_anyway),
                onDismiss = {
                    changeOperation(DownloadSingleOperation.None)
                },
                onConfirm = {
                    //用户坚持使用移动网络
                    changeOperation(
                        DownloadSingleOperation.SelectVersion(
                            classes = operation.classes,
                            version = operation.version,
                            dependencyProjects = operation.dependencyProjects
                        )
                    )
                }
            )
        }
        is DownloadSingleOperation.SelectVersion -> {
            val dependencyProjects = operation.dependencyProjects
            val classes = operation.classes

            DownloadDialog(
                dependencyProjects = dependencyProjects,
                classes = classes,
                onDismiss = {
                    changeOperation(DownloadSingleOperation.None)
                },
                onInstall = { versions ->
                    changeOperation(DownloadSingleOperation.Install(classes, operation.version, versions))
                },
                onDependencyClicked = { dependency, classes ->
                    changeOperation(DownloadSingleOperation.None)
                    onDependencyClicked(dependency, classes)
                }
            )
        }
        is DownloadSingleOperation.QuickInstall -> {
            LaunchedEffect(Unit) {
                doQuickInstall(operation.classes, operation.version, operation.targetVersionName)
                changeOperation(DownloadSingleOperation.None)
            }
        }
        is DownloadSingleOperation.DiskDownload -> {
            val links = operation.links
            if (links.size == 1) {
                //只有一个网盘：确认后直达，不绕原项目页
                SimpleAlertDialog(
                    title = stringResource(R.string.download_assets_bbsmc_disk_title),
                    text = stringResource(R.string.download_assets_bbsmc_disk_text),
                    onDismiss = { changeOperation(DownloadSingleOperation.None) },
                    onConfirm = {
                        changeOperation(DownloadSingleOperation.None)
                        openLink(links.first().url)
                    }
                )
            } else {
                //多个网盘：选一个，样式与现有下载确认弹窗一致
                Dialog(
                    onDismissRequest = { changeOperation(DownloadSingleOperation.None) },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .padding(all = 6.dp)
                            .wrapContentHeight(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = cardColor(false),
                        contentColor = onCardColor(),
                        shadowElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.download_assets_bbsmc_disk_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.download_assets_bbsmc_disk_pick),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            links.forEach { link ->
                                Button(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        changeOperation(DownloadSingleOperation.None)
                                        openLink(link.url)
                                    }
                                ) {
                                    MarqueeText(text = link.displayName())
                                }
                            }
                            FilledTonalButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { changeOperation(DownloadSingleOperation.None) }
                            ) {
                                MarqueeText(text = stringResource(R.string.generic_cancel))
                            }
                        }
                    }
                }
            }
        }
        is DownloadSingleOperation.Install -> {
            LaunchedEffect(Unit) {
                doInstall(operation.classes, operation.version, operation.versions)
                changeOperation(DownloadSingleOperation.None)
            }
        }
    }
}

@Composable
private fun rememberValidVersions(): State<List<Version>> {
    val vers by VersionsManager.versions.collectAsStateWithLifecycle()
    return remember(vers) {
        derivedStateOf {
            vers.filter { it.isValid() }
        }
    }
}

@Composable
private fun DownloadDialog(
    dependencyProjects: List<Pair<PlatformVersion.PlatformDependency, PlatformProject>>,
    classes: PlatformClasses,
    onDismiss: () -> Unit,
    onInstall: (List<Version>) -> Unit,
    onDependencyClicked: (PlatformVersion.PlatformDependency, PlatformClasses) -> Unit
) {
    val versions by rememberValidVersions()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val version0 = version

    if (version0 == null || versions.isEmpty()) {
        SimpleAlertDialog(
            title = stringResource(R.string.generic_warning),
            text = stringResource(R.string.download_assets_no_installed_versions),
            confirmText = stringResource(R.string.generic_got_it),
            onDismiss = onDismiss
        )
    } else {
        //当前选择的版本，将会把资源安装到该版本
        val selectedVersions = remember { mutableStateListOf(version0) }

        //拆分依赖项目、可选项目
        //「模组 API 锁死」开启时，Fabric API 由 Fabric 安装流程自动加入，不在下载 UI 里展示；
        //关闭后按普通前置展示，允许用户手动点进去安装
        val dependencies = remember(dependencyProjects) {
            dependencyProjects.filter {
                it.first.type == PlatformDependencyType.REQUIRED &&
                        !ModIdentity.isProjectLocked(it.first.platform, it.first.projectId)
            }
        }
        val optionals = remember(dependencyProjects) {
            dependencyProjects.filter {
                it.first.type == PlatformDependencyType.OPTIONAL &&
                        !ModIdentity.isProjectLocked(it.first.platform, it.first.projectId)
            }
        }
        val hasDeps = dependencies.isNotEmpty() || optionals.isNotEmpty()

        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth(
                        fraction = if (hasDeps) 0.8f else 0.5f
                    )
                    .heightIn(max = rememberDialogMaxHeight())
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                GlassSurface(
                    modifier = Modifier
                        .padding(all = 6.dp)
                        .heightIn(max = (maxHeight - 12.dp).coerceAtMost(rememberDialogMaxHeight()))
                        .wrapContentHeight(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = cardColor(false),
                    contentColor = onCardColor(),
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (hasDeps) {
                                val listState = rememberLazyListState()

                                LazyColumn(
                                    modifier = Modifier
                                        .fadeEdge(state = listState)
                                        .weight(1f)
                                        .nonInteractiveScrollbar(
                                            state = listState.scrollIndicatorState!!,
                                            orientation = Orientation.Vertical,
                                        ),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    state = listState
                                ) {
                                    dependencies.takeIf { it.isNotEmpty() }?.let { dependencies ->
                                        dependencyLayout(
                                            list = dependencies,
                                            titleRes = R.string.download_assets_dependency_projects,
                                            defaultClasses = classes,
                                            onDependencyClicked = onDependencyClicked
                                        )
                                    }
                                    optionals.takeIf { it.isNotEmpty() }?.let { optionals ->
                                        dependencyLayout(
                                            list = optionals,
                                            titleRes = R.string.download_assets_optional_projects,
                                            defaultClasses = classes,
                                            onDependencyClicked = onDependencyClicked
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                MarqueeText(
                                    modifier = if (hasDeps) {
                                        Modifier.padding(top = 8.dp)
                                    } else {
                                        Modifier.align(Alignment.CenterHorizontally)
                                    },
                                    text = stringResource(R.string.download_assets_install_assets_for_versions),
                                    style = MaterialTheme.typography.titleMedium
                                )

                                val listState = rememberLazyListState()

                                LaunchedEffect(Unit) {
                                    val target = selectedVersions.firstOrNull() ?: return@LaunchedEffect
                                    runCatching {
                                        val index = versions.indexOf(target)
                                        if (index >= 0) {
                                            listState.scrollToItem(index)
                                        }
                                    }
                                }

                                //选择游戏版本
                                ChoseGameVersionLayout(
                                    modifier = Modifier.fadeEdge(state = listState),
                                    versions = versions,
                                    selectedVersions = selectedVersions,
                                    onVersionSelected = { selectedVersions.add(it) },
                                    onVersionUnSelected = { selectedVersions.remove(it) },
                                    listState = listState
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            FilledTonalButton(
                                modifier = Modifier.weight(0.5f),
                                onClick = onDismiss
                            ) {
                                MarqueeText(text = stringResource(R.string.generic_cancel))
                            }
                            Button(
                                modifier = Modifier.weight(0.5f),
                                enabled = selectedVersions.isNotEmpty(),
                                onClick = {
                                    if (selectedVersions.isNotEmpty()) {
                                        onInstall(selectedVersions)
                                    }
                                }
                            ) {
                                MarqueeText(text = stringResource(R.string.download_install))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoseGameVersionLayout(
    modifier: Modifier = Modifier,
    versions: List<Version>,
    selectedVersions: List<Version>,
    onVersionSelected: (Version) -> Unit,
    onVersionUnSelected: (Version) -> Unit,
    listState: LazyListState
) {
    if (versions.isNotEmpty()) {
        LazyColumn(
            modifier = modifier.nonInteractiveScrollbar(
                state = listState.scrollIndicatorState!!,
                orientation = Orientation.Vertical,
            ),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            state = listState
        ) {
            items(versions) { version ->
                SelectVersionListItem(
                    modifier = Modifier.fillMaxWidth(),
                    version = version,
                    checked = selectedVersions.contains(version),
                    onChose = {
                        onVersionSelected(version)
                    },
                    onCancel = {
                        onVersionUnSelected(version)
                    }
                )
            }
        }
    }
}

@Composable
private fun SelectVersionListItem(
    modifier: Modifier = Modifier,
    version: Version,
    checked: Boolean,
    onChose: () -> Unit,
    onCancel: () -> Unit,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = itemColor(false),
    contentColor: Color = onItemColor(),
) {
    GlassSurface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        onClick = {
            if (checked) {
                onCancel()
            } else {
                onChose()
            }
        }
    ) {
        Row(
            //⚠️ 外层 Surface 已经消费过调用方的 modifier；这里再拼一次会把
            //padding / fillMaxWidth 叠加一遍。只保留本行自己的留白与铺满。
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = {
                    if (it) {
                        onChose()
                    } else {
                        onCancel()
                    }
                }
            )
            CommonVersionInfoLayout(
                modifier = Modifier.weight(1f),
                version = version
            )
        }
    }
}

private fun LazyListScope.dependencyLayout(
    list: List<Pair<PlatformVersion.PlatformDependency, PlatformProject>>,
    titleRes: Int,
    defaultClasses: PlatformClasses,
    onDependencyClicked: (PlatformVersion.PlatformDependency, PlatformClasses) -> Unit
) {
    if (list.isNotEmpty()) {
        item {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.labelLarge
            )
        }
        //前置项目列表
        items(list) { (dependency, dependencyProject) ->
            AssetsVersionDependencyItem(
                modifier = Modifier.fillMaxWidth(),
                project = dependencyProject,
                onClick = {
                    onDependencyClicked(dependency, dependencyProject.platformClasses(defaultClasses))
                }
            )
        }
    }
}

@Composable
private fun AssetsVersionDependencyItem(
    modifier: Modifier = Modifier,
    project: PlatformProject,
    onClick: () -> Unit = {},
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = itemColor(false),
    contentColor: Color = onItemColor(),
) {
    //项目基本信息
    val platform = remember { project.platform() }
    val title = remember { project.platformTitle() }
    val summary = remember { project.platformSummary() }
    val iconUrl = remember { project.platformIconUrl() }

    GlassSurface(
        modifier = modifier,
        onClick = onClick,
        shape = shape,
        color = color,
        contentColor = contentColor,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AssetsIcon(
                modifier = Modifier
                    .padding(all = 8.dp)
                    .clip(shape = RoundedCornerShape(10.dp)),
                size = 48.dp,
                iconUrl = iconUrl
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                ProjectTitleHead(
                    platform = platform,
                    title = title,
                    author = null //ui太小，展示不下
                )
                summary?.let { summary ->
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(2.dp))
        }
    }
}
