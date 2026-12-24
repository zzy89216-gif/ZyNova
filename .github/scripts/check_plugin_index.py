#!/usr/bin/env python3
r"""校验 plugins/listings/ 下的插件工坊上架记录（一个插件一个 JSON）。

安全模型（审查报告 H-2/H-3/H-6、M-17~M-23）：
- 本脚本只应从基线（base/main）版本执行；PR 的 listings 只当纯数据读，
  绝不执行 PR 里的任何代码。workflow 负责保证这一点（pull_request_target
  + 只 checkout base 脚本 + PR listings 单独 sparse checkout）。
- 与基线比对身份字段：同文件名改包名/作者/download 仓库、改名（删旧加新
  同包名）、versionCode 降级、同 versionCode 换 downloadUrl、删除他人
  条目、非作者修改已有条目，都算「身份变更」，默认拦截；维护者确认后
  加 identity-change-approved 标签才放行，且一次 PR 最多放行一条。
- 已有条目 certSha256 变化默认拦截；维护者加 cert-change-approved
  标签才放行，同样最多放行一条。标签在 PR 有新 push（synchronize）
  或重开（reopened）时由 workflow 自动摘除并按未放行处理，必须重新
  评审新 head 后再加标签（M-18）。
- APK 核对 fail-closed（H-6）：aapt/apksigner 缺失、退出码非 0、
  解析不到包名/指纹一律报错；只有显式设置
  PLUGIN_INDEX_ALLOW_MISSING_TOOLS=1（本地自查）时「工具缺失」才降
  为警告，解析失败/坏 APK 永远报错。多签名 APK 要求签名者集合与
  记录指纹完全一致（记录只能写一个指纹，故多签名直接报错）。
- 只下载与基线相比新增/变更的条目（M-22）；无基线（手动全量审计）
  或 PLUGIN_INDEX_DOWNLOAD_ALL=1 时下载全部。单 APK、总字节、变更
  条目数、单次下载总时长都有上限；重定向只允许 https 且目标主机
  在 GitHub Release 资产白名单内。

硬限制（与 plugins/README.md 同步，改这里必须同步改 README）：
- name 1~40 字，description 1~120 字，author 1~40 字，
  versionName <=64 字，versionCode 1~2100000000；
- 插件名禁止 / \ : * ? " < > |、控制符、双向/零宽等格式控制符、
  首尾空格、尾随点、Windows 保留名（CON/PRN/AUX/NUL/COM1~9/LPT1~9），
  必须 NFC 规范化；规范化后（去空格标点、casefold、同形字折叠）
  与其他条目重名的仿冒名拦截；含「官方/official」且作者不是仓库
  维护者的拦截；
- downloadUrl 只允许 https://github.com/<owner>/<repo>/releases/
  download/<tag>/<file>.apk，无 query/fragment/用户信息/端口，
  tag 与文件名各为单段且解码后不含 / \ 与控制符；
- 插件仓库命名规范 zynova-(作者名)-(名称)：全小写，只许
  a-z、0-9、连字符；作者段必须等于仓库 owner 的小写形式，
  名称段为英文 kebab-case slug（不用中文/空格/下划线/大写），
  如 zynova-zzy89216-gif-zl2-home、zynova-alice-weather-home；
  作者段 official 保留给维护者官方插件，他人冒用拦截；
  插件显示名（name）仍可中文。存量示例插件仓库
  ZyNova-Plugin-Sample 为历史存量，仅警告并提示迁移，
  新条目与改仓库的条目一律按规范拦截；
- homepage/iconUrl 只允许 https、无用户信息、主机含点；iconUrl
  当前客户端不展示，填了只警告不报错；
- JSON 顶层必须是对象，未知字段报错，重复键报错，BOM/NaN/Infinity
  报错，单文件 <=64KiB，条目总数 <=500，listings 下不许符号链接/
  子目录/非 .json 文件；
- 包名不重复（casefold 后也不许重复）。

环境变量：
- PLUGIN_LISTINGS_DIR：待校验 listings 目录（默认脚本相对路径
  ../../plugins/listings）。
- PLUGIN_LISTINGS_BASE_DIR：基线 listings 目录（与
  PLUGIN_BASE_GIT_REF 二选一；目录不存在视为配置错误直接报错，
  不静默当空基线，防 H-3 式失效）。
- PLUGIN_BASE_GIT_REF + PLUGIN_REPO_DIR：从 git 对象读基线
  listings（push 用 event.before，M-23）。ref 必须是 40 位十六进制
  且非全零；用 ls-tree -z + 逐文件 git show，中文/空格文件名安全。
- PLUGIN_CHANGED_FILES_FILE：PR 变更文件 JSON 列表
  [{"filename": ..., "status": ..., "previous_filename": ...}]。
  只要 PR 动了 plugins/listings/，就必须只动该目录；一次最多一个
  记录文件，改名（删旧+加新）需 identity-change-approved 标签。
- PLUGIN_PR_AUTHOR / PLUGIN_REPO_OWNER：作者绑定检查用。
- PLUGIN_INDEX_ALLOW_CERT_CHANGE=1 / PLUGIN_INDEX_ALLOW_IDENTITY_CHANGE=1：
  标签放行（workflow 按标签与事件类型计算，synchronize/reopened
  恒为 0）。
- PLUGIN_INDEX_SKIP_NETWORK=1：跳过直链探测与 APK 下载核对（本地）。
- PLUGIN_INDEX_DOWNLOAD_ALL=1：下载全部条目（手动全量审计）。
- PLUGIN_INDEX_MAX_APK_MB（默认 200）、PLUGIN_INDEX_MAX_TOTAL_MB
  （默认 1024）：下载字节上限。
- PLUGIN_INDEX_ALLOW_MISSING_TOOLS=1：本地无 aapt/apksigner 时
  工具缺失只警告（CI 不得设置）。

退出码 0 = 全部通过；1 = 有校验失败。
"""

import json
import os
import re
import shutil
import stat
import subprocess
import sys
import tempfile
import time
import unicodedata
import urllib.error
import urllib.parse
import urllib.request

DEFAULT_LISTINGS_DIR = os.path.join(
    os.path.dirname(os.path.abspath(__file__)), "..", "..", "plugins", "listings"
)
REQUIRED_FIELDS = {
    "name": str,
    "description": str,
    "author": str,
    "packageName": str,
    "versionName": str,
    "versionCode": int,
    "downloadUrl": str,
    "certSha256": str,
}
OPTIONAL_FIELDS = {"iconUrl": str, "homepage": str}
ALL_FIELDS = set(REQUIRED_FIELDS) | set(OPTIONAL_FIELDS)

# 全部用 fullmatch，避免 $ 尾随换行绕过（低危汇总）。
PACKAGE_RE = re.compile(r"[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+")
VERSION_RE = re.compile(r"[0-9]+(\.[0-9]+)*([\-+][0-9A-Za-z.\-]+)?")
FINGERPRINT_RE = re.compile(r"([0-9A-Fa-f]{2}:){31}[0-9A-Fa-f]{2}")
GITHUB_OWNER_RE = re.compile(r"[A-Za-z0-9](?:[A-Za-z0-9-]{0,37}[A-Za-z0-9])?")
GITHUB_REPO_RE = re.compile(r"[A-Za-z0-9._-]{1,100}")
GIT_SHA_RE = re.compile(r"[0-9a-f]{40}")
# 插件仓库命名规范：zynova-(作者名)-(名称)，全小写 kebab-case。
PLUGIN_REPO_SLUG_RE = re.compile(r"[a-z0-9]+(-[a-z0-9]+)*")
MAINTAINER_OWNER = "zzy89216-gif"
# 历史存量：规范发布前已上架的官方示例插件仓库，仅警告提示迁移，
# 不擅自改远端仓库名；除此一条外新条目一律按规范拦截。
LEGACY_REPO_ALLOWLIST = {("zzy89216-gif", "ZyNova-Plugin-Sample")}

USER_AGENT = "ZyNova-Plugin-Listing-Check/1.0"
# GitHub Release 资产重定向目标主机白名单（downloadUrl 本体固定 github.com）。
REDIRECT_HOSTS = {"github.com", "objects.githubusercontent.com",
                  "release-assets.githubusercontent.com"}

MAX_NAME_LENGTH = 40
MAX_DESCRIPTION_LENGTH = 120
MAX_AUTHOR_LENGTH = 40
MAX_VERSION_NAME_LENGTH = 64
MAX_URL_LENGTH = 500
MAX_VERSION_CODE = 2100000000  # Android versionCode 上限
MAX_LISTING_FILE_BYTES = 64 * 1024
MAX_LISTINGS = 500
MAX_CHANGED_DOWNLOADS = 3
DOWNLOAD_DEADLINE_SECONDS = 180
PROBE_TIMEOUT_SECONDS = 15

ILLEGAL_NAME_CHARS = set('/\\:*?"<>|')
WINDOWS_RESERVED = (
    {"CON", "PRN", "AUX", "NUL"}
    | {f"COM{i}" for i in range(1, 10)}
    | {f"LPT{i}" for i in range(1, 10)}
)
# 常见同形字折叠（西里尔/希腊字母冒充拉丁字母），只用于重名比对。
CONFUSABLES = {
    "а": "a", "е": "e", "о": "o", "р": "p", "с": "c", "у": "y", "х": "x",
    "А": "a", "В": "b", "Е": "e", "К": "k", "М": "m", "Н": "h", "О": "o",
    "Р": "p", "С": "c", "Т": "t", "Х": "x",
    "α": "a", "ο": "o", "ρ": "p", "ν": "v", "ι": "i", "κ": "k",
    "０": "0", "１": "1", "ｌ": "l", "Ｉ": "i", "Ｏ": "o",
}

errors = []
warnings = []


def error(msg):
    errors.append(msg)
    print(f"ERROR: {msg}")


def warn(msg):
    warnings.append(msg)
    print(f"WARN: {msg}")


def safe(value, limit=120):
    """把不可信值安全地拼进日志：转义控制符/反引号并截断。

    防日志与 PR 评论 markdown 注入（反引号闭合围栏伪造通过等）；
    workflow 评论侧还会再剥一层反引号。
    """
    text = value if isinstance(value, str) else repr(value)
    out = []
    for ch in text:
        if ch == "`":
            out.append("'")
        elif unicodedata.category(ch) in ("Cc", "Cf", "Cs", "Zl", "Zp"):
            out.append(f"\\u{ord(ch):04x}")
        else:
            out.append(ch)
    result = "".join(out)
    if len(result) > limit:
        result = result[:limit] + f"…(共{len(result)}字)"
    return result


def normalize_fingerprint(fp):
    if not isinstance(fp, str):
        return ""
    return fp.replace(":", "").replace(" ", "").upper()


def env_flag(name):
    return os.environ.get(name) == "1"


def env_int(name, default):
    raw = os.environ.get(name)
    if raw is None or raw == "":
        return default
    try:
        value = int(raw)
    except ValueError:
        error(f"环境变量 {name} 不是整数: {safe(raw)}")
        return default
    if value <= 0:
        error(f"环境变量 {name} 必须为正整数: {safe(raw)}")
        return default
    return value


# ---------------------------------------------------------------- JSON 读取

class DuplicateKeyError(ValueError):
    pass


def _object_no_duplicates(pairs):
    obj = {}
    for key, value in pairs:
        if key in obj:
            raise DuplicateKeyError(key)
        obj[key] = value
    return obj


def _reject_constant(value):
    raise ValueError(f"不允许的 JSON 常量 {value}")


def parse_listing_bytes(raw, label):
    """解析一条记录；失败记 error 并返回 None（不抛 traceback）。"""
    if len(raw) > MAX_LISTING_FILE_BYTES:
        error(f"{label}: 文件超过 {MAX_LISTING_FILE_BYTES // 1024}KiB 上限")
        return None
    if raw.startswith(b"\xef\xbb\xbf"):
        error(f"{label}: 文件带 BOM，请存为无 BOM 的 UTF-8")
        return None
    try:
        text = raw.decode("utf-8")
    except UnicodeDecodeError as e:
        error(f"{label}: 不是合法 UTF-8: {e}")
        return None
    try:
        entry = json.loads(
            text,
            object_pairs_hook=_object_no_duplicates,
            parse_constant=_reject_constant,
        )
    except DuplicateKeyError as e:
        error(f"{label}: JSON 有重复键 {safe(str(e))}")
        return None
    except (json.JSONDecodeError, ValueError) as e:
        error(f"{label}: 不是合法 JSON: {safe(str(e))}")
        return None
    if not isinstance(entry, dict):
        error(f"{label}: 顶层必须是对象（单条上架记录），实际为 {type(entry).__name__}")
        return None
    return entry


def load_listings_dir(listings_dir, label_prefix):
    """读一个 listings 目录，返回 {文件名: 记录}。任何异常都记 error。

    基线目录也走这里：基线读不出来必须 fail-closed，不能静默当空
    基线放行指纹变更（H-3）。
    """
    entries = {}
    if os.path.islink(listings_dir):
        error(f"{label_prefix}: listings 路径是符号链接，拒绝读取")
        return entries
    if not os.path.isdir(listings_dir):
        error(f"{label_prefix}: 找不到上架记录目录 {safe(listings_dir)}")
        return entries
    try:
        file_names = sorted(os.listdir(listings_dir))
    except OSError as e:
        error(f"{label_prefix}: 读取目录失败: {e}")
        return entries
    if len(file_names) > MAX_LISTINGS:
        error(f"{label_prefix}: 条目数 {len(file_names)} 超过上限 {MAX_LISTINGS}")
    for file_name in file_names:
        label = f"{label_prefix}/{safe(file_name)}"
        path = os.path.join(listings_dir, file_name)
        try:
            st = os.lstat(path)
        except OSError as e:
            error(f"{label}: 读取失败: {e}")
            continue
        if stat.S_ISLNK(st.st_mode):
            error(f"{label}: 是符号链接，上架记录只能是普通文件")
            continue
        if stat.S_ISDIR(st.st_mode):
            error(f"{label}: 是目录，上架记录只能是 <插件名>.json 文件")
            continue
        if not stat.S_ISREG(st.st_mode):
            error(f"{label}: 不是普通文件")
            continue
        if not file_name.endswith(".json") or file_name == ".json":
            error(f"{label}: 不是 <插件名>.json，上架记录文件名应为 <插件名>.json")
            continue
        try:
            with open(path, "rb") as f:
                raw = f.read(MAX_LISTING_FILE_BYTES + 1)
        except OSError as e:
            error(f"{label}: 读取失败: {e}")
            continue
        entry = parse_listing_bytes(raw, label)
        if entry is not None:
            entries[file_name] = entry
    return entries


def load_baseline_from_git(ref, repo_dir):
    """从 git 对象读基线 listings（H-3：-z 分隔，中文/空格名安全）。"""
    entries = {}
    if not GIT_SHA_RE.fullmatch(ref) or set(ref) == {"0"}:
        error(f"基线 ref 不是有效的提交 SHA: {safe(ref)}（拒绝按空基线放行）")
        return entries

    def git(*args):
        return subprocess.run(
            ["git", "-C", repo_dir, "-c", "core.quotePath=false", *args],
            capture_output=True, timeout=60,
        )

    try:
        probe = git("cat-file", "-e", f"{ref}^{{commit}}")
    except (OSError, subprocess.TimeoutExpired) as e:
        error(f"基线提交检查失败: {e}")
        return entries
    if probe.returncode != 0:
        error(f"基线提交 {ref[:12]} 在仓库中不存在（fetch-depth 不足？），拒绝按空基线放行")
        return entries
    try:
        listing = git("ls-tree", "-r", "-z", "--name-only", ref, "--", "plugins/listings")
    except (OSError, subprocess.TimeoutExpired) as e:
        error(f"基线 listings 列表读取失败: {e}")
        return entries
    if listing.returncode != 0:
        error(f"基线 listings 列表读取失败: {safe(listing.stderr.decode('utf-8', 'replace'))}")
        return entries
    paths = [p for p in listing.stdout.decode("utf-8", "surrogateescape").split("\0") if p]
    for path in paths:
        label = f"基线 {safe(path)}"
        rest = path[len("plugins/listings/"):] if path.startswith("plugins/listings/") else None
        if rest is None or "/" in rest or not rest.endswith(".json"):
            error(f"{label}: 基线 listings 下出现非 <插件名>.json 路径，拒绝按空基线放行")
            continue
        try:
            blob = git("show", f"{ref}:{path}")
        except (OSError, subprocess.TimeoutExpired) as e:
            error(f"{label}: 读取失败: {e}")
            continue
        if blob.returncode != 0:
            error(f"{label}: git show 失败，拒绝按空基线放行")
            continue
        entry = parse_listing_bytes(blob.stdout, label)
        if entry is not None:
            entries[rest] = entry
    return entries


# ---------------------------------------------------------------- 字段校验

def forbidden_display_chars(text):
    """控制符/格式控制符（双向、零宽、BOM 等）/行段分隔符。"""
    bad = []
    for ch in text:
        if unicodedata.category(ch) in ("Cc", "Cf", "Cs", "Zl", "Zp"):
            bad.append(ch)
    return bad


def name_problems(name):
    problems = []
    if name != unicodedata.normalize("NFC", name):
        problems.append("插件名不是 NFC 规范化形式（请勿用分解式字符拼写）")
    illegal = sorted(set(name) & ILLEGAL_NAME_CHARS)
    if illegal:
        problems.append(f"含文件名非法字符 {''.join(illegal)}（禁止 / \\ : * ? \" < > |）")
    bad = forbidden_display_chars(name)
    if bad:
        problems.append(
            "含控制符/双向或零宽等格式控制符 "
            + " ".join(f"U+{ord(c):04X}" for c in sorted(set(bad)))
        )
    if any(0xFE00 <= ord(c) <= 0xFE0F or 0xE0100 <= ord(c) <= 0xE01EF for c in name):
        problems.append("含变体选择符（易造视觉仿冒）")
    if name and unicodedata.category(name[0]) in ("Mn", "Me"):
        problems.append("以组合记号开头（易造视觉仿冒）")
    if name != name.strip():
        problems.append("首尾有空格")
    if name.endswith("."):
        problems.append("以点结尾（Windows 下会被截断）")
    if name.startswith("."):
        problems.append("以点开头（隐藏文件）")
    if name.split(".")[0].upper() in WINDOWS_RESERVED:
        problems.append("是 Windows 保留名")
    if len(name.encode("utf-8")) > 200:
        problems.append("文件名 UTF-8 字节数过长")
    return problems


def normalized_name_key(name):
    """仿冒重名比对键：NFC、casefold、同形字折叠、去空格与标点。"""
    folded = unicodedata.normalize("NFC", name).casefold()
    folded = "".join(CONFUSABLES.get(c, c) for c in folded)
    return "".join(
        c for c in folded
        if not c.isspace() and unicodedata.category(c)[0] not in ("P", "S", "C")
    )


def parse_download_url(url):
    """严格解析 GitHub Release 直链，返回 (owner, repo) 或 (None, 原因)。"""
    if len(url) > MAX_URL_LENGTH:
        return None, f"超过 {MAX_URL_LENGTH} 字上限"
    if any(c.isspace() or unicodedata.category(c) in ("Cc", "Cf") for c in url):
        return None, "含空白或控制符"
    if "\\" in url:
        return None, "含反斜杠"
    try:
        parts = urllib.parse.urlsplit(url)
    except ValueError:
        return None, "URL 解析失败"
    if parts.scheme != "https":
        return None, "必须是 https"
    if parts.netloc != "github.com":
        return None, "主机必须是 github.com（无用户信息/端口/子域名伪装）"
    if parts.query or parts.fragment:
        return None, "不许带 query/fragment"
    segments = parts.path.split("/")
    # ['', owner, repo, 'releases', 'download', tag, file]
    if len(segments) != 7 or segments[0] != "" \
            or segments[3] != "releases" or segments[4] != "download":
        return None, "路径必须是 /<owner>/<repo>/releases/download/<tag>/<file>.apk"
    owner, repo, tag, file_name = segments[1], segments[2], segments[5], segments[6]
    if not GITHUB_OWNER_RE.fullmatch(owner):
        return None, f"owner 段不合法 {safe(owner)}"
    if not GITHUB_REPO_RE.fullmatch(repo) or repo in (".", "..") or repo.endswith(".git"):
        return None, f"repo 段不合法 {safe(repo)}"
    for seg_label, seg in (("tag", tag), ("文件名", file_name)):
        if not seg:
            return None, f"{seg_label}段为空"
        try:
            decoded = urllib.parse.unquote(seg, errors="strict")
        except (ValueError, UnicodeDecodeError):
            return None, f"{seg_label}段百分号编码不合法"
        if "/" in decoded or "\\" in decoded or decoded in (".", "..") \
                or any(unicodedata.category(c) in ("Cc", "Cf") or c.isspace()
                       for c in decoded):
            return None, f"{seg_label}段解码后含 / \\ 空白或控制符"
        if "%" in urllib.parse.unquote(seg.replace("%25", "")):
            pass  # 双重编码只影响资产名匹配，不构成路径穿越，不单独拦截
    if not file_name.endswith(".apk"):
        return None, "文件名必须以小写 .apk 结尾"
    return (owner, repo), None



def repo_name_problem(owner, repo):
    """插件仓库命名规范校验，返回 None 或人话问题说明。

    规范格式 zynova-(作者名)-(名称)：全小写，只许 a-z、0-9、
    连字符；作者段 = 仓库 owner 小写；名称段为英文 kebab-case
    slug。作者段 official 保留给维护者官方插件。
    例：zynova-zzy89216-gif-zl2-home、zynova-alice-weather-home。
    """
    if (owner, repo) in LEGACY_REPO_ALLOWLIST:
        return None
    owner_l = owner.lower()
    prefix = f"zynova-{owner_l}-"
    hint = (f"请把插件仓库改名为 zynova-{owner_l}-<英文名称> 再上架"
            f"（全小写、只许 a-z/0-9/连字符，名称用英文 kebab-case，"
            f"如 zynova-{owner_l}-weather-home；插件显示名仍可中文。"
            f"GitHub 仓库改名在仓库 Settings 里改，旧链接会自动跳转，"
            f"改完把 downloadUrl/homepage 换成新仓库名再提 PR）")
    if repo.startswith("zynova-official-") and owner_l != MAINTAINER_OWNER:
        return ("仓库名作者段 official 保留给维护者官方插件，"
                "他人不得冒用。" + hint)
    if not repo.startswith(prefix):
        return (f"插件仓库名不符合命名规范 zynova-(作者名)-(名称)，"
                f"当前为 {safe(repo)}，作者段必须与仓库 owner "
                f"{safe(owner)} 的小写一致。" + hint)
    slug = repo[len(prefix):]
    if not PLUGIN_REPO_SLUG_RE.fullmatch(slug):
        return (f"插件仓库名名称段 {safe(slug)} 不合法：只能小写英文、"
                f"数字与连字符组成的 kebab-case，不用中文/空格/"
                f"下划线/大写。" + hint)
    return None


def https_url_problem(url):
    if len(url) > MAX_URL_LENGTH:
        return f"超过 {MAX_URL_LENGTH} 字上限"
    if any(c.isspace() or unicodedata.category(c) in ("Cc", "Cf") for c in url) \
            or "\\" in url:
        return "含空白、控制符或反斜杠"
    try:
        parts = urllib.parse.urlsplit(url)
        port = parts.port
    except ValueError:
        return "URL 解析失败"
    if parts.scheme != "https":
        return "必须是 https"
    if parts.username or parts.password:
        return "不许带用户信息"
    if port not in (None, 443):
        return "不许带非 443 端口"
    host = parts.hostname or ""
    if "." not in host or host.startswith(".") or host.endswith("."):
        return "主机名不合法"
    return None


def validate_entry(entry, file_name, repo_owner):
    """静态字段校验；返回 True 表示可进入下载核对阶段。"""
    label = f"plugins/listings/{safe(file_name)}"
    ok = True

    def fail(msg):
        nonlocal ok
        ok = False
        error(f"{label}: {msg}")

    unknown = sorted(set(entry) - ALL_FIELDS)
    if unknown:
        fail(f"有未知字段 {safe(', '.join(unknown))}（只允许 "
             f"{', '.join(sorted(ALL_FIELDS))}，拼写错误请修正）")
    for field, field_type in REQUIRED_FIELDS.items():
        value = entry.get(field)
        if value is None:
            fail(f"缺少必填字段 {field}")
        elif isinstance(value, bool) or not isinstance(value, field_type):
            fail(f"字段 {field} 类型应为 {field_type.__name__}，实际为 "
                 f"{type(value).__name__}: {safe(value, 60)}")
        elif isinstance(value, str) and not value.strip():
            fail(f"必填字段 {field} 不能为空")
    for field, field_type in OPTIONAL_FIELDS.items():
        value = entry.get(field)
        if value is not None and not isinstance(value, field_type):
            fail(f"字段 {field} 类型应为 {field_type.__name__}，实际为 "
                 f"{type(value).__name__}: {safe(value, 60)}")

    def text(field):
        value = entry.get(field)
        return value if isinstance(value, str) else None

    name = text("name")
    if name:
        if len(name) > MAX_NAME_LENGTH:
            fail(f"name 超过 {MAX_NAME_LENGTH} 字上限（{len(name)} 字）")
        for problem in name_problems(name):
            fail(f"插件名{safe(name)} {problem}，请改名后再上架")
        expected = file_name[: -len(".json")]
        if name != expected:
            fail(f"文件名与 name 字段不一致（文件名应为 {safe(name)}.json）")
        author = text("author") or ""
        lowered = name.casefold()
        if ("官方" in name or "official" in lowered) \
                and repo_owner and author != repo_owner:
            fail("插件名含「官方/official」但作者不是仓库维护者，疑似冒充官方")
    for field, limit in (("description", MAX_DESCRIPTION_LENGTH),
                         ("author", MAX_AUTHOR_LENGTH)):
        value = text(field)
        if value:
            if len(value) > limit:
                fail(f"{field} 超过 {limit} 字上限（{len(value)} 字）")
            bad = forbidden_display_chars(value)
            if bad:
                fail(f"{field} 含控制符/双向或零宽等格式控制符 "
                     + " ".join(f"U+{ord(c):04X}" for c in sorted(set(bad))))
    author = text("author")
    if author and author != author.strip():
        fail("author 首尾有空格")

    package = text("packageName")
    if package and not PACKAGE_RE.fullmatch(package):
        fail(f"包名格式不合法 {safe(package)}")
    version_name = text("versionName")
    if version_name:
        if len(version_name) > MAX_VERSION_NAME_LENGTH:
            fail(f"versionName 超过 {MAX_VERSION_NAME_LENGTH} 字上限")
        if not VERSION_RE.fullmatch(version_name):
            fail(f"versionName 格式不合法 {safe(version_name)}")
    version_code = entry.get("versionCode")
    if isinstance(version_code, int) and not isinstance(version_code, bool):
        if not 1 <= version_code <= MAX_VERSION_CODE:
            fail(f"versionCode 必须在 1~{MAX_VERSION_CODE} 之间，实际 {version_code}")
    fingerprint = text("certSha256")
    if fingerprint and not FINGERPRINT_RE.fullmatch(fingerprint):
        fail("certSha256 应为冒号分隔的 32 字节十六进制指纹（无首尾空白）")

    download_url = text("downloadUrl")
    if download_url:
        parsed_repo, problem = parse_download_url(download_url)
        if problem:
            fail(f"downloadUrl 只允许 GitHub Release 直链"
                 f"（https://github.com/<owner>/<repo>/releases/download/<tag>/<file>.apk）："
                 f"{problem}，实际为 {safe(download_url)}")
        elif parsed_repo:
            owner_seg, repo_seg = parsed_repo
            if (owner_seg, repo_seg) in LEGACY_REPO_ALLOWLIST:
                warn(f"{label}: 仓库 {repo_seg} 为命名规范发布前的历史"
                     f"存量，建议迁移改名为 "
                     f"zynova-{owner_seg.lower()}-sample 后同步更新"
                     f"本记录 downloadUrl/homepage（改名走身份变更标签）")
            else:
                name_problem = repo_name_problem(owner_seg, repo_seg)
                if name_problem:
                    fail(name_problem)
    for field in ("homepage", "iconUrl"):
        value = text(field)
        if value:
            problem = https_url_problem(value)
            if problem:
                fail(f"{field} 不合法：{problem}，实际为 {safe(value)}")
    if text("iconUrl"):
        warn(f"{label}: iconUrl 当前客户端不展示，填了也不会显示（字段保留待客户端支持）")
    return ok


# ---------------------------------------------------------------- 基线比对

def entry_text(entry, field):
    value = entry.get(field) if isinstance(entry, dict) else None
    return value if isinstance(value, str) else None


def compare_with_baseline(current, baseline, allow_cert, allow_identity,
                          pr_author, repo_owner):
    """身份/指纹变更拦截（M-17/M-18）。返回需要下载核对的文件名集合。"""
    cert_changes = {}      # 条目键 -> [说明]
    identity_changes = {}  # 条目键 -> [说明]

    def add(bucket, key, msg):
        bucket.setdefault(key, []).append(msg)

    base_by_package = {}
    for file_name, entry in baseline.items():
        pkg = entry_text(entry, "packageName")
        if pkg:
            base_by_package.setdefault(pkg.casefold(), (file_name, entry))
        else:
            error(f"基线 plugins/listings/{safe(file_name)}: 缺少合法 packageName，"
                  "无法做身份比对，拒绝放行")
    current_packages = {
        (entry_text(e, "packageName") or "").casefold()
        for e in current.values() if entry_text(e, "packageName")
    }

    def check_against_base(key, entry, base_entry, base_file_name, renamed):
        pkg = entry_text(entry, "packageName")
        base_pkg = entry_text(base_entry, "packageName")
        if pkg != base_pkg:
            add(identity_changes, key,
                f"包名由 {safe(base_pkg)} 改为 {safe(pkg)}（换身份）")
        if entry_text(entry, "author") != entry_text(base_entry, "author"):
            add(identity_changes, key,
                f"author 由 {safe(entry_text(base_entry, 'author'))} 改为 "
                f"{safe(entry_text(entry, 'author'))}")
        cur_repo, _ = parse_download_url(entry_text(entry, "downloadUrl") or "")
        base_repo, _ = parse_download_url(entry_text(base_entry, "downloadUrl") or "")
        if cur_repo != base_repo:
            add(identity_changes, key,
                f"downloadUrl 仓库由 {safe(base_repo)} 改为 {safe(cur_repo)}")
        cur_code, base_code = entry.get("versionCode"), base_entry.get("versionCode")
        if isinstance(cur_code, int) and isinstance(base_code, int):
            if cur_code < base_code:
                add(identity_changes, key,
                    f"versionCode 由 {base_code} 降级为 {cur_code}")
            elif cur_code == base_code and not renamed \
                    and entry_text(entry, "downloadUrl") != entry_text(base_entry, "downloadUrl"):
                add(identity_changes, key,
                    "versionCode 未递增却更换 downloadUrl（同版本换包）；"
                    "更新版本请递增 versionCode")
        if normalize_fingerprint(entry_text(entry, "certSha256")) \
                != normalize_fingerprint(entry_text(base_entry, "certSha256")):
            add(cert_changes, key,
                f"{safe(pkg or base_pkg)}: 已有条目的签名指纹发生变化"
                "（换签名必须在 PR 中显式说明原因，维护者确认后加 "
                "cert-change-approved 标签才放行）")
        if pr_author and entry != base_entry:
            base_author = entry_text(base_entry, "author")
            if base_author and pr_author not in (base_author, repo_owner):
                add(identity_changes, key,
                    f"PR 作者 {safe(pr_author)} 不是条目作者 {safe(base_author)}，"
                    "却在修改已有条目")

    for file_name, entry in current.items():
        base_entry = baseline.get(file_name)
        if base_entry is not None:
            check_against_base(file_name, entry, base_entry, file_name, renamed=False)
            continue
        pkg = entry_text(entry, "packageName")
        renamed_from = base_by_package.get(pkg.casefold()) if pkg else None
        if renamed_from and renamed_from[0] not in current:
            add(identity_changes, file_name,
                f"条目改名：{safe(renamed_from[0])} -> {safe(file_name)}（同包名删旧加新）")
            check_against_base(file_name, entry, renamed_from[1],
                               renamed_from[0], renamed=True)
        elif pr_author and repo_owner and pr_author != repo_owner:
            author = entry_text(entry, "author")
            if author and author != pr_author:
                warn(f"plugins/listings/{safe(file_name)}: 新条目 author "
                     f"{safe(author)} 与 PR 作者 {safe(pr_author)} 不一致，"
                     "请维护者核对作者身份")

    for file_name, base_entry in baseline.items():
        if file_name in current:
            continue
        pkg = entry_text(base_entry, "packageName")
        if pkg and pkg.casefold() in current_packages:
            continue  # 改名，已在上面处理
        base_author = entry_text(base_entry, "author")
        if pr_author:
            if pr_author not in (base_author, repo_owner):
                add(identity_changes, file_name,
                    f"删除他人条目 {safe(file_name)}（作者 {safe(base_author)}，"
                    f"PR 作者 {safe(pr_author)}）")
        else:
            add(identity_changes, file_name,
                f"删除已有条目 {safe(file_name)}（无 PR 标签机制的场合需维护者"
                "手动 workflow_dispatch 放行确认）")

    for bucket, allowed, label_name, kind in (
        (cert_changes, allow_cert, "cert-change-approved", "签名指纹变更"),
        (identity_changes, allow_identity, "identity-change-approved", "身份变更"),
    ):
        for key, messages in bucket.items():
            for msg in messages:
                if allowed and len(bucket) == 1:
                    warn(f"{msg}，已由维护者标签 {label_name} 放行")
                elif allowed:
                    error(f"{msg}；标签 {label_name} 一次只放行一条，"
                          f"本次有 {len(bucket)} 条{kind}，请拆分 PR")
                else:
                    error(f"{msg}；{kind}需维护者评审后加 {label_name} 标签才放行"
                          "（新 push 后标签自动失效，须重新评审再加）")

    changed = set()
    for file_name, entry in current.items():
        if baseline.get(file_name) != entry:
            changed.add(file_name)
    return changed


def check_changed_files_scope(allow_identity):
    """PR 变更范围强制（M-17「只改自己文件」）：动 listings 就只能动它。"""
    path = os.environ.get("PLUGIN_CHANGED_FILES_FILE")
    if not path:
        return
    try:
        with open(path, encoding="utf-8") as f:
            changed = json.load(f)
    except (OSError, json.JSONDecodeError) as e:
        error(f"变更文件列表读取失败，拒绝放行: {e}")
        return
    if not isinstance(changed, list):
        error("变更文件列表格式错误，拒绝放行")
        return
    items = []
    for item in changed:
        if isinstance(item, dict) and isinstance(item.get("filename"), str):
            items.append(item)
    listing_items = [i for i in items
                     if i["filename"].startswith("plugins/listings/")]
    if not listing_items:
        return
    others = [i["filename"] for i in items
              if not i["filename"].startswith("plugins/listings/")]
    if others:
        error("工坊上架 PR 只能改 plugins/listings/ 下自己的记录文件，"
              f"本次还改了: {safe(', '.join(others[:10]))}"
              "（校验脚本/workflow/文档改动请拆单独 PR，防借上架 PR 篡改校验）")
    if len(listing_items) > 1:
        statuses = sorted(i.get("status", "") for i in listing_items)
        is_rename = len(listing_items) == 2 and statuses in (
            ["added", "removed"], ["renamed"], ["modified", "renamed"])
        if is_rename and allow_identity:
            warn("本次为改名（删旧+加新），已由 identity-change-approved 标签放行")
        else:
            error(f"一次 PR 最多改一个上架记录文件，本次改了 {len(listing_items)} 个: "
                  f"{safe(', '.join(i['filename'] for i in listing_items[:10]))}"
                  "（改名删旧+加新需维护者加 identity-change-approved 标签；"
                  "更新多个插件请拆 PR）")


# ---------------------------------------------------------------- 网络与 APK

class ValidatingRedirectHandler(urllib.request.HTTPRedirectHandler):
    """重定向只许 https 且目标主机在白名单内，防 302 降级/偷换。"""

    def redirect_request(self, req, fp, code, msg, headers, newurl):
        parts = urllib.parse.urlsplit(newurl)
        if parts.scheme != "https" or parts.hostname not in REDIRECT_HOSTS:
            raise urllib.error.HTTPError(
                newurl, code,
                f"重定向到不允许的目标 {safe(newurl)}", headers, fp)
        return super().redirect_request(req, fp, code, msg, headers, newurl)


_OPENER = urllib.request.build_opener(ValidatingRedirectHandler())


def http_probe(url):
    """直链可达性：先 HEAD，服务器不支持时用 Range GET 兜底。"""
    for method, headers in (("HEAD", {}), ("GET", {"Range": "bytes=0-0"})):
        req = urllib.request.Request(
            url, method=method, headers={"User-Agent": USER_AGENT, **headers})
        try:
            with _OPENER.open(req, timeout=PROBE_TIMEOUT_SECONDS) as resp:
                return resp.status
        except urllib.error.HTTPError as e:
            if method == "HEAD" and e.code in (403, 405, 501):
                continue
            return e.code
        except Exception as e:  # noqa: BLE001 - 网络异常统一汇报
            if method == "GET":
                warn(f"直链探测异常 {safe(url)}: {safe(str(e))}")
            continue
    return None


def download_apk(url, dest, max_bytes):
    """流式下载，字节上限 + 总时长上限（防慢滴挂满 job，M-22）。"""
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    total = 0
    deadline = time.monotonic() + DOWNLOAD_DEADLINE_SECONDS
    with _OPENER.open(req, timeout=60) as resp, open(dest, "wb") as out:
        if resp.status != 200:
            raise ValueError(f"HTTP 状态 {resp.status}")
        while True:
            if time.monotonic() > deadline:
                raise ValueError(f"下载超过 {DOWNLOAD_DEADLINE_SECONDS} 秒上限")
            chunk = resp.read(1024 * 256)
            if not chunk:
                break
            total += len(chunk)
            if total > max_bytes:
                raise ValueError(f"APK 超过大小上限 {max_bytes // (1024 * 1024)}MB")
            out.write(chunk)
    if total == 0:
        raise ValueError("下载到的文件为空")
    return total


def find_android_tool(name):
    found = shutil.which(name)
    if found:
        return found
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk:
        return None
    build_tools = os.path.join(sdk, "build-tools")
    if not os.path.isdir(build_tools):
        return None
    for version in sorted(os.listdir(build_tools), reverse=True):
        candidate = os.path.join(build_tools, version, name)
        if os.path.isfile(candidate):
            return candidate
    return None


def run_tool(argv):
    try:
        return subprocess.run(argv, capture_output=True, text=True, timeout=120)
    except (OSError, subprocess.TimeoutExpired) as e:
        return e


def apk_badging(apk_path):
    """返回 (dict{package,version_code,version_name,declares_extension},
    错误说明, 是否工具缺失)。fail-closed 由调用方决定。

    M-13：除包名外一并核对 versionCode/versionName 与记录一致，
    并从 AndroidManifest.xml 确认声明了插件 EXTENSION action 与
    API_VERSION meta-data（aapt dump xmltree 输出里查字符串）。
    """
    found_any = False
    failures = []
    for tool_name in ("aapt2", "aapt"):
        tool = find_android_tool(tool_name)
        if not tool:
            continue
        found_any = True
        proc = run_tool([tool, "dump", "badging", apk_path])
        if isinstance(proc, Exception):
            failures.append(f"{tool_name} 执行失败: {proc}")
            continue
        match = re.search(
            r"package: name='([^']+)' versionCode='([^']*)' versionName='([^']*)'",
            proc.stdout)
        if proc.returncode != 0 or not match:
            failures.append(
                f"{tool_name} 退出码 {proc.returncode}，输出无法解析包名/版本: "
                f"{safe((proc.stderr or proc.stdout).strip(), 200)}")
            continue
        # aapt2: dump xmltree <apk> --file AndroidManifest.xml
        # aapt : dump xmltree <apk> AndroidManifest.xml
        xml_args = [tool, "dump", "xmltree", apk_path]
        if tool_name == "aapt2":
            xml_args += ["--file", "AndroidManifest.xml"]
        else:
            xml_args += ["AndroidManifest.xml"]
        xml = run_tool(xml_args)
        if isinstance(xml, Exception) or xml.returncode != 0:
            failures.append(f"{tool_name} 读取 AndroidManifest.xml 失败")
            continue
        declares = ("com.zynova.plugin.EXTENSION" in xml.stdout
                    and "com.zynova.plugin.API_VERSION" in xml.stdout)
        try:
            version_code = int(match.group(2))
        except ValueError:
            failures.append(f"{tool_name} versionCode 不是整数: {match.group(2)}")
            continue
        return {
            "package": match.group(1),
            "version_code": version_code,
            "version_name": match.group(3),
            "declares_extension": declares,
        }, None, False
    if not found_any:
        return None, "未找到 aapt2/aapt，无法核对包名/版本", True
    return None, "；".join(failures), False


def apk_cert_sha256_set(apk_path):
    """返回 (签名者指纹集合, 错误说明, 是否工具缺失)。"""
    tool = find_android_tool("apksigner")
    if not tool:
        return None, "未找到 apksigner，无法核对签名指纹", True
    proc = run_tool([tool, "verify", "--print-certs", apk_path])
    if isinstance(proc, Exception):
        return None, f"apksigner 执行失败: {proc}", False
    digests = {d.upper() for d in
               re.findall(r"SHA-256 digest:\s*([0-9a-fA-F]{64})", proc.stdout)}
    if proc.returncode != 0:
        return None, (f"apksigner 退出码 {proc.returncode}（未签名/损坏/非 APK？）: "
                      f"{safe((proc.stderr or proc.stdout).strip(), 200)}"), False
    if not digests:
        return None, "apksigner 输出中解析不到 SHA-256 指纹", False
    return digests, None, False


def check_entry_network(entry, file_name, max_apk_bytes, budget):
    """下载 APK 并核对包名与指纹。budget 为 [剩余总字节]，原地扣减。"""
    label = f"plugins/listings/{safe(file_name)}"
    download_url = entry["downloadUrl"]
    status = http_probe(download_url)
    if status is None or status >= 400:
        error(f"{label}: 下载直链不可达（状态 {status}）{safe(download_url)}")
        return
    print(f"OK: {label} 直链可达（{status}）")
    allowed = min(max_apk_bytes, budget[0])
    if allowed <= 0:
        error(f"{label}: 本次校验下载总字节已达上限，拒绝继续下载（M-22）")
        return
    with tempfile.TemporaryDirectory() as tmp:
        apk_path = os.path.join(tmp, "plugin.apk")
        try:
            size = download_apk(download_url, apk_path, allowed)
        except Exception as e:  # noqa: BLE001
            error(f"{label}: APK 下载失败 {safe(str(e))}")
            return
        budget[0] -= size
        print(f"OK: {label} APK 已下载（{size} 字节）")

        allow_missing = env_flag("PLUGIN_INDEX_ALLOW_MISSING_TOOLS")
        badging, problem, missing = apk_badging(apk_path)
        if problem:
            if missing and allow_missing:
                warn(f"{label}: {problem}（本地宽松模式跳过，CI 不得如此）")
            else:
                error(f"{label}: 包名/版本核对失败（fail-closed）: {problem}")
        else:
            if badging["package"] != entry.get("packageName"):
                error(f"{label}: APK 包名 {safe(badging['package'])} 与记录 "
                      f"{safe(entry.get('packageName'))} 不一致")
            elif badging["version_code"] != entry.get("versionCode"):
                error(f"{label}: APK versionCode {badging['version_code']} 与记录 "
                      f"{entry.get('versionCode')} 不一致（M-13 钉版本）")
            elif badging["version_name"] != entry.get("versionName"):
                error(f"{label}: APK versionName {safe(badging['version_name'])} 与记录 "
                      f"{safe(entry.get('versionName'))} 不一致（M-13 钉版本）")
            elif not badging["declares_extension"]:
                error(f"{label}: APK 未声明 com.zynova.plugin.EXTENSION / "
                      f"API_VERSION，不是 ZyNova 插件（M-13）")
            else:
                print(f"OK: {label} 包名/版本/插件声明一致")

        actual_certs, problem, missing = apk_cert_sha256_set(apk_path)
        if problem:
            if missing and allow_missing:
                warn(f"{label}: {problem}（本地宽松模式跳过，CI 不得如此）")
            else:
                error(f"{label}: 签名指纹核对失败（fail-closed）: {problem}")
        elif actual_certs != {normalize_fingerprint(entry.get("certSha256"))}:
            error(f"{label}: APK 签名者指纹集合与记录 certSha256 不一致"
                  f"（APK 有 {len(actual_certs)} 个签名者，记录只能对应唯一签名者）")
        else:
            print(f"OK: {label} 签名指纹一致")


# ---------------------------------------------------------------- 主流程

def main():
    listings_dir = os.path.normpath(
        os.environ.get("PLUGIN_LISTINGS_DIR") or DEFAULT_LISTINGS_DIR)
    repo_owner = os.environ.get("PLUGIN_REPO_OWNER", "")
    pr_author = os.environ.get("PLUGIN_PR_AUTHOR", "")
    allow_cert = env_flag("PLUGIN_INDEX_ALLOW_CERT_CHANGE")
    allow_identity = env_flag("PLUGIN_INDEX_ALLOW_IDENTITY_CHANGE")

    current = load_listings_dir(listings_dir, "plugins/listings")
    static_ok = {}
    for file_name, entry in current.items():
        static_ok[file_name] = validate_entry(entry, file_name, repo_owner)

    # 包名重复（casefold）与仿冒重名（规范化键）
    seen_packages = {}
    seen_name_keys = {}
    for file_name, entry in current.items():
        package = entry_text(entry, "packageName")
        if package:
            key = package.casefold()
            if key in seen_packages:
                error(f"plugins/listings/{safe(file_name)}: 包名与 "
                      f"{safe(seen_packages[key])} 重复（casefold 后相同）: {safe(package)}")
                static_ok[file_name] = False
            else:
                seen_packages[key] = file_name
        name = entry_text(entry, "name")
        if name:
            key = normalized_name_key(name)
            if key and key in seen_name_keys and seen_name_keys[key] != file_name:
                error(f"plugins/listings/{safe(file_name)}: 插件名 {safe(name)} 与 "
                      f"{safe(seen_name_keys[key])} 规范化后重名（去空格标点/casefold/"
                      "同形字折叠），疑似仿冒，请改名")
                static_ok[file_name] = False
            elif key:
                seen_name_keys[key] = file_name

    # 基线：目录或 git 对象二选一；都没给 = 无基线全量模式（本地/手动审计）
    baseline = None
    base_dir = os.environ.get("PLUGIN_LISTINGS_BASE_DIR")
    base_ref = os.environ.get("PLUGIN_BASE_GIT_REF")
    if base_dir:
        baseline = load_listings_dir(os.path.normpath(base_dir), "基线 plugins/listings")
    elif base_ref:
        repo_dir = os.environ.get("PLUGIN_REPO_DIR") or os.getcwd()
        baseline = load_baseline_from_git(base_ref.strip(), repo_dir)

    if baseline is not None:
        changed = compare_with_baseline(
            current, baseline, allow_cert, allow_identity, pr_author, repo_owner)
    else:
        print("提示: 未提供基线（PLUGIN_LISTINGS_BASE_DIR / PLUGIN_BASE_GIT_REF），"
              "跳过身份/指纹变更比对，按全量下载核对处理")
        changed = set(current)
    check_changed_files_scope(allow_identity)

    skip_network = env_flag("PLUGIN_INDEX_SKIP_NETWORK")
    download_all = env_flag("PLUGIN_INDEX_DOWNLOAD_ALL")
    to_download = sorted(current) if download_all else sorted(changed)
    if not skip_network:
        if not download_all and len(to_download) > MAX_CHANGED_DOWNLOADS:
            error(f"本次变更条目 {len(to_download)} 个，超过单次下载核对上限 "
                  f"{MAX_CHANGED_DOWNLOADS}（M-22），请拆分 PR 或手动全量审计")
            to_download = to_download[:MAX_CHANGED_DOWNLOADS]
        max_apk_bytes = env_int("PLUGIN_INDEX_MAX_APK_MB", 200) * 1024 * 1024
        budget = [env_int("PLUGIN_INDEX_MAX_TOTAL_MB", 1024) * 1024 * 1024]
        for file_name in to_download:
            if not static_ok.get(file_name):
                print(f"跳过下载核对（静态校验未通过）: plugins/listings/{safe(file_name)}")
                continue
            check_entry_network(current[file_name], file_name, max_apk_bytes, budget)
        unchanged = len(current) - len(set(to_download) & set(current))
        if unchanged > 0 and not download_all:
            print(f"提示: {unchanged} 条未变更记录未重新下载核对（M-22 只下载变更条目；"
                  "全量审计用 workflow_dispatch）")

    print(f"\n共 {len(current)} 条插件记录，{len(errors)} 个错误，{len(warnings)} 个警告")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
