# 插件（扩展 APP）


> 本页中文为主版，英文版为译版；口径不一致时以中文为准。
ZyNova 插件是**独立安装的扩展 APP**：装上之后在设置里启用，它就能给启动器加主页卡片、改主题颜色、打开自己的全屏页面、接收启动器事件。插件在自己的进程里运行，**永远碰不到你的账号令牌、AI API 密钥等敏感数据**。

## 用户：怎么用

1. **安装插件**：像装普通 APP 一样安装插件 APK（作者发布在哪就从哪下）。
2. **启用**：打开 ZyNova → 设置 → 插件，找到它，打开开关。
3. **警告 + 输密码**：第一次启用会先弹警告，说明这个插件能做什么、不能做什么；点「继续验证」后，必须通过**锁屏密码 / PIN / 图案或生物识别**验证才能启用。这一步是确认「是你本人同意启用这个第三方扩展」，防止别人拿你的手机乱开。
   - 设备没设锁屏密码时无法启用：先到系统设置里设一个锁屏密码，再回来。
   - 同一个插件以后再开不用重复验密；但插件**换了签名**（比如被别人重新打包）就必须重新警告 + 验密。
4. **使用**：启用后，插件注册的卡片会出现在主页「插件卡片」区，主题颜色会立即生效；有自己页面的插件可以在插件管理页点「打开插件页面」。
5. **禁用 / 撤销 / 卸载**：管理页关开关即禁用（卡片与主题立即撤销）；点「撤销批准」后下次启用要重新验密；卸载插件 APP 后它会自动从列表消失。

## 安全边界

- 插件运行在**自己的进程**里，宿主只通过消息和它通信；插件代码不进入启动器进程。
- 接口里只有：主页卡片、主题颜色、事件通知（游戏启动 / 实例切换等）、非敏感状态（当前实例名、Minecraft 版本、是否已登录——只给是/否、最近世界名）、请求启动器代办动作（启动实例、打开设置页）。
- **永不提供**：微软账号令牌、正版登录凭据、AI API 密钥、签名、其他插件的数据。插件也读不到启动器的私有目录。
- 插件仍然可以：显示误导性卡片、把主题改得很丑、请求启动实例、用它自己的网络权限联网。所以只装你信任来源的插件；不想要了随时禁用或卸载。

## 开发者：怎么写插件

最小示例工程在仓库 `examples/plugin-sample/`，照着改即可。要点：

1. **声明 Service**（必需）：一个 `exported=true` 的 Service，intent-filter action 为 `com.zynova.plugin.EXTENSION`，meta-data 声明 API 版本与能力：

```xml
<service android:name=".PluginService" android:exported="true">
    <intent-filter>
        <action android:name="com.zynova.plugin.EXTENSION" />
    </intent-filter>
    <meta-data android:name="com.zynova.plugin.API_VERSION" android:value="1" />
    <meta-data android:name="com.zynova.plugin.CAPABILITIES"
        android:value="home_card,theme,page,events" />
</service>
```

2. **声明页面**（可选）：一个 `exported=true` 的 Activity，action 为 `com.zynova.plugin.EXTENSION_PAGE`，就是插件自己的全屏页面，想怎么画怎么画。
3. **通信协议**：宿主绑定 Service 后发 `MSG_HOST_HELLO`（1001），`replyTo` 是宿主的 Messenger，`data` 带非敏感状态。插件往 `replyTo` 发消息即可：
   - `2001` 注册主页卡片（card_id / title / subtitle / accent_argb），点击时宿主回 `1002`（带 card_id）
   - `2003` 注册主题覆盖（primary_argb / secondary_argb / tertiary_argb），`2004` 清除
   - `2005` 订阅事件（events 逗号分隔：game_launched / game_exited / instance_changed / download_finished），宿主以 `1003` 推送
   - `2006` 查询状态，宿主以 `1004` 回复
   - `2007` 请求代办动作（action=launch_instance 可带 instance；action=open_settings 带 target；action=open_plugin_page），宿主以 `1005` 回结果
   - `2008` 写宿主日志（tag / message）
   - 宿主禁用插件时发 `1006`，随后解绑；插件应在此清理自己注册的内容（宿主也会自动撤销卡片与主题）。
4. **协议常量**：把仓库 `modules/ZyNova/ZalithLauncher/java/com/zynova/plugin/api/ZyNovaPlugin.kt` 复制进你的工程即可，不需要依赖启动器的任何类。示例工程里已附一份。
5. **自己的存储与网络**：用你自己 APP 的私有存储和权限，与启动器无关。
6. **分发**：写完编译成 APK 直接发即可，没有中央审核；用户启用时走警告 + 锁屏验密。请用固定签名发布，换签名会让所有用户重新验密。

## 常见问题

- **装了插件但列表里没有**：确认插件声明了 `com.zynova.plugin.EXTENSION` 的 Service 且 `exported=true`；回到插件管理页会自动刷新。
- **启用时提示未设置锁屏密码**：先给手机设锁屏密码 / PIN / 图案，这是启用插件的硬性要求。
- **插件更新后又要验密**：说明新版换了签名。确认来源可信再继续。

## 插件工坊

设置 → 插件 →「插件工坊」页签可以浏览已上架的插件：点「下载」后启动器会下载
插件 APK，先校验包名与签名证书指纹与工坊索引一致，才调起系统安装器；
不一致会拒绝安装。已安装的显示「已安装」，有新版显示「更新」。
安装完成后回到「已安装」页签启用，仍需警告确认与锁屏验证，工坊不绕过这一步。
首次下载时系统可能要求先允许 ZyNova「安装未知应用」，按提示去系统设置开启即可。

作者上架：把插件 APK 发到自己仓库的 Release，fork ZyNova 仓库往
`plugins/index.json` 加一条记录（名称、简介、作者、包名、版本、APK 直链、
签名指纹等）并提 PR，选择「插件工坊上架 / 更新」模板填齐自查清单；
CI 会自动校验字段、直链可达，并下载 APK 核对包名与签名指纹，绿灯后维护者合并即上架。
字段格式、审核要点与下架规则见仓库 `plugins/README.md`。

投稿咨询、插件开发问题与建议请**提交议题**（新建 Issue，在模板列表里选
「🧩 插件投稿 / 工坊」）；正式上架仍走 PR 流程。
