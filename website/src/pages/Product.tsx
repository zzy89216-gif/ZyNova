import { Link } from 'react-router-dom'
import { Chips, PageHead, docPath } from '../components/ui'
import { asset, useI18n } from '../i18n'

/* Product, clean rewrite. Formal cards first, experimental in its
   own dashed box, then four screenshot chapters. Doc links stay
   on-site (the old page sent readers to GitHub). */

const WARN = /experimental|实验性|実験/

export default function Product() {
  const { t, lang } = useI18n()
  const p = t.product
  const formal = p.cards.filter(([title]) => !WARN.test(title))
  const experimental = p.cards.filter(([title]) => WARN.test(title))

  const chapters = [
    {
      eyebrow: p.renderer.eyebrow, title: `${p.renderer.h2a}${p.renderer.h2b}`,
      lead: p.renderer.lead, chips: p.renderer.chips, note: p.renderer.note,
      items: null as string[] | null, img: 'shots/renderer.jpg', alt: p.renderer.alt,
      cta: null as null | [string, string],
    },
    {
      eyebrow: p.ai.eyebrow, title: p.ai.h2a, lead: p.ai.lead,
      chips: null as string[] | null, note: null as string | null,
      items: p.ai.items, img: 'shots/ai-install.jpg', alt: p.ai.eyebrow,
      cta: [docPath(lang, 'ai-tools.md'), p.ai.cta] as [string, string],
    },
    {
      eyebrow: p.lan.eyebrow, title: `${p.lan.h2a}${p.lan.h2b}`,
      lead: p.lan.lead, chips: p.lan.chips, note: null as string | null,
      items: null as string[] | null, img: 'shots/multiplayer.jpg', alt: p.lan.alt,
      cta: [docPath(lang, 'terracotta.md'), p.lan.cta] as [string, string],
    },
    {
      eyebrow: p.download.eyebrow, title: `${p.download.h2a}${p.download.h2b}`,
      lead: p.download.lead, chips: p.download.chips, note: null as string | null,
      items: null as string[] | null, img: 'shots/download.jpg', alt: p.download.alt,
      cta: [docPath(lang, 'faq.md'), p.download.cta] as [string, string],
    },
  ]

  return (
    <>
      <PageHead eyebrow={t.head.product.k} title={t.head.product.t} lead={t.head.product.d} />
      <section className="wrap">
        <div className="rows">
          {formal.map(([title, desc], i) => (
            <article className="row" key={title}>
              <span className="num">{String(i + 1).padStart(2, '0')}</span>
              <h3>{title}</h3>
              <p>{desc}</p>
            </article>
          ))}
        </div>
        {experimental.length > 0 && (
          <div className="exp-box">
            <h3>{t.home.v2.expTitle}</h3>
            <p className="note">{t.home.v2.expLead}</p>
            {experimental.map(([title, desc]) => (
              <article key={title}><h4>{title}</h4><p>{desc}</p></article>
            ))}
          </div>
        )}
        <p className="note" style={{ marginTop: 20 }}>
          {p.note} <Link to="/docs">{p.docsLink}</Link>{lang === 'EN' ? '.' : '。'}
        </p>
      </section>

      {chapters.map((c, i) => {
        const copy = (
          <div>
            <p className="eyebrow">{c.eyebrow}</p>
            <h2>{c.title}</h2>
            <p className="lead">{c.lead}</p>
            {c.chips && <Chips items={c.chips} />}
            {c.items && (
              <ul className="lead">
                {c.items.map(x => <li key={x}>{x}</li>)}
              </ul>
            )}
            {c.note && <p className="note">{c.note}</p>}
            {c.cta && (
              <div className="cta"><Link className="btn" to={c.cta[0]}>{c.cta[1]}</Link></div>
            )}
          </div>
        )
        const media = (
          <figure className="shot">
            <img src={asset(c.img)} alt={c.alt} width={2000} height={905}
              loading="lazy" decoding="async" />
            <figcaption>{c.alt}</figcaption>
          </figure>
        )
        return (
          <section key={c.img} className="wrap sec">
            <div className="split">
              {i % 2 === 1 ? <>{media}{copy}</> : <>{copy}{media}</>}
            </div>
          </section>
        )
      })}
    </>
  )
}
