# Build and release

> Full release steps (signing, Secrets, Release flow) live in `meta/HANDOFF.md` section 12;
> this page only covers the day-to-day build entry points.

## Local build

Requires JDK 17 + Android SDK/NDK.

```bash
./gradlew ZalithLauncher:assembleRelease
```

There is one flavor:

- `universal`: ABI splits produce the universal package (all 4 ABIs) plus arm64-v8a / armeabi-v7a / x86 / x86_64 per-ABI packages.

Output path:

```
modules/ZalithLauncher/build/outputs/apk/universal/release/ZyNova-<version>.apk (universal)
modules/ZalithLauncher/build/outputs/apk/universal/release/ZyNova-<version>-<abi>.apk (per-ABI)
```

## CI

- Push to `main`: `.github/workflows/build_apk.yml` builds all architectures (universal + per-ABI packages);
- Publishing a Release: `.github/workflows/release_ci.yml` calls `build.yml` to upload 6 assets (universal + 4 per-ABI packages + mapping).

## Before a release

1. Bump the version in `modules/ZalithLauncher/gradle.properties` (name + code);
2. Sync `meta/CHANGELOG.md` / `meta/HANDOFF.md` / `README*.md` / `docs/`;
3. Privacy scan;
4. Wait for green CI;
5. Create the Release following `meta/HANDOFF.md` section 12.

> Published tags are never overwritten; a bug fix always bumps the version.
