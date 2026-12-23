# ZyNova 插件工坊上架记录（实验性）

> 插件系统为**实验性功能**（28.7.8 预发行起，正式版暂未包含）：功能可用且已真机验证，但协议未冻结，接口可能调整；作者上架与用户启用都请知悉，用户请谨慎启用第三方插件。

`listings/` 是启动器内「插件工坊」读取的插件目录：**一个插件一个 JSON**，
文件名为 `listings/<插件名>.json`，文件名必须与文件内 `name` 字段完全一致。
启动器列出该目录后逐个拉取记录展示列表；用户点击下载后，启动器会下载 APK
并校验包名与签名证书 SHA-256 指纹与记录一致，才会调起系统安装器。安装完成后，启用插件仍需在
「设置 → 插件」里走警告弹窗 + 锁屏凭据验证，工坊不绕过这一步。

## 作者如何上架（提 PR）

1. 把插件 APK 发布到**你自己仓库的 Release**（不要把 APK 文件提交进本仓库）。
2. Fork 本仓库，新增一个文件 `plugins/listings/<插件名>.json`
   （文件名与文件内 `name` 一致，字段见下表），只加自己这一个文件，
   不要动别人的记录。插件名禁止包含 `/ \ : * ? " < > |` 等文件名
   非法字符，含则 CI 报错，需改名后再上架。
3. 提 PR 时用「插件工坊上架 / 更新」模板。注意本仓库有多个 PR 模板，
   GitHub **不会自动套用**上架模板：新建 PR 的 compare 链接后要带模板
   参数，形如
   `https://github.com/zzy89216-gif/ZyNova/compare/main...<你的分支>?template=plugin_listing.md`
   （fork 提 PR 时分支写成 `<你的 GitHub 用户名>:<分支名>`；链接已有
   参数时用 `&template=plugin_listing.md`）。打开后标题应为
   「[插件工坊] 」且正文含截图 / 测试证据栏；若看到的是默认模板，
   说明没带参数，改链接重开，不要把上架信息填进默认模板。
   填齐插件信息、附实机截图与测试证据（模板必填，无截图不合并）
   并勾完自查清单。
4. 等 CI「Plugin Index Check」变绿：它会自动校验 JSON 与字段、文件名与
   插件名一致、包名不重复、直链 https 可达，并下载 APK 核对包名与
   签名指纹与记录一致，
   结果会评论在 PR 里。红了按日志改，改完推送到同一分支即可。
5. 维护者看 CI 绿灯、模板必填的实机截图与测试证据、以及描述真实性，
   三样齐了才合并上架（不是只看绿灯，无截图不合并），
   用户在启动器工坊里刷新可见。
   PR 分支合并后保留不删（仓库规矩：所有分支都不删）。

更新插件版本：同样提 PR，只改自己那个文件的 `versionName` / `versionCode` /
`downloadUrl`；`versionCode` 必须递增，启动器据此提示可更新。
签名指纹变化必须同步更新 `certSha256` 并在 PR 里显式说明原因：
CI 会与基线按 `packageName` 比对（不是按同名文件）：同包名已有条目
指纹变化默认拦截，改插件名 / 改文件名绕不过；维护者确认换签名
属实后给 PR 加 `cert-change-approved` 标签才放行
（换签名后老用户启用时要重新警告 + 锁屏验密）。
`downloadUrl` 只接受 GitHub Release 直链
（`github.com/<owner>/<repo>/releases/download/.../*.apk`），
网盘、跳转页、短链一律不收，防直链内容被偷换。

下架规则：发现投毒（APK 与记录指纹不符、直链偷换内容）、侵权冒充、
或直链长期失效的插件，维护者可直接删除该插件的记录文件，不另行通知；
作者修复后可重新提 PR 上架。下架的实际效果只是把记录从工坊目录
移除、停止新下载：**已经装到用户手机上的插件不会被停用、卸载或
撤销批准**，仍可继续使用，要停用只能靠用户自己在设置里禁用 / 卸载；
已下载到本地的 APK 也不受影响。目录经 GitHub（API / raw）与
jsDelivr CDN 分发、带缓存，下架后短时间内个别用户可能仍看到旧条目
甚至还能按旧记录下载，缓存过期后才完全消失——所以下架不等于
立刻从所有用户面前消失，投毒等紧急情况还要同时处理作者 Release
直链本身。

每个文件就是一条记录，字段如下：

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `name` | 是 | 插件名称，≤ 40 字，且与文件名一致 |
| `description` | 是 | 一句话简介，≤ 120 字，如实描述功能 |
| `author` | 是 | 作者名，≤ 40 字 |
| `packageName` | 是 | 插件 APK 的包名：至少两段、每段以字母开头、只含字母 / 数字 / 下划线（如 `com.example.plugin`），且不得与已有条目重复 |
| `versionName` | 是 | 版本名：数字点分，可带 `-` / `+` 后缀（如 `1.0.0`、`1.0.0-beta`） |
| `versionCode` | 是 | 版本号（正整数），启动器据此判断可更新 |
| `downloadUrl` | 是 | APK 下载直链，必须是 `https://github.com/<owner>/<repo>/releases/download/<tag>/<file>.apk` 形式的 GitHub Release 直链 |
| `certSha256` | 是 | 签名证书 SHA-256 指纹（32 字节，冒号分隔十六进制，如 `AB:CD:...`） |
| `iconUrl` | 否 | 图标图片直链（https） |
| `homepage` | 否 | 主页 / 仓库链接（https） |

**CI 硬限制（超了直接红）**：`name` ≤ 40 字、`description` ≤ 120 字、
`author` ≤ 40 字；必填字段不能为空或纯空白；`listings/` 下只能放
`<插件名>.json` 文件，不能有子目录或其他文件；插件名禁止
`/ \ : * ? " < > |` 与控制字符；CI 会下载 APK 核对包名与指纹，
APK 超过 200 MB 会被判失败。字段格式以
`.github/scripts/check_plugin_index.py` 的实际校验为准。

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
  `cert-change-approved` 标签放行；说不清原因的直接关 PR。
- 功能描述真实，不冒充官方、不仿冒其他插件名称与图标。
- 文件名与 `name` 一致、插件名无文件名非法字符。
- PR 模板必填的实机截图与测试证据齐全（机型 / 系统 / ZyNova 版本 /
  启用结果），且与 `description` 对得上；无截图不合并
  （CI 绿灯不代替这一项）。
- 插件声明了 ZyNova 插件接口（见 `docs/zh/plugin.md`），能被启动器发现。

上架只代表收录进目录，不代表官方背书。插件运行在独立进程中，
无法访问账号令牌、AI API 密钥等敏感数据；启用仍需用户本人警告确认与锁屏验证。

## 投稿咨询与建议

投稿前拿不准、插件开发遇到问题、或对插件系统有建议：
**提交议题**（新建 Issue，在模板列表里选「🧩 插件投稿 / 工坊」），议题才好跟进。
正式上架仍走上面的 PR 流程，议题不能代替 PR。
