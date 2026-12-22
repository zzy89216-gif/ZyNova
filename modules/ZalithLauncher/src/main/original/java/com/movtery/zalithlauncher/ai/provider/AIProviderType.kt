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

package com.movtery.zalithlauncher.ai.provider

/**
 * 内置支持的 AI Provider 类型。
 *
 * 新增 Provider 只需要：
 * 1. 在这里加一个枚举值（带默认 Base URL）
 * 2. 实现 [AIProvider] 并在 [AIProviders] 里注册
 *
 * ⚠️ **不要**在这里硬编码模型列表：模型一律通过 Provider 的模型列表接口动态获取。
 */
enum class AIProviderType(
    /** 界面上显示的固定名称（不翻译，保持厂商原名）*/
    val displayName: String,
    /** 默认 API 地址 */
    val defaultBaseUrl: String,
) {
    /**
     * DeepSeek（唯一内置服务商）
     *
     * 27.5.1 起不再提供「AI 服务商」选择：启动器只接 DeepSeek，
     * 协议与 OpenAI Chat Completions 兼容，复用同一个 Provider 实现。
     */
    DEEPSEEK("DeepSeek", "https://api.deepseek.com/v1");

    companion object {
        fun fromName(name: String?): AIProviderType =
            entries.firstOrNull { it.name == name } ?: DEEPSEEK
    }
}
