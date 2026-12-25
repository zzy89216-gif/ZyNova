# 选哪个 APK

官网与介绍页只链**通用包**，不用挑；Release 资产里另有分架构包，功能完全相同、体积更小，知道自己架构再下：

| 文件 | 适用 | 说明 |
|---|---|---|
| `ZyNova-<版本>.apk` | 所有设备 | 通用包，包含全部 ABI（arm64-v8a / armeabi-v7a / x86 / x86_64），官网与介绍页只链这个 |
| `ZyNova-<版本>-arm64-v8a.apk` | arm64 设备 | 分架构包，只在 Release 资产 |
| `ZyNova-<版本>-armeabi-v7a.apk` | 32 位 ARM 设备 | 分架构包，只在 Release 资产 |
| `ZyNova-<版本>-x86.apk` | x86 设备 | 分架构包，只在 Release 资产 |
| `ZyNova-<版本>-x86_64.apk` | x86_64 设备 | 分架构包，只在 Release 资产 |

- 渲染器 LTW-Turbo、Krypton Wrapper、MobileGL 的库本身只提供 arm64，**在 arm64 手机上通用包照样能用**；其他架构的设备不会看到这三个选项。
- 发版资产共 6 个：上面 5 个 APK 加代码混淆映射 `mapping.universal.zip`（用于崩溃堆栈还原，普通用户不用下载）。
