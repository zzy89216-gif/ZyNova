import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { ALL_DOCS } from './data'
import { CopyButton } from '../components/ui'

/* Markdown renderer for the repo docs, clean rewrite.
   Supports headings, paragraphs, nested lists, tables, code fences,
   blockquotes, hr, images, inline code/bold/italic/strike/links.
   Raw HTML renders as text (docs only use it inside code fences).
   Internal .md links — relative or github.com blob — jump to the
   on-site copy; in-page #anchors scroll without touching the hash
   route; everything else opens in a new tab. Relative images resolve
   against the source file's directory on raw.githubusercontent. */

const RAW = 'https://raw.githubusercontent.com/zzy89216-gif/ZyNova/main/'

function resolvePath(href: string, fromPath: string): string {
  const dir = fromPath.split('/').slice(0, -1)
  for (const seg of href.split('/')) {
    if (seg === '..') dir.pop()
    else if (seg !== '.' && seg) dir.push(seg)
  }
  return dir.join('/')
}

function resolveInternal(href: string, fromPath: string): string | null {
  let p = href.split('#')[0]
  if (!p) return null
  const gh = p.match(/github\.com\/zzy89216-gif\/ZyNova\/(?:blob|tree)\/main\/(.+)$/)
  if (gh) p = gh[1]
  else if (/^https?:\/\//.test(p) || p.startsWith('mailto:')) return null
  else p = resolvePath(p, fromPath)
  try { p = decodeURIComponent(p) } catch { /* keep raw */ }
  p = p.replace(/\/$/, '')
  const id = p.replace(/\.md$/, '')
  if (ALL_DOCS.has(id)) return id
  if (ALL_DOCS.has(`${id}/README`)) return `${id}/README`
  return null
}

function scrollToId(id: string) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function inline(text: string, fromPath: string, key: string): ReactNode[] {
  const out: ReactNode[] = []
  const re = /(!?\[[^\]]*\]\([^)\s]+(?:\s+"[^"]*")?\))|(`[^`]+`)|(\*\*[^*]+\*\*)|(\*[^*\n]+\*)|(~~[^~]+~~)|(<https?:\/\/[^>\s]+>)/g
  let last = 0
  let i = 0
  for (const m of text.matchAll(re)) {
    if (m.index > last) out.push(text.slice(last, m.index))
    const tok = m[0]
    const k = `${key}-${i++}`
    const link = tok.match(/^(!?)\[([^\]]*)\]\(([^)\s]+)/)
    if (link) {
      const [, bang, label, href] = link
      if (bang) {
        const src = /^https?:/.test(href) ? href : RAW + resolvePath(href, fromPath)
        out.push(<img key={k} src={src} alt={label} loading="lazy" />)
      } else if (href.startsWith('#')) {
        const id = href.slice(1)
        out.push(
          <button key={k} type="button" className="md-anchor"
            style={{ color: '#7db1ff', padding: 0, minHeight: 0 }}
            onClick={() => scrollToId(id)}>
            {inline(label, fromPath, k)}
          </button>,
        )
      } else {
        const internal = resolveInternal(href, fromPath)
        const labelNodes = inline(label, fromPath, k)
        out.push(internal
          ? <Link key={k} to={`/docs/${internal}`}>{labelNodes}</Link>
          : <a key={k} href={href} target="_blank" rel="noopener noreferrer">{labelNodes}</a>)
      }
    } else if (tok.startsWith('`')) {
      out.push(<code key={k}>{tok.slice(1, -1)}</code>)
    } else if (tok.startsWith('**')) {
      out.push(<strong key={k}>{inline(tok.slice(2, -2), fromPath, k)}</strong>)
    } else if (tok.startsWith('~~')) {
      out.push(<del key={k}>{inline(tok.slice(2, -2), fromPath, k)}</del>)
    } else if (tok.startsWith('<')) {
      const href = tok.slice(1, -1)
      const internal = resolveInternal(href, fromPath)
      out.push(internal
        ? <Link key={k} to={`/docs/${internal}`}>{href}</Link>
        : <a key={k} href={href} target="_blank" rel="noopener noreferrer">{href}</a>)
    } else {
      out.push(<em key={k}>{inline(tok.slice(1, -1), fromPath, k)}</em>)
    }
    last = m.index + tok.length
  }
  if (last < text.length) out.push(text.slice(last))
  return out
}

export const slugify = (text: string) =>
  text.toLowerCase().replace(/[`*_~[\]()]/g, '').trim()
    .replace(/[^\p{L}\p{N}]+/gu, '-').replace(/^-|-$/g, '') || 'section'

/* Heading ids: one counter shared by TOC and renderer, same order,
   so ids always match even with duplicate heading text. */
function headingIds(body: string): Map<number, string> {
  const seen = new Map<string, number>()
  const byLine = new Map<number, string>()
  let fence = false
  body.split('\n').forEach((line, idx) => {
    if (/^```/.test(line)) { fence = !fence; return }
    if (fence) return
    const m = line.match(/^(#{1,6})\s+(.+)$/)
    if (!m) return
    const base = slugify(m[2].replace(/[`*_~]/g, ''))
    const n = seen.get(base) ?? 0
    seen.set(base, n + 1)
    byLine.set(idx, n ? `${base}-${n}` : base)
  })
  return byLine
}

export function headingsOf(body: string): { level: number; text: string; id: string }[] {
  const ids = headingIds(body)
  const out: { level: number; text: string; id: string }[] = []
  let fence = false
  body.split('\n').forEach((line, idx) => {
    if (/^```/.test(line)) { fence = !fence; return }
    if (fence) return
    const m = line.match(/^(#{2,3})\s+(.+)$/)
    if (m) out.push({ level: m[1].length, text: m[2].replace(/[`*_~]/g, '').trim(), id: ids.get(idx)! })
  })
  return out
}

const cells = (line: string) =>
  line.trim().replace(/^\||\|$/g, '').split(/(?<!\\)\|/).map(c => c.trim().replace(/\\\|/g, '|'))

interface ListItem { indent: number; ordered: boolean; text: string }

function renderList(items: ListItem[], start: number, indent: number,
  fromPath: string, key: string): [ReactNode, number] {
  const lis: ReactNode[] = []
  let j = start
  const ordered = items[start].ordered
  while (j < items.length && items[j].indent >= indent) {
    if (items[j].indent > indent) {
      const [sub, next] = renderList(items, j, items[j].indent, fromPath, `${key}-${j}`)
      const prev = lis[lis.length - 1] as { props: { children: ReactNode } }
      lis[lis.length - 1] = <li key={j}>{prev.props.children}{sub}</li>
      j = next
    } else {
      const text = items[j].text.replace(/^\[[ x]\]\s*/, '')
      lis.push(<li key={j}>{inline(text, fromPath, `${key}-${j}`)}</li>)
      j++
    }
  }
  return [ordered ? <ol key={key}>{lis}</ol> : <ul key={key}>{lis}</ul>, j]
}

export function Markdown({ body, fromPath, copyLabel = 'Copy', copiedLabel = 'Copied ✓' }:
  { body: string; fromPath: string; copyLabel?: string; copiedLabel?: string }) {
  const lines = body.split('\n')
  const ids = headingIds(body)
  const blocks: ReactNode[] = []
  const para: string[] = []
  let i = 0
  let key = 0
  const flush = () => {
    if (para.length) {
      blocks.push(<p key={key++}>{inline(para.join(' '), fromPath, `p${key}`)}</p>)
      para.length = 0
    }
  }

  while (i < lines.length) {
    const line = lines[i]
    if (/^```/.test(line)) {
      flush()
      const buf: string[] = []
      i++
      while (i < lines.length && !/^```/.test(lines[i])) buf.push(lines[i++])
      i++ // closing fence (or EOF)
      const code = buf.join('\n')
      blocks.push(
        <div className="md-code" key={key++}>
          <span style={{ position: 'absolute', top: 8, right: 8 }}>
            <CopyButton text={code} label={copyLabel} doneLabel={copiedLabel} />
          </span>
          <pre><code>{code}</code></pre>
        </div>,
      )
    } else if (/^#{1,6}\s/.test(line)) {
      flush()
      const level = line.match(/^#+/)![0].length
      const text = line.replace(/^#+\s+/, '')
      const Tag = `h${Math.min(level + 1, 6)}` as 'h2'
      blocks.push(
        <Tag key={key++} id={ids.get(i)}>{inline(text, fromPath, `h${key}`)}</Tag>,
      )
      i++
    } else if (/^\s*(-{3,}|\*{3,}|_{3,})\s*$/.test(line)) {
      flush(); blocks.push(<hr key={key++} />); i++
    } else if (/^\|/.test(line) && /^\|?[\s:|-]+\|?$/.test(lines[i + 1] ?? '')) {
      flush()
      const head = cells(line)
      i += 2
      const rows: string[][] = []
      while (i < lines.length && /^\|/.test(lines[i])) rows.push(cells(lines[i++]))
      blocks.push(
        <div className="md-table" key={key++}>
          <table>
            <thead><tr>{head.map((c, j) => <th key={j}>{inline(c, fromPath, `t${key}-${j}`)}</th>)}</tr></thead>
            <tbody>
              {rows.map((r, ri) => (
                <tr key={ri}>{r.map((c, j) => <td key={j}>{inline(c, fromPath, `t${key}-${ri}-${j}`)}</td>)}</tr>
              ))}
            </tbody>
          </table>
        </div>,
      )
    } else if (/^>\s?/.test(line)) {
      flush()
      const buf: string[] = []
      while (i < lines.length && /^>\s?/.test(lines[i])) buf.push(lines[i++].replace(/^>\s?/, ''))
      blocks.push(
        <blockquote key={key++}>
          <Markdown body={buf.join('\n')} fromPath={fromPath}
            copyLabel={copyLabel} copiedLabel={copiedLabel} />
        </blockquote>,
      )
    } else if (/^\s*([-*+]|\d+[.)])\s+/.test(line)) {
      flush()
      const items: ListItem[] = []
      while (i < lines.length
        && (/^\s*([-*+]|\d+[.)])\s+/.test(lines[i]) || (/^\s{2,}\S/.test(lines[i]) && items.length))) {
        const m = lines[i].match(/^(\s*)([-*+]|\d+[.)])\s+(.*)$/)
        if (m) items.push({ indent: m[1].length, ordered: /\d/.test(m[2]), text: m[3] })
        else items[items.length - 1].text += ' ' + lines[i].trim()
        i++
      }
      blocks.push(renderList(items, 0, items[0].indent, fromPath, `l${key++}`)[0])
    } else if (!line.trim()) {
      flush(); i++
    } else {
      para.push(line.trim()); i++
    }
  }
  flush()
  return <div className="md">{blocks}</div>
}
