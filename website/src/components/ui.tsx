import { useEffect, useId, useRef, useState } from 'react'
import { LINKS } from '../config/links'
import { useI18n } from '../i18n'

export const Ext = ({ href, children, cls = 'btn', ariaLabel }: { href: string; children: React.ReactNode; cls?: string; ariaLabel?: string }) => (
  <a className={cls} href={href} target="_blank" rel="noopener noreferrer" aria-label={ariaLabel}>{children}</a>
)

/* Brand star + orbit rings — the motif that runs through every page. */
export const StarMark = ({ className = '' }: { className?: string }) => {
  const uid = useId().replace(/[^a-zA-Z0-9]/g, '')
  return (
  <svg className={`starmark ${className}`} viewBox="0 0 600 600" aria-hidden="true">
    <defs>
      <linearGradient id={`sm-g${uid}`} x1="0" y1="0" x2="1" y2="1">
        <stop offset="0" stopColor="#a8d4ff" /><stop offset=".55" stopColor="#3b82f6" /><stop offset="1" stopColor="#1e40af" />
      </linearGradient>
      <radialGradient id={`sm-c${uid}`}><stop offset="0" stopColor="#dbeafe" /><stop offset=".5" stopColor="#60a5fa" stopOpacity=".5" /><stop offset="1" stopColor="#1e3a8a" stopOpacity="0" /></radialGradient>
    </defs>
    <circle cx="300" cy="300" r="238" fill={`url(#sm-c${uid})`} opacity=".75" />
    <g className="sm-rings" fill="none" stroke="#60a5fa">
      <circle cx="300" cy="300" r="256" strokeWidth="1.5" strokeDasharray="3 11" opacity=".8" />
      <ellipse cx="300" cy="300" rx="282" ry="112" strokeWidth="1.5" opacity=".55" transform="rotate(-24 300 300)" />
      <ellipse cx="300" cy="300" rx="282" ry="112" stroke="#2563eb" strokeWidth="1.5" opacity=".45" transform="rotate(38 300 300)" />
    </g>
    <path d="M300 104c14 118 78 182 196 196-118 14-182 78-196 196-14-118-78-182-196-196 118-14 182-78 196-196Z" fill={`url(#sm-g${uid})`} fillOpacity=".94" stroke="#bfdbfe" strokeWidth="2" />
    <path d="M238 224h124L238 376h124" fill="none" stroke="#eff6ff" strokeWidth="26" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
  )
}

/* Immersive page hero: giant outline word, orbiting star, huge title.
   `plain` keeps Changelog quiet and readable — no narrative dressing. */
export const Head = ({ k, t, d, word, plain }: { k: string; t: string; d?: string; word?: string; plain?: boolean }) => (
  <header className={`page-hero${plain ? ' plain' : ''}`}>
    {!plain && <div className="hero-grid" aria-hidden="true" />}
    {!plain && word && <div className="hero-word" aria-hidden="true">{word}</div>}
    {!plain && <StarMark className="page-hero-star" />}
    <div className="wrap page-hero-inner">
      <Reveal>
        <p className="eyebrow"><span className="eyebrow-line" aria-hidden="true" />{k}</p>
        <h1>{t}</h1>
        {d && <p className="lead">{d}</p>}
      </Reveal>
    </div>
  </header>
)

export const Chip = ({ children, tone }: { children: React.ReactNode; tone?: 'ok' | 'warn' }) => (
  <span className={`chip${tone ? ` ${tone}` : ''}`}>{children}</span>
)

export const Disclaimer = () => {
  const { t } = useI18n()
  return (
    <p className="note disclaimer">
      {t.disclaimer.pre}
      <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">zalithlauncher.cn</a>
      {t.disclaimer.mid}
      <a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">{t.disclaimer.source}</a>
      {t.disclaimer.post}
    </p>
  )
}

export const CopyBtn = ({ text }: { text: string }) => {
  const { t } = useI18n()
  const [done, setDone] = useState(false)
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(text)
      setDone(true)
      setTimeout(() => setDone(false), 1600)
    } catch { /* clipboard unavailable */ }
  }
  return (
    <button type="button" className="btn small" onClick={copy} aria-live="polite">
      {done ? t.ui.copied : t.ui.copy}
    </button>
  )
}

export function Reveal({ children, className = '', delay = 0 }: { children: React.ReactNode; className?: string; delay?: number }) {
  const ref = useRef<HTMLDivElement>(null)
  useEffect(() => {
    const el = ref.current
    if (!el) return
    const force = window.matchMedia('(prefers-reduced-motion: reduce)').matches
      || new URLSearchParams(window.location.search).has('static')
    if (force || !('IntersectionObserver' in window)) { el.classList.add('in'); return }
    const io = new IntersectionObserver((entries) => {
      for (const e of entries) {
        if (e.isIntersecting) { el.classList.add('in'); io.disconnect() }
      }
    }, { threshold: 0.1, rootMargin: '0px 0px -6% 0px' })
    io.observe(el)
    return () => io.disconnect()
  }, [])
  return (
    <div ref={ref} className={`reveal ${className}`} style={delay ? { transitionDelay: `${delay}ms` } : undefined}>
      {children}
    </div>
  )
}
