# Version history and release branches

Every ZyNova version from the first **2.5** (2026-09-06) to the current release keeps its own
release branch, so any historical version can be reviewed as complete source code.

## Rules (maintainer decision, 2026-12-24)

- **Version naming (maintainer decision, 2027-01-02, applies to stable and test builds, replacing the old x.y.z naming)**: date-style names, `v2-0102` is the first (Jan 2). Huge updates bump the number after v (v2 → v3); regular updates use the date (Jan 2 → `v2-0102`); multiple releases on the same day append `-1`, `-2`, and so on (e.g. `v2-0102-1`). Old version numbers in the history below are historical facts and keep their names.
- **Every beta and stable release gets a branch** named `release/v<version>` (e.g. `release/v2-0102`, older ones like `release/v28.7.5`);
- Release branches are **never deleted**, including after merging back into `main`;
- Each future release creates its branch from the release commit and pushes it, then the branch
  stays frozen; bug fixes bump the version and get a new branch;
- Historical branches point at that version's final state (the commit before the next version
  bump, or the release tag commit); the `launcher_version_name` in each pointed commit was
  verified to match the branch version;
- 28.3.1 was an abandoned development branch that never carried a version number, so it has no
  release branch; stage names such as `28.1.0 LTS` belong to their version branch.

Current stable is **v2-0102** (2027-01-02, first date-style version); the website and README main download is the v2-0102 universal APK: the 28.9.10–28.9.14 test builds roll into stable (seven new features, official-account login first, disclaimer shown once, IME fix, Simple Voice Chat on phone as experimental, BBSMC downloads removed, language-split easter egg, Chinese issue labels, structure cleanup, workshop index fix), control presets grow to 9 with enlarged joysticks and denser preset cards; the workshop still has 0 listings. Previous stable was 28.9.9; the previous test build 28.9.14 is now in stable.
## All historical versions (107 + 28.8.1 unreleased, 108 release branches)

| Version | Type | Date | Commit | Branch | Release |
|---|---|---|---|---|---|
| 2.5 | Historical | 2026-09-06 | `344e2b04` | [release/v2.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v2.5) | — |
| 2.5.1 | Historical | 2026-09-06 | `3fca1674` | [release/v2.5.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v2.5.1) | — |
| 26.1.0 | Historical | 2026-09-25 | `8925710b` | [release/v26.1.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.1.0) | — |
| 26.1.1 | Historical | 2026-09-25 | `62dc90ab` | [release/v26.1.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.1.1) | — |
| 26.2.0 | Historical | 2026-09-25 | `a5969a42` | [release/v26.2.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.0) | — |
| 26.2.1 | Historical | 2026-09-25 | `ebf83246` | [release/v26.2.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.1) | — |
| 26.2.2 | Historical | 2026-09-25 | `6467f1b3` | [release/v26.2.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.2) | — |
| 26.2.3 | Historical | 2026-09-26 | `ff5b1f41` | [release/v26.2.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.3) | — |
| 26.2.4 | Historical | 2026-09-26 | `82568181` | [release/v26.2.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.4) | — |
| 26.2.5 | Historical | 2026-09-26 | `709aea59` | [release/v26.2.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.5) | — |
| 26.2.6 | Historical | 2026-09-26 | `6b99681d` | [release/v26.2.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.6) | — |
| 26.3.0 | Historical | 2026-09-27 | `136c1a23` | [release/v26.3.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.3.0) | — |
| 26.4.0 | Historical | 2026-09-28 | `544815a9` | [release/v26.4.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.4.0) | — |
| 26.4.1 | Historical | 2026-09-29 | `221e8c76` | [release/v26.4.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.4.1) | — |
| 26.4.2 | Historical | 2026-09-29 | `3c8cc459` | [release/v26.4.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.4.2) | — |
| 27.1.0 | Historical | 2026-09-30 | `a96621c8` | [release/v27.1.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.1.0) | — |
| 27.1.1 | Historical | 2026-10-01 | `dbf79e12` | [release/v27.1.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.1.1) | — |
| 27.1.2 | Historical | 2026-10-02 | `917fbb5e` | [release/v27.1.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.1.2) | — |
| 27.2.0 | Historical | 2026-10-05 | `25aa8cff` | [release/v27.2.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.2.0) | — |
| 27.3.0 | Historical | 2026-10-06 | `dbb496df` | [release/v27.3.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.3.0) | — |
| 27.4.0 | Historical | 2026-10-16 | `af88acf0` | [release/v27.4.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.4.0) | — |
| 27.5.0 | Historical | 2026-10-23 | `c8e0d3a7` | [release/v27.5.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.5.0) | — |
| 27.5.1 | Historical | 2026-10-23 | `409f7426` | [release/v27.5.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.5.1) | — |
| 27.6.0 | Historical | 2026-10-25 | `6909d948` | [release/v27.6.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.6.0) | — |
| 27.6.1 | Historical | 2026-10-25 | `9bd258d3` | [release/v27.6.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.6.1) | — |
| 27.7.0 | Historical | 2026-11-01 | `7cbb4b3b` | [release/v27.7.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.7.0) | — |
| 27.7.1 | Historical | 2026-11-01 | `fcd99130` | [release/v27.7.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.7.1) | — |
| 27.7.2 | Historical | 2026-11-01 | `9599ff3a` | [release/v27.7.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.7.2) | — |
| 27.8.0 | Historical | 2026-11-01 | `4f04fac2` | [release/v27.8.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.8.0) | — |
| 27.8.1 | Historical | 2026-11-01 | `c0d174f3` | [release/v27.8.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.8.1) | — |
| 27.9.0 | Historical | 2026-11-03 | `146cd591` | [release/v27.9.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.9.0) | — |
| 27.10.1 | Historical | 2026-11-05 | `ba4ed771` | [release/v27.10.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.10.1) | — |
| 27.10.2 | Historical | 2026-11-06 | `156b5305` | [release/v27.10.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.10.2) | — |
| 28.0.0 | Historical | 2026-11-06 | `e1f94396` | [release/v28.0.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.0) | — |
| 28.0.1 | Historical | 2026-11-06 | `9bbe8964` | [release/v28.0.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.1) | — |
| 28.0.2 | Historical | 2026-11-06 | `53843352` | [release/v28.0.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.2) | — |
| 28.0.3 | Historical | 2026-11-07 | `50ca8725` | [release/v28.0.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.3) | — |
| 28.0.4 | Historical | 2026-11-07 | `e0089e10` | [release/v28.0.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.4) | — |
| 28.0.5 | Historical | 2026-11-07 | `216b11f0` | [release/v28.0.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.5) | — |
| 28.0.6 | Historical | 2026-11-07 | `efe9cd51` | [release/v28.0.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.6) | — |
| 28.0.7 | Historical | 2026-11-07 | `5d58d792` | [release/v28.0.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.7) | — |
| 28.1.0 | Stable | 2026-11-07 | `65f0ba3c` | [release/v28.1.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.1.0) |
| 28.1.1 | Beta | 2026-11-11 | `99da0d9f` | [release/v28.1.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.1) | — |
| 28.1.2 | Beta | 2026-11-12 | `683dd507` | [release/v28.1.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.2) | — |
| 28.1.3 | Historical | 2026-11-13 | `57d979af` | [release/v28.1.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.3) | — |
| 28.1.4 | Historical | 2026-11-13 | `6b36e24d` | [release/v28.1.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.4) | — |
| 28.1.5 | Historical | 2026-11-13 | `a5d67f65` | [release/v28.1.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.5) | — |
| 28.1.6 | Historical | 2026-11-13 | `342c560c` | [release/v28.1.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.6) | — |
| 28.2.0 | Stable | 2026-11-13 | `f0fb3b69` | [release/v28.2.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.2.0) |
| 28.2.1 | Stable | 2026-11-14 | `03cc2ad0` | [release/v28.2.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.2.1) |
| 28.2.2 | Beta | 2026-11-21 | `1d4a0a94` | [release/v28.2.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.2) | — |
| 28.2.3 | Beta | 2026-11-21 | `6bab06ee` | [release/v28.2.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.3) | — |
| 28.2.4 | Beta | 2026-11-21 | `c3ffe474` | [release/v28.2.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.4) | — |
| 28.3.0 | Stable | 2026-11-21 | `ce069b28` | [release/v28.3.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.3.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.3.0) |
| 28.3.2 | Historical | 2026-11-28 | `5b84cd6d` | [release/v28.3.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.3.2) | — |
| 28.3.3 | Historical | 2026-11-28 | `2ab4eca2` | [release/v28.3.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.3.3) | — |
| 28.4.0 | Stable | 2026-11-28 | `a75bf021` | [release/v28.4.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.4.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.4.0) |
| 28.4.1 | Beta | 2026-12-02 | `ad70b71d` | [release/v28.4.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.4.1) | — |
| 28.5.0 | Stable | 2026-12-02 | `e8cb2951` | [release/v28.5.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0) |
| 28.5.1 | Beta | 2026-12-04 | `47f94ee7` | [release/v28.5.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.1) |
| 28.5.2 | Stable | 2026-12-04 | `7ba904be` | [release/v28.5.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.2) |
| 28.5.3 | Stable | 2026-12-05 | `8a514ac9` | [release/v28.5.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.3) |
| 28.5.4 | Beta | 2026-12-11 | `5055a9df` | [release/v28.5.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.4) |
| 28.5.5 | Beta | 2026-12-11 | `b014424e` | [release/v28.5.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.5) |
| 28.5.6 | Beta | 2026-12-11 | `619e773e` | [release/v28.5.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.6) |
| 28.5.7 | Historical | 2026-12-12 | `c53fb1b4` | [release/v28.5.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.7) | — |
| 28.5.8 | Beta | 2026-12-12 | `60dbc11e` | [release/v28.5.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.8) |
| 28.5.9 | Beta | 2026-12-12 | `e6a47492` | [release/v28.5.9](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.9) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.9) |
| 28.6.0 | Stable | 2026-12-12 | `6e9c365d` | [release/v28.6.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.6.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.6.0) |
| 28.6.1 | Stable | 2026-12-12 | `2cc35b26` | [release/v28.6.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.6.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.6.1) |
| 28.7.0 | Stable | 2026-12-19 | `f7dad411` | [release/v28.7.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.0) |
| 28.7.1 | Stable | 2026-12-19 | `1081a2e9` | [release/v28.7.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.1) |
| 28.7.2 | Stable | 2026-12-20 | `cdc30ea8` | [release/v28.7.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.2) |
| 28.7.3 | Stable | 2026-12-22 | `3aa12937` | [release/v28.7.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.3) |
| 28.7.4 | Stable | 2026-12-22 | `8e6c8e9a` | [release/v28.7.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.4) |
| 28.7.5 | Stable | 2026-12-22 | `c312c9a4` | [release/v28.7.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.5) |
| 28.7.6 | Beta | 2026-12-24 | `cbb1fef8` | [release/v28.7.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.6) |
| 28.7.7 | Beta | 2026-12-24 | `abfe55c7` | [release/v28.7.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.7) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.7) |
| 28.7.8 | Beta | 2026-12-24 | `035c9c6c` | [release/v28.7.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.8) |
| 28.7.9 | Beta | 2026-12-24 | `e41b24df` | [release/v28.7.9](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.9) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.9) |
| 28.7.10 | Beta | 2026-12-24 | `187bd06f` | [release/v28.7.10](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.10) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.10) |
| 28.7.11 | Beta | 2026-12-25 | `af51cd08` | [release/v28.7.11](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.11) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.11) |
| 28.7.12 | Beta | 2026-12-25 | `75329e77` | [release/v28.7.12](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.12) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.12) |
| 28.8.0 | Stable | 2026-12-25 | `db409470` | [release/v28.8.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.0) |
| 28.8.1 | Unreleased (branch only, no Release; latest stable was 28.8.0 then; now v2-0102) | 2026-12-26 | `6d81ba3` | [release/v28.8.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.1) | — |
| 28.8.2 | Beta | 2026-12-26 | `0f211ca` | [release/v28.8.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.2) |
| 28.8.3 | Beta | 2026-12-26 | `f6ff1c8` | [release/v28.8.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.3) |
| 28.8.4 | Beta | 2026-12-26 | `5eee3b4` | [release/v28.8.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.4) |
| 28.8.5 | Beta | 2026-12-26 | `50b5e99` | [release/v28.8.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.5) |
| 28.8.6 | Beta | 2026-12-26 | `185813a` | [release/v28.8.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.6) |
| 28.8.7 | Beta | 2026-12-26 | `56665b9` | [release/v28.8.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.7) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.7) |
| 28.8.8 | Beta | 2026-12-26 | `8b828d8` | [release/v28.8.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.8) |
| 28.9.0 | Stable | 2026-12-26 | `1424fd5` | [release/v28.9.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.0) |
| 28.9.1 | Beta | 2026-12-28 | `26f10d1` | [release/v28.9.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.1) |
| 28.9.2 | Beta | 2026-12-31 | `865663b` | [release/v28.9.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.2) |
| 28.9.3 | Beta | 2026-12-31 | `5a43886` | [release/v28.9.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.3) |
| 28.9.4 | Beta | 2027-01-01 | `bd0825a` | [release/v28.9.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.4) |
| 28.9.5 | Stable | 2027-01-01 | `bae75db` | [release/v28.9.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.5) |
| 28.9.6 | Beta | 2027-01-01 | `78b701e` | [release/v28.9.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.6) |
| 28.9.7 | Beta | 2027-01-01 | `141de07` | [release/v28.9.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.7) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.7) |
| 28.9.8 | Beta | 2027-01-01 | `dd8ff15` | [release/v28.9.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.8) |
| 28.9.9 | Stable | 2027-01-01 | `3ea55c7` | [release/v28.9.9](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.9) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.9) |
| 28.9.10 | Test | 2027-01-02 | `d5f9a7e` | [release/v28.9.10](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.10) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.10) |
| 28.9.11 | Test | 2027-01-02 | `2d06457` | [release/v28.9.11](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.11) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.11) |
| 28.9.12 | Test | 2027-01-02 | `5340344` | [release/v28.9.12](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.12) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.12) |
| 28.9.13 | Test | 2027-01-02 | `43163e0` | [release/v28.9.13](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.13) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.13) |
| 28.9.14 | Test | 2027-01-02 | `4255dcf` | [release/v28.9.14](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.14) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.14) |
| v2-0102 | Stable | 2027-01-02 | `7241e34` | [release/v2-0102](https://github.com/zzy89216-gif/ZyNova/tree/release/v2-0102) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v2-0102) |
