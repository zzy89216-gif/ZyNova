import { useEffect, useMemo, useRef, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Head } from '../components/ui'
import { useI18n } from '../i18n'
import { ALL_DOCS, visibleDocs, type DocArticle } from '../docs/data'
import { Markdown, headingsOf } from '../docs/markdown'

/* Docs, find-first: one big search on top, browse by use-case
   category, collapsed directory. Content is generated at build time
   from the repo Markdown (see src/docs/data.ts) — 220 documents,
   never all spread out at once. */

const CAT_ORDER = ['start', 'download', 'renderer', 'multiplayer', 'mods',
  'plugins', 'ai', 'troubleshoot', 'changelog', 'license', 'more'] as const
type Cat = typeof CAT_ORDER[number]

function catOf(d: DocArticle): Cat {
  const base = d.id.split('/').pop() ?? ''
  const p = d.path
  if (base === 'CHANGELOG' || base === 'version-history' || base === 'release') return 'changelog'
  if (/^(licenses?|LICENSE|THIRD_PARTY_NOTICES|TRADEMARK)$/.test(base) || p.includes('/assets/licenses/')) return 'license'
  if (d.section === 'plugins' || base.startsWith('plugin')) return 'plugins'
  if (base.startsWith('ai-') || base === 'api-keys') return 'ai'
  if (/^(terracotta|pcl|hongshi|frp)$/.test(base)) return 'multiplayer'
  if (/^(renderers?|renderer-|mobileglues|gl4es|ltw|vulkan-driver)/.test(base)) return 'renderer'
  if (/^(install-mod|install-resourcepack|install-shader|install-world|export-modpack|favorites)/.test(base)) return 'mods'
  if (/^(crash-|faq|troubleshooting|known-issues|download-errors|login-errors|logs-upload|issue-templates)/.test(base)) return 'troubleshoot'
  if (/^(downloads|choose-apk|mirrors|update|install)$/.test(base)) return 'download'
  if (/^(first-launch|usage|install-game|login|login-microsoft|login-offline|login-thirdparty|java|memory|instance-settings|uninstall|language|glossary|announcement|task-panel|README|README_EN)$/.test(base)
    || d.section === 'docs-index') return 'start'
  return 'more'
}

/* Ranked full-text search: title > headings > path > body. */
interface Hit { doc: DocArticle; score: number; snippet: string }
function search(docs: DocArticle[], q: string): Hit[] {
  const terms = q.toLowerCase().split(/\s+/).filter(Boolean)
  const hits: Hit[] = []
  for (const doc of docs) {
    const title = doc.title.toLowerCase()
    const body = doc.body.toLowerCase()
    const path = doc.path.toLowerCase()
    let score = 0, ok = true
    for (const term of terms) {
      let s = 0
      if (title === term) s += 100
      else if (title.startsWith(term)) s += 60
      else if (title.includes(term)) s += 40
      if (path.includes(term)) s += 15
      const inBody = body.split(term).length - 1
      if (inBody) s += Math.min(inBody, 8) * 3
      if (!s) { ok = false; break }
      score += s
    }
    if (!ok) continue
    // snippet around first body match, markdown noise stripped
    let snippet = ''
    const idx = body.indexOf(terms[0])
    if (idx >= 0) {
      snippet = doc.body.slice(Math.max(0, idx - 40), idx + 90)
        .replace(/[#>*`|\[\]()]/g, ' ').replace(/\s+/g, ' ').trim()
    }
    hits.push({ doc, score, snippet })
  }
  return hits.sort((a, b) => b.score - a.score).slice(0, 30)
}

function Highlight({ text, q }: { text: string; q: string }) {
  const terms = q.trim().split(/\s+/).filter(Boolean)
  if (!terms.length) return <>{text}</>
  const re = new RegExp(`(${terms.map(t => t.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')).join('|')})`, 'gi')
  return <>{text.split(re).map((part, i) =>
    terms.some(t => part.toLowerCase() === t.toLowerCase())
      ? <mark key={i}>{part}</mark> : part)}</>
}

const RECENT_KEY = 'zynova-docs-recent'
const loadRecent = (): string[] => {
  try { return JSON.parse(localStorage.getItem(RECENT_KEY) ?? '[]') } catch { return [] }
}

export default function Docs() {
  const { t, lang } = useI18n()
  const navigate = useNavigate()
  const params = useParams()
  const slug = params['*'] ?? ''
  const [query, setQuery] = useState('')
  const [active, setActive] = useState(0)
  const [recent, setRecent] = useState<string[]>(loadRecent)
  const [openCat, setOpenCat] = useState<Cat | null>(null)
  const inputRef = useRef<HTMLInputElement>(null)
  const docs = useMemo(() => visibleDocs(lang), [lang])
  const article = slug ? ALL_DOCS.get(slug) : undefined

  const byCat = useMemo(() => {
    const m = new Map<Cat, DocArticle[]>(CAT_ORDER.map(c => [c, []]))
    for (const d of docs) m.get(catOf(d))!.push(d)
    for (const list of m.values()) list.sort((a, b) => a.title.localeCompare(b.title))
    return m
  }, [docs])

  const articleCat = article ? catOf(article) : null
  useEffect(() => { if (articleCat) setOpenCat(articleCat) }, [articleCat, slug])
  useEffect(() => { setActive(0) }, [query])

  const q = query.trim()
  const hits = useMemo(() => (q ? search(docs, q) : null), [docs, q])

  const remember = (word: string) => {
    const next = [word, ...recent.filter(r => r !== word)].slice(0, 6)
    setRecent(next)
    try { localStorage.setItem(RECENT_KEY, JSON.stringify(next)) } catch { /* private mode */ }
  }
  const open = (id: string) => { if (q) remember(q); setQuery(''); navigate(`/docs/${id}`) }

  const onKey = (e: React.KeyboardEvent) => {
    if (!hits?.length) return
    if (e.key === 'ArrowDown') { e.preventDefault(); setActive(a => Math.min(a + 1, hits.length - 1)) }
    else if (e.key === 'ArrowUp') { e.preventDefault(); setActive(a => Math.max(a - 1, 0)) }
    else if (e.key === 'Enter') { e.preventDefault(); open(hits[active].doc.id) }
    else if (e.key === 'Escape') setQuery('')
  }

  const catList = (cat: Cat) => (
    <ul>{byCat.get(cat)!.map(d => (
      <li key={d.id}><Link to={`/docs/${d.id}`}
        className={d.id === slug ? 'active' : ''}>{d.title}</Link></li>))}
    </ul>
  )

  const nav = (
    <nav className="docs-nav" aria-label={t.nav.docs}>
      {CAT_ORDER.filter(c => byCat.get(c)!.length).map(cat => (
        <div key={cat} className="docs-nav-cat">
          <button type="button" className="docs-nav-head"
            aria-expanded={openCat === cat}
            onClick={() => setOpenCat(openCat === cat ? null : cat)}>
            <span>{t.docs.cats[cat][0]}</span>
            <span className="docs-nav-count">{byCat.get(cat)!.length}</span>
            <span aria-hidden="true">{openCat === cat ? '▾' : '▸'}</span>
          </button>
          {openCat === cat && catList(cat)}
        </div>
      ))}
    </nav>
  )

  // prev / next inside the article's category
  const siblings = articleCat ? byCat.get(articleCat)! : []
  const pos = article ? siblings.findIndex(d => d.id === article.id) : -1
  const prev = pos > 0 ? siblings[pos - 1] : undefined
  const next = pos >= 0 && pos < siblings.length - 1 ? siblings[pos + 1] : undefined
  const toc = article ? headingsOf(article.body) : []

  return (
    <>
      <Head k={t.head.docs.k} t={t.head.docs.t} d={t.head.docs.d} word="DOCS" />
      <section className="wrap docs-hero">
        <div className="docs-searchbox">
          <span className="docs-search-icon" aria-hidden="true">⌕</span>
          <input ref={inputRef} className="docs-search-big" type="search" value={query}
            onChange={e => setQuery(e.target.value)} onKeyDown={onKey}
            placeholder={t.docs.searchBig} aria-label={t.docs.searchBig}
            autoComplete="off" enterKeyHint="search" />
          {query && (
            <button type="button" className="docs-search-clear" aria-label="×"
              onClick={() => { setQuery(''); inputRef.current?.focus() }}>×</button>
          )}
        </div>
        <div className="docs-chips">
          <span>{t.docs.hot}</span>
          {t.docs.hotWords.map(w => (
            <button key={w} type="button" onClick={() => { setQuery(w); inputRef.current?.focus() }}>{w}</button>
          ))}
        </div>
        {!q && recent.length > 0 && (
          <div className="docs-chips">
            <span>{t.docs.recent}</span>
            {recent.map(w => (
              <button key={w} type="button" onClick={() => setQuery(w)}>{w}</button>
            ))}
            <button type="button" className="docs-chips-clear" onClick={() => {
              setRecent([]); try { localStorage.removeItem(RECENT_KEY) } catch { /* noop */ }
            }}>{t.docs.clearRecent}</button>
          </div>
        )}
        {hits && (
          <div className="docs-results" role="listbox" aria-label={t.docs.search}>
            <p className="note">{t.docs.results.replace('{n}', String(hits.length))}</p>
            {hits.length ? hits.map((h, i) => (
              <button key={h.doc.id} type="button" role="option" aria-selected={i === active}
                className={`docs-hit${i === active ? ' active' : ''}`}
                onMouseEnter={() => setActive(i)} onClick={() => open(h.doc.id)}>
                <strong><Highlight text={h.doc.title} q={q} /></strong>
                <span className="docs-hit-cat">{t.docs.cats[catOf(h.doc)][0]}</span>
                {h.snippet && <span className="docs-hit-snip"><Highlight text={h.snippet} q={q} /></span>}
              </button>
            )) : <p className="note">{t.docs.noResults}</p>}
          </div>
        )}
      </section>

      <section className="wrap page-body docs-layout">
        {nav}
        <article className="docs-article">
          {article ? (
            <>
              <p className="docs-crumb">
                <Link to="/docs">{t.docs.back}</Link>
                {articleCat && <button type="button" className="docs-crumb-cat"
                  onClick={() => { setOpenCat(articleCat); navigate('/docs') }}>
                  {t.docs.cats[articleCat][0]}</button>}
                <span>{article.path}</span>
                <a href={`https://github.com/zzy89216-gif/ZyNova/blob/main/${article.path}`}
                  target="_blank" rel="noopener noreferrer">{t.docs.source} ↗</a>
              </p>
              {toc.length > 2 && (
                <details className="docs-toc">
                  <summary>{t.docs.toc}</summary>
                  <ul>{toc.map(h => (
                    <li key={h.id} className={h.level === 3 ? 'sub' : ''}>
                      <a href={`#${h.id}`} onClick={e => {
                        e.preventDefault()
                        document.getElementById(h.id)?.scrollIntoView({ behavior: 'smooth' })
                      }}>{h.text}</a>
                    </li>))}
                  </ul>
                </details>
              )}
              <Markdown body={article.body} fromPath={article.path}
                copyLabel={t.docs.copy} copiedLabel={t.docs.copied} />
              <div className="docs-pager">
                {prev ? <Link to={`/docs/${prev.id}`}>{t.docs.prev}<strong>{prev.title}</strong></Link> : <span />}
                {next && <Link className="next" to={`/docs/${next.id}`}>{t.docs.next}<strong>{next.title}</strong></Link>}
              </div>
            </>
          ) : (
            <>
              <h2 className="docs-browse-title">{t.docs.browse}</h2>
              <p className="lead">{t.docs.count.replace('{n}', String(docs.length))}</p>
              {t.docs.jaNote && <p className="note">{t.docs.jaNote}</p>}
              <div className="docs-cat-grid">
                {CAT_ORDER.filter(c => byCat.get(c)!.length).map(cat => (
                  <button key={cat} type="button"
                    className={`docs-cat-card${openCat === cat ? ' open' : ''}`}
                    aria-expanded={openCat === cat}
                    onClick={() => setOpenCat(openCat === cat ? null : cat)}>
                    <strong>{t.docs.cats[cat][0]}</strong>
                    <span>{t.docs.cats[cat][1]}</span>
                    <em>{t.docs.docsUnit.replace('{n}', String(byCat.get(cat)!.length))}</em>
                  </button>
                ))}
              </div>
              {openCat && (
                <div className="docs-cat-list">
                  <h3>{t.docs.cats[openCat][0]}</h3>
                  {catList(openCat)}
                </div>
              )}
            </>
          )}
        </article>
      </section>
      <button type="button" className="docs-top" aria-label={t.docs.top}
        onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}>{t.docs.top}</button>
    </>
  )
}
