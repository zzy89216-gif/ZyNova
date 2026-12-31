/*
 * Provenance: ZyNova （原创新增）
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

package com.movtery.zalithlauncher.game.home

import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.version.multiplayer.AllServers
import com.movtery.zalithlauncher.game.version.multiplayer.ServerData
import com.movtery.zalithlauncher.game.version.saves.SaveData
import com.movtery.zalithlauncher.game.version.saves.parseLevelDatFile
import com.movtery.zalithlauncher.setting.launcherMMKV
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "HomeData"

/**
 * 主页上的一个本地世界
 */
data class HomeWorld(
    val instance: Version,
    val save: SaveData,
    /**
     * 最后游玩时间（毫秒）
     *
     * 优先用存档 `level.dat` 里记录的上次保存时间；老存档 / 损坏存档没有这个字段时，
     * 退化为存档目录的修改时间（只看文件属性，不解析文件内容，失败按 0 处理）。
     * 「最近游玩的 4 个世界」与「更多世界」列表都按这个值倒序。
     *
     * ⚠️ 在**构造时**算好（构造发生在 IO 线程的存档扫描里），
     * 不要写成 `get()` 每次现查：列表排序会在主线程反复比较，那样会变成一串文件系统调用。
     */
    val lastPlayedMillis: Long = save.lastPlayed?.takeIf { it > 0L }
        ?: runCatching { save.saveFile.lastModified() }.getOrDefault(0L)
) {
    val name: String get() = save.levelName ?: save.saveFile.name
}

/**
 * 主页上的一个已保存服务器
 *
 * @param lastPlayedMillis 最近加入时间：优先启动器记录的加入时间，
 * 老服务器没有记录时退化为 `servers.dat` 修改时间（添加/编辑时间），
 * 保证已有服务器也能进「最近游玩」混排，而不是永远排在世界后面被截掉。
 */
data class HomeServer(
    val instance: Version,
    val server: ServerData,
    val lastPlayedMillis: Long = 0L
)

/** 服务器最近加入时间记录：servers.dat 无此字段，存启动器 MMKV，不改游戏数据。 */
object ServerLastPlayedStore {
    private const val PREFIX = "server_last_joined_v1:"
    internal fun key(instanceName: String, address: String): String =
        PREFIX + instanceName + "\n" + address.trim().lowercase()
    fun recordJoined(instanceName: String, address: String) {
        if (address.isBlank()) return
        runCatching { launcherMMKV().putLong(key(instanceName, address), System.currentTimeMillis()).apply() }
    }
    fun lastJoinedMillis(instanceName: String, address: String): Long =
        runCatching { launcherMMKV().getLong(key(instanceName, address), 0L) }.getOrDefault(0L).coerceAtLeast(0L)
}

/** 主页「最近游玩」一条：本地世界或已保存服务器，混排共用。 */
sealed interface HomeRecentEntry {
    val lastPlayedMillis: Long
    val name: String
    data class World(val world: HomeWorld) : HomeRecentEntry {
        override val lastPlayedMillis get() = world.lastPlayedMillis
        override val name get() = world.name
    }
    data class Server(val server: HomeServer) : HomeRecentEntry {
        override val lastPlayedMillis get() = server.lastPlayedMillis
        override val name get() = server.server.name
    }
}

/** 世界与服务器按最近时间混排取前 [limit] 条；无时间排最后、同时间按名称稳定。 */
internal fun mergeRecentEntries(
    worlds: List<HomeWorld>,
    servers: List<HomeServer>,
    limit: Int
): List<HomeRecentEntry> =
    (worlds.map(HomeRecentEntry::World) + servers.map(HomeRecentEntry::Server))
        .sortedWith { a, b ->
            val at = a.lastPlayedMillis > 0L; val bt = b.lastPlayedMillis > 0L
            when {
                at != bt -> if (at) -1 else 1
                at && a.lastPlayedMillis != b.lastPlayedMillis ->
                    b.lastPlayedMillis.compareTo(a.lastPlayedMillis)
                else -> a.name.compareTo(b.name, ignoreCase = true)
            }
        }
        .take(limit.coerceAtLeast(0))

/**
 * 主页上的一个「游戏实例模块」
 *
 * 主页以版本为模块组织内容：每个模块就是一个已安装的游戏实例，
 * 模块内部直接展示该实例自己的本地世界与已保存服务器。
 *
 * @param instance 游戏实例
 * @param minecraftVersion 该实例的 Minecraft 版本
 * @param loaderName 该实例的模组加载器名称（原版为 null）
 * @param worlds 该实例的本地世界
 * @param servers 该实例的已保存服务器
 */
data class HomeInstance(
    val instance: Version,
    val minecraftVersion: String,
    val loaderName: String?,
    val worlds: List<HomeWorld>,
    val servers: List<HomeServer>
) {
    /** 该实例是否没有任何世界与服务器 */
    val isEmpty: Boolean get() = worlds.isEmpty() && servers.isEmpty()
}

/**
 * 主页统一数据访问接口
 *
 * 卡片式主页与自定义主页共用同一套数据入口，
 * 避免每个主页各自去扫描文件系统。
 *
 * 所有数据都在真正需要时才读取（按需加载），
 * 启动器启动时不会进行一次性的全盘扫描。
 */
object HomeDataProvider {
    /** 单个模块内最多展示的世界 / 服务器数量 */
    const val DEFAULT_LIMIT = 6

    /** 最多展示多少个实例模块，避免扫描过多实例 */
    private const val MAX_INSTANCES = 4

    /** 单个实例最多解析多少个存档目录（按修改时间取最近的） */
    private const val MAX_WORLDS_TO_SCAN = 8

    /** 「更多世界」列表要跨实例聚合：最多扫描多少个最近使用的实例 */
    private const val MAX_INSTANCES_FOR_ALL_WORLDS = 8

    /** 「更多世界」列表里单个实例最多解析多少个存档（主页仍然只用 8 个的限量扫描） */
    private const val MAX_WORLDS_PER_INSTANCE_FOR_LIST = 200

    /** 全部世界列表最多返回多少条，避免极端情况下一次解析几百个存档 */
    private const val MAX_ALL_WORLDS = 300

    /** 「全部世界」列表里单个实例最多读取多少个已保存服务器 */
    private const val MAX_SERVERS_PER_INSTANCE_FOR_LIST = 200

    /** 跨实例服务器列表最多返回多少条，避免极端情况下列表过长 */
    private const val MAX_ALL_SERVERS = 500

    /** 跨实例世界扫描结果的内存缓存有效期（20 秒）：主页与「更多世界」页不会各扫一遍 */
    private const val WORLDS_CACHE_TTL_MS = 20_000L

    /** 世界扫描缓存（时间戳 + 结果）；[invalidateWorlds] 会清掉它 */
    private var worldsCache: Pair<Long, List<HomeWorld>>? = null

    /**
     * 按「版本模块」组织的主页数据
     *
     * 以最近使用的实例为顺序，每个实例内部带上它自己的世界与服务器。
     */
    suspend fun instances(): List<HomeInstance> = withContext(Dispatchers.IO) {
        val versions = VersionsManager.versions.value
            .filter { it.isValid() }
            .sortedByDescending { version ->
                runCatching { version.getVersionPath().lastModified() }.getOrDefault(0L)
            }
            .take(MAX_INSTANCES)

        versions.map { instance ->
            val info = instance.getVersionInfo()
            HomeInstance(
                instance = instance,
                minecraftVersion = info?.minecraftVersion.orEmpty(),
                loaderName = info?.loaderInfo?.loader?.displayName,
                worlds = scanWorlds(instance),
                servers = loadServers(instance)
            )
        }
    }

    /**
     * 最近使用的 Minecraft 版本
     *
     * 以版本目录的最后修改时间近似"最近使用"。
     */
    suspend fun recentVersions(limit: Int = MAX_INSTANCES): List<Version> = withContext(Dispatchers.IO) {
        VersionsManager.versions.value
            .filter { it.isValid() }
            .sortedByDescending { version ->
                runCatching { version.getVersionPath().lastModified() }.getOrDefault(0L)
            }
            .take(limit)
    }

    /**
     * 本地世界（按上次游玩时间排序）
     */
    suspend fun recentWorlds(limit: Int = DEFAULT_LIMIT): List<HomeWorld> = withContext(Dispatchers.IO) {
        val instance = activeInstance() ?: return@withContext emptyList()
        scanWorlds(instance, limit)
    }

    /**
     * 跨实例聚合的全部本地世界（按最后游玩时间倒序）
     *
     * 使用方：
     * - 主页顶部「最近游玩的 4 个世界」（取前 4 个；调用方自带超时与降级兜底）
     * - 「更多世界」独立列表页（全量展示）
     *
     * 实现：
     * - 只扫描最近使用的 [MAX_INSTANCES_FOR_ALL_WORLDS] 个实例、
     *   每个实例最多解析 [MAX_WORLDS_PER_INSTANCE_FOR_LIST] 个存档目录；
     * - 结果缓存 [WORLDS_CACHE_TTL_MS]，主页回前台刷新 / 反复进出列表页都不会重复扫描；
     * - 调用方可以在写完世界后调用 [invalidateWorlds] 立即失效。
     *
     * @param force 忽略缓存有效期，强制重新扫描
     */
    suspend fun allWorlds(force: Boolean = false): List<HomeWorld> = withContext(Dispatchers.IO) {
        val cached = worldsCache
        if (!force && cached != null &&
            System.currentTimeMillis() - cached.first < WORLDS_CACHE_TTL_MS
        ) {
            return@withContext cached.second
        }

        val versions = VersionsManager.versions.value
            .filter { it.isValid() }
            .sortedByDescending { version ->
                runCatching { version.getVersionPath().lastModified() }.getOrDefault(0L)
            }
            .take(MAX_INSTANCES_FOR_ALL_WORLDS)

        val worlds = mutableListOf<HomeWorld>()
        versions.forEach { instance ->
            ensureActive()
            runCatching {
                scanWorlds(
                    instance = instance,
                    limit = MAX_WORLDS_PER_INSTANCE_FOR_LIST,
                    maxDirs = MAX_WORLDS_PER_INSTANCE_FOR_LIST
                )
            }
                .onFailure { e ->
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    Logger.debug(TAG, "Failed to scan worlds of ${instance.getVersionName()}.", e)
                }
                .getOrNull()
                ?.let(worlds::addAll)
        }

        val result = worlds
            .sortedByDescending { it.lastPlayedMillis }
            .take(MAX_ALL_WORLDS)
        worldsCache = System.currentTimeMillis() to result
        result
    }

    /** 让跨实例世界缓存立即失效（创建 / 导入存档后调用） */
    fun invalidateWorlds() {
        worldsCache = null
    }

    /**
     * 已保存的服务器
     */
    suspend fun savedServers(limit: Int = DEFAULT_LIMIT): List<HomeServer> = withContext(Dispatchers.IO) {
        val instance = activeInstance() ?: return@withContext emptyList()
        loadServers(instance, limit)
    }

    /**
     * 跨实例聚合的全部已保存服务器（议题 #116）
     *
     * 使用方：「全部世界」独立列表页与本地世界混排展示，
     * 服务器和存档都能在同一页快捷进入；同一服务器在多个实例下各保留一条，
     * 用户选哪条就用哪个实例（版本）加入。
     *
     * 实现：`servers.dat` 解析远比存档 `level.dat` 轻，所以不像 [allWorlds]
     * 那样只扫最近的几个实例，而是扫全部有效实例（按最近使用排序）；
     * 单个实例与总数仍有限量（[MAX_SERVERS_PER_INSTANCE_FOR_LIST] /
     * [MAX_ALL_SERVERS]），极端情况下优先保留最近使用实例的服务器。
     * 地址为空的条目无法加入，直接过滤。
     */
    suspend fun allServers(): List<HomeServer> = withContext(Dispatchers.IO) {
        val versions = VersionsManager.versions.value
            .filter { it.isValid() }
            .sortedByDescending { version ->
                runCatching { version.getVersionPath().lastModified() }.getOrDefault(0L)
            }

        val servers = mutableListOf<HomeServer>()
        versions.forEach { instance ->
            if (servers.size >= MAX_ALL_SERVERS) return@forEach
            ensureActive()
            //loadServers 内部已兜底单个实例的读取失败（返回空列表），一个坏文件不拖垮整页
            loadServers(instance, MAX_SERVERS_PER_INSTANCE_FOR_LIST)
                .filter { it.server.originIp.isNotBlank() }
                .let(servers::addAll)
        }
        servers.take(MAX_ALL_SERVERS)
    }

    /**
     * 当前活跃实例：优先当前选中版本，否则取第一个有效版本
     */
    private fun activeInstance(): Version? =
        VersionsManager.currentVersion.value?.takeIf { it.isValid() }
            ?: VersionsManager.versions.value.firstOrNull { it.isValid() }

    /**
     * 读取某个实例已保存的服务器
     */
    private suspend fun loadServers(
        instance: Version,
        limit: Int = DEFAULT_LIMIT
    ): List<HomeServer> {
        return runCatching {
            val dataFile = File(instance.getGameDir(), "servers.dat")
            if (!dataFile.isFile) return emptyList()

            val allServers = AllServers()
            allServers.loadServers(dataFile)
            allServers.serverList.take(limit).map { server ->
                HomeServer(
                    instance, server,
                    ServerLastPlayedStore.lastJoinedMillis(instance.getVersionName(), server.originIp)
                        .takeIf { it > 0L }
                        ?: runCatching { dataFile.lastModified() }.getOrDefault(0L)
                )
            }
        }.getOrElse { e ->
            //⚠️ 协程被取消（离开页面 / 切换实例）不是「读取失败」，不能记 WARNING 也不能吞掉取消信号
            if (e is kotlinx.coroutines.CancellationException) throw e
            Logger.warning(TAG, "Failed to read saved servers of ${instance.getVersionName()}.", e)
            emptyList()
        }
    }

    /**
     * 扫描某个实例下的本地世界
     *
     * 按目录修改时间先筛出最近改动过的若干存档，
     * 避免为了展示几张卡片而解析用户全部的存档数据。
     */
    private suspend fun scanWorlds(
        instance: Version,
        limit: Int = DEFAULT_LIMIT,
        /** 最多解析多少个存档目录（按修改时间取最近的）；主页与「更多世界」页需求不同 */
        maxDirs: Int = MAX_WORLDS_TO_SCAN
    ): List<HomeWorld> {
        val savesDir = File(instance.getGameDir(), "saves")
        if (!savesDir.isDirectory) return emptyList()

        val dirs = savesDir.listFiles()
            ?.filter { it.isDirectory }
            ?.sortedByDescending { it.lastModified() }
            ?.take(maxDirs)
            ?: return emptyList()

        val worlds = mutableListOf<HomeWorld>()
        dirs.forEach { dir ->
            //「更多世界」页可能一次解析上百个存档，允许用户返回时立刻取消
            currentCoroutineContext().ensureActive()
            runCatching {
                val data = parseLevelDatFile(
                    saveFile = dir,
                    levelDatFile = File(dir, "level.dat"),
                    worldGenDatFile = File(dir, "data/minecraft/world_gen_settings.dat")
                        .takeIf { it.isFile && it.exists() }
                )
                worlds.add(HomeWorld(instance, data))
            }.onFailure { e ->
                //协程取消不是「存档读不出来」，别把取消记成坏存档
                if (e is kotlinx.coroutines.CancellationException) throw e
                Logger.debug(TAG, "Skipped an unreadable world: ${dir.name} (${e.message})")
            }
        }

        return worlds
            .sortedByDescending { it.lastPlayedMillis }
            .take(limit)
    }
}
