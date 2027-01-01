# Downloads and tasks

- Every install task appears in the thin top progress bar; tap it for title, step, progress, speed and cancel
  (one row per task when several run at once).
- Games, modpacks and resources share one queue and **several can run together**: starting another download or
  install does not wait for the previous one, and every task has its own progress, speed and cancel button —
  cancelling or failing one never affects the others.
- You can start tasks from each of these places: the game download page, the modpack pages, resource detail pages,
  the quick download on the favorites page when entered from version management, and under "Version settings → Resources".
- Tapping the same version twice never does nothing silently, and it is no longer treated as a crash: if it is
  already downloading or installing you get a **readable notice** that nothing new was started and where the
  progress is. The game install button itself is disabled while that install session runs and re-enables when
  it ends. Resource download rows are not disabled per session yet, but a second tap still only shows the notice.
  A version that is already installed says so.
- Cancel also cancels the real installer, not just the UI; the task state resets afterwards instead of
  getting stuck on "installing".
- These tasks **keep running in the background**: leaving the download page, switching apps or rotating the
  screen does not interrupt them, and the task panel still shows progress when you come back.
- **Completion and input prompts pop up on any screen**: install-success notices, the modpack version-name prompt
  and the mobile-data / notification permission reminders appear wherever you are, and leaving the download page
  does not cancel or suspend an install.
- **An interrupted install recovers safely**: installs keep a recovery record, so if the launcher is killed by
  the system the next start cleans up a half-finished new install, restores the old json / jar for an overwrite
  install, or cleans up modpack leftovers and asks you to reinstall. Resource files are written to `.part` and
  then renamed, so no half-written jars are left behind.
- **Importing a local modpack** also runs in this queue and **can run alongside other downloads / installs**; see [install-modpack.md](install-modpack.md) for the steps.
- **One-tap download / install**: when you open the resource pages from "Version settings → Resources", mods, resource
  packs, shaders and worlds get a download button on their card; one tap installs that version plus its **required
  dependencies** into the current instance, with no detour through the details page. Modpack version lists work the
  same way — one button per row installs that version directly.
- **Quick download on favorites only appears when entered from version management** (the target instance is clear;
  one tap installs into it, required dependencies included). From Home, the download center and other entries it is
  hidden and the page is for browsing — tap a card to pick a version and instance. The button next to the ♥ on a
  modpack search result installs the latest compatible version directly.
- The "installed" marker on resource details **refreshes after an install** — no need to leave and re-enter. When filters
  match no version you get an empty state with "Show all versions"; an empty search can be retried directly.
- **Install history is kept**: when an install finishes, one record is stored (kind, start / end time, duration,
  result — success / failed / cancelled, with the reason on failure), up to 20 records. After a launcher restart
  the AI can still answer "what was the last install".
- **BBSMC source (experimental)**: BBSMC results do not appear when resource downloads are set to "All"; select BBSMC as the source to search it, and items are labelled "Source: BBSMC". Direct-link packages download in-app; packages labelled as cloud-drive open the cloud drive to download, then you import the file locally — the cloud drive is not bypassed. Source labelling implies no recommendation or authorization. BBSMC support is currently experimental and may have many bugs; please report them as issues in the repository.
- When every download source fails, the app lists what went wrong for each source and suggests checking the network or
  switching the mirror on/off.
