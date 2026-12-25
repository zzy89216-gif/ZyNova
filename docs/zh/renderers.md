# 渲染器

内置 6 个渲染器，默认 MobileGlues。以前选「自动」的用户升级后会迁移为 MobileGlues。

| 渲染器 | 适合 |
|---|---|
| MobileGlues | 默认，大多数设备 |
| Ironized Zink | 桌面级 OpenGL 4.x / 光影，设备 Vulkan 可用时 |
| GL4ES | 老版本与兼容兜底 |
| LTW-Turbo（实验性，仅 arm64） | 愿意承担崩溃风险时试用 |
| Krypton Wrapper（仅 arm64） | 兼容兜底 |
| MobileGL（实验性，仅 arm64） | OpenGL 4.6 双后端试用 |

> MobileGlues 在 Minecraft 26.3 及之后版本上已知启动即崩，请改用 Ironized Zink。

## 怎么选

1. 先用默认 MobileGlues。
2. 黑屏、花屏或闪退：26.3 及之后换 Ironized Zink；老版本优先 GL4ES；仍不行再试 Krypton Wrapper。
3. 参数在设置 → 高级设置调整（每个渲染器一页）；版本可单独指定渲染器与 Vulkan 驱动。

## Vulkan 驱动

内置 Turnip（Adreno）、PanVK（Mali，Android 12+）、PurpleVK（Adreno，Android 11+），仅 arm64。GPU 不匹配时自动回落系统驱动。驱动选择与「使用系统 Vulkan 驱动」开关在渲染设置里常显（紧跟渲染器卡下方）；当前渲染器不走 Vulkan 时先选好也不会生效，切到 Ironized Zink 或插件渲染器后才生效。
