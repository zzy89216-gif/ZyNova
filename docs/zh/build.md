# 构建与发布

> 完整发布步骤、签名、Secrets、Release 流程以根目录 `meta/HANDOFF.md` 为准；
> 这里只给日常构建入口。

## 本地构建

环境：JDK 17 + Android SDK / NDK。

```bash
./gradlew ZalithLauncher:assembleRelease
```

只有一个 flavor：

- `universal`：ABI splits 出通用包（4 个 ABI）+ arm64-v8a / armeabi-v7a / x86 / x86_64 分架构包。

产物路径：

```
modules/ZalithLauncher/build/outputs/apk/universal/release/ZyNova-<版本>.apk（通用包）
modules/ZalithLauncher/build/outputs/apk/universal/release/ZyNova-<版本>-<abi>.apk（分架构包）
```

## CI

- push 到 `main`：`.github/workflows/build_apk.yml` 全架构构建（通用包 + 分架构包）；
- 发布 Release：`.github/workflows/release_ci.yml` 调用 `build.yml` 上传 6 个资产（通用包 + 4 个分架构包 + mapping）。

## 发布前

1. 改 `modules/ZalithLauncher/gradle.properties` 的版本号（name + code）；
2. 同步 `meta/CHANGELOG.md` / `meta/HANDOFF.md` / `README*.md` / `docs/`；
3. 隐私扫描；
4. 等 CI 绿；
5. 按 HANDOFF 第十二节创建 Release。

> 已发布的 tag 不覆盖；修 Bug 必须升版本号。
