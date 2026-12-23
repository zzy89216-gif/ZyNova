# ZyNova 插件工坊索引

`index.json` 是启动器内「插件工坊」读取的插件目录。启动器从本仓库拉取这份索引，
展示插件列表；用户点击下载后，启动器会下载 APK 并校验包名与签名证书
SHA-256 指纹与索引一致，才会调起系统安装器。安装完成后，启用插件仍需在
「设置 → 插件」里走警告弹窗 + 锁屏凭据验证，工坊不绕过这一步。

## 作者如何上架（提 PR）

1. 把插件 APK 发布到**你自己仓库的 Release**（不要把 APK 文件提交进本仓库）。
2. Fork 本仓库，往 `plugins/index.json` 的 `plugins` 数组里加一条记录，提 PR。
3. 维护者审核合并后即上架；更新版本时再提 PR 改 `versionName` /
   `versionCode` / `downloadUrl`（签名指纹变化必须同步更新并在 PR 里说明原因）。

每条记录字段：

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

示例（不要照抄，示例条目不会被合并）：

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
- `packageName` 与 APK 实际包名一致，直链可正常下载（https、非网盘跳转页）。
- 功能描述真实，不冒充官方、不仿冒其他插件名称与图标。
- 插件声明了 ZyNova 插件接口（见 `docs/zh/plugin.md`），能被启动器发现。

上架只代表收录进目录，不代表官方背书。插件运行在独立进程中，
无法访问账号令牌、AI API 密钥等敏感数据；启用仍需用户本人警告确认与锁屏验证。
