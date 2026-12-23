---
name: 插件工坊上架 / 更新
about: 往 plugins/index.json 添加或更新一条插件记录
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
- 功能简介（一句话，与 index.json 的 description 一致）：

## 截图

<!-- 主页卡片 / 插件页面截图，拖到这里 -->

## 自查清单

- [ ] APK 已发布到自己仓库的 Release，直链可直接下载（非网盘跳转页）
- [ ] `certSha256` 与 APK 实际签名一致（`apksigner verify --print-certs` 或 `keytool -printcert -jarfile` 核对过）
- [ ] `packageName` 与 APK 实际包名一致
- [ ] 已在真机上安装并走通启用流程（设置 → 插件，警告 + 锁屏验密后能正常绑定）
- [ ] 插件不索取账号令牌、AI API Key 等敏感数据（接口本身也不提供）
- [ ] 功能描述真实，不冒充官方、不仿冒其他插件
- [ ] 只改了 `plugins/index.json` 中自己插件的这一条记录

## 备注

<!-- 更新版本 / 换签名等特殊情况在此说明 -->
