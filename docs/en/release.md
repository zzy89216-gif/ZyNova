# Publishing a release

The full procedure (and its pitfalls) lives in `AGENTS.md`, section 4:

1. Only edit `modules/ZalithLauncher/gradle.properties`: `launcher_version_name` (the in-APK version) and
   `launcher_version_code`;
2. Sync the docs: `meta/CHANGELOG.md`, `AGENTS.md`, `meta/HANDOFF.md`, `docs/` (zh and en pairs),
   `README.md` (Chinese, primary) / `README_EN.md` (English), the localized intro pages `i18n/*/README.md`, and the
   official website in `website/` (see `AGENTS.md`, section 4, step 7);
3. Wait for the push build to go green (docs-only pushes do not trigger a build);
4. Create the Release (`target_commitish` must be the **full 40-character SHA**; tick `prerelease` for a
   beta), which triggers the release build and uploads the assets automatically;
5. Verify all 6 assets are `uploaded`: the universal `ZyNova-<version>.apk` (the only package the
   website and intro pages link), the per-ABI `ZyNova-<version>-arm64-v8a.apk` / `-armeabi-v7a.apk` /
   `-x86.apk` / `-x86_64.apk` packages (Release assets only), and `mapping.universal.zip`.
   Stable releases do not tick `prerelease`.

- **The release name may carry a suffix; the APK filename only takes the numeric part**: version name
  `X.Y.Z` without a suffix, release title `X.Y.Z (beta)`;
- A published tag is never overwritten or rewritten; ship a bug fix by bumping the version;
- **Every release gets a release branch (maintainer decision, 2026-12-24)**: betas and stable releases alike create `release/v<version>` from the release commit and push it; branches are never deleted, including after merging into `main`. See [Version history and release branches](version-history.md);
- **Pre-releases are always kept** (maintainer requirement, 2026-12): once a pre-release / beta is published,
  its Release and tag stay on the Releases page and are **never deleted**. Turning it into a stable release
  means bumping the version and publishing a stable Release with the new version; the old pre-release stays as is.
- Deleting an old Release / tag is only for the "**re-publish the same version**" case: wait for its build to
  finish first, otherwise the release workflow recreates it, and delete both the Release and the tag
  (AGENTS.md, section 4, step 2).
