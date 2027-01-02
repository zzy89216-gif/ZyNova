import { useEffect, useMemo, useRef, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { PageHead } from '../components/ui'
import { ALL_DOCS, visibleDocs, type DocArticle } from '../docs/data'
import { Markdown, headingsOf } from '../docs/markdown'
import { useI18n } from '../i18n'

/* Docs, clean rewrite. Find-first: one big search on top, browse by
   use-case category, collapsed directory, on-site reading. Content
   is generated at build time from repo Markdown (src/docs/data.ts).
   Unknown slug shows a clear not-found instead of the browse page. */

const CAT_ORDER = ['start', 'download', 'renderer', 'multiplayer', 'mods',
  'plugins', 'ai', 'troubleshoot', 'changelog', 'license', 'more'] as const
type Cat = typeof CAT_ORDER[number]

function catOf(d: DocArticle): Cat {
  const base = d.id.split('/').pop() ?? ''
  if (base === 'CHANGELOG' || base === 'version-history' || base === 'release') return 'changelog'
  if (/^(licenses?|LICENSE|THIRD_PARTY_NOTICES|TRADEMARK)$/.test(base)
    || d.path.includes('/licenses/')
    || d.path.includes('/assets/licenses/')) return 'license'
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

/* Ranked full-text search over plain text (doc.text, markup already
   stripped in data.ts): title > filename > body frequency. All terms
   must hit (AND). Short ASCII terms match as whole words, so "AI"
   does not hit "Français" or "available"; longer ones match as a
   word prefix ("mod" -> "mods"). Primary-language docs rank first;
   the many same-named i18n intro pages are penalised and capped so
   they cannot flood the results. */
interface Hit { doc: DocArticle; score: number; snippet: string }
const esc = (s: string) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
function termRe(term: string, global = false): RegExp {
  const flags = global ? 'gi' : 'i'
  if (/^[a-z0-9][a-z0-9-]*$/.test(term)) {
    // whole word for acronyms (ai), word prefix otherwise (mod/renderer)
    return term.length <= 2
      ? new RegExp(`(^|[^a-z0-9])${esc(term)}(?![a-z0-9])`, flags)
      : new RegExp(`(^|[^a-z0-9])${esc(term)}`, flags)
  }
  return new RegExp(esc(term), flags)
}
function search(docs: DocArticle[], q: string): Hit[] {
  const terms = q.toLowerCase().split(/\s+/).filter(Boolean)
  const hits: Hit[] = []
  for (const doc of docs) {
    const base = (doc.id.split('/').pop() ?? '').toLowerCase()
    let score = doc.section === 'zh' || doc.section === 'en' ? 25
      : doc.section === 'i18n' ? -60
      : doc.section === 'inapp' ? -20
      : doc.section === 'repo' ? -10 : 0
    let ok = true
    for (const term of terms) {
      const re = termRe(term)
      let s = 0
      if (doc.title.toLowerCase() === term) s += 100
      else if (re.test(doc.title)) s += 50
      if (base === term || base.startsWith(`${term}-`)) s += 60
      else if (re.test(doc.path)) s += 15
      const inBody = doc.text.match(termRe(term, true))?.length ?? 0
      if (inBody) s += Math.min(inBody, 10) * 2
      if (!s) { ok = false; break }
      score += s
    }
    if (!ok) continue
    let snippet = ''
    const m = termRe(terms[0]).exec(doc.text)
    if (m) {
      const from = Math.max(0, m.index - 40)
      const to = Math.min(doc.text.length, m.index + m[0].length + 90)
      snippet = `${from > 0 ? '…' : ''}${doc.text.slice(from, to).trim()}${to < doc.text.length ? '…' : ''}`
    }
    hits.push({ doc, score, snippet })
  }
  hits.sort((a, b) => b.score - a.score)
  // Cap i18n intro pages unless the query names one explicitly.
  const wantI18n = terms.some(t => t === 'i18n' || docs.some(
    d => d.section === 'i18n' && d.path.toLowerCase().includes(`/${t}/`)))
  let i18nSeen = 0
  return hits.filter(h => h.doc.section !== 'i18n' || wantI18n || ++i18nSeen <= 3)
    .slice(0, 30)
}

function Highlight({ text, q }: { text: string; q: string }) {
  const terms = q.trim().split(/\s+/).filter(Boolean)
  if (!terms.length) return <>{text}</>
  const re = new RegExp(
    `(${terms.map(t => t.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')).join('|')})`, 'gi')
  return (
    <>
      {text.split(re).map((part, i) =>
        terms.some(t => part.toLowerCase() === t.toLowerCase())
          ? <mark key={i}>{part}</mark> : part)}
    </>
  )
}

const RECENT_KEY = 'zynova-docs-recent'
function loadRecent(): string[] {
  try {
    const v = JSON.parse(localStorage.getItem(RECENT_KEY) ?? '[]')
    return Array.isArray(v) ? v.filter(x => typeof x === 'string') : []
  } catch { return [] }
}

export default function Docs() {
  const { t, lang } = useI18n()
  const navigate = useNavigate()
  const slug = useParams()['*'] ?? ''
  const [query, setQuery] = useState('')
  const [active, setActive] = useState(0)
  const [recent, setRecent] = useState<string[]>(loadRecent)
  const [openCat, setOpenCat] = useState<Cat | null>(null)
  const inputRef = useRef<HTMLInputElement>(null)

  const docs = useMemo(() => visibleDocs(lang), [lang])
  const article = slug ? ALL_DOCS.get(slug) : undefined
  const missing = Boolean(slug) && !article

  const byCat = useMemo(() => {
    const m = new Map<Cat, DocArticle[]>(CAT_ORDER.map(c => [c, []]))
    for (const d of docs) m.get(catOf(d))!.push(d)
    for (const list of m.values()) list.sort((a, b) => a.title.localeCompare(b.title))
    return m
  }, [docs])

  const articleCat = article ? catOf(article) : null
  useEffect(() => { if (articleCat) setOpenCat(articleCat) }, [articleCat])
  useEffect(() => { setActive(0) }, [query])

  const q = query.trim()
  const hits = useMemo(() => (q ? search(docs, q) : null), [docs, q])

  const remember = (word: string) => {
    const next = [word, ...recent.filter(r => r !== word)].slice(0, 6)
    setRecent(next)
    try { localStorage.setItem(RECENT_KEY, JSON.stringify(next)) } catch { /* private mode */ }
  }
  const open = (id: string) => {
    if (q) remember(q)
    setQuery('')
    navigate(`/docs/${id}`)
  }
  const onKey = (e: React.KeyboardEvent) => {
    if (e.key === 'Escape') { setQuery(''); return }
    if (!hits?.length) return
    if (e.key === 'ArrowDown') { e.preventDefault(); setActive(a => Math.min(a + 1, hits.length - 1)) }
    else if (e.key === 'ArrowUp') { e.preventDefault(); setActive(a => Math.max(a - 1, 0)) }
    else if (e.key === 'Enter' && hits[active]) { e.preventDefault(); open(hits[active].doc.id) }
  }

  const catList = (cat: Cat) => (
    <ul>
      {byCat.get(cat)!.map(d => (
        <li key={d.id}>
          <Link to={`/docs/${d.id}`} className={d.id === slug ? 'active' : ''}>{d.title}</Link>
        </li>
      ))}
    </ul>
  )

  const siblings = articleCat ? byCat.get(articleCat)! : []
  const pos = article ? siblings.findIndex(d => d.id === article.id) : -1
  const prev = pos > 0 ? siblings[pos - 1] : undefined
  const next = pos >= 0 && pos < siblings.length - 1 ? siblings[pos + 1] : undefined
  const toc = article ? headingsOf(article.body) : []

  return (
    <>
      <PageHead eyebrow={t.head.docs.k} title={t.head.docs.t} lead={t.head.docs.d} />

      <section className="wrap docs-search">
        <div className="searchbox">
          <span className="icon" aria-hidden="true">⌕</span>
          <input ref={inputRef} type="search" value={query}
            onChange={e => setQuery(e.target.value)} onKeyDown={onKey}
            placeholder={t.docs.searchBig} aria-label={t.docs.searchBig}
            autoComplete="off" enterKeyHint="search" />
          {query && (
            <button type="button" className="search-clear" aria-label="×"
              onClick={() => { setQuery(''); inputRef.current?.focus() }}>×</button>
          )}
        </div>
        <div className="chip-row">
          <span>{t.docs.hot}</span>
          {t.docs.hotWords.map(w => (
            <button key={w} type="button"
              onClick={() => { setQuery(w); inputRef.current?.focus() }}>{w}</button>
          ))}
        </div>
        {!q && recent.length > 0 && (
          <div className="chip-row">
            <span>{t.docs.recent}</span>
            {recent.map(w => (
              <button key={w} type="button" onClick={() => setQuery(w)}>{w}</button>
            ))}
            <button type="button" onClick={() => {
              setRecent([])
              try { localStorage.removeItem(RECENT_KEY) } catch { /* noop */ }
            }}>{t.docs.clearRecent}</button>
          </div>
        )}
        {hits && (
          <div className="results" role="listbox" aria-label={t.docs.search}>
            <p className="note">{t.docs.results.replace('{n}', String(hits.length))}</p>
            {hits.length ? hits.map((h, i) => (
              <button key={h.doc.id} type="button" role="option" aria-selected={i === active}
                className={`hit${i === active ? ' active' : ''}`}
                onMouseEnter={() => setActive(i)} onClick={() => open(h.doc.id)}>
                <strong><Highlight text={h.doc.title} q={q} /></strong>
                <span className="cat">{t.docs.cats[catOf(h.doc)][0]} · {h.doc.path}</span>
                {h.snippet && (
                  <span className="snip"><Highlight text={h.snippet} q={q} /></span>
                )}
              </button>
            )) : <p className="note">{t.docs.noResults}</p>}
          </div>
        )}
      </section>

      <section className="wrap docs-layout">
        <nav className="docs-nav" aria-label={t.nav.docs}>
          {CAT_ORDER.filter(c => byCat.get(c)!.length).map(cat => (
            <div key={cat} className="docs-nav-cat">
              <button type="button" className="docs-nav-head"
                aria-expanded={openCat === cat}
                onClick={() => setOpenCat(openCat === cat ? null : cat)}>
                <span>{t.docs.cats[cat][0]}</span>
                <span className="count">{byCat.get(cat)!.length}</span>
                <span aria-hidden="true">{openCat === cat ? '▾' : '▸'}</span>
              </button>
              {openCat === cat && catList(cat)}
            </div>
          ))}
        </nav>

        <article>
          {missing ? (
            <>
              <h2>{t.notFound.title}</h2>
              <p className="lead">{t.notFound.desc}</p>
              <div className="cta">
                <Link className="btn primary" to="/docs">{t.docs.back}</Link>
              </div>
            </>
          ) : article ? (
            <>
              <p className="crumb">
                <Link to="/docs">{t.docs.back}</Link>
                {articleCat && (
                  <button type="button"
                    onClick={() => { setOpenCat(articleCat); navigate('/docs') }}>
                    {t.docs.cats[articleCat][0]}
                  </button>
                )}
                <span className="path">{article.path}</span>
                <a href={`https://github.com/zzy89216-gif/ZyNova/blob/main/${article.path}`}
                  target="_blank" rel="noopener noreferrer">{t.docs.source} ↗</a>
              </p>
              {toc.length > 2 && (
                <details className="toc">
                  <summary>{t.docs.toc}</summary>
                  <ul>
                    {toc.map(h => (
                      <li key={h.id} className={h.level === 3 ? 'sub' : ''}>
                        <button type="button"
                          onClick={() => document.getElementById(h.id)
                            ?.scrollIntoView({ behavior: 'smooth', block: 'start' })}>
                          {h.text}
                        </button>
                      </li>
                    ))}
                  </ul>
                </details>
              )}
              <Markdown body={article.body} fromPath={article.path}
                copyLabel={t.docs.copy} copiedLabel={t.docs.copied} />
              <div className="pager">
                {prev
                  ? <Link to={`/docs/${prev.id}`}>{t.docs.prev}<strong>{prev.title}</strong></Link>
                  : <span />}
                {next && (
                  <Link className="next" to={`/docs/${next.id}`}>
                    {t.docs.next}<strong>{next.title}</strong>
                  </Link>
                )}
              </div>
            </>
          ) : (
            <>
              <h2>{t.docs.browse}</h2>
              <p className="lead">{t.docs.count.replace('{n}', String(docs.length))}</p>
              {t.docs.jaNote && <p className="note">{t.docs.jaNote}</p>}
              <div className="cat-grid">
                {CAT_ORDER.filter(c => byCat.get(c)!.length).map(cat => (
                  <button key={cat} type="button"
                    className={`cat-card${openCat === cat ? ' open' : ''}`}
                    aria-expanded={openCat === cat}
                    onClick={() => setOpenCat(openCat === cat ? null : cat)}>
                    <strong>{t.docs.cats[cat][0]}</strong>
                    <span>{t.docs.cats[cat][1]}</span>
                    <em>{t.docs.docsUnit.replace('{n}', String(byCat.get(cat)!.length))}</em>
                  </button>
                ))}
              </div>
              {openCat && (
                <div className="cat-list">
                  <h3>{t.docs.cats[openCat][0]}</h3>
                  {catList(openCat)}
                </div>
              )}
            </>
          )}
        </article>
      </section>

      <button type="button" className="to-top" aria-label={t.docs.top}
        onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}>
        {t.docs.top}
      </button>
    </>
  )
}
