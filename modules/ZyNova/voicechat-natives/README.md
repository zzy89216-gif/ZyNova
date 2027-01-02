# Simple Voice Chat 安卓原生库（ZyNova 自编，实验性）

Simple Voice Chat 官方不支持安卓，它自带的桌面 Linux 原生库在安卓上
加载不了；其包装库没有许可证文件，ZyNova 不能分发或改编它的库。

这里是 ZyNova 自己编的安卓 arm64 版，做法：

- 编解码 / 降噪 / 自动增益用上游开源源码：libopus 1.5.2、
  RNNoise 0.2（模型 0b50c45）、SpeexDSP 1.2.1，均为 BSD 许可证；
  MP3 录音编码用 LAME 3.100（LGPL-2.0-or-later），MP3 解码用
  minimp3（CC0-1.0）；许可证全文在 `licenses/`；
- RNNoise 只保留 int8 量化权重（`strip_float_weights.py` 剥离冗余的
  float 权重副本，运行时走上游设计的量化路径），库体积约
  5.4 MB → 1.4 MB，降噪功能不变（真机效果未验）；
- JNI 桥（`jni/*.c`）是 ZyNova 原创实现，只对齐公开的 native 方法
  签名（`de.maxhenkel.opus4j` 等），没有复制对方包装代码；
- `liblame4j.so` 已是完整实现：LAME 编码 + minimp3 解码，
  语音录音与 MP3 播放可用（真机未验）；
- 编出的四个库放在 `modules/ZalithLauncher/src/main/jniLibs/arm64-v8a/`，
  启动前由 `VoiceChatAndroidCompat.installAndroidNatives` 换进模组 jar
  的 `natives/linux-aarch64/`（原 jar 备份 `.zynova-original`），
  成功才开 `use_natives=true`，失败回退纯 Java Opus。

重编：装好 Android NDK r25 后跑 `./build.sh`（需联网下载上游源码，
脚本校验 SHA-256）。真机通话尚未验证，属实验性功能。

## LAME（LGPL）源码与重链接说明

`liblame4j.so` 链接了 LAME 3.100 的 libmp3lame（LGPL-2.0-or-later，
全文见 `licenses/lame-COPYING.txt`）。LAME 源码未作修改（仅以
`build.sh` 生成的最小 `config.h` 编译），对应源码可从
<https://downloads.sourceforge.net/project/lame/lame/3.100/lame-3.100.tar.gz>
获取，SHA-256 由 `build.sh` 钉住校验。任何人都可以按 `build.sh`
用修改过的 LAME 重新编出 `liblame4j.so`，替换 APK
`jniLibs/arm64-v8a/` 里或模组 jar `natives/linux-aarch64/` 里的同名
库后继续使用；ZyNova 的 JNI 桥源码在 `jni/lame4j_jni.c`。
