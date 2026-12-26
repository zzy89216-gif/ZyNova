import { readFileSync, writeFileSync, mkdirSync, copyFileSync } from 'node:fs'
const dir = process.argv[2] || 'dist'
let html = readFileSync(`${dir}/index.html`, 'utf8')

// 仅镜像站注入 Google 站点验证（主站不注入，由 workflow 的镜像构建步骤传 env）
const verify = (process.env.GOOGLE_SITE_VERIFICATION || '').trim()
if (verify && !html.includes('google-site-verification')) {
  html = html.replace('</head>', `<meta name="google-site-verification" content="${verify}"/></head>`)
  console.log('postbuild: google-site-verification meta injected')
}

// 仅镜像站放 Google 验证 HTML 文件（如 googleXXXXXXXX.html；env 用逗号分隔多个）
const files = (process.env.GOOGLE_VERIFICATION_FILE || '').split(',').map(s => s.trim()).filter(Boolean)
for (const f of files) {
  copyFileSync(`scripts/google-verification/${f}`, `${dir}/${f}`)
  console.log(`postbuild: google verification file copied -> ${dir}/${f}`)
}
if (files.length) {
  // Cloudflare Pages 默认会把 /xxx.html 308 到 /xxx；用 200 重写让 .html 路径直接 200（Google 验证用）
  const rules = files.map(f => `/${f} /${f.replace(/\.html$/, '')} 200`).join('\n') + '\n'
  writeFileSync(`${dir}/_redirects`, rules)
  console.log('postbuild: _redirects written for google verification files')
}

// 镜像站：把 sitemap.xml / robots.txt 里的主站地址换成镜像站自己的地址（Search Console 提交用）
const origin = (process.env.SITE_ORIGIN || '').replace(/\/+$/, '')
if (origin) {
  for (const f of ['sitemap.xml', 'robots.txt']) {
    try {
      const s = readFileSync(`${dir}/${f}`, 'utf8')
      writeFileSync(`${dir}/${f}`, s.replaceAll('https://zzy89216-gif.github.io/ZyNova', origin))
    } catch { /* 文件不存在就跳过 */ }
  }
  console.log(`postbuild: sitemap/robots origin -> ${origin}`)
}

// 写回根 index.html（注入的 meta 也要在根路径生效）
writeFileSync(`${dir}/index.html`, html)
for (const lang of ['EN', 'zh-CN', 'JA']) {
  mkdirSync(`${dir}/${lang}`, { recursive: true })
  writeFileSync(`${dir}/${lang}/index.html`, html)
}
writeFileSync(`${dir}/404.html`, html)
console.log(`postbuild: written ${dir}/EN/, ${dir}/zh-CN/, ${dir}/JA/, ${dir}/404.html`)
