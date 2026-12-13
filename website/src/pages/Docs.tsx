import { LINKS } from '../config/links'
import { Ext, Head, Reveal } from '../components/ui'

const GROUPS: { t: string; d: string; links: [string, string][] }[] = [
  { t: '安装与首次启动', d: '从下载 APK 到进入游戏。', links: [['安装指南', LINKS.installGuide], ['首次启动', `${LINKS.docs.replace('README.md', 'first-launch.md')}`]] },
  { t: '下载与版本', d: '备份、导入与版本选择。', links: [['下载说明', `${LINKS.docs.replace('README.md', 'downloads.md')}`], ['选择 APK', `${LINKS.docs.replace('README.md', 'choose-apk.md')}`]] },
  { t: 'AI 功能', d: '模型配置与工具说明。', links: [['AI 工具', LINKS.aiTools], ['AI 设置', `${LINKS.docs.replace('README.md', 'ai-setup.md')}`]] },
  { t: '联机', d: '陶瓦、PCL、红石与樱花。', links: [['联机说明', LINKS.multiplayer], ['frp 内网穿透', `${LINKS.docs.replace('README.md', 'frp.md')}`]] },
  { t: '故障排查', d: '崩溃、日志与常见问题。', links: [['崩溃分析', LINKS.crash], ['常见问题', LINKS.faq]] },
  { t: '数据与隐私', d: '文件位置与数据管理。', links: [['数据位置', LINKS.dataLocations], ['备份', `${LINKS.docs.replace('README.md', 'backup.md')}`]] },
]

export default function Docs() {
  return (
    <>
      <Head k="文档" t="使用指南" d="中文用户文档与英文文档各 78 篇，覆盖安装、联机、故障排查与 AI 功能。" />
      <section className="wrap page-body">
        <div className="grid">
          {GROUPS.map((g, i) => (
            <Reveal key={g.t} delay={i * 40}>
              <article className="card">
                <h3>{g.t}</h3>
                <p>{g.d}</p>
                <div style={{ marginTop: 16, display: 'grid', gap: 8 }}>
                  {g.links.map(([label, href]) => (
                    <a key={label} href={href} target="_blank" rel="noopener noreferrer">{label} ↗</a>
                  ))}
                </div>
              </article>
            </Reveal>
          ))}
        </div>
        <div className="cta">
          <a className="btn primary" href={LINKS.docs} target="_blank" rel="noopener noreferrer">中文文档索引</a>
          <Ext href={LINKS.docsEn}>English docs</Ext>
          <Ext href={LINKS.repo} cls="btn">仓库 README</Ext>
        </div>
      </section>
    </>
  )
}
