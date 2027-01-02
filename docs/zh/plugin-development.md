# APK 插件开发完整教程（实验性）

> **版本标注：28.7.10 测试版起提供（实验性）。** 本页描述的首界面自定义与 Python 能力自 28.7.10 测试版（预发布）起提供，
> **正式版已包含（28.7.5 正式版不含）**这些能力，28.7.5 正式版用户装了也不会出现对应入口。
>
> **总览：插件全部是 APK。** ZyNova 插件是独立安装的扩展 APP，
> 在自己的进程里运行，宿主绑定它的 Service、用 Messenger + Bundle 通信。
> 工坊只上架 APK 插件一种形态，不上架 JSON、Python 脚本或其他文件；
> JSON 布局与 Python 脚本是 **APK 插件内部生成首界面的两种写法**，
> 本地粘贴 Python 只作开发预览调试（JSON 本地导入/预览入口已删除）；正式分发必须打包成 APK 走工坊。
> 用户侧只装 APK，启用时走警告 + 锁屏验密，批准绑定包名与签名指纹。
>
> **边界：首界面能力只改首界面**（主页布局、侧边栏、启动按钮、顶栏、背景）；
> **下载、设置等二级页面官方布局不能改（当前正式版起可在页面底部追加入口卡片）**，导航只能跳转过去。
> 插件代码永不进入宿主进程，账号令牌、AI API 密钥、签名等敏感数据
> 永不进入协议，插件也读不到宿主私有目录。没有中央审核：
> 能力声明门控 + 用户批准 + 签名绑定是全部护栏，所以只声明真正用到的能力，
> 简介把能干什么写清楚。
>
> 本页中文为主版，英文版为核心译版；口径不一致时以中文为准。
> 协议未冻结（实验性），接口可能在后续版本增量调整；增量升级不破坏旧插件，
> 旧插件不声明新能力就完全不受影响。

## 三分钟看懂

1. 你的插件是一个普通 Android APK，多声明一个 exported Service，
   intent-filter action 写 `com.zynova.plugin.EXTENSION`，
   meta-data 写 API 版本与能力清单。
2. 用户在 ZyNova 设置 → 插件里启用它：宿主弹警告列清它声明的能力
   与不能做的事，用户锁屏验密后宿主绑定 Service，发 `MSG_HOST_HELLO`
   并把宿主 Messenger 放在 `replyTo`。
3. 插件往 `replyTo` 发消息注册主页卡片、主题、首界面布局、订阅事件，
   或请求宿主代办启动实例/打开页面；宿主按能力声明门控、校验、限流，
   回执或回调都走同一条 Messenger 通道。
4. 插件被禁用/卸载/进程被杀时，宿主撤销它的卡片、主题与首界面布局，
   回退上一个插件或默认样子；重连后宿主重发 HELLO，插件重新注册一切。

能做的事（按能力）：主页卡片、主题颜色、自己的全屏页面、接收事件、
请求宿主代办动作、读非敏感状态、写宿主日志、用 JSON 或内嵌 Python
生成整个首界面。不能做的事：碰令牌/密钥/私有数据、改下载设置等二级页面、
把代码注入宿主进程、绕过警告验密、静默安装/卸载任何应用。

## 从零照抄：30 分钟做一个能跑的示范插件

下面这条线不依赖工坊、不接管首界面，先做一个最小但完整闭环：
主页卡片显示当前实例，点卡片打开插件自己的页面，主题主色变紫，
切换实例或启动游戏后卡片副标题更新。跑通后再按后面的章节加
首界面布局、JSON 或 Python。仓库里的 `examples/plugin-sample/`
就是这套示范的完整工程，还额外演示了首界面接管；只想先验证
基础协议时，照本节把能力收窄即可。

### 第 0 步：准备与命名

1. 装 JDK 17、Android Studio 与 Android SDK 35；手机设置锁屏密码，
   安装当前 ZyNova，并准备数据线或无线调试。
2. 先定三个名字，后面不要随手改：
   - 显示名：例如「实例状态卡」；
   - 包名：例如 `io.github.alice.instancestatus`，发布后不要换；
   - 工坊仓库名：例如 `zynova-alice-instance-status`，
     格式必须是 `zynova-(作者 GitHub 用户名小写)-(英文名称)`。
3. 从第一版就准备正式签名。调试包可以先用 debug 签名验证流程，
   但准备给别人或上工坊前必须换成自己的固定 release 签名；
   换签名会让已启用用户重新警告和锁屏验密。

### 第 1 步：复制示例工程并改身份

把仓库 `examples/plugin-sample/` 复制到你自己的目录，不要直接在
ZyNova 仓库里改示例。至少改这四处：

| 文件 | 改什么 |
|---|---|
| `settings.gradle.kts` | `rootProject.name` 改成你的工程名 |
| `app/build.gradle.kts` | `namespace`、`applicationId` 改成你的包名；`versionCode=1`、`versionName="1.0.0"` |
| `AndroidManifest.xml` | `android:label`、Service 的 `DESCRIPTION` 改成你的插件名与真实简介 |
| Kotlin 文件的 `package` 与目录 | 与新包名一致；协议副本仍保留在 `com/zynova/plugin/api/`，不要改它的包名和常量值 |

示例没有 Gradle wrapper。用 Android Studio 打开目录会自动生成；
命令行则先在工程根目录执行 `gradle wrapper`，之后统一用
`./gradlew`。不要把 ZyNova 主工程的 wrapper、签名文件或
`local.properties` 复制进插件仓库。

### 第 2 步：先只声明五项能力

基础示范只用 `home_card,theme,page,events,state`。把示例清单中
Service 的能力改成：

```xml
<meta-data
    android:name="com.zynova.plugin.CAPABILITIES"
    android:value="home_card,theme,page,events,state" />
```

这样启用警告只会列出真正用到的能力，也不会一启用就接管首界面。
以后每加一项功能，先加对应能力，再发对应消息；只发消息不声明，
宿主会拒绝或静默丢弃。`API_VERSION` 新插件写 `2`（宿主兼容 `1`），且与
`CAPABILITIES` 一起写在 Service 的 meta-data 上。

### 第 3 步：理解 Service 的五段代码

打开 `PluginService.kt`，按顺序看，不要一上来全改：

1. `incoming` 是插件自己的 Messenger。宿主发来的每条消息都进这里，
   用 `message.what` 区分类型。
2. 收到 `MSG_HOST_HELLO` 时先保存 `message.replyTo` 到 `host`。
   后续所有注册、订阅和代办请求都发给这个 Messenger；
   每次重连都会收到新的 HELLO，所以卡片、主题和订阅都要在这里重发。
3. HELLO 的 `data` 带非敏感状态。示范读取
   `STATE_CURRENT_INSTANCE`，没有当前实例时显示「未选择」。
4. `registerCard()` 发 `MSG_REGISTER_CARD`。同一个 `card_id`
   再发一次就是更新卡片，不会多出一张；标题最多 80 字、
   副标题最多 160 字。
5. `MSG_CARD_CLICKED` 是卡片点击回调。示范累计点击，点满 3 次后
   发 `MSG_REQUEST_ACTION`，动作写 `ACTION_OPEN_PLUGIN_PAGE`。
   注意：打开自己的页面同时需要 `page` 能力；正式插件还应处理
   `MSG_ACTION_RESULT`，把失败原因显示给用户，不要假设一定成功。

事件分支收到 `MSG_EVENT` 后更新卡片。订阅必须在每次 HELLO 后
用 `MSG_SUBSCRIBE_EVENTS` 全量重发；它不是增量追加，
最后一次发送的集合就是全部订阅。

### 第 4 步：构建、安装、启用

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

然后在手机上：

1. 打开 ZyNova → 设置 → 插件，找到你的插件；
2. 打开开关，核对警告里的包名、能力和简介；
3. 点继续验证并完成锁屏验密；
4. 回主页确认出现插件卡片、主题主色变化；
5. 点卡片 3 次，确认打开插件自己的全屏页面；
6. 切换实例，确认卡片副标题更新；
7. 禁用插件，确认卡片和主题立即撤销；再启用，确认不用重新验密
   （同包名、同签名时）。

这七项都对，才算基础闭环跑通。任何一项不对，先看文末排错表，
不要先怀疑协议：最常见的是能力没声明、meta-data 放错层级、
Service 没导出、包名与宿主相同，或手机没设锁屏凭据。

### 第 5 步：改成你自己的功能

按这个顺序加功能，每加一项就真机验一项：

1. **卡片内容**：先只改标题、副标题和强调色；动态数据来自你自己的
   存储、网络或 HELLO 状态，不要把长文塞进卡片。
2. **自己的页面**：配置、列表、登录你自己的服务等都放
   `PluginPageActivity` 或你自己的 Activity；宿主设置只提供启用开关。
3. **事件**：只订阅真正需要的事件。`game_launched` 只表示启动请求
   被受理，不保证游戏最终进入；`game_exited` 当前可能收不到，
   关键清理不要只挂在它上面。
4. **代办动作**：需要启动实例或打开官方页面时发 2007，并处理 1005
   回执。动作有节流，失败时读 `message`，不要自动重试轰炸。
5. **首界面**：基础闭环稳定后，再声明 `home_layout`，二选一走
   [JSON 册](custom-home.md) 或 [Python 册](custom-home-python.md)。
   示例工程默认会接管首界面；正式插件必须保留设置入口，
   并验证禁用、长按恢复和坏布局回退。
6. **联网**：在自己的清单声明 `INTERNET`，简介明说联网用途和
   发送的数据。宿主不会替你申请权限，也不会把账号令牌或
   AI 密钥给你；不要诱导用户在插件页填 ZyNova 密码、令牌或验证码。

### 第 6 步：正式签名与发布包

生成并离线备份 keystore。密码不要写进仓库、聊天、议题或 PR；
本地用未提交的 `keystore.properties`，CI 用 Actions Secrets。

```bash
keytool -genkeypair -v -keystore release.jks -alias plugin \
  -keyalg RSA -keysize 2048 -validity 10000
./gradlew :app:assembleRelease
apksigner verify --print-certs \
  app/build/outputs/apk/release/app-release.apk
```

发布前逐项核对：包名、versionCode、versionName、签名指纹、
能力清单、简介、权限、图标和最低宿主版本。把 APK 发到你自己
规范命名的 GitHub 仓库 Release，不要把 APK 或私钥提交进 ZyNova。

### 第 7 步：工坊上架示范

假设作者是 `alice`、插件显示名是「实例状态卡」，在 ZyNova
仓库 fork 中只新增 `plugins/listings/实例状态卡.json`：

```json
{
  "name": "实例状态卡",
  "description": "在主页显示当前实例，点按打开插件页面；不联网",
  "author": "alice",
  "packageName": "io.github.alice.instancestatus",
  "versionName": "1.0.0",
  "versionCode": 1,
  "downloadUrl": "https://github.com/alice/zynova-alice-instance-status/releases/download/v1.0.0/instance-status-1.0.0.apk",
  "certSha256": "AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99",
  "homepage": "https://github.com/alice/zynova-alice-instance-status"
}
```

上例指纹只是格式示范，必须换成你 APK 的真实 SHA-256 指纹。
提 PR 时 compare 链接带 `?quick_pull=1&template=plugin_listing.md`，
附真机截图与测试证据：至少包括启用警告、主页效果、插件页面、
禁用后回退。CI 会下载 APK 核对包名、版本和指纹；
CI 绿不等于自动合并，描述不真实或没截图仍会被打回。

更新时只改自己这一条记录，`versionCode` 必须递增；
同签名用户覆盖安装不用重新验密。换签名、换包名、换作者、
换下载仓库都属于身份变更，必须在 PR 明说并走对应标签流程，
不能同版本号偷偷换包。

## 环境准备

- **JDK 17**、**Android SDK**（compileSdk 35、minSdk 26、targetSdk 35
  与示例工程一致即可；minSdk 更低也能装，但宿主只保证示例口径）。
- **Android Studio** 或命令行 Gradle。示例工程不带 Gradle wrapper，
  用 Android Studio 打开会自动生成，或自己 `gradle wrapper` 后
  `./gradlew :app:assembleDebug`。
- **一台真机**（或模拟器）：装 ZyNova 正式版（插件系统实验性，协议未冻结；工坊当前为 0 条（Starling Rust 版插件已下架、独立仓库已删除））+ 你的插件 APK。手机须设锁屏密码/PIN/图案，
  否则无法启用任何插件。
- **固定签名密钥**：从第一版就用正式 keystore 签名并妥善备份。
  换签名 = 所有用户重新警告验密，工坊更新还要走指纹变更审核；
  debug 签名只适合自己调试，不要拿 debug 包上架。
- 语言不限于 Kotlin：协议是 Messenger + Bundle，Java 同样能写；
  本教程与示例用 Kotlin。内嵌 Python 写法额外需要 Chaquopy
  （见 [Python 册](custom-home-python.md)），包体约 +15~25MB。

## 项目结构

最小工程照抄仓库 `examples/plugin-sample/`：

```text
your-plugin/
  settings.gradle.kts
  build.gradle.kts              # android + kotlin 插件版本
  gradle.properties
  app/
    build.gradle.kts            # namespace/applicationId/版本/SDK
    src/main/
      AndroidManifest.xml       # Service + 能力声明（必需），页面 Activity（可选）
      java/com/example/yourplugin/
        PluginService.kt        # 通信入口：收 HELLO、注册卡片/主题/布局、接回调
        PluginPageActivity.kt   # 自己的全屏页面（可选）
      java/com/zynova/plugin/api/
        ZyNovaPlugin.kt         # 协议常量副本，从 ZyNova 仓库复制，不依赖宿主类
      assets/
        home.json               # JSON 写法：首界面布局（可选）
        home.py                 # Python 写法：首界面脚本（可选，二选一或混用）
      python/                   # Python 写法才有：zynova.py + home_runner.py
```

`app/build.gradle.kts` 关键项（改成你自己的包名与版本）：

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.yourplugin"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.yourplugin"  // 包名，批准与工坊记录都绑它
        minSdk = 26
        targetSdk = 35
        versionCode = 1        // 每次更新必须递增，工坊据此提示更新
        versionName = "1.0.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
}
```

包名规则：至少两段、每段以字母开头、只含字母/数字/下划线，
全工坊不重复（大小写不同也算重复）。别用 `com.zynova.*` 冒充官方，
含「官方/official」字样且作者不是维护者的插件名会被工坊 CI 拦截。

## AndroidManifest 与能力声明

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- 按需声明你自己 APP 的权限，如联网 INTERNET；
         宿主不会替你申请，也不会因为声明了就放行协议外的事 -->
    <application
        android:label="你的插件名"
        android:theme="@android:style/Theme.Material.NoActionBar">

        <service
            android:name=".PluginService"
            android:exported="true">
            <intent-filter>
                <action android:name="com.zynova.plugin.EXTENSION" />
            </intent-filter>
            <meta-data
                android:name="com.zynova.plugin.API_VERSION"
                android:value="1" />
            <meta-data
                android:name="com.zynova.plugin.CAPABILITIES"
                android:value="home_card,theme,page,events,actions,state,log,home_layout" />
            <meta-data
                android:name="com.zynova.plugin.DESCRIPTION"
                android:value="一句话说明这个插件是做什么的" />
        </service>

        <!-- 可选：插件自己的全屏页面 -->
        <activity
            android:name=".PluginPageActivity"
            android:exported="true"
            android:label="你的插件名">
            <intent-filter>
                <action android:name="com.zynova.plugin.EXTENSION_PAGE" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

要点，踩错任何一条都会「装了但用不了」：

- `API_VERSION` **必填**，当前支持 `1` 与 `2`，新插件建议写 `2`；宿主目前不按 API 版本拦截 v2 能力，只按能力声明门控。缺失（读到 0）或写了宿主
  不支持的版本，插件会被判定 API 版本不受支持：列表里能看见、开不了。
- `API_VERSION` 与 `CAPABILITIES` 都写在 **Service 的 meta-data** 上，
  不要拆开放到 application 级（宿主优先读 Service 级，
  application 级会被整个遮蔽，容易写了个寂寞）。
- Service 必须 `exported=true` 且不加权限保护，否则宿主绑不上，
  列表里标注不可绑定。页面 Activity 同理，非导出或加了权限就打不开。
- `DESCRIPTION` 可选，字面量或 `@string` 资源，最长 120 字，
  显示在插件管理页卡片里。把「改首界面/是否联网/存什么」写进简介，
  用户批准前看得清。
- 宿主已在自己 manifest 的 `<queries>` 里声明两个插件 intent，
  Android 11+ 包可见性不用你操心。

### 能力清单（声明了才能用，没声明的消息被拒绝或丢弃）

| 能力 | 能干什么 | 对应消息 |
|---|---|---|
| `home_card` | 注册/注销主页卡片 | 2001/2002，点击回调 1002 |
| `theme` | 注册/清除主题颜色覆盖 | 2003/2004 |
| `page` | 打开插件自己的全屏页面 | 代办动作 `open_plugin_page` |
| `events` | 订阅宿主事件 | 2005 订阅，1003 推送 |
| `actions` | 请求宿主代办动作 | 2007，结果回执 1005 |
| `state` | 读非敏感状态 + 首界面 ctx | HELLO/1004 状态字段，1007 的 `ctx_json` |
| `log` | 写宿主日志 | 2008 |
| `home_layout` | 用 JSON/Python 生成整个首界面（实验性） | 1007 请求、2009 注册、2010 清除、1008 按钮回调。别名 `home` 等价 |
| `python_home` | 官方 Python 支持插件专用：当本地预览运行时 | 1009/2011。**普通插件不要声明**，内嵌 Python 分发用 `home_layout` 即可 |

能力声明是强制门控不是装饰：警告弹窗会把声明的能力逐项列给用户看，
并明说不能做的事（碰令牌密钥、改下载设置页、绕过验密）。
只声明真正用到的——声明越多，用户越不敢开，工坊审核也会问。

## 生命周期与协议总览

```text
用户启用（警告+锁屏验密，批准绑包名+签名指纹）
  → 宿主绑定 Service → MSG_HOST_HELLO(1001, replyTo=宿主 Messenger, 附状态)
  → 插件注册卡片/主题/布局、订阅事件（每次 HELLO 后都要重做）
  → 运行期：点击回调 / 事件推送 / 代办动作 / 布局请求与按钮回调
  → 进程被杀：宿主退避自动重连并重发 HELLO，卡片/主题/布局保留不闪烁
  → 用户禁用：宿主发 MSG_DISABLE(1006，仅已连接时送达) 后解绑并撤销一切
  → 卸载：批准记录与注册内容一并清理，重装要重新警告+验密
```

- **每次收到 HELLO 都重新注册全部**卡片、主题、事件订阅与首界面布局，
  不要假设断线前的注册还保留。订阅是全量替换不是增量。
- `1006` 只在插件当前已连接时送达；进程已被杀、重连中被禁用时收不到，
  宿主直接解绑撤销。必须做的清理不要只挂在 `1006` 上。
- 连续绑定/运行失败会熔断停止重连并在管理页显示失败状态
  （门槛已收紧，红字写明最近一次失败原因）；用户点插件页
  「重新加载」（或关开开关）或更新插件后可恢复。每次打开/
  回到启动器、进入首界面时宿主会主动重绑激活已启用插件进程；
  插件更新/重装后宿主强制解绑绑新进程（热加载），插件须在
  每次 HELLO 时重新注册全部能力。首界面布局连续 3 次坏数据
  单独熔断布局更新（保持上次好布局），见熔断回退一节。
- 全部消息每插件 10 秒最多 60 条，超限静默丢弃、不回结果（只记宿主日志）。
  只有代办动作（2007）与布局注册（2009）有结果回执（1005）；
  其余校验不过的消息（卡片 id 不合法、标题为空、超卡片上限、未知消息）
  静默忽略、无回执，插件不要等回复。
- 字段类型写错按未提供处理或整条丢弃，细则见各消息与字段上限表。

### 消息全表

宿主 → 插件：

| 编号 | 常量 | data | 说明 |
|---|---|---|---|
| 1001 | `MSG_HOST_HELLO` | 状态字段（声明 `state` 才有，见下） | 绑定后第一条，`replyTo` 是宿主 Messenger，务必存下来 |
| 1002 | `MSG_CARD_CLICKED` | `card_id` String | 主页卡片被点击 |
| 1003 | `MSG_EVENT` | `event` String，`instance` String 可缺省 | 订阅的事件发生 |
| 1004 | `MSG_STATE` | 状态字段 | 2006 查询的回复 |
| 1005 | `MSG_ACTION_RESULT` | `action` String、`ok` Boolean、失败时 `message` String | 2007 代办与 2009 布局注册的结果回执 |
| 1006 | `MSG_DISABLE` | — | 用户禁用，宿主即将解绑（仅已连接时送达） |
| 1007 | `MSG_REQUEST_HOME_LAYOUT` | `request_id` String；声明 `state` 时另带 `ctx_json` String | 请求首界面布局，HELLO 后与用户刷新时发送；不阻塞等待，迟到回复可生效 |
| 1008 | `MSG_HOME_LAYOUT_BUTTON` | `button_id` String | 首界面布局按钮被点击（`plugin_callback` 的 id） |
| 1009 | `MSG_PYTHON_HOME_RUN` | `script/ctx_json/store_json/allow_network/request_id` | 仅官方 Python 支持插件：运行本地预览脚本 |

插件 → 宿主（发到 HELLO 的 `replyTo`）：

| 编号 | 常量 | data | 需能力 |
|---|---|---|---|
| 2001 | `MSG_REGISTER_CARD` | `card_id/title/subtitle` String，`accent_argb` Long | `home_card` |
| 2002 | `MSG_UNREGISTER_CARD` | `card_id` String | `home_card` |
| 2003 | `MSG_REGISTER_THEME` | `primary_argb/secondary_argb/tertiary_argb` Long，缺省不覆盖该色 | `theme` |
| 2004 | `MSG_CLEAR_THEME` | — | `theme` |
| 2005 | `MSG_SUBSCRIBE_EVENTS` | `events` String，逗号/分号/空格分隔 | `events` |
| 2006 | `MSG_REQUEST_STATE` | — | `state`（没声明只回 `api_version`） |
| 2007 | `MSG_REQUEST_ACTION` | `action/instance/target` String | `actions`（`open_plugin_page` 需 `page`） |
| 2008 | `MSG_LOG` | `tag/message` String | `log` |
| 2009 | `MSG_REGISTER_HOME_LAYOUT` | `layout_json` String，可选 `request_id` 回填 | `home_layout` |
| 2010 | `MSG_CLEAR_HOME_LAYOUT` | — | `home_layout` |
| 2011 | `MSG_PYTHON_HOME_RESULT` | `layout_json/store_json/actions_json` 或 `error/error_line` | `python_home`（官方支持插件专用） |

协议常量唯一定义在仓库
`modules/ZyNova/ZalithLauncher/java/com/zynova/plugin/api/ZyNovaPlugin.kt`，
把这个文件复制进你的工程即可，不需要依赖宿主任何类；
示例工程里已附一份，协议增量升级时同步更新这一份。
常量名与编号以该文件为准，本页表格与之逐项对齐。

### 状态字段（声明 `state` 才给）

HELLO 与 1004 的 data：`api_version` Int（宿主协议版本）、
`current_instance` String（无当前实例时缺省）、
`minecraft_version` String（可缺省）、`logged_in` Boolean
（只给是否已登录，永不给令牌与账号标识）、
`recent_worlds` StringArrayList（最近世界名，最多 4 个）。
未声明 `state` 时只带 `api_version`，其余一律不给。

首界面 ctx（1007 的 `ctx_json`，同样需 `state`）字段更多：
`version/greeting/instances[]/recent[]/favorites[]/download`，
逐项说明见 [Python 册 ctx 全表](custom-home-python.md)，
JSON 写法动态拼布局时解析同一份 JSON 即可。

### 字段上限与截断（超限不报错，按表截断或丢弃）

| 字段 | 规则 |
|---|---|
| `card_id` | 匹配 `^[A-Za-z0-9._-]{1,64}$`，不合规整条丢弃 |
| 卡片 `title` | 去首尾空白后截断 80 字，为空丢弃 |
| 卡片 `subtitle` | 截断 160 字 |
| 每插件卡片数 | 最多 8 张，更新已有不占新名额，超额新卡片静默丢弃 |
| 颜色 `*_argb` | 须为 Long 且在 `0..0xFFFFFFFF`，缺省/越界/类型不对视为未提供 |
| `events` | 截断 256 字后解析，白名单外名字丢弃；传空等于取消全部订阅 |
| 代办 `action`/`target` | 截断 64 字；`instance` 截断 128 字（截断后可能匹配不到实例，传完整名别超长） |
| 日志 `tag`/`message` | 截断 32 / 500 字 |
| `layout_json` | 上限 256KB，组件/嵌套等限额见 JSON 册；校验失败回 `ok=false` 人话原因 |


## 首界面能力：JSON 与 Python 两种写法

声明 `home_layout`（或别名 `home`）后，插件可以生成整个首界面：
主页布局 + 侧边栏位置与导航排序 + 启动按钮 + 顶栏 + 背景。
下载、设置等二级页面官方布局不能改（当前正式版起可在页面底部追加入口卡片），导航只能跳转；进入二级页面恢复官方布局，
返回首界面再套插件外壳。两种写法共用同一套渲染、组件、动作与护栏：

| 写法 | 适合 | 教程 |
|---|---|---|
| JSON 布局数据 | 布局固定、只改文字颜色位置；包体小 | [APK 插件用 JSON 写首界面布局](custom-home.md)：shell 全字段、layout 全部组件/属性（含 `skin_preview` 皮肤 3D 模型）、动作表、变量 `{{version}}` 等、showWhen、画布、三个完整模板 |
| 内嵌 Python 生成 | 按数据排序筛选分组、按条件换外壳、计数状态、画布计算、随机启动 | [APK 插件内嵌 Python 生成首界面](custom-home-python.md)：`from zynova import home, ui` 全 API、ctx 数据、on_click 回调、home.store、画布、完整示例 |

接法要点（两册有完整代码）：

- JSON：布局放 `assets/home.json` 或代码常量，收到
  `MSG_REQUEST_HOME_LAYOUT`（1007）时以 `MSG_REGISTER_HOME_LAYOUT`
  （2009）的 `layout_json` 返回；声明 `state` 时请求带 `ctx_json`
  非敏感数据，可动态拼布局。
- Python：`home.py` 放 `assets/`，复制模板工程
  `examples/python-home-support/` 的 Chaquopy 配置、`zynova.py`、
  `home_runner.py` 与 Kotlin 入口服务，在插件进程隔离运行，
  `build(ctx)` 结果转 shell+layout 以 2009 注册。脚本默认无文件无网络，
  联网须清单声明 `INTERNET`、简介明说、模板开关打开。
- 按钮回调：布局按钮写 `id` + `action: plugin_callback`，
  点击时宿主发 `MSG_HOME_LAYOUT_BUTTON`（1008）带 `button_id`，
  插件处理后可重新注册一份新布局刷新首界面。
- 本地粘贴 Python 只作开发预览调试（JSON 本地导入/预览入口已删除；设置 → 插件里的预览区，
  Python 预览靠官方支持插件 APK 当运行时）；正式分发打包进 APK 走工坊，
  不要发 JSON/.py 文件让用户导入。
- 皮肤模型：布局里放 `{ "type": "skin_preview", "height": 320, "animation": "idle", "rotate": true }`
  （Python 为 `ui.skin_preview(...)`），宿主渲染当前账号皮肤 3D 模型；
  插件只能声明样式，拿不到皮肤文件/账号 id/令牌，无账号回退默认
  Steve，一页最多 2 个。属性全表见 JSON 册 skin_preview 一节。
- 护栏：设置入口不能全藏（自动保留一个并警告）、启动按钮 `home_only`
  无启动动作警告、坏布局保持上次好布局或默认、连续 3 次坏布局熔断、
  长按主页空白/禁用插件恢复默认。布局只是数据，代码不进宿主进程，
  令牌/密钥不进协议——没有把插件代码加载进宿主的真内存注入，
  想改宿主本身请 fork 源码（GPL-3.0 + 附加条款，见仓库 LICENSE/NOTICE），
  不要指望插件协议开放二级页面。

## 主页卡片

声明 `home_card` 后，HELLO 后发 2001 注册卡片，显示在主页插件卡片区
（自定义首界面布局时在布局下方照常展示）：

```kotlin
send(ZyNovaPluginApi.MSG_REGISTER_CARD, Bundle().apply {
    putString(ZyNovaPluginApi.KEY_CARD_ID, "status_card")
    putString(ZyNovaPluginApi.KEY_TITLE, "我的插件")
    putString(ZyNovaPluginApi.KEY_SUBTITLE, "当前实例：$instance")
    putLong(ZyNovaPluginApi.KEY_ACCENT_ARGB, 0xFF6750A4)
})
```

- 同 `card_id` 再发 2001 是更新内容，不占新名额；每插件最多 8 张。
- 2002 注销自己的某张卡片；禁用/卸载时全部自动撤销。
- 点击回调 1002 带 `card_id`。卡片点击里可以更新卡片、注册新布局、
  请求代办动作（如打开自己的页面），但代办有节流，别连点刷动作。
- 标题/副标题会清洗截断（80/160 字），别把长文案塞卡片，
  长内容放自己的全屏页面。

## 主题覆盖

声明 `theme` 后发 2003 注册主题色，立即生效：

```kotlin
send(ZyNovaPluginApi.MSG_REGISTER_THEME, Bundle().apply {
    putLong(ZyNovaPluginApi.KEY_PRIMARY_ARGB, 0xFF6750A4)
    // secondary/tertiary 缺省或越界 = 不覆盖该色
})
```

- 三个颜色都是 32 位 ARGB Long（`0xAARRGGBB`），类型写错视为未提供。
- 多个插件同时注册主题时最后注册的生效；禁用/清除（2004）后
  自动回退到上一个插件的主题，没有则官方主题。
- 主题只改颜色，不改布局；首界面布局与主题可同时生效。

## 独立全屏页面

声明 `page` 能力 + 清单里 exported 的 `EXTENSION_PAGE` Activity，
就是插件自己的全屏页面，想怎么画怎么画（自己的 UI、存储、网络权限）：

- 打开方式：用户在插件管理页点「打开插件页面」；或插件发代办动作
  `open_plugin_page`（需 `page` 能力且页面可拉起，否则回 `ok=false`）。
- 注意区分：布局动作 `open_plugin_page`（JSON/Python 按钮）打开的是
  设置里的插件页；代办动作 `open_plugin_page`（2007）打开的是
  插件自己的页面。同名不同路，写代码时看清上下文。
- 页面里需要宿主数据时，自己通过 Service 通信或读插件私有存储；
  页面进程与 Service 同属插件，令牌/密钥依然拿不到。
- 配置类 UI 放自己页面：宿主设置里对插件只有一个启用开关，
  不提供插件配置项托管。

## 事件订阅

声明 `events` 后发 2005 订阅，宿主以 1003 推送：

```kotlin
send(ZyNovaPluginApi.MSG_SUBSCRIBE_EVENTS, Bundle().apply {
    putString(ZyNovaPluginApi.KEY_EVENTS,
        ZyNovaPluginApi.EVENT_INSTANCE_CHANGED + "," +
        ZyNovaPluginApi.EVENT_GAME_LAUNCHED)
})
```

| 事件 | 何时发 | data |
|---|---|---|
| `game_launched` | 启动请求真被宿主受理（进入启动流程） | `instance` 实例名 |
| `game_exited` | 游戏退出（协议保留） | `instance` 可缺省 |
| `instance_changed` | 当前选中实例变化 | `instance` |
| `download_finished` | 下载完成 | `instance` 可缺省 |

- 订阅全量替换：每次 2005 的集合就是全部订阅，传空或全是未知名字
  等于取消全部；白名单外名字丢弃。每次 HELLO 后重新订阅。
- `game_launched` 表示启动已被受理，不代表游戏成功进入
  （随后仍可能启动失败）；游戏已在运行只是切回、启动流程中被忽略、
  具名实例不存在时不发。
- **`game_exited` 已知限制**：当前版本发射路径有问题，插件可能收不到，
  尚未真机验证；不要把关键清理只挂在它上面，修复后本页同步更新。
- 事件里只有事件名与实例名，没有账号、路径、令牌等敏感字段。

## 宿主代办动作

声明 `actions` 后发 2007 请求宿主以自己身份代办，
宿主以 1005 回 `ok` 与失败原因 `message`：

| action | 参数 | 说明 |
|---|---|---|
| `launch_instance` | `instance` 可缺省 | 启动指定实例，缺省启动当前选中；具名找不到回 `ok=false`，绝不改启当前实例 |
| `launch_recent` | — | 继续最近游玩/当前选中，等价不带实例的 launch_instance |
| `open_instances` | — | 打开实例列表（官方页，只能跳转） |
| `open_download` | — | 打开下载页（官方页，只能跳转） |
| `open_settings` | `target` 必填 | 打开设置页，target 取 `basic/game/renderer/network/ai/advanced/plugins/about`，其余回 `ok=false` |
| `open_plugin_page` | — | 打开插件自己的页面，需 `page` 能力 |

- 节流：每插件最小间隔 2 秒、相同动作+参数 5 秒内去重、
  全部插件合计有窗口上限；超限回 `ok=false` 并带原因，不要重试轰炸。
- 启动仍过宿主全部检查：未成年时间锁、游戏已运行只切回不重复启动、
  启动流程进行中忽略。回 `ok=true` 表示受理，不保证游戏最终进得去。
- 未声明 `actions`（或 `open_plugin_page` 未声明 `page`）直接拒绝并回原因。
- 布局按钮的动作（JSON/Python 册动作表）与代办动作是两套入口、
  同一套白名单语义；布局里能点的，脚本/插件代码里也能请求，
  反之亦然，但布局动作不占代办节流、代办动作有回执。

## 权限与批准页

- 插件用自己 APP 的权限与私有存储，与宿主无关：联网声明 `INTERNET`，
  存文件用自己私有目录。宿主不替插件申请权限，也不开放自己的权限。
- 用户启用时警告弹窗逐项列出声明能力的人话说明（改首界面/联网相关/
  存小状态等以能力与简介为准），并明说不能做的事：
  碰账号令牌、AI 密钥与启动器私有数据；改下载、设置等二级页面；
  绕过警告与锁屏验密，换签名必须重新批准。
- 批准绑定**包名 + 签名证书指纹集合**。同签名更新不用重新验密；
  换签名（包括被别人重新打包）自动断开并要求重新警告+验密，
  旧批准不沿用。设备没设锁屏凭据时无法启用任何插件。
- 「撤销批准」后下次启用重新验密；卸载清理批准与注册内容。
- 无中央审核不等于无规矩：能力最小化、简介如实、联网明说、
  不仿冒官方与他人插件。工坊上架审核看描述真实性与截图证据，
  上架只代表收录进目录，不代表官方背书。

## 签名与指纹

1. 生成正式 keystore 并备份（丢了就只能换签名，所有用户重新验密）：

```bash
keytool -genkeypair -v -keystore release.jks -alias plugin \
  -keyalg RSA -keysize 2048 -validity 10000
```

2. 在 `app/build.gradle.kts` 配 signingConfigs（密码别提交进仓库，
   用环境变量或本地 `keystore.properties` 并加入 .gitignore），
   release 构建用正式签名。APK 必须是唯一签名者。
3. 取签名证书 SHA-256 指纹，工坊记录 `certSha256` 填这个
   （冒号分隔十六进制）：

```bash
keytool -printcert -jarfile plugin.apk
# 或
apksigner verify --print-certs plugin.apk
```

4. 每次发版保持同一签名、递增 `versionCode`。同 `versionCode`
   换下载直链会被工坊 CI 拦截（防同版本偷换包）。

## 构建打包

```bash
./gradlew :app:assembleRelease
# 产物 app/build/outputs/apk/release/app-release.apk
```

- 自查：包名、versionCode/versionName、签名指纹、清单能力、
  DESCRIPTION、权限清单与简介是否对得上。
- APK 不要提交进 ZyNova 仓库，也不要提交进你的源码仓库大文件；
  发到你自己仓库的 GitHub Release，工坊记录填 Release 直链。
- 内嵌 Python 的插件确认只出 arm64、包体可接受（解释器约 +15~25MB），
  `assets/home.py` 已打进包、模板 Python 文件齐全。

## 真机安装调试

1. 手机装 ZyNova 最新正式版 + 你的插件 APK（`adb install -r plugin.apk`
   或文件管理器安装；首次可能要允许安装未知应用）。
2. ZyNova → 设置 → 插件，找到你的插件开开关：核对警告弹窗里
   包名、签名指纹短码、能力清单与你声明的一致，锁屏验密启用。
3. 逐项验：卡片出现与点击、主题生效与禁用回退、页面打开、
   事件触发（切实例、启动游戏）、代办动作回执、首界面布局生效与
   按钮回调、进下载/设置恢复官方布局、返回首界面外壳回来、
   长按主页空白恢复、禁用后一切撤销。
4. 坏路径也要验：故意发坏布局（未知组件、藏光设置入口）、
   脚本报错/死循环、插件进程被杀后重连、换签名包覆盖安装应要求
   重新验密、没设锁屏时无法启用。
5. 看日志：插件声明 `log` 后用 2008 写宿主日志定位问题；
   宿主侧拒绝/丢弃原因也记日志。`adb logcat` 看你自己进程的崩溃。
6. 更新调试：同签名递增 versionCode 覆盖安装，批准不重走；
   改了能力声明后禁用再启用，确认批准页清单更新。

## 工坊投稿：记录字段与 PR/CI 校验

工坊只上架 APK。完整规则以仓库 `plugins/README.md` 为准，要点：

1. 插件 APK 发到**你自己仓库的 Release**（不要把 APK 提交进 ZyNova 仓库）。
2. Fork ZyNova 仓库，只新增一个文件
   `plugins/listings/<插件名>.json`（文件名与文件内 `name` 完全一致），
   不要动别人的记录，不要在同一 PR 改校验脚本/workflow/文档，CI 会拦截。
3. 提 PR 带上架模板参数（多模板时不会自动套用）：
   `https://github.com/zzy89216-gif/ZyNova/compare/main...<你的分支>?quick_pull=1&template=plugin_listing.md`
   填齐信息、附实机截图与测试证据、勾完自查清单。无截图不合并。
4. 等 CI「Plugin Index Check」变绿，维护者核对描述真实性后合并即上架。
   PR 分支合并后保留不删（仓库规矩：所有分支都不删）。

记录字段：

| 字段 | 必填 | 说明 |
|---|---|---|
| `name` | 是 | 插件名 1–40 字，与文件名一致；禁文件名非法字符/首尾空格/尾随点/Windows 保留名；规范化重名与仿冒名拦截；含「官方/official」且非维护者拦截 |
| `description` | 是 | 一句话简介 1–120 字，如实描述功能（改首界面/联网/存状态写清） |
| `author` | 是 | 作者名 1–40 字，建议 GitHub 用户名，CI 据此核对改/删条目的人 |
| `packageName` | 是 | APK 包名，全工坊不重复 |
| `versionName` | 是 | 版本名如 `1.0.0`，不超过 64 字 |
| `versionCode` | 是 | 整数 1–2100000000，更新必须递增 |
| `downloadUrl` | 是 | 只接受 GitHub Release 直链 `https://github.com/<owner>/<repo>/releases/download/<tag>/<file>.apk`，无 query/fragment，APK 不超过 200MB；网盘/跳转/短链不收 |
| `certSha256` | 是 | 签名证书 SHA-256 指纹，冒号分隔十六进制，APK 唯一签名者 |
| `iconUrl` | 否 | 图标 https 直链；当前客户端不展示，字段保留 |
| `homepage` | 否 | 主页/仓库链接，https |

硬限制（CI 强制）：单条记录文件不超过 64KiB；JSON 顶层必须是对象，
未知字段、重复键、BOM 报错；`listings/` 下不许子目录、符号链接与
非 `.json` 文件；一次 PR 最多改一个记录文件。
CI 用基线（main）版校验脚本执行，PR 里的记录只当数据读：
校验字段、文件名与插件名一致、包名不重复、直链可达，
并下载变更条目的 APK 核对包名与签名指纹（工具缺失/解析失败一律红灯）。
汇总索引由维护侧从 `listings/` 生成并多镜像分发
（pages.dev / GitHub Pages / jsDelivr 单文件 / raw / GitHub API 兜底），
投稿者不用管索引文件，只提交自己那一个记录。

用户在工坊点下载后，启动器下载 APK 并校验包名与指纹与记录一致
才调起系统安装器；不一致拒绝安装。安装后启用仍走警告+验密，
工坊不绕过这一步。

### 插件仓库命名规范（投稿前先改对，CI 强制校验）

插件源码与 Release 所在的 GitHub 仓库只能用规范格式：

```
zynova-(作者名)-(名称)
```

- **全小写**，只许 `a-z`、`0-9`、连字符 `-`；不用中文、空格、
  下划线、大写字母、点号。
- **作者段**用作者 GitHub 用户名的小写形式，必须与
  `downloadUrl` 里的仓库 owner 小写后完全一致。
  用户名本身带连字符的原样保留，如维护者 `zzy89216-gif`。
- **名称段**用英文 kebab-case slug，简短达意，
  多个词用连字符连接，如 `weather-home`、`zl2-home`。
- **示例**：`zynova-alice-weather-home`、
  `zynova-zzy89216-gif-weather-home`。
- **official 保留**：作者段 `official` 只许维护者官方插件使用，
  他人仓库名写 `zynova-official-...` 会被 CI 拦截冒用。
- **显示名不受限**：插件在工坊与启动器里显示的 `name`
  仍可中文，如「天气主页」，命名规范只管 GitHub 仓库名。
- **CI 校验**：工坊 CI 解析 `downloadUrl` 的 owner/repo，
  不符合规范直接打回并人话说明改名方法。改名在 GitHub 仓库
  Settings 里改，旧链接自动跳转；改完把记录的
  `downloadUrl`/`homepage` 换成新仓库名再提 PR。
  已上架插件改仓库名属身份变更，走 `🪪身份变更已批准`
  标签流程，不要偷偷换。
- **无历史例外**：工坊当前为 0 条（Starling Rust 版插件已下架、独立仓库已删除），所有新上架条目一律按本规范校验，不符合直接打回。


### 投稿硬规矩（防乱搞，违反直接打回或下架）

下面不是建议，是工坊上架与更新的硬门槛。CI 能查的自动拦截，
查不了的维护者人工核；说不清、绕规则、换马甲重投的直接关 PR，
已上架的删记录下架。

- **必须固定签名**：从第一版起所有正式包用同一把发布钥匙签名，
  工坊记录 `certSha256` 必须与 APK 实际签名指纹一致。
  **debug 签名包禁止上架、禁止发 Release 冒充正式版**；
  CI 构建缺签名 Secrets 应直接失败，不许自动退回 debug 签名。
  私钥与口令只放仓库 Actions Secrets 或本地安全备份，
  绝不提交进仓库、绝不发聊天/议题/PR、绝不写进工坊记录。
  换签名等于换身份：必须走 `🔏签名变更已批准` 标签流程并在
  PR 说明原因，老用户重新警告加锁屏验密；偷偷换签名发新版
  按投毒嫌疑处理，先下架再说。
- **仓库命名只能用规范**：`zynova-(作者名)-(名称)`，全小写，
  作者段与 `downloadUrl` 的 owner 一致，`official` 作者段
  只许维护者。改仓库名、改 owner、改包名、改 author 都是
  身份变更，走 `🪪身份变更已批准`，不许偷偷换。
- **只上架 APK**：工坊只收独立进程 APK 插件。JSON、Python
  是插件内部生成首界面的写法，不是分发形态；不收脚本包、
  主题包、压缩包冒充插件，不收要求用户关验证、开无障碍、
  给悬浮窗才能用的插件。
- **下载直链必须是自己仓库的 Release**：`downloadUrl` 只许
  GitHub Release 直链，仓库必须符合命名规范且 owner 与作者段
  一致。禁止网盘、短链、跳转链、别人仓库的包、构建产物
  artifact 链接；直链失效或包内容与记录不一致直接下架。
- **身份字段不许乱改**：包名、作者、插件名、versionCode
  只能按规则递增更新；versionCode 不许降级或同号换包，
  同一 versionCode 换 APK 内容按身份变更处理。
- **能力最小化**：只声明真正用到的能力，清单权限与能力声明
  必须一致。无关的短信、通讯录、定位、录音、悬浮窗等敏感
  权限直接打回；联网须声明 INTERNET 权限并在简介明说用途（不存在 `network` 能力，未知能力名会被忽略），
  偷偷联网、偷传数据下架并拉黑作者段。
- **不许碰敏感数据**：插件永远拿不到账号令牌、AI API 密钥、
  签名私钥；不许在插件页、公告、简介里诱导用户填密码、
  令牌、验证码。皮肤预览 `skin_preview` 由宿主渲染当前账号
  皮肤模型，插件只能声明组件与样式，拿不到皮肤文件路径与
  账号凭据，不许借皮肤/账号卡片做仿冒登录界面。
- **只改首界面**：下载、设置等其他页面内部布局与功能不开放（API v2 在页面底部追加入口卡片除外），
  插件按钮只能跳转。禁止伪造系统弹窗、支付界面、锁屏界面，
  禁止用画布/图片盖住设置入口与启动按钮，禁止绕过启用警告
  与锁屏验密的任何写法。
- **不仿冒**：不许冒充 ZyNova 官方、ZalithLauncher2 官方、
  Mojang/Microsoft 官方；风格致敬类插件名称与简介必须写明
  「非官方」。`official`、官方图标、官方包名段冒用直接打回。
- **简介如实**：功能、联网、权限、所需宿主版本写清；
  依赖新版能力的插件必须标注所需宿主版本（如「需 ZyNova 28.7.10 及以上」），
  不许把未实现功能写成已有，不许刷下载量、刷好评、
  多账号马甲互投。
- **作者仓库被盗或私钥泄露**：第一时间在工坊 PR/议题声明并
  申请下架，换签名走标签流程；维护者发现指纹不变但更新说明
  异常、行为突变的版本，可先下架再核。用户侧兜底永远是
  启用警告加锁屏验密与签名绑定，作者不许劝用户跳过。

## 更新与签名变更

- **普通更新**：发新版 APK 到自己 Release，提 PR 只改自己记录的
  `versionName/versionCode/downloadUrl`，versionCode 必须递增。
  同签名用户覆盖安装不用重新验密，工坊据 versionCode 提示可更新。
- **签名变更**：同步更新 `certSha256` 并在 PR 里显式说明原因，
  维护者评审后加 `🔏签名变更已批准` 标签才放行（一次 PR 只放行一条）；
  老用户启用新版时重新警告+验密。说不清原因直接关 PR。
- **身份变更**：改包名、改 author、改 downloadUrl 的 owner/repo、
  插件改名、versionCode 降级、删改他人条目，需
  `🪪身份变更已批准` 标签，规则同上。
- 两个放行标签只对评审过的 head 有效：PR 推新提交或重开后 CI 自动摘除，
  须重新评审再加。
- **下架**：删记录文件即停止新下载（CDN 缓存可能让旧条目多停留一段时间）；
  一般已装到用户手机上的插件不会被远程停用/卸载，用户自行禁用/卸载。
  例外：已确认会把宿主带崩的插件会进宿主熔断名单，升级后宿主不再激活它，
  主页布局自动回退默认主页（用户自己的自定义主页不受影响），并一次性提示
  用户卸载旧插件；管理页保留条目并写明原因。
  投毒/侵权/直链长期失效维护者可直接删记录不另行通知，修复后可重新投稿。

## 熔断与回退

| 故障 | 宿主行为 |
|---|---|
| 插件进程被杀/断开 | 开关不关，显示重连中，退避自动重连（回前台立即重试）；卡片/主题/布局保留最后注册内容；重连 HELLO 后插件重新注册 |
| 连续绑定/运行失败 | 熔断停止重连（门槛已收紧），管理页显示失败并写明最近一次失败原因；点「重新加载」（或关开开关）或更新插件恢复 |
| 首界面坏布局 | 整份拒绝，保持上次好布局（没有则本地预览/默认），回执 `ok=false` 带人话原因 |
| 首界面连续 3 次坏布局 | 熔断后续布局更新并提示更新或禁用插件；禁用再启用/重连清零 |
| Python 脚本报错/死循环/超时 | 报错带行号，保持上次好布局或默认；本地预览 5 秒看门狗，执行步数限额打断死循环 |
| 插件禁用/卸载/撤销批准 | 卡片、主题、布局立即撤销，回退上一个插件或默认；批准记录清理 |
| 已下架熔断插件仍装在设备上 | 升级后不再绑定/激活、不接受其主页布局，主页回退默认（用户自定义主页不受影响）；一次性提示建议卸载，管理页写明原因 |
| 换签名覆盖安装 | 身份变化自动断开，重新警告+验密才可启用 |
| 工坊全源拉取失败 | 展示本地缓存列表并明示可能不是最新；无缓存报错并列各源原因 |

## 示范插件源码逐段讲解

完整示范在仓库 `examples/plugin-sample/`（极简插件 + 首界面插件合一），
Python 内嵌示范在 `examples/python-home-support/`。逐段看示例：

**清单**（`AndroidManifest.xml`）：Service exported + EXTENSION action +
API_VERSION=1 + CAPABILITIES 全声明（示例为演示全开，
你的插件只声明用到的）+ DESCRIPTION；Activity exported +
EXTENSION_PAGE 是自己的页面。字段为什么这么写见清单一节。

**Service 入口**（`PluginService.kt`）：`incoming` Messenger 的 Handler
按 `message.what` 分发；`host` 保存 HELLO 的 `replyTo`，
所有回复都发到它。`onBind` 返回 `incoming.binder`，
宿主绑定后就能发消息。注意 Handler 在主线程：耗时活（读大文件、
跑 Python、网络）丢后台线程，示例的布局生成是轻量字符串拼接才直接做。

**HELLO 分支**：存 `host`、读状态字段 `current_instance`、
注册卡片、注册主题、订阅事件——这就是「每次 HELLO 重新注册一切」
的示范。重连后宿主重发 HELLO，这里全部重做，状态以新注册为准。

**卡片与点击**：`registerCard()` 发 2001（同 id 更新）；
1002 点击回调里计数、更新卡片文案，点满 3 次发代办动作
`open_plugin_page` 打开自己的页面并清零。代办节流 2 秒，
真机连点会看到回执 `ok=false`，示例不处理回执，
正式插件应处理 1005 给用户反馈。

**事件分支**：1003 到达后把事件名与实例写进卡片副标题。
订阅在 HELLO 时全量发送，事件集合以最后一次 2005 为准。

**首界面分支**：1007 到达后 `registerHomeLayout(requestId)` 拼一份
含 shell（底部导航 + 右下悬浮启动 + 顶栏）与 layout（标题、计数文字、
回调按钮、最近游玩、实例网格）的 JSON，以 2009 注册并回填
`request_id`。注意启用示例会接管首界面，禁用即回退；
侧边栏保留了 `settings`，满足设置入口护栏。
1008 按钮回调里计数并重新注册布局刷新计数——
「回调后换新布局」就是动态首界面的基本循环。
正式插件把布局放 `assets/home.json` 或用 Python 生成，
不要像示例这样在代码里拼大字符串（示例为一文件看全貌才这么写）。

**页面**（`PluginPageActivity.kt`）：普通 Activity，
自己的 UI 与逻辑，与宿主无共享状态；需要数据就读插件私有存储
或经 Service 通信。

**协议常量副本**（`com/zynova/plugin/api/ZyNovaPlugin.kt`）：
从宿主仓库复制的唯一定义，消息编号/能力名/键名全在这里，
不要自己改数值；协议增量升级时重新复制一份。

**Python 示范**（`examples/python-home-support/`）：
`PythonHomeService.kt` 双模式——收到 1009 当本地预览运行时，
收到 1007 且 `assets/home.py` 存在时当内嵌分发插件运行脚本并以
2009 注册布局；`home_runner.py` 是沙箱执行器（import 白名单、
socket 拦截、步数限额、报错行号），`zynova.py` 是 home/ui API，
`assets/home.py.example` 是内嵌脚本示例（改名 `home.py` 放进
你自己的工程）。逐项说明见 [Python 册](custom-home-python.md)。

## 排错表

| 现象 | 先查什么 |
|---|---|
| 装了插件列表里没有 | Service 是否 exported、action 是否拼写 `com.zynova.plugin.EXTENSION`、包名是否与宿主相同（同包名被跳过） |
| 能看见但启用失败/提示 API 版本不支持 | `API_VERSION` 是否声明为 1 或 2、是否写在 Service meta-data 上、设备是否设了锁屏凭据 |
| 启用后没收到 HELLO | Service 是否加了权限保护、进程是否崩溃（logcat）、是否被熔断（管理页状态） |
| 发了卡片/主题/订阅没生效 | CAPABILITIES 有没有声明对应能力；字段是否超上限；card_id 是否合规；消息是否超 10 秒 60 条限流被静默丢弃 |
| 代办动作回 ok=false | 看回执 message：未知动作、能力未声明、节流、实例找不到、target 不合法、启动被时间锁/运行中拦截 |
| 首界面布局没生效 | 能力有没有 `home_layout`；2009 回执 ok 与 message；布局 JSON 是否过校验（对照 JSON 册）；是否有另一个插件的布局后注册盖住你的；是否已熔断 |
| 按钮回调没来 | 按钮 id 与回调处理是否一致；action 是否写成别的覆盖了 plugin_callback；插件进程是否已断开（点击不排队，先触发重连） |
| ctx 是空的 | 没声明 `state` 能力。清单加 `state` 后禁用再启用 |
| 主题没变/变了回不去 | 颜色是否 Long 型 ARGB；是否有后注册主题的插件盖住；禁用本插件应回退上一个 |
| 页面打不开 | Activity 是否 exported + EXTENSION_PAGE action；代办打开是否声明 `page`；管理页打开是否页面非导出 |
| 更新后又要验密 | 新版换了签名。确认来源可信；作者侧检查是否误用 debug 签名或换了 keystore |
| 工坊 CI 红灯 | 看 PR 评论与日志：字段/文件名/包名重复/直链不可达/APK 包名指纹不符/versionCode 未递增/一次 PR 改了多个文件 |
| 工坊里看不到新版 | 记录是否已合并；CDN 缓存延迟；客户端列表缓存，手动刷新；全源失败时展示的是本地缓存并有明示 |

## FAQ

**插件能改下载页/设置页吗？** 不能。首界面能力只开首界面，
二级页面保持官方布局，导航只能跳转。想改宿主本身请 fork 源码。

**能把插件代码注入宿主进程吗？** 不能，也没有这种协议。
插件永远在自己进程，布局只是数据，宿主校验后渲染。

**JSON 和 Python 选哪个？** 布局固定选 JSON（包体小）；
要按数据算布局选 Python（包体 +15~25MB）。详见 Python 册选择表。

**本地预览的 home.py 能直接发给用户用吗？** 不能作为正式分发。
本地粘贴只作开发预览调试（JSON 本地导入/预览入口已删除）；给别人用必须打包 APK 走工坊，
用户只装 APK、启用警告+验密。

**一定要上工坊吗？** 不一定。APK 直接发给用户安装启用也可以，
没有中央审核；工坊只是目录分发与指纹校验。无论哪种分发，
固定签名、能力最小化、简介如实都一样重要。

**插件能联网吗？** 能，用自己 APP 的 INTERNET 权限；
简介明说用途。Python 脚本默认无网络，联网声明方式见 Python 册安全一节。
联网可能把 ctx 里的实例名等发出去，不要偷偷联网。

**插件能读账号/令牌/AI 密钥吗？** 不能。协议里只有非敏感状态与 ctx，
宿主私有目录插件进程读不到。`logged_in` 只给布尔。

**多个插件同时改首界面/主题听谁的？** 最后注册的生效；
禁用/清除后回退上一个，再没有回退本地预览或默认。

**协议升级会弄坏旧插件吗？** 增量升级：新能力、新消息、新动作只加不改，
旧插件不声明新能力不受影响。`API_VERSION` 现为 2，宿主兼容 1；
将来大版本变更会在文档与批准页明说。

**示例插件启用后首界面被接管了怎么办？** 示例演示了首界面能力，
禁用示例插件即回退；或长按主页空白恢复默认。

## 安全边界（再收一遍）

- 独立进程 + Messenger 数据协议，代码不进宿主，令牌/密钥/私有数据不进协议。
- 能力声明强制门控，批准页人话列清能干什么与不能干什么，
  启用警告 + 锁屏验密，批准绑包名+签名指纹，换签名重新批准。
- 界面贡献只在各页面底部追加入口卡片（见下节），不能删除或替换官方界面项；坏布局回退、连续失败熔断、
  恢复入口保留。
- 宿主对全部插件消息做校验与限流，代办动作白名单+节流，
  启动过全部宿主检查。
- 插件仍可用自己的权限联网、显示误导内容、把主题改丑——
  这是无中央审核的代价，靠用户只装信任来源、随时禁用/卸载兜底。
  作者侧的规矩：最小能力、如实简介、联网明说、固定签名、不仿冒。

相关：[插件（实验性，用户说明）](plugin.md) ·
[APK 插件用 JSON 写首界面布局](custom-home.md) ·
[APK 插件内嵌 Python 生成首界面](custom-home-python.md) ·
仓库 `plugins/README.md`（工坊记录与审核规则） ·
`examples/plugin-sample/` 与 `examples/python-home-support/`（示范工程）


## 官方示范插件（源码模板，未上架）

官方先做三个能直接抄改的示范插件，源码在仓库
`examples/official-plugins/`，总说明见
[官方示范插件 README](../../examples/official-plugins/README.md)。
三个都是独立 APK 工程、只用协议 v1 能力、无第三方依赖：

- **帧率主题**（`fps-theme/`，能力 `home_card,theme,page,state,events`，
  不联网）：按屏幕刷新率档位选主题配色预设，主页卡片显示当前实例，
  事件订阅刷新副标题。协议不提供游戏内实时帧率，不显示也不伪造 FPS。
- **服务器列表**（`server-list/`，能力 `home_card,page`）：本地保存
  常用服务器，点刷新在插件自己进程 ping 延迟/人数/版本/MOTD；
  不支持 SRV 记录与基岩版。
- **皮肤查看**（`skin-viewer/`，能力 `home_card,page`）：输入正版
  玩家名查 Mojang 公开接口预览皮肤。协议永不提供账号名/UUID/令牌，
  读不到你当前登录账号的皮肤。

**状态说清**：目前只有源码，未正式签名、未发布 APK、**未上架工坊**
（工坊仍为 0 条），已随 v2-0102 提供源码模板，未正式签名、未发布 APK、未真机验证。工坊条目草稿放在
`examples/official-plugins/workshop-prep/` 准备目录，故意不进
`plugins/listings/`——进 listings 就等于上架，CI 还会下载 APK
核对签名指纹。正式签名、Release 直链、真机截图与上架 PR
差哪几步，见该目录 README。抄改时换自己的包名与签名，
不要沿用官方包名、不要用 debug 包上架。

## API v2 插件扩展（当前正式版含，实验性）

> **版本口径**：本节能力自早期测试版起提供，**当前正式版已包含**。协议未冻结。先说清实际接线程度：
> 真正进入宿主链路的只有**下载镜像规则**与**游戏启动参数钩子**
> 两条；界面面、条目、引擎与领域扩展目前都是**在页面底部
> 「插件扩展」区追加入口卡片**，点击打开插件自己的页面，
> **不接入宿主的账户、渲染、网络、版本、文件等系统，
> 也不能删除或替换官方界面项**。

语言多套，协议一套：Java/Kotlin 插件 APK 走 Messenger 协议；
C/C++ 用 NDK 编 `.so`（示例 `examples/plugin-sample/app/src/main/cpp/`），
Rust 用 `cargo-ndk` 编 `.so`（示例 `examples/plugin-sample/rust/`，
零第三方依赖、直接 JNI 导出，构建见该目录 README），
Python 经官方运行时声明扩展（见下）。原生库由插件在**自己进程**
自行加载，宿主不加载、不校验；`native_code` 只是声明与批准提示，
不是「受控加载」。游戏侧原生库另走既有 `FCLNativePlugin` 元数据。

能力按风险分级，批准页逐项列出能力说明（警告 + 锁屏验密不变）；
`CAPABILITY_TIERS` 是协议里的分级映射，批准页不逐项展示等级。
高风险能力：

- `engine`：注册引擎入口卡片（下载页与版本管理页底部插件区）。
  宿主只提供入口，点击打开插件页面并带 `engine_id`，
  引擎由插件自行拉起，宿主不启动引擎。
- `download_hooks`：下载镜像规则（`MSG_REGISTER_DOWNLOAD_RULE`，
  两端须 https，只追加镜像源、原始源保留）。带哈希校验的下载
  校验不变；无哈希文件镜像内容会被直接接受，请谨慎。
- `launch_hooks`：游戏 JVM 参数（`MSG_REGISTER_LAUNCH_HOOK`）。
  宿主拒绝 `-D` 开头且含固定词表（token/secret/password/api_key
  等 10 个词）的参数；词表有限、非 `-D` 参数不查，且插件可注入
  任意 JVM 参数（如 `-javaagent`），属高风险能力，只装信任来源。
- `native_code`：声明插件自带原生代码（见上，宿主不校验）。

密钥边界：账号令牌、AI 接口密钥、签名材料、宿主私有目录
**不经协议提供**，Java、C/C++、Rust、Python 都拿不到协议数据。
但高风险能力（启动参数、下载镜像）可能间接影响游戏进程与
下载内容，不能理解为「插件永远碰不到任何敏感数据」。
插件禁用/撤销/卸载时全部扩展贡献整包撤销。
消息号 2012–2024（宿主→插件另有 1010/1011）与键名见协议文件
`ZyNovaPlugin.kt`；v2 注册类消息（2012–2023）回 `1005` 回执。
宿主目前不按 API 版本拦截 v2 能力，只按能力声明门控；
新插件建议声明 `API_VERSION=2`。

### 开放清单对照（实际接线程度）

- UI 系统：`ui_surfaces` 在十个界面面（home / download /
  settings / instances / multiplayer / music / about / game_overlay /
  top_bar / sidebar）对应的页面**底部**追加插件卡片区
  （布局 JSON 宿主校验渲染，按钮回调插件）；top_bar / sidebar
  贡献同样显示在页面底部，不在顶栏/侧边栏位置；无贡献时不占位。
  官方页面原样保留，不能删改官方项。首页 `home_layout`
  完全接管首界面、任意组件（与 `ui_surfaces` 是两回事）。
- 设置页面：`settings_entries` / `nav_entries` 是底部入口卡片，
  不进设置列表/导航栏；点击打开插件页面需另声明 `page`
  能力且有页面 Activity（领域卡片、引擎入口同理）。
- 下载系统：`download_hooks` 镜像规则进下载引擎（并发/断点
  续传为宿主引擎能力）；哈希口径见上。
- 游戏启动：`launch_hooks` 启动参数真注入启动链路（高风险，
  见上），`actions` 代办启动实例。
- 文件管理 / 账户系统 / 渲染系统 / 网络系统 / 版本管理：
  `file_manager`、`account_types`、`renderer_backends`、
  `network_hooks`、`version_hooks` 目前只是**领域入口卡片**
  （文件/版本/存储进实例页底部，其余进设置页底部），
  不接入宿主文件管理器、不产生可登录账户类型、不进渲染器
  列表、不应用代理/缓存策略、不参与版本解析/安装/更新。
  账户入口同样读不到密钥。
- 底层能力：`native_code` C/C++/Rust 由插件进程自行加载；
  Rust 引擎走 `engine` 入口卡片由插件拉起。
- 事件系统：实际发射 `game_launched` /（`game_exited` 发射路径有问题、可能收不到、尚未真机验证）/
  `instance_changed` / `download_finished` 四类；
  `download_started`、`settings_changed`、`account_changed`、
  `renderer_changed`、`version_installed`、`plugin_registered`
  只在订阅白名单里，当前版本不发射。
- 语言：Java、Kotlin、C、C++、Rust、Python。Python
  `python_extensions` 仅经官方 Python 运行时（本地预览）生效，
  且需同时声明 `python_home` 与各分项能力；内嵌 Python
  分发模式不处理 extensions。

### 权限等级分权

八级：UI（改界面）→ Storage → Network → Download（下载源）
→ Game（游戏启动/引擎）→ Native（原生模块声明）→ System
→ Core（最高）。注意 Storage / System / Core 目前仅为入口
卡片的分级门控：不授权文件目录、无系统能力代办、
不替换任何核心模块。能力与等级映射见协议 `CAPABILITY_TIERS`。
密钥不属于任何等级、不经协议提供；高风险能力的间接影响见上。

### 示范：Starling Rust 版引擎插件

仓库 `examples/starling-rust-plugin/` 是把 Starling（Rust
重写的 Minecraft Java 版，只玩 26.3）做成独立插件的示范
工程：`MSG_REGISTER_ENGINE` 注册 `starling` 引擎，入口卡片
在下载页与版本管理页底部插件区，点击打开插件页面，
由插件安装/拉起**独立的 Starling 应用**（不在插件进程内
运行引擎）。数据独立在公共目录 `ZyNova/Starling/`，
存档/模组/键位/触控不互通；账号只用宿主 `logged_in`
布尔提示同账号在 Starling 内登录，令牌互不读取。
仓库内不含 Starling 本体，CI 构建时下载官方 v0.9.3
构建产物、校验哈希后内嵌进插件包；作者须承担许可证合规
（PolyForm Shield 1.0.0 + 附加条款，非官方，完全免费、
无广告、无付费解锁）与真机验证（示范未真机验证）。仅 arm64-v8a。
