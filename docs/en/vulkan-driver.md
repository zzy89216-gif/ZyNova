# Vulkan drivers

- The driver picker is always shown in Settings → Render settings (right under the renderer picker): built-in Turnip / PanVK / PurpleVK plus driver plugins; a GPU mismatch falls back to the system driver. Only Ironized Zink and plugin renderers actually use it; with a non-Vulkan renderer the page says the choice has no effect until you switch. The "Use system Vulkan driver" switch is always shown too and is read only by Ironized Zink.
- Built-in MobileGlues / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL do not use a Vulkan driver; selecting one has no effect with them.
- Check the plugin requirements first; a wrong driver can cause a black screen.
- Custom Vulkan driver plugins (such as PanVK) may declare their driver library file name (`driver_lib`) and the GPU family they target (`driver_gpu`: `adreno` / `mali` / `any`) in the plugin manifest; when undeclared, the built-in Turnip library and Adreno are assumed. If the device GPU family does not match the selected driver, both game launch and the Vulkan check fall back to the system driver, and the check result notes that the selected driver is not active.
- The Vulkan check uses the requirement profile for the instance's Minecraft version: dynamic rendering / push descriptor are no longer required from 26.4, and `drawIndirectFirstInstance` is required from 26.3.
- Each instance can set "Use system Vulkan driver" per version (follow global / on / off) in its version settings; launch and the Vulkan check follow that instance's effective value.
