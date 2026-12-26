# Starling（第三方，下载页内置）

下载游戏版本页顶部、与 Minecraft 26.3 等版本放在一起的 Starling 卡片，是第三方项目 Starling 的内置入口。

- **它是什么**：Starling 是用 Rust 重写的 Minecraft Java 版，原生 Vulkan 渲染，**只玩 Minecraft 26.3**（26.4.1 等其它版本进不去）。它不是 ZyNova 的渲染器或插件。
- **真内置，不用安装**：Starling 已作为模块合并进 ZyNova 的 arm64-v8a 分包，点按卡片直接在 ZyNova 内启动，不再二次安装独立应用。ZyNova 只负责下载分发与启动，剩下的全部是 Starling 自己的一套。
- **账号互通**：启动前 ZyNova 当前微软账号自动同步进 Starling（令牌用 Android Keystore 密封存储，不明文落盘），不用单独登录；微软刷新令牌与客户端绑定，Starling 内续期失败时从 ZyNova 入口重新打开即可再同步，或在 Starling 内单独登录。
- **存档不互通**：存档、模组（它自己的格式）、键位与触控布局都是 Starling 原生独立的一套，游戏目录在公共目录 `ZyNova/Starling/`，与 `.Minecraft`、`logs` 并列，互不冲突。首次打开需准备约 2GB 游戏文件。自更新已禁用，Starling 更新随 ZyNova 版本走。
- **哪个包内置**：Starling 0.9.3 只内置在 **arm64-v8a 分包**里，通用包与其它架构包不带、入口会说明不支持并打开官方下载页。通用包体积不变，官网与介绍页只链通用包。
- **合规声明**：基于 [Starling](https://github.com/starling-client/starling)（PolyForm Shield 1.0.0 + Starling Additional Terms），Java 层源码合并并保留声明，Rust 原生库取官方 0.9.3 发行包、构建时解入同一安装包，不使用其标志冒充自有功能。ZyNova 完全免费、无广告、无付费解锁——后续若添加广告，即违反本项目初衷与上述条款。
