import { useEffect, useRef } from 'react'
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
          <h1><span className="line">{h.hero.h1a}</span><span className="line">{h.hero.h1b}</span></h1>
          <p className="lead">{h.hero.lead}<br /><em>Context First. Less Steps.</em></p>
          <div className="cta">
            <a className="btn primary" href={downloadUrl(latest.version)}>{h.hero.ctaDownload.replace('{v}', latest.version)}</a>
            <Link className="btn" to="/download">{h.hero.ctaAll}</Link>
            <a className="btn ghost" href={LINKS.repo} target="_blank" rel="noopener noreferrer">{t.ui.github}</a>
          </div>
          <p className="meta">{h.hero.meta}</p>
        </div>
        <div className="hero-visual">
          <div className="frame"><img src={asset('shots/home.jpg')} alt={h.hero.altHome} fetchPriority="high" decoding="async" /></div>
        </div>
      </section>


      <Story h={h} />
      <section className="wrap sec">
        <div className="split start">
          <Reveal><p className="eyebrow">{h.about.eyebrow}</p><h2>{h.about.h2a}<br />{h.about.h2b}</h2></Reveal>
          <Reveal delay={90}>
            <p className="lead">{h.about.lead}</p>
            <div className="chips">{h.about.chips.map((c, i) => <Chip key={c} tone={i === 2 ? 'ok' : i === 3 ? 'warn' : undefined}>{c}</Chip>)}</div>
          </Reveal>
        </div>
      </section>

      <div className="wrap"><div className="divider" /></div>

      <section className="wrap sec">
        <Reveal><div className="sec-head center"><p className="eyebrow">{h.features.eyebrow}</p><h2>{h.features.title}</h2><p className="lead">{h.features.lead}</p></div></Reveal>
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
            <h2>{h.ai.h2a}<br />{h.ai.h2b}</h2>
            <p className="lead">{h.ai.lead}</p>
            <div className="chips">{h.ai.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
            <p className="note">{h.ai.note}</p>
          </Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal>
            <p className="eyebrow">{h.renderer.eyebrow}</p>
            <h2>{h.renderer.h2a}<br />{h.renderer.h2b}</h2>
            <p className="lead">{h.renderer.lead}</p>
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
          </div>
        </Reveal>
      </section>

      <section className="wrap sec">
        <Reveal>
          <div className="panel center">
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
    </>
  )
}

/* Apple-style scrollytelling: the product screen pins while chapters
   crossfade beside it, driven by scroll progress (scrub, no hijack).
   Content is visible by default; GSAP only enhances on wide screens.
   Reduced-motion / small screens / GSAP failure keep the stacked layout,
   where each chapter carries its own image. */
const STORY_SHOTS = ['shots/ai-install.jpg', 'shots/download.jpg', 'shots/home.jpg']
function Story({ h }: { h: ReturnType<typeof useI18n>['t']['home'] }) {
  const ref = useRef<HTMLElement>(null)
  useEffect(() => {
    const root = ref.current
    if (!root) return
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
    if (new URLSearchParams(window.location.search).has('static')) return
    let ctx: { revert: () => void } | undefined
    let cancelled = false
    import('gsap').then(async ({ default: gsap }) => {
      const { ScrollTrigger } = await import('gsap/ScrollTrigger')
      if (cancelled || !ref.current) return
      gsap.registerPlugin(ScrollTrigger)
      const mm = gsap.matchMedia()
      ctx = mm
      mm.add('(min-width: 981px)', () => {
        root.classList.add('story-on')
        const steps = gsap.utils.toArray<HTMLElement>('.story-step', root)
        const imgs = gsap.utils.toArray<HTMLElement>('.story-visual img', root)
        const tl = gsap.timeline({
          scrollTrigger: { trigger: root, start: 'top top', end: '+=220%', pin: true, scrub: 0.6, anticipatePin: 1 },
        })
        tl.fromTo('.story-progress i', { scaleX: 0 }, { scaleX: 1, ease: 'none', duration: 1 }, 0)
        tl.fromTo('.story-visual', { scale: 0.94, rotate: -1.5, y: 30 }, { scale: 1, rotate: 0, y: 0, ease: 'none', duration: 0.25 }, 0)
        steps.forEach((step, i) => {
          const at = i / steps.length
          const span = 1 / steps.length
          if (i > 0 && imgs[i]) {
            tl.to(imgs[i - 1], { opacity: 0, scale: 1.06, duration: span * 0.35, ease: 'power1.inOut' }, at)
            tl.fromTo(imgs[i], { opacity: 0, scale: 0.96 }, { opacity: 1, scale: 1, duration: span * 0.35, ease: 'power1.inOut' }, at)
          }
          tl.fromTo(step, { opacity: 0.15, y: 44 }, { opacity: 1, y: 0, duration: span * 0.4, ease: 'power2.out' }, at)
          if (i < steps.length - 1) tl.to(step, { opacity: 0.15, y: -24, duration: span * 0.3, ease: 'power1.in' }, at + span * 0.7)
        })
        tl.to('.story-visual', { scale: 0.97, y: -16, ease: 'none', duration: 0.12 }, 0.88)
        return () => root.classList.remove('story-on')
      })
      /* mobile/tablet: lightweight scroll polish, no pin.
         Chapters and images rise/fade as they enter; scrub-free. */
      mm.add('(max-width: 980px)', () => {
        const items = gsap.utils.toArray<HTMLElement>('.story-copy > .eyebrow, .story-copy > h2, .story-step', root)
        items.forEach((el) => {
          gsap.fromTo(el, { opacity: 0, y: 48 }, {
            opacity: 1, y: 0, duration: 1, ease: 'power3.out',
            scrollTrigger: { trigger: el, start: 'top 88%', once: true },
          })
        })
        gsap.utils.toArray<HTMLElement>('.step-img, .story-visual', root).forEach((el) => {
          gsap.fromTo(el, { scale: 0.94, y: 36 }, {
            scale: 1, y: 0, ease: 'none',
            scrollTrigger: { trigger: el, start: 'top 95%', end: 'top 45%', scrub: 0.5 },
          })
        })
      })
    }).catch(() => { /* progressive enhancement: keep static layout */ })
    return () => { cancelled = true; ctx?.revert() }
  }, [])
  return (
    <section ref={ref} className="story" aria-label={h.story.title}>
      <div className="wrap story-inner">
        <div className="story-copy">
          <p className="eyebrow">{h.story.eyebrow}</p>
          <h2>{h.story.title}</h2>
          <div className="story-steps">
            {h.story.steps.map((s, i) => (
              <div className="story-step" key={s.t}>
                <span className="num">{String(i + 1).padStart(2, '0')}</span>
                <h3>{s.t}</h3><p>{s.d}</p>
                <div className="step-img"><img loading="lazy" decoding="async" src={asset(STORY_SHOTS[i])} alt={s.t} /></div>
              </div>
            ))}
          </div>
          <div className="story-progress" aria-hidden="true"><i /></div>
        </div>
        <div className="story-visual" aria-hidden="true">
          {STORY_SHOTS.map(src => <img key={src} loading="lazy" decoding="async" src={asset(src)} alt="" />)}
        </div>
      </div>
    </section>
  )
}
