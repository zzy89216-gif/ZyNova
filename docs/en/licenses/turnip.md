# Turnip

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Built-in Vulkan driver, Mesa Freedreno for Qualcomm Adreno.

## Source and authors

- Source: <https://docs.mesa3d.org/drivers/freedreno.html>
- Authors/copyright: Mesa contributors
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**MIT (Mesa)**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

libvulkan_freedreno.so shipped; falls back on GPU mismatch.

## Modified or not

Unmodified.

## Where attribution lives

meta/THIRD_PARTY_NOTICES.md 2.5 节. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

MIT: keep Mesa notices.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
