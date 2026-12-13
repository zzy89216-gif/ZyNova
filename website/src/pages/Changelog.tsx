import { LINKS } from '../config/links'
import { RELEASES } from '../config/releases'
import { Head, Reveal } from '../components/ui'

export default function Changelog() {
  return (
    <>
      <Head k="更新日志" t="版本记录" d="来源：GitHub Releases。完整条目见仓库 CHANGELOG.md。" />
      <section className="wrap page-body">
        <div className="timeline">
          {RELEASES.map((r, i) => (
            <Reveal key={r.version} delay={i < 4 ? i * 40 : 0}>
              <article className={`tl${r.channel === 'stable' ? ' stable' : ''}`}>
                <div className="tl-head">
                  <h3>{r.version}</h3>
                  <span className={`badge ${r.channel}`}>{r.channel === 'stable' ? '正式版' : '预发行'}</span>
                  <span className="date">{r.date}</span>
                </div>
                <ul>{r.notes.map(n => <li key={n}>{n}</li>)}</ul>
                <a className="btn small" href={r.url} target="_blank" rel="noopener noreferrer">GitHub Release ↗</a>
              </article>
            </Reveal>
          ))}
        </div>
        <p className="note"><a href={LINKS.changelog}>完整 CHANGELOG.md</a> · <a href={LINKS.releases}>全部 Releases</a></p>
      </section>
    </>
  )
}
