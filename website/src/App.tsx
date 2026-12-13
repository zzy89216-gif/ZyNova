import { useEffect, useState } from 'react'
import { NavLink, Route, Routes, Link, useLocation } from 'react-router-dom'
import { LINKS } from './config/links'
import Home from './pages/Home'
import Product from './pages/Product'
import Download from './pages/Download'
import Changelog from './pages/Changelog'
import Docs from './pages/Docs'
import Community from './pages/Community'
import About from './pages/About'

const NAV: [string, string][] = [
  ['/product', '产品'],
  ['/download', '下载'],
  ['/changelog', '更新日志'],
  ['/docs', '文档'],
  ['/community', '社区'],
  ['/about', '关于'],
]
const TITLES: Record<string, string> = {
  '/': 'ZyNova — Minecraft: Java Edition Android 启动器',
  '/product': '产品 · ZyNova',
  '/download': '下载 · ZyNova',
  '/changelog': '更新日志 · ZyNova',
  '/docs': '文档 · ZyNova',
  '/community': '社区 · ZyNova',
  '/about': '关于 · ZyNova',
}

export default function App() {
  const [scrolled, setScrolled] = useState(false)
  const [open, setOpen] = useState(false)
  const loc = useLocation()

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 12)
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  useEffect(() => {
    setOpen(false)
    window.scrollTo(0, 0)
    document.title = TITLES[loc.pathname] ?? 'ZyNova'
  }, [loc.pathname])

  return (
    <>
      <a className="skip" href="#main">跳到内容</a>
      <nav className={`nav${scrolled ? ' scrolled' : ''}${open ? ' open' : ''}`} aria-label="主导航">
        <Link to="/" className="brand" aria-label="ZyNova 首页"><span className="dot" aria-hidden="true" />ZyNova</Link>
        <div className="nav-links">
          {NAV.map(([p, l]) => <NavLink key={p} to={p} className={({ isActive }) => isActive ? 'active' : ''}>{l}</NavLink>)}
        </div>
        <div className="nav-side">
          <a className="btn small" href={LINKS.repo} target="_blank" rel="noopener noreferrer">GitHub ↗</a>
          <button className="burger" aria-expanded={open} aria-controls="mobile-menu" aria-label="菜单" onClick={() => setOpen(v => !v)}>
            <i aria-hidden="true" /><i aria-hidden="true" />
          </button>
        </div>
        {open && (
          <div className="mobile-menu" id="mobile-menu">
            {NAV.map(([p, l]) => <NavLink key={p} to={p} className={({ isActive }) => isActive ? 'active' : ''}>{l}</NavLink>)}
            <a className="btn primary" href={LINKS.repo} target="_blank" rel="noopener noreferrer">GitHub ↗</a>
          </div>
        )}
      </nav>

      <main id="main" className="page-fade">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/product" element={<Product />} />
          <Route path="/download" element={<Download />} />
          <Route path="/changelog" element={<Changelog />} />
          <Route path="/docs" element={<Docs />} />
          <Route path="/community" element={<Community />} />
          <Route path="/about" element={<About />} />
          <Route path="*" element={<section className="wrap page-head"><h1>404</h1><p className="lead">这个页面不存在。</p><div className="cta"><Link className="btn primary" to="/">回到首页</Link></div></section>} />
        </Routes>
      </main>

      <footer className="foot">
        <div className="wrap">
          <div className="foot-top">
            <div>
              <Link to="/" className="brand"><span className="dot" aria-hidden="true" />ZyNova</Link>
              <p>Context First. Less Steps.<br />留住原点，探索未来。</p>
            </div>
            <div>
              <h4>项目</h4>
              <nav className="foot-links" aria-label="项目链接">
                <a href={LINKS.repo} target="_blank" rel="noopener noreferrer">GitHub</a>
                <a href={LINKS.releases} target="_blank" rel="noopener noreferrer">Releases</a>
                <a href={LINKS.issues} target="_blank" rel="noopener noreferrer">Issues</a>
                <a href={LINKS.discussions} target="_blank" rel="noopener noreferrer">Discussions</a>
                <a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">上游 GitHub</a>
              </nav>
            </div>
            <div>
              <h4>社区</h4>
              <nav className="foot-links" aria-label="社区链接">
                <a href={LINKS.discord} target="_blank" rel="noopener noreferrer">Discord</a>
                <a href={LINKS.x} target="_blank" rel="noopener noreferrer">X</a>
                <a href={LINKS.email}>邮箱</a>
                <a href="https://afdian.com/a/hizzy" target="_blank" rel="noopener noreferrer">赞助</a>
              </nav>
            </div>
            <div>
              <h4>资源</h4>
              <nav className="foot-links" aria-label="资源链接">
                <a href={LINKS.docs} target="_blank" rel="noopener noreferrer">用户文档</a>
                <a href={LINKS.changelog} target="_blank" rel="noopener noreferrer">CHANGELOG</a>
                <a href={LINKS.license} target="_blank" rel="noopener noreferrer">许可证</a>
                <a href={LINKS.notices} target="_blank" rel="noopener noreferrer">第三方声明</a>
                <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">上游官网</a>
                {LINKS.mirrorSite && <a href={LINKS.mirrorSite} target="_blank" rel="noopener noreferrer">镜像站</a>}
              </nav>
            </div>
          </div>
          <div className="foot-bottom">
            <span>© ZyNova · GPL-3.0 · 非官方项目</span>
            <span>基于 ZalithLauncher2 开发 · 与上游无隶属关系</span>
          </div>
        </div>
      </footer>
    </>
  )
}
