# ZyNova Python 支持插件（实验性）

官方 Python 主页运行时：独立 APK，内置 Chaquopy CPython 3.12，
在自己的进程里执行用户的 `home.py`，把生成的首界面布局 JSON
回给 ZyNova 宿主校验渲染。

## 为什么独立成插件

- 主包零增长：解释器 + 标准库 arm64 约 +15~25MB，只进这个插件包；
- 签名与升级路径不变：主包不用为 Python 改构建与签名；
- 隔离：脚本跑在插件进程，拿不到账号令牌/AI 密钥，
  默认无文件、无网络；联网脚本须用户在宿主单独警告 + 锁屏验密，
  宿主才传 `allow_network=true`，解释器层才放行 socket；
- 只改首界面：下载、设置等二级页面脚本改不了。

## 构建

需要 JDK 17 + Android SDK，与示例插件相同：

```bash
cd examples/python-home-support
./gradlew assembleRelease   # 需要先补 gradle wrapper，或用 Android Studio 打开
```

只出 arm64-v8a。首版只用 Python 标准库子集
（math/random/json/time/datetime/collections/itertools/re 等），
带原生代码的 pip 包不支持。

## 协议

- 能力声明：`python_home,home_layout,actions,state,log`
- 宿主 → 运行时：`MSG_PYTHON_HOME_RUN`（script/ctx_json/store_json/allow_network）
- 运行时 → 宿主：`MSG_PYTHON_HOME_RESULT`（layout_json/store_json/actions_json
  或 error + error_line）
- 按钮回调：宿主发 `MSG_HOME_LAYOUT_BUTTON`（button_id），
  运行时重跑脚本分发 `@home.on_click` 后回新布局

脚本 API 见 `app/src/main/python/zynova.py`，
执行器与沙箱见 `app/src/main/python/home_runner.py`，
用户教程见仓库 `docs/zh/custom-home-python.md`。

## 状态（如实）

本目录为首版切片：协议、API、沙箱执行器、服务骨架齐全，
执行器已用桌面 Python 验证（布局生成、回调、报错行号、
联网拦截、死循环步数限额）。Chaquopy 集成与真机运行
**尚未验证**（开发环境无 Android SDK），发版前须真机验：
安装启用、脚本运行、按钮回调、超时回退、包体实测。
上架工坊前还要走签名与 listings 流程。
