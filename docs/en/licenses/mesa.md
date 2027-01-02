# Mesa (Zink / Kopper)

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Engine behind Ironized Zink: Mesa Zink Gallium driver and Kopper layer, Mesa 23.0.4.

## Source and authors

- Source: <https://mesa3d.org/>
- Authors/copyright: Brian Paul and the Mesa contributors
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**MIT 为主（SGI-B、Khronos、Boost）**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Unmodified prebuilt libraries four ABIs via AAR, from AngelAuraMC mesa_zink_kopper build.

## Modified or not

Unmodified.

## Where attribution lives

meta/THIRD_PARTY_NOTICES.md 2.5 节；mesa_licenses.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Main MIT, GLX client SGI-B, headers Khronos, C11 threads Boost; must not be called MesaGL.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
