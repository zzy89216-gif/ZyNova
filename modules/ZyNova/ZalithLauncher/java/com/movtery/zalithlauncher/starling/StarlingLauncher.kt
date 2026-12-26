/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — Starling 内置入口（只负责启动）
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 *
 * Starling 是第三方独立应用（Rust 重写的 Minecraft Java 版，只玩
 * Minecraft 26.3），不是 ZyNova 的渲染器或插件。ZyNova 只负责启动：
 * 已安装时直接拉起它自己的启动器，账号、存档、模组、键位与触控
 * 布局全部是 Starling 自己独立的一套（原生适配，不经 ZyNova 改动，
 * 与 ZyNova 的 .Minecraft 数据互不相通）。
 *
 * 未安装时把随 arm64-v8a 分包内嵌的官方 Starling APK 原样解出到
 * 公共目录 ZyNova/Starling/（与 .Minecraft、logs 并列，独立文件夹），
 * 校验 SHA-256 后调系统安装器。Android 不允许一个应用在自己进程里
 * 直接运行另一个应用的界面组件，硬塞同进程会搞坏它的键位/触控/
 * 多进程结构，所以首次使用必须经系统安装这一步；装好之后每次点按
 * 都是直接启动，不再走安装。
 *
 * 合规：基于 Starling（https://github.com/starling-client/starling），
 * PolyForm Shield 1.0.0 + Starling Additional Terms。ZyNova 完全
 * 免费、无广告、无付费解锁；不使用 Starling 的标志冒充自有功能，
 * 入口与关于页均声明第三方来源并链回原仓库。内嵌的是官方发行版
 * 原包，未修改、未重新签名。
 */
package com.movtery.zalithlauncher.starling

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File
import java.security.MessageDigest

object StarlingLauncher {
    private const val TAG = "StarlingLauncher"

    const val PACKAGE_NAME = "io.github.juanluci.starling"
    const val VERSION = "0.9.3"
    const val MINECRAFT_VERSION = "26.3"
    const val REPO_URL = "https://github.com/starling-client/starling"

    private const val ASSET_PATH = "starling/starling-0.9.3-arm64-v8a.apk"
    private const val APK_FILE_NAME = "starling-0.9.3-arm64-v8a.apk"

    /** 官方 v0.9.3 arm64-v8a 发行包 SHA-256，解出后校验，不一致拒绝安装。 */
    private const val APK_SHA256 =
        "e0c75d72345c82e03b412dd7cb60d5faee79915ddc4b6b6e08260ec544df6cb8"

    /** 公共目录下的独立文件夹：/storage/emulated/0/ZyNova/Starling */
    fun starlingDir(): File = File(PathManager.publicRootDir(), "Starling")

    /** 本包是否内嵌了 Starling（只有 arm64-v8a 分包带，通用包不带）。 */
    fun hasEmbeddedApk(context: Context): Boolean =
        runCatching {
            context.assets.list("starling")?.contains(APK_FILE_NAME) == true
        }.getOrDefault(false)

    fun isInstalled(context: Context): Boolean =
        runCatching {
            context.packageManager.getPackageInfo(PACKAGE_NAME, 0)
            true
        }.getOrDefault(false)

    /** 已安装版本名，未安装返回 null。 */
    fun installedVersion(context: Context): String? =
        runCatching {
            context.packageManager.getPackageInfo(PACKAGE_NAME, 0).versionName
        }.getOrNull()

    /**
     * 直接启动 Starling 自己的启动器。成功返回 true。
     * 键位、触控、账号、存档全是它自己的，ZyNova 不介入。
     */
    fun launch(context: Context): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(PACKAGE_NAME)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.onFailure {
            Logger.warning(TAG, "Failed to launch Starling: ${it.message}")
        }.getOrDefault(false)
    }

    fun canRequestInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            runCatching {
                context.packageManager.canRequestPackageInstalls()
            }.getOrDefault(false)

    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    sealed interface PrepareResult {
        data class Ready(val apkFile: File) : PrepareResult
        data object NoEmbeddedApk : PrepareResult
        data class Failed(val message: String) : PrepareResult
    }

    /**
     * 把内嵌官方包原样解出到 ZyNova/Starling/ 并校验哈希。
     * 公共目录不可写时退回应用缓存目录，保证流程不断。
     * 应在 IO 线程调用。
     */
    fun prepareApk(context: Context): PrepareResult {
        if (!hasEmbeddedApk(context)) return PrepareResult.NoEmbeddedApk
        val targetDir = runCatching {
            starlingDir().apply { mkdirs() }
        }.getOrNull()?.takeIf { it.isDirectory && it.canWrite() }
            ?: File(context.cacheDir, "starling").apply { mkdirs() }
        val target = File(targetDir, APK_FILE_NAME)
        //已解出且哈希一致直接复用，不重复写 91MB
        if (target.isFile && target.length() > 0 && sha256(target) == APK_SHA256) {
            return PrepareResult.Ready(target)
        }
        val tmp = File(targetDir, "$APK_FILE_NAME.tmp")
        return runCatching {
            context.assets.open(ASSET_PATH).use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            }
            check(sha256(tmp) == APK_SHA256) { "Starling APK hash mismatch" }
            if (target.exists()) target.delete()
            check(tmp.renameTo(target)) { "Failed to move Starling APK into place" }
            PrepareResult.Ready(target)
        }.getOrElse { e ->
            runCatching { tmp.delete() }
            Logger.warning(TAG, "Failed to prepare Starling APK: ${e.message}")
            PrepareResult.Failed(e.message ?: e::class.simpleName ?: "unknown")
        }
    }

    /** 调系统安装器装已解出的官方包（用户在系统界面确认）。 */
    fun install(context: Context, apkFile: File): Boolean {
        val uri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.provider", apkFile)
        }.getOrElse {
            Logger.warning(TAG, "FileProvider failed for Starling APK: ${it.message}")
            return false
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun sha256(file: File): String? = runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }.getOrNull()
}
