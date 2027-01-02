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

package com.movtery.zalithlauncher.setting

import com.materialkolor.PaletteStyle
import com.movtery.layer_controller.utils.snap.SnapMode
import com.movtery.zalithlauncher.game.download.assets.platform.SearchPlatform
import com.movtery.zalithlauncher.game.renderer.ironizedzink.Zink
import com.movtery.zalithlauncher.game.renderer.ironizedzink.ZinkPreset
import com.movtery.zalithlauncher.game.renderer.mobileglues.MobileGluesGlVersion
import com.movtery.zalithlauncher.game.version.installed.GraphicsApi
import com.movtery.zalithlauncher.setting.enums.ActionMenuSide
import com.movtery.zalithlauncher.setting.enums.AppLanguage
import com.movtery.zalithlauncher.setting.enums.DarkMode
import com.movtery.zalithlauncher.setting.enums.GamepadInputMode
import com.movtery.zalithlauncher.setting.enums.GestureActionType
import com.movtery.zalithlauncher.setting.enums.HomeButtonMaterial
import com.movtery.zalithlauncher.setting.enums.HomePageType
import com.movtery.zalithlauncher.setting.enums.MirrorSourceType
import com.movtery.zalithlauncher.setting.enums.MouseControlMode
import com.movtery.zalithlauncher.setting.enums.PlayerModelAnimation
import com.movtery.zalithlauncher.setting.enums.UiGeneration
import com.movtery.zalithlauncher.setting.unit.AbstractSettingUnit
import com.movtery.zalithlauncher.setting.unit.BooleanSettingUnit
import com.movtery.zalithlauncher.setting.unit.EnumSettingUnit
import com.movtery.zalithlauncher.setting.unit.FloatSettingUnit
import com.movtery.zalithlauncher.setting.unit.IntSettingUnit
import com.movtery.zalithlauncher.setting.unit.LongSettingUnit
import com.movtery.zalithlauncher.setting.unit.NullableIntSettingUnit
import com.movtery.zalithlauncher.setting.unit.OffsetSettingUnit
import com.movtery.zalithlauncher.setting.unit.ParcelableSettingUnit
import com.movtery.zalithlauncher.setting.unit.StringListSettingUnit
import com.movtery.zalithlauncher.setting.unit.StringSettingUnit
import com.movtery.zalithlauncher.ui.control.HotbarRule
import com.movtery.zalithlauncher.ui.control.gamepad.JoystickMode
import com.movtery.zalithlauncher.ui.screens.content.MultiplayerMode
import com.movtery.zalithlauncher.ui.theme.ColorThemeType
import com.movtery.zalithlauncher.utils.animation.TransitionAnimationType

/**
 * 单个设置项的说明（**给 AI 看**的元数据）。
 *
 * 为什么不直接放进 `boolSetting(...)` 等调用点：那些是 180 多条注册语句，
 * 逐条改会让「注册」和「说明」两件事互相干扰；这里单独一张表，
 * 新增/删除设置项时同步改这里即可（`SettingTools` 有兜底，漏了只会显示「暂无说明」，不会崩）。
 *
 * @property summary 这个设置是干什么的（一句，别写散文）
 * @property hint 什么时候该改 / 改完什么影响 / 注意事项（可为空）
 * @property legal 合法取值 / 范围 / 格式。留空时由 [typeAndLegal] 按设置单元类型自动推导：
 *   - 布尔 → true / false
 *   - 整数 → 单元里声明的范围
 *   - 枚举 → 该枚举的全部可选值
 *   - 文本 / 列表 / 坐标等无法自动推导的类型，必须在这里写清楚
 */
data class SettingDescription(
    val summary: String,
    val hint: String = "",
    val legal: String = "",
)

/**
 * 设置项说明表：`key -> 说明`。
 *
 * 覆盖 [AllSettings.units] 里的全部设置项；AI 的 `list_settings` / `get_setting` / `set_setting`
 * 都从这里取「说明 + 类型 + 合法取值」，避免模型猜键名和取值。
 *
 * ⚠️ 维护约定：
 * - 新增设置项：在 [descriptions] 里加一条，`legal` 写准确（枚举值可以直接用 [enumNames] 生成）；
 * - 删除设置项：顺手删掉这里的条目（留着只是死数据，不影响运行）；
 * - 枚举值 / 数值范围变了：这里不重复写死，能自动推导的就自动推导，避免两份数据漂移。
 */
object SettingDescriptions {

    /** 全部设置项的说明 */
    private val descriptions: Map<String, SettingDescription> = mapOf(
        "appearanceDefaultsMigrated" to SettingDescription(
            summary = "内部：外观新默认值的一次性迁移标记",
            hint = "内部状态，AI 不要修改",
        ),
        "launcherTitle" to SettingDescription(
            summary = "标题栏左上角显示的启动器名称（只影响界面显示）",
            hint = "留空/全空白 = 用默认名 ZyNova；不影响登录与游戏内品牌名",
            legal = "任意文本；空字符串 = 使用默认名称",
        ),
        "renderer" to SettingDescription(
            summary = "全局渲染器；实例没有单独指定时用它",
            hint = "默认 MobileGlues；黑屏/花屏/闪退可换 Krypton Wrapper 等其它渲染器（自动渲染器已删除，旧 auto 值会迁移为 MobileGlues）",
            legal = "渲染器唯一标识符 UUID（可用 get_instance_config 查到可用值）",
        ),
        "vulkanDriver" to SettingDescription(
            summary = "Vulkan 驱动；只对 Ironized Zink 和走 Vulkan 的渲染器插件有意义",
            hint = "默认内置 Turnip 24.3.4 通常够用；不确定不要改，填错可能导致 Zink 起不来",
            legal = "default turnip（内置 Turnip 24.3.4）、builtin panvk（内置 PanVK，Mali）、builtin purplevk（内置 PurpleVK，Adreno）或已安装驱动插件的 id（包名）",
        ),
        "graphicsApi" to SettingDescription(
            summary = "图形 API 偏好的全局值（旧版手动选项）",
            hint = "当前启动流程由启动器自动处理图形 API（首启 OpenGL，之后跟随游戏设置），此值基本不再影响启动；建议保持默认",
            legal = enumNames<GraphicsApi>(),
        ),
        "resolutionRatio" to SettingDescription(
            summary = "游戏渲染分辨率百分比",
            hint = "100 = 原生分辨率；调低省性能但画面糊，调高更清晰更吃性能",
        ),
        "gameFullScreen" to SettingDescription(
            summary = "游戏页面全屏化（忽略刘海/挖孔安全区）",
            hint = "默认开启；需要留出状态栏区域时可关",
        ),
        "useSurfaceView" to SettingDescription(
            summary = "用 SurfaceView 作为游戏渲染图层",
            hint = "默认关；个别设备闪屏/黑屏可试开，可能影响悬浮窗与输入",
        ),
        "sustainedPerformance" to SettingDescription(
            summary = "持续性能模式：让系统稳定输出性能（可能降低响应速度防过热）",
            hint = "长时间游玩可开；手机发烫、掉帧时不要开",
        ),
        "zinkPreferSystemDriver" to SettingDescription(
            summary = "Zink 使用系统 Vulkan 驱动（POJAV_ZINK_PREFER_SYSTEM_DRIVER）",
            hint = "默认关；内置 Turnip 有问题时才开（Adreno 设备会弹警告）",
        ),
        "vsyncInZink" to SettingDescription(
            summary = "Zink 垂直同步（POJAV_VSYNC_IN_ZINK）",
            hint = "默认关；画面撕裂时开",
        ),
        "kryptonWrapperNoError" to SettingDescription(
            summary = "Krypton Wrapper 关闭 GL 错误检查（LIBGL_NOERROR）",
            hint = "默认开（与上游口径一致）；稍快但更难排查画面问题，出问题时关",
        ),
        "mobileGlSfpewMode" to SettingDescription(
            summary = "MobileGL 的 SimpleFPEWrapper 模式（旧版本）",
            hint = "默认关（直连模式）；Minecraft 1.16.5 及以下可开",
        ),
        "dumpShaders" to SettingDescription(
            summary = "导出着色器供排障（LIBGL_VGPU_DUMP）",
            hint = "排障用，会写文件且降低性能，平时关闭",
        ),
        "ironizedZinkPreset" to SettingDescription(
            summary = "Ironized Zink 官方预设：一次性写入其它 12 个参数（不改 OpenGL 版本）",
            hint = "不确定用 DEFAULT；切换预设会覆盖手动改过的高级参数",
            legal = enumNames<ZinkPreset>(),
        ),
        "ironizedZinkGlVersion" to SettingDescription(
            summary = "Ironized Zink 的 OpenGL 版本（MESA_GL_VERSION_OVERRIDE）",
            hint = "默认 4.6；驱动转译不了 4.6 时往下调（4.5 / 4.3 / 3.3）",
            legal = Zink.GL_VERSIONS.joinToString(" / "),
        ),
        "ironizedZinkThreadedGl" to SettingDescription(
            summary = "线程化 GL（mesa_glthread）",
            hint = "默认开；驱动兼容问题可关",
        ),
        "ironizedZinkBigCoreAffinity" to SettingDescription(
            summary = "绑定大核（POJAV_BIG_CORE_AFFINITY）",
            hint = "默认关；CPU 瓶颈、卡顿时可试开",
        ),
        "ironizedZinkOutOfOrder" to SettingDescription(
            summary = "允许乱序绘制（allow_draw_out_of_order）",
            hint = "默认关；与 noError 同时开启易出现手穿界面等画面错乱，不要随手组合",
        ),
        "ironizedZinkNoError" to SettingDescription(
            summary = "关闭 GL 错误检查（MESA_NO_ERROR，属未定义行为）",
            hint = "默认关；排障期更不要开",
        ),
        "ironizedZinkVsync" to SettingDescription(
            summary = "Zink 垂直同步（跟随屏幕真实刷新率）",
            hint = "默认开；撕裂或延迟异常时可调",
        ),
        "ironizedZinkRelaxGlsl" to SettingDescription(
            summary = "放宽 GLSL 限制（着色器兼容性）",
            hint = "默认开；着色器编译报错可关",
        ),
        "ironizedZinkAllExtensions" to SettingDescription(
            summary = "暴露全部 GL 扩展（关闭 = 限制到 2018 年）",
            hint = "默认开；老驱动兼容问题可关",
        ),
        "ironizedZinkShaderCache" to SettingDescription(
            summary = "着色器磁盘缓存",
            hint = "默认开；缓存损坏/写盘异常时关",
        ),
        "ironizedZinkSingleFileCache" to SettingDescription(
            summary = "单文件着色器缓存",
            hint = "默认开；配合着色器缓存使用",
        ),
        "ironizedZinkLazyDescriptors" to SettingDescription(
            summary = "延迟描述符（ZINK_DESCRIPTORS=lazy，实验性）",
            hint = "默认关；明确知道用途再开",
        ),
        "ironizedZinkInlineUniforms" to SettingDescription(
            summary = "内联 uniform（ZINK_INLINE_UNIFORMS，实验性）",
            hint = "默认关",
        ),
        "ironizedZinkForceSoftware" to SettingDescription(
            summary = "强制软件渲染（LIBGL_ALWAYS_SOFTWARE，实验性）",
            hint = "极慢，仅排障时开",
        ),
        "mobileGluesGlVersion" to SettingDescription(
            summary = "MobileGlues 的目标 OpenGL 版本（写 config.json 的 customGLVersion）",
            hint = "默认 4.0；驱动不支持更高版本时往下调（GL_3_3 / GL_3_2）",
            legal = enumNames<MobileGluesGlVersion>(),
        ),
        "mobileGluesUseAngle" to SettingDescription(
            summary = "MobileGlues 是否使用 ANGLE 渲染后端（enableANGLE）",
            hint = "默认关：26.x 上 ANGLE 有深度纹理缺陷，会导致云穿透地形、水/粒子遮挡异常；个别驱动原生 GLES 有问题才开",
        ),
        "versionIsolation" to SettingDescription(
            summary = "版本隔离：每个实例独立 game 目录（存档/模组互不影响）",
            hint = "默认开；关掉会让所有实例共用存档和模组，极易冲突",
        ),
        "skipGameIntegrityCheck" to SettingDescription(
            summary = "启动时不检查游戏文件完整性",
            hint = "默认关；文件被改坏/缺文件时可临时开，长期开会掩盖损坏",
        ),
        "versionCustomInfo" to SettingDescription(
            summary = "启动参数 version_type 的自定义文本",
            hint = "一般不用改；[zl_version] 会替换成启动器版本号；空 = 用游戏默认类型",
            legal = "任意文本；支持占位符 [zl_version]",
        ),
        "javaRuntime" to SettingDescription(
            summary = "全局 Java 运行环境（运行时目录名，不是路径）",
            hint = "留空 = 由自动选择/默认环境决定；不确定就不要手填，实例可单独指定",
            legal = "运行时目录名（如 jre8 / jre17，界面「Java 管理」里的名字）；空字符串 = 不指定",
        ),
        "autoPickJavaRuntime" to SettingDescription(
            summary = "按游戏需要的 Java 大版本自动挑选运行时",
            hint = "默认开；关闭后优先用 javaRuntime 指定的环境（不可用时回退），一般不要关",
        ),
        "ramAllocation" to SettingDescription(
            summary = "给游戏 Java 堆分配的内存（-Xms/-Xmx，单位 MB）",
            hint = "8GB 设备建议 2048～3072，12GB 设备 3072～4096；太小 OutOfMemoryError，太大 GC 卡顿；实例可单独覆盖",
            legal = "256 ～ 设备可分配上限（单位 MB，界面按总内存计算）；null / 空 = 未设置（启动时自动取推荐值）",
        ),
        "jvmArgs" to SettingDescription(
            summary = "全局追加的 JVM 启动参数",
            hint = "格式错会导致游戏起不来；-Xmx 等由启动器管理，不要写；不确定就不要加",
            legal = "空格分隔的 JVM 参数，支持引号，例如 -XX:+UseSerialGC -Dfile.encoding=UTF-8；空 = 无额外参数",
        ),
        "nativeLibPlugins" to SettingDescription(
            summary = "已禁用的原生库插件包名列表",
            hint = "由插件管理界面维护；AI 不要直接改",
            legal = "插件包名列表，英文逗号分隔",
        ),
        "showLogAutomatic" to SettingDescription(
            summary = "启动游戏时自动展开日志，直到游戏开始渲染",
            hint = "排障时开",
        ),
        "logTextSize" to SettingDescription(
            summary = "游戏内日志的字体大小",
            hint = "太小看不清、太大挤占画面",
        ),
        "logBufferFlushInterval" to SettingDescription(
            summary = "日志缓冲区刷新间隔（毫秒）",
            hint = "太频繁或太久不刷新都可能影响性能",
        ),
        "gl4esMipmap" to SettingDescription(
            summary = "GL4ES 纹理 mipmap 生成级别（LIBGL_MIPMAP）",
            hint = "默认 3；0 = 关闭，纹理闪烁/模糊可调",
        ),
        "gl4esNoError" to SettingDescription(
            summary = "关闭 GL 错误检查（LIBGL_NOERROR）",
            hint = "默认开（更快）；排障时可关",
        ),
        "gl4esNoIntOverflowHack" to SettingDescription(
            summary = "避免整数溢出 hack 带来的兼容问题（LIBGL_NOINTOVLHACK）",
            hint = "默认开；老游戏异常可试关",
        ),
        "gl4esNormalize" to SettingDescription(
            summary = "自动归一化法线（LIBGL_NORMALIZE）",
            hint = "默认开；老游戏画面全黑/异常时可试关",
        ),
        "mobileGluesNoError" to SettingDescription(
            summary = "关闭 GL 错误检查（config.json enableNoError）",
            hint = "默认关",
        ),
        "mobileGluesExtTimerQuery" to SettingDescription(
            summary = "时间查询扩展（enableExtTimerQuery）",
            hint = "默认开；帧率统计异常时可关",
        ),
        "mobileGluesExtComputeShader" to SettingDescription(
            summary = "计算着色器扩展（enableExtComputeShader）",
            hint = "默认关；需要计算着色器的光影/模组再开",
        ),
        "mobileGluesExtDirectStateAccess" to SettingDescription(
            summary = "直接状态访问扩展（enableExtDirectStateAccess）",
            hint = "默认关",
        ),
        "mobileGluesMaxGlslCacheSize" to SettingDescription(
            summary = "着色器缓存上限（MiB）",
            hint = "默认 32；缓存太大占空间，太小会反复编译",
        ),
        "mobileGluesAngleDepthClearFix" to SettingDescription(
            summary = "ANGLE 深度清除修正（angleDepthClearFixMode）",
            hint = "只在用 ANGLE 后端时有意义",
        ),
        "mobileGluesFsr1" to SettingDescription(
            summary = "FSR1 超分辨率（fsr1Setting）",
            hint = "默认关；开了更锐利但吃性能，也可能画面发虚",
        ),
        "mobileGluesMultidrawOrder" to SettingDescription(
            summary = "全局 multidraw 策略顺序（写 config.json）",
            hint = "只有方块/实体绘制异常时才需要改；native 表示用驱动原生实现",
            legal = "逗号分隔的 wire 名：native / multiindirect / multibasevertex / multiarrays / indirect / basevertex / unroll / compute",
        ),
        "mobileGluesMultidrawArraysEnabled" to SettingDescription(
            summary = "是否单独覆盖 glMultiDrawArrays 的 multidraw 顺序",
            hint = "默认关；上面对应的 Order 只在开启后生效",
        ),
        "mobileGluesMultidrawArraysOrder" to SettingDescription(
            summary = "glMultiDrawArrays 单独顺序（enabled 时生效）",
            legal = "逗号分隔：multiarrays / multiindirect / unroll",
        ),
        "mobileGluesMultidrawElementsEnabled" to SettingDescription(
            summary = "是否单独覆盖 glMultiDrawElements 的 multidraw 顺序",
            hint = "默认关",
        ),
        "mobileGluesMultidrawElementsOrder" to SettingDescription(
            summary = "glMultiDrawElements 单独顺序（enabled 时生效）",
            legal = "逗号分隔：multiarrays / multiindirect / multibasevertex / indirect / unroll",
        ),
        "mobileGluesMultidrawElementsBaseVertexEnabled" to SettingDescription(
            summary = "是否单独覆盖 glMultiDrawElementsBaseVertex 的 multidraw 顺序",
            hint = "默认关",
        ),
        "mobileGluesMultidrawElementsBaseVertexOrder" to SettingDescription(
            summary = "glMultiDrawElementsBaseVertex 单独顺序（enabled 时生效）",
            legal = "逗号分隔：multibasevertex / multiindirect / indirect / basevertex / unroll / compute",
        ),
        "mobileGluesMultidrawArraysIndirectEnabled" to SettingDescription(
            summary = "是否单独覆盖 glMultiDrawArraysIndirect 的 multidraw 顺序",
            hint = "默认关",
        ),
        "mobileGluesMultidrawArraysIndirectOrder" to SettingDescription(
            summary = "glMultiDrawArraysIndirect 单独顺序（enabled 时生效）",
            legal = "逗号分隔：multiindirect / indirect",
        ),
        "mobileGluesMultidrawElementsIndirectEnabled" to SettingDescription(
            summary = "是否单独覆盖 glMultiDrawElementsIndirect 的 multidraw 顺序",
            hint = "默认关",
        ),
        "mobileGluesMultidrawElementsIndirectOrder" to SettingDescription(
            summary = "glMultiDrawElementsIndirect 单独顺序（enabled 时生效）",
            legal = "逗号分隔：multiindirect / indirect",
        ),
        "ltwNeverFlushBuffers" to SettingDescription(
            summary = "LTW：禁止显式 buffer flush（默认开）",
            hint = "只对 LTW 渲染器生效",
        ),
        "ltwCoherentDynamicStorage" to SettingDescription(
            summary = "LTW：强制动态 storage buffer 保持一致（默认开）",
            hint = "画面异常时可试关",
        ),
        "ltwHideBufferStorage" to SettingDescription(
            summary = "LTW：对游戏隐藏 buffer storage 扩展（兼容性）",
            hint = "默认关；特定模组/光影需要时开",
        ),
        "ltwNoError" to SettingDescription(
            summary = "LTW：关闭 GL 错误检查（LIBGL_NOERROR）",
            hint = "默认关",
        ),
        "ltwShaderConvCheckNan" to SettingDescription(
            summary = "LTW：着色器转换时检查 NaN",
            hint = "排障用，日常关",
        ),
        "ltwDebug" to SettingDescription(
            summary = "LTW：调试日志",
            hint = "排障用，日志会大量刷屏",
        ),
        "ltwGlErrorTrace" to SettingDescription(
            summary = "LTW：GL 错误追踪日志",
            hint = "排障用",
        ),
        "physicalMouseMode" to SettingDescription(
            summary = "实体鼠标控制（捕获鼠标指针）",
            hint = "默认开；用触摸模拟鼠标时关",
        ),
        "physicalKeyImeCode" to SettingDescription(
            summary = "按下哪个实体按键呼出输入法（Android KeyEvent 键值）",
            hint = "界面「按键绑定」里按一下就录；AI 一般不需要改",
            legal = "Android KeyEvent 键值（如 66 = 回车）；null / 空 = 未绑定",
        ),
        "hideMouse" to SettingDescription(
            summary = "隐藏虚拟鼠标指针（点击控制模式下）",
            hint = "默认关",
        ),
        "mouseSize" to SettingDescription(
            summary = "虚拟鼠标指针大小（dp）",
            hint = "默认 24",
        ),
        "arrowMouseHotspot" to SettingDescription(
            summary = "箭头鼠标的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "linkMouseHotspot" to SettingDescription(
            summary = "链接选择鼠标的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "iBeamMouseHotspot" to SettingDescription(
            summary = "文本输入鼠标的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "crossHairMouseHotspot" to SettingDescription(
            summary = "十字准星的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "resizeNSMouseHotspot" to SettingDescription(
            summary = "上下调整大小光标的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "resizeEWMouseHotspot" to SettingDescription(
            summary = "左右调整大小光标的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "resizeAllMouseHotspot" to SettingDescription(
            summary = "全方向调整大小光标的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "notAllowedMouseHotspot" to SettingDescription(
            summary = "禁止/无效操作光标的热点坐标（百分比）",
            hint = "只读：在界面「鼠标热点」里调整",
            legal = "只读坐标（xPercent / yPercent），AI 不能写",
        ),
        "cursorSensitivity" to SettingDescription(
            summary = "虚拟鼠标灵敏度（百分比）",
            hint = "100 = 默认；调大指针更跟手",
        ),
        "mouseCaptureSensitivity" to SettingDescription(
            summary = "被捕获指针的移动灵敏度（百分比）",
            hint = "100 = 默认",
        ),
        "mouseControlMode" to SettingDescription(
            summary = "虚拟鼠标控制模式",
            hint = "SLIDE = 滑动控制（触摸板式）；CLICK = 点击控制（屏幕点位）",
            legal = enumNames<MouseControlMode>(),
        ),
        "mouseLongPressDelay" to SettingDescription(
            summary = "鼠标控制长按延迟（毫秒）",
            hint = "默认 300",
        ),
        "enableMouseClick" to SettingDescription(
            summary = "开启虚拟鼠标点击操作",
            hint = "仅滑动控制模式适用；默认开",
        ),
        "gamepadControl" to SettingDescription(
            summary = "启用手柄控制",
            hint = "默认开；不玩手柄可关",
        ),
        "sdlAutoShowIme" to SettingDescription(
            summary = "SDL 下允许自动唤起输入法",
            hint = "默认开",
        ),
        "gamepadInputMode" to SettingDescription(
            summary = "手柄输入模式",
            hint = "Mapped = 映射成虚拟键鼠（老版本/无手柄支持的游戏）；SdlDirect = SDL 直通（MC 26.3+ 原生手柄）",
            legal = enumNames<GamepadInputMode>(),
        ),
        "gamepadInputModePrompted" to SettingDescription(
            summary = "是否已询问过手柄输入模式",
            hint = "内部标记，AI 不要修改",
        ),
        "gamepadDeadZoneScale" to SettingDescription(
            summary = "摇杆死区缩放（百分比）",
            hint = "默认 100；摇杆漂移调大，响应迟钝调小",
        ),
        "gamepadMappingConfig" to SettingDescription(
            summary = "手柄按键映射配置名",
            hint = "在「手柄映射」界面里新建/编辑；默认 default",
            legal = "配置名（default = 默认映射）；空 = 默认映射",
        ),
        "joystickControlMode" to SettingDescription(
            summary = "摇杆控制模式",
            hint = "LeftMovement = 左摇杆移动、右摇杆视角；RightMovement 反之",
            legal = enumNames<JoystickMode>(),
        ),
        "gamepadCursorSensitivity" to SettingDescription(
            summary = "手柄摇杆控制鼠标指针的灵敏度（百分比）",
            hint = "100 = 默认",
        ),
        "gamepadCameraSensitivity" to SettingDescription(
            summary = "手柄摇杆控制游戏视角的灵敏度（百分比）",
            hint = "100 = 默认",
        ),
        "gestureControl" to SettingDescription(
            summary = "手势控制（屏幕上滑动控制鼠标）",
            hint = "默认关",
        ),
        "gestureTapMouseAction" to SettingDescription(
            summary = "手势点击时触发的鼠标按钮",
            hint = "默认右键",
            legal = enumNames<GestureActionType>(),
        ),
        "gestureLongPressMouseAction" to SettingDescription(
            summary = "手势长按时触发的鼠标按钮",
            hint = "默认左键",
            legal = enumNames<GestureActionType>(),
        ),
        "gestureLongPressDelay" to SettingDescription(
            summary = "手势长按延迟（毫秒）",
            hint = "默认 300",
        ),
        "gyroscopeControl" to SettingDescription(
            summary = "陀螺仪控制",
            hint = "默认关",
        ),
        "gyroscopeSensitivity" to SettingDescription(
            summary = "陀螺仪灵敏度（百分比）",
            hint = "100 = 默认",
        ),
        "gyroscopeSampleRate" to SettingDescription(
            summary = "陀螺仪采样率（Hz）",
            hint = "默认 16；越高越跟手也越耗电",
        ),
        "gyroscopeSmoothing" to SettingDescription(
            summary = "陀螺仪数值平滑",
            hint = "默认开；抖动大时开，延迟敏感时关",
        ),
        "gyroscopeSmoothingWindow" to SettingDescription(
            summary = "陀螺仪平滑窗口大小（采样点数）",
            hint = "默认 4；越大越平滑也越迟钝",
        ),
        "gyroscopeInvertX" to SettingDescription(
            summary = "反转陀螺仪 X 轴",
            hint = "默认关",
        ),
        "gyroscopeInvertY" to SettingDescription(
            summary = "反转陀螺仪 Y 轴",
            hint = "默认关",
        ),
        "launcherColorTheme" to SettingDescription(
            summary = "启动器主题配色方案",
            hint = "DYNAMIC = Android 12+ 跟随壁纸取色；CUSTOM = 用自定义颜色；其它为内置主题",
            legal = enumNames<ColorThemeType>(),
        ),
        "launcherCustomColor" to SettingDescription(
            summary = "自定义主题色（ARGB 整数）",
            hint = "只在 launcherColorTheme = CUSTOM 时生效；建议用界面取色器，不要手填",
            legal = "ARGB 32 位值（可为负数），例如 -16776961 = 蓝色",
        ),
        "launcherCustomPaletteStyle" to SettingDescription(
            summary = "自定义配色的调色风格（materialkolor PaletteStyle）",
            hint = "只在 launcherColorTheme = CUSTOM 时生效",
            legal = enumNames<PaletteStyle>(),
        ),
        "launcherDarkMode" to SettingDescription(
            summary = "启动器深色主题",
            hint = "FollowSystem = 跟随系统",
            legal = enumNames<DarkMode>(),
        ),
        "launcherLanguage" to SettingDescription(
            summary = "启动器界面语言",
            hint = "FOLLOW_SYSTEM = 跟随系统；只有翻译完整的语言才会出现在设置页",
            legal = selectableLanguageNames(),
        ),
        "launcherFullScreen" to SettingDescription(
            summary = "启动器页面全屏化（忽略刘海/挖孔安全区）",
            hint = "默认开",
        ),
        "launcherHighRefreshRate" to SettingDescription(
            summary = "启动器高刷新率：向系统请求当前分辨率下最高的屏幕刷新率",
            hint = "默认开；系统省电模式或厂商刷新率策略仍可能把窗口限在 60Hz；关闭则跟随系统默认",
        ),
        "launcherFestivalEffects" to SettingDescription(
            summary = "持续型节日彩蛋效果",
            hint = "默认开；不想要彩蛋可关",
        ),
        "launcherAnimateSpeed" to SettingDescription(
            summary = "启动器动画倍速档位",
            hint = "0 = 最慢（时长为基准 1 倍），10 = 最快（约 0.25 倍）；默认 5",
        ),
        "launcherAnimateExtent" to SettingDescription(
            summary = "启动器动画幅度档位",
            hint = "0 = 最小，10 = 最大；默认 5",
        ),
        "launcherSwapAnimateType" to SettingDescription(
            summary = "启动器页面切换动画类型",
            hint = "CLOSE = 关闭切换动画",
            legal = enumNames<TransitionAnimationType>(),
        ),
        "launcherReduceMotion" to SettingDescription(
            summary = "减少动态效果（无障碍）",
            hint = "开启后页面切换动画、玻璃流动高光、骨架屏闪烁等都会关闭；默认关",
        ),
        "launcherPhotosensitivityWarning" to SettingDescription(
            summary = "已废弃：光敏性警告开关（旧配置兼容项）",
            hint = "已无代码读取，AI 不要改，也不要据此判断当前是否有闪烁效果",
        ),
        "launcherBackgroundOpacity" to SettingDescription(
            summary = "启动器背景元素不透明度（百分比）",
            hint = "默认 80；调低更透，调高更实",
        ),
        "videoBackgroundVolume" to SettingDescription(
            summary = "视频背景音量（百分比）",
            hint = "0 = 静音；只对视频背景生效",
        ),
        "backgroundBlur" to SettingDescription(
            summary = "启动器背景模糊强度",
            hint = "0 = 关闭；数值越大越模糊、越吃性能",
        ),
        "codexGlassStrength" to SettingDescription(
            summary = "玻璃材质强度（百分比）",
            hint = "默认 2；调低接近纯色，调高玻璃感更强",
        ),
        "launcherCornerRadius" to SettingDescription(
            summary = "卡片与面板圆角（dp）",
            hint = "默认 36",
        ),
        "homeButtonMaterial" to SettingDescription(
            summary = "首页按钮材质",
            hint = "Default = 实心；Transparent = 半透明（默认）；LiquidGlass = 液态玻璃（开启减少动态效果时自动降级为透明）",
            legal = enumNames<HomeButtonMaterial>(),
        ),
        "uiGeneration" to SettingDescription(
            summary = "界面世代（新版 / 旧版观感）",
            hint = "Modern = 新版（默认）；Classic = 旧版；可随时双向切换",
            legal = enumNames<UiGeneration>(),
        ),
        "liquidGlass" to SettingDescription(
            summary = "已废弃：旧的液态玻璃开关（旧配置兼容项）",
            hint = "已不参与渲染，AI 不要改",
        ),
        "launcherActionMenuSide" to SettingDescription(
            summary = "主界面操作菜单的停泊侧",
            hint = "START = 起始侧，END = 末尾侧（默认）",
            legal = enumNames<ActionMenuSide>(),
        ),
        "onboardingAccepted" to SettingDescription(
            summary = "首次启动合规流程：是否已同意全部条款",
            hint = "内部状态；改它会重新触发/跳过合规流程，AI 绝对不要改",
        ),
        "onboardingAgeConfirmed" to SettingDescription(
            summary = "首次启动合规流程：是否已确认年龄",
            hint = "内部状态，AI 不要修改",
        ),
        "onboardingIsMinor" to SettingDescription(
            summary = "是否未满 18 周岁（未成年时间锁用）",
            hint = "内部状态，默认按未满处理；AI 不要修改",
        ),
        "onboardingLegalVersion" to SettingDescription(
            summary = "已同意的条款版本",
            hint = "内部状态，AI 不要修改",
        ),
        "onboardingLocaleSignature" to SettingDescription(
            summary = "同意条款时的「系统语言|时区」签名",
            hint = "内部状态，AI 不要修改",
        ),
        "gameDirMigrationAsked" to SettingDescription(
            summary = "是否已询问过游戏目录迁移",
            hint = "内部标记，AI 不要修改",
        ),
        "hiddenHomeInstances" to SettingDescription(
            summary = "主页上被单独隐藏的实例名列表",
            hint = "只影响主页卡片显示，不影响实例本身",
            legal = "实例名列表，英文逗号分隔；空 = 不隐藏",
        ),
        "homeFeedEnabled" to SettingDescription(
            summary = "主页资讯卡片区块开关",
            hint = "关闭后主页完全不加载资讯（不联网、不读缓存）",
        ),
        "homeFeedCardOrder" to SettingDescription(
            summary = "已添加资讯卡片的顺序（卡片 id 列表）",
            hint = "空列表 = 全部预设卡片按默认顺序展示；写它会变成「手动配置」",
            legal = "卡片 id 列表，英文逗号分隔",
        ),
        "homeFeedHiddenCards" to SettingDescription(
            summary = "资讯卡片里被隐藏的 id 列表",
            hint = "隐藏不等于删除，可随时恢复",
            legal = "卡片 id 列表，英文逗号分隔",
        ),
        "homeFeedCardsInitialized" to SettingDescription(
            summary = "资讯卡片是否已被手动配置过",
            hint = "内部标记；改它会影响预设卡片的去留逻辑，AI 不要改",
        ),
        "homeCustomCards" to SettingDescription(
            summary = "用户导入的自定义资讯卡片（JSON 数组）",
            hint = "由「设置 → 基础设置 → 主页 → 管理资讯卡片」里的从本地导入 / 链接导入写入；手改会破坏卡片数据，AI 不要改",
        ),
        "homePageType" to SettingDescription(
            summary = "启动器主页类型",
            hint = "Cards = 卡片主页（默认）；Blank = 空白",
            legal = enumNames<HomePageType>(),
        ),
        "newMainInterface" to SettingDescription(
            summary = "新版主界面：右侧启动区显示人物模型、账号卡与版本行",
            hint = "true = 新版启动卡片；false = 旧版启动区。只换启动区外观，不影响账号、版本与启动方式。新用户首次默认开、老用户升级默认关，之后以用户选择为准",
        ),
        "playerModelAnimation" to SettingDescription(
            summary = "主界面人物模型动画（长按人物模型在面板里选）",
            hint = "NewIdle = 新版待机（默认）；None = 静止；其余为行走/奔跑/飞行/挥手/潜行/受击/游泳/举手奔跑/举手跳跃/FriendWine（「邦友的酒」：坐姿抖动+自转+果冻压扁，与 FCL 的 spin_jump 一致，无单独坐姿/旋转跳条目）/IdleVariants（待机随机变体）/HiddenDance（隐藏动画，连续播满 1 分钟「邦友的酒」解锁后才在面板显示）。开启「减少动态效果」时模型强制静止，此项不生效",
            legal = enumNames<PlayerModelAnimation>(),
        ),
        "playerModelOuterLayer" to SettingDescription(
            summary = "主界面人物模型皮肤外层（第二层）开关",
            hint = "true = 显示外层（默认）；false = 只显示内层皮肤，帽子/外套等第二层不显示",
        ),
        "playerModelShowCape" to SettingDescription(
            summary = "主界面人物模型披风开关",
            hint = "true = 显示当前账号披风（默认，有披风文件时）；false = 不显示披风",
        ),
        "playerModelAutoRotate" to SettingDescription(
            summary = "主界面人物模型自动旋转开关",
            hint = "默认关；开启后模型缓慢自转，拖动旋转与双击回正照常可用。开启「减少动态效果」时不自转",
        ),
        "playerModelRotateSpeed" to SettingDescription(
            summary = "主界面人物模型自转速度（十分之一倍）",
            hint = "范围 5~30，默认 12（1.2 倍）；只在自动旋转开启时有可见效果",
        ),
        "playerModelAnimationSpeed" to SettingDescription(
            summary = "主界面人物模型动画速度（百分比）",
            hint = "范围 50~200，默认 100（原速）；动画选「静止」时无可见效果",
        ),
        "playerModelTapSquash" to SettingDescription(
            summary = "点按主界面人物模型时压扁回弹（好玩项）",
            hint = "默认开；短按模型会压扁一下再弹回来，拖动旋转与双击回正不受影响",
        ),
        "playerModelSound" to SettingDescription(
            summary = "主界面人物模型音效开关（点击/压扁/动画配套音效）",
            hint = "默认开；关掉后点按与动画都不出声。音效为自制合成，无音频素材",
        ),
        "playerModelHiddenUnlocked" to SettingDescription(
            summary = "隐藏动画「星光舞」是否已解锁（彩蛋标记）",
            hint = "「邦友的酒」在主界面连续播放满 1 分钟自动解锁；解锁后长按人物模型的面板里多一个隐藏动画条目。AI 不要改",
        ),
        "homeCardSize" to SettingDescription(
            summary = "卡片式主页的卡片大小（百分比）",
            hint = "100 = 原样；调小一屏放更多实例，调大更易点击",
        ),
        "lastIgnoredVersion" to SettingDescription(
            summary = "旧更新链路忽略的版本号（整数）",
            hint = "遗留配置项，AI 不要修改",
        ),
        "lastIgnoredVersionName" to SettingDescription(
            summary = "已忽略的更新版本名（如 28.5.1）",
            hint = "由更新检查流程写入，AI 一般不要改",
            legal = "版本名字符串；空 = 没有忽略版本",
        ),
        "launcherLogRetentionDays" to SettingDescription(
            summary = "启动器日志保留天数",
            hint = "默认 7；保留越久越占空间",
        ),
        "gameDownloadSource" to SettingDescription(
            summary = "游戏内容（版本清单、资源文件）的镜像源",
            hint = "AUTO = 按网络环境判定并自动换源（默认）；国内下载慢/失败可试 MIRROR_FIRST；官方校验要求严格时用 OFFICIAL_FIRST",
            legal = enumNames<MirrorSourceType>(),
        ),
        "assetPlatformSource" to SettingDescription(
            summary = "资源平台（Modrinth / CurseForge）的镜像源",
            hint = "AUTO = 自动（默认）；国内访问慢/失败可试 MIRROR_FIRST；平台账号/鉴权相关问题时用 OFFICIAL_FIRST",
            legal = enumNames<MirrorSourceType>(),
        ),
        "downloadConnections" to SettingDescription(
            summary = "同一个文件最多同时用几条连接下载",
            hint = "越大单文件越快，但对下载源和流量压力也越大",
        ),
        "downloadConnectTimeout" to SettingDescription(
            summary = "连接超时（秒）",
            hint = "网络很差时可适当调大",
        ),
        "downloadReadTimeout" to SettingDescription(
            summary = "读超时（秒）：多久收不到数据就判定连接卡死并换源",
            hint = "弱网可调大",
        ),
        "downloadRetryCount" to SettingDescription(
            summary = "下载失败后自动重试次数",
            hint = "0 = 不自动重试",
        ),
        "customVersionManifestUrl" to SettingDescription(
            summary = "自定义 Minecraft 版本清单地址",
            hint = "留空 = Mojang 官方；自建镜像/代理才填，格式不对会被忽略并回退官方",
            legal = "完整 http(s) 网址（指向 version_manifest_v2.json 所在地址）；空字符串 = 官方",
        ),
        "customModrinthApiUrl" to SettingDescription(
            summary = "自定义 Modrinth API 地址",
            hint = "留空 = 官方 api.modrinth.com；自建镜像才填",
            legal = "完整 http(s) 网址，如 https://api.modrinth.com/v2；空字符串 = 官方",
        ),
        "customCurseForgeApiUrl" to SettingDescription(
            summary = "自定义 CurseForge API 地址",
            hint = "留空 = 官方 api.curseforge.com（内置 Key）；自建镜像才填",
            legal = "完整 http(s) 网址，如 https://api.curseforge.com/v1；空字符串 = 官方",
        ),
        "customMcimMirrorUrl" to SettingDescription(
            summary = "自定义 MCIM 镜像站根地址（CurseForge / Modrinth 加速）",
            hint = "留空 = 官方 mod.mcimirror.top；自建镜像才填",
            legal = "完整 http(s) 网址，如 https://mod.mcimirror.top；空字符串 = 官方",
        ),
        "controlLayout" to SettingDescription(
            summary = "全局默认控制布局文件名",
            hint = "文件不存在会自动回退到生存均衡预设或可用布局；实例可单独指定",
            legal = "布局文件名（含 .json，如 zynova_survival_balanced.json）；空 = 使用默认布局",
        ),
        "builtinControlPresetsSeededVersion" to SettingDescription(
            summary = "内置按键布局预设播种版本号",
            hint = "启动器自动维护；老用户靠它只补一次内置预设，一般不用管",
            legal = "整数版本号；0 = 从未播种",
        ),
        "currentAccount" to SettingDescription(
            summary = "当前选中的账号（账号唯一 UUID）",
            hint = "由账号界面维护；手改可能导致变成未登录状态",
            legal = "账号 uniqueUUID；空 = 未选择",
        ),
        "currentGamePathId" to SettingDescription(
            summary = "当前选中的游戏目录 id",
            hint = "在「游戏目录」界面切换；default = 默认公共目录",
            legal = "游戏目录 id（default 或数据库里已有的目录 id）",
        ),
        "launcherTaskMenuExpanded" to SettingDescription(
            summary = "任务菜单（顶部细进度条点开的面板）是否展开",
            hint = "界面状态，一般不用管",
        ),
        "showFPS" to SettingDescription(
            summary = "游戏菜单悬浮窗上显示帧率",
            hint = "默认开",
        ),
        "showMemory" to SettingDescription(
            summary = "游戏菜单悬浮窗上显示内存占用",
            hint = "默认开",
        ),
        "showMenuBall" to SettingDescription(
            summary = "在游戏画面上显示菜单悬浮窗",
            hint = "默认开；关掉后进游戏没有悬浮菜单入口",
        ),
        "menuBallPos" to SettingDescription(
            summary = "游戏菜单悬浮窗位置坐标",
            hint = "只读：在游戏里拖动悬浮窗调整",
            legal = "只读坐标（Offset），AI 不能写",
        ),
        "menuBallOpacity" to SettingDescription(
            summary = "游戏菜单悬浮窗不透明度（百分比）",
            hint = "默认 100；调低更透",
        ),
        "hotbarRule" to SettingDescription(
            summary = "快捷栏判定箱的计算规则",
            hint = "Auto = 自动计算（部分情况不准）；Custom = 用 hotbarWidth / hotbarHeight 自定义",
            legal = enumNames<HotbarRule>(),
        ),
        "hotbarWidth" to SettingDescription(
            summary = "快捷栏宽度（千分比，0～1000）",
            hint = "仅 hotbarRule = Custom 时生效；500 = 50% 屏宽",
        ),
        "hotbarHeight" to SettingDescription(
            summary = "快捷栏高度（千分比，0～1000）",
            hint = "仅 hotbarRule = Custom 时生效；100 = 10% 屏高",
        ),
        "hotbarDoubleClick" to SettingDescription(
            summary = "快捷栏双击与副手交换物品",
            hint = "默认开",
        ),
        "hotbarLongClick" to SettingDescription(
            summary = "快捷栏长按丢弃所选物品",
            hint = "默认开",
        ),
        "hotbarLongClickDelay" to SettingDescription(
            summary = "快捷栏长按触发延迟（毫秒）",
            hint = "默认 300",
        ),
        "controlsOpacity" to SettingDescription(
            summary = "游戏内控制布局整体不透明度（百分比）",
            hint = "100 = 不透明；调低让按键更透明",
        ),
        "editorEnableWidgetSnap" to SettingDescription(
            summary = "控制布局编辑器：开启控件吸附",
            hint = "默认开",
        ),
        "editorSnapInAllLayers" to SettingDescription(
            summary = "控制布局编辑器：在所有控件层范围内吸附",
            hint = "默认关；开了更容易对齐其它层控件",
        ),
        "editorWidgetSnapMode" to SettingDescription(
            summary = "控制布局编辑器：控件吸附模式",
            hint = "FullScreen = 全屏查找；Local = 小范围查找",
            legal = enumNames<SnapMode>(),
        ),
        "enableTerracotta" to SettingDescription(
            summary = "是否启用陶瓦联机",
            hint = "联机入口开关；默认关",
        ),
        "multiplayerMode" to SettingDescription(
            summary = "联机页上次停留的模式",
            hint = "只用于记住上次页面，不决定联机方式本身",
            legal = enumNames<MultiplayerMode>(),
        ),
        "enableTerracottaNodes" to SettingDescription(
            summary = "陶瓦联机是否使用自定义 EasyTier 节点",
            hint = "开了还要填 terracottaNodes，否则用官方节点",
        ),
        "terracottaNodes" to SettingDescription(
            summary = "陶瓦联机自定义 EasyTier 节点地址",
            hint = "只有自建节点才需要填；填错会导致联机失败",
            legal = "节点 URI，如 tcp://host:port；空字符串 = 用官方节点",
        ),
        "terracottaNoticeVer" to SettingDescription(
            summary = "陶瓦联机公告版本号",
            hint = "内部标记，AI 不要修改",
        ),
        "frpToken" to SettingDescription(
            summary = "樱花内网穿透访问密钥（保存的是加密后的密文）",
            hint = "敏感：AI 不能读写，请在联机页登录/填写",
            legal = "加密密文（不可读）；AI 不可读写",
        ),
        "lastUpgradeCheck" to SettingDescription(
            summary = "上次检查更新的时间戳（毫秒）",
            hint = "内部状态，AI 不要修改",
        ),
        "finishedGame" to SettingDescription(
            summary = "玩家结束运行游戏的次数（统计）",
            hint = "内部计数，AI 不要修改",
        ),
        "showSponsorship" to SettingDescription(
            summary = "是否在特定运行次数时显示赞助支持弹窗",
            hint = "默认开",
        ),
        "modApiLockEnabled" to SettingDescription(
            summary = "模组前置 API 锁死：安装 Fabric 等时自动补齐前置且不可手动删/禁",
            hint = "默认开；关闭后 Fabric API 变成普通模组（需手动装、可删可禁），一般不要关",
        ),
        "searchModPlatform" to SettingDescription(
            summary = "搜索模组的默认平台",
            hint = "只是初始筛选，用户可随时切换",
            legal = enumNames<SearchPlatform>(),
        ),
        "searchModpackPlatform" to SettingDescription(
            summary = "搜索整合包的默认平台",
            hint = "只是初始筛选，用户可随时切换",
            legal = enumNames<SearchPlatform>(),
        ),
        "searchResourcePackPlatform" to SettingDescription(
            summary = "搜索资源包的默认平台",
            hint = "只是初始筛选，用户可随时切换",
            legal = enumNames<SearchPlatform>(),
        ),
        "searchShadersPlatform" to SettingDescription(
            summary = "搜索光影的默认平台",
            hint = "只是初始筛选，用户可随时切换",
            legal = enumNames<SearchPlatform>(),
        ),
    )

    /** 读取单个设置项的说明 */
    fun get(key: String): SettingDescription? = descriptions[key]

    /** 说明表条目数（用于自检 / 日志） */
    fun size(): Int = descriptions.size

    /** 说明表覆盖的键 */
    fun keys(): Set<String> = descriptions.keys

    /**
     * 生成「类型 + 合法取值/范围」，例如：
     * - `枚举：SLIDE / CLICK`
     * - `整数：25 ~ 300`
     * - `文本：完整 http(s) 网址；空字符串 = 官方`
     */
    fun typeAndLegal(unit: AbstractSettingUnit<*>): String {
        val custom = descriptions[unit.key]?.legal.orEmpty()
        if (custom.isNotEmpty()) return typeName(unit) + "：" + custom
        return when (unit) {
            is BooleanSettingUnit -> "布尔：true / false"
            is IntSettingUnit -> "整数：" + rangeText(unit.valueRange.first, unit.valueRange.last)
            is NullableIntSettingUnit ->
                "整数：" + rangeText(unit.valueRange.first, unit.valueRange.last) + "；null = 未设置"
            is LongSettingUnit -> "整数：" + rangeText(unit.valueRange.first, unit.valueRange.last)
            is FloatSettingUnit -> "小数：" + unit.valueRange.start + " ~ " + unit.valueRange.endInclusive
            is EnumSettingUnit<*> -> "枚举：" + enumNames(unit)
            is StringSettingUnit -> "文本：任意文本"
            is StringListSettingUnit -> "字符串列表：英文逗号分隔，例如 a,b"
            is ParcelableSettingUnit<*> -> "对象数据：只读（AI 不能修改，请在启动器界面里调整）"
            is OffsetSettingUnit -> "坐标：只读（AI 不能修改，请在启动器界面里调整）"
            else -> "未知类型"
        }
    }

    /**
     * `list_settings` 用的紧凑取值说明（别刷屏）。
     *
     * 返回空串表示不必重复展示：布尔值本身已经是 true/false、普通文本也没范围限制。
     */
    fun compactLegal(unit: AbstractSettingUnit<*>): String {
        val custom = descriptions[unit.key]?.legal.orEmpty()
        if (custom.isNotEmpty()) return custom
        return when (unit) {
            is IntSettingUnit -> rangeText(unit.valueRange.first, unit.valueRange.last)
            is NullableIntSettingUnit -> rangeText(unit.valueRange.first, unit.valueRange.last)
            is LongSettingUnit -> rangeText(unit.valueRange.first, unit.valueRange.last)
            is EnumSettingUnit<*> -> enumNames(unit)
            is StringListSettingUnit -> "英文逗号分隔"
            is ParcelableSettingUnit<*>, is OffsetSettingUnit -> "只读（AI 不能改）"
            else -> ""
        }
    }

    /** 设置单元的类型名（中文，给 AI 看） */
    fun typeName(unit: AbstractSettingUnit<*>): String = when (unit) {
        is BooleanSettingUnit -> "布尔"
        is IntSettingUnit, is NullableIntSettingUnit -> "整数"
        is LongSettingUnit -> "整数"
        is FloatSettingUnit -> "小数"
        is EnumSettingUnit<*> -> "枚举"
        is StringSettingUnit -> "文本"
        is StringListSettingUnit -> "字符串列表"
        is ParcelableSettingUnit<*>, is OffsetSettingUnit -> "对象"
        else -> "未知"
    }

    /** 整数范围的紧凑写法（全区间就写「任意整数」） */
    private fun rangeText(min: Int, max: Int): String =
        if (min == Int.MIN_VALUE && max == Int.MAX_VALUE) "任意整数" else "$min ~ $max"

    private fun rangeText(min: Long, max: Long): String =
        if (min == Long.MIN_VALUE && max == Long.MAX_VALUE) "任意整数" else "$min ~ $max"

    /** 枚举的全部可选值（按声明顺序） */
    inline fun <reified E : Enum<E>> enumNames(): String =
        enumValues<E>().joinToString(" / ") { it.name }

    /** 把枚举设置的当前值展开成「全部可选值」；拿不到时返回空串 */
    @Suppress("UNCHECKED_CAST")
    private fun enumNames(unit: EnumSettingUnit<*>): String {
        val value = unit.getValue()
        val className = (value as Enum<*>).name
        // 实际可选项由设置说明表提供（构造时已用 enumNames<Enum>() 生成），
        // 这里只负责给漏填 legal 的枚举兜个底，避免输出空字符串。
        return descriptions[unit.key]?.legal.orEmpty().ifEmpty { "（枚举：$className 等）" }
    }

    /**
     * 界面实际可选的启动器语言（未完成翻译的语言不在设置页展示，见 [AppLanguage.selectable]）。
     *
     * 由 [descriptions] 里 `launcherLanguage` 的 `legal` 引用，跟着枚举自动更新。
     */
    private fun selectableLanguageNames(): String =
        AppLanguage.entries.filter { it.selectable }.joinToString(" / ") { it.name }
}
