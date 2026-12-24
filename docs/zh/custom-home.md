# APK 插件用 JSON 写首界面布局（实验性）

> **版本标注：28.7.10 测试版起提供（实验性）。** 本页描述的首界面自定义与 Python 能力自 28.7.10 测试版（预发布）起提供，
> **正式版 28.7.5 不含**这些能力，现行正式版用户装了也不会出现对应入口，请勿按本页找设置。
>
> **先说清形态：插件全部是 APK。** 用户侧只装 APK 插件，启用时走警告 + 锁屏验密；
> 工坊只上架 APK，不上架 JSON 文件、Python 脚本或任何其他形态。
> JSON 是 **APK 插件内部写首界面布局的一种写法**：布局 JSON 放在插件工程里
> （`assets/home.json` 或代码常量），插件声明首界面能力，宿主请求时把这份 JSON
> 交给宿主校验渲染。本地粘贴/导入 JSON 只是**开发预览调试**，不是分发方式——
> 正式给别人用，必须构建签名 APK 后走工坊投稿（见
> [APK 插件开发完整教程](plugin-development.md)）。另一种写法是
> [APK 插件内嵌 Python 生成首界面](custom-home-python.md)。
>
> **边界：只改首界面。** 能改的是主页布局、侧边栏位置与导航排序、启动游戏按钮、
> 顶栏和背景；**下载、设置等二级页面不开**，内部布局与功能保持官方原样，
> 导航按钮只能跳转过去，不能替换、嵌入或重排其内容。进入下载/设置页面恢复
> 官方布局，返回首界面再套用插件外壳。
>
> 本页中文为主版，英文版为核心译版；口径不一致时以中文为准。

普通用户不用看这页：装好插件 APK、在设置 → 插件里启用即可；
想换个样子，设置 → 插件 → 自定义首界面里有一键预设。
这页是给插件作者的布局写法全本：字段、组件、动作、样式、变量、条件显示、
完整模板、本地预览调试、打包进 APK 的接法、报错排错，一次讲完。

## 一份布局长什么样

```json
{
  "name": "我的首界面",
  "background": "#10131A",
  "shell": {
    "sidebar": { "position": "bottom",
      "items": ["home", "instances", "download", "plugins", "settings"] },
    "launchButton": { "position": "bottom_right", "text": "▶ 启动" },
    "topBar": { "show": true, "title": "我的启动器", "actions": ["settings"] }
  },
  "layout": [
    { "type": "title", "text": "晚上好" },
    { "type": "text", "text": "上次玩的是 {{recent_name}} · 共 {{instance_count}} 个实例" },
    { "type": "button", "text": "继续游戏", "action": "launch_recent", "showWhen": "has_recent" },
    { "type": "recent", "count": 4 },
    { "type": "instances", "count": 6, "columns": 3 }
  ]
}
```

顶层四段：

| 字段 | 必填 | 说明 |
|---|---|---|
| `name` | 否 | 布局名，最长 40 字，设置页显示当前布局时用；不写是「自定义主页」 |
| `background` | 否 | 主页背景色 `#RRGGBB` 或 `#AARRGGBB`；与 `shell.background` 同口径，shell 的优先 |
| `shell` | 否 | 首界面外壳：侧边栏、启动按钮、顶栏、背景图。不写则只换主页内容、保留官方外壳 |
| `layout` | **是** | 主页组件数组，至少一个组件 |

表面语法故意简单：字段名直观、示例短、报错指出哪个字段错了。
引擎内部的布局树、样式、数据绑定、校验限额再复杂，作者只需要懂这一层。

## 本地预览调试（不是分发）

开发时不用每次打包 APK 才能看效果：

1. 打开 ZyNova → 设置 → 插件 → **自定义首界面（预设与开发预览，实验性）**。
2. 一键套一套内置预设（极简启动页 / 游戏库 / 左侧栏经典 / 右侧栏 / 底部导航 /
   极简无侧栏），回首界面看长相；套用后点「粘贴/编辑 JSON 预览」能看到它的
   完整源码，抄改文字颜色最快。
3. 把你写的 JSON 粘贴进去，编辑器里实时预览；或「导入 JSON 预览」选本地文件。
   保存套用后回首界面验证真实数据（最近游玩、实例列表、按钮动作）。
4. 改坏了不会崩：坏布局自动保持上次好布局或回退默认主页，并人话报错指出位置；
   长按主页空白或点「恢复默认」随时回到官方样子。
5. 预览满意后，把 JSON 放进插件工程（下一节），构建签名 APK 走工坊。
   **不要把 JSON 文件发给用户让他们导入套用**——那不是正式分发路径，
   工坊也不收 JSON 记录；「导出 JSON（开发用）」只是方便你把预览稿带回工程。

注意预览与插件布局的优先级：已启用插件注册的首界面布局优先于本地预览布局；
调试本地 JSON 时先禁用正在提供布局的插件，免得看的不是你改的那份。

## 把 JSON 放进 APK 插件

最小接法三步，完整工程讲解见 [APK 插件开发完整教程](plugin-development.md)，
可复制的示范工程在仓库 `examples/plugin-sample/`。

1. **布局文件进工程**：把 JSON 放到 `app/src/main/assets/home.json`
   （动态生成时也可以是代码里拼出来的字符串，宿主只认最终 JSON）。
2. **清单声明首界面能力**：Service 的 meta-data 里
   `com.zynova.plugin.CAPABILITIES` 加上 `home_layout`
   （别名 `home` 等价，宿主归一处理；推荐写 `home_layout`）。
   需要根据实例/最近游玩动态改布局时再加 `state`，
   宿主请求布局时会附带非敏感 `ctx_json`（字段见 Python 册 ctx 表，
   JSON 写法同样可用：Kotlin 里解析后拼布局）。
3. **宿主请求时返回**：宿主在绑定后（HELLO）、用户点刷新时发
   `MSG_REQUEST_HOME_LAYOUT`（1007，带 `request_id`，声明 `state` 时带
   `ctx_json`）。插件读 assets、把 JSON 以 `MSG_REGISTER_HOME_LAYOUT`
   （2009）的 `layout_json` 回给宿主；也可以不等请求主动注册，
   例如按钮回调后换一份新布局。宿主校验通过才渲染，
   失败以 `MSG_ACTION_RESULT`（1005）回 `ok=false` 与人话原因，
   首界面保持上次好布局（没有则默认），连续 3 次坏布局熔断后续更新
   并提示用户更新或禁用插件。按钮点击以 `MSG_HOME_LAYOUT_BUTTON`
   （1008）回调 `button_id`；插件发 `MSG_CLEAR_HOME_LAYOUT`（2010）
   或被禁用/卸载时布局撤销，回退本地预览布局或默认首界面。

Kotlin 最小示例（assets 版）：

```kotlin
ZyNovaPluginApi.MSG_REQUEST_HOME_LAYOUT -> {
    val layoutJson = assets.open("home.json")
        .bufferedReader(Charsets.UTF_8).use { it.readText() }
    send(ZyNovaPluginApi.MSG_REGISTER_HOME_LAYOUT, Bundle().apply {
        putString(ZyNovaPluginApi.KEY_LAYOUT_JSON, layoutJson)
        message.data?.getString(ZyNovaPluginApi.KEY_REQUEST_ID)?.let {
            putString(ZyNovaPluginApi.KEY_REQUEST_ID, it)
        }
    })
}
ZyNovaPluginApi.MSG_HOME_LAYOUT_BUTTON -> {
    when (message.data?.getString(ZyNovaPluginApi.KEY_BUTTON_ID)) {
        "hello" -> { /* 计数、换布局、请求代办动作等 */ }
    }
}
```

构建签名 APK、真机安装调试、工坊投稿 PR 全流程见
[APK 插件开发完整教程](plugin-development.md)。签名指纹、包名、版本规则以
仓库 `plugins/README.md` 为准，工坊只校验 APK 记录。

## shell 外壳全字段

### sidebar 侧边栏

| 字段 | 取值/范围 | 默认 | 说明 |
|---|---|---|---|
| `position` | `left` 左 / `right` 右 / `top` 上 / `bottom` 下 / `hidden` 隐藏 | `right` | 整个 sidebar 段不写时是右侧栏 |
| `width` | 64–320 整数 dp | 96 | 横排（top/bottom）时忽略 |
| `items` | 数组，上限 12 项 | home/instances/download/plugins/settings | 可排序、增删，见下 |
| `labels` | `true`/`false` | `true` | 是否显示文字 |
| `icons` | `true`/`false` | `true` | 是否显示图标 |

`items` 里字符串是官方导航项，只能跳转到对应官方页面：

| 导航项 | 跳到 |
|---|---|
| `home` | 首界面 |
| `instances` | 实例列表 |
| `download` | 下载页 |
| `plugins` | 插件页 |
| `settings` | 设置 |
| `favorites` | 收藏 |
| `multiplayer` | 联机 |
| `account` | 账号管理 |

自定义按钮写成对象，可混在官方项之间：

```json
{ "text": "随机启动", "action": "launch_recent", "badge": "新" }
{ "text": "计数", "id": "counter", "action": "plugin_callback" }
{ "nav": "settings", "text": "偏好", "badge": "3" }
```

对象字段：`nav` 官方导航项（与 `text` 至少写一个）、`text` 文字（最长 24 字）、
`action` 动作（见动作表）、`id` 回调 id（字母/数字/下划线/连字符，最长 64）、
`instance` 配合 `launch_instance` 的实例名、`badge` 角标（最长 4 字）。
带 `id` 且动作是 `plugin_callback`（或不写动作）时，点击回调插件。

### launchButton 启动按钮

| 字段 | 取值/范围 | 默认 | 说明 |
|---|---|---|---|
| `position` | `bottom_right` 右下 / `bottom_left` 左下 / `bottom_center` 底部居中 / `sidebar` 侧边栏里 / `home_only` 只在主页布局里 | `sidebar` | `home_only` 时主页里必须有启动动作，否则警告 |
| `text` | 最长 24 字 | 启动游戏 | |
| `size` | `small` / `medium` / `large` | `medium` | |
| `radius` | 0–48 整数 | 18 | 圆角 dp |
| `color` | `#RRGGBB` | 主题色 | |
| `action` | `launch_recent` / `launch_instance` | 不写启动当前选中实例 | `launch_instance` 配 `instance` 实例名 |
| `instance` | 实例名，最长 128 字 | — | |
| `longPressItems` | 数组，取前 8 项 | 空 | 长按菜单，格式同 sidebar items |

悬浮位置（bottom_*）与 `home_only` 时官方操作卡不渲染；
`sidebar` 时保留官方操作卡（账号/版本/启动）。

### topBar 顶栏与背景

| 字段 | 说明 |
|---|---|
| `topBar.show` | 是否显示，默认 `false` |
| `topBar.title` | 标题，最长 40 字 |
| `topBar.actions` | 右侧按钮数组，格式同 sidebar items，上限 12 项 |
| `shell.background` | 背景色 `#RRGGBB`，优先于顶层 `background` |
| `shell.backgroundImage` | 背景图，只许 `https://`，最长 2048 字 |
| `shell.backgroundDim` | 压暗 0–100（百分比） |
| `shell.backgroundBlur` | 模糊 0–50 |

### 外壳护栏（自动生效，改不掉）

- **设置入口不能全藏**：sidebar、topBar、layout 里都没有 settings 入口时，
  宿主自动保留一个（侧边栏没隐藏就加到侧边栏，隐藏了就强制显示顶栏并加进去），
  并在注册回执/套用提示里人话说明。想藏侧边栏，把 `settings` 放进顶栏 actions。
- **启动按钮 `home_only` 警告**：主页布局里没有 `launch_recent`/
  `launch_instance` 动作时警告，免得用户没法启动游戏。
- **坏配置不崩**：校验不过整份拒绝，保持上次好布局或默认首界面；
  连续 3 次坏布局熔断，提示更新或禁用插件，重新启用/重连后清零。
- **恢复入口保留**：长按主页空白、设置里恢复默认、禁用插件，三条路都能回官方样子。

## layout 组件全表

每个组件是一个对象，`type` 必填。通用属性（写了才生效，范围外报错）：

| 属性 | 范围 | 说明 |
|---|---|---|
| `text` | 最长 500 字 | 文字内容，可含变量 `{{...}}` |
| `count` | 1–24 | recent/instances/favorites 显示条数 |
| `columns` | 1–6 | grid/recent/instances/favorites 列数 |
| `gap` | 0–64 | 子项间距 dp |
| `padding` | 0–64 | 内边距 dp；spacer 用它当高度 |
| `radius` | 0–48 | 圆角 dp |
| `textSize` | 10–48 | 字号 sp |
| `color` / `background` | `#RRGGBB` 或 `#AARRGGBB` | 文字色 / 背景色，别写 `white`、`rgb(...)` |
| `align` | `start` / `center` / `end` | 对齐 |
| `children` | 数组，上限 50 项 | 容器子组件 |
| `action` | 见动作表 | 点击动作 |
| `instance` | 实例名 | 配合 `launch_instance`，必填 |
| `id` | 字母/数字/下划线/连字符，≤64 | 回调 id，配合 `plugin_callback` |
| `showWhen` | 见条件显示 | 何时显示 |
| `animate` | `fade` 淡入 / `slide` 上滑 | 入场动画 |

| type | 用途 | 专属属性与说明 |
|---|---|---|
| `title` | 大标题 | `text`、`textSize`、`color`、`align` |
| `text` | 普通文字 | 同上 |
| `clock` | 时钟 + 日期，20 秒刷新 | `text` 可覆盖日期行；`align`/`textSize`/`color` |
| `button` | 按钮 | `text`、`action`、`instance`、`id`、`background`、`radius`、`textSize` |
| `row` | 横排容器 | `children` 必填、`gap`、`padding` |
| `column` | 纵列容器 | `children` 必填、`gap`、`padding`、`align`、`background`、`radius` |
| `grid` | 网格容器 | `children` 必填、`columns`（默认 2）、`gap` |
| `card` | 卡片容器 | `children` 必填、`text` 卡片标题、`padding`、`radius`、`gap` |
| `tabs` | 首界面内页签 | `children` 必填，每项是一页，子项 `text` 是页签标题，页内容是它的 `children` |
| `recent` | 最近游玩世界 | `count`、`columns`；点条目进世界。数据来自宿主，只给世界名/实例 |
| `instances` | 实例列表 | `count`、`columns`；点条目启动该实例 |
| `favorites` | 收藏列表 | `count`、`columns` |
| `search` | 搜索入口 | `text` 占位文字；点进去是官方下载页，不能改下载页内容 |
| `image` | 图片 | `src` 必填、只许 https、最长 2048 字；`radius`、`text` 说明 |
| `canvas` | 画布绘制 | `draw` 指令数组必填、`height` 24–600、`background`、`radius`，见下 |
| `skin_preview` | 当前账号皮肤 3D 模型 | `height` 24–600（默认 300）、`animation`、`rotate`、`cape`、`background`、`radius`，见下；一页最多 2 个 |
| `progress` | 进度条 | `value` 0–100，不写是不确定进度；`text` 说明。下载状态首版不给实时值，别拿它编进度 |
| `spacer` | 间距 | `padding` 当高度 |
| `divider` | 分隔线 | `color` |

数据组件（recent/instances/favorites）只展示非敏感数据：
实例名、版本、最近世界名、收藏名。账号、令牌、密钥永远不进布局协议。

### canvas 画布指令

坐标是 0–100 百分比（相对画布宽高），指令上限 200 条，`points` 上限 200 点：

```json
{ "type": "canvas", "height": 140, "background": "#10131A", "radius": 16, "draw": [
  { "shape": "rect", "x": 0, "y": 0, "w": 100, "h": 60, "color": "#224466" },
  { "shape": "circle", "x": 82, "y": 30, "w": 16, "color": "#FFCC66" },
  { "shape": "line", "points": [[0, 90], [100, 90]], "color": "#445566" },
  { "shape": "path", "points": [[0, 80], [30, 55], [60, 75], [100, 50]], "color": "#88FFAA" },
  { "shape": "text", "x": 4, "y": 10, "text": "我的世界", "color": "#FFFFFF", "textSize": 20 },
  { "shape": "image", "x": 60, "y": 5, "w": 36, "h": 50, "src": "https://example.com/a.png" }
] }
```

`shape` 取 `rect` 矩形 / `circle` 圆（`w` 为直径百分比）/ `line` 线 /
`path` 折线（`line`/`path` 的 `points` 至少两点）/ `text` 文字
（`text` 最长 200 字、`textSize` 8–72）/ `image` 图片（`src` 只许 https）。
坐标允许 -50 到 150，超出画布部分会被裁掉。

### skin_preview 皮肤 3D 模型

宿主用内置 skinview3d 渲染**当前选中账号**的皮肤模型（含披风），
和账号管理页同一个模型。插件只能声明样式，拿不到也传不了皮肤文件、
账号 id 与令牌；写 `src` 或 `children` 会直接报错。

```json
{ "type": "skin_preview", "height": 320, "animation": "idle",
  "rotate": true, "cape": true, "radius": 16 }
```

| 属性 | 取值 | 默认 | 说明 |
|---|---|---|---|
| `height` | 24–600 | 300 | 模型区高度 dp，宽度撑满所在列 |
| `animation` | `none` 静止 / `idle` 待机 / `walk` 走路 / `run` 跑步 / `fly` 飞行 / `wave` 挥手 / `crouch` 蹲下 / `hit` 受击 | `idle` | 写错报错并列出可用值 |
| `rotate` | `true` / `false`（不加引号） | `false` | 缓慢自转；用户仍可拖动旋转模型 |
| `cape` | `true` / `false`（不加引号） | `true` | 是否显示当前账号披风 |
| `background` / `radius` | 颜色 / 0–48 | 无 / 16 | 模型区底色与圆角 |

回退行为：没登录账号、账号没皮肤文件、皮肤加载失败时，自动显示
默认 Steve 模型，不空白、不崩。切换账号或在衣柜换皮肤后回到首界面，
模型自动换成新皮肤。每个模型是一个 3D WebView，**一页最多 2 个**，
超了校验报错；它只在布局流内占一块区域，不能盖住侧边栏、启动按钮
与设置入口，下载/设置页也不出现。

ZL2 风格主页示例：右列原来用 canvas 方块拼的角色占位，直接换成
`{ "type": "skin_preview", "height": 300, "animation": "idle" }`，
下面接账号卡片、版本卡片与启动按钮，就是真模型了。

## 动作 action 全表

动作是白名单，布局里写什么都只能触发这几件宿主代办的事：

| action | 做什么 | 备注 |
|---|---|---|
| `launch_recent` | 继续最近游玩的世界 | 没有最近游玩时宿主按无目标处理，建议配 `showWhen: has_recent` |
| `launch_instance` | 启动指定实例 | 必须配 `instance` 实例名；启动仍过宿主全部检查（时间锁、运行中切回等） |
| `open_instances` | 打开实例列表 | 官方页，只能跳转 |
| `open_download` | 打开下载页 | 官方页，只能跳转 |
| `open_settings` | 打开设置 | 官方页，只能跳转；也算设置入口护栏的满足条件 |
| `open_plugin_page` | 打开插件页 | 官方页，只能跳转 |
| `refresh` | 刷新主页数据 | 同时向首界面插件重新请求布局 |
| `plugin_callback` | 回调插件 | 配 `id`，宿主发 `MSG_HOME_LAYOUT_BUTTON` 带 `button_id`；本地预览布局里点了无插件可回，不报错 |

按钮不写 `action` 但写了 `id` 时按 `plugin_callback` 处理。
导航对象、长按菜单、顶栏按钮的 `action` 同样只认这张表。

## 变量与条件显示

文字（`text` 字段）里可写变量，渲染时自动替换，未知变量原样保留：

| 变量 | 替换为 |
|---|---|
| `{{version}}` | 启动器版本号 |
| `{{instance_count}}` | 实例总数 |
| `{{recent_name}}` | 最近游玩世界名，没有时为空 |

`showWhen` 控制组件何时显示，容器隐藏时整棵子树都不显示：

| showWhen | 何时显示 |
|---|---|
| `always` | 一直显示（默认，不写就是它） |
| `has_recent` | 有最近游玩才显示 |
| `has_instances` | 有实例才显示 |
| `has_favorites` | 有收藏才显示 |

例：没玩过时不显示「继续游戏」，改为引导下载：

```json
{ "type": "button", "text": "继续游戏", "action": "launch_recent", "showWhen": "has_recent" }
{ "type": "button", "text": "下载一个实例", "action": "open_download" }
```

## 三个完整模板

下面三份就是内置预设的完整源码（设置里一键套用的是同一份），
抄进 `assets/home.json` 改文字颜色即可。六套预设全集：
极简启动页、游戏库、左侧栏经典、右侧栏、底部导航、极简无侧栏。

### 模板一：极简启动页（无 shell，只换主页）

```json
{
  "name": "极简启动页",
  "layout": [
    { "type": "spacer", "padding": 24 },
    { "type": "clock", "align": "center" },
    { "type": "title", "text": "准备好出发了吗", "align": "center" },
    { "type": "text", "text": "上次玩的是 {{recent_name}} · 共 {{instance_count}} 个实例", "align": "center", "showWhen": "has_recent" },
    { "type": "spacer", "padding": 12 },
    { "type": "button", "text": "继续游戏", "action": "launch_recent", "showWhen": "has_recent" },
    { "type": "button", "text": "下载一个实例", "action": "open_download" },
    { "type": "row", "gap": 12, "children": [
      { "type": "button", "text": "我的实例", "action": "open_instances" },
      { "type": "button", "text": "设置", "action": "open_settings" }
    ] },
    { "type": "text", "text": "ZyNova {{version}}", "align": "center", "textSize": 12 }
  ]
}
```

### 模板二：游戏库（最近游玩 + 实例墙 + 收藏）

```json
{
  "name": "游戏库",
  "layout": [
    { "type": "row", "gap": 12, "children": [
      { "type": "title", "text": "我的游戏库" },
      { "type": "clock" }
    ] },
    { "type": "search", "text": "搜索游戏、模组、整合包" },
    { "type": "title", "text": "最近游玩", "textSize": 18, "showWhen": "has_recent" },
    { "type": "recent", "count": 4, "showWhen": "has_recent" },
    { "type": "title", "text": "全部实例（{{instance_count}}）", "textSize": 18 },
    { "type": "instances", "count": 12, "columns": 3 },
    { "type": "title", "text": "我的收藏", "textSize": 18, "showWhen": "has_favorites" },
    { "type": "favorites", "count": 6, "showWhen": "has_favorites" },
    { "type": "row", "gap": 12, "children": [
      { "type": "button", "text": "下载", "action": "open_download" },
      { "type": "button", "text": "插件", "action": "open_plugin_page" },
      { "type": "button", "text": "刷新", "action": "refresh" }
    ] }
  ]
}
```

### 模板三：底部导航（shell 全套：底部栏 + 悬浮启动 + 顶栏）

```json
{
  "name": "底部导航",
  "shell": {
    "sidebar": { "position": "bottom",
      "items": ["home", "instances", "download", "plugins", "settings"],
      "labels": true, "icons": true },
    "launchButton": { "position": "bottom_right", "text": "▶ 启动", "size": "large", "radius": 24 },
    "topBar": { "show": true, "title": "我的启动器", "actions": ["account", "settings"] }
  },
  "layout": [
    { "type": "title", "text": "晚上好" },
    { "type": "text", "text": "继续上次的冒险：{{recent_name}}", "showWhen": "has_recent" },
    { "type": "button", "text": "继续游戏", "action": "launch_recent", "showWhen": "has_recent" },
    { "type": "recent", "count": 4, "columns": 2, "showWhen": "has_recent" },
    { "type": "instances", "count": 6, "columns": 3 }
  ]
}
```

左侧栏经典、右侧栏、极简无侧栏三套在设置里套用后点
「粘贴/编辑 JSON 预览」即可看到完整源码，结构与上面三份同理：
改 `sidebar.position`（left/right/hidden）、`launchButton.position`
（sidebar/bottom_center）、`topBar` 开关与标题。

## 限额与校验

宿主对每份布局（本地预览与插件注册同一套校验）强制：

- 文件/JSON 上限 256KB；组件总数上限 200；嵌套深度上限 8 层；
  单容器子项上限 50；导航数组上限 12 项、长按菜单取前 8 项。
- 文本单条上限 500 字；颜色只许 `#RRGGBB`/`#AARRGGBB`；
  图片与背景图只许 https。
- 未知组件/动作/导航项/showWhen/align/animate 直接报错并列出可用值；
  数值字段超范围报错并给出范围。未知顶层/组件字段忽略不报错，
  所以拼写错字段名会「没效果但不报错」——对照本页字段表检查。
- 校验失败整份拒绝，不会半份渲染；插件连续 3 次坏布局熔断。

## 常见报错排错

报错都是人话并指出位置，例如 `layout[2].type 是不认识的组件「banana」`：

| 报错长相 | 原因与改法 |
|---|---|
| JSON 格式不对 | 少逗号、引号没配对、最后一项后面多了逗号、用了中文引号/逗号。逐行看，键名和字符串都用英文双引号 |
| 缺少 layout 数组 | 主页组件要写在 `"layout": [ ... ]` 里；只写 shell 不行 |
| layout 是空的 | 至少放一个组件 |
| 颜色写法不对 | 用 `#RRGGBB` 如 `#FFFFFF`，别写 `white` 或 `rgb(...)` |
| 容器里要放 children | `row`/`column`/`grid`/`card`/`tabs` 必须有非空 `children` |
| launch_instance 还要写 instance | 补 `"instance": "实例名"`，名字与实例列表里一致 |
| 图片只允许 https | `src`/`backgroundImage` 换 https 直链；本地文件路径、http 都不行 |
| 组件太多/嵌套太深 | 200 组件、8 层上限，拆卡片分组、减少嵌套 |
| 设置入口被自动保留 | 不是报错，是护栏。把 `settings` 放进顶栏 actions 即可按你的位置显示 |
| 改了没效果 | 先查字段名拼写（未知字段被忽略）；再查是不是有已启用插件的布局盖住了本地预览；插件作者查 CAPABILITIES 有没有 `home_layout`、回执 `ok` 是否为 false 及 message |
| 插件布局被熔断 | 连续 3 次坏布局。看回执 message 改好，禁用再重新启用插件清零 |

## 原有卡片主页与插件卡片

没有插件布局、也没套本地预览时，首界面是官方卡片主页：最近游玩 + 资讯区，
可在设置 → 基础设置 → 主页选空白/卡片类型、管理资讯卡片与导入 Markdown 卡片。
插件注册的主页卡片（`home_card` 能力）在自定义布局下方照常展示，不会丢；
主题覆盖（`theme` 能力）与首界面布局可同时生效。

相关：[APK 插件内嵌 Python 生成首界面](custom-home-python.md) ·
[APK 插件开发完整教程](plugin-development.md) · [插件（实验性）](plugin.md) ·
[主题与外观](theme.md)
