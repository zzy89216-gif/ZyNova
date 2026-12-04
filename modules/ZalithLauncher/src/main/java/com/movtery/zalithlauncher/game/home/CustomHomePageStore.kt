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

package com.movtery.zalithlauncher.game.home

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.enums.HomePageType
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File
import java.util.UUID

private const val TAG = "CustomHomePageStore"

/**
 * 自定义主页的类型
 */
enum class CustomHomePageType {
    /**
     * 本地 Markdown 内容
     *
     * 来源可以是：手动编写、从本地文件导入、复制内置示例文档。
     * 内容直接存在条目里（导入时就把文件内容读进来），
     * 因此之后原文件被删除也不会影响主页展示。
     */
    Local,

    /**
     * 网络 Markdown 内容
     *
     * 只保存链接，渲染时走和旧版「从网络加载」相同的下载 + 30 分钟缓存链路。
     */
    Url
}

/**
 * 单个自定义主页条目
 *
 * @param id 稳定标识（新增后不再变化，排序 / 当前选中都以它为准）
 * @param name 用户起的名字；为空时界面显示「默认主页」这类兜底名称
 * @param type 内容来源类型
 * @param content [CustomHomePageType.Local] 时的 Markdown 正文
 * @param url [CustomHomePageType.Url] 时的内容地址
 */
data class CustomHomePage(
    val id: String,
    val name: String = "",
    val type: CustomHomePageType = CustomHomePageType.Local,
    val content: String = "",
    val url: String = ""
)

/**
 * 自定义主页（多页面）的持久化存储
 *
 * 数据直接复用设置体系（最终落在 `launcherMMKV()` 的同一个文件里）：
 * - [AllSettings.customHomePages]：页面列表的 JSON 数组；
 * - [AllSettings.customHomePageCurrent]：当前选中页面的 id；
 * - [AllSettings.customHomePagesMigrated]：是否已完成旧版单页配置的迁移。
 *
 * 之所以不再单独开一份 MMKV 键值对，是因为设置单元本身就带 Compose 可观察状态：
 * 管理页 / 设置页读写后界面会自动重组，不需要再维护一份内存缓存。
 * JSON 用项目里已有的 GSON（与 `InstallJournal` 等一致），不引入新依赖。
 *
 * ## 与旧版单页配置的兼容（重要）
 *
 * 旧版本只有一个主页：`home_page.md`（FromLocal）或 `homePageURL`（FromURL），
 * 类型保存在 [AllSettings.homePageType]。新版本第一次被读取时调用 [ensureMigrated]：
 * 如果用户在旧配置里查到了实际内容，就把它转成一个名为「默认主页」的条目，
 * 原文件**不删除也不改写**（旧的 FromLocal / FromURL 两个选项仍按原逻辑工作）。
 * 迁移只做一次（[AllSettings.customHomePagesMigrated]），之后无论用户怎么增删页面都不会重跑。
 */
object CustomHomePageStore {
    /** 旧版单页本地主页文件名（与 HomePageViewModel 中的读取路径保持一致） */
    const val LEGACY_LOCAL_FILE_NAME = "home_page.md"

    /** 迁移生成的「默认主页」使用固定 id，方便排查问题 */
    const val DEFAULT_PAGE_ID = "default"

    private val gson = Gson()
    private val listType = object : TypeToken<List<CustomHomePage>>() {}.type

    /**
     * 全部自定义主页（按用户顺序）
     *
     * 直接读取设置单元的状态，因此 Compose 里调用会自动跟随数据变化重组。
     */
    fun pages(): List<CustomHomePage> {
        val raw = AllSettings.customHomePages.state
        if (raw.isBlank()) return emptyList()
        return runCatching {
            gson.fromJson<List<CustomHomePage>>(raw, listType)
                ?.filter { it.id.isNotBlank() }
                ?: emptyList()
        }.onFailure { e ->
            Logger.warning(TAG, "Failed to parse the custom home page list", e)
        }.getOrDefault(emptyList())
    }

    /** 当前选中页面的 id；没有选中或页面已被删除时返回 null */
    fun currentId(): String? {
        val id = AllSettings.customHomePageCurrent.state
        if (id.isBlank()) return null
        return id.takeIf { target -> pages().any { it.id == target } }
    }

    /**
     * 当前选中的自定义主页
     *
     * 未记录 / 记录失效时回退到第一页，保证「有页面就一定有东西可渲染」。
     */
    fun currentPage(): CustomHomePage? {
        val pages = pages()
        if (pages.isEmpty()) return null
        val id = currentId()
        return pages.firstOrNull { it.id == id } ?: pages.first()
    }

    /** 按 id 找页面 */
    fun page(id: String?): CustomHomePage? {
        if (id.isNullOrBlank()) return null
        return pages().firstOrNull { it.id == id }
    }

    /** 设为当前页面（同时保证页面存在） */
    fun setCurrent(id: String) {
        if (pages().none { it.id == id }) return
        AllSettings.customHomePageCurrent.save(id)
    }

    /**
     * 新增一个页面并返回它
     *
     * 第一个页面会自动成为「当前页面」——用户新建完就能直接在主页看到，
     * 不用再点一次「设为当前」。
     */
    fun add(
        name: String,
        type: CustomHomePageType = CustomHomePageType.Local,
        content: String = "",
        url: String = ""
    ): CustomHomePage {
        val page = CustomHomePage(
            id = UUID.randomUUID().toString().replace("-", ""),
            name = name.trim(),
            type = type,
            content = content,
            url = url.trim()
        )
        saveAll(pages() + page)
        if (currentId() == null) {
            AllSettings.customHomePageCurrent.save(page.id)
        }
        return page
    }

    /** 重命名页面（空名字保存为空，界面会显示兜底名称） */
    fun rename(id: String, name: String) {
        update(id) { it.copy(name = name.trim()) }
    }

    /** 替换本地 Markdown 内容 */
    fun updateContent(id: String, content: String) {
        update(id) { it.copy(type = CustomHomePageType.Local, content = content) }
    }

    /** 修改网络链接 */
    fun updateUrl(id: String, url: String) {
        update(id) { it.copy(type = CustomHomePageType.Url, url = url.trim()) }
    }

    /**
     * 删除页面
     *
     * 如果删除的是当前页面，自动把「当前」交给剩下的第一页；
     * 全部删干净时清空当前 id（不会留下指向不存在页面的悬空记录）。
     */
    fun delete(id: String) {
        val remaining = pages().filterNot { it.id == id }
        if (remaining.size == pages().size) return
        saveAll(remaining)
        if (AllSettings.customHomePageCurrent.state == id || currentId() == null) {
            AllSettings.customHomePageCurrent.save(remaining.firstOrNull()?.id.orEmpty())
        }
    }

    /**
     * 首次读取时把旧版单页配置迁移成「默认主页」条目
     *
     * 只迁移一次；优先迁移用户**当前正在用**的那种配置：
     * 1. 当前类型是 FromURL 且填了地址 → 网络页面（取原地址）；
     * 2. 存在旧 `home_page.md` → 本地页面（取原文件内容）；
     * 3. 当前类型是 FromLocal（文件可能还没建） → 空的本地页面。
     *
     * 其他情况（新装用户 / 旧类型是空白或卡片主页）不生成条目。
     * 旧文件与旧设置都保持原样，不做删除或清空。
     */
    @Synchronized
    fun ensureMigrated() {
        if (AllSettings.customHomePagesMigrated.state) return

        //已经有数据（例如从更早的测试版升级）就不要再塞一个「默认主页」进去
        if (pages().isEmpty()) {
            val legacyType = AllSettings.homePageType.state
            val legacyUrl = AllSettings.homePageURL.state.trim()
            val legacyContent = runCatching {
                val file = File(PathManager.DIR_FILES_EXTERNAL, LEGACY_LOCAL_FILE_NAME)
                if (file.isFile) file.readText() else null
            }.onFailure { e ->
                Logger.warning(TAG, "Failed to read the legacy local home page file", e)
            }.getOrNull()

            val defaultName = runCatching {
                GlobalContext.getString(R.string.custom_home_default_page_name)
            }.getOrDefault("")

            val migrated = when {
                legacyType == HomePageType.FromURL && legacyUrl.isNotEmpty() -> CustomHomePage(
                    id = DEFAULT_PAGE_ID,
                    name = defaultName,
                    type = CustomHomePageType.Url,
                    url = legacyUrl
                )
                !legacyContent.isNullOrBlank() -> CustomHomePage(
                    id = DEFAULT_PAGE_ID,
                    name = defaultName,
                    type = CustomHomePageType.Local,
                    content = legacyContent
                )
                legacyType == HomePageType.FromLocal -> CustomHomePage(
                    id = DEFAULT_PAGE_ID,
                    name = defaultName,
                    type = CustomHomePageType.Local
                )
                else -> null
            }

            if (migrated != null) {
                saveAll(listOf(migrated))
                AllSettings.customHomePageCurrent.save(migrated.id)
            }
        }

        AllSettings.customHomePagesMigrated.save(true)
    }

    /** 整体保存页面列表 */
    private fun saveAll(pages: List<CustomHomePage>) {
        AllSettings.customHomePages.save(if (pages.isEmpty()) "" else gson.toJson(pages))
    }

    /** 更新单个页面 */
    private fun update(id: String, transform: (CustomHomePage) -> CustomHomePage) {
        val current = pages()
        if (current.none { it.id == id }) return
        saveAll(current.map { if (it.id == id) transform(it) else it })
    }
}
