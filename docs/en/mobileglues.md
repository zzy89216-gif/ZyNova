# MobileGlues

- Desktop OpenGL translated onto the device GLES stack.
- **Do not use it on Minecraft 26.3 and later**: this combination crashes while initialising the renderer
  (an upstream renderer defect). The launcher blocks the launch and explains why; switch
  to Ironized Zink if you picked it by hand. Upstream MobileGlues 2.0.1.1 still does not fix it, so
  upgrading MobileGlues does not help.
- Parameters live in Settings → Advanced settings (the MobileGlues page):
  - OpenGL version (default 4.0)
  - ANGLE backend (off by default)
  - multidraw order (only for rendering glitches)
- Config lives in `mobileglues/config.json` inside private storage; `/sdcard/MG` is untouched.
