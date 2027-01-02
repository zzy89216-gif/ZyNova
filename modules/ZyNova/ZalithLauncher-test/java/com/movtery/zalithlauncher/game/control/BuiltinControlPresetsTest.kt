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

package com.movtery.zalithlauncher.game.control

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Test
import java.io.File
import kotlin.math.max
import kotlin.math.min

/**
 * 内置按键布局预设单测：新老用户播种规则（补新预设、删掉不塞回、
 * 未改旧预设刷新、改过不覆盖）+ 预设文件本身
 * （数量/创作者/摇杆加大/手机横屏坐标不重叠不出界/不挡快捷栏/无粉色）。
 */
class BuiltinControlPresetsTest {

    private val presetNames = BuiltinControlPresets.presets.map { it.fileName }
    private val survival = "zynova_survival_balanced.json"

    // ---------- 播种规则 ----------

    @Test
    fun freshInstallGetsAllNinePresetsAndSurvivalSelected() {
        val plan = BuiltinControlPresets.plan(
            existingFileNames = emptySet(),
            seededVersion = 0,
            selectedFileName = ""
        )
        assertEquals(9, plan.toCopy.size)
        assertEquals(presetNames.toSet(), plan.toCopy.map { it.fileName }.toSet())
        assertEquals(survival, plan.selectFileName)
        // 旧默认布局不在播种清单里，新用户不会看到
        assertFalse(plan.toCopy.any { it.fileName == "default_layout.json" })
        assertFalse(plan.toCopy.any { it.assetPath.contains("default_layout") })
    }

    @Test
    fun oldUserKeepsOldDefaultAndSelectionPresetsAdded() {
        // 老用户：目录里有旧默认布局（随机文件名），当前正选中它
        val plan = BuiltinControlPresets.plan(
            existingFileNames = setOf("a1b2c3.json"),
            seededVersion = 0,
            selectedFileName = "a1b2c3.json"
        )
        // 9 个预设补进去，旧默认不在删除/覆盖范围（toCopy 只有新文件）
        assertEquals(presetNames.toSet(), plan.toCopy.map { it.fileName }.toSet())
        // 选中不强制切走
        assertNull(plan.selectFileName)
    }

    @Test
    fun oldUserCustomLayoutNeverOverwrittenOrDeleted() {
        // 自定义布局 + 用户改过的同名预设文件都已存在
        val plan = BuiltinControlPresets.plan(
            existingFileNames = setOf("my_custom.json", survival),
            seededVersion = 0,
            selectedFileName = "my_custom.json"
        )
        // 已存在的同名预设不进拷贝清单（不会覆盖用户改动），其余 8 个补齐
        assertEquals(8, plan.toCopy.size)
        assertFalse(plan.toCopy.any { it.fileName == survival })
        assertNull(plan.selectFileName)
    }

    @Test
    fun deletedPresetNotSeededAgainAfterFirstSeed() {
        // 已播种到最新、用户删掉 PVP 预设：不再塞回
        val plan = BuiltinControlPresets.plan(
            existingFileNames = presetNames.toSet() - "zynova_pvp_quick.json",
            seededVersion = BuiltinControlPresets.SEED_VERSION,
            selectedFileName = survival
        )
        assertTrue(plan.toCopy.isEmpty())
        assertTrue(plan.toRefresh.isEmpty())
        assertNull(plan.selectFileName)
    }

    @Test
    fun upgradeFromSeedV1AddsOnlyNewPresetsDeletedOldStayDeleted() {
        // 28.9.14 用户（播种版本 1）删掉过 PVP、其余 3 个旧预设还在：
        // 升级只补 5 个新预设，已删的 PVP 不塞回，选中不切走
        val plan = BuiltinControlPresets.plan(
            existingFileNames = setOf(survival, "zynova_building.json", "zynova_left_handed.json"),
            seededVersion = 1,
            selectedFileName = survival
        )
        assertEquals(
            setOf(
                "zynova_large_modpack.json", "zynova_mod_explore.json",
                "zynova_redstone.json", "zynova_sprint_explore.json",
                "zynova_full_keys.json"
            ),
            plan.toCopy.map { it.fileName }.toSet()
        )
        assertNull(plan.selectFileName)
    }

    @Test
    fun unmodifiedOldPresetsRefreshedModifiedOnesKept() {
        // 旧预设内容与上一版随包文件逐字节一致（哈希相同）才刷新；
        // 用户改过的（哈希不同）永不覆盖；没给哈希的也不刷
        val survivalPreset = BuiltinControlPresets.presets.first { it.fileName == survival }
        val buildingPreset = BuiltinControlPresets.presets.first { it.fileName == "zynova_building.json" }
        val plan = BuiltinControlPresets.plan(
            existingFileNames = setOf(survival, "zynova_building.json", "zynova_left_handed.json"),
            seededVersion = 1,
            selectedFileName = survival,
            existingPresetSha256 = mapOf(
                survival to survivalPreset.previousContentSha256,
                "zynova_building.json" to "0".repeat(64)
            )
        )
        assertEquals(listOf(survival), plan.toRefresh.map { it.fileName })
        assertFalse(plan.toRefresh.any { it.fileName == buildingPreset.fileName })
        assertFalse(plan.toRefresh.any { it.fileName == "zynova_left_handed.json" })
    }

    @Test
    fun staleSelectionFallsBackToSurvival() {
        val plan = BuiltinControlPresets.plan(
            existingFileNames = setOf("a1b2c3.json"),
            seededVersion = 0,
            selectedFileName = "gone.json"
        )
        assertEquals(survival, plan.selectFileName)
        assertEquals(
            survival,
            BuiltinControlPresets.chooseSelected("gone.json", listOf("a1b2c3.json", survival))
        )
        // 选中有效时保持，包括老用户的旧默认
        assertEquals(
            "a1b2c3.json",
            BuiltinControlPresets.chooseSelected("a1b2c3.json", listOf("a1b2c3.json", survival))
        )
        assertNull(BuiltinControlPresets.chooseSelected("gone.json", emptyList()))
    }

    @Test
    fun presetListShape() {
        assertEquals(9, BuiltinControlPresets.presets.size)
        assertEquals(9, presetNames.toSet().size)
        assertEquals(survival, BuiltinControlPresets.defaultPreset.fileName)
        BuiltinControlPresets.presets.forEach { preset ->
            assertTrue(preset.assetPath.startsWith("control_layouts/"))
            assertTrue(preset.fileName.endsWith(".json"))
        }
    }

    // ---------- 预设文件本身 ----------

    private fun assetFile(assetPath: String): File {
        // 单测工作目录可能是仓库根或模块目录，向上找 assets 目录
        var dir: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
        while (dir != null) {
            val candidates = listOf(
                File(dir, "modules/ZalithLauncher/src/main/assets/$assetPath"),
                File(dir, "src/main/assets/$assetPath")
            )
            candidates.firstOrNull { it.isFile }?.let { return it }
            dir = dir.parentFile
        }
        throw AssertionError("preset asset not found: $assetPath")
    }

    private data class Rect(val left: Double, val top: Double, val right: Double, val bottom: Double)

    /** 按渲染公式换算控件矩形：位置是 (屏宽-控件宽)/(屏高-控件高) 的万分比，尺寸是屏高万分比。 */
    private fun rectsOf(layout: JsonObject, aspect: Double): List<Rect> {
        val rects = mutableListOf<Rect>()
        layout["layers"]!!.jsonArray.forEach { layerElement ->
            val layer = layerElement.jsonObject
            layer["normalButtons"]?.jsonArray?.forEach { element ->
                val button = element.jsonObject
                val size = button["buttonSize"]!!.jsonObject
                val w = size["widthPercentage"]!!.jsonPrimitive.int / 10000.0
                val h = size["heightPercentage"]!!.jsonPrimitive.int / 10000.0
                val pos = button["position"]!!.jsonObject
                val left = pos["x"]!!.jsonPrimitive.int / 10000.0 * (aspect - w)
                val top = pos["y"]!!.jsonPrimitive.int / 10000.0 * (1.0 - h)
                rects += Rect(left, top, left + w, top + h)
            }
            layer["joystickButtons"]?.jsonArray?.forEach { element ->
                val joystick = element.jsonObject
                val size = joystick["sizePercentage"]!!.jsonPrimitive.int / 10000.0
                val pos = joystick["position"]!!.jsonObject
                val left = pos["x"]!!.jsonPrimitive.int / 10000.0 * (aspect - size)
                val top = pos["y"]!!.jsonPrimitive.int / 10000.0 * (1.0 - size)
                rects += Rect(left, top, left + size, top + size)
            }
        }
        return rects
    }

    private fun overlap(a: Rect, b: Rect): Boolean {
        val ox = min(a.right, b.right) - max(a.left, b.left)
        val oy = min(a.bottom, b.bottom) - max(a.top, b.top)
        return ox > 0.001 && oy > 0.001
    }

    @Test
    fun presetFilesAuthorGeometryAndColours() {
        // 手机横屏常见比例：16:9 / 19.5:9 / 20:9 / 21:9
        val aspects = listOf(16.0 / 9, 19.5 / 9, 20.0 / 9, 21.0 / 9)
        BuiltinControlPresets.presets.forEach { preset ->
            val layout = Json.parseToJsonElement(assetFile(preset.assetPath).readText()).jsonObject
            val info = layout["info"]!!.jsonObject
            assertEquals(
                "author of ${preset.fileName}",
                "zzy",
                info["author"]!!.jsonObject["default"]!!.jsonPrimitive.content
            )
            // 名称和描述带中文和日语
            listOf("name", "description").forEach { field ->
                val queue = info[field]!!.jsonObject["matchQueue"]!!.jsonArray
                assertTrue(
                    "$field of ${preset.fileName} has zh-CN",
                    queue.any {
                        it.jsonObject["language_tag"]!!.jsonPrimitive.content == "zh-CN" &&
                            it.jsonObject["value"]!!.jsonPrimitive.content.isNotBlank()
                    }
                )
                assertTrue(
                    "$field of ${preset.fileName} has ja",
                    queue.any {
                        it.jsonObject["language_tag"]!!.jsonPrimitive.content == "ja" &&
                            it.jsonObject["value"]!!.jsonPrimitive.content.isNotBlank()
                    }
                )
            }
            assertTrue(layout["editorVersion"]!!.jsonPrimitive.int <= 12)
            // 所有预设摇杆都加大：不小于屏高 33%
            layout["layers"]!!.jsonArray.forEach { layerElement ->
                layerElement.jsonObject["joystickButtons"]?.jsonArray?.forEach { element ->
                    assertTrue(
                        "${preset.fileName} joystick enlarged",
                        element.jsonObject["sizePercentage"]!!.jsonPrimitive.int >= 3300
                    )
                }
            }

            aspects.forEach { aspect ->
                val rects = rectsOf(layout, aspect)
                assertTrue("${preset.fileName} has widgets", rects.size >= 14)
                rects.forEach { rect ->
                    assertTrue("${preset.fileName} in bounds at $aspect: $rect",
                        rect.left >= -0.001 && rect.top >= -0.001 &&
                            rect.right <= aspect + 0.001 && rect.bottom <= 1.001)
                }
                for (i in rects.indices) {
                    for (j in i + 1 until rects.size) {
                        assertFalse(
                            "${preset.fileName} widgets $i/$j overlap at aspect $aspect",
                            overlap(rects[i], rects[j])
                        )
                    }
                }
                // 快捷栏核心区：底部中央约 0.95 倍屏高宽、0.12 倍屏高高，不许遮挡
                val hotbar = Rect(aspect / 2 - 0.475, 0.88, aspect / 2 + 0.475, 1.0)
                rects.forEach { rect ->
                    assertFalse(
                        "${preset.fileName} covers hotbar at aspect $aspect: $rect",
                        overlap(rect, hotbar)
                    )
                }
            }

            // 配色不用粉色系：粉色 = 红高、绿明显低、蓝中高
            layout["styles"]!!.jsonArray.forEach { styleElement ->
                val style = styleElement.jsonObject
                listOf("lightStyle", "darkStyle").forEach { theme ->
                    val colors = style[theme]!!.jsonObject
                    listOf(
                        "backgroundColor", "pressedBackgroundColor",
                        "contentColor", "pressedContentColor"
                    ).forEach { field ->
                        val argb = colors[field]!!.jsonPrimitive.long
                        val r = (argb shr 16) and 0xFF
                        val g = (argb shr 8) and 0xFF
                        val b = argb and 0xFF
                        assertFalse(
                            "${preset.fileName} $theme.$field is pinkish: r=$r g=$g b=$b",
                            r > 180 && g < 160 && b > 110 && r > b
                        )
                    }
                }
            }
        }
    }

    @Test
    fun fullKeysPresetCoversAlphabetFunctionAndDigitKeys() {
        val layout = Json.parseToJsonElement(
            assetFile("control_layouts/zynova_full_keys.json").readText()
        ).jsonObject
        val eventKeys = mutableSetOf<String>()
        layout["layers"]!!.jsonArray.forEach { layerElement ->
            layerElement.jsonObject["normalButtons"]?.jsonArray?.forEach { element ->
                element.jsonObject["clickEvents"]!!.jsonArray.forEach { event ->
                    eventKeys += event.jsonObject["key"]!!.jsonPrimitive.content
                }
            }
        }
        ('A'..'Z').forEach { assertTrue("full keys has $it", "GLFW_KEY_$it" in eventKeys) }
        (1..12).forEach { assertTrue("full keys has F$it", "GLFW_KEY_F$it" in eventKeys) }
        (0..9).forEach { assertTrue("full keys has digit $it", "GLFW_KEY_$it" in eventKeys) }
        assertTrue("GLFW_MOUSE_BUTTON_LEFT" in eventKeys)
        assertTrue("GLFW_MOUSE_BUTTON_RIGHT" in eventKeys)
        assertTrue("GLFW_MOUSE_BUTTON_MIDDLE" in eventKeys)
        assertTrue("launcher.event.scroll_up.single" in eventKeys)
        assertTrue("launcher.event.scroll_down.single" in eventKeys)
    }
}
