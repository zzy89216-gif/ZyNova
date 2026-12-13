import { Link } from 'react-router-dom'
import { LINKS, downloadUrl } from '../config/links'
import { LATEST } from '../config/releases'
import { Ext, Chip, Reveal } from '../components/ui'

const FEATURES: { t: string; d: string; chips?: string[] }[] = [
  { t: 'AI Agent', d: '默认接入 DeepSeek，内置 53 个工具：安装游戏 / 整合包 / 模组、修改设置、查看日志、启动游戏与控制音乐。', chips: ['53 个工具', 'DeepSeek'] },
  { t: '一键安装', d: '资源与整合包一步装完，自动解析并下载必需前置，少一步选择，多一步直达。' },
  { t: '内置渲染器', d: '自动 / MobileGlues / Ironized Zink / GL4ES / LTW，按设备能力与历史启动结果自动挑选合适方案。', chips: ['自动选择', 'LTW 实验性'] },
  { t: '内容与联机', d: '收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机。', chips: ['陶瓦', 'PCL', '红石', '樱花'] },
  { t: '数据与网络', d: '游戏数据保存在公共目录，日志在 /ZyNova/logs；国内网络按需走镜像，缺文件自动回退官方。' },
  { t: '资源与崩溃分析', d: 'Modrinth / CurseForge 搜索与安装；内置崩溃分析器与日志查看，帮助定位模组、Java、渲染器与内存问题。' },
]

const SHOTS: { src: string; cap: string }[] = [
  { src: 'shots/download.jpg', cap: '下载与管理游戏版本' },
  { src: 'shots/multiplayer.jpg', cap: '多人联机：陶瓦 / PCL / 红石 / 樱花' },
  { src: 'shots/renderer.jpg', cap: '渲染设置' },
  { src: 'shots/music.jpg', cap: '内置音乐播放器' },
]

export default function Home() {
  const latest = LATEST
  return (
    <>
      <section className="hero wrap">
        <div className="hero-copy">
          <p className="eyebrow">Android · Minecraft: Java Edition</p>
          <h1><span className="grad">探索 Minecraft Java<br />的另一种可能</span></h1>
          <p className="lead">让复杂的游戏管理变得简单，让启动体验回归直觉。<br /><em>Context First. Less Steps.</em></p>
          <div className="cta">
            <a className="btn primary" href={downloadUrl(latest.version)}>下载 {latest.version} APK</a>
            <Link className="btn" to="/download">全部版本</Link>
            <a className="btn ghost" href={LINKS.repo} target="_blank" rel="noopener noreferrer">GitHub ↗</a>
          </div>
          <p className="meta">Android 8.0+ · 通用 APK · GPL-3.0 · 非官方项目</p>
        </div>
        <div className="hero-visual">
          <div className="hero-glow" aria-hidden="true" />
          <div className="hero-main frame"><img src="shots/home.jpg" alt="ZyNova 主界面截图：最近游玩、Minecraft 新闻与启动游戏按钮" /></div>
          <div className="hero-float frame"><img src="shots/ai-install.jpg" alt="AI 助手正在安装 Fabric 与 Fabric API" /></div>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split start">
          <Reveal><p className="eyebrow">关于 ZyNova</p><h2 style={{ marginTop: 18 }}>留住原点，<br />探索未来。</h2></Reveal>
          <Reveal delay={90}>
            <p className="lead">ZyNova 源于对启动器界面与使用体验的探索，逐步发展为拥有独立名称、应用身份、仓库与发布流程的项目。它不是简单换名，而是在开源基础上持续重构与开发。</p>
            <div className="chips">
              <Chip>基于 ZalithLauncher2</Chip><Chip>独立维护</Chip><Chip tone="ok">GPL-3.0</Chip><Chip tone="warn">非官方</Chip>
            </div>
          </Reveal>
        </div>
      </section>

      <div className="wrap"><div className="divider" /></div>

      <section className="wrap sec">
        <Reveal><div className="sec-head center"><p className="eyebrow" style={{ justifyContent: 'center' }}>核心能力</p><h2>为手机上的 Minecraft 做减法</h2><p className="lead">能自动判断的就不让用户选，能一步完成的就不拆成两步。</p></div></Reveal>
        <div className="rows">
          {FEATURES.map((f, i) => (
            <Reveal key={f.t} delay={i * 40}>
              <div className="row">
                <span className="num">{String(i + 1).padStart(2, '0')}</span>
                <div>
                  <h3>{f.t}</h3>
                  {f.chips && <div className="chips">{f.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>}
                </div>
                <p>{f.d}</p>
              </div>
            </Reveal>
          ))}
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal><div className="media"><img loading="lazy" src="shots/ai-install.jpg" alt="AI 助手正在执行安装任务" /></div></Reveal>
          <Reveal delay={90}>
            <p className="eyebrow">AI Agent</p>
            <h2 style={{ marginTop: 18 }}>说一句话，<br />把活干完。</h2>
            <p className="lead" style={{ marginTop: 18 }}>默认 DeepSeek，53 个工具覆盖安装、设置、日志、启动与音乐。它不只是出主意，而是真的动手做。</p>
            <div className="chips"><Chip>53 个工具</Chip><Chip>DeepSeek</Chip><Chip>自然语言执行</Chip><Chip>审计日志脱敏</Chip></div>
            <p className="note">AI 写操作有范围限制并记录审计日志；删除文件会先进入回收站，删错可恢复。</p>
          </Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal>
            <p className="eyebrow">渲染器</p>
            <h2 style={{ marginTop: 18 }}>让不同设备<br />都有合适的渲染方案</h2>
            <p className="lead" style={{ marginTop: 18 }}>自动模式会结合设备 GLES / Vulkan 能力与历史启动结果，挑选能跑起来的渲染器；手动选择的渲染器会一直使用，只有跑不了当前版本时才临时切换。</p>
            <div className="chips"><Chip>自动</Chip><Chip>MobileGlues</Chip><Chip>Ironized Zink</Chip><Chip>GL4ES</Chip><Chip tone="warn">LTW 实验性</Chip></div>
            <p className="note">LTW 仍处早期开发阶段，崩溃与画面异常都可能出现，目前仅支持 arm64。</p>
          </Reveal>
          <Reveal delay={90}><div className="media"><img loading="lazy" src="shots/renderer-list.jpg" alt="渲染器选择界面：自动 / MobileGlues / Ironized Zink / GL4ES / LTW" /></div></Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <Reveal><div className="sec-head"><p className="eyebrow">界面预览</p><h2>毛玻璃界面，为手机而生</h2><p className="lead">重新设计的布局与交互，半透明与模糊效果贯穿界面，同时照顾触控与性能。</p></div></Reveal>
        <div className="gallery">
          {SHOTS.map((s, i) => (
            <Reveal key={s.src} delay={i * 50}>
              <figure className="shot">
                <div className="media"><img loading="lazy" src={s.src} alt={s.cap} /></div>
                <figcaption className="cap">{s.cap}</figcaption>
              </figure>
            </Reveal>
          ))}
        </div>
      </section>

      <section className="wrap sec">
        <Reveal>
          <div className="panel band">
            <div>
              <p className="eyebrow">最新版本</p>
              <div className="ver" style={{ marginTop: 16 }}>{latest.version}</div>
              <p className="desc">{latest.notes[0]}</p>
              <div className="cta"><a className="btn primary" href={downloadUrl(latest.version)}>下载 APK</a><Link className="btn" to="/changelog">更新日志</Link></div>
            </div>
            <div>
              <p className="lead">发布于 {latest.date} · Android 8.0+ · 通用 APK</p>
              <p className="note">需要自备 Minecraft: Java Edition。请只从 GitHub Releases 下载，其他来源不是 ZyNova。</p>
            </div>
          </div>
        </Reveal>
      </section>

      <section className="wrap sec">
        <Reveal>
          <div className="panel" style={{ textAlign: 'center' }}>
            <p className="eyebrow" style={{ justifyContent: 'center' }}>社区</p>
            <h2 style={{ marginTop: 18 }}>加入我们</h2>
            <p className="lead" style={{ margin: '18px auto 0' }}>反馈问题、提出想法，或只是看看项目进展。</p>
            <div className="cta" style={{ justifyContent: 'center' }}>
              <Ext href={LINKS.discord}>Discord</Ext>
              <Ext href={LINKS.x}>X</Ext>
              <Ext href={LINKS.repo}>GitHub</Ext>
              <Ext href={LINKS.issues}>提交 Issue</Ext>
            </div>
          </div>
        </Reveal>
      </section>
    </>
  )
}
