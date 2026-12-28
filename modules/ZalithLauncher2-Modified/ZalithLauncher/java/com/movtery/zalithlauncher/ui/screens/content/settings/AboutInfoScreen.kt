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

package com.movtery.zalithlauncher.ui.screens.content.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.plugin.ApkPlugin
import com.movtery.zalithlauncher.game.plugin.PluginLoader
import com.movtery.zalithlauncher.game.plugin.appCacheIcon
import com.movtery.zalithlauncher.library.LibraryInfo
import com.movtery.zalithlauncher.library.libraryData
import com.movtery.zalithlauncher.path.URL_DISCORD
import com.movtery.zalithlauncher.path.URL_MCMOD
import com.movtery.zalithlauncher.path.URL_PROJECT
import com.movtery.zalithlauncher.path.URL_SUPPORT
import com.movtery.zalithlauncher.path.URL_TERRACOTTA_SOURCE
import com.movtery.zalithlauncher.path.URL_UPSTREAM_ZL2_PROJECT
import com.movtery.zalithlauncher.path.URL_ZY_NOVA_NOTICES
import com.movtery.zalithlauncher.path.URL_ZY_NOVA_SUPPORT
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedLazyColumn
import com.movtery.zalithlauncher.ui.components.GlassSurface
import com.movtery.zalithlauncher.ui.components.CardTitleLayout
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor

/** 上游项目名称，用于署名区分 */
private const val UPSTREAM_PROJECT_NAME = "ZalithLauncher2"

@Composable
fun AboutInfoScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
    checkUpdate: () -> Unit,
    openLicense: (raw: Int) -> Unit,
    openLink: (url: String) -> Unit
) {
    //议题 #69 / #70：这一屏的四颗操作按钮共用一个固定宽度（见 rememberAboutActionButtonsWidth），
    //这样「检查更新 / 赞助支持」与「项目地址 / Discord」等宽、等高，右边缘也落在同一列上。
    //彩蛋：连点版本卡 7 次弹出致谢小窗
    var versionTapCount by remember { mutableIntStateOf(0) }
    var showEasterEgg by remember { mutableStateOf(false) }
    if (showEasterEgg) {
        AlertDialog(
            onDismissRequest = { showEasterEgg = false },
            title = { Text(text = stringResource(R.string.about_easter_egg_title)) },
            text = { Text(text = stringResource(R.string.about_easter_egg_text)) },
            confirmButton = {
                TextButton(onClick = { showEasterEgg = false }) {
                    Text(text = stringResource(R.string.generic_done))
                }
            }
        )
    }

    val actionButtonWidth = rememberAboutActionButtonsWidth(
        stringResource(R.string.upgrade_title),
        stringResource(R.string.about_sponsor),
        stringResource(R.string.about_launcher_project_link),
        stringResource(R.string.about_launcher_discord)
    )

    BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.AboutInfo, settingsScreenKey, false)
    ) { isVisible ->
        AnimatedLazyColumn(
            modifier = Modifier.fillMaxSize(),
            isVisible = isVisible,
            contentPadding = PaddingValues(all = 12.dp)
        ) { scope ->
            animatedItem(scope) { yOffset ->
                ChunkLayout(
                    modifier = Modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    title = stringResource(R.string.about_launcher_title)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ButtonIconItem(
                            icon = painterResource(R.drawable.img_launcher),
                            title = BuildKeys.LAUNCHER_NAME,
                            text = stringResource(R.string.about_launcher_version, BuildConfig.VERSION_NAME),
                            onClick = {
                                versionTapCount += 1
                                if (versionTapCount >= 7) {
                                    versionTapCount = 0
                                    showEasterEgg = true
                                }
                            },
                            button = {
                                AboutActionButton(
                                    buttonWidth = actionButtonWidth,
                                    text = stringResource(R.string.upgrade_title),
                                    onClick = checkUpdate
                                )
                                //维护者要求：这里不再放「许可证」按钮，改成「赞助」。
                                //GPL-3.0 许可证与声明仍然能看——下面「开源与合规」板块里有完整入口，
                                //所以合规义务没有减少，只是把首屏位置让给更常用的赞助入口。
                                AboutActionButton(
                                    buttonWidth = actionButtonWidth,
                                    text = stringResource(R.string.about_sponsor),
                                    onClick = { openLink(URL_ZY_NOVA_SUPPORT) }
                                )
                            }
                        )

                        //非官方声明
                        Text(
                            text = stringResource(R.string.about_launcher_unofficial_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )

                        //项目维护者（使用维护者本人的社交头像，避免与启动器图标混淆）
                        ButtonIconItem(
                            icon = painterResource(R.drawable.img_avatar_zzy),
                            title = stringResource(R.string.about_launcher_author_zzy_title),
                            prominentTitle = true,
                            text = stringResource(R.string.about_launcher_author_zzy_text, BuildKeys.LAUNCHER_NAME),
                            button = {
                                AboutActionButton(
                                    buttonWidth = actionButtonWidth,
                                    text = stringResource(R.string.about_launcher_project_link),
                                    onClick = { openLink(URL_PROJECT) }
                                )
                                AboutActionButton(
                                    buttonWidth = actionButtonWidth,
                                    text = stringResource(R.string.about_launcher_discord),
                                    onClick = { openLink(URL_DISCORD) }
                                )
                            }
                        )

                        //吉祥物条目已按维护者要求删除，这一块只保留维护者本人。

                        //（这里原本有一张独立的「赞助」卡片，维护者要求删掉：
                        // 赞助入口已经收进上面的按钮里，单独再摆一张卡片只是重复。）
                    }
                }
            }

            //赞助分区（维护者要求单独开一个分区）
            animatedItem(scope) { yOffset ->
                ChunkLayout(
                    modifier = Modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    title = stringResource(R.string.about_sponsors_title)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LinkIconItem(
                            icon = painterResource(R.drawable.img_avatar_xyc_launcher),
                            title = "xyc-launcher",
                            text = stringResource(R.string.about_sponsors_xyc_launcher_text, BuildKeys.LAUNCHER_NAME),
                            openLink = { openLink("https://github.com/xyc-launcher/launcher") }
                        )
                    }
                }
            }

            animatedItem(scope) { yOffset ->
                ChunkLayout(
                    modifier = Modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    title = stringResource(R.string.about_acknowledgements_title)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        //上游项目 ZalithLauncher2 的作者（保留赞助入口）
                        ButtonIconItem(
                            icon = painterResource(R.drawable.img_avatar_movtery),
                            title = stringResource(R.string.about_launcher_author_movtery_title),
                            text = stringResource(
                                R.string.about_launcher_author_movtery_text,
                                UPSTREAM_PROJECT_NAME
                            ),
                            button = {
                                Button(
                                    onClick = { openLink(URL_SUPPORT) }
                                ) {
                                    Text(text = stringResource(R.string.about_sponsor))
                                }
                            }
                        )
                        ButtonIconItem(
                            icon = painterResource(R.drawable.img_avatar_bangbang93),
                            title = "bangbang93",
                            text = stringResource(R.string.about_acknowledgements_bangbang93_text, BuildKeys.LAUNCHER_SHORT_NAME),
                            button = {
                                Button(
                                    onClick = { openLink("https://ifdian.net/a/bangbang93") }
                                ) {
                                    Text(text = stringResource(R.string.about_sponsor))
                                }
                            }
                        )
                        //FCL 致谢：既有代码引用署名（许可证按钮打开
                        //fcl_license，GPL-3.0），主界面长按人物模型
                        //设置面板的灵感也来自 FCL 皮肤模型设置菜单，
                        //文案里一并感谢（未复制 FCL 代码/界面）。
                        LinkIconItem(
                            icon = painterResource(R.drawable.img_launcher_fcl),
                            title = "Fold Craft Launcher",
                            text = stringResource(R.string.about_acknowledgements_fcl_text, BuildKeys.LAUNCHER_SHORT_NAME),
                            openLicense = { openLicense(R.raw.fcl_license) },
                            openLink = { openLink("https://github.com/FCL-Team/FoldCraftLauncher") }
                        )
                        LinkIconItem(
                            icon = painterResource(R.drawable.img_launcher_hmcl),
                            title = "Hello Minecraft! Launcher",
                            text = stringResource(R.string.about_acknowledgements_hmcl_text, BuildKeys.LAUNCHER_SHORT_NAME),
                            openLicense = { openLicense(R.raw.hmcl_license) },
                            openLink = { openLink("https://github.com/HMCL-dev/HMCL") }
                        )
                        LinkIconItem(
                            icon = painterResource(R.drawable.img_platform_mcmod),
                            title = stringResource(R.string.about_acknowledgements_mcmod),
                            text = stringResource(R.string.about_acknowledgements_mcmod_text, BuildKeys.LAUNCHER_SHORT_NAME),
                            openLink = { openLink(URL_MCMOD) }
                        )
                        ButtonIconItem(
                            icon = painterResource(R.drawable.img_avatar_mcim),
                            title = "mcmod-info-mirror",
                            text = stringResource(R.string.about_acknowledgements_mcim_text, BuildKeys.LAUNCHER_SHORT_NAME),
                            button = {
                                Button(
                                    onClick = { openLink("https://www.mcimirror.top/sponsor") }
                                ) {
                                    Text(text = stringResource(R.string.about_sponsor))
                                }
                            }
                        )
                        LinkIconItem(
                            icon = painterResource(R.drawable.img_launcher_pcl2),
                            title = "Plain Craft Launcher 2",
                            text = stringResource(R.string.about_acknowledgements_pcl_text, BuildKeys.LAUNCHER_SHORT_NAME),
                            openLink = { openLink("https://github.com/Meloong-Git/PCL") }
                        )
                        LinkIconItem(
                            icon = painterResource(R.drawable.img_launcher_pojav),
                            title = "PojavLauncher",
                            text = stringResource(R.string.about_acknowledgements_pojav_text, BuildKeys.LAUNCHER_SHORT_NAME),
                            openLicense = { openLicense(R.raw.lgpl_3_license) },
                            openLink = { openLink("https://github.com/PojavLauncherTeam/PojavLauncher") }
                        )
                        LinkIconItem(
                            icon = painterResource(R.drawable.ic_link),
                            title = stringResource(R.string.about_acknowledgements_discord_community),
                            text = stringResource(R.string.about_acknowledgements_discord_community_text),
                            openLink = { openLink(URL_DISCORD) },
                            useImage = false
                        )
                    }
                }
            }

            //联系与关注（议题 #50）：官方 X + 项目公开邮箱（议题 #67 起只保留一个邮箱）
            animatedItem(scope) { yOffset ->
                ContactSection(
                    modifier = Modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    openLink = openLink
                )
            }

            //开源与合规板块
            //⚠️ 这一块是「公开发布」的硬要求，不要删：
            //本项目按 GPL-3.0 + 第七条附加条款分发，内置组件还包含 AGPL-3.0 / LGPL / Apache-2.0 等，
            //这些许可证都要求分发时让用户能拿到源码与完整声明。
            animatedItem(scope) { yOffset ->
                ChunkLayout(
                    modifier = Modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    title = stringResource(R.string.about_compliance_title)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.about_compliance_summary),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )

                        //版本号 + 包名：出问题时用户能直接报清楚是哪个包
                        Text(
                            text = stringResource(
                                R.string.about_compliance_version,
                                BuildConfig.VERSION_NAME,
                                BuildConfig.VERSION_CODE,
                                LocalContext.current.packageName
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )

                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            //GPL-3.0 + 附加条款全文在应用内打开（res/raw/zynova_license.txt，与仓库 LICENSE 一致）
                            Button(onClick = { openLicense(R.raw.zynova_license) }) {
                                Text(text = stringResource(R.string.about_compliance_license_text))
                            }
                            Button(onClick = { openLink(URL_ZY_NOVA_NOTICES) }) {
                                Text(text = stringResource(R.string.about_compliance_notices))
                            }
                            Button(onClick = { openLink(URL_PROJECT) }) {
                                Text(text = stringResource(R.string.about_compliance_source))
                            }
                        }

                        //AGPL 义务提示：比 GPL 更严格，必须让用户看得到
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                modifier = Modifier.weight(1f),
                                text = stringResource(R.string.about_compliance_agpl),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Button(onClick = { openLink(URL_TERRACOTTA_SOURCE) }) {
                                Text(text = stringResource(R.string.about_compliance_agpl_source))
                            }
                        }

                        //上游署名：Zalith Launcher 2（ZalithLauncher2）。
                        //ZyNova 是其非官方修改版，不用上游名称作应用名；
                        //上游部分 GPL-3.0，ZyNova 原创/修改部分
                        //GPL-3.0 + 第七条附加条款（见上方许可证全文）。
                        //新版主界面启动卡片布局参考上游启动区，
                        //人物模型为 ZyNova 现有皮肤预览，未引入 PetLib。
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                modifier = Modifier.weight(1f),
                                text = stringResource(R.string.about_compliance_upstream_zl2),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Button(onClick = { openLink(URL_UPSTREAM_ZL2_PROJECT) }) {
                                Text(text = stringResource(R.string.about_compliance_upstream_zl2_source))
                            }
                        }
                    }
                }
            }

            //额外依赖库板块
            animatedItem(scope) { yOffset ->
                ChunkLayout(
                    modifier = Modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                    title = stringResource(R.string.about_library_title)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        libraryData.forEach { info ->
                            LibraryInfoItem(info = info, openLicense = openLicense, openLink = openLink)
                        }
                    }
                }
            }

            //已加载插件板块
            PluginLoader.allPlugins.takeIf { it.isNotEmpty() }?.let { allPlugins ->
                animatedItem(scope) { yOffset ->
                    ChunkLayout(
                        modifier = Modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                        title = stringResource(R.string.about_plugin_title)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            allPlugins.forEach { apkPlugin ->
                                PluginInfoItem(apkPlugin = apkPlugin)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 关于页操作按钮的水平内边距，与 material3 Button 的默认内边距一致（议题 #69 / #70） */
private val AboutActionButtonHorizontalPadding = 24.dp

/** 关于页操作按钮的垂直内边距，与 material3 Button 的默认内边距一致 */
private val AboutActionButtonVerticalPadding = 8.dp

/**
 * 量出关于页四颗操作按钮的统一宽度（议题 #69 / #70）。
 *
 * 按钮宽度原本跟着文字长度走：「检查更新 / 赞助支持 / 项目地址」是四个汉字，
 * 「Discord」是七个西文字符，宽窄各不相同，于是两行按钮右边缘对不齐、大小也不统一。
 *
 * 这里用 `TextMeasurer` 按按钮实际使用的 `labelLarge` 样式量出几条标签里最宽的一条，
 * 再加上统一的左右内边距得到一个固定宽度；换语言或改字号后宽度会重新算，
 * 不需要写死成某一种语言下的 dp。
 */
@Composable
private fun rememberAboutActionButtonsWidth(vararg labels: String): Dp {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    val maxTextWidthPx = labels.maxOf { label ->
        textMeasurer.measure(text = label, style = labelStyle).size.width
    }
    return with(LocalDensity.current) {
        //+1dp 兜住测量与布局之间的取整误差，免得文字刚好差一点点被省略号截断
        maxTextWidthPx.toDp() + AboutActionButtonHorizontalPadding * 2 + 1.dp
    }
}

/**
 * 关于页的统一操作按钮（议题 #69 / #70）。
 *
 * 四颗按钮都用 [buttonWidth] 这个固定宽度和同一套内边距，因此等宽、等高；
 * 文字强制单行 + 省略号，保证任何语言下按钮高度都不会因为换行而变高。
 */
@Composable
private fun AboutActionButton(
    buttonWidth: Dp,
    text: String,
    onClick: () -> Unit
) {
    Button(
        modifier = Modifier.width(buttonWidth),
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = AboutActionButtonHorizontalPadding,
            vertical = AboutActionButtonVerticalPadding
        )
    ) {
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChunkLayout(
    modifier: Modifier = Modifier,
    title: String,
    content: @Composable () -> Unit
) {
    SettingsCard(
        modifier = modifier,
        position = CardPosition.Single
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CardTitleLayout {
                Text(
                    modifier = Modifier.padding(all = 16.dp),
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 12.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun LinkIconItem(
    modifier: Modifier = Modifier,
    icon: Painter,
    title: String,
    text: String,
    openLicense: (() -> Unit)? = null,
    openLink: (() -> Unit)? = null,
    color: Color = itemColor(),
    contentColor: Color = onItemColor(),
    useImage: Boolean = true
) {
    GlassSurface(
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        onClick = openLink ?: openLicense ?: {}
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val iconModifier = Modifier
                .size(34.dp)
                .clip(shape = RoundedCornerShape(6.dp))
            if (useImage) {
                Image(
                    modifier = iconModifier,
                    painter = icon,
                    contentDescription = null,
                    contentScale = ContentScale.Fit
                )
            } else {
                Icon(
                    modifier = iconModifier,
                    painter = icon,
                    contentDescription = null
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    modifier = Modifier.alpha(0.7f),
                    text = text,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row {
                openLicense?.let {
                    IconButton(
                        onClick = it
                    ) {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            painter = painterResource(R.drawable.ic_copyright_outlined),
                            contentDescription = "License"
                        )
                    }
                }
                openLink?.let {
                    IconButton(
                        onClick = it
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_link),
                            contentDescription = stringResource(R.string.generic_open_link)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ButtonIconItem(
    modifier: Modifier = Modifier,
    icon: Painter,
    title: String,
    text: String,
    onClick: () -> Unit = {},
    button: @Composable RowScope.() -> Unit,
    color: Color = itemColor(),
    contentColor: Color = onItemColor(),
    /** 维护者条目把名字做大（维护者要求），其余条目保持默认 */
    prominentTitle: Boolean = false,
) {
    GlassSurface(
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        onClick = {}
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                modifier = Modifier
                    .size(34.dp)
                    .clip(shape = RoundedCornerShape(6.dp)),
                painter = icon,
                contentDescription = null,
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = if (prominentTitle) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                    fontWeight = if (prominentTitle) androidx.compose.ui.text.font.FontWeight.Bold else null
                )
                Text(
                    modifier = Modifier.alpha(0.7f),
                    text = text,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            button()
        }
    }
}

@Composable
private fun PluginInfoItem(
    apkPlugin: ApkPlugin,
    modifier: Modifier = Modifier,
    color: Color = itemColor(),
    contentColor: Color = onItemColor(),
) {
    GlassSurface(
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        onClick = {}
    ) {
        val context = LocalContext.current
        Row(
            modifier = Modifier
                .padding(all = 12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val iconFile = appCacheIcon(apkPlugin.packageName)
            if (iconFile.exists()) {
                val model = remember(context, iconFile) {
                    ImageRequest.Builder(context)
                        .data(iconFile)
                        .build()
                }
                AsyncImage(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(shape = RoundedCornerShape(8.dp)),
                    model = model,
                    contentDescription = null,
                    contentScale = ContentScale.Fit
                )
            } else {
                Image(
                    modifier = Modifier.size(34.dp),
                    painter = painterResource(R.drawable.ic_unknown_icon),
                    contentDescription = null,
                    contentScale = ContentScale.Fit
                )
            }

            Column(
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Text(
                    text = apkPlugin.appName,
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.alpha(0.7f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = apkPlugin.packageName,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (apkPlugin.appVersion.isNotEmpty()) {
                        Text(
                            text = apkPlugin.appVersion,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryInfoItem(
    info: LibraryInfo,
    modifier: Modifier = Modifier,
    color: Color = itemColor(),
    contentColor: Color = onItemColor(),
    openLicense: (Int) -> Unit,
    openLink: (url: String) -> Unit
) {
    GlassSurface(
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        onClick = {}
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = info.name,
                    style = MaterialTheme.typography.titleSmall
                )
                Column(
                    modifier = Modifier.alpha(0.7f)
                ) {
                    info.copyrightInfo?.let { copyrightInfo ->
                        Text(
                            text = copyrightInfo,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        modifier = Modifier.clickable(
                            onClick = {
                                openLicense(info.license.raw)
                            }
                        ),
                        text = "Licensed under the ${info.license.name}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = TextDecoration.Underline
                        )
                    )
                }
            }
            IconButton(
                modifier = Modifier.align(Alignment.CenterVertically),
                onClick = {
                    openLink(info.webUrl)
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_link),
                    contentDescription = null
                )
            }
        }
    }
}