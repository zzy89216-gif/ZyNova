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
 * Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.game.download.modpack.doctor

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** 整合包医生：导入前体检的严重程度。 */
enum class DoctorSeverity { OK, WARN, ERROR }

/** 体检发现的问题种类，UI 按种类取人话文案，detail 只放文件名/链接等事实。 */
enum class DoctorIssueCode {
    FORMAT_UNKNOWN,
    GAME_VERSION_MISSING,
    JAVA_UNKNOWN,
    LOADER_MISSING,
    NO_FILES,
    DUPLICATE_PATH,
    DUPLICATE_MOD,
    MISSING_DOWNLOAD,
    BAD_URL,
    LINK_UNREACHABLE,
    LINKS_SKIPPED
}

data class DoctorIssue(
    val code: DoctorIssueCode,
    val severity: DoctorSeverity,
    val detail: String = ""
)

/** 清单里声明的一个文件。bundled=true 表示包内已带，不需要下载。 */
data class DoctorFile(
    val path: String,
    val downloads: List<String> = emptyList(),
    val required: Boolean = true,
    val bundled: Boolean = false
)

/** 体检输入：由各格式清单归一化而来，纯逻辑可单测。 */
data class DoctorInput(
    val format: String?,
    val gameVersion: String?,
    val loader: String?,
    val files: List<DoctorFile> = emptyList(),
    /** 包内已带的相对路径（overrides 等），用于重复模组与缺失判断。 */
    val bundledPaths: List<String> = emptyList(),
    /** 清单自己声明支持的 Java 版本（如 MCBBS supportJava），有则优先展示。 */
    val declaredJava: List<Int> = emptyList()
)

data class DoctorReport(
    val format: String?,
    val gameVersion: String?,
    val loader: String?,
    val requiredJava: Int?,
    val declaredJava: List<Int>,
    val fileCount: Int,
    val downloadCount: Int,
    val checkedLinks: Int,
    val failedLinks: Int,
    val issues: List<DoctorIssue>
) {
    val hasError: Boolean get() = issues.any { it.severity == DoctorSeverity.ERROR }
    val hasWarning: Boolean get() = issues.any { it.severity == DoctorSeverity.WARN }
    /** 结论档位：ERROR=大概率装不上，WARN=能装但有风险，OK=没发现问题。 */
    val verdict: DoctorSeverity
        get() = when {
            hasError -> DoctorSeverity.ERROR
            hasWarning -> DoctorSeverity.WARN
            else -> DoctorSeverity.OK
        }
}

/** 用户看完体检报告后选择不继续导入。导入器把它当取消处理，不算失败。 */
class DoctorRejectedException : Exception("User declined to continue after the modpack doctor report")

object ModpackDoctor {

    /** 链接探活最多查这么多条，超出只报跳过数，避免大包体检拖太久。 */
    const val MAX_LINK_CHECKS = 60

    /** 单条链接探活超时（毫秒）。 */
    const val LINK_TIMEOUT_MS = 5_000L

    /** 整个体检（含探活）封顶，与已合并的解析 30 秒超时同一量级。 */
    const val TOTAL_TIMEOUT_MS = 30_000L

    private const val LINK_CONCURRENCY = 8
    private const val MAX_ISSUES_PER_CODE = 10

    /**
     * 按 Minecraft 版本推断需要的 Java 大版本。
     * 认不出的版本（含快照与新版本号）返回 null，报告里明说未知，不猜。
     */
    fun requiredJavaForVersion(gameVersion: String?): Int? {
        val match = Regex("""^(\d+)\.(\d+)(?:\.(\d+))?""")
            .find(gameVersion?.trim().orEmpty()) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        if (major != 1) return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].toIntOrNull() ?: 0
        return when {
            minor > 20 || (minor == 20 && patch >= 5) -> 21
            minor >= 18 -> 17
            minor == 17 -> 16
            else -> 8
        }
    }

    private fun normalizePath(path: String): String =
        path.replace('\\', '/').trim().removePrefix("./").lowercase()

    /** 模组 jar 的判重键：mods 目录下的 jar 文件名（小写）。非模组返回 null。 */
    private fun modJarKey(path: String): String? {
        val normalized = normalizePath(path)
        if (!normalized.endsWith(".jar")) return null
        val segments = normalized.split('/')
        val modsIndex = segments.indexOf("mods")
        if (modsIndex < 0 || modsIndex == segments.lastIndex) return null
        return segments.last()
    }

    /** 纯逻辑体检：不读文件、不联网。链接探活结果由 [check] 追加。 */
    fun analyze(input: DoctorInput): DoctorReport {
        val issues = mutableListOf<DoctorIssue>()

        if (input.format.isNullOrBlank()) {
            issues += DoctorIssue(DoctorIssueCode.FORMAT_UNKNOWN, DoctorSeverity.ERROR)
        }
        if (input.gameVersion.isNullOrBlank()) {
            issues += DoctorIssue(DoctorIssueCode.GAME_VERSION_MISSING, DoctorSeverity.ERROR)
        }
        val requiredJava = input.declaredJava.minOrNull()
            ?: requiredJavaForVersion(input.gameVersion)
        if (requiredJava == null && !input.gameVersion.isNullOrBlank()) {
            issues += DoctorIssue(
                DoctorIssueCode.JAVA_UNKNOWN, DoctorSeverity.WARN, input.gameVersion
            )
        }
        if (input.loader.isNullOrBlank()) {
            issues += DoctorIssue(DoctorIssueCode.LOADER_MISSING, DoctorSeverity.WARN)
        }
        if (input.files.isEmpty() && input.bundledPaths.isEmpty()) {
            issues += DoctorIssue(DoctorIssueCode.NO_FILES, DoctorSeverity.WARN)
        }

        //重复路径：同一目标文件声明两次，后装的会覆盖先装的
        input.files.groupBy { normalizePath(it.path) }
            .filterValues { it.size > 1 }
            .keys.take(MAX_ISSUES_PER_CODE)
            .forEach { issues += DoctorIssue(DoctorIssueCode.DUPLICATE_PATH, DoctorSeverity.WARN, it) }

        //重复模组：清单文件 + 包内已带，mods 下同名 jar 出现多次
        val modKeys = (input.files.map { it.path } + input.bundledPaths)
            .mapNotNull { modJarKey(it) }
        modKeys.groupBy { it }
            .filterValues { it.size > 1 }
            .keys.take(MAX_ISSUES_PER_CODE)
            .forEach { issues += DoctorIssue(DoctorIssueCode.DUPLICATE_MOD, DoctorSeverity.WARN, it) }

        val bundledSet = input.bundledPaths.map { normalizePath(it) }.toSet()
        input.files
            .filter { it.required && !it.bundled && it.downloads.isEmpty() }
            .filter { normalizePath(it.path) !in bundledSet }
            .take(MAX_ISSUES_PER_CODE)
            .forEach {
                issues += DoctorIssue(DoctorIssueCode.MISSING_DOWNLOAD, DoctorSeverity.ERROR, it.path)
            }

        input.files.flatMap { it.downloads }
            .filter { !it.startsWith("https://") && !it.startsWith("http://") }
            .distinct().take(MAX_ISSUES_PER_CODE)
            .forEach { issues += DoctorIssue(DoctorIssueCode.BAD_URL, DoctorSeverity.ERROR, it) }

        return DoctorReport(
            format = input.format,
            gameVersion = input.gameVersion,
            loader = input.loader,
            requiredJava = requiredJava,
            declaredJava = input.declaredJava,
            fileCount = input.files.size,
            downloadCount = input.files.count { it.downloads.isNotEmpty() },
            checkedLinks = 0,
            failedLinks = 0,
            issues = issues
        )
    }

    /**
     * 探活下载链接：并发有限、单条超时、单条失败只记该条，绝不拖死整体。
     * [probe] 可注入以便单测；返回 (已查数, 失败链接列表)。
     */
    suspend fun probeLinks(
        urls: List<String>,
        maxChecks: Int = MAX_LINK_CHECKS,
        timeoutMs: Long = LINK_TIMEOUT_MS,
        probe: suspend (String) -> Boolean = { headReachable(it, timeoutMs) }
    ): Pair<Int, List<String>> {
        val distinct = urls.filter {
            it.startsWith("https://") || it.startsWith("http://")
        }.distinct()
        val targets = distinct.take(maxChecks)
        if (targets.isEmpty()) return 0 to emptyList()
        val semaphore = Semaphore(LINK_CONCURRENCY)
        val failed = coroutineScope {
            targets.map { url ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val ok = try {
                            withTimeoutOrNull(timeoutMs) { probe(url) } ?: false
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            false
                        }
                        if (ok) null else url
                    }
                }
            }.awaitAll().filterNotNull()
        }
        return targets.size to failed
    }

    /** HEAD 探活：2xx/3xx 算通；服务器不让 HEAD（405/501）也算通，正式下载走 GET。 */
    private fun headReachable(url: String, timeoutMs: Long): Boolean {
        val connection = URL(url).openConnection() as? HttpURLConnection ?: return false
        return try {
            connection.requestMethod = "HEAD"
            connection.connectTimeout = timeoutMs.toInt()
            connection.readTimeout = timeoutMs.toInt()
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "ZyNova-ModpackDoctor")
            val code = connection.responseCode
            code in 200..399 || code == 405 || code == 501
        } finally {
            connection.disconnect()
        }
    }

    /**
     * 对已解压的整合包目录做完整体检：识别格式、读清单、纯逻辑分析、链接探活。
     * 任何一步失败都降级成报告里的问题，不抛异常挡导入（用户取消除外）。
     */
    suspend fun check(
        packDir: File,
        probe: suspend (String) -> Boolean = { headReachable(it, LINK_TIMEOUT_MS) }
    ): DoctorReport = withContext(Dispatchers.IO) {
        val input = runCatching { inspectPackDir(packDir) }
            .getOrElse { DoctorInput(format = null, gameVersion = null, loader = null) }
        val base = analyze(input)
        val urls = input.files.flatMap { it.downloads }
        val distinctCount = urls.filter {
            it.startsWith("https://") || it.startsWith("http://")
        }.distinct().size
        val (checked, failed) = try {
            withTimeoutOrNull(TOTAL_TIMEOUT_MS) { probeLinks(urls, probe = probe) }
                ?: (0 to emptyList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            0 to emptyList()
        }
        val issues = base.issues.toMutableList()
        failed.take(MAX_ISSUES_PER_CODE).forEach {
            issues += DoctorIssue(DoctorIssueCode.LINK_UNREACHABLE, DoctorSeverity.WARN, it)
        }
        if (distinctCount > checked && checked > 0) {
            issues += DoctorIssue(
                DoctorIssueCode.LINKS_SKIPPED, DoctorSeverity.WARN,
                (distinctCount - checked).toString()
            )
        }
        base.copy(
            checkedLinks = checked,
            failedLinks = failed.size,
            issues = issues
        )
    }

    /** 在解压目录（含一层子目录）里找清单并归一化。找不到返回格式未知的输入。 */
    fun inspectPackDir(packDir: File): DoctorInput {
        val roots = listOf(packDir) + (packDir.listFiles()
            ?.filter { it.isDirectory } ?: emptyList())
        for (root in roots) {
            val modrinth = File(root, "modrinth.index.json")
            if (modrinth.isFile) return parseModrinth(root, readJson(modrinth))
            val mcbbs = File(root, "mcbbs.packmeta")
            if (mcbbs.isFile) return parseMcbbs(root, readJson(mcbbs))
            val mmc = File(root, "mmc-pack.json")
            if (mmc.isFile) return parseMultiMc(root, readJson(mmc))
            val manifest = File(root, "manifest.json")
            if (manifest.isFile) {
                val json = readJson(manifest)
                //MCBBS 也用 manifest.json：靠 addons 字段区分，其余按 CurseForge
                return if (json.has("addons")) parseMcbbs(root, json)
                else parseCurseForge(root, json)
            }
        }
        return DoctorInput(
            format = null, gameVersion = null, loader = null,
            bundledPaths = bundledPaths(packDir)
        )
    }

    private fun readJson(file: File): JsonObject =
        JsonParser.parseString(file.readText()).asJsonObject

    private fun JsonObject.stringOrNull(name: String): String? =
        get(name)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }

    /** 包内已带文件（相对路径），封顶避免超大包走爆。 */
    private fun bundledPaths(root: File): List<String> {
        if (!root.isDirectory) return emptyList()
        val result = mutableListOf<String>()
        root.walkTopDown().maxDepth(6).forEach { file ->
            if (result.size >= 5000) return@forEach
            if (file.isFile) {
                result += file.relativeTo(root).path.replace('\\', '/')
            }
        }
        return result
    }

    private fun parseModrinth(root: File, json: JsonObject): DoctorInput {
        val dependencies = json.getAsJsonObject("dependencies")
        val loader = listOf("fabric-loader", "forge", "neoforge", "quilt-loader")
            .firstOrNull { dependencies?.has(it) == true }
            ?.let { "$it ${dependencies?.stringOrNull(it).orEmpty()}".trim() }
        val files = json.getAsJsonArray("files")?.mapNotNull { element ->
            val file = element.asJsonObject
            val path = file.stringOrNull("path") ?: return@mapNotNull null
            val downloads = file.getAsJsonArray("downloads")
                ?.mapNotNull { it.takeIf { d -> d.isJsonPrimitive }?.asString }
                ?: emptyList()
            val clientEnv = file.getAsJsonObject("env")?.stringOrNull("client")
            DoctorFile(
                path = path,
                downloads = downloads,
                required = clientEnv != "unsupported"
            )
        } ?: emptyList()
        return DoctorInput(
            format = "Modrinth",
            gameVersion = dependencies?.stringOrNull("minecraft"),
            loader = loader,
            files = files,
            bundledPaths = bundledPaths(root)
        )
    }

    private fun parseCurseForge(root: File, json: JsonObject): DoctorInput {
        val minecraft = json.getAsJsonObject("minecraft")
        val loader = minecraft?.getAsJsonArray("modLoaders")
            ?.mapNotNull { it.asJsonObject.stringOrNull("id") }
            ?.firstOrNull()
        val files = json.getAsJsonArray("files")?.mapNotNull { element ->
            val file = element.asJsonObject
            val fileId = file.get("fileID")?.takeIf { it.isJsonPrimitive }?.asInt
            val fileName = file.stringOrNull("fileName")
            val url = file.stringOrNull("url") ?: if (fileId != null && fileName != null) {
                "https://edge.forgecdn.net/files/${fileId / 1000}/${fileId % 1000}/$fileName"
            } else {
                null
            }
            DoctorFile(
                path = fileName ?: "curseforge-file-${fileId ?: "?"}",
                downloads = listOfNotNull(url),
                required = file.get("required")?.takeIf { it.isJsonPrimitive }?.asBoolean ?: true
            )
        } ?: emptyList()
        return DoctorInput(
            format = "CurseForge",
            gameVersion = minecraft?.stringOrNull("version"),
            loader = loader,
            files = files,
            bundledPaths = bundledPaths(root)
        )
    }

    private fun parseMcbbs(root: File, json: JsonObject): DoctorInput {
        val addons = json.getAsJsonArray("addons")
            ?.mapNotNull { it.asJsonObject } ?: emptyList()
        val gameVersion = addons.firstOrNull { it.stringOrNull("id") == "game" }
            ?.stringOrNull("version")
        val loader = addons.firstOrNull {
            it.stringOrNull("id") in setOf("forge", "neoforge", "fabric", "quilt", "optifine")
        }?.let { "${it.stringOrNull("id")} ${it.stringOrNull("version").orEmpty()}".trim() }
        val bundled = bundledPaths(root)
        val files = json.getAsJsonArray("files")?.mapNotNull { element ->
            val path = element.asJsonObject.stringOrNull("path") ?: return@mapNotNull null
            DoctorFile(path = path, bundled = normalizePath(path) in
                bundled.map { normalizePath(it) }.toSet())
        } ?: emptyList()
        val declaredJava = json.getAsJsonObject("launchInfo")
            ?.getAsJsonArray("supportJava")
            ?.mapNotNull { it.takeIf { v -> v.isJsonPrimitive }?.asInt }
            ?: emptyList()
        return DoctorInput(
            format = "MCBBS",
            gameVersion = gameVersion,
            loader = loader,
            files = files,
            bundledPaths = bundled,
            declaredJava = declaredJava
        )
    }

    private fun parseMultiMc(root: File, json: JsonObject): DoctorInput {
        val components = json.getAsJsonArray("components")
            ?.mapNotNull { it.asJsonObject } ?: emptyList()
        val gameVersion = components.firstOrNull {
            it.stringOrNull("uid") == "net.minecraft"
        }?.stringOrNull("version")
        val loaderUids = mapOf(
            "net.minecraftforge" to "Forge",
            "net.neoforged" to "NeoForge",
            "net.fabricmc.fabric-loader" to "Fabric",
            "org.quiltmc.quilt-loader" to "Quilt"
        )
        val loader = components.firstOrNull { it.stringOrNull("uid") in loaderUids }
            ?.let { "${loaderUids[it.stringOrNull("uid")]} ${it.stringOrNull("version").orEmpty()}".trim() }
        return DoctorInput(
            format = "MultiMC",
            gameVersion = gameVersion,
            loader = loader,
            files = emptyList(),
            bundledPaths = bundledPaths(root)
        )
    }
}
