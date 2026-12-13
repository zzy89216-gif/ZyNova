import { readFileSync, writeFileSync, mkdirSync } from 'node:fs'
const dir = process.argv[2] || 'dist'
const html = readFileSync(`${dir}/index.html`, 'utf8')
for (const lang of ['EN', 'zh-CN']) {
  mkdirSync(`${dir}/${lang}`, { recursive: true })
  writeFileSync(`${dir}/${lang}/index.html`, html)
}
writeFileSync(`${dir}/404.html`, html)
console.log(`postbuild: written ${dir}/EN/, ${dir}/zh-CN/, ${dir}/404.html`)
