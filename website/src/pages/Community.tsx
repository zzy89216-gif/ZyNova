import { LINKS } from '../config/links'
import { Head, Reveal, Disclaimer } from '../components/ui'
import { useI18n } from '../i18n'

const HREF: Record<string, string> = {
  repo: LINKS.repo, discord: LINKS.discord, x: LINKS.x, issues: LINKS.issues,
  discussions: LINKS.discussions, email: LINKS.email, afdian: 'https://afdian.com/a/hizzy',
}

export default function Community() {
  const { t } = useI18n()
  return (
    <>
      <Head k={t.head.community.k} t={t.head.community.t} d={t.head.community.d} word="JOIN US" />
      <section className="wrap page-body">
        <div className="link-rows">
          {t.community.items.map((it, i) => (
            <Reveal key={it.key} delay={Math.min(i, 4) * 40}>
              <a className="link-row" href={HREF[it.key]} target="_blank" rel="noopener noreferrer" aria-label={it.label}>
                <span className="cnum">{String(i + 1).padStart(2, '0')}</span>
                <div>
                  <h3>{it.t}</h3>
                  <p>{it.key === 'email' ? LINKS.emailAddress : it.d}</p>
                </div>
                <span className="arrow" aria-hidden="true">↗</span>
              </a>
            </Reveal>
          ))}
        </div>
        <Disclaimer />
      </section>
    </>
  )
}
