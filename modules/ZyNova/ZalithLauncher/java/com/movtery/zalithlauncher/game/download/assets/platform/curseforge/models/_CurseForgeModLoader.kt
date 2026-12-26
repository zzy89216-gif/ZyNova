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

package com.movtery.zalithlauncher.game.download.assets.platform.curseforge.models

import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.download.assets.platform.ModLoaderDisplayLabel
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable(with = CurseForgeModLoader.Serializer::class)
@Parcelize
enum class CurseForgeModLoader(val code: Int) : ModLoaderDisplayLabel {
    ANY(0) {
        override fun getDisplayName(): String = ""
    },
    FORGE(1) {
        override fun getDisplayName(): String = ModLoader.FORGE.displayName
    },
    CAULDRON(2) {
        override fun getDisplayName(): String = "Cauldron"
    },
    LITE_LOADER(3) {
        override fun getDisplayName(): String = ModLoader.LITE_LOADER.displayName
    },
    FABRIC(4) {
        override fun getDisplayName(): String = ModLoader.FABRIC.displayName
    },
    QUILT(5) {
        override fun getDisplayName(): String = ModLoader.QUILT.displayName
    },
    NEOFORGE(6) {
        override fun getDisplayName(): String = ModLoader.NEOFORGE.displayName
    };

    override fun index(): Int = this.ordinal

    companion object {
        private val map = entries.associateBy { it.code }
        fun fromCode(code: Int): CurseForgeModLoader = map[code] ?: error("Unknown mod loader code: $code")
    }

    object Serializer : KSerializer<CurseForgeModLoader> {
        override val descriptor: SerialDescriptor =
            PrimitiveSerialDescriptor("CurseForgeModLoader", PrimitiveKind.INT)

        override fun deserialize(decoder: Decoder): CurseForgeModLoader {
            val code = decoder.decodeInt()
            return CurseForgeModLoader.fromCode(code)
        }

        override fun serialize(encoder: Encoder, value: CurseForgeModLoader) {
            encoder.encodeInt(value.code)
        }
    }
}

/**
 * 可视化筛选器支持的模组加载器
 */
val curseForgeModLoaderFilters = listOf(
    CurseForgeModLoader.FORGE,
    CurseForgeModLoader.FABRIC,
    CurseForgeModLoader.NEOFORGE,
    CurseForgeModLoader.QUILT
)