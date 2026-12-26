import { useState } from 'react'
import { LINKS } from '../config/links'
import { RELEASES } from '../config/releases'
import { Head, Reveal } from '../components/ui'
import { useI18n } from '../i18n'

/* Changelog stays quiet: plain head, readable timeline, no narrative. */
export default function Changelog() {
  const { t } = useI18n()
  const c = t.changelog
  const [all, setAll] = useState(false)
  return (
    <>
      <Head k={t.head.changelog.k} t={t.head.changelog.t} d={t.head.changelog.d} plain />
      <section className="wrap page-body">
        {!c.showNotes && <p className="note">{c.notesHint}</p>}
        <div className="timeline">
          {(all ? RELEASES : RELEASES.slice(0, 4)).map((r, i) => (
            <Reveal key={r.version} delay={i < 4 ? i * 40 : 0}>
              <article className={`tl${r.channel === 'stable' ? ' stable' : ''}`}>
                <div className="tl-head">
                  <h3>{r.version}</h3>
                  <span className={`badge ${r.channel}`}>{r.channel === 'stable' ? c.stable : c.pre}</span>
                  <span className="date">{r.date}</span>
                </div>
                {c.showNotes && <ul>{r.notes.map(n => <li key={n}>{n}</li>)}</ul>}
                <a className="btn small" href={r.url} target="_blank" rel="noopener noreferrer">{c.releaseLink}</a>
              </article>
            </Reveal>
          ))}
        </div>
        {!all && RELEASES.length > 3 && (
          <button type="button" className="btn" onClick={() => setAll(true)}>{c.older} ({RELEASES.length - 3})</button>
        )}
        <p className="note"><a href={LINKS.changelog}>{c.full}</a> · <a href={LINKS.releases}>{c.all}</a></p>
      </section>
    </>
  )
}
