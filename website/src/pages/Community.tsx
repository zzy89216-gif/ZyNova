import { LINKS } from '../config/links'
import { Ext, Head, Reveal, Disclaimer } from '../components/ui'

const ITEMS: { t: string; d: string; href: string; label: string }[] = [
  { t: 'GitHub 仓库', d: '源码、文档与发布所在。', href: LINKS.repo, label: '打开 GitHub' },
  { t: 'Discord', d: '交流、反馈与项目进展。', href: LINKS.discord, label: '加入 Discord' },
  { t: 'X @ZyNovaProject', d: '项目动态与发布通知。', href: LINKS.x, label: '打开 X' },
  { t: 'Issues', d: '报告问题、提出功能建议。', href: LINKS.issues, label: '提交 Issue' },
  { t: 'Discussions', d: '更开放的讨论区。', href: LINKS.discussions, label: '进入 Discussions' },
  { t: '邮箱', d: LINKS.emailAddress, href: LINKS.email, label: '发送邮件' },
  { t: '赞助', d: '支持项目持续维护。', href: 'https://afdian.com/a/hizzy', label: '前往爱发电' },
]

export default function Community() {
  return (
    <>
      <Head k="社区" t="与我们联系" d="反馈问题、提出想法，或只是看看项目进展。" />
      <section className="wrap page-body">
        <div className="grid">
          {ITEMS.map((it, i) => (
            <Reveal key={it.t} delay={i * 40}>
              <article className="card">
                <h3>{it.t}</h3>
                <p>{it.d}</p>
                <Ext href={it.href}>{it.label}</Ext>
              </article>
            </Reveal>
          ))}
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
