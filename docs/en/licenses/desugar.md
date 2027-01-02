# Desugar JDK Libs

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Desugaring library running newer Java APIs on older Android; Classpath Exception permits linking/distribution with the app.

## Source and authors

- Source: <https://github.com/google/desugar_jdk_libs>
- Authors/copyright: The Android Open Source Project
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**GPL-2.0 with Classpath Exception**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Build/runtime compatibility.

## Modified or not

Upstream unmodified, consumed as a dependency; version per gradle/libs.versions.toml.

## Where attribution lives

应用内开源许可列表. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Copyright and license text kept per its license; listed in-app. Unverified details are not invented; build files govern.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
