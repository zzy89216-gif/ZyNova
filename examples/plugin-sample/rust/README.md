# Rust 插件示范

Rust 与 C/C++ 同一条受控路径：用 `cargo-ndk` 把本 crate 编成
`.so`，放进插件 APK 的 `jniLibs/<abi>/`，在插件自己进程经 JNI
运行，结果交给 Kotlin 层再走 Messenger 协议注册到宿主。
宿主进程不加载插件原生库，账号令牌、AI 接口密钥、签名材料
Rust 代码也拿不到。声明 `native_code` 能力（Native 级）。

## 构建

```bash
rustup target add aarch64-linux-android armv7-linux-androideabi \
  x86_64-linux-android i686-linux-android
cargo install cargo-ndk
# 在本目录执行，产物直接落进示例工程 jniLibs
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 -t x86 \
  -o ../app/src/main/jniLibs build --release
```

然后照常构建示例插件 APK。没编 Rust 库也能装：`RustBridge`
加载失败时回退提示文案，不崩插件。

## 写自己的 Rust 插件

- JNI 导出名与 Kotlin `external fun` 对应：
  `Java_<包名下划线>_<类名>_<方法名>`，改包名时两边一起改。
- 引擎类插件（如 Rust 重写版）再声明 `engine` 能力注册入口，
  引擎在插件进程运行，宿主只负责入口与启动。
- 原生库按 ABI 分包或全架构都带；缺某架构 `.so` 时该架构
  设备加载失败走回退，不要让插件崩。
- 固定 release 签名分发，换签名用户需重新批准。
