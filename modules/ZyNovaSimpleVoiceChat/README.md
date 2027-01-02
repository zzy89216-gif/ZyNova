# ZyNovaSimpleVoiceChat — Simple Voice Chat 安卓原生库（ZyNova 自编，实验性）

本目录是 ZyNova 为 Simple Voice Chat 安卓适配单独开的一家，放在
`modules/ZyNovaSimpleVoiceChat/`（2027-01-02 从
`modules/ZyNova/voicechat-natives/` 迁出，内容不变、只换位置并补清
许可证说明）。它不是 Gradle 子项目，不在 `settings.gradle.kts` 里
声明；这里放的是原生库的 JNI 桥源码、重编脚本和许可证原文。

Simple Voice Chat 官方不支持安卓，它自带的桌面 Linux 原生库在安卓上
加载不了。ZyNova 的做法是自己用上游开源源码编安卓 arm64 版原生库，
启动前换进模组 jar（见下「产物放哪」）。

## 目录里有什么

| 路径 | 内容 |
|---|---|
| `jni/opus4j_jni.c` | Opus 编解码的 JNI 桥（ZyNova 原创） |
| `jni/rnnoise4j_jni.c` | RNNoise 降噪的 JNI 桥（ZyNova 原创） |
| `jni/speex4j_jni.c` | SpeexDSP 自动增益的 JNI 桥（ZyNova 原创） |
| `jni/lame4j_jni.c` | MP3 编码（LAME）/ 解码（minimp3）的 JNI 桥（ZyNova 原创） |
| `build.sh` | 全量重编四个库的脚本（NDK r25，下载上游源码并校验 SHA-256） |
| `strip_float_weights.py` | 剥离 RNNoise 冗余 float 权重、只留 int8 量化权重 |
| `licenses/` | 每个上游库的许可证原文（见下表） |

启动器侧的检测、换库与回退逻辑不在本目录，在
`modules/ZyNova/ZalithLauncher/java/com/movtery/zalithlauncher/game/voicechat/VoiceChatAndroidCompat.kt`
（ZyNova 原创代码三类目录，带 Provenance 文件头），单测在
`modules/ZyNova/ZalithLauncher-test/` 对应路径。

## 许可证逐库清单

| 库（产物） | 上游与版本 | 许可证 | 原文 |
|---|---|---|---|
| `libopus4j.so` | libopus 1.5.2（Xiph.Org） | BSD-3-Clause | `licenses/opus-COPYING.txt` |
| `librnnoise4j.so` | RNNoise 0.2，模型 0b50c45（Xiph.Org） | BSD-3-Clause | `licenses/rnnoise-COPYING.txt` |
| `libspeex4j.so` | SpeexDSP 1.2.1（Xiph.Org） | BSD-3-Clause | `licenses/speexdsp-COPYING.txt` |
| `liblame4j.so` 编码部分 | LAME 3.100 的 libmp3lame | LGPL-2.0-or-later | `licenses/lame-COPYING.txt` |
| `liblame4j.so` 解码部分 | minimp3（单头文件，构建时下载、SHA-256 钉住） | CC0-1.0 | `licenses/minimp3-LICENSE.txt` |
| JNI 桥 `jni/*.c`、`build.sh`、`strip_float_weights.py` | ZyNova 原创 | GPL-3.0 + 第七条附加条款（仓库根 `LICENSE` / `NOTICE`） | 仓库根 `LICENSE` |
| Simple Voice Chat 本体及其 opus4j / rnnoise4j / speex4j / lame4j 包装库 | henkelmax | **无许可证文件，保留所有权利** | 无（未随附） |

关于 Simple Voice Chat 本体，说清楚三件事：

- ZyNova **没有复制**它的代码，也**没有分发或改编**它的原生库；
  本目录四个库全部由上表上游开源源码加 ZyNova 原创 JNI 桥编出。
- JNI 桥只是**接口兼容**：对齐公开的 native 方法签名
  （`de.maxhenkel.opus4j` 等包名与方法名），这样模组才能加载
  安卓版库；桥的实现是 ZyNova 自己写的。
- 模组本体由用户自行从官方渠道获取、放进实例 `mods/`，
  ZyNova 不内置、不代发。

第三方声明汇总另见 `meta/THIRD_PARTY_NOTICES.md`（APK 内副本在
`modules/ZalithLauncher/src/main/assets/licenses/`，两处同步）。

## 产物放哪、怎么生效

- 编出的四个库放在
  `modules/ZalithLauncher/src/main/jniLibs/arm64-v8a/`
  （`libopus4j.so` / `librnnoise4j.so` / `libspeex4j.so` /
  `liblame4j.so`，仅 arm64），随 APK 打包；这是 Android 的
  jniLibs 打包位置，所以产物不放本目录。
- 启动前由 `VoiceChatAndroidCompat.installAndroidNatives` 把四个库
  换进模组 jar 的 `natives/linux-aarch64/`（原 jar 备份
  `.zynova-original`），成功才开 `use_natives=true`
  （降噪 / 自动增益 / MP3 录音可用），失败或非 arm64 回退
  `use_natives=false` 纯 Java Opus，不崩。
- RNNoise 只保留 int8 量化权重（`strip_float_weights.py` 剥离冗余
  float 权重副本，运行时走上游设计的量化路径），库体积约
  5.4 MB → 1.4 MB，降噪功能不变（真机效果未验）。
- `liblame4j.so` 是完整实现：LAME 编码 + minimp3 解码，
  语音录音与 MP3 播放可用（真机未验）。

## 链接方式与许可证义务（逐库，不能统一处理）

四个 `.so` 都是「上游代码静态编进同一个动态库」：`build.sh` 把
libopus 静态库、RNNoise / SpeexDSP / LAME 的源码、minimp3 单头文件
与 ZyNova JNI 桥一起链接，产物只动态依赖安卓系统库
`libc.so` / `libm.so` / `libdl.so`（2027-01-02 对仓库内四个产物
逐个查 ELF `NEEDED` 核实），不依赖彼此、也没有单独的
`libopus.so` / `libmp3lame.so` 随包分发。义务因此逐库不同：

- **BSD-3-Clause（libopus / RNNoise / SpeexDSP）**：静态编入不改变
  义务——再分发（含二进制）须保留版权声明、条件清单与免责声明；
  本目录 `licenses/` 存原文，`meta/THIRD_PARTY_NOTICES.md` 汇总，
  二进制里保留的上游符号与声明不删除、不遮挡。
- **CC0-1.0（minimp3）**：作者已放弃版权、无署名义务；仍保留
  `licenses/minimp3-LICENSE.txt` 与来源记录，方便追溯版本
  （构建时下载、SHA-256 钉住，未修改）。
- **LGPL-2.0-or-later（LAME）单独处理**：`liblame4j.so` 是包含
  libmp3lame 的动态库，LAME 部分按 LGPL 分发、其余部分
  （minimp3 CC0 + ZyNova JNI 桥 GPL-3.0 + 第七条）各按其许可证，
  不因同在一个 `.so` 里就合并成一个许可证。义务三件套见下节：
  许可证原文随附、对应源码可得、可重新链接替换。
- **GPL-3.0 + 第七条（JNI 桥与脚本）**：ZyNova 原创部分，
  随仓库源码分发，附加条款只约束这部分原创材料。

## ABI 与设备兼容（2027-01-02 查产物核实，未真机）

| 项 | 核查结果 |
|---|---|
| 架构 | 四个库均为 ELF64 小端 AArch64（arm64-v8a），只有这一架构；armeabi-v7a / x86 / x86_64 包不带这四个库，自动回退纯 Java Opus |
| Android API Level | `.note.android.ident` 为 API 21（NDK r25c，`aarch64-linux-android21-clang` 编译），即 Android 5.0+ 的 arm64 设备理论可加载 |
| 动态依赖 | 仅 `libc.so` / `libm.so` / `libdl.so`，四库互不依赖，加载顺序无要求；SONAME 与文件名一致 |
| JNI 符号 | 导出 `Java_de_maxhenkel_*` 符号：opus4j 17 个、rnnoise4j 6 个、speex4j 15 个、lame4j 11 个，与桥源码逐个对应 |
| 段对齐 | LOAD 段 4 KB 对齐；16 KB 页大小设备（部分 Android 15 机型）能否加载**未验证**，是已知风险 |
| 加载路径 | 模组加载器从 jar `natives/linux-aarch64/` 解压加载，ZyNova 不直接 `System.loadLibrary` 这四个库 |

以上是静态核查结论，不等于真机可用：**降噪、自动增益、MP3 录音
与失败回退都没有真机全面验证**，文档与日志统一按「实验性、
未真机验证」口径，不写成已验证可用。

重编：装好 Android NDK r25 后在本目录跑 `./build.sh`
（需联网下载上游源码，脚本校验 SHA-256，产物写回上面的
jniLibs 路径）。真机通话尚未验证，属实验性功能。

## LAME（LGPL）源码、重新链接与义务说明

`liblame4j.so` 动态库内静态编入了 LAME 3.100 的 libmp3lame
（LGPL-2.0-or-later，全文见 `licenses/lame-COPYING.txt`，随仓库
与第三方声明一起分发）。逐项义务：

- **许可证原文**：`licenses/lame-COPYING.txt` 为 LGPL-2.0 全文；
  LAME 以「2.0 或更高版本」授权，接收者可按任一版本行使权利。
- **对应源码**：LAME 源码未作修改（仅以 `build.sh` 生成的最小
  `config.h` 编译），对应源码可从
  <https://downloads.sourceforge.net/project/lame/lame/3.100/lame-3.100.tar.gz>
  获取，SHA-256 由 `build.sh` 钉住校验；桥与脚本源码在本目录，
  整个 ZyNova 源码在公开仓库，满足对应源码可得。
- **重新链接 / 替换**：任何人都可以按 `build.sh` 用修改过的
  LAME 重新编出 `liblame4j.so`，替换 APK `jniLibs/arm64-v8a/`
  里或模组 jar `natives/linux-aarch64/` 里的同名库后继续使用，
  ZyNova 不做签名或校验拦截；JNI 桥源码在 `jni/lame4j_jni.c`。
- **不附加限制**：不对 LAME 部分附加 LGPL 之外的限制；
  同库内的 minimp3（CC0）与 JNI 桥（GPL-3.0 + 第七条）
  各按其许可证，不影响 LAME 部分的 LGPL 权利。
