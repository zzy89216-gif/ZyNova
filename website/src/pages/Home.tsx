import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Chip, Reveal, StarMark } from '../components/ui'
import StarTour from '../components/StarTour'
import { useI18n } from '../i18n'

export default function Home() {
  const { t } = useI18n()
  const h = t.home
  const latest = LATEST
  return (
    <div className="home-dark">
      <StarTour />

      <section className="manifesto">
        <Reveal>
          <p className="eyebrow">{h.about.eyebrow}</p>
          <h2>{h.about.h2a}{h.about.h2b}</h2>
          <p className="lead">{h.about.lead}</p>
          <div className="chips" >{h.about.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
        </Reveal>
      </section>

      <section className="wrap sec">
        <Reveal><div className="sec-head"><p className="eyebrow">{h.compare.eyebrow}</p><h2>{h.compare.title}</h2><p className="lead">{h.compare.lead}</p></div></Reveal>
        <div className="compare-table" role="table">
          <div className="compare-row compare-head" role="row"><span></span><span>{h.compare.cols[0]}</span><span>{h.compare.cols[1]}</span></div>
          {h.compare.rows.map(r => <div className="compare-row" role="row" key={r[0]}><span>{r[0]}</span><span>{r[1]}</span><span>{r[2]}</span></div>)}
        </div>
        <p className="note">{h.compare.pick}</p>
      </section>

      <section className="wrap sec">
        <Reveal><div className="sec-head"><p className="eyebrow">{h.features.eyebrow}</p><h2>{h.features.title}</h2><p className="lead">{h.features.lead}</p></div></Reveal>
        <div className="chapter-list">
          {h.features.items.map((f, i) => (
            <Reveal key={f.t} delay={Math.min(i, 4) * 40}>
              <article className={`chapter-row${/experimental|实验性/.test(f.t) ? ' exp' : ''}`}>
                <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
                <h3>{f.t}</h3>
                <div><p>{f.d}</p>
                  {f.chips && <div className="chips">{f.chips.map(c => <Chip key={c} tone={/experimental|实验性/.test(c) ? 'warn' : undefined}>{c}</Chip>)}</div>}
                </div>
              </article>
            </Reveal>
          ))}
        </div>
      </section>

      <section className="wrap sec">
        <Reveal>
          <div className="panel"><StarMark className="panel-star" /><div className="band">
            <div>
              <p className="eyebrow">{h.release.eyebrow}</p>
              <div className="ver">{latest.version}</div>
              <p className="desc">{h.release.notesHint || latest.notes[0]}</p>
              <div className="cta">
                <a className="btn primary" href={downloadUrl(latest.version)}>{h.release.ctaDownload}</a>
                <Link className="btn" to="/changelog">{h.release.ctaChangelog}</Link>
              </div>
            </div>
            <div>
              <p className="lead">{t.ui.published} {latest.date} · Android 8.0+ · {t.ui.universal}</p>
              <p className="note">{h.release.note}</p>
            </div>
          </div></div>
        </Reveal>
      </section>

      <section className="wrap sec">
        <Reveal>
          <div className="panel"><StarMark className="panel-star" />
            <p className="eyebrow">{h.community.eyebrow}</p>
            <h2>{h.community.title}</h2>
            <p className="lead">{h.community.lead}</p>
            <div className="cta">
              <Ext href={LINKS.discord}>Discord</Ext>
              <Ext href={LINKS.x}>X</Ext>
              <Ext href={LINKS.repo}>GitHub</Ext>
              <Ext href={LINKS.issues}>{t.ui.issue}</Ext>
            </div>
          </div>
        </Reveal>
      </section>
    </div>
  )
}
