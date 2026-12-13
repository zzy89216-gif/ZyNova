import { downloadUrl, LINKS } from '../config/links'
import { RELEASES, LATEST, FINGERPRINT } from '../config/releases'
import { Ext, Head, CopyBtn, Reveal, Disclaimer } from '../components/ui'
import { useI18n } from '../i18n'

export default function Download() {
  const { t, lang } = useI18n()
  const d = t.download
  const pre = RELEASES.filter(r => r.channel === 'pre').slice(0, 1)[0]
  return (
    <>
      <Head k={t.head.download.k} t={t.head.download.t} d={t.head.download.d} />
      <section className="wrap page-body">
        <Reveal>
          <div className="panel">
            <div className="band">
              <div>
                <p className="eyebrow">{d.latest.eyebrow}</p>
                <div className="ver" style={{ marginTop: 16 }}>{LATEST.version}</div>
                <p className="desc">{t.ui.published} {LATEST.date} · Android 8.0+ · {t.ui.universal}</p>
                <div className="cta">
                  <a className="btn primary" href={downloadUrl(LATEST.version)}>{t.ui.downloadApk}</a>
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

        <div className="grid" style={{ marginTop: 22 }}>
          <Reveal>
            <article className="card">
              <h3>{d.pre.title}</h3>
              {pre ? <p>{d.pre.text.replace('{v}', pre.version).replace('{d}', pre.date)}</p> : <p>{d.pre.none}</p>}
              <Ext href={LINKS.releases}>{d.pre.cta}</Ext>
            </article>
          </Reveal>
          <Reveal delay={60}>
            <article className="card">
              <h3>{d.single.title}</h3>
              <p>{d.single.text}</p>
            </article>
          </Reveal>
          <Reveal delay={90}>
            <article className="card">
              <h3>{d.mirror.title}</h3>
              {LINKS.mirrorDownload
                ? <><p>{d.mirror.configured}</p><Ext href={LINKS.mirrorDownload}>{d.mirror.cta}</Ext></>
                : <p>{d.mirror.none}</p>}
            </article>
          </Reveal>
          <Reveal delay={120}>
            <article className="card">
              <h3>{d.launch.title}</h3>
              <p>{d.launch.text}</p>
            </article>
          </Reveal>
        </div>

        <h2 className="sec" style={{ fontSize: 'clamp(28px,4vw,42px)' }}>{d.verify.title}</h2>
        <Reveal>
          <div className="card">
            <p>{d.verify.intro}</p>
            <pre className="code">{`apksigner verify --print-certs ZyNova-${LATEST.version}.apk\nkeytool -printcert -jarfile ZyNova-${LATEST.version}.apk`}</pre>
            <p style={{ marginTop: 14 }}>{d.verify.label}</p>
            <div className="fp"><code>{FINGERPRINT}</code><CopyBtn text={FINGERPRINT} /></div>
            <p className="note">{d.verify.note} <a href={LINKS.releases}>{d.verify.releasesLink}</a>{lang === 'zh-CN' ? '。' : '.'}</p>
          </div>
        </Reveal>
        <Disclaimer />
      </section>
    </>
  )
}
