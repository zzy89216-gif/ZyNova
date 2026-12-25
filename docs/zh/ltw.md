# LTW-Turbo（实验性）

- 仅 arm64-v8a；其他设备不会显示。
- 上游 LTW-Turbo 仍处早期开发，崩溃/画面异常都可能。
- 只建议手动测试。
- **参数不在渲染器列表页展开**：参数在设置 → 高级设置里调（LTW-Turbo 一页），
  列表页只保留状态与跳转，避免同一堆开关铺两遍。
- 参数页只暴露 native 真正读取的环境变量。
- 出问题先换回 Ironized Zink（Minecraft 26.3+）或 MobileGlues / GL4ES（更早版本）。
