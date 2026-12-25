# Renderers

Six built-in renderers, with MobileGlues as the default. Users who previously chose Auto are migrated to MobileGlues on upgrade.

| Renderer | Best for |
|---|---|
| MobileGlues | Default, most devices |
| Ironized Zink | Desktop OpenGL 4.x / shaders when Vulkan works |
| GL4ES | Old versions and compatibility fallback |
| LTW-Turbo (experimental, arm64 only) | Trying at your own risk |
| Krypton Wrapper (arm64 only) | Compatibility fallback |
| MobileGL (experimental, arm64 only) | OpenGL 4.6 dual-backend trial |

> MobileGlues is known to crash on startup on Minecraft 26.3 and later; use Ironized Zink there.

## How to choose

1. Start with the default MobileGlues.
2. Black screen, artifacts or crashes: use Ironized Zink on 26.3+, GL4ES for old versions, then Krypton Wrapper if needed.
3. Tune parameters in Settings → Advanced settings (one page per renderer); each version can set its own renderer and Vulkan driver.

## Vulkan drivers

Built-in Turnip (Adreno), PanVK (Mali, Android 12+) and PurpleVK (Adreno, Android 11+), arm64 only. A GPU mismatch falls back to the system driver. The driver picker and the "Use system Vulkan driver" switch are always shown in Render settings (right under the renderer picker); with a non-Vulkan renderer the choice has no effect until you switch to Ironized Zink or a plugin renderer.
