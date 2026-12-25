# 渲染器

内置 6 个渲染器，默认 MobileGlues。以前选「自动」的用户升级后迁移为 MobileGlues，
但启动时不会无条件使用它：启动器会同时检查 Minecraft 版本兼容与设备能力
（GLES 版本、Vulkan 是否可用），选中的渲染器跑不了时自动回退到能跑的渲染器，
回退只影响本次启动，不改你的设置。

| 渲染器 | 适合 |
|---|---|
| MobileGlues | 默认，大多数设备（Minecraft 1.17–26.2，需 GLES 3.2+） |
| Ironized Zink | 桌面级 OpenGL 4.x / 光影，需要设备 Vulkan 可用 |
| GL4ES | 老版本与兼容兜底 |
| LTW-Turbo（实验性，仅 arm64） | 愿意承担崩溃风险时试用 |
| Krypton Wrapper（仅 arm64） | 兼容兜底 |
| MobileGL（实验性，仅 arm64） | OpenGL 4.6 双后端试用 |

> MobileGlues 在 Minecraft 26.3 及之后版本上已知启动即崩，启动器不会在这些版本上
> 选用它，会自动回退（有 Vulkan 时用 Ironized Zink）。低于 1.17 或设备 GLES
> 低于 3.2 时同样自动回退。回退顺序：Krypton Wrapper → Ironized Zink →
> GL4ES → MobileGlues（按版本与设备能力逐个过滤；都没有时才考虑实验性渲染器）。

## 怎么选

1. 先用默认 MobileGlues。
2. 黑屏、花屏或闪退：26.3 及之后换 Ironized Zink；老版本优先 GL4ES；仍不行再试 Krypton Wrapper。
3. 参数在设置 → 高级设置调整（每个渲染器一页）；版本可单独指定渲染器与 Vulkan 驱动。

## Vulkan 驱动

内置 Turnip（Adreno）、PanVK（Mali，Android 12+）、PurpleVK（Adreno，Android 11+），仅 arm64。GPU 不匹配、驱动路径为空或驱动库缺失时自动回落系统驱动。驱动选择与「使用系统 Vulkan 驱动」开关在渲染设置里常显（紧跟渲染器卡下方）。自定义驱动只注入真正走 Vulkan 的路径：Ironized Zink 等 Vulkan 渲染器，以及 Minecraft 26.2+ 的游戏 Vulkan 后端；非 Vulkan 渲染器启动旧版本时不注入自定义驱动变量、直接使用系统驱动。
