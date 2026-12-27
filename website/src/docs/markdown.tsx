import { useState, type ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { ALL_DOCS } from './data'

/* Small Markdown renderer for the repo docs: headings, paragraphs,
   lists (nested), tables, code fences, blockquotes, hr, images,
   inline code/bold/italic/strike/links. Raw HTML is shown as text
   (docs only contain it inside code fences). Internal .md links —
   relative or github.com/.../blob/main/... — jump to the on-site
   copy; everything else opens in a new tab. */

function resolveInternal(href: string, fromPath: string): string | null {
  let p = href.split('#')[0]
  if (!p) return null
  const gh = p.match(/github\.com\/zzy89216-gif\/ZyNova\/(?:blob|tree)\/main\/(.+)$/)
  if (gh) p = gh[1]
  else if (/^https?:\/\//.test(p) || p.startsWith('mailto:')) return null
  else {
    const dir = fromPath.split('/').slice(0, -1)
    for (const seg of p.split('/')) {
      if (seg === '..') dir.pop()
      else if (seg !== '.' && seg) dir.push(seg)
    }
    p = dir.join('/')
  }
  p = decodeURIComponent(p).replace(/\/$/, '')
  const id = p.replace(/\.md$/, '')
  if (ALL_DOCS.has(id)) return id
  if (ALL_DOCS.has(`${id}/README`)) return `${id}/README`
  return null
}

function inline(text: string, fromPath: string, key: string): ReactNode[] {
  const out: ReactNode[] = []
  const re = /(!?\[[^\]]*\]\([^)\s]+(?:\s+"[^"]*")?\))|(`[^`]+`)|(\*\*[^*]+\*\*)|(\*[^*\n]+\*)|(~~[^~]+~~)|(<https?:\/\/[^>\s]+>)/g
  let last = 0, i = 0
  for (const m of text.matchAll(re)) {
    if (m.index > last) out.push(text.slice(last, m.index))
    const tok = m[0], k = `${key}-${i++}`
    const link = tok.match(/^(!?)\[([^\]]*)\]\(([^)\s]+)/)
    if (link) {
      const [, bang, label, href] = link
      if (bang) {
        const src = /^https?:/.test(href) ? href
          : `https://raw.githubusercontent.com/zzy89216-gif/ZyNova/main/${href.replace(/^(\.\.\/)+/, '')}`
        out.push(<img key={k} src={src} alt={label} loading="lazy" />)
      } else {
        const internal = resolveInternal(href, fromPath)
        const labelNodes = inline(label, fromPath, k)
        out.push(internal
          ? <Link key={k} to={`/docs/${internal}`}>{labelNodes}</Link>
          : <a key={k} href={href} target="_blank" rel="noopener noreferrer">{labelNodes}</a>)
      }
    } else if (tok.startsWith('`')) out.push(<code key={k}>{tok.slice(1, -1)}</code>)
    else if (tok.startsWith('**')) out.push(<strong key={k}>{inline(tok.slice(2, -2), fromPath, k)}</strong>)
    else if (tok.startsWith('~~')) out.push(<del key={k}>{inline(tok.slice(2, -2), fromPath, k)}</del>)
    else if (tok.startsWith('<')) {
      const href = tok.slice(1, -1)
      const internal = resolveInternal(href, fromPath)
      out.push(internal
        ? <Link key={k} to={`/docs/${internal}`}>{href}</Link>
        : <a key={k} href={href} target="_blank" rel="noopener noreferrer">{href}</a>)
    } else out.push(<em key={k}>{inline(tok.slice(1, -1), fromPath, k)}</em>)
    last = m.index + tok.length
  }
  if (last < text.length) out.push(text.slice(last))
  return out
}

export const slugify = (text: string) =>
  text.toLowerCase().replace(/[`*_~\[\]()]/g, '').trim().replace(/[^\p{L}\p{N}]+/gu, '-').replace(/^-|-$/g, '') || 'section'

export function headingsOf(body: string): { level: number; text: string; id: string }[] {
  const seen = new Map<string, number>()
  const out: { level: number; text: string; id: string }[] = []
  let fence = false
  for (const line of body.split('\n')) {
    if (/^```/.test(line)) { fence = !fence; continue }
    if (fence) continue
    const m = line.match(/^(#{2,3})\s+(.+)$/)
    if (!m) continue
    const text = m[2].replace(/[`*_~]/g, '').trim()
    let id = slugify(text)
    const n = seen.get(id) ?? 0; seen.set(id, n + 1)
    if (n) id = `${id}-${n}`
    out.push({ level: m[1].length, text, id })
  }
  return out
}

function CodeBlock({ code, copyLabel, copiedLabel }: { code: string; copyLabel: string; copiedLabel: string }) {
  const [done, setDone] = useState(false)
  return (
    <div className="md-code">
      <button type="button" className="md-copy" onClick={() => {
        navigator.clipboard?.writeText(code).then(() => {
          setDone(true); setTimeout(() => setDone(false), 1600)
        }).catch(() => {})
      }}>{done ? copiedLabel : copyLabel}</button>
      <pre><code>{code}</code></pre>
    </div>
  )
}

const cells = (line: string) =>
  line.trim().replace(/^\||\|$/g, '').split('|').map(c => c.trim())

export function Markdown({ body, fromPath, copyLabel = 'Copy', copiedLabel = 'Copied ✓' }: { body: string; fromPath: string; copyLabel?: string; copiedLabel?: string }) {
  const lines = body.split('\n')
  const blocks: ReactNode[] = []
  let i = 0, key = 0
  const para: string[] = []
  const headingSeen = new Map<string, number>()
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
      i++
      blocks.push(<CodeBlock key={key++} code={buf.join('\n')} copyLabel={copyLabel} copiedLabel={copiedLabel} />)
    } else if (/^#{1,6}\s/.test(line)) {
      flush()
      const level = line.match(/^#+/)![0].length
      const text = line.replace(/^#+\s+/, '')
      const Tag = `h${Math.min(level + 1, 6)}` as 'h2'
      let hid = slugify(text.replace(/[`*_~]/g, ''))
      if (level >= 2 && level <= 3) {
        const hn = headingSeen.get(hid) ?? 0; headingSeen.set(hid, hn + 1)
        if (hn) hid = `${hid}-${hn}`
      }
      blocks.push(<Tag key={key++} id={hid} className="md-h">{inline(text, fromPath, `h${key}`)}</Tag>)
      i++
    } else if (/^\s*(-{3,}|\*{3,}|_{3,})\s*$/.test(line)) {
      flush(); blocks.push(<hr key={key++} />); i++
    } else if (/^\|/.test(line) && /^\|?[\s:|-]+\|?$/.test(lines[i + 1] ?? '')) {
      flush()
      const head = cells(line); i += 2
      const rows: string[][] = []
      while (i < lines.length && /^\|/.test(lines[i])) rows.push(cells(lines[i++]))
      blocks.push(
        <div className="md-table" key={key++}><table>
          <thead><tr>{head.map((c, j) => <th key={j}>{inline(c, fromPath, `t${key}-${j}`)}</th>)}</tr></thead>
          <tbody>{rows.map((r, ri) => <tr key={ri}>{r.map((c, j) =>
            <td key={j}>{inline(c, fromPath, `t${key}-${ri}-${j}`)}</td>)}</tr>)}</tbody>
        </table></div>)
    } else if (/^>\s?/.test(line)) {
      flush()
      const buf: string[] = []
      while (i < lines.length && /^>\s?/.test(lines[i])) buf.push(lines[i++].replace(/^>\s?/, ''))
      blocks.push(<blockquote key={key++}><Markdown body={buf.join('\n')} fromPath={fromPath} copyLabel={copyLabel} copiedLabel={copiedLabel} /></blockquote>)
    } else if (/^\s*([-*+]|\d+[.)])\s+/.test(line)) {
      flush()
      const items: { indent: number; ordered: boolean; text: string }[] = []
      while (i < lines.length && (/^\s*([-*+]|\d+[.)])\s+/.test(lines[i]) || (/^\s{2,}\S/.test(lines[i]) && items.length))) {
        const m = lines[i].match(/^(\s*)([-*+]|\d+[.)])\s+(.*)$/)
        if (m) items.push({ indent: m[1].length, ordered: /\d/.test(m[2]), text: m[3] })
        else items[items.length - 1].text += ' ' + lines[i].trim()
        i++
      }
      const renderList = (start: number, indent: number): [ReactNode, number] => {
        const lis: ReactNode[] = []
        let j = start
        const ordered = items[start].ordered
        while (j < items.length && items[j].indent >= indent) {
          if (items[j].indent > indent) {
            const [sub, next] = renderList(j, items[j].indent)
            lis[lis.length - 1] = <li key={j}>{(lis[lis.length - 1] as any).props.children}{sub}</li>
            j = next
          } else {
            const text = items[j].text.replace(/^\[[ x]\]\s*/, '')
            lis.push(<li key={j}>{inline(text, fromPath, `l${key}-${j}`)}</li>)
            j++
          }
        }
        return [ordered ? <ol key={key++}>{lis}</ol> : <ul key={key++}>{lis}</ul>, j]
      }
      blocks.push(renderList(0, items[0].indent)[0])
    } else if (!line.trim()) {
      flush(); i++
    } else {
      para.push(line.trim()); i++
    }
  }
  flush()
  return <div className="md">{blocks}</div>
}
