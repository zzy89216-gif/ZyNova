# Crash analysis

The crash screen shows a "What to do next" card for:

missing dependencies, mod load failure, duplicate mods, Java version, memory, renderer, corrupt files and missing classes.

It is heuristic; the log is authoritative.

## Renderer retry and diagnostic bundle (not in a stable release yet)

The following is merged into the development mainline and has not shipped in a stable release yet; the stable crash screen does not have these entries.

- When a crash looks renderer-related or is an unknown graphics crash, the crash screen offers "Retry with another renderer": it picks the next untried renderer that fits the instance and device, in the existing fallback order, and shows what it switches to and what was already tried. At most 2 automatic retries per instance. It applies to the next launch of that instance only and does not change your renderer setting.
- Clear non-renderer crashes (missing dependencies, memory, Java version, and so on) do not get this entry; follow the analysis result first.
- "Share diagnostic bundle" on the crash screen packs the game log, recent launcher logs, instance details (Minecraft / loader / Java / renderer / memory / mod list) and the analysis result into one zip via the system share sheet. Logs are redacted before packing; account tokens, AI keys and signing material are never included. Anything that could not be captured is stated as such in the bundle summary.

## Plain-language error dictionary expansion (not in a stable release yet)

The following is merged into the development mainline and has not shipped in a stable release yet.

- The local dictionary now backs one global entry point: both the crash screen and the
  global error dialog run the same local rules first, turning raw errors into
  "cause + fix", fully on-device with no network needed.
- Newly recognized: network unreachable, certificate validation failure, login expired /
  rejected, out of storage, permission denied, file not found, checksum mismatch,
  native library load failure, Vulkan initialization failure, shader compilation failure,
  loader / game version mismatch, and stack overflow. The existing rules (missing
  dependencies, mod load failure, duplicate mods, Java version, memory, renderer,
  corrupt files, missing classes) remain.
- AI only handles what the dictionary does not: a dictionary hit shows the conclusion
  directly without pushing AI; only a miss suggests pasting the original error into the
  AI assistant (requires network, only when you choose to). Nothing connects automatically.
