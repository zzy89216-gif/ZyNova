import { LINKS } from '../config/links'
import { Ext, Head, Chip, Reveal } from '../components/ui'
import { useI18n, asset } from '../i18n'

const WARN = /experimental|实验性/

export default function Product() {
  const { t, lang } = useI18n()
  const p = t.product
  const docsHref = lang === 'zh-CN' ? LINKS.docs : LINKS.docsEn
  return (
    <>
      <Head k={t.head.product.k} t={t.head.product.t} d={t.head.product.d} />
      <section className="wrap page-body">
        <div className="grid">
          {p.cards.map(([title, desc], i) => (
            <Reveal key={title} delay={i * 30}>
              <article className="card"><h3>{title}</h3><p>{desc}</p></article>
            </Reveal>
          ))}
        </div>
        <p className="note">{p.note} <a href={docsHref} target="_blank" rel="noopener noreferrer">{p.docsLink}</a>{lang === 'zh-CN' ? '。' : '.'}</p>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal>
            <p className="eyebrow">{p.renderer.eyebrow}</p>
            <h2 style={{ marginTop: 18 }}>{p.renderer.h2a}<br />{p.renderer.h2b}</h2>
            <p className="lead" style={{ marginTop: 18 }}>{p.renderer.lead}</p>
            <div className="chips">{p.renderer.chips.map(c => <Chip key={c} tone={WARN.test(c) ? 'warn' : undefined}>{c}</Chip>)}</div>
            <p className="note">{p.renderer.note}</p>
          </Reveal>
          <Reveal delay={90}><div className="media"><img loading="lazy" src={asset('shots/renderer.jpg')} alt={p.renderer.alt} /></div></Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal><div className="media"><img loading="lazy" src={asset('shots/ai-install.jpg')} alt={p.ai.eyebrow} /></div></Reveal>
          <Reveal delay={90}>
            <p className="eyebrow">{p.ai.eyebrow}</p>
            <h2 style={{ marginTop: 18 }}>{p.ai.h2a}</h2>
            <p className="lead" style={{ marginTop: 18 }}>{p.ai.lead}</p>
            <ul className="lead" style={{ marginTop: 14, display: 'grid', gap: 10 }}>
              {p.ai.items.map(x => <li key={x}>{x}</li>)}
            </ul>
            <div className="cta"><Ext href={LINKS.aiTools}>{p.ai.cta}</Ext></div>
          </Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal>
            <p className="eyebrow">{p.lan.eyebrow}</p>
            <h2 style={{ marginTop: 18 }}>{p.lan.h2a}<br />{p.lan.h2b}</h2>
            <p className="lead" style={{ marginTop: 18 }}>{p.lan.lead}</p>
            <div className="chips">{p.lan.chips.map(c => <Chip key={c} tone={WARN.test(c) ? 'warn' : undefined}>{c}</Chip>)}</div>
            <div className="cta"><Ext href={LINKS.multiplayer}>{p.lan.cta}</Ext></div>
          </Reveal>
          <Reveal delay={90}><div className="media"><img loading="lazy" src={asset('shots/multiplayer.jpg')} alt={p.lan.alt} /></div></Reveal>
        </div>
      </section>

      <section className="wrap sec">
        <div className="split">
          <Reveal><div className="media"><img loading="lazy" src={asset('shots/download.jpg')} alt={p.download.alt} /></div></Reveal>
          <Reveal delay={90}>
            <p className="eyebrow">{p.download.eyebrow}</p>
            <h2 style={{ marginTop: 18 }}>{p.download.h2a}<br />{p.download.h2b}</h2>
            <p className="lead" style={{ marginTop: 18 }}>{p.download.lead}</p>
            <div className="chips">{p.download.chips.map(c => <Chip key={c}>{c}</Chip>)}</div>
            <div className="cta"><Ext href={LINKS.faq}>{p.download.cta}</Ext></div>
          </Reveal>
        </div>
      </section>
    </>
  )
}
