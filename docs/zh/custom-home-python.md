# APK 插件内嵌 Python 生成首界面（实验性）

> **版本标注：28.7.10 测试版起提供（实验性）。** 本页描述的首界面自定义与 Python 能力自 28.7.10 测试版（预发布）起提供，
> **正式版已包含（28.7.5 正式版不含）**这些能力，28.7.5 正式版用户装了也不会出现对应入口。
>
> **先说清形态：插件全部是 APK。** 用户侧只装 APK 插件，启用时走警告 + 锁屏验密；
> 工坊只上架 APK，不上架 Python 脚本或任何其他形态。
> Python 是 **APK 插件内部生成首界面的写法**：`home.py` 放在插件工程
> `assets/` 里，插件在自己的进程内隔离运行它，Kotlin 入口加载脚本、
> 把 `build(ctx)` 的结果转成 shell+layout 交宿主校验渲染。
> 本地粘贴/导入 `home.py` 只是**开发预览调试**（靠官方 Python 支持插件 APK
> 当运行时），不是分发方式——正式给别人用，把脚本打包进你的 APK 插件，
> 构建签名后走工坊投稿（见 [APK 插件开发完整教程](plugin-development.md)）。
> 另一种写法是 [APK 插件用 JSON 写首界面布局](custom-home.md)：
> 布局固定选 JSON，要按数据排序/筛选/分组、按条件换背景、画布绘制选 Python。
>
> **边界：只改首界面。** 侧边栏、启动按钮、顶栏、背景、主页组件树都能改；
> **下载、设置等二级页面不开**，Python 也改不了，导航只能跳转过去。
> 脚本拿不到账号令牌/AI 密钥，默认无文件、无网络。
>
> 本页中文为主版，英文版为核心译版；口径不一致时以中文为准。

## 三分钟看懂

```python
from zynova import home, ui

home.sidebar(position="bottom",
             items=["home", "instances", "download", "plugins", "settings"])
home.launch_button(position="bottom_right", text="▶ 启动")
home.top_bar(show=True, title="我的启动器", actions=["settings"])

@home.on_click("hello")
def hello(ctx):
    home.store.set("clicks", home.store.get("clicks", 0) + 1)
    home.toast("点了 %d 次" % home.store.get("clicks", 0))

def build(ctx):
    return ui.column([
        ui.title(ctx.greeting),
        ui.text("共 %d 个实例，上次玩的是 %s" % (
            len(ctx.instances),
            ctx.recent[0].name if ctx.recent else "还没有")),
        ui.button("点我计数", id="hello"),
        ui.recent(count=4),
        ui.instances(count=6, columns=3),
    ])

home.page(build)
```

就四件事：`home.sidebar/launch_button/top_bar/background` 定外壳；
`home.page(build)` 注册主页，`build(ctx)` 返回 `ui.*` 组件树；
`@home.on_click("id")` 接按钮回调；`home.store` 存自己的小状态。
脚本每次运行都是从头执行：顶层代码注册外壳/回调/页面，
宿主随后调 `build(ctx)` 拿组件树。不要在顶层写死循环或长时间计算。

## 本地预览调试（不是分发）

1. 先装并启用**官方 Python 支持插件** APK（警告 + 锁屏验密）。**工坊当前为 0 条（Starling Rust 版插件已下架、独立仓库已删除），官方 Python 支持插件尚未上架工坊**：本地预览需先自行构建仓库 `examples/python-home-support/` 工程并安装其 APK，不要去工坊找。
   没装时预览区会明确提示「还没连上 Python 支持插件」，首界面保持
   上次好布局或默认，不会假装能跑。支持插件工程在仓库
   `examples/python-home-support/`，它同时是内嵌分发的模板。
2. 打开 ZyNova → 设置 → 插件 → **Python 首界面开发预览（实验性）**，
   点「编辑 home.py」写脚本（默认已有一份最小示例），或「导入 .py 预览」。
3. 点「启用本地预览」：先弹警告（联网脚本单独警告，见安全一节），
   再锁屏验密，通过后脚本在支持插件的独立进程运行，首界面立即换上。
   保存脚本后已启用状态会自动重跑；报错在预览区红字显示并指出行号，
   首界面保持上次好布局（没有则默认）。
4. 预览满意后，把 `home.py` 放进你插件工程的 `assets/`，
   按下一节接 Kotlin 入口，构建签名 APK 走工坊。
   **不要把 .py 文件发给用户让他们导入启用**——那不是正式分发路径，
   工坊也不收脚本记录；「导出 .py（开发用）」只是把预览稿带回工程。

## 把 Python 打包进 APK 插件

以 `examples/python-home-support/` 为模板复制到你的插件工程：

```text
your-plugin/
  app/
    build.gradle.kts          # 加 Chaquopy 插件（见下）
    src/main/
      AndroidManifest.xml     # 声明 Service + 能力（见下）
      assets/
        home.py               # 你的脚本（从预览导出后放这里）
      java/.../PythonHomeService.kt   # Kotlin 入口（模板现成）
      java/com/zynova/plugin/api/ZyNovaPlugin.kt  # 协议常量副本
      python/
        zynova.py             # home/ui API（模板现成，别改字段名）
        home_runner.py        # 沙箱执行器（模板现成）
```

1. **Gradle 加 Chaquopy**（CPython 运行时只进你的插件包，主包零增长；
   arm64 约 +15~25MB，这是它独立成插件、不进主包的原因）：

```kotlin
// 根 build.gradle.kts
plugins {
    id("com.chaquo.python") version "16.0.0" apply false
}
// app/build.gradle.kts
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}
android {
    defaultConfig {
        ndk { abiFilters += listOf("arm64-v8a") }  // 只出 arm64 控制包体
        chaquopy {
            version = "3.12"
            pip { }  // 首版只用标准库子集，不装 pip 包
        }
    }
}
```

2. **清单声明能力**：Service meta-data 的
   `com.zynova.plugin.CAPABILITIES` 至少写 `home_layout,state,actions`
   （`home` 是 `home_layout` 别名；`state` 让宿主请求布局时附带
   `ctx_json`；`actions` 让脚本的 launch/open 动作能被宿主代办）。
   联网脚本还要在清单声明 `android.permission.INTERNET` 并在插件简介
   明说用途（见安全一节）。**不要**声明 `python_home`——那是官方
   支持插件当本地预览运行时专用的能力，普通插件声明了也不会收到
   别人的预览脚本之外的好处，只会让批准页多一行吓人的说明。
3. **Kotlin 入口**（模板 `PythonHomeService.kt` 已实现，逐段讲解见
   [APK 插件开发完整教程](plugin-development.md)）：宿主发
   `MSG_REQUEST_HOME_LAYOUT`（1007，带 `request_id` 与 `ctx_json`）时，
   服务读 `assets/home.py`，在后台线程用 Chaquopy 调
   `home_runner.run(script, ctx_json, store_json, allow_network, click_id)`，
   把结果里的 layout 以 `MSG_REGISTER_HOME_LAYOUT`（2009）回宿主；
   按钮点击 `MSG_HOME_LAYOUT_BUTTON`（1008）到达后用缓存的脚本/ctx/store
   重跑并分发 `@home.on_click` 回调，再回新布局；脚本动作翻译成
   `MSG_REQUEST_ACTION`（2007）白名单代办；`home.store` 存插件自己
   私有存储。宿主校验布局通过才渲染，坏数据保持上次好布局或默认，
   连续 3 次坏布局熔断并提示用户更新或禁用插件。
4. **构建签名、真机调试、工坊投稿**：与普通 APK 插件完全一致，
   见 [APK 插件开发完整教程](plugin-development.md) 与仓库 `plugins/README.md`。
   工坊只校验 APK 记录（包名、版本、签名指纹、下载直链），
   不校验你的脚本内容——脚本质量与安全由你的签名和用户批准页把关，
   所以简介里把「改首界面、是否联网、存什么小状态」写清楚。

## home API 全表

```python
from zynova import home, ui
```

### 外壳

| 调用 | 参数 | 说明 |
|---|---|---|
| `home.sidebar(position="right", width=96, items=None, labels=True, icons=True)` | position 取 `left/right/top/bottom/hidden`；width 64–320；items 导航名列表或自定义按钮 dict 列表，可排序增删、可带 `badge` 角标 | 不调则官方右侧栏。items 默认 `["home","instances","download","plugins","settings"]`，官方项全集与自定义按钮 dict 字段见 [JSON 册](custom-home.md) sidebar 一节，完全一致 |
| `home.launch_button(position="sidebar", text="启动游戏", size="medium", radius=18, color=None, action=None, instance=None, long_press_items=None)` | position 取 `bottom_right/bottom_left/bottom_center/sidebar/home_only`；size 取 `small/medium/large`；action 取 `launch_recent/launch_instance`，不写启动当前选中 | `long_press_items` 长按菜单，格式同 sidebar items，取前 8 项 |
| `home.top_bar(show=True, title=None, actions=None)` | actions 格式同 sidebar items | 不调则不显示顶栏 |
| `home.background(color=None, image=None, dim=0, blur=0)` | color `#RRGGBB`；image 只许 https；dim 压暗 0–100；blur 模糊 0–50 | 可按条件选值，例如晚上压暗：`home.background(dim=60 if hour >= 22 else 0)` |

外壳护栏与 JSON 写法完全一致：设置入口不能全藏（自动保留一个并警告）、
`home_only` 无启动动作警告、坏布局保持上次好布局或默认、长按空白/禁用插件恢复。

### 页面与回调

| 调用 | 说明 |
|---|---|
| `home.page(build)` | 注册主页构建函数。`build(ctx)` 返回一个 `ui.*` 组件或组件列表。没注册直接报错并指出要写 `home.page(build)` |
| `@home.on_click("id")` | 装饰器注册按钮回调，`handler(ctx)` 在点击后、重新 `build` 前执行。回调里改 `home.store`、发动作，返回后宿主用新布局刷新。未注册的 id 点击无效果不报错 |

按钮怎么绑回调：`ui.button("点我", id="hello")`（不写 action 时自动
`plugin_callback`）。导航自定义按钮 dict 同理：`{"text": "计数", "id": "counter"}`。
回调重跑的是整份脚本，所以顶层注册代码每次都会执行——
顶层只做注册与轻量计算，重活放 `build`/回调里并控制耗时（见限额）。

### 宿主动作（白名单，宿主代办）

脚本里调用，运行结束后宿主按序执行，最多 8 条；
代办动作走原有节流（每插件最小间隔 2 秒、相同动作 5 秒去重）与能力门控，
插件须声明 `actions` 能力（`open_plugin_page` 需 `page` 能力）：

| 调用 | 做什么 | 备注 |
|---|---|---|
| `home.launch(instance_id=None)` | 启动实例 | 不传启动当前选中；传实例名（`ctx.instances[i].id`）。仍过宿主全部启动检查 |
| `home.launch_recent()` | 继续最近游玩/当前选中 | 等价不带实例的 launch |
| `home.open_instances()` | 打开实例列表 | 官方页，只能跳转 |
| `home.open_download()` | 打开下载页 | 官方页，只能跳转 |
| `home.open_settings(target="basic")` | 打开设置 | target 取 `basic/game/renderer/network/ai/advanced/plugins/about` |
| `home.open_plugins()` | 打开设置里的插件页 | 不是插件自己的页面 |
| `home.toast(text)` | 弹提示 | **仅本地预览**（宿主代办）；内嵌分发模式不支持，会被忽略，改用布局文字或插件自己的页面提示。文本截断 120 字 |
| `home.refresh()` | 重新运行脚本刷新首界面 | 定时刷新可配合 store 记上次时间，在回调/build 里判断后调用；别无条件 refresh 造成死循环刷新 |

### home.store 小状态

```python
home.store.set("clicks", home.store.get("clicks", 0) + 1)
theme = home.store.get("theme", "dark")
```

- `get(key, default=None)` / `set(key, value)`，值须是 JSON 可序列化类型
  （字符串/数字/布尔/列表/字典/None），否则整次运行报错。
- 上限 64KB。本地预览时宿主保管；内嵌分发时存插件自己私有存储，
  卸载插件即清除。不要存敏感数据，它不是加密存储。
- 每次运行开始时读入、结束时写回；回调里改的值在随后的 `build` 里可见。

## ui 组件全表

`ui.*` 产出与 JSON 布局同构的组件，字段与限额见 [JSON 册](custom-home.md)，
这里只列 Python 签名。参数名用蛇形：`show_when` 对应 JSON `showWhen`，
`size` 对应 `textSize`，其余同名。`show_when` 取
`always/has_recent/has_instances/has_favorites`；
`animate` 取 `fade/slide`。

| 调用 | 说明 |
|---|---|
| `ui.column(children, gap=None, padding=None, align=None, background=None, radius=None, show_when=None, animate=None)` | 纵列容器 |
| `ui.row(children, gap=None, padding=None, show_when=None, animate=None)` | 横排容器 |
| `ui.grid(children, columns=2, gap=None, show_when=None)` | 网格容器 |
| `ui.card(children, text=None, padding=None, radius=None, gap=None, show_when=None, animate=None)` | 卡片，`text` 是卡片标题 |
| `ui.tabs(pages, gap=None)` | 首界面内页签，每页是 `ui.card(children, text="页签标题")` |
| `ui.title(text, size=None, color=None, align=None, show_when=None, animate=None)` | 大标题 |
| `ui.text(text, size=None, color=None, align=None, show_when=None, animate=None)` | 普通文字。变量 `{{version}}` 等同样可用，但 Python 里直接拼 ctx 更灵活 |
| `ui.clock(align=None, size=None, color=None)` | 时钟+日期 |
| `ui.button(text, id=None, action=None, instance=None, color=None, background=None, radius=None, size=None, show_when=None)` | 按钮。action 取值见 JSON 册动作表；只写 id 自动回调 |
| `ui.recent(count=4, columns=None, show_when=None)` | 最近游玩数据组件 |
| `ui.instances(count=12, columns=3, show_when=None)` | 实例数据组件 |
| `ui.favorites(count=6, columns=None, show_when=None)` | 收藏数据组件 |
| `ui.search(text="搜索游戏、模组、整合包")` | 搜索入口，点进官方下载页 |
| `ui.spacer(padding=12)` / `ui.divider(color=None)` | 间距 / 分隔线 |
| `ui.image(src, radius=None, text=None)` | 图片，src 只许 https |
| `ui.progress(value=None, text=None)` | 进度条，value 0–100，不写不确定进度 |
| `ui.canvas(draw, height=180, background=None, radius=None)` | 画布，draw 指令 dict 列表，见下 |
| `ui.skin_preview(height=300, animation="idle", rotate=False, cape=True, radius=None, background=None, show_when=None)` | 当前账号皮肤 3D 模型，宿主渲染，见下 |

数据组件是宿主渲染的现成列表；想自己排版就用 ctx 数据拼 `ui.card` 墙
（完整示例见下），两者可混用。

### 画布

```python
ui.canvas([
    {"shape": "rect", "x": 0, "y": 0, "w": 100, "h": 60, "color": "#224466"},
    {"shape": "circle", "x": 82, "y": 30, "w": 16, "color": "#FFCC66"},
    {"shape": "path", "points": [[0, 80], [30, 55], [60, 75], [100, 50]],
     "color": "#88FFAA"},
    {"shape": "text", "x": 4, "y": 10, "text": ctx.greeting,
     "color": "#FFFFFF", "textSize": 20},
], height=140)
```

坐标 0–100 百分比，`shape` 取 `rect/circle/line/path/text/image`，
指令上限 200 条，细节与 JSON 册 canvas 一节一致。
Python 的优势是能算：按实例数画柱状图、按时间画太阳位置，都在 build 里算好坐标。

### 皮肤 3D 模型

```python
ui.skin_preview(height=320, animation="idle", rotate=True, cape=True)
```

宿主渲染当前选中账号的皮肤模型（含披风），脚本拿不到皮肤文件、
账号 id 与令牌。`animation` 取 `none/idle/walk/run/fly/wave/crouch/hit`，
`rotate=True` 缓慢自转，`cape=False` 不显示披风，`height` 24–600。
没账号或没皮肤时自动显示默认 Steve；一页最多 2 个，超了校验报错。
属性与回退细节见 [JSON 册 skin_preview 一节](custom-home.md)。

## ctx 数据全表

`build(ctx)` 与回调 `handler(ctx)` 拿到的都是同一份非敏感数据快照。
本地预览由宿主直接给；内嵌分发时宿主在请求布局消息里附 `ctx_json`
（插件须声明 `state` 能力，没声明则 ctx 只有默认值，列表为空）。

| 字段 | 类型 | 说明 |
|---|---|---|
| `ctx.greeting` | str | 按小时的问候：早上好/中午好/下午好/晚上好 |
| `ctx.version` | str | 启动器版本号字符串 |
| `ctx.instances` | list | 全部实例，每项 `.id` 实例名、`.name` 实例名、`.version` Minecraft 版本、`.loader` 加载器名（可能为空串）、`.last_played` 最近游玩毫秒时间戳（没玩过为 0） |
| `ctx.recent` | list | 最近游玩世界，最多 12 条，已按时间倒序；每项 `.name` 世界名、`.instance` 所属实例名、`.last_played` 毫秒时间戳 |
| `ctx.favorites` | list | 收藏，最多 50 条；每项 `.name` 名称、`.type` 类型（小写字符串）、`.source` 来源 |
| `ctx.download` | 对象 | `.active` 是否下载中、`.progress` 0–100。**首版不提供实时下载状态**，恒为 `active=False, progress=0`，不要拿它编进度；后续版本接实时值后本页同步更新 |

字段缺失时执行器给默认值（空列表/「你好」/空串），脚本不用到处判空，
但 `ctx.recent[0]` 前仍要判空列表。数据排序/筛选/分组随便用 Python：
`sorted(ctx.instances, key=lambda i: -i.last_played)`、
`[i for i in ctx.instances if "fabric" in i.loader.lower()]`。

**永远拿不到的**：账号令牌、正版登录凭据、AI API 密钥、账号标识、
启动器私有目录、其他插件数据。ctx 里没有，协议里也没有。

## 完整示例：最近游玩卡片墙 + 随机启动 + 页签

```python
import random
from zynova import home, ui

home.sidebar(position="left", width=88, items=[
    "home", "instances", "download",
    {"text": "随机启动", "id": "random", "badge": "玩"},
    "plugins", "settings",
])
home.launch_button(
    position="bottom_right", text="▶ 启动", size="large", radius=24,
    long_press_items=[
        {"text": "随机启动", "id": "random"},
        {"text": "实例列表", "action": "open_instances"},
        {"text": "设置", "action": "open_settings"},
    ])
home.top_bar(show=True, title="我的启动器", actions=["account", "settings"])


@home.on_click("random")
def random_launch(ctx):
    if ctx.instances:
        pick = random.choice(ctx.instances)
        home.store.set("last_random", pick.name)
        home.launch(pick.id)
    else:
        home.toast("还没有实例，先去下载一个")  # 内嵌分发改用布局文字提示


def instance_wall(ctx):
    # 按最近游玩排序，自己拼卡片墙（不用现成 instances 组件）
    ordered = sorted(ctx.instances, key=lambda i: -i.last_played)
    cards = []
    for inst in ordered[:12]:
        cards.append(ui.card([
            ui.title(inst.name, size=16),
            ui.text("%s %s" % (inst.version, inst.loader or "原版"), size=12),
            ui.button("启动", action="launch_instance", instance=inst.id),
        ], text=inst.name))
    return ui.grid(cards, columns=3, gap=10) if cards else \
        ui.text("还没有实例，点侧边栏「下载」去装一个。")


def build(ctx):
    last_random = home.store.get("last_random")
    return ui.column([
        ui.title(ctx.greeting, animate="fade"),
        ui.text("共 %d 个实例 · ZyNova %s%s" % (
            len(ctx.instances), ctx.version,
            " · 上次随机到 %s" % last_random if last_random else "")),
        ui.tabs([
            ui.card([ui.recent(count=4, columns=2)], text="最近游玩"),
            ui.card([instance_wall(ctx)], text="全部实例"),
            ui.card([ui.favorites(count=6)], text="收藏"),
        ]),
        ui.canvas([
            {"shape": "rect", "x": 0, "y": 0, "w": 100, "h": 100,
             "color": "#16202E"},
            {"shape": "text", "x": 4, "y": 12,
             "text": "实例数 %d" % len(ctx.instances),
             "color": "#FFFFFF", "textSize": 18},
            {"shape": "rect", "x": 4, "y": 55,
             "w": min(92, len(ctx.instances) * 8), "h": 18,
             "color": "#4CAF7D"},
        ], height=110, radius=16),
    ], gap=12, padding=16)


home.page(build)
```

注意 `home.toast` 只在本地预览有效；打包分发前把提示改成布局文字
（例如 store 记一条消息、build 里 `ui.text` 显示），或打开插件自己的页面。

## 安全边界与限额

- **隔离进程**：脚本在插件自己的进程里跑（本地预览在官方支持插件进程，
  内嵌分发在你的插件进程），代码永不进宿主进程，产出只是布局 JSON 数据，
  宿主再校验一遍才渲染。插件代码拿不到令牌/密钥，也读不到宿主私有目录。
- **默认无文件、无网络**：执行器移除 `open/eval/exec/compile/input` 等，
  `import` 只许标准库子集白名单：
  `math、random、json、time、datetime、collections、itertools、re、
  statistics、calendar、string、textwrap`，外加 `zynova` 本身。
  带原生代码的 pip 包首版不支持；纯 Python 第三方库也不要指望，
  把需要的代码直接写进 home.py。
- **联网要明说**：
  - 本地预览：脚本前 5 行写 `# zynova: network` 声明联网，启用时单独
    警告 + 锁屏验密，宿主才传 `allow_network=true` 放行
    `socket/urllib/http/ssl`；没声明时 import 这些模块直接报错并说明改法。
    脚本改成联网声明后会自动停用，必须重新走警告验密。
  - 内嵌分发：清单声明 `INTERNET` 权限、插件简介明说联网用途、
    模板服务里 `EMBEDDED_ALLOW_NETWORK` 改 `true`。用户在启用批准页
    能看清能力声明再验密；工坊审核也会看简介与权限是否对得上。
    联网脚本可能把 ctx 里的实例名、最近游玩等发出去，不要偷偷联网。
- **限额防卡死**：脚本上限 256KB；执行步数上限 200 万行事件
  （死循环会被打断并报出行号）；宿主侧本地预览有 5 秒看门狗，
  超时保持上次好布局或默认并人话报错；布局本身 200 组件/8 层嵌套/
  256KB 上限与 JSON 写法一致；store 上限 64KB；动作最多执行 8 条。
  内存靠插件进程与系统回收，没有单独内存配额——别在脚本里囤大列表。
- **批准页说人话**：用户启用插件时，警告弹窗逐项列出声明能力能干什么
  （改首界面/联网/存小状态等），并明说不能干什么
  （碰令牌密钥、改下载设置页、绕过验密；换签名重新批准）。
  能力只声明真正用到的，声明越多用户越不敢开。
- 这不是强沙箱承诺：隔离靠独立进程 + 无敏感数据进协议 + 宿主校验 +
  用户批准。作者自己的 APK 本来就能用自己的权限联网/存文件，
  规矩是明说、最小权限、只改首界面。

## 报错排错

报错带行号，格式如 `home.py 第 12 行出错：NameError: name 'ui2' is not defined`，
首界面保持上次好布局（没有则默认）。常见情况：

| 现象 | 原因与改法 |
|---|---|
| 还没连上 Python 支持插件 | 本地预览没装/没启用官方支持插件 APK。工坊当前为 0 条（Starling Rust 版插件已下架、独立仓库已删除）、Python 支持插件未上架，需自行构建 `examples/python-home-support/` 安装并启用（警告+验密）；内嵌分发不依赖它，查自己插件是否声明 `home_layout` 并响应请求 |
| SyntaxError + 行号 | Python 语法错：缩进混用、少冒号、中文标点。按行号看那一行 |
| NameError | 变量/函数没定义或拼错；`home/ui` 要先 `from zynova import home, ui` |
| ImportError 不能 import xxx | 不在标准库子集白名单。换白名单模块或把代码写进脚本；联网模块看下一行 |
| ImportError 脚本默认不能联网 | 本地预览在前 5 行加 `# zynova: network` 并重新启用走警告验密；内嵌分发按安全一节声明权限并改模板开关 |
| 脚本没有注册主页 | 最后漏了 `home.page(build)`，或 build 定义在 page 之后但没传对函数名 |
| build 应返回 ui 组件 | `build` 返回了字符串/None。返回 `ui.column([...])` 或组件列表 |
| 执行步数超限 / 运行超时 | 死循环或重计算。检查 while 条件、递归深度；大列表排序分页截断，别在顶层做重活 |
| 生成的布局没通过校验 | 组件/字段超限或写错，报错里有具体字段，对照 [JSON 册](custom-home.md) 限额与字段表 |
| 点按钮没反应 | `ui.button` 的 `id` 与 `@home.on_click("id")` 不一致；或按钮写了别的 action 覆盖了回调；内嵌分发查服务是否处理 `MSG_HOME_LAYOUT_BUTTON` 并重跑脚本 |
| store 值丢了/报错 | 值不可 JSON 序列化（如 set、自定义对象）或超 64KB。只存字符串/数字/列表/字典 |
| ctx.instances 是空的 | 内嵌分发没声明 `state` 能力，宿主没给 ctx_json。清单 CAPABILITIES 加 `state` |
| toast 没弹 | 内嵌分发不支持 toast。改布局文字提示或插件自己的页面 |

连续 3 次坏布局（脚本报错生成不出布局、或布局校验不过）后宿主熔断
后续更新并提示用户更新或禁用插件；改好脚本后禁用再重新启用清零。
本地预览改脚本保存会自动重跑，不受熔断影响到无法调试——
但首界面在改好前保持上次好布局，别以为新脚本已生效，看预览区报错。

## 与 JSON 写法的选择

| 情况 | 选 |
|---|---|
| 布局固定、只改文字颜色位置 | JSON，包体小、无解释器 |
| 按实例/最近/收藏排序筛选分组、按时间/条件换外壳背景、计数状态、画布计算绘制、随机启动等逻辑 | Python |
| 不想让插件包多 15~25MB 解释器 | JSON |
| 团队只会 Python 不会 Kotlin | Python 生成布局 + 模板 Kotlin 入口照抄，只改 home.py 与清单 |

两种写法共用同一套首界面渲染、组件、动作与护栏，产出同构布局；
一个插件也可以平时返回固定 JSON、特殊条件时用 Python 算一份新的。

相关：[APK 插件用 JSON 写首界面布局](custom-home.md) ·
[APK 插件开发完整教程](plugin-development.md) · [插件（实验性）](plugin.md)
