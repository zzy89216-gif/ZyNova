# ZyNova 示例插件

最小可编译的 ZyNova 插件工程骨架，不纳入 ZyNova 主构建。

## 怎么用

1. 用 Android Studio 打开本目录，或命令行 `./gradlew :app:assembleDebug`
   （需要自备 Gradle wrapper，或用 Android Studio 生成）。
2. 把生成的 APK 装到手机上。
3. 打开 ZyNova → 设置 → 插件，启用「ZyNova 示例插件」：
   先确认警告，再通过锁屏密码验证。
4. 回主页看「插件卡片」区：示例卡片会显示当前实例，点 3 次打开插件页面；
   主题主色会变成紫色。禁用插件后卡片与主题自动撤销。

## 结构

- `app/src/main/AndroidManifest.xml`：声明插件 Service 与全屏页面。
- `PluginService.kt`：跨进程通信入口，注册卡片 / 主题 / 事件订阅。
- `PluginPageActivity.kt`：插件自己的全屏页面。
- `com/zynova/plugin/api/ZyNovaPlugin.kt`：协议常量，从 ZyNova 仓库复制，
  升级协议时同步更新这一份。

完整协议说明见仓库 `docs/zh/plugin.md`。
