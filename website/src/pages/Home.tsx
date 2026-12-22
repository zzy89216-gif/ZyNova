import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Chip, Reveal, StarMark } from '../components/ui'
import { useI18n, asset } from '../i18n'

/* One-take scrollytelling (adapted from a leaf-protagonist template):
   the ZyNova star stays fixed in frame for four acts — falls in with
   the brand, lights its rings toward three selling points, morphs
   into a phone/launcher silhouette, then morphs back and lands on
   the Download button. ScrollTrigger pin + scrub, so scrolling back
   replays it in reverse. MorphSVG is a paid GSAP Club plugin, so the
   morph is hand-written point interpolation (star <-> superellipse
   phone outline, same point count, Catmull-Rom smoothing).
   No JS / reduced-motion / GSAP failure: acts stack, all copy visible. */
const N = 72
function starPoints(): [number, number][] {
  return Array.from({ length: N }, (_, i) => {
    const a = (i / N) * Math.PI * 2 - Math.PI / 2
    const r = 196 / (1 + 2.6 * Math.pow(Math.abs(Math.sin(2 * a)), 1.6))
    return [300 + Math.cos(a) * r, 300 + Math.sin(a) * r]
  })
}
function phonePoints(): [number, number][] {
  const a = 128, b = 238, n = 4.2
  return Array.from({ length: N }, (_, i) => {
    const t = (i / N) * Math.PI * 2 - Math.PI / 2
    const c = Math.cos(t), s = Math.sin(t)
    return [300 + a * Math.sign(c) * Math.pow(Math.abs(c), 2 / n),
            300 + b * Math.sign(s) * Math.pow(Math.abs(s), 2 / n)]
  })
}
function smoothPath(pts: [number, number][]): string {
  let d = `M${pts[0][0].toFixed(1)} ${pts[0][1].toFixed(1)}`
  for (let i = 0; i < pts.length; i++) {
    const p0 = pts[(i - 1 + pts.length) % pts.length], p1 = pts[i]
    const p2 = pts[(i + 1) % pts.length], p3 = pts[(i + 2) % pts.length]
    d += `C${(p1[0] + (p2[0] - p0[0]) / 6).toFixed(1)} ${(p1[1] + (p2[1] - p0[1]) / 6).toFixed(1)},` +
         `${(p2[0] - (p3[0] - p1[0]) / 6).toFixed(1)} ${(p2[1] - (p3[1] - p1[1]) / 6).toFixed(1)},` +
         `${p2[0].toFixed(1)} ${p2[1].toFixed(1)}`
  }
  return d + 'Z'
}
const STAR = starPoints(), PHONE = phonePoints()
const morphD = (k: number) =>
  smoothPath(STAR.map(([x, y], i) => [x + (PHONE[i][0] - x) * k, y + (PHONE[i][1] - y) * k]))

function Protagonist() {
  return (
    <svg className="protagonist" viewBox="0 0 600 600" aria-hidden="true">
      <defs>
        <linearGradient id="star-g" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stopColor="#93c5fd" /><stop offset=".55" stopColor="#3b82f6" /><stop offset="1" stopColor="#1e40af" />
        </linearGradient>
        <radialGradient id="star-core"><stop offset="0" stopColor="#dbeafe" /><stop offset=".5" stopColor="#60a5fa" stopOpacity=".55" /><stop offset="1" stopColor="#1e3a8a" stopOpacity="0" /></radialGradient>
      </defs>
      <circle className="star-halo" cx="300" cy="300" r="230" fill="url(#star-core)" opacity=".7" />
      <g className="star-rings" fill="none" stroke="#60a5fa">
        <circle cx="300" cy="300" r="252" strokeWidth="1.5" strokeDasharray="3 10" opacity=".75" />
        <ellipse cx="300" cy="300" rx="276" ry="110" strokeWidth="1.5" opacity=".5" transform="rotate(-24 300 300)" />
        <ellipse cx="300" cy="300" rx="276" ry="110" stroke="#2563eb" strokeWidth="1.5" opacity=".4" transform="rotate(38 300 300)" />
      </g>
      <g className="star-links" stroke="#7cb8ff" strokeWidth="1.5" fill="none">
        <path className="star-link" d="M300 300 L96 452" />
        <path className="star-link" d="M300 300 L300 492" />
        <path className="star-link" d="M300 300 L504 452" />
        <circle cx="96" cy="452" r="6" fill="#93c5fd" stroke="none" />
        <circle cx="300" cy="492" r="6" fill="#93c5fd" stroke="none" />
        <circle cx="504" cy="452" r="6" fill="#93c5fd" stroke="none" />
      </g>
      <path className="morph-path" d={morphD(0)} fill="url(#star-g)" fillOpacity=".92" stroke="#bfdbfe" strokeWidth="2" />
      <path className="star-z" d="M238 224h124L238 376h124" fill="none" stroke="#eff6ff" strokeWidth="26" strokeLinecap="round" strokeLinejoin="round" />
      <g className="phone-ui" opacity="0">
        <rect x="206" y="112" width="188" height="34" rx="17" fill="rgba(255,255,255,.22)" />
        <circle cx="232" cy="129" r="6" fill="#eff6ff" /><circle cx="262" cy="129" r="6" fill="#bfdbfe" /><circle cx="292" cy="129" r="6" fill="#93c5fd" />
        <rect x="206" y="176" width="188" height="14" rx="7" fill="rgba(255,255,255,.35)" />
        <rect x="206" y="204" width="132" height="14" rx="7" fill="rgba(255,255,255,.22)" />
        <rect x="206" y="404" width="188" height="52" rx="26" fill="#eff6ff" />
        <path d="M288 418l26 12-26 12z" fill="#1d4ed8" />
      </g>
    </svg>
  )
}

export default function Home() {
  const { t } = useI18n()
  const h = t.home
  const o = h.onetake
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
      const sec = root.querySelector<HTMLElement>('.onetake')
      const path = root.querySelector<SVGPathElement>('.morph-path')
      if (!sec || !path) return
      sec.classList.add('onetake-on')
      gsap.set('.protagonist-wrap', { xPercent: -50, yPercent: -50 })
      const morph = { k: 0 }
      /* land the star exactly on the download button, wherever it sits */
      const landY = () => {
        const btn = root.querySelector<HTMLElement>('.land-btn')
        if (!btn) return window.innerHeight * .2
        const r = btn.getBoundingClientRect()
        return r.top + r.height / 2 - window.innerHeight * .46
      }
      const applyMorph = () => path.setAttribute('d', morphD(morph.k))
      const tl = gsap.timeline({
        scrollTrigger: { trigger: sec, start: 'top top', end: '+=340%', pin: true, scrub: 0.6, anticipatePin: 1, invalidateOnRefresh: true },
      })
      /* Act 1 — star falls in, brand appears */
      tl.fromTo('.protagonist-wrap', { y: () => -window.innerHeight * .14, rotate: -16, scale: .78, opacity: .92 },
        { y: 0, rotate: 0, scale: 1, opacity: 1, duration: 1, ease: 'power2.out' }, 0)
      tl.fromTo('.act-1', { opacity: 1, y: 26 }, { opacity: 1, y: 0, duration: .7, ease: 'power2.out' }, 0)
      tl.to('.act-1', { opacity: 0, y: -60, duration: .35, ease: 'power1.in' }, 1.05)
      /* Act 2 — star grows, rings + links light up to 3 selling points */
      tl.to('.protagonist-wrap', { scale: 1.22, rotate: 10, y: () => -window.innerHeight * .07, duration: 1, ease: 'power2.inOut' }, 1)
      tl.fromTo('.star-rings', { opacity: .15, scale: .82, transformOrigin: '300px 300px' },
        { opacity: 1, scale: 1, duration: .8 }, 1.1)
      tl.fromTo('.star-link', { strokeDasharray: 320, strokeDashoffset: 320, opacity: 0 },
        { strokeDashoffset: 0, opacity: .9, duration: .7, stagger: .12 }, 1.25)
      tl.fromTo('.act-2', { opacity: 0, y: 70 }, { opacity: 1, y: 0, duration: .6, ease: 'power2.out' }, 1.2)
      tl.fromTo('.sell-card', { opacity: 0, y: 54 }, { opacity: 1, y: 0, duration: .5, stagger: .14, ease: 'power2.out' }, 1.35)
      tl.to('.act-2', { opacity: 0, y: -60, duration: .35, ease: 'power1.in' }, 2.05)
      /* Act 3 — star morphs into the launcher phone */
      tl.to(morph, { k: 1, duration: 1, ease: 'power2.inOut', onUpdate: applyMorph }, 2)
      tl.to('.protagonist-wrap', { scale: 1.02, rotate: 0, y: 0, duration: 1, ease: 'power2.inOut' }, 2)
      tl.to('.star-rings, .star-links, .star-z', { opacity: 0, duration: .45 }, 2.15)
      tl.to('.phone-ui', { opacity: 1, duration: .5 }, 2.55)
      tl.fromTo('.act-3', { opacity: 0, y: 70 }, { opacity: 1, y: 0, duration: .6, ease: 'power2.out' }, 2.3)
      tl.to('.act-3', { opacity: 0, y: -60, duration: .35, ease: 'power1.in' }, 3.05)
      /* Act 4 — morphs back, lands on the Download button */
      tl.to(morph, { k: 0, duration: .8, ease: 'power2.inOut', onUpdate: applyMorph }, 3)
      tl.to('.phone-ui', { opacity: 0, duration: .3 }, 3)
      tl.to('.star-z', { opacity: 1, duration: .4 }, 3.35)
      tl.to('.protagonist-wrap', { scale: .2, y: landY, rotate: 14, duration: .95, ease: 'power2.inOut' }, 3.05)
      tl.fromTo('.act-4', { opacity: 0, y: 70 }, { opacity: 1, y: 0, duration: .6, ease: 'power2.out' }, 3.25)
      tl.fromTo('.land-btn', { scale: 1 }, { scale: 1.05, duration: .22, yoyo: true, repeat: 1, ease: 'power2.out' }, 3.92)
      tl.fromTo('.onetake-progress i', { scaleX: 0 }, { scaleX: 1, ease: 'none', duration: 4 }, 0)
      ctx = { revert: () => { tl.scrollTrigger?.kill(); tl.kill(); sec.classList.remove('onetake-on') } }
    }).catch(() => { /* stacked layout stays complete */ })
    return () => { cancelled = true; ctx?.revert() }
  }, [])
  return (
    <div ref={rootRef} className="home-dark">
      <section className="onetake" aria-label={o.brand}>
        <div className="onetake-stage">
          <div className="hero-grid" aria-hidden="true" />
          <div className="protagonist-wrap" aria-hidden="true"><Protagonist /></div>

          <div className="act act-1">
            <p className="eyebrow">{h.hero.eyebrow}</p>
            <h1 className="brand-name">{o.brand}</h1>
            <p className="lead">{o.brandSub}<br /><em>Context First. Less Steps.</em></p>
            <p className="meta">{h.hero.meta}</p>
            <div className="cta act-1-cta">
              <a className="btn primary" href={downloadUrl(latest.version)}>{h.hero.ctaDownload.replace('{v}', latest.version)}</a>
            </div>
            <p className="scroll-hint" aria-hidden="true">{o.scroll} ↓</p>
          </div>

          <div className="act act-2">
            <h2>{o.sellTitle}</h2>
            <div className="sell-cards">
              {h.stats.map((s, i) => (
                <article className="sell-card" key={s.label}>
                  <div className="sell-num">{s.n}</div>
                  <h3>{h.story.steps[i]?.t} · {s.label}</h3>
                  <p>{s.d}</p>
                </article>
              ))}
            </div>
          </div>

          <div className="act act-3">
            <p className="eyebrow">{h.story.eyebrow}</p>
            <h2>{o.productTitle}</h2>
            <p className="lead">{o.productLead}</p>
          </div>

          <div className="act act-4">
            <h2>{o.downloadTitle}</h2>
            <p className="lead">{o.downloadLead.replace('{v}', latest.version)}</p>
            <div className="cta">
              <a className="btn primary land-btn" href={downloadUrl(latest.version)}>{h.hero.ctaDownload.replace('{v}', latest.version)}</a>
              <Link className="btn" to="/download">{h.hero.ctaAll}</Link>
              <a className="btn ghost" href={LINKS.repo} target="_blank" rel="noopener noreferrer">{t.ui.github}</a>
            </div>
            <p className="meta">{h.release.note}</p>
          </div>

          <div className="onetake-progress" aria-hidden="true"><i /></div>
        </div>
      </section>

      <section className="manifesto">
        <Reveal>
          <StarMark className="manifesto-star" />
          <p className="eyebrow" style={{ justifyContent: 'center', marginTop: 40 }}>{h.about.eyebrow}</p>
          <h2>{h.about.h2a}{h.about.h2b}</h2>
          <p className="lead">{h.about.lead}</p>
          <div className="chips" style={{ justifyContent: 'center' }}>{h.about.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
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
        <Reveal><div className="sec-head"><p className="eyebrow">{h.gallery.eyebrow}</p><h2>{h.gallery.title}</h2><p className="lead">{h.gallery.lead}</p></div></Reveal>
        <div className="stat-tiles">
          {h.gallery.items.map((s, i) => (
            <Reveal key={s.cap} delay={i * 50}>
              <figure className="stat-tile" style={{ margin: 0 }}>
                <img loading="lazy" src={asset(s.src)} alt={s.cap} />
                <figcaption className="tile-body"><span className="num">{String(i + 1).padStart(2, '0')}</span><h3>{s.cap}</h3></figcaption>
              </figure>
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
          <div className="panel center"><StarMark className="panel-star" />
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
