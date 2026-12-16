# Agent Guide · ZyNova 官方网站

## 长期项目约定（维护者 2026-12）
- 这个项目是超长期项目，**不允许半成品**：任何发版 / 界面变更都必须同时更新 `releases.ts`、`i18n/zh.ts` + `en.ts`、
  `public/shots/`，然后推送；`website.yml` 会自动更新 GitHub Pages 主站与 Cloudflare 镜像站。
- 推送后必须实际打开并确认：主站根（英文）、主站 `/zh-CN/`、镜像站根（中文）、镜像站 `/EN/`、页脚镜像入口、README 链接。
- 维护者只提供 **GitHub Token**；Cloudflare 凭据已在 Actions Secrets，需要重发时用 `workflow_dispatch` 触发 workflow，
  不要向维护者索要 Cloudflare 密钥。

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

## 镜像站（Cloudflare Pages，已自动部署）
- 线上镜像：<https://zynova-launcher.pages.dev/>（Cloudflare Pages 项目名 `zynova`；`zynova.pages.dev` 已被占用，所以是 `-9gi` 后缀）。
  与主站同源构建，但**根路径默认中文**（国内镜像）；英文走 `/EN/`。
- 部署：`.github/workflows/website.yml` 在发布 GitHub Pages 之外，用 `vite build --base=/ --outDir dist-mirror` 再构建一份，
  再 `wrangler pages deploy` 到 Cloudflare Pages。需要的仓库 Secrets：`CLOUDFLARE_API_TOKEN`、`CLOUDFLARE_ACCOUNT_ID`；
  Variables：`CF_PAGES_PROJECT`（默认 `zynova`）。
- 页面入口：仓库 Variable `MIRROR_SITE` → 构建期 `VITE_MIRROR_SITE` → 页脚「镜像站」链接；未配置则不显示。
- **APK 不做镜像**：所有下载按钮统一指向 GitHub Releases 最新版；不要把第三方加速链接写成官方镜像。
- 密钥只放 GitHub Secrets（加密存储，仓库里没有明文），泄露或不用时到 Cloudflare 撤销并重新生成。
- **镜像站 sitemap / robots**：镜像构建时通过 `SITE_ORIGIN`（= `MIRROR_SITE`）把 `sitemap.xml` / `robots.txt` 里的域名改成
  `https://zynova-launcher.pages.dev`；主站保持 GitHub Pages 域名。Search Console 提交镜像站时用镜像站自己的 sitemap。
- **Google 站点验证（主站 + 镜像站，已配置，勿删）**：两边都用 HTML 方式验证（`*.pages.dev` 改不了 DNS，主站是
  `https://zzy89216-gif.github.io/ZyNova/` 的网址前缀资源）。验证值全部只存在 Actions **Secrets**（加密）：
  - 主站：`GOOGLE_SITE_VERIFICATION_MAIN`、`GOOGLE_VERIFICATION_FILE_MAIN`
  - 镜像站：`GOOGLE_SITE_VERIFICATION`、`GOOGLE_VERIFICATION_FILE`
  - 主站构建步骤 / 镜像构建步骤分别把对应值传给 `scripts/postbuild.mjs`：meta 注入 `index.html`，验证文件从
    `scripts/google-verification/`（只存验证文件本身，必须公开）复制到输出根目录；主站还保留自己的 sitemap 域名。
  - **绝对不要删除**：`scripts/google-verification/` 目录、`postbuild.mjs` 的 Google 注入逻辑、workflow 里的 `GOOGLE_*` 传参、
    线上 `google*.html` 与 meta。删掉会让 Search Console 验证失效，需要重新验证。
  - 换 token / 文件：更新对应 Secret，然后从 main `workflow_dispatch` 重新部署。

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

## 镜像站（Cloudflare Pages，已自动部署）
- 线上镜像：<https://zynova-launcher.pages.dev/>（Cloudflare Pages 项目名 `zynova`；`zynova.pages.dev` 已被占用，所以是 `-9gi` 后缀）。
  与主站同源构建，但**根路径默认中文**（国内镜像）；英文走 `/EN/`。
- 部署：`.github/workflows/website.yml` 在发布 GitHub Pages 之外，用 `vite build --base=/ --outDir dist-mirror` 再构建一份，
  再 `wrangler pages deploy` 到 Cloudflare Pages。需要的仓库 Secrets：`CLOUDFLARE_API_TOKEN`、`CLOUDFLARE_ACCOUNT_ID`；
  Variables：`CF_PAGES_PROJECT`（默认 `zynova`）。
- 页面入口：仓库 Variable `MIRROR_SITE` → 构建期 `VITE_MIRROR_SITE` → 页脚「镜像站」链接；未配置则不显示。
- **APK 不做镜像**：所有下载按钮统一指向 GitHub Releases 最新版；不要把第三方加速链接写成官方镜像。
- 密钥只放 GitHub Secrets（加密存储，仓库里没有明文），泄露或不用时到 Cloudflare 撤销并重新生成。
- **镜像站 sitemap / robots**：镜像构建时通过 `SITE_ORIGIN`（= `MIRROR_SITE`）把 `sitemap.xml` / `robots.txt` 里的域名改成
  `https://zynova-launcher.pages.dev`；主站保持 GitHub Pages 域名。Search Console 提交镜像站时用镜像站自己的 sitemap。
- **主站 Google 验证（可选，目前未配置）**：workflow 的主站构建步骤读 `GOOGLE_SITE_VERIFICATION_MAIN` /
  `GOOGLE_VERIFICATION_FILE_MAIN` 两个仓库 Variables（与镜像站的 `GOOGLE_SITE_VERIFICATION` / `GOOGLE_VERIFICATION_FILE` 分开）。
  主站是 `https://zzy89216-gif.github.io/ZyNova/`（URL 前缀资源），配置后同样由 `scripts/postbuild.mjs` 注入 meta / 复制验证文件。
- **Google 站点验证（仅镜像站，不要删除）**：`*.pages.dev` 的 DNS 由 Cloudflare 托管，**不能加 TXT 记录**；因此在镜像构建时把
  `<meta name="google-site-verification" content="<Google 验证 token>">` 注入到镜像站的 `index.html`（主站不注入）。
  token 存在仓库 Variables `GOOGLE_SITE_VERIFICATION`（**不写进代码/文档**）；`scripts/postbuild.mjs` 读取该环境变量，
  workflow 的镜像构建步骤传入。另有一个 Google 验证 HTML 文件放在 `scripts/google-verification/`（镜像构建时由
  `GOOGLE_VERIFICATION_FILE` 复制到 `dist-mirror/` 根，主站不发布）。改 token 时只改 Variable 再 `workflow_dispatch`。
  **上面这个 meta 和验证 HTML 文件都不要删、不要改**，删掉会让 Search Console 验证失效。
- **只从 `main` 部署**：在其它分支上手动 `workflow_dispatch` 时，Cloudflare 镜像会更新成功，但 GitHub Pages deploy
  会被环境分支策略拒绝，导致两站不一致；分支上只做本地 `npm run build` 验证。
- **维护者日常只需要提供 GitHub Token（推送用）**；Cloudflare 的 `CLOUDFLARE_API_TOKEN` / `CLOUDFLARE_ACCOUNT_ID`
  已存在仓库 Secrets，AI 直接推 `main` 就会同时更新主站和镜像站，不需要再登录 Cloudflare。
- 发版同步清单：`releases.ts`（版本/日期/链接/要点）→ `i18n/zh.ts` + `en.ts`（中英文案）→ `public/shots/`（界面截图）→ 推送。

## 已知待办
- 文档页目前只链接到仓库内的 Markdown 文档；若未来单独建文档站，改 `links.ts` 与 `Docs` 页。
- 站点只有中文；如需英文站点，按页面复制一份并在 `links.ts` 增加语言切换目标。
- `public/sitemap.xml` 仅列首页；HashRouter 的多路由收录有限，如需完整 SEO 可改 BrowserRouter + 404 兜底。
- OG 分享图当前复用 `shots/home.jpg`，可替换为专用 1200×630 图。
- 未做 Lighthouse 实测。

## 内容红线
只写仓库 README / docs / Releases 中能确认的事实：不编造下载量、用户数、合作、功能与版本号；对外链接只用真实地址。
