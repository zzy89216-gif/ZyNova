# AGENTS 细节（功能清单与历史决定）

> 本文件由根目录 [`AGENTS.md`](../AGENTS.md) 第三、七节原文迁出（2027-01-02 结构优化，内容未删改），目的是让 AGENTS.md 保持入口大小。接手时先读 AGENTS.md，动手改功能前读本文件第三节清单防重复造，遇到已拍板问题先查本文件第七节历史决定。

## 三、这个版本实现了什么（别重复造）

### v2-0102 新增（2027-01-02 正式版，28.9.10–28.9.14 转正）
- 九种按键布局预设（生存均衡/PVP 快捷/建筑建造/左手模式/大型整合包/模组探索/红石工程/疾跑探索/全键位，创作者 zzy），摇杆全部加大、预设选项卡片缩小；老用户只补新预设、删掉不塞回、未改旧预设刷新大摇杆。
- 七个新功能：崩溃换渲染器、一键诊断包、整合包医生、服务器雷达、低配一键模式、报错说人话、三个官方示范插件源码模板（examples/official-plugins，未上架，工坊仍 0 条）。
- 正版登录优先；免责声明只看一次；输入法自定义文本框修复；Simple Voice Chat 手机适配（实验性，modules/ZyNovaSimpleVoiceChat，真机语音通话未全验）；BBSMC 下载彻底移除（来源只剩 Modrinth/CurseForge）；小彩蛋语言分流；议题标签全中文带表情（32 个）；插件工坊索引检查已修复。
- 版本号日期式命名（v2-0102 首个）；旧版应用内更新检查可能不弹本版，需手动下载覆盖。

### 首次启动合规流程（`modules/ZalithLauncher/.../onboarding/`）
- **3 份合并文档**，每份**必须滑到底部**（`derivedStateOf` 判断 scrollState 到底）+ **逐份勾选**才能下一步；换页重置勾选**并把滚动位置复位到顶部**；最后选年龄（**仅新用户**；条款更新时老用户重走三份条款但跳过年龄步，保留原年龄段）。三份文档末尾统一附加 GPL-3.0 + 第七条附加条款说明段（`LegalDocuments.additionalTermsNotice`）。
- 正文由 `LegalDocuments` 组装：**该语言正文 + 该国家/地区的补充条款**（数据法、监管机构、未成年年龄、争议管辖），
  所以同一份声明在不同国家内容不同、在不同系统语言下文字不同。
  1. 《最终用户许可协议 + 隐私政策》
  2. 《第三方开源合规声明 + 补充免责与风险告知》——直接渲染 APK 内 `assets/licenses/THIRD_PARTY_NOTICES.md`
  3. 《使用教程 + 适用地区与法律管辖》
- 关键词标红：AGPL / LGPL / 不承担任何 / 免责 / 风险 / 无法使用 / 不允许 / 必须（`highlightLegal`）
- **地区白名单**：与「已提供语言」对齐，共 **59 个国家/地区**（`LegalRegions.ALL`）。
  判定用「系统国家代码 + 系统时区反查国家」（`android.icu.util.TimeZone.getRegion`），
  **不再手写时区表**——手写既会漏（漏一个城市就误拦），也没法跟着开放范围维护。
- 阻断页只有「退出」按钮，安全退出，不伪造崩溃。
- **未成年人时间锁**：未满 18 仅周五 / 周六 / 周日 + 法定节假日 20:00–21:00。
  节假日数据在 `onboarding/MinorTimeGateData.kt`（`DATA_YEAR=2026`，按国办发明电〔2025〕7号：
  元旦 1/1-3、春节 2/15-23、清明 4/4-6、劳动 5/1-5、端午 6/19-21、中秋 9/25-27、国庆 10/1-7；
  调休上班日 1/4、2/14、2/28、5/9、9/20、10/10）——**跨年只改这一个文件 + 年份常量**。
  **数据年份 < 当前年份时 fail-open**：不再用节假日/调休判开放日，只保留 20:00–21:00 时段，
  并在提示里说明「数据已过期」；不要把这种「放行」当 bug 改回 fail-closed（缺数据不能变成拦人理由）。
- 启动游戏的三个入口（`Launch.Game` / `PlayServer` / `PlaySave`）都必须过 `allowLaunchUnderAgeRule()`。

### AI 能力（53 个工具）
完整清单见 [`docs/zh/ai-tools.md`](../docs/zh/ai-tools.md)。分类：安装与启动、资源与整合包、实例、文件、公有存储、
文档生成（手写 OOXML，不引 POI）、日志与崩溃、联网（多引擎网页搜索：DuckDuckGo HTML → DDG Lite → Bing → 百度（中文）→ Mojeek，逐级写明失败原因；或 DeepSeek 官方搜索）、
联机（陶瓦 + 樱花 frp）、收藏、设置、音乐（控制内置播放器 / 查看播放状态）。
已移除：崩溃自动修复（`CrashGuard` / `AIPendingPrompt`）。

### 其他
- **游戏数据在公共存储**：`/storage/emulated/0/ZyNova/.Minecraft`（`PathManager.PUBLIC_GAME_DIR_NAME` + `PUBLIC_GAME_DIR_INNER`），
  启动日志在同级的 `ZyNova/logs`。**任何情况都不回退私有目录**：`DIR_GAME` 永远等于 `/ZyNova/.Minecraft`，
  没权限就由存储权限门禁拦住（否则会出现「数据看起来全没了、重新授权也回不来」的 P0）；
  私有目录只在迁移时作为来源被读取；
  老用户升级**强制迁移**（`GameDirMigration`，全屏进度、可续传、搬完要点「下一步」；失败也留在公共目录重试）
- **内置渲染器 6 个 + Vulkan 驱动 3 个**：MobileGlues（默认）/ Ironized Zink（Mesa Zink + Kopper）/
  GL4ES / LTW-Turbo（实验性，仅 arm64-v8a）/ Krypton Wrapper 0.4.5（兼容兜底，仅 arm64-v8a）/
  MobileGL（实验性，OpenGL 4.6 双后端，仅 arm64-v8a）。**「自动」渲染器已删除**：旧全局与版本级
  auto 配置迁移为 MobileGlues，但启动解析必须**版本兼容 + 设备能力双门控**
  （`RendererSelection.kt` 纯逻辑 + `RendererDeviceProfile.kt` 只读系统声明探测 GLES/Vulkan，
  未知不拦人）：MobileGlues 需 Minecraft 1.17–26.2 且 GLES 3.2+，Ironized Zink 需 Vulkan，
  跑不了时按 Krypton Wrapper → Ironized Zink → GL4ES → MobileGlues 回退（实验性仅确定跑不了时
  兜底，不写回用户设置）；「已知启动即崩」组合集中在 `RendererCompatibility.kt`
  （例如 MobileGlues × Minecraft ≥ 26.3），并入 `Renderers.isCompatible`。
  启动链路（TryLaunch/GameLaunchFlow/AbstractHandler/GameLauncher）异常一律转错误提示+日志，
  不许再出现无捕获 throw / `!!` / 非空声明字段直接 `.equals`（Gson/插件/MMKV 可解出 null）。
  自定义 Vulkan 驱动只注入真正走 Vulkan 的路径（Vulkan 渲染器 + Minecraft 26.2+ 游戏
  Vulkan 后端），`POJAV_ZINK_PREFER_SYSTEM_DRIVER` 仅系统驱动开时写 `1`；GPU 不匹配/
  路径为空/库缺失回落系统驱动，原生侧先校验参数再 GPU 探测。
  不要把自动评分/启动历史选择加回来，也**不要再按 27.9.0 的旧决定把 Zink 移除**（维护者已要求恢复）。
  内置 Vulkan 驱动：Turnip 24.3.4 / PanVK r11（Arm Mali，Android 12+）/ PurpleVK T-31v2
  （高通 Adreno，Android 11+），仅 arm64-v8a 随包，GPU 不匹配回落系统驱动，另可装驱动插件。
  渲染设置里 Vulkan 驱动卡紧跟渲染器卡下方**常显**、「使用系统 Vulkan 驱动」开关同常显
  （当前渲染器不走 Vulkan 时明示不生效；垂直同步仍仅 Ironized Zink 显示），不要再按渲染器隐藏驱动入口。
  各渲染器参数全部在**设置 → 高级设置**开放（每个渲染器一页），版本配置可单独选渲染器与 Vulkan 驱动。
  **MobileGlues × Minecraft ≥ 26.3 的除零崩溃在上游仍未修复**（已同步 MobileGlues 2.0.1.1 并叠加
  ZyNova 缓冲对齐修复补丁 `meta/patches/mobileglues-buffer-alignment.patch` 自行构建，
  但未经真机验证、MobileGlues issue #70 仍 open）——真机验证通过前不要删掉这条禁用规则；
  真要删，先有上游修复的证据与真机验证。
- **主界面与人物模型**：新版主界面右侧大人物模型裸站完整显示（脱离背景卡、相机距离留余量不裁切），
  下方玻璃圆角账号卡与版本卡，版本卡右侧圆形启动按钮（启动区移植 Zalith Launcher 2 界面，28.9.0 正式版；只有一个启动入口）；旧版启动区保留、
  设置可切换（新用户默认新版、老用户升级默认旧版）。人物模型动画预设与参数参考 Fold Craft Launcher
  （GPL-3.0）借鉴重写、未复制代码：「邦友的酒」= 坐姿抖动 + 匀速自转（0.75 圈/秒）+ 果冻压扁同一动画，
  无单独坐姿/旋转跳条目（与 FCL 一致，坐姿只在「邦友的酒」里，动画本身静音）；点击弹跳默认开
  （短按触发、瞬间压到 0.92 后阻尼弹簧回弹并允许过冲，阻尼 10、角频率 24 rad/s，1 秒截断；
  点击音效默认开可关）。长按人物模型弹出不透明设置面板。
- **插件系统（实验性，协议未冻结）与工坊 0 条**：独立插件应用在自己进程运行，可加主页卡片、改主题、
  打开独立页面、订阅事件、接管首界面（JSON / Python 写法）；API v2（28.9.0 正式版含） 可在各页面底部追加插件入口卡片（领域扩展为入口卡片、不接入宿主对应系统），下载镜像与启动参数钩子真进链路（高风险），密钥不经协议提供，
  启用需警告 + 锁屏验密，批准绑定签名指纹。**插件工坊当前为 0 条**（Starling Rust 版插件已下架、独立仓库已删除，维护者 2026-12-26 决定不内置；原移植插件与测试插件亦已下架、仓库已删除；官方 Python 支持插件未上架，本地预览自行构建示例工程）；已装旧插件升级自动回退默认主页
  并一次性提示卸载。工坊条目以 `plugins/listings/` 实际记录为准，不要承诺协议冻结。
- 默认主页 = **Cards**（主页卡片），数据 IO 线程加载 + 回前台刷新；主页数据有跨页面内存缓存（`HomeCardsCache`），
  回主界面先渲染旧内容再后台刷新，**不要**改回「每次重建就整页 Loading」
- **主页自定义 = 导入卡片**（维护者 2026-12 要求，**不要再加多页面 / 页面列表 / 独立的主页类型**）：
  主页类型只剩 空白 / 卡片主页（`HomePageType`）；用户自己的 Markdown 主页改成资讯区里的一张「导入卡片」，
  入口在 设置 → 基础设置 → 主页 →「管理资讯卡片」全屏页顶部的「从本地导入 / 链接导入」（`CustomHomeCardStore`）。
  导入成功生成一张卡片并固定排到资讯区最上方，卡片显示在「最近游玩的 4 个世界」下方；
  可拖动排序 / 隐藏 / 删除（删除只从主页移除，数据保留可加回；「恢复默认」不删导入卡片）。
  旧的 从本地加载 / 从网络加载 类型、主页编辑器、生成官方文档入口都已删除；
  老用户升级时 `CustomHomeCardStore.migrateLegacyHomePage()` 会把原有内容自动迁移成一张导入卡片。
- **每个设置项都必须有「人话」说明**：设置卡片要带 `summary`（中英成对），写清「是什么 / 开了怎样 / 何时该改」，
  不要只堆术语；新增设置时一起补文案。
- **AI 改设置要有说明可查**：`setting/SettingDescriptions.kt` 覆盖全部设置项的说明 + 类型 + 合法取值/范围 + 使用提示，
  AI 的 `list_settings` / `get_setting` 会带上，`set_setting` 值非法时列出合法值。**新增设置必须同步补进说明表**，
  否则 AI 只能猜（维护者明确反馈过这个问题）。
- `options.txt` 用真实键：`graphicsMode`(0/1/2)、`particles`(0/1/2)、`fov`(归一化)
- 返回导航递归下探最深层（修「下载页点返回直接回主界面」）


## 七、历史决定（避免反复讨论）

- **分支流程（维护者 2026-11 / 2026-12 要求，2026-12 补充）**：
  - **小型改动直接改 `main`**：文档修正 / 错别字 / 文案对齐 / 单行修复这类几十秒到几分钟能验证完的改动，
    不要再为它开分支，直接改 main、跑对应检查（Docs Check / Code Check）、push 即可；
  - **成规模的工作先开分支**：新功能、较大的 Bug 修复、重构、实验、会动到多个模块的改动，
    先开分支（命名如 `28.5.1` / `28.6.0`），跑通云端构建、维护者确认后再合并回 `main`；
  - 判断标准很简单：**这次改动要不要做长时间验证 / 需不需要维护者参与把关**。不然就别开分支。
- 26.x / 27.x / 28.0.x 都是内部迭代，**未单独对外发布**；对外只有 28.1.0 起（28.1.1 – 28.1.6 是预发行，28.2.0 起是正式线）。
- **预发行版一律保留在 Releases，不再删除**（维护者 2026-12 明确要求）：预发行 / 测试版发布后
  Release 与 tag 都留在页面上，不要为了「保持整洁」去删；只给正式版做正常迭代。
  历史上的 v28.4.1、28.2.2 / 28.2.3 / 28.2.4 曾按当时的要求撤回或删除，只作为历史事实记录，
  **以后不要再照做**。
- 曾经为了把「18 岁按钮禁用」「地区误放行」两个已修 Bug 打进包，**用最新 main 重发过同版本号的 v28.1.0**。
  以后遇到「线上包是旧代码」这种情况，同样处理：先等新构建绿 → 删旧 Release/tag → 用完整 SHA 重建。
- **CI 工作流（维护者 2026-12 要求重新拆分并保留）**：
  `docs_check.yml`（文档检查：中英成对 / 索引 / 坏链 / 用户文档无版本号 / i18n 同步）、
  `code_check.yml`（编译 + 单测，不打 APK，改代码几分钟出结果）、
  `commit_check.yml`（提交审议：密钥 / 超大文件 / 提交信息 / 作者）、
  `build_apk.yml`（main 或手动触发时打 APK）、`release_ci.yml` + `build.yml`（发布时打 Release 资产）、
  `website.yml`（官网双站部署）、`plugin_index_check.yml`（插件工坊上架校验）。
  这 8 个工作流**不要删**、不要合并成一个大工作流；脚本在 `.github/scripts/`，本地也能直接跑。
  冗余工作流已于 2026-12-26 删除：`starling_plugin.yml`（插件仓库已删除、不内置）、
  `build_clean.yml`（手动干净包，非编译/发版必需）、`cache_cleanup.yml`（GitHub 自动淘汰缓存）。
- 维护者要「正常维护、正常修 Bug、正常发版」，**不要**在标题、版本名、文档里加「LTS / 长期支持」这类标签。
- **所有文档一律严肃写实**（`README.md` / `README_EN.md` / `i18n` 各语言介绍页 / `docs/` / `meta/CHANGELOG.md` / `meta/HANDOFF.md` / `meta/HANDOFF_BRIEF.md` / `meta/THIRD_PARTY_NOTICES.md` / GitHub Release 说明）：不玩梗、不用颜文字 / 亚文化用语 / 段子；只写事实，不写预期；不能写不存在的功能，也不能把没修的写成修好了。
- **发版待办不再写进文档**，统一放在 Issue 里跟踪。<br>
  原先在仓库根目录另存过一份《下一次的更新内容》，维护者已要求**删除**：待办只在 Issue 里，别再加回仓库。
- **全架构发版（28.7.12 起，28.8.0 正式版沿用）**：发行版共 6 个资产——通用包 `ZyNova-<版本>.apk`
  （官网与介绍页只链通用包）+ arm64-v8a / armeabi-v7a / x86 / x86_64 分架构包（只在 Release 资产，
  功能相同、体积更小）+ `mapping.universal.zip`。28.1.1–28.7.11 曾只发一个通用版 APK，
  该旧口径已被全架构发版取代，不要再按「只发通用版」写文档或核对资产。
- **条款版本不跟应用版本**：`OnboardingState.CURRENT_LEGAL_VERSION` 是独立常量，见第二节。
- 测试分支用完即删（**已废止**）：28.1.1 的 `beta` / `beta-28.2` 当时已合并进 `main` 并删除；2026-12-24 起维护者定**所有分支都不删**（本地/远端/已合并/工坊 PR 分支一律保留，见顶部「Git 写操作」），不要再照旧做法删分支。
- **游戏目录固定为公共存储的 `ZyNova/.Minecraft`**（28.1.2 起用公共目录，28.1.3 起收进 `.Minecraft`；
  根目录只保留 `logs` 与 `.Minecraft`）。不做「首次选择后永久锁死」；
  老数据**强制迁移**（`GameDirMigration`，进主界面前全屏进度，搬完要点「下一步」），
  迁移必须先复制校验再删旧目录；中途被杀下次续传；**失败也不回退私有目录**（只在公共目录重试，
  且只回滚本次写入的文件）。
- **离线 / 第三方登录入口按界面语言显示**：中文展示，其他语言隐藏；只收入口不删账号。
- **CurseForge API Key 在构建期注入，不在应用内让用户填**：只经 CI Secret（`CURSEFORGE_API_KEY`）注入，
  本地可放 `.curseforge_api.txt` 或 `modules/ZalithLauncher/gradle.properties` 的 `curseforge_api_key`，
  最终编进 `BuildConfig.CURSEFORGE_API`；**值绝不入库**。CurseForge 条款对「随包分发内置 Key」有风险，
  维护者**已知并接受**；将来真被限流 / 封 Key，再改成引导用户自填（需要新增设置项），不要提前改架构。
  Key 缺失时 CurseForge 请求走 MCIM 镜像兜底，不会崩。
- **签名密钥不更换、证书指纹公开**：Release 与 Debug 共用 `modules/ZalithLauncher/zalith_launcher_debug.jks`
  （别名 `movtery_zalith_debug`，口令是上游公开默认值）；换密钥会让老用户无法覆盖安装，**不要动**。
  官方证书 SHA-256 指纹公布在官网下载页（website/src/config/releases.ts 的 FINGERPRINT，与 meta/official-signature.json 同值），跨版本稳定，不用每版重算。
- **「返回游戏」入口在顶栏「主界面」胶囊旁，任何页面都显示，不再放回底部悬浮胶囊**（28.5.5 起；28.5.4 曾在标题旁且只在主界面显示）：游戏在后台时点主界面任何「启动游戏」都等同
  「返回游戏」（只拦 `LaunchGameViewModel.tryLaunch`，**不要**拦快速加入服务器 / 存档）；`VMActivity` 会话存活判断
  继续用心跳 + `:game` 进程，不要改回只靠进程 importance。
- **「按键布局」是设置左侧栏的一级入口**（28.5.4 起）：从「高级设置 → 操作与按键」拆出后，高级设置里不要再放同一个入口。
- **游戏内「多人联机」是游戏内全屏页**（28.5.4 起，和音乐播放器同思路）：不再把启动器切到前台，
  `MainActivity` 的 `EXTRA_OPEN_MULTIPLAYER` / `onNewIntent` 跨进程入口保留但游戏菜单不再使用。
- **关于页不显示吉祥物**（28.5.4 起，维护者要求删除「无聊的克林」）；不要加回。
- **启动完整性校验（防盗版，28.5.8 起）**：`utils/security/IntegrityHooks.kt` 在启动页 / 主界面 / 游戏进程 / AI 初始化 /
  Application 里分散调用；本地比对签名证书 SHA-256，异步再与 `meta/official-signature.json`（GitHub raw）核对。
  指纹拆成三段编码存放、URL 也编码，**不要把指纹/URL 改回明文**；`meta/official-signature.json` 必须与签名证书一致。
  校验失败会拉起 `PiracyWarningActivity`（全屏红、20 秒倒计时、立即退出、官方 GitHub 链接）并结束相关进程。
  **只对官方包名 `com.zynova.launcher` 做硬拦截**：换包名的 fork / 自编译不拦（GPL 允许修改再分发）；
  干净构建开关 `-PdisableIntegrity=true` 仅供维护者自用，默认 false，不得随正式包分发。
  这是提高改包成本，不承诺不可破解；**不要因此改签名密钥**。
- **维护者本机交付（2026-12 要求）**：每次更新后只把「无防盗版全量源码 + 说明.txt」放到维护者手机下载目录，
  **本地只保留这两个文件**，干净 APK / 测试包 / 链接页等其他文件都不要留；
  带防盗版的正式 APK 由维护者自行从 Releases 下载；任何测试类包都不上传 Release。
  详见 HANDOFF「维护者本机交付与纯净包」。
- **联机页底部模式 = 陶瓦 / PCL / 红石 / 樱花**（28.5.4 起，`MultiplayerMode`）：PCL 复用陶瓦内核
  （`terracotta/PclNodeList.kt` + `PclLinkSection`，内核支持 PCL2CE / Scaffolding 房间码）；红石是纯 Kotlin 的
  Hongshi relay 隧道（`game/link/hongshi/`，实验性）。两者都**没有经过双端真机互通验证**，
  文档、Release 说明和 UI 文案都不要写成「已验证可用」；协议/服务变更时先看
  `meta/research/pcl-link.md` / `meta/research/hongshi.md` 再改。

