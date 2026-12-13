# Agent Guide · ZyNova 官方网站

## 技术栈
React 18 + TypeScript + Vite 5 + react-router-dom（HashRouter）。纯静态，无后端、无密钥。
样式：`src/styles/global.css` 单一文件，使用 `:root` Design Tokens（颜色 / 圆角 / 缓动 / 字体）。

## 目录与职责
- `src/config/links.ts`：**所有外部链接**。未确认的链接用 `null`（UI 用 `待配置` 文案，不要编造 URL）。
- `src/config/releases.ts`：Releases 列表（版本、渠道、日期、要点、Release 链接）、`LATEST`、`FINGERPRINT`。
- `src/components/ui.tsx`：
  - `Ext` 外链按钮；`Head` 子页面页头；`Chip` 标签；`CopyBtn` 复制；`Disclaimer` 非官方声明；
  - `Reveal` 滚动进入动画（IntersectionObserver，CSS 在 `prefers-reduced-motion` 下自动关闭）。
- `src/pages/`：`Home`、`Product`、`Download`、`Changelog`、`Docs`、`Community`、`About`。
- `src/i18n/zh.ts` / `en.ts`：**全部文案**（导航、页脚、各页内容）；`en.ts` 以 `Dict = typeof zh` 约束，缺 key 会编译失败。
- `scripts/postbuild.mjs`：构建后生成 `EN/`、`zh-CN/` 入口页与 `404.html`。
- `public/shots/`：真实截图（`home`、`ai-install`、`download`、`task`、`renderer`、`renderer-list`、`multiplayer`、`music`）。
- `public/sitemap.xml` / `robots.txt`：站点地址固定为 `https://zzy89216-gif.github.io/ZyNova/`。

## 页面与路由
`/` 首页 · `/product` 产品 · `/download` 下载 · `/changelog` 更新日志 · `/docs` 文档 · `/community` 社区 · `/about` 关于。
新增页面：在 `src/pages/` 建组件 → `App.tsx` 里加 `<Route>` 与 `NAV` 项 → 在 `TITLES` 里加页面标题。

## 多语言（English / 简体中文）
- 线上地址：`/ZyNova/EN/`（英文）、`/ZyNova/zh-CN`（中文）；根路径 `/ZyNova/` **默认英文**（不按浏览器语言自动切换）；中文固定走 `/ZyNova/zh-CN/`，页脚最下方可切换。
- 语言判定与切换在 `src/i18n/index.tsx`：`detectLang()`（路径优先，其次 `navigator.language`）、`langUrl()`（保留当前 hash 路由）。
- 页脚最下方有语言切换（当前语言 → 另一种语言）。
- 改文案必须**同时**改 `zh.ts` 与 `en.ts`；`en.ts` 类型为 `Dict`，漏 key 直接编译报错。
- 页面里的图片一律用 `asset('shots/...')`，不要写相对路径（`/EN/` 子路径下会 404）。
- `npm run build` 会生成 `dist/`、`dist/EN/`、`dist/zh-CN/`、`dist/404.html`；镜像站构建也需跑 `node scripts/postbuild.mjs dist-mirror`。
- 已知：截图是应用中文界面，英文站暂时复用；若以后补英文截图，可按语言切换 `shots/` 目录。

## 设计规范（摘要）
- 深空黑背景 + 克制的蓝色环境光；玻璃材质只用于导航、卡片、面板等层级，不滥用。
- 大标题用 `clamp()` 响应式字号；正文 15–18px；行高 1.7。
- 圆角：`--r-xl` 30 / `--r-lg` 22 / `--r` 16 / `--r-sm` 12。
- 动效统一缓动 `--ease`（cubic-bezier(.22,1,.36,1)），时长 .2–.8s；必须有 `prefers-reduced-motion` 降级。
- 触控目标 ≥ 44px；导航在 ≤980px 切换为抽屉。

## 外部链接
改 `src/config/links.ts`。文档链接指向 GitHub `main` 分支的 `docs/zh/**.md`；英文文档 `docs/en`。
- `zl2`：上游 ZalithLauncher2 官网 <https://www.zalithlauncher.cn/>；`upstream`：上游 GitHub 源码。两者都保留，不要混用。
- Discord 邀请码**区分大小写**：正确为 `https://discord.gg/dbHTApYNYJ`（小写 `p`），写成大写 `P` 会返回 404 Unknown Invite。
- 未配置项（如 `mirrorDownload`）保持 `null`，不要指向无关页面。

## 调试与截图检查
- URL 加 `?static=1` 可跳过 Reveal 滚动动画（Playwright / 整页截图检查用）。
- 移动端断点：≤980 切换抽屉导航，≤620 单列布局与更小间距。改样式后用 390×844 视口检查：
  `document.documentElement.scrollWidth` 应等于 `window.innerWidth`（无横向溢出）。

## 发版同步（必做）
每次发版按仓库 [`AGENTS.md`](../AGENTS.md) 第四节「7. 官网同步」更新：`releases.ts`、截图、`links.ts`、文案，
然后推送 `main`；`.github/workflows/website.yml` 会自动构建并发布。不要手改 `dist/`。

## 构建与部署
`npm run build`（先 `tsc --noEmit` 再 `vite build`）。`vite.config.ts` 的 `base` 固定为 `/ZyNova/`，换域名需同步修改。
部署由 `.github/workflows/website.yml` 完成：推送到 `main` 且包含 `website/**` 变更时，自动构建并发布到 GitHub Pages（`build_type: workflow`）。

## 镜像站 / 镜像下载（Cloudflare Pages + R2，可选）
仓库已包含自动部署，不开通也不影响主站；未配置时页面显示「尚未配置」。

- **镜像官网**：`.github/workflows/website.yml` 在发布 GitHub Pages 之外，还会用 `vite build --base=/` 再构建一份并部署到 Cloudflare Pages。
  需要的仓库 Secrets：`CLOUDFLARE_API_TOKEN`、`CLOUDFLARE_ACCOUNT_ID`；Variables：`CF_PAGES_PROJECT`（默认 `zynova`）。
- **镜像下载**：`.github/workflows/mirror_r2.yml` 在每次 Release 发布后，等 APK 资产上传完成，再把 APK / mapping 传到 R2。
  需要的 Secrets：`R2_ACCOUNT_ID`、`R2_ACCESS_KEY_ID`、`R2_SECRET_ACCESS_KEY`；Variables：`R2_BUCKET`（默认 `zynova-mirror`）、`R2_PUBLIC_BASE`。
- **页面入口**：由构建期环境变量控制，来源是仓库 Variables —— `MIRROR_SITE` → `VITE_MIRROR_SITE`（页脚「镜像站」）、
  `MIRROR_DOWNLOAD` → `VITE_MIRROR_DOWNLOAD`（下载页「镜像下载」按钮）。
- R2 桶需在 Cloudflare 控制台开启 **Public Development URL**（或绑定自定义域名），把地址填进 `R2_PUBLIC_BASE`；
  `MIRROR_DOWNLOAD` 建议填 `<R2_PUBLIC_BASE>/ZyNova-latest.apk`（每次发版自动覆盖，无需改代码）。
- 镜像 APK 必须与 Releases 是同一文件（证书指纹一致）；不要把第三方加速代理冒充官方镜像。
- 密钥只放 GitHub Secrets，绝不入库。

## 已知待办
- 文档页目前只链接到仓库内的 Markdown 文档；若未来单独建文档站，改 `links.ts` 与 `Docs` 页。
- 站点只有中文；如需英文站点，按页面复制一份并在 `links.ts` 增加语言切换目标。
- `public/sitemap.xml` 仅列首页；HashRouter 的多路由收录有限，如需完整 SEO 可改 BrowserRouter + 404 兜底。
- OG 分享图当前复用 `shots/home.jpg`，可替换为专用 1200×630 图。
- 未做 Lighthouse 实测。

## 内容红线
只写仓库 README / docs / Releases 中能确认的事实：不编造下载量、用户数、合作、功能与版本号；对外链接只用真实地址。
