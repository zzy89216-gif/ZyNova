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

package com.movtery.zalithlauncher.ui.screens.content.download.assets.search

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.movtery.zalithlauncher.game.download.assets.platform.SearchPlatform
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.assets.platform.AggregatedSearchResult
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSortField
import com.movtery.zalithlauncher.game.download.assets.platform.Platform
import com.movtery.zalithlauncher.game.download.assets.platform.curseforge.models.curseForgeModLoaderFilters
import com.movtery.zalithlauncher.game.download.assets.platform.modrinth.models.modrinthModLoaderFilters
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformClasses
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformFilterCode
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.assets.platform.PlatformSearchResult
import com.movtery.zalithlauncher.game.download.assets.platform.navigatePage
import com.movtery.zalithlauncher.game.download.assets.platform.nextPage
import com.movtery.zalithlauncher.game.download.assets.platform.previousPage
import com.movtery.zalithlauncher.game.download.assets.platform.searchAssets
import com.movtery.zalithlauncher.game.download.assets.utils.ModTranslations
import com.movtery.zalithlauncher.game.download.assets.utils.searchMcMods
import com.movtery.zalithlauncher.game.download.resources.ResourceProviders
import com.movtery.zalithlauncher.game.download.resources.ResourceType
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersion
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersions
import com.movtery.zalithlauncher.game.versioninfo.popularVersions
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.screens.content.download.assets.elements.AssetsPage
import com.movtery.zalithlauncher.ui.screens.content.download.assets.elements.ResultListLayout
import com.movtery.zalithlauncher.ui.screens.content.download.assets.elements.SearchAssetsState
import com.movtery.zalithlauncher.ui.screens.content.download.assets.elements.SearchFilter
import com.movtery.zalithlauncher.utils.animation.swapAnimateDpAsState
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "SearchAssetsScreen"

/**
 * 资源搜索屏幕的 view model
 * @param initialPlatform 初始设定的平台
 * @param platformClasses 资源搜索的类型
 * @param enableModLoader 该资源类型是否使用模组加载器过滤器
 *   （只有 Mod 与整合包对加载器敏感，资源包 / 光影 / 存档不该被加载器过滤）
 */
private class SearchScreenViewModel(
    initialPlatform: SearchPlatform,
    private val platformClasses: PlatformClasses,
    private val enableModLoader: Boolean,
    initialGameVersion: String? = null,
    initialLoaderName: String? = null
): ViewModel() {
    var searchResult by mutableStateOf<SearchAssetsState>(SearchAssetsState.Searching)
    val pages = mutableStateListOf<AssetsPage?>()

    /** 目标平台选项；SearchPlatform.ALL 表示同时搜索全部来源并合并结果 */
    var searchPlatform by mutableStateOf(initialPlatform)

    /** 目标实例的加载器名称，用于为每个来源分别解析对应的加载器过滤器 */
    private val instanceLoaderName: String? = initialLoaderName

    /**
     * 用户手动选择的加载器名称；为 null 表示跟随目标实例（Context First）
     *
     * 这里存的是**名称**而不是某个来源的过滤器对象：
     * 加载器过滤器是来源特有的类型，CurseForge 的过滤器不能直接传给 Modrinth，
     * 所以每次搜索前都按目标来源重新解析。
     */
    private var selectedLoaderName: String? = null

    /** 为指定来源解析加载器过滤器（不同来源的过滤器类型不同） */
    private fun loaderFor(platform: Platform): PlatformDisplayLabel? =
        resolveModloader(SearchPlatform.of(platform), instanceLoaderName)

    /** 界面参照来源：「所有」时以 CurseForge 作为类别与加载器列表的参照 */
    val referencePlatform: Platform
        get() = searchPlatform.platform ?: Platform.CURSEFORGE

    /**
     * 界面应展示的加载器过滤条件（按参照来源解析）
     *
     * 该资源类型不使用加载器过滤器时返回 null，避免界面显示一个并不生效的条件。
     */
    val currentModloader: PlatformDisplayLabel?
        get() = if (!enableModLoader) null else {
            selectedLoaderName
                ?.let { name -> resolveModloader(SearchPlatform.of(referencePlatform), name) }
                ?: loaderFor(referencePlatform)
        }

    /**
     * 为指定来源构建搜索过滤条件
     *
     * ⚠️ 加载器与类别都是**来源特有**的过滤条件：
     * 之前这里只在「所有」聚合搜索时重新解析，单一来源搜索直接使用原始过滤条件；
     * 而切换平台时又会把加载器清空，于是搜索退化成「完全不按加载器过滤」，
     * 结果里混进其他加载器的资源，点一键安装时才报「没有兼容版本」。
     * 现在两种搜索路径都统一走这里。
     *
     * ⚠️ 同时，**加载器过滤器只在 [enableModLoader] 为真时才会附加**：
     * 资源包 / 光影 / 存档并不按模组加载器分类，
     * 把实例的加载器（例如 Fabric）当成过滤条件传下去会让结果几乎为空
     * （Modrinth 的光影会被过滤成 0 条，资源包只剩极少数被作者打了加载器标签的项目）。
     */
    private fun buildFilter(
        platform: Platform,
        filter: PlatformSearchFilter = searchFilter
    ): PlatformSearchFilter = filter.copy(
        modloader = if (enableModLoader) {
            selectedLoaderName
                ?.let { name -> resolveModloader(SearchPlatform.of(platform), name) }
                ?: loaderFor(platform)
        } else null,
        //类别 ID 在不同来源之间不通用：只把它下发给「参照来源」（「所有」时 = CurseForge），
        //其余来源一律清空，绝不把 A 来源的类别 ID 传给 B 来源
        categories = filter.categories.takeIf { platform == referencePlatform } ?: emptyList()
    )

    /** 当前资源类型可用的来源（例如存档只有 CurseForge 提供） */
    private val supportedPlatforms: List<Platform> = SearchPlatform.ALL_PLATFORMS.filter { platform ->
        ResourceProviders.of(platform).supports(ResourceType.of(platformClasses))
    }

    /**
     * 本次搜索实际会请求的来源
     *
     * 指定了单一平台时就是它自己；选择「所有」时是所有支持该资源类型的来源。
     */
    private val effectivePlatforms: List<Platform>
        get() = searchPlatform.platform?.let { listOf(it) } ?: supportedPlatforms

    /**
     * 是否可以使用「类别」过滤器
     *
     * 类别 ID 是**来源特有**的，只有在实际只查一个来源时选择才有意义。
     * 之前判断依据是「是否选了所有平台」，
     * 导致存档这种「只有 CurseForge 提供、又固定使用所有平台」的类型
     * 永远看不到也选不了类别。
     */
    val categoryFilterAvailable: Boolean
        get() = effectivePlatforms.size == 1

    //上下文优先：若已知目标实例的 Minecraft 版本与模组加载器，直接作为初始过滤条件
    var searchFilter by mutableStateOf(
        PlatformSearchFilter(
            gameVersion = initialGameVersion.orEmpty(),
            //默认按总下载量排序
            sortField = PlatformSortField.DOWNLOADS
        )
    )

    private val _searchedMcMods = MutableStateFlow<List<ModTranslations.McMod>>(emptyList())
    /** 搜索得到的所有 MCMOD 项目 */
    val searchedMcMods = _searchedMcMods.asStateFlow()
    private val _searchedVersions = MutableStateFlow<List<String>>(emptyList())
    /** 搜索得到的所有Minecraft版本 */
    val searchedVersions = _searchedVersions.asStateFlow()

    var currentSearchJob: Job? = null
    var currentSearchMCMODSJob: Job? = null
    var currentSearchVersionJob: Job? = null

    /**
     * 把实例的模组加载器名称映射为当前平台的加载器过滤器
     *
     * 这样从「版本设置 → 资源管理」进入时，加载器也会自动选中，
     * 不需要用户再手动选择 Forge / Fabric / NeoForge / Quilt。
     */
    private fun resolveModloader(
        platform: SearchPlatform,
        loaderName: String?
    ): PlatformDisplayLabel? {
        if (loaderName.isNullOrBlank()) return null
        return when (platform) {
            //「所有」时按初始的首个来源（CurseForge）解析加载器标签
            SearchPlatform.ALL, SearchPlatform.CURSEFORGE -> curseForgeModLoaderFilters.firstOrNull {
                it.getDisplayName().equals(loaderName, ignoreCase = true)
            }
            SearchPlatform.MODRINTH, SearchPlatform.BBSMC -> modrinthModLoaderFilters.firstOrNull {
                it.getDisplayName().equals(loaderName, ignoreCase = true)
            }
        }
    }

    /**
     * 搜索单个来源
     * @return 搜索失败时返回 null
     */
    private suspend fun searchSingle(
        platform: Platform,
        filter: PlatformSearchFilter
    ): PlatformSearchResult? {
        //加载器与类别都是「来源相关」的过滤条件：
        //- 加载器：不同来源的过滤器类型不同，按来源重新解析
        //- 类别：不同来源的类别 ID 不通用，「所有」模式下选择的类别属于参照来源，
        //        直接传给其他来源会匹配失败，因此聚合时清空
        val platformFilter = buildFilter(platform, filter)
        var result: PlatformSearchResult? = null
        searchAssets(
            searchPlatform = platform,
            searchFilter = platformFilter,
            platformClasses = platformClasses,
            onSuccess = { result = it },
            onError = { result = null }
        )
        return result
    }

    /**
     * 仅更新搜索名称
     */
    fun updateNameFilter(searchName: String) {
        searchFilter = searchFilter.copy(searchName = searchName)
        currentSearchMCMODSJob?.cancel()
        currentSearchMCMODSJob = viewModelScope.launch {
            val result = try {
                searchName.searchMcMods(classes = platformClasses) ?: emptyList()
            } catch (_: CancellationException) {
                emptyList()
            }.take(20) //仅展示20个搜索结果
            withContext(Dispatchers.Main) {
                _searchedMcMods.update { result }
            }
            currentSearchMCMODSJob = null
        }
    }

    /**
     * 仅更新版本名称
     */
    fun updateVersionFilter(version: String) {
        searchFilter = searchFilter.copy(gameVersion = version)
        refreshVerSuggestions(version)
    }

    private fun refreshVerSuggestions(
        version: String
    ) {
        currentSearchVersionJob?.cancel()
        currentSearchVersionJob = viewModelScope.launch {
            val allVersions = MinecraftVersions.allVersions.value
            val result: List<String> = when {
                version.isEmpty() -> popularVersions
                allVersions.isEmpty() -> popularVersions.filter { ver ->
                    ver.contains(version)
                }.take(20) //仅展示20个搜索结果
                else -> allVersions.filter {
                    it.version.id.contains(version) &&
                            //CurseForge只能使用正式版进行过滤
                            (!searchPlatform.selectsCurseForge || it.type == MinecraftVersion.Type.Release)
                }.map { it.version.id }.take(20) //仅展示20个搜索结果
            }
            withContext(Dispatchers.Main) {
                _searchedVersions.update { result }
            }
            currentSearchVersionJob = null
        }
    }

    /**
     * 重置并重新搜索
     */
    fun resetSearch() {
        pages.clear()
        searchFilter = searchFilter.copy(index = 0) //重置索引到起始处
        search()
    }

    /**
     * 更新过滤器时，重置已有结果，重新触发搜索
     */
    fun researchWithFilter(filter: PlatformSearchFilter) {
        pages.clear()
        searchFilter = filter.copy(index = 0) //重置索引到起始处
        search()
    }

    /**
     * 切换目标平台
     *
     * 加载器选择回归「跟随目标实例」，并按新来源重新解析对应的加载器过滤器，
     * 避免切平台后丢失加载器条件。
     */
    fun updatePlatform(platform: SearchPlatform) {
        searchPlatform = platform
        selectedLoaderName = null
        researchWithFilter(searchFilter.copy(categories = emptyList()))
    }

    /**
     * 手动选择加载器
     *
     * @param modloader 传入 null 表示重新跟随目标实例的加载器
     */
    fun updateModloader(modloader: PlatformDisplayLabel?) {
        selectedLoaderName = modloader?.getDisplayName()
        researchWithFilter(searchFilter)
    }

    private fun putResult(result: PlatformSearchResult) {
        result.getAssetsPage(platformClasses).also { page ->
            Logger.info(TAG, "Searched page info: {pageNumber: ${page.pageNumber}, pageIndex: ${page.pageIndex}, totalPage: ${page.totalPage}, isLastPage: ${page.isLastPage}}")

            val targetIndex = page.pageNumber - 1

            if (pages.size > targetIndex) {
                pages[targetIndex] = page //替换已有页
            } else {
                while (pages.size < targetIndex) {
                    pages += null
                }
                pages += page
            }

            searchResult = SearchAssetsState.Success(page)
        }
    }

    fun search() {
        currentSearchJob?.cancel() //取消上一个搜索

        currentSearchJob = viewModelScope.launch {
            searchResult = SearchAssetsState.Searching

            val single = searchPlatform.platform
            if (single != null) {
                //单一来源：同样要按该来源重新解析加载器过滤器
                searchAssets(
                    searchPlatform = single,
                    searchFilter = buildFilter(single),
                    platformClasses = platformClasses,
                    onSuccess = { result ->
                        putResult(result)
                    },
                    onError = {
                        searchResult = it
                    }
                )
                return@launch
            }

            //「所有」：并发搜索**该资源类型真正支持的**全部来源，把结果合并到同一个列表
            //（例如存档只有 CurseForge 提供，就不该再去请求 Modrinth）
            val results = supportedPlatforms
                .map { platform -> async { searchSingle(platform, searchFilter) } }
                .awaitAll()
                .filterNotNull()

            if (results.isEmpty()) {
                searchResult = SearchAssetsState.Error(
                    androidText(R.string.download_assets_search_failed)
                )
            } else {
                putResult(AggregatedSearchResult(results))
            }
        }
    }

    init {
        //初始化后，执行一次搜索
        search()
        refreshVerSuggestions("")
        viewModelScope.launch {
            runCatching {
                MinecraftVersions.refreshVersions(force = false)
            }.onFailure {
                Logger.warning(TAG, "Failed to refresh Minecraft versions")
            }
        }
    }

    override fun onCleared() {
        currentSearchJob?.cancel()
        currentSearchMCMODSJob?.cancel()
    }
}

@Composable
private fun rememberSearchAssetsViewModel(
    navKey: TitledNavKey,
    initialPlatform: SearchPlatform,
    platformClasses: PlatformClasses,
    enableModLoader: Boolean,
    initialGameVersion: String? = null,
    initialLoaderName: String? = null
): SearchScreenViewModel {
    val screenKey = navKey.toString()
    return viewModel(
        //把初始上下文纳入 key：切换目标实例时使用独立的搜索状态
        key = "${screenKey}_search_${initialGameVersion.orEmpty()}_${initialLoaderName.orEmpty()}"
    ) {
        SearchScreenViewModel(
            initialPlatform = initialPlatform,
            platformClasses = platformClasses,
            enableModLoader = enableModLoader,
            initialGameVersion = initialGameVersion,
            initialLoaderName = initialLoaderName
        )
    }
}

/**
 * @param parentScreenKey 父屏幕Key
 * @param parentCurrentKey 父屏幕当前Key
 * @param screenKey 屏幕的Key
 * @param currentKey 当前的Key
 * @param platformClasses 搜索资源的分类
 * @param initialPlatform 初始搜索平台
 * @param onPlatformChange 搜索平台变更
 * @param enablePlatform 是否允许更改平台
 * @param getCategories 根据平台获取可用的资源类别过滤器
 * @param enableModLoader 是否允许更改模组加载器
 * @param getModloaders 根据平台获取可用的模组加载器过滤器
 * @param mapCategories 通过平台获取类别本地化信息
 * @param swapToDownload 跳转到下载详情页
 * @param extraFilter 额外的过滤器UI
 */
@Composable
fun SearchAssetsScreen(
    mainScreenKey: TitledNavKey?,
    parentScreenKey: TitledNavKey,
    parentCurrentKey: TitledNavKey?,
    screenKey: TitledNavKey,
    currentKey: TitledNavKey?,
    platformClasses: PlatformClasses,
    initialPlatform: SearchPlatform,
    onPlatformChange: (SearchPlatform) -> Unit = {},
    enablePlatform: Boolean = true,
    getCategories: (Platform) -> List<PlatformFilterCode>,
    enableModLoader: Boolean = false,
    getModloaders: (Platform) -> List<PlatformDisplayLabel> = { emptyList() },
    mapCategories: (Platform, String) -> PlatformFilterCode?,
    swapToDownload: (Platform, projectId: String, iconUrl: String?) -> Unit = { _, _, _ -> },
    /**
     * 资源安装上下文（目标游戏实例名称）
     *
     * 从「版本设置 → 资源管理」进入时，自动使用该实例的 Minecraft 版本作为过滤条件，
     * 不需要用户再手动选择版本。
     */
    installTargetVersion: String? = null,
    /**
     * 搜索结果的一键安装回调；为 null 时不显示安装按钮（纯浏览模式）
     * 入参为 (平台, 项目ID, 图标链接)
     */
    onQuickInstall: ((Platform, projectId: String, iconUrl: String?) -> Unit)? = null,
    extraFilter: (LazyListScope.() -> Unit)? = null
) {
    //上下文优先：解析目标实例的 Minecraft 版本与模组加载器
    val instanceContext = remember(installTargetVersion) {
        val info = installTargetVersion
            ?.let { name -> VersionsManager.versions.value.firstOrNull { it.getVersionName() == name } }
            ?.getVersionInfo()
        (info?.minecraftVersion) to (info?.loaderInfo?.loader?.displayName)
    }
    val initialGameVersion = instanceContext.first
    val initialLoaderName = instanceContext.second
    val viewModel: SearchScreenViewModel = rememberSearchAssetsViewModel(
        navKey = screenKey,
        initialPlatform = initialPlatform,
        platformClasses = platformClasses,
        //只有启用了加载器过滤的资源类型才会把实例的加载器带进搜索条件
        enableModLoader = enableModLoader,
        initialGameVersion = initialGameVersion,
        initialLoaderName = initialLoaderName
    )

    //跟随平台自动变更的内容
    //「所有」时以 CurseForge 作为类别/加载器列表的参照来源
    val concretePlatform = viewModel.referencePlatform
    val categories = remember(concretePlatform) {
        getCategories(concretePlatform)
    }
    val modloaders = remember(concretePlatform) {
        getModloaders(concretePlatform)
    }

    BaseScreen(
        levels1 = listOf(
            Pair(NestedNavKey.Download::class.java, mainScreenKey)
        ),
        Triple(parentScreenKey, parentCurrentKey, false),
        Triple(screenKey, currentKey, false)
    ) { isVisible ->
        Row {
            val yOffset by swapAnimateDpAsState(targetValue = (-40).dp, swapIn = isVisible)
            ResultListLayout(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(7f)
                    .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
                classes = platformClasses,
                searchState = viewModel.searchResult,
                onReload = {
                    viewModel.search()
                },
                swapToDownload = swapToDownload,
                onQuickInstall = onQuickInstall,
                onPreviousPage = { pageNumber ->
                    previousPage(
                        pageNumber = pageNumber,
                        pages = viewModel.pages,
                        index = viewModel.searchFilter.index,
                        limit = viewModel.searchFilter.limit,
                        onSuccess = { previousPage ->
                            viewModel.searchResult = SearchAssetsState.Success(previousPage)
                        },
                        onSearch = { newIndex ->
                            viewModel.searchFilter = viewModel.searchFilter.copy(index = newIndex)
                            viewModel.search() //搜索上一页
                        }
                    )
                },
                onNextPage = { pageNumber, isLastPage ->
                    nextPage(
                        pageNumber = pageNumber,
                        isLastPage = isLastPage,
                        pages = viewModel.pages,
                        index = viewModel.searchFilter.index,
                        limit = viewModel.searchFilter.limit,
                        onSuccess = { nextPage ->
                            viewModel.searchResult = SearchAssetsState.Success(nextPage)
                        },
                        onSearch = { newIndex ->
                            viewModel.searchFilter = viewModel.searchFilter.copy(index = newIndex)
                            viewModel.search() //搜索下一页
                        }
                    )
                },
                onNavigatePage = { pageNumber ->
                    navigatePage(
                        pageNumber = pageNumber,
                        pages = viewModel.pages,
                        limit = viewModel.searchFilter.limit,
                        onSuccess = { nextPage ->
                            viewModel.searchResult = SearchAssetsState.Success(nextPage)
                        },
                        onSearch = { newIndex ->
                            viewModel.searchFilter = viewModel.searchFilter.copy(index = newIndex)
                            viewModel.search() //搜索目标页
                        }
                    )
                }
            )

            val xOffset by swapAnimateDpAsState(
                targetValue = 40.dp,
                swapIn = isVisible,
                isHorizontal = true
            )
            val searchedMcMods by viewModel.searchedMcMods.collectAsStateWithLifecycle()
            val searchedVersions by viewModel.searchedVersions.collectAsStateWithLifecycle()
            SearchFilter(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(3f)
                    .offset { IntOffset(x = xOffset.roundToPx(), y = 0) },
                contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp, end = 12.dp),
                enablePlatform = enablePlatform,
                searchPlatform = viewModel.searchPlatform,
                onPlatformChange = {
                    //切换平台时按新来源重新解析加载器，避免加载器条件被丢掉
                    viewModel.updatePlatform(it)
                    onPlatformChange(it)
                },
                searchName = viewModel.searchFilter.searchName,
                onSearchNameChange = {
                    viewModel.updateNameFilter(it)
                },
                onSearch = {
                    viewModel.resetSearch()
                },
                searchedMcMods = searchedMcMods,
                searchedVersions = searchedVersions,
                gameVersion = viewModel.searchFilter.gameVersion,
                onGameVersionChange = {
                    viewModel.updateVersionFilter(it)
                },
                sortField = viewModel.searchFilter.sortField,
                onSortFieldChange = {
                    viewModel.researchWithFilter(
                        viewModel.searchFilter.copy(sortField = it)
                    )
                },
                //类别列表与加载器列表一样，以参照来源为准（「所有」时 = CurseForge）
                allCategories = categories,
                categories = viewModel.searchFilter.categories,
                //多来源时类别只作用于参照来源，在标题里标明，避免误以为对所有来源都生效
                categorySourceName = if (viewModel.categoryFilterAvailable) {
                    null
                } else {
                    viewModel.referencePlatform.displayName
                },
                onCategoryChanged = { categories ->
                    viewModel.researchWithFilter(
                        viewModel.searchFilter.copy(categories = categories)
                    )
                },
                enableModLoader = enableModLoader,
                modloaders = modloaders,
                //加载器过滤器是来源特有的，这里展示的是按当前来源解析后的结果
                modloader = viewModel.currentModloader,
                onModLoaderChange = {
                    viewModel.updateModloader(it)
                },
                extraFilter = extraFilter
            )
        }
    }
}