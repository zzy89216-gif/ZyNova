# LTW-Turbo

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Experimental renderer, maintained LTW fork, desktop OpenGL to host OpenGL ES with fixed-pipeline emulation and GLSL conversion, v1.0.3-preview.1.

## Source and authors

- Source: <https://github.com/gaowan-u/LTW-Turbo>
- Authors/copyright: MathCode (gaowan-u); 原 LTW artDev, SerpentSpirale, CADIndie
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**LGPL-3.0**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Unmodified prebuilt libltw_turbo.so arm64 only from upstream release; only env vars native reads.

## Modified or not

Binaries unmodified.

## Where attribution lives

meta/THIRD_PARTY_NOTICES.md 2.3 节；ltw_turbo_license.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

LGPL-3.0: replaceable .so; corresponding source upstream commit; experimental.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
