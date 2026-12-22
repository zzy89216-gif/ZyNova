import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import { downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { useI18n, asset } from '../i18n'

/* One shape guides the visitor: app icon -> phone -> bubble -> folder -> node -> download arrow.
   Without JS / with reduced motion / if GSAP fails, the steps stack as a normal page. */
const SHAPES = [
  'M125 15H275Q335 15 335 75V225Q335 285 275 285H125Q65 285 65 225V75Q65 15 125 15Z',
  'M28 60H372Q390 60 390 78V222Q390 240 372 240H28Q10 240 10 222V78Q10 60 28 60Z',
  'M40 40H360Q385 40 385 65V215Q385 240 360 240H130L60 285L75 240H40Q15 240 15 215V65Q15 40 40 40Z',
  'M10 50H140L170 75H390V255H10Z',
  'M60 50H340L395 150L340 250H60L5 150Z',
  'M160 20H240V140H310L200 260L90 140H160Z',
]
/* [x, y, width, height] of the screenshot inside shapes 1-4 */
const BOX = [[10, 60, 380, 180], [15, 40, 370, 200], [10, 75, 380, 180], [5, 50, 390, 200]]

export default function StarTour() {
  const { t } = useI18n()
  const h = t.home, o = h.showcase
  const root = useRef<HTMLElement>(null)

  useEffect(() => {
    const el = root.current
    if (!el || window.matchMedia('(prefers-reduced-motion: reduce)').matches
      || new URLSearchParams(location.search).has('static')) return
    let ctx: { revert: () => void } | undefined
    let off = false
    Promise.all([import('gsap'), import('gsap/ScrollTrigger'), import('gsap/MorphSVGPlugin')])
      .then(([{ default: gsap }, { ScrollTrigger }, { MorphSVGPlugin }]) => {
        if (off) return
        gsap.registerPlugin(ScrollTrigger, MorphSVGPlugin)
        el.classList.add('on')
        ctx = gsap.context(() => {
          const q = (s: string) => el.querySelectorAll(s)
          const steps = q('.tour-step'), imgs = q('.tour-img')
          const tl = gsap.timeline({ scrollTrigger: { trigger: el, start: 'top top', end: '+=500%', pin: true, scrub: 0.6 } })
          SHAPES.slice(1).forEach((d, n) => {
            const i = n + 1, at = n * 1.5 + 0.3
            tl.to(q('.tour-shape'), { morphSVG: d, duration: 1, ease: 'power2.inOut' }, at)
            tl.to(steps[n], { autoAlpha: 0, y: -16, duration: 0.3 }, at)
            tl.fromTo(steps[i], { autoAlpha: 0, y: 16 }, { autoAlpha: 1, y: 0, duration: 0.3 }, at + 0.6)
            if (imgs[n - 1]) tl.to(imgs[n - 1], { opacity: 0, duration: 0.4 }, at)
            if (imgs[n]) tl.to(imgs[n], { opacity: 1, duration: 0.5 }, at + 0.55)
          })
          tl.to(q('.tour-z'), { opacity: 0, duration: 0.5 }, 0.85)
          tl.to({}, { duration: 0.5 })
        }, el)
      }).catch(() => el.classList.remove('on'))
    return () => { off = true; ctx?.revert(); el.classList.remove('on') }
  }, [])

  const links = ['/product', '/product', '/download', '/docs']
  const names = [t.nav.product, t.nav.product, t.nav.download, t.nav.docs]

  return (
    <section ref={root} className="tour" aria-label={o.brand}>
      <div className="tour-stage">
        <svg className="tour-art" viewBox="0 0 400 300" aria-hidden="true">
          <defs><clipPath id="tour-clip"><path className="tour-shape" d={SHAPES[0]} /></clipPath></defs>
          <path className="tour-shape tour-fill" d={SHAPES[0]} />
          <g clipPath="url(#tour-clip)">
            <image className="tour-z" href={asset('icon.png')} x="65" y="15" width="270" height="270" />
            {o.shots.map((s, i) => (
              <image className="tour-img" key={s.src} href={asset(s.src)} opacity="0" preserveAspectRatio="xMidYMid slice"
                x={BOX[i][0]} y={BOX[i][1]} width={BOX[i][2]} height={BOX[i][3]} />
            ))}
          </g>
          <path className="tour-shape tour-line" d={SHAPES[0]} />
        </svg>
        <div className="tour-steps">
          <div className="tour-step">
            <h1 className="brand-name">{o.brand}</h1>
            <p className="lead">{o.brandSub}</p>
            <div className="cta">
              <a className="btn primary" href={downloadUrl(LATEST.version)}>{h.hero.ctaDownload.replace('{v}', LATEST.version)}</a>
            </div>
            <p className="scroll-hint" aria-hidden="true">{o.scroll} ↓</p>
          </div>
          {o.shots.map((s, i) => (
            <div className="tour-step" key={s.src}>
              <img src={asset(s.src)} alt={s.alt} loading="lazy" />
              <p className="lead">{s.cap}</p>
              <div className="cta"><Link className="btn" to={links[i]}>{names[i]} →</Link></div>
            </div>
          ))}
          <div className="tour-step">
            <p className="lead">{h.release.eyebrow} · {LATEST.version}</p>
            <div className="cta">
              <a className="btn primary" href={downloadUrl(LATEST.version)}>{h.release.ctaDownload}</a>
              <Link className="btn" to="/community">{t.nav.community} →</Link>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
