# CI build

- Push to main: `build_apk.yml` builds the **universal** APK (the only flavor).
- Docs-only pushes **do not trigger a build**: `paths-ignore` covers `**.md`, `docs/**`, `LICENSE` and the issue templates;
  run it by hand via Actions → **Build ZyNova APK** → *Run workflow*.
- Release: `release_ci.yml` calls `build.yml` and uploads `ZyNova-<version>.apk` and `mapping.universal.zip`.
- Cache cleanup: `cache_cleanup.yml` deletes Actions build caches older than 2 days every day
  (it can be triggered manually with a custom number of days); it only removes caches, never Release assets or workflow runs.
- Artifact path is `apk/<flavor>/release/`, not the old `apk/release/`.
