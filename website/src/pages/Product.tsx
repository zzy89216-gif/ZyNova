import { LINKS } from '../config/links'
import { Ext, Head, Chip, Reveal } from '../components/ui'

const CAPS: [string, string][] = [
  ['AI Agent', '默认 DeepSeek，53 个工具：安装游戏 / 整合包 / 模组、修改设置、查看日志、启动游戏与控制音乐。'],
  ['一键安装', '资源与整合包一步装完，自动解析并下载必需前置。'],
  ['内置渲染器', '自动 / MobileGlues / Ironized Zink / GL4ES / LTW，按设备能力与启动记录自动选择。'],
  ['内容与联机', '收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机。'],
  ['数据与网络', '游戏数据在公共目录、日志在 /ZyNova/logs；国内网络按需走镜像，缺文件自动回退官方。'],
  ['资源与下载', 'Modrinth / CurseForge 搜索、依赖解析、下载校验与安装；支持导入整合包、资源包、光影与世界。'],
  ['崩溃分析', '内置崩溃分析器与日志查看，帮助定位模组、Java、渲染器与内存问题。'],
  ['平台与合规', 'Android 8.0+（minSdk 26），GPL-3.0；非官方项目，与上游无隶属关系。'],
]

export default function Product() {
  return (
    <>
      <Head k="产品" t="ZyNova Launcher" d="面向 Android 的 Minecraft: Java Edition 启动器，基于 ZalithLauncher2 深度修改并独立维护。" />
      <section className="wrap page-body">
        <div className="grid">
          {CAPS.map(([t, d], i) => (
            <Reveal key={t} delay={i * 30}>
              <article className="card"><h3>{t}</h3><p>{d}</p></article>
            </Reveal>
          ))}
        </div>
        <p className="note">以上内容与仓库 README 一致；更完整的说明见 <a href={LINKS.docs} target="_blank" rel="noopener noreferrer">用户文档</a>。</p>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal>
            <p className="eyebrow">渲染器</p>
            <h2 style={{ marginTop: 18 }}>自动选择，<br />也可以手动指定</h2>
            <p className="lead" style={{ marginTop: 18 }}>「自动」会先看设备能跑什么、当前实例的 Minecraft 版本适合哪个渲染器，再按历史启动结果挑选；手动选择的渲染器会一直使用，只有跑不了这个版本时才临时换。</p>
            <div className="chips"><Chip>自动</Chip><Chip>MobileGlues</Chip><Chip>Ironized Zink</Chip><Chip>GL4ES</Chip><Chip tone="warn">LTW 实验性 · arm64</Chip></div>
            <p className="note">某个渲染器花屏或启动失败时，可以在设置 → 渲染设置里切换。</p>
          </Reveal>
          <Reveal delay={90}><div className="media"><img loading="lazy" src="shots/renderer.jpg" alt="渲染设置页面" /></div></Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal><div className="media"><img loading="lazy" src="shots/ai-install.jpg" alt="AI 助手执行安装任务" /></div></Reveal>
          <Reveal delay={90}>
            <p className="eyebrow">AI Agent</p>
            <h2 style={{ marginTop: 18 }}>把操作交给一句话</h2>
            <ul className="lead" style={{ marginTop: 18, display: 'grid', gap: 10 }}>
              <li>默认接入 DeepSeek，也可以配置其他兼容模型。</li>
              <li>53 个工具：安装、实例管理、设置、日志、启动、音乐、联机等。</li>
              <li>写操作有范围限制；删除文件先进回收站。</li>
              <li>AI 对话与审计日志落盘前脱敏，云备份不包含账号库。</li>
            </ul>
            <div className="cta"><Ext href={LINKS.aiTools}>AI 工具文档</Ext></div>
          </Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal>
            <p className="eyebrow">联机</p>
            <h2 style={{ marginTop: 18 }}>四种联机方式，<br />按网络情况选择</h2>
            <p className="lead" style={{ marginTop: 18 }}>陶瓦、PCL、红石与樱花内网穿透都在同一个联机页里，各自有独立的使用步骤；PCL 与红石仍是实验性功能，协议与互通性可能随网络情况变化。</p>
            <div className="chips"><Chip>陶瓦</Chip><Chip tone="warn">PCL 实验性</Chip><Chip tone="warn">红石实验性</Chip><Chip>樱花</Chip></div>
            <div className="cta"><Ext href={LINKS.multiplayer}>联机文档</Ext></div>
          </Reveal>
          <Reveal delay={90}><div className="media"><img loading="lazy" src="shots/multiplayer.jpg" alt="多人联机页面" /></div></Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal><div className="media"><img loading="lazy" src="shots/download.jpg" alt="下载与管理游戏版本" /></div></Reveal>
          <Reveal delay={90}>
            <p className="eyebrow">下载与内容</p>
            <h2 style={{ marginTop: 18 }}>安装、更新、管理，<br />都在一个入口</h2>
            <p className="lead" style={{ marginTop: 18 }}>原版、Fabric、Forge、NeoForge、Quilt、OptiFine 与整合包都能安装；依赖自动解析，进度集中在任务菜单里，也可以随时取消。</p>
            <div className="chips"><Chip>Modrinth</Chip><Chip>CurseForge</Chip><Chip>整合包</Chip><Chip>资源包 / 光影</Chip></div>
            <div className="cta"><Ext href={LINKS.faq}>常见问题</Ext></div>
          </Reveal>
        </div>
      </section>
    </>
  )
}
