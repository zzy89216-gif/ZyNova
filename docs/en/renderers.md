# Renderers

Six built-in renderers, with MobileGlues as the default. Users who previously chose Auto are migrated to MobileGlues on upgrade, but it is not used unconditionally: at launch the launcher checks both Minecraft version compatibility and device capability (GLES version, Vulkan availability), and falls back to a renderer that can actually run. The fallback only affects that launch and never rewrites your settings.

| Renderer | Best for |
|---|---|
| MobileGlues | Default, most devices (Minecraft 1.17–26.2, needs GLES 3.2+) |
| Ironized Zink | Desktop OpenGL 4.x / shaders; requires working Vulkan |
| GL4ES | Old versions and compatibility fallback |
| LTW-Turbo (experimental, arm64 only) | Trying at your own risk |
| Krypton Wrapper (arm64 only) | Compatibility fallback |
| MobileGL (experimental, arm64 only) | OpenGL 4.6 dual-backend trial |

> MobileGlues is known to crash on startup on Minecraft 26.3 and later, so the launcher
> never selects it there and falls back automatically (Ironized Zink when Vulkan works).
> The same applies below 1.17 or when the device GLES version is under 3.2. Fallback
> order: Krypton Wrapper → Ironized Zink → GL4ES → MobileGlues, filtered by version and
> device capability; experimental renderers are only a last resort.

## How to choose

1. Start with the default MobileGlues.
2. Black screen, artifacts or crashes: use Ironized Zink on 26.3+, GL4ES for old versions, then Krypton Wrapper if needed.
3. Tune parameters in Settings → Advanced settings (one page per renderer); each version can set its own renderer and Vulkan driver.

## Vulkan drivers

Built-in Turnip (Adreno), PanVK (Mali, Android 12+) and PurpleVK (Adreno, Android 11+), arm64 only. A GPU mismatch, an empty driver path, or a missing driver library falls back to the system driver. The driver picker and the "Use system Vulkan driver" switch are always shown in Render settings (right under the renderer picker). A custom driver is only injected on paths that actually use Vulkan: Vulkan renderers such as Ironized Zink, and the in-game Vulkan backend on Minecraft 26.2+. Launching older versions with a non-Vulkan renderer injects no custom-driver variables and uses the system driver.
