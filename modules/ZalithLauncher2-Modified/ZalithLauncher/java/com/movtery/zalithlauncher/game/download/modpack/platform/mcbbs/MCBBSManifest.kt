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

package com.movtery.zalithlauncher.game.download.modpack.platform.mcbbs

import com.google.gson.annotations.SerializedName
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.modpack.platform.PackManifest
import com.movtery.zalithlauncher.game.versioninfo.models.GameManifest

data class MCBBSManifest(
    @SerializedName("manifestType")
    val manifestType: String,
    @SerializedName("manifestVersion")
    val manifestVersion: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("version")
    val version: String,
    @SerializedName("author")
    val author: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("fileApi")
    val fileApi: String?,
    @SerializedName("url")
    val url: String,
    @SerializedName("forceUpdate")
    val forceUpdate: Boolean,
    @SerializedName("origins")
    val origins: List<Origin>,
    @SerializedName("addons")
    val addons: List<Addon>,
    @SerializedName("libraries")
    val libraries: List<GameManifest.Library>,
    @SerializedName("files")
    val files: List<AddonFile>,
    @SerializedName("settings")
    val settings: Settings,
    @SerializedName("launchInfo")
    val launchInfo: LaunchInfo
): PackManifest {

    data class Origin(
        @SerializedName("type")
        val type: String,
        @SerializedName("id")
        val id: Int
    )

    data class Addon(
        @SerializedName("id")
        val id: String,
        @SerializedName("version")
        val version: String
    )

    data class Settings(
        @SerializedName("install_mods")
        val installMods: Boolean,

        @SerializedName("install_resourcepack")
        val installResourcepack: Boolean
    )

    data class AddonFile(
        @SerializedName("force")
        val force: Boolean,
        @SerializedName("path")
        val path: String,
        @SerializedName("hash")
        val hash: String
    )

    data class LaunchInfo(
        @SerializedName("minMemory")
        val minMemory: Int,
        @SerializedName("supportJava")
        val supportJava: List<Int>?,

        @SerializedName("launchArgument")
        val launchArguments: List<String>?,

        @SerializedName("javaArgument")
        val javaArguments: List<String>?
    )

    data class ServerInfo(
        @SerializedName("authlibInjectorServer")
        val authlibInjectorServer: String?
    )

    /**
     * 尝试获取 Minecraft 版本
     */
    fun getMinecraftVersion(): String? =
        addons.find { it.id == "game" }?.version

    /**
     * 匹配模组加载器与版本
     */
    fun Addon.retrieveLoader(): Pair<ModLoader, String>? {
        return when (id) {
            "forge" -> ModLoader.FORGE to version
            "neoforge" -> ModLoader.NEOFORGE to version
            "fabric" -> ModLoader.FABRIC to version
            "quilt" -> ModLoader.QUILT to version
            "optifine" -> ModLoader.OPTIFINE to version
            else -> null
        }
    }
}