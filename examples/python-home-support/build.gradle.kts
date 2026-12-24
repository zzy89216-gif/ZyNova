plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    // Chaquopy: CPython 运行时只进支持插件 APK，主包零增长。
    // 包体影响：arm64 单架构约 +15~25MB（解释器+标准库），
    // 这正是它独立成插件而不是塞进主包的原因。
    id("com.chaquo.python") version "16.0.0" apply false
}
