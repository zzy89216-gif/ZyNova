# Discord Social SDK

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Official Social SDK for experimental Discord Rich Presence; Application ID only, unauthenticated presence.

## Source and authors

- Source: <https://discord.com/developers/docs/social-sdk>
- Authors/copyright: Discord Inc.
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**专有（Discord 条款，禁再分发 SDK 本体）**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

SDK not in public repo; official CI injects AAR from private repo; without it feature disables and builds proceed.

## Modified or not

SDK unmodified; integration original.

## Where attribution lives

modules/ZalithLauncher/build.gradle.kts 注释；discord-presence 文档. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Proprietary; not in public repo, not redistributed; self-builds work without it.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
