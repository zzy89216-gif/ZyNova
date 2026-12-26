import { downloadUrl, LINKS } from '../config/links'
import { RELEASES, LATEST, FINGERPRINT } from '../config/releases'
import { Ext, Head, CopyBtn, Reveal, Disclaimer, StarMark } from '../components/ui'
import { useI18n } from '../i18n'

export default function Download() {
  const { t, lang } = useI18n()
  const d = t.download
  const pre = RELEASES.filter(r => r.channel === 'pre').slice(0, 1)[0]
  const rows: [string, string, React.ReactNode?][] = [
    [d.pre.title, pre ? d.pre.text.replace('{v}', pre.version).replace('{d}', pre.date) : d.pre.none,
      <Ext key="c" href={pre ? pre.url : LINKS.releases}>{d.pre.cta}</Ext>],
    [d.single.title, d.single.text],
    [d.launch.title, d.launch.text],
  ]
  return (
    <>
      <Head k={t.head.download.k} t={t.head.download.t} d={t.head.download.d} word="DOWNLOAD" />
      <section className="wrap">
        <Reveal>
          <div className="panel">
            <StarMark className="panel-star" />
            <div className="band">
              <div>
                <p className="eyebrow"><span className="eyebrow-line" aria-hidden="true" />{d.latest.eyebrow}</p>
                <div className="ver">{LATEST.version}</div>
                <p className="desc">{t.ui.published} {LATEST.date} · Android 8.0+ · {t.ui.universal}</p>
                <div className="cta">
                  <a className="btn primary land-btn" href={downloadUrl(LATEST.version)}>{t.ui.downloadApk}</a>
                  <Ext href={LINKS.releases}>{d.latest.github}</Ext>
                </div>
              </div>
              <div>
                <p className="lead">{d.latest.lead}</p>
                <p className="note">{d.latest.note}</p>
              </div>
            </div>
          </div>
        </Reveal>
      </section>

      <section className="wrap sec">
        <div className="chapter-list">
          {rows.map(([title, text, cta], i) => (
            <Reveal key={title} delay={i * 50}>
              <article className="chapter-row">
                <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
                <h3>{title}</h3>
                <div><p>{text}</p>{cta && <div className="cta" style={{ marginTop: 18 }}>{cta}</div>}</div>
              </article>
            </Reveal>
          ))}
        </div>
      </section>

      <section className="wrap" style={{ paddingBottom: 'var(--sec-y)' }}>
        <Reveal>
          <div className="sec-head">
            <p className="eyebrow"><span className="eyebrow-line" aria-hidden="true" />SHA-256</p>
            <h2>{d.verify.title}</h2>
          </div>
          <div className="card">
            <p>{d.verify.intro}</p>
            <pre className="code">{`apksigner verify --print-certs ZyNova-${LATEST.version}.apk\nkeytool -printcert -jarfile ZyNova-${LATEST.version}.apk`}</pre>
            <p style={{ marginTop: 22 }}>{d.verify.label}</p>
            <div className="fp"><code>{FINGERPRINT}</code><CopyBtn text={FINGERPRINT} /></div>
            <p className="note">{d.verify.note} <a href={LINKS.releases}>{d.verify.releasesLink}</a>{lang === 'zh-CN' ? '。' : '.'}</p>
          </div>
        </Reveal>
        <Disclaimer />
      </section>
    </>
  )
}
