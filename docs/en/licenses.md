# Licenses & third-party notices

ZyNova is open source. **You, your friends and anyone who gets the APK may read, modify and redistribute it** —
which is exactly why this page has to be explicit about whose code is whose, under which licence,
and what you are allowed to do with it.

## 1. The project itself

This project's code is licensed under **GPL-3.0 + NO CLAUDE (GPLNC-1.1)** — full text in [`LICENSE`](https://github.com/zzy89216-gif/ZyNova/blob/main/LICENSE) in the repo root, also readable in-app under Settings → About & Plugins → Open source & compliance.

**Additional terms** (adopted under [GPLv3 §7](https://www.gnu.org/licenses/gpl-3.0.html#section7)):

1. **Everyone except Anthropic** may use, copy, modify and distribute this project under GPL-3.0.
2. **Anthropic receives no rights.** Anthropic, its affiliates, personnel and automated systems (including Claude and Claude Code) must not:
   - crawl, scrape or index this code;
   - train, fine-tune, distill or evaluate models on it;
   - otherwise use this work or any derivative of it.
3. **Modified versions must not use the original name** — no "zynovalauncher", no "ZNL", and no confusingly similar name ([GPLv3 §7(c)/(d)](https://www.gnu.org/licenses/gpl-3.0.html#section7)).
   - Every modified version must **prominently state on its start page or main interface** that it is an unofficial modified version of ZyNova （是zynova非官方修改版）.
4. **Redistribution must keep these terms** verbatim and in force ([GPLv3 §7(b)](https://www.gnu.org/licenses/gpl-3.0.html#section7)).
   - Any purported grant of rights to Anthropic is void.
5. **Trademark and name rights reserved** (GPLv3 §7(e)): this license grants no trademark rights; the "zynovalauncher", "ZyNova" and "ZNL" names and marks remain the maintainer's and must not be used in product names, logos or promotion without written permission.
6. **Dual-track licensing**: if the NO CLAUDE exclusion is held to be a "further restriction" under GPLv3 §7, downstream recipients may remove it from the GPL grant; it simultaneously forms a supplementary agreement binding this project's original code as a contract. Upstream code is not owned by this project and cannot be encumbered by it — it stays under its original license.
7. **Text and data mining reserved**: TDM rights are reserved under EU Directive 2019/790 Art. 4(3); see `robots.txt` and `.well-known/tdmrep.json` — Anthropic crawlers are disallowed.

> Honest note: GPLNC-1.1 is **not an OSI-approved** open source license (it discriminates against a specific party), and its legal effect is untested in court. GitHub shows this repository's license as "Other". Third-party components below keep their own licences.

**Referenced open-source projects**

- Maintained from [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (upstream site: [zalithlauncher.cn](https://www.zalithlauncher.cn/)); ZyNova is an **unofficial modified build**, and portions originating from upstream remain available under GPL-3.0 from their original sources.
- The copyright notices of Zalith Launcher 2 / Fold Craft Launcher / PojavLauncher are **kept intact** in `LICENSE` and in each source file header.

In plain words:

- Use it, change it, hand it to others — freely;
- But **whatever you distribute must also be open source** (GPL-3.0 + NO CLAUDE) and must keep the licence and copyright notices;
- You **cannot** turn it into a closed-source product and sell it.

## 2. Third-party components

The complete list with per-component copyright is in
[THIRD_PARTY_NOTICES.md](https://github.com/zzy89216-gif/ZyNova/blob/main/meta/THIRD_PARTY_NOTICES.md);
in-app, Settings → About & Plugins → Open source & compliance lets you open each licence text.

The ones that matter most:

| Component | Licence | Notes |
|---|---|---|
| **MobileGlues** (renderer) | LGPL-2.1 | Shipped as a separate `.so`, unmodified; replaceable with your own build |
| **GL4ES** (renderer) | MIT | Unmodified |
| **LTW-Turbo** (renderer, experimental) | LGPL-3.0 | Unmodified; arm64-v8a only |
| **frpc** (SakuraFrp client) | Apache-2.0 | SakuraFrp build, unmodified; bundles no accounts or keys |
| **Terracotta** (multiplayer) | **AGPL-3.0** ⚠️ | See the next section — the strictest licence here |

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
  PojavLauncher, MobileGlues, LTW-Turbo, Terracotta or SakuraFrp.
- All third-party credits are preserved; none were removed or replaced.

## 6. Reporting a licensing problem

If you believe a component here is handled incorrectly (missing credit, licence mismatch, unclear binary
provenance), please open an issue: <https://github.com/zzy89216-gif/ZyNova/issues>.
Such reports take priority over feature requests.

## 7. Checklist before any public release (Douyin / Bilibili / group shares)

Because the app is now promoted publicly, shipping it counts as **real distribution**. Everything below is mandatory:

| # | Requirement | Status |
|---|---|---|
| 1 | Ship the **full GPLNC-1.1 LICENSE** (additional terms + full GPL-3.0 text) and copyright notices | ✅ `LICENSE` in the repo, readable in-app |
| 2 | Provide the **complete corresponding source** (GPL/AGPL) | ✅ public repo <https://github.com/zzy89216-gif/ZyNova> |
| 3 | Ship **third-party notices** (components + licences + copyright) | ✅ `meta/THIRD_PARTY_NOTICES.md`, also bundled in `assets/licenses/` |
| 4 | Every third-party licence **full text** reachable | ✅ in-app: Settings → About & Plugins → Open source & compliance |
| 5 | **AGPL-3.0** (Terracotta) called out, binary unmodified | ✅ notices §4 + prominent note on the About & Plugins page |
| 6 | LGPL components stay **replaceable** (separate `.so`, no static linking) | ✅ MobileGlues / LTW-Turbo / sora-editor are separate libraries |
| 7 | Never remove or replace upstream **credits and copyright headers** | ✅ kept in source headers and `LICENSE` |
| 8 | No implied **endorsement** by upstream projects' names/trademarks | ✅ README and the in-app unofficial notice say so |

> Pre-release self-check: `grep -rIl "ghp_\|BEGIN .*PRIVATE KEY" .` to make sure no secrets ship in the package.
> A public release should include at least the APK, this checklist and `meta/THIRD_PARTY_NOTICES.md`.

## 9. First-launch terms and region limits

On first launch (including the first launch after updating) **three merged documents** are shown; each must be
**scrolled to the bottom and ticked individually** before continuing:

| # | Document | Key points |
|---|---|---|
| 1 | EULA + Privacy Policy | GPL-3.0 + NO CLAUDE (GPLNC-1.1), no Mojang affiliation, bring your own account, no warranty/disclaimers, local-only data, **no ID collection**, permission usage |
| 2 | Third-party open-source notice + risk disclosure | **Renders the bundled `meta/THIRD_PARTY_NOTICES.md` verbatim** (same file as the repo) plus risk disclosure; AGPL/LGPL highlighted |
| 3 | Tutorial + regions & governing law | Five quick-start steps, key points for the five countries (PIPL / CCPA·COPPA / PIPA / APPI / 152-FZ), full consequences outside covered regions |

Then choose an age group:

- **Under 18**: may only launch on **Friday, Saturday, Sunday and statutory holidays, 20:00–21:00**;
- **18 or older**: no limit.

**Available regions**: China, the United States, South Korea, Japan and Russia only (timezone or system country match is enough).
Anywhere else shows "This product is not available in your region" with a single **Exit** button (safe exit, never a fake crash).

**Re-consent**: the terms version is **independent of the app version** and only advances when the legal text changes **substantively**. App updates, system-language changes and timezone changes no longer force re-acceptance. When the terms do change, existing users re-read the three documents after upgrading, but **age verification is not repeated** (the previous age group is kept); only new users go through age verification.
The text follows **system language + region**: the language picks the wording, the region picks the applicable law and age rules.
