# 自动渲染器

「自动」渲染器已删除。以前选自动的用户升级后，全局与版本级配置迁移为
MobileGlues，但这只是默认选择：每次启动时启动器都会同时检查 Minecraft
版本兼容与设备能力（GLES 版本、Vulkan 是否可用）。选中的渲染器跑不了时
（例如 MobileGlues 遇到 Minecraft 26.3 及之后版本、低于 1.17、或设备
GLES 低于 3.2），启动会自动回退到能跑的渲染器，顺序为 Krypton Wrapper →
Ironized Zink → GL4ES → MobileGlues，实验性渲染器只在确定跑不了时兜底；
回退只影响本次启动，不会改你的设置，也不会把启动卡死。启动前检查失败时
会弹出错误提示而不是闪退。各渲染器的定位与选择建议见
[渲染器总览](renderers-overview.md)。
