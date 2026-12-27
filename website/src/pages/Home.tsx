import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Chip, Reveal } from '../components/ui'
import { useI18n, asset } from '../i18n'

/* Redesign 2026-12-27 — information page, so delete interaction first
   (Bret Victor): product evidence and download in the first screen,
   no pinned scroll tour. Hierarchy by relationship, progressive
   disclosure for the 19-row comparison, experimental kept apart. */
export default function Home() {
  const { t } = useI18n()
  const h = t.home
  const v = h.v2
  const pathLinks = [downloadUrl(LATEST.version), '/product', LINKS.multiplayer, '/product']
  const formal = h.features.items.filter(f => !/experimental|实验性|実験/.test(f.t))
  const experimental = h.features.items.filter(f => /experimental|实验性|実験/.test(f.t))

  return (
    <div className="home-dark">
      {/* 1 · First screen: what it is, proof, one primary action */}
      <section className="hero2 wrap">
        <div className="hero2-copy">
          <p className="eyebrow"><span className="eyebrow-line" aria-hidden="true" />{h.hero.eyebrow}</p>
          <h1>{h.hero.h1a}<br />{h.hero.h1b}</h1>
          <p className="lead">{h.hero.lead}</p>
          <div className="cta">
            <a className="btn primary big" href={downloadUrl(LATEST.version)}>
              {h.hero.ctaDownload.replace('{v}', LATEST.version)}
            </a>
            <a className="btn big" href={LINKS.repo} target="_blank" rel="noopener noreferrer">GitHub ↗</a>
          </div>
          <p className="note"><a href={LINKS.repo} target="_blank" rel="noopener noreferrer">{h.hero.ctaFeatures}</a></p>
          <ul className="proof" aria-label={h.release.eyebrow}>
            {v.proof.map(p => <li key={p}>{p}</li>)}
          </ul>
          <p className="note">{h.hero.meta}</p>
        </div>
        <figure className="hero2-shot">
          <img src={asset('shots/home.jpg')} alt={h.hero.altHome} width={2000} height={905}
            fetchPriority="high" decoding="async" />
          <figcaption>{v.shotCap}</figcaption>
        </figure>
      </section>

      {/* 2 · Pick by use case (Chesky: start from the person, not the feature list) */}
      <section className="wrap sec" aria-labelledby="paths-h">
        <Reveal><div className="sec-head">
          <p className="eyebrow">{v.pathsEyebrow}</p>
          <h2 id="paths-h">{v.pathsTitle}</h2>
        </div></Reveal>
        <div className="path-grid">
          {v.paths.map((p, i) => (
            <article className="path-card" key={p.t}>
              <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
              <h3>{p.t}</h3>
              <p>{p.d}</p>
              {i === 0 || i === 2
                ? <a className="path-link" href={pathLinks[i]} {...(i === 2 ? { target: '_blank', rel: 'noopener noreferrer' } : {})}>{p.a} →</a>
                : <Link className="path-link" to={pathLinks[i]}>{p.a} →</Link>}
            </article>
          ))}
        </div>
      </section>

      {/* 3 · Three steps, each one job (Jobs: say it in one line) */}
      <section className="wrap sec" aria-labelledby="steps-h">
        <Reveal><div className="sec-head">
          <p className="eyebrow">{v.stepsEyebrow}</p>
          <h2 id="steps-h">{v.stepsTitle}</h2>
        </div></Reveal>
        <ol className="step-list">
          {v.steps.map((s, i) => (
            <li key={s.t}>
              <span className="step-num" aria-hidden="true">{i + 1}</span>
              <div><h3>{s.t}</h3><p>{s.d}</p></div>
            </li>
          ))}
        </ol>
        <div className="shot-strip">
          {h.gallery.items.map(g => (
            <figure key={g.src}>
              <img src={asset(g.src)} alt={g.cap} width={2000} height={905} loading="lazy" decoding="async" />
              <figcaption>{g.cap}</figcaption>
            </figure>
          ))}
        </div>
      </section>

      {/* 4 · Formal features; experimental physically separated (Japanese feedback) */}
      <section className="wrap sec" aria-labelledby="feat-h">
        <Reveal><div className="sec-head">
          <p className="eyebrow">{h.features.eyebrow}</p>
          <h2 id="feat-h">{h.features.title}</h2>
          <p className="lead">{h.features.lead}</p>
        </div></Reveal>
        <div className="chapter-list">
          {formal.map((f, i) => (
            <article className="chapter-row" key={f.t}>
              <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
              <h3>{f.t}</h3>
              <div><p>{f.d}</p>
                {f.chips && <div className="chips">{f.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>}
              </div>
            </article>
          ))}
        </div>
        <div className="exp-box">
          <h3>{v.expTitle}</h3>
          <p className="note">{v.expLead}</p>
          {experimental.map(f => (
            <article key={f.t}><h4>{f.t}</h4><p>{f.d}</p></article>
          ))}
        </div>
      </section>

      {/* 5 · Costs plainly (Zhang Xiaolong restraint + Norman signifiers) */}
      <section className="wrap sec" aria-labelledby="trust-h">
        <Reveal><div className="sec-head">
          <p className="eyebrow">{v.trustEyebrow}</p>
          <h2 id="trust-h">{v.trustTitle}</h2>
        </div></Reveal>
        <div className="path-grid trust-grid">
          {v.trust.map(x => (
            <article className="path-card" key={x.t}><h3>{x.t}</h3><p>{x.d}</p></article>
          ))}
        </div>
        <p className="note">{h.ai.note}</p>
      </section>

      {/* 6 · Full comparison behind disclosure (Rauch progressive disclosure) */}
      <section className="wrap sec" aria-labelledby="compare-h">
        <Reveal><div className="sec-head">
          <p className="eyebrow">{h.compare.eyebrow}</p>
          <h2 id="compare-h">{h.compare.title}</h2>
          <p className="lead">{h.compare.lead}</p>
          <p className="note">{h.compare.pick}</p>
        </div></Reveal>
        <details className="compare-details">
          <summary>{v.compareToggle}</summary>
          <div className="compare-table" role="table" aria-label={h.compare.title}>
            <div className="compare-row compare-head" role="row"><span></span><span>{h.compare.cols[0]}</span><span>{h.compare.cols[1]}</span></div>
            {h.compare.rows.map(r => (
              <div className="compare-row" role="row" key={r[0]}><span>{r[0]}</span><span>{r[1]}</span><span>{r[2]}</span></div>
            ))}
          </div>
        </details>
        <p className="note">{h.about.lead}</p>
        <div className="chips">{h.about.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
      </section>

      {/* 7 · Release + community, one primary action again */}
      <section className="wrap sec">
        <Reveal>
          <div className="panel">
            <p className="eyebrow">{h.release.eyebrow} · {LATEST.date} · Android 8.0+ · {t.ui.universal}</p>
            <div className="ver">{LATEST.version}</div>
            <p className="desc">{h.release.notesHint || LATEST.notes[0]}</p>
            <div className="cta">
              <a className="btn primary big" href={downloadUrl(LATEST.version)}>{h.release.ctaDownload}</a>
              <Link className="btn big" to="/changelog">{h.release.ctaChangelog}</Link>
              <Ext href={LINKS.discord}>Discord</Ext>
              <Ext href={LINKS.repo}>GitHub</Ext>
            </div>
            <p className="note">{h.release.note}</p>
          </div>
        </Reveal>
      </section>
    </div>
  )
}
