# ZyNova 官方示范插件（源码模板，未上架）

官方先做三个能直接抄改的示范插件，让第三方作者有现成模板，
不用从零猜协议。三个都是独立 APK 工程，不纳入 ZyNova 主构建，
只用插件协议 v1 能力（声明 `API_VERSION=1`，宿主接受 1..当前版本），
无第三方依赖，页面用原生 View，照抄门槛最低。

| 插件 | 目录 | 演示什么 | 能力声明 | 联网 |
| --- | --- | --- | --- | --- |
| 帧率主题 | [fps-theme](fps-theme/README.md) | 主题覆盖预设、主页卡片、事件订阅、状态读取 | `home_card,theme,page,state,events` | 否 |
| 服务器列表 | [server-list](server-list/README.md) | 本地存服务器、自己 ping 状态、主页卡片入口 | `home_card,page` | 只连你填的服务器 |
| 皮肤查看 | [skin-viewer](skin-viewer/README.md) | 查正版玩家公开皮肤、本地拼正面预览 | `home_card,page` | Mojang 公开接口 |

## 现在是什么状态（别误读）

- **只有源码**：还没有正式签名、没有发布 APK、**没有上架工坊**
  （工坊当前仍为 0 条），也没有随任何正式版发布。
- 工坊条目草稿在 [workshop-prep](workshop-prep/README.md)，
  故意不放进 `plugins/listings/`：放进去就等于上架，
  且 CI 会下载 APK 核对签名指纹，现在没有正式包必然红灯。
- 真机未验证：源码按协议与示例工程写法完成，未在真机安装启用过。

## 怎么抄改成你自己的插件

1. 复制任意一个目录，改 `app/build.gradle.kts` 的
   `namespace` / `applicationId` 为你自己的包名，
   改 `AndroidManifest.xml` 的应用名、简介与能力声明
   （只声明真正用到的，批准页会逐项列给用户）。
2. 改 `PluginService.kt` 的卡片标题/副标题与业务逻辑；
   协议常量副本 `com/zynova/plugin/api/ZyNovaPlugin.kt`
   不要改，升级协议时从 ZyNova 仓库同步新版。
3. 用 Android Studio 打开目录构建 debug 包装真机自测
   （需要自备 Gradle wrapper，或用 Android Studio 生成）：
   ZyNova → 设置 → 插件，警告确认 + 锁屏验密后启用，
   验卡片、页面与禁用回退。
4. 正式分发前：生成你自己的固定 keystore 并离线备份，
   复制 `keystore.properties.example` 为 `keystore.properties`
   填本地路径与密码（已被 `.gitignore` 忽略，密码永不进仓库），
   `./gradlew :app:assembleRelease` 出正式签名包。
   **不要用 debug 签名上架，也不要沿用官方包名。**
5. 上架工坊：APK 发到你自己规范命名的仓库 Release
   （`zynova-<你的GitHub用户名小写>-<英文名称>`），
   再按仓库 `plugins/README.md` 提上架 PR。
   完整教程见 [插件开发教程](../../docs/zh/plugin-development.md)。

## 协议边界（三个示范共同遵守）

插件运行在自己进程，宿主只给非敏感状态（实例名 / 版本 /
登录布尔 / 最近世界），账号令牌、AI 密钥、签名永不进协议。
所以：帧率主题不显示游戏内 FPS（协议没有这个数据，不伪造）；
皮肤查看读不到你当前账号（手动输入正版玩家名查公开资料）；
服务器列表的 ping 在插件自己进程直连你填的地址，不经宿主。
