# 服务器列表（官方示范插件，未上架）

保存常用 Minecraft Java 版服务器，点刷新逐台 ping 显示
延迟 / 在线人数 / 服务器版本 / MOTD；主页卡片显示已保存台数，
点按打开列表页。ping 在插件自己进程直连你填的地址，
不在后台偷偷发请求，不带任何账号信息。

**说清边界**：不支持 SRV 记录解析（填直连地址或带端口）、
不支持基岩版服务器；列表只存插件自己 SharedPreferences，不上云。

- 包名：`com.zynova.official.serverlist`（抄改请换你自己的包名）
- 能力：`home_card,page`（最小声明）；清单声明 `INTERNET` 权限
  是插件自己联网 ping 用，批准时用户能在系统权限里看到。

## 抄改入口

- ping 协议（握手/状态请求/VarInt/MOTD 展平）：`ServerPing.kt`，
  想加 SRV 解析或玩家头像就在这里扩展。
- 列表存储：`ServerStore.kt`（加收藏/最近字段改这里）。
- 页面增删与刷新：`PluginPageActivity.kt`。
- 协议常量副本 `com/zynova/plugin/api/ZyNovaPlugin.kt` 不要改。

## 构建与自测

1. 用 Android Studio 打开本目录（或自备 Gradle wrapper 后
   `./gradlew :app:assembleDebug`），debug 包只适合自己调试。
2. APK 装到手机，ZyNova → 设置 → 插件，警告确认 + 锁屏验密启用。
3. 验主页卡片、点按打开页面、禁用后卡片撤销（主题插件还要验配色回退）。

## 正式签名与上架（还没做，差这几步）

- 本目录现在没有正式签名 keystore，release 构建在没有
  `keystore.properties` 时产出未签名 APK，不能上架；
  debug 包更不能冒充正式包。
- 上架前要：维护者用固定正式 keystore 签名（私钥离线保管、
  永不进仓库）→ APK 发到规范命名仓库的 Release →
  把 `workshop-prep/` 里对应条目草稿补真实 `certSha256` 与直链 →
  按工坊模板提 PR 并附真机截图与测试证据 → CI 绿后合并才算上架。
- 条目草稿与差哪一步见 [workshop-prep](../workshop-prep/README.md)。
