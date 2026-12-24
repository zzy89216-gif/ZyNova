# ZyNova 插件工坊上架记录（实验性）

> 插件系统为**实验性功能**（预发行版起，正式版暂未包含）：功能可用且已真机验证，但协议未冻结，接口可能调整；作者上架与用户启用都请知悉，用户请谨慎启用第三方插件。

`listings/` 是启动器内「插件工坊」读取的插件目录：**一个插件一个 JSON**，
文件名为 `listings/<插件名>.json`，文件名必须与文件内 `name` 字段完全一致。
启动器列出该目录后逐个拉取记录展示列表；用户点击下载后，启动器会下载 APK
并校验包名与签名证书 SHA-256 指纹与记录一致，才会调起系统安装器。安装完成后，启用插件仍需在
「设置 → 插件」里走警告弹窗 + 锁屏凭据验证，工坊不绕过这一步。

## 作者如何上架（提 PR）

**插件仓库命名规范（CI 强制校验）**：放 APK Release 的 GitHub
仓库只能叫 `zynova-(作者名)-(名称)`：全小写，只许 `a-z`、`0-9`、
连字符；作者段 = 你的 GitHub 用户名小写，必须与 `downloadUrl`
的 owner 一致；名称段用英文 kebab-case slug，不用中文/空格/
下划线/大写。例：`zynova-zzy89216-gif-zl2-home`、
`zynova-alice-weather-home`。作者段 `official` 保留给维护者
官方插件，他人冒用拦截。插件显示名（`name`）仍可中文。
不符合规范 CI 打回并说明改名方法（GitHub 仓库 Settings 改名，
旧链接自动跳转，改完同步记录直链再提 PR）。
存量官方示例仓库 `ZyNova-Plugin-Sample` 为规范前历史存量，
只警告提示迁移（目标名 `zynova-zzy89216-gif-sample`），
新插件不要照它起名。


1. 把插件 APK 发布到**你自己仓库的 Release**（不要把 APK 文件提交进本仓库）。
2. Fork 本仓库，新增一个文件 `plugins/listings/<插件名>.json`
   （文件名与文件内 `name` 一致，字段见下表），**只加自己这一个文件**：
   不要动别人的记录，也不要在同一个 PR 里改校验脚本、workflow 或文档，
   CI 会直接拦截（防借上架 PR 篡改校验）。插件名禁止包含
   `/ \ : * ? " < > |`、控制符、双向/零宽等格式控制符，禁止首尾空格、
   尾随点与 Windows 保留名（CON/PRN/AUX/NUL/COM1~9/LPT1~9），含则 CI
   报错，需改名后再上架；与已有插件规范化后重名（去空格标点、大小写、
   同形字折叠）的仿冒名同样拦截，含「官方/official」且作者不是维护者
   的也拦截。
3. 提 PR 时选择「插件工坊上架 / 更新」模板，填齐插件信息、附截图并勾完
   自查清单。模板直达链接（把分支名换成你的；fork 的分支用
   `<你的用户名>:<分支名>`）：
   `https://github.com/zzy89216-gif/ZyNova/compare/main...<你的分支>?quick_pull=1&template=plugin_listing.md`
   打开后正文应含截图 / 测试证据栏；若看到的是默认模板，说明没带
   参数，改链接重开，不要把上架信息填进默认模板。无截图不合并。
4. 等 CI「Plugin Index Check」变绿：校验脚本取基线（main）版本执行，
   PR 里的记录只当数据读，改脚本影响不了校验结果。它会自动校验 JSON
   与字段、文件名与插件名一致、包名不重复、直链可达，并下载变更条目
   的 APK 核对包名与签名指纹与记录一致（工具缺失/解析失败一律红灯，
   不会静默跳过），结果会评论在 PR 里并标注校验的 head 提交。
   红了按日志改，改完推送到同一分支即可。
5. 维护者看绿灯、截图与描述真实性，合并后即上架，用户在启动器工坊里
   刷新可见。PR 分支合并后保留不删（仓库规矩：所有分支都不删）。

更新插件版本：同样提 PR，只改自己那个文件的 `versionName` / `versionCode` /
`downloadUrl`；`versionCode` 必须递增（降级拦截；同 `versionCode` 换
`downloadUrl` 也拦截，防同版本偷换包），启动器据此提示可更新。
CI 按文件名 + 包名与基线双比对，以下都默认拦截、需维护者评审后加标签
才放行，且一次 PR 每种只放行一条：

- 签名指纹变化（同步更新 `certSha256` 并在 PR 里显式说明原因）：
  加 `cert-change-approved` 标签（换签名后老用户启用时要重新警告 +
  锁屏验密）；
- 身份变更：改包名、改 `author`、改 `downloadUrl` 的 owner/repo、
  插件改名（删旧文件加新文件、同包名）、`versionCode` 降级、
  删除或修改他人条目（PR 作者不是条目 `author` 且不是维护者）：
  加 `identity-change-approved` 标签。

标签只对评审过的 head 有效：PR 推送新提交或重开后，CI 会自动摘除
两个放行标签并按未放行重新校验，维护者须重新评审新 head 后再加标签。
`downloadUrl` 只接受 GitHub Release 直链
（`https://github.com/<owner>/<repo>/releases/download/<tag>/<file>.apk`，
无 query/fragment，tag 与文件名各为单段），
网盘、跳转页、短链一律不收，防直链内容被偷换。

下架规则：发现投毒（APK 与记录指纹不符、直链偷换内容）、侵权冒充、
或直链长期失效的插件，维护者可直接删除该插件的记录文件，不另行通知；
作者修复后可重新提 PR 上架。删除记录后工坊刷新即不再展示该插件
（GitHub/jsDelivr CDN 缓存可能让旧记录多停留一段时间）；已安装到
用户设备上的插件不会被远程停用或卸载，用户需自行在设置里禁用/卸载，
维护者下架不等于远程处置已安装副本；已下载到本地的 APK 也不受
影响。投毒等紧急情况还要同时处理作者 Release 直链本身。

每个文件就是一条记录，字段如下：

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `name` | 是 | 插件名称，1~40 字，规则见上（与文件名一致） |
| `description` | 是 | 一句话简介，如实描述功能，1~120 字 |
| `author` | 是 | 作者名，1~40 字；建议填 GitHub 用户名，CI 据此核对改/删条目的人是不是作者本人 |
| `packageName` | 是 | 插件 APK 的包名：至少两段、每段以字母开头、只含字母/数字/下划线，全工坊不重复（大小写不同也算重复） |
| `versionName` | 是 | 版本名，如 `1.0.0`，不超过 64 字 |
| `versionCode` | 是 | 版本号（整数 1~2100000000），更新必须递增，启动器据此判断可更新 |
| `downloadUrl` | 是 | APK 下载直链，只接受 GitHub Release 直链（见上），APK 不超过 200MB |
| `certSha256` | 是 | 签名证书 SHA-256 指纹（冒号分隔十六进制，如 `AB:CD:...`）；APK 必须是唯一签名者 |
| `iconUrl` | 否 | 图标图片直链（https）；**当前客户端不展示**，填了也不会显示，字段保留待客户端支持 |
| `homepage` | 否 | 主页 / 仓库链接（https） |

硬限制（CI 强制，超限直接红灯）：单条记录文件不超过 64KiB；JSON 顶层
必须是对象，未知字段、重复键、BOM 一律报错（拼写错误请对照上表修正）；
`listings/` 下不许子目录、符号链接与非 `.json` 文件；一次 PR 最多改
一个记录文件（改名删旧+加新需 `identity-change-approved` 标签）。

示例（文件 `plugins/listings/示例插件.json`，不要照抄，示例不会被合并）：

```json
{
  "name": "示例插件",
  "description": "演示主页卡片与主题覆盖",
  "author": "example",
  "packageName": "com.example.zynova.plugin",
  "versionName": "1.0.0",
  "versionCode": 1,
  "downloadUrl": "https://github.com/example/plugin/releases/download/v1.0.0/plugin.apk",
  "certSha256": "00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD:EE:FF",
  "iconUrl": "https://example.com/icon.png",
  "homepage": "https://github.com/example/plugin"
}
```

取签名指纹的方法（任选其一）：

```bash
keytool -printcert -jarfile plugin.apk
# 或
apksigner verify --print-certs plugin.apk
```

## 审核要点（维护者合并前核对）

- `certSha256` 与 `downloadUrl` 实际下载到的 APK 签名一致（不一致启动器会拒绝安装）。
- `packageName` 与 APK 实际包名一致，直链为 GitHub Release 直链且可正常下载。
- 已有条目指纹变化：先核对作者说明与新 APK 实际签名，确认无误再加
  `cert-change-approved` 标签放行；身份变更（改包名/author/download
  仓库/改名/降级/删改他人条目）加 `identity-change-approved` 标签。
  两种标签各只放行一条，且 PR 有新 push 后自动失效，须重新评审再加；
  说不清原因的直接关 PR。
- 功能描述真实，不冒充官方、不仿冒其他插件名称与图标。
- 文件名与 `name` 一致、插件名无文件名非法字符。
- 插件声明了 ZyNova 插件接口（见 `docs/zh/plugin.md`），能被启动器发现。

上架只代表收录进目录，不代表官方背书。插件运行在独立进程中，
无法访问账号令牌、AI API 密钥等敏感数据；启用仍需用户本人警告确认与锁屏验证。

## 投稿咨询与建议

投稿前拿不准、插件开发遇到问题、或对插件系统有建议：
**提交议题**（新建 Issue，在模板列表里选「🧩 插件投稿 / 工坊」），议题才好跟进。
正式上架仍走上面的 PR 流程，议题不能代替 PR。
