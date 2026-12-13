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
  // 路径优先；无路径前缀时用构建期默认语言（主站英文、国内镜像站中文）
  return langFromPath(location.pathname) ?? ((import.meta.env.VITE_DEFAULT_LANG === 'zh-CN') ? 'zh-CN' : 'EN')
}

export const asset = (p: string) => `${BASE}${p.replace(/^\/+/, '')}`
export const langUrl = (lang: Lang) => `${BASE}${lang === 'EN' ? 'EN/' : 'zh-CN/'}${location.hash || ''}`

const Ctx = createContext<{ lang: Lang; t: Dict }>({ lang: 'EN', t: en })
export const useI18n = () => useContext(Ctx)

export function I18nProvider({ lang, children }: { lang: Lang; children: React.ReactNode }) {
  return <Ctx.Provider value={{ lang, t: lang === 'zh-CN' ? zh : en }}>{children}</Ctx.Provider>
}
