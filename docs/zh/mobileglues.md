# MobileGlues

- 把桌面 OpenGL 翻译到宿主 GLES；多数设备首选。
- **Minecraft 26.3 及之后版本上不要用**：这个组合在初始化渲染器时会直接崩溃（上游渲染器缺陷），
  启动器会在启动前拦截并说明原因；自动模式会避开它，手动选择请改用 Ironized Zink 或「自动」。
  上游 MobileGlues 2.0.1.1 仍未修复这个对齐查询问题，升级 MG 不能解决。
- 设置 → 渲染设置 → MobileGlues：
  - OpenGL 版本（默认 4.0）
  - ANGLE 后端（默认关）
  - multidraw 顺序（画面异常才动）
- 配置写在私有目录 `mobileglues/config.json`，不碰 `/sdcard/MG`。
