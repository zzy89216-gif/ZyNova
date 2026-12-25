# Auto renderer

The "Auto" renderer has been removed. Users who had Auto selected are migrated to
MobileGlues on upgrade, for both global and per-version configuration, but that is
only the default choice: every launch checks both Minecraft version compatibility
and device capability (GLES version, Vulkan availability). If the selected renderer
cannot run — for example MobileGlues on Minecraft 26.3 and later, below 1.17, or
on a device with GLES under 3.2 — launch falls back automatically to a renderer
that can run, in the order Krypton Wrapper → Ironized Zink → GL4ES → MobileGlues,
with experimental renderers only as a last resort. The fallback affects only that
launch, never rewrites your settings, and never blocks startup; pre-launch check
failures show an error message instead of crashing. See the
[renderer overview](renderers-overview.md) for guidance.
