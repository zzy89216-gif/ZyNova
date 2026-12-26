package com.example.zynovaplugin

/** C/C++ 原生桥：.so 只加载进插件自己进程，不进宿主。 */
object NativeBridge {
    private val loaded: Boolean = runCatching {
        System.loadLibrary("zynova_native_sample")
        true
    }.getOrDefault(false)

    external fun engineInfo(): String

    fun engineInfoOrFallback(): String =
        if (loaded) runCatching { engineInfo() }
            .getOrDefault("C/C++ 原生库加载失败")
        else "C/C++ 原生库未随包（当前架构无 .so）"
}
