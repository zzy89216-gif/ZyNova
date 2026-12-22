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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.utils.security

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import com.google.gson.JsonParser
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.ui.activities.PiracyWarningActivity
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 安装包完整性探针（分散在启动页、主界面、AI 对话和游戏界面调用）。
 *
 * 刻意不把官方证书 / 远程地址写成明文：三段指纹分别用不同偏移编码，运行时再拼回来；
 * 调用点也分散开，新增调用点用 [sanity] 即可，不要复制解码逻辑。
 * 这只是提高改包成本，不承诺绝对不可破解；分发安全仍依赖官方渠道与签名密钥。
 */
object IntegrityHooks {
    private const val TAG = "IntegrityHooks"
    private const val REMOTE_TIMEOUT_MS = 4000

    /** 官方包名。只对这个包名做「非官方签名」的硬拦截；换包名的分支/自编译不拦（GPL 合规）。 */
    private const val OFFICIAL_PACKAGE = "com.zynova.launcher"

    private val P1 = intArrayOf(15, 86, 83, 86, 83, 7, 83, 2, 86, 4, 1, 86, 85, 6, 15, 0)
    private val P2 = intArrayOf(90, 82, 10, 89, 88, 88, 90, 83, 95, 93, 10, 89, 8, 88, 88, 92)
    private val P3 = intArrayOf(162, 160, 163, 162, 242, 240, 244, 169, 243, 166, 166, 242, 169, 167, 243, 167, 168, 247, 164, 164, 167, 242, 166, 240, 162, 165, 163, 245, 161, 168, 160, 245)
    private val U = intArrayOf(50, 46, 46, 42, 41, 96, 117, 117, 40, 59, 45, 116, 61, 51, 46, 50, 47, 56, 47, 41, 63, 40, 57, 53, 52, 46, 63, 52, 46, 116, 57, 53, 55, 117, 32, 32, 35, 98, 99, 104, 107, 108, 119, 61, 51, 60, 117, 0, 35, 20, 53, 44, 59, 117, 55, 59, 51, 52, 117, 55, 63, 46, 59, 117, 53, 60, 60, 51, 57, 51, 59, 54, 119, 41, 51, 61, 52, 59, 46, 47, 40, 63, 116, 48, 41, 53, 52)

    private val reported = AtomicBoolean(false)

    /** 高频调用也没关系：只做内存比对；失败时只会弹一次警告页。 */
    fun sanity(context: Context): Boolean {
        //仅供维护者的「干净构建」：-PdisableIntegrity=true；正式分发包不得设置。
        if (BuildConfig.DISABLE_INTEGRITY) return true
        //换包名的 fork / 自编译不拦截：GPL 允许修改与再分发，只禁止冒充官方包名。
        if (context.packageName != OFFICIAL_PACKAGE) return true
        val ok = runCatching { isOfficial(context.applicationContext) }.getOrDefault(false)
        if (!ok) report(context.applicationContext)
        return ok
    }

    /** 官方签名证书是否匹配当前安装包。 */
    fun isOfficial(context: Context): Boolean {
        val expected = decode(P1, 0x37) + decode(P2, 0x6B) + decode(P3, 0x91)
        return currentSignatures(context).any { it.equals(expected, ignoreCase = true) }
    }

    /**
     * 与 GitHub 上的指纹文件核对。
     * 返回 null 表示网络不可用 / 解析失败（不阻塞启动，回退本地判据）。
     */
    suspend fun sanityWithRemote(context: Context): Boolean? = withContext(Dispatchers.IO) {
        if (BuildConfig.DISABLE_INTEGRITY) return@withContext null
        if (context.packageName != OFFICIAL_PACKAGE) return@withContext null
        runCatching {
            val url = decode(U, 0x5A)
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = REMOTE_TIMEOUT_MS
                connection.readTimeout = REMOTE_TIMEOUT_MS
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "ZyNova")
                val code = connection.responseCode
                if (code !in 200..299) return@runCatching null
                val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JsonParser.parseString(text).asJsonObject
                val remote = root.getAsJsonArray("sha256")?.mapNotNull {
                    runCatching { it.asString.trim().lowercase() }.getOrNull()
                }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
                if (remote.isEmpty()) return@runCatching null
                currentSignatures(context).any { it.lowercase() in remote }
            } finally {
                connection.disconnect()
            }
        }.onFailure {
            Logger.warning(TAG, "远程校验不可用：${it.message}")
        }.getOrNull()
    }

    private fun currentSignatures(context: Context): Set<String> {
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            val sigs: Array<android.content.pm.Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                    .signingInfo?.apkContentsSigners ?: emptyArray()
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures ?: emptyArray()
            }
            sigs.map { sha256(it.toByteArray()) }.toSet()
        }.onFailure {
            Logger.warning(TAG, "读取签名失败：${it.message}")
        }.getOrDefault(emptySet())
    }

    private fun decode(data: IntArray, key: Int): String = buildString {
        data.forEach { append(((it xor key) and 0xFF).toChar()) }
    }

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }

    /** 校验失败：拉起红色警告页，并结束当前进程。 */
    fun report(context: Context) {
        if (!reported.compareAndSet(false, true)) return
        Logger.warning(TAG, "安装包完整性校验失败，启动防盗版拦截")
        runCatching {
            context.startActivity(
                Intent(context, PiracyWarningActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
            )
        }
        runCatching { (context as? android.app.Activity)?.finishAffinity() }
    }

    /** 立即结束本进程（供警告页倒计时 / 手动退出复用）。 */
    fun exitNow() {
        runCatching { Process.killProcess(Process.myPid()) }
    }
}
