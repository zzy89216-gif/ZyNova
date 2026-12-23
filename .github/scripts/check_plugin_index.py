#!/usr/bin/env python3
r"""校验 plugins/listings/ 下的插件工坊上架记录（一个插件一个 JSON）。

每个文件名为 <插件名>.json，内容为单条上架记录。检查项：
- listings/ 下只有 .json 文件（无子目录、无其他文件），每个都是合法 JSON 对象
- 文件名（去掉 .json）必须与记录内 name 字段完全一致；
  插件名禁止包含 / \ : * ? " < > | 等文件名非法字符，含则报错提示改名
- 每条记录必填字段齐全、类型正确
- 包名格式合法且不重复
- versionName 格式、versionCode 为正整数
- downloadUrl / iconUrl / homepage 为 https
- certSha256 为 32 字节冒号分隔十六进制指纹
- 下载直链域名限制：只允许 GitHub Release 直链
  （github.com/<owner>/<repo>/releases/download/...），防网盘跳转与偷换
- 已有条目指纹变更拦截：与基线比对（PLUGIN_LISTINGS_BASE_DIR 为基线
  listings 目录；过渡期也认旧格式 PLUGIN_INDEX_BASE_FILE 的 index.json），
  同包名 certSha256 变化默认报错；维护者确认换签名后给 PR 加
  cert-change-approved 标签（PLUGIN_INDEX_ALLOW_CERT_CHANGE=1）才放行
- 下载直链可达（HEAD，失败时用带 Range 的 GET 兜底）
- 下载 APK 后核对包名（aapt2/aapt dump badging）与签名指纹
  （apksigner verify --print-certs）与记录一致

环境变量：
- PLUGIN_INDEX_SKIP_NETWORK=1 时跳过直链可达与 APK 下载核对（本地自查用）。
- PLUGIN_INDEX_MAX_APK_MB 限制下载的 APK 大小上限（默认 200）。

退出码 0 = 全部通过；1 = 有校验失败。
"""

import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.error
import urllib.request

LISTINGS_DIR = os.path.join(os.path.dirname(__file__), "..", "..", "plugins", "listings")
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
PACKAGE_RE = re.compile(r"^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$")
VERSION_RE = re.compile(r"^[0-9]+(\.[0-9]+)*([\-+][0-9A-Za-z.\-]+)?$")
FINGERPRINT_RE = re.compile(r"^([0-9A-Fa-f]{2}:){31}[0-9A-Fa-f]{2}$")
USER_AGENT = "ZyNova-Plugin-Listing-Check/1.0"
# 下载直链只允许 GitHub Release 资产，上架记录与 APK 不能被第三方托管偷换
DOWNLOAD_URL_RE = re.compile(
    r"^https://github\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"
    r"/releases/download/[^/\s]+/[^\s]+\.apk$"
)
ILLEGAL_NAME_CHARS = set('/\\:*?"<>|') | {chr(c) for c in range(0x20)}
MAX_NAME_LENGTH = 40
MAX_DESCRIPTION_LENGTH = 120
MAX_AUTHOR_LENGTH = 40

errors = []
warnings = []


def error(msg):
    errors.append(msg)
    print(f"ERROR: {msg}")


def warn(msg):
    warnings.append(msg)
    print(f"WARN: {msg}")


def normalize_fingerprint(fp):
    return fp.replace(":", "").replace(" ", "").upper()


def http_probe(url):
    """直链可达性：先 HEAD，服务器不支持时用 Range GET 兜底。返回状态码或 None。"""
    for method, headers in (
        ("HEAD", {}),
        ("GET", {"Range": "bytes=0-0"}),
    ):
        req = urllib.request.Request(
            url, method=method, headers={"User-Agent": USER_AGENT, **headers}
        )
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                return resp.status
        except urllib.error.HTTPError as e:
            if method == "HEAD" and e.code in (403, 405, 501):
                continue
            return e.code
        except Exception as e:  # noqa: BLE001 - 网络异常统一汇报
            if method == "GET":
                warn(f"直链探测异常 {url}: {e}")
            continue
    return None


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


def download_apk(url, dest, max_bytes):
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    total = 0
    with urllib.request.urlopen(req, timeout=120) as resp, open(dest, "wb") as out:
        while True:
            chunk = resp.read(1024 * 256)
            if not chunk:
                break
            total += len(chunk)
            if total > max_bytes:
                raise ValueError(f"APK 超过大小上限 {max_bytes // (1024 * 1024)}MB")
            out.write(chunk)
    return total


def apk_package_name(apk_path):
    for tool_name in ("aapt2", "aapt"):
        tool = find_android_tool(tool_name)
        if not tool:
            continue
        proc = subprocess.run(
            [tool, "dump", "badging", apk_path],
            capture_output=True, text=True, timeout=120,
        )
        match = re.search(r"package: name='([^']+)'", proc.stdout)
        if match:
            return match.group(1)
    return None


def apk_cert_sha256(apk_path):
    tool = find_android_tool("apksigner")
    if not tool:
        return None
    proc = subprocess.run(
        [tool, "verify", "--print-certs", apk_path],
        capture_output=True, text=True, timeout=120,
    )
    match = re.search(r"SHA-256 digest:\s*([0-9a-fA-F]+)", proc.stdout)
    if match:
        return match.group(1).upper()
    return None


def check_entry(entry, label, seen_packages, skip_network, max_apk_bytes):
    if not isinstance(entry, dict):
        error(f"{label} 不是对象")
        return
    name = entry.get("name")
    if name:
        label = f"{label} {name}"

    for field, field_type in REQUIRED_FIELDS.items():
        value = entry.get(field)
        if value is None or (isinstance(value, str) and not value.strip()):
            error(f"{label}: 缺少必填字段 {field}")
        elif not isinstance(value, field_type) or isinstance(value, bool):
            error(f"{label}: 字段 {field} 类型应为 {field_type.__name__}")
    for field, field_type in OPTIONAL_FIELDS.items():
        value = entry.get(field)
        if value is not None and not isinstance(value, field_type):
            error(f"{label}: 字段 {field} 类型应为 {field_type.__name__}")

    package = entry.get("packageName", "")
    if isinstance(package, str) and package:
        if not PACKAGE_RE.match(package):
            error(f"{label}: 包名格式不合法 {package}")
        if package in seen_packages:
            error(f"{label}: 包名重复 {package}")
        seen_packages.add(package)

    version_name = entry.get("versionName", "")
    if isinstance(version_name, str) and version_name and not VERSION_RE.match(version_name):
        error(f"{label}: versionName 格式不合法 {version_name}")
    version_code = entry.get("versionCode")
    if isinstance(version_code, int) and version_code <= 0:
        error(f"{label}: versionCode 必须为正整数")

    fingerprint = entry.get("certSha256", "")
    if isinstance(fingerprint, str) and fingerprint and not FINGERPRINT_RE.match(fingerprint.strip()):
        error(f"{label}: certSha256 应为冒号分隔的 32 字节十六进制指纹")

    for field in ("downloadUrl", "iconUrl", "homepage"):
        value = entry.get(field)
        if isinstance(value, str) and value and not value.startswith("https://"):
            error(f"{label}: {field} 必须为 https 直链")

    download_url_value = entry.get("downloadUrl", "")
    if isinstance(download_url_value, str) and download_url_value:
        if not DOWNLOAD_URL_RE.match(download_url_value):
            error(
                f"{label}: downloadUrl 只允许 GitHub Release 直链 "
                f"(https://github.com/<owner>/<repo>/releases/download/<tag>/<file>.apk)，"
                f"实际为 {download_url_value}"
            )

    for field, limit in (
        ("name", MAX_NAME_LENGTH),
        ("description", MAX_DESCRIPTION_LENGTH),
        ("author", MAX_AUTHOR_LENGTH),
    ):
        value = entry.get(field)
        if isinstance(value, str) and len(value) > limit:
            error(f"{label}: {field} 超过 {limit} 字上限")

    if skip_network:
        return
    download_url = entry.get("downloadUrl", "")
    if not isinstance(download_url, str) or not download_url.startswith("https://"):
        return

    status = http_probe(download_url)
    if status is None or status >= 400:
        error(f"{label}: 下载直链不可达（状态 {status}）{download_url}")
        return
    print(f"OK: {label} 直链可达（{status}）")

    with tempfile.TemporaryDirectory() as tmp:
        apk_path = os.path.join(tmp, "plugin.apk")
        try:
            size = download_apk(download_url, apk_path, max_apk_bytes)
        except Exception as e:  # noqa: BLE001
            error(f"{label}: APK 下载失败 {e}")
            return
        print(f"OK: {label} APK 已下载（{size} 字节）")

        actual_package = apk_package_name(apk_path)
        if actual_package is None:
            warn(f"{label}: 未找到 aapt2/aapt，跳过包名核对")
        elif actual_package != package:
            error(f"{label}: APK 包名 {actual_package} 与记录 {package} 不一致")
        else:
            print(f"OK: {label} 包名一致")

        actual_cert = apk_cert_sha256(apk_path)
        if actual_cert is None:
            warn(f"{label}: 未找到 apksigner 或无法读取签名，跳过指纹核对")
        elif actual_cert != normalize_fingerprint(fingerprint):
            error(f"{label}: APK 签名指纹与记录 certSha256 不一致")
        else:
            print(f"OK: {label} 签名指纹一致")


def load_baseline_certs():
    """基线指纹表：优先基线 listings 目录，过渡期兼容旧 index.json。"""
    base_certs = {}
    base_dir = os.environ.get("PLUGIN_LISTINGS_BASE_DIR")
    if base_dir and os.path.isdir(base_dir):
        for file_name in sorted(os.listdir(base_dir)):
            if not file_name.endswith(".json"):
                continue
            try:
                with open(os.path.join(base_dir, file_name), encoding="utf-8") as f:
                    entry = json.load(f)
                if isinstance(entry, dict) and entry.get("packageName"):
                    base_certs[entry["packageName"]] = normalize_fingerprint(
                        entry.get("certSha256", "")
                    )
            except (OSError, json.JSONDecodeError) as e:
                warn(f"基线记录 {file_name} 读取失败，跳过: {e}")
    base_file = os.environ.get("PLUGIN_INDEX_BASE_FILE")
    if base_file and os.path.isfile(base_file):
        try:
            with open(base_file, encoding="utf-8") as f:
                base_data = json.load(f)
            for entry in base_data.get("plugins", []):
                if isinstance(entry, dict) and entry.get("packageName"):
                    base_certs.setdefault(
                        entry["packageName"],
                        normalize_fingerprint(entry.get("certSha256", "")),
                    )
        except (OSError, json.JSONDecodeError) as e:
            warn(f"基线旧索引读取失败，跳过: {e}")
    return base_certs


def main():
    listings_dir = os.path.normpath(LISTINGS_DIR)
    if not os.path.isdir(listings_dir):
        error(f"找不到上架记录目录 {listings_dir}")
        return 1

    entries = []  # (文件名, 记录)
    for file_name in sorted(os.listdir(listings_dir)):
        path = os.path.join(listings_dir, file_name)
        if os.path.isdir(path):
            error(f"plugins/listings/{file_name} 是目录，上架记录只能是 <插件名>.json 文件")
            continue
        if not file_name.endswith(".json"):
            error(f"plugins/listings/{file_name} 不是 .json，上架记录文件名应为 <插件名>.json")
            continue
        try:
            with open(path, encoding="utf-8") as f:
                entry = json.load(f)
        except json.JSONDecodeError as e:
            error(f"plugins/listings/{file_name} 不是合法 JSON: {e}")
            continue
        if not isinstance(entry, dict):
            error(f"plugins/listings/{file_name} 顶层必须是对象（单条上架记录）")
            continue
        expected_name = file_name[: -len(".json")]
        entry_name = entry.get("name")
        if isinstance(entry_name, str) and entry_name:
            illegal = sorted(set(entry_name) & ILLEGAL_NAME_CHARS)
            if illegal:
                error(
                    f"plugins/listings/{file_name}: 插件名含文件名非法字符 "
                    f"{''.join(illegal)}，请改名后再上架"
                    "（禁止 / \\ : * ? \" < > | 与控制字符）"
                )
            if entry_name != expected_name:
                error(
                    f"plugins/listings/{file_name}: 文件名与 name 字段不一致"
                    f"（文件名应为 {entry_name}.json）"
                )
        entries.append((file_name, entry))

    # 已有条目指纹变更拦截：防记录与 APK 被同时替换投毒。
    base_certs = load_baseline_certs()
    allow_change = os.environ.get("PLUGIN_INDEX_ALLOW_CERT_CHANGE") == "1"
    for file_name, entry in entries:
        pkg = entry.get("packageName")
        if pkg in base_certs:
            new_cert = normalize_fingerprint(entry.get("certSha256", ""))
            if new_cert != base_certs[pkg]:
                msg = (
                    f"{pkg}: 已有条目的签名指纹发生变化"
                    "（换签名必须在 PR 中显式说明原因，"
                    "维护者确认后加 cert-change-approved 标签才放行）"
                )
                if allow_change:
                    warn(msg + "，已由维护者标签放行")
                else:
                    error(msg)

    skip_network = os.environ.get("PLUGIN_INDEX_SKIP_NETWORK") == "1"
    max_apk_bytes = int(os.environ.get("PLUGIN_INDEX_MAX_APK_MB", "200")) * 1024 * 1024
    seen_packages = set()
    for file_name, entry in entries:
        check_entry(
            entry, f"plugins/listings/{file_name}", seen_packages,
            skip_network, max_apk_bytes,
        )

    print(f"\n共 {len(entries)} 条插件记录，{len(errors)} 个错误，{len(warnings)} 个警告")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
