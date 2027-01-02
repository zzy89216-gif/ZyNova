# Third-Party Notices / 第三方组件声明

本文件列出 ZyNova Launcher（以下简称「本项目」）分发时随附的第三方代码与二进制，
以及各自的许可证与版权归属。

**每个组件都以其上游仓库中的实际 LICENSE 为准。本项目不把它们合并成同一个许可证，
也不改变任何上游声明。**

一句话结论：

- **本项目自身：GPL-3.0（附加条款见 LICENSE）**（见仓库根目录 `LICENSE`）
- **上游项目 Zalith Launcher 2（ZalithLauncher2）：GPL-3.0**，Copyright (C) MovTery and contributors；ZyNova 是其非官方修改版（见第 1.1 节）
- **内置渲染器**：MobileGlues = **LGPL-2.1**、Ironized Zink = **GPL-3.0**、GL4ES / Krypton Wrapper = **MIT**、LTW-Turbo / MobileGL = **LGPL-3.0**；内置 Vulkan 驱动 Turnip / PanVK 以 Mesa **MIT** 为主，PurpleVK 底层 Mesa 以 MIT 为主、上游仓库未声明许可证（见 2.8）
- **Ironized Zink 承载的渲染引擎**：Mesa（其中的 **Zink** 驱动与 **Kopper** 窗口系统层）——
  主 Mesa / Gallium 代码为 **MIT**，GLX 客户端代码为 **SGI Free Software License B**，
  GL / GLX 头文件为 **Khronos**
- **内网穿透客户端**：frp / frpc（樱花定制构建）= **Apache-2.0**
- **Simple Voice Chat 安卓原生库（ZyNova 自编，实验性）**：libopus / RNNoise / SpeexDSP = **BSD-3-Clause**、LAME = **LGPL-2.0-or-later**、minimp3 = **CC0-1.0**，JNI 桥为 ZyNova 原创（GPL-3.0 + 第七条附加条款）；Simple Voice Chat 本体无许可证文件、保留所有权利，ZyNova 未复制其代码与原生库、仅接口兼容（见 4.1 节）
- **陶瓦联机 Terracotta（含 `libterracotta.so`）= AGPL-3.0** ⚠️
  AGPL-3.0 比 GPL-3.0 更严格：**重新分发时（含修改版）需要按 AGPL-3.0 §13 提供完整对应源码**，
  即使只通过网络提供服务也一样。完整文本见 `modules/Terracotta/src/main/res/raw/terracotta_license.txt`，
  也可在应用内「设置 → 关于 → 开源许可 → Terracotta」里查看。

---

## 1. 本项目自身

| 项目 | 许可证 | 版权 |
|---|---|---|
| ZyNova Launcher | GPL-3.0 + 第七条附加条款（见仓库根目录 `LICENSE`） | 见 `LICENSE` 与各源文件头部 |

本项目代码遵循 **GPL-3.0（附加条款见 LICENSE）** 开源协议，全文见仓库根目录 `LICENSE`（含 GPL-3.0 全文）。

**附加条款**（依据 [GPLv3 第七条](https://www.gnu.org/licenses/gpl-3.0.html#section7)）：

1. **免责（§7(a)）**：软件按「现状」提供，无任何担保；使用风险自负，包括账号、存档与设备问题。
2. **保声明（§7(b)）**：再分发须保留版权声明、许可证文本与归属标注，不得移除或遮挡；应用内「关于 / 开源与合规」页法律声明须保留，原作者归属行不得删除。
3. **改版标注（§7(c)）**：修改版名称不得包含 “zynovalauncher” 或 “ZNL” 及相近混淆名称；须在启动页或主界面明显标注“是zynova非官方修改版”；不得冒充官方版本、不得接入官方更新源，须更换包名与更新地址。
4. **名称宣传限制（§7(d)）**：未经许可，不得用作者名义或 ZyNova 名称为修改版背书、宣传或暗示官方合作。
5. **商标保留（§7(e)）**：“ZyNova”“zynovalauncher”“ZNL” 名称与图标标志权利保留，不授予商标权；修改版须更换图标，不得沿用官方图标。见 TRADEMARK.md（仓库根目录）——注意存在多个不同领域的同名 “ZyNova” 产品/公司，本项目与它们无任何关联，不声称全球独占。
6. **赔偿（§7(f)）**：分发者若额外承诺担保或责任，须自行承担并赔偿原作者。

附加条款仅适用于本项目原创材料；上游 ZalithLauncher2 与第三方组件按各自原许可证。



**引用开源项目**：本项目的 LICENSE 中保留了上游项目的署名信息，未做删除或替换。项目由 Zalith Launcher 2 / Fold Craft Launcher / PojavLauncher 一脉演化而来，上游作者与贡献者的版权声明保留在各源文件头部与本声明中（`LICENSE` 只载 ZalithLauncher2 署名）；源自上游的部分仍可从其原始来源按 GPL-3.0 获得。

### 1.1 上游项目：Zalith Launcher 2（ZalithLauncher2）

| | |
|---|---|
| 项目 | Zalith Launcher 2（ZalithLauncher2） |
| 版权 | Copyright (C) MovTery and contributors |
| 上游仓库 | https://github.com/ZalithLauncher/ZalithLauncher2 |
| 上游许可证 | **GNU GPL-3.0**（上游部分按此分发，版权声明保留在各源文件头部） |
| ZyNova 修改部分 | **GPL-3.0 + GPLv3 第七条附加条款**（见仓库根目录 `LICENSE` 与 `NOTICE`；附加条款仅适用于 ZyNova 原创与修改材料，不改变上游部分的 GPL-3.0） |
| 关系标注 | ZyNova 是 Zalith Launcher 2 的**非官方修改版**，与上游官方无关，未获得其背书；不使用 Zalith Launcher 2 / ZalithLauncher2 名称作为应用名，不接入上游官方更新源 |

主界面「新版主界面」右侧大人物模型（裸站完整显示）+ 账号卡 + 版本卡
与版本卡右侧圆形启动按钮的布局参考上游 Zalith Launcher 2 的
右侧启动区；人物模型使用 ZyNova 现有的皮肤预览实现（skinview3d
WebView，与插件主页 `skin_preview` 同一组件），**未引入**上游的
PetLib。旧版启动区保持原样，可在设置中切换。

### 1.2 Fold Craft Launcher（FCL）

| | |
|---|---|
| 项目 | Fold Craft Launcher（FCL） |
| 上游仓库 | https://github.com/FCL-Team/FoldCraftLauncher |
| 上游许可证 | **GNU GPL-3.0**（完整文本见应用内「设置 → 关于 → 致谢 → Fold Craft Launcher」旁的许可证入口，即 `modules/ZalithLauncher/src/main/res/raw/fcl_license.txt`） |
| 关系标注 | ZyNova 与 Fold Craft Launcher 团队无隶属关系，未获得其背书 |

主界面「长按人物模型弹出设置面板」（动画选择、皮肤外层开关、
选择持久化）与人物模型动画的参数参考 FCL 主界面皮肤模型
（GPL-3.0）：包括「邦友的酒」（FCL 的 spin_jump，坐姿抖动 +
匀速自转 + 果冻压扁同一动画）与点击弹跳的公开行为参数。
ZyNova 改为长按触发，面板按 ZyNova 自己的 UI 重写，动画按
skinview3d 关节模型借鉴重写，**未复制 FCL 的代码或界面**。
本项目其它源自 FCL 的部分（如有）按 GPL-3.0 分发，版权声明
保留在各源文件头部。在此感谢 FCL 团队。

---

### 1.3 HMCL（Hello Minecraft! Launcher）

| | |
|---|---|
| 项目 | HMCL（Hello Minecraft! Launcher） |
| 上游仓库 | https://github.com/HMCL-dev/HMCL |
| 版权 | Copyright (C) huangyuhui and contributors（见各源文件头部） |
| 上游许可证 | **GNU GPL-3.0**（文本见 `modules/ZalithLauncher/src/main/res/raw/hmcl_license.txt`，应用内「设置 → 关于 → 致谢 → HMCL」可打开） |
| 关系标注 | ZyNova 与 HMCL 团队无隶属关系，未获得其背书 |

随附的 HMCL 源码文件（原样保留版权头）：
`org/jackhuang/hmcl/util/{DigestUtils,Hex,ToStringBuilder}.java`、
`org/jackhuang/hmcl/util/versioning/{GameVersionNumber,VersionNumber,VersionRange}.java`；
另有 `ModTranslations.kt` 带 HMCL 版权头。在此感谢 HMCL 团队。

### 1.4 PojavLauncher

| | |
|---|---|
| 项目 | PojavLauncher |
| 上游仓库 | https://github.com/PojavLauncherTeam/PojavLauncher |
| 关系标注 | ZyNova 与 PojavLauncher 团队无隶属关系，未获得其背书 |

ZyNova 的启动后端源自 PojavLauncher 一脉：随附 `libpojavexec.so`
（`NativeLibraryLoader` 加载），以及标注 Modified/From
PojavLauncher 的输入与渲染文件（如 `CharacterSenderStrategy`、
`CriticalNativeTest`、`EfficientAndroidLWJGLKeycode`、
`PojavRendererInit`），各文件版权头原样保留；应用内致谢条目的
许可证入口为 LGPL-3.0 文本。在此感谢 PojavLauncher 团队。

### 1.5 PCL / PCL-CE / PCL-FE（参考与协议互通）

| | |
|---|---|
| 项目 | Plain Craft Launcher 2（PCL2）、PCL-CE、PCL-FE |
| 关系标注 | ZyNova 与 PCL 各团队无隶属关系，未获得其背书 |

关于页致谢 PCL2（参考其部分实现）；联机功能与 PCL-CE 公共
EasyTier 节点接口、PCL-FE 的 Scaffolding 房间码格式
（TcFormat）互通，相关代码为 ZyNova 按公开协议/格式自行实现，
来源在 `PclNodeList.kt`、`RoomCode.kt`、`PclLinkSection.kt`
注释中标注。在此感谢 PCL 各团队。

---

## 2. 内置渲染器

### 2.1 MobileGlues

| | |
|---|---|
| 上游 | https://github.com/MobileGL-Dev/MobileGlues |
| 发行版 | https://github.com/MobileGL-Dev/MobileGlues-release |
| 版本 | 2.0.1.1 + ZyNova 缓冲对齐修复补丁（源码基线与上游 ZalithLauncher2 提交 `27b6819` 内置构建一致） |
| 许可证 | **GNU LGPL-2.1**（含上游版权头 `Copyright (c) 2025-2026 MobileGL-Dev`）——完整文本见 `modules/ZalithLauncher/src/main/res/raw/mobileglues_license.txt` |
| 随附形式 | 预编译共享库 `libmobileglues.so`（arm64-v8a / armeabi-v7a / x86 / x86_64），由 ZyNova 以 Android NDK r27 从上游源码加一处补丁构建 |
| 二进制来源 | ZyNova 自行构建：MobileGlues 上游源码 `e341beb` + `meta/patches/mobileglues-buffer-alignment.patch` |

**对应源码（LGPL-2.1 §6 要求）**：所分发的 `libmobileglues.so` 由本项目构建，
在上游源码之上叠加一处补丁（缓冲对齐查询不返回 0，防 Minecraft 26.3+ 除零崩溃），
补丁全文见 `meta/patches/mobileglues-buffer-alignment.patch`。对应源码为：

- 核心库：https://github.com/MobileGL-Dev/MobileGlues
- 对应提交：`e341beb`（MobileGL-Dev/MobileGlues 上游 HEAD，与 2.0.1.1 构建基线一致）
- ZyNova 修改：仅上述缓冲对齐补丁一处；该修复未经真机验证，MobileGlues × Minecraft ≥ 26.3 禁用规则保留不变

该库以独立动态库形式随 APK 分发（`lib/<abi>/libmobileglues.so`），
具备相应能力的用户可将其替换为自己编译的同名库，从而实现 LGPL 意义上的重新链接。
获取上述源码后，使用 Android NDK + CMake 构建 `MobileGlues-cpp` 即可得到同名库。

### 2.2 GL4ES

| | |
|---|---|
| 上游 | https://github.com/PojavLauncherTeam/gl4es_extra_extra |
| 版权 | Copyright © 2016-2018 Sebastien Chevalier；Copyright © 2013-2016 Ryan Hileman |
| 许可证 | **MIT** — 文本见 `modules/ZalithLauncher/src/main/res/raw/gl4es_license.txt` |
| 随附形式 | 未经修改的预编译共享库 `libgl4es_114.so`（四个 ABI） |

### 2.3 LTW-Turbo（实验性）

| | |
|---|---|
| 上游 | https://github.com/gaowan-u/LTW-Turbo |
| 作者 / 维护者 | MathCode（gaowan-u） |
| 版本 | v1.0.3-preview.1（commit `8df9045`，`fix/render-and-minor-bugs` 分支） |
| 许可证 | **GNU LGPL-3.0** — 完整文本见 `modules/ZalithLauncher/src/main/res/raw/ltw_turbo_license.txt` |
| 随附声明 | `modules/ZalithLauncher/src/main/assets/licenses/ltw-turbo-CREDITS.md` |
| 随附形式 | 未经修改的预编译共享库 `libltw_turbo.so`（**仅 arm64-v8a**），取自上游 release 资产 `LTW.Turbo.v1.0.3-preview.1.apk` |

LTW-Turbo 是 LTW（Large Thin Wrapper）的维护分支：一个把桌面 OpenGL 实时翻译到
宿主 OpenGL ES 的兼容层，包含固定管线模拟与 GLSL 转换。原 LTW 团队为
artDev、SerpentSpirale、CADIndie；LTW-Turbo 由 MathCode 等维护。

**对应源码（LGPL-3.0 §4/§6 要求）**：本项目未修改 `libltw_turbo.so`；
对应源码即上述 GitHub 仓库的 `v1.0.3-preview.1` 对应提交。该库以独立动态库形式
随 APK 分发，用户可替换为自己编译的同名库。

### 2.4 Ironized Zink（内置）

| | |
|---|---|
| 上游 | https://github.com/GoyDevv/IronizedZink |
| 作者 | GoyDevv |
| 版本 | 1.1.0（commit `88f7c2028defe513fd05f591e42a2253e842e4fe`） |
| 许可证 | **GNU GPL-3.0** — 完整文本见 `modules/ZalithLauncher/src/main/res/raw/ironized_zink_license.txt` |
| 随附声明 | `modules/ZalithLauncher/src/main/assets/licenses/ironized-zink-CREDITS.md`（上游 `CREDITS.md` 原文，未改动） |
| 随附形式 | 配置 / 预设代码移植进启动器（`game/renderer/ironizedzink/`），渲染引擎二进制由 `modules/ZalithLauncher/libs/kopper-zink-release.aar` 提供 |

Ironized Zink 自身是一个「打包 + 配置」项目，把 Mesa 的 Zink Gallium 驱动与
Kopper 窗口系统层包装成一个渲染器；上游许可证全文与署名文件随 APK 一同分发。
本项目只把它的配置模型（环境变量 / 四个官方预设）接入启动器设置，
**未修改**上述二进制。

### 2.5 Ironized Zink 承载的渲染引擎：Mesa（含 Zink / Kopper）

| | |
|---|---|
| 项目 | Mesa 3-D Graphics Library — https://mesa3d.org / https://gitlab.freedesktop.org/mesa/mesa |
| 版权 | Copyright © 1999-2007 Brian Paul and the Mesa contributors，以及各组件各自作者 |
| 组件许可证 | **主 Mesa 代码 / Gallium 代码：MIT**；**GLX 客户端代码：SGI Free Software License B**；**扩展头文件（`include/GL/glext.h`、`include/GL/glxext.h`）：Khronos**；C11 线程模拟：Boost（宽松许可） |
| 随附形式 | 未经修改的预编译共享库：`libEGL_mesa.so`、`libglxshim.so`、`libglapi.so`、`libzink_dri.so`、`libcutils.so`（Mesa 23.0.4，四个 ABI，由 `libs/kopper-zink-release.aar` 打包） |
| 完整文本 | 仓库内：`modules/ZalithLauncher/src/main/res/raw/mesa_licenses.txt`（随 APK 分发）；<br>APK 内另有一份由 `libs/kopper-zink-release.aar` 提供的 `assets/licenses/mesa-licenses.rst`（该文件只存在于 AAR 与成品 APK 中，**不在仓库工作树里**） |

> 依 Mesa 项目的要求：本软件不得被称作 “MesaGL”，它是 *Mesa* 或
> *The Mesa 3-D Graphics Library*。

这些 Android 预编译二进制来自 **AngelAuraMC 的 `mesa_zink_kopper` 构建**，
其来源与版权说明见上游 Ironized Zink 的 `CREDITS.md`（已随 APK 分发）。
本项目对这些二进制**未做任何修改**。

同一 Mesa 代码库产出的 **Turnip**（`libvulkan_freedreno.so`，Mesa 的 Freedreno Vulkan
驱动）同样以 MIT 许可随本项目分发，用于 Vulkan 驱动选择。


### 2.6 Krypton Wrapper

| | |
|---|---|
| 上游 | https://github.com/BZLZHH/NG-GL4ES |
| 版本 | 0.4.5（tag `R0.4.5`） |
| 许可证 | **MIT** |
| 随附形式 | 未经修改的预编译共享库 `libng_gl4es.so`（**仅 arm64-v8a**），取自 Krypton Wrapper 0.4.5 官方插件包 |

### 2.7 MobileGL（实验性）

| | |
|---|---|
| 上游 | https://github.com/MobileGL-Dev/MobileGL ；社区打包 https://github.com/tfgh6/MobileGL-Android-Plugin |
| 版本 | 社区打包 v26.0.28（MobileGL 核心 26.12-dev） |
| 许可证 | **GNU LGPL-3.0** |
| 随附形式 | 未经修改的预编译共享库 `libRendererProxy.so` / `libMobileGL.so` / `libMobileGLServer.so` / `libSfpew_real.so`（**仅 arm64-v8a**），取自上述社区打包发行版 |

对应源码即上述 GitHub 仓库；各库以独立动态库形式随 APK 分发，用户可替换为自己编译的同名库。

### 2.8 PanVK 与 PurpleVK（内置 Vulkan 驱动）

| | PanVK | PurpleVK |
|---|---|---|
| 上游 | https://github.com/JimVulkan/mali-panvk | https://github.com/MrPurple666/purple-turnip |
| 版本 | r11（Mesa 27.0.0-devel，Android 12+，Arm Mali） | T-31v2（Mesa 27.0.0-devel，Android 11+，高通 Adreno） |
| 许可证 | MIT 为主（Mesa），包内 NOTICE 逐项列明 | 底层 Mesa 以 MIT 为主；上游仓库未声明许可证，保留上游署名与 Mesa 声明 |
| 随附形式 | 未经修改的预编译 `libvulkan_panfrost.so`（仅 arm64-v8a） | 未经修改的预编译 `libvulkan_purple.so`（仅 arm64-v8a，上游文件名 `vulkan.purple.so`） |

两者均为实验性 Vulkan 驱动，GPU 家族不匹配时回落系统驱动。

---

## 3. 客户端组件

### 3.1 frp（樱花内网穿透的 frpc 客户端）

| | |
|---|---|
| 上游 | https://github.com/fatedier/frp |
| 分发者 | SakuraFrp（https://www.natfrp.com/），使用其定制构建 |
| 版本 | `0.51.0-sakura-15.1`（构建于 2026-10-24，commit `cbfb558`） |
| 许可证 | **Apache License 2.0** — 完整文本见 `modules/ZalithLauncher/src/main/res/raw/apache_license_2.txt` |
| 随附形式 | 未经修改的预编译可执行文件 `libfrpc.so`（arm64-v8a / armeabi-v7a / x86 / x86_64），由启动器在本地启动 |
| 二进制来源 | SakuraFrp 官方客户端清单 `https://api.natfrp.com/v4/system/clients` 的 `frpc.archs` 对应架构下载地址 |

`frpc` 仅作为「把本机端口映射到公网」的客户端使用：不修改其二进制，不改动其协议，
不内置任何账号或密钥——访问密钥由用户自行填写，并以 Android Keystore 加密保存在本机。

**对应源码**：SakuraFrp 分发的 frpc 基于 frp 定制构建（加入其节点协议与 DKC 加密等），
二进制本身未做修改；frp 上游源码见上述仓库，SakuraFrp 的客户端下载与说明见
<https://doc.natfrp.com/frpc/usage.html>。

---

---

## 4. 陶瓦联机 Terracotta（AGPL-3.0）

| | |
|---|---|
| 上游 | https://github.com/burningtnt/Terracotta |
| 版权 | Copyright © 2025 Burning_TNT |
| 许可证 | **GNU AGPL-3.0** — 完整文本见 `modules/Terracotta/src/main/res/raw/terracotta_license.txt` |
| 随附形式 | 独立的 Gradle 模块 `Terracotta`：预编译动态库 `libterracotta.so`（arm64-v8a / armeabi-v7a / x86 / x86_64）+ 该库自带的 VPN 前台服务与 JNI 绑定代码 |
| 二进制是否修改 | **未修改**（直接使用上游构件） |

**为什么单独列出来**：AGPL-3.0 是本项目内义务最重的许可证。它要求：

1. 分发时必须附带许可证全文与版权声明 —— 已内置在上述路径并在应用内「开源许可」中可读；
2. **修改后再分发**（或通过网络向他人提供服务）时，必须提供**对应源码**；
3. 不允许附加额外限制。

本项目的做法是：`libterracotta.so` 原样分发、不做任何二进制修改，
`Terracotta` 模块中只有上游自带的接口代码；因此「对应源码」就是上述上游仓库。
如果你要修改它，请同时修改上游仓库并公开你的修改。

> 该原生库内部若还包含上游自己在发布时声明的组网等第三方代码，
> 其署名与许可以 Terracotta 上游发布内容为准；本项目未删除、未替换任何上游声明。

### 4.1 Simple Voice Chat 安卓原生库（ZyNova 自编，实验性）

Simple Voice Chat 官方不支持安卓，其本体与 opus4j / rnnoise4j /
speex4j / lame4j 包装库**无许可证文件、保留所有权利**。ZyNova
**没有复制**它的代码，也**没有分发或改编**它的原生库；APK 里的
四个安卓 arm64 库由上游开源源码加 ZyNova 原创 JNI 桥自编，
JNI 桥仅对齐公开的 native 方法签名做接口兼容。模组本体由用户
自行从官方渠道获取，ZyNova 不内置、不代发。

| 产物 | 上游与版本 | 许可证 | 原文位置 |
|---|---|---|---|
| `libopus4j.so` | libopus 1.5.2（Xiph.Org） | BSD-3-Clause | `modules/ZyNovaSimpleVoiceChat/licenses/opus-COPYING.txt` |
| `librnnoise4j.so` | RNNoise 0.2，模型 0b50c45（Xiph.Org） | BSD-3-Clause | `modules/ZyNovaSimpleVoiceChat/licenses/rnnoise-COPYING.txt` |
| `libspeex4j.so` | SpeexDSP 1.2.1（Xiph.Org） | BSD-3-Clause | `modules/ZyNovaSimpleVoiceChat/licenses/speexdsp-COPYING.txt` |
| `liblame4j.so` 编码部分 | LAME 3.100 的 libmp3lame | LGPL-2.0-or-later | `modules/ZyNovaSimpleVoiceChat/licenses/lame-COPYING.txt` |
| `liblame4j.so` 解码部分 | minimp3 | CC0-1.0 | `modules/ZyNovaSimpleVoiceChat/licenses/minimp3-LICENSE.txt` |
| JNI 桥与重编脚本 | ZyNova 原创（`modules/ZyNovaSimpleVoiceChat/jni/`、`build.sh`） | GPL-3.0 + 第七条附加条款 | 仓库根 `LICENSE` |

链接方式：上游代码静态编进各自的 `.so`（libopus 静态库、
RNNoise / SpeexDSP / LAME 源码、minimp3 单头文件），产物只动态
依赖安卓系统库 `libc.so` / `libm.so` / `libdl.so`，四库互不依赖；
义务逐库不同——BSD 三库保留声明与原文、CC0 无署名义务但保留
来源记录、LAME 按 LGPL 单独履行原文/对应源码/可重新链接替换
（见新目录 README 的 LAME 节），不统一处理。ABI：ELF64 AArch64、
API 21（NDK r25c），仅 arm64；16 KB 页设备未验证。

四个库放在 `modules/ZalithLauncher/src/main/jniLibs/arm64-v8a/`
随 APK 打包（仅 arm64），启动前换进用户自备的模组 jar，
失败回退纯 Java Opus。LAME 源码未作修改，对应源码与重链接
说明见 `modules/ZyNovaSimpleVoiceChat/README.md`；重编脚本
`build.sh` 钉住各上游源码的下载地址与 SHA-256。RNNoise 仅
剥离冗余 float 权重、走上游 int8 量化路径。真机通话尚未验证。

---

## 5. 本项目其余第三方依赖

其余依赖（ANGLE、LWJGL、SDL3、MMKV、sora-editor、Terracotta、tm4e、XZ for Java …）
的许可证与版权信息可在应用内
**设置 → 关于 → 开源许可** 中逐项查看，各自文本均直接取自对应上游项目。
它们与第 2、3、4 节的组件是相互独立的部分，适用各自的许可证。

---

## 6. 修改说明

本仓库相对上游所做的、与第三方组件相关的改动：

1. **移除渲染器**：删除了 Kopper Zink 独立版（已被 Ironized Zink 接管同一套 UUID 与二进制）、
   VirGL、Freedreno、Panfrost 渲染器，以及它们专属的 AAR、`.so` 与许可资源。
   被移除组件的许可证与署名不再随包分发，故不再列入应用内许可列表。
   **上游贡献者的署名信息没有从任何保留文件中被删除。**
2. **新增内置渲染器与驱动**：MobileGlues、LTW-Turbo（实验性）、Krypton Wrapper、
   MobileGL（实验性）内置（后三者仅 arm64-v8a）；Vulkan 驱动 Turnip、PanVK、PurpleVK 内置。
3. **MobileGlues 配置接入**：只写入上游 native 真正读取的 `config.json` 键
   （OpenGL 版本、ANGLE、multidraw 顺序等），未修改其二进制。
4. **LTW-Turbo 配置接入**：只注入上游 native 真正读取的环境变量，未修改其二进制。
5. **GL4ES 保持原样**，未做二进制层面的修改。

---

## 7. 商标

Minecraft 是 Mojang Synergies AB 的商标。本项目与 Mojang、Microsoft、Mesa 项目、
Fold Craft Launcher 团队、ZalithLauncher 团队、MobileGlues 团队、LTW-Turbo 团队
均无隶属关系，也未获得其背书。
