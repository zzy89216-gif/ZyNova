# 公告通知（28.7.10 测试版起，实验性）

> **版本标注：28.7.10 测试版起提供（实验性）。** 公告系统自 28.7.10 测试版（预发布）起提供，
> **正式版已包含（28.7.5 正式版不含）**，28.7.5 正式版不会弹公告。
> 公告源是仓库根目录的 `announcement.json` 一个文件，
> 维护者改它发公告；现行公告 `enabled=true`（6000+80% 主力调查版，id `celebrate-6000-survey-20261227-1`，once）。
>
> 本页中文为主版，英文版为核心译版；口径不一致时以中文为准。
> 维护者操作全本另见仓库 `meta/HANDOFF.md` 公告专章（与本页字段示例一致）。

## 用户侧怎么关

公告弹窗出现时，**点弹窗外空白处直接退出**，返回键同样关闭。
28.9.1 测试版起弹窗不再有「忽略 / 知道了」按钮，底部明示「点击空白处关闭」，
正文过长时在卡片内滚动；链接与赞助按钮保留。两种模式区别只在下次还弹不弹：

| 模式 | 什么时候弹 | 点空白/返回键/关闭后 |
|---|---|---|
| `mode=always` | 每次打开启动器都弹 | 只关本次，不记已读，下次打开再弹 |
| `mode=once` | 只展示一次 | 点空白处、按返回键、点链接按钮，任一都按公告 `id` 记本地已读，永不再弹。维护者换新 `id` 才算新公告 |

公告在启动后异步拉取，不阻塞首屏；拉不到就用上次缓存评估，
缓存也没有就不弹，绝不因公告失败卡启动或报错。首次启动引导
（文档确认/年龄选择）与数据迁移完成前不弹公告。

## 维护者：改根目录文件发公告

只改仓库根目录 `announcement.json`，再把同一份复制到
`website/public/announcement.json`（官网构建也会从根目录复制覆盖，
但仓库里两份要一致，CI 会查）。提交推送到 main 后，
官网与镜像自动发布，客户端下次打开启动器异步拉到新公告。
本地先跑校验再提交：

```bash
python3 .github/scripts/check_announcement.py
```

### 字段全表

| 字段 | 必填 | 说明 |
|---|---|---|
| `id` | 是 | 公告唯一 id，`[A-Za-z0-9._-]{1,64}`，建议带日期如 `2026-12-25-new-home`。**发新公告必须换没用过的 id**，尤其 once 模式：旧 id 被用户忽略过就永不再弹，改内容不换 id 等于没发 |
| `enabled` | 是 | `true` 才弹；`false` 停用（模板默认 false）。紧急停用把这里改 false 推送即可，客户端下次拉到就不再弹；已弹过的 once 本来也不会再弹 |
| `mode` | 否 | `once`（默认，只弹一次）或 `always`（每次打开都弹）。维护通知、强制提醒用 always，普通通知用 once，别滥用 always 烦用户 |
| `title` | 是 | 标题纯文本，1–80 字 |
| `body` | 是 | 正文，1–16000 字，纯文本或 HTML 子集（见下）。纯文本换行用 `\n` 分段 |
| `buttonText` | 否 | 链接按钮文字，≤24 字；没写 `buttonUrl` 时不显示按钮，没写文字时默认「查看详情」 |
| `buttonUrl` | 否 | 按钮链接，只许 `https://`，≤2048 字。点了打开浏览器并关闭公告（once 记已读） |
| `startsAt` | 否 | 生效时间，空=立即。ISO-8601 带时区如 `2026-12-25T00:00:00+08:00`，或 epoch 毫秒数字 |
| `endsAt` | 否 | 过期时间，空=不过期。格式同上；过期自动不弹，不用手动停用 |
| `minVersionCode` | 否 | 最低版本 versionCode，0=不限。低于此版本的客户端不弹 |
| `maxVersionCode` | 否 | 最高版本 versionCode，0=不限。高于此版本不弹。只给旧版发迁移提醒时用 |
| `font` | 否 | 自定义字体 `{family,url,sha256}` 或 `null`，见特殊字体一节 |

未知字段 CI 直接报错（拼写错误对照上表改）。文件上限 64KiB。

### 发布 / 停用 / 排错流程

1. **发新公告**：换新 `id` → 写 title/body → 选 mode →
   需要时设时间/版本窗口 → `enabled=true` → 跑校验脚本 →
   复制到 `website/public/` → 提交推送 main →
   等官网构建完成，自己手机打开启动器验证弹不弹、空白能不能关、
   链接对不对。
2. **停用**：`enabled=false` 推送。注意 CDN/镜像缓存可能让旧公告
   多停留一段时间；always 模式用户在缓存过期前仍可能看到。
   设了 `endsAt` 的公告到期自动停，不用手动。
3. **改已发公告内容**：once 模式已读用户不会再看，改内容必须换新 id
   才算新公告；always 模式改内容不换 id 下次打开就是新内容。
4. **没弹出来排查**：`enabled` 是不是 true；id 是不是被自己忽略过
   （once 换 id 或清应用数据再测）；时间窗口是否还没到/已过期
   （时区写对没有）；版本窗口是否把当前版本排除；
   两份文件是否一致、官网构建是否完成、镜像缓存是否还没刷新；
   body 是否超长、buttonUrl 是否 https。客户端全源拉取失败时
   用上次缓存评估，断网首装无缓存则不弹，这是设计不是 bug。

## HTML 子集

`body` 支持 HTML 子集**原生解析渲染**，不用 WebView，没有 JavaScript
可执行面。纯文本公告照常兼容。

### 支持的标签

| 标签 | 效果 |
|---|---|
| `p` / `div` | 段落（div 同 p） |
| `br` | 换行 |
| `b` / `strong` | 加粗 |
| `i` / `em` | 斜体 |
| `u` | 下划线 |
| `s` | 删除线 |
| `span` | 行内样式容器，配 `style` |
| `font` | `color` 颜色、`face` 字体名、`size` 1–7 字号 |
| `h1` / `h2` / `h3` | 标题 26/22/18sp 加粗 |
| `ul` / `ol` / `li` | 无序（•）/ 有序（1. 2.）列表 |
| `a` | 链接，`href` 只许 https，点击打开浏览器；非 https 只剩文字不可点 |
| `img` | 图片，`src` 只许 https，`alt` 说明文字；限宽全宽、限高 240dp，加载失败留占位与 alt |
| `blockquote` | 引用，左缩进 |
| `code` | 行内代码，等宽+浅底 |
| `pre` | 代码块，等宽保留空格换行，浅底圆角 |
| `hr` | 分隔线 |

### style 白名单

只认这八个属性，其余（定位、动画、变换等）一律丢弃：

| 属性 | 取值 |
|---|---|
| `color` | `#RRGGBB`/`#AARRGGBB`/`rgb(r,g,b)`/常用英文色名（red/green/blue/orange/purple/pink/gray/yellow/cyan/teal/brown/black/white） |
| `background-color` | 同上 |
| `font-size` | 数字可带 `px`/`sp`/`pt`，钳制 10–40sp，撑不爆弹窗 |
| `font-family` | 系统字体名或公告自定义字体 family，见下 |
| `font-weight` | `bold/bolder/normal` 或 100–900 数字 |
| `font-style` | `italic/oblique/normal` |
| `text-align` | `left/center/right/justify`（段落级，写在 p/h1 等上） |
| `line-height` | 无单位倍数或带 px/sp，钳制 14–64sp |

### 净化规则（不能写什么）

- `script/iframe/object/embed/form/input/textarea/select/button/
  style/svg/video/audio/canvas` 等危险标签连内容剥离；
  未知标签只剥标签保留文字。
- `on*` 事件属性、除 `href/src/alt/style/color/face/size` 外的
  属性一律丢弃。
- `javascript:`、`data:`、http 链接与图片一律不可点/不加载；
  只有 https。
- 任意定位、动画、变换 CSS 丢弃，公告内容盖不住弹窗、
  伪造不了系统弹窗；标题与按钮区在内容之外，内容改不了。
- CI 校验会直接拦截 body 里的危险标记（script/iframe/on*/javascript:），
  客户端净化是第二道防线，两道都别指望绕过。
- 实体 `&amp; &lt; &gt; &quot; &#39; &nbsp; &#数字; &#x十六进制;`
  正常解码显示。

## 特殊字体

两种用法：

1. **系统字体名**：`font-family` 直接填
   `sans-serif`（默认无衬线）、`serif`（衬线）、`monospace`（等宽）、
   `cursive`（手写体，机型支持不一）。`font` 标签的 `face` 同理。
2. **自定义字体文件**：公告带可选 `font` 字段，body 里引用它的 family：

```json
"font": {
  "family": "MyAnnouncementFont",
  "url": "https://example.com/fonts/my-font.ttf",
  "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
}
```

```html
<p style="font-family:MyAnnouncementFont;font-size:22px;color:#8E24AA">
  这段用自定义字体显示
</p>
```

规则：`url` 只许 https，扩展名 `ttf/otf/woff2`；下载限 8MB，
**sha256 必须与文件实际哈希一致**（本地算：
`sha256sum my-font.ttf`），不一致丢弃不用；下载后本地缓存，
同 sha256 不重复下载；下载失败、校验不过、机型加载不了
（woff2 部分机型不支持）一律**回退系统字体**，公告照常弹、
不报错不卡。字体字段写错只忽略字体，不吞公告。
字体文件版权自负，别盗用商业字体分发。

## 拉取、缓存与离线行为

源链与插件工坊相同多镜像，逐个试、拉到能解析的就停：
pages.dev 镜像 → GitHub Pages → jsDelivr CDN 单文件 →
GitHub raw → GitHub API 兜底。启动后异步拉取不阻塞首屏，
单源超时短（连接 5 秒/读 8 秒/总 12 秒）。
成功拉到的原文落本地缓存；全源失败用缓存评估
（仍过 enabled/时间/版本/已读过滤），无缓存静默不弹。
所以断网用户可能看到缓存里的旧公告（always 模式），
停用公告后缓存过期前也可能多弹几次——重要停用请同时
考虑 endsAt 提前设好。已读记录存本地（最多记 100 个 id），
清应用数据会重置 once 已读。

## 完整示例

### 示例一：彩色大标题 + 特殊字体 + 列表 + 链接 + 图片（once）

```json
{
  "id": "2026-12-25-home-custom",
  "enabled": true,
  "mode": "once",
  "title": "新功能：首界面可以自己改了",
  "body": "<h1 style=\"color:#E53935;text-align:center\">首界面自定义来了</h1><p style=\"font-family:MyAnnouncementFont;font-size:20px;text-align:center\">侧边栏、启动按钮、顶栏都能换位置</p><p>装上支持的 <b>APK 插件</b>，启用后即可：</p><ul><li>底部导航、右侧栏、极简无侧栏随便选</li><li>JSON 写布局，或 Python 生成布局</li><li>下载、设置页保持官方样子，不会被改乱</li></ul><img src=\"https://example.com/shots/home-custom.png\" alt=\"首界面自定义预览图\"><blockquote>点空白处就能关掉这条公告，once 模式关掉后不再弹。</blockquote><p>详情看 <a href=\"https://github.com/zzy89216-gif/ZyNova\">项目主页</a>。</p><hr><p style=\"color:#757575;font-size:12px\">实验性功能，正式版已包含。</p>",
  "buttonText": "去看教程",
  "buttonUrl": "https://github.com/zzy89216-gif/ZyNova",
  "startsAt": "2026-12-25T00:00:00+08:00",
  "endsAt": "2027-01-15T00:00:00+08:00",
  "minVersionCode": 287900,
  "maxVersionCode": 0,
  "font": {
    "family": "MyAnnouncementFont",
    "url": "https://example.com/fonts/my-font.ttf",
    "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
  }
}
```

注意示例里的图片、字体地址与 sha256 是占位，正式发公告换成
真实 https 地址与真实哈希，跑一遍校验脚本再推送。

### 示例二：维护通知（always）

```json
{
  "id": "2026-12-26-maintenance",
  "enabled": true,
  "mode": "always",
  "title": "维护通知",
  "body": "<p><b>今晚 23:00–23:30</b> 镜像站维护，工坊列表可能拉不到，游戏启动不受影响。</p><p>维护结束本公告会自动过期。</p>",
  "buttonText": "",
  "buttonUrl": "",
  "startsAt": "2026-12-26T20:00:00+08:00",
  "endsAt": "2026-12-26T23:30:00+08:00",
  "minVersionCode": 0,
  "maxVersionCode": 0,
  "font": null
}
```

always 每次打开都弹，务必设 `endsAt` 或事后手动 `enabled=false`，
别让维护通知弹一辈子。

### 示例三：纯文本新功能（once，最简）

```json
{
  "id": "2026-12-27-plain",
  "enabled": true,
  "mode": "once",
  "title": "更新说明",
  "body": "这一版修了工坊拉取失败的问题。\n点空白处关闭，关掉后不再弹。",
  "buttonText": "",
  "buttonUrl": "",
  "startsAt": "",
  "endsAt": "",
  "minVersionCode": 0,
  "maxVersionCode": 0,
  "font": null
}
```

相关：[插件（实验性）](plugin.md) ·
[APK 插件开发完整教程](plugin-development.md)
