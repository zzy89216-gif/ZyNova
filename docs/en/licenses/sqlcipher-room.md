# SQLCipher / Room

Back to the [Licenses directory](../licenses.md). This page covers one component ZyNova uses or ported, with source, license and usage stated item by item; anything unverified is said so, never invented.

## What it is

Encrypted database and Room persistence for accounts/sensitive data.

## Source and authors

- Source: <https://www.zetetic.net/sqlcipher/>
- Authors/copyright: Zetetic, LLC; Android Open Source Project
- Not affiliated with or endorsed by the original team (except this project itself and original components).

## License

**BSD-style (Zetetic) / Apache-2.0**

The license text governs; this page is a plain-language summary. Permissive licenses (MIT/BSD/Apache/Zlib/CC0/0BSD) mainly require keeping copyright and license text; Apache-2.0 adds patent grant and NOTICE duties; LGPL requires replaceable libraries and corresponding source; GPL/AGPL require corresponding source on distribution, AGPL also for network service.

## How ZyNova uses it

Local database.

## Modified or not

Upstream unmodified, consumed as a dependency; version per gradle/libs.versions.toml.

## Where attribution lives

sqlcipher_license.txt. Main component license texts are in-app under Settings, About and Plugins, Open source and compliance; `meta/THIRD_PARTY_NOTICES.md` is the master notice, synced with the in-APK copy.

## Redistribution basis and guardrails

Copyright and license text kept per its license; listed in-app. Unverified details are not invented; build files govern.

When redistributing ZyNova or a modified build, this component's notices and license text must be kept; upstream attribution must not be removed or obscured. Report missing attribution, license mismatch or unclear binary origin via issues: <https://github.com/zzy89216-gif/ZyNova/issues> — such reports outrank feature requests.
