# 渲染器总览

| 渲染器 | 状态 | 适用 |
|---|---|---|
| MobileGlues | 默认推荐 | 大多数设备（Minecraft 1.17–26.2，需 GLES 3.2+） |
| Ironized Zink | 可选 | 想要桌面 OpenGL 4.x / 光影，且设备 Vulkan 驱动可用 |
| GL4ES | 兜底 | 老版本（1.16 及以前）/ 异常设备 |
| LTW-Turbo | 实验性 | 仅 arm64，愿意承担风险 |
| Krypton Wrapper | 兼容兜底 | 仅 arm64，其它渲染器起不来时 |
| MobileGL | 实验性 | 仅 arm64，OpenGL 4.6 双后端，愿意承担风险 |

内置 Vulkan 驱动：Turnip（高通 Adreno）、PanVK（Arm Mali，Android 12+）、
PurpleVK（高通 Adreno，Android 11+）；GPU 不匹配时自动回落系统驱动。

- 「自动」渲染器已删除：以前选自动的用户升级后迁移为 MobileGlues，但启动时
  会按 Minecraft 版本兼容 + 设备能力（GLES 版本、Vulkan 可用性）双重检查；
  选中的渲染器跑不了时自动回退到能跑的渲染器（顺序：Krypton Wrapper →
  Ironized Zink → GL4ES → MobileGlues，实验性渲染器只在确定跑不了时兜底），
  回退不改用户设置。
- 在 **设置 → 渲染设置** 里切换渲染器与 Vulkan 驱动；各渲染器参数在
  **设置 → 高级设置** 里全部开放，版本配置可单独选渲染器与驱动。
- **MobileGlues 不适用于 Minecraft 26.3 及之后版本**（启动即崩，上游渲染器缺陷），
  启动器不会在这些版本上选用它；有 Vulkan 时自动回退 Ironized Zink。
  上游 MobileGlues 2.0.1.1 仍未修复；ZyNova 内置构建已叠加缓冲对齐修复补丁，未经真机验证前拦截保留。
- 不要同时叠加多个渲染器插件。
- Ironized Zink 内置，无需渲染器插件；它的 OpenGL 版本与预设互相独立（见 `renderers.md`）。
