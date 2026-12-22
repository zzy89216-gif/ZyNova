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

package com.movtery.zalithlauncher.game.account

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.movtery.zalithlauncher.game.account.wardrobe.CapeFileDownloader
import com.movtery.zalithlauncher.game.account.wardrobe.SkinFileDownloader
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.wardrobe.getLocalUUIDWithSkinModel
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import org.apache.commons.io.FileUtils
import java.io.File
import java.util.UUID

private const val TAG = "Account"

@Keep
@Parcelize
@Entity(tableName = "accounts")
data class Account(
    /**
     * 唯一 UUID，标识该账号
     */
    @PrimaryKey
    val uniqueUUID: String = UUID.randomUUID().toString().lowercase(),
    var accessToken: String = "0",
    var expiresAt: Long = 0L,
    var clientToken: String = "0",
    var username: String = "Steve",
    var profileId: String = getLocalUUIDWithSkinModel(username, SkinModelType.NONE),
    var refreshToken: String = "0",
    var xUid: String? = null,
    var otherBaseUrl: String? = null,
    var otherAccount: String? = null,
    var otherPassword: String? = null,
    var accountType: String? = null,
    var skinModelType: SkinModelType = SkinModelType.NONE
): Parcelable {
    val hasSkinFile: Boolean
        get() = getSkinFile().exists()

    fun getSkinFile() = File(PathManager.DIR_ACCOUNT_SKIN, "$uniqueUUID.png")

    fun getCapeFile() = File(PathManager.DIR_ACCOUNT_CAPE, "$uniqueUUID.png")

    /**
     * ⚠️ 不要把凭据打出去。
     *
     * data class 默认 toString 会带出 accessToken / refreshToken / otherPassword，
     * 一旦被日志、异常信息或调试输出打印就是明文泄露（安全审计 F-01）。
     */
    override fun toString(): String = buildString {
        append("Account(uniqueUUID=").append(uniqueUUID)
        append(", username=").append(username)
        append(", accountType=").append(accountType)
        append(", profileId=").append(profileId)
        append(", otherBaseUrl=").append(otherBaseUrl ?: "-")
        append(", hasAccessToken=").append(accessToken.isNotBlank() && accessToken != "0")
        append(", hasRefreshToken=").append(refreshToken.isNotBlank() && refreshToken != "0")
        append(", hasOtherPassword=").append(!otherPassword.isNullOrBlank())
        append(")")
    }

    private fun getTempSkinFile() = File(PathManager.DIR_CACHE, "account_skin_${uniqueUUID}.tmp.png")
    private fun getTempCapeFile() = File(PathManager.DIR_CACHE, "account_cape_${uniqueUUID}.tmp.png")

    /**
     * 下载并更新账号的皮肤文件
     */
    suspend fun downloadYggdrasil() = withContext(Dispatchers.IO) {
        val baseUrl = when {
            isMicrosoftAccount() -> "https://sessionserver.mojang.com"
            isAuthServerAccount() -> otherBaseUrl!!.removeSuffix("/") + "/sessionserver/"
            else -> null
        }
        baseUrl?.let { url ->
            val skinJob = async { updateSkin(url) }
            val capeJob = async { updateCape(url) }
            joinAll(skinJob, capeJob)
            AccountsManager.refreshWardrobe()
        }
    }

    private suspend fun updateSkin(url: String) {
        val targetFile = getSkinFile()
        val tempFile = getTempSkinFile()

        runCatching {
            FileUtils.deleteQuietly(tempFile)
            SkinFileDownloader().download(url, tempFile, profileId) { modelType ->
                this.skinModelType = modelType
            }
            if (targetFile.exists()) FileUtils.deleteQuietly(targetFile)
            FileUtils.moveFile(tempFile, targetFile)
            Logger.info(TAG, "Update skin success")
        }.onFailure { e ->
            Logger.error(TAG, "Could not update skin", e)
            FileUtils.deleteQuietly(tempFile)
        }
    }

    private suspend fun updateCape(url: String) {
        val targetFile = getCapeFile()
        val tempFile = getTempCapeFile()

        runCatching {
            FileUtils.deleteQuietly(tempFile)
            CapeFileDownloader().download(url, tempFile, profileId)
            if (targetFile.exists()) FileUtils.deleteQuietly(targetFile)
            FileUtils.moveFile(tempFile, targetFile)
            Logger.info(TAG, "Update cape success")
        }.onFailure { e ->
            Logger.error(TAG, "Could not update cape", e)
            FileUtils.deleteQuietly(tempFile)
        }
    }
}