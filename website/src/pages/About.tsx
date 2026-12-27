import { LINKS } from '../config/links'
import { LATEST } from '../config/releases'
import { Head, Disclaimer } from '../components/ui'
import { useI18n } from '../i18n'

export default function About() {
  const { t, lang } = useI18n()
  const a = t.about
  const dot = lang === 'EN' ? '.' : '。'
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
      <section className="wrap sec" aria-labelledby="about-ideal">
        <div className="sec-head">
          <p className="eyebrow">{a.ideal.t}</p>
          <h2 id="about-ideal">{a.ideal.d}</h2>
          <p className="lead">{a.ideal.d2}</p>
        </div>
      </section>
      <section className="wrap page-body">
        <div className="chapter-list">
          {rows.map(([title, body], i) => (
            <article className="chapter-row" key={title}>
                <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
                <h3>{title}</h3>
                <p>{body}</p>
              </article>
          ))}
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
