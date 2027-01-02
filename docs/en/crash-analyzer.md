# Crash analysis

The crash screen shows a "What to do next" card for:

missing dependencies, mod load failure, duplicate mods, Java version, memory, renderer, corrupt files and missing classes.

It is heuristic; the log is authoritative.

## Renderer retry and diagnostic bundle (not in a stable release yet)

The following is implemented on a development branch and has not shipped in a stable release yet; the stable crash screen does not have these entries.

- When a crash looks renderer-related or is an unknown graphics crash, the crash screen offers "Retry with another renderer": it picks the next untried renderer that fits the instance and device, in the existing fallback order, and shows what it switches to and what was already tried. At most 2 automatic retries per instance. It applies to the next launch of that instance only and does not change your renderer setting.
- Clear non-renderer crashes (missing dependencies, memory, Java version, and so on) do not get this entry; follow the analysis result first.
- "Share diagnostic bundle" on the crash screen packs the game log, recent launcher logs, instance details (Minecraft / loader / Java / renderer / memory / mod list) and the analysis result into one zip via the system share sheet. Logs are redacted before packing; account tokens, AI keys and signing material are never included. Anything that could not be captured is stated as such in the bundle summary.
