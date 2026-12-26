"""home.py 执行器：跑在 Python 支持插件自己的进程里。

安全模型：
- 脚本只拿到非敏感 ctx（实例/最近/收藏/版本/问候/下载状态），
  拿不到账号令牌/AI 密钥，也读不到宿主私有目录；
- 默认无文件、无网络：open 被移除，socket 被拦截；
  只有用户单独警告验密后宿主传 allow_network=true 才放行网络；
- import 只许标准库子集白名单，带原生代码的 pip 包首版不支持；
- 执行步数限额（sys.settrace 计数）防死循环，超限抛错带行号；
  宿主侧另有 5 秒看门狗，超时回退默认首界面；
- 产出只是布局 JSON 数据，宿主再校验一遍才渲染。
"""

import builtins
import json
import sys
import traceback
import types

import zynova

ALLOWED_IMPORTS = {
    "math", "random", "json", "time", "datetime", "collections",
    "itertools", "re", "statistics", "calendar", "string", "textwrap",
}

MAX_STEPS = 2_000_000


class _StepLimit(Exception):
    pass


def _make_ctx(ctx_data):
    def ns(obj):
        if isinstance(obj, dict):
            return types.SimpleNamespace(
                **{k: ns(v) for k, v in obj.items()})
        if isinstance(obj, list):
            return [ns(v) for v in obj]
        return obj

    ctx = ns(ctx_data)
    # 字段缺失时给默认值，脚本不用到处判空
    for field, default in [
        ("instances", []), ("recent", []), ("favorites", []),
        ("greeting", "你好"), ("version", ""),
    ]:
        if not hasattr(ctx, field):
            setattr(ctx, field, default)
    if not hasattr(ctx, "download"):
        ctx.download = types.SimpleNamespace(active=False, progress=0)
    return ctx


def _restricted_builtins(allow_network):
    allowed = {}
    for name in dir(builtins):
        if name in ("open", "eval", "exec", "compile", "input",
                    "breakpoint", "exit", "quit", "help", "license",
                    "credits", "copyright"):
            continue
        allowed[name] = getattr(builtins, name)

    real_import = builtins.__import__

    def guarded_import(name, globals=None, locals=None, fromlist=(), level=0):
        root = name.split(".")[0]
        if root == "zynova":
            return real_import(name, globals, locals, fromlist, level)
        if root in ("socket", "urllib", "http", "ssl"):
            if not allow_network:
                raise ImportError(
                    "脚本默认不能联网。需要联网请在 home.py 头部写 "
                    "# zynova: network，并重新启用走警告验密。")
            return real_import(name, globals, locals, fromlist, level)
        if root not in ALLOWED_IMPORTS:
            raise ImportError(
                "不能 import %s。首版只支持标准库子集：%s，"
                "带原生代码的 pip 包不支持。"
                % (name, "、".join(sorted(ALLOWED_IMPORTS))))
        return real_import(name, globals, locals, fromlist, level)

    allowed["__import__"] = guarded_import
    return allowed


def run(script, ctx_json, store_json, allow_network, click_id=None):
    """执行 home.py，返回 JSON 字符串：
    {layout, store, actions} 或 {error, error_line}。"""
    state = {
        "shell": {},
        "build": None,
        "handlers": {},
        "actions": [],
        "store": {},
        "extensions": {
            "surfaces": {}, "engines": [], "download_rules": [],
            "launch_args": [], "entries": [], "domain": [],
        },
    }
    try:
        state["store"] = json.loads(store_json or "{}")
        if not isinstance(state["store"], dict):
            state["store"] = {}
    except Exception:
        state["store"] = {}
    zynova._bind(state)

    ctx = _make_ctx(json.loads(ctx_json or "{}"))
    steps = [0]
    last_line = [0]

    def tracer(frame, event, arg):
        if frame.f_code.co_filename == "<home.py>":
            last_line[0] = frame.f_lineno
            if event == "line":
                steps[0] += 1
                if steps[0] > MAX_STEPS:
                    raise _StepLimit()
        return tracer

    try:
        code = compile(script, "<home.py>", "exec")
        sandbox_globals = {
            "__builtins__": _restricted_builtins(bool(allow_network)),
            "__name__": "__home__",
        }
        sys.settrace(tracer)
        try:
            exec(code, sandbox_globals)
            if click_id:
                handler = state["handlers"].get(click_id)
                if handler is not None:
                    handler(ctx)
            build = state["build"]
            if build is None:
                raise RuntimeError(
                    "脚本没有注册主页：最后要写 home.page(build)，"
                    "build(ctx) 返回 ui 组件树。")
            tree = build(ctx)
        finally:
            sys.settrace(None)
    except _StepLimit:
        return json.dumps({
            "error": "脚本执行步数超限，可能死循环，已回退默认首界面。",
            "error_line": last_line[0],
        }, ensure_ascii=False)
    except BaseException as exc:  # 脚本任何错误都回人话+行号，不崩宿主
        line = 0
        for frame in traceback.extract_tb(exc.__traceback__):
            if frame.filename == "<home.py>":
                line = frame.lineno
        if isinstance(exc, SyntaxError) and exc.lineno:
            line = exc.lineno
        return json.dumps({
            "error": "%s: %s" % (type(exc).__name__, exc),
            "error_line": line,
        }, ensure_ascii=False)

    if isinstance(tree, dict):
        layout_nodes = [tree]
    elif isinstance(tree, (list, tuple)):
        layout_nodes = list(tree)
    else:
        return json.dumps({
            "error": "build(ctx) 应返回 ui 组件或组件列表，"
                     "例如 return ui.column([...])。",
            "error_line": 0,
        }, ensure_ascii=False)

    layout = {"name": "Python 主页", "layout": layout_nodes}
    if state["shell"]:
        layout["shell"] = state["shell"]
    ext = state.get("extensions") or {}
    surfaces = {}
    for name, build_fn in (ext.get("surfaces") or {}).items():
        tree = build_fn(ctx)
        nodes = [tree] if isinstance(tree, dict) else list(tree)
        surfaces[str(name)] = {"name": "Python " + str(name), "layout": nodes}
    extensions = {
        "surfaces": surfaces,
        "engines": ext.get("engines") or [],
        "download_rules": ext.get("download_rules") or [],
        "launch_args": ext.get("launch_args") or [],
        "entries": ext.get("entries") or [],
        "domain": ext.get("domain") or [],
    }
    return json.dumps({
        "layout": layout,
        "store": state["store"],
        "actions": state["actions"][:8],
        "extensions": extensions,
    }, ensure_ascii=False)
