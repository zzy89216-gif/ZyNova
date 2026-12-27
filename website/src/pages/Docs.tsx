import { useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Head } from '../components/ui'
import { useI18n } from '../i18n'
import { ALL_DOCS, SECTION_ORDER, primaryGroups, visibleDocs } from '../docs/data'
import { Markdown } from '../docs/markdown'

/* All user-visible repo docs, readable on-site. Content is generated
   at build time from the source .md files (see src/docs/data.ts). */
export default function Docs() {
  const { t, lang } = useI18n()
  const params = useParams()
  const slug = params['*'] ?? ''
  const [query, setQuery] = useState('')
  const docs = useMemo(() => visibleDocs(lang), [lang])
  const article = slug ? ALL_DOCS.get(slug) : undefined

  const q = query.trim().toLowerCase()
  const hits = q
    ? docs.filter(d => d.title.toLowerCase().includes(q) || d.path.toLowerCase().includes(q)
        || d.body.toLowerCase().includes(q))
    : null

  const groups = primaryGroups(lang)
  const shared = SECTION_ORDER
    .filter(s => s !== 'zh' && s !== 'en')
    .map(s => ({ key: s, title: t.docs.sections[s] ?? s,
                 items: docs.filter(d => d.section === s) }))
    .filter(g => g.items.length)

  const nav = (
    <nav className="docs-nav" aria-label={t.nav.docs}>
      <input className="docs-search" type="search" value={query}
        onChange={e => setQuery(e.target.value)} placeholder={t.docs.search}
        aria-label={t.docs.search} />
      {hits ? (
        hits.length ? (
          <ul>{hits.map(d => (
            <li key={d.id}><Link to={`/docs/${d.id}`}
              className={d.id === slug ? 'active' : ''}>{d.title}</Link></li>))}
          </ul>
        ) : <p className="note">{t.docs.noResults}</p>
      ) : (
        <>
          {groups.map(g => (
            <div key={g.title}>
              <h3>{g.title}</h3>
              <ul>{g.ids.map(id => (
                <li key={id}><Link to={`/docs/${id}`}
                  className={id === slug ? 'active' : ''}>{ALL_DOCS.get(id)?.title}</Link></li>))}
              </ul>
            </div>
          ))}
          {shared.map(g => (
            <div key={g.key}>
              <h3>{g.title}</h3>
              <ul>{g.items.map(d => (
                <li key={d.id}><Link to={`/docs/${d.id}`}
                  className={d.id === slug ? 'active' : ''}>{d.title}</Link></li>))}
              </ul>
            </div>
          ))}
        </>
      )}
    </nav>
  )

  return (
    <>
      <Head k={t.head.docs.k} t={t.head.docs.t} d={t.head.docs.d} word="DOCS" />
      <section className="wrap page-body docs-layout">
        {nav}
        <article className="docs-article">
          {article ? (
            <>
              <p className="docs-crumb">
                <Link to="/docs">{t.docs.back}</Link>
                <span>{article.path}</span>
                <a href={`https://github.com/zzy89216-gif/ZyNova/blob/main/${article.path}`}
                  target="_blank" rel="noopener noreferrer">{t.docs.source} ↗</a>
              </p>
              <Markdown body={article.body} fromPath={article.path} />
            </>
          ) : (
            <>
              <p className="lead">{t.docs.count.replace('{n}', String(docs.length))}</p>
              {t.docs.jaNote && <p className="note">{t.docs.jaNote}</p>}
              {groups.map(g => (
                <div key={g.title} className="docs-index-group">
                  <h2>{g.title}</h2>
                  <ul>{g.ids.map(id => (
                    <li key={id}><Link to={`/docs/${id}`}>{ALL_DOCS.get(id)?.title}</Link></li>))}
                  </ul>
                </div>
              ))}
              {shared.map(g => (
                <div key={g.key} className="docs-index-group">
                  <h2>{g.title}</h2>
                  <ul>{g.items.map(d => (
                    <li key={d.id}><Link to={`/docs/${d.id}`}>{d.title}</Link></li>))}
                  </ul>
                </div>
              ))}
            </>
          )}
        </article>
      </section>
    </>
  )
}
