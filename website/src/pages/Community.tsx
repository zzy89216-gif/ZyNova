import { LINKS } from '../config/links'
import { Ext, Head, Reveal, Disclaimer } from '../components/ui'
import { useI18n } from '../i18n'

const HREF: Record<string, string> = {
  repo: LINKS.repo, discord: LINKS.discord, x: LINKS.x, issues: LINKS.issues,
  discussions: LINKS.discussions, email: LINKS.email, afdian: 'https://afdian.com/a/hizzy',
}

export default function Community() {
  const { t } = useI18n()
  return (
    <>
      <Head k={t.head.community.k} t={t.head.community.t} d={t.head.community.d} />
      <section className="wrap page-body">
        <div className="grid">
          {t.community.items.map((it, i) => (
            <Reveal key={it.key} delay={i * 40}>
              <article className="card">
                <h3>{it.t}</h3>
                <p>{it.key === 'email' ? LINKS.emailAddress : it.d}</p>
                <Ext href={HREF[it.key]}>{it.label}</Ext>
              </article>
            </Reveal>
          ))}
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
