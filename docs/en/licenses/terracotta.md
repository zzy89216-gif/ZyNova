# Terracotta

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Terracotta P2P multiplayer, standalone Gradle module, libterracotta.so plus upstream VPN service and JNI.

## Source and authors

- Source: <https://github.com/burningtnt/Terracotta>
- Authors/copyright: Burning_TNT
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**AGPL-3.0**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Prebuilt library four ABIs as-is; module holds only upstream interface code.

## Modified or not

No binary modification.

## Where attribution lives

meta/THIRD_PARTY_NOTICES.md 4 节；terracotta_license.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

AGPL-3.0 heaviest duties: full text and copyright; modified redistribution or network service needs corresponding source; unmodified, so upstream is the source.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
