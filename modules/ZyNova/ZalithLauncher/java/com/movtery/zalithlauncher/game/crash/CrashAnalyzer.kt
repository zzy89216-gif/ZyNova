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

package com.movtery.zalithlauncher.game.crash

import androidx.annotation.StringRes
import com.movtery.zalithlauncher.R

/**
 * 一条崩溃分析结论：原因 + 怎么处理。
 *
 * 这里只做**基于日志文本的启发式判断**，不保证 100% 命中；
 * 目的是把「看日志找原因」变成「先看最可能的三五条」。
 */
/**
 * 一条结论与渲染器的关系，供崩溃页判定要不要提供「换渲染器重试」
 * （见 [CrashRendererFallback.classify]）。默认 [UNKNOWN]：
 * 没标注的规则不参与判定，绝不因为漏标就误导用户换渲染器。
 */
enum class CrashFindingKind {
    RENDERER,
    NON_RENDERER,
    UNKNOWN,
}

data class CrashFinding(
    @StringRes val title: Int,
    @StringRes val detail: Int,
    @StringRes val action: Int,
    val args: List<String> = emptyList(),
    val kind: CrashFindingKind = CrashFindingKind.UNKNOWN,
)

/**
 * 游戏崩溃日志的轻量分析器。
 *
 * 规则来自常见启动器/整合包崩溃模式，按「越具体越靠前」的顺序匹配：
 * 缺前置 → 模组加载失败 → 重复模组 → Java 版本 → 内存 → 渲染器 → 文件损坏 → 缺类，
 * 其后是扩面规则：网络 / 证书 / 登录过期 / 磁盘满 / 权限 / 文件不存在 /
 * 校验不一致 / 原生库 / Vulkan / 着色器 / 加载器版本不匹配 / 栈溢出。
 *
 * 本表就是「报错说人话」的本地词典：全局统一入口见 [ErrorDictionary]，
 * 崩溃页与全局错误弹窗都走它，本地无网可用；AI 只兜底词典没有的。
 */
object CrashAnalyzer {
    private const val MAX_FINDINGS = 6

    private val ignoreCase = setOf(RegexOption.IGNORE_CASE)
    private val modIdRegex = Regex("""Mod ID:\s*['"]?([A-Za-z0-9_.-]+)""", ignoreCase)
    private val dependencyRegex = Regex(
        """Mod ID:\s*['"]([^'"]+)['"]\s*,\s*Requested by:\s*['"]([^'"]+)['"]""",
        ignoreCase
    )
    private val jarRegex = Regex("""mods[\\/]([^\\/\s"']+\.jar)""", ignoreCase)
    private val mixinRegex = Regex("""Mixin apply failed[^\n]*?([A-Za-z0-9_.-]+)\.mixins""", ignoreCase)
    private val missingDependency = Regex("""requires\s+.+?\s+which is missing""", ignoreCase)
    private val modLoadFailure = Regex(
        """(Failed to load mod|has failed to load correctly|Mixin apply failed|MixinTransformerError|ModLoadingException)""",
        ignoreCase
    )
    private val rendererFailure = Regex(
        """(Failed to create window|GLFW error|EGL_BAD|Could not initialize|Pixel format not accelerated|Failed to initialize GL|OpenGL.*(?:error|failed))""",
        ignoreCase
    )
    private val corruptFile = Regex(
        """(ZipException|invalid LOC header|invalid distance|corrupt|CRC32)""",
        ignoreCase
    )
    private val classFailure = Regex("""(NoClassDefFoundError|ClassNotFoundException)""", ignoreCase)
    private val networkFailure = Regex(
        """(UnknownHostException|SocketTimeoutException|ConnectException|Connection timed out|Unable to resolve host|Network is unreachable|Failed to connect)""",
        ignoreCase
    )
    private val sslFailure = Regex(
        """(SSLHandshakeException|SSLPeerUnverifiedException|PKIX path|CertificateException|certificate.*(?:expired|not trusted|validation))""",
        ignoreCase
    )
    private val authExpired = Regex(
        """(invalid_grant|Invalid session|session expired|token expired|HTTP 401|401 Unauthorized|HTTP 403|403 Forbidden)""",
        ignoreCase
    )
    private val diskFull = Regex(
        """(No space left on device|ENOSPC|disk full|insufficient storage)""",
        ignoreCase
    )
    private val permissionDenied = Regex(
        """(Permission denied|EACCES|Operation not permitted)""",
        ignoreCase
    )
    private val fileNotFound = Regex(
        """(FileNotFoundException|No such file or directory)""",
        ignoreCase
    )
    private val hashMismatch = Regex(
        """(hash mismatch|checksum.*(?:mismatch|failed)|sha-?1.*mismatch|sha-?256.*mismatch|file size mismatch)""",
        ignoreCase
    )
    private val nativeLibFailure = Regex(
        """(UnsatisfiedLinkError|dlopen failed|cannot locate symbol|wrong ELF class|not a 64-bit)""",
        ignoreCase
    )
    private val vulkanFailure = Regex(
        """(vkCreateInstance|VK_ERROR|Vulkan.*(?:failed|not supported|unavailable))""",
        ignoreCase
    )
    private val shaderFailure = Regex(
        """(Failed to compile shader|shader compile|GLSL.*(?:error|failed)|Invalid shader)""",
        ignoreCase
    )
    private val loaderMismatch = Regex(
        """(Incompatible mod set|requires fabricloader|requires forge|requires neoforge|requires quilt|incompatible with Minecraft|mod is for Minecraft)""",
        ignoreCase
    )

    fun analyze(raw: String): List<CrashFinding> {
        val text = raw.takeLast(512 * 1024)
        val findings = mutableListOf<CrashFinding>()

        fun add(finding: CrashFinding) {
            if (findings.none { it.title == finding.title && it.args == finding.args }) {
                findings += finding
            }
        }

        // 1. 缺前置：Forge/NeoForge 会把缺失依赖逐条列出来
        val dependencies = dependencyRegex.findAll(text).take(3).toList()
        if (dependencies.isNotEmpty()) {
            dependencies.forEach { match ->
                val missing = match.groupValues[1]
                val requestedBy = match.groupValues[2]
                add(
                    CrashFinding(
                        title = R.string.crash_analysis_missing_title,
                        detail = R.string.crash_analysis_missing_detail,
                        action = R.string.crash_analysis_missing_action,
                        args = listOf(missing, requestedBy),
                        kind = CrashFindingKind.NON_RENDERER
                    )
                )
            }
        } else if (text.contains("Missing or unsupported mandatory dependencies", true) ||
            text.contains("MissingModsException", true) ||
            missingDependency.containsMatchIn(text)
        ) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_missing_generic_title,
                    detail = R.string.crash_analysis_missing_generic_detail,
                    action = R.string.crash_analysis_missing_generic_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 2. 模组加载失败 / Mixin 注入失败
        if (modLoadFailure.containsMatchIn(text)) {
            val mod = modIdRegex.find(text)?.groupValues?.get(1)
                ?: mixinRegex.find(text)?.groupValues?.get(1)
                ?: jarRegex.find(text)?.groupValues?.get(1)?.removeSuffix(".jar")
                ?: text
            add(
                CrashFinding(
                    title = R.string.crash_analysis_mod_failed_title,
                    detail = R.string.crash_analysis_mod_failed_detail,
                    action = R.string.crash_analysis_mod_failed_action,
                    args = listOf(mod),
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 3. 重复模组
        if (text.contains("Duplicate mod", true) || text.contains("duplicate mods", true)) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_duplicate_title,
                    detail = R.string.crash_analysis_duplicate_detail,
                    action = R.string.crash_analysis_duplicate_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 4. Java 版本不匹配
        if (text.contains("UnsupportedClassVersionError", true) ||
            text.contains("compiled by a more recent version of the Java Runtime", true)
        ) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_java_title,
                    detail = R.string.crash_analysis_java_detail,
                    action = R.string.crash_analysis_java_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 5. 内存不足
        if (text.contains("OutOfMemoryError", true) ||
            text.contains("Java heap space", true) ||
            text.contains("insufficient memory", true) ||
            text.contains("GC overhead limit exceeded", true)
        ) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_memory_title,
                    detail = R.string.crash_analysis_memory_detail,
                    action = R.string.crash_analysis_memory_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 6. 渲染器 / 图形驱动初始化失败
        if (rendererFailure.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_renderer_title,
                    detail = R.string.crash_analysis_renderer_detail,
                    action = R.string.crash_analysis_renderer_action,
                    kind = CrashFindingKind.RENDERER
                )
            )
        }

        // 7. 文件损坏
        if (corruptFile.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_corrupt_title,
                    detail = R.string.crash_analysis_corrupt_detail,
                    action = R.string.crash_analysis_corrupt_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 8. 缺类 / 依赖版本不匹配
        if (classFailure.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_class_title,
                    detail = R.string.crash_analysis_class_detail,
                    action = R.string.crash_analysis_class_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 9. 网络连不上（下载 / 登录 / 探活常见）
        if (networkFailure.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_network_title,
                    detail = R.string.error_dict_network_detail,
                    action = R.string.error_dict_network_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 10. 证书 / SSL 校验失败
        if (sslFailure.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_ssl_title,
                    detail = R.string.error_dict_ssl_detail,
                    action = R.string.error_dict_ssl_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 11. 登录过期 / 被服务器拒绝
        if (authExpired.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_auth_title,
                    detail = R.string.error_dict_auth_detail,
                    action = R.string.error_dict_auth_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 12. 磁盘空间不足
        if (diskFull.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_disk_title,
                    detail = R.string.error_dict_disk_detail,
                    action = R.string.error_dict_disk_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 13. 权限不足
        if (permissionDenied.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_permission_title,
                    detail = R.string.error_dict_permission_detail,
                    action = R.string.error_dict_permission_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 14. 文件不存在（校验不一致更具体，先于它判定顺序在后但互斥文案）
        if (hashMismatch.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_hash_title,
                    detail = R.string.error_dict_hash_detail,
                    action = R.string.error_dict_hash_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        } else if (fileNotFound.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_notfound_title,
                    detail = R.string.error_dict_notfound_detail,
                    action = R.string.error_dict_notfound_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 15. 原生库加载失败（架构不符等）
        if (nativeLibFailure.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_native_title,
                    detail = R.string.error_dict_native_detail,
                    action = R.string.error_dict_native_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 16. Vulkan 初始化失败
        if (vulkanFailure.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_vulkan_title,
                    detail = R.string.error_dict_vulkan_detail,
                    action = R.string.error_dict_vulkan_action,
                    kind = CrashFindingKind.RENDERER
                )
            )
        }

        // 17. 着色器编译失败（多为光影与渲染器不兼容）
        if (shaderFailure.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_shader_title,
                    detail = R.string.error_dict_shader_detail,
                    action = R.string.error_dict_shader_action,
                    kind = CrashFindingKind.RENDERER
                )
            )
        }

        // 18. 加载器 / 游戏版本不匹配
        if (loaderMismatch.containsMatchIn(text)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_loader_title,
                    detail = R.string.error_dict_loader_detail,
                    action = R.string.error_dict_loader_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        // 19. 栈溢出（模组递归 / 冲突）
        if (text.contains("StackOverflowError", true)) {
            add(
                CrashFinding(
                    title = R.string.error_dict_stack_title,
                    detail = R.string.error_dict_stack_detail,
                    action = R.string.error_dict_stack_action,
                    kind = CrashFindingKind.NON_RENDERER
                )
            )
        }

        if (findings.isEmpty() && text.contains("Exception", true)) {
            add(
                CrashFinding(
                    title = R.string.crash_analysis_generic_title,
                    detail = R.string.crash_analysis_generic_detail,
                    action = R.string.crash_analysis_generic_action
                )
            )
        }

        return findings.take(MAX_FINDINGS)
    }
}
