# ZyNova Website

ZyNova 官方网站源码：React 18 + TypeScript + Vite + 手写 CSS Design Tokens。

- 线上地址：<https://zzy89216-gif.github.io/ZyNova/>
- 路由：HashRouter（GitHub Pages 项目路径 `/ZyNova/` 下刷新不会 404）
- 多语言：`/ZyNova/EN/`（英文）、`/ZyNova/JA/`（日语）、`/ZyNova/zh-CN/`（中文），主站根路径按浏览器语言判定（ja→日语、en→英文、其余中文）；文案在 `src/i18n/zh.ts` / `en.ts` / `ja.ts`，改文案三语一起改
- 国内镜像：<https://zynova-launcher.pages.dev/>（Cloudflare Pages，根路径默认中文），同样由推送自动部署
- 所有外部链接集中在 `src/config/links.ts`，版本数据在 `src/config/releases.ts`
- 截图位于 `public/shots/`

## 开发

```bash
npm install
npm run dev
```

## 构建与部署

```bash
npm run build   # 输出 dist/
```

推送到仓库 `main` 且改动涉及 `website/**` 时，`.github/workflows/website.yml` 会自动构建并发布到 GitHub Pages。也可以手动 Run workflow。

## 目录

```
src/
  components/ui.tsx   通用组件（Ext / Head / Chip / CopyBtn / Reveal / Disclaimer）
  config/links.ts     外部链接（唯一修改入口）
  config/releases.ts  Releases 与官方证书指纹
  pages/              首页与各子页面
  styles/global.css   设计 Tokens 与全部样式
public/
  shots/              真实截图
  favicon.svg / robots.txt / sitemap.xml / og 分享图
```

发版时按仓库 [`AGENTS.md`](../AGENTS.md) 第四节「7. 官网同步」更新 `releases.ts` / 截图 / 链接与文案。
调试截图可加 `?static=1` 跳过滚动动画。维护说明见 [`AGENT_GUIDE.md`](AGENT_GUIDE.md)。
