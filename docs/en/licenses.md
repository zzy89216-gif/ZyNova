# Licenses & third-party notices

ZyNova is open source. **You, your friends and anyone who gets the APK may read, modify and redistribute it** —
which is exactly why this page has to be explicit about whose code is whose, under which licence,
and what you are allowed to do with it.

## 1. The project itself

This project's code is licensed under **GPL-3.0 with Additional Terms under Section 7 (see LICENSE)** — full text in [`LICENSE`](https://github.com/zzy89216-gif/ZyNova/blob/main/LICENSE) in the repo root, also readable in-app under Settings → About & Plugins → Open source & compliance.

**Additional terms** (adopted under [GPLv3 §7](https://www.gnu.org/licenses/gpl-3.0.html#section7)):

1. **Disclaimer (§7(a))**: the software is provided "as is" without warranty; you use it at your own risk, including risks to your accounts, saved games and device.
2. **Preserve notices (§7(b))**: redistribution must keep the copyright notices, license text and attributions; the legal notices in the app's About / Open source & compliance section and the original authors' attribution lines must not be removed.
3. **Modified versions (§7(c))**: must not include "zynovalauncher" or "ZNL" or a confusingly similar name; must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova （是zynova非官方修改版）; must not present themselves as the official version, must not connect to the official update source, and must change the package name and update address.
4. **No endorsement (§7(d))**: without permission, do not use the authors' names or the ZyNova name to endorse or promote a modified version or imply official cooperation.
5. **Trademark reserved (§7(e))**: rights in the "ZyNova" / "zynovalauncher" / "ZNL" names and icon are reserved; no trademark rights are granted; modified versions must change the icon. See [TRADEMARK.md](../../TRADEMARK.md) — note several unrelated products/companies in other fields also use the name "ZyNova"; this project is not affiliated with them and claims no worldwide exclusive rights.
6. **Indemnification (§7(f))**: if you offer your own warranty or assume liability when redistributing, you bear it yourself and indemnify the original authors.

The Additional Terms apply only to this project's original material; upstream ZalithLauncher2 and third-party components remain under their own licenses.



**Referenced open-source projects**

- Maintained from [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (upstream site: [zalithlauncher.cn](https://www.zalithlauncher.cn/)); ZyNova is an **unofficial modified build**, and portions originating from upstream remain available under GPL-3.0 from their original sources.
- The copyright notices of Zalith Launcher 2 / Fold Craft Launcher / PojavLauncher are kept in each source file header and in the third-party notice (`LICENSE` carries only the ZalithLauncher2 attribution).

In plain words:

- Use it, change it, hand it to others — freely;
- But **whatever you distribute must also be open source** (GPL-3.0) and must keep the licence and copyright notices;
- You **cannot** turn it into a closed-source product and sell it.

## 2. Third-party components

The main-component list with per-component copyright is in
[THIRD_PARTY_NOTICES.md](https://github.com/zzy89216-gif/ZyNova/blob/main/meta/THIRD_PARTY_NOTICES.md);
in-app, Settings → About & Plugins → Open source & compliance lets you open the main components' licence texts.

The 6 built-in renderers and 3 Vulkan drivers, plus the multiplayer components — the ones that matter most:

| Component | Licence | Notes |
|---|---|---|
| **MobileGlues** (renderer) | LGPL-2.1 | Shipped as a separate `.so`, unmodified; replaceable with your own build |
| **Ironized Zink** (renderer) | GPL-3.0 | Mesa Zink + Kopper (Mesa is mostly MIT); binaries unmodified |
| **GL4ES** (renderer) | MIT | Unmodified |
| **LTW-Turbo** (renderer, experimental) | LGPL-3.0 | Unmodified; arm64-v8a only |
| **Krypton Wrapper** (renderer) | MIT | Unmodified; arm64-v8a only |
| **MobileGL** (renderer, experimental) | LGPL-3.0 | Unmodified; arm64-v8a only, OpenGL 4.6 dual backend |
| **Turnip** (Vulkan driver) | MIT (Mesa) | Unmodified |
| **PanVK** (Vulkan driver) | Mostly MIT (Mesa) | Unmodified; arm64-v8a only, Arm Mali, Android 12+ |
| **PurpleVK** (Vulkan driver) | Underlying Mesa mostly MIT; upstream repository declares no licence | Unmodified; arm64-v8a only, Qualcomm Adreno, Android 11+; upstream credits and Mesa notices preserved |
| **frpc** (SakuraFrp client) | Apache-2.0 | SakuraFrp build, unmodified; bundles no accounts or keys |
| **Terracotta** (multiplayer) | **AGPL-3.0** ⚠️ | See the next section — the strictest licence here |
| **Simple Voice Chat Android natives** (experimental, built by ZyNova) | libopus / RNNoise / SpeexDSP = BSD-3-Clause; LAME = LGPL-2.0-or-later; minimp3 = CC0-1.0; JNI bridge is original ZyNova code under GPL-3.0 + Section 7 terms | Simple Voice Chat itself has no licence file (all rights reserved); ZyNova copies none of its code or native libraries and is only interface-compatible; per-library list and texts in `modules/ZyNovaSimpleVoiceChat/` |
| **HMCL** | GPL-3.0 | Six bundled source files, copyright headers kept; see notice §1.3 |
| **PojavLauncher** | See notice §1.4 | Launch backend from the PojavLauncher lineage, file headers kept |
| **PCL / PCL-CE / PCL-FE** | Reference & protocol interop | PCL2 implementation referenced; interop with PCL-CE nodes and PCL-FE room-code format; see notice §1.5 |

## 3. Terracotta is AGPL-3.0 (the one to be careful about)

`libterracotta.so` is licensed under **AGPL-3.0**, which goes further than GPL-3.0:

- Distribution (including after modification) must include the licence text and copyright notice — already bundled and readable in-app;
- **If you modify it**, redistribution requires **publishing your modified source**;
- Even **providing its functionality over a network** triggers the source-offer obligation.

How this project handles it: the binary is **shipped as-is, with no modification**, together with
the upstream interface code only. So "the corresponding source" is simply the upstream repository:
<https://github.com/burningtnt/Terracotta>. You do not need anything from the ZyNova team — just comply with AGPL-3.0.

## 4. What you may do

| What you want | Allowed? |
|---|---|
| Install and play it yourself | ✅ Yes, freely |
| Modify it for yourself | ✅ Yes, freely |
| Send your modified build to friends | ✅ Yes, but ship the source and licence with it |
| Bundle it into your own modpack / distribution | ✅ Yes, same obligations: keep it open and keep the credits |
| Charge for it / add ads | ⚠️ You may charge, but **the code must stay open** and users must keep the right to redistribute |
| Closed-source commercial use | ❌ Not allowed |

## 5. Credits and trademarks

- Minecraft is a trademark of Mojang Synergies AB. This project is **not affiliated** with Mojang or Microsoft.
- This project is **not affiliated** with, and not endorsed by, ZalithLauncher, Fold Craft Launcher,
  PojavLauncher, MobileGlues, Ironized Zink, GL4ES, LTW-Turbo, Krypton Wrapper, MobileGL, Turnip, PanVK, PurpleVK, Terracotta or SakuraFrp.
- All third-party credits are preserved; none were removed or replaced.

## 6. Reporting a licensing problem

If you believe a component here is handled incorrectly (missing credit, licence mismatch, unclear binary
provenance), please open an issue: <https://github.com/zzy89216-gif/ZyNova/issues>.
Such reports take priority over feature requests.

## 7. Checklist before any public release (Douyin / Bilibili / group shares)

Because the app is now promoted publicly, shipping it counts as **real distribution**. Everything below is mandatory:

| # | Requirement | Status |
|---|---|---|
| 1 | Ship the **full GPL-3.0 LICENSE** (additional terms + full GPL-3.0 text) and copyright notices | ✅ `LICENSE` in the repo, readable in-app |
| 2 | Provide the **complete corresponding source** (GPL/AGPL) | ✅ public repo <https://github.com/zzy89216-gif/ZyNova> |
| 3 | Ship **third-party notices** (components + licences + copyright) | ✅ `meta/THIRD_PARTY_NOTICES.md`, also bundled in `assets/licenses/` |
| 4 | Every third-party licence **full text** reachable | ✅ in-app: Settings → About & Plugins → Open source & compliance |
| 5 | **AGPL-3.0** (Terracotta) called out, binary unmodified | ✅ notices §4 + prominent note on the About & Plugins page |
| 6 | LGPL components stay **replaceable** (separate `.so`, no static linking) | ✅ MobileGlues / LTW-Turbo / MobileGL / sora-editor are separate libraries |
| 7 | Never remove or replace upstream **credits and copyright headers** | ✅ kept in source headers and `LICENSE` |
| 8 | No implied **endorsement** by upstream projects' names/trademarks | ✅ README and the in-app unofficial notice say so |

> Pre-release self-check: `grep -rIl "ghp_\|BEGIN .*PRIVATE KEY" .` to make sure no secrets ship in the package.
> A public release should include at least the APK, this checklist and `meta/THIRD_PARTY_NOTICES.md`.

## 8. First-launch terms and region limits

On first launch (when not yet accepted, age group not confirmed, or the terms version changed substantively) **three merged documents** are shown; ordinary updates do not re-show them. each must be
**scrolled to the bottom and ticked individually** before continuing:

| # | Document | Key points |
|---|---|---|
| 1 | EULA + Privacy Policy | GPL-3.0 with Additional Terms under Section 7 (see LICENSE), no Mojang affiliation, bring your own account, no warranty/disclaimers, local-only data, **no ID collection**, permission usage |
| 2 | Third-party open-source notice + risk disclosure | **Renders the bundled `meta/THIRD_PARTY_NOTICES.md` verbatim** (same file as the repo) plus risk disclosure; AGPL/LGPL highlighted |
| 3 | Tutorial + regions & governing law | Five quick-start steps, key points for your region (59 countries/regions covered; e.g. PIPL / CCPA·COPPA / PIPA / APPI / 152-FZ), full consequences outside covered regions |

Then choose an age group:

- **Under 18** (self-reported age group, not identity verification): in mainland China, launching is limited to **Friday, Saturday, Sunday and statutory holidays, 20:00–21:00, excluding makeup workday weekends**; after the holiday data expires, every day only 20:00–21:00. Other regions require guardian consent per local law, with no such window. Regional minor ages in the legal text (13/14/15/16) are data-consent ages, a different concept from the launcher's 18-year age group.
- **18 or older**: no limit.

**Available regions**: 59 countries/regions (including China, the United States, South Korea, Japan and Russia).
Anywhere else shows "This product is not available in your region" with a single **Exit** button (safe exit, never a fake crash); if region detection fails (empty country code and timezone lookup fails), access is allowed by default.

**Re-consent**: the terms version is **independent of the app version** and only advances when the legal text changes **substantively**. App updates, system-language changes and timezone changes no longer force re-acceptance. When the terms do change, existing users re-read the three documents after upgrading, but **age verification is not repeated** (the previous age group is kept); only new users go through age verification.
The text follows **system language + region**: the language picks the wording, the region picks the applicable law and age rules.
