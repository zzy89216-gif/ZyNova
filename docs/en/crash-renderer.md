# Renderer-caused crashes

- Launch already falls back by Minecraft version + device capability; if it still crashes, check the log for the renderer actually used;
- Minecraft 26.3+: Ironized Zink (requires Vulkan); older versions: MobileGlues (1.17–26.2, GLES 3.2+) / GL4ES (old versions);
- without Vulkan, Ironized Zink cannot run and is skipped automatically;
- disable shaders;
- do not stack renderer plugins;
- if an experimental renderer (LTW-Turbo / MobileGL) crashes, switch back to a built-in renderer;
- if tapping launch shows an error message instead of crashing, follow it and check the instance files and log.
