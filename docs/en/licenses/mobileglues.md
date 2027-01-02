# MobileGlues

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Built-in default renderer, version 2.0.1.1, translating desktop OpenGL to mobile graphics paths.

## Source and authors

- Source: <https://github.com/MobileGL-Dev/MobileGlues>
- Authors/copyright: MobileGL-Dev
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**LGPL-2.1**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Independent libmobileglues.so for four ABIs, built by ZyNova from upstream e341beb plus one patch; only config keys native code reads are written.

## Modified or not

One change: alignment query never returns 0, preventing 26.3+ divide-by-zero; patch public, not device-verified, 26.3+ block stays. Plugin builds blocked on 26.3+.

## Where attribution lives

meta/THIRD_PARTY_NOTICES.md 2.1 节；mobileglues_license.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

LGPL-2.1: replaceable .so; corresponding source is upstream plus patch.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
