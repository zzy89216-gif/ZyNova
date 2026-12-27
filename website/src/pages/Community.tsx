import { LINKS } from '../config/links'
import { Disclaimer, PageHead } from '../components/ui'
import { useI18n } from '../i18n'

const HREF: Record<string, string> = {
  repo: LINKS.repo, discord: LINKS.discord, x: LINKS.x, issues: LINKS.issues,
  discussions: LINKS.discussions, email: LINKS.email, afdian: LINKS.afdian,
}

export default function Community() {
  const { t } = useI18n()
  return (
    <>
      <PageHead eyebrow={t.head.community.k} title={t.head.community.t} lead={t.head.community.d} />
      <section className="wrap">
        <div className="link-rows">
          {t.community.items.map((it, i) => (
            <a key={it.key} className="link-row" href={HREF[it.key]}
              {...(it.key === 'email' ? {} : { target: '_blank', rel: 'noopener noreferrer' })}
              aria-label={it.label}>
              <span className="num">{String(i + 1).padStart(2, '0')}</span>
              <div>
                <h3>{it.t}</h3>
                <p>{it.key === 'email' ? LINKS.emailAddress : it.d}</p>
              </div>
              <span className="arrow" aria-hidden="true">↗</span>
            </a>
          ))}
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
