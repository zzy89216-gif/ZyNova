#!/usr/bin/env python3
"""
文档自检（CI 用）

维护者 2026-12 要求把文档检查恢复成独立工作流，覆盖：
1. docs/zh 与 docs/en 篇数、文件名一一对应；
2. docs 主索引只登记顶层文档（许可证只留一个入口），66 个组件页只在
   licenses.md 许可证目录页登记，且登记标题 == 正文 H1；
3. 全仓 Markdown 相对链接（含图片）没有坏链；
4. 用户文档（docs/）里不出现当前启动器版本号（AGENTS 第五节规则 4）；
5. i18n/<语言>/README.md 都更新到了当前版本（gradle.properties 的 launcher_version_name），
   且 i18n/README.md 语言索引登记齐全；
6. 用户文档数量与 AGENTS 里写的「各 88 篇 + 许可证目录各 66 篇」一致（防止误删/误加）。

只读脚本：任何检查失败以非 0 退出，CI 直接标红。
"""

import os
import re
import sys
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SKIP_DIRS = {".git", "build", ".gradle", "node_modules", ".idea", ".kotlin"}
DOCS_ZH = os.path.join(ROOT, "docs", "zh")
DOCS_EN = os.path.join(ROOT, "docs", "en")

problems = []


def read(path):
    with open(path, encoding="utf-8") as f:
        return f.read()


def launcher_version():
    props = os.path.join(ROOT, "modules", "ZalithLauncher", "gradle.properties")
    version = "?"
    for line in read(props).splitlines():
        if line.startswith("launcher_version_name="):
            version = line.split("=", 1)[1].strip()
    return version


def md_files():
    for base, dirs, files in os.walk(ROOT):
        dirs[:] = [d for d in dirs if d not in SKIP_DIRS]
        for name in files:
            if name.endswith(".md"):
                yield os.path.join(base, name)


def headings(md):
    out = []
    fence = False
    for line in md.splitlines():
        if line.strip().startswith("```"):
            fence = not fence
            continue
        if fence:
            continue
        m = re.match(r"^(#{1,6})\s+(.*)$", line)
        if m:
            out.append((len(m.group(1)), m.group(2).strip()))
    return out


def norm(text):
    return re.sub(r"[\s`*_·、,，。:：;；\-—（）()【】「」“”\"'’!？?]", "", text).lower()


def check_pairs():
    zh = sorted(f for f in os.listdir(DOCS_ZH) if f.endswith(".md"))
    en = sorted(f for f in os.listdir(DOCS_EN) if f.endswith(".md"))
    if zh != en:
        problems.append(f"docs/zh 与 docs/en 文件名不一致：{set(zh) ^ set(en)}")
    if len(zh) != 88 or len(en) != 88:
        problems.append(f"用户文档数量应为各 88 篇，实际 zh={len(zh)} en={len(en)}")
    # 许可证目录子文件夹：中英成对、各 66 篇
    for lang, folder in (("zh", DOCS_ZH), ("en", DOCS_EN)):
        sub = os.path.join(folder, "licenses")
        files = sorted(f for f in os.listdir(sub) if f.endswith(".md")) if os.path.isdir(sub) else []
        if len(files) != 66:
            problems.append(f"docs/{lang}/licenses 应为 66 篇，实际 {len(files)}")
    zh_sub = sorted(os.listdir(os.path.join(DOCS_ZH, "licenses")))
    en_sub = sorted(os.listdir(os.path.join(DOCS_EN, "licenses")))
    if zh_sub != en_sub:
        problems.append(f"许可证目录中英文件名不一致：{set(zh_sub) ^ set(en_sub)}")


def check_index(lang):
    folder = DOCS_ZH if lang == "zh" else DOCS_EN
    index = read(os.path.join(folder, "README.md"))
    registered = {}
    pattern = (
        r"\[([^\]]+)\]\(https://github\.com/zzy89216-gif/ZyNova/blob/main/docs/"
        + lang
        + r"/((?:licenses/)?[A-Za-z0-9_\-]+\.md)(?:#[^)]*)?\)"
    )
    for title, filename in re.findall(pattern, index):
        registered.setdefault(filename, title)
    # 主索引只登记顶层文档；许可证组件页不进主索引，只在 licenses.md 目录页列举
    if any(name.startswith("licenses/") for name in registered):
        problems.append(f"docs/{lang}/README.md 主索引不应登记许可证组件页，只保留 licenses.md 入口")
    names = [n for n in sorted(os.listdir(folder)) if n.endswith(".md")]
    for name in names:
        if name == "README.md":
            continue
        if name not in registered:
            problems.append(f"docs/{lang}/README.md 没有登记 {name}")
            continue
        hs = headings(read(os.path.join(folder, name)))
        h1 = [t for lvl, t in hs if lvl == 1]
        if len(h1) != 1:
            problems.append(f"docs/{lang}/{name} 的 H1 数量为 {len(h1)}")
        elif norm(registered[name]) != norm(h1[0]):
            problems.append(f"docs/{lang}/{name} 索引标题与 H1 不一致：「{registered[name]}」≠「{h1[0]}」")


def check_licenses_directory(lang):
    folder = DOCS_ZH if lang == "zh" else DOCS_EN
    directory = read(os.path.join(folder, "licenses.md"))
    registered = {}
    for title, filename in re.findall(r"\[([^\]]+)\]\(licenses/([A-Za-z0-9_\-]+\.md)(?:#[^)]*)?\)", directory):
        registered.setdefault(filename, title)
    sub = os.path.join(folder, "licenses")
    for name in sorted(os.listdir(sub)):
        if not name.endswith(".md"):
            continue
        if name not in registered:
            problems.append(f"docs/{lang}/licenses.md 许可证目录没有登记 {name}")
            continue
        hs = headings(read(os.path.join(sub, name)))
        h1 = [t for lvl, t in hs if lvl == 1]
        if len(h1) != 1:
            problems.append(f"docs/{lang}/licenses/{name} 的 H1 数量为 {len(h1)}")
        elif norm(registered[name]) != norm(h1[0]):
            problems.append(f"docs/{lang}/licenses/{name} 目录标题与 H1 不一致：「{registered[name]}」≠「{h1[0]}」")

def check_links():
    for path in md_files():
        rel = os.path.relpath(path, ROOT)
        folder = os.path.dirname(path)
        for target in re.findall(r"!?\[[^\]]*\]\(([^)\s]+)\)", read(path)):
            if target.startswith(("http", "mailto:", "#", "tel:")):
                continue
            clean = target.split("#")[0]
            if clean and not os.path.exists(os.path.normpath(os.path.join(folder, clean))):
                problems.append(f"{rel}: 坏链 {target}")


def check_no_version_in_user_docs(version):
    if version == "?":
        problems.append("读不到 launcher_version_name")
        return
    for folder in (DOCS_ZH, DOCS_EN):
        for name in os.listdir(folder):
            if not name.endswith(".md") or name in ("version-history.md", "history.md"):
                # 历史版本表与发展史存档必然列出全部版本号（含当前版），豁免内部版本号检查
                continue
            # 最低宿主版本标注（如「28.7.10 测试版起提供」「需 ZyNova
            # 28.7.10 及以上」/ "since the 28.7.10 beta"）是功能可用性
            # 说明，版本迭代后仍成立，行级豁免；其余当前版本号仍拦截。
            stale = [
                line for line in read(os.path.join(folder, name)).splitlines()
                if version in line and not any(
                    mark in line for mark in (
                        "测试版起", "需 ZyNova", "及以上",
                        "since the", "Since the", "ship in the", "or later",
                        "beta, experimental", "beta (experimental)",
                    )
                )
            ]
            if stale:
                problems.append(f"docs/{os.path.basename(folder)}/{name} 里出现了启动器版本号 {version}（用户文档不写内部版本号）")
    # AGENTS / HANDOFF 的「当前版本」必须与 gradle.properties 一致
    agents = read(os.path.join(ROOT, "AGENTS.md"))
    if f"`{version}`" not in agents:
        problems.append(f"AGENTS.md 的当前版本没有写成 {version}")


def check_i18n(version):
    base = os.path.join(ROOT, "i18n")
    index = read(os.path.join(base, "README.md"))
    langs = sorted(d for d in os.listdir(base) if os.path.isdir(os.path.join(base, d)))
    for lang in langs:
        if f"{lang}/README.md" not in index and f"i18n/{lang}/README.md" not in index:
            problems.append(f"i18n/README.md 没有登记语言 {lang}")
        page = os.path.join(base, lang, "README.md")
        if not os.path.exists(page):
            problems.append(f"缺少 i18n/{lang}/README.md")
            continue
        content = read(page)
        if version != "?" and version not in content:
            problems.append(f"i18n/{lang}/README.md 没有更新到版本 {version}")


def main():
    version = launcher_version()
    check_pairs()
    check_index("zh")
    check_index("en")
    check_licenses_directory("zh")
    check_licenses_directory("en")
    check_links()
    check_no_version_in_user_docs(version)
    check_i18n(version)
    if problems:
        print(f"文档检查失败（{len(problems)} 项）：")
        for item in problems:
            print(f"  - {item}")
        sys.exit(1)
    print(f"文档检查通过（当前版本 {version}）：中英成对、索引登记、坏链 0、用户文档无内部版本号、i18n 已更新。")


if __name__ == "__main__":
    main()
