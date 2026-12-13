import { useEffect, useState } from 'react'
import { NavLink, Route, Routes, Link, useLocation } from 'react-router-dom'
import { LINKS } from './config/links'
import Home from './pages/Home'
import { Product, Download, Changelog, Docs, Community, About } from './pages/Pages'
const NAV: [string, string][] = [['/product','产品'],['/download','下载'],['/changelog','更新日志'],['/docs','文档'],['/community','社区'],['/about','关于']]
export default function App() {
  const [scrolled, setS] = useState(false), [open, setO] = useState(false), loc = useLocation()
  useEffect(() => { const f = () => setS(scrollY > 12); f(); addEventListener('scroll', f, { passive: true }); return () => removeEventListener('scroll', f) }, [])
  useEffect(() => { setO(false); scrollTo(0, 0) }, [loc.pathname])
  return <>
    <a className="skip" href="#main">跳到内容</a>
    <nav className={`nav glass ${scrolled ? 'scrolled' : ''}`} aria-label="主导航">
      <Link to="/" className="brand">ZyNova</Link>
      <button className="burger" aria-expanded={open} aria-label="菜单" onClick={() => setO(!open)}><i/><i/></button>
      <div className={`links ${open ? 'open' : ''}`}>{NAV.map(([p, l]) => <NavLink key={p} to={p}>{l}</NavLink>)}</div>
    </nav>
    <main id="main"><Routes>
      <Route path="/" element={<Home/>}/><Route path="/product" element={<Product/>}/><Route path="/download" element={<Download/>}/>
      <Route path="/changelog" element={<Changelog/>}/><Route path="/docs" element={<Docs/>}/><Route path="/community" element={<Community/>}/><Route path="/about" element={<About/>}/>
      <Route path="*" element={<section className="wrap phead"><h1>404</h1><Link className="btn" to="/">回到首页</Link></section>}/>
    </Routes></main>
    <footer className="foot"><div className="wrap"><b>ZyNova</b><span>Context First. Less Steps. · 留住原点，探索未来。</span>
      <span><a href={LINKS.repo}>GitHub</a> · <a href={LINKS.discord}>Discord</a> · <a href={LINKS.x}>X</a> · <a href={LINKS.email}>邮箱</a></span>
      <small>基于 ZalithLauncher2（GPL-3.0）开发的非官方项目。</small></div></footer>
  </>
}
