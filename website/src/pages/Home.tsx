import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Chip, Reveal } from '../components/ui'
import { useI18n } from '../i18n'

/* Nanfu-global-style immersive dark homepage: no screenshots.
   Brand orbit graphic + giant typography carry the visual;
   GSAP ScrollTrigger pins chapters and rotates/scales the orbit
   with scroll progress. Content is visible by default — GSAP,
   reduced-motion and small screens degrade to stacked fades. */
function Orbit({ className = '' }: { className?: string }) {
  return (
    <svg className={`orbit ${className}`} viewBox="0 0 600 600" aria-hidden="true">
      <defs>
        <linearGradient id="orb-g" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stopColor="#7cb8ff" /><stop offset=".55" stopColor="#3b82f6" /><stop offset="1" stopColor="#1d4ed8" />
        </linearGradient>
        <radialGradient id="orb-core"><stop offset="0" stopColor="#dbeafe" /><stop offset=".45" stopColor="#60a5fa" /><stop offset="1" stopColor="#1e3a8a" stopOpacity="0" /></radialGradient>
      </defs>
      <circle cx="300" cy="300" r="150" fill="url(#orb-core)" opacity=".55" />
      <g className="orbit-ring r1"><circle cx="300" cy="300" r="248" fill="none" stroke="url(#orb-g)" strokeWidth="1.5" strokeDasharray="3 10" opacity=".8" /><circle cx="548" cy="300" r="7" fill="#93c5fd" /></g>
      <g className="orbit-ring r2"><ellipse cx="300" cy="300" rx="272" ry="108" fill="none" stroke="#60a5fa" strokeWidth="1.5" opacity=".55" transform="rotate(-24 300 300)" /><circle cx="84" cy="392" r="5" fill="#bfdbfe" /></g>
      <g className="orbit-ring r3"><ellipse cx="300" cy="300" rx="272" ry="108" fill="none" stroke="#2563eb" strokeWidth="1.5" opacity=".4" transform="rotate(38 300 300)" /></g>
      <path d="M228 218h144L228 382h144" fill="none" stroke="#eff6ff" strokeWidth="26" strokeLinecap="round" strokeLinejoin="round" />
      <path d="M470 150l7 20 20 7-20 7-7 20-7-20-20-7 20-7z" fill="#dbeafe" />
    </svg>
  )
}

export default function Home() {
  const { t } = useI18n()
  const h = t.home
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
      const mm = gsap.matchMedia(); ctx = mm
      /* hero orbit drifts/rotates as you leave the first screen */
      gsap.to('.hero-orbit', { rotate: 38, scale: 1.18, y: 90, opacity: .35, ease: 'none',
        scrollTrigger: { trigger: '.hero', start: 'top top', end: 'bottom top', scrub: 0.6 } })
      gsap.to('.hero-word', { yPercent: -18, opacity: .12, ease: 'none',
        scrollTrigger: { trigger: '.hero', start: 'top top', end: 'bottom top', scrub: 0.6 } })
      /* chapters: desktop pin, giant number + orbit rotate/scale */
      mm.add('(min-width: 981px)', () => {
        const sec = root.querySelector<HTMLElement>('.chapters')
        if (!sec) return
        sec.classList.add('chapters-on')
        const chapters = gsap.utils.toArray<HTMLElement>('.chapter', sec)
        const tl = gsap.timeline({ scrollTrigger: { trigger: sec, start: 'top top', end: '+=240%', pin: true, scrub: 0.6, anticipatePin: 1 } })
        tl.fromTo('.chapter-progress i', { scaleX: 0 }, { scaleX: 1, ease: 'none', duration: 1 }, 0)
        tl.fromTo('.chapter-orbit', { rotate: -30, scale: .82 }, { rotate: 150, scale: 1.12, ease: 'none', duration: 1 }, 0)
        chapters.forEach((ch, i) => {
          const at = i / chapters.length, span = 1 / chapters.length
          tl.fromTo(ch, { opacity: 0, y: 90 }, { opacity: 1, y: 0, duration: span * .38, ease: 'power2.out' }, at)
          if (i < chapters.length - 1) tl.to(ch, { opacity: 0, y: -70, duration: span * .3, ease: 'power1.in' }, at + span * .7)
        })
        return () => sec.classList.remove('chapters-on')
      })
      /* mobile: chapters rise/fade, numbers parallax — no pin, no hijack */
      mm.add('(max-width: 980px)', () => {
        gsap.utils.toArray<HTMLElement>('.chapter, .stat-tile', root).forEach((el) => {
          gsap.fromTo(el, { opacity: 0, y: 56 }, { opacity: 1, y: 0, duration: 1, ease: 'power3.out',
            scrollTrigger: { trigger: el, start: 'top 88%', once: true } })
        })
        gsap.to('.chapter-orbit', { rotate: 70, scale: 1.08, ease: 'none',
          scrollTrigger: { trigger: '.chapters', start: 'top bottom', end: 'bottom top', scrub: 0.6 } })
      })
    }).catch(() => { /* static layout stays complete */ })
    return () => { cancelled = true; ctx?.revert() }
  }, [])
  return (
    <div ref={rootRef} className="home-dark">
      <section className="hero">
        <div className="hero-grid" aria-hidden="true" />
        <Orbit className="hero-orbit" />
        <div className="wrap hero-copy">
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
        <div className="hero-word" aria-hidden="true">ZYNOVA</div>
      </section>

      <section className="chapters" aria-label={h.story.title}>
        <Orbit className="chapter-orbit" />
        <div className="wrap chapters-inner">
          <p className="eyebrow">{h.story.eyebrow} — {h.story.title}</p>
          {h.stats.map((s, i) => (
            <article className="chapter" key={s.label}>
              <div className="chapter-num">{s.n}</div>
              <div>
                <span className="num">{String(i + 1).padStart(2, '0')} / {s.label}</span>
                <h2>{h.story.steps[i]?.t}</h2>
                <p>{s.d}</p>
              </div>
            </article>
          ))}
          <div className="chapter-progress" aria-hidden="true"><i /></div>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split start">
          <Reveal><p className="eyebrow">{h.about.eyebrow}</p><h2>{h.about.h2a}<br />{h.about.h2b}</h2></Reveal>
          <Reveal delay={90}>
            <p className="lead">{h.about.lead}</p>
            <div className="chips">{h.about.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
          </Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <Reveal><div className="sec-head"><p className="eyebrow">{h.features.eyebrow}</p><h2>{h.features.title}</h2><p className="lead">{h.features.lead}</p></div></Reveal>
        <div className="rows">
          {h.features.items.map((f, i) => (
            <Reveal key={f.t} delay={i * 40}>
              <div className="row">
                <span className="num">{String(i + 1).padStart(2, '0')}</span>
                <div><h3>{f.t}</h3>
                  {f.chips && <div className="chips">{f.chips.map(c => <Chip key={c} tone={/experimental|实验性/.test(c) ? 'warn' : undefined}>{c}</Chip>)}</div>}
                </div>
                <p>{f.d}</p>
              </div>
            </Reveal>
          ))}
        </div>
      </section>

      <section className="wrap sec">
        <div className="stat-tiles">
          {h.gallery.items.map((s, i) => (
            <Reveal key={s.cap} delay={i * 50}>
              <div className="stat-tile"><span className="num">{String(i + 1).padStart(2, '0')}</span><h3>{s.cap}</h3></div>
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
    </div>
  )
}
