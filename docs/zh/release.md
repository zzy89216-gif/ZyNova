# 发布 Release

完整步骤以 `AGENTS.md` 第四节（发版流程与坑）为准：

1. 只改 `modules/ZalithLauncher/gradle.properties`：`launcher_version_name`（APK 内版本号）+ `launcher_version_code`；
2. 同步文档：`meta/CHANGELOG.md`、`AGENTS.md`、`meta/HANDOFF.md`、`docs/`（中英成对）、`README.md`（中文主版）/ `README_EN.md`（英文版）、各语言介绍页 `i18n/*/README.md`，以及官网 `website/`（见 `AGENTS.md` 第四节第 7 步）；
3. 等 push 触发的构建变绿（只改文档的 push 不会触发编译）；
4. 创建 Release（`target_commitish` 用**完整 40 位 SHA**，勾 `prerelease` 表示测试版），
   这会触发发布构建并自动上传资产；
5. 确认 6 个资产都 `uploaded`：通用包 `ZyNova-<版本>.apk`（官网与介绍页只链这个）+ 分架构包 `ZyNova-<版本>-arm64-v8a.apk` / `-armeabi-v7a.apk` / `-x86.apk` / `-x86_64.apk`（只在 Release 资产）+ `mapping.universal.zip`。正式版不勾 `prerelease`。

- **版本号日期式命名（维护者 2027-01-02 定，正式版与测试版都适用，取代旧 x.y.z）**：超大型更新加 v 后面的数字（如 v2 → v3），平时更新直接用日期（如 1 月 2 日 → `v2-0102`），同一天多次更新再加 `-1`（如 `v2-0102-1`）。tag 与版本名同形（不要写成 `vv2-0102`），APK 文件名取版本名（`ZyNova-v2-0102.apk`）；发行名可带说明（如「ZyNova v2-0102」/「…（测试版）」）。历史旧版本号是历史事实，不改名；
- 已发布的 tag 不覆盖、不改写；修 Bug 就升版本号重发；
- **每版建版本分支（维护者 2026-12-24 定）**：测试版与正式版都从发版提交建 `release/v版本号` 分支并推送，合并 `main` 后也不删、永不删除；全部历史版本分支见[历史版本与版本分支](version-history.md)；
- **预发行版一律保留**（维护者 2026-12 要求）：预发行 / 测试版发布后，Release 与 tag 都留在 Releases 页面，
  **不再删除**；转正式版就是升版本号、等新构建变绿后用新版本号发正式 Release，旧的预发行原样保留。
- 只有「**同一版本重发**」这一种情况才需要删除旧的 Release / tag：必须先等它的构建结束，
  否则发布工作流会把 Release 自动重建；删的时候 Release 和 tag 两步都要做（见 `AGENTS.md` 第四节第 2 步）。
