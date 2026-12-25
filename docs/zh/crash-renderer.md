# 渲染器导致崩溃

- 启动时启动器已按 Minecraft 版本 + 设备能力自动回退渲染器；仍崩溃时先看日志确认实际使用的渲染器；
- Minecraft 26.3+ 用 Ironized Zink（需要 Vulkan）；更早版本可用 MobileGlues（1.17–26.2、GLES 3.2+）/ GL4ES（老版本）；
- 设备没有 Vulkan 时 Ironized Zink 跑不了，启动器会自动跳过它；
- 关光影；
- 不要同时启用多个渲染器插件；
- LTW-Turbo / MobileGL 等实验性渲染器崩溃先换回内置渲染器；
- 点启动直接弹出错误提示（而不是闪退）时，按提示检查实例文件与日志。
