"""ZyNova Python 高级模式 API（实验性）。

用户脚本 home.py 里这样用：

    from zynova import home, ui

    home.sidebar(position="bottom", items=["home", "instances", "settings"])
    home.launch_button(position="bottom_right", text="▶ 启动")

    @home.on_click("hello")
    def hello(ctx):
        home.toast("你好")

    def build(ctx):
        return ui.column([
            ui.title(ctx.greeting),
            ui.button("点我", id="hello"),
            ui.recent(count=4),
        ])

    home.page(build)

范围边界：只能改首界面（侧边栏/启动按钮/顶栏/背景/主页布局）。
下载、设置等其他页面改不了，导航只能跳转过去。
脚本拿不到账号令牌/AI 密钥，默认无文件、无网络。
"""

_state = None


def _bind(state):
    global _state
    _state = state


class _Store:
    """home.store：存自己的小状态，宿主保管、限 64KB。"""

    def get(self, key, default=None):
        return _state["store"].get(key, default)

    def set(self, key, value):
        _state["store"][key] = value


class _Home:
    def __init__(self):
        self.store = _Store()

    # ---- 外壳 ----
    def sidebar(self, position="right", width=96, items=None,
                labels=True, icons=True):
        """侧边栏：position 取 left/right/top/bottom/hidden，
        items 是导航名列表或自定义按钮 dict 列表，可排序增删、可带 badge。"""
        _state["shell"]["sidebar"] = {
            "position": position,
            "width": width,
            "items": items if items is not None else
                ["home", "instances", "download", "plugins", "settings"],
            "labels": labels,
            "icons": icons,
        }

    def launch_button(self, position="sidebar", text="启动游戏",
                      size="medium", radius=18, color=None,
                      action=None, instance=None, long_press_items=None):
        """启动按钮：position 取 bottom_right/bottom_left/bottom_center/
        sidebar/home_only；long_press_items 是长按菜单项列表。"""
        button = {
            "position": position, "text": text, "size": size,
            "radius": radius,
        }
        if color is not None:
            button["color"] = color
        if action is not None:
            button["action"] = action
        if instance is not None:
            button["instance"] = instance
        if long_press_items:
            button["longPressItems"] = long_press_items
        _state["shell"]["launchButton"] = button

    def top_bar(self, show=True, title=None, actions=None):
        _state["shell"]["topBar"] = {
            "show": show,
            "title": title,
            "actions": actions or [],
        }

    def background(self, color=None, image=None, dim=0, blur=0):
        """背景：色/图/压暗/模糊，可按条件在脚本里选不同值。"""
        if color is not None:
            _state["shell"]["background"] = color
        if image is not None:
            _state["shell"]["backgroundImage"] = image
        if dim:
            _state["shell"]["backgroundDim"] = dim
        if blur:
            _state["shell"]["backgroundBlur"] = blur

    # ---- 页面与回调 ----
    def page(self, build_fn):
        """注册主页构建函数 build(ctx) -> ui 组件树。"""
        _state["build"] = build_fn

    def on_click(self, button_id):
        """装饰器：按钮 id 被点击时回调 handler(ctx)。"""
        def decorator(fn):
            _state["handlers"][button_id] = fn
            return fn
        return decorator

    # ---- 宿主动作（白名单，宿主执行）----
    def _action(self, action, **kwargs):
        item = {"action": action}
        item.update({k: v for k, v in kwargs.items() if v is not None})
        _state["actions"].append(item)

    def launch(self, instance_id=None):
        """启动实例；不传启动当前选中实例。"""
        self._action("launch_instance", instance=instance_id)

    def launch_recent(self):
        self._action("launch_recent")

    def toast(self, text):
        self._action("toast", text=str(text)[:120])

    def refresh(self):
        """重新运行脚本刷新首界面（定时刷新可配合 store 记时间）。"""
        self._action("refresh")

    def open_instances(self):
        self._action("open_instances")

    def open_download(self):
        self._action("open_download")

    def open_settings(self, target="basic"):
        """打开设置页，target 取 basic/game/renderer/network/ai/
        advanced/plugins/about。"""
        self._action("open_settings", target=target)

    def open_plugins(self):
        """打开设置里的插件页（不是插件自己的页面）。"""
        self._action("open_settings", target="plugins")


home = _Home()


class _Launcher:
    """launcher：Python 全开放，整个启动器都能改，密钥不开放。

        from zynova import home, ui, launcher
        launcher.surface("download", lambda ctx: ui.column([ui.title("下载页")]))
        launcher.engine("rust", "Rust 版", version_support="26.3")
        launcher.download_rule("https://libraries.minecraft.net/",
                               "https://mirror.example.com/libraries/")
        launcher.launch_args(["-Xmx2G"])
        launcher.nav_entry("my", "我的入口", surface="download")
        launcher.settings_entry("my2", "我的设置")
        launcher.domain("file_browser", "files", "我的文件浏览器")
        launcher.domain("account_type", "alt", "第三方账户")
        launcher.domain("renderer_backend", "my_gl", "我的渲染后端")
        launcher.domain("network_rule", "proxy", "代理策略")
        launcher.domain("version_hook", "parser", "版本解析")
    """

    def _ext(self):
        return _state.setdefault("extensions", {
            "surfaces": {}, "engines": [], "download_rules": [],
            "launch_args": [], "entries": [], "domain": [],
        })

    def surface(self, name, build_fn):
        self._ext()["surfaces"][str(name)] = build_fn

    def engine(self, engine_id, title, subtitle=None, version_support=None):
        self._ext()["engines"].append({
            "id": str(engine_id), "title": str(title),
            "subtitle": subtitle, "version_support": version_support})

    def download_rule(self, url_prefix, mirror_prefix):
        self._ext()["download_rules"].append({
            "url_prefix": str(url_prefix),
            "mirror_prefix": str(mirror_prefix)})

    def launch_args(self, args):
        self._ext()["launch_args"] = [str(a) for a in args][:64]

    def nav_entry(self, entry_id, title, subtitle=None, surface=None):
        self._ext()["entries"].append({
            "id": str(entry_id), "title": str(title),
            "subtitle": subtitle, "surface": surface, "kind": "nav"})

    def settings_entry(self, entry_id, title, subtitle=None):
        self._ext()["entries"].append({
            "id": str(entry_id), "title": str(title),
            "subtitle": subtitle, "surface": "settings", "kind": "settings"})

    def domain(self, kind, entry_id, title, subtitle=None, target=None):
        """领域扩展：file_browser/account_type/renderer_backend/
        network_rule/version_hook。账户类型只注册入口，不读密钥。"""
        self._ext()["domain"].append({
            "kind": str(kind), "id": str(entry_id), "title": str(title),
            "subtitle": subtitle, "target": target})


launcher = _Launcher()


def _node(type_, **kwargs):
    node = {"type": type_}
    for key, value in kwargs.items():
        if value is not None:
            node[key] = value
    return node


class _Ui:
    """组件构造器，产出与 JSON DSL 同构的 dict。"""

    def column(self, children, gap=None, padding=None, align=None,
               background=None, radius=None, show_when=None, animate=None):
        return _node("column", children=list(children), gap=gap,
                     padding=padding, align=align, background=background,
                     radius=radius, showWhen=show_when, animate=animate)

    def row(self, children, gap=None, padding=None, show_when=None,
            animate=None):
        return _node("row", children=list(children), gap=gap,
                     padding=padding, showWhen=show_when, animate=animate)

    def grid(self, children, columns=2, gap=None, show_when=None):
        return _node("grid", children=list(children), columns=columns,
                     gap=gap, showWhen=show_when)

    def card(self, children, text=None, padding=None, radius=None,
             gap=None, show_when=None, animate=None):
        return _node("card", children=list(children), text=text,
                     padding=padding, radius=radius, gap=gap,
                     showWhen=show_when, animate=animate)

    def tabs(self, pages, gap=None):
        """首界面内页签：pages 每项是 ui.card(children, text="页签标题")。"""
        return _node("tabs", children=list(pages), gap=gap)

    def title(self, text, size=None, color=None, align=None,
              show_when=None, animate=None):
        return _node("title", text=str(text), textSize=size, color=color,
                     align=align, showWhen=show_when, animate=animate)

    def text(self, text, size=None, color=None, align=None,
             show_when=None, animate=None):
        return _node("text", text=str(text), textSize=size, color=color,
                     align=align, showWhen=show_when, animate=animate)

    def clock(self, align=None, size=None, color=None):
        return _node("clock", align=align, textSize=size, color=color)

    def button(self, text, id=None, action=None, instance=None,
               color=None, background=None, radius=None, size=None,
               show_when=None):
        if action is None and id is not None:
            action = "plugin_callback"
        return _node("button", text=str(text), id=id, action=action,
                     instance=instance, color=color, background=background,
                     radius=radius, textSize=size, showWhen=show_when)

    def recent(self, count=4, columns=None, show_when=None):
        return _node("recent", count=count, columns=columns,
                     showWhen=show_when)

    def instances(self, count=12, columns=3, show_when=None):
        return _node("instances", count=count, columns=columns,
                     showWhen=show_when)

    def favorites(self, count=6, columns=None, show_when=None):
        return _node("favorites", count=count, columns=columns,
                     showWhen=show_when)

    def search(self, text="搜索游戏、模组、整合包"):
        return _node("search", text=text)

    def spacer(self, padding=12):
        return _node("spacer", padding=padding)

    def divider(self, color=None):
        return _node("divider", color=color)

    def image(self, src, radius=None, text=None):
        return _node("image", src=src, radius=radius, text=text)

    def progress(self, value=None, text=None):
        return _node("progress", value=value, text=text)

    def canvas(self, draw, height=180, background=None, radius=None):
        """画布：draw 是指令 dict 列表，坐标 0..100 百分比。
        shape 取 rect/circle/line/path/text/image。"""
        return _node("canvas", draw=list(draw), height=height,
                     background=background, radius=radius)


    def skin_preview(self, height=300, animation="idle", rotate=False,
                     cape=True, radius=None, background=None,
                     show_when=None):
        """当前账号皮肤 3D 模型，宿主渲染。animation 取
        none/idle/walk/run/fly/wave/crouch/hit；rotate 缓慢自转；
        cape 是否显示披风。脚本拿不到皮肤文件与账号数据，
        无账号时宿主自动显示默认 Steve。一页最多 2 个。"""
        return _node("skin_preview", height=height, animation=animation,
                     rotate=rotate, cape=cape, radius=radius,
                     background=background, showWhen=show_when)


ui = _Ui()
