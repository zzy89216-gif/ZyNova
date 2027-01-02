# 帧率主题（官方示范插件，未上架）

按屏幕刷新率档位选主题配色预设：主页卡片显示当前预设与实例，
点按打开页面看面板刷新率（系统真实值）并切换五套预设
（电竞绿 / 深空蓝 / 熔岩橙 / 樱粉 / 石墨灰）或恢复默认主题。
切换实例、游戏启动/退出时卡片副标题会跟着更新。

**说清边界**：插件协议不提供游戏内实时帧率，本插件不显示、
也不伪造 FPS 数值；「帧率」指按屏幕档位选配色。

- 包名：`com.zynova.official.fpstheme`（抄改请换你自己的包名）
- 能力：`home_card,theme,page,state,events`（最小声明）
- 联网：否。偏好存插件自己 SharedPreferences。

## 抄改入口

- 加/改配色：只改 `ThemePresets.kt` 的 `PRESETS` 一行，
  页面按钮与卡片强调色自动跟上。
- 卡片文案与事件处理：`PluginService.kt`。
- 页面布局：`PluginPageActivity.kt`（原生 View，无 Compose 依赖）。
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
