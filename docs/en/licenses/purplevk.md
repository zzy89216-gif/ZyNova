# PurpleVK

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Built-in Vulkan driver for Qualcomm Adreno, T-31v2 (Mesa 27.0.0-devel), Android 11+, experimental.

## Source and authors

- Source: <https://github.com/MrPurple666/purple-turnip>
- Authors/copyright: Mesa contributors; Turnip build MrPurple666
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**上游未声明许可证（底层 Mesa 以 MIT 为主）**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Unmodified prebuilt libvulkan_purple.so arm64 only.

## Modified or not

Unmodified.

## Where attribution lives

meta/THIRD_PARTY_NOTICES.md 2.8 节. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Honestly: upstream declares no license; underlying Mesa mostly MIT; credit and Mesa notices kept. Maintainer is confirming authorization; not claimed until confirmed.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
