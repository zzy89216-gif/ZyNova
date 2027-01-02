/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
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

package com.movtery.zalithlauncher.game.renderer

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.renderer.ironizedzink.IRONIZED_ZINK_UNIQUE_IDENTIFIER
import com.movtery.zalithlauncher.game.renderer.mobileglues.MOBILE_GLUES_UNIQUE_IDENTIFIER
import com.movtery.zalithlauncher.game.version.installed.utils.isLowerVer

/**
 * 「已知必崩」的渲染器 × Minecraft 版本组合。
 *
 * 与渲染器声明支持的 `minMCVer / maxMCVer` **不是一回事**：
 * 声明区间表示「这个渲染器不打算支持该版本」（例如 GL4ES 只到 1.21.4），
 * 本表记录的是「宣传上支持、但在这台机器的这个版本上一启动就崩」的上游缺陷。
 * 这类问题启动器侧修不了，只能避开，并明确告诉用户原因。
 *
 * 使用方：
 * - [Renderers.isCompatible]：兼容性判定把它算进去，旧「自动」迁移与
 *   「手动选了跑不了的渲染器」的回退都会自动绕开；
 * - `LauncherElements` 的启动前检查：兜底再拦一次（例如所有候选都不兼容、或插件注入了渲染器），
 *   弹窗说明原因，用户可以明确选择「仍然启动」；
 * - 实例设置页的渲染器列表：给不兼容的选项直接标出来。
 *
 * ⚠️ 新增条目时请同时写清**证据**（用户 crash 报告 / 上游 issue），
 * 不要凭「性能不好」这类主观判断往这里加，否则用户会莫名其妙被换渲染器。
 */
object RendererCompatibility {
    /**
     * 一条已知问题：某个渲染器在 [minBrokenMCVersion] **及之后**的 Minecraft 版本上启动即崩溃。
     *
     * @param minBrokenMCVersion 从此版本开始必崩（含该版本）
     * @param reasonRes 给用户看的完整原因与建议（该语言的字符串资源）
     */
    data class KnownCrash(
        val rendererIdentifier: String,
        val minBrokenMCVersion: String,
        val reasonRes: Int,
        /**
         * 同一个渲染器以插件形式安装时的识别词（渲染器 id / 显示名，小写匹配）。
         * 插件渲染器的唯一标识符是包名，与内置标识符不同（议题 #167：
         * 用户选的是插件版 MobileGlues，只认内置标识符的名单拦不住它，
         * 26.3 照样除零崩溃）。为空表示只认内置标识符。
         */
        val pluginNameKeywords: List<String> = emptyList(),
    )

    private val KNOWN_CRASHES = listOf(
        //议题 #106 第 3、4 条：MC 26.3 起 renderpearl 的 DynamicGpuDataStorageMapped
        //会按驱动上报的缓冲对齐值算尺寸；MobileGlues 对这类查询返回 0，
        //于是 Mth.positiveCeilDiv → Math.floorDiv 除零，连主菜单都进不去。
        //用户连续 3 次启动全部复现（crash 报告 18.47.23 / 19.04.01 / 19.07.20 内容一致），
        //同一实例换 Ironized Zink 可正常进游戏 → 可以排除模组因素。
        KnownCrash(
            rendererIdentifier = MOBILE_GLUES_UNIQUE_IDENTIFIER,
            minBrokenMCVersion = "26.3",
            reasonRes = R.string.renderer_known_crash_mobileglues_263,
            //插件版 MobileGlues（FCL 渲染器插件等）id/显示名以独立词出现 mobileglues
            pluginNameKeywords = listOf("mobileglues"),
        ),
    )

    /** 名字/id 里关键词以独立词出现才算命中（分隔符为非字母数字）。 */
    private fun matchesPluginKeyword(value: String?, keyword: String): Boolean =
        value?.split(Regex("[^A-Za-z0-9]+"))
            ?.any { it.equals(keyword, ignoreCase = true) } == true

    /**
     * 查出该渲染器在指定 Minecraft 版本上是否有已知的「启动即崩溃」问题。
     *
     * @param rendererIdentifier 渲染器唯一标识符
     * @param mcVersion 实例的 Minecraft 版本；为空（版本信息缺失）时一律返回 `null`，
     *                  不做任何猜测——缺少版本号不代表这个组合有问题
     */
    fun findKnownCrash(
        rendererIdentifier: String?,
        mcVersion: String?,
        rendererName: String? = null,
        rendererId: String? = null,
    ): KnownCrash? {
        val normalized = normalizeMcVersion(mcVersion) ?: return null
        if (rendererIdentifier.isNullOrBlank() &&
            rendererName.isNullOrBlank() && rendererId.isNullOrBlank()
        ) return null
        return KNOWN_CRASHES.firstOrNull { rule ->
            //标识符比较把常量放左边：插件渲染器返回 null 标识符时也不能空指针
            val matches = rule.rendererIdentifier.equals(rendererIdentifier) ||
                    rule.pluginNameKeywords.any { keyword ->
                        //只认独立词：MobileGluesFix、NotMobileGlues 这类别的插件不误拦
                        matchesPluginKeyword(rendererName, keyword) ||
                                matchesPluginKeyword(rendererId, keyword)
                    }
            matches && !normalized.isLowerVer(rule.minBrokenMCVersion)
        }
    }

    /**
     * 把实例的 Minecraft 版本字符串归一化成可比较的版本号。
     *
     * 实例 JSON / 目录名里拿到的版本可能带加载器后缀（如 `1.21.4-forge`）、
     * 空格或干脆是自定义名字。直接拿去和 `26.3` 比较时，未知格式会被
     * 版本比较器当成「比一切都新」，导致老版本被误判为已知必崩、
     * 或新版本漏判。这里只提取开头的正式版号（`26.4.1`，
     * 含 `-snapshot-N` / `-pre-N` / `-rc-N` 后缀）或旧快照号（`25w46a`），
     * 提取不到返回 `null`（未知，不做猜测）。
     */
    fun normalizeMcVersion(mcVersion: String?): String? {
        val raw = mcVersion?.trim().orEmpty()
        if (raw.isEmpty()) return null
        RELEASE_PREFIX.find(raw)?.let { return it.value }
        SNAPSHOT_PREFIX.find(raw)?.let { return it.value }
        return null
    }

    private val RELEASE_PREFIX = Regex("""^\d+\.\d+(?:\.\d+)?(?:-(?:snapshot|pre|rc)-\d+)?""")
    private val SNAPSHOT_PREFIX = Regex("""^\d{2}w\d{2}[a-z]""")

    /**
     * 某个渲染器在该版本上「是否已知会崩」的简写，供渲染器列表展示用。
     */
    fun isKnownToCrash(
        rendererIdentifier: String?,
        mcVersion: String?,
        rendererName: String? = null,
        rendererId: String? = null,
    ): Boolean =
        findKnownCrash(rendererIdentifier, mcVersion, rendererName, rendererId) != null

    /**
     * 已知会崩时推荐的替代渲染器；没有推荐时返回 `null`（交给回退顺序挑）。
     *
     * 目前 MC 26.3 及以后优先 Ironized Zink（不限制版本、只要设备有 Vulkan）；
     * 设备没有 Vulkan 时由 [RendererSelection] 的回退顺序继续挑
     * Krypton Wrapper / GL4ES（在其声明支持的版本内）等。
     */
    fun recommendInstead(rendererIdentifier: String?, mcVersion: String?): String? {
        val crash = findKnownCrash(rendererIdentifier, mcVersion) ?: return null
        return if (crash.rendererIdentifier == MOBILE_GLUES_UNIQUE_IDENTIFIER) {
            IRONIZED_ZINK_UNIQUE_IDENTIFIER
        } else null
    }
}
