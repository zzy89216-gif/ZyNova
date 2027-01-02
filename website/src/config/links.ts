// 所有外部链接集中在这里。null = 未配置（UI 显示“待配置”，不会出现假链接）。
const REPO = 'https://github.com/zzy89216-gif/ZyNova'
const BLOB = `${REPO}/blob/main`
export const LINKS = {
  repo: REPO,
  releases: `${REPO}/releases`,
  issues: `${REPO}/issues`,
  discussions: `${REPO}/discussions`,
  docs: `${BLOB}/docs/zh/README.md`,
  docsEn: `${BLOB}/docs/en/README.md`,
  changelog: `${BLOB}/meta/CHANGELOG.md`,
  license: `${BLOB}/LICENSE`,
  notices: `${BLOB}/meta/THIRD_PARTY_NOTICES.md`,
  installGuide: `${BLOB}/docs/zh/install.md`,
  faq: `${BLOB}/docs/zh/faq.md`,
  aiTools: `${BLOB}/docs/zh/ai-tools.md`,
  multiplayer: `${BLOB}/docs/zh/terracotta.md`,
  crash: `${BLOB}/docs/zh/crash-analyzer.md`,
  dataLocations: `${BLOB}/docs/zh/data-locations.md`,
  zl2: 'https://www.zalithlauncher.cn/',
  upstream: 'https://github.com/ZalithLauncher/ZalithLauncher2',
  discord: 'https://discord.gg/dbHTApYNYJ',
  x: 'https://x.com/ZyNovaProject',
  email: 'mailto:ZyNovaLauncher@outlook.com',
  emailAddress: 'ZyNovaLauncher@outlook.com',
  afdian: 'https://afdian.com/a/hizzy',
  // 镜像由仓库 Variables 注入（见 .github/workflows/website.yml），未配置时为 null
  mirrorSite: (import.meta.env.VITE_MIRROR_SITE || null) as string | null,
}
// 版本名日期式命名自带 v 前缀（如 v2-0102），tag 与版本名同形，不要拼成 vv2-0102
export const downloadUrl = (version: string) => {
  const tag = version.startsWith('v') ? version : `v${version}`
  return `${REPO}/releases/download/${tag}/ZyNova-${version}.apk`
}
