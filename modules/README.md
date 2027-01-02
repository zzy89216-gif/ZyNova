# modules/ 源码模块与代码溯源层

新人先看这一页：`modules/` 里有三类东西，**不要混、不要搬**。结构总览见 [`meta/REPO_MAP.md`](../meta/REPO_MAP.md)。

## 1. 主线（Gradle 子项目，`settings.gradle.kts` 声明）

| 目录 | 用途 |
|---|---|
| `ZalithLauncher/` | 主应用模块的构建入口（`build.gradle.kts`、资源、清单、jniLibs 打包位）。名字沿用上游，**不要改名**：CI 任务 `ZalithLauncher:assembleRelease`、源集路径都按它走 |
| `ColorPicker/`、`InputMap/`、`LayerController/` | UI 组件（颜色选择 / 输入映射 / 图层控制） |
| `LWJGL/` | LWJGL 补丁与多版本模块（`patches`、`3.3.3`、`3.4.1`） |
| `Terracotta/` | 陶瓦联机（AGPL-3.0，原样分发） |

## 2. 代码溯源三层（不是 Gradle 子项目，是源集目录）

许可证溯源要求物理分离，**三层不能合并、不能搬家、文件头 Provenance 不能删**，分类方法见 [`meta/CODE_PROVENANCE.md`](../meta/CODE_PROVENANCE.md)：

| 目录 | 含义 |
|---|---|
| `ZalithLauncher2-Original/` | 上游 ZalithLauncher2 原样代码（对照基线，没改过） |
| `ZalithLauncher2-Modified/` | 上游代码被 ZyNova 改过的文件 |
| `ZyNova/` | ZyNova 原创新增代码 |

三层内按模块归属分子目录（如 `ZyNova/ZalithLauncher/java/...`）；各模块 `build.gradle.kts` 的 `sourceSets` 把三层对应子目录一起编。新增文件先判断属于哪一层，放对层、带来源文件头。

## 3. 独立一家（非 Gradle 子项目）

| 目录 | 用途 |
|---|---|
| `ZyNovaSimpleVoiceChat/` | Simple Voice Chat 安卓原生库：原创 JNI 桥、重编脚本、逐库许可证。编出的 `.so` 在 `ZalithLauncher/src/main/jniLibs/arm64-v8a/` 打包，兼容逻辑在 `ZyNova/` 原创层 |

## 判断口诀

改现有功能 → 先在三层里找文件在哪层；加新功能 → 进 `ZyNova/`；改上游文件 → 文件应已在 `ZalithLauncher2-Modified/`，若还在 Original 层，先按 `meta/CODE_PROVENANCE.md` 的方法迁移分类再改。
