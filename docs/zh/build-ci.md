# CI 构建

- push 到 main：`build_apk.yml` 全架构构建（通用包 + arm64-v8a / armeabi-v7a / x86 / x86_64 分架构包，同一个 `universal` flavor 的 ABI splits）。
- 只改文档的 push **不会触发构建**：`paths-ignore` 覆盖了 `**.md`、`docs/**`、`LICENSE`、Issue 模板等；
  确实想跑一次就手动触发：Actions → **Build ZyNova APK** → *Run workflow*。
- Release：`release_ci.yml` 调用 `build.yml`，上传 6 个资产：通用包 + 4 个分架构包 + `mapping.universal.zip`（官网与介绍页只链通用包）。
- 缓存清理：`cache_cleanup.yml` 每天清理 2 天前的 Actions 编译缓存（可在 Actions 里手动触发并改天数），
  只删 cache，不影响 Release 资产与 workflow run。
- 路径是 `apk/<flavor>/release/`，不是旧的 `apk/release/`。
