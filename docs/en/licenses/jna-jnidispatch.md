# JNA / libjnidispatch.so

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

JNA native dispatch library for Java-to-native calls, inherited from upstream.

## Source and authors

- Source: <https://github.com/java-native-access/jna>
- Authors/copyright: JNA contributors
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**LGPL-2.1 or Apache-2.0（JNA 双许可，以上游为准）**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

libjnidispatch.so multi-ABI, loaded by JnaNatives.kt.

## Modified or not

Unmodified, inherited, identical to upstream blob per deps audit.

## Where attribution lives

meta/research/deps-audit.md. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Dual license per upstream; this page does not choose for upstream.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
