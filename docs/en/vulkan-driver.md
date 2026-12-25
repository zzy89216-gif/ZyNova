# Vulkan drivers

- The driver picker appears for Vulkan-based renderers: the built-in Ironized Zink plus renderer plugins. Built-in drivers: Turnip / PanVK / PurpleVK; a GPU mismatch falls back to the system driver.
- Built-in MobileGlues / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL do not need a driver.
- Check the plugin requirements first; a wrong driver can cause a black screen.
- Custom Vulkan driver plugins (such as PanVK) may declare their driver library file name (`driver_lib`) and the GPU family they target (`driver_gpu`: `adreno` / `mali` / `any`) in the plugin manifest; when undeclared, the built-in Turnip library and Adreno are assumed. If the device GPU family does not match the selected driver, both game launch and the Vulkan check fall back to the system driver, and the check result notes that the selected driver is not active.
- The Vulkan check uses the requirement profile for the instance's Minecraft version: dynamic rendering / push descriptor are no longer required from 26.4, and `drawIndirectFirstInstance` is required from 26.3.
- Each instance can set "Use system Vulkan driver" per version (follow global / on / off) in its version settings; launch and the Vulkan check follow that instance's effective value.
