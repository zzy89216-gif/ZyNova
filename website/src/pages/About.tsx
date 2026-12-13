import { LINKS } from '../config/links'
import { LATEST } from '../config/releases'
import { Head, Reveal, Disclaimer } from '../components/ui'

export default function About() {
  return (
    <>
      <Head k="关于" t="项目定位" d="基于 ZalithLauncher2 开源代码深度修改、独立维护、独立发布的 Minecraft: Java Edition Android 启动器。" />
      <section className="wrap page-body">
        <div className="grid">
          <Reveal><article className="card"><h3>理念</h3><p>Context First. Less Steps.<br />留住原点，探索未来。</p></article></Reveal>
          <Reveal delay={40}><article className="card"><h3>版本</h3><p>当前正式版 {LATEST.version}（{LATEST.date}），Android 8.0+，通用 APK。</p></article></Reveal>
          <Reveal delay={80}><article className="card"><h3>技术基础</h3><p>Kotlin、Java、C、NDK、Gradle；CI 使用 GitHub Actions。</p></article></Reveal>
          <Reveal delay={120}><article className="card"><h3>维护与发布</h3><p>维护者：zzy89216-gif。仓库与发布均在 GitHub：<a href={LINKS.repo} target="_blank" rel="noopener noreferrer">ZyNova</a>。</p></article></Reveal>
          <Reveal delay={160}><article className="card"><h3>许可证</h3><p>GPL-3.0；第三方组件与许可证见 <a href={LINKS.notices} target="_blank" rel="noopener noreferrer">THIRD_PARTY_NOTICES.md</a>。</p></article></Reveal>
          <Reveal delay={200}><article className="card"><h3>非官方</h3><p>与 ZalithLauncher2 官方不存在合作、授权或隶属关系。上游官网：<a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">zalithlauncher.cn</a> · <a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">上游 GitHub</a>。</p></article></Reveal>
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
