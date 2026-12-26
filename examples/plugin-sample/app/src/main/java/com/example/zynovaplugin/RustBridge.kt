package com.example.zynovaplugin

/** Rust 原生桥：.so 只加载进插件自己进程，不进宿主，拿不到密钥。 */
object RustBridge {
    private val loaded: Boolean = runCatching {
        System.loadLibrary("zynova_rust_sample")
        true
    }.getOrDefault(false)

    external fun engineInfo(): String

    fun engineInfoOrFallback(): String =
        if (loaded) runCatching { engineInfo() }
            .getOrDefault("Rust 原生库加载失败")
        else "Rust 原生库未随包（先按 rust/README.md 用 cargo-ndk 构建）"
}
