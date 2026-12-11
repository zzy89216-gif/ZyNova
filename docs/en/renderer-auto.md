# Auto renderer

- Behaviour: on every launch it first drops candidates that the device cannot run, that do not support the game version, or that are known to crash on it; then it **scores** the rest and picks the highest:
  - device capabilities: OpenGL ES version, Vulkan hardware and API level, low-RAM devices;
  - what each renderer is for: MobileGlues runs directly on the device GLES driver (cheapest), Ironized Zink needs Vulkan, GL4ES targets older versions / weak devices;
  - **previous launch results**: Auto remembers how each "device + Minecraft version + renderer" combination went. Successes add points, failures subtract (recent failures only, and halved when there is also a success), so after a renderer crashes repeatedly Auto switches to a usable candidate on the next launch without you changing any setting.
- It does not benchmark, does not use the network, and never writes back to your settings — each instance keeps its own configuration.
- The log shows every candidate's score and the reason it was picked (`Auto candidate ...` / `Auto renderer picked ...`).
- If nothing matches (e.g. a version outside every candidate's range), it falls back to the first version-compatible renderer and logs a warning instead of failing the launch.
- **Combinations known to crash are avoided**: for example MobileGlues crashes on startup on Minecraft 26.3
  and later (an upstream renderer defect; MG 2.0.1.1 still does not fix it), so Auto never picks it, and a
  manual choice falls back to a usable renderer by the same logic. The renderer list in instance settings
  marks it as incompatible.
- If the current renderer still matches a "known to crash" rule, a dialog explains why and offers
  **Launch anyway** so the user can decide explicitly.
- LTW is experimental and excluded from auto selection.
- To see what the last launch used, search the launcher log for `Auto renderer picked ...` (see [Viewing and uploading logs](logs-upload.md) for the log viewer).
