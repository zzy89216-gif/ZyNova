# 插件系统与工坊

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Experimental plugins: third-party APKs in separate processes, home-screen and UI entry takeover; one JSON per workshop listing, CI checks package/fingerprint, currently 0.

## Source and authors

- Source: <https://github.com/zzy89216-gif/ZyNova/tree/main/plugins>
- Authors/copyright: ZyNova contributors; 插件作者各自
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**GPL-3.0 + 第七条（宿主）/ 插件各自许可证**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Host original; plugins separate APKs never injected; warning plus lock-screen verification bound to package/fingerprint, no central review.

## Modified or not

Original; protocol unfrozen, experimental.

## Where attribution lives

plugin 与 plugin-development 文档；plugins/README.md. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Tokens/AI keys/signing never in protocol; residual risks documented with mitigations.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
