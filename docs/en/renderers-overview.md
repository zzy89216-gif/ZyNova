# Renderer overview

| Renderer | Status | Best for |
|---|---|---|
| MobileGlues | default, recommended | Most devices (Minecraft 1.17–26.2, needs GLES 3.2+) |
| Ironized Zink | optional | Desktop OpenGL 4.x / shaders when the Vulkan driver works |
| GL4ES | fallback | Older versions (1.16 and older) / unusual devices |
| LTW-Turbo | experimental | arm64 only, if you accept the risk |
| Krypton Wrapper | compatibility fallback | arm64 only, when other renderers fail |
| MobileGL | experimental | arm64 only, OpenGL 4.6 dual backend, if you accept the risk |

Built-in Vulkan drivers: Turnip (Qualcomm Adreno), PanVK (Arm Mali, Android 12+),
PurpleVK (Qualcomm Adreno, Android 11+); mismatched GPUs fall back to the system driver.

- The "Auto" renderer has been removed: users who had Auto selected are migrated to
  MobileGlues on upgrade, but every launch checks both Minecraft version compatibility
  and device capability (GLES version, Vulkan availability). If the selected renderer
  cannot run, launch falls back automatically (Krypton Wrapper → Ironized Zink →
  GL4ES → MobileGlues; experimental renderers only when the choice definitely cannot
  run) without rewriting your settings.
- Switch renderer and Vulkan driver under **Settings → Renderer**; per-renderer parameters
  are all open under **Settings → Advanced settings**, and each version can pick its own renderer and driver.
- **MobileGlues is not usable on Minecraft 26.3 and later** (it crashes on startup; an upstream
  renderer defect), so the launcher never selects it there and falls back to Ironized Zink
  when Vulkan works. Upstream MobileGlues 2.0.1.1 still does not fix it; the ZyNova
  build carries a buffer-alignment fix patch, unverified on a real device, so the block stays.
- Do not stack multiple renderer plugins.
- Ironized Zink is built in — no renderer plugin needed; its OpenGL version and presets are independent (see `renderers.md`).
