# Vulkan 驱动

- 驱动选择在设置 → 渲染设置里常显（紧跟渲染器卡下方）：内置 Turnip / PanVK / PurpleVK 与驱动插件，GPU 不匹配、驱动路径为空或驱动库缺失时回落系统驱动。自定义驱动只注入真正走 Vulkan 的路径：Ironized Zink 等 Vulkan 渲染器、声明走 Vulkan 的插件渲染器，以及 Minecraft 26.2+ 的游戏 Vulkan 后端；当前渲染器不走 Vulkan 且版本较旧时，页面会明示先选好也不会生效、切过去才生效，启动时也不会注入自定义驱动变量。「使用系统 Vulkan 驱动」开关同样常显，开启后上述 Vulkan 路径一律使用系统驱动。
- 内置的 MobileGlues / GL4ES / LTW-Turbo / Krypton Wrapper 本身不使用 Vulkan 驱动；MobileGL 的 DirectVulkan 后端会使用。Minecraft 26.2+ 在游戏内切到 Vulkan 后端时也会使用所选驱动（或系统驱动）。
- 换驱动前先确认插件要求；选错会直接黑屏。
- 自定义 Vulkan 驱动插件（如 PanVK）可在插件清单中声明驱动库文件名（`driver_lib`）与适配的 GPU 家族（`driver_gpu`，取值为 `adreno` / `mali` / `any`）；未声明时按内置 Turnip 库与 Adreno 处理。设备 GPU 家族与所选驱动不匹配时，启动与 Vulkan 检测都会回落到系统驱动，检测结果中会标注所选驱动未生效。
- Vulkan 检测失败（检测库不可用、驱动异常等）只会降级为「检测失败」提示，不会崩溃或拦死启动。检测按实例的 Minecraft 版本使用对应要求档案：26.4 起不再要求 dynamic rendering / push descriptor，26.3 起要求 `drawIndirectFirstInstance`。
- 每个版本可在版本配置中单独设置「使用系统 Vulkan 驱动」（跟随全局 / 启用 / 禁用），启动与 Vulkan 检测按该版本生效值执行。
