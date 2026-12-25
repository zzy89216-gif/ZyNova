# 渲染器总览

| 渲染器 | 状态 | 适用 |
|---|---|---|
| MobileGlues | 默认推荐 | 大多数设备（1.17 及以后） |
| Ironized Zink | 可选 | 想要桌面 OpenGL 4.x / 光影，且设备 Vulkan 驱动可用 |
| GL4ES | 兜底 | 老版本（1.16 及以前）/ 异常设备 |
| LTW-Turbo | 实验性 | 仅 arm64，愿意承担风险 |
| Krypton Wrapper | 兼容兜底 | 仅 arm64，其它渲染器起不来时 |
| MobileGL | 实验性 | 仅 arm64，OpenGL 4.6 双后端，愿意承担风险 |

内置 Vulkan 驱动：Turnip（高通 Adreno）、PanVK（Arm Mali，Android 12+）、
PurpleVK（高通 Adreno，Android 11+）；GPU 不匹配时自动回落系统驱动。

- 「自动」渲染器已删除：以前选自动的用户升级后统一迁移为 MobileGlues；
  选中的渲染器不支持某个 Minecraft 版本时，启动会回退到兼容的渲染器。
- 在 **设置 → 渲染设置** 里切换渲染器与 Vulkan 驱动；各渲染器参数在
  **设置 → 高级设置** 里全部开放，版本配置可单独选渲染器与驱动。
- **MobileGlues 不适用于 Minecraft 26.3 及之后版本**（启动即崩，上游渲染器缺陷）；
  这些版本请用 Ironized Zink 或 Krypton Wrapper。上游 MobileGlues 2.0.1.1 仍未修复。
- 不要同时叠加多个渲染器插件。
- Ironized Zink 内置，无需渲染器插件；它的 OpenGL 版本与预设互相独立（见 `renderers.md`）。
