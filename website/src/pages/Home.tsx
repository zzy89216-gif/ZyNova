import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Chip, Reveal } from '../components/ui'
import { useI18n, asset } from '../i18n'

export default function Home() {
  const { t } = useI18n()
  const h = t.home
  const latest = LATEST
  return (
    <>
      <section className="hero wrap">
        <div className="hero-copy">
          <p className="eyebrow">{h.hero.eyebrow}</p>
          <h1><span className="grad">{h.hero.h1a}<br />{h.hero.h1b}</span></h1>
          <p className="lead">{h.hero.lead}<br /><em>Context First. Less Steps.</em></p>
          <div className="cta">
            <a className="btn primary" href={downloadUrl(latest.version)}>{h.hero.ctaDownload.replace('{v}', latest.version)}</a>
            <Link className="btn" to="/download">{h.hero.ctaAll}</Link>
            <a className="btn ghost" href={LINKS.repo} target="_blank" rel="noopener noreferrer">{t.ui.github}</a>
          </div>
          <p className="meta">{h.hero.meta}</p>
        </div>
        <div className="hero-visual">
          <div className="hero-glow" aria-hidden="true" />
          <div className="hero-main frame"><img src={asset('shots/home.jpg')} alt={h.hero.altHome} /></div>
          <div className="hero-float frame"><img src={asset('shots/ai-install.jpg')} alt={h.hero.altAi} /></div>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split start">
          <Reveal><p className="eyebrow">{h.about.eyebrow}</p><h2 style={{ marginTop: 18 }}>{h.about.h2a}<br />{h.about.h2b}</h2></Reveal>
          <Reveal delay={90}>
            <p className="lead">{h.about.lead}</p>
            <div className="chips">{h.about.chips.map((c, i) => <Chip key={c} tone={i === 2 ? 'ok' : i === 3 ? 'warn' : undefined}>{c}</Chip>)}</div>
          </Reveal>
        </div>
      </section>

      <div className="wrap"><div className="divider" /></div>

      <section className="wrap sec">
        <Reveal><div className="sec-head center"><p className="eyebrow" style={{ justifyContent: 'center' }}>{h.features.eyebrow}</p><h2>{h.features.title}</h2><p className="lead">{h.features.lead}</p></div></Reveal>
        <div className="rows">
          {h.features.items.map((f, i) => (
            <Reveal key={f.t} delay={i * 40}>
              <div className="row">
                <span className="num">{String(i + 1).padStart(2, '0')}</span>
                <div>
                  <h3>{f.t}</h3>
                  {f.chips && <div className="chips">{f.chips.map(c => <Chip key={c} tone={/experimental|实验性/.test(c) ? 'warn' : undefined}>{c}</Chip>)}</div>}
                </div>
                <p>{f.d}</p>
              </div>
            </Reveal>
          ))}
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal><div className="media"><img loading="lazy" src={asset('shots/ai-install.jpg')} alt={h.ai.alt} /></div></Reveal>
          <Reveal delay={90}>
            <p className="eyebrow">{h.ai.eyebrow}</p>
            <h2 style={{ marginTop: 18 }}>{h.ai.h2a}<br />{h.ai.h2b}</h2>
            <p className="lead" style={{ marginTop: 18 }}>{h.ai.lead}</p>
            <div className="chips">{h.ai.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
            <p className="note">{h.ai.note}</p>
          </Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal>
            <p className="eyebrow">{h.renderer.eyebrow}</p>
            <h2 style={{ marginTop: 18 }}>{h.renderer.h2a}<br />{h.renderer.h2b}</h2>
            <p className="lead" style={{ marginTop: 18 }}>{h.renderer.lead}</p>
            <div className="chips">{h.renderer.chips.map(c => <Chip key={c} tone={/experimental|实验性/.test(c) ? 'warn' : undefined}>{c}</Chip>)}</div>
            <p className="note">{h.renderer.note}</p>
          </Reveal>
          <Reveal delay={90}><div className="media"><img loading="lazy" src={asset('shots/renderer-list.jpg')} alt={h.renderer.alt} /></div></Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <Reveal><div className="sec-head"><p className="eyebrow">{h.gallery.eyebrow}</p><h2>{h.gallery.title}</h2><p className="lead">{h.gallery.lead}</p></div></Reveal>
        <div className="gallery">
          {h.gallery.items.map((s, i) => (
            <Reveal key={s.src} delay={i * 50}>
              <figure className="shot">
                <figcaption className="cap">{s.cap}</figcaption>
                <div className="media"><img loading="lazy" src={asset(s.src)} alt={s.cap} /></div>
              </figure>
            </Reveal>
          ))}
        </div>
      </section>

      <section className="wrap sec">
        <Reveal>
          <div className="panel band">
            <div>
              <p className="eyebrow">{h.release.eyebrow}</p>
              <div className="ver" style={{ marginTop: 16 }}>{latest.version}</div>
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
          </div>
        </Reveal>
      </section>

      <section className="wrap sec">
        <Reveal>
          <div className="panel" style={{ textAlign: 'center' }}>
            <p className="eyebrow" style={{ justifyContent: 'center' }}>{h.community.eyebrow}</p>
            <h2 style={{ marginTop: 18 }}>{h.community.title}</h2>
            <p className="lead" style={{ margin: '18px auto 0' }}>{h.community.lead}</p>
            <div className="cta" style={{ justifyContent: 'center' }}>
              <Ext href={LINKS.discord}>Discord</Ext>
              <Ext href={LINKS.x}>X</Ext>
              <Ext href={LINKS.repo}>GitHub</Ext>
              <Ext href={LINKS.issues}>{t.ui.issue}</Ext>
            </div>
          </div>
        </Reveal>
      </section>
    </>
  )
}
