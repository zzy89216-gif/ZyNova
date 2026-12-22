/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2025 ZyNova Contributors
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

package com.movtery.zalithlauncher.ui.screens.main.home_feed

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomePageType
import com.movtery.zalithlauncher.setting.launcherMMKV
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URI
import java.util.UUID

private const val TAG = "CustomHomeCard"

/**
 * 导入的自定义卡片内容来源
 */
enum class CustomHomeCardType {
    /**
     * 本地导入：Markdown 正文直接存在卡片里，之后原文件删掉也不影响显示
     */
    Local,

    /**
     * 链接导入：只保存链接，展示时拉取内容并缓存（缓存规则与旧版网络主页一致）
     */
    Url
}

/**
 * 一张由用户导入的自定义资讯卡片
 *
 * 与预置资讯卡片（[HomeFeedSource]）并列显示在卡片主页资讯区的最上方，
 * 内容是一份与旧版本地 / 网络主页同格式的 Markdown 文档。
 *
 * @param id 稳定标识（`custom_` + uuid），主页排序 / 隐藏都按它记录，新增后不再变化
 * @param title 卡片标题：本地导入取文件名，链接导入取域名
 * @param type 内容来源
 * @param content [CustomHomeCardType.Local] 时的 Markdown 正文
 * @param url [CustomHomeCardType.Url] 时的内容地址
 * @param createdAt 创建时间戳；排序列表异常缺失时的兜底顺序（新的在前）
 */
data class CustomHomeCard(
    val id: String,
    val title: String = "",
    val type: CustomHomeCardType = CustomHomeCardType.Local,
    val content: String = "",
    val url: String = "",
    val createdAt: Long = 0L
)

/**
 * 自定义卡片的数据持久化与导入流程
 *
 * 数据存进 [AllSettings.homeCustomCards]（一段 JSON 数组），与设置体系共用同一份 MMKV：
 * 设置单元本身带 Compose 可观察状态，管理页 / 主页读写后会自动重组，不需要额外内存缓存。
 *
 * 卡片在**主页资讯区里的顺序**不存这里，而是统一记在 `homeFeedCardOrder` 的 id 列表里
 * （见 [HomeFeedStore]），这样导入卡片与预置资讯卡片可以一起排序。
 */
object CustomHomeCardStore {
    private val gson = Gson()
    private val listType = object : TypeToken<List<CustomHomeCard>>() {}.type

    /** 旧版本把自定义主页内容放在这个文件里，升级时据此迁移成一张卡片 */
    private const val LEGACY_LOCAL_PAGE_FILE_NAME = "home_page.md"

    /** 全部自定义卡片（按创建时间倒序，新的在前；主页显示顺序仍以 `homeFeedCardOrder` 为准） */
    fun cards(): List<CustomHomeCard> {
        val raw = AllSettings.homeCustomCards.state
        if (raw.isBlank()) return emptyList()
        return runCatching {
            gson.fromJson<List<CustomHomeCard>>(raw, listType)
                ?.filter { it.id.isNotBlank() }
                ?.sortedByDescending { it.createdAt }
                ?: emptyList()
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to parse the custom home card list", e)
        }.getOrDefault(emptyList())
    }

    fun find(id: String): CustomHomeCard? = cards().firstOrNull { it.id == id }

    private fun save(cards: List<CustomHomeCard>) {
        AllSettings.homeCustomCards.save(gson.toJson(cards))
    }

    /** 生成一张新卡片的稳定 id */
    fun newId(): String = "custom_" + UUID.randomUUID().toString().replace("-", "")

    /**
     * 从本地文件导入一张卡片
     *
     * 读取用户选中的 Markdown 文件 → 存成一张自定义卡片 → 排到主页资讯区最上方。
     * 原文件之后被删除也不影响显示（内容已经存进设置里）。
     */
    suspend fun importLocal(context: Context, uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)
                ?.bufferedReader()
                ?.use { it.readText() }
                ?: throw IOException("failed to open the selected file")
            if (content.isBlank()) {
                throw IOException(context.getString(R.string.home_custom_card_import_empty))
            }
            val card = CustomHomeCard(
                id = newId(),
                title = resolveLocalTitle(context, uri),
                type = CustomHomeCardType.Local,
                content = content,
                createdAt = System.currentTimeMillis()
            )
            addAndPin(card)
        }.onFailure { e ->
            if (e is kotlinx.coroutines.CancellationException) throw e
            Logger.warning(TAG, "Failed to import a custom home card from the local file!", e)
        }
    }

    /**
     * 从链接导入一张卡片
     *
     * 先真的把内容拉一次：拉不到就不生成卡片（避免主页多一张永远加载失败的卡）。
     * 拉到的内容同时写进磁盘缓存，主页第一次渲染时直接命中。
     */
    suspend fun importUrl(context: Context, url: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) {
                throw IOException(context.getString(R.string.home_custom_card_import_url_required))
            }
            if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
                throw IOException(context.getString(R.string.home_custom_card_import_url_invalid))
            }
            val card = CustomHomeCard(
                id = newId(),
                title = resolveUrlTitle(trimmed),
                type = CustomHomeCardType.Url,
                url = trimmed,
                createdAt = System.currentTimeMillis()
            )
            CustomHomeCardRepository.fetchForImport(card.id, trimmed).getOrElse { e ->
                throw IOException(
                    context.getString(
                        R.string.home_custom_card_import_fetch_failed,
                        e.message ?: e.javaClass.simpleName
                    )
                )
            }
            addAndPin(card)
        }.onFailure { e ->
            if (e is kotlinx.coroutines.CancellationException) throw e
            Logger.warning(TAG, "Failed to import a custom home card from the link!", e)
        }
    }

    /** 保存新卡片并固定排到资讯区最上方，同时取消隐藏 */
    private fun addAndPin(card: CustomHomeCard) {
        save(cards() + card)
        HomeFeedStore.pinToTop(card.id)
    }

    /**
     * 老用户迁移（28.5.2 → 本版本）
     *
     * 旧版本的主页类型有「从本地加载 / 从网络加载」，内容分别来自 `home_page.md` 与 `homePageURL`。
     * 本版本删掉了这两个类型，升级时把原有内容**自动转成一张导入卡片**并置顶，
     * 再把主页类型写成默认的卡片主页——用户升级后内容不丢、主页也不会变空白。
     *
     * 幂等：迁移后 `homePageType` 已经是 Cards，再启动不会重复执行。
     * 同时顺手把资讯区块开关打开，否则迁移出来的卡片会被关掉的区块藏住。
     */
    fun migrateLegacyHomePage() {
        val rawType = launcherMMKV().decodeString(KEY_HOME_PAGE_TYPE) ?: return
        if (rawType != "FromLocal" && rawType != "FromURL") return

        runCatching {
            val card = when (rawType) {
                "FromLocal" -> legacyLocalCard()
                else -> legacyUrlCard()
            }
            if (card != null) {
                save(cards() + card)
                HomeFeedStore.pinToTop(card.id)
                AllSettings.homeFeedEnabled.save(true)
                Logger.info(TAG, "Migrated the legacy home page into a custom card: ${card.id}")
            } else {
                Logger.warning(TAG, "Legacy home page type found, but there was no content to migrate")
            }
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to migrate the legacy home page!", e)
        }

        //无论有没有迁移出内容，都把类型改成默认值，避免下次启动重复处理
        AllSettings.homePageType.save(HomePageType.Cards)
    }

    /** 旧版「从本地加载」：读取 `home_page.md` 的内容 */
    private fun legacyLocalCard(): CustomHomeCard? {
        val file = File(PathManager.DIR_FILES_EXTERNAL, LEGACY_LOCAL_PAGE_FILE_NAME)
        if (!file.exists() || !file.isFile) return null
        val content = runCatching { file.readText() }.getOrNull() ?: return null
        if (content.isBlank()) return null
        return CustomHomeCard(
            id = newId(),
            title = runCatching {
                GlobalContext.getString(R.string.home_custom_card_legacy_local_title)
            }.getOrElse { "Local home page" },
            type = CustomHomeCardType.Local,
            content = content,
            createdAt = System.currentTimeMillis()
        )
    }

    /** 旧版「从网络加载」：读取 `homePageURL` */
    private fun legacyUrlCard(): CustomHomeCard? {
        val url = launcherMMKV().decodeString(KEY_HOME_PAGE_URL)?.trim().orEmpty()
        if (url.isEmpty()) return null
        return CustomHomeCard(
            id = newId(),
            title = resolveUrlTitle(url),
            type = CustomHomeCardType.Url,
            url = url,
            createdAt = System.currentTimeMillis()
        )
    }

    /** 本地文件标题：优先用文件管理器显示的文件名（去掉扩展名） */
    private fun resolveLocalTitle(context: Context, uri: Uri): String {
        val displayName = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index >= 0) cursor.getString(index) else null
                    } else null
                }
        }.getOrNull()
        val title = displayName
            ?.substringBeforeLast('.')
            ?.trim()
            .orEmpty()
        return title.ifEmpty { context.getString(R.string.home_custom_card_untitled) }
    }

    /** 链接标题：用域名（拿不到就退回完整链接） */
    private fun resolveUrlTitle(url: String): String {
        return runCatching { URI(url).host }
            .getOrNull()
            .takeUnless { it.isNullOrBlank() }
            ?: url
    }

    private const val KEY_HOME_PAGE_TYPE = "homePageType"
    private const val KEY_HOME_PAGE_URL = "homePageURL"
}
