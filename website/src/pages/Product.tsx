import { LINKS } from '../config/links'
import { Ext, Head, Chip } from '../components/ui'
import { useI18n, asset } from '../i18n'

const WARN = /experimental|实验性|実験/
const num = (i: number) => String(i + 1).padStart(2, '0')

export default function Product() {
  const { t, lang } = useI18n()
  const p = t.product
  const docsHref = lang === 'zh-CN' ? LINKS.docs : LINKS.docsEn
  const chapters = [
    { s: p.renderer, img: 'shots/renderer.jpg', alt: p.renderer.alt, cta: null as null | [string, string] },
    { s: null, img: 'shots/ai-install.jpg', alt: p.ai.eyebrow, cta: [LINKS.aiTools, p.ai.cta] as [string, string] },
    { s: p.lan, img: 'shots/multiplayer.jpg', alt: p.lan.alt, cta: [LINKS.multiplayer, p.lan.cta] as [string, string] },
    { s: p.download, img: 'shots/download.jpg', alt: p.download.alt, cta: [LINKS.faq, p.download.cta] as [string, string] },
  ]
  return (
    <>
      <Head k={t.head.product.k} t={t.head.product.t} d={t.head.product.d} word="PRODUCT" />
      <section className="wrap" style={{ paddingBottom: 'var(--sec-y)' }}>
        <div className="chapter-list">
          {p.cards.filter(([title]) => !WARN.test(title)).map(([title, desc], i) => (
            <article className="chapter-row" key={title}>
              <span className="cnum">{num(i)}</span>
              <h3>{title}</h3>
              <p>{desc}</p>
            </article>
          ))}
        </div>
        <div className="exp-box">
          <h3>{t.home.v2.expTitle}</h3>
          <p className="note">{t.home.v2.expLead}</p>
          {p.cards.filter(([title]) => WARN.test(title)).map(([title, desc]) => (
            <article key={title}><h4>{title}</h4><p>{desc}</p></article>
          ))}
        </div>
        <p className="note">{p.note} <a href={docsHref} target="_blank" rel="noopener noreferrer">{p.docsLink}</a>{lang === 'EN' ? '.' : '。'}</p>
      </section>

      {chapters.map((c, i) => {
        const flip = i % 2 === 1
        const copy = c.s ? (
          <>
            <p className="eyebrow"><span className="eyebrow-line" aria-hidden="true" />{c.s.eyebrow}</p>
            <h2>{c.s.h2a}<br />{c.s.h2b}</h2>
            <p className="lead">{c.s.lead}</p>
            {'chips' in c.s && <div className="chips">{c.s.chips.map(x => <Chip key={x} tone={WARN.test(x) ? 'warn' : undefined}>{x}</Chip>)}</div>}
            {'note' in c.s && c.s.note && <p className="note">{c.s.note}</p>}
            {c.cta && <div className="cta"><Ext href={c.cta[0]}>{c.cta[1]}</Ext></div>}
          </>
        ) : (
          <>
            <p className="eyebrow"><span className="eyebrow-line" aria-hidden="true" />{p.ai.eyebrow}</p>
            <h2>{p.ai.h2a}</h2>
            <p className="lead">{p.ai.lead}</p>
            <ul className="lead">{p.ai.items.map(x => <li key={x}>{x}</li>)}</ul>
            {c.cta && <div className="cta"><Ext href={c.cta[0]}>{c.cta[1]}</Ext></div>}
          </>
        )
        const media = <figure className="media-fig"><div className="media"><img loading="lazy" decoding="async" width={2000} height={905} src={asset(c.img)} alt={c.alt} /></div><figcaption>{c.alt} · {t.home.v2.shotCap}</figcaption></figure>
        return (
          <section key={c.img} className={`big-chapter ${flip ? 'left' : 'right'}`}>
            <div className="wrap split">
              {flip
                ? <><div>{media}</div><div>{copy}</div></>
                : <><div>{copy}</div><div>{media}</div></>}
            </div>
          </section>
        )
      })}
    </>
  )
}
