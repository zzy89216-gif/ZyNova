# Vulkan 驱动

- 驱动选择在设置 → 渲染设置里常显（紧跟渲染器卡下方）：内置 Turnip / PanVK / PurpleVK 与驱动插件，GPU 不匹配回落系统驱动。真正使用驱动的是 Ironized Zink 与插件渲染器；当前渲染器不走 Vulkan 时，页面会明示先选好也不会生效、切过去才生效。「使用系统 Vulkan 驱动」开关同样常显，仅 Ironized Zink 读取。
- 内置的 MobileGlues / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL 不使用 Vulkan 驱动，选了也不生效。
- 换驱动前先确认插件要求；选错会直接黑屏。
- 自定义 Vulkan 驱动插件（如 PanVK）可在插件清单中声明驱动库文件名（`driver_lib`）与适配的 GPU 家族（`driver_gpu`，取值为 `adreno` / `mali` / `any`）；未声明时按内置 Turnip 库与 Adreno 处理。设备 GPU 家族与所选驱动不匹配时，启动与 Vulkan 检测都会回落到系统驱动，检测结果中会标注所选驱动未生效。
- Vulkan 检测按实例的 Minecraft 版本使用对应要求档案：26.4 起不再要求 dynamic rendering / push descriptor，26.3 起要求 `drawIndirectFirstInstance`。
- 每个版本可在版本配置中单独设置「使用系统 Vulkan 驱动」（跟随全局 / 启用 / 禁用），启动与 Vulkan 检测按该版本生效值执行。
