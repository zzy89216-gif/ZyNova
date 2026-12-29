import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Chips, ExtLink, SectionHead, docPath } from '../components/ui'
import { asset, useI18n } from '../i18n'

/* Home, clean rewrite. First screen: what it is, screenshot proof,
   ONE primary download + GitHub + Star. Then pick-by-use, three
   steps, formal features with experimental kept apart, costs stated
   plainly, full comparison behind a disclosure, release panel. */

const WARN = /experimental|实验性|実験/

export default function Home() {
  const { t, lang } = useI18n()
  const h = t.home
  const v = h.v2
  const formal = h.features.items.filter(f => !WARN.test(f.t))
  const experimental = h.features.items.filter(f => WARN.test(f.t))
  /* Path cards: download / product / in-site multiplayer doc / product. */
  const pathTargets: ({ href: string } | { to: string })[] = [
    { href: downloadUrl(LATEST.version) },
    { to: '/product' },
    { to: docPath(lang, 'terracotta.md') },
    { to: '/product' },
  ]

  return (
    <>
      <section className="wrap hero">
        <div>
          <p className="eyebrow">{h.hero.eyebrow}</p>
          <h1>{h.hero.h1a}<br />{h.hero.h1b}</h1>
          <p className="lead">{h.hero.lead}</p>
          <div className="cta">
            <a className="btn primary big" href={downloadUrl(LATEST.version)}>
              {h.hero.ctaDownload.replace('{v}', LATEST.version)}
            </a>
            <ExtLink href={LINKS.repo} className="btn big">GitHub ↗</ExtLink>
            <ExtLink href={LINKS.repo} className="btn big">{h.hero.ctaFeatures}</ExtLink>
          </div>
          <ul className="proof">
            {v.proof.map(p => <li key={p}>{p}</li>)}
          </ul>
          <p className="note">{h.hero.meta}</p>
        </div>
        <figure className="hero-shot">
          <img src={asset('shots/home.jpg')} alt={h.hero.altHome}
            width={2000} height={905} fetchPriority="high" decoding="async" />
          <figcaption>{v.shotCap}</figcaption>
        </figure>
      </section>

      <section className="wrap promo" aria-labelledby="promo-h">
        <div className="promo-head">
          <p className="promo-brand"><img src={asset('icon.png')} alt="" width={44} height={44} />{h.promo.eyebrow}</p>
          <h2 id="promo-h">{h.promo.title}</h2>
          <p>{h.promo.lead}</p>
        </div>
        <div className="promo-grid">
          {h.promo.panels.map(panel => (
            <article className="promo-panel" key={panel.k}>
              <p className="promo-k">{panel.k}</p>
              <h3>{panel.t}</h3>
              <p className="promo-d">{panel.d}</p>
              <figure className="promo-shot">
                <img src={asset(panel.src)} alt={panel.cap} width={2000} height={905}
                  loading="lazy" decoding="async" />
                <figcaption>{panel.cap}</figcaption>
              </figure>
            </article>
          ))}
        </div>
        <div className="promo-foot">
          <p>{h.promo.foot}</p>
          <a className="btn primary big" href={downloadUrl(LATEST.version)}>
            {h.hero.ctaDownload.replace('{v}', LATEST.version)}
          </a>
        </div>
      </section>

      <section className="wrap milestone" aria-label="ZyNova milestones">
        <article className="milestone-card gold">
          <div className="milestone-num">{t.milestone.installsNum}</div>
          <h2>{t.milestone.installsLabel}</h2>
          <p>{t.milestone.installsNote}</p>
        </article>
        <article className="milestone-card violet">
          <div className="milestone-num">{t.milestone.surveyNum}</div>
          <h2>{t.milestone.surveyLabel}</h2>
          <p>{t.milestone.surveyNote}</p>
        </article>
      </section>

      <section className="wrap sec" aria-labelledby="paths-h">
        <SectionHead id="paths-h" eyebrow={v.pathsEyebrow} title={v.pathsTitle} />
        <div className="grid">
          {v.paths.map((p, i) => {
            const target = pathTargets[i]
            return (
              <article className="card" key={p.t}>
                <span className="num">{String(i + 1).padStart(2, '0')}</span>
                <h3>{p.t}</h3>
                <p>{p.d}</p>
                {'href' in target
                  ? <a className="more" href={target.href}>{p.a} →</a>
                  : <Link className="more" to={target.to}>{p.a} →</Link>}
              </article>
            )
          })}
        </div>
      </section>

      <section className="wrap sec" aria-labelledby="steps-h">
        <SectionHead id="steps-h" eyebrow={v.stepsEyebrow} title={v.stepsTitle} />
        <ol className="steps">
          {v.steps.map((s, i) => (
            <li key={s.t}>
              <span className="step-num" aria-hidden="true">{i + 1}</span>
              <h3>{s.t}</h3>
              <p>{s.d}</p>
            </li>
          ))}
        </ol>
        <div className="shots">
          {h.gallery.items.map(g => (
            <figure className="shot" key={g.src}>
              <img src={asset(g.src)} alt={g.cap} width={2000} height={905}
                loading="lazy" decoding="async" />
              <figcaption>{g.cap}</figcaption>
            </figure>
          ))}
        </div>
      </section>

      <section className="wrap sec" aria-labelledby="feat-h">
        <SectionHead id="feat-h" eyebrow={h.features.eyebrow}
          title={h.features.title} lead={h.features.lead} />
        <div className="rows">
          {formal.map((f, i) => (
            <article className="row" key={f.t}>
              <span className="num">{String(i + 1).padStart(2, '0')}</span>
              <h3>{f.t}</h3>
              <div>
                <p>{f.d}</p>
                {f.chips && <Chips items={f.chips} />}
              </div>
            </article>
          ))}
        </div>
        {experimental.length > 0 && (
          <div className="exp-box">
            <h3>{v.expTitle}</h3>
            <p className="note">{v.expLead}</p>
            {experimental.map(f => (
              <article key={f.t}>
                <h4>{f.t}</h4>
                <p>{f.d}</p>
                {f.chips && <Chips items={f.chips} />}
              </article>
            ))}
          </div>
        )}
      </section>

      <section className="wrap sec" aria-labelledby="trust-h">
        <SectionHead id="trust-h" eyebrow={v.trustEyebrow} title={v.trustTitle} />
        <div className="grid">
          {v.trust.map(x => (
            <article className="card" key={x.t}>
              <h3>{x.t}</h3>
              <p>{x.d}</p>
            </article>
          ))}
        </div>
        <p className="note" style={{ marginTop: 18 }}>{h.ai.note}</p>
      </section>

      <section className="wrap sec" aria-labelledby="compare-h">
        <SectionHead id="compare-h" eyebrow={h.compare.eyebrow}
          title={h.compare.title} lead={h.compare.lead} />
        <p className="note">{h.compare.pick}</p>
        <details className="compare">
          <summary>{v.compareToggle}</summary>
          <div className="table-scroll">
            <table className="compare">
              <thead>
                <tr><th scope="col" aria-label="—" /><th scope="col">{h.compare.cols[0]}</th><th scope="col">{h.compare.cols[1]}</th></tr>
              </thead>
              <tbody>
                {h.compare.rows.map(r => (
                  <tr key={r[0]}>
                    <td>{r[0]}</td><td>{r[1]}</td><td>{r[2]}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </details>
        <p className="note" style={{ marginTop: 18 }}>{h.about.lead}</p>
        <Chips items={h.about.chips} />
      </section>

      <section className="wrap sec">
        <div className="panel">
          <p className="eyebrow">
            {h.release.eyebrow} · {LATEST.date} · Android 8.0+ · {t.ui.universal}
          </p>
          <div className="ver">{LATEST.version}</div>
          <p className="desc">{h.release.notesHint || LATEST.notes[0]}</p>
          <div className="cta">
            <a className="btn primary big" href={downloadUrl(LATEST.version)}>
              {h.release.ctaDownload}
            </a>
            <Link className="btn big" to="/changelog">{h.release.ctaChangelog}</Link>
            <ExtLink href={LINKS.discord} className="btn big">Discord</ExtLink>
            <ExtLink href={LINKS.repo} className="btn big">GitHub ↗</ExtLink>
          </div>
          <p className="note">{h.release.note}</p>
        </div>
      </section>
    </>
  )
}
