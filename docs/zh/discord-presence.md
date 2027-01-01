# Discord 游戏状态（实验性）

ZyNova 是安卓 Minecraft Java 启动器。在主界面/其他界面时显示 **「正在 ZyNova Launcher 发呆」**；用 ZyNova 玩游戏时切 **「正在玩 ZyNova Launcher」**，并带上当前 Minecraft 版本与游玩时长，退出游戏回发呆、关应用清除；状态里有两个按钮，分别跳到[官网](https://zzy89216-gif.github.io/ZyNova/)与 [GitHub 仓库](https://github.com/zzy89216-gif/ZyNova)，没有其他跳转。

## 怎么开

- 设置 → 基础设置 → 「Discord 游戏状态（实验性）」开关，默认开，可随时关。
- 手机需要装有 Discord 并已登录；没装 Discord 时自动跳过，不影响启动游戏。
- 「在状态中显示服务器地址」默认关。打开后，当前版本配置的服务器地址会显示在状态里；不打开就绝不显示。

## 原理与隐私

- 走 Discord 官方 Social SDK 的安卓免认证 Rich Presence：不拿你的 Discord 令牌、不绑账号，状态由手机上的 Discord 应用代为显示。
- 显示内容只有游戏名、Minecraft 版本、时长，以及你主动打开时才有的服务器地址。
- 本功能为实验性，可能随 Discord 政策或 SDK 变化而失效；失效时只会不显示，不影响玩游戏。

## Discord 应用信息

- 应用名：ZyNova Launcher
- 描述：ZyNova 是安卓 Minecraft Java 启动器。用 ZyNova 玩游戏时，Discord 状态显示「正在玩 ZyNova Launcher」与 Minecraft 版本、游玩时长，按钮可跳官网与 GitHub。本功能为实验性，需手机装有 Discord 并登录；服务器地址默认不显示，用户单独打开才显示。
- 标签：`minecraft`、`launcher`、`android`、`java`、`zynova`
- 大图：直接传官网图标图片地址（https://zzy89216-gif.github.io/ZyNova/icon.png），不依赖后台 Art Assets 上传，开箱即有图标
- 按钮：自己资料页看不到按钮是 Discord 规则，别人看你的状态能看到官网与 GitHub 按钮并可点

## 自行编译说明

Discord Social SDK 本体受 Discord 条款约束、不随源码分发。官方构建在 CI 里注入 SDK；自行编译默认不带 SDK，本功能自动关闭、构建照常。维护者注入方式：仓库 secret `DISCORD_SDK_URL`（私有下载地址）与 `DISCORD_SDK_SHA256`（校验值），或本地把 `discord_partner_sdk.aar` 放进 `modules/ZalithLauncher/libs/`（已 gitignore，绝不提交）。
