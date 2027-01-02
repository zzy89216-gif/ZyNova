# LAME + minimp3（语音自编库）

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

MP3: LAME 3.100 encodes, minimp3 decodes, combined liblame4j.so for recording.

## Source and authors

- Source: <https://lame.sourceforge.io/>
- Authors/copyright: LAME Project; minimp3 authors
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**LGPL-2.0-or-later / CC0-1.0**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Arm64 only; LAME unmodified, minimp3 header compiled in.

## Modified or not

Upstream unmodified.

## Where attribution lives

modules/ZyNovaSimpleVoiceChat/licenses/lame-COPYING.txt、minimp3-LICENSE.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Per-library: LAME LGPL text/source/relink notes; minimp3 CC0 no attribution duty, provenance kept.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
