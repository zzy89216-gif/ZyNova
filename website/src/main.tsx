import React from 'react'
import { createRoot } from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import App from './App'
import { I18nProvider, detectLang } from './i18n'
import './styles/global.css'

const lang = detectLang()
document.documentElement.lang = lang === 'zh-CN' ? 'zh-CN' : lang === 'JA' ? 'ja' : 'en'
document.documentElement.dataset.lang = lang
if (!window.matchMedia('(prefers-reduced-motion: reduce)').matches) document.documentElement.classList.add('js')

createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <HashRouter>
      <I18nProvider lang={lang}>
        <App />
      </I18nProvider>
    </HashRouter>
  </React.StrictMode>,
)
