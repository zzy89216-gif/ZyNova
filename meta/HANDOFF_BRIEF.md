# ZyNova 交接简要（Handoff Brief）

> 2027-01-02 当前状态：最新测试版 28.9.14（2027-01-02，预发布，未真机验证，内置 4 个手机按键布局预设、新用户移除旧默认布局、老用户保留已有布局，官网主下载仍为正式版 28.9.9 通用包）；最新正式版 28.9.9（2027-01-01，Discord 游戏状态转正：主界面发呆/游戏内正在玩两档、退出游戏回发呆跨进程修复、图标改官网 URL；28.9.6–28.9.8 为测试版）。GitHub 下载量截至 2027-01-01 为 1,168 次（徽章约 1.2k，不含其他渠道）；预计累计装机量 6,000+ 为估算。以下为历史记录。插件 API v2 已随 28.9.0 正式版发布：Java/Kotlin/C/C++/Python/Rust，页面底部入口卡片/引擎入口/下载镜像/启动参数钩子，八级分权，密钥不经协议提供；领域扩展目前为入口卡片、不接入宿主对应系统。代码 PluginExtensions.kt + 协议 v2，文档 plugin-development 中英。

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

> **三处同步（维护者 2026-12-27 定）**：官网、GitHub 文档、GitHub 仓库三处必须全部同步更新到最新；官网文档构建时从仓库源文件生成，用户可见文档全部上站、内部交接不上站。
>
> 本文件是 [`HANDOFF.md`](HANDOFF.md)（主交接文档）的简要版，供接手者快速掌握现状。
> **维护规则（维护者 2026-12-22 要求）**：以后每次更新交接文档，主交接文档 `meta/HANDOFF.md`
> 与本简要 `meta/HANDOFF_BRIEF.md` **必须一起更新**，不许只改一份；两份口径冲突时以主交接文档为准，
> 并立即修正本简要。入口规则见 [`AGENTS.md`](../AGENTS.md)。

## 项目一句话

ZyNova 是基于 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) 的**非官方修改版**
Minecraft: Java Edition Android 启动器，个人项目、一人维护，核心原则 **Context First. Less Steps.**
仓库：<https://github.com/zzy89216-gif/ZyNova>（分支 `main`），包名 `com.zynova.launcher`，
namespace 仍为 `com.movtery.zalithlauncher`，**不要改 namespace**。

## 当前状态

- **圣诞帽彩蛋与 Starling 内置已移除（2026-12-26，28.8.3 测试版）**：维护者决定成本过大，下一版起不再内置。圣诞帽（SVG 叠加层与日期判断）已删，其余彩蛋（连点转圈、深夜哈欠、摇一摇、低电量、关于页连点、隐藏动画解锁）保留。Starling 的下载页入口、arm64 flavor 与 Java 层源码、官方包资产、账号同步、关于页致谢、第三方声明与中英文档页全部移除，构建恢复为 universal flavor + ABI splits 全架构出包；旧版留下的公共目录 `ZyNova/Starling/` 是用户自己的数据，平铺迁移继续豁免该目录，原样保留不删。28.8.2 的历史更新日志与官网版本记录保留原文。随 28.8.3 测试版发布。同批主界面启动区（人物模型 + 账号卡 + 版本卡 + 圆形启动按钮）整块移植 Zalith Launcher 2 上游 LauncherScreen 的 ActionMenu 界面代码并适配（玻璃卡片与主题圆角同步自己、人物区保留 ZyNova 模型与彩蛋、启动逻辑不动；ScalingIconButton 与 CutoutBox 一并搬入 Modified 组件）。

- 最近测试版 **28.8.8**（内容已转正进 28.9.0，版本行真机确认修复）；28.8.7 与 28.8.6 测试版版本行修复均未生效（真机仍空白）、工坊上架说法已更正；28.8.5 测试版全面核查收尾；28.8.4 测试版插件 API v2；28.8.3 测试版启动区移植 ZL2 界面、移除圣诞帽与 Starling 内置；28.8.2 测试版曾真内置 Starling（已移除）；28.8.1 未发布。上一正式版 **28.8.0**（2026-12-25 首发、12-26 凌晨删包重发；再上一正式版 28.7.5）：自 28.7.5 以来全部更新转正（开场页、新版主界面、人物模型预设音效、插件系统与首界面接管、插件搜索、工坊下架至 0 条、6 个渲染器 + 3 个 Vulkan 驱动、删自动迁移 MobileGlues、上游 Zalith Launcher 2 同步、全架构发版 6 资产、文档简化），完整清单见 `meta/CHANGELOG.md` 28.8.0 节。本轮修复：①Vulkan 驱动卡与系统驱动开关在渲染设置常显（紧跟渲染器卡，非 Vulkan 渲染器明示不生效，版本级保持常显），驱动列表为空时内置占位防御不崩；②新版主界面人物脱离背景卡裸站完整显示不裁切（相机距离 42、吃满列宽），账号/版本卡玻璃圆角，下方整宽大「启动游戏」按钮（唯一启动入口；圆形启动按钮是 28.8.3 测试版起的启动区移植），旧版不动；③「邦友的酒」按 Fold Craft Launcher 的 spin_jump 参数借鉴重做（坐姿抖动 + 匀速自转 0.75 圈/秒 + 果冻压扁同一动画，坐姿单独保留），点击弹跳默认开、短按触发、阻尼不越过原尺寸，切换动画先复位姿态。④启动崩溃修复：渲染器解析版本+设备能力双门控（26.3+ 不再选 MobileGlues、回退 Krypton→Ironized→GL4ES→MobileGlues），TryLaunch/启动流程/游戏进程异常转错误提示+日志，驱动只注入 Vulkan 路径、GPU 不匹配可靠回落系统驱动，Vulkan 检测失败降级，原生空守卫；未真机验证（26.4.1 实机启动、PanVK/PurpleVK/Turnip 原生加载、无 Vulkan 设备实验性兜底）。插件仍为实验性、协议未冻结，工坊当前 0 条（Starling Rust 版插件已下架、独立仓库已删除）。93 条版本分支（2.5–28.9.0，含 28.8.1 仅分支未发布，永不删）。文档中英各 86 篇。**未真机验证**：真机驱动入口与人物不裁切、「邦友的酒」视觉手感、Krypton Wrapper/MobileGL/PanVK/PurpleVK 实机启动、插件入口卡片与引擎拉起。云端编译、官网部署、Release 资产与版本分支均已完成。
- 更早的 **28.7.12**（`launcher_version_code=2871200`，**测试版 / 预发布**，2026-12-25）：全架构发版（通用包 + 分架构包），含 28.7.11 全部内容及真机反馈修复、人物模型预设音效、渲染器更新与文档简化；当时正式版仍为 28.7.5，现已全部转正为 28.8.0 正式版，28.7.12 / 28.7.11 保留不删、勿再推荐。
- 更早的 **28.7.10**（`launcher_version_code=2871000`，**测试版 / 预发布**，2026-12-24）：首界面插件 `home_layout`、皮肤 3D 模型 `skin_preview`、公告通知、工坊多镜像源链与缓存、投稿硬规矩；其示范插件条目已于 28.7.11 下架，勿再推荐。
- 更早的 **28.7.9**（`launcher_version_code=287900`，**测试版 / 预发布**，2026-12-24，`prerelease=true`，Release 已建）；当时最新正式版为 **28.7.5**（`287500`；现正式版为 28.9.0，官网与 README 主下载入口指向 28.9.0 通用包）。首轮构建编译失败，修复 `f78b71a` 后构建全绿，Release 已在 `e41b24d` 重建打包成功，**APK 已产出、直链实测可下**，官网部署成功。28.7.9 为审查全修包（换签名验密/CI 防篡改/整合包与 JRE 穿越/令牌加密/卸载修复/卡片紧凑双列），降级回旧版需重新登录/填 Key。28.7.6/28.7.7 工坊已失效勿推荐。插件系统为**实验性**（协议未冻结），对外文案须标注。已知尾巴：`game_exited` 疑似空发未验证、工坊下载取消不能真中断。上游 PR #2484 + 议题 #2485 已提（穿越修复），等维护者反应不要追帖。
- 许可证 **GPL-3.0 + GPLv3 第七条附加条款**（2026-12-22 删除 NO CLAUDE/GPLNC）：
  六类条款为免责 7(a)、保声明 7(b)、改版标注 7(c)（不得用 zynovalauncher/ZNL、
  标注「是zynova非官方修改版」、不得冒充官方/接入官方更新源、换包名与更新地址）、
  名称宣传限制 7(d)、商标保留 7(e)（修改版换图标；同名 ZyNova 说明见 TRADEMARK.md）、
  赔偿 7(f)。附加条款仅适用于原创材料，上游与第三方按各自原许可证。
- 条款版本 `CURRENT_LEGAL_VERSION=GPL-3.0-AT-2026-12-22`：老用户升级重新走初始三页，年龄验证不重走；
  新用户三页 + 年龄验证；已确认用户不弹窗。
- 全架构发版共 6 个资产：通用包 `ZyNova-<版本>.apk`（官网与介绍页只链通用包）+ arm64-v8a/armeabi-v7a/x86/x86_64 分架构包（只在 Release 资产）+ `mapping.universal.zip`；正式版不勾预发布，预发行版保留不删。
- 版本分支：测试版与正式版每版一条 `release/v版本号` 分支、永不删（合并 main 后也不删），共 107 条（2.5–28.9.14，含 28.8.1 仅分支未发布），清单见 `docs/zh/version-history.md`；以后发版固定建版本分支（AGENTS 第四节第 4.5 步）。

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

## 主要差异化功能

- 内置 AI 助手（需用户自备 API Key），含多类工具调用。
- 自动下载前置依赖只在快捷链路成立：从版本管理进入的快捷安装、收藏快捷下载与 AI 安装自动递归必需前置；普通详情页安装只装所选文件，前置在弹窗列出点开手动装（上游普通下载弹窗必装默认勾选随主资源递归安装，对比表已按此更正，勿再写上游手动处理前置）。收藏快捷下载只在从版本管理进入时显示，其它入口为浏览模式。
- 六种渲染器（MobileGlues 默认/Ironized Zink/GL4ES/LTW-Turbo/Krypton Wrapper/MobileGL）+ 3 个 Vulkan 驱动（Turnip/PanVK/PurpleVK，驱动入口常显）、分辨率缩放、多人联机（陶瓦 / PCL / 红石 / 樱花，后两者未经双端真机互通验证，
  文档与文案不得写成「已验证可用」）。
- 液态玻璃 UI、自定义主题、i18n 日/韩/繁 3 个语言介绍页（含中英主版共 5，语言行不折叠）、中英双语用户文档（`docs/zh` + `docs/en` 成对）。
- 插件系统（**实验性**，28.7.6 测试版首发、28.8.0 正式版已包含，2026-12-25；首界面接管/Python/skin_preview 自 28.7.10）：独立进程扩展 APP，Messenger 协议，能力面给满（主页卡片/主题/独立页面/事件/非敏感状态/代办动作），密钥永不进接口；无中央审核，启用=警告+锁屏验密，批准绑定签名指纹。代码在 `modules/ZyNova/.../plugin/` 与 `com.zynova.plugin.api`，管理页设置→插件，文档 `docs/zh|en/plugin.md`，示例 `examples/plugin-sample/`。四类事件钩子均已接（启动/退出/实例切换/下载完成），但 `game_exited` 疑似空发、未真机验证，不要宣称已验证（文档已标已知限制）。示例插件真机验证通过（发现/启用批准/卡片/主题/事件）；28.7.9 包已产出可下，待真机复验全链路（通信底层重写）/重连/实时同步/卸载/工坊下载安装。项目主语言为中文：`README.md` 中文主版、`README_EN.md` 英文版，官网根路径默认中文。插件工坊：`plugins/listings/<插件名>.json` 一插件一记录（文件名=name，禁非法字符；旧 index.json 已删，28.7.6/28.7.7 工坊 404 须更新）+ PR 新增文件上架/改文件更新/删文件下架 + CI 自动校验（字段/文件名=name/包名不重复/直链/APK 包名与指纹/指纹变更拦截）+ 启动器拉汇总索引 `plugins/index.json` 多镜像源链（pages.dev/GitHub Pages/jsDelivr 单文件/raw/GitHub API 列目录兜底）+本地缓存明示可能非最新 + 左上角工坊小卡片进子页面下载校验安装，启用不绕过警告+验密；工坊现 0 条（Starling Rust 版插件已下架、独立仓库已删除；原「测试插件（官方示例）」+「ZL2 风格主页（非官方）」已于 28.7.11 下架、对应仓库已删；已装后者升级自动回退默认主页+一次性卸载提示）。文档口径（2026-12-24 审查对齐）：能力按 CAPABILITIES 声明门控；game_launched 只覆盖主启动入口与插件代办启动、提交请求后即发不代表成功，快速加入/存档/主页卡片 launch_game 不发；限流超限静默丢弃、只有代办回 1005 说明原因；1006 只在已连接时送达；API_VERSION 必填（FAQ 已补）；工坊基线按 packageName 比对、合并不只看绿灯（截图/测试证据必填）、下架只移目录不停用已安装且 CDN 缓存延迟、PR 模板需 ?template=plugin_listing.md、字段硬限制已入 plugins/README；模组与启动器同信任域已入 data-and-privacy/install-mod 中英。插件实验性标注保留。
- **已随 28.7.10 测试版发布（2026-12-24）**：原「下一版在研」
  分支 `feature/custom-home-workshop`（提交 08cf799 工坊源链、5a50532
  JSON DSL+shell、c90373d home_layout 协议、299e8f4 Python 切片、
  bae6616 全 APK 对齐、26ca9c0 公告、3083884 公告 HTML/字体，
  其后 skin_preview、热加载/主动激活、联机同步修复）已合并 main
  并创建 28.7.10 测试版发行版（目标提交 187bd06f）；正式版 28.7.5 不含。
  定死口径：插件全部 APK 一种形态、工坊只上架 APK；JSON/Python 是
  APK 插件内部生成首界面的两种写法，本地粘贴只作开发预览；
  只开放首界面（侧边栏/启动按钮/顶栏/背景/主页布局），下载设置等
  二级页面不开、导航只能跳转；护栏设置入口自动保留、坏布局保持
  上次好布局、三连坏熔断、长按/禁用恢复。工坊源链已修：汇总索引
  多镜像（pages.dev/GitHub Pages/jsDelivr 单文件/raw/GitHub API
  兜底），旧 jsDelivr 数据接口恒 403 已移除，投稿不变、缓存兜底
  明示。Python 解释器不进主包，官方支持插件独立 APK 内置 Chaquopy
  （包体估算 +15~25MB 未实测），沙箱默认无文件无网络、联网单独
  警告验密、ctx 非敏感且 download 非实时。公告系统见维护者手册。
  最详细文档已进 main，文档中英各 86 篇；云端 Code Check
  （编译+单测）已绿，28.7.10 发行版已发布。
- 官网现行形态（2026-12-27 重新设计，2027-01-01 十条自查修复）：首屏真实截图证据 + 一个主下载，按用途选、实验性单独框、对比表折叠；纯色无渐变/光斑/毛玻璃，Star 按钮无表情符号，滚动条预留（`scrollbar-gutter: stable`），手机顶栏不粘顶不压卡、顶栏下载为普通按钮，截图说明在图下。2026-12-22 星星巡游/GSAP 形态已删，不要恢复。主站 <https://zzy89216-gif.github.io/ZyNova/>（根路径按浏览器语言，`/EN/` 英文、`/JA/` 日语、`/zh-CN/` 中文），国内镜像 <https://zynova-launcher.pages.dev/>，同一份 `website/` 源码由 `website.yml` 双站部署；APK 下载统一指向 GitHub Releases 正式版通用包。未经维护者拍板不要再推视觉改版。

## 硬规矩（摘要，细节见 AGENTS.md）

1. **同步全量，禁止半头子**：发版 / 功能 / 界面变更时，官网、镜像、README 与各语言介绍页、
   `docs/zh` + `docs/en`、`meta/CHANGELOG.md`、`meta/HANDOFF.md`、**`meta/HANDOFF_BRIEF.md`**、
   APK 版本号与 Release 资产必须一起更新，CI 全绿才算完成。
2. **密钥只给 GitHub Token**：Cloudflare 等密钥只在 Actions Secrets，仓库无明文，不向维护者索要。
3. **分支规则**：小改动直接 `main`；成规模工作先开分支，云端构建绿、维护者确认后合并。
4. **小更新不发版、攒批再发（维护者 2026-12-26 定）**：标点、错别字、文案对齐、文档修正、单行小修等小更新只提交推送并记入 `meta/CHANGELOG.md`「未发布」，不要为一个标点或一处小改就升版本号、建 Release/tag/版本分支或走发版流程；攒到一批有实际用户价值的改动、或维护者明确说发版时，再按第四节全量流程发版。严重崩溃、数据丢失、安全问题等需紧急热修的除外。
5. **文档严肃写实**：不玩梗、只写事实、不写不存在或未修好的功能；发版待办放 Issue，不写进文档。
6. **签名不更换**：Release 与 Debug 共用上游公开的 `zalith_launcher_debug.jks`
   （口令为上游公开默认值，仓库内出现该文件属上游原样公开，**不是泄漏，不要当安全事件处理**）；
   换密钥会让老用户无法覆盖安装。官方证书指纹见 README 校验一节。
7. **启动完整性校验**：只对官方包名硬拦截，换包名 fork / 自编译不拦；指纹与 URL 编码存放，
   不要改回明文；`meta/official-signature.json` 必须与签名证书一致。
8. **游戏目录**固定公共存储 `ZyNova/.Minecraft`；老数据强制迁移，先复制校验再删旧目录，失败不回退私有目录。
9. **CurseForge API Key** 构建期经 CI Secret 注入，值绝不入库；缺失时走 MCIM 镜像兜底。

## CI 与检查

`docs_check.yml`（文档成对 / 索引 / 坏链 / i18n）、`code_check.yml`（编译 + 单测）、
`commit_check.yml`（密钥 / 超大文件 / 提交信息）、`build_apk.yml`、`release_ci.yml` + `build.yml`、
`website.yml`（双站部署）、`plugin_index_check.yml`（工坊上架校验）。共 8 个，不要删除或合并这些工作流；
冗余的 `starling_plugin.yml` / `build_clean.yml` / `cache_cleanup.yml` 已于 2026-12-26 删除。

## 接手顺序

1. 读 [`AGENTS.md`](../AGENTS.md) → 本简要 → [`HANDOFF.md`](HANDOFF.md) 对应章节 →
   [`CHANGELOG.md`](CHANGELOG.md) 首条 → `docs/zh/README.md`。
2. `git log --oneline -20` 看最近改动。
3. 改功能先查对应 `docs/` 与代码，改完同步中英文档与两份交接文档。
4. 发版严格按 AGENTS.md 第四节，不跳步。
5. 拿不准先问维护者，不要猜着改历史 / 改 tag。

## 维护者手册（摘要，详细版见 HANDOFF.md 对应章节）

- **工坊 PR 三步**：看 Plugin Index Check 绿没绿（红了留言让作者改，
  不替改）→ 扫三样（名称简介真实+截图测试证据、作者仓库与 Release
  对应、无索取账号密钥）→ 合并即上架，用户刷新工坊可见，启用仍走
  警告+锁屏验密。更新 PR 看版本号递增、指纹不变才正常；指纹变了
  CI 默认拦截，核对原因后加 `🔏签名变更已批准` 标签放行。
  下架：删 `plugins/listings/` 该插件记录文件推送即可。
- **开发者做插件四步**：复制 `examples/plugin-sample/` → manifest 声明
  Service（`com.zynova.plugin.EXTENSION`）→ 协议消息（1001 握手，
  2001 卡片/2003 主题/2005 事件/2006 状态/2007 代办/2008 日志）→
  固定签名打包发自己 Release，PR 上架工坊。详见 `docs/zh/plugin.md`。
- **分支保护**：main 必须 PR+1 批准+CODEOWNERS 评审、旧批准新推送
  后失效、Commit Check 必过且与 main 同步、评论全解决、禁强推禁删
  分支；管理员可绕过，维护者直推不受影响。
- **所有分支都不删（2026-12-24 定）**：本地/远端/已合并/工坊 PR 分支
  （如 `workshop/sample-plugin`）一律保留，合并后不清理、不建议删。
- 连接稳定性（2026-12-24 真机反馈修复）：插件进程后台被杀断开时不改启用意愿、开关保持开、状态「重连中」，退避 2/5/15/30s 自动重连（回前台/刷新立即重试，宿主进程重启按持久化启用意愿恢复），断开期间保留卡片/主题防闪烁、重连 HELLO 后插件重注册覆盖；绑定 BIND_AUTO_CREATE|BIND_IMPORTANT，不做前台服务保活。管理页卡片不再展示能力/签名指纹，改展示 meta-data `com.zynova.plugin.DESCRIPTION` 一句话简介（未声明显示「暂无简介」）。
- 插件页实时同步与布局（2026-12-24 真机反馈，随 28.7.7 预发行）：包安装/卸载/更新广播（PACKAGE_ADDED/REMOVED/REPLACED/FULLY_REMOVED）+ 回前台 ON_RESUME 自动刷新已安装列表、工坊上架列表与已安装/可更新状态，不用退出重进；真卸载（非更新替换）连批准/启用记录、连接、卡片与主题一并清理，宿主不在时被卸载的也在 initialize 时按包不存在清记录。布局改版：删大页签栏，默认已安装列表，左上角「插件工坊」小玻璃卡片（带已上架数量）点进工坊子页面（带返回与系统返回拦截），空状态引导点工坊卡片。已安装卡片加「卸载」错误色文字按钮，直接调系统卸载（ACTION_DELETE，系统确认框），不自制二次弹窗。玻璃卡全局统一：插件页卡片/工坊入口与全局同为 BackgroundCard，樱花联机 NoticeCard 由整块不透明 secondaryContainer 改 BackgroundCard；保留例外：下载小标签 secondaryContainer、红石公网地址 primaryContainer 强调块、文件管理器自有调色板、错误页 surfaceContainer（可读性），均为小面积/强调/独立场景。未真机验证：广播实时刷新、系统卸载全流程、工坊子页面返回、玻璃卡观感。
- **公告操作（28.7.10 测试版起，实验性，全本见 HANDOFF.md 公告专章与
  docs/zh/announcement.md）**：源文件仓库根目录 `announcement.json`
  （初始 enabled=false 不弹），改完复制同一份到
  `website/public/announcement.json`，先跑
  `python3 .github/scripts/check_announcement.py` 再推送 main，
  官网构建自动发布，客户端异步多镜像拉取不阻塞首屏、失败用缓存
  或不弹。字段：id（换新公告必须换没用过的 id）、enabled
  （false 停用）、mode、title（≤80）、body（≤16000，纯文本或
  HTML 子集）、buttonText/buttonUrl（只许 https）、startsAt/endsAt
  （ISO 带时区或 epoch 毫秒，空=不限）、min/maxVersionCode
  （0=不限）、font{family,url,sha256} 或 null。模式区别：
  always 每次打开都弹，点空白/返回键/关闭只关本次不记已读，
  务必设 endsAt 或事后停用；once 只弹一次，忽略/知道了/空白/
  返回键/链接任一按 id 记已读永不再弹。HTML 子集原生渲染不用
  WebView：p/br/b/i/u/s/span/font/h1-h3/ul/ol/li/a(https)/
  img(https 限高)/blockquote/code/pre/hr，style 白名单
  color/background-color/font-size/font-family/font-weight/
  font-style/text-align/line-height；script/iframe/on*/javascript:
  等危险标记 CI 拦截+客户端净化剥离。特殊字体：font-family 填
  系统名（sans-serif/serif/monospace/cursive）或公告 font 的
  family，字体 https ttf/otf/woff2、限 8MB、sha256 必对、缓存、
  失败回退系统字体。排错：enabled、id 被忽略过、时间/版本窗口、
  两份文件一致、官网构建与镜像缓存、body 超长、链接 https、
  字体哈希真值。示例五份（纯文本/彩色 HTML/特殊字体/always
  维护/once 新功能）在主交接与公告文档页，两处一致。
- **插件安全**：IPC 校验+限流（60 条/10 秒）、代办节流（2 秒间隔+
  相同动作 5 秒去重）、事件白名单隔离、Binder 死亡清理、工坊指纹
  变更拦截+直链只许 GitHub Release。残留风险见 HANDOFF.md。
- **代码三类**：`modules/ZyNova/` 原创 334、`ZalithLauncher2-Modified/`
  上游修改 744、`ZalithLauncher2-Original/` 上游原样 82，合计 1160（含单测目录）。
  看文件头 `Provenance:` 行判断类别；新文件放 ZyNova 带原创头；
  改 Original 的文件要移到 Modified 并改文件头、同步计数与
  `meta/CODE_PROVENANCE.md`；合上游时 Original 直接替换、Modified
  逐个合并、ZyNova 只查接口变化。发版前核计数、文件头覆盖、口径同步。

## 待验证事项

- Simple Voice Chat 安卓适配（实验性，未发版）：启动前检测 mods 有 voicechat 时自动把客户端配置 `use_natives` 设 `false`（纯 Java Opus，降噪 / 自动增益 / 录音不可用），缺第三方 Android Audio Shim（Modrinth，MIT，仅 arm64，用户自装进 mods 并在游戏内选麦克风源）时弹引导；ZyNova 不分发 SVC 原生库（无许可证、保留所有权利）也不内置 Shim。逻辑在 `game/voicechat/VoiceChatAndroidCompat.kt`（纯逻辑带单测），引导在 `LauncherElements` 启动前检查，配置准备在 `GameLaunchFlow` 共用模组扫描，麦克风权限沿用 `VMActivity` 既有申请。未真机验证：SVC 实际加载、Shim 麦克风 / 扬声器、选源后通话、最小配置被模组补全。
- 插件示例真机已验证（发现/批准/卡片/主题/事件）；28.7.9 APK 已产出可下（编译修复 `f78b71a` 后构建全绿、Release 重建打包成功），待真机复验全链路/重连/实时同步/卸载/工坊下载校验安装。已知尾巴：`game_exited` 疑似空发、工坊下载取消不能真中断。28.7.5 真机验收维护者已确认没问题，销账。
- 联机 PCL / 红石双端真机互通未验证；四种联机文档已齐全（陶瓦/PCL/红石/樱花，中英成对；文档中英各 87 篇）。
- 28.7.10 已发布、全量待真机：工坊源链各源/缓存明示、JSON 六预设与
  shell 全位置/长按菜单不双触发/canvas/tabs、home_layout 注册回调
  熔断、Python 支持插件打包运行/内嵌分发/包体实测、公告
  always/once 空白退出/HTML 渲染/字体下载回退/窗口过滤/断网缓存。
  云端编译与单测已绿（本机无 Java，只靠云端）。
- 23 语言介绍页已补实验性插件条目（2026-12-24，翻译未逐字校对）。

*最后更新：2027-01-02（最新测试版 28.9.14 内置 4 个手机按键布局预设、最新正式版 28.9.9、28.8.1 未发布；插件 API v2 随正式版，文档中英各 87 篇；插件实验性、协议未冻结；真机未验项见正文）。*
- 插件仓库命名规范（2026-12-24）：只能 `zynova-(作者名)-(名称)` 全小写 a-z/0-9/连字符，作者段=GitHub 用户名小写且与 downloadUrl owner 一致，名称段英文 kebab-case，official 作者段保留维护者，显示名可中文；CI 已校验打回并说明改名。28.7.11 工坊清空 0 条后无历史例外，所有条目一律按规范校验。

- 渲染器更新（28.7.11 后续）：删除自动渲染器，旧 auto 配置全局与版本级迁移 MobileGlues；内置 6 渲染器（MobileGlues/Ironized Zink/GL4ES/LTW-Turbo/Krypton Wrapper 0.4.5/MobileGL 实验性，后三者仅 arm64）+ 3 Vulkan 驱动（Turnip 24.3.4/PanVK r11 Mali Android 12+/PurpleVK T-31v2 Adreno Android 11+）；渲染设置页删高级参数折叠与详细入口，参数在设置 → 高级设置全部开放，版本级可选渲染器与驱动。启动解析已改版本+设备能力双门控回退（见上④）。未真机验证：Krypton Wrapper/MobileGL/PanVK/PurpleVK 实机启动、26.4.1 点启动全链路。

- 插件 API v2（隐私除外）：十个界面面在页面底部渲染插件入口卡片，条目/引擎/领域扩展为入口卡片（不接入宿主对应系统）；下载镜像与启动参数钩子真进链路（高风险）；密钥不经协议提供。随 28.8.4 测试版发布，正式版不含。

- Starling Rust 版示范插件：`examples/starling-rust-plugin/` 用插件接口注册 starling 引擎（下载页入口）、数据独立 ZyNova/Starling/、账号只用 logged_in 布尔不读密钥、许可证声明免费无广告；仓库不含 Starling 本体、CI 构建时下载校验后内嵌进插件包，本体不恢复内置，未真机验证。随 28.8.4 测试版发布（示范工程随仓库分发）。

- 发版清单：版本更新同步 GitHub 个人主页（Profile README 版本、项目状态与下载入口），全中文定版。

- Discord 游戏状态（实验性，2027-01-01 接入）：官方 Social SDK 免认证 Rich Presence，服务器地址默认不显示；28.9.6 未初始化崩溃已修；28.9.7 真机发呆不显示（CustomStatus 经 RPC 不渲染）与退出回发呆被清已修、状态分发呆/正在玩两档，随 28.9.8 测试版发布，未真机验证。初始化铁律：Client 前先 setEngineActivity(activity)，否则异步 NPE 拖崩。状态类型铁律：两档都用 Playing、发呆文案放 details，VMActivity 退出调 backToIdle() 不调 stop()。大图资产名 logo 代码无误，需维护者后台 Art Assets 上传 1024x1024 图标命名 logo 才显示。**SDK 本体禁止进公开仓**，放私有仓 `zzy89216-gif/zynova-private-assets` 根目录 `discord-sdk.zip`（内含 release 版 `discord_partner_sdk.aar`，约 29MB，当前 1.11.25943）；CI 用只读 deploy key 拉取，两仓 secret：`PRIVATE_ASSETS_DEPLOY_KEY`、`DISCORD_SDK_SHA256`（校验钉死，值不进文件/日志），`DISCORD_SDK_URL` 旧兜底保持为空。没 SDK 时功能自动关闭、构建照常。桥头文件写 `#include <discordpp.h>`（写成 `<discord_partner_sdk/discordpp.h>` 会编译失败，2027-01-01 真踩过）。换新版：后台下 C++ 大包（约 750MB）取 `lib/release/` 的 aar（**debug 版约 280MB 不能用**），打 zip 覆盖私有仓、重算 SHA256 更新两仓 secret、触发构建看日志 `Discord SDK injected`。全架构直接带（维护者定）：SDK 四个 ABI 全进包不裁剪，分架构包带对应架构、通用包带全部；包体积实测全部 APK 合计大约 31MB。⚠️ 跨进程铁律（28.9.8 真机退出游戏回发呆不显示根因）：游戏在 :game 独立进程，单例/inGame 每进程各一份互不可见；状态只归主进程管，主进程 onResume 无条件补挂发呆，游戏进程退出 backToIdle() 必须什么都不做、绝不能 stop() 清状态（onDestroy 在 MainActivity.onResume 之后，清掉抹掉发呆；游戏进程 lastIdleActivity 恒 null）。图标大图直接传官网图标 https URL（https://zzy89216-gif.github.io/ZyNova/icon.png），不依赖后台 logo 资产。按钮自己资料页看不到是 Discord 规则、别人能看到，代码不改。28.9.9 正式版已含以上修复。完整步骤与故障排查见 HANDOFF.md「Discord Social SDK 私有仓注入」节。

- 2027-01-01 贡献者具名名单已删除（不能实时同步，维护者定）：README 五语只保留 contrib.rocks 自动头像图（URL 带 max=50&columns=10 强制刷新缓存），新贡献者靠自动图显示，不要再加具名文字名单。


- Simple Voice Chat 安卓原生库（2027-01-02，未发版未真机）：自编 arm64 libopus/RNNoise/SpeexDSP/LAME+minimp3 + 原创 JNI 桥，启动前换进模组 jar 并备份原包，成功 use_natives=true（降噪/自动增益/MP3 录音）、失败回退 false；RNNoise int8 量化瘦身约 1.4 MB。源码、许可证与重编脚本在 modules/ZyNovaSimpleVoiceChat/（2027-01-02 从 modules/ZyNova/voicechat-natives/ 迁出单独成家，.so 仍在 jniLibs 打包位、兼容逻辑仍在 modules/ZyNova/ 覆盖层；README 逐库标清 BSD/LGPL/CC0/GPL 与 SVC 本体无许可证仅接口兼容）。

- 仓库结构优化（2027-01-02，未发版）：不搬任何目录。补 `modules/README.md`（主线/溯源三层/独立一家分清）、`meta/README.md`（维护资料索引与冲突准绳）、`examples/README.md`（示例边界）；`meta/REPO_MAP.md` 补齐溯源三层、`examples/`、`plugins/`、`announcement.json`、`NOTICE`/`robots.txt`、`meta/patches/` 与改动同步表；根工程名 `rootProject.name` 由 ZalithLauncher 改 ZyNova（主应用子项目 `:ZalithLauncher` 不变）；AGENTS.md 第三节功能清单与第七节历史决定原文迁 `meta/AGENTS_DETAILS.md` 瘦身，AGENTS 留标题与链接。溯源三层、meta 审计、根目录惯例文件、announcement.json、i18n 同仓全部保留原位。

