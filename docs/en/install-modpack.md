# Installing modpacks

1. Download → Modpacks.
2. Pick a Modrinth or CurseForge project and version.
3. Installation creates a new instance and resolves dependencies.
4. The first launch may download more libraries.
5. **On a search result card**, right next to the ♥, there is a download button: one tap fetches the project's latest
   version and starts installing, with no detour through the details page. It works from the home screen resource center
   and from "Version settings → Resources" alike.
6. Every row in the version list also has an install button (same as the mod pages): one tap installs that version;
   reminders about mobile data or notification permission still appear once, then the install starts.

Tapping the same modpack version again never starts a duplicate; a notice says it is already downloading /
installing, and progress plus cancel live in the top task bar.

Modpacks are not regular resources; do not use the resource install path.

## Importing a local modpack

1. Download → Modpacks, then the import button at the top right, and pick an archive
   (.mrpack, .zip, .curseforge and so on).
2. The launcher unpacks it, asks for an instance name (this prompt appears on any screen), then starts importing.
3. Importing runs as a **background task**: you can leave the page or switch apps, and the progress
   is still in the task panel when you come back.
4. To stop it, cancel from the task panel; no half-finished instance is left behind.
5. If the process is killed by the system, the next start cleans up the leftovers and asks you to import again.

Supported formats include Modrinth (.mrpack), CurseForge, MultiMC / Prism and HMCL exports.
Unsupported archives tell you why up front instead of failing halfway through.

## Pre-import check (Modpack Doctor, not in a release yet)

> This feature is merged into the development mainline but **not yet in a
> release** (the current release is still 28.9.9), so not seeing the report
> in the release build is expected.

When importing a local modpack, after unpacking and recognizing the format
but before installing, the launcher runs a check and shows a report:

- Format (Modrinth / CurseForge / MultiMC / MCBBS), Minecraft version, mod loader;
- Required Java version inferred from the Minecraft version (unknown versions
  are reported as unknown, never guessed);
- Duplicate mods/files, required files without a download link, invalid links;
- Download link probing: at most 60 links, 5 seconds each, 30 seconds total.
  One unreachable link is recorded on its own and never blocks the whole
  import; unchecked links are counted in the report.

The verdict is one of: no problems / installable with risks / likely to fail.
You decide whether to continue or cancel; the check never blocks you by
itself. Completely unsupported packs still use the original error.
Online modpack downloads do not run this check yet.
