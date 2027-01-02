# 工坊上架准备稿（未上架，不要直接复制进 listings）

这里是三个官方示范插件的工坊条目**草稿**，故意放在准备目录，
不放 `plugins/listings/`：条目一旦进 listings 就等于上架，
CI 还会下载 `downloadUrl` 的 APK 核对包名与签名指纹；
现在没有正式签名包、没有 Release 直链，放进去必然红灯，
也会让用户误以为已经能下载。工坊当前仍为 0 条。

## 草稿里哪些是真的、哪些是占位

- 真的：`name` / `description` / `author` / `packageName` /
  `versionName` / `versionCode` 已按源码定好，文件名与 `name` 一致，
  将来上架时可直接沿用（改名/改包名属于身份变更，要走审核）。
- 占位：`certSha256` 是 TODO 文字（不是真指纹），
  `downloadUrl` / `homepage` 指向**计划中**的规范命名仓库
  `zynova-zzy89216-gif-<名称>`，仓库与 Release 都还没建，
  链接现在打不开，不要对外宣传。
- 仓库命名注意：CI 要求作者段 = 仓库 owner 小写，
  维护者也要用 `zynova-zzy89216-gif-...`；
  `official` 段只是保留防冒用，现行校验下维护者用
  `zynova-official-...` 同样会被前缀规则拦下。

## 上架还差哪几步（维护者决策后执行）

1. 定正式签名：生成/指定固定 keystore，私钥离线保管，
   永不进仓库、聊天或 PR；三个插件可用同一把官方签名
   （指纹一致，用户启用时认同一个来源）或各自独立，
   一旦上架不要轻易换（换签名要走 `cert-change-approved` 审核，
   老用户重新警告验密）。
2. 构建正式包：本地放 `keystore.properties` 后
   `./gradlew :app:assembleRelease`，用
   `apksigner verify --print-certs` 取真实 SHA-256 指纹。
3. 建规范命名仓库并把 APK 发到其 Release（tag 如 `v1.0.0`），
   直链形如
   `https://github.com/zzy89216-gif/zynova-zzy89216-gif-fps-theme/releases/download/v1.0.0/fps-theme-1.0.0.apk`。
4. 真机验收：安装、警告+锁屏验密启用、卡片/页面/禁用回退，
   截图留证（工坊模板必填，无截图不合并）。
5. 把对应草稿补真实 `certSha256` 与直链，复制到
   `plugins/listings/<插件名>.json`，一次 PR 只加一个条目，
   带 `?template=plugin_listing.md` 提 PR，等 Plugin Index Check
   变绿后合并即上架；三个插件分三次 PR，不要一锅烩
   （CI 一次最多放行一个记录文件）。
