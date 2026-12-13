import { useState } from 'react'
import { LINKS } from '../config/links'
export const Ext = ({ href, children, cls = 'btn' }: { href: string | null; children: React.ReactNode; cls?: string }) =>
  href ? <a className={cls} href={href} target="_blank" rel="noopener noreferrer">{children}</a>
       : <span className={`${cls} disabled`} aria-disabled="true">{children}（待配置）</span>
export const Head = ({ k, t, d }: { k: string; t: string; d?: string }) =>
  <header className="phead"><p className="eyebrow">{k}</p><h1>{t}</h1>{d && <p className="lead">{d}</p>}</header>
export const Disclaimer = () => <p className="note">ZyNova 是基于 ZalithLauncher2 开源代码的非官方项目，与 ZalithLauncher2 官方不存在合作、授权或隶属关系。上游：<a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">ZalithLauncher2</a>。</p>
export const CopyBtn = ({ text }: { text: string }) => {
  const [done, setDone] = useState(false)
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(text)
      setDone(true)
      setTimeout(() => setDone(false), 1600)
    } catch { /* ignore */ }
  }
  return <button type="button" className="btn small" onClick={copy}>{done ? '已复制' : '复制'}</button>
}
