/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 ZyNova Contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.game.voicechat

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.After
import org.junit.Test
import java.io.IOException
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/**
 * Simple Voice Chat 安卓适配纯逻辑单测：模组检测、配置改写、最小配置创建。
 *
 * 真机行为（模组实际加载、Shim 麦克风 / 扬声器、选麦克风源）不在单测范围，
 * 仍待真机验证，文档与弹窗文案均按实验性标注。
 */
class VoiceChatAndroidCompatTest {

    private val tempDirs = mutableListOf<File>()

    @After
    fun cleanUp() {
        tempDirs.forEach { it.deleteRecursively() }
        tempDirs.clear()
    }

    private fun tempGameDir(): File =
        Files.createTempDirectory("zynova-voicechat-test").toFile().also { tempDirs += it }

    private fun configFile(gameDir: File): File =
        File(gameDir, "config/voicechat/voicechat-client.properties")

    // ---------- 检测 ----------

    @Test
    fun detectsVoiceChatByModId() {
        val detection = VoiceChatAndroidCompat.detect(
            listOf(VoiceChatAndroidCompat.ModEntry("renamed-by-pack.jar", modId = "voicechat"))
        )
        assertTrue(detection.hasVoiceChat)
        assertFalse(detection.hasAudioShim)
        assertTrue(detection.needsShimGuidance)
    }

    @Test
    fun detectsVoiceChatByOfficialFileNames() {
        listOf(
            "voicechat-fabric-1.21.1-2.6.16.jar",
            "voicechat-forge-1.20.1-2.5.27.jar",
            "voicechat-neoforge-1.21.1-2.6.16.jar",
            "voicechat-quilt-1.21-2.6.0.jar",
            "simple-voice-chat-fabric-1.21.jar",
            "SimpleVoiceChat.jar",
            "voicechat.jar"
        ).forEach { name ->
            assertTrue(name, VoiceChatAndroidCompat.detectFromFileNames(listOf(name)).hasVoiceChat)
        }
    }

    @Test
    fun doesNotMistakeAddonsOrUnrelatedModsForVoiceChat() {
        listOf(
            "voicechat-discord-bridge-1.0.jar",
            "voicechat-interaction-fabric-1.21.jar",
            "fabric-api-0.100.0.jar",
            "voicechat-fabric-1.21.1-2.6.16.jar.disabled"
        ).forEach { name ->
            assertFalse(name, VoiceChatAndroidCompat.detectFromFileNames(listOf(name)).hasVoiceChat)
        }
        // 已禁用的本体即使 ID 对得上也不算
        assertFalse(
            VoiceChatAndroidCompat.detect(
                listOf(VoiceChatAndroidCompat.ModEntry("voicechat-fabric.jar.disabled", modId = "voicechat"))
            ).hasVoiceChat
        )
    }

    @Test
    fun detectsAudioShimByFileName() {
        listOf("audio-shim.jar", "android-audio-shim-1.0.0.jar", "audio_shim.jar").forEach { name ->
            assertTrue(name, VoiceChatAndroidCompat.detectFromFileNames(listOf(name)).hasAudioShim)
        }
        assertFalse(
            VoiceChatAndroidCompat.detectFromFileNames(listOf("audio-shim.jar.disabled")).hasAudioShim
        )
        val both = VoiceChatAndroidCompat.detectFromFileNames(
            listOf("voicechat-fabric-1.21.1-2.6.16.jar", "audio-shim.jar")
        )
        assertTrue(both.hasVoiceChat)
        assertTrue(both.hasAudioShim)
        assertFalse(both.needsShimGuidance)
    }

    // ---------- 配置改写 ----------

    @Test
    fun rewritesUseNativesAndPreservesOtherConfig() {
        val original = """
            # Simple Voice Chat client config v1.21.1-2.6.16
            config_version=1
            voice_chat_volume=0.8
            use_natives=true
            microphone_gain=3.0
        """.trimIndent() + "\n"
        val result = VoiceChatAndroidCompat.ensureUseNativesDisabled(original)
        assertTrue(result.changed)
        assertTrue(result.content.contains("use_natives=false"))
        assertFalse(result.content.contains("use_natives=true"))
        assertTrue(result.content.contains("config_version=1"))
        assertTrue(result.content.contains("voice_chat_volume=0.8"))
        assertTrue(result.content.contains("microphone_gain=3.0"))
        assertTrue(result.content.contains("# Simple Voice Chat client config"))
    }

    @Test
    fun rewritesSpacedAndRepeatedUseNatives() {
        val result = VoiceChatAndroidCompat.ensureUseNativesDisabled(
            "use_natives = true\nuse_natives=true\n"
        )
        assertTrue(result.changed)
        assertEquals(2, result.content.split("use_natives=false").size - 1)
        assertFalse(result.content.contains("true"))
    }

    @Test
    fun alreadyDisabledIsLeftUntouched() {
        val original = "config_version=1\r\nuse_natives=false\r\n"
        val result = VoiceChatAndroidCompat.ensureUseNativesDisabled(original)
        assertFalse(result.changed)
        assertEquals(original, result.content)
    }

    @Test
    fun commentedOutKeyDoesNotCountAsPresent() {
        val result = VoiceChatAndroidCompat.ensureUseNativesDisabled(
            "#use_natives=true\nvoice_chat_volume=1.0\n"
        )
        assertTrue(result.changed)
        assertTrue(result.content.contains("#use_natives=true"))
        assertTrue(result.content.trimEnd().endsWith("use_natives=false"))
    }

    @Test
    fun missingKeyIsAppended() {
        val result = VoiceChatAndroidCompat.ensureUseNativesDisabled("config_version=1")
        assertTrue(result.changed)
        assertEquals("config_version=1\nuse_natives=false\n", result.content)
    }

    @Test
    fun minimalConfigCarriesConfigVersionAndDisablesNatives() {
        val minimal = VoiceChatAndroidCompat.minimalClientProperties()
        assertTrue(minimal.contains("config_version=${VoiceChatAndroidCompat.CLIENT_CONFIG_VERSION}"))
        assertTrue(minimal.contains("use_natives=false"))
    }

    // ---------- 落盘 ----------

    @Test
    fun prepareDoesNothingWithoutVoiceChat() {
        val gameDir = tempGameDir()
        val result = VoiceChatAndroidCompat.prepareClientConfig(
            gameDir,
            VoiceChatAndroidCompat.Detection(hasVoiceChat = false, hasAudioShim = false)
        )
        assertEquals(VoiceChatAndroidCompat.PrepareResult.NOT_PRESENT, result)
        assertFalse(configFile(gameDir).exists())
    }

    @Test
    fun prepareCreatesMinimalConfigWhenMissing() {
        val gameDir = tempGameDir()
        val result = VoiceChatAndroidCompat.prepareClientConfig(
            gameDir,
            VoiceChatAndroidCompat.Detection(hasVoiceChat = true, hasAudioShim = false)
        )
        assertEquals(VoiceChatAndroidCompat.PrepareResult.CREATED, result)
        val content = configFile(gameDir).readText()
        assertTrue(content.contains("config_version=1"))
        assertTrue(content.contains("use_natives=false"))
    }

    @Test
    fun prepareUpdatesExistingConfigInPlace() {
        val gameDir = tempGameDir()
        val file = configFile(gameDir)
        file.parentFile!!.mkdirs()
        file.writeText("config_version=1\nvoice_chat_volume=0.5\nuse_natives=true\n")
        val result = VoiceChatAndroidCompat.prepareClientConfig(
            gameDir,
            VoiceChatAndroidCompat.Detection(hasVoiceChat = true, hasAudioShim = true)
        )
        assertEquals(VoiceChatAndroidCompat.PrepareResult.UPDATED, result)
        val content = file.readText()
        assertTrue(content.contains("use_natives=false"))
        assertTrue(content.contains("voice_chat_volume=0.5"))
        // 临时文件不应残留
        assertFalse(File(file.parentFile, file.name + ".zynova-tmp").exists())
    }

    @Test
    fun prepareLeavesAlreadyDisabledConfigAlone() {
        val gameDir = tempGameDir()
        val file = configFile(gameDir)
        file.parentFile!!.mkdirs()
        val original = "config_version=1\nuse_natives=false\n"
        file.writeText(original)
        val result = VoiceChatAndroidCompat.prepareClientConfig(
            gameDir,
            VoiceChatAndroidCompat.Detection(hasVoiceChat = true, hasAudioShim = true)
        )
        assertEquals(VoiceChatAndroidCompat.PrepareResult.ALREADY_DISABLED, result)
        assertEquals(original, file.readText())
    }

    // ---------- 自编安卓原生库换入模组 jar ----------

    private fun fakeNativeLibDir(): File {
        val dir = tempGameDir()
        VoiceChatAndroidCompat.NATIVE_LIB_NAMES.forEach { name ->
            File(dir, name).writeBytes("android-$name".toByteArray())
        }
        return dir
    }

    private fun fakeVoiceChatJar(dir: File, withNatives: Boolean = true): File {
        val jar = File(dir, "voicechat-fabric-1.21.1-2.6.16.jar")
        ZipOutputStream(jar.outputStream()).use { out ->
            out.putNextEntry(ZipEntry("fabric.mod.json"))
            out.write("{}".toByteArray())
            out.closeEntry()
            if (withNatives) {
                VoiceChatAndroidCompat.NATIVE_LIB_NAMES.forEach { name ->
                    out.putNextEntry(
                        ZipEntry("${VoiceChatAndroidCompat.JAR_NATIVES_DIR}/$name")
                    )
                    out.write("desktop-$name".toByteArray())
                    out.closeEntry()
                }
            }
        }
        return jar
    }

    private fun jarEntryBytes(jar: File, entryName: String): ByteArray? =
        ZipFile(jar).use { zip ->
            zip.getEntry(entryName)?.let { zip.getInputStream(it).readBytes() }
        }

    @Test
    fun installsAndroidNativesIntoModJarWithBackup() {
        val dir = tempGameDir()
        val jar = fakeVoiceChatJar(dir)
        val originalBytes = jar.readBytes()
        val result = VoiceChatAndroidCompat.installAndroidNatives(jar, fakeNativeLibDir())
        assertEquals(VoiceChatAndroidCompat.NativeInstallResult.INSTALLED, result)
        VoiceChatAndroidCompat.NATIVE_LIB_NAMES.forEach { name ->
            assertEquals(
                "android-$name",
                jarEntryBytes(jar, "${VoiceChatAndroidCompat.JAR_NATIVES_DIR}/$name")
                    ?.decodeToString()
            )
        }
        // 其它条目保留，原 jar 有备份
        assertEquals("{}", jarEntryBytes(jar, "fabric.mod.json")?.decodeToString())
        val backup = File(dir, jar.name + ".zynova-original")
        assertTrue(backup.isFile)
        assertTrue(originalBytes.contentEquals(backup.readBytes()))
        // 幂等：再装一次不改文件
        val afterFirst = jar.readBytes()
        assertEquals(
            VoiceChatAndroidCompat.NativeInstallResult.INSTALLED,
            VoiceChatAndroidCompat.installAndroidNatives(jar, fakeNativeLibDir())
        )
        assertTrue(afterFirst.contentEquals(jar.readBytes()))
    }

    @Test
    fun missingNativeLibsLeaveModJarAlone() {
        val dir = tempGameDir()
        val jar = fakeVoiceChatJar(dir)
        val originalBytes = jar.readBytes()
        val result = VoiceChatAndroidCompat.installAndroidNatives(jar, tempGameDir())
        assertEquals(VoiceChatAndroidCompat.NativeInstallResult.LIBS_MISSING, result)
        assertTrue(originalBytes.contentEquals(jar.readBytes()))
        assertFalse(File(dir, jar.name + ".zynova-original").exists())
    }

    @Test
    fun jarWithoutNativeEntriesIsLeftAlone() {
        val dir = tempGameDir()
        val jar = fakeVoiceChatJar(dir, withNatives = false)
        val originalBytes = jar.readBytes()
        val result = VoiceChatAndroidCompat.installAndroidNatives(jar, fakeNativeLibDir())
        assertEquals(
            VoiceChatAndroidCompat.NativeInstallResult.JAR_ENTRIES_MISSING, result
        )
        assertTrue(originalBytes.contentEquals(jar.readBytes()))
    }

    @Test
    fun prepareCanEnableUseNatives() {
        val gameDir = tempGameDir()
        val file = configFile(gameDir)
        file.parentFile!!.mkdirs()
        file.writeText("config_version=1\nuse_natives=false\n")
        VoiceChatAndroidCompat.prepareClientConfig(
            gameDir,
            VoiceChatAndroidCompat.Detection(hasVoiceChat = true, hasAudioShim = true),
            useNatives = true
        )
        assertTrue(file.readText().contains("use_natives=true"))
    }

    // ---------- 换库失败回退：use_natives 不卡 true ----------

    private fun gameDirWithUseNatives(value: Boolean): File {
        val gameDir = tempGameDir()
        val file = configFile(gameDir)
        file.parentFile!!.mkdirs()
        file.writeText("config_version=1\nvoice_chat_volume=0.5\nuse_natives=$value\n")
        return gameDir
    }

    private val present = VoiceChatAndroidCompat.Detection(hasVoiceChat = true, hasAudioShim = true)

    @Test
    fun installFailureFallsBackToFalseEvenWhenConfigWasTrue() {
        val gameDir = gameDirWithUseNatives(true)
        var failureLogged = false
        val outcome = VoiceChatAndroidCompat.prepareWithNativeInstall(
            gameDir, present, onInstallFailure = { failureLogged = true }
        ) { throw IOException("simulated jar rewrite failure") }
        assertTrue(failureLogged)
        assertEquals(null, outcome.installResult)
        assertFalse(outcome.useNatives)
        val content = configFile(gameDir).readText()
        assertTrue(content.contains("use_natives=false"))
        assertFalse(content.contains("use_natives=true"))
        assertTrue(content.contains("voice_chat_volume=0.5"))
    }

    @Test
    fun missingLibsAndMissingEntriesFallBackToFalse() {
        listOf(
            VoiceChatAndroidCompat.NativeInstallResult.LIBS_MISSING,
            VoiceChatAndroidCompat.NativeInstallResult.JAR_ENTRIES_MISSING,
            null
        ).forEach { result ->
            val gameDir = gameDirWithUseNatives(true)
            val outcome = VoiceChatAndroidCompat.prepareWithNativeInstall(gameDir, present) { result }
            assertEquals(result, outcome.installResult)
            assertFalse(outcome.useNatives)
            assertTrue(configFile(gameDir).readText().contains("use_natives=false"))
            assertFalse(configFile(gameDir).readText().contains("use_natives=true"))
        }
    }

    @Test
    fun successfulInstallEnablesUseNatives() {
        val gameDir = gameDirWithUseNatives(false)
        val outcome = VoiceChatAndroidCompat.prepareWithNativeInstall(gameDir, present) {
            VoiceChatAndroidCompat.NativeInstallResult.INSTALLED
        }
        assertTrue(outcome.useNatives)
        assertTrue(configFile(gameDir).readText().contains("use_natives=true"))
    }

    @Test
    fun fallbackCreatesMinimalConfigWithFalseWhenMissing() {
        val gameDir = tempGameDir()
        val outcome = VoiceChatAndroidCompat.prepareWithNativeInstall(gameDir, present) {
            throw IOException("simulated failure")
        }
        assertFalse(outcome.useNatives)
        val content = configFile(gameDir).readText()
        assertTrue(content.contains("config_version=1"))
        assertTrue(content.contains("use_natives=false"))
    }
}
