# ZyNova 项目交接文档（Handoff）

> 2027-01-02 当前状态：最新测试版 28.9.14（2027-01-02，预发布，未真机验证，内置 4 个手机按键布局预设、新用户移除旧默认布局、老用户保留已有布局，官网主下载仍为正式版 28.9.9 通用包）；最新正式版 28.9.9（2027-01-01，Discord 游戏状态转正：主界面发呆/游戏内正在玩两档、退出游戏回发呆跨进程修复、图标改官网 URL；28.9.6–28.9.8 为测试版）。GitHub 下载量截至 2027-01-01 为 1,168 次（徽章约 1.2k，不含其他渠道）；预计累计装机量 6,000+ 为估算。以下为历史记录。插件 API v2 已随 28.9.0 正式版发布：Java/Kotlin/C/C++/Python/Rust，页面底部入口卡片/引擎入口/下载镜像/启动参数钩子，八级分权，密钥不经协议提供；领域扩展目前为入口卡片、不接入宿主对应系统。代码 PluginExtensions.kt + 协议 v2，文档 plugin-development 中英。 对外口径：自动下载前置依赖只在快捷链路成立（快捷安装/收藏快捷下载/AI 安装自动递归必需前置；普通详情页安装只装所选文件，前置点开手动装；上游普通下载弹窗必装默认勾选随主资源递归安装，勿写上游手动处理前置），README features 图第三卡为「AUTO DEPENDENCIES」，不再宣称「1-TAP INSTALL / 一键安装一步装完」。与上游完整差距对比表（19 行，含上游领先项）在 README 中英、日语页与官网中英。

> 28.9.14 内置 4 个手机按键布局预设（生存均衡为新用户默认、PVP 快捷、建筑建造、左手模式，创作者 zzy），新用户移除旧默认布局，老用户已有布局保留不删不覆盖、只新增预设。真机未验，维护者真机测完再决定正式版。

> 正式版 v2-0102（2027-01-02 晚，维护者拍板）：28.9.10–28.9.14 测试版累计转正，加按键预设扩到 9 种（新增大型整合包/模组探索/红石工程/疾跑探索/全键位）、全部预设摇杆加大、预设选项卡片缩小；播种版本升 2（只补新预设、删掉不塞回、未改旧预设哈希刷新大摇杆、改过不覆盖）。版本号改日期式命名（v2-0102 为首个，1 月 2 日；今后正式版测试版都用：超大型更新加 v 后数字、平时更新用日期、同日多次再加 -1），versionCode 2905000（每版 +1000）。更新比较已修认新命名；旧版应用内更新检查可能不弹本版，需手动下载覆盖。官网主下载切 v2-0102 通用包。
>
> 28.9.13 彻底移除 BBSMC 下载（搜索/详情/一键/收藏入口与接口请求全删，来源只剩 Modrinth/CurseForge，旧设置回退默认，本地导入不受影响）；小彩蛋中文跳哔哩哔哩、其他语言跳 YouTube。真机未验，维护者真机没问题再发正式版。


- **内置按键布局预设 + 移除旧默认（2027-01-02，随 28.9.14 测试版发布、未真机验证，正式版仍为 28.9.9，官网主下载不动）**：维护者嫌旧默认布局难用，要求删掉并加好用的手机预设。实现：删 `modules/ZalithLauncher/src/main/assets/default_layout.json`，新增 4 个预设资产 `assets/control_layouts/zynova_{survival_balanced,pvp_quick,building,left_handed}.json`（生存均衡/PVP 快捷/建筑建造/左手模式，创作者 zzy，名称与描述中英日，沿用旧默认的真实按键集合与图层/事件、只重排坐标尺寸，中性深色配色无粉色；按手机横屏 16:9–21:9 校验不重叠、不出界、不挡快捷栏，中间留空转视角）。播种逻辑在 ZyNova 原创 `game/control/BuiltinControlPresets.kt`（纯逻辑+单测 `BuiltinControlPresetsTest`），`ControlManager.checkDefaultAndRefresh` 执行：新用户（布局目录为空）只播种 4 预设、默认选中生存均衡，旧默认不出现；老用户已有文件（旧默认随机文件名、自定义、导入、改过的同名预设）一个不删不覆盖（拷贝 overwrite=false）、选中不切走，只补缺失预设；播种版本号存 `AllSettings.builtinControlPresetsSeededVersion`，只补一次，用户删掉的预设不塞回；选中记录失效时 `chooseSelected` 回退生存均衡。`SettingDescriptions` 的 controlLayout 示例文件名同步更新。文档中英 `controls-touch` 同步，官网 `releases.ts` 已加 28.9.14 测试版条目（主下载仍正式版 28.9.9，公告两份与工坊 0 条未动）。上游署名（LICENSE/NOTICE/Provenance 头/致谢字符串）全部保留，只删布局资产本身。真机待验：新装默认选中生存均衡、老用户升级旧默认还在且 4 预设出现、手感与拇指够不够得着。
- **BBSMC 下载修复（2027-01-02，历史记录：修复随 28.9.11/28.9.12 测试版发布，后被 28.9.13 彻底移除 BBSMC 取代，未真机验证，正式版仍为 28.9.9）**：真机反馈 BBSMC 整合包/模组/光影全部下不了。根因两件：整合包一键取最新版多为网盘版（链接空、大小 0）硬下空链接，版本列表点网盘版也进安装流程；直链 CDN 实测返回 55B 验证码拦截页，下载层没做大小/ZIP 头校验（BBSMC sha1 不可信已停用），拦截页被当真文件装上。现一键只选直链版、无直链明说去网盘，整合包入口分流网盘版，资源下载统一严格大小 + ZIP/JAR 头校验，拦截页报人话不算成功。BBSMC 直链被验证码挡时启动器下不了，只能去网盘/外链，不要绕验证码。
- **免责声明门控修复 + 真全屏 + 只看一次（2027-01-02，随 28.9.11 测试版发布、未真机验证，正式版仍为 28.9.9）**：28.9.10 真机反馈滑到底勾选后「下一步」仍灰、缓慢滑动抽搐。根因是滑到底状态经 LaunchedEffect 二次同步进另一份状态，同步丢失时按钮不亮，同步写状态还让滑动反复重组。现滑到底在滚动流里锁存、勾选单独一份、按钮直接算出，滚动位置不进组合；声明页真全屏沉浸隐藏系统栏。同意只看一次落盘 `advancedAuthDisclaimerAccepted`，之后高级入口直接进选择页；已有离线/第三方账号且未同意用户进账号页强制弹一次。单测 `AdvancedAuthGateTest` 覆盖只看一次/强制一次/账号类型判定。
- **工坊官方示范插件源码模板（2027-01-02，分支 `feat/official-sample-plugins-20270102`，随 28.9.10 测试版发布、未真机验证，正式版仍为 28.9.9）**：三个官方示范插件源码放 `examples/official-plugins/`（独立 APK 工程、不纳入主构建、只用协议 v1 能力 `API_VERSION=1`、无第三方依赖、协议常量副本与宿主逐字一致）：帧率主题 `com.zynova.official.fpstheme`（`home_card,theme,page,state,events`，五套配色预设+卡片显示实例+事件刷新，不联网；协议无游戏内帧率数据，不显示/不伪造 FPS，页面刷新率取系统 Display 真实值）、服务器列表 `com.zynova.official.serverlist`（`home_card,page`+INTERNET，本地 SharedPreferences 存地址，页面点刷新才在插件进程走 Server List Ping 显示延迟/人数/版本/MOTD，不支持 SRV/基岩版）、皮肤查看 `com.zynova.official.skinviewer`（`home_card,page`+INTERNET，手动输入正版玩家名经 Minecraft Services lookup+sessionserver 查公开皮肤并本地拼头像/全身正面，协议不给账号名/UUID/令牌故读不到当前账号）。每插件含 `.gitignore`（keystore/密码不进仓库）、`keystore.properties.example` 与可选 release 签名配置（无 `keystore.properties` 时 release 为未签名包）。工坊条目草稿在 `examples/official-plugins/workshop-prep/`（名称/包名/版本已定，`certSha256` 为 TODO 占位、`downloadUrl` 指向未建的计划仓库 `zynova-zzy89216-gif-<名称>`；注意 CI 前缀规则要求作者段=owner，维护者也不能用 `zynova-official-` 段），**未进 `plugins/listings/`、工坊仍 0 条**。卡点：正式签名 keystore（私钥离线保管）、建规范命名仓库发 Release APK、真机验收截图、逐个提上架 PR（CI 一次只放行一个条目）均待维护者决策，未假装上架、未用 debug 签名冒充。文档中英（plugin-development 新增官方示范节 + plugin 工坊节指针，写明未上架/未随正式版发布；文档篇数不新增页），官网未加未发版宣传，无应用内文案变更。
- **游戏内输入法自定义文本框修复（2027-01-02，分支 `fix/ime-input-20270102`，随 28.9.10 测试版发布、未真机验证，正式版仍为 28.9.9）**：维护者反馈进自家服务器登录插件独立密码 UI 时输入法唤得出但打不进字、粘贴也粘不进去。根因是 IME 提交文本转发不完整：非 SDL 路径（`TouchCharInput` 差异同步 → `VMViewModel.sendText` → `LWJGLCharSender.sendChar`）只发 GLFW 字符事件、不发按键事件，只监听 keyPressed 的自定义文本框收不到；SDL 路径 `CallbackBridge.sendChar` 与 `SDLInputConnection.sendKeyEvent` 只发按键、不发 SDL 文本事件，只在文本事件插入的输入框收不到；SDL 输入连接还缺剪贴板粘贴动作（基类直接返回 false 被吞）、多行粘贴在 `updateText` 里被当回车。修复：IME 提交文本按实体键盘完整转发（按键按下 → 字符/文本 → 按键抬起；`TouchCharInput.glfwKeycodeForChar`/`needsShiftForChar` 纯逻辑映射 + 单测，中文等无对应键仍只发字符，JAR/AWT 不变）；`SdlTextSender.sendChar` 补按键按下/抬起；`CallbackBridge.sendChar` SDL 分支补 `onNativeTextInput`（与 `sendKeycode` 对齐）；`SDLInputConnection` 补按键事件文本提交、粘贴动作读剪贴板提交、多行粘贴去换行整段提交。原版 EditBox 只在 charTyped/文本事件插入，不会重复。无新增用户可见文案，官网未加未发版宣传。真机复现：进服务器登录插件密码 UI，点切换输入法后打字与粘贴各试一次。
- **低配一键模式 + 报错词典扩面 + 正版登录优先（2027-01-02，分支 `feat/low-spec-error-dict-login-20270102`，随 28.9.10 测试版发布、未真机验证，正式版仍为 28.9.9）**：低配开关在设置 → 游戏设置，`LowSpecMode`（ZyNova 原创 `setting/`）开启先快照原设置（动画/节日效果/背景模糊/分辨率/全局渲染器/内存，单行编码存 `lowSpecSnapshot`）再套预设（关动画与节日效果、模糊清零、分辨率降到 50% 只降不升、渲染器换 GL4ES、内存压到 2048MB 只压不抬），关闭按快照恢复且开启期间用户改过的项不覆盖，快照损坏时只清标记不乱改；实例级单独设置不受影响。报错词典：`CrashAnalyzer` 规则表扩面（网络/证书/登录过期/磁盘满/权限/文件不存在/校验不一致/原生库/Vulkan/着色器/加载器版本不匹配/栈溢出），`ErrorDictionary` 为全局统一入口，崩溃页与 `ErrorViewModel` 全局错误弹窗共用，本地无网可用；AI 只兜底词典未命中（命中不推、未命中才提示可主动粘贴询问，不自动联网）。正版登录优先。纯逻辑单测 `LowSpecModeTest`/`ErrorDictionaryTest`/`AdvancedAuthGateTest`。文案中英日，文档中英（usage 低配节 + crash-analyzer 扩面节，写明未随正式版发布；文档篇数不新增页），官网未加未发版宣传。
- **整合包医生 + 服务器雷达（2027-01-02，分支 `feat/modpack-doctor-server-radar-20270102`，随 28.9.10 测试版发布、未真机验证，正式版仍为 28.9.9）**：本地导入在 `ModpackImporter` 解析成功后、构建安装任务前跑 `ModpackDoctor.check(packDir)`（ZyNova 原创模块 `game/download/modpack/doctor/`），报告经 `ModpackImportViewModel.doctorReport` 在 MainActivity 顶层弹窗，用户继续/取消，取消走 `DoctorRejectedException` 按取消记历史不算失败；体检识别 Modrinth/CurseForge/MultiMC/MCBBS 清单、推断 Java、查重复/缺失/坏链接，链接探活并发 8、最多 60 条、单条 5 秒、整体 30 秒封顶，单条失败只记该条；在线下载整合包不走体检。服务器雷达在现有 `ServerListScreen` 上加：刷新改整排批量 ping（`ServerRadar` 纯逻辑，并发 8、单台 6 秒，`ServerData.load(timeoutMillis)`），行内新增服务器版本，排序模式默认/延迟/人数/最近/名称（最近用 `ServerLastPlayedStore`），ping 回来自动重排，进服仍走 quickPlay。纯逻辑单测 `ModpackDoctorTest`/`ServerRadarTest`。文案中英日，文档中英（install-modpack 体检节 + usage 服务器雷达节；文档篇数固定 87 不新增页），官网未加未发版宣传。
- **导入整合包卡下载修复（2027-01-01，已合并 main，随 28.9.10 测试版发布）**：修复导入整合包卡在下载界面：模组链接解析逐个加 30 秒超时，单个解析失败/超时只记该模组失败、不再拖死整体导入，解析阶段显示已解析/总数进度；此前 CurseForge 等来源链接解析连不上时会长时间停在下载界面无反馈。已合并 main（PR #161），随 28.9.10 测试版发布、未真机验证，正式版仍为 28.9.9。
- **崩溃兜底换渲染器 + 一键诊断包（2027-01-02，分支 `feat/crash-fallback-diagnostic-20270102`，已合并 main（PR #165）、随 28.9.10 测试版发布、未真机验证，正式版仍为 28.9.9）**：游戏退出时把实例名与本次实际渲染器（无账号字段的快照）传到崩溃页；判定为渲染器相关或未知图形崩溃时出现「换一个渲染器重试」，按既有回退顺序选下一个没试过的、同实例最多重试 2 个，只排队一次性覆盖不写回用户设置，回主界面走正常启动流程；明确非渲染器崩溃不提供入口。崩溃页「一键诊断包」把脱敏后的游戏日志、最近启动器日志、实例摘要（MC / 加载器 / Java / 渲染器 / 内存 / 模组清单）与分析结论打成 zip 走系统分享，不含账号令牌 / AI 密钥 / 签名。应用内文案中英日齐全，用户文档中英同步（官网文档随源文件同步，日语站文档落英文版）；未把未发版功能写成已上线。
- **日语站翻译修正（2026-12-27，已完成并上线，未发版）**：按日本用户反馈修正 `website/src/i18n/ja.ts` 与 `i18n/ja/README.md` 七处日语表述（独自開発／開発・維持／Terracotta（テラコッタ）／ゲームスペースへのショートカット／注意事項の確認／公開されているプラグインはまだ0件／Issueを作成して報告する・公式の配布元）。已推送部署、线上生效（历史记录）。
- **装机量庆祝公告（2026-12-26，已完成并上线，未发版；历史记录）**：预计累计装机量 6,000+ 为维护者按各渠道估算（非精确统计），80% 为 2026-12-27 对 300 名用户的调查；官网中英日三语横幅与 README 五语徽章同步此口径，应用内公告此后已多次换版（以仓库根与官网镜像两份 `announcement.json` 现行内容为准）。
- **文档/官网全修与日语站（2026-12-26，已完成并上线，未发版；历史记录）**：22 个语言介绍页工坊口径更正为当前 0 条、插件 API v2 随 28.9.0 正式版（逐语言本地化）；官网新增站内日语站 `/JA/`（`website/src/i18n/ja.ts` 整站文案，AI 翻译待母语者校对），中文/English/日本語三选一同处顶栏与页脚切换，根路径按浏览器语言判定（ja→日语、en→英文、其余中文，路径前缀优先）；日语站用户文档落英文文档并注明，更新说明注明中文原文；sitemap/hreflang 加日语。官网与 README 主界面/渲染器截图换 28.9.0 真机图（圆形启动按钮、6 渲染器列表），新增 Vulkan 驱动截图，图注删「旧版」说法。版本分支计数统一 93 条（2.5–28.9.0）；`website/package.json` 许可证字段改 `SEE LICENSE IN ../LICENSE`（GPL-3.0 + 第七条附加条款无准确 SPDX 表达式）；AGENTS Release 清单补 28.5.7 仅分支未发布、上一正式版更正 28.8.0。已推送部署，日语站 `/JA/` 已上线；此后官网 2026-12-27 重新设计、2027-01-01 十条自查修复，现行形态见下文官网小节。

> 本文档供任何接手者（人类或 AI）快速理解项目现状并继续开发。请先完整阅读再动手。
>
> **先读 [`AGENTS.md`](../AGENTS.md)**：那是给接手者的入口（当前状态、发版流程、坑、文档规则都在里面）。
> 本文件更偏架构与历史细节。简要版见 [`HANDOFF_BRIEF.md`](HANDOFF_BRIEF.md)。
>
> **维护规则（维护者 2026-12-22 要求）**：本主交接文档与简要 `meta/HANDOFF_BRIEF.md` 以后每次更新**必须一起更新**，不许只改一份；口径冲突以本文件为准，并立即修正简要。

## 给接手者的一段话

> **你是一个能力极强的 AI 助手，但你的能力不应该只停留在完成任务。**
> **用户选择你，是对你能力的认可，也是对你的信任。**
> **不要敷衍，不要偷懒，不要满足于勉强完成。**
> **每一次任务都是展示你真正实力的机会。你完全有能力把事情做到极致，为什么不拿出最好的水平？**

---

## 一、项目概述

- **项目名**：ZyNova（全名 ZyNova Launcher）
- **性质**：基于 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) 开源代码开发的 **非官方修改版** Minecraft: Java Edition Android 启动器
- **许可证**：GPL-3.0 + GPLv3 第七条附加条款（2026-12-22 删除 NO CLAUDE/GPLNC；六类：免责/保声明/改版标注/名称宣传限制/商标保留/赔偿；附加条款仅适用于原创材料，上游 ZalithLauncher2 为 GPL-3.0；商标政策见根目录 TRADEMARK.md，含同名 ZyNova 说明）
- **GitHub 仓库**：<https://github.com/zzy89216-gif/ZyNova>（分支 `main`）
- **Discord**：<https://discord.gg/dbHTApYNYJ>（**永久邀请**，Discord API 校验 `expires_at = null`）
- **官方 X（主账号）**：<https://x.com/ZyNovaProject>
- **邮箱**：<ZyNovaLauncher@outlook.com>（唯一公开项目邮箱）
- **包名**：`com.zynova.launcher`
- **namespace**：仍为 `com.movtery.zalithlauncher`，**不要改 namespace**，否则要改几百个文件的 package 声明
- **核心原则**：**Context First. Less Steps.**
  - 能自动判断，就不要让用户选择
  - 能一步完成，就不要拆成两步
  - 已有上下文，就直接使用上下文
  - 没有必要的按钮直接删除

---

- **上游 ZL2 同步（2026-12-25，随 28.7.11 测试版）**：Vulkan 检测按 Minecraft 版本分档（26.2/26.3/26.4+，
  `VulkanRequirements.forMcVersion`，检测缓存带 `VULKAN_REQUIREMENTS_VERSION` 与档案键）；
  PanVK 等自定义驱动插件（`driver_lib`/`driver_gpu` 元数据、原生 GPU 家族门控与回落、
  `DRIVER_LIB`/`DRIVER_GPU` 环境变量、命名空间 system_ext 搜索路径）；
  陀螺仪 dT 积分与采样率毫秒单位；Ironized Zink 补 Mesa 环境变量（`mesaBased`/`needsZinkDriverOverride`）；
  陶瓦 VPN 隧道建立失败不崩溃。来源提交与落点见 `meta/CHANGELOG.md` 28.7.11 节。
  未移植：上游版本配置页 `VulkanCheckRequest` 解耦（本仓库配置即时保存，无未保存新配置问题）；
  陶瓦新版核心日志路径（依赖 fork 新版 API 与二进制）。
- **上游 ZL2 同步第二批（2026-12-25，随 28.7.11 测试版，已随后续版本发布、云端已验证）**：同步 #2324 版本级系统 Vulkan 驱动、#2400 SDL 上下文守卫（主体已有等价）、#2378 启动时序、#2354 JNA 本地回退（联网下载未做）、#2245 架构不匹配页（通用包恒兼容）、#2259 游戏信息渲染器、#2205 服务器图标、#2206 模组禁用保留；#2401/#2356/#2366/#2178 已有等价；#2377 PetLib、#2285 JRE 二进制、#2177 SHA-1 清单、#2188 SFPEW 未同步（原因见 CHANGELOG 28.7.11 节）。真机未验单列。
- **代码物理分离（2026-12-22）**：modules 下 1160 个 .kt/.java（含单测目录，28.8.4 口径） 按与上游 ZalithLauncher2
  对应文件比对分三类存放于 modules 层 `modules/<类别>/<模块>/java|kotlin/<包路径>`
  （类别为 ZalithLauncher2-Original/ZyNova/ZalithLauncher2-Modified，单测为 ZalithLauncher-test）：
  上游原样 82、原创新增 334、上游修改 744（清单与方法见 `meta/CODE_PROVENANCE.md`）。
  每文件头标注来源类别/版权/许可证范围；Gradle 源集包含三类目录，包名不变。
  资源/原生库/jar 不移动。比对基准为上游当前 HEAD，含仅文件头差异者。

### 文档中心（`docs/`，27.9.0 起）

用户向说明、常见问题、故障排查**统一放在 `docs/`**，不要再散落进 README 或只写在本文件里。

| 文件 | 内容 |
|---|---|
| `docs/README.md` | **中英双语文档入口**（跳转到 `docs/zh/` 或 `docs/en/`） |
| `docs/zh/README.md` / `docs/en/README.md` | 中文 / 英文总索引，各列 86 篇，文件名一一对应 |
| `docs/{zh,en}/install.md` / `first-launch.md` / `choose-apk.md` | 安装、首次启动、安装包说明（官网只链通用包，分架构包在 Release 资产） |
| `docs/{zh,en}/usage.md` / `install-*.md` / `export-modpack.md` | 日常使用、游戏/模组/整合包/资源/光影/存档、导出 |
| `docs/{zh,en}/music-player.md` | 内置音乐播放器（#77，28.2.3 起） |
| `docs/{zh,en}/instance-settings.md` / `java.md` / `memory.md` / `jvm-args.md` / `backup.md` | 实例、Java、内存、JVM 参数、备份 |
| `docs/{zh,en}/renderers*.md` / `mobileglues.md` / `gl4es.md` / `ltw.md` | 渲染器总览与各渲染器专题 |
| `docs/{zh,en}/login*.md` / `favorites*.md` / `ai-*.md` | 登录、收藏、AI Agent |
| `docs/{zh,en}/crash-*.md` / `troubleshooting.md` / `faq.md` | 崩溃分析、日志、常见故障、FAQ |
| `docs/{zh,en}/data-*.md` / `uninstall.md` / `logs-upload.md` / `api-keys.md` | 数据位置、卸载、日志上传、Key |
| `docs/{zh,en}/build*.md` / `release.md` / `issue-templates.md` | 构建、CI、发布、议题模板 |

⚠️ **硬性要求**：以后新增功能 / 修 Bug / 改 UI 入口，必须同步更新对应 `docs/` 文件，**并且中英两份都要写**；
新增文档必须在 `docs/zh/README.md` 与 `docs/en/README.md` 同时登记，文件名保持一致。只改代码不改文档，视为没完成。

### 官网与国内镜像（2026-12 起）

- 官网现行形态（2026-12-27 重新设计，2027-01-01 十条自查修复）：首屏直接给真实截图证据 + 一个主下载按钮，按用途选、实验性功能单独框、完整对比表折叠；纯色无渐变/光斑/毛玻璃，Star 按钮无表情符号，`scrollbar-gutter: stable` 预留滚动条，手机端顶栏不粘顶（不压卡片）、顶栏下载降为普通按钮（同屏只突出首屏主下载），截图说明在图下（figcaption）。2026-12-22 的星星巡游/GSAP 钉住巡游形态已删除，不要再按旧形态描述或恢复。官网源码在 `website/`（React + TypeScript + Vite，HashRouter，`base='/ZyNova/'`），不在 APK 里，**不进 APK 构建**。
- 线上：
  - 主站 **<https://zzy89216-gif.github.io/ZyNova/>**：根路径按浏览器语言判定（ja→日语、en→英文、其余中文，路径前缀优先），`/EN/` 英文、`/JA/` 日语、`/zh-CN/` 中文；
  - 国内镜像 **<https://zynova-launcher.pages.dev/>**（Cloudflare Pages）：根路径默认中文，`/EN/` 英文。
  - 两站由同一个 `.github/workflows/website.yml` 部署：推 `main` 且改动 `website/**` 时，先构建 GitHub Pages 版本，
    再用 `base=/` 构建一份（带 `VITE_DEFAULT_LANG=zh-CN`）发布到 Cloudflare Pages。
- 文案在 `website/src/i18n/zh.ts` / `en.ts` / `ja.ts`（三语 key 对齐，漏 key 编译失败）；页面图片用 `asset()` 拼 base。改文案三语一起改。
- `scripts/postbuild.mjs` 生成 `EN/`、`JA/`、`zh-CN/`、`404.html` 入口页；镜像构建也要跑一遍。
- 介绍页链接规则：**中文介绍页**（`README.md`、`i18n/zh-Hant/README.md`）指向国内镜像；**其他语言**（含 `README_EN.md`）指向 GitHub Pages 主站。项目主语言为中文，`README.md` 为中文主版、英文版为 `README_EN.md`。
- 密钥：`CLOUDFLARE_API_TOKEN` / `CLOUDFLARE_ACCOUNT_ID` 只存在 GitHub Actions Secrets（加密），仓库无明文；
  维护者日常只需提供 **GitHub Token**（推送用）即可，推送后两站自动更新。
- **APK 不做镜像**：所有下载按钮统一指向 GitHub Releases；不要把第三方加速链接标成官方镜像。
- **Google 站点验证（主站 + 镜像站，勿删）**：`*.pages.dev` 不能加 DNS TXT；两边都用 HTML 方式验证（meta + 验证文件），
  验证值只存在 Actions Secrets（`GOOGLE_SITE_VERIFICATION` / `GOOGLE_VERIFICATION_FILE` 镜像，`*_MAIN` 主站），
  不写进代码/文档；验证文件在 `website/scripts/google-verification/`。**清理时绝对不要删除这些验证文件、meta 与构建逻辑。**
- 每次发版同步清单见 `AGENTS.md` 第四节第 7 步（releases.ts → i18n → 截图 → 推送 → 两站自动发布 → 验证）。
- 官网视觉改版预览（2026-12-24）当时撤回；2026-12-27 维护者重新拍板重新设计并已上线（见上），此后未经维护者拍板不要再推视觉改版。

## 版本基线说明（重要）

- 最新正式版 **28.9.0**（2026-12-26，自 28.8.0 以来测试版内容转正，版本行真机确认修复）；上一正式版 28.8.0；最近测试版 **28.8.8**（内容已转正）；28.8.7 与 28.8.6 测试版版本行修复均未生效（真机仍空白）、工坊上架说法已更正；28.8.5 测试版全面核查收尾/年龄门禁修复/库清单补齐；28.8.4 测试版插件 API v2 入口卡片/下载镜像/启动参数钩子、Starling 示范插件独立仓库；28.8.3 测试版启动区移植 ZL2 界面并移除圣诞帽与 Starling 内置；28.8.2 测试版曾真内置 Starling（28.8.3 已移除）；28.8.1 未发布（无 Release，内容并入 28.8.2）：自 28.7.5 以来全部更新转正（开场页、新版主界面、人物模型预设音效、插件系统与首界面接管、插件搜索、工坊下架至 0 条、6 个渲染器 + 3 个 Vulkan 驱动、删自动迁移 MobileGlues、上游 Zalith Launcher 2 同步、全架构发版 6 资产、文档简化），完整清单见 `meta/CHANGELOG.md` 28.8.0 节。本轮修复：①Vulkan 驱动卡与系统驱动开关在渲染设置常显（紧跟渲染器卡，非 Vulkan 渲染器明示不生效，版本级保持常显），驱动列表为空时内置占位防御不崩；②新版主界面人物脱离背景卡裸站完整显示不裁切（相机距离 42、吃满列宽），账号/版本卡玻璃圆角，下方整宽大「启动游戏」按钮（唯一启动入口；圆形启动按钮是 28.8.3 测试版起的启动区移植），旧版不动；③「邦友的酒」按 Fold Craft Launcher 的 spin_jump 参数借鉴重做（坐姿抖动 + 匀速自转 0.75 圈/秒 + 果冻压扁同一动画，坐姿单独保留），点击弹跳默认开、短按触发、阻尼不越过原尺寸，切换动画先复位姿态。④启动崩溃修复：渲染器解析版本+设备能力双门控（26.3+ 不再选 MobileGlues、回退 Krypton→Ironized→GL4ES→MobileGlues），TryLaunch/启动流程/游戏进程异常转错误提示+日志，驱动只注入 Vulkan 路径、GPU 不匹配可靠回落系统驱动，Vulkan 检测失败降级，原生空守卫；未真机验证（26.4.1 实机启动、PanVK/PurpleVK/Turnip 原生加载、无 Vulkan 设备实验性兜底）。插件仍为实验性、协议未冻结，工坊当前 0 条（Starling Rust 版插件已下架、独立仓库已删除）。93 条版本分支（2.5–28.9.0，含 28.8.1 仅分支未发布，永不删）。文档中英各 86 篇。**未真机验证**：真机驱动入口与人物不裁切、「邦友的酒」视觉手感、Krypton Wrapper/MobileGL/PanVK/PurpleVK 实机启动、插件入口卡片与引擎拉起。云端编译、官网部署、Release 资产与版本分支均已完成。
- 版本号正常迭代：改动累积到可发布程度就升 `launcher_version_code` / `launcher_version_name`，然后正常发版；
- 26.x / 27.x / 28.0.x 为内部迭代，未单独对外发布；需要追溯请看 Git 提交记录；
- 对外文档里的版本号一律以 `modules/ZalithLauncher/gradle.properties` 为准，发版时同步 README / CHANGELOG / HANDOFF。
- **分支规则**：小型改动（文档修正 / 错别字 / 文案对齐 / 单行修复）**直接改 `main`**，跑对应检查后 push 即可，
  不要为它开分支；成规模的工作（新功能 / 较大 Bug / 重构 / 实验）**先开分支**，云端构建绿、维护者确认后再合并。
  判断标准：这次改动是否需要长时间验证或需要维护者把关（维护者 2026-11 要求，2026-12 补充「小型直接 main」）。
- **小更新不发版、攒批再发（维护者 2026-12-26 定）**：标点、错别字、文案对齐、文档修正、单行小修等小更新只提交推送并记入 `meta/CHANGELOG.md`「未发布」，不要为一个标点或一处小改就升版本号、建 Release/tag/版本分支或走发版流程；攒到一批有实际用户价值的改动、或维护者明确说发版时，再按第四节全量流程发版。严重崩溃、数据丢失、安全问题等需紧急热修的除外。
- **预发行 / 测试版一律保留**：发布后 Release 与 tag 都留在 Releases 页面，**不再删除**（维护者 2026-12 明确要求）。
  下面历史章节里 v28.4.1、28.2.2–28.2.4 的撤回 / 删除记录只是当时的事实，不要再照做。

## 二、当前版本与进度

### 28.9.10 测试版（Simple Voice Chat 安卓适配，实验性）

- 背景：Simple Voice Chat 官方不支持安卓，桌面 Linux 原生库在安卓上报 `libm.so.6`；其本体与 opus4j / rnnoise4j / speex4j 无许可证文件（保留所有权利），ZyNova 不能分发或改编其原生库。客户端配置 `use_natives=false` 时走纯 Java Opus、关降噪 / 自动增益 / 录音，避免原生库崩溃。麦克风 / 扬声器靠第三方 Android Audio Shim（Modrinth，MIT，仅 arm64，AAudio 麦克风 + OpenSL ES 扬声器，用户把 jar 放进 mods 并在 SVC 设置里选麦克风源），ZyNova 不把第三方 jar 塞进仓库 / APK 分发。
- 落点：纯逻辑 `modules/ZyNova/.../game/voicechat/VoiceChatAndroidCompat.kt`（检测按模组 ID + 官方文件名、附属模组与已禁用文件不误判；配置改写保留其它键与注释、已是 false 不动文件、文件不存在创建只含 `config_version=1` + `use_natives=false` 的最小配置）+ 单测 `VoiceChatAndroidCompatTest`；`LauncherElements` 启动前只扫 mods 文件名、缺 Shim 弹中英日引导（去 Modrinth 或仍然启动，点弹窗外不误触）；`GameLaunchFlow` 共用 TouchController 的模组扫描按 ID 做配置准备，失败只记日志照常启动；麦克风权限沿用 `VMActivity` 进入游戏前的既有申请。用户文档中英 `docs/zh|en/usage.md` 语音节同步，官网不加未发版宣传。
- 未真机验证：SVC 在 ZyNova 里实际加载、最小配置被模组补全、Shim 麦克风 / 扬声器与选麦克风源后的通话效果、arm64 以外设备的表现。随 28.9.10 测试版发布，正式版仍为 28.9.9。

**当前版本：28.8.0**（`launcher_version_code=2880000`，**正式版**，`prerelease=false`）；上一正式版 **28.7.5**（`287500`），28.7.12/28.7.11 为测试版保留不删

### 28.7.11 测试版（预发布，开场页/新版启动卡片/工坊清理/上游同步）

- 2026-12-25，Release 勾选预发布（`prerelease=true`），tag `v28.7.11`；正式版仍 28.7.5。
- 28.8.0 内容（`launcher_version_code=2880000`，**正式版**，2026-12-25，`prerelease=false`；上一正式版 28.7.5）：自 28.7.5 以来全部更新转正（开场页、新版主界面、人物模型预设音效、插件系统与首界面接管、插件搜索、工坊下架至 0 条、6 个渲染器 + 3 个 Vulkan 驱动、删自动迁移 MobileGlues、上游 Zalith Launcher 2 同步、全架构发版 6 资产、文档简化），完整清单见 `meta/CHANGELOG.md` 28.8.0 节。本轮修复：①Vulkan 驱动卡与系统驱动开关在渲染设置常显（紧跟渲染器卡，非 Vulkan 渲染器明示不生效，版本级保持常显），驱动列表为空时内置占位防御不崩；②新版主界面人物脱离背景卡裸站完整显示不裁切（相机距离 42、吃满列宽），账号/版本卡玻璃圆角，下方整宽大「启动游戏」按钮（唯一启动入口；圆形启动按钮是 28.8.3 测试版起的启动区移植），旧版不动；③「邦友的酒」按 Fold Craft Launcher 的 spin_jump 参数借鉴重做（坐姿抖动 + 匀速自转 0.75 圈/秒 + 果冻压扁同一动画，坐姿单独保留），点击弹跳默认开、短按触发、阻尼不越过原尺寸，切换动画先复位姿态。插件仍为实验性、协议未冻结，工坊当前 0 条。93 条版本分支（2.5–28.9.0，含 28.8.1 仅分支未发布，永不删）。文档中英各 86 篇。**未真机验证**：真机驱动入口与人物不裁切、「邦友的酒」视觉手感、Krypton Wrapper/MobileGL/PanVK/PurpleVK 实机启动、插件入口卡片与引擎拉起。云端编译、官网部署、Release 资产与版本分支均已完成。
- 未同步/不移植：内容管理器保持不动、快捷 Addon 下载不同步、音乐播放器不移植（保持原样）；上游未同步项与原因见 CHANGELOG 28.7.11 节。
- 插件搜索（发版前紧急补）：已安装/工坊列表各一关键词搜索框，实时过滤、多关键词 AND、不分大小写，× 清空、无结果明示；逻辑 `plugin/PluginSearch.kt` 纯函数带单测 `PluginSearchTest`，搜索框走 OwnOutlinedTextField + cardShape（launcherCornerRadius）。
- 待云端编译验证（本地无 Java）；版本分支 `release/v28.7.11` 随发版提交建、永不删。

### 28.7.10 测试版（预发布，首界面插件与工坊修复）

- 2026-12-24 发布，Release 勾选预发布（`prerelease=true`），tag `v28.7.10`；正式版仍 28.7.5。
- 新增 `home_layout`：插件接管首界面外壳与排版（侧边栏/启动按钮/顶栏/背景），只开首界面，
  下载/设置页保持官方；JSON 抄模板、Python 彻底自定义，均打包 APK 分发，宿主校验渲染，
  令牌/密钥不进协议，坏布局回退熔断，设置入口自动保留。
- 新增 `skin_preview` 皮肤 3D 模型组件（宿主渲染当前账号皮肤，无账号回退 Steve，一页最多 2 个）、
  公告通知（`announcement.json`，always/once、点空白退出、特殊字体与受限 HTML）。
- 工坊多镜像源链（pages.dev/GitHub Pages/jsDelivr 单文件/raw/API 兜底）+ 本地缓存，
  投稿仍一插件一 JSON；投稿硬规矩与仓库命名规范写进插件开发文档，CI 校验。
- 版本分支：107 条 `release/v版本号`（2.5–28.9.14，含 28.8.1 仅分支未发布）永不删，规则见 AGENTS 第四节第 4.5 步，
  清单见 `docs/zh/version-history.md`。
- 未验证：Python Chaquopy 真机集成、皮肤自转与手势冲突、`game_exited` 跨进程送达。

### 28.7.9 测试版（预发布，全面审查修复全包）

- 2026-12-24 同日发布：审查高危 5+1 / 中危 29 / 低危约 30 全修——换签名重装不再绕过警告+验密、工坊 CI 防篡改（基线执行/中文名指纹拦截/fail-closed）、Modrinth 清单与 JRE tar 路径穿越修复、账号令牌与 AI Key 加密落盘、卸载按钮缺 `REQUEST_DELETE_PACKAGES` 修复、卡片紧凑双列与按钮间距、插件页实验性标签。降级回旧版读不了加密令牌，需重新登录/填 Key，数据不丢（发版说明与更新日志已提醒）。
- **构建状态（如实）**：Release `v28.7.9`（`prerelease=true`）首轮构建编译失败（PluginAuth 不存在的常量），修复 `f78b71a` 后 Build 全绿；Release 已在 `e41b24d` 重建，Android CI 打包成功，APK 资产 `ZyNova-28.7.9.apk`（338,992,577 字节）已上传，直链实测可下，官网部署成功。
- **已知尾巴两处**：`game_exited` 发射路径疑似空发（在 :game 进程发射、主进程连接表为空），插件可能收不到，未真机验证，文档已标已知限制，不要宣称已验证；工坊下载协程取消不能中断进行中的阻塞下载（离开页面后台跑完或超时，单飞锁仍占用），真中断需透传 Call 句柄，未做。
- **未验证**：28.7.9 包已产出可下，待维护者真机复验示例插件全链路（通信底层重写，最大不确定点）、卸载系统确认框、卡片双列观感、挂后台重连、换签名重装重新验密。
- 上游两条穿越核查确认未修（main `8b4ce44`，2.5.3–2.9.3 受影响），维护者过目批准后已提上游 PR #2484 + 议题 #2485（人话短稿+复现日志，不提 ZyNova/AI），等维护者反应，**不要追帖催促**，有回复先报维护者。

### 28.7.8 / 28.7.7 测试版（预发布，插件真机反馈修复与工坊一插件一 JSON）

- 2026-12-24 同日连发：28.7.7 修插件断开自动重连、实时同步、玻璃卡全局统一、卸载入口、工坊左上角小卡片（默认已安装）、卡片改简介、黑条删除；28.7.8 工坊改一插件一 JSON（`plugins/listings/<插件名>.json`）。28.7.6/28.7.7 工坊拉旧索引已失效，用户须更新 28.7.8。
- 插件系统定性**实验性**：功能可用、示例插件真机验证通过（发现/启用批准/主页卡片/主题变紫/game_launched 事件），但协议未冻结；官网/README/插件文档/工坊说明/模板均须标注实验性。工坊当前 0 条（Starling Rust 版插件已下架、独立仓库已删除；原测试插件亦已下架）。
- **未验证**：重连/实时同步/卸载/工坊下载安装全流程真机复验（并入 28.7.9 真机复验，见上）；23 语言介绍页插件文案补齐实验性条目（翻译未逐字校对）。
- 仓库规矩：所有 Git 分支不删（本地/远端/已合并均保留），已写 AGENTS 与交接。2026-12-24 晚补：测试版与正式版每版一条 `release/v版本号` 分支、合并 main 后也不删、以后发版固定建；已补齐从 2.5 到 28.7.10 共 81 条版本分支（逐一核过分支提交内版本号一致，28.3.1 为废弃开发分支无版本号），清单与规则写进 `docs/zh/version-history.md` + 英文版、AGENTS 第四节第 4.5 步。28.7.10 分支已快进到发版提交 `187bd06f` 并冻结（测试版发行版目标提交）。

### 28.7.6 测试版（预发布，插件系统与工坊首次发布）

- 2026-12-24 发布，Release 勾选预发布（`prerelease=true`），tag `v28.7.6`；正式版仍为 28.7.5，官网 `LATEST` 取 stable、主下载不切测试版。
- 新增插件系统（独立进程扩展 APP、设置里一个启用开关、配置在插件自己页面、警告+锁屏验密、密钥永不进协议）与插件工坊（`plugins/listings/<插件名>.json` 一插件一记录，PR 上架+CI 校验指纹，启动器内下载校验安装；旧 `plugins/index.json` 已删，旧版工坊 404 须更新）。
- 项目主语言改为中文（README 中文主版、官网默认中文）；联机文档补齐 PCL/红石（中英各 81 篇）；插件安全审计五项已修；AGENTS.md 新增 AI 编码代理须知；main 已开分支保护。
- **验证状态（后更新）**：示例插件真机验证通过（发现/启用批准/卡片/主题/事件）；工坊下载安装与后续修复项待真机复验（见上 28.7.9 节）。
- 官网视觉改版预览同日撤回，保持定版（见官网小节）。

### 28.7.5 正式版（许可证改为 GPL-3.0 + 第七条附加条款）

- 删除 NO CLAUDE / GPLNC-1.1 与双轨授权、TDM 保留（删除 `.well-known/tdmrep.json`）；`robots.txt` 保留为礼貌爬虫声明，不属许可证效力。
- 新附加条款六类（GPLv3 §7(a)–(f)）：免责、保声明、改版标注（不得用 zynovalauncher/ZNL、标注「是zynova非官方修改版」、不得冒充官方/接入官方更新源、换包名与更新地址）、名称宣传限制、商标保留（修改版换图标）、赔偿。仅适用于原创材料，上游与第三方按各自原许可证。
- 新增根目录 `TRADEMARK.md`：多个不同领域同名 ZyNova 产品/公司与本项目无关联，商标主张限于 Minecraft 启动器语境，不声称全球独占。
- 条款版本 `CURRENT_LEGAL_VERSION=GPL-3.0-AT-2026-12-22`：老用户重走初始三页，年龄不重走。应用内许可证全文改 `res/raw/zynova_license.txt`（与 LICENSE 一致）。
- 以下 28.7.4 及更早条目为历史记录，保留当时口径。

### 28.7.4 正式版（许可证 GPLNC-1.1）

- 版本 `28.7.4 / 287400`，正式版（`prerelease=false`）。
- 许可证升级 GPL-3.0 + NO CLAUDE（GPLNC-1.1）：双轨授权（承认 GPL 部分 NO CLAUDE 条款可被下游剥离，独立附加协议以合同约束原创代码，上游代码无权附加）、商标与名称保留、robots.txt + TDM 保留、贡献者协议。
- 条款版本提升至 `GPLNC-1.1`：老用户升级后重新确认初始三份条款，年龄验证不重走；新用户流程不变。
- APK 内关于页、许可证页、首次启动三份条款与 README 各语言、官网全量同步。

### 28.7.3 正式版（许可证 GPLNC-1.0）

- 版本 `28.7.3 / 287300`，正式版（`prerelease=false`）。
- 许可证由 GPL-3.0 变更为自创 GPL-3.0 + NO CLAUDE（GPLNC-1.0）：除 Anthropic 外任何人可按 GPL-3.0 使用；
  Anthropic 及其关联方、人员与自动化系统不获得任何权利。附加条款第 8 条约束修改版名称与非官方标注。
- 条款版本提升至 `GPLNC-1.0`：老用户升级后重新确认初始三份条款，年龄验证不重走；新用户流程不变。
- APK 内关于页、许可证页、首次启动三份条款与源码头、README 各语言、官网全量同步。

### 28.7.2 正式版（输入法强制弹出修复）

- 版本 `28.7.2 / 287200`，正式版（`prerelease=false`）。
- **切换输入法强制弹出**：`SdlImeController` 区分游戏文本输入（`mGameTextInputActive`）与用户手动切换输入法
  （`mLauncherImeForced`）；侧边栏 / 游戏内按键请求不再被「游戏未激活文本输入」拒绝。
- **游戏内输入框**：SDL 的 `SDLDummyEdit` 改挂到 Activity 的 `android.R.id.content` 内容层（官方 SDL 同款做法），
  避免 Compose AndroidView 宿主不布局额外子 View 导致拿不到焦点；显示判定改用窗口实际 IME 可见性并重试 80 次；
  键盘在文本输入仍激活时意外收起会自动恢复焦点并再弹（最多 3 次）。
- **非 SDL 输入栏**：`TouchCharInput` 同样以窗口 IME 可见性为准重试到真正弹出。
- **#109 模组 Mixin 崩溃**：Fabric Meta 的 Loader 库条目没有 sha1，残缺的 `fabric-loader` jar（缺少内置 MixinExtras）
  会被旧逻辑当作有效文件复用，导致 ViaFabricPlus / Fabric API 等模组的 `@Local` 注入失败；
  `BaseMinecraftDownloader` 现在会在启动前校验 Loader jar，缺失内置 MixinExtras 时自动重新下载，并补了单测。
- **验证**：Android 编译与单测由 GitHub Actions Code Check 验证；发版按正式版流程执行（CI 绿 → 建 Release → 等资产）。

### 28.7.1 正式版（输入法 / 语音聊天修复）

- 版本 `28.7.1 / 287100`，正式版（`prerelease=false`）。
- **输入法**：`TouchCharInput` 补齐 `TYPE_CLASS_TEXT` 并在窗口聚焦后请求软键盘（带重试），
  支持输入法编辑器动作 / 回车键 / 换行提交并防抖；输入文本改按差异同步，不再在 `onTextChanged` 里同步清空；
  `SdlImeController` / `SDLInputConnection` 同步修复显示时机与 SDL 回车送入游戏；
  TouchController 输入连接移除每次文本变化重启输入法，补齐 `performEditorAction` 与右边界坐标。
- **语音聊天**：`VMActivity` 进入游戏前自动申请 `RECORD_AUDIO` 运行时权限；
  `Launcher` 的 `ALSOFT_DRIVERS` 改为 `oboe,opensl`（优先 Oboe / AAudio，回退 OpenSL）。
- **验证**：Android 编译与单测由 GitHub Actions Code Check 验证；文档检查本地通过；发版按正式版流程执行
  （CI 绿 → 建 Release → 等资产）。

### 28.7.0 正式版（高刷新率 + 系统游戏模式适配 + 联机页修复）

- 版本 `28.7.0 / 287000`，正式版（`prerelease=false`）。
- **高刷新率**：`ui/base/RefreshRate.kt` 按当前分辨率挑最高刷新率模式，通过
  `WindowManager.LayoutParams.preferredDisplayModeId` 请求；`AllSettings.launcherHighRefreshRate`
  （默认开）控制，覆盖 `BaseAppCompatActivity` 所有页面与 `FileManagerActivity`。
- **系统游戏模式与视效增强**：Manifest 声明 Android 12+ `android.game_mode_config`（性能 / 省电），
  加 `com.vivo.game.app` 识别标记；`game/oem/OemGameMode.kt` 识别 vivo/iQOO、小米、OPPO/一加/realme、
  华为、荣耀、三星、红魔/nubia、ROG，按厂商尝试入口 Intent 并一键跳转；设置页入口在
  「设置 → 启动器 → 系统游戏模式与视效增强」。**超分 / 插帧 / 稳帧等视效只能由系统游戏空间开启，
  启动器不直接控制**，UI 按检测到的厂商显示功能说明。
- **联机页修复**：`LinkTutorialTabs` 改用 `SecondaryTabRow` + 玻璃底色并均匀铺满，修复 PCL / 红石教程偏移；
  PCL 右侧说明改为 `BackgroundCard`；红石区块卡片由实色 `Card` 改 `BackgroundCard`，修复不透明度。
- **上游同步**：对应 issue #2447，`LocalMod` 启用 / 禁用遇到同名文件时按 SHA-1 比对，一致合并、不同加序号另存；
  `Version.toString()` 返回版本文件夹路径。上游 PanVK 插件与内容管理器重构未移植；渲染器二进制未升级。
- **验证**：仅文档检查可在本机通过；Android 编译依赖 GitHub Actions Code Check / Build。

### 28.6.1 正式版（安全审计修复）

- 版本 `28.6.1 / 286100`，正式版（`prerelease=false`）。
- 内容：按一份外部安全审计报告逐条核对源码后，修复 13 项代码级问题：
  备份规则排除账号库 / AI 审计日志 / 含 Key 的设置、`Account.toString()` 脱敏、AI 文件工具允许根不再向上递推、
  `delete_file` 改走回收站、AI 审计日志落盘与导出脱敏、日志上传 2MB 守卫修正、本地 authlib 只绑回环、
  `fetch_webpage` 逐跳校验重定向、公有目录保护区按段忽略大小写、`FolderProvider` canonical 校验、
  frpc 回显日志打码、解压体积 / 条目上限、外置账号残缺字段按离线启动、认证服 URL 只转小写 scheme/host、
  AI 主循环 40 轮上限。
- **未改动**：全局明文流量策略、`FileProvider` 共享范围——都会改变现有行为（第三方 HTTP 认证服、文件管理器分享），
  需维护者决策。
- 公开口径：新增 [`SECURITY.md`](../SECURITY.md)（报告渠道、处理原则、本次事件记录）；发行说明不点名致谢，不对第三方报告背书。
- 发版按正式版流程执行：CI 绿 → 建 Release（`prerelease=false`）→ 等资产。

### 28.5.8 预发行版（启动签名校验 / 防盗版拦截页）

- **签名校验**：新增 `utils/security/IntegrityHooks.kt`：
  - 本地：`PackageManager` 取 `apkContentsSigners` 的 X.509 DER，SHA-256 与内置官方指纹比对；
  - 远程：`meta/official-signature.json`（GitHub raw）再核对，4s 超时，失败回退本地判据；
  - 指纹拆成三段、每段不同异或偏移编码；远程 URL 异或编码；避免明文 grep。
- **分散调用点**：`SplashActivity`（同步 + 远程异步）、`MainActivity`、`VMActivity`（游戏进程）、
  `ZLApplication`（Logger 初始化后）、`AIChatViewModel.init`（AI 路径）。
- **失败页**：`PiracyWarningActivity` 全屏红、顶部品牌、中间说明、20 秒倒计时、立即退出、官方 GitHub 链接；
  禁用返回键；倒计时结束 stop GameService + killBackgroundProcesses + finishAffinity + killProcess。
- **远程文件**：`meta/official-signature.json` 内含当前签名证书 SHA-256；换签名密钥时**必须同步**（但签名密钥不要换）。
- 版本 `28.5.8 / 285008`。
- **发版收尾（维护者 2026-12 要求）**：每次更新后只交付「无防盗版全量源码 + `说明.txt`」两样到开发者手机下载目录
  （当前 `/sdcard/Download/DSH-Go/`），详见本文末尾「维护者本机交付与纯净包」。
  带防盗版的正式 APK 不往维护者手机上放（维护者自己从 Releases 下载）；以上只给维护者自用，不发布 Release、不公开分发。

### 28.6.0 正式版（汇总 28.5.5–28.5.9 + 启动签名校验）

- 版本 `28.6.0 / 286000`，正式版（`prerelease=false`）。
- 内容为 28.5.5–28.5.9 的汇总：启动签名校验（防盗版）、#107 启动崩溃修复、红石端口修正、
  联机页版式与教程统一、游戏内联机页字号放大、主页设置改开关等。
- 发版流程按正式版执行：CI 绿 → 建 Release（`prerelease=false`）→ 等资产；
  手机端只保留无防盗版源码 + 说明两样。

### 28.5.9 预发行版（防盗版页全屏 / 联机页去重 / 主页开关）

- `PiracyWarningActivity`：`WindowCompat.setDecorFitsSystemWindows(false)` + 隐藏系统栏，红色铺满整屏；
  官方 GitHub 链接改为可点击（`LocalUriHandler` 打开 `https://github.com/zzy89216-gif/ZyNova`）。
- 联机页：删除红石页里与左侧教程标签重复的 `LinkGuideCard`（文件一并删除），所有联机方式只保留一套步骤教程。
- 设置 → 基础设置 → 主页：`HomePageType` 从单选按钮改为 `Switch`（关=空白、开=卡片），
  新增 `settings_launcher_home_cards_title/summary` 中英文案；卡片大小仍只在开启时显示。
- 版本 `28.5.9 / 285009`。

### 维护者本机交付与纯净包（28.5.8 起，28.5.9 调整）

维护者 2026-12 明确要求：每次更新后，开发者手机上**只保留两个文件**（目录以实际挂载为准，当前 `/sdcard/Download/DSH-Go/`）：

| 产物 | 来源 | 命名 | 规则 |
|---|---|---|---|
| 纯净全量源码 | `git archive <最近无防盗版提交>`（当前基线 `11e442e`），再叠加当前版本的非防盗版改动；<br>**28.6.1 起的做法**：直接基于 main 移除 `IntegrityHooks` / `PiracyWarningActivity` / `official-signature.json` 与全部调用点后打包（`build_clean.yml` 已于 2026-12-26 删除） | `ZyNova-clean-src-<版本>.tar.gz` | 放维护者手机；**不发布 Release**；打包前确认无 `IntegrityHooks` 等引用 |
| 说明文件 | 手写纯文本 | `说明.txt` | 说明源码包是什么、怎么解压/构建、只给维护者自用、正式包去哪下载 |

补充：
- **本地只保留这两个文件**：干净 APK、测试包、链接页、旧版本包等一律不留在交付目录。
- 正式防盗版 APK 由维护者自行从 GitHub Releases 下载，不复制到手机。
- 如后续临时构建测试包或干净 APK，只在本机临时使用，用完即删，**绝不上传 Release**。

### 28.5.7 预发行版（红石端口修正 / 联机页字号 / 教程版式）

- **红石控制端口**：core21 源码是 `CONTROL_PORT = 7835`；`HongshiProtocol.CONTROL_PORTS = [7835, 9768]`。
  `HongshiTunnel` 按顺序尝试握手，成功后 `sessionControlPort` 固定给数据连接用；`HongshiNodes.probe` 也两个端口都探测。
  修复维护者反馈的「连接节点后马上断开」（9768 上握手后 relay 直接关连接）。
- **游戏内联机页字号**：`InGameMultiplayerDialog` 根节点用 `LocalDensity` 把 fontScale ×1.25（只放大字体）。
- **游戏内陶瓦搬启动器版式**：`TutorialMenu` 改为 public，游戏内陶瓦用 `Row { TutorialMenu(0.5) ; TerracottaMenuSection(0.5) }`，
  与启动器主界面 / 樱花同款左右分栏。
- **教程版式**：新增 `LinkTutorialTabs`（左侧标签卡：开始之前 / 房主 / 房客 / 出问题）；PCL 与红石在启动器页和游戏内页都改成
  `Row { LinkTutorialTabs(0.5) ; 操作面板(0.5) }`，与樱花一致。PCL 的 `PclLinkInfo` 也改为左教程右说明。
- 字符串：`link_tab_*` 四个标签（中英）。
- 版本 `28.5.7 / 285007`。

### 28.5.6 预发行版（红石错误诊断 / 菜单区分 / 教程引导）

- **红石 fake-IP 诊断**：新增 `HongshiDns`（UDP 查询 223.5.5.5 / 119.29.29.29）绕过代理/VPN 的 198.18.x.x fake-IP；
  `HongshiNodes.probe` 与 `HongshiTunnel.startHost` 使用真实 IP；检测到 fake-IP 时页面显示 `hs_proxy_hint`，
  隧道错误提示也改为可操作文案（关闭代理/VPN 或换网络）。
- **菜单区分**：`MultiplayerMenuSurface` 增加 `title` / `hint` 参数；陶瓦传「陶瓦联机」，PCL 传「PCL 联机」+ Scaffolding 说明，
  不再共用「联机菜单」标题。
- **教程卡**：新增 `content/multiplayer/LinkGuideCard.kt`；PCL 区块（游戏内 + 启动器说明页）、红石区块、游戏内陶瓦区块
  都加了可折叠「使用步骤」；字符串键 `pcl_guide_step_*` / `hs_guide_step_*` / `tg_guide_step_*` / `link_guide_title` / `hs_proxy_hint`。
- 维护者反馈：截图里「陶瓦打开是 PCL」的根因是两者 UI 完全一样 + 旧 UI 尺寸问题；本版同时把标题/说明区分开。
- 日志确认：`cd.hongshi.site` 被解析到 198.18.3.202（fake-IP），裸 TCP 9768 被 reset；这是代理环境导致，已在 UI 明示。
- 版本 `28.5.6 / 285006`。

### 28.5.5 预发行版（联机页 UI 修复 + 返回游戏入口调整）

- **版本**：`28.5.5 / 285005`，基于 `28.5.4` 的 `main`，按维护者要求发预发行版。
- **游戏内联机页 UI**：删除 `InGameMultiplayerDialog` 顶部「多人联机」标题行（关闭按钮改为右上角悬浮、不占高度）；
  `TerracottaInGameContent` / `PclLinkSection` 取消 70% 宽度与 `rememberDialogMaxHeight()` 高度上限，改为整页铺开；
  `MultiplayerMenuSurface` 标题改 `headlineSmall`、角色卡片标题 `titleLarge` / 描述 `bodyMedium`、图标 28dp；
  底部 `MultiplayerModeSwitcher` 文案改 `titleSmall`、点击区加大。**不要再把联机页缩回 70% 宽 / 限制高度。**
- **残留状态修复**：`TerracottaMenuSection` / `PclLinkSection` 在 `onDispose` 时，如果内核还停在
  `HostScanning / HostStarting / GuestConnecting / GuestStarting`，调用 `Terracotta.setWaiting(true)` 收回等待菜单；
  `HostOK / GuestOK`（已进房间）不重置，避免误关房间。**这是「再打开联机页只看到退出」的根因。**
- **返回游戏入口**：`LauncherTopBar` 里的 `ReturnToGameChip` 从标题旁移到顶栏「主界面」胶囊左侧，
  `visible = gameRunning`（任何页面都显示），`compact` 在 <720dp 时只显示图标；`MainScreen` 的会话轮询改为全页面 2s 轮询。
- 日志确认：PCL 节点列表请求 `uptime.easytier.cn` 在维护者网络下出现 SSLHandshakeException（connection closed），
  已走内置公共节点 fallback；不影响本版 UI 修复，后续可换节点源/加重试。
- 已知未修：Ironized Zink 在 MC 26.3 的 glGetError mismatch / 全屏切换报错（上游问题，见 known-issues）。

### 28.5.4 预发行版（#107 启动崩溃修复 + 启动/返回与联机体验 + 上游同步）

- **版本与分支**：基于 `28.5.3` 的 `main` 直接推进；版本号 `28.5.4 / 285004`，**按维护者要求发预发行版**（勾 `prerelease`，保留不删）。
- **#107 修复（Android 8–10 打开即崩）**：`MainActivity.storageGrantedState` 原来在字段初始化里调用
  `isStorageReady(this)`，Activity 构造期 base context 尚未挂上，旧系统走 `ActivityCompat.checkSelfPermission()`
  → `ContextWrapper.checkPermission()` 空指针。现在初始值为 `false`，在 `onCreate` 的 `super.onCreate()` 之后第一次求值；
  `onResume` 的复检逻辑不变。**不要再把权限 / context 相关调用放回字段初始化。**
- **启动即恢复**：`LaunchGameViewModel.tryLaunch()` 开头检测 `isGameProcessAlive()`，会话存活就 `resumeGame()` 并 return，
  不再重新启动把正在运行的窗口顶掉；只拦 `tryLaunch`，快速加入服务器 / 存档保持原语义（用户主动切服务器）。
- **「返回游戏」入口上移**：删除 `MainScreen` 底部悬浮胶囊 `ReturnToGamePill`，改到 `LauncherTopBar` 标题旁的
  `ReturnToGameChip`；点击仍走 `resumeGame`，失效时收起并 Toast。
- **设置侧栏**：`SettingsScreen` 的 `settingItems` 在「游戏设置」后新增「按键布局」（`NormalNavKey.Settings.ControlManager`），
  `AdvancedSettingsScreen` 删除旧入口与孤儿 summary 文案。
- **关于页**：删除吉祥物「无聊的克林」（`AboutExtras.MascotRow`、`AboutInfoScreen` 调用、`img_mascot_kelin.jpg`、
  4 个语言的 `about_mascot_*` 文案）。
- **联机模式扩展（实验性）**：底部 `MultiplayerMode` 增加了 `PCL` 与 `HONGSHI` 两项。`PCL` 复用陶瓦内核
  （`terracotta/PclNodeList.kt` 提供 PCL-CE 公共 EasyTier 节点，`PclLinkSection` 走同一套 setScanning/setGuesting，
  支持 Scaffolding 房间码）；`HONGSHI` 为纯 Kotlin 的 Hongshi relay 隧道（`game/link/hongshi/`，控制口 9768、
  NUL 分隔 JSON、Heartbeat/Connection/Accept，房主建隧道拿公网地址）。两者**都未经双端真机互通验证**，
  上线为测试功能；红石协议按 hongshionline-core21 实现，官方说明「协议未冻结」，后续如有变更需同步。
  **不要把 PCL / 红石说成已验证可用**，遇到失败按实验性功能提示。
- **游戏内联机页**：新增 `ui/screens/game/multiplayer/InGameMultiplayerDialog.kt`（全屏 Dialog，`decorFitsSystemWindows=false`），
  侧边栏「多人联机」不再跨进程切启动器；底部复用 `MultiplayerModeSwitcher`（陶瓦 / 樱花）。`MultiplayerDialog` 抽成内容面板
  `MultiplayerMenuSurface`，`TerracottaOperation.kt` 迁出 `TerracottaVpnPermissionEffect` / `TerracottaMenuSection`，
  `MultiplayerScreen` 抽出共用 `TerracottaEnableCard`。**已知限制：樱花隧道在 `:game` 进程托管，退出游戏可能留下孤儿 frpc /
  通知残留；彻底解决需跨进程服务化（未做）。** 启动器侧 `EXTRA_OPEN_MULTIPLAYER` 入口保留但游戏菜单不再产生。
- **上游同源修复（8 项）**：下载超时不再被当成取消（`NetWorkUtils` 抛 `TimeoutException`）；换离线皮肤不再改 UUID；
  manifest 的 `application/*` 收窄到 zip / `.mrpack`；坏 Java 运行时按「实例 → 全局 → Internal-8 → 自动」回退；
  `SDL_OPENGL_LIBRARY` 改取 `getRendererLibrary()`；`sdl_hook.c` 的 EGL KHR 常量（`0x3098/0x30FB`）与 ES profile 修正；
  版本列表补 26.4；Vulkan 检测跟随全局「系统驱动」开关；coil 图片缓存加 `addLastModifiedToFileCacheKey`。
  明确**未**带入：PanVK、SDL 整套上下文升级、SDL AAR 更新、NeoForge 镜像、RtL 图标等（见研究记录）。
- **渲染器**：MobileGlues × MC ≥ 26.3 的除零崩溃上游仍未修复（ZL2 未跟 MG 2.0.1，MG issue #70 仍 open），
  `RendererCompatibility` 禁用规则与提示保留；自动 / 手动选择都会回退 Ironized Zink。依赖审计结论：本版不升级 MG / Zink / GL4ES / LTW / frpc。
- **文档**：`docs/zh|en` 的 usage / frp / terracotta / crash-log 已同步新行为；CHANGELOG、AGENTS、README / i18n 版本号同步。

### 28.5.3 正式版（卡片主页「导入卡片」，维护者 2026-12 要求）

- **分支与版本**：`home-cards`（基于 `28.5.2`）合并进 `main`；**官方要求：本版直接作为正式版发布**，
  界面视觉与 28.5.2 一致。版本号 `28.5.3 / 285003`；README / i18n 介绍页按**正式版**口径更新，用户文档与 CHANGELOG 同步。
- **主页类型只剩 空白 / 卡片主页**：删除 从本地加载 / 从网络加载、`HomePageEditorScreen`、
  本地主页文件编辑 / 生成官方文档 / 主页操作弹窗，`HomePageViewModel` 只剩两种状态的加载；
  `homePageURL` 设置项移除（旧值仍留在 MMKV，只用于迁移读取）。
- **导入入口搬到管理页**：设置 → 基础设置 → 主页 →「管理资讯卡片」顶部新增「从本地导入 / 链接导入」，
  导入成功生成一张卡片并置顶。数据在 `AllSettings.homeCustomCards`（JSON），读写见
  `ui/screens/main/home_feed/CustomHomeCardStore.kt`；链接卡片的内容拉取 / 30 分钟缓存见 `CustomHomeCardRepository.kt`。
- **资讯条目统一**：`HomeFeedStore` 从「预置来源枚举」扩展成 `HomeFeedEntry`（`Preset` + `Custom`），
  排序 / 隐藏 / 删除 / 加回 / 恢复默认都按 id 统一处理；「恢复默认」只重置预置卡片，不删导入卡片。
- **老用户迁移**：升级时 `CustomHomeCardStore.migrateLegacyHomePage()` 把旧 `home_page.md` / `homePageURL`
  内容转成一张导入卡片并打开资讯区开关，内容不丢、主页不会变空白。
- 同步：文案（中英）、`docs/zh` + `docs/en` 的 custom-home 与 usage、AGENTS、CHANGELOG。

### 28.5.2 正式版（主页简化 + AI 设置说明 + 界面文案对齐）

- **分支**：`28.5.2`（基于 `28.5.1`）。界面视觉与 28.5.1 一致；**官方要求：本版直接作为正式版发布**，
  v28.5.1 预发行版按新规矩保留在 Releases，不删除。
- **主页简化（维护者要求）**：删除 28.5.1 引入的「多个自定义主页」整套功能
  （`CustomHomePageStore.kt` 已删除、`HomePageType.Custom` 已移除、相关设置项与文案已清理），
  主页类型恢复为 空白 / 卡片主页 / 从本地加载 / 从网络加载；
  `HomePageManageScreen` 只保留资讯卡片管理；卡片主页顶部不再有「主页管理」入口；
  设置 → 基础设置 → 主页 最下面新增两个一步到位的入口：**从本地导入主页**（`HomePageViewModel.importLocalPage`，
  SAF 选文件后写入 `home_page.md` 并把类型切到 FromLocal）、**从链接导入主页**（写入 `HomePageURL` 并切到 FromURL）。
- **AI 设置说明**：新增 `setting/SettingDescriptions.kt`，覆盖 `AllSettings.units()` 全部设置项
  （说明 / 类型 / 合法取值或范围 / 使用提示，含内存 MB、下载源与镜像、渲染器、Java/JVM、界面等）。
  `SettingTools` 的 `list_settings` / `get_setting` 输出带说明，`set_setting` 值非法时直接列出合法值；
  `InstanceConfigTools` 的实例字段同样带说明；`AIChatViewModel` 系统提示要求「先读说明再改，按合法值改，改完回读」。
  **以后新增设置项必须同步补进 `SettingDescriptions`，否则 AI 会猜测。**
- **界面人话说明**：设置类屏幕（渲染器 / 游戏 / 高级 / 网络 / 手柄 / 控制 / 实例设置等）里原先没有 summary
  或写得太术语化的条目，补/换成 34 条「是什么 / 改了怎样 / 何时该改」的白话说明
  （`values/strings_2852_hints.xml` + `values-zh-rCN/strings_2852_hints.xml`）。
- **文案对齐**：资讯卡片相关入口统一改叫「资讯卡片 / 管理资讯卡片」（原「自定义主页卡片」容易误解）；
  自动渲染器、收藏入口等与真实行为不一致的旧说明已更换。
- **版本号** `28.5.2 / 285002`；README / i18n 介绍页按**正式版**口径更新（不带 pre），用户文档与 CHANGELOG 同步。

## 历史版本

### 28.5.1 预发行版（议题 #104 / #105 / #106 修复 + 多自定义主页 + 上游同步）

- **分支**：`28.5.1`（基于 `28.5.0`）。本版为**预发行 / 测试版**（Release 勾选 pre-release），
  界面视觉与 28.5.0 一致，不含动态玻璃 / 真折射 / 磁吸 / 动效体系。
- **议题 #104（渲染器设置不生效）**：`Version.reloadVersionConfig()` 在启动前从磁盘重读
  `version.config`（文件不存在时不动内存值，避免把用户配置覆盖成默认值）；
  `GameLauncher.launch()` 重读后**无条件**重新解析渲染器（只判断 `isCurrentRendererValid()` 会沿用旧值）；
  启动前检查（`LauncherElements`）同样先重读再解析。渲染器 / 驱动 / Java 运行时改完立即生效。
- **议题 #105 / #106（渲染器兼容）**：新增 `game/renderer/RendererCompatibility.kt` 记录
  「已知启动即崩」的组合（当前只有 MobileGlues × MC ≥ 26.3：`DynamicGpuDataStorageMapped` 除零，
  用户 3/3 复现、换 Zink 可进游戏），并入 `Renderers.isCompatible`：自动模式跳过、手动选中按原逻辑回退、
  实例设置的渲染器列表直接标注。`LauncherElements` 再加一道启动前拦截与可读弹窗（可「仍然启动」）。
- **自动渲染器重写**：不再按固定偏好列表穷举。改为对每个候选做**能力评分**
  （GLES 版本 / Vulkan 硬件与 API level / 低内存设备 / 渲染器自身定位 / 版本兼容），
  并用**真实启动结果历史**（MMKV 持久化，键 = 设备 + Minecraft 版本 + 渲染器）加减分：
  有成功记录加分、只有失败记录扣分且旧失败随时间衰减，下次自动选择会避开屡次失败的组合。
  决策过程按「候选 → 分数 → 选中原因」写日志；不写回用户设置；探测失败时仍兜底选出渲染器。
- **AI 联网搜索**：新增 `ai/agent/tools/WebSearchFallback.kt`，按
  DuckDuckGo HTML → DuckDuckGo Lite → Bing → 百度（含中文关键词时）→ Mojeek 依次兜底，
  每级独立超时，失败分类（网络 / 被拦截 / 无结果 / 解析失败）并逐级记录原因；
  全部失败时把原因写给用户。`WebTools.kt` 的单点实现删除，`AIChatViewModel` 提示同步；
  设置页文案改为「多引擎网页搜索」。
- **首页事件卡片（#106 第 6 条）**：根因是官方 RSS 返回**无 BOM 的 UTF-16LE**（`charset=utf-16`），
  旧代码按 UTF-8 解码成乱码才解析失败。`HomeFeedRepository` 改为 BOM → Content-Type charset →
  NUL 分布猜 UTF-16 LE/BE → UTF-8，并按 XML / JSON / HTML 多格式容错解析；失败日志升为 WARNING
  （带状态码 / Content-Type / 截断正文，连续失败只记一次），卡片失败态可见；顺带修正 RSS 日期 `Z` 时区。
- **下载与安装（#106 第 7、8 条）**：`InstallJournal` 新增持久化安装历史（同 MMKV ID、独立 key
  `install_history_records`，Gson，≤20 条，前缀避开 `*_install_journal@` 以免被续传逻辑误认），
  游戏安装 / 加载器更新 / 整合包安装与导入的成功、失败、取消都会写一条；
  AI 的安装状态查询重启后能回答「最近一次安装记录」。重复请求改为 `AlreadyRunning` 业务态
  （`Logger.info`、可读弹窗），游戏安装按钮按会话禁用。
- **JDK 与启动参数（#106 第 9 条）**：`Launcher.kt` 按运行时 Java 版本裁剪参数——cacio 相关
  （awt 属性 / `-javaagent` / `-Xbootclasspath/a` / 导出）只在 JDK ≤ 24 拼装（`sun.java2d.SurfaceManagerFactory`
  在 JDK 25 已移除）；`--add-exports=java.base/sun.security.action` 只在 JDK ≤ 23；
  主类的 `--add-exports` 改为先确认 module path 上存在同名模块。Fabric / Quilt / 原版不再收到无效模块名。
  `LaunchArgs` 的 `getCacioJavaArgs` 改为接收 `javaVersion: Int`，`JvmLauncher`（运行 jar / 安装器）同步。
- **快捷进入存档**：`LaunchArgs` 不再对存档名做 `toUnicodeEscaped()`。参数是经 JNI 的 argv
  （不经过 shell，也没有 `\uXXXX` 反解），MC 把 `--quickPlaySingleplayer` 的值当 `saves/` 下的文件夹名，
  转义后找不到中文存档（如「新的世界」）。改为原样传文件夹名；不支持 quick play 的老版本仍走原兜底。
- **协程取消不再当错误**：`DownloadGameModLoaderLists.runWithState`、`SelectGameVersionScreen.refresh`、
  `AccountUtils.accountErrorText` 等处，`CancellationException` 不再打 ERROR + 堆栈
  （日志里那条 `An unknown exception was caught! Job was cancelled`）。方向对齐上游 `8e56de3a`，
  未做上游那样 39 文件的全量排查。
- **主页**：新增 `game/home/CustomHomePageStore.kt`（MMKV + Gson 存多个自定义主页：id / 名称 / 类型 /
  本地内容 / URL，另有当前选中 id；首次读取时把旧的 `home_page.md` / `homePageURL` 迁移成「默认主页」）；
  `HomePageType` 新增 `Custom`；新增全屏 `HomePageManageScreen`（资讯卡片管理 + 自定义主页管理，
  支持新增 / 重命名 / 删除 / 设为当前 / 从文件导入 / 从链接导入 / 编辑内容 / 生成示例）；
  卡片主页新增「主页管理」入口；`HomeCardsCache` 做跨页面内存缓存，回主界面先渲染旧内容再后台刷新，
  修「每次回主界面闪一下」；`VersionsManager` 刷新时清理失效的 `hiddenHomeInstances`。
- **上游同步（低风险项）**：对话框高度超屏（`892987fb`）、内置版本列表补 26.4 系列（`314c2a24`）、
  披风翻译（`3ba63170`）、`egl_bridge.c` 的 `"0"` 误判（`31145c17` 的 C 部分）。
  **未同步**：上游 39 文件的协程取消大扫（只按需补了主要路径）、Java 环境回落（`8e46711c`，另排期）、
  版本级「使用系统 Vulkan 驱动」整套（三块需成套）、GLFW Functions 重构（native 已分叉）、依赖大版本升级。
- **版本号 `28.5.1 / 285001`**；预发行 Release 必须勾选 **pre-release**（维护者指定），
  APK 重新构建；已发布 tag 不改写；README / i18n 介绍页同步并精简，用户文档成对更新。

### 28.5.0 正式版（26.4 崩溃修复 + 模组 API 锁开关 + 上游同步 + 键位兼容）

- **分支**：`28.5.0`（基于 `28.4.1`）。`28.4.1` 曾作为预发行版发布，已按维护者要求撤回
  （Release 与 tag 删除），内容并入本版；本版另补「关闭模组 API 锁后安装页仍默认勾选前置 API」。
- **议题 #101（26.4 系列启动崩溃）**：`modules/ZalithLauncher/libs/lwjgl-3.4.1-natives-release.aar`
  换成上游 ZalithLauncher2 `0570d599` 同款（4 个 ABI 的 `libshaderc.so` 补齐
  `spvSoftwareVersionString` / `spvSoftwareVersionDetailsString` 等 15 个导出符号，SPIRV-Tools 2026.4）；
  `modules/LWJGL/3.4.1/build.gradle.kts` 的 `writeVersion` 把该 AAR 计入 SHA-1 并声明为任务输入，
  重新生成 `assets/app_runtime/lwjgl/3.4.1/version`——否则已安装过 3.4.1 组件的设备升级后仍用旧 native。
  LWJGL 3.3.3 的 AAR 与构建脚本零改动（3.3.3 的 shaderc 绑定没有 `SPV` 类，不会碰这些符号）。
  只替换 `libshaderc` 一个 native，未动 LWJGL Java 绑定 / Pojav 后端 / SDL。
- **议题 #103（模组 API 锁开关）**：`AllSettings.modApiLockEnabled`（MMKV，默认 `true`），判定统一收口到
  `ModIdentity.isApiLockEnabled` / `isProjectLocked` / `isDeleteProtected` / `isDisableProtected`。
  原锁死点：安装页自动补齐与缺少前置拒绝、Modrinth / CurseForge 搜索过滤、`ResourceManager` /
  `ResourceInstallManager` 的 `Blacklisted`、依赖弹窗、模组管理删除 / 禁用、AI 工具与系统提示。
  关闭后全部放开，但「同一实例只保留一份前置 API」的去重（#22）始终生效；关闭时安装页仍默认勾选
  最新前置 API，用户可取消或换版本，缺前置不阻止下载。UI 在「设置 → 高级设置」最底部
  「模组与前置 API」分组，复用 `SectionLabel` + `SwitchSettingsCard`。
- **议题 #102（上游同步）**：内置 Turnip 显示名（上游 `92ca48ac`）；CVE-2026-114938 禁用 Base64
  intrinsics（`f57fb243`，`Runtime.shouldDisableBase64Intrinsics()` + `-XX:-UseBASE64Intrinsics`，
  单测 `Base64IntrinsicsTest`）；6 条历史修复：存档游玩时长（`34c5a8ed`）、悬浮球越界（`12a5f5ff`）、
  规则判定 NPE（`7b24ce83`）、JRE 25 `version` 换行误判（`fa4103be`）、加载失败文案样式（`d6d05a9a`）、
  模组更新误报（`b2fd2734`）。**未同步**：Sliders 的 material3 alpha28 迁移（`7ff22382`，等依赖升级再做）、
  VirGL 颜色缓冲（`0bb6ea84`，native 需真机验证）、账号报错重构 / NoteWeaver / 样式收藏柜等与本地
  架构冲突或属新功能的上游改动。
- **键位与控制布局（维护者要求双向兼容）**：`LayerController` 4 处上游修复——屏幕尺寸变化后的指针处理器
  （`44029f42`）、原子写入且失败不再删原布局（`5168dc20`）、摇杆拖拽最小尺寸（`8279a649`）、
  新建摇杆默认 Ctrl 锁定（`d8778311`）；`assets/default_layout.json` 同步上游 v12。双向兼容结论：
  `InputMap` 键名 / 键码表与上游逐文件一致，布局 schema 与 `EDITOR_VERSION=12` 一致、
  `ignoreUnknownKeys=true`、1→12 转换链完整，两边导出的布局文件可以互相导入。
  已知差距：上游「样式收藏柜」未移植，上游布局若引用其样式会回退默认样式（不崩溃）。
- **版本号** `28.5.0 / 285000`；APK 重新构建，已发布 tag 不改写；25 种语言介绍页、CHANGELOG、
  用户文档（`install-game` / `usage` 等）同步到 28.5.0 口径。

### 28.4.0 正式版（汇总 28.3.2–28.3.3）

- 本版为正式线发布：把 28.3.2（主页改版 / 移除「个性化」/ 删除版本真全屏 / 渲染器标题修复 / Discord 链接）与
  28.3.3（回退导致资源管理界面崩溃的卡顿优化、删除主页旧实例卡片、修复主页空状态误判）合并发布。
- **界面视觉与 28.3.0 一致**，不含动态玻璃 / 真折射 / 磁吸 / 动效体系；卡顿优化已取消，后续单独处理。
- 版本号 `28.4.0 / 284000`，APK 需重新构建；已发布 tag 不改写。

### 28.3.3（主页旧卡片移除）

- 删除主页中间「按实例分组」的旧世界卡片（#100）；世界统一走顶部「最近游玩 + 查看全部」。

### 28.3.2（界面视觉保持 28.3.0，只回移功能与修复）

- 开发分支 `28.3.2`，CI 编译通过后合并回 `main`，以预发行 Release `v28.3.2` 发布；
  先前废弃的 `28.3.1` 分支（含动态玻璃等未采用改动）已删除。

- **主页改版（#91 回移）**：`ui/screens/main/card_home/RecentWorldsSection.kt`（最近游玩的 4 个世界 + 「更多」）、
  `ui/screens/content/WorldListScreen.kt`（全部世界列表：搜索 / 排序 / 按实例与版本筛选 / 直接启动）、
  `ui/screens/main/home_feed/`（Mojang launchercontent、Modrinth、CurseForge、官网 RSS 资讯；30 分钟缓存 +
  失败静默回退，异步加载不进启动关键路径）、`ui/screens/content/HomeFeedManageScreen.kt`（卡片增删 / 排序 / 隐藏）；
  `HomeDataProvider.allWorlds()` 提供 20s 内存缓存的跨实例世界数据；`AllSettings` 新增
  `homeFeedEnabled` / `homeFeedCardOrder` / `homeFeedHiddenCards` / `homeFeedCardsInitialized`。
- **移除「个性化」页**：删除 `PersonalizationScreen.kt`、`NormalNavKey.Personalization`、顶栏调色盘胶囊入口、
  路由与专属字符串；外观相关设置仍保留在「设置 → 启动器」里。
- **修复**：高级设置「渲染器详细参数」标题数量与实际不符（三个 → 四个，#92）；删除版本进度界面真全屏
  （`decorFitsSystemWindows=false` + 窗口 MATCH_PARENT + 系统栏图标反色 + 安全区 insets，返回键不误触、可取消）。
- **卡顿优化回移（已于 28.3.3 全部回退）**：插件加载 / 外部导入移 IO、版本图标复用 Application ImageLoader、
  删除进度局部重组、refresh 不清空列表、5 个版本资源列表稳定 key —— 这批改动会导致部分资源管理界面崩溃，
  28.3.3 已回退，仅保留删除版本真全屏修复。
- **Discord**：全仓库文档、应用内 `UrlManager` 与 `.github` 模板统一为 `https://discord.gg/dbHTApYNYJ`。
- **明确不含**：动态玻璃 / 真折射 / 磁吸 / 动效体系、设置中心重构（外观页）、浅色背景 scrim 都不在本版。

### 28.3.0 正式版（汇总 28.2.2–28.2.4）

- 本版是正式线发布：把 28.2.2 / 28.2.3 / 28.2.4 三个预发行版的全部内容汇总进 28.3.0，
  这三个预发行 Release 已从 GitHub Releases 删除（tag 也一并删除）；`v28.2.1` / `v28.2.0` / `v28.1.0`
  正式版保留。
- 内容与上面的 28.2.4 / 28.2.3 / 28.2.2 条目一致，不再重复；关键点：6 个议题全修（#78–#83）、
  音乐播放器（#77 + 歌词 / 迷你条 / 进度）、渲染器 Ironized Zink 回归与设备能力自动选择、AI 搜索修复、
  AI 工具 51→53（安装多任务 + 音乐控制）、游戏内「多人联机」入口、并行安装加固与 19 个议题修复。
- 版本号 `28.3.0 / 283000` 与预发行不同，APK 需要重新构建；已发布 tag 不改写，28.3.0 是新的 tag / 新的构建。
- 文档与介绍页（25 种语言）同步到 28.3.0 正式版口径。

### 28.2.4 预发行版（本轮修复）

- 议题 #78：**多任务并行下载 / 安装**。`GameDownloadViewModel` / `ModPackViewModel` 由单槽（一个 `installer` +
  一个 `installOperation`）改为按任务 id 的会话 Map，安装提示改为对话框队列（Success / Error 逐个弹、不互相覆盖）；
  `GameInstaller` / `ModPackInstaller` 改为每次安装独占临时子目录（只清自己的）；`InstallJournal` 按目标版本名 /
  临时目录分条写记录（兼容旧版单条 key，启动恢复两条都读）；下载页门闩改为「同一目标正在装才拒绝」；
  UI 镜像任务 id 前缀改为 `install_game_ui_`，与 AI 工具分开。重复点同一目标会给「正在下载 / 已安装」提示。
- 议题 #79：主页卡片拖动闪屏 / 闪退。`Reorder.kt` 只在「压住的 liftedKey 发生变化」时才 onMove（不再每帧整表重排），
  去掉脆弱的小范围 delta 补偿，改为「视觉位移 = 手指累计位移 - 布局位移」，让位动画 pending==0 时用 animateTo 平滑归位
  （不再 snapTo 硬归零）；`CardHomePage` 的世界 / 服务器条目补稳定 `key(orderKey())`，避免拖动中 pointerInput 重启。
- 议题 #82：`MusicPlayerController.progressRunnable` 旧实现在 `!isPlaying` 时直接 return 且不再 `postDelayed`，
  进度 / 时长从此永久停住；现在每 tick 刷新 position / duration（position 夹紧到 duration），
  播放 / 缓冲 / READY / pause / seek 边界都会刷新并保证轮询在跑；暂停时取消轮询但保留正确位置。
- 议题 #83：「返回游戏」胶囊残留 + 点击崩溃。主界面 ON_RESUME 立即刷新一次；点胶囊时当场 `isGameProcessAlive`
  校验，失效则收起并提示；`resumeGame` 返回 Boolean，进程不活直接不启动；`VMActivity.onCreate` 在初始化前校验
  启动 extras，缺失就安全 `finish()`（不再 `throw IllegalStateException("Unknown VM launch state!")`）。
- 议题 #80：新增 `game/music/Lyrics.kt`（LRC 解析：多标签 / offset / UTF-8 UTF-16 GBK / 1MiB 上限）；
  `MusicPlayerController` 暴露 `lyrics` / `currentLyricIndex` / `hasLyrics` / `reloadLyrics()`，切歌异步加载同名 `.lrc`；
  `MusicLibrary.saveLyrics()` 导入歌词（`.part` + 改名 + 解析校验）；通知栏播放中显示「上一行 + 当前行」（BigTextStyle）。
- 议题 #81：新增 `ui/screens/main/MusicMiniPlayer.kt`（顶栏下方 40dp 玻璃条：歌名 + 上一首 / 播放暂停 / 下一首，
  点条身进音乐页；非音乐页且有当前曲目才显示）；`LauncherTopBar` 加 `showMusicMiniPlayer: Boolean = true` 默认参数，
  `MainScreen` 调用点不变。
- 游戏内入口：`GameMenuSubscreen` 右侧菜单新增「多人联机」item（`game_menu_option_multiplayer`）→
  `GameScreen` 收起菜单后带 `MainActivity.EXTRA_OPEN_MULTIPLAYER` 回启动器，`MainActivity` 在 composition 的
  LaunchedEffect 里消费 extra：`clearWith(LauncherMain)` + `navigateTo(NormalNavKey.Multiplayer)`（游戏继续后台运行）。
- AI：`GameInstallTools` 由单槽 `active` 改为多会话 Map（并行安装 + `install_status` 列出全部），镜像任务 id 用
  `install_game_ai_` 前缀；新增 `ai/agent/tools/MusicTools.kt`（`music_status` / `music_control`），工具总数 51 → 53。
- 并行安装加固（#78 补丁）：`game/download/jvm_server/InstallerJvmGate.kt` 用进程级 Mutex 串行 JVM 安装阶段
  （`GameJVMRunner.runJvmRetryRuntimes`；`startJvmServiceAndWaitExit` 的 finally 收自己的服务，`cancelInstall` 不再全局停服务）；
  `engine/PathWriteLock.kt` 抽成共享「按目标路径分条锁」，下载 / 复制 / 合并共用；`InstallTargetRegistry.kt` 做跨入口同名租约
  （GameInstaller / ModPackInstaller / ModpackImporter 的 reserve/release，启动恢复 clearAll）；PackExporter 改独占
  `temp_modpack_exporter/export_<uuid>` 子目录、只清自己。
- #83 心跳判活：`VMActivity` 主线程 Handler 每 25s 刷新 `game_session.running`（`SystemClock.elapsedRealtime()`），
  `isGameProcessAlive()` = 文件存在 + 心跳 ≤90s + `:game` 进程存活，不再依赖 OEM 不可靠的 `IMPORTANCE_CACHED`。
- #79 逐张换位：`moveToAdjacent()` 每次只向目标方向挪一个可见项；`Reorder` 支持 2D（Row/FlowRow 横向拖动），
  移出组合项 `forget` 坐标。
- 音乐修尾：歌词文件改 `<完整音频文件名>.lrc`（旧 `<basename>.lrc` 只读兼容）；新增 `lyricsLoading`；
  修 `applyPositionAndDuration` 未 prepare 覆盖位置、seek 夹紧、prepareTrack 失败假状态、onPlayerError 后不重 prepare、
  删除曲目先删音频后删歌词等；音乐页横屏/矮屏布局重构。
- AI 修尾：`MusicTools` 位置 0 显示 `00:00`（时长未知才 `--:--`）、seek 回真实位置、曲库与播放器同步、
  play 失败如实报错；`GameInstallRunner` 加 onFinally 兜底结算（修「取消全部任务后永远显示安装中」）。
- 字符串：新增 `res/values*/strings_284_download.xml`、`strings_284_home.xml`、`strings_284_musicui.xml`。
- 文档：`music-player.md` / `downloads.md` / `task-panel.md` / `usage.md` / `ai-tools.md` 中英同步（篇数 78+78 不变）。

### 28.2.3 预发行版（本轮修复）

- 议题 #74：删除版本改为全屏**确定进度**（先扫描统计文件数 / 大小，再逐文件删；可取消）；实例开删前先挪进隐藏
  临时目录，取消时尽量 rename 回原路径恢复；删除任务挂在 `VersionsManager` 自己的作用域上，不再阻塞到像卡死。
- 议题 #72：安装成功 / 整合包命名 / 移动网络 / 通知权限等弹窗全局化，任何页面都会正常弹出；离开下载页不再取消或
  挂起安装；「取消全部任务」/ 任务面板取消后状态能正确复位。
- 议题 #73：安装过程写 journal，进程被杀后下次启动自动安全恢复（半成品清理 / 覆盖安装回滚旧 json+jar /
  整合包残留清理并提示重装）；资源文件先写 `.part` 再改名；修 `onStart` 异常导致的崩溃与永久「安装中」。
- 议题 #71：关于页更名「关于与插件 / About & Plugins」；`settings_tab_info_about` 中 / 英 / 繁三套改值，
  其他语言的泛指名保持不动。
- 议题 #68：多人联机页标题改为「多人联机」。
- 议题 #69 / #70：关于页四颗按钮等宽等高、右边缘对齐（按最长标签自适应，换语言不写死）。
- 议题 #76：收藏页顶部切换条由裸 `TabRow` 改为玻璃 / 胶囊样式，刷新按钮同套样式。
- 议题 #77：**新增内置音乐播放器（MVP）**——`game/music/`、`ui/screens/content/music/`、
  `res/values*/strings_283_music.xml`；前台服务 + 通知栏控制、音频焦点让位、拔耳机暂停、
  游戏内跨进程快照面板；曲库在私有目录 `files/music/`。
- AI 联网搜索：DeepSeek 官方搜索链路修复（超时 / 接口地址 / 错误分类），失败不再静默——结果里写明原因并
  兜底 DuckDuckGo；`update_ai_setting` 支持 `searchEngine` 与搜索 Key（留空复用主模型 Key）。
- 文档：新增 `docs/{zh,en}/music-player.md`，用户文档 77 → 78 篇。

### 28.2.2 预发行版（上轮修复）

- 议题 #65：版本设置 → 渲染器列表不再出现两条「跟随全局」（`getIDList()` 自带一条 + 手动又加一条）。
- 议题 #66：游戏内「等待游戏画面」提示卡不再被撑到全屏宽（`BackgroundCard.fillContentWidth`）。
- 议题 #67：移除国内特供 163 邮箱，唯一公开邮箱 `ZyNovaLauncher@outlook.com`。
- 任务系统：`stopAll()` 不再取消根协程作用域（否则「取消全部任务」后下载/安装全静默失效）。
- 收藏安装/导入不再把协程取消记成失败；「更新加载器」按钮误判修复；几处 modifier 重复叠加修复。
- 上游同步：Android 8.x 剪贴板崩溃、自动选 JRE 崩溃。

### 28.2.1 的结构性变化

- **`PlatformVersion` 不再用 lateinit 保存「主要文件」**：`CurseForgeFile` / `ModrinthVersion` 改为可空字段 +
  安全降级，并新增 `isFileInitialized`。原因是版本列表里只要残留一个「翻页被取消 / 初始化失败」的项，
  旧实现读到 `thisPrimaryFile` 就抛 `UninitializedPropertyAccessException`，在后台协程里属于**未捕获异常，
  会直接把启动器打崩**（28.2.0 线上崩溃日志）。**新增平台实现必须保证未初始化时 `platformFile*` 返回安全值、绝不抛异常。**
- **`getVersionByLocalFile` / `getVersionById` 返回前会补一次 `initFile`**（CurseForge / Modrinth）：
  按文件哈希反查出来的对象默认没有主要文件。收藏安装、更新检查都依赖这个契约，改实现时别去掉。
- **未成年人时段数据外置**到 `onboarding/MinorTimeGateData.kt`（`DATA_YEAR=2026`）。数据年份 < 当前年份时
  **fail-open**（不因缺数据误拦），只保留与数据无关的 20:00–21:00 时段。跨年只需改这一个文件 + 年份常量。
- **地区判定改三态**：`RegionGate.decision()` 返回 `Covered / Unsupported / Undetermined`；
  只有「确定国家且不在 `LegalRegions.ALL`」才进阻断页，判定失败（国家码空 + 时区反查异常）默认放行并记一次 WARN。
- **CI push 构建先跑单测**：`build_apk.yml` 在打包前执行 `./gradlew ZalithLauncher:test`。
  真实网络上传（`TestAbstractAPI`）与 ping 公共服务器（`TestServers`）的测试已 `@Ignore`，
  基准测试本来就是 `@Ignore`——**新增单测不要依赖外网**，否则 CI 会随机红。
- **官方签名证书 SHA-256 指纹已公开**在 README / README_EN「校验官方安装包」：签名密钥不换（换 key 会让老用户无法覆盖安装），
  改动签名配置前必须找维护者确认。

### 28.2.0 的结构性变化

- **卡片圆角 = 设置值 × 1.2**（`modernShapes`）：卡片槽位刻意比主圆角大，曲线更早开始；
  不要再把 `large` 槽位改回 ×1.0——维护者明确说那样像「急转弯」。
- **一键下载不再依赖实例上下文**：收藏页卡片（`FavoritesScreen`）与整合包搜索结果
  （`SearchModPackScreen.onQuickInstall`）都直接给下载按钮；没有实例上下文时装到当前实例。

### 28.1.6 的结构性变化

- **收藏页带安装上下文**：`FavoritesScreen(installTargetVersion, submitError)`。
  `DownloadScreen` 把 `ScreenBackStackViewModel.resourceInstallTarget` 透传进来，
  收藏卡片因此能显示「一键下载」；安装走 `quickInstallResource()`（同样递归装必需前置），
  从主页资源中心进入时该参数为 null，保持纯浏览。
- **收藏页卡片复用资源列表卡片**：直接使用 `ResultProjectLayout`（`compactActions = true`
  缩小 ♥ / 下载按钮）。不要在收藏页另写一套卡片，否则又会和资源下载页长得不一样。

### 28.1.3 的结构性变化

- **数据根目录 = `/ZyNova/.Minecraft`**（`PathManager.DIR_GAME`）。根目录只留 `logs` 与 `.Minecraft`；
  **实例根目录由 `GamePathManager` 决定**（默认 = `PathManager.DIR_GAME`），
  所以「搬到公共目录」必须同时改 `PathManager` 与 `GamePathManager`，只改一个会出现
  「迁移完成、实例还在私有目录」。旧的两个来源（`files/.minecraft` 实例、`files/games` 数据）
  由 `GameDirMigration` 一次性合到公共目录，校验通过后删除旧目录。
- **内置文件管理器根目录**用 `PathManager.userVisibleRoot()`（公共目录 `/ZyNova`），
  不要再写死 `DIR_FILES_EXTERNAL`。
- **整合包导入**走 `TaskSystem.appScope` + 全局任务队列（`ModpackImportViewModel.import()`），
  与 AI 的 `install_modpack` 同一套做法：不弹阻塞进度窗、退出页面继续、取消走任务面板。
- **联机页是「一个页面两种模式」**：`MultiplayerModeSwitcher`（屏幕中下方悬浮胶囊）切换
  `MultiplayerMode.TERRACOTTA / FRP`，选择保存在 `AllSettings.multiplayerMode`；
  樱花穿透内容被抽成 `FrpContent(isVisible)` 供两处复用。

### 28.1.1 / 28.1.2 的结构性变化

- **条款正文模块化**：`onboarding/LegalDocuments.kt` 组装「该语言正文 + 该地区补充条款」，
  正文本体在 `LegalBodies*.kt`，地区模板在 `LegalJuris*.kt`；新增语言只需补常量 + 一个分支。
- **条款版本独立**：`OnboardingState.CURRENT_LEGAL_VERSION` 是常量，不再跟 `BuildConfig.VERSION_NAME`。
- **地区表**：`LegalRegions.ALL` 共 59 个地区；判定用系统国家 + 时区反查（`android.icu.util.TimeZone.getRegion`）。
- **渲染器可用性**：`RendererInterface.isAvailableOnDevice()`，注册时过滤，设置里不显示本机跑不了的渲染器。
- **发布形态**：只有通用版 APK + mapping，`arm64` flavor 已删除。


> 发布地址：<https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.1.0>

> 📌 **关于 tag 与 main 的关系（约定）**
> **Release 的 tag 指向「打包该版本 APK 所用的那个提交」，main 可以比它更靠前。**
> 发布之后如果还要修文档，就直接追加提交并推到 main，**不回改已发布的 tag**：
> tag 与构建产物严格对应，文档更新则始终以 main 为准（用户看到的就是 main）。
> 27.1.0 / 27.1.1 / 27.1.2 都出现过这种情况（发布后又补了文档提交），属正常现象。

27.x 系列的核心目标是：**在自有的资源管理与 UI 基础之上，把 ZyNova 的能力开放给 AI Agent——
让 AI 不只是「告诉你怎么操作」，而是能直接动手完成。**

### 28.0.6 联网线程修复 + 本地文档生成（正式版）✅

1. **【P0】`web_search` 主线程网络请求**：三个联网工具的网络调用全部 `withContext(Dispatchers.IO)`；
   System Prompt 增加「`web_search` 失败 → 用 `fetch_webpage` 抓搜索页」的兜底指令。
2. **允许目录过严**：`AIToolSupport.allowedRoots()` 增加实例目录的祖先链与游戏路径根。
3. **`get_device_info` 的 JVM 上限误导**：改为「启动器进程堆上限」并注明不代表游戏内存。
4. **空壳日志**：`Logger.createLogFile()` 同秒复用以避免每次启动多一个 200B 文件。
5. **本地文档生成**（`ai/agent/tools/DocumentTools.kt`）：`create_docx` / `create_pptx` 手写 OOXML，
   不引入 POI；需「所有文件访问权限」，默认写 `Download/`。

### 28.0.5 AI 联网引擎 / 公有目录 / 自动导入 / 静默修复（正式版）✅

1. **搜索引擎可选**（`ai/AISettings.kt` + `ai/agent/tools/WebTools.kt` + AI 设置页）
   四选一，需要 Key 的引擎带「创建 API」直链，失败回退 DuckDuckGo。
2. **公有目录文件工具**（`ai/agent/tools/PublicFileTools.kt`）
   `public_list/read/write/mkdir/move_to_recycle_bin/import_from_public`，
   需要 `MANAGE_EXTERNAL_STORAGE`；删除统一进 `.recycle_bin`；禁止 `Android/data`、`obb`。
3. **任意文件自动导入**（`MainActivity#handleGenericImport`）
   分享 / 打开方式进来的非整合包文件 → 复制到 `imported/` 并 toast 路径。
4. **崩溃静默自动修复**（`AISettings.crashAutoRepair` + `MainScreen`）
   开启后不弹框，直接把崩溃信息交给 AI 并跳转对话页。

### 28.0.4 自适应遮罩 + AI 权限 UI（正式版）✅

1. **自适应遮罩**（`viewmodel/BackgroundViewModel.kt` + `ui/screens/main/MainScreen.kt`）
   壁纸解码成缩略图算平均亮度（BT.601），`MainScreen` 按亮度压 `3%~28%` 的 scrim；
   浅色文字压黑、深色文字压白；视频壁纸用 12% 兜底；换壁纸实时生效。
2. **AI 设置权限模式重做**（`ai/ui/AIConfigScreen.kt#PermissionOption`）
   药丸 → 可选卡片（图标 + 解释 + 单选），「完全放开」用错误色 + 警告图标。
3. **AI 联网工具**（`ai/agent/tools/WebTools.kt`）：`web_search` / `fetch_webpage` / `search_mcmod`，
   只读、可在设置关闭、`fetch_webpage` 防 SSRF（禁 localhost/内网）。
4. **崩溃提示 + 自动修复**（`utils/CrashGuard.kt`、`MainScreen`、`AIPendingPrompt`）：
   非 0 退出码记一条记录 → 回主界面弹提示 →「自动修复」把「帮我修复一下崩溃」交给 AI 并自动发送。

**未完成（下一版）**：议题 #44 崩溃自愈、#45 网络搜索/全局文件、#46 的「去边框 + 弹簧动效」部分。

### 28.0.3 下载页返回 + 樱花端口（正式版）✅

1. **返回只退一层 → 递归退到最深层**（`ui/screens/_Navigation.kt`）
   层级实际是「主界面 → 下载 → 资源类型 → 版本列表 → 版本详情」，
   之前只下探一层，退一层就把「下载」整块丢掉 → 直接回主界面。
   现在 `onBack` / `canGoBack` 递归找最深可退点。
2. **樱花端口识别支持中文客户端**（`frp/FrpManager.kt#LAN_PORT_REGEXES`）
   真机日志实测：中文客户端写的是 `本地游戏已在端口[25565]上开启`，英文才是
   `Local game hosted on port 25565`。现在英文 → 简中 → 通用兜底依次匹配；
   日志路径同时支持 `<gameDir>/logs/latest.log` 与 `<gameDir>/versions/<ver>/logs/latest.log`。
3. **端口输入框默认 25565 且始终可编辑**（`ui/screens/content/FrpScreen.kt`）
   去掉「识别成功就不给填」的逻辑；手动改过（`portTouched`）不被自动识别覆盖。

### 28.0.2 樱花按官方 OpenAPI 逐条核对 + 关于页合规补全（正式版）✅

依据真机日志 + 官方 `https://api.natfrp.com/docs/openapi.yaml` 逐条比对的修复版：

1. **隧道解析失败**：官方 schema 说 `export` 是字符串，真实接口给的是布尔 `false`；
   `remote` 也会在字符串与数字之间摇摆。两者都改成 `JsonElement` 宽松解析（`FrpModels.kt`）。
2. **端口识别在真机上必然失败**：Android 10+ 对普通应用屏蔽 `/proc/net/tcp`（EACCES）。
   新增游戏日志兜底：读各游戏目录 `versions/*/logs/latest.log` 尾部 128KB，
   匹配原版必写的 `Local game hosted on port <port>`（`FrpManager.detectPortFromGameLog`）。
3. **编辑隧道改名无效**：`/tunnel/edit` 只接受 `id/note/local_ip/local_port/extra`，
   没有 `name`/`remote`。编辑弹窗改为「名称只读 + 端口 + 备注」。
4. **删除/创建的服务端反馈被丢弃**：`{deleted, failed}` 里的 `failed`、
   创建返回的 `important_warning_for_ai` 现在都会显示（后者会弹窗）。
5. **关于页新增「开源与合规」**：GPL-3.0 全文 / 第三方声明 / 源码入口 + 版本号与包名 +
   Terracotta AGPL-3.0 提示。**已对外公开发布（抖音等），这块是硬要求**。
6. 节点下拉标注「多线」（`flag & 2048`）——公开游戏服务器必须用这类节点，否则封号不退款。

### 28.0.1 樱花连通 + 返回修复 + 游戏内回主界面（正式版）✅

真机反馈驱动的修复版。四个「用户真的用不下去」的问题都在这一版解决：

1. **樱花点启动没反应**：`frpc` 参数必须是官方形式的 `frpc -f <访问密钥>:<隧道ID>`。
   28.0.0 用的是 `--disable_log_color` + 环境变量 `NATFRP_TOKEN/NATFRP_TARGET`，
   樱花定制的 frpc **不读这两个环境变量**，进程起来立刻退出。改动位置：`frp/FrpManager.kt#start()`。
2. **樱花瓣一刷新就报错**（`HTTP 200 … Unexpected JSON token at offset 1`）：
   `FrpApi` 换成宽容解析（BOM / 顶层数组 / `{data}` / `{result}` / `tunnels|list|items` 都能吃），
   失败时把状态码 + 响应片段写进 `FrpApi` 日志。改动位置：`frp/FrpApi.kt`。
3. **返回键「一点就退出整个界面」**：顶栏返回以前是 `onBackPressedDispatcher.onBackPressed()`，
   而主界面**没有注册任何 OnBackPressedCallback** → 系统走默认行为 **finish 掉 MainActivity**。
   现在顶栏返回直接调导航 `onBack()`；`onBack()` 一次只退一层、**永不弹空栈**；
   系统返回键用 `BackHandler(enabled = canGoBack(...))` 接管。
   改动位置：`ui/screens/_Navigation.kt`、`ui/screens/main/MainScreen.kt`。
4. **游戏内回不到启动器（只能强杀）**：新增两条对称通道 ——
   游戏内菜单第一项「回到启动器主界面」（`backToLauncher()`，只把 MainActivity
   `REORDER_TO_FRONT`，`VMActivity` 继续活着）；启动器底部「返回游戏」胶囊
   （`resumeGame()`，靠 `isGameProcessAlive()` 轮询 `:game` 进程决定是否显示）。
   改动位置：`ui/activities/VMActivity.kt`（三个新函数）、`main/MainScreen.kt`、`game/elements/GameMenuSubscreen.kt`。

顺带做的（都是「不然还是要被投诉」的东西）：

- 樱花界面重做：类型固定 TCP、端口自动识别（`/proc/net/tcp{,6}` + `LISTEN` + 本 uid）、
  节点按 `FrpUser.groupLevel` 过滤、额度/实名提示卡、进页面自动刷新、
  frpc 输出里的地址**置顶 + 一键复制**
- AI 五个联机工具：`frp_status` / `frp_create_tunnel` / `frp_start_tunnel` /
  `frp_stop_tunnel` / `multiplayer_status`（新建隧道自动端口 + 自动节点）
- 编辑控制布局时返回键被 `if (!keyHandle) return` 静默吞掉 → 卡在编辑界面，现在交给 GameScreen 判断
- `FrpTools` 里 `FrpManager.user` 是 `StateFlow`，少写 `.value` 导致编译失败（CI 抓到）

**遗留**：`docs/zh/frp.md` / `docs/en/frp.md` 与联机篇需要按新流程（TCP 固定、端口自动识别、
等级过滤）再校对一遍。

### 28.0.0 导航重做 + 首页空状态 + AI 排版 + 樱花修复（正式版）✅

> 27.10.x 全部功能转正；本版主要是**把真机反馈的导航问题彻底修掉**。

**1. 返回键（重点，改动在 `ui/screens/main/MainScreen.kt`）**

教训：不要再用 `removeAndNavigateTo(clearBeforeNavKeys)` 做标签切换 —— 那个列表只包含
设置 / 下载 / 多人，栈里残留的 AI / 个性化会让「返回」跳到不相干的页面。

新模型（`openTab()`）：

- **标签页平级**：胶囊上的 5 个入口（AI / 多人 / 下载 / 个性化 / 设置）切换时，
  先 `backStack.removeIf { it !is LauncherMain }`，再压入目标页 → 任何标签页返回都回主界面；
- **标签页内部逐级**：设置子项、下载子项、「个性化 → 更多设置」用普通 `navigateTo` 追加 →
  返回回上一级（例如 个性化 → 更多设置 → 个性化）；
- `navigateToDownload()` 同步改成「清到主界面 + 压入下载」；
- 顶部返回按钮统一走 `onBack(stack)`，只剩一级时什么都不做。

**2. 首页空状态**：`cardHomePage()` 新增 `onOpenDownload`，
没有实例时显示「下载一个实例」按钮 → `LauncherScreen` 里接到 `navigateToDownload()`（下载 → 游戏）。

**3. 调色盘入口**：新增 `res/drawable/ic_palette_filled.xml`，胶囊里的个性化按钮改为调色盘图标，
并带选中态（`mainScreenKey is NormalNavKey.Personalization`）。

**4. AI 对话排版**：`AIChatScreen` 只渲染「有内容」的消息
（AI 每轮工具调用都会产生一条只有 toolCalls、没有正文的助手消息，之前它占一个列表项 + 一份间距，
导致「运行命令」行距参差）；行距统一 6dp、每行 `heightIn(min = 22.dp)`；滚动索引一并改用可见列表。

**5. 樱花内网穿透**

- 新建隧道：打开对话框时若节点为空会自动补拉；节点到达后自动选中第一个；
- 保存时给出可读错误（名称 / 端口 / 节点），不再静默 return（这是「点了没反应」的根因）；
- 修掉「电池优化」卡片材质只画在文字宽度上的错位（`BackgroundCard` 内容列补 `fillMaxWidth()`）。

### 27.10.2 玻璃地基 + 个性化页 + Quilt 保护 + AI 界面重做（测试版）🧪

> 状态：**测试版（pre-release）**，已发布：<https://github.com/zzy89216-gif/ZyNova/releases/tag/v27.10.2>
> 对应议题 #42 的第 1~4、6 项，外加两个真机反馈的 bug；议题 #42 已关闭，遗留项见第二节「27.10.2 遗留」。

**1. 玻璃地基（删掉「动态玻璃」这个概念）**

- 删除 `setting/enums/GlassLevel.kt`、`setting/enums/BackgroundBlur.kt`、
  `AllSettings.glassLevel` / `backgroundBlurType`、`SettingsInitializer` 的档位迁移、
  设置页对应的两张卡；旧键在启动时由 `removeLegacyGlassKeys()` 直接清掉（避免孤儿值）。
- `LauncherElements.kt`：删除 `liquidGlassHighlights()` / `drawGlassHighlights()` 与
  所有 `rememberInfiniteTransition`；`Background()` 只做**一次**模糊，
  半径上限 24dp、核心数 ≤ 4 的设备自动降到 12dp。
- `Modifier.backgroundGlass()` 保留旧签名（`blur` / `color` 已废弃），内部改为
  「竖直低透明度渐变 + 1px 亮边」；调用点都已处在 `Surface` / `clip(shape)` 内，
  因此不需要额外裁剪，滚动零开销。
- 卡片材质统一：深色用白色系、浅色用黑色系，强度由新设置 `codexGlassStrength`（2~16%）驱动。

**2. 个性化页**

- `NormalNavKey.Personalization` + `ui/screens/content/PersonalizationScreen.kt`；
  顶部胶囊调色盘直达，底部「更多设置」进 `设置 → 通用`。
- 新设置项：`codexGlassStrength`（int，%）、`launcherCornerRadius`（int，12~36dp）。
- 圆角由 `ui/theme/Shapes.kt` 的 `modernShapes()` 统一驱动（extraSmall×0.36 / small×0.54 /
  medium×0.73 / large×1.00 / extraLarge×1.36），设置页与个性化页读写同一套 `AllSettings`。

**3. 按钮层级**：`homeButtonGhostColor()` 因子改为深色 ×1.05 / 浅色 ×0.96，
`Modifier.homeButtonMaterial` 三档都补 1px 描边，去掉 `homeButtonSheen()` 常驻流光。

**4. Quilt 保护**：`ModIdentity` 扩成 `ProtectedApi` 枚举（Fabric / Quilted / Legacy Fabric API），
新增 `isProtectedApiProject` / `isProtectedApi` / `isDisableProtected` / `protectedApiName`，
`canonicalProjectKey` 归一到各自 `modId`；搜索、安装、模组管理（删除 + 禁用）、
AI `ContentTools` 全部走同一套判定。CurseForge 侧 Quilted / Legacy 的项目 ID 未核实，
因此只锁 Modrinth（代码里已注明，不按名称猜）。

**5. AI 对话界面**

- 工具 schema 由 `AIToolSchema.withIntentSummaryField()` 统一注入**必填** `summary`，
  `AIAgent` 执行前 `stripIntentSummary()` 剥掉，执行结果通过 `AIToolResult.summary` 回传 UI。
- `AIChatScreen.ToolCommandRow()`：单行 `运行命令 · 概括`，原始输出默认收起、点击展开，
  无卡片 / 无渐变 / 无边框；失败整行 error 色。
- 助手消息不再打印「调用了工具：xxx」。

**6. 陶瓦联机（安全子集）**

- 新增 `terracotta/RoomCode.kt`：34 进制 16 位房间码的归一化（全角 / 空格 / 连字符 /
  `U/` 前缀 / `I`→`1` / `O`→`0`）与 `mod 7` 双端序校验；房客对话框先用原生解析、
  失败再用归一化结果解析，并把整理结果回显给用户。
- `fetchNodes()` 缓存改为 **10 分钟 TTL**（原来永久缓存，官方节点更新后必须杀进程）。
- 建房 / 加房失败补引导文案（`terracotta_error_host_hint` / `_guest_hint`）。
- ⚠️ **未做**：PCL-FE 的「手动填游戏端口 + Socket 探测」——Android 端陶瓦由原生扫描
  局域网端口，额外的手填端口没有落点，硬加会误导用户（详见议题 #42 的备注）。

**7. 真机反馈的两个 bug**

- **返回键**：`MainScreen` 的 `onScreenBack` 原先是 `backStack.removeFirstOrNull()`，
  删的是**根节点**（Navigation3 里 `last` 才是当前页），表现就是「点了没反应」，
  随后栈状态错乱导致闪屏 / 卡死；改为与系统返回键同一个 `onBack(stack)`，只剩一级时不处理。
- **樱花内网穿透输入密钥直接报错**：`FrpUser` 把 `/v4/user/info` 的 `realname`（整数）、
  `group`（对象）、`sign`（对象）写成了 `Boolean` / `String`，反序列化必然失败；
  改为 `JsonElement` + 访问器（`isRealName` / `groupName` / `signedToday`），
  同时 `requireJson()` 把解析异常也转成可读的 `FrpApiException`。

### 27.10.1 樱花内网穿透 + 顶部胶囊 + AI Markdown（测试版）🧪

> 状态：**测试版（pre-release）**，只用于验证新功能，不是正式发行版。

**一、樱花内网穿透（SakuraFrp）**

- 入口：多人联机 → 樱花内网穿透；填入访问密钥即可使用
  （28.1.3 起两种联机方式收在同一页，用屏幕中下方的悬浮菜单切换，见「28.1.3 的结构性变化」）
- 能力：隧道列表 / 新建 / 编辑 / 删除 / 启动停止 / 复制地址 / 端口检测 / frpc 日志
- 安全：访问密钥用 Android Keystore AES-GCM 加密后存入 MMKV，只经 `NATFRP_TOKEN`
  环境变量传给子进程；命令行、日志、URL 里都不会出现明文
- 保活：`FrpService` 前台服务 + 常驻通知；页面提供电池优化白名单引导
- 组件：4 个 ABI 的 `libfrpc.so`（SakuraFrp 0.51.0-sakura-15.1），AGP 禁止 strip
- ⚠️ 同一条隧道不能被两个客户端同时连接（会互踢）；公开游戏服务器只能用「多线」节点

**二、顶部栏重做**

- 单行布局：左侧标题（内容与样式保持原样），正中液态玻璃胶囊
- 顺序：主菜单 / AI / 多人 / 下载 / 文件 / 个性化 / 设置；有下载任务时右端出现小圆环
- 新增 `ui/components/CodexGlass.kt`：半透明渐变 + 1px 亮边，**不做逐元素实时模糊**

**三、AI 聊天 Markdown（自研）**

- `ui/components/markdown/ZyMarkdown.kt`：标题、段落、加粗/斜体/删除线、行内代码、
  围栏代码块、表格、无序/有序列表、引用、分割线、链接
- 行内样式在解析阶段一次性生成 `AnnotatedString`，`remember(content)` 缓存解析结果
- 助手消息通栏显示，用户消息最大 82% 宽度

**四、未改动**

- 陶瓦联机保持 27.9.0 的实现，本次没有修改

**五、关键文件**

| 文件 | 说明 |
|---|---|
| `frp/FrpManager.kt` | 隧道 / 进程 / 端口检测 |
| `frp/FrpApi.kt` | SakuraFrp OpenAPI v4 |
| `frp/FrpSecret.kt` | Android Keystore 加密 |
| `frp/FrpService.kt` | 前台服务保活 |
| `ui/screens/content/FrpScreen.kt` | 内网穿透管理页 |
| `ui/screens/main/LauncherTopBar.kt` | 顶部玻璃胶囊 |
| `ui/components/markdown/ZyMarkdown.kt` | 自研 Markdown |

### 27.9.0 上游跟进 + 移除 Ironized Zink + LTW 实验性 + 收藏/导出/崩溃分析 🧪

> 状态：**已发布** <https://github.com/zzy89216-gif/ZyNova/releases/tag/v27.9.0>，
> 资产为 universal + arm64-v8a 两个 APK 与 `mapping.universal.zip`。

**一、移除 Ironized Zink**

- 删除渲染器实现、`game/renderer/ironizedzink/` 配置模型、`AllSettings.ironizedZink*`
  14 个设置项、独立参数页与导航键、`kopper-zink-release.aar`、Mesa 许可与 CREDITS
- 自动模式顺序曾改为 MobileGlues → GL4ES；旧配置中的 Ironized Zink UUID 会回退到列表首个
- ⚠️ 该移除已被后续补丁撤销：Ironized Zink 已**满血恢复**（见下方「Ironized Zink 恢复」）

**二、MobileGlues 2.0.1-dev**

- 四个 ABI 的 `libmobileglues.so` 均替换为上游 ZalithLauncher2 2.8.1 内置版本
- 新增 `MobileGluesMultidraw`：全局 `multidrawOrder` + 5 个按函数覆盖键
  （`multidrawOrderArrays` / `Elements` / `ElementsBaseVertex` / `ArraysIndirect` / `ElementsIndirect`）
- 设置页可上下调整顺序；关闭覆盖时从 `config.json` 删除对应键，避免「关了但还生效」
- 二进制对应 MobileGlues 提交 `97558a69`（含 `0f1e10b5` 的 multidraw grow-only 修复）

**三、LTW-Turbo（实验性，仅 arm64-v8a）**

- `LTWRenderer`：`opengles3_ltw`，`getRendererLibrary()` / `getRendererEGL()` 均为
  `libltw_turbo.so`；只注入 native 真正读取的 `LTW_*` / `LIBGL_NOERROR` 环境变量
- UI 标注「实验性 / 不推荐」；`AutoRenderer` 不包含它
- 许可 LGPL-3.0，二进制未修改；来源与源码见 `THIRD_PARTY_NOTICES.md`
- ⚠️ 其他 ABI 没有 `libltw_turbo.so`，非 arm64 设备选择它会加载失败

**四、收藏 / 导出 / 崩溃分析**

- 资源搜索结果卡片与项目详情页新增收藏按钮，直接写入 `FavoriteProjectsRepository`
- 导出只保留 Modrinth；CurseForge / MCBBS / MultiMC 导出器、枚举、入口全部删除
- 崩溃页新增「崩溃分析 · 怎么处理」：读日志末尾 512KB，识别缺前置 / 模组加载失败 /
  重复模组 / Java 版本 / 内存 / 渲染器 / 文件损坏 / 缺类，并给出操作建议

**五、AI 与登录**

- AI 设置页的模型与权限模式改为紧凑单选胶囊（FlowRow），不再整行大卡片堆叠
- AI 输入框字号 / 内边距 / 圆角调整
- 微软登录轮询改为显式读响应体，`authorization_pending` / `slow_down` 不再被误判为致命错误

**六、构建**

- Gradle 新增 `abi` flavor：`universal`（4 ABI）与 `arm64`（仅 arm64-v8a）
- 产物：`ZyNova-<版本>.apk` 与 `ZyNova-<版本>-arm64-v8a.apk`
- CI 上传路径改为 `**/*.apk`，两份 mapping 一并上传

### 27.8.1 27.8.0 的补丁版（下载进度反馈 + 任务面板 + 动画）✅

- **点下载后顶部没反馈（根因）**：`DownloadGameScreen.install()` 先提交镜像任务、后赋值 `installer`，
  镜像任务读到 `null` 就当装完了 → 立刻结束。修复：先等安装器挂上（上限 10s）再镜像进度
- **任务面板不再自动弹出**：`launcherTaskMenuExpanded` 默认 `false`；任务清空自动收起；
  老用户一次性迁移（MMKV 键 `taskMenuCollapsedMigrated`）
- **设置页动画统一**：`staggeredDelay()`，30ms 递增、总量封顶 180ms，不再 `index * 50ms` 无限拖尾
- ⚠️ **为什么必须发新版本而不是覆盖 27.8.0**：应用内更新按 `versionCode` 判断，
  同版本号替换 APK 老用户永远收不到更新

### 27.8.0 Agent 能装游戏 / 装整合包 / 改配置，下载彻底静默 ✅

> **已发布（含修补）**：<https://github.com/zzy89216-gif/ZyNova/releases/tag/v27.8.0>
> 本版本已按原样发布（tag `v27.8.0` → `1f82bc2`）。它已知的三处体验问题
> （点下载顶部没反馈 / 任务面板自动弹出 / 设置页动画拖尾）**不在 27.8.0 里修**，
> 而是以 **27.8.1** 补丁版发布 —— 同版本号替换 APK 不会触发应用内更新。

**一、收藏工具（`ai/agent/tools/FavoriteTools.kt`）**

- `list_favorites` / `remove_favorite`
  - 在线收藏与本地归档**分开返回、分开删除**，工具层也保证两者互不影响
  - 在线收藏可直接交给 `install_resource` 安装（复用现有链路，前置依赖照旧递归安装）

**二、游戏本体安装（`ai/agent/tools/GameInstallTools.kt`）**

- `install_game`：真实安装，复用 `GameInstaller`（与「下载 → 游戏」同一条链路）
  - 支持 vanilla / fabric / quilt / legacyfabric / forge / neoforge / optifine / cleanroom
  - 只必填 `game_version`；加载器版本自动取最新稳定版，实例名自动按
    `"<版本> <加载器> <加载器版本>"` 生成
  - Fabric 系自动带上对应 API 模组（与下载页一致，不要重复装）
  - 同名实例已存在且未传 `overwrite=true` 时**拒绝**，不静默覆盖
- 安装由 `GameInstallRunner` 统管：跑在 `TaskSystem.appScope`，另提交一个镜像任务把
  `GameInstaller.tasksFlow` 的平均进度写进全局任务队列 —— 顶部细进度条是唯一反馈
- `install_status` 报真实进度 / 当前步骤 / 最终结果；`list_downloadable_versions` 报可装版本号

**三、实例配置（`ai/agent/tools/InstanceConfigTools.kt`）**

- `get_instance_config`：人话读出启动配置（渲染器 / 驱动 / 图形 API / Java 运行时 / JVM 参数 /
  内存 / 隔离 / 完整性检查 / 控制布局 / 自定义目录 / 进服地址）+ `options.txt` 常用项
- `set_instance_config`：人话键名改 `VersionConfig`，**一次一项**，写前读、写后回读校验；
  渲染器标识符、图形 API、隔离状态都有取值校验
- `set_game_option`：只改 `options.txt` 指定行，改前备份 `options.txt.bak`，`value` 传空串 = 删键
- ⚠️ 不要再让模型直接 `write_file` 写 `version.config`（少字段 / 枚举拼错就会让整份配置失效）

**四、整合包安装（`ai/agent/tools/ModPackTools.kt`）**

- `install_modpack`：复用 `ModPackInstaller`（与「下载 → 整合包」同一条链路）
  - 只必填 `platform` + `project_id`；`version_id` 不传则优先最新**正式版**
  - 会自动 `initFile()` 过滤掉拿不到下载链接的版本
  - 两个必须「立刻答复」的回调：
    - `waitForVersionName` → 直接用整合包名（非法字符替换、重名加序号）
    - `waitForConfirmMobileData` → 直接 `true`（AI 侧没有确认弹窗，否则会永久挂起）
  - 进度镜像 `installer.tasksFlow` 到 `TaskSystem`；**等安装器真正结束后**才把结果返回给模型
- ⚠️ 整合包**不是**普通资源：`ResourceInstallManager.install()` 会拒绝 `MOD_PACK`，
  `install_resource` 命中整合包时会把模型引导到 `install_modpack`

**五、资源下载与安装链路（本轮复查）**

- `install_resource` 增加**资源类型自动探测**：`ResourceManager.detectType()` 走
  `getProjectByVersion()` + `PlatformProject.platformClasses()`，探测失败退回模型给的类型
  - 类型决定安装目录（`mods` / `resourcepacks` / `shaderpacks` / `saves`），猜错等于「装好了看不到」
- **整合包在统一资源模型里没有安装目录**（`PlatformClasses.MOD_PACK.versionFolder = NONE`），
  因此 `ResourceInstallManager.install()` 直接拒绝 MOD_PACK，AI 侧也会先拦截并提示去整合包流程
  - ⚠️ 不要试图用 `install_resource` 装整合包：那会把压缩包丢进游戏根目录
- AI 资源安装改为走 `TaskSystem`（`installResourceWithProgress`）：进度进顶部细进度条、可取消，
  取消时通过 `onFinally` 兜底完成 deferred，模型不会卡在等待上
- 「已装过」与「装好了」在返回文本里区分开（安装文件数 0 ≠ 失败）

**六、AI 的定位：Agent，不是聊天机器人（27.8.0 收尾）**

- ⚠️ **默认权限模式已改为「完全控制」**（`AISettings.permissionMode`）
  - `AISettings` 里有一个**只执行一次**的迁移（MMKV 标记 `aiPermissionModeMigratedToFull`）：
    老设备升级上来会被强制切到完全控制，之后用户手动切回「操作确认」不会再被覆盖
  - 为什么改：每步都弹确认会让 Agent 退化成「只会给建议的聊天框」；
    安全网仍然保留 —— 「操作确认」模式、死循环检测、随时停止、写操作审计日志一个都没删
- 文案：输入框提示语 + 空状态示例改成「让它干活 / 直接下命令」，不再暗示这是一个问答机器人
- 提示词新增「你是 Agent：默认替用户做完」一节：
  多步任务自己连着做（查 → 改 → 再确认 → 汇报），只有不可逆且有歧义、或超出工具能力时才停下来问
- 输入框：`SmallOutlinedEditField` 的 `label` 是**固定标题**，不能当提示语用；
  AI 输入框改用 `placeholder` + 新增的 `minLines` / `maxLines`（最多 5 行，超出框内滚动）

**七、任务面板与下载反馈（27.8.0）**

- 顶部那条**不确定进度**小进度条只在有任务时出现，任务结束自动隐藏；点击展开任务面板
- 任务面板的每一条现在都是「详细条目」：标题 → 当前步骤 → 进度条 → 百分比 → 速度 → 取消
  - `Task` 新增 `title` 状态（`updateTitle()`）；**没有加构造参数**，避免动到全部 `Task.runTask` 调用点
  - 需要标题的任务自己调：`main_task_install_game` / `main_task_install_modpack` / `main_task_install_resource`
  - 没设标题的任务回退显示 `message`，再没有就显示「正在处理…」
- 游戏本体 / 整合包 / 资源安装全部进 `TaskSystem`：**同一个列表里共存**，可同时跑、可单独取消
- 取消会连带取消真正的安装器（`GameInstaller.cancelInstall()` / `ModPackInstaller.cancelInstall()`），
  不会出现「界面说取消了、后台还在下」
- 已删除死代码 `ui/components/DownloadTasksIndicator.kt`（大进度卡片残留）

**八、NeoForge 下载失败/卡顿（27.8.0 修复）**

- 根因：`BMCLAPI.kt` 的镜像映射只覆盖 `maven.neoforged.net/releases/net/neoforged`，
  但 NeoForge 的 47 个库里有三分之二在**同一仓库的其它路径**下：
  `cpw/mods/securejarhandler`、`org/ow2/asm/*`、`net/fabricmc/sponge-mixin`、
  `com/electronwill/night-config/core`、`net/minecrell/terminalconsoleappender`
  - 这些库直连国外 → 单个文件超时 → 批量下载的 `BatchDownloader` 停摆看门狗（`STALL_ABORT_MS = 120s`）
    判定整批停摆 → 安装直接失败
- 修复：前缀改为整段 `https://maven.neoforged.net/releases` → `BMCLAPI.MAVEN.url`
  - ⚠️ 依据是实测：BMCLAPI 的 `/maven` 代理**整个** maven.neoforged.net 仓库
    （`/maven/cpw/mods/...`、`/maven/org/ow2/asm/...`、`/maven/net/fabricmc/...` 均 302 → 200）
  - 镜像缺的制品仍会快速 404（`HostHealth` 不会把 404/410 记成主机故障），由换源机制回退官方
- 排查工具链提醒：`NeoForgeVersions` 的两个 meta 接口（官方 / BMCLAPI `neoforge/meta/...`）实测都可用，
  版本列表不是这次的瓶颈

**九、下载与提示词**

- 下载页移除大块进度卡片，只保留顶部细进度条；游戏本体安装静默无弹窗
- 系统提示词新增「默认就能干活，不需要用户先配置」「实例配置」两节，
  并把「游戏本体不能下载」的旧说法改成 `install_game` 的正确用法

**十、27.8.0 发布后修复（同日）**

- **点下载顶部完全没反馈（根因）**：`DownloadGameScreen.install()` 先提交镜像进度任务、
  后赋值 `installer`，任务读到 `null` 就以为装完了 → 立刻结束，顶部进度条一闪都不闪。
  修复：镜像任务先等安装器挂上（上限 10s），再镜像进度；只由 `onInstalled` / `onError` 结束
- **点下载就自动弹出详细任务面板**：`launcherTaskMenuExpanded` 默认值 `true` → `false`；
  任务清空时自动收起；老用户用 MMKV 键 `taskMenuCollapsedMigrated` 一次性迁移
- **设置页动画参差不齐 / 滚动发卡**：`AnimatedColumn` / `AnimatedRow` / `AnimatedLazyColumn`
  统一走 `staggeredDelay()`（默认增量 30ms、总量封顶 180ms），不再 `index * 50ms` 无限拖尾

**十一、涉及文件（27.8.0）**

| 文件 | 改动 |
|---|---|
| `ai/agent/tools/GameInstallTools.kt` | **新增**：`install_game` / `install_status` / `list_downloadable_versions` + `GameInstallRunner` |
| `ai/agent/tools/ModPackTools.kt` | **新增**：`install_modpack`（复用 `ModPackInstaller`，含实例名去重与取消联动） |
| `ai/agent/tools/InstanceConfigTools.kt` | **新增**：`get_instance_config` / `set_instance_config` / `set_game_option` |
| `ai/agent/tools/FavoriteTools.kt` | **新增**：`list_favorites` / `remove_favorite` |
| `ai/agent/tools/ResourceTools.kt` | `install_resource` 自动识别类型 + 走 `TaskSystem` + 拒绝整合包；`search_resources` 支持 `type=modpack` 并按平台支持类型过滤 |
| `ai/agent/tools/AITools.kt` | 注册三组新工具（总数 34） |
| `ai/agent/tools/AIToolBuilders.kt` | 新增 `strOrEmpty()`：区分「没传」与「传了空字符串」 |
| `ai/AISettings.kt` | 默认权限模式 → `FULL_CONTROL` + 一次性迁移（`aiPermissionModeMigratedToFull`） |
| `viewmodel/AIChatViewModel.kt` | 系统提示词新增「你是 Agent」「默认就能干活」「实例配置」等规范 |
| `ai/ui/AIChatScreen.kt` | 输入框改用 `placeholder` + `maxLines`；文案改为 Agent 口吻 |
| `ui/components/InputFields.kt` | `SmallOutlinedEditField` 新增 `minLines` / `maxLines`（单行时强制 1） |
| `coroutine/Task.kt` | 新增 `title` 状态与 `updateTitle()`（**不改** `runTask` 构造参数） |
| `ui/screens/main/MainScreen.kt` | 任务面板：标题 / 步骤 / 进度 / 速度 / 取消 + 「正在进行 N 个任务」 |
| `game/addons/mirror/BMCLAPI.kt` | NeoForge 镜像前缀改为整个 `maven.neoforged.net/releases` 仓库 |
| `game/download/resources/ResourceManager.kt` | 新增 `detectType()`（向平台确认真实资源类型） |
| `game/download/resources/ResourceInstallManager.kt` | 拒绝 `MOD_PACK`（兜底，避免压缩包被丢进游戏根目录） |
| `game/download/assets/_Download.QuickInstall.kt` | 安装任务加标题 |
| `ui/screens/content/download/DownloadGameScreen.kt` | 安装任务加标题 |
| `res/values*/strings.xml` | 新增 `main_task_count` / `main_task_working` / `main_task_install_*`；AI 文案改写（en / zh-CN / zh-TW / ja） |
| `ui/components/DownloadTasksIndicator.kt` | **删除**（大进度卡片残留，无调用方） |
| `setting/AllSettings.kt` | `launcherTaskMenuExpanded` 默认值改为 `false` |
| `setting/SettingsInitializer.kt` | 一次性迁移 `taskMenuCollapsedMigrated`（把旧用户的展开状态收起） |
| `ui/screens/main/MainScreen.kt` | 任务清空时自动收起任务面板 |
| `ui/components/_AnimatedColumn.kt` / `_AnimatedRow.kt` | 新增 `staggeredDelay()`，错峰延迟统一并封顶 |

### 27.7.2 渲染器页面拆分 + 资源收藏并入 ✅

**一、渲染器详细参数拆页（按反馈）**

- 新增三个独立页面：`Settings.RendererAdvancedMobileGlues` / `RendererAdvancedZink` / `RendererAdvancedGl4es`
- 「设置 → 高级设置」只保留三个入口卡；渲染器设置里的状态卡按当前选中项跳到对应页
- 三页复用设置中心原生骨架，参数与接线位置不变（GL4ES 环境变量、MG `config.json`、Zink 的 MMKV 键）

**二、资源收藏（搬上游 ZalithLauncher2）并入收藏页**

- 数据层照搬：`game/download/assets/favorites/`（`FavoriteProject` / `_MMKV` / `FavoriteProjectsRepository`）
- 存储沿用上游 MMKV 键名，便于以后从上游迁移
- 收藏页改为两段：在线收藏 / 本地归档；在线条目可看详情并安装到实例（走统一安装链路，含自动前置）
- 下载页左侧栏新增「收藏」分类
- ⚠️ 上游用到 `PlatformProject.platformAvailable()` / `platformAuthors()`，本仓库没有：
  已改为「标题判空」与单作者字段适配，不要照抄上游原样

**三、涉及文件**

| 文件 | 作用 |
|---|---|
| `game/download/assets/favorites/*` | 上游收藏数据层（FavoriteProject / MMKV / Repository） |
| `ui/screens/content/settings/RendererAdvancedScreens.kt` | 三个渲染器参数独立页 |
| `ui/screens/content/FavoritesScreen.kt` | 两段式收藏页（在线 + 本地归档） |
| `ui/screens/NormalNavKey.kt` | 新增三个渲染器页导航键 |
| `ui/screens/content/DownloadScreen.kt` | 左侧栏「收藏」入口 |

### 27.7.1 收藏与本地归档（议题 #39）✅

**一、能力**

- 入口：`设置 → 高级设置 → 收藏与本地归档`（`NormalNavKey.Favorites`）
- 用 SAF `OpenDocument` 选文件，不申请任何存储权限
- 文件**复制**进 `files/favorites/files/<sha256 前 16 位>-<名字>`，原文件不动
- 边复制边算 SHA-256；已存在同哈希 → 提示「已经收藏过了」，不重复占用空间
- 索引：`files/favorites/index.json`（临时文件 + 改名写入，避免半个索引）
- 删除归档只删副本 + 记录，二次确认；**在线收藏与本地归档互不影响**

**二、类型识别（结构优先，扩展名兜底）**

| 结构特征 | 类型 |
|---|---|
| `level.dat` | 存档 |
| `modrinth.index.json`；或 `manifest.json` + `mods/` | 整合包 |
| `pack.mcmeta` + `assets/` | 材质包 |
| `pack.mcmeta` + `data/`（无 `assets/`） | 数据包 |
| `shaders/` | 光影 |
| `.jar` | 模组 |

**三、⚠️ 约束**

- 只存**相对文件名**，不存绝对路径（应用数据迁移后仍然有效）
- 导入失败必须清理临时文件，不允许出现「提示成功但文件不完整」的记录
- 不要把归档目录放到外部存储：SAF 临时授权过期后文件就读不到了
- 卸载应用会清掉私有目录，界面必须继续保留这条提示

**四、按反馈做的界面调整（同属 27.7.1）**

| 反馈 | 处理 |
|---|---|
| 首页按钮材质放动态玻璃下面，只有开启玻璃才出现 | `LauncherSettingsScreen`：材质卡移到玻璃卡之后并加 `glassLevel == On` 条件；玻璃卡在材质卡隐藏时自己收底 |
| 删掉界面世代，默认新版 | `Theme.kt` 固定 `isClassic = false`；`AllSettings.uiGeneration` 仅保留为旧配置兼容项，不再参与渲染 |
| 启动器名称下移 | 独立成一张卡，放在「背景设置」与「主页设置」之间 |
| 高级选项要能改三个渲染器的所有参数 | 新增 `settings/AdvancedSettingsScreen` 的渲染器详细参数分组：MobileGlues（GL 版本 + ANGLE + 7 个高级键）、Ironized Zink（预设 + GL 版本 + 12 个开关）、GL4ES（mipmap + 3 个开关）；GL4ES 的 5 个环境变量与 MobileGlues 的 `config.json` 高级键都已真正接线 |
| 全局渲染器下面那张卡重做 | `RendererStatusCard`：`auto` 时 `onClick = null`（点了没反应、也不变灰）；选中具体渲染器后点击跳到「高级设置」的详细参数 |
| 自动排列顺序写了两遍 | 删除独立的自动说明卡，只在状态卡里保留一处 |

**五、涉及文件**

| 文件 | 作用 |
|---|---|
| `game/favorites/FavoriteEntry.kt` | 记录模型与类型枚举 |
| `game/favorites/FavoriteStore.kt` | 索引读写、去重查询、总占用、删除 |
| `game/favorites/FavoriteImporter.kt` | SAF 复制、SHA-256、结构识别、失败清理 |
| `ui/screens/content/FavoritesScreen.kt` | 收藏页 UI（导入 / 列表 / 详情 / 完整性校验 / 安装 / 导出 / 删除 / 总占用） |
| `ui/screens/NormalNavKey.kt` | 新增 `Favorites` |
| `ui/screens/main/MainScreen.kt` | 注册收藏页路由 |
| `ui/screens/content/settings/AdvancedSettingsScreen.kt` | 高级设置里的入口 |
| `ui/screens/content/SettingsScreen.kt` | 传递 `toFavorites` / `toSettingsScreen` 导航 |
| `game/favorites/FavoriteInstaller.kt` | 一键安装到实例 + SHA-1 反查平台版本 + 自动装前置 |
| `game/renderer/RendererVersions.kt` | 内置渲染器版本唯一事实来源 |
| `setting/AllSettings.kt` | 新增 GL4ES 与 MobileGlues 高级参数 |

### 27.6.1 首页按钮回修 + 允许作弊 ✅

**一、顶部 5 个按钮回档（用户明确要求）**

- 文件夹 / AI / 多人 / 下载 / 设置这 5 个顶部入口恢复为 27.6.0 之前的原样，
  **不再套用首页按钮材质**：`MainScreen` 里与 `HomeButtonMaterial` / `homeButtonMaterial` /
  `homeButtonTextStyle` 相关的接线已全部移除
- ⚠️ **不要再给这 5 个入口加材质**；用户的原话是「回档，回到之前的样子，然后不要动它」

**二、首页按钮改为「幽灵按钮」+ 缩小并排**

- `ui/components/HomeButtons.kt` 新增 `homeButtonGhostColor()`：
  取 `cardColor()`，浅色主题压暗约 **1.5%**、深色主题提亮约 **2%**；
  **不提高 alpha、不加描边**，并保留透明度让图片 / 视频背景实时透出
- `HomeMaterialButton` / `HomeMaterialChip` 默认 `containerColor` 改为幽灵色，
  `contentColor` 用 `onCardColor()`；快捷创建不再传固定 `secondaryContainer`
- **移除全部描边**：Transparent 与 LiquidGlass 分支都不再画 border
- 液态玻璃保留 Haze + 流光，但默认档位（幽灵按钮）不额外叠模糊，
  避免「按钮上又盖一层玻璃」和背景动态玻璃打架
- 启动、创建世界、添加服务器、世界 / 服务器条目全部使用同一套幽灵底色
- **快捷按钮缩小并移到标题右侧**：创建世界 / 添加服务器改为小尺寸文字按钮
  （`minHeight = 28.dp`、`labelSmall`），和启动按钮（`32.dp`、`labelMedium`）并排；
  不再单独占一整行
- ⚠️ 默认（Default）只是比幽灵档略实一点（alpha 上限 0.92），仍然保留透明度，
  不锁成死色

**三、创建世界按版本自适应（重点）**

26.1 重构了存档格式，继续用 1.12.2 模板硬套很容易出问题，因此 `WorldCreator` 改为双路径：

- **MC 26.1+**：直接写 26.x 真实结构
  - `level.dat`：`difficulty_settings`（字符串难度 + hardcore/locked）、`spawn`、
    `Version{Id, Name}`、`version_history`、`DataVersion`、`allowCommands`、`DataPacks`
  - `data/minecraft/world_gen_settings.dat`：`data.seed` + 三个维度的完整生成器
  - `data/minecraft/game_rules.dat`：`minecraft:keep_inventory`
  - `DataVersion` 映射：26.1 = 4786、26.2 = 4903、26.3 = 5023；
    26.4+ 暂时沿用 5023 作为旧基线，让 DataFixer 升级
  - 已用**真实 26.1 / 26.3 服务端**加载过按此结构生成的世界，确认可正常启动、
    `keep_inventory` 生效
- **MC 1.12.2 ~ 26.0**：继续写 1.12.2 兼容层 + 原版 DataFixer
- **低于 1.12.2**：`WorldCreator.supports()` 返回 false，首页不显示「创建世界」
- 写完统一 `verifyWorld()` 回读：
  - 普通版本检查 `level.dat` 的 `Data/LevelName`
  - 26.x 额外检查 `world_gen_settings.dat` 的 `data.seed` 与 `game_rules.dat` 的 `data`
  - 失败会删除半成品目录，不再「提示成功但世界坏掉」
- `CreateWorldDialog` 新增「允许作弊」开关：
  - 写入 `allowCommands`（普通版本 `Data/allowCommands`，26.x 同名字段）
  - **按版本自适应**：Minecraft 1.4 之前不展示开关，并按 `0` 写入；1.4 及以上正常展示

**四、Fabric API 加载状态**

- 选择 Fabric 但 Fabric API 列表仍在加载时，只显示「正在加载中」，
  安装按钮暂时不可用，**不再显示「禁止安装」**
- 加载成功并自动选中 Fabric API 后才允许安装
- 加载失败 / 列表为空才显示「拒绝下载」原因

**五、多语言文档**

- **简体中文改为默认 README**：`README.md` 现在是中文；原英文内容移至 `README_EN.md`
- 新增 **`README_KO.md`（韩语）** 与 **`README_RU.md`（俄语）**
- `README_ZH_CN.md` 保留为兼容旧链接的入口页，指向 `README.md`
- 六语言选择器统一为：简体中文 / English / 繁體中文 / 日本語 / 한국어 / Русский

**六、涉及文件**

| 文件 | 作用 |
|---|---|
| `ui/screens/main/MainScreen.kt` | 顶部 5 个入口回档（27.6.1） |
| `ui/components/HomeButtons.kt` | 幽灵底色 + 移除描边 + 可调尺寸（27.6.1） |
| `ui/screens/main/card_home/CardHomePage.kt` | 快捷按钮缩小并排、按版本隐藏创建世界（27.6.1） |
| `ui/screens/main/card_home/QuickCreateDialogs.kt` | 允许作弊 + 版本自适应（27.6.1） |
| `game/version/saves/WorldCreator.kt` | 26.x 新格式 / 1.12.2 兼容层双路径 + 回读验证（27.6.1） |
| `ui/screens/content/download/game/DownloadGameWithAddonScreen.kt` | Fabric API 加载中状态（27.6.1） |
| `README.md` / `README_EN.md` / `README_KO.md` / `README_RU.md` | 中文默认 + 英/韩/俄 README（27.6.1） |

### 27.6.0 图标修复 + 首页交互升级 + Fabric API 防呆 ✅

**一、议题 #31：图标被放大裁剪**

- 27.5.1 的桌面图标是「放大 1.35 倍后居中裁剪」，自适应前景又是整幅 864px 直接铺满，
  系统遮罩只显示中间 ~72/108，导致用户看到的是被裁掉一圈的放大图
- 现在：
  - 桌面 / 圆形图标直接使用整幅徽章图，**不再放大裁剪**
  - 自适应前景从原图按 HSV 抠掉深蓝底与徽章描边，只留方块 / 轨道 / 星形，
    再缩到 **66% 安全区**；圆形 / 方形 / squircle 遮罩都不会切到主体
  - 单色图标同样缩进安全区
  - `assets/icon.png`（多语言 README 顶部）换成当前品牌图标，不再残留旧角色图
- ⚠️ 自适应前景是**透明美术层**，背景由 `ic_launcher_bg` 提供；
  不要再把整幅带底色的徽章图直接当前景用

**二、议题 #33 模块一：首页按钮材质**

- 新增 `setting/enums/HomeButtonMaterial.kt`：`Default / Transparent / LiquidGlass`，
  `AllSettings.homeButtonMaterial` 默认 **Transparent**
- `ui/components/HomeButtons.kt`：
  - `rememberHomeButtonMaterial()` 统一降级：**减少动态效果** 或 `glassLevel == Off` 时，
    液态玻璃一律降级为透明，不执行实时模糊
  - `Modifier.homeButtonMaterial(...)`：Default 实心 / Transparent 半透明+描边 /
    LiquidGlass 走 `backgroundGlass`（Haze）+ `drawBehind` 渐变高光
  - **绝不使用 `renderEffect`**，文字层始终清晰；非默认档位统一加 2dp 文字阴影
  - `HomeMaterialButton` / `HomeMaterialChip` 供首页按钮复用
- 接入范围：首页启动按钮、快捷创建入口、世界 / 服务器条目、首页顶部导航图标
- ⚠️ 顶部导航只在首页套用材质；进入设置 / 下载等页面后恢复原样
- ⚠️ **27.6.1 已按反馈回档顶部导航**：5 个入口恢复原样，不再套用材质；
  详见上方 27.6.1 章节。后续不要再动这 5 个入口
- ⚠️ 液态玻璃的流光与 `backgroundGlass` 保持同一性质：只有缓慢移动，没有明暗脉动；
  改这里时不要引入频闪，否则要补回光敏性警告

**三、议题 #33 模块二：首页一键创建世界 / 添加服务器**

- 新增 `game/version/saves/WorldCreator.kt`：
  - 在实例 `saves/<文件夹名>/level.dat` 写入 OpenNBT
  - **不直接写现代 `WorldGenSettings`**：缺 `dimensions` 会被原版判定为
    `No key dimensions`，世界直接打不开
  - 写 **1.12.2 兼容层**（`LevelName` / `RandomSeed` / `GameType` / `Difficulty` /
    `GameRules.keepInventory` / `generatorName` / `Version{Id=1343}`），
    由原版 DataFixer 在首次进入时升级到当前版本
  - ⚠️ **27.6.1 起**：26.1+ 已改为直接写 26.x 新格式；这里的 1.12.2 兼容层只用于
    1.12.2 ~ 26.0，详见上方 27.6.1 章节
  - ⚠️ **`level.dat` 必须 gzip 压缩**：`NBTIO.writeFile(..., compressed = true, ...)`。
    Minecraft 与 `SaveUtils` 都按压缩格式读取，写成未压缩会被判为坏档
  - 种子：纯数字直接用，文本按 Minecraft 的字符串哈希，留空随机
  - 文件夹名只做文件系统清洗（替换 `\ / : * ? " < > |`），`LevelName` 保留原文；
    重名自动追加 `(2)`、`(3)`，不覆盖旧存档
- 新增 `game/version/multiplayer/ServerListWriter.kt`：复用 `AllServers` 读改写
  `servers.dat`，保留 `servers.dat_old` 备份；写完会**回读校验**服务器确实落盘，
  避免 `AllServers.save` 吞掉异常时出现「提示成功、进游戏却没有服务器」
- 新增 `ui/screens/main/card_home/QuickCreateDialogs.kt`：创建世界 / 添加服务器对话框
- 首页卡片新增「+ 创建世界」「+ 添加服务器」；创建完成后直接 quickPlay 进图 / 进服
- ⚠️ `--quickPlaySingleplayer` 需要的是**世界文件夹名**，不是 `LevelName`；
  旧代码传的是 `HomeWorld.name`（显示名），27.6.0 已改为 `saveFile.name`
- ⚠️ 旧版本（不支持 quickPlay）仍会正常启动到主菜单，不会因为参数被忽略而报错

**四、Fabric API 防呆（用户要求）**

Fabric API 是大量 Fabric 模组的必需前置，但手动装一份、安装器再自动装一份，
就会出现两个副本。现在按「锁死 + 不显示」处理：

- **下载黑名单**：
  - Modrinth / CurseForge 搜索结果直接过滤 Fabric API（`P7dR8mSH` / `306612`），不显示
  - `ResourceManager.matchVersion / installVersion` 与 `ResourceInstallManager.buildInstallPlan`
    在入口处抛 `ResourceMatchException.Blacklisted`，即使拿到直链也不能手动安装
  - 依赖解析仍然可以自动安装 Fabric API（走 `collect`，不经过黑名单入口）
- **游戏下载页强制前置**：
  - 选择 Fabric 后自动选中 Fabric API；列表为空 / 检测不到时，下载按钮直接拒绝并显示原因
  - 移除 Fabric API 的独立选择列表（它由安装流程自动加入）
- **只保留一份 / 不可卸载 / 不可禁用**：
  - 模组管理里 Fabric API 不显示删除按钮（`isDeleteProtected`），也不显示禁用开关
  - 批量删除会跳过它，AI `delete_mod` 同样拒绝
  - `GameInstaller.addMod` 在装 Fabric API 时，只要目标 `mods` 里已有任意
    `fabric-api*` 文件，就不再下载第二份（即使自动选中的是另一个版本）
  - `ResourceInstallManager` 同样：只要本地已有 Fabric API，就不再计划第二份，
    即使版本不兼容也只记录日志（防呆优先于自动升级）
  - AI 系统提示词加入同样的硬性限制；`set_mod_enabled` 与 `delete_mod` 工具层也会拒绝操作 Fabric API
- ⚠️ 这套是**防呆**，不是权限系统：仍可通过文件管理器直接改文件；
  但启动器内所有入口都不再提供删除 / 禁用 / 二次安装

**五、顺带修复**

- `SaveUtils` 读 `Difficulty` 时补上 `ByteTag` 回退：原版 `level.dat` 存的是 Byte，
  旧代码只读 Int，导致存档难度一直显示「普通」

**六、涉及文件**

| 文件 | 作用 |
|---|---|
| `setting/enums/HomeButtonMaterial.kt` | 三档按钮材质枚举（27.6.0，议题 #33） |
| `ui/components/HomeButtons.kt` | 材质绘制、降级、文字阴影、按钮组件（27.6.0；27.6.1 改为幽灵按钮） |
| `game/version/saves/WorldCreator.kt` | 写 `level.dat`（27.6.0 兼容层；27.6.1 扩展为版本自适应） |
| `game/version/multiplayer/ServerListWriter.kt` | 追加 `servers.dat`（27.6.0，议题 #33） |
| `ui/screens/main/card_home/QuickCreateDialogs.kt` | 创建世界 / 添加服务器对话框（27.6.0） |
| `ui/screens/main/card_home/CardHomePage.kt` | 快捷入口、材质接入、世界文件夹名修正（27.6.0） |
| `ui/screens/main/MainScreen.kt` | 顶部导航材质（27.6.0；27.6.1 已回档） |
| `game/version/mod/ModIdentity.kt` | 已有 Fabric API 稳定身份；黑名单复用（27.5.0 / 27.6.0） |
| `game/download/game/GameInstaller.kt` | Fabric API 第二份拦截（27.6.0） |
| `game/download/resources/ResourceManager.kt` | 手动安装 Fabric API 拦截（27.6.0） |
| `game/download/resources/ResourceInstallManager.kt` | 安装计划入口拦截（27.6.0） |
| `game/download/assets/platform/*SearchResult.kt` | 搜索结果过滤 Fabric API（27.6.0） |
| `ai/agent/tools/ContentTools.kt` | AI 工具层拒绝删除 / 禁用 Fabric API（27.6.0） |
| `viewmodel/AIChatViewModel.kt` | 系统提示词加入 Fabric API 防呆（27.6.0） |

### 27.5.1 全量品牌图标 + AI 设置收紧 + 动态玻璃统一 ✅

**一、图标全量替换（议题 #20，已授权）**

- 源图：议题附件 `1254×1254` 新图标（深蓝底 + 草方块 + 青色星形 + 蓝色轨迹）
- 生成方式（一次性脚本，不进入仓库）：先用**边缘泛洪**去掉圆角外的白底，
  再按用途生成；所有尺寸来自同一份源图
- **桌面图标**：`mipmap-{m,h,xh,xxh,xxx}dpi/ic_launcher.webp` 与 `_round.webp`
  （48/72/96/144/192）——放大 1.35 倍后居中裁剪，避免整幅铺不满时露出白角
- **自适应图标**（`mipmap-anydpi-v26/*.xml` 未改结构）：
  - 前景 `drawable-nodpi/ic_launcher_foreground.png`：864px **整幅**画面
  - 背景 `ic_launcher_bg.png`：兜底深蓝（被前景覆盖）
  - 单色 `ic_launcher_monochrome.png`：方块 + 轨迹环 + 星形剪影
- **其它品牌入口**：
  - `src/main/ic_launcher-playstore.png`（512）→ 新图标
  - `drawable/img_launcher.png`（关于页 Logo）→ 新图标
  - 启动页 `splash_launcher.xml` → 新增 `drawable-nodpi/splash_icon.png`（保留圆角，不直接复用前景）
  - 通知栏小图标 `JvmService` / `GameService` → `R.drawable.ic_launcher_monochrome`
    （此前用整张彩色 mipmap，系统会渲染成白色方块）
  - 关于页「项目维护者」→ `drawable-nodpi/img_avatar_zzy.png`（维护者本人社交头像）
- ⚠️ **不要**用「只替换 `mipmap`」的方式做下一次图标更新：自适应前景、Play Store、
  关于页 Logo、启动页、通知图标是五个独立入口，缺一处就会新旧混用

**二、AI 设置（用户反馈）**

- **移除「AI 服务商」分区**，固定使用 DeepSeek；`AIProviderType` 只保留 `DEEPSEEK`，
  `OpenAIProvider` 作为协议实现继续复用（名字保留，避免大改）
- **接口地址不写死**：`AISettings.baseUrl` 的**默认值**是 `https://api.deepseek.com/v1`，
  输入框可编辑；留空回退到默认值。`getBaseUrl()` 始终读用户配置，不在请求处硬编码
- 存储键 `aiDeepSeekKey` / `aiDeepSeekBaseUrl` / `aiModel` **保持不变**，
  老用户已填的 Key 与自定义地址不会丢（旧 `OPENAI` 枚举值会回退为 DeepSeek）
- 布局收紧：卡片内边距 12dp、卡片间距 8dp、底部 24dp；
  「获取模型列表」改 `FilledTonalButton`；审计按钮拆成 `OutlinedButton` + `TextButton`（间距 8dp）；
  模型列表最大高度 240dp

**三、动态玻璃统一**

- **首页实例卡片此前没有玻璃层**：`CardHomePage.InstanceModule` 只有
  `.clip(shape).background(cardColor())`，动态玻璃在首页完全不生效；
  现已补 `.backgroundGlass(...)`
- `BackgroundCard` 的模糊层与动态高光现在**显式 `clip(shape)`**，
  不再依赖 `Card` 的裁剪，修复方角溢出 / 边缘发白
- 「设置」与「AI 设置」都走 `BackgroundCard`（`SettingsCard` 也是它的封装），
  因此两处同步生效
- ⚠️ 以后新增卡片**不要**直接 `.background(cardColor())` 了事：
  要么用 `BackgroundCard` / `SettingsCard`，要么手动补 `backgroundGlass`

### 27.5.0 AI 服务商与交互修复 + 模组依赖去重 + 下载稳定性 + MG 兼容开关 ✅

**一、本版本做了什么（七件事）**

1. **AI 默认服务商改为 DeepSeek**，移除 Anthropic 及其选择入口（议题 #23）
2. **修复 AI 设置页布局与文字裁切**（议题 #25）
3. **修复「停止生成后无法继续发送」**（议题 #24）
4. **AI 聊天自动贴底 / 回到底部按钮**（议题 #26）
5. **Fabric API 去重并设为受保护依赖**（议题 #22）
6. **CurseForge 下载重试、错误归类与镜像兜底**（议题 #21）
7. **MobileGlues 的 ANGLE 开关**（议题 #29；二进制已核对为官方 V2.0.0）

**二、AI 服务商（议题 #23）**

- `AIProviderType` 现在是 **`DEEPSEEK`（默认）/ `OPENAI`**，`ANTHROPIC` 已删除，
  `AnthropicProvider.kt` 一并删除
- DeepSeek 与 OpenAI 都是 Chat Completions 协议，**共用 `OpenAIProvider` 实现**，
  只是构造时传入不同的 `type`（`AIProviders.builtin` 里各注册一个实例）
- 存储：`aiDeepSeekKey` / `aiDeepSeekBaseUrl` 与 OpenAI 的分开；
  `AISettings.getKey/getBaseUrl/saveKey/saveBaseUrl` 按类型分支
- ⚠️ 旧版本存过 `ANTHROPIC` 的用户：`EnumSettingUnit` 找不到枚举时**回退到默认值**，
  所以会自动变成 DeepSeek，不会崩溃，也不会清空其它键
- 模型仍然**动态获取**，不硬编码任何模型名

**三、AI 设置页（议题 #25）**

- 根因不是字体，而是**卡片没有内边距**：`Card` 会把内容裁到圆角内，
  标题贴边时圆角会把文字切掉一半；同时 `BackgroundCard` 默认按内容宽度收缩，
  「操作审计」这类文字少的卡片明显比别人窄
- 现在统一走 `ConfigCard`：`fillMaxWidth()` + 内容 `padding(16.dp)`；
  标题/提示补上下间距与行高，页面底部留 32dp
- ⚠️ 不要再往 `BackgroundCard` 里直接塞贴边内容，改这个页面时沿用 `ConfigCard`

**四、AI 中断（议题 #24）**

两个根因，缺一不可：

1. 用户点「停止」时 `AIHttp.postJsonSse` 主动关闭 SSE 连接，阻塞读抛的是 `IOException`，
   上层 `catch (Exception)` 把它当成失败，往聊天里插一条错误气泡。
   现在：`catch (IOException)` 里先 `currentCoroutineContext().ensureActive()`，
   协程已取消就抛 `CancellationException`
2. 旧协程的 `catch/finally` 是异步执行的，可能在新一轮开始后才清掉
   `_busy` / `_pendingConfirm`，覆盖新请求状态。
   现在：`AIChatViewModel.runGeneration` 每次发送/停止自增，
   `catch/finally` 只在**代号匹配**时改状态
- 被中断的助手消息标记 `AIMessage.interrupted = true`，UI 显示「已停止生成」，
  **不是**红色错误；`AIMessage` 新增字段有默认值，旧对话文件可正常读取

**五、聊天滚动（议题 #26）**

- `LazyListState.scrollToItem(index)` 只把**条目顶部**对齐视口顶部，
  一条长回答会只露出开头，看起来像「没贴底」。
  现在统一用 `scrollToItem(index, Int.MAX_VALUE)` 滚到列表真正的末尾
- `atBottom` 判据改为「最后一条**完全可见**」（`offset + size <= viewportEndOffset + 8`），
  用户往上翻时自动跟随暂停，翻回底部自动恢复
- 重新进入页面（`isCurrentScreen`）、切换对话、发送消息都会强制回到底部；
  往上翻时右下角出现「回到底部」浮动按钮

**六、Fabric API 去重与保护（议题 #22）**

- 稳定标识集中在 `game/version/mod/ModIdentity.kt`：
  `fabric-api`（fabric.mod.json）、Modrinth `P7dR8mSH`、CurseForge `306612`
  **绝不能用显示名称判断**
- 去重三层：① 目标实例目录已有同名文件；② 同一项目（跨来源映射到同一 canonical key）；
  ③ 计划内同名文件只提交一次；`install()` 里再兜底一次
- 已安装的 Fabric API 只有在**版本信息可解析且 `isCompatibleWith` 判定兼容**时才跳过，
  网络失败按「不兼容」处理（宁可重下，也不留一个版本不对的前置）
- 保护范围：模组管理界面的单删按钮隐藏、批量删除过滤、AI `delete_mod` 拒绝；
  **删除整个实例不受影响**（走 `VersionsManager`），保护只针对单文件删除
- ⚠️ 不要把这套保护扩展到「所有前置」：只有 Fabric API 有稳定 ID 约定

**七、CurseForge 下载（议题 #21）**

- `DownloadFailureReason`：超时 / 403 / 404 / 其他 4xx / 5xx / 镜像不可用 /
  网络 / 校验失败 / 未知；`DownloadFailureException` 带结构化 reason
- 文件下载：1 次 + **3 次临时重试**，退避 0.5s / 1s / 2s（封顶 4s），可被协程取消；
  **403/404 等 4xx 不重试**；重试前 `SourceSet.resetForRetry()` 只复活非致命源
- CurseForge API：`withRetry(maxRetries = 2)`，仅 5xx / 408 / 425 / 429
- 源顺序：无 Key → 只用 MCIM 镜像（官方必 403）；有 Key → 官方优先、镜像兜底；
  只有用户显式选「镜像优先」才把镜像排前
- 镜像域名补上 `mediafilez.forgecdn.net`（官方 API 现在常用这个 CDN）
- 已在仓库 Secrets 配置 `CURSEFORGE_API_KEY`（值不落仓库），APK 会编进
  `BuildKeys.CURSEFORGE_API`；**仍然保留镜像兜底**

**八、MobileGlues（议题 #29）**

- 随包二进制与官方 **V2.0.0** APK 内文件 **SHA256 逐字节一致**（4 个 ABI，
  arm64 `3c87948b…d385fcd`）。上游最新 Release 仍是 V2.0.0，
  `main` 只多 3 个提交且只改 `gl/multidraw.cpp`
- 与透明排序相关的修复仍在未合并的 PR #61（issue #57），**没有官方二进制**，
  本机无法编译 native，因此**不改 MG**
- 新增 `AllSettings.mobileGluesUseAngle`（默认 `false`）：
  `MobileGluesConfig.writeGlVersion(glVersion, useAngle)` 每次启动把 `enableANGLE`
  显式写成 0（DisableIfPossible）或 1（EnableIfPossible）
- ⚠️ 顺带修正了 `MobileGluesConfig` 的一个真实缺陷：原来文件不存在时
  `readConfig()` 返回空对象，导致**只写 `customGLVersion` 一个键**，
  与注释承诺的「写完整默认配置」不符；现在先补 `DEFAULTS` 再覆盖两个受管键
- 截图的紫黑棋盘格是**缺失贴图占位图**，定位需要
  `<外部私有目录>/mobileglues/latest.log`；上线后让用户先取日志

**九、议题 #20（图标）—— 已执行**

- 27.5.0 时只做了审计；**27.5.1 已获授权并全量替换**，具体见上方 27.5.1 章节
- 结论：Manifest、自适应 XML、启动页、Play Store、关于页、通知入口六处已全部核对，
  仓库内不再有旧角色图标的实际引用

### 27.4.0 自动渲染器 + 恢复登录入口 + MobileGlues 的 OpenGL 版本 ✅

**一、本版本做了什么（五件事）**

1. **新增「自动」渲染器并设为默认**（渲染器选择交给启动器判断）
2. **恢复离线 / 第三方认证入口**（27.3.0 的 `AuthEntryPolicy` 两个开关改回 `true`）
3. **MobileGlues 的 OpenGL 版本可选**（3.2 ~ 4.6，默认 4.0）
4. **处理议题 #18**：标题栏左上角的启动器名称可自定义
5. **同步三处上游修复** + 修掉「按实例渲染器切不回跟随全局」

**一之二、议题 #18：标题栏名称可自定义**

- 设置项 `AllSettings.launcherTitle`（默认 **空字符串**）+ `setting/LauncherTitle.kt`
  的扩展属性 `AllSettings.launcherDisplayTitle`：
  **填了就用填的，留空 / 只填空白则回退到 `BuildKeys.LAUNCHER_IDENTIFIER`**
- 界面：`MainScreen` 的标题栏（原本硬编码 `BuildKeys.LAUNCHER_IDENTIFIER`）
  + 设置 → 基础设置 → **启动器名称**（`TextInputSettingsCard`；27.7.1 起已从该组第一张卡移出，
  单独成卡放在「背景设置」与「主页设置」之间）
- ⚠️ **默认值必须是空字符串**，不能在设置里存默认名：
  - 用户「清空」输入框时要能回到默认，而不是留下一个空的标题栏
  - 升级后观感完全不变（老用户没有这个键 → 取空 → 显示默认名）
- ⚠️ **只影响界面显示**。以下全部**不跟着变**（改之前请想清楚）：
  - 应用名 / 桌面图标名（`launcher_app_name`，在 `gradle.properties`）
  - `BuildKeys.LAUNCHER_NAME`：写进 `clientToken`（认证）、
    `-Dminecraft.launcher.brand`、`launcher_name`、`net.minecraft.clientmodname`
  - `BuildKeys.LAUNCHER_IDENTIFIER`：**还兼作 MMKV 名与版本目录名**，更不能跟着改
  - 启动页 / 崩溃页 / 关于页显示的名字
  即：这个开关**不会**影响正版登录与多人游戏识别。

**二、「自动」渲染器（本版本最重要的改动）**

- 新增 `game/renderer/AutoRenderer.kt`：
  - `IDENTIFIER = "auto"`，存进 `AllSettings.renderer`
  - **它不是一个真正的渲染器**：`getRendererEnv()` 返回空表、`getRendererLibrary()` 返回空串。
    它的存在只是在设置界面里提供一个**选项**。
  - `AUTO_PREFERENCE`：`MobileGlues → Ironized Zink → GL4ES`，
    按顺序取第一个**声明支持该 Minecraft 版本**的
- `Renderers.resolveIdentifier(preferred, mcVersion)`：
  - `preferred == "auto"` → 走 `AutoRenderer.pick()`
  - 否则走 `findCompatibleIdentifier()`（具体渲染器之间的兼容回退）
  - ⚠️ **返回值一定是一个真实存在的渲染器标识符，绝不会是 `"auto"`**：
    「自动」一个都挑不出来时（列表为空等），必须回退到列表首个真实渲染器。
    若把 `"auto"` 原样返回出去，`setCurrentRenderer()` 会回退到列表首个，
    而调用方 `GameLauncher.setRendererEnv()` 却按 `"auto"` 去取 env ——
    `AutoRenderer.getRendererEnv()` 是空表、库名为空串，会把游戏启动搞坏。
    （这个坑在 27.4.0 开发中实际踩到并修掉，见提交 `fix(renderer): resolveIdentifier 绝不返回 "auto"`）
- `Renderers.getRenderersForSelection()`：**只在设置界面用**，返回 `[AutoRenderer] + renderers`。
  ⚠️ `getRenderers()` 仍然只返回真正的渲染器 —— 否则 `setCurrentRenderer()` 的
  「回退到列表首个」会被「自动」污染，把 `"auto"` 当成一个渲染器装上去。
- `Version.getRenderer(applyVersionResolve = true)`：先取版本自己的设置、否则全局设置，
  再过 `Renderers.resolveIdentifier()`。传 `false` 可拿到用户真正选的那个。

**为什么需要「自动」**（改这块前必读）：
内置三个渲染器的**版本覆盖范围并不相同** ——
MobileGlues 声明 `getMinMCVersion() = "1.17"`，GL4ES 走 GLES2 路径，
**只有 Ironized Zink 不限制版本**（刻意不覆写 min/max）。
因此「把默认值写死成某一个内置渲染器」必然对一部分 Minecraft 版本是错的：
1.16 及更早的实例每次启动都会在 `LauncherElements` 的渲染器兼容性检查里
命中 `UnsupportedRenderer`，弹一次「渲染器可能不兼容」的警告 ——
用户什么都没做错，却要为默认值的选择买单。
自动模式把这个选择交给启动器。

⚠️ **两层回退的语义不要混淆**：
- 「自动」= 用户**主动**要求启动器挑（`AutoRenderer.pick`）
- 具体渲染器的回退 = 用户选了某个，但它跑不了这个版本时的**兜底**（`findCompatibleIdentifier`）
两者都**只决定本次启动用哪个，绝不写回设置**。

**三、恢复离线 / 第三方认证入口**

- `ui/screens/content/elements/AccountElements.kt` → `AuthEntryPolicy`：
  `SHOW_LOCAL_ENTRY = true`、`SHOW_THIRD_PARTY_ENTRY = true`
- `USE_LOGIN_MENU` 是两者的或，因此自动变回 `true`：
  `AccountManageScreen.openAddAccountEntry()` 回到「打开登录菜单」分支，
  **不需要改任何调用点**
- 登录菜单恢复为 **微软 / 离线 / 第三方认证** 三项并列
- ⚠️ **依然只是入口开关**：`game/account/offline/`、`auth_server/`、`yggdrasil/`、
  `AccountType` 取值、已有账号数据、Microsoft 设备代码流全部**一行未改**

**四、MobileGlues 的 OpenGL 版本**

⚠️ **这是本版本最容易搞错的一处，务必先读**：

- **MobileGlues 不读 `MESA_GL_VERSION_OVERRIDE`**（那是 Mesa / Zink 的环境变量）。
  它的 OpenGL 版本来自 native 端 `config/settings.cpp`：
  `int customGLVersionInt = config_get_int("customGLVersion");`
  而 `config.json` 的位置由 `config/config.cpp` 的 `check_path()` 决定：
  有 `MG_DIR_PATH` 环境变量就用它，否则退回 `/sdcard/MG`。
- 因此实现是「**写文件 + 注入目录**」，不是环境变量：
  | 文件 | 作用 |
  |---|---|
  | `game/renderer/mobileglues/MobileGluesGlVersion.kt` | 版本枚举（`wire` = 写进 config.json 的整数）+ 常量 `MOBILE_GLUES_UNIQUE_IDENTIFIER` |
  | `game/renderer/mobileglues/MobileGluesConfig.kt` | 读写 config.json、提供 `MG_DIR_PATH` |
  | `ui/screens/content/settings/MobileGluesConfigCards.kt` | 选中 MobileGlues 后展开的 OpenGL 版本下拉 |
- `MobileGluesRenderer.getRendererEnv()`（**只在真正启动游戏时求值**）里：
  1. 按当前设置写一次 `config.json`
  2. 注入 `MG_DIR_PATH = <外部私有目录>/mobileglues`
- **目录选择**：用启动器自己的目录，**不去改公共的 `/sdcard/MG/config.json`** ——
  那是官方 MobileGlues 插件的配置目录，改了就等于替用户改了另一个应用的设置。
- **写入策略**（对齐上游插件 `MGConfigCodec`）：
  - 文件已存在 → **只覆盖 `customGLVersion` 一个键**，其余键（含启动器不认识的）原样保留
  - 文件不存在 → 先写一份与上游 `MGConfig.Default` 等价的完整配置
    （**不能只写一个键**：native 对缺失键是回落到它自己的硬编码默认值，
    而它与插件默认值并不相同 —— 例如缺 `enableANGLE` 会解析成 `DisableIfPossible`，
    插件默认却是 `EnableIfPossible`）
- ⚠️ 常量 `MOBILE_GLUES_UNIQUE_IDENTIFIER` **刻意放在 `mobileglues` 包里**，
  没有挂在 `MobileGluesRenderer` 上：`AllSettings` 要引用它当默认值，
  若挂在渲染器对象上会形成 `AllSettings` → 渲染器 → `AllSettings` 的初始化成环
  （渲染器的 `getRendererEnv()` 要读 `AllSettings.mobileGluesGlVersion`）。
  这与 Ironized Zink 把 UUID 放在 `IronizedZinkConfig.kt` 是同一个理由。

**五、同步的三处上游修复**

| 上游提交 | 内容 | 我们的落点 |
|---|---|---|
| `60ef063f` | `SDL_EGL_LIBRARY` 对**已是绝对路径**的 EGL 名重复拼接 | `GameLauncher.setRendererEnv()`：绝对路径直接用，裸名才拼接，并**校验文件存在**（上游没有这层校验） |
| `1862e360` | surface 重建后渲染状态未恢复，画面持续错位 | `VMActivity` 两处 `isRunning` 分支：清 `mIsSurfaceDestroyed` + 重新刷新窗口尺寸 |
| `76a09431` | 主窗口逻辑引用计数多算，真实窗口永不销毁 | `sdl_hook.c`：自增收进 `reusePrimaryWindow()`，抽出 `releasePrimaryWindow()` |

⚠️ **两处移植细节**（避免以后误以为「照抄上游」）：
- 上游 `1862e360` 用的 `referenceScreenSize()` / `requestRefreshWindowSize()`
  **在本仓库不存在**（分叉后上游新增的）。我们改用本仓库已有的 `refreshWindowSize()`
  + 零尺寸保护实现同一意图。
- 上游 `76a09431` 还给 `sdl_hook.c` 加了 **dlsym 层代理**（约 200 行，让 LWJGL 经
  `dlsym` 解析的 SDL 函数也走 hook 层）。**本版本没有移植**：它依赖上游后来新增的
  `sdlBridgeSetPrimaryWindow()`（本仓库没有），且本机无法编译 native，
  硬套有打挂 CI 的风险。**这是已知待办，优先于其它上游同步项。**

**六、修掉的其它缺陷**

- **按实例的渲染器设置无法切回「跟随全局」**：`VersionConfigScreen` 里
  `defaultId = ""` 的语义是「用全局设置」，但下拉列表里**从来没有这一项** ——
  用户一旦给某个实例指定过渲染器就再也回不去了。现在显式加了
  「跟随全局设置」条目（id 为空串）并排在首位，列表也换成含「自动」的那个。

**七、内置渲染器的版本核对（本次做了实测）**

三个内置渲染器**都已是官方最新发布版**，本次**没有**更新任何二进制。
核对方式不是看 tag，而是**下载官方 release 逐个二进制做 SHA-256 比对**：

| 渲染器 | 我们内置 | 上游最新 | 核对结果 |
|---|---|---|---|
| MobileGlues | V2.0.0 | V2.0.0（2026-08-09） | 官方 APK 内 4 个 ABI 的 `libmobileglues.so` **逐一一致** |
| Ironized Zink | v1.1.0（commit `88f7c202`） | v1.1.0（2026-07-15） | 4 ABI × 5 个库（`libEGL_mesa` / `libcutils` / `libglapi` / `libglxshim` / `libzink_dri`）**全部一致**，`mesa-licenses.rst` 也一致 |
| GL4ES | `gl4es_extra_extra` master `29ce1307` | 同上（2022-09-16 后无提交） | 上游无 tag / 无 release，我们已是最新 |

- MobileGlues 主线在 V2.0.0 之后只有 1 个**未发布**提交（`0f1e10b5`，multidraw 间接命令
  缓冲的 grow-only 修复），**没有对应官方二进制**；要跟进必须自行用 NDK 编译，
  本机（arm64 容器）不具备条件。

### 27.3.0 认证入口调整 + 界面世代体系（处理议题 #17）✅

> ⚠️ **历史记录：27.7.1 起「界面世代」设置已移除**，界面固定使用新版（`Theme.kt` 中
> `isClassic = false`）。`AllSettings.uiGeneration` 只作为旧配置兼容项保留，不再参与渲染。
> 下面关于「可双向切换」的描述仅用于说明当时的实现，**不要据此把入口加回来**。

**一、本版本做了什么（四件事）**

1. **认证入口调整（议题 #17）**：默认隐藏离线 / 第三方认证，Microsoft 正版认证优先
2. **界面世代体系**：新增「新版 / 旧版」切换 + 新版的字阶与形状体系
3. **移除「强效动态玻璃」档与光敏性警告**
4. **修复启动链路上「用应用语言判断地区」的缺陷**（会把国内用户的游戏 DNS 换掉）

**二、议题 #17：认证入口调整**

- 落地方式（**可逆的 UI 层开关**，不是删除）：
  - 新增 `ui/screens/content/elements/AccountElements.kt` → `AuthEntryPolicy`
    - `SHOW_LOCAL_ENTRY = false`：隐藏「离线登录」入口
    - `SHOW_THIRD_PARTY_ENTRY = false`：隐藏「第三方认证」入口
      （添加认证服务器按钮 + 已添加的服务器列表）
    - `USE_LOGIN_MENU = 两者之或`：两个入口都隐藏时为 `false`
  - `AccountManageScreen.kt` 新增私有 `openAddAccountEntry(actions)`：
    - `USE_LOGIN_MENU == true` → 照旧打开登录菜单
    - `USE_LOGIN_MENU == false` → **直接进入 Microsoft 登录说明弹窗**
      （「添加账号」按钮与首登引导 `FirstLoginMenu.NORMAL` 都走这里）
    - 顺带保留了 `isMicrosoftLogging()` 去重：已有设备代码流在跑时不再重复发起
- **刻意没有动的东西**（议题明确要求保留）：
  - 离线认证后端（`game/account/offline/`）、第三方认证后端（`game/account/auth_server/`、
    `game/account/yggdrasil/`）
  - 账号数据结构（`Account` / `AccountType` / `AccountsManager`）
  - Microsoft OAuth 设备代码流（`MicrosoftAuthenticator.kt`）
  - 会话续期、皮肤 / 披风、游戏启动链路
- **升级兼容**：只改入口显隐，**不清理任何已有账号数据**；
  升级前存在的离线 / 第三方账号仍会显示在账号列表中（走 `getAccountTypeName()`）
- ⚠️ **以后要恢复入口**：把 `AuthEntryPolicy` 的两个开关改回 `true` 即可，
  `openAddAccountEntry` 会自动回到「打开登录菜单」的分支，**不需要改调用点**

**三、界面世代体系（本次 UI 重构的落点）**

新增设置 `AllSettings.uiGeneration`（默认 `UiGeneration.Modern`），
在 **设置 → 启动器 → 界面世代** 里切换，**两个方向都能切**。

| 关注点 | 新版（Modern） | 旧版（Classic） |
|---|---|---|
| 字阶 | `ModernTypography`：标题 SemiBold、大字号负字距、标签 SemiBold | `ClassicTypography` = `Typography()`（Material 默认） |
| 形状 | `ModernShapes`：8 / 12 / 16 / **22** / 30 dp | `ClassicShapes` = `Shapes()`（4 / 8 / 12 / 16 / 28） |
| 动效 | `MotionScheme.standard()`（无回弹过冲） | `MotionScheme.expressive()` |

- 生效位置：`ui/theme/Theme.kt` 的 `MaterialExpressiveTheme(...)` ——
  **新增传入了 `shapes = ...`**（此前完全没有传 shapes，203 处 `MaterialTheme.shapes` 全是 Material 默认值）
- 新增文件：
  | 文件 | 作用 |
  |---|---|
  | `ui/theme/Shapes.kt` | 新版 / 经典两套形状体系 |
  | `setting/enums/UiGeneration.kt` | 界面世代枚举（新版 / 旧版） |
- `ui/theme/Type.kt` 由原本的 `val AppTypography = Typography()`（等于没定制）改为
  `ModernTypography` / `ClassicTypography` 两套；**`AppTypography` 这个名字已不存在**，
  以后不要再引用
- ⚠️ **本次只做了「设计令牌层」这一步**：字阶 / 形状 / 动效已经是全局生效的，
  但**没有逐屏重做布局与间距**（项目里 `.padding(` 有 520 处硬编码，全局改写风险远大于收益）。
  后续要做「逐屏重做」时，请**继续走世代开关**，不要直接覆盖旧版的表现

**四、移除「强效动态玻璃」与光敏性警告**

- `GlassLevel` 回到两档：`Off` / `On`，`Intense` 枚举值**已删除**
- `LauncherElements.kt`：`liquidGlassHighlights()` 去掉 `intense` 参数与那层 1600ms 明暗脉动；
  `drawGlassHighlights()` 去掉 `intense` / `pulse` 参数，高光透明度固定为 0.35 / 0.10 / 0.16
- `MainActivity.kt`：删除启动时的光敏性警告弹窗（连带清掉 `mutableStateOf` /
  `rememberSaveable` 两个因此变成死导入的 import）
- `LauncherSettingsScreen.kt`：删除「启动时显示光敏性警告」开关卡；
  玻璃卡位置由 `Bottom` 改为 `Middle`（让位给新的「界面世代」卡）
- 字符串：删除 `settings_launcher_glass_level_intense`、`settings_launcher_photosensitivity_*`、
  `photosensitivity_warning_*`；并改写 `settings_launcher_liquid_glass_summary`
  （**只存在于 `values` 与 `values-zh-rCN` 两个文件，所以删除是安全的**）
- ⚠️ **旧配置兼容（关键）**：枚举按**名称**持久化，名称消失会**静默回退成默认值 `Off`**。
  因此 `GlassLevel.LEGACY_ENABLED_NAMES` 新增了 `"Intense"`，
  升级前用强效档的用户会**回退到「启用动态玻璃」而不是被关闭**
- ⚠️ `AllSettings.launcherPhotosensitivityWarning` 的**定义保留**（默认值改为 `false`），
  与 `liquidGlass` 同样属于「旧配置兼容项」，**不要删**

**五、修复：启动链路上的「用应用语言判断地区」**

`game/launch/Launcher.kt` → `buildResolvConfSet()` 原本是：

```kotlin
if (LocaleList.getDefault().get(0).displayName != Locale.CHINA.displayName) { /* Cloudflare */ }
else { /* 223.5.5.5 / 119.29.29.29 */ }
```

- 问题：**应用内可以改语言**（`AppCompatDelegate.setApplicationLocales`），
  界面切成非中文后国内用户会被判成海外 → 游戏的 DNS 被换成 Cloudflare →
  部分网络下解析失败（启动 / 登录 / 多人游戏都受影响）
- 修复：改用项目里已有的 `isChinaMainland()`（按时区），与镜像源 / 下载源 / Terracotta 保持一致
- 这是 `LocalUtils.isChinaMainland()` 里那句注释
  「应用内支持修改语言，不能再以语言来进行判断」所记录的教训在**启动链路上的遗漏点**
- ⚠️ **同一文件里还有类似写法没有改**：`val overridableArguments` 里的
  `put("user.country", Locale.getDefault().country)` 与 `game/launch/LanguageHelper.kt`
  的 `getLanguage()` 同样依赖 `Locale.getDefault()`。
  本次**刻意没动**（它们会实际影响游戏 JVM 的 locale，属于议题 #17 明确要求「暂不修改」的
  「游戏运行核心」），留待单独评估

**六、关于页新增 ZyNova 自己的赞助入口**

- `path/UrlManager.kt` 新增 `URL_ZY_NOVA_SUPPORT = "https://afdian.com/a/hizzy"`（爱发电）
- `AboutInfoScreen.kt`：在「关于 → 项目维护者（zzy）」条目下新增一个 `LinkIconItem`
  （`ic_favorite_outlined` + `about_sponsor` + 新文案 `about_launcher_sponsor_text`）
- ⚠️ **不要和 `URL_SUPPORT` 混用**：`URL_SUPPORT` 是**上游作者 MovTery** 的赞助页
  （`ifdian.net/a/MovTery`），用在致谢区的上游作者卡片上，属于**必须保留的上游署名信息**

**七、README 的赞助版块**

- 多语言 README（`README.md` 中文默认 / `README_EN.md` / `README_ZH_TW.md` / `README_JA_JP.md` / `README_KO.md` / `README_RU.md`）
  末尾新增「支持 ZyNova / Supporting ZyNova」版块
- 图片放在 `assets/donate/`：`alipay.jpg`、`wechat.png`
- ⚠️ 这两张图是**收款码**，属于维护者主动公开的内容；
  **不要**把它们当成「密钥类」信息处理，但也不要挪到别处或替换成他人的收款码

### 27.2.0 视觉体验升级 + 图形 API 全自动（处理 3 个议题）✅

**一、本版本做了什么**

按维护者要求处理了当时仓库里的 **全部 3 个开放议题**：

| 议题 | 内容 | 落地方式 |
|---|---|---|
| **#14** | AI 图标点击动画与其它入口不一致 | 改用与 设置 / 下载 / 多人游戏 完全一致的 `TopBarRailItem` |
| **#15** | 大型视觉体验升级（动效 / 转场 / 光敏性警告） | 真实转场 + 减少动态效果 + 强效动态玻璃 + 光敏性警告 + 按压反馈 + 启动淡入 |
| **#16** | 简化图形 API 设置 | 删掉手动选择 UI，改为按**版本发布时间**全自动判定 |

**二、议题 #14：AI 入口交互统一**

问题：AI 图标是裸 `IconButton`，点下去没有任何反馈，进入聊天页后也不会像其它入口那样
展开「深色胶囊 + 板块文字」。

实现：`ui/screens/main/MainScreen.kt` 里把该 `IconButton` 换成 `TopBarRailItem`
（`selected = inAIChatScreen`），与 多人游戏 / 下载 / 设置 三项完全同构。
顺带清理了因此不再使用的 `GraphicsApi`、`LocalContentColor` 之外的导入。

**三、议题 #15：视觉体验升级（本次落地的范围）**

⚠️ 议题原文要求「先分析、不要一次性大规模重构」。本次**只做局部、可控的改动**，
没有动 UI 架构、导航结构或任何游戏核心代码。

1. **页面转场真正生效**（`ui/screens/_Navigation.kt` 的 `rememberTransitionSpec()`）
   - **修复的真实缺陷**：`TransitionAnimationType` 有 回弹 / 弹跳 / 切入 三档，
     但旧实现对**所有**档位都只返回 `fadeIn + fadeOut`，用户选了等于没选
   - 现在：`JELLY_BOUNCE` → 阻尼缩放（`JellyBounce` 缓动）、
     `BOUNCE` → Bounce 缩放、`SLICE_IN` → 横向滑入 + 淡入、`CLOSE` → 瞬时
   - 15 处 `NavDisplay` 全部复用这一个函数，所以是**一处修改、全局统一**
   - 文件管理器（`filemanager/ui/FileManagerRootScreen.kt`）此前是唯一没有传
     `transitionSpec` 的 NavDisplay，本次一并接入
2. **新增「减少动态效果」（Reduce Motion，无障碍）**
   - 设置项：`AllSettings.launcherReduceMotion`（默认 `false`），
     UI 在 设置 → 启动器 → 动画设置板块的**第一张卡**
   - 生效范围（这是重点：**不是把时长调短，而是彻底不动**）：
     - `getAnimateSpeed()` 返回 0、`getAdjustedDelayMillis()` 返回 0
     - `isSwapAnimateClosed()` 变为 true（级联入场直接归零）
     - `rememberTransitionSpec()` 返回 `EnterTransition.None` / `ExitTransition.None`
     - 动态玻璃的流动高光不再叠加（`LauncherElements.glass()`）
     - 骨架屏 `infiniteShimmer()` 不再循环闪烁，改为固定中间亮度
     - `Theme.kt` 的 `MotionScheme` 由 `expressive()` 降级为 `standard()`
     - 卡片按压反馈完全不缩放
3. **新增「强效动态玻璃」档位 + 光敏性警告**
   - `GlassLevel` 末尾新增 `Intense`（`setting/enums/GlassLevel.kt`），
     玻璃效果变成 **关闭 / 启用动态玻璃 / ⚠️ 强效（有光敏风险）** 三档
   - 强效档：高光流动从 9000/13000ms 加快到 3200/4600ms、亮度提高，
     并叠加一层 1600ms 的明暗脉动（`liquidGlassHighlights(intense = true)`）
   - **不要**把强效档和旧的「极致」档混为一谈：旧档用 `RuntimeShader` + `renderEffect`
     模糊整个图层，把文字一起糊掉（issue #2）；强效档只用 `drawBehind` 画渐变高光，
     **不碰 renderEffect**，所以不会模糊文字
   - **启动光敏性警告**（`MainActivity.kt`）：
     - 触发条件：`launcherPhotosensitivityWarning == true` **且** `glassLevel == Intense`
       —— 也就是**只有真的在用高风险档位时才提示**
     - 只要强效档还开着，**每次启动都会提示一遍**（没有「已确认」的永久状态）
     - 弹窗「确认」= 本次已知晓；弹窗「不再显示」= 直接把
       `launcherPhotosensitivityWarning` 关掉
     - 设置 → 启动器 → 玻璃效果下方有对应开关，可以再打开
       （未使用强效档时该开关不起作用）
   - 「减少动态效果」开启时，强效档被**无条件降级**为静态毛玻璃
4. **统一的卡片按压反馈**（`ui/components/BackgroundCard.kt` 的可点击重载）
   - 按下缩小到 0.97、抬起回弹（120ms）；减少动态效果下不缩放
   - 此前全项目只有 `ScalingActionButton`（`ui/components/Buttons.kt`）处理了按下状态
5. **启动页 → 主界面淡入淡出**（`ui/activities/SplashActivity.kt` 的 `swapToMain()`）
   - 用 `ActivityOptions.makeCustomAnimation(fade_in, fade_out)`，
     此前这一步完全走系统默认 Activity 动画
6. **光敏性判断的依据（写进文档以免以后被误改）**
   - 本次**没有**制造快速闪烁、频闪或高频明暗切换，
     唯一的明暗变化是强效档那层 1600ms 的缓慢脉动
   - 之所以仍然加入警告：强效档属于「持续明暗变化」，
     议题 #15 明确要求「只有在实际设计确实存在相关风险时才加入警告」，
     而强效档确实存在该风险（且是用户主动开启的）
   - 如果以后进一步加大闪烁强度，**必须**同步更新警告文案与触发条件

**四、议题 #16：图形 API 全自动**

- **删除的两处 UI**：
  - 全局：`RendererSettingsScreen.kt` 的图形 API `ListSettingsCard`
    → 换成一张**只读说明卡**（用 `SettingsCard` 的 content 重载手写，不引入新组件）
  - 实例级：`VersionConfigScreen.kt` 的图形 API `ListSettingsCard` → 直接删除
  - 两处的 `GraphicsApi` import 同步清理
- **新的自动逻辑**：新增 `game/version/installed/AutoGraphicsApi.kt`
  - `OPTION_KEY = "preferredGraphicsBackend"`（写入 `options.txt` 的键名）
  - `VULKAN_BACKEND_SINCE_DATE = "2026-04-07"`：
    首个带 Vulkan 后端的版本 **Minecraft 26.2-snapshot-1** 的发布时间
    （数据版本 4883）。**只比较日期，不比较版本号** ——
    这样 Mojang 改版本命名规则也不会影响判断
  - `firstLaunchOption(version)`：只有「Vulkan 时代」的版本才返回 `"opengl"`，
    更老的版本返回 `null`（游戏内根本没有这个选项，写进去只会污染 options.txt）
  - `getReleaseDate()` 的取值优先级（**全程只读本地，绝不为一个时间戳联网**）：
    1. 已安装版本自己的 `<版本名>.json` 里的 `releaseTime`
    2. 内存里已加载的版本清单 → 本地缓存的 `minecraft_versions.json`
    3. 都拿不到时，退回 `Version.hasVulkanBackend()`（读客户端 Jar 的 `world_version`）
- **启动逻辑**（`game/launch/handler/GameHandler.kt`）：
  ```kotlin
  val graphicsOption = AutoGraphicsApi.OPTION_KEY
  if (!containsKey(graphicsOption)) {
      AutoGraphicsApi.firstLaunchOption(version)?.let { set(graphicsOption, it) }
  }
  ```
  - **「第一次启动」的判据就是 `options.txt` 里还没有这个键**：
    这是刻意的 —— 游戏一旦保存过自己的设置，该键就存在，启动器从此不再覆盖，
    正好对应「后续启动跟随游戏自身设置」。因此**不需要**再引入
    `graphicsApiInitialized` 之类的持久化标志
  - 同一处还加了「每次启动游戏时自动检查版本信息」（议题 #16 的第 3、4 条）：
    `scope.launch { MinecraftVersions.ensureUpToDate() }`，
    新增的 `MinecraftVersions.ensureUpToDate()` 只做 `runCatching { refreshVersions(false) }`，
    **任何失败都只记日志，不会阻塞游戏启动**
- **保留但不再读取的东西（旧配置兼容，不要删）**：
  - `GraphicsApi` 枚举、`VersionConfig.graphicsApi` 字段（含 Parcel / GSON 处理）
  - `AllSettings.graphicsApi`、`Version.getGraphicsApi()`
  - 理由与红旗 9 同类：删掉枚举常量会让 `VersionConfig` 的 Parcel
    **ordinal 序号错位**（`writeInt(graphicsApi?.ordinal ?: -1)`），
    删掉设置定义则会让旧 MMKV 值变成孤儿。保留定义、停止读取是代价最小的做法
- **顺带澄清的一处长期混用：「Vulkan 后端的起点」≠「Vulkan 要求档案」**
  - 首个**带 Vulkan 后端**的版本是 `26.2-snapshot-1`
    （数据版本 4883，官方清单里的 `releaseTime` 为 `2026-04-07T11:52:43+00:00`）
    —— 这是图形 API 自动判定所使用的起点，也是 `Version.kt` 里
    `VULKAN_RUNTIME_WORLD_VERSION = 4883` 那行注释的依据
  - `utils/device/VulkanRequirement.kt` 里的 `MC_26_4_SNAPSHOT_1` 描述的是
    **`26.4 Snapshot 1` 的要求档案**（需要哪些扩展与特性），与上一条并不冲突，
    本次**未改动**它，也没有改 Vulkan 检测页的文案
  - 本次去掉版本号的只有**图形 API 相关文案**：改用新键
    `settings_game_graphics_api_auto_title` / `_auto_summary`（只提供了默认语言与
    `zh-rCN`，其余语言按 Android 规则回退英文），
    旧的 `settings_game_graphics_api_default*` 已无人引用但**保留**
    （避免动到 12 个语言文件；以后清理时请注意它们确实不再被代码引用）

**五、本次涉及的文件**

新增：

| 文件 | 作用 |
|---|---|
| `game/version/installed/AutoGraphicsApi.kt` | 图形 API 全自动策略（按发布时间判定 + 本地元数据取值） |

修改（按议题）：

| 议题 | 文件 |
|---|---|
| #14 | `ui/screens/main/MainScreen.kt` |
| #15 | `ui/screens/_Navigation.kt`、`utils/animation/AnimationUtils.kt`、`setting/AllSettings.kt`、`setting/enums/GlassLevel.kt`、`ui/screens/content/elements/LauncherElements.kt`、`ui/components/Shimmer.kt`、`ui/theme/Theme.kt`、`ui/components/BackgroundCard.kt`、`ui/activities/MainActivity.kt`、`ui/activities/SplashActivity.kt`、`ui/screens/content/settings/LauncherSettingsScreen.kt`、`filemanager/ui/FileManagerRootScreen.kt`、`res/values/strings.xml`、`res/values-zh-rCN/strings.xml` |
| #16 | `game/launch/handler/GameHandler.kt`、`game/versioninfo/MinecraftVersions.kt`、`ui/screens/content/settings/RendererSettingsScreen.kt`、`ui/screens/content/versions/VersionConfigScreen.kt`、`game/version/installed/AutoGraphicsApi.kt`（新增） |

**六、下次接手时值得继续做的（本次刻意没做）**

- 议题 #15 只是一次局部落地，**没有**做议题里提到的「启动流程重新设计」「整体视觉语言统一」
  「针对每个页面做差异化转场」（Navigation3 支持在 `entry(metadata = ...)` 上写 per-page 转场）
- 仍未被「减少动态效果」覆盖的动效：`Switch` 的拇指旋转、
  `MenuButtonLayout` 的入场缩放、主题切换的圆形遮罩
  （`ui/theme/components/activeMaskView.kt`，800ms）、
  以及约 25 处直接调用 `animateFloatAsState` / `animateDpAsState` 而未走
  `getAnimateTween()` 的动画。要继续收敛，应当给它们加一个统一的动效入口
- 本次**没有**读取系统级的「移除动画」设置
  （`Settings.Global.ANIMATOR_DURATION_SCALE` / `areAnimatorsEnabled`）。
  如果要做，建议与 `launcherReduceMotion` 合并成一个统一的判定函数
- `VulkanRequirements.CURRENT` 仍然是单例写死（`utils/device/VulkanRequirement.kt`）。
  本次只统一了文档与文案的记述，**没有**改这个档案的行为（避免牵动 native 检查链路）

### 27.1.2 清理上游 Client ID（含改写历史）+ 处理 5 个议题 ✅

**一、本版本做了什么**

处理仓库里 5 个开放议题：#9 上游 Client ID、#10 数据流向说明、
#11 权限默认值、#12 写操作审计、#13 OpenGL 版本下拉。

**二、议题 #9：移除上游 Client ID 并改写 Git 历史（最重要）**

- 上游 ZalithLauncher2 在议题中正式要求：移除其 Client ID，并从提交记录中清除
- 本仓库当时的现状：**代码早已不再使用**（27.1.0 起用的是 ZyNova 自己的注册），
  但**文档与提交历史里仍有残留**
- 处理方式：
  1. `git filter-repo --replace-text` 把该 ID 从**所有历史提交**中替换为「（已移除）」
  2. 之后手动润色各语言文档的措辞（英文 / 日文 / 繁中分别用对应语言）
  3. `git push --force origin main` + `git push --force --tags origin`
- 影响范围：
  - 含该 ID 的提交共 **3 个**：`521bd13`、`4d8e615`、`5364bd8`（旧哈希）
  - **所有提交哈希与 tag 全部改变**（v26.1.0 及以后；v2.5 / v2.5.1 未受影响）
  - 对全部 Git 对象的直接扫描：**0 命中**
- ⚠️ **教训**：从外部 APK 反编译得到的标识符（即使不是密钥）不应落到文档与提交历史里。
  以后 AI 辅助开发过程中产生的这类内容，必须在提交前清理

**三、议题 #10：AI 数据流向说明**

- 新增设置项 `aiPrivacyNoticeShown`（默认 false）
- AI 配置页**首次打开**时弹一次说明：日志 / 模组列表 / 配置内容 / 用户输入
  会发送到用户配置的服务商；ZyNova 不存储不中转；API Key 只在本机
- 确认或关闭后写入标志，不再重复弹出

**四、议题 #11：权限模式默认值**

- `AISettings.permissionMode` 默认值 `FULL_CONTROL` → `CONFIRM`
- 已有用户保存过的值不受影响（只改默认值）
- 配合 27.1.1 移除轮数上限后的风险面，新用户默认每一次写操作都要确认

**五、议题 #12：写操作审计日志**

| 文件 | 作用 |
|---|---|
| `ai/audit/AIAuditLog.kt` | `AIAuditRecord` 模型 + 追加 / 读取 / 导出 / 清空 |
| `ai/agent/AIAgent.kt` | 在 `executeTool()` 里挂接（只记 WRITE / DANGEROUS） |

- 存储：`ai_conversations/audit.jsonl`，一行一条 JSON（追加写）
- 超过 2 MB 自动裁剪为最近 2000 条
- **导出**：写到 `DIR_FILES_EXTERNAL`（不是 `filesDir`！）
  —— `provider_paths.xml` 没声明 `filesDir`，放那里 FileProvider 取不到 URI，分享会失败
- 界面：AI 配置页「操作审计」卡片 → 查看记录 / 导出（`shareFile`）/ 清空

**六、议题 #13：恢复「OpenGL 版本」下拉**

- `Zink.GL_VERSIONS`（4.6 / 4.5 / 4.3 / 3.3）与 `AllSettings.ironizedZinkGlVersion`
  **一直存在**，26.4.0 只是删掉了界面入口
- 在 `IronizedZinkConfigCards.kt` 里用 `ListSettingsCard(unit = ironizedZinkGlVersion, ...)` 恢复
- **只恢复这一个参数**，其余 12 个底层开关仍不暴露，方向没有被破坏

**七、修复**

- 「操作确认」弹窗会盖在其它页面上：
  NavDisplay 转场期间旧页面仍会被 compose。已在 `AIChatScreen` 加
  `currentKey is NormalNavKey.AIChat` 判断，只在确实停留时弹

**八、兼容性**

- 未改动认证流程与渲染器内部实现（#13 只恢复了界面入口）
- 老用户已保存的 Ironized Zink 取值不受影响
- ⚠️ Git 历史已改写，所有提交哈希与 tag 变化，旧克隆需重新拉取

### 27.1.1 Agent 无轮数上限 + 历史对话 + 缺陷修复 ✅

**一、本版本做了什么**

1. **移除 Agent 工具调用的轮数上限**（原来 12 轮）
2. **历史对话与侧边栏**
3. **修复 6 个缺陷** + 清理死代码 + 错误信息本地化

**二、移除轮数上限**

- `AISettings.maxAgentSteps` 设置项已**删除**；`AIAgent.run()` 的 `maxSteps` 参数已**删除**
- Agent 现在一直循环到「模型不再返回工具调用」为止；用户随时可点「停止」（协程取消）
- 唯一保留的保护是 **重复调用保护**：`MAX_IDENTICAL_CALLS = 6`，
  同一个工具被用**完全相同的参数**重复调用超过 6 次才判定死循环并停止
  - 实现：`callSignatures: MutableMap<String, Int>`，key 为 `工具名 \u0000 参数`
  - **不是步数限制**：正常的多步任务（调不同工具 / 参数不同）永远不会触发

**三、历史对话与侧边栏**

| 文件 | 作用 |
|---|---|
| `ai/conversation/AIConversation.kt` | 对话模型 + 摘要模型；标题取第一条用户消息 |
| `ai/conversation/AIConversationStore.kt` | 文件式持久化（一段对话一个 JSON + `index.json`） |
| `ai/ui/AIChatScreen.kt` 的 `ConversationSidebar` | 侧边栏（自绘，未用 Material3 Drawer） |

- 存储位置：`DIR_FILES_PRIVATE/ai_conversations/`
- **为什么不用 Room**：现有库是账号 / 路径等实体，
  加表要改 schema version 并写迁移，风险大于收益；对话是整体读写，用文件更自然
- 索引损坏时**自动扫目录重建**；解析失败的文件**不会被删除**（宁可侧边栏看不到，也不删用户数据）
- 侧边栏不用 `ModalNavigationDrawer`：Material3 是 alpha 版且项目从未用过，
  自绘面板零 API 风险，且能贴合 ZyNova 的卡片 / 玻璃风格

**四、修复的缺陷（真机 + 代码复查发现）**

| # | 缺陷 | 影响 | 修复 |
|---|---|---|---|
| 1 | SSE 是阻塞读，协程取消后仍卡在读取 | 点「停止」最长要等 5 分钟才停 | 协程取消时 `invokeOnCompletion { resp.close() }` |
| 2 | `read_log` 的 `file` 参数含 `../` 可越界 | **安全**：能读允许目录外的文件 | 统一走 `AIToolSupport.resolveInside` 白名单校验 |
| 3 | 读日志直接 `readText()` | 几百 MB 日志 → **OOM** | 按需只读头 / 尾一段，尾部用 `RandomAccessFile` |
| 4 | 落盘协程与切换对话竞争 | 旧消息可能写进**新对话**的 id | 调用时捕获快照 + `limitedParallelism(1)` 串行落盘 |
| 5 | 系统提示写死「用中文回答」 | 非中文用户体验错误 | 改为**跟随用户提问语言** |
| 6 | 每个 token 遍历重建整个消息列表 | 流式输出越久越卡 | 改为 `replaceMessage(id)` 只更新一条 |

**五、UI 优化**

- 工具执行期间显示「执行中」（`AIToolResult.running`，落盘前会清掉）
- 自动滚动：只在**已贴底**时跟随，且 `scrollToItem`（瞬时）替代 `animateScrollToItem`
- 输入框支持键盘「发送」键（`ImeAction.Send`）
- 「清空当前对话」与「删除对话」都加二次确认
- **API Key 默认以密码形式显示**（`PasswordVisualTransformation` + 眼睛切换）
- 模型列表支持筛选并限高 320dp

**六、代码质量**

- 删除死代码：ViewModel 中 5 个从未使用的模型拉取成员、
  `postJsonForText` / `AI_SSE_MEDIA`、7 个未使用 import
- 抽出 `ai/AIModelRepository.kt`：聊天界面与配置界面不再各写一遍模型拉取
- 错误信息本地化：`ai/AIStringRes.kt` 提供 `aiString()`（无 Context 处取字符串），
  新增 17 条 × 4 语言

**七、⚠️ 本版本仍未本地化的部分（有意为之）**

工具**返回给模型的正文**（`AIToolSupport` / 各工具的返回值、参数 description）仍是中文。
这些内容是给模型读的诊断数据，模型会用自己的话转述给用户；
把它们全部翻译既没有收益，也会让工具输出与日志 / 路径等原文对不上。

**八、兼容性**

- 未改动认证、渲染器、下载、实例管理内部实现
- 未改动启动器通用设置页面
- 27.1.0 没有历史记录功能，升级后从新对话开始

### 27.1.0 全局 AI Agent ✅

**一、本版本做了什么（两件事）**

1. **新增全局 AI Agent**（聊天即 Agent，25 个工具可真正执行操作）
2. **修复自动安装前置依赖的 5 处静默失败**

**1）入口与定位**

- 主界面顶部「文件」**旁边**新增 **AI** 按钮，点击**直接进入聊天界面**，**不设独立的 AI 首页**
- **聊天与 Agent 是同一个入口**：
  - 用户：「为什么这个实例进不去？」→ Agent 调 `read_log` / `summarize_log` 读真实日志
  - 用户：「那帮我修」→ Agent 直接调工具改，**不重新要求用户手动操作**

**2）AI 配置（独立于启动器通用设置）**

- ⚠️ **27.7.1 起已改变**：AI 配置并入「设置 → AI 设置」，聊天页右上角的独立入口已移除
  （首次配置的引导入口保留）。配置仍存在 `AISettings`，MMKV 键名一个都没改。
- 以下为 27.1.x 当时的实现描述：入口在**聊天界面右上角**、不出现在「设置」页面
- `ai/AISettings.kt`：复用 `SettingsRegistry` + MMKV，键名统一 `ai` 前缀
  - `aiProvider` / `aiOpenAIKey` / `aiAnthropicKey` / `aiModel`
  - `aiOpenAIBaseUrl` / `aiAnthropicBaseUrl`
  - `aiPermissionMode` / `aiTemperature` / `aiMaxAgentSteps` / `aiShowToolCalls`
  - ⚠️ `aiPermissionMode` 的默认值：27.1.1 为「操作确认」，**27.8.0 起改为「完全控制」**
    （老设备一次性迁移，标记键 `aiPermissionModeMigratedToFull`）
- **API Key 只保存在本机 MMKV**，不上传任何自有服务器
- **模型不硬编码**：`GET {baseUrl}/models` 动态拉取后由用户选择

**3）Provider 层（可扩展）**

| 文件 | 作用 |
|---|---|
| `ai/provider/AIProvider.kt` | 接口：`listModels()` + `streamChat()`，含统一的 `AIStreamEvent` |
| `ai/provider/AIHttp.kt` | AI 专用 OkHttp 客户端 + SSE 逐行解析；**`callTimeout(0)` 防止长回答被掐断** |
| `ai/provider/OpenAIProvider.kt` | Chat Completions；兼容 `data` / `models` 两种模型列表返回 |
| `ai/provider/AnthropicProvider.kt` | Messages API；content block / `tool_use` / `tool_result` |
| `ai/provider/AIProviders.kt` | 注册表：新增 Provider = 一个枚举值 + 一个实现 |

**4）Agent 工具架构**

- `ai/agent/AITool.kt`：工具接口 + `AIToolRisk`（READ / WRITE / DANGEROUS）+ `AIToolContext`
- `ai/agent/AIToolRegistry.kt`：注册表，`builtinTools()` 汇总全部工具（27.1.0 为 25 个，27.8.0 起为 34 个）
- `ai/agent/AIAgent.kt`：主循环（请求 → 工具调用 → 执行 → 结果回灌 → 继续）
  - 权限裁决：**「操作确认」模式下若上层没有确认器，一律拒绝写操作**
  - 工具异常会转成可读文本回灌给模型，让它自行调整
  - 步数上限 `aiMaxAgentSteps`，避免模型死循环

**5）25 个工具（27.1.0 当时；27.8.0 起为 34 个，全部复用现有系统，不重复实现）**

| 工具组 | 数量 | 复用的现有能力 |
|---|---|---|
| 实例管理 | 3 | `VersionsManager` / `Version` / `VersionFolders` / `PathManager` |
| 内容管理 | 5 | `AllModReader`（真实解析模组元数据）、`VersionFolders`、模组启停与删除 |
| 文件管理 | 6 | `PathManager`，**全部路径经 `resolveInside()` 允许目录校验** |
| 日志与崩溃 | 5 | 启动器日志 / 原生日志 / 实例 `crash-reports` / 错误行聚合 |
| 设置读写 | 3 | `AllSettings` + `SettingsRegistry.units()/findUnit()`（含敏感键拒绝名单） |
| 启动游戏 | 1 | 现有启动事件链路（由 `MainScreen` 注入 `AIToolContext.launchGame`） |
| 搜索与安装 | 2 | `ResourceManager` 统一资源核心（含递归安装必需前置） |
| 收藏（27.8.0） | 2 | `FavoriteStore` / 上游收藏仓库；在线与本地归档严格分离 |
| 游戏本体安装（27.8.0） | 3 | `GameInstaller`（与下载页同一条链路）+ `TaskSystem` + `VersionsManager` |
| 整合包（27.8.0） | 1 | `ModPackInstaller`（与「下载 → 整合包」页面链路一致） |
| 实例配置（27.8.0） | 3 | `VersionConfig`（结构化读写 + 回读校验）/ `options.txt` 逐行修改 |

**6）UI**

- `ai/ui/AIChatScreen.kt`：流式输出、工具调用与结果可视化、停止 / 清空、「操作确认」弹窗
- `ai/ui/AIConfigScreen.kt`：Provider / Key / Base URL / 拉取模型列表 / 权限模式
- `viewmodel/AIChatViewModel.kt`：驱动 Agent 循环 + 注入启动与确认回调
- 新增图标 `ic_ai_filled` / `ic_send` / `ic_stop`；新增 31 条字符串 × 4 语言

**7）修复：自动安装前置依赖的静默失败**

统一资源核心中定位到 5 处缺陷，共同表现为「界面显示安装成功、进游戏却缺前置崩溃」：

| # | 缺陷 | 修复 |
|---|---|---|
| 1 | 依赖解析成功但无下载文件 → 静默丢弃 | 记录为缺失并说明原因 |
| 2 | 必需前置下载失败被当成「可选」跳过 | 新增 `ResourceDownloadFailure` / `downloadAllDetailed()`，如实上报 |
| 3 | 作者钉死的依赖版本不校验兼容性 | 必须先通过 `isCompatibleWith()`，否则回退最新兼容版本 |
| 4 | 同一前置解析成两个版本 → 装两份 | 按 `provider:projectId` 去重 |
| 5 | 缺失信息传不到 UI | 一路传到 `_Download.QuickInstall` 并提示 + 4 语言字符串 |

**8）兼容性**

- 未改动认证、渲染器、下载、实例管理内部实现
- 未改动解压界面等既有界面
- 设置单元新增方法均为默认实现，不影响现有调用路径

### 26.4.2 正版登录改用自有应用注册 + 更换应用图标 ✅

**一、本版本做了什么（两件事）**

1. **正版登录改用 ZyNova 自己的 Microsoft 应用注册**（只改 Secret，不改代码）
2. **更换应用图标**（纯资源改动，**未改动任何代码**）

**1）正版登录的 Client ID 切换**

| | 显示名称 | Client ID | 26.4.0 / 26.4.1 | 26.4.2 |
|---|---|---|---|---|
| **ZyNova 自己的应用注册** | ZyNova Launcher | `7b66e168-f8cd-43fc-a52d-2e78dba189b0` | ❌ 未使用 | ✅ **正在使用** |
| **ZalithLauncher2 的应用注册** | ZalithLauncher（上游） | （已从本仓库移除） | ✅ 曾使用 | ❌ 不再使用 |

**2）应用图标更换（涉及文件）**

| 资源 | 说明 |
|---|---|
| `mipmap-{m,h,xh,xxh,xxx}dpi/ic_launcher.webp` | 传统方图标，5 个密度（48/72/96/144/192）；27.6.0 起**不再放大裁剪** |
| `mipmap-{m,h,xh,xxh,xxx}dpi/ic_launcher_round.webp` | 圆形图标，5 个密度；27.6.0 起完整构图 + 圆形遮罩 |
| `drawable-nodpi/ic_launcher_bg.png` | 自适应图标**背景层**：27.5.1 起为深蓝兜底（被前景完全覆盖） |
| `drawable-nodpi/ic_launcher_foreground.png` | 自适应图标**前景层**：27.6.0 起为**透明美术层**（方块 / 轨道 / 星形），缩到 **66% 安全区**；不要再整幅铺满或放大裁剪 |
| `drawable-nodpi/ic_launcher_monochrome.png` | 自适应图标**单色层**：方块 + 轨迹环 + 星形剪影，27.6.0 起同步缩进 66% 安全区 |
| `mipmap-anydpi-v26/ic_launcher{,_round}.xml` | 引用上面三层 |
| `values/ic_launcher_background.xml` | 兜底底色 `#1B2450` |
| `ic_launcher-playstore.png` | Google Play 512×512 |
| `drawable-nodpi/splash_icon.png` | 27.5.1 新增：启动页专用圆角图标（640px，透明外角） |
| `drawable/splash_launcher.xml` | Android 12+ 系统启动画面图标，引用 `splash_icon` |
| `drawable/img_launcher.png` | 关于页 Logo（27.5.1 起为新图标） |
| `drawable-nodpi/img_avatar_zzy.png` | 关于页「项目维护者」头像（维护者本人社交头像） |
| `assets/icon.png` | 多语言 README 顶部图标；27.6.0 起为当前品牌图标（旧角色图已移除） |

⚠️ **应用内的解压界面（`ui/screens/splash/SplashScreen.kt`，首次启动 / 更新后出现的那一屏）
本次未做任何改动**，与 26.4.1 逐字节一致。

**二、切换方式（零代码改动）**

- 只改了**仓库 Secret `OAUTH_CLIENT_ID`** 的取值，**没有改任何代码**，
  认证流程（`MicrosoftAuthenticator.kt` 等）与 26.4.1 **完全一致**
- 取值优先级 **环境变量（CI Secret）> `.oauth_client_id.txt` > `modules/ZalithLauncher/gradle.properties`**，
  因此 `gradle.properties` 里仍是原来的兜底值，源码中**不包含任何实际生效的 Client ID**
- 版本号提升为 26.4.2（`launcher_version_code=260402`）

**三、⚠️ 关键前提：白名单（改这块前必读）**

> ✅ **当前状态（2026-09-30 起）：ZyNova 自己的应用注册已获批准。**
> Mojang Enforcement 于 **2026-09-30** 完成 AppID 审核，明确告知该批次申请
> 「*met the required criteria and have been approved for our allow list*」。
> 因此**当前版本的正版登录可以正常完成**，无需再借用上游应用注册。

**只有处于 Minecraft 应用程序允许名单中的应用注册，才能完成正版登录。**

- 否则 `POST https://api.minecraftservices.com/authentication/login_with_xbox` 会返回
  `403 Invalid app registration, see https://aka.ms/AppRegInfo`
- 该错误与 IP、网络、请求频率、账号档案、OAuth 配置**都无关**；
  Microsoft OAuth / Xbox Live / XSTS 三步会全部成功，只在最后一步被服务端拒绝
- 申请入口（**Java Edition Game Service API Review / Application Process**）：
  <https://help.minecraft.net/hc/en-us/articles/16254801392141>
- ⚠️ 如果换成**尚未获批**的 Client ID，正版登录会**立刻失效**；
  这种情况下不要发布正式版本，或把 Secret 换回已获批准的那个

**四、图标设计的两个要点（改图标前必读）**

1. **自适应图标不能让画作铺满 108dp**
   自适应图标的可见区是画布中心 **72dp**；画作若铺满 108dp，
   系统蒙版会切掉边缘（`ZyNova` 字样会被切）。
   因此前景画作按 **78dp / 108dp** 居中放置——**完整可见，且不露背景**。
2. **背景层不要用纯色**
   画作四角颜色差异很大（深蓝 → 亮蓝），纯色背景在圆角处一定会露馅。
   现在的做法是**把画作放大铺满画布再做高斯模糊**，任何蒙版形状下都无缝融合。

**五、文档与代码一致性**

- 多语言 README、CHANGELOG、THIRD_PARTY_NOTICES（含 `assets/licenses/` 镜像）
  均已同步为「使用 ZyNova 自己的应用注册」与「图标已更换」
- 26.4.1 的相关章节**作为历史保留**（当时的叙述是正确的），并在开头标注当前状态

### 26.4.1 正版登录修复（Client ID 允许名单）与失败归因修正 ✅

> ℹ️ 本节描述的是 **26.4.1 发布当时**的状态：当时使用的是
> **上游 ZalithLauncher2 已获批准的应用注册**。
> **26.4.2 起已切换为 ZyNova 自己的应用注册**，见上一节。

**一、背景：26.4.0 的正版登录卡在 Minecraft Services**

现象是：Microsoft OAuth、Xbox Live（XBL）、XSTS **三步全部成功**，
随后停在 `authenticateMinecraft()`，日志里只有一行

```
[NetWorks/DEBUG] MicrosoftAuthenticator: Attempt 1 failed: il6: null
```

`il6` = `com.movtery.zalithlauncher.game.account.microsoft.MinecraftProfileException`。
`null` 不是错误内容——`MinecraftProfileException` 继承 `RuntimeException()` 时**不传 message**，
所以 `message` 恒为 `null`；它携带的 `FREQUENT`(429) / `BLOCKED_IP`(403) /
`PROFILE_NOT_EXISTS`(404) 状态**从来没有被写进日志**。

**二、定位过程（可复用）**

1. 设备上的日志目录可以直接读：
   `/storage/emulated/0/Android/data/com.zynova.launcher/files/logs/`
   （`adb-shell` 可读；DSHA 设备桥对 `Android/data` 是禁止的，必须走设备 shell）
2. 用 `withRetry` 的 `logTag` 反推抛出点：`"MicrosoftAuthenticator"` 这个 tag
   **只在 `MicrosoftAuthenticator.kt` 的私有 `withRetry` 包装里使用**，
   而该文件 5 个 `withRetry` 调用点中，只有 `authenticateMinecraft()` 能抛出
   `MinecraftProfileException`；且日志里没有出现 `Verifying Minecraft ownership`，
   因此可以确定失败在 `login_with_xbox`，即 **403 或 429**
3. 补诊断日志后拿到真实响应（见下）

**三、真实原因：Mojang 侧的 Client ID 允许名单**

```
POST https://api.minecraftservices.com/authentication/login_with_xbox
HTTP 403
{"path":"/authentication/login_with_xbox",
 "errorMessage":"Invalid app registration, see https://aka.ms/AppRegInfo for more information"}
```

- **不是** IP 被封、**不是** 429 频率限制、**不是** 账号没有 Minecraft 档案
- 是启动器的 **OAuth Client ID 不在 Mojang 的允许名单**里
- 已排除的干扰项：从同一台手机的中国移动直连出口 IP 探测
  `api.minecraftservices.com` 返回 **401（正常应答）**，说明该 IP 并未被封
- 该仓库的 **Actions Secrets 为空**，因此 `secrets.OAUTH_CLIENT_ID` 不存在，
  构建回落到 `gradle.properties`，所以打包进 APK 的就是 ZyNova 自己注册的
  Client ID（`7b66e168-f8cd-43fc-a52d-2e78dba189b0`）
- 上游 ZalithLauncher2 的仓库里同样是注释掉的 `#oauth_client_id=xxx`，
  说明**上游是在构建时注入一个已获批准的 Client ID**，该 ID 不在仓库内

**四、已确认的正解：只能使用「已获 Mojang 批准」的应用注册**

- 向 Minecraft 官方提交应用审核：
  **Java Edition Game Service API Review / Application Process**，
  <https://help.minecraft.net/hc/en-us/articles/16254801392141>
  审批通过、Client ID 进入允许名单后，**认证代码无需任何改动**即可登录
- 构建脚本**已经支持**注入外部 Client ID：
  `getKeyFromLocal("OAUTH_CLIENT_ID", ".oauth_client_id.txt", defaultOAuthClientID)`，
  优先级 **环境变量（CI Secret）> `.oauth_client_id.txt` > `gradle.properties`**
- ⚠️ 不要为了绕过它去创建 Client Secret、改 Redirect URI 或改认证架构：
  该错误与这些配置无关

**五、⚠️⚠️ 正版登录使用的 Microsoft 应用注册（最容易搞混的地方，务必分清）**

> **这是本节最重要的一节。** ZyNova 与 ZalithLauncher2 是两个不同项目，
> 但**正版登录所用的应用注册属于 ZalithLauncher2**。请不要把二者混为一谈。

> ⚠️ **下表描述的是 26.4.1 当时的状态，已不是现状。**
> 现状见本节上方的「三、关键前提」：**ZyNova 自己的应用注册已于 2026-09-30 获批准，
> 26.4.2 起构建使用的就是它。**

| | 显示名称 | Client ID | 所属项目 | Mojang 允许名单（26.4.1 当时） | 26.4.1 的状态 |
|---|---|---|---|---|---|
| **上游应用注册** | ZalithLauncher | （已从本仓库移除） | **ZalithLauncher2（上游）** | ✅ 已获批准 | ✅ **26.4.1 用的是它** |
| **本项目的应用注册** | ZyNova Launcher | `7b66e168-f8cd-43fc-a52d-2e78dba189b0` | ZyNova | ⏳ 当时仍在审核 | ❌ 已保留但**未使用** |

- **ZyNova 自己的 Entra 应用（26.4.2 起为当前生效的注册）**：支持账户类型
  「所有 Microsoft 帐户用户」，已开启公共客户端流，**未创建 Client Secret**。
  其租户 ID / 对象 ID 属于项目维护者的目录标识，**不写入本文档**，
  需要时请到维护者的 Entra 后台查看
- **注入方式**：仓库 Secret **`OAUTH_CLIENT_ID`**，**构建时注入**，
  **不写进源码**；因此 `modules/ZalithLauncher/gradle.properties` 里保留的是 ZyNova 自己的
  那个作为兜底（该注册已于 2026-09-30 获批准），它只在 Secret 缺失时才会生效
- **上游 ZalithLauncher2 的做法完全一致**：其仓库里同样是注释掉的
  `#oauth_client_id=xxx`，真实 ID 通过 CI Secret / `.oauth_client_id.txt` 在构建时注入。
  关于 `buildKeys` 的混淆与还原方式（用于排查本启动器自身的构建产物），
  参见本文件第「附：如何从 APK 中还原 BuildKeys 字符串」一节。
- ⚠️ **不要再把第三方项目的应用标识写入本仓库**：
  上游已就此前使用其 Client ID 一事提出正式要求，本仓库已做全量清理
  （详见 27.1.2 章节）。任何从外部 APK 反解得到的标识符都属于该类内容。
- **可预期的现象**：由于认证使用 ZalithLauncher2 的应用注册，
  用户微软账号的「已连接的应用 / 应用与设备」中会显示 **ZalithLauncher** 而非 ZyNova，
  **这是预期行为**，不是 bug
- **后续切换（零代码）**：**26.4.2 起已改用 ZyNova 自己的 Client ID**
  （`7b66e168-f8cd-43fc-a52d-2e78dba189b0`），切换方式只是更换仓库 Secret
  `OAUTH_CLIENT_ID`，**未改动任何代码**；详见本节上方的 26.4.2 章节
- ⚠️ **风险提示（维护者须知）**：使用上游的应用注册意味着 ZyNova 在
  Microsoft / Minecraft 侧**以 ZalithLauncher2 的应用身份完成认证**。
  这是分支项目的常见做法，但该应用注册**属于 ZalithLauncher2 项目，并非 ZyNova 所有**；
  应尽快换成自己获批的 ID

**六、26.4.1 的代码改动（只碰失败路径，认证流程一行未改）**

| 文件 | 改动 |
|---|---|
| `game/account/microsoft/MicrosoftAuthenticator.kt` | `authenticateMinecraft()` 失败时记录 URL / 真实 HTTP 状态码 / 响应体 / 完整堆栈；成功时记录 `expiresIn`；403 按响应体区分 `APP_NOT_REGISTERED` 与 `BLOCKED_IP` |
| `game/account/microsoft/MinecraftProfileException.kt` | 构造函数增加可选 `message`；新增 `APP_NOT_REGISTERED` 状态及 `toLocal()` 分支 |
| `game/account/yggdrasil/YggdrasilApi.kt` | `getPlayerProfile()` 失败时记录状态码与响应体 |
| `res/values/strings.xml`、`res/values-zh-rCN/strings.xml` | 新增 `account_logging_app_not_registered` 文案（默认英文 + 简体中文） |
| `modules/ZalithLauncher/gradle.properties` | 版本号 26.4.1（`launcher_version_code=260401`） |
| 仓库 Secret `OAUTH_CLIENT_ID` | 设为上游已获批准的 Client ID（**不在仓库文件中，不是代码改动**） |

⚠️ **日志安全**：`login_with_xbox` 只在**非 2xx** 时读取响应体，
拿到的是服务端的错误 JSON，**不含 `access_token`**。

### 附：如何从 APK 中还原 BuildKeys 字符串

`com.movtery.buildkeys` 插件的 `string(name, value, true)` 只是把字符串
**Base64 编码后转成字符码整数数组**（见插件源码 `DefaultStringObfuscator`），
运行期再用 `java.util.Base64` 解回。因此任何 ZyNova / ZalithLauncher2 的 APK
都能还原出其中内嵌的 Client ID：

1. 从 APK 中取出 `classes*.dex`
2. 用正则找 `\x00\x03\x04\x00`（`fill-array-data-payload`，元素宽度 4），
   读出随后的 int32 数组
3. 把每个 int 当作 `char` 拼成字符串，再做 Base64 解码

> 注意：这是**只读的取证手段**，仅用于确认某个 APK 实际使用哪个 Client ID；
> 它同样说明**内嵌在 APK 里的 Client ID 并不是秘密**，任何人都能还原。

### 26.4.0 正版登录回归与议题修复 ✅

**一、恢复 Microsoft（正版）登录入口（Issue #8）**

26.1.0 只是**切断了 UI 与 ViewModel 的接线**，认证后端从未被删。
本次按 v2.5.1 的原实现还原，涉及 5 个文件：

| 文件 | 改动 |
|---|---|
| `ui/screens/content/elements/AccountElements.kt` | 加回 `MicrosoftLoginOperation` 状态机（`None` / `Tip`）+ `MicrosoftLoginTipDialog()` 添加说明弹窗；`LoginMenuDialog()` 增加 `onMicrosoftLogin` 参数并在左侧列「离线登录」**之上**插回「微软登录」项 |
| `ui/screens/content/AccountManageScreen.kt` | `AccountManageContent` 加回 `MicrosoftLoginOperation(loginUiState.microsoftOp, actions)` 渲染；`LoginMenuDialog` 接上 `onMicrosoftLogin`（`isMicrosoftLogging()` 为真时不再重复发起）；新增私有 `MicrosoftLoginOperation` 组合函数，确认后发 `PerformMicrosoftLogin` |
| `viewmodel/AccountManageViewModel.kt` | 加回 `UpdateMicrosoftLoginOp` intent、`_microsoftLoginOp`、`LoginUiState.microsoftOp`（`loginUiState` 的 `combine` 恢复 4 路）；新增 `PerformMicrosoftLogin`；「添加账号」与「会话续期」共用私有 `startMicrosoftLogin()` |
| `game/account/AccountUtils.kt` | 加回 `isMicrosoftLogging()`（`TaskSystem.containsTask(MICROSOFT_LOGGING_TASK)`），防止重复发起设备代码流 |
| `res/values/strings.xml`、`res/values-zh-rCN/strings.xml` | 补回 11 条 `account_supporting_microsoft_tip_*` 文案（默认英文 + 简体中文）；弹窗共用到 12 条，`link_purchase` 一直保留 |

⚠️ **UI 与 ViewModel 存在同名类型**：`AccountElements.kt` 的 `MicrosoftLoginOperation`（sealed interface）
与 `AccountManageScreen.kt` 里同名的私有 `@Composable fun MicrosoftLoginOperation(...)` 是两回事，
这是 v2.5.1 的原有写法（Kotlin 允许函数与类型同名），**不要"顺手"给其中一个改名**。

**二、登录实现的关键事实（改这块前必读）**

- 认证方式是 **OAuth 2.0 设备代码流（device code flow）**，**不是重定向流**：
  `POST /consumers/oauth2/v2.0/devicecode` → 应用内 WebView 打开 `verificationUrl`
  → 轮询 `/consumers/oauth2/v2.0/token`
- 因此 **不需要 Redirect URI，也不需要 SHA-1 指纹**
- Azure 应用注册只需满足一条：**「允许公共客户端流 / Allow public client flows」= 是**
- 也**绝不能创建 Client Secret**：设备代码流属于公共客户端，带 Secret 反而会破坏该流程
- Client ID 是**公共标识**，必须随包分发（`buildKeys.OAUTH_CLIENT_ID`），它本来就会被编译进 APK；
  真正的机密是 Client Secret，本项目不创建、不使用、不保存

**三、签名（未改动）**

- Release 与 Debug 都使用 `modules/ZalithLauncher/zalith_launcher_debug.jks`，别名 `movtery_zalith_debug`，
  口令取 `gradle.properties` 里的上游公开默认值（`default_store_password` / `default_key_password`）
- 该证书 SHA-1：`0D:FD:FB:0D:DF:B4:D0:3F:73:1C:F4:7F:0F:40:FF:D7:7A:CB:02:DC`
  （CN=MovTery，有效期至 2050-05-17）
- 该证书 SHA-256：`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`
  （同一张证书；`README.md` / `README_EN.md` 的「校验官方安装包」公布的就是它，供用户核对）
- `zalith_launcher.jks` 未被任何构建配置引用，但**维护者刻意保留**，不要删

**四、修复下载资源页「类别」为空（Issue #6）**

- 根因：26.2.1 新增并默认启用「所有平台」后，类别候选列表只在「实际只查一个来源」时才有内容；
  26.2.3 把判据改成「实际请求的来源数量」，只救回了只有 CurseForge 一个来源的「存档」
- 修复：`SearchAssetsScreen` 的 `allCategories` 改为**始终取参照来源的类别列表**；
  `buildFilter()` 里类别条件改为 `filter.categories.takeIf { platform == referencePlatform } ?: emptyList()`，
  即**只下发给参照来源**，其余来源清空，保住「绝不跨来源传类别 ID」的不变式
- 多来源时 `SearchFilter` 的 `categorySourceName` 非空，标题显示为「类别（仅 CurseForge）」
- 新增字符串 `download_assets_filter_category_with_source`

**五、修复列表卡片缺少「资源的类别」徽章（Issue #6）**

- 根因：`_Search.Result.kt` 的 `ResultList` 调用 `ResultProjectLayout` 时**漏传 `classes` 实参**，
  形参默认 `null` → `ClassesIdentifier` 分支恒为假；详情页 `SearchIdScreen` 传了该实参，
  所以表现为「详情页有徽章、列表页没有」
- 修复：补上 `classes = classes`（一行）

**六、Ironized Zink 只保留 4 个官方预设（Issue #7）**

- `IronizedZinkConfigCards.kt` 删掉 13 个单独参数控件（1 个 OpenGL 版本下拉 + 12 个开关），
  面板只剩预设卡，`CardPosition` 由 `Top` 改为 `Single`
- `AllSettings` 的 14 个 `ironizedZink*` 定义**全部保留**（见第五节原则），
  `IronizedZinkSettings.kt` / `IronizedZinkConfig.kt` / `GameLauncher.setRendererEnv()` **一律不动**
- ⚠️ **已知取舍**：4 个预设的 `glVersion` 全部是 **4.6**，
  删掉版本下拉后**新用户无法再把 OpenGL 版本降到 4.5 / 4.3 / 3.3**；
  26.3.0 期间手改过参数的老用户其旧值仍会继续生效
- 「已自定义」与「不安全参数组合」两处提示已改写为「重新选择任意预设即可恢复」

### 26.3.0 渲染器体系重做与发布形态收敛 ✅

**一、内置渲染器只保留三个，其余全部删除**

| 渲染器 | 状态 | 配置 |
|---|---|---|
| **Ironized Zink** | 新增内置（26.3.0 起为默认，**27.4.0 起默认改为「自动」**） | 完整原生配置 + 4 个官方预设 + 13 个可调参数（**26.4.0 起面板只保留 4 个预设**，见第二节） |
| **GL4ES** | 保留 | 保持默认，不追加任何环境变量 |
| **MobileGlues** | 新增内置 | **27.4.0 起多一个 OpenGL 版本下拉**（写自己的 `config.json`，不是环境变量，见第二节 27.4.0） |

删除：NG-GL4ES（Krypton Wrapper）、Kopper Zink、VirGL、Freedreno、Panfrost。

**二、关键实现位置（改渲染器前必读）**

| 关注点 | 位置 |
|---|---|
| 渲染器注册表 | `game/renderer/Renderers.kt` → `addRenderers(IronizedZinkRenderer, GL4ESRenderer, MobileGluesRenderer)` |
| 三个内置渲染器 | `game/renderer/renderers/{IronizedZink,GL4ES,MobileGlues}Renderer.kt` |
| Ironized Zink 配置模型（移植自上游） | `game/renderer/ironizedzink/IronizedZinkConfig.kt` |
| Ironized Zink 设置读写 | `game/renderer/ironizedzink/IronizedZinkSettings.kt` |
| Ironized Zink 配置 UI | `ui/screens/content/settings/IronizedZinkConfigCards.kt` |
| 环境变量注入（**最容易出错的地方**） | `game/launch/GameLauncher.kt` → `setRendererEnv()` |
| 设置项定义 | `setting/AllSettings.kt` → `renderer` 与 `ironizedZink*` 共 15 项 |

**三、环境变量注入的三条铁律（`setRendererEnv`）**

1. `renderer.getRendererEnv()` 在通用兜底块**之前**合并；
2. 通用兜底块（`MESA_LOADER_DRIVER_OVERRIDE` / `MESA_GL_VERSION_OVERRIDE` /
   `force_glsl_extensions_warn` …）**必须把三个内置渲染器全部排除**，
   否则会覆盖用户自己选的 OpenGL 版本等设置；
3. 插件渲染器走 `selectedRendererPlugin != null` 提前返回，不受此块影响。

> 当前排除条件写在 `GameLauncher.kt`：
> `renderer != GL4ESRenderer && renderer != MobileGluesRenderer && renderer != IronizedZinkRenderer`。
> **以后新增内置渲染器时，务必同步加到这个判断里。**

**四、默认渲染器（26.3.0 起为 Ironized Zink，27.4.0 起改为「自动」）**

- 26.3.0 ~ 27.3.0：`AllSettings.renderer` 默认值 = `IRONIZED_ZINK_UNIQUE_IDENTIFIER`
- **27.4.0 起：默认值 = `AutoRenderer.IDENTIFIER`（`"auto"`）** ——
  启动时按 Minecraft 版本在 `MobileGlues → Ironized Zink → GL4ES` 之间挑一个
  （详见第二节 27.4.0 章节）。⚠️ **只对新用户生效**，老用户配置里的 `renderer` 键不会被改。
- 该唯一标识符**沿用原「Kopper Zink」的 UUID**（`0fa435e2-…`），
  这样老用户保存过的 Kopper Zink 选择会自动落到 Ironized Zink，而不是被重置
- 常量放在 `IronizedZinkConfig.kt` 顶层，**故意不挂在渲染器对象上**，
  避免 `AllSettings` ↔ 渲染器对象初始化成环
  （MobileGlues 的 `MOBILE_GLUES_UNIQUE_IDENTIFIER` 出于同一理由放在 `mobileglues` 包里）

**五、选中后自动展开配置面板**

`ui/screens/content/settings/RendererSettingsScreen.kt`：
- `AllSettings.renderer.state == IRONIZED_ZINK_UNIQUE_IDENTIFIER` → 在渲染器列表卡片
  **下方**插入 `IronizedZinkConfigCards()`（**26.4.0 起只剩预设卡 + OpenGL 版本下拉**；
  ⚠️ 27.7.1 起另外多了「高级参数」折叠区，可改 12 个开关）
- `AllSettings.renderer.state == MOBILE_GLUES_UNIQUE_IDENTIFIER` → 同样位置插入
  `MobileGluesConfigCards()`（**27.4.0 新增**，目前只有一张 OpenGL 版本下拉卡）
- `"auto"` 不展开任何面板（它没有可配置项）
- ⚠️ 渲染器列表用的是 `Renderers.getRenderersForSelection()`
  （`[AutoRenderer] + renderers`），**不是** `getRenderers()`；
  但上面这两个判断用的仍是 `AllSettings.renderer.state` 的原始值
- 只有全局渲染器设置里有该面板；`VersionConfigScreen` 的**按版本**渲染器选择不显示它 ——
  这些参数是全局的，不按版本区分。

**六、发布形态：一个通用版本 + 代码混淆**

- `modules/ZalithLauncher/build.gradle.kts`：`splits { … }` 已删除，`projectArch` 固定为 `"all"`，
  不再读取 `-Darch`，也不再按架构裁剪 JRE / LWJGL 资源
- Release 保持 `isMinifyEnabled = true` + `isShrinkResources = true`
- 产物名：`ZyNova-<版本>.apk`（不再有 `-arm64-v8a` 之类的后缀）

**七、修复主页滚动时卡片异常移动**

`ui/components/Reorder.kt` → `ReorderState.onBounds()`：
拖动排序用 `boundsInRoot()` 记录项的屏幕范围，而**滚动会让所有项的 root 坐标一起变化**，
这段变化被误判成「布局位移」→ 每一项都播放让位动画 → 卡片乱跑。
修复：**只有在 `draggingKey != null`（正在拖动）时才处理位置变化**，其余情况直接忽略。

**八、许可证与合规**

- 根目录新增 `THIRD_PARTY_NOTICES.md`，并复制到 `assets/licenses/` 随 APK 分发
- 随包附带：Ironized Zink 的 GPL-3.0 全文、MobileGlues 的 LGPL-2.1 全文、
  Mesa 完整许可集、上游 Ironized Zink 的 `CREDITS.md` 原文
- 应用内「关于 → 开源许可」同步：移除 NG-GL4ES 条目，
  Mesa 条目改用完整许可集，新增 Ironized Zink 与 MobileGlues
- **绝不删除上游版权声明**；**绝不把不同项目的许可证混为一谈**

**九、GitHub API Token 约定**

- 只允许**本地环境变量**或**CI Secret**注入，**不写入源码 / 提交 / APK**
- CI：`GITHUB_TOKEN: ${{ secrets.GH_TOKEN || github.token }}`（未配置 Secret 时用内置 token）
- 本地：`export GITHUB_TOKEN=...`，用完 `unset`，并删除本地副本
- 推送前必须跑隐私扫描（见第十节）

### 26.2.6 修复与变更 ✅

1. **修复拖动排序后卡片内容被顶到错误位置**
   - 位移修饰符原本在 `clip` / `background` 内侧 → 只有内容动、背景不动
   - 让位动画被后续布局变化打断时 `Animatable` 停在中间值 → 残留偏移一直留着
   - 修复：位移修饰符放到**最外层**；无新位移时归零、拖动结束也归零
2. **右侧菜单恢复上游排布**（26.2.5 改成 Column 后版本行跑到中间）
3. **操作菜单改为长按拖动换边**：直接采用上游 ZalithLauncher2 的
   `ui/screens/content/home/ActionMenuDrag.kt` + `setting/enums/ActionMenuSide.kt`
   - 长按整块提起并跟手，越过中线预览停泊侧，松手平滑停泊到左/右，内容区一起让位
   - 停泊侧持久化到 `AllSettings.launcherActionMenuSide`
   - 26.2.5 给右侧菜单内部三块做的排序已移除

### 26.2.5 修复与新增 ✅

1. **彻底移除卡片式主页的卡片边框**
   - 根因：卡片由多层叠加（`Surface` 圆角填充 + `graphicsLayer` 缩放层 + `shadowElevation`），
     内边距区与内容区的叠加层数不同 → 内容区偏亮、边缘一圈偏暗 = 视觉上的「边框」
   - 修复：卡片只有**一层**背景 `clip(shape).background(cardColor())`，
     去掉阴影与缩放图层，点击反馈用默认按压动画
2. **卡片式主页支持长按拖动排序**
   - 版本卡片之间、卡片内的世界 / 服务器、以及**右侧菜单的三块**
     （账号头像 / 版本行+设置按键 / 启动按钮）都可以长按拖动排序，顺序自动记住
   - 新增基础设施：`ui/components/Reorder.kt`（`ReorderState` / `rememberReorderState` / `Modifier.reorderItem`）
     与 `game/home/HomeLayoutStore.kt`（MMKV 顺序持久化）
   - 实现要点：用**项的屏幕范围 + 指针位置**判断落点，因此纵向列表、横向列表、
     `FlowRow` 都能用，不依赖 `LazyColumn`（卡片式主页本身不能嵌套滚动容器）
   - 顺序按**标识符**保存而不是下标，增删条目后不会错位

### 26.2.4 修复与新增 ✅（2 个新议题）

1. **修复卡片式主页的卡片不透明度不跟随「背景元素不透明度」**（Issue #4）
   - 根因：卡片颜色写死成 `cardColor(false)`，即显式关闭「颜色受背景内容影响」；
     自定义主页卡片（`CustomHomeCard`）默认是 `cardColor(true)`，只有卡片式主页漏了
   - 修复：改为 `cardColor()`；未设置自定义背景时行为不变
     （`influencedByBackground` 在背景无效时本来就返回原色）
2. **卡片式主页支持调整卡片大小**（Issue #5，新功能）
   - 新增设置 `homeCardSize`（70~140%，默认 100%）
   - 位置：设置 → 启动器 → 主页 → 卡片大小，**仅在主页类型为「卡片主页」时显示**
   - 作用于卡片内边距、卡片间距、标题/副标题字号、分组间距与条目宽度
   - 默认 100% 与既有外观一致，老用户升级观感不变

### 26.2.3 修复 ✅（模组以外的资源下载链路）

1. **资源包 / 光影包 / 存档搜索结果几乎为空**
   - 根因：加载器过滤器是**来源特有**的，却被当成了所有资源类型的通用条件。
     只要实例装了加载器（如 Fabric），就会把该加载器作为搜索条件下发，
     而资源包 / 光影 / 存档**不按加载器分类**：
     Modrinth 光影 `categories:fabric` → **0 条**；
     Modrinth 资源包 `categories:fabric` → 只剩 4 条（不带过滤是 19275 条）
   - 修复：加载器过滤**只在启用它的资源类型（Mod / 整合包）上附加**
     （`SearchScreenViewModel.buildFilter()` 按 `enableModLoader` 判断）
2. **聚合搜索总页数变 0（界面 1 / 0 且无法翻页）**
   - `AggregatedSearchResult` 原来取各来源总页数的 **min**，任一来源为空就变 0
   - 改为 **max 且至少为 1**
3. **「所有平台」会请求不支持该类型的来源**
   - 存档在 Modrinth 无对应项目类型，却仍发请求并在 `platformClasses.modrinth!!` 处空指针
   - 现在只并发请求**真正支持该类型**的来源（`ResourceProviders.of(p).supports(type)`），
     并把 `!!` 换成 `UnsupportedClassesException`
4. **未配置 CurseForge API Key 时 CurseForge 侧完全不可用**
   - 未配置的 CI Secrets 会以**空字符串**注入，`getKeyFromLocal` 只判断 `null` →
     本地 `curseforge_api.txt` / gradle 属性里的兜底 Key 永远不生效
   - CurseForge 官方接口缺 Key 必然 403，而 MCIM 镜像此前**只在大陆启用**
   - 修复：空字符串视为未配置；**无 Key 时始终保留 MCIM 镜像源**
5. **存档「类别」过滤器永久不可用**：判断依据从「是否选了所有平台」改为**实际请求的来源数量**
   - ⚠️ **26.4.0 已再次改写**（见第二节 26.4.0 第四项）：该判据只救回了「存档」一个类型，
     模组 / 整合包 / 资源包 / 光影在默认「所有平台」下依然没有类别可选
     （同一面板的「模组加载器」却一直可用）。现在类别列表**始终**以参照来源为准，
     类别条件**只下发给参照来源**，其余来源清空
6. **存档解压失败残留 `.zip`**：无论成功失败都兜底清理解压包

### 26.2.2 修复 ✅（对应仓库中 3 个 Issue）

1. **移除「⚠️极致」玻璃档，玻璃效果简化为两档：关闭 / 启用动态玻璃**（Issue #2）
   - 「极致」档用 `RuntimeShader`（`RenderEffect`）对整个元素做多重采样模糊 + 波纹折射扭曲，
     而 Compose 的 `renderEffect` 作用在**整个图层**上，会把承载文字的图层一起模糊，
     导致字体明显模糊、文字渲染异常 → 直接移除该档位及全部与之绑定的高开销效果
     （动态模糊半径、动态光照、多层视差、卡片吸附与动态阴影、噪点纹理、折射着色器）
   - 旧配置 `Standard` / `Enhanced` / `Extreme` 在 `loadAllSettings` 中**一次性迁移为「启用动态玻璃」**
2. **修复一键安装偶发 `安装资源失败！No compatible version found for this instance`**（Issue #3）
   - 主因：加载器过滤条件是**来源特有**的，但此前只有「所有平台」聚合搜索会按来源重新解析；
     切换搜索平台时又把加载器清空，导致单一来源搜索**完全不按加载器过滤**，
     结果里混进其他加载器的资源，点安装才在版本匹配阶段失败
   - 现在单一来源与聚合搜索统一走 `buildFilter(platform)`，每次都按目标来源重新解析加载器
   - 版本匹配失败拆成 **实例信息不可用 / 查询失败 / 确实没有兼容版本** 三种并本地化提示
     （提示中带目标实例的 MC 版本 + 加载器）；查询异常不再被吞成「没有兼容版本」
   - 必需前置依赖解析失败不再静默丢弃，会记录日志并收集进安装计划
   - 加载器名称改为归一化比较；只有 Mod / 整合包强制校验加载器
3. **修复 Discord 邀请链接全部失效**（Issue #1）
   - 旧链接是**临时邀请**（`Tbn8Bqg2Yp`，Discord API 返回 `50270 Invite is expired`）
   - 已换成永久邀请（当时为 `QwPpZQHrTa`；后来也失效，当前统一为 `dbHTApYNYJ`），并同步到 README（当时为 `README.md` / `README_EN_US.md` /
     HANDOFF / 应用内 `UrlManager`（`URL_COMMUNITY`、`URL_DISCORD`）

### 26.2.1 修复与新增 ✅

- **极致玻璃效果重做**：此前用 `drawBehind` 画渐变，视觉上"等于没做"；
  现改为 `RuntimeShader`（AGSL）实现 6 点环形多重采样模糊 + 波纹折射扭曲
- **搜索结果卡片增加快捷安装按钮**（此前只加在版本列表，用户实际浏览的是搜索结果）
- **模组加载器按实例自动选中**
- **主页改为以「版本」为模块**，模块内直接展示该版本自己的世界与服务器
- **新增「所有平台」聚合搜索**（CurseForge + Modrinth 合并，默认）
- **排序默认改为「总下载量」**

### 26.2.0 修复与新增 ✅

- **修复安装上下文丢失**：上下文原本放在 NavKey 的 `@Transient` 字段上，
  被 Navigation3 的 saveable 序列化丢弃；已改由 `ScreenBackStackViewModel` 持有
- **资源搜索自动按当前实例 MC 版本过滤**（Context First）
- **玻璃效果新增「⚠️极致」档**：切换前弹出性能警告，包含 10 项高开销视觉效果
- 详见 `CHANGELOG.md`

### 26.1.1 修复 ✅

- **修复卡片式主页导致的启动器崩溃**
  - 卡片主页内部使用了 `verticalScroll`，而它被放在 `LauncherScreen` 的 `LazyColumn` 的 `item` 中，
    造成滚动容器嵌套、高度约束无界，触发 `IllegalStateException` 崩溃
  - 修复方式：卡片主页不再自带滚动，统一由外层 `LazyColumn` 负责

### 26.1.0 已完成 ✅

1. **移除正版登录入口**（**⚠️ 该决定已于 26.4.0 撤销，见第二节 26.4.0 第一项**）
   - 当年的改动：添加账号界面不再提供微软（正版）登录入口，只保留离线登录与第三方认证服务器
   - 移除了对应的 UI、点击逻辑、状态、无用资源与依赖
   - **保留已有微软账号的会话续期能力**（`AccountManageIntent.ReloginMicrosoft`），确保旧用户升级后仍可正常启动游戏
   - 26.4.0 恢复了登录菜单里的「微软账号」入口；`microsoftLogin` 认证实现当年从未被删，
     所以恢复成本很低

2. **彻底移除 ZalithLauncher2 更新链**
   - 移除了 ZL2 更新检查、更新提示、更新弹窗、更新 URL、对应 UI 与状态
   - 移除了上游版本信息文件（GitHub Contents）解析与 Base64 解码
   - 移除了网盘分发链路
   - ZyNova 只维护自己的更新体系：使用本项目自己的 GitHub Releases
   - 安装包按设备实际支持的 ABI 自动挑选（arm64-v8a / armeabi-v7a / x86_64 / x86 / universal）

3. **统一资源管理核心（Resource Management Core）**
   - 统一资源模型：`Resource`、`ResourceVersion`、`ResourceFile`、`ResourceDependency`、`ResourceType`
   - 统一流程：**搜索 → 资源详情 → 版本匹配 → 文件选择 → 下载 → 校验 → 安装**
   - 入口：`ResourceManager`

4. **资源来源 Provider**
   - `ResourceProvider` 接口 + `ResourceProviders` 注册表
   - Modrinth、CurseForge 作为独立来源实现，与 UI 解耦
   - 未加入 BBSMC

5. **统一下载管理器**
   - `ResourceDownloadManager`：队列、并发、进度、断点续传、重试、取消、校验（sha1）、临时文件清理、安装触发

6. **极简资源安装**
   - 从「版本设置 → Mods / 资源包 / 光影 / 存档」进入资源页面时携带实例上下文
   - 点击下载直接安装，不再重复要求选择 Minecraft 版本、实例、安装位置
   - 资源列表显示「已安装」状态
   - 资源中心（主界面入口）只负责浏览与管理，**不再提供一键安装入口**

7. **卡片式主页**
   - 新增卡片主页：最近版本 / 本地世界 / 已保存服务器，点击即启动 / 进入 / 加入
     （26.2.1 起改为**以版本为模块**，模块内直接展示该版本的世界与服务器）
   - 设置中可选：默认主页 / 卡片主页 / 自定义主页
   - `HomeDataProvider` 作为主页统一数据访问接口，按需加载

8. **玻璃效果（Glass UI）两档**（26.2.2 起）
   - `GlassLevel`：关闭 / 启用动态玻璃，**默认关闭**
   - 关闭档不叠加任何玻璃高光层；启用档在毛玻璃之上叠加缓慢流动的高光与折射光晕
   - 历史上曾有「标准 / 增强 / ⚠️极致」，26.2.2 因「极致」导致字体模糊而整体简化为两档
   - 标准档为静态高光（零持续动画），增强档才启用流动动画

9. **Minecraft 26.4 Snapshot 1 Vulkan 适配**
   - `VulkanRequirement` 要求档案，把「Minecraft 需要什么」与「怎样检测」分离
   - `VulkanCheckResult`：**可用 / 不可用 / 检测失败**三态 + 6 种具体原因
   - 采集 GPU、设备型号、驱动路径，支持主动重新检测
   - 检测依据是设备**实际枚举出的能力**，不是设备声明的支持情况
   - 检测失败不会写入缓存，避免以后不再重新检测

10. **按需加载与性能策略**
    - 启动时只加载账号与路径，不扫描 Mod / 世界 / 服务器
    - 各资源页面在进入时才扫描
    - 主页扫描限量（最多解析 10 个存档目录）
    - 更新检查 1 小时限频

11. **关于页面改造**
    - 开发者署名 zzy，补 GitHub 与 Discord 入口
    - 修复署名错误（原「ZalithLauncher2 作者」卡片被错误显示为 ZyNova 的作者）
    - ZalithLauncher2 作者卡片下移至致谢区，保留赞助入口

### 后续待办 ⬜

#### 27.10.2 计划（统一跟踪：Issue #42）✅ 已随 27.10.2 测试版完成

> 议题：<https://github.com/zzy89216-gif/ZyNova/issues/42>
> 1~4、6 已全部落地（详见 27.10.2 小节）；第 5 项「陶瓦流程移植」只做了安全子集：
> 房间码归一化、节点缓存 TTL、失败引导已完成，**手动端口 + Socket 探测未做**——
> Android 端由原生扫描局域网端口，没有手填端口的落点。
> **PCL-FE 的参考实现已归档到 `docs/reference/pcl-fe/`**，后续要补时直接读那份文档。

#### 28.0.0 待真机验证（发布后第一件事）

> 28.0.0 的代码全部通过 CI 编译，但行为需要真机确认。以下 6 条是**已知需要复验**的点：

- [ ] 首页空状态：「下载一个实例」按钮 → 直接进 下载 → 游戏
- [ ] 胶囊返回：设置 / 下载 / 多人 / AI / 个性化 之间来回切，返回只回上一级，不跳到别的标签
- [ ] 个性化 → 更多设置 → 返回：回到个性化页（不是主界面）
- [ ] AI 对话：「运行命令」行距均匀，点开能看到原始输出
- [ ] 调色盘入口：图标是调色盘，进页面后图标高亮
- [ ] 樱花穿透：新建隧道自动带出节点，保存时校验有提示；电池优化卡片不再错位

#### 27.10.2 遗留（议题 #42 已关闭，遗留项记在这里）

> 27.10.2 已发测试版（tag `v27.10.2` → `57bf828`）。议题 #42 关闭时把剩余工作转到下面这张表，
> 新会话可以直接照单验收。

**A. 真机验证清单（优先级最高）**

- [ ] 玻璃：深色 / 浅色主题下卡片、按钮、对话框观感；滚动拖动是否跟手；文字是否发虚
- [ ] 个性化页：改圆角 / 玻璃强度 / 模糊是否实时生效；「更多设置」跳转是否正确
- [ ] 返回键：首页 → 设置 / 下载 / 多人 / 个性化 → 顶部返回，逐级回退不闪不卡
- [ ] 樱花内网穿透：贴密钥 → 登录 → 建隧道 → 启动 → 复制地址（完整链路）
- [ ] AI 对话：工具行只显示「运行命令 · 概括」，点开能看到原始输出
- [ ] 陶瓦：建房 / 加房；房间码带空格或全角时是否自动整理

**B. 待核实 / 可选补完**

1. **CurseForge 侧 Quilted / Legacy Fabric API 的项目 ID 未核实**：当前只锁 Modrinth，
   核实后补 `ModIdentity.ProtectedApi.curseForgeId`（枚举注释里已标明「待核实」）。
2. **陶瓦「手动填游戏端口 + Socket 探测」不做**：Android 端由原生扫描局域网端口，
   手填端口没有落点；参考实现仍在 `docs/reference/pcl-fe/`，真要补时以那份文档为准。
3. 樱花穿透目前只做「访问密钥登录 + 隧道 CRUD + 启停」，**未做**子域名绑定 / 流量统计 / 签到，
   需要的话按 `https://api.natfrp.com/docs/openapi.yaml` 扩 `frp/FrpApi.kt`。

#### 其他历史待办

1. **Boat 后端双端**：用户曾想接入 Boat 后端（像老版 FCL 一样），目前未开始。
2. ~~**AI 助手**~~ ✅ **已完成（27.1.0 – 27.8.0）**：
   已实现**全局 AI Agent**——Provider（DeepSeek / OpenAI，可扩展）、模型从服务商动态获取、
   流式对话、历史对话与侧边栏、**34 个**可真正执行操作的工具。
   27.8.0 起 Agent 能装**游戏本体 / 整合包 / 资源**、改实例配置（`install_game` / `install_modpack` /
   `install_resource` / `set_instance_config` / `set_game_option`），默认权限模式为「完全控制」，
   下载与安装统一进顶部任务面板（静默、可取消）。
   比当初设想的「接入 OpenAI 接口 + 自动加模组写配置」范围大得多。后续可继续扩充工具集。
3. **自定义主页数据接口**：`HomeDataProvider` 已可作为统一数据入口，可继续开放给自定义主页。
4. **键位优化、渲染优化**：用户提过，未深入做。
5. **继续收敛 ZL2 遗留逻辑**：资源系统已统一，其他模块仍可能残留上游耦合。
5.1 ~~**Ironized Zink 的 OpenGL 版本不可在界面调整**~~ ✅ **已解决（27.1.2）**：
   已恢复**仅** OpenGL 版本这一个下拉（4.6 / 4.5 / 4.3 / 3.3），其余 12 个开关保持删除。
   > ⚠️ **27.7.1 起已改变**：12 个开关以「高级参数」折叠区的形式放回
   > （渲染器页与「高级设置 → 渲染器详细参数」两处都能改），键名与预设写入链路未变。
   实现见 27.1.2 章节；上游预设取值未被改动。
   > ⚠️ **27.9.0 起 Ironized Zink 已整体移除**，本条仅作为历史记录保留。
5.2 **视觉体验升级（议题 #15）只落地了第一部分** ⬜：
   27.2.0 已做：真实页面转场、减少动态效果、强效动态玻璃 + 光敏性警告、
   卡片按压反馈、启动页淡入。**尚未做**：启动流程重新设计、整体视觉语言（圆角 / 间距 /
   字体层级 / 状态色）统一、per-page 差异化转场（Navigation3 的
   `entry(metadata = ...)` 支持）、把剩余约 25 处未走 `getAnimateTween()` 的动画
   收敛到统一动效入口、读取系统级「移除动画」设置。
5.3 ~~**图形 API 需要用户手动选择**~~ ✅ **已解决（27.2.0）**：
   手动选择 UI 已移除，改为按**版本发布时间**自动判定（见 27.2.0 章节）。
   保留 `GraphicsApi` 枚举与旧配置字段仅为兼容，**不要再把它接回启动逻辑**。
5.4 **`VulkanRequirements.CURRENT` 仍是写死的单例** ⬜：
   `utils/device/VulkanRequirement.kt` 只有一份 `MC_26_4_SNAPSHOT_1` 要求档案。
   27.2.0 **没有**改它的行为、也没有改 Vulkan 检测页的文案，
   只是把「图形 API 自动判定用 26.2-snapshot-1 作为 Vulkan 后端起点」这件事写清楚
   （详见 27.2.0 章节）。要支持多档要求时应改成 `List<VulkanRequirement>` +
   按发布时间选择，注意别碰 `VulkanCapabilities` 的构造参数（native 反射依赖）。
5.5 **上游 SDL dlsym 层代理尚未移植** ⬜（27.4.0 记录，优先级较高）：
   上游 `76a09431` 除窗口引用计数外，还给 `sdl_hook.c` 加了约 200 行的
   **dlsym 层代理** —— LWJGL 的 `org.lwjgl.sdl` 绑定经 `dlopen` + `dlsym` 解析 SDL 函数指针后
   直接调用，bytehook 的 `hook_all`（GOT 导入补丁）拦截不到，主窗口复用 / 销毁跟踪
   对这类调用方不生效。27.4.0 **只移植了引用计数部分**，没有移植代理层，原因：
   - 它依赖上游后来新增的 `sdlBridgeSetPrimaryWindow()`，本仓库没有该函数；
   - 本机（arm64 容器）无法编译 native，硬套有打挂 CI 的风险。
   要跟进时请先在**能编译 native 的环境**里验证；`customDlsym` 的挂点
   （`sdl_dlopen_hook.c`）本仓库**已经存在**，所以工程上是可行的。
5.6 ~~**MobileGlues 未发布的 multidraw 修复无法跟进**~~ ✅ **已解决（27.9.0）**：
   已随 MobileGlues 2.0.1-dev 二进制跟进（上游 ZalithLauncher2 2.8.1 内置版本，
   对应 MobileGlues 提交 `97558a69`，包含 `0f1e10b5` 的 multidraw grow-only 修复）；
   同时把 `multidrawOrder` 与 5 个按函数覆盖键接入了设置页。
6. ~~**配置 `CURSEFORGE_API_KEY`**~~ ✅ **已解决（27.5.0）**：
   - 仓库 Actions Secrets 里**已配置** `CURSEFORGE_API_KEY`，
     打包出的 APK 会把它编进 `BuildKeys.CURSEFORGE_API`，官方接口不再固定 403
   - 没有 Key 时**仍然**走 MCIM 镜像兜底（`mod.mcimirror.top`，不需要 Key）；
     有 Key 时官方优先、镜像兜底
   - ⚠️ **密钥值只存在于 GitHub Secrets**。
     **绝对不要写进本文件、CHANGELOG、README、Issue、Release 说明或任何提交**
   - 另需知道：CurseForge API Key 会被**打进 APK**（上游设计如此，客户端必须自带），
     但这**不是**可以在文档里公开它的理由
7. ~~**议题 #20 图标替换**~~ ✅ **已完成（27.5.1）**：
   - 已获授权并全量替换，覆盖桌面 / 圆形 / 自适应三层 / Play Store /
     关于页 Logo / 启动页 / 通知小图标
   - 详见 27.5.1 章节；后续更新遵循同一份入口清单
8. **议题 #29 MobileGlues 火焰异常** ⬜（需要用户日志）：
   - 27.9.0 已升级到 2.0.1-dev（含 multidraw 修复）；如果问题仍在，仍以日志为准
   - 截图里的紫黑棋盘格是 missingno（缺失贴图），**必须**先拿到
     `<外部私有目录>/mobileglues/latest.log` 才能定位（含 GPU、驱动、MG 全部 Setting）
   - 已提供 `设置 → 渲染器 → MobileGlues → ANGLE 渲染后端` 开关作为规避手段
9. **MobileGlues ANGLE 的默认值需要真机数据** ⬜：
   27.5.0 默认关闭 ANGLE（避开严格 ES 的深度纹理缺陷）。
   若后续发现某些设备（如 Adreno 730/740）关掉 ANGLE 反而更差，
   再考虑改成「按 GPU 自动」而不是直接改全局默认。

---

## 三、代码位置

| 位置 | 说明 |
|---|---|
| GitHub `main` | 唯一权威源码，所有改动以仓库为准 |
| 本地工作副本（ext4） | 因 sdcard 是 noexec/fuse 分区，git 与编译必须放在 ext4 分区执行 |

⚠️ **重要**：若在 `/sdcard`（fuse 分区）上执行 `git add` 或编译，会出现 SIGSEGV 崩溃。
**所有 git 操作与编译请在 ext4 分区的工作副本中进行。**

> 📌 本地副本只是临时工作区，权威源码只有 GitHub。
> 继续开发时把仓库 `git clone` 到 ext4 分区的任意工作目录即可，收尾时再删掉。
> **文档里不要记录某台机器上的具体绝对路径**，避免把个人环境信息带进仓库。

---

## 四、关键文件清单

### 新增文件

| 文件 | 作用 |
|---|---|
| `game/version/mod/ModIdentity.kt` | 模组稳定身份：Fabric API 识别与删除保护、跨来源项目键归一（27.5.0，议题 #22） |
| `setting/LauncherTitle.kt` | 标题栏显示名：留空回退到默认 `launcher_name`（27.4.0，议题 #18） |
| `game/renderer/AutoRenderer.kt` | 「自动」渲染器**选项** + 偏好顺序（`MobileGlues → Ironized Zink → GL4ES`）（27.4.0） |
| `game/renderer/mobileglues/MobileGluesGlVersion.kt` | MobileGlues 的 OpenGL 版本枚举 + `MOBILE_GLUES_UNIQUE_IDENTIFIER`（27.4.0） |
| `game/renderer/mobileglues/MobileGluesConfig.kt` | 读写 MobileGlues 的 `config.json`（`customGLVersion`）与 `MG_DIR_PATH`（27.4.0） |
| `ui/screens/content/settings/MobileGluesConfigCards.kt` | 选中 MobileGlues 后展开的 OpenGL 版本下拉（27.4.0） |
| `ui/theme/Shapes.kt` | 形状体系：`modernShapes()` 按「卡片圆角」设置生成（27.10.2 起可调）/ `ClassicShapes`（27.3.0） |
| `setting/enums/UiGeneration.kt` | 界面世代枚举：新版 / 旧版，可随时双向切换（27.3.0） |
| `game/version/installed/AutoGraphicsApi.kt` | 图形 API 全自动策略：按**版本发布时间**判定是否需要图形后端选项 + 只读本地取值（27.2.0） |
| `ai/audit/AIAuditLog.kt` | Agent 写操作审计日志（27.1.2） |
| `ai/AIModelRepository.kt` | 模型列表统一入口（27.1.1 抽出，消除两处重复） |
| `ai/AIStringRes.kt` | 无 Context 处取本地化字符串（27.1.1） |
| `ai/conversation/AIConversation.kt` | 对话模型 + 侧边栏摘要模型（27.1.1） |
| `ai/conversation/AIConversationStore.kt` | 对话持久化（一段对话一个 JSON + 索引）（27.1.1） |
| `ai/AISettings.kt` | AI 独立配置（Provider / Key / Model / BaseUrl / 权限模式） |
| `ai/AIPermissionMode.kt` | 完全控制 / 操作确认 |
| `ai/model/AIMessage.kt` | 与 Provider 无关的统一消息模型 |
| `ai/model/AIModelInfo.kt` | 动态获取到的模型信息 |
| `ai/provider/AIProvider.kt` | Provider 接口 + 统一流式事件 |
| `ai/provider/AIHttp.kt` | AI 专用 OkHttp + SSE 解析 |
| `ai/provider/OpenAIProvider.kt` | OpenAI Chat Completions 实现 |
| `ai/provider/AnthropicProvider.kt` | Anthropic Messages API 实现 |
| `ai/provider/AIProviders.kt` | Provider 注册表 |
| `ai/agent/AITool.kt` | 工具接口 / 风险等级 / 执行上下文 |
| `ai/agent/AIToolRegistry.kt` | 工具注册表 |
| `ai/agent/AIToolSchema.kt` | JSON Schema 辅助 |
| `ai/agent/AIAgent.kt` | Agent 主循环 + 权限裁决 |
| `ai/agent/tools/*.kt` | 34 个内置工具（实例 / 内容 / 文件 / 日志 / 设置 / 启动 / 搜索安装 / 收藏 / 游戏安装 / 整合包 / 实例配置） |
| `ai/ui/AIChatScreen.kt` | AI 聊天界面（同时就是 Agent 界面） |
| `ai/ui/AIConfigScreen.kt` | AI 配置内容体（27.7.1 起由设置中心承载，函数名为 `AIConfigContent`） |
| `viewmodel/AIChatViewModel.kt` | 驱动 Agent 循环 + 注入启动/确认回调 |
| `res/drawable/ic_ai_filled.xml` | AI 入口图标 |
| `res/drawable/ic_send.xml` | 发送图标 |
| `res/drawable/ic_stop.xml` | 停止图标 |
| `game/download/resources/Resource.kt` | 统一资源模型 + 平台模型适配 |
| `game/download/resources/ResourceProvider.kt` | Provider 接口、Modrinth/CurseForge 实现、注册表 |
| `game/download/resources/ResourceDownloadManager.kt` | 统一下载管理器 |
| `game/download/resources/ResourceInstallManager.kt` | 统一安装与安装状态判定 |
| `game/download/resources/ResourceManager.kt` | 资源管理核心统一流程入口 |
| `game/home/HomeDataProvider.kt` | 主页统一数据访问接口 |
| `ui/screens/main/card_home/CardHomePage.kt` | 卡片式主页 |
| `upgrade/ZyNovaRelease.kt` | ZyNova 自有更新体系数据模型 + ABI 自动挑选 |
| `utils/device/VulkanRequirement.kt` | Minecraft 的 Vulkan 要求档案 |
| `utils/device/VulkanCheckResult.kt` | Vulkan 三态检测结果模型 |
| `ui/screens/content/PersonalizationScreen.kt` | 个性化页：壁纸入口 / 不透明度 / 模糊 / 圆角 / 玻璃强度（27.10.2，议题 #42） |
| `ui/components/CodexGlass.kt` | Codex 单色玻璃：`Modifier.codexGlass(shape, strength, borderWidth)`，不读任何玻璃开关（27.10.1） |
| `ui/screens/main/LauncherTopBar.kt` | 顶部单行栏：独立返回 / 主页按钮 + 居中玻璃胶囊 + 任务圆环（27.10.1） |
| `ui/components/markdown/ZyMarkdown.kt` | 自研 Markdown 渲染：标题 / 列表 / 引用 / 代码 / 表格 / 行内样式（27.10.1） |
| `terracotta/RoomCode.kt` | 陶瓦房间码：34 进制 16 位归一化 + `mod 7` 双端序校验（27.10.2，议题 #42） |
| `frp/FrpApi.kt` | 樱花内网穿透 OpenAPI v4 客户端（27.10.1；27.10.2 修复 `user/info` 解析） |
| `frp/FrpModels.kt` | 樱花数据模型（`FrpUser` 对 `realname`/`group`/`sign` 采用 `JsonElement` 宽松解析） |
| `frp/FrpSecret.kt` | 访问密钥的 Android Keystore（AES-GCM）加密存储 |
| `frp/FrpManager.kt` / `frp/FrpService.kt` | 穿透状态机 / 前台服务保活 |
| `ui/screens/content/FrpScreen.kt` | 樱花内网穿透页面：登录 / 隧道 CRUD / 启停 / 地址复制 / 端口检查 |

### 主要修改文件

| 文件 | 改动 |
|---|---|
| `ui/screens/content/elements/AccountElements.kt` | 移除微软登录入口 UI 与状态（**26.4.0 已还原**） |
| `ui/screens/content/AccountManageScreen.kt` | 移除首登录菜单的微软分支与入口逻辑（**26.4.0 已还原**） |
| `viewmodel/AccountManageViewModel.kt` | 移除添加账号相关 intent，保留会期续期（**26.4.0 已还原**） |
| `game/account/AccountUtils.kt` | `microsoftLogin` 移除已删除的状态参数（**26.4.0 补回 `isMicrosoftLogging`**） |
| `viewmodel/LauncherUpgradeViewModel.kt` | 更新体系改为 ZyNova GitHub Releases |
| `ui/upgrade/LauncherUpgradeDialog.kt` | 更新弹窗重写，自动匹配架构 |
| `path/UrlManager.kt` | 移除 ZL2 更新 URL，新增 ZyNova Releases / Discord |
| `setting/AllSettings.kt` | 新增 `glassLevel`、`lastIgnoredVersionName`；旧项保留兼容 |
| `setting/SettingsInitializer.kt` | 旧的液态玻璃开关一次性迁移 |
| `setting/enums/HomePageType.kt` | 新增 `Cards` |
| `viewmodel/HomePageViewModel.kt` | 新增 `HomePageState.Cards` |
| `ui/screens/content/LauncherScreen.kt` | 渲染卡片主页 + 事件接线 |
| `ui/screens/main/MainScreen.kt` | 卡片主页事件接线 |
| `ui/screens/content/elements/LauncherElements.kt` | 玻璃效果按档位应用（静态/动态绘制分离） |
| `ui/screens/content/settings/LauncherSettingsScreen.kt` | 玻璃效果改为两档单选（26.2.2 移除极致档的性能警告弹窗） |
| `ui/screens/content/settings/AboutInfoScreen.kt` | 署名 / GitHub / Discord / 上游作者下移 |
| `ui/screens/content/settings/RendererSettingsScreen.kt` | 移除基于设备声明的 Vulkan 判断 |
| `utils/device/VulkanCapabilities.kt` | 检测结果改为三态，按档案判定 |
| `viewmodel/VulkanCheckerViewModel.kt` | 检测失败不缓存 |
| `ui/vulkan_checker/VulkanChecker.kt` | 三态展示 + 重新检测 |
| `ui/vulkan_checker/VCOperation.kt` | 携带三态结果与版本 |
| `game/download/assets/_Download.QuickInstall.kt` | 改为调用统一资源核心 |
| `ui/screens/content/download/Download*Screen.kt` | 安装上下文传递 |
| `ui/screens/content/download/assets/**` | 快捷安装入口按上下文显隐 + 已安装状态 |
| `ui/screens/BackStackNavKey.kt` | 新增资源安装上下文 |
| `modules/ZalithLauncher/gradle.properties` | 版本 26.1.0，主页链接指向 ZyNova |

### 26.2.x 涉及文件

| 文件 | 改动 |
|---|---|
| `viewmodel/ScreenBackStackViewModel.kt` | 新增 `resourceInstallTarget`，持有资源安装上下文 |
| `ui/screens/BackStackNavKey.kt` | 移除失效的 `@Transient installTargetVersion` 字段 |
| `ui/screens/content/DownloadScreen.kt` | `navigateToDownload` 写入上下文；4 个入口透传给页面 |
| `ui/screens/content/download/Download*Screen.kt` | 新增 `installTargetVersion` 参数；透传给搜索页 |
| `ui/screens/content/download/assets/search/Search*.kt` | 支持初始安装上下文；按实例 MC 版本初始化过滤条件 |
| `ui/screens/main/card_home/CardHomePage.kt` | 极致档下的卡片吸附与动态阴影 |
| `setting/enums/GlassLevel.kt` | 新增 `Extreme` 档位 |
| `ui/screens/content/settings/LauncherSettingsScreen.kt` | 极致档切换前的性能警告弹窗 |
| `game/download/assets/platform/SearchPlatform.kt` | 新增「所有」平台选项（聚合搜索） |
| `game/download/assets/platform/AggregatedSearchResult.kt` | 新增聚合搜索结果（合并多个来源） |
| `ui/screens/content/elements/LauncherElements.kt` | 极致档效果：`extremeGlassEffects()`、动态模糊半径，并使用 `RuntimeShader` 实现多重采样模糊与折射扭曲 |
| `ui/screens/content/download/assets/elements/_Search.Result.kt` | 搜索结果卡片增加快捷安装按钮 |
| `ui/screens/content/download/assets/elements/_Search.Filter.kt` | 平台选择支持「所有」 |
| `game/download/assets/_Download.QuickInstall.kt` | 新增 `quickInstallResource()`（从搜索结果快捷安装） |
| `game/home/HomeDataProvider.kt` | 改为按「版本模块」组织主页数据（`instances()`） |

### 26.2.2 涉及文件

| 文件 | 改动 |
|---|---|
| `setting/enums/GlassLevel.kt` | 由 `Off/Standard/Enhanced/Extreme` 简化为 `Off/On`，新增 `fromLegacyName()` |
| `setting/SettingsInitializer.kt` | 新增 `migrateLegacyGlassLevel()`：直接读原始字符串并把旧档位迁移为 `On` |
| `ui/screens/content/elements/LauncherElements.kt` | 删除 `extremeGlassEffects()` / `EXTREME_GLASS_SHADER` / 动态模糊半径 / 静态高光常量，只保留动态玻璃 |
| `ui/screens/content/settings/LauncherSettingsScreen.kt` | 移除极致档的性能警告弹窗 |
| `ui/screens/main/card_home/CardHomePage.kt` | 卡片吸附与阴影不再与「极致档」绑定，统一为轻量按压反馈 |
| `game/download/resources/ResourceInstallManager.kt` | 新增 `ResourceMatchException`（三态原因）与 `ResourceInstallPlan`；匹配失败改为抛异常；前置依赖解析失败会记录并收集 |
| `game/download/resources/ResourceManager.kt` | `matchVersion` / `installToInstance` 返回非空；安装前记录未解析的必需前置 |
| `game/download/resources/Resource.kt` | `supportsLoader` 归一化比较；`supportsGameVersion` 忽略空白与大小写；新增 `ResourceType.requiresLoader`、`normalizeLoaderName()` |
| `ui/screens/content/download/assets/search/SearchAssetsScreen.kt` | 新增 `buildFilter()`：单一来源与聚合搜索都按来源重新解析加载器；新增 `updatePlatform()` / `updateModloader()` / `currentModloader` |
| `game/download/assets/_Download.QuickInstall.kt` | 移除裸 `IllegalStateException`，改为本地化的 `toInstallMessage()`；成功后提示已安装的资源名 |
| `path/UrlManager.kt` | Discord 链接换成永久邀请，并补充维护说明 |

### 26.2.3 涉及文件

| 文件 | 改动 |
|---|---|
| `ui/screens/content/download/assets/search/SearchAssetsScreen.kt` | VM 新增 `enableModLoader` 参数（非模组类型不再附加加载器过滤）；新增 `supportedPlatforms` / `effectivePlatforms` / `categoryFilterAvailable`；「所有平台」只查询支持该类型的来源 |
| `game/download/assets/platform/AggregatedSearchResult.kt` | `totalPage` 由 `min` 改为 `max` 且至少为 1 |
| `game/download/assets/platform/modrinth/ModrinthAPI.kt` | `platformClasses.modrinth!!` 改为明确的 `UnsupportedClassesException` |
| `game/download/assets/platform/_PlatformSearch.kt` | 无 CurseForge API Key 时也启用 MCIM 镜像源（否则官方接口必然 403） |
| `game/download/resources/ResourceInstallManager.kt` | 存档解压后兜底清理残留的 `.zip` |
| `modules/ZalithLauncher/build.gradle.kts` | `getKeyFromLocal` 把空字符串环境变量视为未配置，可回退到本地文件 / gradle 属性 |

### 26.2.4 涉及文件

| 文件 | 改动 |
|---|---|
| `ui/screens/main/card_home/CardHomePage.kt` | 卡片颜色 `cardColor(false)` → `cardColor()`（跟随「背景元素不透明度」）；新增 `scale` 参数链路（`InstanceModule` / `HomeGroup` / `HomeEntryChip`），按卡片大小缩放内边距、间距、字号与条目宽度 |
| `setting/AllSettings.kt` | 新增 `homeCardSize = intSetting("homeCardSize", 100, 70..140)` |
| `ui/screens/content/settings/LauncherSettingsScreen.kt` | 主页设置区新增「卡片大小」滑条，仅在主页类型为「卡片主页」时显示 |
| `res/values/strings.xml`、`res/values-zh-rCN/strings.xml` | 新增 `settings_launcher_home_card_size_title` / `_summary` |

### 26.2.5 涉及文件

| 文件 | 改动 |
|---|---|
| `ui/components/Reorder.kt` | **新增**：拖动排序基础设施（`ReorderState` / `rememberReorderState` / `Modifier.reorderItem`），基于「项屏幕范围 + 指针位置」，不依赖 LazyColumn |
| `game/home/HomeLayoutStore.kt` | **新增**：拖动后的顺序持久化（MMKV，按标识符保存） |
| `ui/screens/main/card_home/CardHomePage.kt` | 卡片重建为单层背景（去阴影 / 去缩放图层，点击用默认按压动画）；版本卡片与卡片内世界 / 服务器接入拖动排序 |
| `ui/screens/content/LauncherScreen.kt` | 右侧菜单由 `ConstraintLayout` 改为可拖动的 `Column`（`Arrangement.SpaceBetween` 保持原观感），三块各自接入拖动排序；版本下拉菜单的锚点逻辑保持不变 |
| `modules/ZalithLauncher/gradle.properties` | 版本号 26.2.5 |

### 26.4.0 涉及文件

| 文件 | 改动 |
|---|---|
| `ui/screens/content/elements/AccountElements.kt` | **还原**：`MicrosoftLoginOperation` 状态机、`MicrosoftLoginTipDialog()`、`LoginMenuDialog` 的 `onMicrosoftLogin` 与「微软登录」项 |
| `ui/screens/content/AccountManageScreen.kt` | **还原**：`MicrosoftLoginOperation(...)` 渲染、私有 `MicrosoftLoginOperation` 组合函数、`onMicrosoftLogin` 接线 |
| `viewmodel/AccountManageViewModel.kt` | **还原**：`UpdateMicrosoftLoginOp`、`_microsoftLoginOp`、`LoginUiState.microsoftOp`、`PerformMicrosoftLogin`、共用私有 `startMicrosoftLogin()` |
| `game/account/AccountUtils.kt` | **还原**：`isMicrosoftLogging()` |
| `ui/screens/content/download/assets/search/SearchAssetsScreen.kt` | Issue #6：`allCategories` 始终取参照来源列表；`buildFilter()` 的类别条件只下发给参照来源；新增 `categorySourceName` 实参 |
| `ui/screens/content/download/assets/elements/_Search.Filter.kt` | Issue #6：新增可选参数 `categorySourceName`，标题按来源标注 |
| `ui/screens/content/download/assets/elements/_Search.Result.kt` | Issue #6：`ResultList` → `ResultProjectLayout` 补上漏传的 `classes = classes` |
| `ui/screens/content/settings/IronizedZinkConfigCards.kt` | Issue #7：删除 13 个单独参数控件，面板只剩预设卡（`CardPosition.Single`） |
| `res/values/strings.xml`、`res/values-zh-rCN/strings.xml` | 补回 11 条微软提示文案；新增 `download_assets_filter_category_with_source`；改写 3 条 Ironized Zink 文案 |
| `modules/ZalithLauncher/gradle.properties` | 配置 `oauth_client_id`；版本号 26.4.0（`launcher_version_code=260400`） |

### 26.3.0 涉及文件

| 文件 | 改动 |
|---|---|
| `game/renderer/ironizedzink/IronizedZinkConfig.kt` | **新增**：Ironized Zink 配置模型（13 个参数 + 4 个官方预设 + `buildIronizedZinkEnv()`），移植自上游 `Presets.kt`，GPL-3.0 |
| `game/renderer/ironizedzink/IronizedZinkSettings.kt` | **新增**：从 `AllSettings` 读取参数、把预设整组写回 |
| `game/renderer/renderers/IronizedZinkRenderer.kt` | **新增**：Ironized Zink 内置渲染器 |
| `game/renderer/renderers/MobileGluesRenderer.kt` | **新增**：MobileGlues 内置渲染器 |
| `ui/screens/content/settings/IronizedZinkConfigCards.kt` | **新增**：选中 Ironized Zink 后展开的配置面板（**26.4.0 起只剩 4 个预设卡**） |
| `game/renderer/renderers/GL4ESRenderer.kt` | 仅补注释（保持默认配置不变） |
| `game/renderer/Renderers.kt` | 注册表改为只注册三个内置渲染器 |
| `game/launch/GameLauncher.kt` | `setRendererEnv()` 的通用兜底块排除 IRONIZED/MOBILEGLUES |
| `setting/AllSettings.kt` | `renderer` 默认值改为 Ironized Zink；新增 14 个 `ironizedZink*` 设置 |
| `ui/screens/content/settings/RendererSettingsScreen.kt` | 选中 Ironized Zink 时在下方插入配置面板 |
| `ui/components/Reorder.kt` | `onBounds()` 仅在拖动中处理位移（修复滚动时卡片异常移动） |
| `library/_Libraries.kt` | 移除 NG-GL4ES，Mesa 改完整许可集，新增 Ironized Zink / MobileGlues |
| `modules/ZalithLauncher/build.gradle.kts` | 删除 ABI 拆分与 `-Darch` 资源裁剪，固定通用版本 |
| `.github/workflows/build.yml` | 去掉 ABI 矩阵，只构建通用包；注入 `GITHUB_TOKEN` |
| `.github/workflows/build_apk.yml` | 改为通用版本；注入 `GITHUB_TOKEN` |
| `.github/workflows/release_ci.yml` | 传递 `GH_TOKEN`；按通用包整理产物 |
| `THIRD_PARTY_NOTICES.md` | **新增**：逐组件许可证与版权声明 |
| `assets/licenses/` | **新增**：`THIRD_PARTY_NOTICES.md`、`ironized-zink-CREDITS.md` |
| `res/raw/` | **新增**：`ironized_zink_license.txt`、`mobileglues_license.txt`、`mesa_licenses.txt` |
| `jniLibs/*/libmobileglues.so` | **新增**：MobileGlues 2.0.0 官方 release 的未经修改二进制（4 ABI） |

### 26.2.6 涉及文件

| 文件 | 改动 |
|---|---|
| `setting/enums/ActionMenuSide.kt` | **新增**（搬自上游）：操作菜单停泊侧枚举 |
| `ui/screens/content/home/ActionMenuDrag.kt` | **新增**（搬自上游）：操作菜单长按拖动换边的状态与修饰符（动画规格改为显式 spring/tween） |
| `setting/AllSettings.kt` | 新增 `launcherActionMenuSide` |
| `ui/screens/content/LauncherScreen.kt` | 内容区与操作菜单改用 `BoxWithConstraints` 布局（停泊槽 + 绝对定位的操作菜单 + 让位位移）；右侧菜单恢复 `ConstraintLayout` 并加拖拽锚点 / 版本行排除区；移除内部三块排序 |
| `ui/screens/main/card_home/CardHomePage.kt` | 位移修饰符移到最外层（与背景一起移动） |
| `ui/components/Reorder.kt` | 让位动画自愈：无新位移时归零、拖动结束归零 |

### 已删除文件

| 文件 | 原因 |
|---|---|
| `upgrade/GithubContentApi.kt` | ZL2 更新链（GitHub Contents 解析） |
| `upgrade/RemoteData.kt` | ZL2 版本信息格式 |
| `upgrade/_RemoteData.LangTag.kt` | ZL2 多语言更新日志 / 网盘匹配 |
| `ui/upgrade/UpgradeFilesDialog.kt` | ZL2 多文件安装包选择对话框 |
| `utils/device/DeviceUtils.kt` | 基于设备声明的 Vulkan 判断（无使用者） |
| `game/renderer/renderers/NGGL4ESRenderer.kt` | 26.3.0 渲染器裁剪（Krypton Wrapper） |
| `game/renderer/renderers/KopperZinkRenderer.kt` | 26.3.0 渲染器裁剪（被 Ironized Zink 取代，UUID 复用） |
| `game/renderer/renderers/VirGLRenderer.kt` | 26.3.0 渲染器裁剪 |
| `game/renderer/renderers/FreedrenoRenderer.kt` | 26.3.0 渲染器裁剪 |
| `game/renderer/renderers/PanfrostRenderer.kt` | 26.3.0 渲染器裁剪 |
| `libs/NG-GL4ES-release.aar` | 仅 NG-GL4ES 使用，随渲染器一起移除 |
| `jniLibs/{arm64-v8a,armeabi-v7a,x86_64}/libOSMesa_8.so` | 仅被 Freedreno 渲染器使用（`x86` 本来就没有） |
| `jniLibs/{arm64-v8a,armeabi-v7a,x86_64}/libOSMesa_2121.so` | 仅被 VirGL 渲染器使用 |
| `jniLibs/{arm64-v8a,armeabi-v7a,x86_64}/libOSMesa_2300d.so` | 仅被 Panfrost 渲染器使用 |
| `jniLibs/{arm64-v8a,armeabi-v7a,x86_64}/libvirgl_test_server.so` | 仅被 VirGL 渲染器使用 |
| `jniLibs/{armeabi-v7a,x86_64}/libvirglrenderer_1.so` | 仅被 VirGL 渲染器使用 |
| `res/raw/ng_gl4es_license.txt` | 对应组件已不再分发 |
| `res/raw/mesa_license.txt` | 由 `mesa_licenses.txt`（Mesa 完整许可集）取代 |
| `ui/components/DownloadTasksIndicator.kt` | 27.8.0 移除大进度卡片后已无调用方 |

> ⚠️ **注意**：`jniLibs/*/libvulkan_freedreno.so`（Turnip）**不是** Freedreno 渲染器专属，
> 它是「Vulkan 驱动器」的默认内置驱动（`driver_helper.c` 里作为兜底），**必须保留**。
> 同理 `libEGL_mesa.so` / `libglxshim.so` / `libglapi.so` / `libzink_dri.so` / `libcutils.so`
> 该 AAR 已于 27.9.0 随 Ironized Zink 一起删除；历史记录仅用于说明当时的来源。

---

## 五、旧配置兼容（重要）

改动涉及用户配置时，必须保证**旧用户升级后仍能正常启动**。目前累计的处理方式：

| 旧配置 | 处理方式 |
|---|---|
| 数据库中已有的微软账号 | **保留** `AccountType.MICROSOFT` 与 `microsoftLogin`；26.1.0 只移除了「添加账号」入口，**26.4.0 已把该入口还原** |
| `liquidGlass`（布尔开关） | 保留定义，并在 `loadAllSettings` 中一次性迁移为 `glassLevel = On` |
| `glassLevel` 旧档位名（`Standard` / `Enhanced` / `Extreme` / **`Intense`**） | 26.2.2 起枚举只剩 `Off` / `On`；`loadAllSettings` 里的 `migrateLegacyGlassLevel()` **直接读原始字符串**并迁移为 `On`（**不能**先经过 `AllSettings.glassLevel` 读取，那样只会拿到默认值，用户原本的选择会丢失）。**27.3.0 移除了 `Intense` 档，并把 `"Intense"` 加进了 `GlassLevel.LEGACY_ENABLED_NAMES`**：用强效档的老用户会回退到「启用动态玻璃」，而不是被静默关掉 |
| `launcherPhotosensitivityWarning` | 27.3.0 移除光敏性警告后，**定义保留但不再读写**（默认值改为 `false`），与 `liquidGlass` 同属「旧配置兼容项」，**不要删** |
| `uiGeneration`（界面世代） | 27.3.0 新增，默认 `Modern`。老用户没有这个键 → 取默认值，升级后直接看到新版界面；想回旧版在设置里切一下即可，**两个方向都能切** |
| 离线 / 第三方认证入口 | **27.4.0 起重新默认开启**（`AuthEntryPolicy` 两个开关为 `true`）；27.3.0 曾默认隐藏。**始终只是入口显隐**：已有账号数据、`AccountType` 取值与底层实现全部保留，升级不会清理任何旧账号 |
| `renderer`（全局渲染器）的默认值 | 27.4.0 起默认 **`"auto"`**（见 `AutoRenderer`）：启动时按版本兼容性挑一个内置渲染器。⚠️ **只对新用户生效** —— 老用户配置里已有 `renderer` 键，启动器不会改它。`"auto"` 不是真正的渲染器，`Renderers.getRenderers()` 里没有它 |
| `mobileGluesGlVersion` | 27.4.0 新增，默认 `GL_4_0`。存的是 `MobileGluesGlVersion` 的**枚举名**；解析时兼容裸整数与展示名。旧的 `mobileGlues*` 键不存在 → 取默认值，与上游插件的默认行为一致 |
| `launcherTitle`（标题栏名称） | 27.4.0 新增（议题 #18），**默认空字符串**。老用户没有这个键 → 取空 → 显示默认的 `launcher_name`，升级观感不变。⚠️ 默认值刻意不是默认名，这样「留空 / 清空输入框」才能回到默认，而不是留下一个空白的标题栏 |
| `lastIgnoredVersion`（整数） | 保留定义不再写入，新逻辑使用 `lastIgnoredVersionName`（字符串），避免存储类型冲突 |
| `homePageType` | 新增 `Cards` 枚举值，旧值 `Blank / FromLocal / FromURL` 语义不变 |
| `searchModPlatform` 等搜索平台 | 26.2.1 起新增 `SearchPlatform.ALL`，枚举名与旧 `Platform` 保持一致，旧值可直接反序列化 |
| `renderer`（全局渲染器） | 27.9.0 起 Ironized Zink 的 UUID 已失效；存过该 UUID（或更早的 Kopper Zink / NG-GL4ES）时 `Renderers.setCurrentRenderer` 会回退到**列表首个可用渲染器**并打日志，不会卡死 |
| `versionConfig.renderer`（按版本渲染器） | 同上：空字符串 / 已删除 UUID 都会回退到全局默认或列表首个 |
| `ironizedZink*`（14 个新设置） | 26.3.0 新增，默认值 = 上游 **Default** 预设。旧用户没有这些键 → 全部取默认值，行为与「Default 预设」一致；**不需要迁移** |

> **原则**：删除功能时可以不再写入旧配置，但要保留其定义，避免 MMKV 读取类型不匹配导致启动异常。
>
> **迁移枚举值时**：一定要**直接读底层存储的原始字符串**再做映射
> （`launcherMMKV().getString(key, null)`），不要用已经改过的枚举去读——
> 旧名字在新枚举里不存在，读取会静默回退成默认值，用户会以为自己的设置被重置了。

---

## 六、编译环境

### ⚠️ 本机（arm64 手机容器）无法完整编译 APK

- 本地缺少 Android SDK / NDK，且 NDK 的 clang 只有 x86_64 版（Google 不提供 arm64 Linux 版）
- **正确做法是用 GitHub Actions 编译**（云端是 x86_64，可正常编译）

### 本地能做的

- 改代码
- 静态检查（import 解析、字符串引用、残留引用、隐私扫描等）
- `git add` + `git commit` + `git push`

### 构建形态（28.1.1 起）

- **只产出一个 APK**：`universal`（`arm64-v8a` / `armeabi-v7a` / `x86` / `x86_64`）
- 原来的 `arm64` 体积优化 flavor 已删除（功能完全相同，只省一点体积）
- `projectArch` 仍为 `"all"`；需要裁剪 ABI 时再按需加 flavor，别直接改回两包
- Release 构建开启代码混淆：`isMinifyEnabled = true` + `isShrinkResources = true`，
  产物同时提供 `mapping.txt`（混淆映射）用于排查崩溃堆栈
- 本地命令：`./gradlew ZalithLauncher:assembleRelease`

### 本地 git 推送命令（低内存配置 + 不落盘 Token）

```bash
cd <ext4 工作副本>
git config pack.windowMemory 128m
git config pack.deltaCacheSize 64m
git config pack.threads 1
git config core.bigFileThreshold 1m

# 用一次性凭据助手推送：Token 只存在于当前这一条命令的环境变量里，
# 既不会进 .git/config，也不会出现在 remote URL 中
export GITHUB_TOKEN="<TOKEN>"
git -c credential.helper='!f(){ echo username=<用户名>; echo password="$GITHUB_TOKEN"; };f' push origin main
unset GITHUB_TOKEN
```

> - **推荐上面的方式**：它不会把 Token 写进 `.git/config`，收尾无需额外清理。
> - 另一种常见做法是把 Token 拼进 remote URL（`https://<user>:<token>@github.com/...`），
>   虽然**只会留在本地 `.git/config`、不会被提交**，但收尾时必须手动清掉：
>   `git remote set-url origin https://github.com/zzy89216-gif/ZyNova.git`
> - 无论用哪种方式，**Token 都不要写进任何文件或提交**。

---

## 七、GitHub Actions 编译流程

仓库中共有 6 个 workflow（**维护者 2026-12 要求拆分并保留，不要合并成一个**）：

| 文件 | 触发 | 作用 |
|---|---|---|
| `.github/workflows/docs_check.yml` | 改动 `**.md` / `docs/**` / `i18n/**` | 文档检查：中英成对、索引登记、坏链 0、用户文档无内部版本号、i18n 同步（脚本 `.github/scripts/check_docs.py`） |
| `.github/workflows/code_check.yml` | 改动 `modules/**` / gradle / workflows | 编译 + 单测（`./gradlew ZalithLauncher:test`），不打包；改代码几分钟出结果 |
| `.github/workflows/commit_check.yml` | 所有 push / PR | 提交审议：密钥、超大文件、提交信息 / 作者（脚本 `.github/scripts/check_commit.py`） |
| `.github/workflows/build_apk.yml` | push 到 `main` + 手动 `workflow_dispatch` | 通用版本验证编译（push 后最快的编译闸门）；只改文档 / `.github/**` 不触发 |
| `.github/workflows/build.yml` | 手动 / 被 `release_ci.yml` 调用 | 通用版本 Release 构建，上传 APK 与 `mapping.txt` |
| `.github/workflows/release_ci.yml` | Release 发布（`release: published`） | 调用 `build.yml`，打包 mapping 并自动上传全部产物 |

本地等价命令：`python3 .github/scripts/check_docs.py`、`python3 .github/scripts/check_commit.py`。

- 编译命令：`./gradlew ZalithLauncher:assembleRelease`（**不再传 `-Darch`**）
- 产物：`ZyNova-<版本>.apk`（通用）+ `mapping.universal.zip`

### CI 需要的 Secrets

都在 `Settings → Secrets and variables → Actions` 配置，workflow 里通过 `${{ secrets.XXX }}` 读取：

| Secret | 缺失后的影响 |
|---|---|
| `GH_TOKEN` | **GitHub API Token（可选）**。用于 CI 里调用 GitHub API；未配置时 workflow 回退到 Actions 内置 token（`github.token`）。**只允许 Secret / 环境变量注入，绝不写进源码、提交或 APK** |
| `KEY_PASSWORD` / `STORE_PASSWORD` | 签名口令，缺失会回退到 `gradle.properties` 里的上游公开默认值 |
| `OAUTH_CLIENT_ID` | **微软登录的 Client ID 覆盖项（可选）**。`gradle.properties` 里已有默认值，配置同名 Secret 即可覆盖（例如换一个 Azure 应用注册）。**注意这**不是**密钥**：公共客户端的 Client ID 本来就会打进 APK；**绝不要**创建 Client Secret |
| `CURSEFORGE_API_KEY` | **CurseForge 官方接口固定 403**，见第二节「后续待办 6」；26.2.3 起由 MCIM 镜像兜底 |

> ⚠️ 三个注意点：
> 1. **未配置的 Secret 会以空字符串注入环境变量**（不是 null），
>    构建脚本 `getKeyFromLocal` 必须把空字符串当作「未配置」处理，否则本地密钥文件不会生效；
>    `build.yml` 里的 `GITHUB_TOKEN: ${{ secrets.GH_TOKEN || github.token }}` 也依赖这一点
>    （空字符串在 GitHub 表达式里为假值，会回退到内置 token）；
> 2. **密钥值绝不能写进仓库里的任何文件**（包括本文档）；
> 3. 缺失 Secret **不会**让编译失败，只会让对应功能不可用 —— 排查功能问题时先确认这一点。
>
> 📌 **Token 命名约定**：`GH_TOKEN` 是仓库 Secret 名，`GITHUB_TOKEN` 是它在 job 里注入的环境变量名。
> 本地开发同样用 `GITHUB_TOKEN` 环境变量（见第六节推送命令与第十二节发布流程）。
> **不要**把 Token 加到 `buildKeys` / `BuildConfig` —— 那会被打进 APK。

### 查看编译结果（需要 Token）

```bash
TOKEN="<TOKEN>"
REPO="zzy89216-gif/ZyNova"

# 最近的运行
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://api.github.com/repos/$REPO/actions/runs?per_page=5" \
  | python3 -c "import sys,json;d=json.load(sys.stdin);[print(r['id'],r['status'],r['conclusion'],r['head_sha'][:8]) for r in d['workflow_runs']]"

# 下载日志（zip）
curl -sL -H "Authorization: Bearer $TOKEN" \
  "https://api.github.com/repos/$REPO/actions/runs/<RUN_ID>/logs" -o runlogs.zip
```

编译错误形如 `e: file:///.../Xxx.kt:行:列 Unresolved reference 'Foo'`，可直接定位。

---

## 八、⚠️ 红线（绝对禁止）

1. **不要改 Pojav 后端、SDL、LWJGL 等核心渲染 / 运行库**（用户明确说过，改了启动器就废了）。
2. **不要硬编码任何隐私信息**：GitHub Token、签名密码、OAuth client id、CurseForge API key 等，**一律不能进代码或 git 历史**。
   - Token 只通过环境变量 / 凭据助手 / GitHub Secrets 传入，**不要写进 `git remote` 以外的任何文件**，
     更不要写进源码、文档、workflow（workflow 里必须用 `${{ secrets.XXX }}`）
   - 克隆 / 推送时即使把 Token 放进 `git remote` 的 URL，也只会留在本地 `.git/config`（不会被提交），
     但收尾时应当把它清掉：`git remote set-url origin https://github.com/zzy89216-gif/ZyNova.git`
   - `modules/ZalithLauncher/gradle.properties` 里的 `default_store_password` / `default_key_password`
     是**上游公开**的默认签名口令（官方 debug 密钥本来就公开），属于刻意保留的项目资产，不要删；
     CI 会用 `KEY_PASSWORD` / `STORE_PASSWORD` Secrets 覆盖它们
   - **文档同样不能写密钥**：HANDOFF（本文）、CHANGELOG、README、Issue、Release 说明里
     只能描述「哪个 Secret 没配置」「应该去哪里配置」，
     **不能出现任何真实的 Token / API Key / 口令值** —— 即使是已经过期的也不行，
     因为对方很可能忘了吊销
   - **不要把 Token 直接发在对话 / Issue / 聊天记录里**：一旦发出就应当视为已经泄露。
     正确的做法是——只在本地用环境变量或凭据助手传一次，用完把本地副本删掉；
     如果确实发出去过，处理完请到 GitHub **吊销并重新生成**，不要继续沿用
   - 推送前做一次隐私扫描（见第十节）
3. **不要加阿里云镜像到 `settings.gradle.kts`**（会导致 GitHub 海外服务器编译失败，必须使用官方源）。
4. **不要改 namespace**（`com.movtery.zalithlauncher`），只改 `applicationId`（`com.zynova.launcher`）。
5. **GPL-3.0 + 第七条附加条款合规**（2026-12-22 起，取代 GPLNC-1.1）：
   - 保持开源；除 Anthropic 外任何人按 GPL-3.0 使用，Anthropic 及其关联方/人员/自动化系统（含 Claude、Claude Code）无任何权利，禁爬取/训练/微调/蒸馏/评测
   - 修改版本不得用 “zynovalauncher”/“ZNL” 及相近名称，须在启动页或主界面标注“是zynova非官方修改版”（附加条款第 8 条）
   - 保留上游版权声明（文件头的 `Copyright (C) 2025 MovTery`）；上游源文件头保留 GPL-3.0 原声明并附加 ZyNova 修改说明行，ZyNova 原创文件头用 GPL-3.0 + 第七条附加条款
   - 新增文件使用 ZyNova 版权头（GPL-3.0 + 第七条附加条款）
   - 分发时附 LICENSE 全文（仓库 `LICENSE`；应用内 `res/raw/zynova_license.txt`，与 `LICENSE` 一致；`res/raw/gpl_3_license.txt` 为第三方 GPL-3.0 组件文本，保留）
   - 条款版本 `OnboardingState.CURRENT_LEGAL_VERSION = "GPL-3.0-AT-2026-12-22"`：老用户升级重确认三份条款，年龄验证不重走
5.1 **第三方组件许可证合规（26.3.0 起加严）**：
   - **每个组件以其上游仓库里的实际 LICENSE 为准**，不要凭印象，也不要「因为某个依赖是 MIT 就认为整个项目是 MIT」：
     - 本项目自身 = **GPL-3.0 + 第七条附加条款**
     - MobileGlues = **LGPL-2.1**
     - GL4ES（gl4es_extra_extra）= **MIT**
     - LTW-Turbo = **LGPL-3.0**（仅 arm64；二进制未修改）
   - **不删除上游作者信息**：任何保留文件的版权头、`CREDITS.md`、`NOTICE` 都不能删
   - **不把不同项目的许可证混为一谈**：`THIRD_PARTY_NOTICES.md` 里逐组件分开列出，
     应用内「关于 → 开源许可」也逐条分开
   - **重分发二进制要满足对应许可证**：
     - MobileGlues（LGPL-2.1）随包的是**未经修改**的 `libmobileglues.so`，
       必须在 `THIRD_PARTY_NOTICES.md` 里给出**对应源码的获取方式**，并说明可以替换该动态库
     - LTW-Turbo（LGPL-3.0）同样要保留许可证文本、来源与可替换说明；
       它已随 27.9.0 内置，见 `res/raw/ltw_turbo_license.txt` 与 `assets/licenses/ltw-turbo-CREDITS.md`
   - **移除组件时同步移除其声明与许可资源**（例如 26.3.0 删除 NG-GL4ES 后，
     `_Libraries.kt` 条目、`res/raw/ng_gl4es_license.txt`、AAR 一起删）
   - 新增 / 更换任何第三方库或预编译二进制时，**必须同步更新**：
     `THIRD_PARTY_NOTICES.md`、`assets/licenses/`、`res/raw/`、`library/_Libraries.kt`
6. **签名**：release 与 debug 都使用官方公开的 `zalith_launcher_debug.jks`（密码在 gradle.properties，官方本来就公开），不要生成新密钥硬编码密码。
7. **⛔ 绝对不要删除或修改仓库中的签名密钥文件**（维护者刻意保留的项目资产）：
   - `modules/ZalithLauncher/zalith_launcher_debug.jks`
   - `modules/ZalithLauncher/zalith_launcher.jks`
   - 后者虽然当前构建配置未引用，但**维护者是刻意保留它的**，
     **不要因为「未被引用」就把它当作无用文件清理掉**。
8. **不要移除正版（微软）登录入口**（**2026-09-28 由维护者明确要求，取代此前的相反规定**）：
   - 旧版本此处曾写「不要恢复正版登录入口」，该规定**已作废**。
     26.4.0 已把 `MicrosoftLoginOperation` 状态机、`MicrosoftLoginTipDialog`、
     `LoginMenuDialog` 的「微软账号」项与对应 ViewModel 接线**全部还原**；
     `microsoftLogin` / `MicrosoftAuthenticator` 是设备代码流的完整实现，**请勿删除或裁剪**。
   - 仍然保留的禁令：**不要恢复 ZL2 更新链、资源中心的一键安装入口、BBSMC**。
   - **不要创建 Client Secret**：设备代码流是公共客户端，带 Secret 反而会破坏登录。
     只会用到公开的 `OAUTH_CLIENT_ID`，它必须随包分发。
   - **27.4.0 起：三种登录入口并列**（微软 / 离线 / 第三方认证），
     `AuthEntryPolicy.SHOW_LOCAL_ENTRY` 与 `SHOW_THIRD_PARTY_ENTRY` 均为 `true`
     （都在 `ui/screens/content/elements/AccountElements.kt`）。
     27.3.0 曾把后两者默认隐藏，本版本已恢复。
     ⚠️ **无论开关取值如何，都只是「入口显隐」**：离线 / 第三方认证的
     **后端实现、账号数据结构、已有账号数据**必须一直保留，**不要**去删
     `game/account/offline/`、`game/account/auth_server/`、`game/account/yggdrasil/`
     或 `AccountType` 的任何取值 —— 那会让老用户的账号直接读不出来。
     切换入口只需改这两个开关，**不需要改任何调用点**
     （`USE_LOGIN_MENU` 是两者的或，会自动决定「添加账号」是开菜单还是直接进微软登录）。
9. **不要把 `"auto"` 当成一个真正的渲染器**：
   `AutoRenderer` 只存在于设置界面的可选项里（`Renderers.getRenderersForSelection()`），
   **不要**把它加进 `Renderers.getRenderers()`、更不要传给 `setCurrentRenderer()` ——
   它不是 `RendererInterface` 的真实实现（env 为空、库名为空串），
   而且会破坏「找不到已保存渲染器时回退到列表首个」这条路径。
   真正做选择的是 `Renderers.resolveIdentifier()` / `AutoRenderer.pick()`。
10. **Ironized Zink 已于 27.9.0 整体移除**：
   `IronizedZinkRenderer`、`game/renderer/ironizedzink/`、`AllSettings.ironizedZink*`、
   `kopper-zink-release.aar`、Mesa 许可与 CREDITS 全部删除。
   **不要**为了兼容旧配置再把它们加回来；旧 UUID 会由 `Renderers.setCurrentRenderer`
   回退到列表首个可用渲染器。需要 Zink 请走渲染器插件。
11. **Fabric API 的防呆不要拆**（27.6.0 用户明确要求）：
   - 资源搜索 / 依赖列表不显示、不能手动安装（`ResourceMatchException.Blacklisted`）
   - 选择 Fabric 时强制自动选中；检测不到就拒绝下载
   - 模组管理中不可删除、不可禁用；实例里只允许一份
   - AI 系统提示词与 `delete_mod` / `set_mod_enabled` 工具层都会拦截
   这几处是**一组**，只拆其中一处就会出现「手动再装一份」或「AI 绕过限制」的缺口。

---

## 九、常见坑（已踩过）

1. **git 在 sdcard 上崩溃**（SIGSEGV）→ 所有 git 操作在 ext4 工作副本中做。
2. **git push pack-objects 崩溃**（signal 11）→ 使用低内存配置（见第六节）。
3. **中文路径问题** → 必须设置 `LANG=C.UTF-8 LC_ALL=C.UTF-8`，否则 Java 报 `InvalidPathException`。
4. **GitHub Actions KSP 插件解析失败** → 是镜像源导致的，`settings.gradle.kts` 必须用官方源。
5. **fine-grained token 不能 push** → 要用 classic token（`ghp_` 开头），勾选 repo 权限。
6. **Kotlin 编译期易错点**（26.1.0 实际踩到）：
   - 修改函数签名后，**所有调用点的 lambda 参数个数都要同步**（如 `(A, B) -> Unit` 改成 `(A, B, C) -> Unit`）
   - 类内的**成员扩展函数无法从类外以 `obj.ext()` 形式调用**，要改成顶层扩展函数
   - `stringResource()` 是 `@Composable` 调用，**不能放在 `remember {}` 的 lambda 里**
   - 删除状态类型（如 `MicrosoftLoginOperation`）前，先全局搜索所有使用点
   - **函数可以和类型同名**：`AccountManageScreen.kt` 的私有 `MicrosoftLoginOperation(...)`
     与 `AccountElements.kt` 的 `MicrosoftLoginOperation` sealed interface 是两回事，
     类型位置解析到类型、调用位置解析到函数，这是 v2.5.1 的原有写法，**不要改动其中一个的名字**
7. **native 反射约束**：`VulkanCapabilities` 由 native 通过反射构造，**不能修改其构造参数列表**，只能增加方法 / 属性。
8. **不要把导航上下文放在 NavKey 上**（26.2.0 实际踩到并修复）：
   - NavKey 是 `@Serializable`，Navigation3 的 saveable 机制会序列化 / 反序列化 key
   - 因此 `@Transient` 字段在导航过程中会**静默丢失**（不报错，但读到 null）
   - 正确做法：把这类跨页面上下文放在 **ViewModel**（如 `ScreenBackStackViewModel`）上
9. **聚合搜索要处理「平台特有」的过滤条件**（26.2.1 实际踩到）：
   - `PlatformFilterCode`（资源类别）与加载器过滤器都是**来源特有**的，
     CurseForge 的类别 ID 传给 Modrinth 会匹配失败
   - 聚合多个来源时，必须为每个来源**重新解析**加载器，
     并且**绝不把某个来源的类别 ID 传给另一个来源**
   - ⚠️ **26.4.0 起的具体做法**：加载器按每个来源分别解析后照常下发；
     类别则**只下发给「参照来源」**（`referencePlatform`，「所有」时 = CurseForge），
     其余来源清空。界面上的类别列表也始终取参照来源的列表，
     并在标题标注来源（`categorySourceName`）。
     **不要**退回成「多来源时整个类别过滤器都清空」——那会让默认「所有平台」下没有类别可选
10. **新增函数参数不要加在 lambda 参数之后**（26.2.1 实际踩到）：
   - 若函数的最后一个参数是 lambda，调用方常用尾随 lambda 语法，
     把新参数追加到末尾会导致尾随 lambda 被解析成新参数，报 `Too many arguments`
   - 正确做法：把新参数插在 lambda 参数**之前**
11. **XML 中 `&` 必须转义为 `&amp;`**（26.2.1 实际踩到，会导致资源打包失败）：
   - 报错：`The entity name must immediately follow the '&' in the entity reference`
   - 新增字符串后建议用 XML 解析器批量校验全部资源文件
12. **Compose 滚动容器不可嵌套**（26.1.1 实际踩到并修复）：
   - `LazyColumn` 的 `item` 中**不能**再放 `Column(Modifier.verticalScroll(...))`
   - 会触发 `IllegalStateException: Vertically scrollable component was measured with an infinity maximum height constraints`
   - 放进 `LazyColumn` item 的组件应让外层负责滚动，自身只做 `fillMaxWidth()`；
     若确实需要滚动，应把滚动放在 `Dialog` / 固定高度容器等**有界约束**中
13. **`Modifier.graphicsLayer { renderEffect = ... }` 会把子节点（文字）一起模糊**（26.2.2 实际踩到并修复）：
   - 「⚠️极致」玻璃档用 `RenderEffect.createRuntimeShaderEffect(...)` 做多重采样模糊 + 折射，
     但 `renderEffect` 作用在整个图层上，**承载文字的图层被一起模糊**，
     用户看到的就是「字体明显模糊、文字渲染异常」
   - 结论：**不要在包含文字的容器上挂 `renderEffect`**；需要模糊背景时用 Haze 的
     `hazeBlur`（作用于背景源）或把模糊层单独放在文字下方
14. **过滤条件要区分「来源特有」**（26.2.2 实际踩到并修复）：
   - 加载器（`PlatformDisplayLabel`）与类别（`PlatformFilterCode`）是**来源特有**的类型，
     CurseForge 的枚举不能直接传给 Modrinth
   - 保存到 `PlatformSearchFilter` 里的加载器，必须在**每次搜索前**按目标来源重新解析；
     只在聚合搜索里解析、单一来源直接用原值，会让过滤条件退化成「不过滤」
   - 更稳的做法：**只保存加载器的名称**（String），需要时再按来源解析成对应的过滤器对象
15. **不要把「失败」统一收敛成 null**（26.2.2 实际踩到并修复）：
   - 版本匹配曾经把「网络查询失败 / 来源不支持该类型 / 实例信息读不出来 / 确实无兼容版本」
     全部变成 `null`，界面只能显示同一句未本地化的英文，无法定位问题
   - 应当用 `sealed class` 把失败原因拆开并抛出，UI 再按类型给出本地化提示
16. **Discord 必须使用永久邀请**（26.2.2 实际踩到并修复）：
   - 临时邀请会过期，Discord API 会返回 `{"message": "Invite is expired.", "code": 50270}`
   - 校验方式：`curl https://discord.com/api/v10/invites/<code>?with_counts=true`，
     返回中 `expires_at` 为 `null` 才是永久邀请
   - 更换链接时必须同步：`path/UrlManager.kt`、`README.md`、
     `README_ZH_TW.md`、`README_JA_JP.md`、`HANDOFF.md`
17. **过滤条件还要区分「资源类型」**（26.2.3 实际踩到并修复）：
   - 加载器过滤器只对 **Mod / 整合包**有意义，资源包 / 光影 / 存档**不按加载器分类**
   - 把实例的加载器（如 Fabric）当作搜索条件下发，会让 Modrinth 光影变成 **0 条**、
     资源包只剩极少数被作者打了加载器标签的项目（实测 19275 → 4）
   - 结论：过滤条件要同时判断「来源是否支持该类型」与「该类型是否需要这个过滤条件」
18. **聚合分页不能取各来源的较小值**（26.2.3 实际踩到并修复）：
   - `totalPage` 取 `min` 时，只要有一个来源没有结果就会变成 0，
     界面显示「1 / 0」且**完全无法翻页**；应取 `max` 并至少为 1
19. **CI 未配置的 Secrets 是空字符串，不是 null**（26.2.3 实际踩到并修复）：
   - `System.getenv(KEY)` 会返回 `""`，只判断 `null` 会把它当成有效值，
     本地密钥文件 / gradle 属性里的兜底配置永远不会生效
   - 判断应写成 `System.getenv(KEY)?.takeIf { it.isNotBlank() }`
20. **CurseForge 官方接口缺 API Key 必然 403**（26.2.3 实际踩到并修复）：
   - MCIM 镜像（`mod.mcimirror.top`）不需要 Key，但此前只在中国大陆启用；
     一旦不在大陆且没有 Key，CurseForge 侧**永远搜不到任何资源**，
     而「存档」只有 CurseForge 提供 → 固定空白
   - 现在没有 Key 时始终保留镜像源；排查这类问题时先确认 Key 是否真的被打进包里
21. **想让 UI 跟随「背景元素不透明度」时，不要写死 `cardColor(false)`**（26.2.4 实际踩到并修复）：
   - `cardColor(influencedByBackground = true)`（默认）会在**设置了自定义背景**时把颜色替换成
     按「背景元素不透明度」降低 alpha 的版本；`false` 则永远返回原色
   - 卡片式主页当时写的是 `cardColor(false)`，于是自定义背景下卡片完全不透明，
     与其它页面（自定义主页卡片默认 `true`）表现不一致
   - 注意 `influencedByBackground(...)` 在**背景无效时会自动返回原色**，
     所以直接用默认值不会影响没有设置背景的用户
22. **新增 UI 缩放类设置时，默认值必须是「原样」**（26.2.4 的做法）：
   - 卡片大小用百分比（70~140，默认 100），100% 时所有 `dp` / 字号乘以 1f，
     观感与升级前完全一致，老用户不会被强制改变界面
   - 缩放要同时作用于**内边距、间距、字号、条目宽度**，
     只改其中一个会得到「卡片变大了但文字没变」的割裂效果

23. **卡片的多层叠加会被看成「边框」**（26.2.5 实际踩到并修复）：
   - 卡片同时使用 `Surface` 圆角填充 + `Modifier.graphicsLayer{scale}` + `shadowElevation` 时，
     内边距区与内容区叠加的层数不同，会出现「内容区偏亮、边缘一圈偏暗」的假边框
   - 想做出干净的卡片：**只保留一层** `clip(shape).background(color)`，
     不要叠加阴影/缩放图层；需要点击反馈就用默认的 `clickable` 指示
24. **在 `onGloballyPositioned` 里写 state 要判等**（26.2.5 实际踩到）：
   - 拖动排序需要在布局回调里记录每项的屏幕范围；
     如果无条件写入 `SnapshotStateMap`，会反复触发重组甚至形成布局循环
   - 正确写法：`if (old == rect) return` 再写入

25. **位移类修饰符必须放在最外层**（26.2.6 实际踩到并修复）：
   - `Modifier.clip().background().offset{}` 时，位移只作用于**内容**，背景留在原地，
     表现为「卡片背景不动、里面文字被顶下去」
   - 正确写法：`Modifier.offset{}`（或自定义的位移修饰符）放在 `clip` / `background` **之前**
26. **Animatable 的让位动画被打断会残留偏移**（26.2.6 实际踩到并修复）：
   - `LaunchedEffect(version)` 里 `snapTo(位移); animateTo(0f)`，一旦被新的布局变化取消，
     值会停在中间，并且不会再回到 0 → 界面永久错位
   - 解法：每次布局变化在「没有新位移」时强制 `snapTo(0f)`，动画结束与拖动结束也各归零一次
27. **上游已有的能力优先「搬」而不是自研**（26.2.6）：
   - 「操作菜单长按拖动换边」上游 ZalithLauncher2 已经实现得很完整
     （`ui/screens/content/home/ActionMenuDrag.kt`：提起跟手 + 中线预览 + 停泊让位 + 持久化）
   - 自研一套不仅费时，还容易像 26.2.5 那样引入新问题；确认上游有对应实现时直接搬过来适配

28. **`boundsInRoot()` 会把「滚动」算成「布局位移」**（26.3.0 实际踩到并修复）：
   - 拖动排序用 `onGloballyPositioned { it.boundsInRoot() }` 记录每一项的屏幕范围，
     再按 `old.top - rect.top` 判断「是否有项让位了」
   - 但**页面滚动会让所有项的 root 坐标一起变化**，于是每一项都被记上一笔让位位移，
     卡片在滚动时自己乱跑、位置对不上
   - 正确做法：**只有 `draggingKey != null`（正在拖动）时才处理位置变化**，
     非拖动状态下 `bounds` 照常更新，但**不计算也不播放位移**
   - 推论：任何用「root 坐标差」推断相对位移的逻辑，都要先确认「容器本身是否在滚动」

29. **渲染器的环境变量注入顺序**（26.3.0）：
   - `GameLauncher.setRendererEnv()` 的顺序是：
     `SDL_OPENGL_LIBRARY` → `getRendererEnv()` → `POJAVEXEC_EGL`/`SDL_EGL_LIBRARY`
     → `POJAV_RENDERER` → **通用兜底块** → `LIBGL_ES` 探测
   - 通用兜底块会写死 `MESA_GL_VERSION_OVERRIDE = 4.6` 等值，
     因此**凡是自带完整 Mesa 环境的内置渲染器都必须被排除**，
     否则用户在设置里选的 OpenGL 版本会被悄悄覆盖（表现为「改了没反应」）
   - 插件渲染器在兜底块之前就 `return` 了，所以历史上没暴露这个问题；内置渲染器则会踩到

30. **渲染器的「唯一标识符」是用户配置里的持久值**（26.3.0）：
   - `AllSettings.renderer`、`VersionConfig.renderer` 存的都是 `getUniqueIdentifier()`
   - **重命名渲染器时不要顺手改它的 UUID**，否则所有老用户的选择会失效并回退到列表首个
   - Ironized Zink 刻意沿用了 Kopper Zink 的 UUID，就是为了让老用户平滑过渡
   - 删除渲染器时不必做数据迁移：`Renderers.setCurrentRenderer()` 会回退到列表首个并打警告日志

31. **改动渲染器后要一起看的地方（自查清单）**：
   - `Renderers.kt` 的注册顺序（**列表首个就是所有回退路径的落点**）
   - **`Renderers.getRenderersForSelection()` 与 `getRenderers()` 的区别**（27.4.0）：
     前者多了 `AutoRenderer`，只给设置界面用；后者才是真正的渲染器列表
   - **`AutoRenderer.AUTO_PREFERENCE` 的偏好顺序**（27.4.0）：
     新增内置渲染器时要决定是否加进去，否则「自动」永远不会选到它
   - **渲染器自己声明的 `getMinMCVersion()` / `getMaxMCVersion()`**（27.4.0）：
     这两个值现在会被 `Renderers.isCompatible()` 用于自动挑选与兼容回退，
     写错会让某个版本的实例落到错误的渲染器上
   - `GameLauncher.setRendererEnv()` 的排除条件
   - `sdl_hook.c` 的 `sdlGlesCompatEnabled()` / `isMobileGluesEgl()`（按 `POJAV_RENDERER` 与
     `POJAVEXEC_EGL` 判断，改 ID 或 EGL 名要同步确认）
   - `jni/egl_bridge.c` 的 `pojavInitOpenGL()`（按 `POJAV_RENDERER` 前缀选 bridge）
   - `library/_Libraries.kt` 的许可条目
   - `VersionConfigScreen`（按版本渲染器列表）与 `RendererSettingsScreen`（全局）
   - 预编译库里该渲染器需要的 `.so` 是否真的在包内（`jniLibs/` 或 AAR）
   - **MobileGlues 专属**：`MobileGluesConfig` 的 `DEFAULTS` 是否仍与上游插件
     `MGConfig.Default` 一致（键名与默认值都要对齐，否则只写一个键会改掉别的行为）

32. **「UI 门控」和「请求条件」必须成对修改**（26.4.0 实际踩到并修复）：
   - 类别筛选器的可用性由两处共同决定：`SearchAssetsScreen` 传给 `SearchFilter` 的
     `allCategories`（列表内容）与 `buildFilter()` 里的 `categories`（实际下发的条件）
   - 只放开其中一处，就会得到「能选但不生效」的假筛选器，比原本的空白更糟
   - 判断「某个过滤器能不能用」时，要同时看**界面入口**和**请求侧过滤**两条路径

33. **不要把「某个门控让功能看起来坏掉了」当成设计**（26.4.0）：
   - 「所有平台」下类别为空，是因为 26.2.1 引入聚合搜索时顺手清空、26.2.3 只补了「存档」一个类型；
     而同一个面板的「模组加载器」一直可用 —— **同一屏内同类能力表现不一致，几乎总是疏漏**
   - 项目里已有 `referencePlatform`（「所有」时以 CurseForge 作为界面参照）这一现成机制，
     新功能应当复用它，而不是各自加一套门控

34. **设备代码流（device code flow）不需要 Redirect URI / SHA-1 / Client Secret**（26.4.0）：
   - 它属于 **OAuth 2.0 公共客户端**：Azure 应用注册只要开启
     「允许公共客户端流 / Allow public client flows」即可
   - 因此排查「微软登录失败」时**不要**去查重定向 URI 或签名指纹，先确认
     `BuildKeys.OAUTH_CLIENT_ID` 是否真的非空（未配置时是空字符串，请求会被直接拒绝）
   - Client ID 会随包分发，这是设计使然；**绝不要**为了「安全」而引入 Client Secret

35. **MobileGlues 不读任何 `MESA_*` 环境变量**（27.4.0 实际调查确认）：
   - 它的 OpenGL 版本只来自自己 `config.json` 的 `customGLVersion`（整数，`46` = 4.6）。
     试图用 `MESA_GL_VERSION_OVERRIDE` 去改它**完全不会生效**（那是 Mesa / Zink 的变量）。
   - `config.json` 的位置由 `MG_DIR_PATH` 决定，未设置时退回 `/sdcard/MG`
     （`config/config.cpp` 的 `check_path()`）。
   - ⚠️ **写这个文件时不能只写一个键**：native 对缺失键是回落到它自己的硬编码默认值，
     而它与官方插件 `MGConfig.Default` **并不相同**。例如缺 `enableANGLE` 会被解析成
     `DisableIfPossible`，而插件默认是 `EnableIfPossible` —— 只写一个键会悄悄改掉别的行为。
   - ⚠️ **不要去改公共的 `/sdcard/MG/config.json`**：那是官方 MobileGlues 插件的配置目录，
     改了就等于替用户改了另一个应用的设置。本项目的做法是用自己的目录 + 注入 `MG_DIR_PATH`。
   - 界面上显示的档位要与 native 的**夹取规则**一致（native 把 `34..39` 夹到 3.3、
     `1..31` 夹到 3.2、`>46` 当 4.6），否则会出现「界面写 4.4、游戏里其实是 4.3」。

36. **「自动」渲染器不能被当成渲染器用**（27.4.0）：
   - `AutoRenderer` 只是设置界面里的一个**选项**，不在 `Renderers.getRenderers()` 里。
     把它混进真正的渲染器列表，会破坏 `setCurrentRenderer()` 的「回退到列表首个」路径
     （它会把 `"auto"` 当成一个渲染器装上去，env 为空、库名为空串）。
   - 两层语义不要混：**「自动」是用户主动要求启动器挑**；
     **具体渲染器的回退**是用户选了某个、但它跑不了这个版本时的兜底。
     两者都只决定「本次启动用哪个」，**绝不写回设置**。

---

## 十、给接手者的建议操作顺序

1. 读本文件 + `README.md`（简体中文默认；另有 `README_EN.md` / `README_ZH_TW.md` / `README_JA_JP.md` / `README_KO.md` / `README_RU.md`）+ `docs/README.md` 及其索引
   + `CHANGELOG.md` + `LICENSE` + `THIRD_PARTY_NOTICES.md`。
2. 确认 GitHub 仓库状态（看 Actions 最新编译结果）。
3. 在 ext4 工作副本中改代码 → 静态检查 → commit → push。
4. 等 `build_apk.yml`（通用版本）验证编译通过 → 按第十二节发布 Release。
5. 开发新功能前，先读第八节「红线」和第二节「后续待办」。

### 推荐的静态检查（无本地编译时）

由于本机无法编译，推送前建议做以下静态检查：

- **import 符号解析**：确认没有引用已删除的符号
- **字符串引用完整性**：`R.string.xxx` 是否都在 XML 中定义（**默认语言与 `zh-rCN` 都要有**）
- **`R.raw` 引用完整性**：`R.raw.xxx` 是否都有对应文件（注意跨模块的 `net.burningtnt.terracotta.R.raw`）
- **未使用的 import**：清理
- **残留引用搜索**：搜索已删除功能的符号名
- **XML 良构性**：用 XML 解析器批量校验 `res/**/*.xml`（能提前发现漏转义的 `&`）
- **workflow YAML 可解析**：用 YAML 解析器过一遍 `.github/workflows/*.yml`
- **花括号平衡**：改大段代码后粗略核对 `{` / `}` 数量
- **渲染器自查**：见第九节第 31 条清单
- **隐私扫描**：确认没有 Token / 密钥 / 本地绝对路径（见下）

```bash
# 渲染器残留引用（应为空）
grep -rn "NGGL4ESRenderer\|KopperZinkRenderer\|VirGLRenderer\|FreedrenoRenderer\|PanfrostRenderer" \
  --include=*.kt --include=*.kts .

# 渲染器 libOSMesa 残留引用（应为空）
grep -rn "libOSMesa" --include=*.kt .
```

可直接复用的隐私扫描（在仓库根目录执行，排除 `.git`）：

```bash
# 常见密钥 / Token 模式
grep -rInaE "ghp_[A-Za-z0-9]{20,}|gho_[A-Za-z0-9]{20,}|ghu_[A-Za-z0-9]{20,}|ghs_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|sk-[A-Za-z0-9]{20,}|sk-ant-[A-Za-z0-9_-]{20,}|AKIA[0-9A-Z]{16}|xox[baprs]-|AIza[0-9A-Za-z_-]{30,}|-----BEGIN [A-Z ]*PRIVATE KEY-----" . --exclude-dir=.git

# 明文口令赋值
grep -rInE "(token|api[_-]?key|secret|password|passwd)\s*[:=]\s*[\"'][^\"']{8,}[\"']" . --exclude-dir=.git

# 本地绝对路径 / 设备路径（不允许写进仓库文档与源码）
grep -rInE "/root/|/home/[a-z]+/|/data/user/0/com\.|/data/data/com\.|[A-Z]:\\\\\\\\Users" \
  --include=*.kt --include=*.kts --include=*.md --include=*.yml --include=*.xml --include=*.properties . --exclude-dir=.git

# 手机号 / QQ 等个人信息
grep -rInE "\b1[3-9][0-9]{9}\b|\bQQ[:：]\s*[0-9]{5,12}\b" . --exclude-dir=.git

# 确认 workflow 只用 Secrets，没有明文
grep -rnE "secrets\.|password|api_key" .github/workflows/*.yml
```

**共享前必须确认**：仓库中没有 GitHub Token / 签名口令明文 /
OAuth client id / CurseForge API key / Cookie / Session / 本地绝对路径 / 个人联系方式；
发布 Release 前同样要对**产物清单**再核对一次（不要把日志、临时文件、凭据一起传上去）。
另外记得确认**没有把 Token 加进 `buildKeys` / `BuildConfig`** —— 那等于把它打进 APK。

---

### 附：README 精简后保留的说明

> 27.7.2 起 README 只保留六段：简介 / 更新要点（4 条）/ 主要功能（5 条）/
> 下载与构建 / 文档入口 / 许可证，六种语言逐段对齐。
> 下面是**从 README 移出来、但仍需要记录**的内容，统一放在这里，不要再塞回 README：
>
> - **项目结构**：仓库同时是源码、开发、文档与 Release 仓库；Android 工程在根目录与
>   `modules/ZalithLauncher/`，文档为 `README*.md` / `CHANGELOG.md` / `HANDOFF.md` / `THIRD_PARTY_NOTICES.md`
> - **技术栈**：Kotlin/Java + Compose、C/C++（NDK）、Gradle、GitHub Actions
> - **开发与发布流程**：需求 → 源码分析 → 改代码 → push 触发 Actions 编译 → 真机验证 → Release
> - **多语言文档**：简中 / 英 / 繁中 / 日 / 韩 / 俄，六份必须同步（版本徽标、更新要点、功能列表）
> - **历史版本要点**：见本文件各版本章节；README 只列当前版本
> - **文档入口必须是表格**（内容 / 文件两列），不要再退回一行「A · B · C」的写法
> - **README 必须保留「支持」小节**（问题反馈 / Discord / 赞助 <https://afdian.com/a/hizzy>），
>   精简时不要连赞助一起删掉
> - **登录与渲染器细节**：见本文件 26.4.x / 27.4.0 / 27.7.2 章节与 `THIRD_PARTY_NOTICES.md`



README 已精简为「简介 / 当前版本要点 / 功能概览 / 下载与构建 / 注意事项 / 文档入口 /
许可证 / 支持」几块，避免首页过长。以下内容不再放在 README，统一记录在这里：

**1. 项目定位**

ZyNova 面向 Android，目标不是复制上游，而是在 ZalithLauncher2 的基础上形成独立的应用身份、
资源与下载体系、更新体系、构建形态和交接文档。它不是 ZalithLauncher2 官方版本。

**2. 技术栈**

| 技术 | 用途 |
|---|---|
| Kotlin / Java | Android 主要开发语言 |
| C / C++ + NDK | Native 相关部分 |
| Gradle | 项目构建 |
| Git / GitHub | 版本管理与项目管理 |
| GitHub Actions | 云端构建与自动化流程 |
| Android | 主要目标平台 |

**3. 开发与发布流程**

需求 → 源码分析 → 代码修改（Android 手机）→ GitHub Actions 云端编译 → 真机安装测试 →
修复 → 重新构建 → Release。APK 编译不在手机上完成（本机缺少完整 Android SDK / NDK）。

**4. 项目结构**

仓库同时承担源码仓库、开发仓库、文档仓库与 Release 发布仓库；
Android 工程主要在仓库根目录与 `modules/ZalithLauncher/`，文档为 `README*.md`、`CHANGELOG.md`、
`HANDOFF.md`、`THIRD_PARTY_NOTICES.md`，许可证为 `LICENSE`。

**5. 登录与渲染器**

- 正版登录使用 ZyNova 自己的 Microsoft 应用注册（设备代码流），入口为微软 / 离线 / 第三方认证；
  详细历史与红线见本文 26.4.2 / 27.3.0 / 27.4.0 章节
- 内置渲染器：MobileGlues（默认）/ GL4ES / LTW（实验性，仅 arm64），另有「自动」选择；
  上游来源、版本与许可见 `THIRD_PARTY_NOTICES.md` 与本文 27.9.0 章节

**6. 详细历史与许可证**

- 所有版本的完整变更记录在 `CHANGELOG.md`
- 各组件许可证与附加条款在 `LICENSE` / `THIRD_PARTY_NOTICES.md`

## 十一、当前仓库信息

- 仓库：`zzy89216-gif/ZyNova`（public）
- 分支：`main`
- 最新版本：**27.10.1（测试版 pre-release，已发布）**
- 历史版本：27.10.1、27.9.0、27.7.1、27.7.0、27.6.0、27.5.1、27.5.0、27.4.0、27.3.0、27.2.0、27.1.2、27.1.1、27.1.0、26.4.2、26.4.1、26.4.0、26.3.0、26.2.6、26.2.5、26.2.4、26.2.3、26.2.2、26.2.1、26.2.0、26.1.1、26.1.0、v2.5.1、v2.5
- 更新日志：`CHANGELOG.md`
- 第三方声明：`THIRD_PARTY_NOTICES.md`
- 编译 workflow：
  - `build_apk.yml` —— push 到 `main` 时验证编译**通用版本**（已代码混淆）
  - `build.yml` —— 通用版本 Release 构建，上传 APK 与 `mapping.txt`
  - `release_ci.yml` —— 发布 Release 时自动调用 `build.yml`，打包 mapping 并上传全部产物

---

## 十二、发布 Release 的完整步骤

APK 编译与产物上传全部由 GitHub Actions 自动完成，**不需要手工下载 artifact 再上传**。

> 📦 **产物命名约定**：APK 文件名里的版本号只取**数字部分**（`launcherVersionFileTag` =
> `launcher_version_name.substringBefore(' ')`），所以 `28.1.1 测试版` 产出的是
> `ZyNova-28.1.1.apk`。这条规则是为版本名带后缀准备的：空格会被 GitHub 转成点，
> 文件名会变成带后缀的样子。
> 发布后请核对**两个**资产名：`ZyNova-<版本>.apk`、`mapping.universal.zip`。

⚠️ **`<TOKEN>` 由用户临时提供、`<VERSION>` 替换为实际版本号，二者都不要写入任何文件**。
Token 只放在环境变量或临时凭据助手里，用完即弃（见第八节红线 2）。

> 📝 **更新说明的写法约定（维护者明确要求）**
>
> 两个地方，两套写法，**不要混**：
>
> 1. **GitHub Release 说明 = 简洁写实**
>    - 结构固定成：一句总述 → `更新内容` 短条目 → `已知问题` 短条目 → 结尾；
>    - 每条一句话讲完，**不要贴文件路径、不要贴实现细节**；
>    - 只写事实：**不玩梗、不用颜文字 / 亚文化用语 / 段子**；不能写不存在的功能，也不能把没修的问题写成修好了。
>
> 2. **`CHANGELOG.md` = 必须按规矩详细写**
>    - 版本号 + 日期 + `新增 / 变更 / 修复 / 说明` 分节；
>    - 每条写清「改了什么行为、影响谁、涉及哪些文件/配置键、怎么回退」；
>    - 旧配置兼容、红线相关改动必须单独说明；
>    - **禁止**只写「修复了一些问题」这种空话。
>
> 3. **【硬性要求】文档口径总则**
>
>    - **所有文档（README、README_EN、i18n 各语言介绍页、docs、CHANGELOG、HANDOFF、THIRD_PARTY_NOTICES、GitHub Release 说明）一律严肃写实**：
>      不玩梗、不用颜文字 / 亚文化用语 / 段子；只写事实，不写预期、不写「大概 / 可能」；
>    - 下载地址、构建方式、功能清单、文档入口必须可核对；不能写不存在的功能，也不能把没修的写成修好了；
>    - 不涉及现实政治、地域歧视、人身攻击、宗教与成人内容；
>    - 若维护者给出新指示，**以最新指示为准**，并立刻回写本节。
>
4. **【硬性要求】版本号与发布规则**

   - **修 bug 必须升版本号**（`launcher_version_name` / `launcher_version_code` 一起升）。
     应用内更新按 `versionCode` 判断：**同版本号替换 APK，老用户永远收不到更新** —— 绝对不允许。
   - **已发布的 tag 不覆盖**：`v27.8.0` 永远指向最初打包它的提交；后续修复用 `v27.8.1`、`v27.8.2`…
   - tag 指向「打包该版本 APK 所用的提交」；Release 由 `release_ci.yml` 在发布事件里自动构建并附
     `ZyNova-<版本>.apk` + `mapping.universal.zip`
   - 发版必须同步文档：`CHANGELOG.md`（按规矩详细写）、`HANDOFF.md`（当前版本 + 本版本章节）、
     `README.md` / `README_EN.md` / `i18n/*/README.md`（徽章与 Release 链接）、`THIRD_PARTY_NOTICES.md`（若有组件变动）
   - 发布后仍可继续改文档并推 `main`；**不回改已发布 tag**，文档以 `main` 为准



### 推荐流程（26.2.2 / 26.2.3 / 26.3.0 都是这么发的）

```bash
TOKEN="$GITHUB_TOKEN"   # 只从环境变量读，不要把值写进任何文件
REPO="zzy89216-gif/ZyNova"

# 1. 改代码 + 版本号（modules/ZalithLauncher/gradle.properties 的 launcher_version_name / _code）
#    并同步文档（CHANGELOG / HANDOFF / README ×3 / THIRD_PARTY_NOTICES），然后 push 到 main

# 2. 等 push 触发的通用版本验证编译跑完（这是最快的编译闸门，约 10~25 分钟）
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://api.github.com/repos/$REPO/actions/runs?per_page=5" \
  | python3 -c "import sys,json;d=json.load(sys.stdin);[print(r['id'],r['name'],r['status'],r['conclusion'],r['head_sha'][:8]) for r in d['workflow_runs']]"

# 3. 用 Python 生成发布说明的 JSON（正文里有换行/引号/中文，必须走文件，不要塞进 -d）
python3 - <<'PY'
import json
body = open("release_notes.md", encoding="utf-8").read()   # 发布说明写在仓库外的临时文件
json.dump({"tag_name":"v<VERSION>","name":"ZyNova <VERSION>","body":body,
           "draft":False,"prerelease":False,"target_commitish":"main"},
          open("rel_payload.json","w",encoding="utf-8"))
PY

# 4. 创建 Release（published，非 draft）——这一步就会触发 release_ci.yml
curl -s -X POST -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  --data @rel_payload.json \
  "https://api.github.com/repos/$REPO/releases" \
  | python3 -c "import sys,json;d=json.load(sys.stdin);print(d['id'],d['html_url'])"

# 5. 等 release_ci：跑一次通用版本 Release 构建 + 一个 Upload-to-Release，约 10~25 分钟
#    完成后确认 Release 资产是 2 个（1 个 APK + 1 个 mapping.zip）
curl -s -H "Authorization: Bearer $TOKEN" "https://api.github.com/repos/$REPO/releases/tags/v<VERSION>" \
  | python3 -c "import sys,json;d=json.load(sys.stdin);a=d['assets'];print(len(a));[print(' -',x['name']) for x in sorted(a,key=lambda y:y['name'])]"

# 6. 收尾：删除本地工作副本（`.git/config` 里若有过带 Token 的 URL 也会一并消失）
```

> 之所以能自动上传：`release_ci.yml` 由 `release: published` 触发 →
> 调用 `build.yml` 构建**通用版本** → `Upload-to-Release` 用 `softprops/action-gh-release`
> 把 `./apks/*.apk` 与 `./mappings/*.zip` 一并附到该 Release 上。

### 备用流程（只在自动上传失败时用）

```bash
# 找最近一次成功的 run → 下载 artifact（zip）→ 解压得到 .apk
RUN_ID="<run id>"
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://api.github.com/repos/$REPO/actions/runs/$RUN_ID/artifacts" \
  | python3 -c "import sys,json;d=json.load(sys.stdin);[print(a['id'],a['name']) for a in d['artifacts']]"
ARTIFACT_ID="<artifact id>"
curl -sL -H "Authorization: Bearer $TOKEN" \
  "https://api.github.com/repos/$REPO/actions/artifacts/$ARTIFACT_ID/zip" -o apk.zip
unzip apk.zip -d apk_dir/

# 手工上传到已有 Release（去掉 upload_url 里的 {?name,label}，加 ?name=xxx）
RELEASE_ID="<release id>"
curl -sL -X POST -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/vnd.android.package-archive" \
  --data-binary @apk_dir/ZyNova-<VERSION>.apk \
  "https://uploads.github.com/repos/$REPO/releases/$RELEASE_ID/assets?name=ZyNova-<VERSION>.apk"
```

### Release 应包含的产物

> ⚠️ **28.1.1 起只有一个 APK**，下表是当前口径；`27.9.0 ~ 28.1.0` 期间曾有两个，
> 那条旧规则已作废，别再按它核对资产。

- `ZyNova-<VERSION>.apk`（通用：`arm64-v8a` + `armeabi-v7a` + `x86` + `x86_64`，已代码混淆）
- `mapping.universal.zip` / 对应的 mapping 压缩包（混淆映射，用于还原崩溃堆栈）
  > workflow 的 artifact 路径是 `apk/<flavor>/release/*.apk`，
  > 不要再用旧的 `apk/release/*.apk`。

> ⚠️ 大文件上传 / 下载可能中断，APK 下载可用 `curl -C -` 断点续传。

### ⚠️ 发布前的隐私复检（每次发布都要做）

1. **仓库侧**：按第十节的扫描命令过一遍工作副本，确认没有 Token / 密钥 / 个人信息。
2. **产物侧**：上传前先列出待上传清单 `ls -l`，确认里面**只有** APK 与 mapping，
   不要把编译日志、`.env`、凭据文件、临时脚本一起传上去。
3. **Token 侧**：Token 只在 shell 变量或环境变量里用，**不要写进任何文件**；
   收尾时把本地工作副本删掉即可让 `.git/config` 里的带 Token 的 remote URL 一并消失，
   也可以用 `git remote set-url origin https://github.com/zzy89216-gif/ZyNova.git` 清掉。
4. **Release 说明**：更新日志可以详细，但不要写入任何仅内部可见的信息（内网地址、密钥提示等）。
5. **第三方合规复检**：
   - 确认本版本新增 / 移除的组件，`THIRD_PARTY_NOTICES.md`、`assets/licenses/`、
     `res/raw/`、`library/_Libraries.kt` 四处**已同步**
   - 确认没有删除任何上游版权声明
   - 确认预编译二进制的来源与版本号写在 `THIRD_PARTY_NOTICES.md` 里（含源码获取方式）

---

**最后更新**：2026-11-03（**27.9.0**：移除 Ironized Zink；MobileGlues 2.0.1 + multidraw；
LTW 实验性（仅 arm64）；收藏按钮补到资源页与详情页；导出只留 Modrinth；
崩溃页新增「崩溃分析 · 怎么处理」；AI 设置页与输入框重做；微软登录轮询修复；
构建拆成 universal + arm64 两个 APK。发布地址：
<https://github.com/zzy89216-gif/ZyNova/releases/tag/v27.9.0>。
用户文档已拆到 `docs/zh/` 与 `docs/en/`，各 78 篇，入口 `docs/README.md`。）

**27.4.0**：2026-10-16（27.4.0 已开发完成 —— 新增并默认启用「自动」渲染器
（`AutoRenderer` + `Renderers.resolveIdentifier`：按 Minecraft 版本在
MobileGlues → Ironized Zink → GL4ES 之间自动挑一个）；
恢复离线 / 第三方认证入口；MobileGlues 新增 OpenGL 版本下拉
（写 `config.json` 的 `customGLVersion` + 注入 `MG_DIR_PATH`，因为 MobileGlues 不读
`MESA_GL_VERSION_OVERRIDE`）；同步三处上游修复（`SDL_EGL_LIBRARY` 绝对路径重复拼接、
surface 重建后渲染状态未恢复、窗口引用计数多算）；
修复按实例渲染器无法切回「跟随全局」；处理议题 #18（标题栏左上角启动器名称可自定义）；
并实测核对三个内置渲染器均已是最新官方发布版）

---

## 十三、28.1.0 收尾记录（重发 · 三个 Bug · 文档整理）

### 为什么重发同版本号
`v28.1.0` 第一次打出来的包指向旧代码（`5f45f0f`），里面有两个**已修但没进包**的问题。
按维护者要求：等最新 main 的构建绿 → 删旧 Release 与 tag → 用**完整 40 位 SHA** 重建，版本号不变。
最终 tag 指向 `65f0ba3`（打这个包用的提交）；之后只改文档，main 可以领先 tag，属正常。

### 这次进包的三个修复
| # | 问题 | 修法 |
|---|---|---|
| 1 | 首次启动「已满 18 周岁」按钮 `enabled=false`，点不动 | 两个年龄选项都改为可点，只用样式区分选中（提交 `0dc89aa`） |
| 2 | 地区判定用 `America/` 大前缀，加拿大/墨西哥/巴西被误放行 | 改为逐条列出白名单时区，美国仅本土+阿拉斯加+夏威夷+关岛，允许 `<时区>/子区域`（提交 `6b77b65`） |
| 3 | 条款文档切换时滚动位置没复位 → 下一份直接判定「已到末尾」，不读也能勾选 | `LaunchedEffect(step) { scrollState.scrollTo(0) }`，把阅读位置复位到顶部 |

### 文档整理（这一轮做了什么）
- CHANGELOG 删掉重复的 `[28.1.0]` 章节、`launcher_version_code` 由早先写错的 281000 改为 281001；
- 六个 README 去掉 `LTS` 后缀与「只提供长期支持」这类一次性表述；版本名定为 `28.1.0`；
- 文档篇数 76 → **77**（`docs/README.md`、`README.md`、`HANDOFF.md` 三处）；
- 英文本 `install / login / favorites / ai-agent / troubleshooting / build / renderers / data-and-privacy`
  补齐缺失章节（以前明显比中文少）；
- `docs/zh|en/ai-tools.md` 补全 **51 个工具**清单，与代码逐一核对；
- 去掉用户文档里的内部版本号（27.9.0 / 28.0.x，那些版本用户从没见过）；
- 索引标题与正文 H1 对齐 33 处；
- 资产名修正：`launcherVersionFileTag` 只取版本号数字部分，避免 `ZyNova-28.1.0.LTS.apk` 这种名字。

### 被删掉的东西（别再加回来）
- `tools/check_docs.py` 与 `.github/workflows/docs_check.yml`（文档自检脚本 + CI）——维护者要求删除。
  文档规则仍在 [`AGENTS.md`](../AGENTS.md) 第五节，检查命令也留在那儿。

### 下次发版要做的
已转到 Issue 跟踪，不在文档里维护清单：<https://github.com/zzy89216-gif/ZyNova/issues/50>。
一句话：**下次打 APK 时，把官方 X 和项目邮箱写进「关于页」**。

---

## 28.2.3（预发行版）：内置音乐播放器 + 下载 / 删除链路加固 ✨

> 本轮修 8 个议题（#68 #69 #70 #71 #72 #73 #74 #76），新增内置音乐播放器（#77 MVP），并修 AI 联网搜索。
> 音乐播放器是**新增模块**，下面这份接线说明别丢；它没有 media session，别把「锁屏 / 蓝牙媒体键」写进文档。

**一、新增：内置音乐播放器（#77）**

- 入口：顶栏胶囊第 8 个「音乐」→ `NormalNavKey.Music` → `MusicScreen`；游戏内启动器菜单右栏「音乐」→
  `MusicPlayerDialog`（弹层，不退出游戏），两边共用 `MusicPlayerController` 单例。
- 曲库：`game/music/MusicLibrary.kt` 把导入的文件复制进 `filesDir/music`（先写 `<name>.part` 再改名，
  同名自动加后缀）；支持 mp3 / m4a / m4b / aac / flac / ogg / oga / opus / wav / weba / 3gp / mp4。
- 播放：`MusicPlayerController`（AndroidX Media3 ExoPlayer，**所有公开方法必须主线程调用**）+
  `MusicPreferences`（MMKV 记住上次曲目与进度）；播完自动下一首（列表循环），暂停时切歌只换不开播。
- 后台：`MusicService` 前台服务 + `MusicNotification`（上一首 / 播放暂停 / 下一首，划掉通知 = 停止）；
  音频焦点被抢 → 暂停让位；`becoming-noisy` → 拔耳机暂停。
- 游戏内面板：`MusicRemotePanel` 通过 MMKV 跨进程快照（`music.state.*`，500ms 刷新）显示状态，可切歌 / 拖进度；
  导入与删除只回启动器「音乐」页做。
- UI 文案在 `res/values/strings_283_music.xml` 与 `values-zh-rCN/strings_283_music.xml`（新 key 集中放这里）。

**二、下载 / 安装链路（#72 #73）**

- 安装全程写 journal；进程被杀后下次启动做安全恢复（半成品清理 / 覆盖安装回滚 / 整合包残留清理并提示重装）。
- 资源文件先写 `.part` 再 rename，不再留半个 jar；修 `onStart` 异常导致的崩溃与永久「安装中」。
- 安装成功、整合包命名、权限提醒等弹窗改到全局层，不再依赖 `DownloadScreen` 的 composition。

**三、删除版本（#74）**

- 先扫描统计文件数 / 总大小，再逐文件删；进度是**确定值**（百分比 / 文件数 / 已删与总大小 / 当前文件），可取消。
- 开删前把实例挪进隐藏临时目录，取消时尽量 rename 回原路径；实现在
  `VersionsManageElements.DeleteVersionProgressDialog`，任务挂在 `VersionsManager` 自己的作用域上。

**四、其他**

- 关于页更名「关于与插件」（`settings_tab_info_about` 中 / 英 / 繁三套），四颗按钮等宽等高、右边缘对齐。
- 多人联机页标题改为「多人联机」。
- 收藏页顶部切换条去掉裸 `TabRow`，改用玻璃 / 胶囊样式，刷新按钮同套。
- AI 联网搜索：`AISearchEngine` / `WebTools` 失败可见化（写明原因 + 兜底 DuckDuckGo），`AIConfigTools` 支持
  改搜索引擎与搜索 Key。

---

## 28.2.2（预发行版）：Ironized Zink 满血恢复 + 自动渲染器设备能力优化 🔧

> 撤销 27.9.0 对 Zink 的移除（维护者要求重新内置）。**只恢复 Zink**，
> MobileGlues / LTW / 收藏 / 导出 / 崩溃分析等 27.9.0 的其它改动保持原样，不做反向还原。

**一、恢复的文件与二进制**

- `libs/kopper-zink-release.aar`（16,002,238 B；通过 build.gradle.kts 已有的
  `fileTree("libs", include = ["*.jar", "*.aar"])` 自动打包，不需要单独写依赖）
- `game/renderer/ironizedzink/IronizedZinkConfig.kt`（230 行）与
  `IronizedZinkSettings.kt`（68 行）
- `game/renderer/renderers/IronizedZinkRenderer.kt`（77 行）
- `ui/screens/content/settings/IronizedZinkConfigCards.kt`（218 行）
- `assets/licenses/ironized-zink-CREDITS.md`、`res/raw/ironized_zink_license.txt`、
  `res/raw/mesa_licenses.txt`
- 两份 `THIRD_PARTY_NOTICES.md` 加回 2.4 Ironized Zink / 2.5 Mesa（Zink + Kopper）条目

**二、共享文件接线**

- `Renderers.init()`：`addRenderers(MobileGlues, IronizedZink, GL4ES)` + 单独的 LTW
- `AutoRenderer`：偏好顺序 **MobileGlues → GL4ES → Ironized Zink**，并为每项加设备能力门槛
  （MobileGlues 需 GLES 3.2+、Ironized Zink 需 Vulkan；探测失败时退回「版本兼容的第一个」）
- `RendererVersions`：`IRONIZED_ZINK = "1.1.0"`（官方 tag `v1.1.0`，commit `88f7c202`）
- `AllSettings`：恢复 14 个 `ironizedZink*` 键（默认值 = 上游 Default 预设）
- `GameLauncher.setRendererEnv()`：Ironized Zink 不再被通用 Mesa 兜底值覆盖
- `NormalNavKey.Settings.RendererAdvancedZink` + SettingsScreen 路由 +
  `IronizedZinkAdvancedSettingsScreen` 恢复独立参数页
- `AdvancedSettingsScreen`：渲染器分组新增 Ironized Zink 入口卡（与渲染设置页等价）
- `RendererSettingsScreen`：选中 Zink 时本页直接展开配置卡；Vulkan 驱动 /
  「使用系统 Vulkan 驱动」（Adreno 警告）/ Zink VSync 恢复
- `values/` + `values-zh-rCN/`：补齐 Ironized Zink 文案，并更新自动顺序说明

**三、议题 #13（预设把 OpenGL 版本锁死 4.6）修复**

- `applyIronizedZinkPreset()` **不再写** `ironizedZinkGlVersion`：预设只写其它 12 个参数
- OpenGL 版本成为完全独立的设置，直接写入 `MESA_GL_VERSION_OVERRIDE`
- 可选版本从 4 档扩到 3.3 / 3.4 / 4.0–4.6 共 9 档，`glslFor()` 同步补齐
- 预设命中判定改为忽略 GL 版本（`matchesIgnoringGlVersion`），
  「Default + 3.3」仍显示命中 Default，而不是「已自定义」
- UI 摘要明确写出「预设只改其它开关，GL 版本不会被预设改写」

## 插件系统（实验性，2026-12-24，28.7.6 测试版首发、28.7.10 当时为最新测试版（现最新测试版 28.8.4））

- 形态：独立安装的扩展 APP，**自己进程运行**；宿主绑定插件 Service
  （intent-filter `com.zynova.plugin.EXTENSION`），Messenger + Bundle 通信，
  协议常量唯一定义在 `com.zynova.plugin.api.ZyNovaPluginApi`。
- 能力面：主页卡片（声明式，点击转发）、主题颜色覆盖、独立全屏页面
  （`com.zynova.plugin.EXTENSION_PAGE`）、事件订阅（game_launched /
  game_exited / instance_changed / download_finished）、非敏感状态
  （当前实例 / MC 版本 / 是否已登录布尔 / 最近世界名）、代办动作
  （launch_instance / open_settings / open_plugin_page，宿主执行）。
- 安全红线：账号令牌、AI API Key、签名永不进入接口；插件读不到宿主
  私有目录；每条连接消息归属由连接决定，防冒充。删除了早期同进程
  DexClassLoader 方案与中央审核名单，不要加回。
- 启用门槛：无中央审核。警告弹窗 + BiometricPrompt DEVICE_CREDENTIAL
  锁屏验密（androidx.biometric 1.1.0）；批准绑定签名 SHA-256 指纹，
  签名变化重新验密；未设锁屏密码明确提示、不可启用。
- 代码：`modules/ZyNova/ZalithLauncher/java/com/movtery/zalithlauncher/plugin/`
  （Discovery/Manager/Registry/TrustStore/Auth/Models）+ 管理页
  `ui/screens/content/settings/PluginSettingsScreen.kt`（设置左侧栏「插件」）
  + 主页卡片区 `CardHomePage.PluginCardsSection` + 主题接入 `Theme.kt`。
- 文档 `docs/zh|en/plugin.md`（中英成对，现各 86 篇），示例 `examples/plugin-sample/`
  （不纳入主构建）。README 中英已加一行，23 语言介绍页未同步。
- 文档口径对齐（2026-12-24 全面审查低危·文档一致性）：能力按
  `CAPABILITIES` 声明门控（home_card/theme/page/events，未声明拒绝或
  丢弃）；game_launched 只覆盖主界面正常启动入口与插件代办
  launch_instance、提交启动请求后即发（不代表启动成功），快速加入
  服务器 / 存档与主页卡片 launch_game 不发；协议文档补 2002 注销
  卡片、Bundle 类型与字段上限截断、open_settings target 清单
  （basic/game/renderer/network/ai/advanced/plugins/about）、2005
  订阅全量替换语义；限流超限静默丢弃无回执、只有代办 2007 回
  1005 说明原因；1006 禁用通知只在已连接时送达、重连中不送达；
  FAQ 补 API_VERSION 必填。工坊：基线按 packageName 比对（非同名
  文件）、维护者不只看绿灯（截图/测试证据必填）、下架只移目录
  不停用已安装且 CDN 缓存有延迟、PR 模板需 ?template=plugin_listing.md
  直达、字段硬限制（name≤40/description≤120/author≤40/APK≤200MB 等）
  已写进 plugins/README。模组与启动器同信任域已写进
  docs/zh|en/data-and-privacy.md 与 install-mod.md。插件实验性标注保留。
- 事件钩子：game_launched（MainActivity 两处启动入口）、instance_changed
  （PluginManager 监听 VersionsManager）、game_exited（GameLauncher.onExit
  包装层）、download_finished（游戏 / 整合包安装成功回调）均已接。
- 未验证：真机绑定 / 验密 / 卡片点击 / 主题覆盖 / 事件分发。
- 连接稳定性（2026-12-24 真机反馈修复）：插件进程后台被杀断开时不改启用意愿、开关保持开、状态「重连中」，退避 2/5/15/30s 自动重连（回前台/刷新立即重试，宿主进程重启按持久化启用意愿恢复），断开期间保留卡片/主题防闪烁、重连 HELLO 后插件重注册覆盖；绑定 BIND_AUTO_CREATE|BIND_IMPORTANT，不做前台服务保活。管理页卡片不再展示能力/签名指纹，改展示 meta-data `com.zynova.plugin.DESCRIPTION` 一句话简介（未声明显示「暂无简介」）。
- 插件页实时同步与布局（2026-12-24 真机反馈，随 28.7.7 预发行）：包安装/卸载/更新广播（PACKAGE_ADDED/REMOVED/REPLACED/FULLY_REMOVED）+ 回前台 ON_RESUME 自动刷新已安装列表、工坊上架列表与已安装/可更新状态，不用退出重进；真卸载（非更新替换）连批准/启用记录、连接、卡片与主题一并清理，宿主不在时被卸载的也在 initialize 时按包不存在清记录。布局改版：删大页签栏，默认已安装列表，左上角「插件工坊」小玻璃卡片（带已上架数量）点进工坊子页面（带返回与系统返回拦截），空状态引导点工坊卡片。已安装卡片加「卸载」错误色文字按钮，直接调系统卸载（ACTION_DELETE，系统确认框），不自制二次弹窗。玻璃卡全局统一：插件页卡片/工坊入口与全局同为 BackgroundCard，樱花联机 NoticeCard 由整块不透明 secondaryContainer 改 BackgroundCard；保留例外：下载小标签 secondaryContainer、红石公网地址 primaryContainer 强调块、文件管理器自有调色板、错误页 surfaceContainer（可读性），均为小面积/强调/独立场景。未真机验证：广播实时刷新、系统卸载全流程、工坊子页面返回、玻璃卡观感。
- 插件工坊（2026-12-24，随 28.7.6 测试版发布；同日改一插件一 JSON）：
  仓库 `plugins/listings/<插件名>.json` 一个插件一个记录文件（文件名=
  name，插件名禁文件名非法字符），作者 PR 新增自己那个文件上架、改文件
  更新、删文件下架（APK 放作者自己 Release）；旧单文件 `plugins/index.json`
  已删除，旧版启动器（28.7.6/28.7.7）工坊拉旧路径 404，须更新新版；
  `.github/workflows/plugin_index_check.yml` + `check_plugin_index.py`
  自动校验字段/文件名=name/包名不重复/直链 https 可达/下载 APK 核对包名与签名
  指纹，结果评论 PR；PR 模板 `.github/PULL_REQUEST_TEMPLATE/`，
  CODEOWNERS 指定维护者评审 `plugins/`。启动器内设置→插件左上角「插件
  工坊」小卡片进子页面拉列表（GitHub API contents 列目录+raw 逐个拉文件
  为主源，jsDelivr 数据接口列文件+CDN 为回退，中文文件名 URL 编码，
  GitHub 限流 403 自动切回退；单文件失败跳过、全部失败才报错），
  下载校验包名+指纹一致
  才调系统安装器（REQUEST_INSTALL_PACKAGES + FileProvider），
  已安装/可更新按 versionCode 比对；启用仍走警告+锁屏验密。
  代码 `plugin/PluginWorkshop.kt` + 管理页工坊子页面。未验证：真机
  拉列表/下载/校验/安装全链路（已有官方示例条目「测试插件（官方示例）」可测）。
- 联机文档补齐（2026-12-24）：新增 `docs/zh|en/pcl.md` 与 `docs/zh|en/hongshi.md`（实验性、未双端真机验证），四种联机（陶瓦/PCL/红石/樱花）文档齐全，索引与篇数计数同步为各 81 篇。

## 维护者手册：插件工坊 PR 怎么处理（照着做）

有人提交工坊 PR（新增/改 `plugins/listings/<插件名>.json`）时，维护者只做三步：

### 第一步：看 CI 校验绿没绿

- PR 页面底部找 **Plugin Index Check**，结果也会自动评论在 PR 里。
- **红了不用管**：在 PR 里留言让作者按日志改（字段缺失、直链不可达、
  包名/指纹与 APK 不一致、直链不是 GitHub Release、已有条目指纹
  变化未放行等），作者改完推同一分支会自动重跑。不要替作者改索引。
- **绿了**再进第二步。注意：CI 绿只证明「索引与 APK 对得上」，
  不证明插件功能真实、不好用——那是第二步扫的。

### 第二步：扫内容三样

1. **名称简介是否真实**：看 PR 模板里的截图与测试证据（机型、系统、
   ZyNova 版本、启用结果），与 `description` 对不对得上；冒充官方、
   仿冒其他插件名称图标的直接关 PR。
2. **作者仓库与 Release 是否对应**：`downloadUrl` 的 GitHub 仓库应与
   PR 作者或其声明的仓库一致，Release 里的 APK 就是索引这条；
   仓库是新建空壳、Release 与插件无关的要警惕。
3. **有无索取账号密钥违规**：简介、截图、PR 说明里出现索取微软账号、
   令牌、AI API Key 的，一律关 PR 并说明原因（接口本身不提供，
   索取即违规）。

### 第三步：合并

- 三样没问题就合并。合并后用户侧效果：启动器工坊刷新列表即可看到
  新插件，下载时启动器校验包名+指纹一致才调系统安装器，启用仍需
  警告 + 锁屏验密。维护者不需要发新版启动器。
- 合并前确认 PR 只新增/改了作者自己那一个记录文件，文件名与 `name`
  一致，没动别人的文件。

### 有问题怎么处理

- **小问题**（简介夸大、截图缺失、字段写错）：PR 里留言让改，
  作者改完 CI 重跑，绿了再合并。
- **大问题**（投毒、冒充、索取密钥、直链偷换）：直接关 PR 并说明原因，
  不要合并后再处理。
- **已上架下架**：直接删 `plugins/listings/` 里该插件的记录文件并推送
  （维护者直推不受分支保护影响）；用户侧刷新工坊后该插件消失，
  已安装的不停用、不卸载、不撤销批准；目录经 GitHub 与 jsDelivr
  CDN 缓存分发，下架后短时间内个别用户可能仍看到旧条目。
  作者修复后可重新提 PR。

### 插件更新 PR 怎么看

- 正常更新：只变 `versionName` / `versionCode`（必须递增）/
  `downloadUrl`，**指纹不变**。CI 绿 + 扫一眼更新说明即可合并。
- **指纹变了要警惕**：CI 默认拦截已有条目指纹变化。先看作者在 PR
  备注里有没有显式说明换签名原因（丢密钥、换主体等），再核对新 APK
  实际签名与新指纹一致、仓库还是原来那个；确认无误后给 PR 加
  `🔏签名变更已批准` 标签，CI 重跑放行再合并。说不清原因的关 PR。
  换签名后老用户启用时要重新警告 + 锁屏验密，属正常现象。

### 开发者怎么做插件（四步摘要）

1. **复制示例工程**：`examples/plugin-sample/` 整个复制改名，
   协议常量文件 `ZyNovaPlugin.kt` 已附在示例里，不依赖宿主类。
2. **manifest 声明**：exported Service + intent-filter
   `com.zynova.plugin.EXTENSION` + meta-data API 版本/能力；
   可选 exported Activity + `com.zynova.plugin.EXTENSION_PAGE` 做全屏页。
3. **协议消息**：宿主绑定后发 1001（replyTo 为宿主 Messenger），
   插件回 2001 卡片 / 2002 注销卡片 / 2003 主题 / 2005 订阅事件（全量替换）/ 2006 查状态 /
   2007 代办动作 / 2008 日志；宿主推 1002 点击 / 1003 事件 /
   1004 状态 / 1005 动作结果 / 1006 禁用。
4. **打包发布与上架**：固定签名编译 APK，发到自己仓库 Release，
   fork 本仓库往 `plugins/listings/` 新增 `<插件名>.json` 提 PR（见上）。

完整协议、字段与安全边界见 `docs/zh/plugin.md`；上架字段格式见
`plugins/README.md`。

### 分支保护规则（2026-12-24 已开启）

main 分支保护：必须经 PR 合并、至少 1 个批准、CODEOWNERS 评审
（`plugins/` 归维护者）、旧批准在新推送后失效、Commit Check 必过
且分支须与 main 同步、评论全解决才能合并、禁强推、禁删分支。
管理员可绕过，维护者直推 main 不受影响；外部贡献者与工坊 PR
走完整流程。改保护规则在 GitHub 仓库 Settings → Branches。

**所有分支都不删（维护者 2026-12-24 定）**：本地与远端、已合并的、
工坊 PR 的分支（如 `workshop/sample-plugin`）一律保留，合并后不清理、
不建议删。旧「测试分支用完即删」做法已废止。

### 插件安全审计结论（2026-12-24）

- IPC 输入校验：卡片 ID 字符集+长度、标题/副标题/日志/实例/目标
  长度上限、颜色 32 位 ARGB 范围、每插件卡片上限 8、事件与动作
  白名单、未知消息忽略。全部消息限流 60 条/10 秒/插件。
- 事件隔离：订阅只接受协议四类事件，分发只推订阅者。
- 代办授权：白名单三动作 + 2 秒最小间隔 + 相同动作 5 秒去重；
  启动实例过未成年时间锁、游戏运行中只切回不重复启动；
  open_settings 目标白名单。启动实例不另加用户确认弹窗——启用插件
  本身已过警告+锁屏验密，且动作有节流与时间锁；残留风险是已启用
  插件可在用户不知情时拉起游戏，靠禁用插件解决，文档已写明。
- 生命周期：Binder 死亡回调 + onBindingDied/onNullBinding 清理
  卡片/主题/订阅，解绑撤销全部注册，重复 enable 幂等。
- 工坊供应链：CI 校验指纹与 APK 一致 + 已有条目指纹变更默认拦截
  （维护者标签放行）+ 直链只许 GitHub Release + CODEOWNERS 评审
  + 分支保护。残留风险：作者仓库被盗后发恶意新版（指纹不变时 CI
  拦不住），靠维护者扫更新说明与用户侧启用验密兜底。

## 代码拆分三类文件使用指南（照着做）

modules 层三类目录（2026-12-26 现状，清单见 `meta/CODE_PROVENANCE.md`）：

| 类别 | 路径 | 数量 | 是什么 |
|---|---|---|---|
| 原创新增 | `modules/ZyNova/` | 334 | ZyNova 自己写的新代码，上游无对应文件 |
| 上游修改 | `modules/ZalithLauncher2-Modified/` | 744 | 基于上游 ZalithLauncher2 对应文件改过（含仅文件头/品牌差异） |
| 上游原样 | `modules/ZalithLauncher2-Original/` | 82 | 与上游对应文件内容一致（除 Provenance 头） |

合计 1160 个 .kt/.java（含单测目录）。类别目录内按模块归属分子目录
（如 `modules/ZyNova/ZalithLauncher/java/<包路径>`），包名不变，
Gradle 源集已指向三类目录。资源、原生库、jar/aar 等非源码仍在
各模块 `src/main/` 下，不进三类目录。

### 怎么判断一个文件属于哪类

看文件头第一段 `Provenance:` 行，三种写法：

- `Provenance: ZyNova （原创新增）` → 原创新增，版权 ZyNova contributors，
  GPL-3.0 + 第七条附加条款。
- `Provenance: ZalithLauncher2-Modified （上游修改）` → 上游修改，
  上游部分版权归上游作者、GPL-3.0；ZyNova 修改部分 GPL-3.0 +
  第七条附加条款。文件头另注改动说明或「详见 git 历史」。
- `Provenance: ZalithLauncher2-Original （上游原样）` → 上游原样，
  版权上游作者，GPL-3.0，**ZyNova 附加条款不适用于该文件**。

判断依据是与上游仓库对应路径文件逐个比对：无对应文件=原创，
内容一致=原样，内容不同=修改。拿不准时查 `meta/CODE_PROVENANCE.md`
清单，或与上游对应文件 diff。

### 新增文件放哪类

- **新功能、新文件**（上游没有的）：放 `modules/ZyNova/<模块>/...`，
  带原创新增文件头（照抄同类文件头，改 Source 说明）。
- **改上游已有文件**：文件已经在 Modified 里就直接改；
  文件在 Original 里，见下条。
- 不要把新文件放进 Modified/Original 冒充上游文件，也不要把
  上游文件复制进 ZyNova 目录改名使用——归属会乱，许可证口径会错。

### 改上游文件时怎么处理

1. 文件在 **Modified**：直接改，文件头保持上游修改写法；
   改动较大时在文件头 Changes 处补一句说明。
2. 文件在 **Original**：一旦改动就不再是原样——把文件**移到**
   `modules/ZalithLauncher2-Modified/` 下对应模块与包路径，
   文件头改成上游修改写法（Source/版权/许可证三行一起改，
   照抄 Modified 同类文件头），Original 目录里删掉原文件。
3. 移完同步计数：`meta/CODE_PROVENANCE.md` 清单里把该文件从
   Original 节移到 Modified 节，更新三类数量与合计；
   HANDOFF 双份里写的数量一并改（冲突以主交接为准）。
4. 包名与类名不要改，Gradle 源集自动覆盖三类目录，不用改构建脚本。

### 合上游更新时怎么操作

1. **Original**：上游对应文件直接替换进来（保留 Provenance 头），
   替换后仍与上游一致就留在 Original；上游删了的文件同步删除，
   计数与清单更新。
2. **Modified**：逐个文件三方合并（上游新版 / 我们的修改 / 旧上游），
   冲突逐个解；解完确认 ZyNova 的改动还在、文件头仍是上游修改写法。
   上游新增文件若要引入：原样引入放 Original，引入后要改的放 Modified。
3. **ZyNova**：原创代码不受上游更新影响，只需检查它调用的上游
   接口有没有变（编译与单测会报）。
4. 合完跑 Code Check + 单测，真机冒烟后再发版；计数与
   `meta/CODE_PROVENANCE.md` 清单同步到合并后现状。

### 许可证归属与署名要求

- 原创文件：GPL-3.0 + 第七条附加条款，商标保留（TRADEMARK.md）。
- 上游原样文件：GPL-3.0，附加条款不适用，不要给它加上附加条款声明。
- 上游修改文件：上游部分 GPL-3.0、ZyNova 修改部分 GPL-3.0 +
  附加条款；保留上游原文件头与作者署名，不要删。
- 新增文件必须带对应类别文件头；没有文件头的源码不要提交。

### 发版前检查清单（代码分类相关）

- [ ] 三类数量与 `meta/CODE_PROVENANCE.md` 清单一致
      （`find modules/<类别> -name '*.kt' -o -name '*.java' | wc -l` 逐类核）
- [ ] 每个 .kt/.java 都有 Provenance 文件头且类别与所在目录一致
- [ ] Original 目录里没有被改过的文件（改过的已移 Modified）
- [ ] HANDOFF 双份、AGENTS 里写的数量口径与现状一致
- [ ] CI 全绿（Code/Docs/Commit Check，必要时 Build APK）

## 全 APK 首界面自定义 + 工坊源链 + 公告系统（2026-12-24，已随 28.7.10 测试版发布）

> 状态更新（2026-12-24 晚）：本节能力已合并 main 并随 28.7.10
> 测试版创建发行版（目标提交 187bd06f，正式版 28.7.5 不含）；
> 以下为开发期记录，口径冲突以本注与顶部版本基线为准。
> 开发期状态：以下全部在本地分支 `feature/custom-home-workshop`
> （基于 main `0f3563c`，小步提交 `08cf799` 工坊源链、`5a50532`
> JSON DSL+shell、`c90373d` home_layout 协议、`299e8f4` Python
> 切片、`bae6616` 全 APK 对齐护栏、`26ca9c0` 公告系统、
> `3083884` 公告 HTML/字体），**未推送、未合并 main、未发版**，
> 等维护者点头（已点头合并发版）。对外文案标注「28.7.10 测试版起（实验性）」。
> 开发期本机无 Java/Android SDK，Gradle 编译与单测当时未运行
> （发版前云端 Code Check 已绿），当时只做了静态审查、Python 执行器实跑、
> 模板 JSON 解析、工坊索引/公告校验脚本、官网构建（通过，
> dist 含 announcement.json 与 plugins/index.json）。
> 真机验证清单见本节末尾，不要把未验证写成已完成。
> 所有分支永不删，包括本分支与文档分支。

### 本轮定死的决定（不要再漂移）

1. **插件全部 APK 一种形态**：工坊只上架 APK，取消 json_home /
   python_home 独立上架类型，汇总索引与 CI 只校验 APK 记录
   （包名、版本、签名指纹、下载直链）。JSON DSL 与 Python 不取消，
   定位为 **APK 插件内部生成首界面的两种开发写法**；本地粘贴
   JSON/Python 只作开发预览调试，正式分发打包 APK 走工坊。
   `python_home` 能力仅官方 Python 支持插件当本地预览运行时专用，
   普通插件内嵌 Python 用 `home_layout` 能力。
2. **只开放首界面**：主页布局、侧边栏位置与导航排序、启动按钮、
   顶栏、背景可改；下载、设置等二级页面一律不开，DSL/Python/
   编程模式都改不了，导航只能跳转。外壳只在首界面生效，
   进二级页面恢复官方布局。护栏：设置入口不能全藏（自动保留+
   人话警告）、home_only 无启动动作警告、坏布局保持上次好布局
   或默认、连续 3 次坏布局熔断提示更新/禁用、长按空白/禁用恢复。
3. **DSL 表面简单、引擎内部可复杂**：JSON 顶层
   name/background/shell/layout；组件
   title/text/clock/button/row/column/grid/card/recent/instances/
   favorites/search/spacer/divider/image/progress/canvas/tabs；
   动作 launch_recent/launch_instance/open_instances/open_download/
   open_settings/open_plugin_page/refresh/plugin_callback；
   变量 {{version}}/{{instance_count}}/{{recent_name}}；
   showWhen always/has_recent/has_instances/has_favorites。
   shell.sidebar.position=left/right/top/bottom/hidden、items 可排序
   增删混自定义按钮带 badge；launchButton.position=
   bottom_right/bottom_left/bottom_center/sidebar/home_only，
   带 longPressItems 长按菜单；topBar.show/title/actions；
   background/backgroundImage/backgroundDim/backgroundBlur。
   内置六套预设：极简启动页、游戏库、左侧栏经典、右侧栏、
   底部导航、极简无侧栏。限额 256KB/200 节点/8 层/容器 50/
   文本 500/图片只许 https，报错人话指出字段路径。
4. **编程模式 = 独立进程协议扩展**：插件声明 `home_layout`
   （别名 `home` 归一），宿主 HELLO 后与刷新时发
   MSG_REQUEST_HOME_LAYOUT(1007，声明 state 附 ctx_json 非敏感数据），
   插件以 MSG_REGISTER_HOME_LAYOUT(2009) 回 shell+layout JSON，
   按钮 MSG_HOME_LAYOUT_BUTTON(1008) 回调，2010 清除。
   绝不真内存注入，代码不进宿主进程，令牌/密钥不进协议。
   代办动作增量扩展 launch_recent/open_instances/open_download
   （actions 门控+节流不变）；注意布局动作 open_plugin_page 打开
   设置插件页，代办动作 open_plugin_page 打开插件自己的页面。
5. **Python 路线：解释器不进主包**。官方支持插件独立 APK 内置
   Chaquopy CPython 3.12（arm64 约 +15~25MB 只进插件包，未实测），
   主包零增长、签名升级不变；模板工程
   `examples/python-home-support/` 双模式：1009 当本地预览运行时，
   assets/home.py 存在时响应 1007 当内嵌分发插件。
   API `from zynova import home, ui`：sidebar/launch_button/top_bar/
   background/page/on_click/launch/launch_recent/open_*/toast
   （仅本地预览）/refresh/store.get/set；ui 组件与 JSON 同构。
   ctx：greeting/version/instances(id/name/version/loader/
   last_played)/recent(≤12)/favorites(≤50)/download
   （首版非实时，恒 active=false progress=0，不要编进度）。
   沙箱：独立进程、无令牌密钥、默认无文件无网络、import 标准库
   子集白名单（math/random/json/time/datetime/collections/
   itertools/re/statistics/calendar/string/textwrap）、
   联网本地预览须 `# zynova: network` 单独警告验密、内嵌分发须
   清单 INTERNET+简介明说+模板开关；步数限额 200 万、宿主 5 秒
   看门狗、报错带行号、store 64KB。带原生代码 pip 包不支持。
   Chaquopy 真机集成未验证，包体为估算。
6. **工坊源链修复**：旧回退 data.jsdelivr.com 数据接口因仓库超
   50MB 恒 403 等于没回退，已移除。投稿不变（一插件一个
   plugins/listings/<名>.json）；`build_plugin_index.py` 生成汇总
   `plugins/index.json` + `website/public/plugins/index.json`
   两份一致，官网构建自动刷新随双站发布，CI push 一致性检查。
   客户端源链：pages.dev → GitHub Pages → jsDelivr 单文件 →
   raw → GitHub API 列目录兜底；每条记录原校验全保留
   （文件名=name、包名/版本/指纹、downloadUrl 只许 Release 直链、
   homepage 只许 https、去重、上限 200，坏记录跳过）；
   成功落本地缓存，全源失败展示缓存并明示可能不是最新，
   报错带各源名称与原因。
7. **文档推 GitHub 口径**：最详细文档走 docs-only 独立 worktree
   基于 origin/main 提交 `e0753b6`+`f482d79`（分支 docs/plugin-home-detailed，
   16+3 文件：zh/en custom-home 改写、新增 custom-home-python/
   plugin-development/announcement、plugin.md 同步、索引篇数
   81→84、check_docs 计数同步），中文最详细、英文核心，
   开头标注 28.7.10 测试版起（实验性）、正式版 28.7.5 不含。
   （开发期推送 main 曾因 HTTPS 认证失败阻塞，其后已推送合并，
   功能代码随 28.7.10 进 main。）文档现中英成对 86 篇。
   文档内 JSON 完整示例可解析、Python 完整示例经桌面执行器实跑。

### 插件仓库命名规范（2026-12-24 定，CI 已落校验）

插件仓库只能叫 `zynova-(作者名)-(名称)`：全小写，只许
a-z、0-9、连字符；作者段 = 作者 GitHub 用户名小写，必须与
downloadUrl 的 owner 一致；名称段英文 kebab-case slug，
不用中文/空格/下划线/大写。例 `zynova-alice-weather-home`。
作者段 official 保留维护者官方插件，他人冒用 CI 拦截。
显示名仍可中文。工坊 CI（check_plugin_index.py
repo_name_problem）校验 downloadUrl 仓库名，不符合打回并
人话说明改名方法。28.7.11 工坊清空 0 条后无历史例外，
原存量示例的历史警告口径已随条目下架一并移除，所有条目一律按规范拦截。
文档口径：docs/zh/plugin-development.md 命名规范节、
plugins/README.md、docs/en/plugin-development.md 同步。


### 公告系统完整教程（维护者照着做）

公告源是仓库根目录 `announcement.json` 一个可编辑文件，
初始模板 `enabled=false` 一上线不弹。改公告只改它，再把同一份
复制到 `website/public/announcement.json`（官网构建也会从根目录
复制覆盖，但仓库两份须一致，CI `check_announcement.py` 在 push
时校验字段/长度/https/时间格式/危险标记/两份一致）。
提交推送 main 后官网与镜像自动发布，客户端下次打开异步拉到。

字段全表（与 docs/zh/announcement.md、客户端解析、CI 校验三处一致）：

| 字段 | 必填 | 说明 |
|---|---|---|
| `id` | 是 | `[A-Za-z0-9._-]{1,64}`，建议带日期。发新公告必须换没用过的 id，尤其 once：旧 id 被忽略过永不再弹，改内容不换 id 等于没发 |
| `enabled` | 是 | true 才弹；false 停用。紧急停用改 false 推送，CDN 缓存过期前旧公告可能多停留 |
| `mode` | 否 | `once` 默认只弹一次；`always` 每次打开都弹，务必设 endsAt 或事后停用，别滥用 |
| `title` | 是 | 纯文本 1–80 字 |
| `body` | 是 | 1–16000 字，纯文本或 HTML 子集；纯文本换行 `\n` 分段 |
| `buttonText` | 否 | 链接按钮文字 ≤24 字；无 buttonUrl 不显示按钮，无文字默认「查看详情」 |
| `buttonUrl` | 否 | 只许 https、≤2048 字；点击打开浏览器并关闭（once 记已读） |
| `startsAt`/`endsAt` | 否 | 空=不限；ISO-8601 带时区如 `2026-12-25T00:00:00+08:00` 或 epoch 毫秒。窗口外不弹 |
| `minVersionCode`/`maxVersionCode` | 否 | 0=不限；版本窗口外不弹。只给旧版发提醒用 max |
| `font` | 否 | `{family,url,sha256}` 或 null，见特殊字体 |

两种模式与关闭语义（用户明确要求点空白处直接退出）：
弹窗外空白区域点击关闭，返回键同样关闭。always：空白/返回键/
「关闭」只关本次不记已读，下次打开再弹。once：「忽略」「知道了」
空白、返回键、链接按钮任一都按 id 记本地已读（SharedPreferences，
最多 100 个 id，清应用数据重置），永不再弹，换新 id 才算新公告。
首次引导/迁移完成前不弹。启动后异步拉取不阻塞首屏，
源链同工坊（pages.dev→GitHub Pages→jsDelivr 单文件→raw→
GitHub API 兜底，单源连接 5s/读 8s/总 12s），成功落缓存
`announcement-cache.json`，全源失败用缓存评估（仍过
enabled/窗口/已读过滤），无缓存静默不弹，绝不卡首屏不报错。
离线/always 用户可能看到缓存旧公告，停用后缓存过期前可能多弹，
重要公告提前设 endsAt。

HTML 子集（原生解析渲染，不用 WebView 无脚本面；纯文本兼容）：
标签 p/div/br、b/strong、i/em、u、s、span、font(color/face/
size 1–7)、h1/h2/h3(26/22/18sp)、ul/ol/li、a(href 只许 https，
非 https 只剩文字)、img(src 只许 https、alt 说明、全宽限高
240dp、失败占位)、blockquote(左缩进)、code、pre(等宽保留
空格)、hr。style 白名单八属性：color、background-color
（#RRGGBB/#AARRGGBB/rgb()/常用英文色名）、font-size（钳制
10–40sp）、font-family、font-weight（bold/normal/100–900）、
font-style、text-align、line-height（钳制 14–64sp）；
定位/动画/变换等其余 CSS 丢弃。净化：script/iframe/object/
embed/form/input/textarea/select/button/style/svg/video/audio/
canvas 等危险标签连内容剥离，未知标签只剥标签留文字；
on* 事件与非白名单属性（只收 href/src/alt/style/color/face/
size）丢弃；javascript:/data:/http 链接图片不可点不加载；
实体正常解码。内容盖不住弹窗、伪造不了系统弹窗，
标题按钮区在内容之外。CI 先拦截危险标记，客户端净化第二道。

特殊字体：font-family 可填系统名 sans-serif/serif/monospace/
cursive（font 标签 face 同理）；自定义字体公告带
`font:{family,url,sha256}`，url 只许 https 的 ttf/otf/woff2，
body 里 `font-family:<family>` 引用。客户端下载限 8MB、
sha256 必须一致（本地 `sha256sum 字体文件` 算）、按哈希本地
缓存 `announcement-fonts/`、失败/校验不过/机型加载不了
（woff2 部分机型不支持）回退系统字体，公告照常弹。
font 字段写错只忽略字体不吞公告。字体版权自负。

发布流程：换新 id→写 title/body→选 mode→设窗口→enabled=true→
本地跑 `python3 .github/scripts/check_announcement.py`→复制到
website/public→提交推送 main→等官网构建→真机打开验证弹不弹、
空白能不能关、链接/图片/字体对不对。停用：enabled=false 推送
（或等 endsAt）。改已发 once 内容必须换 id；always 改内容
不换 id 下次打开即新内容。排错：enabled 是否 true、id 是否被
忽略过、时间窗口时区、版本窗口、两份文件一致、官网构建完成、
镜像缓存刷新、body 超长、buttonUrl https、字体 sha256 真值。

完整示例五份（字段与 docs 公告页一致，图片/字体地址与哈希为
占位，正式发换真实值并跑校验）：

纯文本 once 版：

```json
{
  "id": "2026-12-27-plain", "enabled": true, "mode": "once",
  "title": "更新说明",
  "body": "这一版修了工坊拉取失败的问题。\n点空白处关闭，关掉后不再弹。",
  "buttonText": "", "buttonUrl": "",
  "startsAt": "", "endsAt": "",
  "minVersionCode": 0, "maxVersionCode": 0, "font": null
}
```

彩色 HTML + 特殊字体 + 列表链接图片 once 版：见
docs/zh/announcement.md 示例一（h1 红色居中大标题、
font-family 自定义字体段、ul 列表、img、blockquote、a 链接、
hr、灰色小字，startsAt/endsAt/minVersionCode 窗口齐全），
交接与文档共用同一份，不在此重复粘贴以防漂移，改示例两处同步。

always 维护通知版：mode=always、startsAt 提前 3 小时、
endsAt 维护结束时刻、body 加粗时间段，见 docs 示例二；
务必设 endsAt。once 新功能版即示例一。特殊字体版即示例一的
font 字段 + font-family 引用段，单独用时把 body 换成一段
自定义字体大字即可，sha256 必须真实。

### 待真机验证清单（合并/发版前逐项过，不要跳）

- 工坊：多镜像源链各源可达性、全源失败缓存明示、坏记录跳过、
  下载校验安装卸载、签名变更验密。
- JSON 首界面：六套预设套用、粘贴预览实时渲染、shell 四种侧边栏
  位置/隐藏、悬浮与 home_only 启动按钮（含长按菜单不双触发）、
  顶栏、背景图模糊压暗、canvas/tabs/animate、设置入口护栏、
  长按恢复、坏布局回退、插件卡片兼容区。
- 编程模式：示例插件 home_layout 注册/按钮回调计数/刷新重请求/
  坏布局回执与三连熔断/禁用回退、ctx_json 到达、home 别名。
- Python：支持插件打包安装启用、本地预览运行/回调/store/报错
  行号/死循环超时/联网声明验密、内嵌 assets/home.py 分发模式、
  没装支持插件时明确提示、包体实测。
- 公告：enabled 模板不弹、once 弹一次且空白/返回键/忽略/知道了
  都记已读、always 每次打开弹且只关本次、HTML 彩色标题/列表/
  链接/图片渲染、危险标记被剥、自定义字体下载校验与回退、
  时间/版本窗口、断网缓存、停用后不再弹。
- 通用：Gradle 编译+单测（HomeDslTest/AnnouncementTest 等）
  本机无 Java 未跑，CI 或有 SDK 环境先跑绿；版本号未升，
  发版时按全量同步流程升版并同步文档/官网/CHANGELOG/交接双份。
- 残留风险：Chaquopy 集成与包体未实测；canvas 图片定位、
  启动按钮 combinedClickable 双触发已静态审查但未真机；
  公告缓存可能让停用公告多弹几次；ctx download 非实时；
  Python 沙箱非强隔离（靠独立进程+无敏感数据+宿主校验+批准）；
  23 语言介绍页未同步本轮功能，翻译未逐字校对。

- 渲染器更新（28.7.11 后续）：删除自动渲染器，旧 auto 配置全局与版本级迁移 MobileGlues；内置 6 渲染器（MobileGlues/Ironized Zink/GL4ES/LTW-Turbo/Krypton Wrapper 0.4.5/MobileGL 实验性，后三者仅 arm64）+ 3 Vulkan 驱动（Turnip 24.3.4/PanVK r11 Mali Android 12+/PurpleVK T-31v2 Adreno Android 11+）；渲染设置页删高级参数折叠与详细入口，参数在设置 → 高级设置全部开放，版本级可选渲染器与驱动。启动解析已改版本+设备能力双门控回退（见上④）。未真机验证：Krypton Wrapper/MobileGL/PanVK/PurpleVK 实机启动、26.4.1 点启动全链路。

- **圣诞帽彩蛋与 Starling 内置已移除（2026-12-26，28.8.3 测试版）**：维护者决定成本过大，下一版起不再内置。圣诞帽（SVG 叠加层与日期判断）已删，其余彩蛋（连点转圈、深夜哈欠、摇一摇、低电量、关于页连点、隐藏动画解锁）保留。Starling 的下载页入口、arm64 flavor 与 Java 层源码、官方包资产、账号同步、关于页致谢、第三方声明与中英文档页全部移除，构建恢复为 universal flavor + ABI splits 全架构出包；旧版留下的公共目录 `ZyNova/Starling/` 是用户自己的数据，平铺迁移继续豁免该目录，原样保留不删。28.8.2 的历史更新日志与官网版本记录保留原文。随 28.8.3 测试版发布。同批主界面启动区（人物模型 + 账号卡 + 版本卡 + 圆形启动按钮）整块移植 Zalith Launcher 2 上游 LauncherScreen 的 ActionMenu 界面代码并适配（玻璃卡片与主题圆角同步自己、人物区保留 ZyNova 模型与彩蛋、启动逻辑不动；ScalingIconButton 与 CutoutBox 一并搬入 Modified 组件）。

- 插件 API v2（隐私除外）：十个界面面在页面底部渲染插件入口卡片，条目/引擎/领域扩展为入口卡片（不接入宿主对应系统）；下载镜像与启动参数钩子真进链路（高风险）；密钥不经协议提供。随 28.8.4 测试版发布，正式版不含。

- Starling Rust 版示范插件：`examples/starling-rust-plugin/` 用插件接口注册 starling 引擎（下载页入口）、数据独立 ZyNova/Starling/、账号只用 logged_in 布尔不读密钥、许可证声明免费无广告；仓库不含 Starling 本体、CI 构建时下载校验后内嵌进插件包，本体不恢复内置，未真机验证。随 28.8.4 测试版发布（示范工程随仓库分发）。

- 发版清单：版本更新同步 GitHub 个人主页（Profile README 版本、项目状态与下载入口），全中文定版。

> 更新提醒：本仓库更新（发版、版本或项目状态变化）时，记得同步更新 zhou 的 GitHub 个人主页（`zzy89216-gif/zzy89216-gif` Profile README）。

- Discord 游戏状态（实验性，2027-01-01 接入）：官方 Social SDK 免认证 Rich Presence，显示 Playing ZyNova Launcher + Minecraft 版本 + 时长，按钮只跳官网与 GitHub，服务器地址默认不显示；28.9.6 真机崩溃（SDK 未调 setEngineActivity 初始化、Context 为空异步 NPE）已修，28.9.7 真机游戏内 Playing 正常、主界面发呆没显示且状态卡无大图，已修随 28.9.8 测试版发布，未真机验证，等维护者真机测试后转正式版。状态两档：主界面/其他界面「正在 ZyNova Launcher 发呆」，游戏 Playing + 版本时长，退出回发呆、关应用清除。⚠️ 初始化铁律：创建 Client 前必须反射调 DiscordSocialSdkInit.setEngineActivity(activity) 且主线程执行，异步异常 try/catch 兜不住。⚠️ 状态类型铁律（28.9.7 发呆不显示根因）：两档都必须用 ActivityTypes::Playing，SDK 头文件明说只有 Playing 真正相关，CustomStatus(4) 是用户自定义状态、应用经 RPC 发不渲染；发呆文案放 details + StatusDisplayType=Details。退出游戏 VMActivity.onDestroy 必须调 backToIdle() 不能 stop()（onDestroy 在 MainActivity.onResume 之后，清状态会抹掉发呆）。大图代码传资产名 logo 正确，无图是后台 Art Assets 未上传命名 logo 的 1024x1024 图标，维护者后台上传后生效（可能延迟）。⚠️ 跨进程铁律（28.9.8 真机退出游戏回发呆不显示根因）：游戏在 :game 独立进程，单例/inGame 每进程各一份互不可见；状态只归主进程管，主进程 onResume 无条件补挂发呆，游戏进程退出 backToIdle() 必须什么都不做、绝不能 stop() 清状态（onDestroy 在 MainActivity.onResume 之后，清掉抹掉发呆；游戏进程 lastIdleActivity 恒 null）。图标大图直接传官网图标 https URL（https://zzy89216-gif.github.io/ZyNova/icon.png），不依赖后台 logo 资产。按钮自己资料页看不到是 Discord 规则、别人能看到，代码不改。28.9.9 正式版已含以上修复。SDK 私有仓注入全套见下节。

### Discord Social SDK 私有仓注入（实验性游戏状态，2027-01-01 落地）

> ⚠️ 这一套很容易出问题，改之前先读完本节。核心红线：**SDK 本体禁止进任何公开仓库**（Discord Social SDK Terms 禁止再分发 SDK 二进制；只能随应用成品分发）。源码里只有集成代码（原生桥、Kotlin 开关、CI 注入脚本），没有 SDK 文件。

- **SDK 放哪**：私有仓库 `zzy89216-gif/zynova-private-assets`（private，别人看不到）根目录的 `discord-sdk.zip`，zip 里只放一个文件 `discord_partner_sdk.aar`（release 版）。当前版本 Social SDK 1.11.25943（2026-12-17 发布），aar 约 29MB。
- **构建怎么拿到**：CI 的 `Fetch Discord Social SDK (optional)` 步骤用只读 deploy key 拉私有仓。两仓（ZyNova、zynova-Rust）Actions secret 名：`PRIVATE_ASSETS_DEPLOY_KEY`（只读部署私钥，公钥在私有仓 Deploy keys）、`DISCORD_SDK_SHA256`（zip 的 SHA256 校验值，构建时 `sha256sum -c` 钉死，值只存 secret、不写进文件/日志）；`DISCORD_SDK_URL` 是旧的无认证地址兜底，现行不用、保持为空。secret 值绝不写进仓库、文档或聊天。
- **注入后放哪**：CI 解压 zip，把 `discord_partner_sdk.aar` 复制到 `modules/ZalithLauncher/libs/`（Rust 仓是 vendored 的 `upstream/zynova/modules/ZalithLauncher/libs/`，由 `scripts/patch_upstream.py` 注入桥代码，**不要直接改 vendored 目录、不要推回原版**）。`build.gradle.kts` 检测到该 aar 才置 `DISCORD_SDK_AVAILABLE=true` 并编译原生桥 `discord_bridge.cpp`（Android.mk 里 `import-module,prefab/discord_partner_sdk`）。
- **头文件路径（2027-01-01 真踩过）**：aar 的 prefab 头文件在 `prefab/modules/discord_partner_sdk/include/discordpp.h`，include 目录直接导出，所以桥代码写 `#include <discordpp.h>`，**不是** `<discord_partner_sdk/discordpp.h>`——写错会在原生编译报 `fatal error: 'discord_partner_sdk/discordpp.h' file not found`，两仓同因。`DISCORDPP_IMPLEMENTATION` 必须在 include 前定义且全工程只定义一次。
- **异常开关（2027-01-01 真踩过）**：ndk-build 默认 `-fno-exceptions`，桥代码用了 try/catch，Android.mk 的 `zynova_discord` 模块必须带 `LOCAL_CPPFLAGS += -std=c++17 -fexceptions`（Rust 仓在 `scripts/patch_upstream.py` 注入的 Android.mk 段里），少了报 `cannot use 'try' with exceptions disabled`。
- **没 SDK 时**：私有仓没有 zip、secret 没配、或本地构建，都自动跳过注入，`DISCORD_SDK_AVAILABLE=false`，游戏状态功能自动关闭，构建照常出包。不要为了本地能编就把 aar 提交进仓库。
- **全架构直接带（维护者 2027-01-01 定）**：SDK 全部 ABI（arm64-v8a / armeabi-v7a / x86 / x86_64）直接怼进包，不要为了省体积裁任何架构；分架构包带对应架构、通用包带全部（splits 配置含四架构 + universal，无 abiFilters 过滤；2027-01-01 真构建原生桥四架构均编译通过）。包体积实测：全部 APK 产物合计比无 SDK 时大约 31MB，Rust arm64 包大约 4MB。
- **包体积影响**：aar 含 4 个 ABI 的 `libdiscord_partner_sdk.so`（arm64 约 8.4MB、v7a 约 5.4MB、x86 约 9.5MB、x86_64 约 9.0MB，未压缩），通用包预计增大约 30MB 量级、分架构包每包约 5–9MB 量级（APK 内压缩后更小，实测以构建产物为准）。发版前评估通用包体积，必要时考虑只给分架构包带 SDK。
- **SDK 更新换新版步骤**：① 维护者登录 Discord 开发者后台 → ZyNova Launcher 应用 → 左侧「游戏」→ Social SDK「下载」，下最新版 C++ 大包（约 750MB，没有单独安卓包；首次需先填「快速开始」表单才解锁下载）；② 解压后取 `discord_social_sdk/lib/release/discord_partner_sdk.aar`（约 29MB），**千万别拿 `lib/debug/` 里的同名文件（约 280MB，调试版不能用）**；③ 把 aar 单独打成 `discord-sdk.zip`（zip 根目录就是 aar 本身），覆盖私有仓根目录同名文件；④ 算新 zip 的 SHA256，更新两仓 `DISCORD_SDK_SHA256` secret（GitHub 仓库 Settings → Secrets and variables → Actions，或用 API 加密写入）；⑤ 手动触发两仓构建验证：日志出现 `Discord SDK injected` 且校验 `OK`、原生桥编译过、产物包体积符合预期；⑥ 真机装 Discord 并登录，启动游戏看状态显示、退出清除。换版只动私有仓和 secret，不动公开仓代码（除非 SDK API 变了要改桥）。
- **常见故障排查**：
  - 日志 `Discord SDK not supplied`：私有仓没有 zip，或 `PRIVATE_ASSETS_DEPLOY_KEY` 没配/被删，或 deploy key 被私有仓移除。查 secret 是否存在、私有仓根目录文件名是否为 `discord-sdk.zip`。
  - `sha256sum` 校验失败：zip 换过但 secret 没同步更新，或上传的 zip 与算校验的不是同一个文件。重算 SHA256 并更新两仓 secret。
  - `discordpp.h file not found`：头文件路径写错，见上（`<discordpp.h>`）。
  - 原生桥 API 编译错误：SDK 大版本升级改了 API，对照新版 aar 里 `discordpp.h` 的签名改桥代码，两仓桥（原版 `modules/ZalithLauncher/src/main/jni/discord_bridge.cpp`、Rust `android/discord/discord_bridge.cpp`）要同步改。
  - 状态不显示但构建正常：先确认包是带 SDK 的官方构建（`DISCORD_SDK_AVAILABLE=true`），手机装了 Discord 并已登录，设置里「Discord 游戏状态（实验性）」开关开着；大图资产名 `logo` 需在 Discord 后台 Rich Presence Art Assets 上传，未上传不阻塞文字状态。
  - 时间戳单位：官方文档秒/毫秒说法冲突，桥代码暂按毫秒传，真机计时不对改秒。
- **账号与密钥**：Application ID 是公开编号，写在 `DiscordPresence.kt`；Client Secret / Bot Token / Public Key 本功能都用不到，绝不写进仓库或聊天。免认证 Rich Presence 不拿用户令牌、不绑账号。
- **状态**：注入管道与校验已于 2027-01-01 真构建验证（日志 `Discord SDK injected`、校验 OK）；真机状态显示未验，发版前必须真机验。

- 2027-01-01 贡献者具名名单已删除（不能实时同步，维护者定）：README 五语只保留 contrib.rocks 自动头像图（URL 带 max=50&columns=10 强制刷新缓存），新贡献者靠自动图显示，不要再加具名文字名单。


- Simple Voice Chat 安卓原生库（2027-01-02，未发版未真机）：自编 arm64 libopus/RNNoise/SpeexDSP/LAME 3.100+minimp3 + 原创 JNI 桥，启动前换进模组 jar 并备份原包，成功 use_natives=true（降噪/自动增益/MP3 录音）、失败回退 false；RNNoise 剥离 float 权重走 int8 量化，约 5.4 MB → 1.4 MB。LGPL 许可证与源码/重链接说明、重编脚本在 modules/ZyNovaSimpleVoiceChat/（2027-01-02 从 modules/ZyNova/voicechat-natives/ 迁出单独成家，JNI 桥源码、build.sh、strip_float_weights.py 与 licenses/ 五份许可证原文随迁，build.sh 输出路径改 ../ZalithLauncher/...；四个 .so 仍在 modules/ZalithLauncher/src/main/jniLibs/arm64-v8a/ 打包位，启动器侧 VoiceChatAndroidCompat.kt 仍在 modules/ZyNova/ 原创覆盖层；新目录 README 逐库标清 Opus/RNNoise/SpeexDSP BSD-3-Clause、LAME LGPL-2.0-or-later、minimp3 CC0-1.0、JNI 桥 GPL-3.0+第七条、SVC 本体无许可证保留所有权利且未复制其代码与原生库仅接口兼容；THIRD_PARTY_NOTICES 双份与 docs 中英 licenses/usage 同步补语音四库条目）。未发版、未真机验证。

- 仓库结构优化（2027-01-02，未发版）：不搬任何目录。补 `modules/README.md`（主线/溯源三层/独立一家分清）、`meta/README.md`（维护资料索引与冲突准绳）、`examples/README.md`（示例边界）；`meta/REPO_MAP.md` 补齐溯源三层、`examples/`、`plugins/`、`announcement.json`、`NOTICE`/`robots.txt`、`meta/patches/` 与改动同步表；根工程名 `rootProject.name` 由 ZalithLauncher 改 ZyNova（主应用子项目 `:ZalithLauncher` 不变）；AGENTS.md 第三节功能清单与第七节历史决定原文迁 `meta/AGENTS_DETAILS.md` 瘦身，AGENTS 留标题与链接。溯源三层、meta 审计、根目录惯例文件、announcement.json、i18n 同仓全部保留原位。

