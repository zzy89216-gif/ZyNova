# PCL-CE 联机移植可行性研究（含 Android 落地与 28.6.0 方案）

> 已归档入仓（`meta/research/`）：2026-12-11 前后研究快照，参考用，非现行规则；与现行口径冲突时以 AGENTS.md / 交接为准。

- 研究时间：2026-12-11
- 工作目录：`/root/workspace`（**本文只写到 research 目录，未修改 ZyNova 仓库、未 git add/commit/push**）
- 参考对象：
  - PCL-CE 仓库 `PCL-Community/PCL-CE` 分支 `dev`，本地浅克隆 HEAD `b943b54`（2026-12-11 18:05 +08:00），协议 Apache-2.0
  - 陶瓦 Terracotta `burningtnt/Terracotta`，重点核对 ZyNova 实际随包的 `050b551`（2026-03-07 合入）及当前 `main`
  - Scaffolding 协议规范 `Scaffolding-MC/Scaffolding-MC`（MIT），同时见 Terracotta 文档 `internal-protocol.md`
  - EasyTier `EasyTier/EasyTier` v2.7.1（nightly）release 资产
  - ZyNova `main` 工作区（含未提交改动）

---

## 0. 结论摘要

> **状态更新（2026-12-11 18:45，写作时）**：28.5.4 正在收尾（预发行版口径）：工作区版本号已 bump 到
> `285004 / 28.5.4`，`AGENTS.md` / README / 多篇 docs 正在按 28.5.4 预发行版同步；GitHub 上还没有 `v28.5.4` tag。
> 这批 28.5.4 改动里**没有** PCL-CE 联机。下文 §5 的"不能带"结论与该状态一致：PCL-CE 排除在 28.5.4 之外。

### 0.1 今天这次 28.5.4 能不能带上 PCL-CE 联机：**不能（否）**

不是"代码写不完"这一条，而是下面三条同时成立：

1. **28.5.4 已经在收尾、范围已经锁定**：版本号已 bump 到 `285004 / 28.5.4`，AGENTS 已按"预发行 / 测试版"口径修改，
   待发内容是一批较大的 UI/行为改动（游戏内联机页、游戏菜单、启动器顶栏、主页、manifest 等），
   联机新功能不在其中。按仓库规则（AGENTS「成规模的改动先开分支、验证后再合并」），
   PCL-CE 联机不可能作为当天发版的增量再塞进去。
2. **跨客户端互通今天无法完成实测闭环**：PCL-CE dev 侧本身有两个会阻断 Scaffolding 互通的缺陷（见 §1.7）：
   发起端的房间码生成器约 6/7 生成的码不满足 `%7` 校验；接收端的加入前校验 `LobbyInfoProvider.ParseCode`
   只认旧格式，Scaffolding 码会被判非法。想"互通"必须先修/打补丁 PCL-CE 再测，一天内做不完。
3. **真正要的"内核"并不需要搬**（见 0.2），但"把它变成一个新联机模式"是产品级改动：
   模式入口、文案（10 个语言）、节点来源、通知/VPN 流程回归、真机双端测试、文档（zh/en+索引）、CHANGELOG、版本号——
   这些加在今天这批大改之上，风险高于收益。

**建议**：28.5.4 按预发行版发已完成的改动；PCL-CE 联机/红石联机单独立项，目标 28.6.0（方案见 §4）。

### 0.2 关键发现：ZyNova 现有「陶瓦联机」就是 EasyTier + Scaffolding，PCL-CE 3.0 是同一协议

- ZyNova 随包的 `modules/Terracotta/src/main/jniLibs/*/libterracotta.so` 是 Terracotta `050b551` 的构建，
  元数据字符串为 `Terracotta 050b551, EasyTier v2.5.0-terracotta.2`。该版本**已经把 EasyTier 内核嵌进 .so**
  （Rust 侧的 EasyTier 作为库链接，不需要另带 `easytier-core` 二进制）。
- `050b551` 的代码里房间类型**只剩 `Scaffolding` 一种**（上游 PR #118 "移除对 TerracottaLegacy 和 PCL2CE 房间格式的支持" 已在其中），
  房间码就是 `U/XXXX-XXXX-XXXX-XXXX`，网络名为 `scaffolding-mc-XXXX-XXXX`，密钥为 `SSSS-SSSS`，
  联机中心 hostname 前缀 `scaffolding-mc-server-`——与 Scaffolding-MC 规范、与 PCL-CE dev 的 Scaffolding 实现完全同构。
- **房间码算法对拍通过**：本报告用 Python 分别实现 Terracotta `from_value()` 与 PCL-CE `LobbyCodeGenerator.TryParse()`
  （两者都是 34 进制、小端、`%7==0`），200 个随机合法码往返比对：**0 不一致**，且 network-name / secret 逐字节相同。
  规范示例 `U/YNZE-U61D-2206-HXRG` → `scaffolding-mc-YNZE-U61D` / `2206-HXRG` 也验证一致。
- ZyNova 的 Kotlin 侧也已经是这个形状：`RoomCode.normalizeInput()` 会把 16 位 payload 格式化成
  `U/XXXX-XXXX-XXXX-XXXX`；`GuestWaitingDialog` 已按 `TerracottaAndroidAPI.parseRoomCode()` 的返回展示
  "旧版本陶瓦 / 旧版本 PCL CE / Scaffolding" 三种类型；`docs/zh/terracotta.md:60` 甚至已经写明
  "支持与 FCL、HMCL、PCL CE（陶瓦）等 Scaffolding 客户端互通"。

> 因此：**"把 PCL-CE 联机移植到 ZyNova" 实际上不是移植任务，而是"把已经存在的 Scaffolding 能力产品化"**。
> 需要新增的只有：一个明确的入口/文案、PCL-CE 侧公共节点列表来源、以及真机互测与文档。**不需要新的 EasyTier 二进制。**

### 0.3 最小 28.6.0 范围（概要）

复用现有 `libterracotta.so` 内核，零新二进制：

1. `MultiplayerMode` 增加第三个模式（暂名 `PCL_CE` / `SCAFFOLDING`），联机页与游戏内联机页都能选；
2. 新内容直接复用 `TerracottaMenuSection` / `TerracottaViewModel`（同一份状态源），只换文案和房间码提示；
3. `TerracottaNodeList` 增加 PCL-CE 公共节点来源（`https://uptime.easytier.cn/api/nodes?...`）或"节点来源选择"；
4. 真机互测（ZyNova host ↔ PCL-CE 修补版 guest、ZyNova guest ↔ PCL-CE host，外加 HMCL/FCL 交叉验证）；
5. 文档 zh/en、i18n、CHANGELOG、AGENTS/HANDOFF、版本号 `28.6.0 / 286000`。

完整方案、字段清单、风险与替代路线见 §4。

---

## 1. PCL-CE 联机的完整数据流（源码级）

### 1.1 房间码 `U/NNNN-NNNN-SSSS-SSSS` → EasyTier network-name / secret

PCL-CE 的 Scaffolding 邀请码由 `PCL.Core/Link/Scaffolding/LobbyCodeGenerator.cs` 生成：

```csharp
private const string Chars = "0123456789ABCDEFGHJKLMNPQRSTUVWXYZ"; // 34 进制，去 I/O
private const int DataLength = 16;  // NNNN NNNN SSSS SSSS
// TryParse：长度 21、前缀 "U/"、连字符位于 payload 下标 4/9/14
// 逐位映射成 0..33 后按小端序求值得 value，要求 value % 7 == 0
var networkNamePayload = payloadSpan[..9];    // "NNNN-NNNN"
var networkSecretPayload = payloadSpan[10..]; // "SSSS-SSSS"
roomInfo = new LobbyInfo(
    string.Concat(FullCodePrefix, payloadSpan).ToUpperInvariant(),
    string.Concat("scaffolding-mc-", networkNamePayload),
    networkSecretPayload.ToString());
```

即：

| 房间码 | EasyTier network-name | EasyTier network-secret |
|---|---|---|
| `U/YNZE-U61D-2206-HXRG` | `scaffolding-mc-YNZE-U61D` | `2206-HXRG` |
| `U/BUN7-WCSB-DM38-WQ2K` | `scaffolding-mc-BUN7-WCSB` | `DM38-WQ2K` |

规范原文（`Scaffolding-MC/README.md`）：

> 联机中心应在 Minecraft 服务器启动后，通过密码学安全的随机数生成器，创建符合 `U/NNNN-NNNN-SSSS-SSSS` 形式的联机房间码……
> EasyTier 网络名称应为 `scaffolding-mc-NNNN-NNNN`，网络密钥应为 `SSSS-SSSS`。

> ⚠️ **注意 PCL-CE dev 的生成器有 bug**（详见 §1.7）：`Generate()` 用
> `validValue = randomValue - (valueInRange % 7)`，而正确做法是 `valueInRange - valueInRange % 7`。
> 本报告实测 200 次样本中 171 次生成的码不满足自己的 `%7` 校验。

### 1.2 EasyTier 启动参数（PCL-CE dev，`Scaffolding/EasyTier/EasyTierEntity.cs`）

核心参数（`_BuildProcessAsync`）：

```
--no-tun --multi-thread --enable-kcp-proxy --enable-quic-proxy
--encryption-algorithm aes-gcm --compression zstd
--default-protocol <ProtocolPreference>
--network-name `<scaffolding-mc-NNNN-NNNN>`
--network-secret `<SSSS-SSSS>`
--machine-id <LauncherId>  --rpc-portal <随机本地端口>
--private-mode true  --p2p-only
[-p <relay url> ...]                       # RelayList.Url + 内置 fallback
[-i 10.114.51.41]                          # 仅房主：固定虚拟 IP
[--hostname scaffolding-mc-server-<scfPort>] # 仅房主：联机中心发现锚点
[--tcp-whitelist <scfPort> --udp-whitelist <scfPort>
 --tcp-whitelist <mcPort> --udp-whitelist <mcPort>]
[-l tcp://0.0.0.0:0 -l udp://0.0.0.0:0]
# 房客：--dhcp / --hostname <uuid> / whitelist 0 / 之后用 CLI 添加 port-forward
```

房主/房客差异汇总：

| | 房主（host） | 房客（guest） |
|---|---|---|
| EasyTier 角色 | `-i 10.114.51.41` 固定 IP，hostname `scaffolding-mc-server-{scfPort}` | `--dhcp` 自动分配，hostname 为随机 UUID |
| 白名单 | Scaffolding 端口 + MC 端口（TCP/UDP） | `0`（不开放入站） |
| 端口转发 | 不需要 | `port-forward add tcp/udp 127.0.0.1:<本地端口> <联机中心虚拟IP>:<scfPort>`，拿到 MC 端口后再转发 `<IP>:<mcPort>` |
| 作用 | 本地跑 Scaffolding TCP Server（`ScaffoldingServer`，绑定 127.0.0.1:<scfPort>） | 通过 ET 端口转发访问联机中心，再本地 TCP 转发 + 局域网广播 MOTD |

> 旧实现 `PCL.Core/Link/EasyTier/ETController.cs`（LobbyType.PCLCE / Terracotta 旧通道）另外使用
> `PCLCELobby<8位>` / `PCLCEETLOBBY2025<2位>` 前缀与 `terracotta-mc-` 前缀；那是 PCL-CE 2.x 的旧大厅，
> 与 Scaffolding 不是同一套，**不在本报告互通范围内**。

### 1.3 公共 relay 列表来源

PCL-CE 的 relay 有两个来源：

1. **联机大厅公告**（PCL.Launcher `PageToolsGameLinkViewModel.FetchAnnouncementAsync`）：
   - 从构建期秘密 `Secrets.LinkServers`（仓库中不存在该文件，属发布时注入）依次尝试
     `{server}/api/link/v2/cache.ini` 与 `{server}/api/link/v2/announce.json`；
   - `ParseRelays()` 读取 `root["relays"]`，每项 `{name,url,type}`，`type=="official"` → `Selfhosted`，否则 `Community`；
   - 同时拿到 `available / allowCustomName / requireLogin / requireRealname / version`（大厅可用性、是否要 Naid 登录）。
2. **内置 fallback + 公共节点 API**（`Scaffolding/EasyTier/EasyTierEntity.cs`）：

```csharp
private readonly string[] _fallbackNodeLinks = [
    "tcp://public.easytier.top:11010",
    "tcp://public2.easytier.cn:54321",
    "https://etnode.zkitefly.eu.org/node1",
    "https://etnode.zkitefly.eu.org/node2",
    "https://etnode.zkitefly.eu.org/-node1",
    "https://etnode.zkitefly.eu.org/-node2"
];
// _GetPublicNodeAsync(): GET https://uptime.easytier.cn/api/nodes?page=1&per_page=50&is_active=true
//   PublicNodeDto { success, data.items[{address, allow_relay, is_active}] }
//   过滤 is_active && allow_relay 后与 fallback union
```

> 现状细节：`_BuildProcessAsync()` 实际只用 `ETRelay.RelayList.Select(x => x.Url).Concat(_fallbackNodeLinks)`；
> `_GetPublicNodeAsync()`/`_GetEtRelayListAsync()` 在 dev 里是**未被调用**的辅助方法（重构残留）。
> 也就是说当前 PCL-CE 联机实际拔的是：公告下发的 relay + 上面 6 个 fallback。
> 另有遥测 `POST https://pcl2ce.pysio.online/post`（Tag=Link，含启动器 ID/NAID/服务器列表），
> 以及 `IsLobbyAvailable/RequiresLogin` 等由公告服务控制的开关；这些是 PCL-CE 自己的运营服务，**移植时不应照搬**。

ZyNova 现有对应实现（`terracotta/TerracottaNodeList.kt:40`）：

```kotlin
private const val NODE_LIST_URL = "https://terracotta.glavo.site/nodes" // 陶瓦/HMCL 节点列表
// 10 分钟缓存；失败回退；设置里可填单个自定义节点
```

注意 `Terracotta 050b551` 的 `src/easytier/publics.rs` 还会在 Kotlin 传入的 extraNodes 后**追加 4 个内置节点**：
`public.easytier.top:11010`、`public2.easytier.cn:54321`、`etnode.zkitefly.eu.org/node1|node2`。

### 1.4 联机中心发现（EasyTier hostname 前缀 → 虚拟 IP）

PCL-CE `EasyTierEntity._GetPlayersAsync()`：

```csharp
var result = await EasyTierCli.RunAsync(
    $"--rpc-portal 127.0.0.1:{_rpcPort} -o json peer",
    TimeSpan.FromSeconds(5));
foreach (var p in jArray) {
    var info = p.Deserialize<ETPeerInfo>();   // hostname/ipv4/cost/lat_ms/loss_rate/nat_type/version
    if (info.Hostname.StartsWith("scaffolding-mc-server-", StringComparison.Ordinal)) {
        host = _ConvertPeerToPlayer(info);    // info.Ipv4 即联机中心虚拟 IP
        // 第二个匹配 hostname 的节点 → "Duplicated host" 异常
    } else players.Add(...);
}
```

联机中心 hostname 规范（Scaffolding 规范原文）：

> 其 Hostname 应当为：`scaffolding-mc-server-{port: uint16}`，port 必须 ≤65535 且 >1024。

拿到后：`int.TryParse(hostInfo.HostName[22..], out scfPort)`，再 `AddPortForwardAsync(hostInfo.Ip, scfPort)`。
`ETInfoProvider.cs`（旧通道）的逻辑相同，只是额外用 `Ipv4 == "10.144.144.1"` 判陶瓦房主、
过滤 `PublicServer*` 节点、解析 `cost`（p2p/relay/local）与 `lat_ms`/`loss_rate`/`nat_type`。

### 1.5 Scaffolding TCP 协议（PCL-CE dev 实现与规范一致）

帧格式（大端）：

```
请求： 1B 类型长度 | N B 类型(ASCII, 形如 c:server_port) | 4B 请求体长度 | 请求体
响应： 1B 状态      | 4B 响应体长度                                | 响应体
状态：0 = OK；[32,64) = 协议定义错误；255 = 未知错误（响应体为 UTF-8 错误文本）
```

标准协议（namespace `c`）：

| 请求类型 | 请求体 | 响应体 | 错误状态 |
|---|---|---|---|
| `c:ping` | 任意 <32B | 与请求体一致（echo） | — |
| `c:protocols` | 客户端支持的协议列表（`\0` 分隔） | 中心支持的协议列表 | — |
| `c:server_port` | 空 | 2B 大端 u16，Minecraft 端口 | 32 = 服务器未启动 |
| `c:player_ping` | JSON `{name, machine_id, vendor}`（协商到 `c:player_easytier_id` 时多一个 `easytier_id`），每 5s 一次 | 空 | 32 = 参数无效 |
| `c:player_profiles_list` | 空 | JSON `[{name, machine_id, vendor, kind: 'HOST'|'GUEST'}]` | — |

标准流程：加入 EasyTier 网络 → 发现联机中心 → **立刻发一次 `c:player_ping`** →（可选）`c:protocols` →
`c:server_port` → 每 5s `c:player_ping`。

PCL-CE 房客侧（`LobbyController.LaunchClientAsync`）：

```csharp
await scfEntity.Client.ConnectAsync();                       // TCP 到 127.0.0.1:<转发后的 scfPort>
var port = await scfEntity.Client.SendRequestAsync(new GetServerPortRequest());
foreach (profile in scfEntity.Client.PlayerList) if (profile.Kind == PlayerKind.HOST) hostname = profile.Name;
var localPort = await scfEntity.EasyTier.AddPortForwardAsync(scfEntity.HostInfo.Ip, port);
McForward = TcpForwardBuilder.BindLocal(tcpPortForForward).SetRemote(IPAddress.Loopback, localPort);
McBroadcast = new BroadcastLocal(MOTD, tcpPortForForward);   // 局域网广播，让 MC 列表里看到房间
```

### 1.6 端口转发到 127.0.0.1

PCL-CE 有两层：

1. **EasyTier 层**：`port-forward add tcp 127.0.0.1:<local> <联机中心IP>:<port>`（CLI 调 rpc-portal，共 4 条 tcp/udp × IPv4/IPv6）；
2. **本机层**：`TcpForwardBuilder` 把「用户可连的本地端口」转发到 `127.0.0.1:localPort`，
   `BroadcastLocal` 用 MOTD + 该端口做 `224.0.2.60` 局域网广播，使 MC「多人游戏」列表直接出现房间。

Terracotta 内核（ZyNova 现有）等价实现：房客 `AppState::GuestOk` 里起 `FakeServer(local_port, MOTD)`，
状态 JSON 输出 `"url": "127.0.0.1[:port]"`（`src/controller/api.rs`），由 UI 提示玩家在 MC 里连接。

### 1.7 PCL-CE dev 侧已确认的阻断性缺陷（实测/静态分析）

> 这两条是"今天无法完成互通验证"的直接原因，也说明**不能把 PCL-CE 当前实现当作移植蓝本**。

1. **房间码生成器（`LobbyCodeGenerator.Generate`）**
   ```csharp
   var valueInRange = randomValue % _EncodingMaxValue; // 34^16
   var remainder = valueInRange % 7;
   var validValue = randomValue - remainder;           // 错：应为 valueInRange - remainder
   ```
   由于 `34^16 % 7 == 1`，`validValue % 7` 一般不为 0。Python 对 200 次样本复算：
   **171/200 生成的码不满足 `TryParse` 的 `%7==0` 校验**（示例生成的码：`U/7G39-646V-HYRR-6VK1` 等）。
   后果：PCL-CE 房主产生的 Scaffolding 邀请码，自己/别人的 `TryParse` 都会大概率拒绝。
2. **加入前校验（`PageToolsGameLinkViewModel.JoinLobbyAsync` → `LobbyInfoProvider.ParseCode`）**
   `ParseCode` 只实现旧 PCL CE（base32 → `PCLCELobby` 前缀）与旧陶瓦（25 位）两种格式；
   对 `U/XXXX-XXXX-XXXX-XXXX`（Scaffolding）会走 base32 分支并因 `U/`、`-` 抛异常 → 返回 null → UI 直接判"无效邀请码"。
   即 **PCL-CE dev 目前无法加入 Scaffolding 房**（host 端已会建 Scaffolding 房，join 端还没接上）。

附带风险（第三方实现细节，非 PCL-CE 协议要求）：

- `PlayerPingHandler` 首次插入玩家时存的是未补 `kind` 的原始 profile（`Profile = profile` 而非 `guestProfile`），
  随后才在 update 分支补 `Kind = GUEST`。Terracotta 客机解析 `player_profiles_list` 时对非本机 profile
  **强制要求 `kind` 字段**（`src/controller/rooms/scaffolding/room.rs`），多房客场景存在一个心跳周期的失败窗口。
- 建议跨端测试时优先用"ZyNova host ↔ PCL-CE 修补版 guest"或反过来，**别用 PCL-CE 未修补版 host 直接测**。

### 1.8 ZyNova 现有内核 vs PCL-CE：互通判定

| 协议要素 | PCL-CE dev | ZyNova `libterracotta.so`（050b551） | 判定 |
|---|---|---|---|
| 房间码 | `U/XXXX-XXXX-XXXX-XXXX`，34 进制小端 `%7==0` | 同（`Room::from` 只认 Scaffolding，`lib.rs` `verifyRoomCode0` 只返回 3 或 -1） | ✅ 算法对拍 200/200 |
| network-name/secret | `scaffolding-mc-NNNN-NNNN` / `SSSS-SSSS` | 同（`from_value`） | ✅ 逐字节一致 |
| 联机中心 hostname | `scaffolding-mc-server-<port>` | 同（host 参数、guest 发现都用这个前缀） | ✅ |
| host 虚拟 IP | `10.114.51.41` | `10.144.144.1` | ⚠️ 不影响：双方都从 ET peer 列表读对方 `ipv4`，不写死 |
| c:ping | echo | echo | ✅（ZyNova guest 用 16B 指纹校验，PCL-CE host 会原样回显） |
| c:server_port | 2B 大端 | 2B 大端 | ✅ |
| c:player_ping | JSON name/machine_id/vendor | 同 | ✅ |
| c:player_profiles_list | JSON name/machine_id/vendor/kind | 同（HOST/GUEST） | ✅（注意 §1.7 的 kind 窗口） |
| 握手顺序 | 连接后立刻 player_ping | 先 c:ping 指纹，再 server_port，再 player_ping | ✅ 双方 handler 都无顺序依赖 |
| ET 版本 | 官方 EasyTier `2.6.4`（`CurrentEasyTierVer`） | 陶瓦 fork `v2.5.0-terracotta.2` | ⚠️ **需真机验证**（EasyTier 跨版本互通一般可用，PCL-CE 自己也只提示 version mismatch） |
| 加密 | `--encryption-algorithm aes-gcm` | 未显式设置（默认 aes-gcm）；无 `--disable-encryption` | ✅ 默认一致（EasyTier 文档：加密算法须与对端相同） |
| 传输 | `--p2p-only` + relay 列表 | `P2POnly` + 公共 relay | ✅ |
| TUN | `--no-tun` | `NoTun`（但 Android JNI 仍会走 VpnService 回调链路） | ⚠️ 行为差异，见 §2.3 |

---

## 2. Android 侧可行性（EasyTier 二进制 / JNI / 可执行文件）

### 2.1 官方发行物盘点（EasyTier v2.7.1，2026-11-16）

| 发行物 | 内容 | 能否在 Android 上直接跑 |
|---|---|---|
| `app-arm64-release.apk`（26.6MB） | `lib/arm64-v8a/libapp_lib.so` **25.1MB**（Tauri + Rust JNI 包），`assets/tauri.conf.json` | ❌ 没有可执行 core；只有 JNI 库 |
| `app-arm-release.apk` / `app-x86*/` | 同上，分别为对应 ABI 的单一 JNI .so | ❌ 同上 |
| `easytier-linux-aarch64-v2.7.1.zip` | `easytier-core` 5.65MB、`easytier-cli` 1.96MB、`easytier-web*` | ⚠️ **静态链接 EXEC**（无 `PT_INTERP`、无 dynamic section），不会因 bionic loader 缺失直接挂；但它是 Linux 目标（DNS 走 `/etc/resolv.conf`、TLS CA 走 `/etc/ssl`，均未为 Android 适配），**未验证、不可依赖** |
| `easytier-linux-armv7-v2.7.1.zip` | `easytier-core` 5.55MB（ELF32 ARM）、`easytier-cli` 1.87MB | ⚠️ 同上，且 armv7 没有官方 Android 构建 |
| `Easytier-Magisk-v2.7.1.zip`（16.8MB） | **`easytier-core` 5.92MB（ELF64 AArch64 EXEC，UPX 打包）+ `easytier-cli` 2.05MB**，`easytier_core.sh` 由 Magisk/root shell 启动，另有 `easytier-web` | ✅ 唯一官方 Android 可执行 core，**但仅 arm64、UPX、面向 root（Magisk）** |

结论：

- **"官方 release 的 easytier-linux-aarch64/armv7 二进制放进 jniLibs 用 ProcessBuilder 跑" 不能作为今天的可行答案**：
  - 静态 Linux 二进制即使能 exec，运行时依赖 Linux 用户态布局，DNS/TLS 等路径需要额外适配与验证；
  - 官方唯一 Android 专用可执行产物只有 Magisk 的 arm64 版本；
  - armv7/x86 没有官方 Android 可执行文件，要覆盖 ZyNova 现有 4 ABI 必须自行交叉编译。
- 若坚持二进制路线，正确做法是 **用 NDK 从 EasyTier 源码交叉编译** `aarch64-linux-android` / `armv7-linux-androideabi` / `x86_64-linux-android` / `i686-linux-android` 的 `easytier-core`（+ `easytier-cli`），
  再按 §2.3 的方式随包。这是"可做的工程"，但不是"今天能安全上"的改动。

### 2.2 社区项目怎么打包内核

| 项目 | 许可证 | 打包方式 | 说明 |
|---|---|---|---|
| `xihale/easytier-android` | MIT | `libeasytier_android_jni.so` 预编译（**仅 arm64**），放进 `app/src/main/jniLibs/arm64-v8a/`；CI 从 `jni-*` release 下载；README 要求随 APK 附 LGPL-3.0 §4a 声明 | Compose 原生 UI，JNI 调内核；无 CLI |
| `originalFactor/EasyTierCompose` | GPL-3.0 | `jniLibs/arm64-v8a/libeasytier_android_jni.so`（17.7MB）+ `x86_64`（20.2MB）；`cpp/root_tun_jni.cpp`；支持 VpnService / Root / No TUN 三种模式 | 目前最完整的 Android EasyTier 客户端 |
| 上游 EasyTier 自身 | LGPL-3.0 | `easytier-contrib/easytier-android-jni`：Android JNI 工程，暴露 **JSON RPC**（`call_json_rpc(service, method, domain, payload_json)`），APK/AAOS 用 | 想"在 Kotlin 里查 peer"最省事的上游方案之一 |

**共性**：社区都是 **JNI .so**（17–20MB/ABI），没有用"可执行 core + ProcessBuilder"的；原因是 JNI 可直接回调 VpnService、
拿到结构化 JSON RPC，且不需要自己管理子进程。可执行文件只有官方 Magisk 模块在用（root 场景）。

### 2.3 ZyNova 的 `libfrpc.so` 先例：可执行文件放 jniLibs 是可行的（但有坑）

现状（`modules/ZalithLauncher/.../frp/FrpManager.kt`）：

```kotlin
private const val FRPC_LIB_NAME = "libfrpc.so"
val binary = File(PathManager.DIR_NATIVE_LIB, FRPC_LIB_NAME)   // applicationInfo.nativeLibraryDir
val builder = ProcessBuilder(binary.absolutePath, "-f", "$accessToken:${tunnel.id}")
builder.redirectErrorStream(true)
builder.start()
```

`modules/ZalithLauncher/build.gradle.kts:117-127`：

```kotlin
packaging {
    jniLibs {
        useLegacyPackaging = true          // 关键：API 23+ 默认不提取，nativeLibraryDir 不可执行
        keepDebugSymbols += listOf("**/libfrpc.so")
        // libfrpc.so 是樱花 frpc 的可执行文件（Go + UPX），不是真正的共享库；
        // 必须阻止 AGP 用 llvm-strip 处理它，否则会破坏 UPX 头部导致无法启动。
    }
}
```

把 `easytier-core` 按同样方式放进去（命名成 `libeasytier-core.so` 以满足 APK 打包规则）是可以跑通的，需要：

1. 二进制的 **Android/bionic 目标**（NDK 交叉编译或 Magisk 模块提取），不能直接用 Linux 静态包；
2. `useLegacyPackaging = true`（现有配置已满足），执行路径用 `applicationInfo.nativeLibraryDir`；
   Android 10+ 的"应用主目录不可执行"限制对 nativeLibraryDir 不适用（`libfrpc.so` 已在生产验证）；
3. 若是 UPX 包（Magisk 模块），要像 `libfrpc.so` 一样加 `keepDebugSymbols`，防止 AGP strip 破坏 UPX 头；
4. 自己管理子进程生命周期 + 前台服务（`FrpService` 是现成模板）+ 退出/回收处理；
5. **`--no-tun` 模式下不需要 VpnService**（这是相对现有陶瓦内核路径的一个 UX 优势），
   但端口转发、`--rpc-portal` 的本地端口需要自己分配并做进程间通信（见 §3）。

> 体积代价：官方 Magisk core 5.9MB + cli 2.05MB（arm64）；若 4 ABI 全覆盖约 +32MB；
> 而现有 `libterracotta.so` 已经是 arm64 7.5MB / armv7 5.4MB / x86 8.7MB / x86_64 8.7MB（≈30.3MB）。
> **再带一套 EasyTier 二进制属于重复建设，APK 体积只会更大。**

### 2.4 三种"取核"方式对比

| 方式 | 来源 | armv7 | 体积 | 工期 | 许可 | 结论 |
|---|---|---|---|---|---|---|
| A. 复用现有 `libterracotta.so` | 已在仓库 | ✅ | 0 新增 | 最短（只做 UI/测试） | 陶瓦 AGPL-3.0（已在 THIRD_PARTY_NOTICES） | **推荐（28.6.0 主线）** |
| B. 官方 Linux 静态包 | EasyTier release zip | ✅（静态） | +7.6MB/ABI | 需先解决 DNS/TLS/系统适配 | LGPL-3.0 | ❌ 不建议 |
| C. Magisk 模块 core | `Easytier-Magisk-*.zip` | ❌ 仅 arm64 | +8MB（arm64） | 中（要处理 UPX/strip/进程） | LGPL-3.0 | ⚠️ 仅适合 arm64 先行验证，不适合正式发版 |
| D. NDK 自编 4 ABI | EasyTier 源码 | ✅ | +32MB | 长（CI/工具链/回归） | LGPL-3.0 | 仅在"完全自研客户端"路线下考虑 |
| E. 上游 JNI .so | `easytier-android-jni` | ❌ 仅 arm64 | +17–20MB/ABI | 中（JNI+JSON RPC） | LGPL-3.0 | 自研内核的备选 |

---

## 3. 联机中心发现与 RPC

### 3.1 `rpc-portal` 是什么

- EasyTier 的 `-r/--rpc-portal` 是**管理 RPC 门户**，官方文档：支持 `0`（随机端口）、`12345`（localhost:12345）、`addr:port`、`tcp://...` 等格式。
- 实现是 **EasyTier protobuf RPC over TCP**（`easytier-core/src/rpc/standalone.rs` 的 `StandAloneServer` / `StandAloneClient`；
  `easytier-cli` 用 `runtime_rpc_client("tcp://{rpc_portal}")` 连接），**不是 HTTP**。
- 可用的查询入口（PCL-CE 用的就是这个）：

```bash
easytier-cli --rpc-portal 127.0.0.1:<port> -o json peer
# 返回 JSON 数组：hostname / ipv4 / cost / lat_ms / loss_rate / nat_type / version
# 另有 port-forward add / whitelist / route / node 等子命令
```

- 上游 Android JNI（`easytier-contrib/easytier-android-jni`）还提供了 **JSON RPC 适配层**：
  JNI `call_json_rpc(service_name, method_name, domain_name, payload_json) -> response_json`，
  可在 Kotlin 里直接调管理接口，不必解析 protobuf。

### 3.2 PCL-CE 的 `ETInfoProvider.cs` 做法

```
每 1s 轮询（最多等 10 次进程起来 / 等 300 次网络就绪）：
  GetPlayerListAsync()
    = easytier-cli --rpc-portal 127.0.0.1:{ETRpcPort} -o json peer   (超时 5s)
    解析 ETPeerInfo { hostname, ipv4, cost, lat_ms, loss_rate, nat_type, version }
    过滤 "PublicServer*"；
    IsHost = hostname.StartsWith("H|") || ipv4 == "10.144.144.1"（旧通道判定）
    cost 含 p2p/relay/local → 连接方式；Ping=lat_ms，Loss=loss_rate%
    本地节点（cost=local）记为 localInfo
状态就绪判定：player 列表非空且第一条 info.Ping != 1000
```

新版 `EasyTierEntity._GetPlayersAsync()` 用 hostname 前缀 `scaffolding-mc-server-` 找联机中心，并取 `HostName[22..]` 当 scfPort。

### 3.3 Kotlin 里怎么查 peer / 找联机中心

| 路线 | 实现 | 优点 | 缺点 |
|---|---|---|---|
| 1. 起 `easytier-cli` 子进程 | `ProcessBuilder(cli, "--rpc-portal", ..., "-o", "json", "peer")` 解析 stdout | 与 PCL-CE 完全同款，代码最少（~100 行 + JSON 模型） | 多带一个 2MB/ABI 的 CLI；进程管理 |
| 2. JNI JSON RPC | 用上游 `libeasytier_android_jni.so` 的 `call_json_rpc` | 无子进程、拿到结构化 JSON | 需要 JNI .so（仅 arm64），且要自己封装 Kotlin 接口 |
| 3. 自实现 protobuf RPC 客户端 | 基于 `easytier-proto`（`api_instance.proto` 等）生成 Kotlin/Java protobuf 客户端，走 TCP | 纯 Kotlin、无额外二进制 | 最重（protobuf 代码生成 + RPC 帧 + 版本跟随） |
| 4. **复用陶瓦内核** | 不查 RPC：`TerracottaAndroidAPI.getState()` 的 `host-ok/guest-ok` 已含房间码、玩家列表、本地地址 | **零新增**，ZyNova 已在用 | 无法拿到任意 peer 列表/自定 relay 后仍受内核参数限制 |

> 结论：如果走"复用陶瓦内核"（推荐），**联机中心发现与 RPC 全部由原生核完成**，Kotlin 只轮询 `getState()`
> （ZyNova `Terracotta.kt` 已有 1ms 轮询 + `TerracottaState` 解析）。只有自研内核路线才需要在 Kotlin 里实现 §3.1/3.3。

---

## 4. 落地计划（28.6.0）

### 4.1 方案对比

| | 方案 A：复用陶瓦内核（推荐） | 方案 B：自研 EasyTier-core + Kotlin Scaffolding | 方案 C：照 PCL-CE C# 逻辑在 Kotlin 重写整套 |
|---|---|---|---|
| 新二进制 | 无 | `easytier-core`（+`cli`）4 ABI 或 arm64-only | 无（但需 §4.1B 的 RPC/发现） |
| 新增 Kotlin | UI + 节点源（~200–400 行） | Scaffolding client/host + 发现 + 转发（~600–900 行）+ 进程/服务 | 同 B（C# 逻辑全部重写） |
| VPN 权限 | 需要（现陶瓦链路） | 不需要（`--no-tun`） | 不需要 |
| 与 PCL-CE 互通 | ✅（协议同构，需实测） | ✅（自己实现，完全可控） | ✅ |
| 旧 PCL2CE 房间码 | ❌（内核已移除） | 可实现（EasyTier 参数 + 固定 IP，工作量另计） | 可实现 |
| APK 体积 | 0 | +8MB/ABI 或 +32MB | 0 |
| 许可 | 陶瓦 AGPL-3.0（已随包） | EasyTier LGPL-3.0（需 §4a 声明） | 同 B + PCL-CE Apache-2.0 署名 |
| 工期（1 人） | 3–5 天（含互测/文档） | 4–6 周 | 5–8 周 |
| 风险 | 低（复用成熟内核） | 中高（进程/转发/UI 状态全自己写） | 高（同 B + C#→Kotlin 偏差） |

**推荐 A**：PCL-CE 3.0 与陶瓦都走 Scaffolding，协议层已经互通；把现有能力产品化即可。
**B 只在"必须摆脱陶瓦 AGPL 内核 / 必须 armv7 / 必须免 VPN / 必须支持旧 PCL2CE"时才值得立项**，且不应放进 28.6.0。

### 4.2 推荐方案 A 的分阶段步骤（28.6.0）

**阶段 0：互测前置（0.5–1 天，先做，能做就做）**

1. 用 ZyNova 现有 28.5.3「陶瓦」房主功能生成邀请码（`U/…`），拿修补后的 PCL-CE 3.0 dev（修 §1.7 两个 bug）当房客，确认能进 MC；
2. 反向：PCL-CE host（同样修补生成器）建房，ZyNova 房客输入邀请码，确认 `guest-ok` 后 MC 能进；
3. 抓两侧日志：`EasyTier CLI 抽样输出`、`Scaffolding Server is at …`、`API c:server_port`；
4. 若 ET 2.5 fork ↔ 2.6.4 互通失败，改用 HMCL/FCL 作为对照端（同陶瓦内核），把问题收敛到版本差异。

**阶段 1：UI/文案（1–2 天）**

- `MultiplayerModeSwitcher.kt` 增加 `MultiplayerMode.PCL_CE`（标题如「PCL-CE 联机」/「EasyTier 联机」）；
- `MultiplayerScreen.kt`、`InGameMultiplayerDialog.kt`（工作区新文件）在两种入口都加新模式分支；
- 内容直接复用 `TerracottaMenuSection`（`TerracottaViewModel` 同一份状态源），不复制状态机；
- 文案：房主/房客、邀请码格式/类型提示、连接质量、房主用户名、玩家列表、失败提示；
  需要 `values*/strings.xml` + 10 个语言的 `terracotta.xml` 结构（现有 10 份可作模板）；
- 房间码输入框兼容 21 位 Scaffolding 码；`RoomCode.normalizeInput` 已支持；
  **注意** 不要复用 `PCL2CE` / `TERRACOTTA_LEGACY` 的 UI 分支——`lib.rs` 的 `verifyRoomCode0` 只返回 3 或 -1，
  那两个分支是死代码，容易误导用户。

**阶段 2：节点来源（0.5–1 天）**

- `terracotta/TerracottaNodeList.kt` 增加第二数据源：`https://uptime.easytier.cn/api/nodes?page=1&per_page=50&is_active=true`
  （`PublicNodeDto`：`success/data.items[{address, allow_relay, is_active}]`，过滤 + union 内置 fallback），失败回退现有 `terracotta.glavo.site/nodes`；
- 或做成设置项「节点来源：陶瓦 / PCL-CE / 自定义」，默认保持现状（避免影响现有用户）；
- 自定义节点（现有单 URL 设置）保持。

**阶段 3：测试 + 发版（1–2 天）**

- 真机：arm64 至少 2 台 + armv7 1 台（启动/建房/加入/断房/重连）；
- 回归：通知权限、VPN 授权、前台服务、日志分享、游戏内联机页生命周期；
- 文档：`docs/zh/terracotta.md` + `docs/en/terracotta.md` 增补互通说明与限制、`docs/{zh,en}/README.md` 索引、
  `AGENTS.md`/`meta/HANDOFF.md`/`meta/CHANGELOG.md`、i18n 介绍页；
- 版本：`28.6.0 / 286000`，release notes 写清"实测互通范围"（写明 PCL-CE 版本/是否需修补），不承诺旧 PCL2CE 房间。

### 4.3 新模式下 Android UI 的最小字段

| 场景 | 必需字段/操作 |
|---|---|
| 模式入口 | 标题、图标/说明、当前选中态（复用现有胶囊切换器） |
| 共同前置 | 「启用多人联机」开关 + 用户须知/通知权限（复用 `TerracottaEnableCard` 或新文案） |
| 房主 | 状态（扫描中/启动中/已启动）、**邀请码 + 复制**、玩家列表（房主/你/房客）、关闭房间、日志入口 |
| 房客 | **邀请码输入框**（自动整理、类型提示、是否合法）、连接中/质量等级、已加入 + **备用地址复制**、玩家列表、退出 |
| 节点 | 默认/自定义节点（可选），PCL-CE 公共节点来源 |
| 异常 | 房间已关闭、连接失败、版本不一致、核心崩溃、日志分享 |
| 后台 | 通知栏状态（身份：房主/房客；状态文案）、前台服务、VPN/通知权限请求 |

### 4.4 要不要自建 relay / 中心服务器？

**不需要。**

- **联机中心** = 房主本机的 Scaffolding TCP Server（绑定 127.0.0.1:<scfPort>），经 EasyTier 虚拟网络暴露，不是公网服务器；
- **relay** = EasyTier 公共节点（`public.easytier.top:11010`、`public2.easytier.cn:54321`、`etnode.zkitefly.eu.org/*` 等），
  只负责 NAT 穿透失败时的中继，不储存房间数据；
- 可选自建一个 EasyTier relay（Linux 上 `easytier-core -d --relay` 之类）来提升国内质量，但这是**质量优化**，不是功能前置条件；
- PCL-CE 自己的 `pcl2ce.pysio.online` 公告/遥测、`uptime.easytier.cn` 节点表、Naid 登录属于它的运营服务：
  移植时**不必也不应**引入登录/遥测；节点表可作为只读数据源（阶段 2）。

### 4.5 风险清单

| 风险 | 等级 | 说明/对策 |
|---|---|---|
| 互通实测未完成 | 高 | ET 2.5-terracotta fork vs 官方 2.6.4 的跨版本互通需真机验证；先做阶段 0 |
| PCL-CE dev 实现 bug | 高 | 生成器 ~6/7 非法码、join 前校验只认旧格式（§1.7）；测试必须用修补版或换参考实现 |
| 协议仍在演进 | 中 | Scaffolding 规范自述"仍在开发"；PCL-CE 有大厅公告协议版本 `ProtocolVersion=6`、可远程关闭旧版本；以"实测兼容范围"发布 |
| 许可证 | 中 | 陶瓦 AGPL-3.0 已随包并有声明；若新增 EasyTier 二进制：LGPL-3.0，需 §4a 显著声明 + 可重链接说明（可参考 `xihale/easytier-android` README 的措辞）；引入 PCL-CE 代码时 Apache-2.0 与 GPLv3 兼容但要署名；Scaffolding 规范 MIT |
| 体积 | 中 | 复用内核 0 新增；自研内核 +8MB/ABI；4 ABI 全覆盖 +32MB |
| 可测试性 | 中 | 没有 CI e2e；建议单测房间码（本报告已做跨实现对拍）、协议帧 mock server、真机矩阵手工验收 |
| NAT / relay 依赖 | 中 | 对称 NAT 需 relay；公共节点由第三方维护（uptime 波动、被 DDoS），需 fallback 与错误提示 |
| 与现有「陶瓦」重复 | 中 | 两个模式功能相同会造成困惑；建议只加"PCL-CE 兼容"标注/入口，或在同一模式内展示"可与 PCL-CE/HMCL/FCL 互通"，而不是复制一套 |
| armv7/低端机 | 低 | `libterracotta.so` 已有 armv7 5.4MB，现有内核路径天然覆盖；自研二进制路线才需要额外 armv7 构建 |
| Android 后台/厂商 ROM | 低-中 | 前台服务 + 通知权限已实现；仍需真机回归 |
| 旧 PCL2CE 房间 | 低 | 本仓库内核已移除旧格式（terracotta #118）；若用户有需求另立"旧版兼容"议题 |

### 4.6 验收标准（28.6.0）

1. ZyNova 房主生成 `U/…` 码，**修补版 PCL-CE 3.0** 房客能加入并进入 MC 世界；
2. PCL-CE 房主（或 HMCL/FCL）建房，ZyNova 房客能加入并进入世界；
3. 断线/退房/重开房间状态正确；日志可导出；
4. arm64/armv7 启动、建房、加入均通过；
5. 文档/CHANGELOG/版本号/i18n 同步（AGENTS 强制要求，中英两份）；
6. 不新增二进制、不改变现有陶瓦行为（回归通过）。

---

## 5. 28.5.4 的明确结论与证据

### 5.1 结论：**不能带，也不建议带**

### 5.2 证据

1. **28.5.4 已进入收尾阶段、范围已锁定**：写作时（18:45）工作区 `gradle.properties` 已为
   `launcher_version_code=285004 / launcher_version_name=28.5.4`，AGENTS/README/多篇 docs 已按"预发行版"口径修改；
   远端 `main` 的 HEAD 提交仍是 `8a514ac`（2026-12-05），GitHub 上尚无 `v28.5.4` tag。
   已完成的这批改动（游戏内联机页、游戏菜单、启动器顶栏、主页、manifest MIME 等）与 PCL-CE 联机无关，
   PCL-CE 要上只能另起分支、按新功能走完整验证流程。
2. **当天发版内容本身是大改**：游戏内联机页、游戏菜单、启动器顶栏、主页导入卡片、manifest(MIME) 等，
   按仓库规则应先在分支验证；再加一个跨端联机新功能，测试矩阵翻倍。
3. **互通今天无法闭环**：PCL-CE dev 的生成器/校验双重 bug（§1.7）意味着"PCL-CE 互通"当前没有可信的对方客户端；
   修 PCL-CE 或找参考实现（Scaffolding.NET / SwiftScaffolding / Florolding）都需要时间。
4. **"今天加代码"没有性价比**：功能层面 ZyNova 已有 90%（内核+协议+房间码+UI 识别），
   今天能塞进去的只有入口和文案——但新模式下用户会立刻遇到"与 PCL-CE 互通失败"，反而制造 P0 反馈。

### 5.3 今天可做的最小安全动作（可选）

- 纯文档/文案，不改代码：在 `docs/zh/terracotta.md`、`docs/en/terracotta.md` 补充"与 PCL-CE 3.0/Scaffolding 客户端互通"
  的说明与已知限制（注明"需对话端支持 Scaffolding；实测版本见发布说明"）；
- 28.5.4 仍按预发行版发布已完成的改动，PCL-CE 联机另开分支/议题，按 §4.2 推进 28.6.0。

---

## 附录 A：关键源码/文件索引

### PCL-CE（dev @ b943b54）

| 内容 | 位置 |
|---|---|
| 房间码生成/解析 | `PCL.Core/Link/Scaffolding/LobbyCodeGenerator.cs` |
| ET 启参数、联机中心发现、端口转发 | `PCL.Core/Link/Scaffolding/EasyTier/EasyTierEntity.cs` |
| relay 来源/公告 | `PCL.Launcher/ViewModels/Pages/PageToolsGameLinkViewModel.cs`（`FetchAnnouncementAsync` / `ParseAnnouncementRoot` / `ParseRelays`） |
| Scaffolding 客户端 | `PCL.Core/Link/Scaffolding/Client/ScaffoldingClient.cs`、`Framing/ProtocolReader.cs`、`Framing/ProtocolWriter.cs`、`Requests/*.cs` |
| Scaffolding 服务端 | `PCL.Core/Link/Scaffolding/Server/ScaffoldingServer.cs`、`Server/Handlers/*.cs`、`Server/ScaffoldingServerContext.cs` |
| 大厅控制 | `PCL.Core/Link/Lobby/LobbyController.cs`、`LobbyService.cs`、`LobbyInfoProvider.cs` |
| 旧通道（PCL2CE/Terracotta legacy） | `PCL.Core/Link/EasyTier/ETController.cs`、`ETInfoProvider.cs`、`LobbyInfoProvider.ParseCode` |

### ZyNova（当前工作区）

| 内容 | 位置 |
|---|---|
| 模式枚举/切换器 | `.../ui/screens/content/MultiplayerModeSwitcher.kt`（`MultiplayerMode.TERRACOTTA` / `FRP`） |
| 联机页 | `.../ui/screens/content/MultiplayerScreen.kt`、`.../ui/screens/game/multiplayer/InGameMultiplayerDialog.kt`（未跟踪新文件） |
| 陶瓦 JNI 封装 | `.../terracotta/Terracotta.kt`、`TerracottaState.kt`、`RoomCode.kt`、`TerracottaNodeList.kt` |
| 原生核 | `modules/Terracotta/src/main/jniLibs/*/libterracotta.so`（7.5M / 5.4M / 8.7M / 8.7M） |
| 可执行文件先例 | `.../frp/FrpManager.kt:254-283`、`modules/ZalithLauncher/build.gradle.kts:117-127` |
| 用户文档 | `docs/zh/terracotta.md`（互通说明在第 60 行附近）、`docs/en/terracotta.md` |

### 上游/规范

- Scaffolding 规范：<https://github.com/Scaffolding-MC/Scaffolding-MC>（MIT）
- 陶瓦文档（含 Scaffolding 协议、插件清单、公共节点）：<https://burningtnt.github.io/Terracotta/>
- Terracotta `050b551`：<https://github.com/burningtnt/Terracotta/tree/050b5512f7789008042284dac95277fa2c132c14>
- EasyTier 配置文档（`--no-tun` / `--rpc-portal` 等）：<https://easytier.cn/guide/network/configurations.html>
- EasyTier 端口转发：<https://easytier.cn/guide/network/port-forward.html>

## 附录 B：互通性静态验证（可复现）

用 Python 实现两套算法对拍（无仓库改动）：

```python
# Terracotta from_value(): 34 进制、小端、%7==0
# PCL-CE LobbyCodeGenerator.TryParse(): 同规则 + U/ 前缀 + 连字符 4/9/14
# 结果：200 个随机合法值 → 两套解析出的 code/name/secret 全部一致（0 mismatch）
# 规范示例：U/YNZE-U61D-2206-HXRG → scaffolding-mc-YNZE-U61D / 2206-HXRG
# PCL-CE Generate() bug 复算：200 次里 171 次 validValue % 7 != 0（约 6/7 非法）
```

## 附录 C：协议 handler 对照

| 请求 | PCL-CE `Server/Handlers` | Terracotta `controller/rooms/scaffolding/protocols.rs` | 兼容 |
|---|---|---|---|
| `c:ping` | 回显请求体 | 回显请求体 | ✅ |
| `c:protocols` | 返回 5 个标准协议 `\0` 拼接 | 返回自身 handler 列表 `\0` 拼接 | ✅（客户端一般不发） |
| `c:server_port` | 2B 大端；未启动 32 | HostOk.port 2B 大端；非 HostOk 32 | ✅ |
| `c:player_ping` | 解析 name/machine_id/vendor，按 machine_id 记录 | 解析同三字段，按 machine_id 记录 | ✅ |
| `c:player_profiles_list` | JSON 数组 name/machine_id/vendor/kind | 同 | ✅（PCL-CE 首次插入缺 kind，见 §1.7） |

## 附录 D：本次核查用到的外部命令/资产（可复核）

- EasyTier v2.7.1 release 资产：`app-arm64-release.apk`（26.6MB，仅 `libapp_lib.so`）、
  `easytier-linux-aarch64-v2.7.1.zip`（静态 EXEC，core 5.65MB/cli 1.96MB）、
  `easytier-linux-armv7-v2.7.1.zip`（静态 EXEC，core 5.55MB/cli 1.87MB）、
  `Easytier-Magisk-v2.7.1.zip`（arm64 core 5.92MB UPX + cli 2.05MB，`/system/bin/sh` 启动）。
- 二进制判定方式：`readelf -h/-l/-d`（`Type: EXEC`、无 `PT_INTERP`、无 dynamic section）。
- 房间码对拍：Python 复刻两套算法，200 随机样本（见附录 B）。
- PCL-CE 缺陷复算：Python 复刻 `Generate()`，200 随机样本 171 次非法（见 §1.7）。
