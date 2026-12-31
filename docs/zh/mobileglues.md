# MobileGlues

- 把桌面 OpenGL 翻译到宿主 GLES；多数设备首选。需要设备 GLES 3.2+，支持 Minecraft 1.17–26.2；低于 1.17 或 GLES 不足时启动会自动回退到其它渲染器。
- **Minecraft 26.3 及之后版本上不要用**：这个组合在初始化渲染器时会直接崩溃（上游渲染器缺陷），
  启动器不会在这些版本上选用 MobileGlues，会自动回退（有 Vulkan 时用 Ironized Zink）；
  手动选了也会在启动前拦截并说明原因。
  上游 MobileGlues 2.0.1.1 仍未修复这个对齐查询问题；ZyNova 内置构建已叠加缓冲对齐修复补丁，但未经真机验证，拦截规则暂时保留。
- 参数在设置 → 高级设置（MobileGlues 一页）：
  - OpenGL 版本（默认 4.0）
  - ANGLE 后端（默认关）
  - multidraw 顺序（画面异常才动）
- 配置写在私有目录 `mobileglues/config.json`，不碰 `/sdcard/MG`。
