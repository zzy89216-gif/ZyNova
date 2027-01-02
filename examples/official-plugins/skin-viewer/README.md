# 皮肤查看（官方示范插件，未上架）

输入正版玩家名，查 Mojang 公开接口拿皮肤贴图，
本地拼出头像、全身正面与原贴图预览；主页卡片显示上次查询的名字。

**说清边界**：插件协议永不提供账号名/UUID/令牌，
本插件读不到你当前登录账号的皮肤，只能查你输入的正版玩家名
的公开资料；离线账号与第三方皮肤站的皮肤查不到。

- 包名：`com.zynova.official.skinviewer`（抄改请换你自己的包名）
- 能力：`home_card,page`（最小声明）；清单声明 `INTERNET` 权限
  是插件自己查公开接口用，不带登录令牌。

## 抄改入口

- 查询链路（名字→UUID→textures→皮肤直链）：`SkinApi.kt`。
- 贴图裁剪合成（现代 64x64 / 旧 64x32、经典/纤细模型）：
  `SkinRenderer.kt`，想做背面/3D 预览从这里扩。
- 页面：`PluginPageActivity.kt`。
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
