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

package com.movtery.zalithlauncher.ai.agent.tools

import com.movtery.zalithlauncher.ai.agent.AITool

/**
 * ZyNova 内置的全部 Agent 工具。
 *
 * 设计原则：**把现有能力暴露给 Agent，而不是让 AI 写教程**。
 * 每一个工具背后调用的都是启动器现有的实现：
 *
 * | 工具组 | 复用的现有系统 |
 * |---|---|
 * | 实例管理 | `VersionsManager` / `Version` / `VersionFolders` |
 * | 内容管理 | `AllModReader`（真实解析模组元数据） |
 * | 文件管理 | `PathManager`（并限制在允许目录内） |
 * | 日志与崩溃 | `PathManager.DIR_LAUNCHER_LOGS` / 实例 crash-reports |
 * | 设置读写 | `AllSettings` / `SettingsRegistry` |
 * | 启动游戏 | 现有启动事件链路（由 ViewModel 注入） |
 * | 搜索与安装 | `ResourceManager` 统一资源核心（含前置依赖递归安装） |
 * | 游戏本体安装 | `GameInstaller`（与「下载 → 游戏」页面同一条安装流程） |
 * | 整合包安装 | `ModPackInstaller`（与「下载 → 整合包」页面同一条链路） |
 * | 实例配置 | `VersionConfig` / `options.txt`（结构化读写，改动可回读校验） |
 * | 音乐播放 | `MusicPlayerController` / `MusicLibrary`（状态查询与播放控制） |
 */
internal fun builtinTools(): List<AITool> = buildList {
    addAll(instanceTools())
    addAll(contentTools())
    addAll(fileTools())
    addAll(logTools())
    addAll(settingTools())
    addAll(launchTools())
    addAll(resourceTools())
    addAll(favoriteTools())
    addAll(gameInstallTools())
    addAll(modPackTools())
    addAll(webTools())
    addAll(publicFileTools())
    addAll(aiConfigTools())
    addAll(documentTools())
    addAll(instanceConfigTools())
    addAll(frpTools())
    addAll(musicTools())
}
