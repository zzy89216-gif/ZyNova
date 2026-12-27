import { Suspense, lazy, useEffect, useRef, useState } from 'react'
import { Link, NavLink, Route, Routes, useLocation } from 'react-router-dom'
import { LINKS, downloadUrl } from './config/links'
import { LATEST } from './config/releases'
import { langUrl, useI18n, type Lang } from './i18n'
import { Logo } from './components/ui'
import Home from './pages/Home'
import Product from './pages/Product'
import Download from './pages/Download'
import Changelog from './pages/Changelog'
import Community from './pages/Community'
import About from './pages/About'

/* Docs corpus (220 documents) loads only on the docs route. */
const Docs = lazy(() => import('./pages/Docs'))

const LANGS: [Lang, string][] = [['zh-CN', '中文'], ['EN', 'English'], ['JA', '日本語']]

export default function App() {
  const { lang, t } = useI18n()
  const [open, setOpen] = useState(false)
  const loc = useLocation()
  const mainRef = useRef<HTMLElement>(null)
  const burgerRef = useRef<HTMLButtonElement>(null)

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
    '/changelog': t.meta.changelog, '/docs': t.meta.docs,
    '/community': t.meta.community, '/about': t.meta.about,
  }

  /* Route change: close drawer, back to top, set title. */
  useEffect(() => {
    setOpen(false)
    window.scrollTo(0, 0)
    document.title = TITLES[loc.pathname]
      ?? (loc.pathname.startsWith('/docs/') ? t.meta.docs : t.meta.notfound)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [loc.pathname])

  /* Drawer: Esc closes, body scroll locked while open, focus returns
     to the burger on close. */
  useEffect(() => {
    if (!open) return
    const onKey = (e: KeyboardEvent) => { if (e.key === 'Escape') setOpen(false) }
    document.addEventListener('keydown', onKey)
    const prev = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', onKey)
      document.body.style.overflow = prev
      burgerRef.current?.focus()
    }
  }, [open ])

  const langs = (
    <span className="langs" role="group" aria-label={t.footer.langLabel}>
      {LANGS.map(([l, label]) => (
        <a key={l} href={langUrl(l)} aria-current={l === lang ? 'true' : undefined}
          className={l === lang ? 'active' : ''}>{label}</a>
      ))}
    </span>
  )

  return (
    <>
      {/* Button, not href="#main": a hash anchor would be read as a route. */}
      <button type="button" className="skip"
        onClick={() => { mainRef.current?.focus(); mainRef.current?.scrollIntoView() }}>
        {t.nav.skip}
      </button>
      <div className="banner" role="status">{t.banner}</div>

      <header className="header">
        <div className="wrap header-in">
          <Logo />
          <nav className="nav" aria-label="Main">
            {NAV.map(([p, l]) => (
              <NavLink key={p} to={p} end={p === '/'}
                className={({ isActive }) => isActive ? 'active' : ''}>{l}</NavLink>
            ))}
          </nav>
          <div className="header-side">
            {langs}
            <a className="btn small primary nav-dl" href={downloadUrl(LATEST.version)}>
              {t.ui.downloadApk}
            </a>
            <button type="button" ref={burgerRef} className="burger"
              aria-expanded={open} aria-controls="drawer" aria-label={t.nav.menu}
              onClick={() => setOpen(true)}>
              <i aria-hidden="true" /><i aria-hidden="true" />
            </button>
          </div>
        </div>
      </header>

      {open && (
        <>
          <div className="scrim" onClick={() => setOpen(false)} aria-hidden="true" />
          <div className="drawer" id="drawer" role="dialog" aria-modal="true" aria-label={t.nav.menu}>
            <div className="drawer-head">
              <Logo />
              <button type="button" className="drawer-close" aria-label="×"
                onClick={() => setOpen(false)}>×</button>
            </div>
            {NAV.map(([p, l]) => (
              <NavLink key={p} to={p} end={p === '/'} className={({ isActive }) =>
                `navlink${isActive ? ' active' : ''}`}>{l}</NavLink>
            ))}
            <a className="btn primary" href={downloadUrl(LATEST.version)}>
              {t.ui.downloadApk} {LATEST.version}
            </a>
            {langs}
          </div>
        </>
      )}

      <main id="main" ref={mainRef} tabIndex={-1}>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/product" element={<Product />} />
          <Route path="/download" element={<Download />} />
          <Route path="/changelog" element={<Changelog />} />
          <Route path="/docs" element={<Suspense fallback={<p className="wrap loading">…</p>}><Docs /></Suspense>} />
          <Route path="/docs/*" element={<Suspense fallback={<p className="wrap loading">…</p>}><Docs /></Suspense>} />
          <Route path="/community" element={<Community />} />
          <Route path="/about" element={<About />} />
          <Route path="*" element={(
            <section className="wrap notfound">
              <h1>{t.notFound.title}</h1>
              <p className="lead">{t.notFound.desc}</p>
              <div className="cta"><Link className="btn primary" to="/">{t.ui.backHome}</Link></div>
            </section>
          )} />
        </Routes>
      </main>

      <footer className="footer">
        <div className="wrap">
          <div className="footer-grid">
            <div>
              <Logo />
              <p>{t.footer.tagline}<br />{t.footer.tagline2}</p>
            </div>
            <div>
              <h4>{t.footer.project}</h4>
              <nav aria-label={t.footer.project}>
                <a href={LINKS.repo} target="_blank" rel="noopener noreferrer">{t.footer.github}</a>
                <a href={LINKS.releases} target="_blank" rel="noopener noreferrer">{t.footer.releases}</a>
                <a href={LINKS.issues} target="_blank" rel="noopener noreferrer">{t.footer.issues}</a>
                <a href={LINKS.discussions} target="_blank" rel="noopener noreferrer">{t.footer.discussions}</a>
                <a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">{t.footer.upstreamGithub}</a>
              </nav>
            </div>
            <div>
              <h4>{t.footer.community}</h4>
              <nav aria-label={t.footer.community}>
                <a href={LINKS.discord} target="_blank" rel="noopener noreferrer">{t.footer.discord}</a>
                <a href={LINKS.x} target="_blank" rel="noopener noreferrer">{t.footer.x}</a>
                <a href={LINKS.email}>{t.footer.email}</a>
                <a href={LINKS.afdian} target="_blank" rel="noopener noreferrer">{t.footer.sponsor}</a>
              </nav>
            </div>
            <div>
              <h4>{t.footer.resources}</h4>
              <nav aria-label={t.footer.resources}>
                <Link to="/docs">{t.footer.docs}</Link>
                <Link to="/changelog">{t.footer.changelog}</Link>
                <a href={LINKS.license} target="_blank" rel="noopener noreferrer">{t.footer.license}</a>
                <a href={LINKS.notices} target="_blank" rel="noopener noreferrer">{t.footer.notices}</a>
                <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">{t.footer.upstreamSite}</a>
                {LINKS.mirrorSite && (
                  <a href={LINKS.mirrorSite} target="_blank" rel="noopener noreferrer">{t.footer.mirror}</a>
                )}
              </nav>
            </div>
          </div>
          <div className="footer-bottom">
            <span>{t.footer.bottom1}</span>
            <span>{t.footer.bottom2}</span>
          </div>
          <div className="footer-langs">
            <span>{t.footer.langLabel}</span>
            {langs}
          </div>
        </div>
      </footer>
    </>
  )
}
