<p align="center"><sub>
Languages: <a href="README.md">简体中文</a> · <b>English</b> · <a href="i18n/zh-Hant/README.md">繁體中文</a> · <a href="i18n/ja/README.md">日本語</a> · <a href="i18n/ko/README.md">한국어</a> · <a href="i18n/tr/README.md">Türkçe</a> · <a href="i18n/ru/README.md">Русский</a> · <a href="i18n/vi/README.md">Tiếng Việt</a> · <a href="i18n/th/README.md">ไทย</a> · <a href="i18n/de/README.md">Deutsch</a> · <a href="i18n/es/README.md">Español</a> · <a href="i18n/fr/README.md">Français</a> · <a href="i18n/uk/README.md">Українська</a> · <a href="i18n/pl/README.md">Polski</a> · <a href="i18n/pt-BR/README.md">Português (Brasil)</a> · <a href="i18n/ar/README.md">العربية</a> · <a href="i18n/fa/README.md">فارسی</a> · <a href="i18n/id/README.md">Bahasa Indonesia</a> · <a href="i18n/it/README.md">Italiano</a> · <a href="i18n/el/README.md">Ελληνικά</a> · <a href="i18n/ml/README.md">മലയാളം</a> · <a href="i18n/ur-Latn/README.md">Roman Urdu</a> · <a href="i18n/ro/README.md">Română</a> · <a href="i18n/bg/README.md">Български</a> · <a href="i18n/lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <a href="https://zzy89216-gif.github.io/ZyNova/">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/readme/header-dark.png">
    <img src="docs/assets/readme/header-light.png" width="600" alt="ZyNova">
  </picture>
  </a>
</p>

<p align="center">
  <b>A Minecraft: Java Edition launcher for Android</b><br>
  <sub>Built on ZalithLauncher2 · Unofficial · GPL-3.0 + Section 7 Additional Terms</sub>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/download/v28.7.5/ZyNova-28.7.5.apk"><img src="docs/assets/readme/download.png" width="680" alt="Download the latest stable APK (Android 8.0+)"></a>
</p>

<p align="center"><sub>
Latest stable <b>28.7.5</b> · Testing <a href="https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.11">28.7.11 (prerelease)</a> · Android 8.0+ · universal APK · <a href="https://github.com/zzy89216-gif/ZyNova/releases">All releases</a>
</sub></p>

<p align="center">
  <a href="https://zzy89216-gif.github.io/ZyNova/">Website</a> ·
  <a href="docs/en/README.md">Install guide</a> ·
  <a href="docs/en/README.md">User docs</a> ·
  <a href="meta/CHANGELOG.md">Changelog</a> ·
  <a href="https://discord.gg/dbHTApYNYJ">Discord</a> ·
  <a href="https://x.com/ZyNovaProject">X</a> ·
  <a href="https://afdian.com/a/hizzy">Sponsor</a> ·
  <a href="https://www.zalithlauncher.cn/">ZalithLauncher2</a>
</p>

<table align="center">
  <tr>
    <td align="center"><img src="docs/assets/readme/preview.jpg" width="380" alt="ZyNova home screen"><br><sub>Home screen</sub></td>
    <td align="center"><img src="docs/assets/readme/preview-ai.jpg" width="380" alt="ZyNova AI agent"><br><sub>AI agent</sub></td>
  </tr>
</table>

<p align="center">
  <img src="docs/assets/readme/features.png" width="860" alt="53 AI tools · 5 renderers · one-tap install">
</p>

## What it does

- **AI agent**: DeepSeek by default, 53 tools — install games / modpacks / mods, change settings, read logs, launch, control music
- **One-tap install**: resources and modpacks install in one step, with required dependencies resolved and downloaded automatically
- **Renderers**: MobileGlues / Ironized Zink / GL4ES / LTW-Turbo (experimental) / Krypton Wrapper / MobileGL (experimental), the latter four arm64 only; built-in Vulkan drivers Turnip / PanVK (Mali) / PurpleVK (Adreno)
- **System integration**: high refresh rate requests (90 / 120 / 144Hz) and one-tap entries for
  vivo / iQOO Game Cube, Xiaomi Game Turbo, OPPO / OnePlus / realme Game Space, Huawei / Honor Game Assistant,
  Samsung Game Booster, RedMagic / nubia Game Space and ASUS ROG Armoury Crate
- **Content and multiplayer**: favourites with local archive, music player, recent worlds and custom cards; Terracotta / PCL / Hongshi / Sakura multiplayer (PCL and Hongshi are experimental)
- **Plugins (experimental, since the 28.7.6 prerelease; not yet in stable)**: separately installed extension apps running in their own process — home cards, theme colors, own page and launcher events; Settings only has an enable switch, configuration lives in the plugin's own page, and enabling requires warning + lock-screen verification; they can never access account tokens or API keys. Since the 28.7.10 beta a plugin can take over the home screen (sidebar / launch button / top bar / background / layout; Download and Settings stay stock): JSON templates to copy and tweak, or Python for full customization — both are authoring styles inside an APK plugin. Includes the `skin_preview` 3D skin component (host-rendered current-account skin) and announcement notices (always / once, tap outside to dismiss). The plugin workshop opens from the small card at the top-left of Settings → Plugins; authors list via PR per [`plugins/README.md`](plugins/README.md) (one JSON per plugin). Both the installed and workshop lists support keyword search (name / description / package, plus author in the workshop). Base plugin capabilities are verified on a real device; home-screen takeover / Python are experimental and still being verified on devices. The protocol is not frozen and may change — enable third-party plugins with care. Since the 28.7.11 beta the workshop lists 0 plugins (both previous listings were removed); users with the "ZL2-style home (unofficial)" plugin installed revert to the default home on upgrade and get a one-time prompt suggesting uninstall. Also new: opening splash v7 and the new launch card with player model (new/old switch in Settings; new users default to new, upgrading users default to old; long-press the model for an opaque settings panel with swimming, spin jump, hands-up running/jumping, sitting, the “Friend’s wine” easter egg and idle variants, plus model sound effects on by default)
- **Data and network**: game data in public storage, logs in `/ZyNova/logs`; mirrors are used on demand and fall back to the official source

## Verify the APK

Release APKs are always signed with the same certificate. Check the SHA-256 with `apksigner verify --print-certs ZyNova-<version>.apk` (or `keytool -printcert -jarfile` without the SDK):

```
8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D
```

If the fingerprint does not match, do not install it; download again from [Releases](https://github.com/zzy89216-gif/ZyNova/releases).

## 📜 License

This project's code is licensed under **GPL-3.0 with Additional Terms under Section 7 (see LICENSE)** — see [LICENSE](LICENSE) for the full text.

**Additional terms** (adopted under [GPLv3 §7](https://www.gnu.org/licenses/gpl-3.0.html#section7)):

1. **Disclaimer (§7(a))**: the software is provided "as is" without warranty; you use it at your own risk, including risks to your accounts, saved games and device.
2. **Preserve notices (§7(b))**: redistribution must keep the copyright notices, license text and attributions; the legal notices in the app's About / Open source & compliance section and the original authors' attribution lines must not be removed.
3. **Modified versions (§7(c))**: must not include "zynovalauncher" or "ZNL" or a confusingly similar name; must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova （是zynova非官方修改版）; must not present themselves as the official version, must not connect to the official update source, and must change the package name and update address.
4. **No endorsement (§7(d))**: without permission, do not use the authors' names or the ZyNova name to endorse or promote a modified version or imply official cooperation.
5. **Trademark reserved (§7(e))**: rights in the "ZyNova" / "zynovalauncher" / "ZNL" names and icon are reserved; no trademark rights are granted; modified versions must change the icon. See [TRADEMARK.md](TRADEMARK.md) — note several unrelated products/companies in other fields also use the name "ZyNova"; this project is not affiliated with them and claims no worldwide exclusive rights.
6. **Indemnification (§7(f))**: if you offer your own warranty or assume liability when redistributing, you bear it yourself and indemnify the original authors.

The Additional Terms apply only to original material the maintainer owns or is authorized to license; they do not change upstream/third-party licenses, do not revoke or reduce rights obtained under GPL-3.0 (irrevocable when its conditions are met), grant no trademark rights (copyright and name/official status are independent), and do not retroactively revoke licenses for earlier versions. Scope and attribution are as stated in the published license files and source notices.



**Referenced open-source projects**

- Based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (GPL-3.0); portions originating from upstream remain available under GPL-3.0 from their original sources.
- Third-party components and their licenses: [THIRD_PARTY_NOTICES.md](meta/THIRD_PARTY_NOTICES.md) (including Terracotta: AGPL-3.0).

---

<p align="center"><sub>
<b>ZyNova — Context First. Less Steps.</b>
</sub></p>
