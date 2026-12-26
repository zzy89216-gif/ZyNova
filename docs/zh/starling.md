# Starling（第三方，下载页内置）

下载游戏版本页顶部、与 Minecraft 26.3 等版本放在一起的 Starling 卡片，是第三方独立应用的入口。

- **它是什么**：Starling 是用 Rust 重写的 Minecraft Java 版，原生 Vulkan 渲染，**只玩 Minecraft 26.3**（26.4.1 等其它版本进不去）。它不是 ZyNova 的渲染器或插件。
- **ZyNova 只负责启动**：点按卡片直接打开 Starling 自己的启动器，剩下的全部是它独立的一套——账号、存档、模组（它自己的格式）、键位与触控布局都是原生适配，不经 ZyNova 改动，与 ZyNova 的 `.Minecraft` 数据互不相通。首次打开需单独登录微软账号（账号须拥有 Java 版），并准备约 2GB 游戏文件。
- **独立目录**：内嵌官方包解出到公共目录 `ZyNova/Starling/`，与 `.Minecraft`、`logs` 并列，互不冲突。
- **哪个包内置**：官方 Starling 0.9.3（arm64-v8a，约 91MB）只内嵌在 **arm64-v8a 分包**里，通用包不带、体积不变。通用包里点按卡片会打开官方下载页。首次使用经系统安装器安装（需允许 ZyNova 安装未知应用），装好后每次点按直接启动。
- **合规声明**：基于 [Starling](https://github.com/starling-client/starling)（PolyForm Shield 1.0.0 + Starling Additional Terms），官方包原样内嵌、未修改、未重新签名，不使用其标志冒充自有功能。ZyNova 完全免费、无广告、无付费解锁——后续若添加广告，即违反本项目初衷与上述条款。
