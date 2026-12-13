import { downloadUrl, LINKS } from '../config/links'
import { RELEASES, LATEST, FINGERPRINT } from '../config/releases'
import { Ext, Head, CopyBtn, Reveal, Disclaimer } from '../components/ui'

export default function Download() {
  const pre = RELEASES.filter(r => r.channel === 'pre').slice(0, 1)[0]
  return (
    <>
      <Head k="下载" t="获取 ZyNova" d="官方构建只发布于 GitHub Releases；当前为通用 APK，适用于 Android 8.0 及以上。" />
      <section className="wrap page-body">
        <Reveal>
          <div className="panel">
            <div className="band">
              <div>
                <p className="eyebrow">最新正式版</p>
                <div className="ver" style={{ marginTop: 16 }}>{LATEST.version}</div>
                <p className="desc">发布于 {LATEST.date} · Android 8.0+ · 通用 APK</p>
                <div className="cta">
                  <a className="btn primary" href={downloadUrl(LATEST.version)}>下载 ZyNova-{LATEST.version}.apk</a>
                  <Ext href={LINKS.releases}>GitHub Releases</Ext>
                </div>
              </div>
              <div>
                <p className="lead">需要自备 Minecraft: Java Edition。安装后按提示完成地区检查、存储权限、三份声明与年龄选择。</p>
                <p className="note">请只从本仓库 Releases（或本站标注的官方镜像）下载；其他来源的安装包不是 ZyNova。</p>
              </div>
            </div>
          </div>
        </Reveal>

        <div className="grid" style={{ marginTop: 22 }}>
          <Reveal>
            <article className="card">
              <h3>预发行版</h3>
              {pre ? <p>最新的预发行版本是 {pre.version}（{pre.date}）。预发行版用于提前验证修复，可能不稳定。</p> : <p>目前没有已确认的预发行版本。</p>}
              <Ext href={LINKS.releases}>在 Releases 中查看</Ext>
            </article>
          </Reveal>
          <Reveal delay={60}>
            <article className="card">
              <h3>为什么只有一个 APK</h3>
              <p>自 28.1.1 起不再发布按架构拆分的体积优化包，统一发布通用版 APK，避免下错架构。</p>
            </article>
          </Reveal>
          <Reveal delay={90}>
            <article className="card">
              <h3>镜像下载</h3>
              {LINKS.mirrorDownload
                ? <><p>GitHub 访问不畅时可使用镜像。镜像文件与 Releases 相同，安装前请核对下方证书指纹。</p><Ext href={LINKS.mirrorDownload}>镜像下载</Ext></>
                : <p>尚未配置镜像。当前请使用 GitHub Releases；配置后这里会出现镜像入口。</p>}
            </article>
          </Reveal>
          <Reveal delay={120}>
            <article className="card">
              <h3>首次启动</h3>
              <p>直接安装 APK（Android 8.0+），按屏幕提示完成地区检查、存储权限、三份声明与年龄选择。</p>
            </article>
          </Reveal>
        </div>

        <h2 className="sec" style={{ fontSize: 'clamp(28px,4vw,42px)' }}>校验安装包</h2>
        <Reveal>
          <div className="card">
            <p>Release APK 长期由同一张证书签名，用以下命令核对证书 SHA-256（无 SDK 时用第二行）：</p>
            <pre className="code">{`apksigner verify --print-certs ZyNova-${LATEST.version}.apk\nkeytool -printcert -jarfile ZyNova-${LATEST.version}.apk`}</pre>
            <p style={{ marginTop: 14 }}>证书指纹：</p>
            <div className="fp"><code>{FINGERPRINT}</code><CopyBtn text={FINGERPRINT} /></div>
            <p className="note">指纹不符请不要安装，换回 <a href={LINKS.releases}>Releases</a> 重新下载。</p>
          </div>
        </Reveal>
        <Disclaimer />
      </section>
    </>
  )
}
