import { createContext, useContext } from 'react'
import { zh, type Dict } from './zh'
import { en } from './en'

export type Lang = 'zh-CN' | 'EN'
export const BASE = import.meta.env.BASE_URL

export function langFromPath(pathname: string): Lang | null {
  const base = BASE.replace(/\/+$/, '')
  const clean = pathname.replace(/\/+$/, '')
  const rest = base && clean.toLowerCase().startsWith(base.toLowerCase()) ? clean.slice(base.length) : clean
  const seg = rest.replace(/^\/+/, '').split('/')[0]?.toLowerCase()
  if (seg === 'en') return 'EN'
  if (seg === 'zh-cn') return 'zh-CN'
  return null
}

export function detectLang(): Lang {
  // 路径优先；无路径前缀时默认中文（项目主语言），构建期可用 VITE_DEFAULT_LANG=EN 覆盖
  return langFromPath(location.pathname) ?? ((import.meta.env.VITE_DEFAULT_LANG === 'EN') ? 'EN' : 'zh-CN')
}

export const asset = (p: string) => `${BASE}${p.replace(/^\/+/, '')}`
export const langUrl = (lang: Lang) => `${BASE}${lang === 'EN' ? 'EN/' : 'zh-CN/'}${location.hash || ''}`

const Ctx = createContext<{ lang: Lang; t: Dict }>({ lang: 'zh-CN', t: zh })
export const useI18n = () => useContext(Ctx)

export function I18nProvider({ lang, children }: { lang: Lang; children: React.ReactNode }) {
  return <Ctx.Provider value={{ lang, t: lang === 'zh-CN' ? zh : en }}>{children}</Ctx.Provider>
}
