# Renderer overview

| Renderer | Status | Best for |
|---|---|---|
| Auto | default | You do not want to choose: picked by device capability + Minecraft version |
| MobileGlues | recommended | Most devices (1.17 and newer) |
| Ironized Zink | optional | Desktop OpenGL 4.x / shaders when the Vulkan driver works |
| GL4ES | fallback | Older versions (1.16 and older) / unusual devices |
| LTW | experimental | arm64 only, if you accept the risk |

- **"Auto" is not a real renderer**: it first drops candidates the device cannot run, that do not support the
  version, or that are known to crash; then it scores the rest by device capabilities, what each renderer is for,
  and previous launch results, and takes the highest score. Combinations that keep crashing get penalised and are
  avoided on the next launch. No benchmarks, no scoring runs.
- Switch under **Settings → Renderer**. After selecting a concrete renderer, **tap its status card** to open
  that renderer's detailed settings page.
- **MobileGlues is not usable on Minecraft 26.3 and later** (it crashes on startup; an upstream renderer
  defect). Auto avoids it, a manual choice is blocked with an explanation, so use Ironized Zink or Auto
  instead. Upstream MG 2.0.1.1 still does not fix it.
  on those versions.
- Do not stack multiple renderer plugins.
- Ironized Zink is built in — no renderer plugin needed; its OpenGL version and presets are independent (see `renderers.md`).
