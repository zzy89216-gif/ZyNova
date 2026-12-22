import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Chip, Reveal, StarMark } from '../components/ui'
import { useI18n, asset } from '../i18n'

/* Short pinned showcase (~1.8 screens of scroll):
   the hero star shrinks into the nav logo position, then a fixed
   landscape phone frame crossfades through 4 real screenshots, one
   caption each. Animated layers sit below text/buttons and never
   receive pointer events. No JS / reduced-motion / GSAP failure:
   star, phone frame with all 4 shots and all captions stack. */
export default function Home() {
  const { t } = useI18n()
  const h = t.home
  const o = h.showcase
  const latest = LATEST
  const rootRef = useRef<HTMLDivElement>(null)
  useEffect(() => {
    const root = rootRef.current
    if (!root) return
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
    if (new URLSearchParams(window.location.search).has('static')) return
    let ctx: { revert: () => void } | undefined
    let cancelled = false
    import('gsap').then(async ({ default: gsap }) => {
      const { ScrollTrigger } = await import('gsap/ScrollTrigger')
      if (cancelled || !rootRef.current) return
      gsap.registerPlugin(ScrollTrigger)
      const sec = root.querySelector<HTMLElement>('.showcase')
      const star = root.querySelector<HTMLElement>('.show-star')
      if (!sec || !star) return
      sec.classList.add('showcase-on')
      /* delta from star centre to nav logo centre, from layout offsets
         (transform-independent, so refresh mid-scroll stays correct).
         The star is centred in .show-visual via left/top 50% + translate. */
      const visual = root.querySelector<HTMLElement>('.show-visual')
      const toLogo = () => {
        const logo = document.querySelector<HTMLElement>('.nav .brand-star')
        const l = logo?.getBoundingClientRect()
        if (!l || !visual) return { x: 0, y: 0, s: 0.08 }
        const stage = sec.getBoundingClientRect()
        const cx = stage.left + visual.offsetLeft + visual.offsetWidth / 2
        const cy = visual.offsetTop + visual.offsetHeight / 2
        return { x: l.left + l.width / 2 - cx, y: l.top + l.height / 2 - cy,
                 s: l.width / star.offsetWidth }
      }
      const tl = gsap.timeline({
        scrollTrigger: { trigger: sec, start: 'top top', end: '+=180%', pin: true, scrub: 0.5, anticipatePin: 1, invalidateOnRefresh: true },
      })
      /* star shrinks into the logo spot, small bounce on landing, hands over to the real logo */
      tl.to(star, { x: () => toLogo().x, y: () => toLogo().y, scale: () => toLogo().s,
        rotate: 90, duration: 1, ease: 'power2.inOut' }, 0)
      tl.to(star, { scale: () => toLogo().s * 1.35, duration: .14, ease: 'power2.out' }, 1)
      tl.to(star, { scale: () => toLogo().s, opacity: 0, duration: .2, ease: 'back.out(2)' }, 1.14)
      tl.to('.scroll-hint', { opacity: 0, duration: .3 }, 0)
      /* phone frame takes the visual column */
      tl.fromTo('.phone-frame', { opacity: 0, y: 36, scale: .97 },
        { opacity: 1, y: 0, scale: 1, duration: .6, ease: 'power2.out' }, .75)
      tl.fromTo('.show-cap', { opacity: 0, y: 16 }, { opacity: 1, y: 0, duration: .45 }, 1)
      /* 4 real screenshots, one caption each */
      const shots = gsap.utils.toArray<HTMLElement>('.phone-shot', root)
      const caps = gsap.utils.toArray<HTMLElement>('.cap-item', root)
      shots.forEach((el, i) => {
        if (i === 0) return
        const at = 1.55 + (i - 1) * .75
        tl.to(shots[i - 1], { opacity: 0, duration: .4, ease: 'power1.inOut' }, at)
        tl.fromTo(el, { opacity: 0, scale: 1.03 }, { opacity: 1, scale: 1, duration: .45, ease: 'power1.out' }, at)
        tl.to(caps[i - 1], { opacity: 0, y: -10, duration: .3 }, at)
        tl.fromTo(caps[i], { opacity: 0, y: 14 }, { opacity: 1, y: 0, duration: .4 }, at + .1)
      })
      tl.fromTo('.show-progress i', { scaleX: 0 }, { scaleX: 1, ease: 'none', duration: 3.9 }, 0)
      tl.to({}, { duration: .35 }, 3.55) /* hold the last shot */
      ctx = { revert: () => { tl.scrollTrigger?.kill(); tl.kill(); sec.classList.remove('showcase-on') } }
    }).catch(() => { /* stacked layout stays complete */ })
    return () => { cancelled = true; ctx?.revert() }
  }, [])
  return (
    <div ref={rootRef} className="home-dark">
      <section className="showcase" aria-label={o.brand}>
        <div className="showcase-stage">
          <div className="show-text">
            <p className="eyebrow">{h.hero.eyebrow}</p>
            <h1 className="brand-name">{o.brand}</h1>
            <p className="lead">{o.brandSub}</p>
            <div className="cta">
              <a className="btn primary" href={downloadUrl(latest.version)}>{h.hero.ctaDownload.replace('{v}', latest.version)}</a>
              <Link className="btn" to="/download">{h.hero.ctaAll}</Link>
            </div>
            <p className="meta">{h.hero.meta}</p>
            <p className="scroll-hint" aria-hidden="true">{o.scroll} ↓</p>
          </div>

          <div className="show-visual" aria-hidden="true">
            <div className="show-star"><StarMark /></div>
            <div className="phone-frame">
              <span className="phone-cam" />
              {o.shots.map((s, i) => (
                <img key={s.src} className={`phone-shot${i === 0 ? ' first' : ''}`}
                  src={asset(s.src)} alt="" loading={i === 0 ? 'eager' : 'lazy'} />
              ))}
            </div>
          </div>

          <div className="show-cap">
            {o.shots.map((s, i) => (
              <p className="cap-item" key={s.src}>
                <span className="cap-num">{String(i + 1).padStart(2, '0')} / 04</span>
                <span>{s.cap}</span>
              </p>
            ))}
          </div>

          <div className="show-progress" aria-hidden="true"><i /></div>
        </div>
      </section>

      <section className="manifesto">
        <Reveal>
          <StarMark className="manifesto-star" />
          <p className="eyebrow" style={{ marginTop: 40 }}>{h.about.eyebrow}</p>
          <h2>{h.about.h2a}{h.about.h2b}</h2>
          <p className="lead">{h.about.lead}</p>
          <div className="chips" >{h.about.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
        </Reveal>
      </section>

      <section className="wrap sec">
        <Reveal><div className="sec-head"><p className="eyebrow">{h.features.eyebrow}</p><h2>{h.features.title}</h2><p className="lead">{h.features.lead}</p></div></Reveal>
        <div className="chapter-list">
          {h.features.items.map((f, i) => (
            <Reveal key={f.t} delay={Math.min(i, 4) * 40}>
              <article className="chapter-row">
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
