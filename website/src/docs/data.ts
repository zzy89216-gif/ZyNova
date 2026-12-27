/* Site docs are generated at build time straight from the repo's
   Markdown — the single source of truth. No copies live in website/,
   so the website, the GitHub docs and the repository can never drift
   apart: edit the source .md, rebuild, done.
   Internal hand-off docs (meta/HANDOFF*, AGENTS.md, meta/research/*,
   website/AGENT_GUIDE.md, .github templates) are deliberately NOT
   published on the site. */

export interface DocArticle {
  id: string // repo path without .md, e.g. 'docs/zh/install'
  path: string // repo path, e.g. 'docs/zh/install.md'
  title: string
  body: string
  section: string // grouping key, see SECTIONS
}

const glob = (p: Record<string, string>) => p
const sources: Record<string, string>[] = [
  glob(import.meta.glob('../../../docs/**/*.md', { query: '?raw', import: 'default', eager: true })),
  glob(import.meta.glob('../../../i18n/**/*.md', { query: '?raw', import: 'default', eager: true })),
  glob(import.meta.glob('../../../examples/**/*.md', { query: '?raw', import: 'default', eager: true })),
  glob(import.meta.glob(
    ['../../../README.md', '../../../README_EN.md', '../../../CONTRIBUTING.md',
     '../../../SECURITY.md', '../../../TRADEMARK.md', '../../../LICENSE',
     '../../../plugins/README.md', '../../../website/README.md',
     '../../../meta/CHANGELOG.md', '../../../meta/THIRD_PARTY_NOTICES.md',
     '../../../modules/ZalithLauncher/src/main/assets/licenses/*.md',
     '../../../modules/ZalithLauncher/src/main/assets/home_page/*.md',
     '../../../modules/ZalithLauncher/src/main/assets/textmate/NOTICE.md'],
    { query: '?raw', import: 'default', eager: true })),
]

function sectionOf(path: string): string {
  if (path.startsWith('docs/zh/')) return 'zh'
  if (path.startsWith('docs/en/')) return 'en'
  if (path.startsWith('docs/reference/')) return 'reference'
  if (path === 'docs/README.md') return 'docs-index'
  if (path.startsWith('i18n/')) return 'i18n'
  if (path.startsWith('examples/') || path.startsWith('plugins/')) return 'plugins'
  if (path.includes('/assets/')) return 'inapp'
  return 'repo'
}

export const ALL_DOCS = new Map<string, DocArticle>()
for (const src of sources) {
  for (const [key, body] of Object.entries(src)) {
    const path = key.replace(/^(\.\.\/)+/, '')
    const id = path.replace(/\.md$/, '')
    const h1 = body.match(/^#\s+(.+)$/m)?.[1]?.trim()
    ALL_DOCS.set(id, { id, path, title: h1 ?? path, body, section: sectionOf(path) })
  }
}

/* Which sections each site language shows first / at all.
   zh: Chinese docs + everything shared. en/ja: English docs +
   everything shared (ja has no full doc translation yet — the
   Japanese intro page is pinned first and the page says so). */
export function visibleDocs(lang: string): DocArticle[] {
  const primary = lang === 'zh-CN' ? 'zh' : 'en'
  const other = primary === 'zh' ? 'en' : 'zh'
  return [...ALL_DOCS.values()].filter(d => d.section !== other)
}

export const SECTION_ORDER = ['zh', 'en', 'docs-index', 'i18n', 'repo', 'plugins', 'reference', 'inapp']

/* Directory groups for the primary language come from its
   docs/<lang>/README.md index (### sections, in order), so
   regrouping only means editing the index. */
export function primaryGroups(lang: string): { title: string; ids: string[] }[] {
  const primary = lang === 'zh-CN' ? 'zh' : 'en'
  const index = ALL_DOCS.get(`docs/${primary}/README`)
  const groups: { title: string; ids: string[] }[] = []
  const seen = new Set<string>([`docs/${primary}/README`])
  if (index) {
    let current: { title: string; ids: string[] } | null = null
    for (const line of index.body.split('\n')) {
      const sec = line.match(/^###\s+(.+)$/)
      if (sec) { current = { title: sec[1].trim(), ids: [] }; groups.push(current); continue }
      if (!current) continue
      for (const m of line.matchAll(new RegExp(`docs/${primary}/([\\w.-]+)\\.md`, 'g'))) {
        const id = `docs/${primary}/${m[1]}`
        if (ALL_DOCS.has(id) && !seen.has(id)) { seen.add(id); current.ids.push(id) }
      }
    }
  }
  const rest = [...ALL_DOCS.values()]
    .filter(d => d.section === primary && !seen.has(d.id)).map(d => d.id).sort()
  if (rest.length) groups.push({ title: primary === 'zh' ? '其他' : 'More', ids: rest })
  return groups.filter(g => g.ids.length)
}
