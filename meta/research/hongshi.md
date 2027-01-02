# 红石联机（Hongshi tunnels）移植评估与最小实现

> 已归档入仓（`meta/research/`）：2026-12-11 前后研究快照，参考用，非现行规则；与现行口径冲突时以 AGENTS.md / 交接为准。

> 只读研究 + 实现记录。研究时间：**2026-12-11（Asia/Shanghai）**。
> 研究对象：`Axolotl-Launcher/Axolotl`（Rust/Tauri，GPL-3.0）的联机实现、`hongshi.site` 官方服务与仓库、
> 以及 ZyNova 侧的纯 Kotlin 落地方案。
> 本文件在仓库外（`/root/workspace/research/`），**未修改 ZyNova 的 git 历史、未 add/commit/push**。
> GitHub API token 只用于 `api.github.com`，未写入本文件或仓库。

---

## 0. 结论速览

| 问题 | 结论 | 置信度 |
|---|---|---|
| 红石协议本身 | 同时存在**两代**：<br>① **core21**（Axolotl 在用，TCP 9768，bore 风格，NUL 分隔 JSON + UUID 首包）<br>② **hongshi2 / "Redstone Online2"**（官方当前主页与 Android APK 内核，TCP 8080 控制 + 8000 数据） | 高（源码级） |
| 有没有官方 Android 客户端 | **有 APK**（1.6 MB，`hongshi-android-arm64.apk`，内含 `lib/arm64-v8a/libhongshic.so`，680 KB），但**没有独立 Android 内核下载**（`/api/download/client?platform=android&arch=arm64` → 404） | 高（实测） |
| 能不能直接复用 | **不能直接复用**：官方仓库 `hongshi2` / `HongshiAndroid` **没有 license 文件**，官方 API 页明说「license 未定，视为 all rights reserved，集成前先问」；APK 内的内核也不能随 ZyNova（GPL-3.0）分发 | 高 |
| `redstonenode-cli` 是什么 | npm 上的**第三方** Minecraft 开服 CLI（作者 GopikChenth，MIT），隧道用 **playit.gg / bore**，**与红石 relay 无关** | 高 |
| Kotlin 重实现量级 | **可行**。协议核心（帧/握手/认领/双向转发）约 **500–700 行**（本次实际 692 行含注释）；UI 才是大头（约 450 行） | 中高（已实现，未真机验证） |
| 今天这次 28.5.4 能不能带上 | 作为「**可用功能**」：**不能**。作为「**实验性、明确标注未验证的入口**」：维护者已决定带上（见 §4）。评估意见：UI + 节点列表可上，隧道必须在真机双端互通验证前保持实验标记 | 高 |
| 当前 relay 是否可用 | **本环境无法验证**（详见 §2.5）：本机处于 fake-IP 透明代理网络（所有域名解析到 198.18.x.x），裸 TCP 握手在发送后立即 EOF；用 DoH 换真实 IP 直连、以及官方 `hongshic` 1.0.0 内核直连，三个节点全部同样失败。这可能是代理/中间盒，也可能是 relay 侧故障或协议漂移，**不能据此断言 relay 坏了** | 中 |

**一句话**：协议（尤其 MIT 的 core21）足够简单，纯 Kotlin 重实现是可行的；真正卡住 28.5.4 的不是代码量，
而是「**端到端没验证过**」+「**官方协议未冻结、复用资产 license 未定**」。

---

## 1. 红石联机是什么

红石联机（Hongshi / Redstone Online2，`hongshi.site`）是一个**需在房主侧运行、访客零安装的 TCP 中继**：

```
房主手机/PC                          hongshi relay 节点                  访客
┌────────────────┐   控制连接(JSON)   ┌──────────────────┐   直连隧道端口   ┌──────────┐
│ 本地 MC 局域网  │◄──────────────────►│  分配公网端口     │◄────────────────►│ MC 直连   │
│ 25565          │   数据连接(裸 TCP)  │  <节点>:<port>    │                  │ 该地址    │
└────────────────┘◄──────────────────►└──────────────────┘                  └──────────┘
```

- **房主**：在游戏里「对局域网开放」，把本地端口注册给节点，拿到一个 `<节点域名>:<公网端口>`；
- **访客**：把该地址填进 Minecraft 的「直接连接」，**不装任何东西**；
- relay 只搬字节，不解析游戏协议；游戏流量在 relay 上是**明文 TCP**（线上模式 MC 自身有加密）；
- 节点都在中国大陆境内（官方要求，游戏流量不出境）。

Axolotl 的「联机」页里，红石的 capability 是 `can_host: true, can_join: false`，
其 `multiplayer.rs` 对 join 直接报错：`"RedStone guests connect directly with the public server address"`。
这和官方模型一致：**guest 不需要客户端**。

---

## 2. 协议（按步骤）

### 2.1 两代协议，不要混用

| | core21（Axolotl 当前用） | hongshi2 / Redstone Online2（官方当前） |
|---|---|---|
| 仓库 | [`hongshionline/hongshionline-core21`](https://github.com/hongshionline/hongshionline-core21) | [`hongshionline/hongshi2`](https://github.com/hongshionline/hongshi2) |
| 许可证 | **MIT**（Copyright 2022 Eric Zhang，bore fork） | **无 LICENSE 文件**；官方 API 页：license 未定、all rights reserved |
| 形态 | 库 + `hongshi` CLI；Axolotl 把库编译进自身二进制 | 两个二进制：`hongshic`（房主内核）+ `hongshis`（relay 服务端） |
| 控制端口 | **9768** | **8080**（JSON 事件，NUL 分隔） |
| 数据端口 | 复用控制端口 9768（每条访客连接新开一条 TCP） | **8000**（首行 `<uuid> <join_id>\n`，回 `200\n` 后变成裸管道） |
| 帧格式 | NUL 分隔 JSON（serde 外部标签，如 `{"Hello":34575}`、`"Heartbeat"`） | NUL 分隔 JSON 事件（`{"event":"create_tunnel","mode":"frp:tcp"}` 等） |
| 房主鉴权 | 首帧 `{"uuid":"<uuidv4>"}`；relay 拿 uuid 查 `https://sign.shithub.site/user/verify`（2s 超时，失败按 Normal 放行） | **无鉴权**，`create_tunnel` 即可 |
| 公网端口分配 | `{"Hello":<port>}`，端口范围由 relay 配（默认 1024–65535） | `{"state":200,"uuid":...,"port":...,"mode":...}`，端口范围默认 20000–60000 |
| 房主失败/关闭 | `{"Error":"..."}`（如 tunnel expired） | 控制连接断开即隧道结束；`delete_tunnel` 可主动删 |
| 限制 | Normal 640 KiB/s、单次 2h；Verify 1280 KiB/s、6h；心跳 500ms；未认领连接 10s 丢弃 | 每机 256 隧道、每隧道 10 人、带宽 0=不限、隧道空闲 600s、管道空闲 120s、配对 10s；每 IP 每分钟限流（list 120 / download 30 / server 10） |
| 加密 | **无**（hmac 鉴权代码存在但 hongshi CLI 没启用 secret） | **无**（relay 只搬字节） |

`cd.hongshi.site` 实测 **9768 / 8080 / 8000 三个端口都监听**（TCP connect 成功），说明节点同时保留了两代入口
（或前面挂了兼容层）。官方节点列表 API `GET https://hongshi.site/api/server/list` 当前返回：

```json
{"成都":"cd.hongshi.site","更多服务器已迁移至hongshi 2.1":"help.hongshi.site"}
```

—— 只有 `cd.hongshi.site` 一个真节点，另一条 `help.hongshi.site` 是迁移提示，**必须过滤**
（Axolotl 的 `parse_node_map` 就是这么做的）。

### 2.2 core21 房主流程（Axolotl / `hongshi.rs` 视角）

Axolotl 的 `packages/app-lib/src/api/hongshi.rs`（1248 行）本身**不实现协议**：

1. 常量 `CONTROL_PORT: u16 = 9768`、`NODE_ENDPOINT = https://hongshi.site/api/server/list`；
2. `run_embedded_kernel()` 是「内核模式」入口：启动器用 `std::env::current_exe()` + 参数
   `KERNEL_ARGUMENT("--axolotl-hongshi21-kernel") host control_port game_port` **重新 exec 自己**，
   `main.rs` 检测到该参数就把进程变成内核（[`apps/app/src/main.rs`](https://github.com/Axolotl-Launcher/Axolotl/blob/main/apps/app/src/main.rs)）；
3. 内核里调用 `hongshi_core21::client::Client::new("127.0.0.1", game_port, host, control_port, 0, uuid)`，
   成功后向 stdout 打 `{"endpoint": "<host>:<port>"}`，然后 `client.listen()`；
4. 启动器侧 `spawn_kernel()` 把当前 exe 当子进程拉起，解析 stdout 的 `endpoint`，
   20s 超时；节点探测 1.5s、缓存 60s、429 按 `Retry-After` 退避；
5. 内核是**编译进可执行文件**的（Cargo 依赖 `hongshi-core21 = { package = "hongshi", git = "...core21", rev = "9b07477d" }`），
   所以没有独立 `hongshic` 文件。

真正的 core21 协议实现（MIT，可直接对照）在
[`src/client.rs`](https://github.com/hongshionline/hongshionline-core21/blob/main/src/client.rs)（约 190 行）、
`src/shared.rs`（约 120 行）、`src/server.rs`（约 380 行）、`src/auth.rs`、`src/hongshi_auth.rs`、`src/limit.rs`。

**房主伪代码**：

```
uuid = random_uuid_v4()                     # 只是身份，不是账号
conn = TCP(node, 9768)
send(conn, {"uuid": uuid})                  # ConnHeader，NUL 结尾
send(conn, {"Hello": 0})                    # 0 = 请 relay 随机分配公网端口
reply = recv(conn)                          # {"Hello": <remote_port>}
public = node + ":" + remote_port
while tunnel_alive:
    msg = recv(conn)
    if msg == "Heartbeat":            continue          # relay 每 500ms 一条
    if msg is {"Error": text}:        break             # 隧道到期/被关
    if msg is {"Connection": join_id}:
        d = TCP(node, 9768)                              # 新开一条数据连接
        send(d, {"uuid": uuid})                          # 首包仍然要 uuid
        send(d, {"Accept": join_id})                     # 认领该访客
        l = TCP(127.0.0.1, game_port)                    # 本地 MC 局域网端口
        copy_both_ways(d, l)                             # 裸 TCP，双向转发，结束就都关
```

**访客流程**：不需要协议。直接在 MC「多人游戏 → 直接连接」输入 `<节点>:<remote_port>`。

**鉴权细节**（`server.rs` + `hongshi_auth.rs`）：relay 收到首包 uuid 后，若 `uuid.is_nil()` 直接报错；
否则 `GET https://sign.shithub.site/user/verify`，请求头 `X-Uuid`，2s 超时，非 200/失败一律 `AuthLevel::Normal`；
等级按 uuid 缓存。`auth.rs` 里那套 HMAC challenge 是上游 bore 留下的，**公共节点没启用**，
所以随机 uuid 就能建房，没有任何账号体系。

**两代协议共同的硬性规则**（hongshi2 的 `client.rs` 注释写得很清楚，core21 行为相同）：
- 本地游戏端口是**懒连接**：真实玩家第一个字节来了才连，允许内核先于游戏启动；
- 本地端口连不上时**丢弃已收字节，不缓冲重放**（重放会让 MC 报 `bad packet id`）；
- 转发中**失败不重传**，整条会话作废；
- 内核会丢弃 HTTP/TLS 扫描器探测（`GET `、`PRI * HTTP/2.0`、`0x16 0x03` 前缀），避免被扫描器打穿到游戏；
- 隧道端口**每次运行都会变**，不能缓存公网地址。

### 2.3 hongshi2 房主流程（官方当前内核）

```
conn = TCP(node, 8080)
send(conn, {"event":"create_tunnel","mode":"frp:tcp"})
resp = recv(conn)            # {"state":200,"uuid":"...","port":<port>,"mode":"frp:tcp"}
endpoint = node + ":" + resp.port
while true:
    msg = recv(conn)         # {"event":"heartbeat"} / {"event":"new_joiner","join_id":...,"address":...}
    if msg.event == "new_joiner":
        data = TCP(node, 8000)
        send(data, resp.uuid + " " + join_id + "\n")
        if recv_line(data) != "200": drop
        first = read_until_first_player_bytes()      # 30s 超时；命中 HTTP/TLS 前缀就丢弃
        local = TCP(127.0.0.1, game_port)            # 懒连接，失败就丢弃 first
        write(local, first)
        copy_both_ways(data, local)
```

hongshi.site 的 [API 文档页](https://hongshi.site/api.html) 明确面向启动器作者：
拉 `/api/server/list` 选节点 → 启动 `hongshic -t <节点> [-p <本地端口>]` → 从 stdout 拆 `endpoint=` →
把地址给访客；进程退出即房间结束，重新启动就有**新地址**，不支持 resume。
官方也明确写了：**「Do not reimplement the relay protocol」**——「内核到 relay 的线格式没冻结，
数据管道规则做错会产生看起来像游戏而不是网络的问题；跑内核、读输出，这个契约才是稳定的」。

### 2.4 两代协议怎么选（对 ZyNova）

- **core21（9768）**：MIT，代码可读可参照，协议简单稳定（bore 血统）；Axolotl 正在用；但属于 2.1 旧代，
  官方节点列表里用 `help.hongshi.site` 提示「更多服务器已迁移至 hongshi 2.1」——注意这里的 2.1 就是 core21 代，
  说明 **core21 是官方承认的 2.1 协议**，不是被遗弃的野协议。
- **hongshi2（8080/8000）**：官方主页/API/Android APK 当前的方案；特性更全（多玩家上限、限流、探测过滤），
  但**仓库无 license**，且官方明说协议未冻结。重实现它需要先解决授权问题。
- 现实建议：**先按 core21 落地**（法律与稳定性都最干净），把 8080/8000 作为后续兼容项；
  在拿到官方明确授权与冻结版本前，不要照抄 hongshi2 代码或分发其二进制。

### 2.5 实测：本环境无法验证 relay（重要，避免误判）

评估期间做了三组探测（本机 = Android 上的 Ubuntu proot，走设备网络）：

1. **DNS**：`hongshi.site`、`cd/nj/gz.hongshi.site`、`example.com`、`api.github.com`、`baidu.com`
   全部解析到 **198.18.0.0/15** —— 典型的 fake-IP 透明代理（Clash/Mihomo 类）。
2. **裸 TCP**：`cd.hongshi.site` 的 9768/8080/8000 均能 connect；
   发 core21 握手（`{"uuid":...}\0{"Hello":0}\0`）两次都 `ConnectionResetError`；
   发 hongshi2 `create_tunnel` 帧收到空响应后 EOF。
3. **绕开 DNS**：用 AliDNS DoH 拿真实 IP（`cd.hongshi.site=162.14.105.219`、
   `nj=1.13.18.5`、`gz=81.71.70.22`），直连同样「connect 成功 → 发帧 → 立即 EOF」；
   下载官方 `hongshic-linux-arm64`（`-v` 报 `hongshi version 1.0.0`）分别对三个真实 IP 运行，
   全部报：

```
Error: Custom { kind: InvalidData, error: "control connection closed during create_tunnel" }
```

对照组：直连 `github.com:22` 真实 IP 可正常建连，说明本机不是「所有非 Web 端口都被拦」。

**结论**：本环境拿到的是「连上就 EOF」，既可能是 relay 侧故障/迁移/限流，也可能是中间盒。
**不能据此说 relay 不可用**；但也**没有任何一次成功拿到 endpoint**。
`/api/server/list`（HTTPS）本身是正常的，节点列表 UI 可以工作。
要下最终结论，必须在**不走该代理的真实网络**（PC 宽带或另一台手机）上跑一次官方 `hongshic`，
或直接向 hongshi 维护者确认当前在服的协议版本。

---

## 3. 可直接复用的资产盘点

### 3.1 hongshi.site 官方

| 资产 | 现状 | 能否进 ZyNova |
|---|---|---|
| `hongshi-android-arm64.apk`（WebUI shell，1,600,232 B） | 含 `lib/arm64-v8a/libhongshic.so`（680,424 B，PIE，`PT_INTERP=/system/bin/linker64`）与 `libhongshi_android.so`（1,538,696 B，JNI shell） | **不能**：无 license；且体积/架构只 arm64 |
| `client?platform=android&arch=arm64` | **404**（官方没有独立 Android 内核下载） | — |
| `hongshic-linux-arm64`（770,032 B） | 可下载，`hongshi version 1.0.0`，动态链接 Linux 二进制 | 只能在 Linux 用，Android 不适用 |
| WebUI shell（Win/Linux APK） | 官方图形壳，带节点选择/延迟/日志 | 桌面端方案，与 launcher 集成方式不同 |

APK 内 `libhongshic.so` 的 strings 与 `hongshi2` 完全对得上
（`create_tunnel rejected`、`new_joiner`、`heartbeat`、`--control-port ... (default: 8080)`、`--data-port ... (default: 8000)`、
`hongshi version 1.0.0`），说明**它就是 hongshi2 内核的 Android 构建**。

官方仓库 [`hongshionline/HongshiAndroid`](https://github.com/hongshionline/HongshiAndroid) 是 Android 端的官方参考实现（无 license）：
- Kotlin：`MainActivity`（WebView）、`ShellService`（前台服务 + wake lock）、`ShellBridge`（JNI）、`AndroidHttp`；
- Rust：JNI shim + shell（`cargo` 编 `aarch64-linux-android`）；
- 内核 `hongshic` 作为**独立子进程**从 `applicationInfo.nativeLibraryDir` 执行，stdout 解析 `endpoint=`；
- 关键技巧：`packaging { jniLibs { useLegacyPackaging = true } }` 强制安装器把 `lib*.so` 解压到
  `nativeLibraryDir`（Android 10+ W^X，`filesDir` 不可执行）；
- 已在 x86_64 模拟器上跑通端到端（真实 relay + 玩家连入），**arm64 未真机验证**（作者在 README 里写得很诚实）。

### 3.2 协议源码

| 仓库 | 许可证 | 说明 |
|---|---|---|
| [`hongshionline/hongshionline-core21`](https://github.com/hongshionline/hongshionline-core21) | **MIT** | 2.1 代；`hongshi` crate v0.6.0，bore fork；房主客户端 400 行内；Axolotl 固定 rev `9b07477d`（2026-11-15） |
| [`hongshionline/hongshi2`](https://github.com/hongshionline/hongshi2) | **无** | 现官方内核/relay；有 `src/client.rs`（10 KB）、`src/server.rs`（27 KB）、`src/shared.rs`；协议文档 `doc/EXCHANGE.md` 未公开 |
| [`hongshionline/HongshiAndroid`](https://github.com/hongshionline/HongshiAndroid) | **无** | Android 官方宿主参考（JNI + 子进程内核），不是可复用库 |
| `hongshionline/hongshi-webui` / `hongshi-server` / `hongshi-loader` | 无 | WebUI shell / relay 主服务 / 无关（NeoFabric loader） |

### 3.3 `redstonenode-cli` 是什么

npm 包 `redstonenode-cli`（latest **2.4.5**，MIT，作者 **GopikChenth**，仓库
`github.com/GopikChenth/RedStoneNode-CLI`）是**第三方 Minecraft 开服 CLI**：
在 Windows/Linux/Android Termux 上装 Vanilla/Paper/Fabric/Forge 服务端，
「联机」功能走 **playit.gg**（Windows/Linux）或 **bore**（Linux/Android），
README 里明确列了「Android/Termux 推荐 Bore」。
**它和 hongshi.site 的红石 relay 没有关系**，名字相近但不是同一家；
不能当红石客户端用，也没有 arm64 hongshi 二进制。

### 3.4 Axolotl 的方式为什么不能照搬到 Android

- Axolotl 是桌面 Tauri 应用：把 `hongshi-core21` 编进主二进制，再 `exec(current_exe, KERNEL_ARGUMENT...)`；
- Android 上主进程是 `app_process64`（`/system/bin/app_process64`），**不能重新 exec 自己**；
- 官方 Android 方案换成「独立内核二进制 + `nativeLibraryDir` 执行」：
  Rust 编 `libhongshic.so`（其实是可执行 PIE）、塞进 `jniLibs`、`useLegacyPackaging` 解压、
  `ProcessBuilder(nativeLibraryDir/libhongshic.so, "-t", node, "-p", port)`，stdout 拿 `endpoint=`；
- ZyNova 已有同型先例：**`libfrpc.so`** 放在 `modules/ZalithLauncher/src/main/jniLibs/<abi>/`，
  `FrpManager` 在 `PathManager.DIR_NATIVE_LIB` 找到后 `ProcessBuilder` 启动，前台服务 `FrpService` 保活。
  因此「官方内核二进制方案」在工程上是通的，**卡的是 license 与 arm64/多 ABI**。

### 3.5 三条路线对比

| 路线 | 工作量 | 风险 | 适用 |
|---|---|---|---|
| A. 纯 Kotlin 重实现 core21 协议 | 核心 ~500–700 行 + UI ~450 行；无 native/ABI 限制 | 协议可能漂移；需要真机验证；core21 是 MIT 可参考 | **推荐的最小方案**（本次已实现） |
| B. 用官方 hongshi2 内核（APK 提取 / 自行 NDK 编译） | 内核 680 KB/ABI + jniLibs + 子进程 + 日志解析；CI 要 Rust/NDK | **license 未定**；官方明确「先问再用」；多 ABI 缺内核；GPL 项目带闭源二进制有合规争议 | 仅在拿到书面授权后 |
| C. 引导用户装官方 hongshi APK，ZyNova 只显示地址输入 | 0 | 体验割裂（不符合 ZyNova「少一步」原则），但零风险 | 临时兜底 |

---

## 4. 28.5.4 今天能不能带上

### 4.1 评估时的事实

- 28.5.4 是**预发行 / 热修**版本，发版链路已在进行（一轮构建 ≈ 19 分钟，见 `AGENTS.md`）；
- 红石联机是**新功能**（不是修 Bug），按仓库「成规模改动先开分支」的规矩，本应先分支验证；
- 当时点：协议源码确认了，但**没有一次成功建立隧道**（§2.5），也没有真机双端互通；
- 官方复用资产 license 未定。

### 4.2 结论

**作为「可用功能」：不能带。** 原因三条：
1. 端到端不可验证（本环境连不上 relay，官方 1.0.0 内核同样失败）；
2. 复用官方内核/APK 的 license 未定，GPL-3.0 仓库不能直接分发；
3. 今天窗口内只够写代码 + 过一轮云端编译，不够「真机双端联机」验证。

**作为「实验性、明确标注未验证的入口」：可以带，且已在 28.5.4 落地**（维护者决定）。
此时最低要求：
- UI 明示「实验性 / 待真机验证」，不得写「已验证可用」；
- 失败时给可读原因（节点不可达 / 握手被关 / 端口非法），不能白屏；
- 节点列表 + 复制地址这类**不依赖 relay 是否在服**的功能是安全的；
- 隧道建不起来时**不能影响陶瓦 / PCL / 樱花**三条已有路径（本次实现是独立单例，互不影响）。

### 4.3 今天实际交付的范围（本任务 task-9）

实现是纯 Kotlin，**不引入任何新二进制/依赖**，工作区文件（未 git）：

| 文件 | 行数 | 职责 |
|---|---|---|
| `game/link/hongshi/HongshiProtocol.kt` | 215 | NUL 分隔 JSON 帧读写、UUID 首包/Hello/Accept 编码、Hello/Heartbeat/Connection/Error/Challenge 解析、host:port 校验、TCP 建连 |
| `game/link/hongshi/HongshiNodes.kt` | 148 | `GET https://hongshi.site/api/server/list`、过滤 `help.hongshi.site`、并发探测 9768 延迟、60s 内存缓存 |
| `game/link/hongshi/HongshiTunnel.kt` | 329 | 进程级单例；控制连接握手 → 公网地址 → Heartbeat 循环 → `Connection(id)` 另开数据连接 + `Accept` → 本地端口双向泵；停止/取消/错误态；不自动重连 |
| `ui/screens/content/multiplayer/HongshiLinkSection.kt` | 457 | 节点单选 + 延迟/可达 + 刷新；房主端口输入/建停/地址复制；访客地址校验 + 复制；状态/错误；实验性与明文提示；全部协程、不阻塞 UI |
| `src/test/.../HongshiProtocolTest.kt` | 132 | 帧编解码、消息解析、`host:port` 校验、节点列表过滤（纯 JVM，不联网） |
| 两个 `strings.xml` | 31 键 ×2 | `hs_` 前缀，中英成对，只加在 `<!-- HONGSHI_LINK_STRINGS -->` 标记处 |

协议实现依据 core21；KDoc 全部标注「实验性 / 待真机验证」。
**未编译验证**（本机无 Android SDK），需走 `Code Check` 工作流；Compose/Gson/coroutines API 已人工自审。

---

## 5. 如果 28.5.4 不能带（或带成实验性后）：28.6.0 最小落地计划

### 阶段 0：先把「能不能用」钉死（0.5–1 天，阻塞项）

1. 在**正常网络**（PC 宽带 / 另一台手机，不走 fake-IP 代理）跑官方 `hongshic -t cd.hongshi.site -p 25565`，
   确认能否拿到 `endpoint=...`，并让第二个客户端连进去；
2. 同时用官方 APK（`hongshi-android-arm64.apk`）在 Android 真机重复一次；
3. 若官方内核都失败 → 先联系 hongshi 维护者（hongshi.site / GitHub），确认：
   当前在服协议版本、是否开放 launcher 集成、license 与 Android 独立内核下载的可能性；
4. 结论落到本文件：可用 / 需要 8080 新协议 / 服务暂不可用。

### 阶段 1：协议对齐（1–2 天）

- 若 core21 仍可用：保持现有实现，用阶段 0 的真实抓包/日志核对帧（尤其 `<uuid>` 与 `Hello` 的 NUL 结尾）；
- 若只有 hongshi2 可用：**在拿到授权前不照抄代码**；按官方公开的「行为契约」重写协议层
  （`create_tunnel` → `new_joiner` → 8000 首行 + `200` → 懒连接 + 扫描器过滤），并明确标注来源与许可；
- 补边界：隧道到期（relay 主动关）、节点列表 429、端口变化、进程被杀、多实例只允许一个。

### 阶段 2：真机双端联调（1 天，不可省）

- 手机 A 开 MC「对局域网开放」（记录端口），ZyNova 建房 → 地址；
- 手机 B（另一网络，4G/5G）在 MC 直连该地址进入；
- 覆盖：端口填错、节点不可达、relay 关隧道、游戏未开时建房（懒连接应允许）、访客加入后房主切后台；
- 通过标准：B 能进 A 的世界并正常走动/挖方块 ≥ 5 分钟。

### 阶段 3：产品化（0.5–1 天）

- 文案：实验性 → 验证通过后去掉；补中英文文档 `docs/zh/frp.md` 旁新增联机说明；
- Release 说明不写「可用」，只写「实验性」直到阶段 2 通过；
- 可选：AI 工具（`hongshi_status` / `hongshi_start`），与 `frp_*` 同型；
- `meta/THIRD_PARTY_NOTICES.md`：若用了 MIT core21 的协议实现，加 Eric Zhang/bore 的 MIT 声明（两处副本同步）。

### 阶段 4：发版

- 分支验证 → Code Check 编译 + 单测（round 1）→ 真机（round 2）→ 合并；
- 版本号只改 `modules/ZalithLauncher/gradle.properties`；
- 发布后观察崩溃日志里 `HongshiTunnel` 标签。

---

## 6. 关键证据与出处

| 证据 | 出处 |
|---|---|
| Axolotl 红石集成 | <https://github.com/Axolotl-Launcher/Axolotl/blob/main/packages/app-lib/src/api/hongshi.rs>（1248 行） |
| Axolotl 联机 provider | <https://github.com/Axolotl-Launcher/Axolotl/blob/main/packages/app-lib/src/api/multiplayer.rs>（325 行） |
| 内核模式入口 | <https://github.com/Axolotl-Launcher/Axolotl/blob/main/apps/app/src/main.rs>（`KERNEL_ARGUMENT`） |
| core21 协议源码（MIT） | <https://github.com/hongshionline/hongshionline-core21>（`src/client.rs`、`shared.rs`、`server.rs`、`auth.rs`、`hongshi_auth.rs`、`limit.rs`）；Cargo `hongshi` v0.6.0；Axolotl 固定 rev `9b07477d3baa8946a0d92e9798308e72173bb59c`（2026-11-15） |
| hongshi2 内核/relay | <https://github.com/hongshionline/hongshi2>（`src/client.rs` 10,145 B、`src/server.rs` 27,032 B、`src/shared.rs` 8,751 B、`bin/hongshic.rs`、`bin/hongshis.rs`） |
| 官方 API 文档（面向启动器） | <https://hongshi.site/api.html>：下载端点、`endpoint=` 解析、退出码、节点列表、限流、**「Do not reimplement」**、**license 未定** |
| 官方下载页 | <https://hongshi.site/download.html>：Windows/Linux/macOS 内核 + `hongshi-android-arm64.apk` |
| 官方 Android 宿主参考 | <https://github.com/hongshionline/HongshiAndroid>（JNI shell + 子进程内核 + `useLegacyPackaging`，README 含真机/模拟器验证范围） |
| 节点列表 API | `GET https://hongshi.site/api/server/list` → `{"成都":"cd.hongshi.site","更多服务器已迁移至hongshi 2.1":"help.hongshi.site"}`（2026-12-11） |
| 端口探测 | `cd.hongshi.site` 9768/8080/8000 TCP connect 成功；本机域名解析全为 198.18.x.x（fake-IP） |
| 官方内核实测 | `hongshic-linux-arm64`（770,032 B，`-v` → `hongshi version 1.0.0`）；对 `cd.hongshi.site`、`nj.hongshi.site`、`gz.hongshi.site` 及真实 IP 全部 `control connection closed during create_tunnel` |
| 官方 Android APK | `hongshi-android-arm64.apk`（1,600,232 B）：`lib/arm64-v8a/libhongshic.so` 680,424 B（`PT_INTERP=/system/bin/linker64`）、`libhongshi_android.so` 1,538,696 B；内核 strings 与 hongshi2 一致 |
| npm `redstonenode-cli` | <https://www.npmjs.com/package/redstonenode-cli>（2.4.5，MIT，GopikChenth）；README 明示隧道为 playit.gg / bore |

---

## 7. 风险与未决问题

| # | 风险 | 影响 | 处理 |
|---|---|---|---|
| R1 | 本环境无法验证 relay（fake-IP 代理；官方内核也失败） | 不知道功能是否上线即可用 | 阶段 0 换网络 + 真机 + 联系维护者 |
| R2 | 协议未冻结（官方明说），core21 是旧代 | 实现可能一夜失效 | 协议层隔离（已按 `HongshiProtocol` 单独文件）；失败给可读错误、不崩溃 |
| R3 | 官方资产 license 未定（hongshi2/HongshiAndroid 无 LICENSE） | 不能分发内核/APK；重实现也需注意「照抄」风险 | 只按 MIT core21 + 公开行为契约实现；不复制 hongshi2 代码；集成前书面确认 |
| R4 | 明文 TCP 中继 | 隐私/安全误解 | UI 已写「明文中转、勿传隐私」；文档同 |
| R5 | 单节点（cd.hongshi.site） | 节点挂了就全挂 | 节点列表实时拉取、不可达置灰；不硬编码 |
| R6 | 访客侧零安装但需要手填地址 | 体验弱于陶瓦（房间码） | 文案引导 + 一键复制；不做多余步骤 |
| R7 | 本实现未编译、未真机 | 可能编译错/行为错 | 必须过 Code Check；真机验证前保持实验标记 |
| R8 | `strings.xml` 与 PCL 联机任务共享文件 | 合并冲突/键重复 | 只写标记处；合并前检查键冲突与 XML |

---

## 8. 给后续维护者的最短行动清单

1. **换网络**跑一次官方 `hongshic`，确认 relay 是否在服（10 分钟）；
2. 若在服：用 ZyNova 真机建房 + 第二台设备直连，验证本次实现（1 小时）；
3. 若不在服：联系 hongshi 维护者，或把红石入口标记「暂不可用」并保留 UI/节点列表；
4. 任何情况下：**不要把「红石联机」写成已验证可用**，直到第 2 步通过。
