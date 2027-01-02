# frp / frpc（樱花定制构建）

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

SakuraFrp tunnel client mapping local ports for multiplayer, 0.51.0-sakura-15.1 custom build.

## Source and authors

- Source: <https://github.com/fatedier/frp>
- Authors/copyright: The frp Authors; SakuraFrp build
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**Apache-2.0**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Unmodified prebuilt libfrpc.so four ABIs run locally; no built-in keys, user key encrypted via Keystore.

## Modified or not

Binary/protocol unmodified; custom parts are SakuraFrp node protocol and DKC.

## Where attribution lives

meta/THIRD_PARTY_NOTICES.md 3.1 节；apache_license_2.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Apache-2.0: keep license/notices; corresponding source frp upstream.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
