# 历史版本与版本分支

ZyNova 从最早的 **2.5**（2026-09-06）到当前版本，每一个版本都保留一条版本分支，
方便回顾任意历史版本的完整代码。

## 规则（维护者 2026-12-24 定）

- **版本号命名（维护者 2027-01-02 定，正式版与测试版都适用，取代旧 x.y.z 命名）**：日期式命名，`v2-0102` 为首个（1 月 2 日）。超大型更新加 v 后面的数字（如 v2 → v3）；平时更新直接把日期拿过来（如 1 月 2 日 → `v2-0102`）；同一天多次更新在后面再加 `-1`（如 `v2-0102-1`，依此类推）。历史版本记录里的旧版本号是历史事实，不改名。
- **测试版与正式版每版一条分支**，命名 `release/v版本号`（如 `release/v2-0102`，旧版如 `release/v28.7.5`）；
- 版本分支**永不删除**：合并回 `main` 后也不删，本地与远端都保留；
- 以后每次发版固定建版本分支：发版提交确定后，从该提交建 `release/v版本号` 并推送，
  之后冻结不再往版本分支提交新功能；修 Bug 升版本号发新版、建新分支；
- 历史版本分支指向该版本最终状态（升到下一版之前的提交，或发版标签提交），
  每条分支指向提交里的 `launcher_version_name` 已与分支版本号逐一核对一致；
- 28.3.1 是当年废弃的开发分支、从未写入版本号，无对应版本分支；
  `28.1.0 LTS`、`28.2.0 测试版` 是同版本号的阶段名，归入对应版本分支。

当前正式版 **v2-0102**（2027-01-02，日期式命名首版），官网与 README 主下载为 v2-0102 通用包：28.9.10–28.9.14 测试版累计转正（七个新功能、正版登录优先、免责声明只看一次、输入法修复、Simple Voice Chat 手机适配实验性、彻底移除 BBSMC、小彩蛋语言分流、标签全中文带表情、结构优化、工坊索引修复），按键预设扩到 9 种且摇杆全部加大、选项卡片缩小；工坊仍为 0 条。上一正式版 28.9.9，上一测试版 28.9.14 内容已转正。

## 全部历史版本（107 版 + 28.8.1 未发布，共 108 条版本分支）

| 版本 | 类型 | 日期 | 提交 | 分支 | Release |
|---|---|---|---|---|---|
| 2.5 | 历史版 | 2026-09-06 | `344e2b04` | [release/v2.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v2.5) | — |
| 2.5.1 | 历史版 | 2026-09-06 | `3fca1674` | [release/v2.5.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v2.5.1) | — |
| 26.1.0 | 历史版 | 2026-09-25 | `8925710b` | [release/v26.1.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.1.0) | — |
| 26.1.1 | 历史版 | 2026-09-25 | `62dc90ab` | [release/v26.1.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.1.1) | — |
| 26.2.0 | 历史版 | 2026-09-25 | `a5969a42` | [release/v26.2.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.0) | — |
| 26.2.1 | 历史版 | 2026-09-25 | `ebf83246` | [release/v26.2.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.1) | — |
| 26.2.2 | 历史版 | 2026-09-25 | `6467f1b3` | [release/v26.2.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.2) | — |
| 26.2.3 | 历史版 | 2026-09-26 | `ff5b1f41` | [release/v26.2.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.3) | — |
| 26.2.4 | 历史版 | 2026-09-26 | `82568181` | [release/v26.2.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.4) | — |
| 26.2.5 | 历史版 | 2026-09-26 | `709aea59` | [release/v26.2.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.5) | — |
| 26.2.6 | 历史版 | 2026-09-26 | `6b99681d` | [release/v26.2.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.2.6) | — |
| 26.3.0 | 历史版 | 2026-09-27 | `136c1a23` | [release/v26.3.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.3.0) | — |
| 26.4.0 | 历史版 | 2026-09-28 | `544815a9` | [release/v26.4.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.4.0) | — |
| 26.4.1 | 历史版 | 2026-09-29 | `221e8c76` | [release/v26.4.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.4.1) | — |
| 26.4.2 | 历史版 | 2026-09-29 | `3c8cc459` | [release/v26.4.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v26.4.2) | — |
| 27.1.0 | 历史版 | 2026-09-30 | `a96621c8` | [release/v27.1.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.1.0) | — |
| 27.1.1 | 历史版 | 2026-10-01 | `dbf79e12` | [release/v27.1.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.1.1) | — |
| 27.1.2 | 历史版 | 2026-10-02 | `917fbb5e` | [release/v27.1.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.1.2) | — |
| 27.2.0 | 历史版 | 2026-10-05 | `25aa8cff` | [release/v27.2.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.2.0) | — |
| 27.3.0 | 历史版 | 2026-10-06 | `dbb496df` | [release/v27.3.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.3.0) | — |
| 27.4.0 | 历史版 | 2026-10-16 | `af88acf0` | [release/v27.4.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.4.0) | — |
| 27.5.0 | 历史版 | 2026-10-23 | `c8e0d3a7` | [release/v27.5.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.5.0) | — |
| 27.5.1 | 历史版 | 2026-10-23 | `409f7426` | [release/v27.5.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.5.1) | — |
| 27.6.0 | 历史版 | 2026-10-25 | `6909d948` | [release/v27.6.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.6.0) | — |
| 27.6.1 | 历史版 | 2026-10-25 | `9bd258d3` | [release/v27.6.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.6.1) | — |
| 27.7.0 | 历史版 | 2026-11-01 | `7cbb4b3b` | [release/v27.7.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.7.0) | — |
| 27.7.1 | 历史版 | 2026-11-01 | `fcd99130` | [release/v27.7.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.7.1) | — |
| 27.7.2 | 历史版 | 2026-11-01 | `9599ff3a` | [release/v27.7.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.7.2) | — |
| 27.8.0 | 历史版 | 2026-11-01 | `4f04fac2` | [release/v27.8.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.8.0) | — |
| 27.8.1 | 历史版 | 2026-11-01 | `c0d174f3` | [release/v27.8.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.8.1) | — |
| 27.9.0 | 历史版 | 2026-11-03 | `146cd591` | [release/v27.9.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.9.0) | — |
| 27.10.1 | 历史版 | 2026-11-05 | `ba4ed771` | [release/v27.10.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.10.1) | — |
| 27.10.2 | 历史版 | 2026-11-06 | `156b5305` | [release/v27.10.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v27.10.2) | — |
| 28.0.0 | 历史版 | 2026-11-06 | `e1f94396` | [release/v28.0.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.0) | — |
| 28.0.1 | 历史版 | 2026-11-06 | `9bbe8964` | [release/v28.0.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.1) | — |
| 28.0.2 | 历史版 | 2026-11-06 | `53843352` | [release/v28.0.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.2) | — |
| 28.0.3 | 历史版 | 2026-11-07 | `50ca8725` | [release/v28.0.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.3) | — |
| 28.0.4 | 历史版 | 2026-11-07 | `e0089e10` | [release/v28.0.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.4) | — |
| 28.0.5 | 历史版 | 2026-11-07 | `216b11f0` | [release/v28.0.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.5) | — |
| 28.0.6 | 历史版 | 2026-11-07 | `efe9cd51` | [release/v28.0.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.6) | — |
| 28.0.7 | 历史版 | 2026-11-07 | `5d58d792` | [release/v28.0.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.0.7) | — |
| 28.1.0 | 正式版 | 2026-11-07 | `65f0ba3c` | [release/v28.1.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.1.0) |
| 28.1.1 | 测试版 | 2026-11-11 | `99da0d9f` | [release/v28.1.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.1) | — |
| 28.1.2 | 测试版 | 2026-11-12 | `683dd507` | [release/v28.1.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.2) | — |
| 28.1.3 | 历史版 | 2026-11-13 | `57d979af` | [release/v28.1.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.3) | — |
| 28.1.4 | 历史版 | 2026-11-13 | `6b36e24d` | [release/v28.1.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.4) | — |
| 28.1.5 | 历史版 | 2026-11-13 | `a5d67f65` | [release/v28.1.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.5) | — |
| 28.1.6 | 历史版 | 2026-11-13 | `342c560c` | [release/v28.1.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.1.6) | — |
| 28.2.0 | 正式版 | 2026-11-13 | `f0fb3b69` | [release/v28.2.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.2.0) |
| 28.2.1 | 正式版 | 2026-11-14 | `03cc2ad0` | [release/v28.2.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.2.1) |
| 28.2.2 | 预发行 | 2026-11-21 | `1d4a0a94` | [release/v28.2.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.2) | — |
| 28.2.3 | 预发行 | 2026-11-21 | `6bab06ee` | [release/v28.2.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.3) | — |
| 28.2.4 | 预发行 | 2026-11-21 | `c3ffe474` | [release/v28.2.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.2.4) | — |
| 28.3.0 | 正式版 | 2026-11-21 | `ce069b28` | [release/v28.3.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.3.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.3.0) |
| 28.3.2 | 历史版 | 2026-11-28 | `5b84cd6d` | [release/v28.3.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.3.2) | — |
| 28.3.3 | 历史版 | 2026-11-28 | `2ab4eca2` | [release/v28.3.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.3.3) | — |
| 28.4.0 | 正式版 | 2026-11-28 | `a75bf021` | [release/v28.4.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.4.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.4.0) |
| 28.4.1 | 预发行 | 2026-12-02 | `ad70b71d` | [release/v28.4.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.4.1) | — |
| 28.5.0 | 正式版 | 2026-12-02 | `e8cb2951` | [release/v28.5.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0) |
| 28.5.1 | 测试版 | 2026-12-04 | `47f94ee7` | [release/v28.5.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.1) |
| 28.5.2 | 正式版 | 2026-12-04 | `7ba904be` | [release/v28.5.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.2) |
| 28.5.3 | 正式版 | 2026-12-05 | `8a514ac9` | [release/v28.5.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.3) |
| 28.5.4 | 测试版 | 2026-12-11 | `5055a9df` | [release/v28.5.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.4) |
| 28.5.5 | 测试版 | 2026-12-11 | `b014424e` | [release/v28.5.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.5) |
| 28.5.6 | 测试版 | 2026-12-11 | `619e773e` | [release/v28.5.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.6) |
| 28.5.7 | 历史版 | 2026-12-12 | `c53fb1b4` | [release/v28.5.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.7) | — |
| 28.5.8 | 测试版 | 2026-12-12 | `60dbc11e` | [release/v28.5.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.8) |
| 28.5.9 | 测试版 | 2026-12-12 | `e6a47492` | [release/v28.5.9](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.5.9) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.9) |
| 28.6.0 | 正式版 | 2026-12-12 | `6e9c365d` | [release/v28.6.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.6.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.6.0) |
| 28.6.1 | 正式版 | 2026-12-12 | `2cc35b26` | [release/v28.6.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.6.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.6.1) |
| 28.7.0 | 正式版 | 2026-12-19 | `f7dad411` | [release/v28.7.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.0) |
| 28.7.1 | 正式版 | 2026-12-19 | `1081a2e9` | [release/v28.7.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.1) |
| 28.7.2 | 正式版 | 2026-12-20 | `cdc30ea8` | [release/v28.7.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.2) |
| 28.7.3 | 正式版 | 2026-12-22 | `3aa12937` | [release/v28.7.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.3) |
| 28.7.4 | 正式版 | 2026-12-22 | `8e6c8e9a` | [release/v28.7.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.4) |
| 28.7.5 | 正式版 | 2026-12-22 | `c312c9a4` | [release/v28.7.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.5) |
| 28.7.6 | 测试版 | 2026-12-24 | `cbb1fef8` | [release/v28.7.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.6) |
| 28.7.7 | 测试版 | 2026-12-24 | `abfe55c7` | [release/v28.7.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.7) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.7) |
| 28.7.8 | 测试版 | 2026-12-24 | `035c9c6c` | [release/v28.7.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.8) |
| 28.7.9 | 测试版 | 2026-12-24 | `e41b24df` | [release/v28.7.9](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.9) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.9) |
| 28.7.10 | 测试版 | 2026-12-24 | `187bd06f` | [release/v28.7.10](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.10) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.10) |
| 28.7.11 | 测试版 | 2026-12-25 | `af51cd08` | [release/v28.7.11](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.11) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.11) |
| 28.7.12 | 测试版 | 2026-12-25 | `75329e77` | [release/v28.7.12](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.7.12) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.12) |
| 28.8.0 | 正式版 | 2026-12-25 | `db409470` | [release/v28.8.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.0) |
| 28.8.1 | 未发布（仅版本分支、无 Release，当时最新正式版为 28.8.0，现为 v2-0102） | 2026-12-26 | `6d81ba3` | [release/v28.8.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.1) | — |
| 28.8.2 | 测试版 | 2026-12-26 | `0f211ca` | [release/v28.8.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.2) |
| 28.8.3 | 测试版 | 2026-12-26 | `f6ff1c8` | [release/v28.8.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.3) |
| 28.8.4 | 测试版 | 2026-12-26 | `5eee3b4` | [release/v28.8.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.4) |
| 28.8.5 | 测试版 | 2026-12-26 | `50b5e99` | [release/v28.8.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.5) |
| 28.8.6 | 测试版 | 2026-12-26 | `185813a` | [release/v28.8.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.6) |
| 28.8.7 | 测试版 | 2026-12-26 | `56665b9` | [release/v28.8.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.7) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.7) |
| 28.8.8 | 测试版 | 2026-12-26 | `8b828d8` | [release/v28.8.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.8.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.8) |
| 28.9.0 | 正式版 | 2026-12-26 | `1424fd5` | [release/v28.9.0](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.0) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.0) |
| 28.9.1 | 测试版 | 2026-12-28 | `26f10d1` | [release/v28.9.1](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.1) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.1) |
| 28.9.2 | 测试版 | 2026-12-31 | `865663b` | [release/v28.9.2](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.2) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.2) |
| 28.9.3 | 测试版 | 2026-12-31 | `5a43886` | [release/v28.9.3](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.3) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.3) |
| 28.9.4 | 测试版 | 2027-01-01 | `bd0825a` | [release/v28.9.4](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.4) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.4) |
| 28.9.5 | 正式版 | 2027-01-01 | `bae75db` | [release/v28.9.5](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.5) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.5) |
| 28.9.6 | 测试版 | 2027-01-01 | `78b701e` | [release/v28.9.6](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.6) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.6) |
| 28.9.7 | 测试版 | 2027-01-01 | `141de07` | [release/v28.9.7](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.7) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.7) |
| 28.9.8 | 测试版 | 2027-01-01 | `dd8ff15` | [release/v28.9.8](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.8) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.8) |
| 28.9.9 | 正式版 | 2027-01-01 | `3ea55c7` | [release/v28.9.9](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.9) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.9) |
| 28.9.10 | 测试版 | 2027-01-02 | `d5f9a7e` | [release/v28.9.10](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.10) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.10) |
| 28.9.11 | 测试版 | 2027-01-02 | `2d06457` | [release/v28.9.11](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.11) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.11) |
| 28.9.12 | 测试版 | 2027-01-02 | `5340344` | [release/v28.9.12](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.12) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.12) |
| 28.9.13 | 测试版 | 2027-01-02 | `43163e0` | [release/v28.9.13](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.13) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.13) |
| 28.9.14 | 测试版 | 2027-01-02 | `4255dcf` | [release/v28.9.14](https://github.com/zzy89216-gif/ZyNova/tree/release/v28.9.14) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.9.14) |
| v2-0102 | 正式版 | 2027-01-02 | `7241e34` | [release/v2-0102](https://github.com/zzy89216-gif/ZyNova/tree/release/v2-0102) | [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v2-0102) |
