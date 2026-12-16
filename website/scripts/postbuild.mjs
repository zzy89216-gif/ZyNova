import { readFileSync, writeFileSync, mkdirSync } from 'node:fs'
const dir = process.argv[2] || 'dist'
let html = readFileSync(`${dir}/index.html`, 'utf8')

// 仅镜像站注入 Google 站点验证（主站不注入，由 workflow 的镜像构建步骤传 env）
const verify = (process.env.GOOGLE_SITE_VERIFICATION || '').trim()
if (verify && !html.includes('google-site-verification')) {
  html = html.replace('</head>', `<meta name="google-site-verification" content="${verify}"/></head>`)
  console.log('postbuild: google-site-verification meta injected')
}

// 写回根 index.html（注入的 meta 也要在根路径生效）
writeFileSync(`${dir}/index.html`, html)
for (const lang of ['EN', 'zh-CN']) {
  mkdirSync(`${dir}/${lang}`, { recursive: true })
  writeFileSync(`${dir}/${lang}/index.html`, html)
}
writeFileSync(`${dir}/404.html`, html)
console.log(`postbuild: written ${dir}/EN/, ${dir}/zh-CN/, ${dir}/404.html`)
