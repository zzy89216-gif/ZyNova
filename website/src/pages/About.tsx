import { LINKS } from '../config/links'
import { LATEST } from '../config/releases'
import { Head, Reveal, Disclaimer, StarMark } from '../components/ui'
import { useI18n } from '../i18n'

export default function About() {
  const { t, lang } = useI18n()
  const a = t.about
  const dot = lang === 'zh-CN' ? '。' : '.'
  const rows: [string, React.ReactNode][] = [
    [a.version.t, a.version.d.replace('{v}', LATEST.version).replace('{d}', LATEST.date)],
    [a.tech.t, a.tech.d],
    [a.maintain.t, <>{a.maintain.d} <a href={LINKS.repo} target="_blank" rel="noopener noreferrer">{a.maintain.link}</a>{dot}</>],
    [a.license.t, <>{a.license.d} <a href={LINKS.notices} target="_blank" rel="noopener noreferrer">{a.license.link}</a>{dot}</>],
    [a.unofficial.t, <>{a.unofficial.d} <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">zalithlauncher.cn</a>{a.unofficial.mid}<a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">{a.unofficial.upstream}</a>{dot}</>],
  ]
  return (
    <>
      <Head k={t.head.about.k} t={t.head.about.t} d={t.head.about.d} word="ABOUT" />
      <section className="manifesto">
        <div className="hero-word outline-word" aria-hidden="true">ZYNOVA</div>
        <Reveal>
          <StarMark className="manifesto-star" />
          <h2>{a.ideal.d}</h2>
          <p className="lead">{a.ideal.d2}</p>
        </Reveal>
      </section>
      <section className="wrap page-body">
        <div className="chapter-list">
          {rows.map(([title, body], i) => (
            <Reveal key={title} delay={Math.min(i, 4) * 40}>
              <article className="chapter-row">
                <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
                <h3>{title}</h3>
                <p>{body}</p>
              </article>
            </Reveal>
          ))}
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
