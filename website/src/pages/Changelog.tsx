import { useState } from 'react'
import { Link } from 'react-router-dom'
import { LINKS } from '../config/links'
import { RELEASES } from '../config/releases'
import { PageHead } from '../components/ui'
import { useI18n } from '../i18n'

/* Changelog, clean rewrite. First four releases, expand for the
   rest (count derived from the same slice — no off-by-one). */

const PAGE = 4

export default function Changelog() {
  const { t } = useI18n()
  const c = t.changelog
  const [all, setAll] = useState(false)
  const shown = all ? RELEASES : RELEASES.slice(0, PAGE)
  const hidden = RELEASES.length - shown.length

  return (
    <>
      <PageHead eyebrow={t.head.changelog.k} title={t.head.changelog.t} lead={t.head.changelog.d} />
      <section className="wrap">
        {!c.showNotes && c.notesHint && <p className="note">{c.notesHint}</p>}
        <div className="timeline">
          {shown.map(r => (
            <article key={r.version} className={`release-card${r.channel === 'stable' ? ' stable' : ''}`}>
              <div className="release-head">
                <h3>{r.version}</h3>
                <span className={`badge ${r.channel}`}>
                  {r.channel === 'stable' ? c.stable : c.pre}
                </span>
                <span className="date">{r.date}</span>
              </div>
              {c.showNotes && (
                <ul>{r.notes.map((n, i) => <li key={i}>{n}</li>)}</ul>
              )}
              <a className="btn small" href={r.url} target="_blank" rel="noopener noreferrer">
                {c.releaseLink}
              </a>
            </article>
          ))}
        </div>
        {hidden > 0 && (
          <button type="button" className="btn" aria-expanded={all}
            onClick={() => setAll(true)}>
            {c.older} ({hidden})
          </button>
        )}
        <p className="note" style={{ marginTop: 24 }}>
          <Link to="/docs/meta/CHANGELOG">{c.full}</Link>
          {' · '}
          <a href={LINKS.releases} target="_blank" rel="noopener noreferrer">{c.all}</a>
        </p>
      </section>
    </>
  )
}
