import { LINKS } from '../config/links'
import { LATEST } from '../config/releases'
import { Head, Reveal, Disclaimer } from '../components/ui'
import { useI18n } from '../i18n'

export default function About() {
  const { t, lang } = useI18n()
  const a = t.about
  const dot = lang === 'zh-CN' ? '。' : '.'
  return (
    <>
      <Head k={t.head.about.k} t={t.head.about.t} d={t.head.about.d} />
      <section className="wrap page-body">
        <div className="grid">
          <Reveal><article className="card"><h3>{a.ideal.t}</h3><p>{a.ideal.d}<br />{a.ideal.d2}</p></article></Reveal>
          <Reveal delay={40}><article className="card"><h3>{a.version.t}</h3><p>{a.version.d.replace('{v}', LATEST.version).replace('{d}', LATEST.date)}</p></article></Reveal>
          <Reveal delay={80}><article className="card"><h3>{a.tech.t}</h3><p>{a.tech.d}</p></article></Reveal>
          <Reveal delay={120}><article className="card"><h3>{a.maintain.t}</h3><p>{a.maintain.d} <a href={LINKS.repo} target="_blank" rel="noopener noreferrer">{a.maintain.link}</a>{dot}</p></article></Reveal>
          <Reveal delay={160}><article className="card"><h3>{a.license.t}</h3><p>{a.license.d} <a href={LINKS.notices} target="_blank" rel="noopener noreferrer">{a.license.link}</a>{dot}</p></article></Reveal>
          <Reveal delay={200}><article className="card"><h3>{a.unofficial.t}</h3><p>{a.unofficial.d} <a href={LINKS.zl2} target="_blank" rel="noopener noreferrer">zalithlauncher.cn</a>{a.unofficial.mid}<a href={LINKS.upstream} target="_blank" rel="noopener noreferrer">{a.unofficial.upstream}</a>{dot}</p></article></Reveal>
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
