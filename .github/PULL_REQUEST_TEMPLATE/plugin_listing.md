---
name: 插件工坊上架 / 更新（实验性）
about: 插件系统为实验性功能（协议未冻结）。在 plugins/listings/ 新增或更新一个插件的记录文件（<插件名>.json）
title: "[插件工坊] "
---

## 插件信息

- 插件名称：
- 包名：
- 版本（versionName / versionCode）：
- 作者：
- 仓库链接：
- Release APK 下载直链（https）：
- 签名证书 SHA-256 指纹（冒号分隔）：
- 功能简介（一句话，与记录文件的 description 一致）：

## 截图（必填）

<!-- 至少一张：主页卡片或插件页面实机截图，拖到这里。无截图不合并。 -->

## 测试证据（必填）

- 测试机型 / 系统版本：
- ZyNova 版本：
- 启用流程结果（警告 + 锁屏验密后是否正常绑定、卡片/主题是否生效）：
- 日志或录屏（如有）：

## 自查清单

- [ ] APK 已发布到自己仓库的 Release，直链可直接下载（非网盘跳转页）
- [ ] `certSha256` 与 APK 实际签名一致（`apksigner verify --print-certs` 或 `keytool -printcert -jarfile` 核对过）
- [ ] `packageName` 与 APK 实际包名一致
- [ ] 已在真机上安装并走通启用流程（设置 → 插件，警告 + 锁屏验密后能正常绑定）
- [ ] 插件不索取账号令牌、AI API Key 等敏感数据（接口本身也不提供）
- [ ] 功能描述真实，不冒充官方、不仿冒其他插件
- [ ] 只新增/改了 `plugins/listings/<插件名>.json` 自己这一个文件（没动别人的记录，也没改校验脚本/workflow/文档，CI 会拦截），文件名与 `name` 一致，插件名无 `/ \ : * ? " < > |`、控制符、双向/零宽字符、首尾空格、尾随点与 Windows 保留名，且不与已有插件仿冒重名
- [ ] `downloadUrl` 是 GitHub Release 直链（`github.com/<owner>/<repo>/releases/download/.../*.apk`），非网盘/跳转/短链
- [ ] 指纹核对声明：我已亲自用 `apksigner verify --print-certs`（或 `keytool -printcert -jarfile`）核对，`certSha256` 与 Release 中 APK 的实际签名完全一致
- [ ] 更新已有插件时：`versionCode` 已递增（同 versionCode 不换 downloadUrl）；签名指纹未变化（如变化，已在备注中说明原因，等待维护者加 `cert-change-approved` 标签；改包名/author/download 仓库/改名/删改他人条目等身份变更等待 `identity-change-approved` 标签；PR 推送新提交后标签自动失效，须重新评审）
- [ ] 已附实机截图与测试证据（机型、系统、ZyNova 版本、启用结果）

<!-- iconUrl 当前客户端不展示，填了也不会显示，可不填。字段硬限制见 plugins/README.md（name≤40 字、description≤120 字、author≤40 字、versionCode 1~2100000000、单文件≤64KiB、未知字段报错）。 -->

## 备注

<!-- 更新版本 / 换签名等特殊情况在此说明 -->
