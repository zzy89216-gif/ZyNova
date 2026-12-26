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
- `app/src/main/cpp/`：C/C++ 原生示范（NDK `.so`，插件进程 JNI）。
- `rust/`：Rust 原生示范（cargo-ndk 编 `.so`，见 `rust/README.md`）。
- `com/zynova/plugin/api/ZyNovaPlugin.kt`：协议常量，从 ZyNova 仓库复制，
  升级协议时同步更新这一份。

完整协议说明见仓库 `docs/zh/plugin.md`；从零照抄、签名打包与
工坊上架示范见 `docs/zh/plugin-development.md` 的
「从零照抄：30 分钟做一个能跑的示范插件」。
English guide: `docs/en/plugin-development.md`,
"Hands-on demo: build a working plugin from zero".

## 预期效果与自查

启用后主页出现示例卡片、主题主色变紫；点卡片计数，点满 3 次
打开插件页面；切换实例或启动游戏后卡片副标题更新；示例同时
演示首界面接管，禁用后卡片、主题与首界面布局全部回退。
只验证基础协议时，把清单能力收窄为
`home_card,theme,page,events,state`，避免一启用就接管首界面。
正式分发不要用示例包名和 debug 签名：改成自己的包名，
用固定 release 签名，递增 versionCode 后再发布。
