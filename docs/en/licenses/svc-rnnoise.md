# RNNoise（语音自编库）

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

RNNoise 0.2 denoising as librnnoise4j.so.

## Source and authors

- Source: <https://jmvalin.ca/demo/rnnoise/>
- Authors/copyright: Xiph.Org
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**BSD-3-Clause**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Arm64 only; float weights stripped via upstream int8 quantization.

## Modified or not

Weight stripping only; algorithm unchanged.

## Where attribution lives

modules/ZyNovaSimpleVoiceChat/licenses/rnnoise-COPYING.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

BSD-3-Clause; denoising not fully device-verified.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
