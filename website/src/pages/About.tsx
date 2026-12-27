import type { ReactNode } from 'react'
import { LINKS } from '../config/links'
import { LATEST } from '../config/releases'
import { Link } from 'react-router-dom'
import { Disclaimer, PageHead } from '../components/ui'
import { useI18n } from '../i18n'

export default function About() {
  const { t, lang } = useI18n()
  const a = t.about
  const dot = lang === 'EN' ? '.' : '。'
  const rows: [string, ReactNode][] = [
    [a.version.t, a.version.d.replace('{v}', LATEST.version).replace('{d}', LATEST.date)],
    [a.tech.t, a.tech.d],
    [a.maintain.t, <>{a.maintain.d}{' '}
      <a href={LINKS.repo} target="_blank" rel="noopener noreferrer">{a.maintain.link}</a>{dot}</>],
    [a.license.t, <>{a.license.d}{' '}
      <Link to="/docs/meta/THIRD_PARTY_NOTICES">{a.license.link}</Link>{dot}</>],
    [a.unofficial.t, <>{a.unofficial.d}{' '}
      <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">zalithlauncher.cn</a>
      {a.unofficial.mid}
      <a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">{a.unofficial.upstream}</a>
      {dot}</>],
  ]

  return (
    <>
      <PageHead eyebrow={t.head.about.k} title={t.head.about.t} lead={t.head.about.d} />
      <section className="wrap sec" aria-labelledby="about-ideal">
        <p className="eyebrow">{a.ideal.t}</p>
        <h2 id="about-ideal">{a.ideal.d}</h2>
        <p className="lead">{a.ideal.d2}</p>
      </section>
      <section className="wrap sec">
        <div className="rows">
          {rows.map(([title, body], i) => (
            <article className="row" key={title}>
              <span className="num">{String(i + 1).padStart(2, '0')}</span>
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
