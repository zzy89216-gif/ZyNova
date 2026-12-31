# MobileGlues

- Desktop OpenGL translated onto the device GLES stack. Requires GLES 3.2+ and supports Minecraft 1.17–26.2; below 1.17 or without GLES 3.2, launch falls back to another renderer automatically.
- **Do not use it on Minecraft 26.3 and later**: this combination crashes while initialising the renderer
  (an upstream renderer defect). The launcher never selects MobileGlues there and falls
  back automatically (Ironized Zink when Vulkan works); picking it by hand is blocked
  with an explanation. Upstream MobileGlues 2.0.1.1 still does not fix it;
  the ZyNova build carries a buffer-alignment fix patch, but it is not yet
  verified on a real device, so the block stays for now.
- Parameters live in Settings → Advanced settings (the MobileGlues page):
  - OpenGL version (default 4.0)
  - ANGLE backend (off by default)
  - multidraw order (only for rendering glitches)
- Config lives in `mobileglues/config.json` inside private storage; `/sdcard/MG` is untouched.
