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
3. 提 PR 时选择「插件工坊上架 / 更新」模板，填齐插件信息并勾完自查清单。
4. 等 CI「Plugin Index Check」变绿：它会自动校验 JSON 与字段、文件名与
   插件名一致、包名不重复、直链 https 可达，并下载 APK 核对包名与
   签名指纹与记录一致，
   结果会评论在 PR 里。红了按日志改，改完推送到同一分支即可。
5. 维护者只看绿灯与描述真实性，合并后即上架，用户在启动器工坊里刷新可见。
   PR 分支合并后保留不删（仓库规矩：所有分支都不删）。

更新插件版本：同样提 PR，只改自己那个文件的 `versionName` / `versionCode` /
`downloadUrl`；`versionCode` 必须递增，启动器据此提示可更新。
签名指纹变化必须同步更新 `certSha256` 并在 PR 里显式说明原因：
CI 会与基线同名文件比对，已有条目指纹变化默认拦截，维护者确认换签名
属实后给 PR 加 `cert-change-approved` 标签才放行
（换签名后老用户启用时要重新警告 + 锁屏验密）。
`downloadUrl` 只接受 GitHub Release 直链
（`github.com/<owner>/<repo>/releases/download/.../*.apk`），
网盘、跳转页、短链一律不收，防直链内容被偷换。

下架规则：发现投毒（APK 与记录指纹不符、直链偷换内容）、侵权冒充、
或直链长期失效的插件，维护者可直接删除该插件的记录文件，不另行通知；
作者修复后可重新提 PR 上架。

每个文件就是一条记录，字段如下：

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `name` | 是 | 插件名称 |
| `description` | 是 | 一句话简介，如实描述功能 |
| `author` | 是 | 作者名 |
| `packageName` | 是 | 插件 APK 的包名 |
| `versionName` | 是 | 版本名，如 `1.0.0` |
| `versionCode` | 是 | 版本号（整数），启动器据此判断可更新 |
| `downloadUrl` | 是 | APK 下载直链（https，指向你仓库 Release 的资产） |
| `certSha256` | 是 | 签名证书 SHA-256 指纹（冒号分隔大写十六进制，如 `AB:CD:...`） |
| `iconUrl` | 否 | 图标图片直链（https） |
| `homepage` | 否 | 主页 / 仓库链接 |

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
- 插件声明了 ZyNova 插件接口（见 `docs/zh/plugin.md`），能被启动器发现。

上架只代表收录进目录，不代表官方背书。插件运行在独立进程中，
无法访问账号令牌、AI API 密钥等敏感数据；启用仍需用户本人警告确认与锁屏验证。

## 投稿咨询与建议

投稿前拿不准、插件开发遇到问题、或对插件系统有建议：
**提交议题**（新建 Issue，在模板列表里选「🧩 插件投稿 / 工坊」），议题才好跟进。
正式上架仍走上面的 PR 流程，议题不能代替 PR。
