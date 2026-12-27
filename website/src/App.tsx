import { Suspense, lazy, useEffect, useState } from 'react'
import { NavLink, Route, Routes, Link, useLocation } from 'react-router-dom'
import { LINKS, downloadUrl } from './config/links'
import { LATEST } from './config/releases'
import { useI18n, langUrl, type Lang } from './i18n'
import { StarMark } from './components/ui'
import Home from './pages/Home'
import Product from './pages/Product'
import Download from './pages/Download'
import Changelog from './pages/Changelog'
const Docs = lazy(() => import('./pages/Docs')) // docs corpus loads on demand
import Community from './pages/Community'
import About from './pages/About'

export default function App() {
  const { lang, t } = useI18n()
  const [scrolled, setScrolled] = useState(false)
  const [open, setOpen] = useState(false)
  const loc = useLocation()

  const NAV: [string, string][] = [
    ['/', t.nav.home],
    ['/product', t.nav.product],
    ['/download', t.nav.download],
    ['/changelog', t.nav.changelog],
    ['/docs', t.nav.docs],
    ['/community', t.nav.community],
    ['/about', t.nav.about],
  ]
  const TITLES: Record<string, string> = {
    '/': t.meta.home, '/product': t.meta.product, '/download': t.meta.download,
    '/changelog': t.meta.changelog, '/docs': t.meta.docs, '/community': t.meta.community,
    '/about': t.meta.about,
  }

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 12)
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  useEffect(() => {
    setOpen(false)
    window.scrollTo(0, 0)
    document.title = TITLES[loc.pathname] ?? (loc.pathname.startsWith('/docs/') ? t.meta.docs : t.meta.notfound)
  }, [loc.pathname, t])

  const LANGS: [Lang, string][] = [['zh-CN', '中文'], ['EN', 'English'], ['JA', '日本語']]
  const langSwitch = (cls: string) => (
    <span className={cls} role="group" aria-label={t.footer.langLabel}>
      {LANGS.map(([l, label]) => (
        <a key={l} href={langUrl(l)} aria-current={l === lang ? 'true' : undefined}
          className={l === lang ? 'active' : ''}>{label}</a>
      ))}
    </span>
  )

  return (
    <>
      <a className="skip" href="#main">{t.nav.skip}</a>
      <div className="celebrate-banner" role="status">{t.banner}</div>
      <nav className={`nav${scrolled ? ' scrolled' : ''}${open ? ' open' : ''}`} aria-label="Main">
        <Link to="/" className="brand" aria-label="ZyNova"><StarMark className="brand-star" />ZyNova</Link>
        <div className="nav-links">
          {NAV.map(([p, l]) => <NavLink key={p} to={p} end={p === '/'} className={({ isActive }) => isActive ? 'active' : ''}>{l}</NavLink>)}
        </div>
        <div className="nav-side">
          {langSwitch('lang-nav')}
          <a className="btn small primary nav-dl" href={downloadUrl(LATEST.version)}>{t.ui.downloadApk}</a>
          <button className="burger" aria-expanded={open} aria-controls="mobile-menu" aria-label={t.nav.menu} onClick={() => setOpen(v => !v)}>
            <i aria-hidden="true" /><i aria-hidden="true" />
          </button>
        </div>
        {open && (
          <div className="mobile-menu" id="mobile-menu">
            {NAV.map(([p, l]) => <NavLink key={p} to={p} end={p === '/'} className={({ isActive }) => isActive ? 'active' : ''}>{l}</NavLink>)}
            <a className="btn primary" href={downloadUrl(LATEST.version)}>{t.ui.downloadApk} {LATEST.version}</a>
            {langSwitch('lang-nav mobile')}
          </div>
        )}
      </nav>

      <main id="main" className="page-fade">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/product" element={<Product />} />
          <Route path="/download" element={<Download />} />
          <Route path="/changelog" element={<Changelog />} />
          <Route path="/docs" element={<Suspense fallback={null}><Docs /></Suspense>} />
          <Route path="/docs/*" element={<Suspense fallback={null}><Docs /></Suspense>} />
          <Route path="/community" element={<Community />} />
          <Route path="/about" element={<About />} />
          <Route path="*" element={<section className="manifesto"><StarMark className="manifesto-star" /><h2>{t.notFound.title}</h2><p className="lead">{t.notFound.desc}</p><div className="cta" style={{ position: 'relative', zIndex: 2 }}><Link className="btn primary" to="/">{t.ui.backHome}</Link></div></section>} />
        </Routes>
      </main>

      <footer className="foot">
        <div className="wrap">
          <div className="foot-top">
            <div>
              <Link to="/" className="brand"><StarMark className="brand-star" />ZyNova</Link>
              <p>{t.footer.tagline}<br />{t.footer.tagline2}</p>
            </div>
            <div>
              <h4>{t.footer.project}</h4>
              <nav className="foot-links" aria-label={t.footer.project}>
                <a href={LINKS.repo} target="_blank" rel="noopener noreferrer">{t.footer.github}</a>
                <a href={LINKS.releases} target="_blank" rel="noopener noreferrer">{t.footer.releases}</a>
                <a href={LINKS.issues} target="_blank" rel="noopener noreferrer">{t.footer.issues}</a>
                <a href={LINKS.discussions} target="_blank" rel="noopener noreferrer">{t.footer.discussions}</a>
                <a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">{t.footer.upstreamGithub}</a>
              </nav>
            </div>
            <div>
              <h4>{t.footer.community}</h4>
              <nav className="foot-links" aria-label={t.footer.community}>
                <a href={LINKS.discord} target="_blank" rel="noopener noreferrer">{t.footer.discord}</a>
                <a href={LINKS.x} target="_blank" rel="noopener noreferrer">{t.footer.x}</a>
                <a href={LINKS.email}>{t.footer.email}</a>
                <a href={LINKS.afdian} target="_blank" rel="noopener noreferrer">{t.footer.sponsor}</a>
              </nav>
            </div>
            <div>
              <h4>{t.footer.resources}</h4>
              <nav className="foot-links" aria-label={t.footer.resources}>
                <Link to="/docs">{t.footer.docs}</Link>
                <a href={LINKS.changelog} target="_blank" rel="noopener noreferrer">{t.footer.changelog}</a>
                <a href={LINKS.license} target="_blank" rel="noopener noreferrer">{t.footer.license}</a>
                <a href={LINKS.notices} target="_blank" rel="noopener noreferrer">{t.footer.notices}</a>
                <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">{t.footer.upstreamSite}</a>
                {LINKS.mirrorSite && <a href={LINKS.mirrorSite} target="_blank" rel="noopener noreferrer">{t.footer.mirror}</a>}
              </nav>
            </div>
          </div>
          <div className="foot-bottom">
            <span>{t.footer.bottom1}</span>
            <span>{t.footer.bottom2}</span>
          </div>
          <div className="lang-switch">
            <span>{t.footer.langLabel}</span>
            {langSwitch('lang-nav foot')}
          </div>
        </div>
      </footer>
    </>
  )
}
