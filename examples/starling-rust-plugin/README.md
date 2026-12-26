# Starling Rust 版示范插件（非官方）

用 ZyNova 插件接口把 Starling（Rust 重写的 Minecraft Java 版，
只玩 Minecraft 26.3）做成**独立插件**的真插件工程：引擎成本
由插件承担，ZyNova 本体不再内置 Starling。插件在自己进程
运行，宿主只负责入口与启动。

> 本目录是真插件：云端构建时下载 Starling 官方 v0.9.3 arm64
> 构建产物并校验 SHA-256 后内嵌进插件包（不把 91MB 二进制
> 提交进仓库）。点开已装直接启动，未装解出到 ZyNova/Starling/
> 调系统安装器。工坊上架准备见 workshop-listing.json，正式签名
> 后填 certSha256 并发布到插件仓库 Release。

## 它示范了什么

- **引擎注册**：`MSG_REGISTER_ENGINE` 注册 `starling` 引擎
  （标题 / 副标题 / 版本支持 26.3），入口出现在 ZyNova
  下载页，与 Minecraft 26.3 放在一起；点击打开插件页面并
  带 `engine_id=starling`，插件在自己进程拉起引擎界面。
- **下载页入口**：`MSG_REGISTER_NAV_ENTRY` 在 download
  surface 注册入口，`MSG_REGISTER_SURFACE` 在下载页贡献
  说明卡片（布局只是数据，宿主校验渲染）。
- **数据独立**：引擎数据放公共目录 `ZyNova/Starling/`
  （与 `.Minecraft`、`logs` 并列），存档 / 模组 / 键位 /
  触控全是 Starling 独立一套，与 ZyNova 数据不互通；
  插件卸载不删该目录，是用户自己的文件。
- **账号互通、不读密钥**：宿主只给 `logged_in` 布尔状态，
  永不给账号令牌。插件据此提示「用与 ZyNova 相同的微软
  账号在 Starling 内登录」，登录与令牌保管在插件 / 引擎
  自己进程内完成（Keystore 密封、不明文落盘），
  账号令牌、AI 接口密钥、签名材料插件永远拿不到。
  这不是令牌同步：两边各存一份、互不读取。
- **许可证声明**：基于 Starling（PolyForm Shield 1.0.0 +
  Starling Additional Terms），非官方，链回原仓库
  <https://github.com/starling-client/starling>；插件与
  ZyNova 完全免费、无广告、无付费解锁、无付费推广。
  不用 Starling 的标志冒充自有功能，不用它的登录 / 更新 /
  遥测 / 签名服务，自更新禁用、更新随插件版本走。

## 把 Starling 本体放进来（正式插件作者做）

1. 从 Starling 官方仓库按其构建说明构建，或取官方 Release
   产物核对哈希；原生库（arm64-v8a）放插件
   `app/src/main/jniLibs/arm64-v8a/`，资产放
   `app/src/main/assets/starling/`（本目录有占位说明）。
2. 引擎 Activity / Service / Provider 声明在**插件自己的**
   manifest 里，数据目录固定 `ZyNova/Starling/`，禁用其
   自更新与安装流程。
3. 键位 / 触控保持 Starling 原生适配，不要改。
4. 改包名、固定 release 签名、递增 versionCode 后分发；
   换签名用户需重新批准。工坊上架走 `plugins/README.md`。

当前 Starling 只有 arm64-v8a 原生库，本真插件工程
`abiFilters` 只打 arm64-v8a；其它架构设备装不上是预期，
入口文案已写明。

## 构建与自查

1. Android Studio 打开本目录，或 `./gradlew :app:assembleDebug`
   （自备 Gradle wrapper）。
2. 装到手机，ZyNova → 设置 → 插件，启用本插件：
   确认警告（能力逐项列出，含 engine 高风险）+ 锁屏验密。
3. 打开下载页：应看到 Starling 引擎入口与说明卡片；
   点击进入插件页面，显示数据目录、账号状态与许可证声明。
4. 禁用插件：入口与卡片整包撤销，`ZyNova/Starling/`
   数据保留不删。

未真机验证：本示范未装 Starling 本体、未进 26.3 世界，
不宣称可用；正式插件须真机验键位、触控、登录与进世界。
