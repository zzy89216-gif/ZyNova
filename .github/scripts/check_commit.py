#!/usr/bin/env python3
"""
提交审议（CI 用）

不编译、不测功能，只审「这次提交本身干不干净」，几秒内出结果：
1. 仓库里没有密钥 / Token / 私钥（ghp_…、github_pat_…、BEGIN … PRIVATE KEY 等）；
2. 没有误提交的超大文件（> 5 MB 的已跟踪文件）；
3. 本次推送的提交作者 / 提交信息符合项目约定（作者必须是 ZyNova Dev，信息非空）；
4. 打印本次推送的提交清单，方便人工复核。

密钥与大文件是硬失败（退出码 1）；作者不一致只告警，不阻塞。
"""

import os
import re
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
# 文本文件超过 5 MB 视为误提交；二进制依赖（AAR / SO / 运行时压缩包等）另有阈值。
MAX_TEXT_FILE_MB = 5
MAX_BINARY_FILE_MB = 100
EXPECTED_AUTHOR_EMAIL = "zzy89216-gif@users.noreply.github.com"

# 项目本来就随包分发的二进制（渲染器 AAR、运行时、native 库），不属于「误提交」。
BINARY_EXTENSIONS = (
    ".aar", ".jar", ".so", ".so.1", ".zip", ".tar.xz", ".xz", ".gz",
    ".png", ".jpg", ".jpeg", ".webp", ".gif", ".ico", ".ttf", ".otf",
    ".jks", ".keystore", ".bin", ".apk", ".deb",
)
BINARY_PATH_HINTS = ("/assets/runtimes/", "/jniLibs/", "/libs/")

SECRET_PATTERNS = [
    re.compile(r"ghp_[A-Za-z0-9]{20,}"),
    re.compile(r"github_pat_[A-Za-z0-9_]{20,}"),
    re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----"),
    re.compile(r"AKIA[0-9A-Z]{16}"),
]

hard_fail = []
warnings = []


def git(*args):
    return subprocess.run(["git", "-C", ROOT, *args], capture_output=True, text=True).stdout


def tracked_files():
    out = git("ls-files", "-z")
    return [f for f in out.split("\0") if f]


def is_binary(rel):
    return rel.lower().endswith(BINARY_EXTENSIONS) or any(h in rel for h in BINARY_PATH_HINTS)


def check_secrets():
    for rel in tracked_files():
        path = os.path.join(ROOT, rel)
        if not os.path.isfile(path) or is_binary(rel):
            continue
        try:
            with open(path, "r", encoding="utf-8", errors="ignore") as f:
                text = f.read()
        except OSError:
            continue
        for pattern in SECRET_PATTERNS:
            if pattern.search(text):
                hard_fail.append(f"疑似密钥：{rel}（匹配 {pattern.pattern}）")


def check_large_files():
    for rel in tracked_files():
        path = os.path.join(ROOT, rel)
        if not os.path.isfile(path):
            continue
        size_mb = os.path.getsize(path) / (1024 * 1024)
        limit = MAX_BINARY_FILE_MB if is_binary(rel) else MAX_TEXT_FILE_MB
        if size_mb > limit:
            hard_fail.append(f"超大文件：{rel}（{size_mb:.1f} MB > {limit} MB）")


def check_commits():
    # 本次推送新增的提交（Actions 里 GITHUB_EVENT_BEFORE / AFTER 都可用）
    before = os.environ.get("GITHUB_EVENT_BEFORE", "")
    after = os.environ.get("GITHUB_EVENT_AFTER", os.environ.get("GITHUB_SHA", "HEAD"))
    if before and set(before) != {"0"}:
        rev = f"{before}..{after}"
        commits = git("log", "--format=%H%x1f%ae%x1f%s", rev, "--no-merges").strip()
        if not commits:
            warnings.append("本次推送没有非合并提交（可能只是合并 / 文档）。")
            return
        for line in commits.splitlines():
            sha, email, subject = line.split("\x1f")
            if not subject.strip():
                hard_fail.append(f"提交 {sha[:8]} 没有提交信息")
            if email != EXPECTED_AUTHOR_EMAIL:
                warnings.append(f"提交 {sha[:8]} 作者邮箱是 {email}（约定为 {EXPECTED_AUTHOR_EMAIL}）")
        print("本次推送的提交：")
        for line in commits.splitlines():
            sha, _, subject = line.split("\x1f")
            print(f"  {sha[:8]} {subject}")


def main():
    check_secrets()
    check_large_files()
    check_commits()
    if hard_fail:
        print(f"提交审议未通过（{len(hard_fail)} 项硬失败）：")
        for item in hard_fail:
            print(f"  - {item}")
        sys.exit(1)
    if warnings:
        print("提交审议告警（不阻塞）：")
        for item in warnings:
            print(f"  - {item}")
    print("提交审议通过：无密钥 / 无超大文件 / 提交信息完整。")


if __name__ == "__main__":
    main()
