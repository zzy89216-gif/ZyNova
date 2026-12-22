/*
 * Provenance: original （原创新增）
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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.game.oem

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.movtery.zalithlauncher.R

/**
 * 已识别的手机厂商（用于打开各自的游戏空间 / 游戏助手入口）。
 */
enum class OemVendor(val displayName: String, val summaryRes: Int) {
    VIVO("vivo / iQOO", R.string.oem_feature_vivo),
    XIAOMI("Xiaomi / Redmi / POCO", R.string.oem_feature_xiaomi),
    OPPO("OPPO / OnePlus / realme", R.string.oem_feature_oppo),
    SAMSUNG("Samsung", R.string.oem_feature_samsung),
    HUAWEI("Huawei", R.string.oem_feature_huawei),
    HONOR("Honor", R.string.oem_feature_honor),
    REDMAGIC("RedMagic / nubia", R.string.oem_feature_redmagic),
    ASUS("ASUS ROG", R.string.oem_feature_asus),
    OTHER("Android", R.string.oem_feature_other),
}

/**
 * 厂商游戏模式入口适配。
 *
 * 超分、插帧、Monster 模式等功能由系统或厂商应用控制，普通应用无法直接打开；
 * 这里能做的是把本应用声明为游戏，并尽量打开对应系统的游戏空间，让用户把 ZyNova
 * 加入游戏列表、开启性能模式和视效增强。所有入口都先 resolve 再启动，失败不影响调用方。
 */
object OemGameMode {
    fun detect(): OemVendor {
        val vendor = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        return when {
            "vivo" in vendor || "iqoo" in vendor -> OemVendor.VIVO
            "xiaomi" in vendor || "redmi" in vendor || "poco" in vendor -> OemVendor.XIAOMI
            "oppo" in vendor || "oneplus" in vendor || "realme" in vendor -> OemVendor.OPPO
            "samsung" in vendor -> OemVendor.SAMSUNG
            "honor" in vendor -> OemVendor.HONOR
            "huawei" in vendor -> OemVendor.HUAWEI
            "nubia" in vendor || "redmagic" in vendor -> OemVendor.REDMAGIC
            "asus" in vendor -> OemVendor.ASUS
            else -> OemVendor.OTHER
        }
    }

    /**
     * 尝试打开本机游戏空间 / 游戏助手。找不到入口时返回 false。
     */
    fun openGameSpace(context: Context): Boolean {
        val pkg = context.packageName
        val vendor = detect()
        val candidates = ArrayList<Intent>()

        when (vendor) {
            OemVendor.VIVO -> {
                candidates += Intent().setComponent(
                    ComponentName("com.vivo.game", "com.vivo.game.gameview.GameMainActivity")
                ).putExtra("pkgName", pkg)
                addPackageLaunch(context, candidates, "com.vivo.gamecube")
                addPackageLaunch(context, candidates, "com.vivo.game")
            }

            OemVendor.XIAOMI -> {
                candidates += Intent("com.miui.gamebooster.action.SHOW_GAME_BOOSTER")
                    .setPackage("com.miui.gamebooster")
                    .putExtra("package_name", pkg)
                candidates += Intent().setComponent(
                    ComponentName("com.miui.securitycenter", "com.miui.gamebooster.ui.GameBoosterMainActivity")
                )
                addPackageLaunch(context, candidates, "com.miui.securitycenter")
            }

            OemVendor.OPPO -> {
                addPackageLaunch(context, candidates, "com.oplus.games")
                addPackageLaunch(context, candidates, "com.oplus.gameassistant")
                addPackageLaunch(context, candidates, "com.coloros.gamespace")
            }

            OemVendor.SAMSUNG -> {
                addPackageLaunch(context, candidates, "com.samsung.android.game.gamehome")
                addPackageLaunch(context, candidates, "com.samsung.android.game.gametools")
            }

            OemVendor.HUAWEI -> {
                candidates += Intent("com.huawei.gameassistant.intent.action.GAME_ASSISTANT_ENTRY")
                    .setPackage("com.huawei.gameassistant")
                    .putExtra("packageName", pkg)
                addPackageLaunch(context, candidates, "com.huawei.gameassistant")
                addPackageLaunch(context, candidates, "com.huawei.gamebox")
            }

            OemVendor.HONOR -> {
                candidates += Intent("com.huawei.gameassistant.intent.action.GAME_ASSISTANT_ENTRY")
                    .setPackage("com.hihonor.gameassistant")
                    .putExtra("packageName", pkg)
                addPackageLaunch(context, candidates, "com.hihonor.gameassistant")
                addPackageLaunch(context, candidates, "com.hihonor.gamebox")
            }

            OemVendor.REDMAGIC -> {
                addPackageLaunch(context, candidates, "com.redmagic.gamebox")
                addPackageLaunch(context, candidates, "cn.nubia.gamecenter")
                addPackageLaunch(context, candidates, "com.nubia.gamecenter")
            }

            OemVendor.ASUS -> {
                addPackageLaunch(context, candidates, "com.asus.gamecenter")
                addPackageLaunch(context, candidates, "com.asus.armoury")
            }

            OemVendor.OTHER -> Unit
        }

        for (intent in candidates) {
            runCatching {
                if (intent.resolveActivity(context.packageManager) != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    return true
                }
            }
        }
        return false
    }

    private fun addPackageLaunch(context: Context, out: MutableList<Intent>, pkg: String) {
        context.packageManager.getLaunchIntentForPackage(pkg)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            out += it
        }
    }
}
