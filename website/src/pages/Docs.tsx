import { LINKS } from '../config/links'
import { Ext, Head } from '../components/ui'
import { useI18n } from '../i18n'

export default function Docs() {
  const { t, lang } = useI18n()
  const base = lang === 'zh-CN' ? LINKS.docs : LINKS.docsEn
  const url = (file: string) => base.replace('README.md', file)
  return (
    <>
      <Head k={t.head.docs.k} t={t.head.docs.t} d={t.head.docs.d} word="DOCS" />
      <section className="wrap page-body">
        <div className="link-rows">
          {t.docs.groups.map((g, i) => (
              <div className={`link-row${/experimental|实验性|実験/.test(g.t) ? ' exp-row' : ''}`} key={g.t}>
                <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
                <div>
                  <h3>{g.t}</h3>
                  <p>{g.d}</p>
                  <div className="sub-links">
                    {g.links.map(([label, file]) => (
                      <a key={label} href={url(file)} target="_blank" rel="noopener noreferrer">{label} ↗</a>
                    ))}
                  </div>
                </div>
                <span className="arrow" aria-hidden="true">↗</span>
              </div>
          ))}
        </div>
        <div className="cta" style={{ marginTop: 48 }}>
          <a className="btn primary" href={LINKS.docs} target="_blank" rel="noopener noreferrer">{t.docs.zhIndex}</a>
          <Ext href={LINKS.docsEn}>{t.docs.enIndex}</Ext>
          <Ext href={LINKS.repo} cls="btn">{t.docs.readme}</Ext>
        </div>
      </section>
    </>
  )
}
