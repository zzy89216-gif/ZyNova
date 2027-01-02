# ZyNovaSimpleVoiceChat JNI 桥

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Original JNI bridge and rebuild scripts aligning only with public native signatures; no SVC code copied.

## Source and authors

- Source: <https://github.com/zzy89216-gif/ZyNova/tree/main/modules/ZyNovaSimpleVoiceChat>
- Authors/copyright: ZyNova contributors
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**GPL-3.0 + 第七条附加条款**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

jni/ and build.sh pinning upstream URLs/SHA-256; AArch64 API 21 NDK r25c; 16KB pages unverified.

## Modified or not

Original code.

## Where attribution lives

modules/ZyNovaSimpleVoiceChat/README.md. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Failure keeps use_natives=false; server voice port required; old mods fall back to pure Java.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
