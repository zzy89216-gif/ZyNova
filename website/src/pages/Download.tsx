import type { ReactNode } from 'react'
import { LINKS } from '../config/links'
import { FINGERPRINT, LATEST, RELEASES } from '../config/releases'
import { CopyButton, Disclaimer, DownloadButton, ExtLink, PageHead, SectionHead } from '../components/ui'
import { useI18n } from '../i18n'

/* Download, clean rewrite. One primary download (universal APK of
   the latest stable), pre-release explained, fingerprint check. */

export default function Download() {
  const { t, lang } = useI18n()
  const d = t.download
  const pre = RELEASES.find(r => r.channel === 'pre')
  const rows: [string, string, ReactNode?][] = [
    [
      d.pre.title,
      pre ? d.pre.text.replace('{v}', pre.version).replace('{d}', pre.date) : d.pre.none,
      <ExtLink key="pre" href={pre ? pre.url : LINKS.releases}>{d.pre.cta}</ExtLink>,
    ],
    [d.upgrade.title, d.upgrade.text],
    [d.single.title, d.single.text],
    [d.launch.title, d.launch.text],
  ]

  return (
    <>
      <PageHead eyebrow={t.head.download.k} title={t.head.download.t} lead={t.head.download.d} />
      <section className="wrap">
        <div className="panel">
          <div className="split">
            <div>
              <p className="eyebrow">{d.latest.eyebrow}</p>
              <div className="ver">{LATEST.version}</div>
              <p className="desc">
                {t.ui.published} {LATEST.date} · Android 8.0+ · {t.ui.universal}
              </p>
              <ul className="proof">
                {t.home.v2.proof.map(x => <li key={x}>{x}</li>)}
              </ul>
              <div className="cta">
                <DownloadButton>
                  {t.ui.downloadApk}
                </DownloadButton>
                <ExtLink href={LINKS.releases} className="btn big">{d.latest.github}</ExtLink>
              </div>
            </div>
            <div>
              <p className="lead">{d.latest.lead}</p>
              <p className="note">{d.latest.note}</p>
            </div>
          </div>
        </div>
      </section>

      <section className="wrap sec">
        <div className="rows">
          {rows.map(([title, text, cta], i) => (
            <article className="row" key={title}>
              <span className="num">{String(i + 1).padStart(2, '0')}</span>
              <h3>{title}</h3>
              <div>
                <p>{text}</p>
                {cta && <div className="cta">{cta}</div>}
              </div>
            </article>
          ))}
        </div>
      </section>

      <section className="wrap sec">
        <SectionHead eyebrow="SHA-256" title={d.verify.title} />
        <div className="card">
          <p>{d.verify.intro}</p>
          <pre className="code">{`apksigner verify --print-certs ZyNova-${LATEST.version}.apk\nkeytool -printcert -jarfile ZyNova-${LATEST.version}.apk`}</pre>
          <p style={{ marginTop: 22 }}>{d.verify.label}</p>
          <div className="fp">
            <code>{FINGERPRINT}</code>
            <CopyButton text={FINGERPRINT} label={t.ui.copy} doneLabel={t.ui.copied} />
          </div>
          <p className="note" style={{ marginTop: 16 }}>
            {d.verify.note}{' '}
            <a href={LINKS.releases} target="_blank" rel="noopener noreferrer">
              {d.verify.releasesLink}
            </a>
            {lang === 'EN' ? '.' : '。'}
          </p>
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
