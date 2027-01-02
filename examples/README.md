# examples/ 示例与示范插件

这里是**不纳入主构建**的示例工程，各自独立 Gradle 工程、独立签名，改主应用不会自动同步到这里，改这里也不影响主应用发版。结构总览见 [`meta/REPO_MAP.md`](../meta/REPO_MAP.md)。

| 目录 | 用途 |
|---|---|
| `official-plugins/` | 官方示范插件源码（帧率主题 / 服务器列表 / 皮肤查看），可抄改；工坊上架准备在 `official-plugins/workshop-prep/`，未上架前不要进 `plugins/listings/` |
| `plugin-sample/` | 插件开发最小示例 |
| `python-home-support/` | Python 首界面自定义支持示例 |
| `starling-rust-plugin/` | Starling Rust 插件示例 |

边界：示例只用公开插件协议能力，不读账号令牌/AI 密钥；示例里的版本号、协议版本与主应用对齐时手动同步并在提交说明里写清。
