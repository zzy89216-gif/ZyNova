import { useEffect, useRef, useState, type ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { asset, useI18n } from '../i18n'

/* Shared primitives, clean rewrite. No reveal-on-scroll: content is
   never hidden waiting for JS. External links always new-tab. */

export function Logo() {
  return (
    <Link to="/" className="brand" aria-label="ZyNova">
      <img src={asset('icon.png')} alt="" aria-hidden="true" width={34} height={34} />
      ZyNova
    </Link>
  )
}

export function ExtLink({ href, children, className = 'btn' }:
  { href: string; children: ReactNode; className?: string }) {
  return <a className={className} href={href} target="_blank" rel="noopener noreferrer">{children}</a>
}

/* The one download action, reused by header, drawer, home and
   download page so every surface links the same stable APK. */
export function DownloadButton({ className = 'btn primary big', children }:
  { className?: string; children: ReactNode }) {
  return <a className={className} href={downloadUrl(LATEST.version)}>{children}</a>
}

export function PageHead({ eyebrow, title, lead }:
  { eyebrow: string; title: string; lead?: string }) {
  return (
    <header className="page-head wrap">
      <p className="eyebrow">{eyebrow}</p>
      <h1>{title}</h1>
      {lead && <p className="lead">{lead}</p>}
    </header>
  )
}

export function SectionHead({ eyebrow, title, lead, id }:
  { eyebrow: string; title: string; lead?: string; id?: string }) {
  return (
    <div className="sec-head">
      <p className="eyebrow">{eyebrow}</p>
      <h2 id={id}>{title}</h2>
      {lead && <p className="lead">{lead}</p>}
    </div>
  )
}

export function Chips({ items }: { items: string[] }) {
  const warn = /experimental|实验性|実験/
  return (
    <div className="chips">
      {items.map(c => <span key={c} className={`chip${warn.test(c) ? ' warn' : ''}`}>{c}</span>)}
    </div>
  )
}

export function Disclaimer() {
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

/* Copy with fallback: clipboard API can be absent (insecure context,
   old WebView) — then select-and-copy via a temp textarea, and if
   that fails too, say nothing false. Timer cleaned up on unmount. */
export function CopyButton({ text, label, doneLabel }:
  { text: string; label: string; doneLabel: string }) {
  const [done, setDone] = useState(false)
  const timer = useRef<number | undefined>(undefined)
  useEffect(() => () => window.clearTimeout(timer.current), [])
  const copy = async () => {
    let ok = false
    try { await navigator.clipboard.writeText(text); ok = true } catch { /* fall through */ }
    if (!ok) {
      const ta = document.createElement('textarea')
      ta.value = text
      ta.style.position = 'fixed'; ta.style.opacity = '0'
      document.body.appendChild(ta)
      ta.select()
      try { ok = document.execCommand('copy') } catch { ok = false }
      ta.remove()
    }
    if (ok) {
      setDone(true)
      window.clearTimeout(timer.current)
      timer.current = window.setTimeout(() => setDone(false), 1600)
    }
  }
  return (
    <button type="button" className="btn small" onClick={copy} aria-live="polite">
      {done ? doneLabel : label}
    </button>
  )
}

/* In-site doc link for the current language (ja reads English docs). */
export function docPath(lang: string, file: string) {
  return `/docs/docs/${lang === 'zh-CN' ? 'zh' : 'en'}/${file.replace(/\.md$/, '')}`
}
