# Simple Voice Chat 安卓原生库（ZyNova 自编，实验性）

Simple Voice Chat 官方不支持安卓，它自带的桌面 Linux 原生库在安卓上
加载不了；其包装库没有许可证文件，ZyNova 不能分发或改编它的库。

这里是 ZyNova 自己编的安卓 arm64 版，做法：

- 编解码 / 降噪 / 自动增益用上游开源源码：libopus 1.5.2、
  RNNoise 0.2（模型 0b50c45）、SpeexDSP 1.2.1，均为 BSD 许可证，
  许可证全文在 `licenses/`；
- JNI 桥（`jni/*.c`）是 ZyNova 原创实现，只对齐公开的 native 方法
  签名（`de.maxhenkel.opus4j` 等），没有复制对方包装代码；
- `liblame4j.so` 第一批只是占位：MP3 录音 / 播放创建时抛
  IOException 优雅降级，后续用 LGPL 的 LAME 自编补上；
- 编出的四个库放在 `modules/ZalithLauncher/src/main/jniLibs/arm64-v8a/`，
  启动前由 `VoiceChatAndroidCompat.installAndroidNatives` 换进模组 jar
  的 `natives/linux-aarch64/`（原 jar 备份 `.zynova-original`），
  成功才开 `use_natives=true`，失败回退纯 Java Opus。

重编：装好 Android NDK r25 后跑 `./build.sh`（需联网下载上游源码，
脚本校验 SHA-256）。真机通话尚未验证，属实验性功能。
