/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — 游戏内输入法粘贴换行处理：纯 JVM 单测
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 *
 * 只测 TouchCharInput 的静态纯函数，不碰 Android API。
 * 回归背景：粘贴多行文本时旧逻辑只提交第一行并回车、丢掉其余内容，
 * 表现为「粘贴不进输入框」；现在应去掉换行整段提交。
 */
package com.movtery.zalithlauncher.ui.control.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchCharInputPasteTest {

    @Test
    fun `multi-line paste keeps whole text without newlines`() {
        assertEquals(
            "/tp 100 64 -200",
            TouchCharInput.stripNewlines("/tp 100 \n64 \r\n-200")
        )
        assertEquals(
            "第一行第二行第三行",
            TouchCharInput.stripNewlines("第一行\n第二行\r第三行")
        )
    }

    @Test
    fun `plain text is unchanged`() {
        assertEquals("你好 hello 123", TouchCharInput.stripNewlines("你好 hello 123"))
        assertEquals("", TouchCharInput.stripNewlines(""))
    }

    @Test
    fun `pure newline strips to empty so caller treats it as enter`() {
        assertEquals("", TouchCharInput.stripNewlines("\n"))
        assertEquals("", TouchCharInput.stripNewlines("\r\n"))
    }

    @Test
    fun `glfw keycode mapping covers password characters`() {
        // 密码常用字符都必须有对应实体键，只监听 keyPressed 的
        // 自定义文本框靠按键事件收字
        assertEquals('A'.code, TouchCharInput.glfwKeycodeForChar('a'))
        assertEquals('A'.code, TouchCharInput.glfwKeycodeForChar('A'))
        assertEquals('Z'.code, TouchCharInput.glfwKeycodeForChar('z'))
        assertEquals('0'.code, TouchCharInput.glfwKeycodeForChar('0'))
        assertEquals('9'.code, TouchCharInput.glfwKeycodeForChar('9'))
        assertEquals(32, TouchCharInput.glfwKeycodeForChar(' '))
        assertEquals(45, TouchCharInput.glfwKeycodeForChar('-'))
        assertEquals(45, TouchCharInput.glfwKeycodeForChar('_'))
        assertEquals(46, TouchCharInput.glfwKeycodeForChar('.'))
        assertEquals('1'.code, TouchCharInput.glfwKeycodeForChar('!'))
        assertEquals('2'.code, TouchCharInput.glfwKeycodeForChar('@'))
        assertEquals('8'.code, TouchCharInput.glfwKeycodeForChar('*'))
        assertEquals(92, TouchCharInput.glfwKeycodeForChar('\\'))
    }

    @Test
    fun `characters without a physical key return minus one`() {
        assertEquals(-1, TouchCharInput.glfwKeycodeForChar('你'))
        assertEquals(-1, TouchCharInput.glfwKeycodeForChar('é'))
        assertEquals(-1, TouchCharInput.glfwKeycodeForChar('\n'))
    }

    @Test
    fun `shift detection for uppercase and shifted symbols`() {
        assertTrue(TouchCharInput.needsShiftForChar('A'))
        assertTrue(TouchCharInput.needsShiftForChar('!'))
        assertTrue(TouchCharInput.needsShiftForChar('_'))
        assertTrue(TouchCharInput.needsShiftForChar('?'))
        assertFalse(TouchCharInput.needsShiftForChar('a'))
        assertFalse(TouchCharInput.needsShiftForChar('1'))
        assertFalse(TouchCharInput.needsShiftForChar('-'))
        assertFalse(TouchCharInput.needsShiftForChar(' '))
    }

    @Test
    fun `indexOfNewline finds first newline`() {
        assertEquals(-1, TouchCharInput.indexOfNewline("没有换行"))
        assertEquals(2, TouchCharInput.indexOfNewline("ab\ncd"))
        assertEquals(0, TouchCharInput.indexOfNewline("\rabc"))
    }
}
