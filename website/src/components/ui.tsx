import { useEffect, useRef, useState } from 'react'
import { LINKS } from '../config/links'

export const Ext = ({ href, children, cls = 'btn', ariaLabel }: { href: string; children: React.ReactNode; cls?: string; ariaLabel?: string }) => (
  <a className={cls} href={href} target="_blank" rel="noopener noreferrer" aria-label={ariaLabel}>{children}</a>
)

export const Head = ({ k, t, d }: { k: string; t: string; d?: string }) => (
  <header className="page-head wrap">
    <p className="eyebrow">{k}</p>
    <h1>{t}</h1>
    {d && <p className="lead">{d}</p>}
  </header>
)

export const Chip = ({ children, tone }: { children: React.ReactNode; tone?: 'ok' | 'warn' }) => (
  <span className={`chip${tone ? ` ${tone}` : ''}`}>{children}</span>
)

export const Disclaimer = () => (
  <p className="note">
    ZyNova 是基于 ZalithLauncher2 开源代码的非官方项目，与 ZalithLauncher2 官方不存在合作、授权或隶属关系。上游官网：
    <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">zalithlauncher.cn</a> · 上游源码：
    <a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">GitHub</a>。
  </p>
)

export const CopyBtn = ({ text }: { text: string }) => {
  const [done, setDone] = useState(false)
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(text)
      setDone(true)
      setTimeout(() => setDone(false), 1600)
    } catch { /* 剪贴板不可用时不提示 */ }
  }
  return (
    <button type="button" className="btn small" onClick={copy} aria-live="polite">
      {done ? '已复制' : '复制指纹'}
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
    }, { threshold: 0.12, rootMargin: '0px 0px -6% 0px' })
    io.observe(el)
    return () => io.disconnect()
  }, [])
  return (
    <div ref={ref} className={`reveal ${className}`} style={delay ? { transitionDelay: `${delay}ms` } : undefined}>
      {children}
    </div>
  )
}
