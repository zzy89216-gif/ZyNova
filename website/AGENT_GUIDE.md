# Agent Guide
**Stack:** React 18, TS, Vite 5, react-router-dom (HashRouter), plain CSS tokens in `src/styles/global.css` (`:root`). No backend, no secrets.
**Structure:** `src/App.tsx` (nav, routes, footer) · `src/pages/Home.tsx` · `src/pages/Pages.tsx` (Product, Download, Changelog, Docs, Community, About) · `src/components/ui.tsx` (Ext link w/ "待配置" fallback, Head, Disclaimer) · `src/config/links.ts` · `src/config/releases.ts`.
**Links:** edit ONLY `links.ts`. `null` = not configured (button renders disabled). Pending: `discussions`, `docs`, `mirrorDownload`. Issues/Releases URLs derived from the repo; verify.
**Add page:** add component in `Pages.tsx`, add `<Route>` and entry in `NAV` in `App.tsx`.
**Design:** colors/ease/radius via CSS vars; `.glass` = shared material; motion respects prefers-reduced-motion.
**Deploy:** `npm run build`, publish `dist/`. Change `base` in `vite.config.ts` if domain changes.
## Not done / to verify (do not invent)
- Could not fetch the live site (client error) or CHANGELOG.md (rate limit): fill `releases.ts` (dates, notes, Pre-release) from real Releases/CHANGELOG.
- Unconfirmed features deliberately NOT shown: Modrinth, CurseForge, renderer options, in-app AI Agent, multiplayer (repo has a `Terracotta` folder — verify), music player, custom home, download manager. Confirm in source, then add to Home/Product.
- No real screenshots: hero phone is a labelled concept illustration; replace with real screenshots in `public/`.
- Docs content, OG image, per-page titles/meta (HashRouter), Lighthouse/mobile device test, Discussions link.
