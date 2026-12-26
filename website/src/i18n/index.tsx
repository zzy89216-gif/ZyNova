import { createContext, useContext } from 'react'
import { zh, type Dict } from './zh'
import { en } from './en'
import { ja } from './ja'

export type Lang = 'zh-CN' | 'EN' | 'JA'
export const BASE = import.meta.env.BASE_URL

export function langFromPath(pathname: string): Lang | null {
  const base = BASE.replace(/\/+$/, '')
  const clean = pathname.replace(/\/+$/, '')
  const rest = base && clean.toLowerCase().startsWith(base.toLowerCase()) ? clean.slice(base.length) : clean
  const seg = rest.replace(/^\/+/, '').split('/')[0]?.toLowerCase()
  if (seg === 'en') return 'EN'
  if (seg === 'ja') return 'JA'
  if (seg === 'zh-cn') return 'zh-CN'
  return null
}

export function detectLang(): Lang {
  // 路径优先；无路径前缀时按浏览器语言判定（ja→日语、en→英文、其余中文），
  // 构建期可用 VITE_DEFAULT_LANG=EN/JA 覆盖浏览器判定
  const fromPath = langFromPath(location.pathname)
  if (fromPath) return fromPath
  const forced = import.meta.env.VITE_DEFAULT_LANG
  if (forced === 'EN' || forced === 'JA') return forced
  const nav = (navigator.language || '').toLowerCase()
  if (nav.startsWith('ja')) return 'JA'
  if (nav.startsWith('en')) return 'EN'
  return 'zh-CN'
}

export const asset = (p: string) => `${BASE}${p.replace(/^\/+/, '')}`
export const langUrl = (lang: Lang) => `${BASE}${lang === 'zh-CN' ? 'zh-CN/' : `${lang}/`}${location.hash || ''}`

const Ctx = createContext<{ lang: Lang; t: Dict }>({ lang: 'zh-CN', t: zh })
export const useI18n = () => useContext(Ctx)

export function I18nProvider({ lang, children }: { lang: Lang; children: React.ReactNode }) {
  return <Ctx.Provider value={{ lang, t: lang === 'zh-CN' ? zh : lang === 'JA' ? ja : en }}>{children}</Ctx.Provider>
}
