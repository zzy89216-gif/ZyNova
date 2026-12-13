import { LINKS, downloadUrl } from '../config/links'
import { RELEASES, LATEST, FINGERPRINT } from '../config/releases'
import { Ext, Head, Disclaimer, CopyBtn } from '../components/ui'
const W = ({ children }: { children: React.ReactNode }) => <section className="wrap page">{children}</section>
export const Product = () => <W><Head k="产品" t="ZyNova Launcher" d="面向 Android 的 Minecraft: Java Edition 启动器，基于 ZalithLauncher2 深度修改并独立维护。"/>
  <div className="grid">{[['AI Agent','默认 DeepSeek，内置 53 个工具：安装游戏 / 整合包 / 模组、修改设置、查看日志、启动游戏与控制音乐。'],['一键安装','资源与整合包一步装完，自动解析并下载必需前置。'],['内置渲染器','自动 / MobileGlues / Ironized Zink / GL4ES / LTW（实验性，仅 arm64），按设备能力与启动记录自动选择。'],['内容与联机','收藏与本地归档、音乐播放器、最近游玩世界与自定义卡片；陶瓦 / PCL / 红石 / 樱花联机（PCL 与红石为实验性）。'],['数据与网络','游戏数据在公共目录、日志在 /ZyNova/logs；国内网络按需走镜像，缺文件自动回退官方。'],['资源与下载','Modrinth / CurseForge 搜索、依赖解析、下载校验与安装；支持导入整合包、资源包、光影与世界。'],['崩溃分析','内置崩溃分析器与日志查看，帮助定位模组、Java、渲染器与内存问题。'],['平台与合规','Android 8.0+（minSdk 26），GPL-3.0；非官方项目，与上游无隶属关系。']].map(([t,d])=><article className="card glass" key={t}><h3>{t}</h3><p>{d}</p></article>)}</div>
  <p className="note">以上以仓库 README 与用户文档为准：<a href={LINKS.docs}>中文文档</a> · <a href={LINKS.repo}>仓库</a>。</p></W>
export const Download = () => <W><Head k="下载" t="获取 ZyNova" d="官方构建只发布于 GitHub Releases；当前为通用 APK，适用于 Android 8.0 及以上。"/>
  <div className="grid">
    <article className="card glass"><h3>最新正式版 {LATEST.version}</h3><p>{LATEST.date} · Android 8.0+ · 通用 APK</p>
      <a className="btn primary" href={downloadUrl(LATEST.version)}>下载 ZyNova-{LATEST.version}.apk</a><Ext href={LINKS.releases}>全部版本</Ext></article>
    <article className="card glass"><h3>首次启动</h3><p>安装后按提示完成地区检查、存储权限、三份声明与年龄选择。需要自备 Minecraft: Java Edition。</p></article>
    <article className="card glass"><h3>为什么只有一个 APK</h3><p>自 28.1.1 起不再发布按架构拆分的体积优化包，统一发布通用版 APK。</p></article>
  </div>
  <h2 className="sec">校验安装包</h2>
  <div className="card glass"><p>Release APK 长期由同一张证书签名，用以下命令核对证书 SHA-256：</p>
    <pre className="code">{`apksigner verify --print-certs ZyNova-${LATEST.version}.apk\nkeytool -printcert -jarfile ZyNova-${LATEST.version}.apk`}</pre>
    <p>证书指纹：</p><div className="fp"><code>{FINGERPRINT}</code><CopyBtn text={FINGERPRINT}/></div>
    <p className="note">指纹不符请不要安装，换回 <a href={LINKS.releases}>Releases</a> 重新下载。</p></div>
  <Disclaimer/></W>
export const Changelog = () => <W><Head k="更新日志" t="版本记录" d="来源：GitHub Releases；完整条目见仓库 CHANGELOG.md。"/>
  <div className="grid">{RELEASES.map(r=><article key={r.version} className="card glass"><h3>{r.version} <small>{r.channel==='stable'?'正式版':'预发行'} · {r.date}</small></h3><ul>{r.notes.map(n=><li key={n}>{n}</li>)}</ul><Ext href={r.url}>GitHub Release</Ext></article>)}</div>
  <p className="note"><a href={LINKS.changelog}>完整 CHANGELOG</a> · <a href={LINKS.releases}>全部 Releases</a></p></W>
export const Docs = () => <W><Head k="文档" t="使用指南" d="中文用户文档共 78 篇，覆盖安装、联机、故障排查与 AI 功能。"/>
  <div className="grid">{[['安装与首次启动',LINKS.installGuide],['常见问题',LINKS.faq],['AI 功能',LINKS.aiTools],['联机（陶瓦 / PCL）',LINKS.multiplayer],['崩溃与日志',LINKS.crash],['数据与目录',LINKS.dataLocations]].map(([t,h])=><article className="card glass" key={t}><h3>{t}</h3><p>在仓库中查看。</p><Ext href={h}>打开文档</Ext></article>)}</div>
  <div className="cta"><a className="btn primary" href={LINKS.docs}>中文文档索引</a><Ext href={LINKS.docsEn}>English docs</Ext><Ext href={LINKS.repo} cls="btn">仓库 README</Ext></div></W>
export const Community = () => <W><Head k="社区" t="与我们联系"/>
  <div className="grid">{([['GitHub',LINKS.repo],['Discord',LINKS.discord],['X @ZyNovaProject',LINKS.x],['Issues',LINKS.issues],['Discussions',LINKS.discussions],['邮箱 '+LINKS.emailAddress,LINKS.email]] as [string,string|null][]).map(([t,h])=><article className="card glass" key={t}><h3>{t}</h3><Ext href={h}>打开</Ext></article>)}</div></W>
export const About = () => <W><Head k="关于" t="项目定位" d="基于 ZalithLauncher2 开源代码深度修改、独立维护、独立发布的 Minecraft: Java Edition Android 启动器。"/>
  <div className="grid"><article className="card glass"><h3>理念</h3><p>Context First. Less Steps.<br/>留住原点，探索未来。</p></article>
  <article className="card glass"><h3>版本</h3><p>当前正式版 {LATEST.version}（{LATEST.date}），Android 8.0+，通用 APK。</p></article>
  <article className="card glass"><h3>技术基础</h3><p>Kotlin、Java、C、NDK、Gradle；GitHub 与 GitHub Actions。</p></article>
  <article className="card glass"><h3>维护与发布</h3><p>维护者：zzy89216-gif。仓库与发布均在 GitHub：<a href={LINKS.repo}>ZyNova</a>。</p></article>
  <article className="card glass"><h3>许可证</h3><p>GPL-3.0；第三方组件与许可证见 <a href={LINKS.notices}>THIRD_PARTY_NOTICES.md</a>。</p></article></div><Disclaimer/></W>
