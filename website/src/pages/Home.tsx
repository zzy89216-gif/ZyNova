import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Disclaimer } from '../components/ui'
const F: [string, string][] = [
  ['AI Agent · 53 个工具', '默认 DeepSeek：装游戏 / 整合包 / 模组、改设置、读日志、启动游戏、控制音乐。'],
  ['一键安装', '资源与整合包一步装完，自动解析并下载必需前置。'],
  ['内置渲染器', '自动 / MobileGlues / Ironized Zink / GL4ES / LTW；LTW 为实验性，仅 arm64。'],
  ['内容与联机', '收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机（PCL 与红石为实验性）。'],
  ['数据与网络', '游戏数据在公共目录、日志在 /ZyNova/logs；国内网络按需走镜像，缺文件自动回退官方。'],
  ['资源与崩溃分析', 'Modrinth / CurseForge 搜索与安装；内置崩溃分析器与日志查看。'],
]
export default function Home() {
  return <>
    <section className="hero wrap">
      <div className="reveal">
        <p className="eyebrow">Android · Minecraft: Java Edition</p>
        <h1>探索 Minecraft Java<br/>的另一种可能</h1>
        <p className="lead">让复杂的游戏管理变得简单，让启动体验回归直觉。<br/><em>Context First. Less Steps.</em></p>
        <div className="cta">
          <a className="btn primary" href={downloadUrl(LATEST.version)}>下载 {LATEST.version} APK</a>
          <Link className="btn" to="/download">其他版本</Link>
          <Ext href={LINKS.repo} cls="btn">GitHub</Ext>
        </div>
        <p className="note">Android 8.0+ · 通用 APK · 需要自备 Minecraft: Java Edition</p>
      </div>
      <figure className="shots reveal d2">
        <img src="shots/home.jpg" alt="ZyNova 主界面截图：最近游玩、Minecraft 新闻与启动游戏按钮"/>
        <figcaption>真实截图 · 主界面</figcaption>
      </figure>
    </section>
    <section className="wrap"><h2 className="sec">界面预览</h2>
      <div className="shots-grid">
        <figure><img src="shots/home.jpg" alt="主界面"/><figcaption>主界面</figcaption></figure>
        <figure><img src="shots/ai.jpg" alt="AI 助手"/><figcaption>AI 助手</figcaption></figure>
      </div></section>
    <section className="wrap split"><h2>留住原点，<br/>探索未来。</h2>
      <p className="lead">ZyNova 源于对启动器界面与使用体验的探索，逐步发展为拥有独立名称、应用身份、仓库与发布流程的项目。它不是简单换名，而是在开源基础上持续重构与开发。</p></section>
    <section className="wrap"><h2 className="sec">已确认的能力</h2>
      <div className="grid">{F.map(([t, d], i) => <article key={t} className={`card glass ${i % 5 === 0 ? 'wide' : ''}`}><h3>{t}</h3><p>{d}</p></article>)}</div>
      <p className="note">以上内容与仓库 README 一致，更多细节见 <a href={LINKS.docs}>用户文档</a>。</p></section>
    <section className="wrap split"><h2>最新版本<br/>{LATEST.version}</h2><div><p className="lead">{LATEST.notes[0]}</p><div className="cta"><a className="btn primary" href={downloadUrl(LATEST.version)}>直接下载 APK</a><Link className="btn" to="/changelog">更新日志</Link></div></div></section>
    <section className="wrap"><div className="glass cta-panel"><h2>加入社区</h2><p className="lead">反馈问题、提出想法，或只是看看项目进展。</p>
      <div className="cta"><Ext href={LINKS.discord}>Discord</Ext><Ext href={LINKS.x}>X</Ext><Ext href={LINKS.issues}>提交 Issue</Ext></div></div><Disclaimer/></section>
  </>
}
