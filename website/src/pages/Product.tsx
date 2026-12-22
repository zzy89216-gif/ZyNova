import { LINKS } from '../config/links'
import { Ext, Head, Chip, Reveal } from '../components/ui'
import { useI18n, asset } from '../i18n'

const WARN = /experimental|实验性/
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
          {p.cards.map(([title, desc], i) => (
            <Reveal key={title} delay={Math.min(i, 4) * 40}>
              <article className="chapter-row">
                <span className="cnum">{num(i)}</span>
                <h3>{title}</h3>
                <p>{desc}</p>
              </article>
            </Reveal>
          ))}
        </div>
        <p className="note">{p.note} <a href={docsHref} target="_blank" rel="noopener noreferrer">{p.docsLink}</a>{lang === 'zh-CN' ? '。' : '.'}</p>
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
        const media = <div className="media"><img loading="lazy" src={asset(c.img)} alt={c.alt} /></div>
        return (
          <section key={c.img} className={`big-chapter ${flip ? 'left' : 'right'}`}>
            <div className="ghost-num" aria-hidden="true">{num(i)}</div>
            <div className="wrap split">
              {flip
                ? <><Reveal>{media}</Reveal><Reveal delay={90}>{copy}</Reveal></>
                : <><Reveal>{copy}</Reveal><Reveal delay={90}>{media}</Reveal></>}
            </div>
          </section>
        )
      })}
    </>
  )
}
