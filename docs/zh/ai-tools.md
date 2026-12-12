# AI 能做什么

- 装游戏本体 / 整合包 / 模组 / 资源包 / 光影 / 存档（游戏本体可以**同时装多个**，见下面的「安装与音乐」）
- 改实例配置（渲染器、Java、内存、JVM 参数）
- 读写 `options.txt`
- 查收藏 / 取消收藏
- 控制音乐（看正在播的歌、播放 / 暂停 / 切歌 / 按曲名点播）
- 读日志、启动游戏（受工具能力限制）
- **联机全自动**：
  - `multiplayer_status` 查陶瓦联机开关、自定义节点、樱花登录状态
  - `frp_status` 查樱花账号（用户组 / 额度 / 流量）、隧道列表、frpc 运行状态
  - `frp_create_tunnel` 建隧道：**类型自动固定 TCP、本机端口自动识别、节点自动挑**
  - `frp_start_tunnel` / `frp_stop_tunnel` 启停隧道

所以像「帮我把联机开起来」这种话，它可以一路做完，中途不需要你告诉它端口是多少。

- **联网**：`web_search` 搜索、`fetch_webpage` 读网页正文、`search_mcmod` 查 MC 百科
  （可选多引擎网页搜索 / DeepSeek 官方搜索；设置里可关；禁止访问内网）

它不会凭空获得未提供的权限。


## 文件能力

| 工具 | 作用 |
|---|---|
| `list_files` / `read_file` / `write_file` / `delete_file` / `copy_file` | App 内（游戏目录）读写；`delete_file` 先移入 `.recycle_bin/` 再删除，可从文件管理器恢复 |
| `public_list` / `public_read` / `public_write` / `public_mkdir` | 公有存储（如 Download；需「所有文件访问权限」） |
| `public_move_to_recycle_bin` | 清理文件，**移动到回收站**（App 私有 `.recycle_bin/`），不会真删 |
| `import_from_public` | 把 Download 里的 jar/整合包**复制进游戏目录** |

边界：只在 `/storage/emulated/0/` 下；**禁止** `Android/data` 与 `Android/obb`。


## 文档生成

| 工具 | 作用 |
|---|---|
| `create_docx` | 生成 Word 文档（标题 + 正文/要点），默认存 `Download/` |
| `create_pptx` | 生成 PPT，`slides` 传 JSON 数组 `[{"title":"…","points":["…"]}]`，默认存 `Download/` |

两者都是**手写 OOXML + zip**（不引 Apache POI，包体不涨），需要「所有文件访问权限」；
没授权时工具会直接告诉你先去哪个开关打开。直接说「帮我做一份关于 X 的 PPT」即可。

## 游戏设置的真实键名

`options.txt` 里这些不是人话字符串，工具读写时已做映射：

| 人话 | 真实键 | 真实取值 |
|---|---|---|
| 图形模式 | `graphicsMode` | 0=fancy、1=fast、2=fabulous |
| 粒子效果 | `particles` | 0=all、1=decreased、2=minimal |
| 视场角 | `fov` | 归一化浮点，1.0 = 默认 70° |


## 联网

- 开关：设置 → AI 设置 → 网络搜索 → 允许 AI 联网
- 搜索引擎两种可选：
  - **多引擎网页搜索**（默认，免 Key）：依次尝试 DuckDuckGo HTML、DuckDuckGo Lite、Bing、Mojeek，
    中文关键词还会额外尝试百度；某一级被拦截、没有结果或解析失败就自动换下一级；
  - **DeepSeek 官方搜索**（要在 AI 设置里填搜索用的 Key，按成功请求计费）——
    主模型是 DeepSeek 时可以直接复用同一把 Key。
- 多引擎网页搜索的结果开头会写明**哪个引擎命中、依次试过哪些引擎、各自的失败原因**
  （网络异常 / 被风控拦截 / 无结果 / 解析失败 / 时间预算用尽跳过），不会只回一句「搜索失败」。
- DeepSeek 不可用时（没配 Key、Key 无效、欠费、限流、超时、网络异常等），结果开头会**明确写出原因**，
  并自动退回多引擎网页搜索继续搜；整轮对话不会因此失败，AI 也不会把结果说成是 DeepSeek 搜到的。
- 所有引擎都失败时，原因会逐条列出；单点的风控拦截不再等于联网搜索整体不可用。
- DeepSeek 返回的是长摘要；需要网页正文时，AI 会再去抓目标页面。
- 也可以直接让 AI 自己改：说「把联网搜索换成 DeepSeek」，它会同时改好搜索引擎和搜索 Key
  （Key 留空＝复用主模型那把）；模型 / 接口地址 / Key / 联网开关这些 AI 设置同样可以交给它改。
- 搜索解析失败时，AI 会自动改用 `fetch_webpage` 抓结果页


## 安装与音乐

- `install_game` 可以**同时发起多个游戏本体安装**：连续装几个版本时不用等前一个装完，
  每个安装都是独立后台任务、在顶部任务条里各占一条；唯一限制是**实例名不能重复**——
  同名实例已经在装或已经存在时会明确拒绝，想同时装同一版本的多个实例，就在每次安装时给不同的实例名；
- `install_status` 会列出**所有正在进行的安装**（各自的目标、进度、当前步骤、已用时），
  也能报最近一次安装的结果和当前已有的实例（不再只报一个任务）；
- `music_status`（只读）：当前曲目、播放 / 缓冲 / 暂停状态、进度与总时长（未知显示 `--:--`）、
  曲库数量、当前曲目有没有歌词（有就顺带给出当前歌词行）；
- `music_control`：`play` / `pause` / `toggle` / `next` / `previous` / `stop` / `seek`；
  `play` 可以按曲名或文件名点播，`seek` 传目标秒数。它只能控制**你自己导入的本地曲库**，
  不会替你搜歌、下载歌；曲库为空时会提示你先去「音乐」页导入。

## 全部工具（53 个）

| 分类 | 工具 |
|---|---|
| 安装与启动 | `list_downloadable_versions` `install_game` `install_status` `launch_game` `get_device_info` |
| 资源与整合包 | `search_resources` `install_resource` `install_modpack` `list_mods` `set_mod_enabled` `delete_mod` `delete_resource` `list_folder` |
| 实例 | `list_instances` `get_instance_detail` `get_instance_config` `set_instance_config` `set_game_option` |
| 文件 | `list_files` `read_file` `search_in_file` `write_file` `delete_file` `copy_file` |
| 公有存储 | `public_list` `public_read` `public_write` `public_mkdir` `public_move_to_recycle_bin` `import_from_public` |
| 文档生成 | `create_docx` `create_pptx` |
| 日志与崩溃 | `list_logs` `read_log` `summarize_log` `read_crash_report` `read_crash_report_legacy` |
| 联网 | `web_search` `fetch_webpage` `search_mcmod` |
| 联机 | `multiplayer_status` `frp_status` `frp_create_tunnel` `frp_start_tunnel` `frp_stop_tunnel` |
| 音乐 | `music_status` `music_control` |
| 收藏 | `list_favorites` `remove_favorite` |
| 设置 | `list_settings` `get_setting` `set_setting` `update_ai_setting` |

## 改设置会先读说明

`list_settings` / `get_setting` 会带上每个设置项的说明、类型与合法取值（比如内存分配按 MB、下载源 / 镜像、
渲染器有哪些可选值），`set_setting` 遇到非法值会直接列出可用取值；实例配置字段也一样。
所以 AI 会先查说明再改，不再猜键名和取值范围。
