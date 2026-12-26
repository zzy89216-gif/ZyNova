/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — Starling 真内置入口（只负责下载分发与启动）
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 *
 * Starling（Rust 重写的 Minecraft Java 版，只玩 Minecraft 26.3）已作为
 * 模块合并进 ZyNova 的 arm64-v8a 分包：Java 层源码在
 * modules/ZalithLauncher/src/arm64/java，Rust 原生库与资产构建时从
 * 哈希固定的官方 0.9.3 包解入同一 APK。点按入口直接在 ZyNova 内
 * 启动 Starling，不再二次安装独立应用。
 *
 * 数据独立：游戏目录在公共目录 ZyNova/Starling（与 .Minecraft、logs
 * 并列），存档、模组、键位与触控布局全是 Starling 自己的一套，
 * 与 ZyNova 数据不互通；自更新已禁用，更新随 ZyNova 版本走。
 *
 * 账号互通：启动前把 ZyNova 当前微软账号同步进 Starling 的私有
 * 账号目录（accounts.json 只存名字/UUID，令牌用 Android Keystore
 * 密封，与 Starling 自己的密封格式一致，绝不明文落公共目录）。
 * 注意微软刷新令牌与 Azure 客户端绑定：ZyNova 的刷新令牌在
 * Starling 内续期可能失败，届时从 ZyNova 入口重新打开即可再同步
 * 新鲜的 Minecraft 令牌，或在 Starling 内单独登录。
 *
 * 合规：基于 Starling（https://github.com/starling-client/starling），
 * PolyForm Shield 1.0.0 + Starling Additional Terms（见
 * third_party/starling/LICENSE）。ZyNova 完全免费、无广告、无付费
 * 解锁；不使用 Starling 的标志冒充自有功能，入口与关于页均声明
 * 第三方来源并链回原仓库。
 */
package com.movtery.zalithlauncher.starling

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.isMicrosoftAccount
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.utils.logging.Logger
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

object StarlingLauncher {
    private const val TAG = "StarlingLauncher"

    const val VERSION = "0.9.3"
    const val MINECRAFT_VERSION = "26.3"
    const val REPO_URL = "https://github.com/starling-client/starling"

    private const val LAUNCHER_ACTIVITY =
        "io.github.juanluci.starling.LauncherActivity"
    private const val NATIVE_LIBRARY = "libsunrise_android.so"

    /** 公共目录下的独立文件夹：/storage/emulated/0/ZyNova/Starling */
    fun starlingDir(): File = File(PathManager.publicRootDir(), "Starling")

    /**
     * 本包是否真内置了 Starling（只有 arm64-v8a 分包带原生库；
     * 通用包与其它架构包入口说明不支持）。
     */
    fun isBuiltIn(context: Context): Boolean =
        runCatching {
            File(context.applicationInfo.nativeLibraryDir, NATIVE_LIBRARY).isFile
        }.getOrDefault(false)

    /**
     * 直接在 ZyNova 内启动 Starling。启动前同步微软账号（失败不拦，
     * Starling 内仍可单独登录/离线玩）。成功返回 true。
     * 应在 IO 线程调用（账号同步写文件）。
     */
    fun launch(context: Context): Boolean {
        if (!isBuiltIn(context)) return false
        runCatching { syncMicrosoftAccount(context) }
            .onFailure { Logger.warning(TAG, "Account sync failed: ${it.message}") }
        val intent = Intent().apply {
            component = ComponentName(context.packageName, LAUNCHER_ACTIVITY)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.onFailure {
            Logger.warning(TAG, "Failed to launch Starling: ${it.message}")
        }.getOrDefault(false)
    }

    /**
     * 把 ZyNova 当前微软账号同步到 Starling 私有账号目录
     * （filesDir/accounts，与 Starling 自己的存储格式一致）。
     * 无微软账号时不做任何事（保留 Starling 内已有登录）。
     */
    private fun syncMicrosoftAccount(context: Context) {
        val account = AccountsManager.currentAccountFlow.value
            ?.takeIf { it.isMicrosoftAccount() }
            ?: return
        if (account.accessToken.isBlank() || account.accessToken == "0") return
        val uuid = account.profileId.replace("-", "").lowercase()
        if (uuid.length != 32 || !uuid.all { it.isDigit() || it in 'a'..'f' }) return

        val dir = File(context.filesDir, "accounts")
        val secretsDir = File(dir, "secrets").apply { mkdirs() }

        //令牌密封：与 StarlingActivity.sealSecret 同一 Keystore 别名与格式
        val expiresAtSeconds = (account.expiresAt / 1000)
            .takeIf { it > System.currentTimeMillis() / 1000 }
            ?: (System.currentTimeMillis() / 1000 + 12 * 3600)
        val secrets = JSONObject().apply {
            put("provider", "Microsoft")
            put("refresh_token", account.refreshToken)
            put("minecraft_token", account.accessToken)
            put("minecraft_expires_at", expiresAtSeconds)
            account.xUid?.let { put("xuid", it) }
        }
        val sealed = sealSecret(secrets.toString().toByteArray(Charsets.UTF_8))
            ?: return
        writeAtomically(File(secretsDir, "$uuid.sealed"), sealed)

        //accounts.json 只存名字/UUID，合并保留 Starling 内其它档案
        val accountsFile = File(dir, "accounts.json")
        val root = runCatching {
            JSONObject(accountsFile.readText())
        }.getOrDefault(JSONObject())
        val list = root.optJSONArray("accounts") ?: JSONArray()
        var found = false
        for (i in 0 until list.length()) {
            val item = list.optJSONObject(i) ?: continue
            if (item.optString("uuid") == uuid &&
                item.optString("provider", "Microsoft") == "Microsoft"
            ) {
                item.put("name", account.username)
                found = true
            }
        }
        if (!found) {
            list.put(JSONObject().apply {
                put("provider", "Microsoft")
                put("uuid", uuid)
                put("name", account.username)
            })
        }
        root.put("accounts", list)
        root.put("selected", uuid)
        root.remove("offline_selected")
        writeAtomically(accountsFile, (root.toString(2) + "\n").toByteArray(Charsets.UTF_8))
        Logger.info(TAG, "Microsoft account synced to Starling")
    }

    private fun writeAtomically(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val part = File(target.parentFile, target.name + ".part")
        part.writeBytes(bytes)
        if (target.exists()) target.delete()
        check(part.renameTo(target)) { "Failed to write ${target.name}" }
    }

    //与 StarlingActivity 相同的 Keystore 密封（别名 starling-account，
    //AES-GCM，格式：IV 长度 + IV + 密文），保证 Starling 能解开。
    private fun sealSecret(data: ByteArray): ByteArray? = runCatching {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val iv = cipher.iv
        val sealed = cipher.doFinal(data)
        ByteArray(1 + iv.size + sealed.size).also { out ->
            out[0] = iv.size.toByte()
            iv.copyInto(out, 1)
            sealed.copyInto(out, 1 + iv.size)
        }
    }.getOrNull()

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey("starling-account", null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        ).apply {
            init(
                KeyGenParameterSpec.Builder(
                    "starling-account",
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
        }.generateKey()
    }
}
