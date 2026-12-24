#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成插件工坊汇总索引 plugins/index.json。

投稿流程不变：作者仍只提交 plugins/listings/<插件名>.json 一个文件。
本脚本把 listings 汇总成一份 index.json，客户端拉单文件即可，
不再依赖 GitHub API 列目录（国内/VPN 共享出口常失败），也不再依赖
jsDelivr 数据接口列全仓文件（仓库超 50MB 时该接口恒 403）。

两份产物必须一致：
  - plugins/index.json                  （jsDelivr CDN / raw 直链拉这份）
  - website/public/plugins/index.json   （随官网与 pages.dev 镜像发布）

官网构建（website.yml）在构建前会重跑本脚本，所以 listings 合并进
main 后官网两站的索引自动变新；仓库里提交的这两份供 CDN/raw 源用，
plugin_index_check 的 push 任务用 --check 校验它们与 listings 一致，
不一致时维护者本地跑一次本脚本再提交即可。

用法：
  python3 .github/scripts/build_plugin_index.py           # 生成/更新两份
  python3 .github/scripts/build_plugin_index.py --check   # 只校验一致性
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LISTINGS_DIR = ROOT / "plugins" / "listings"
OUTPUTS = [
    ROOT / "plugins" / "index.json",
    ROOT / "website" / "public" / "plugins" / "index.json",
]


def build_index() -> dict:
    plugins = []
    for path in sorted(LISTINGS_DIR.glob("*.json"), key=lambda p: p.name):
        record = json.loads(path.read_text(encoding="utf-8"))
        if not isinstance(record, dict):
            raise SystemExit(f"{path.name}: 记录必须是 JSON 对象")
        name = record.get("name")
        if name != path.stem:
            raise SystemExit(
                f"{path.name}: 文件名与 name 字段不一致（{path.stem!r} != {name!r}）"
            )
        # file 字段让客户端继续做「文件名 = 插件名」校验，不因汇总而放松。
        entry = {"file": path.name}
        entry.update(record)
        plugins.append(entry)
    return {
        "version": 1,
        "generatedFrom": "plugins/listings",
        "plugins": plugins,
    }


def render(index: dict) -> str:
    return json.dumps(index, ensure_ascii=False, indent=2) + "\n"


def main() -> int:
    check = "--check" in sys.argv[1:]
    content = render(build_index())
    stale = []
    for out in OUTPUTS:
        if check:
            current = out.read_text(encoding="utf-8") if out.exists() else None
            if current != content:
                stale.append(str(out.relative_to(ROOT)))
        else:
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_text(content, encoding="utf-8")
            print(f"已生成 {out.relative_to(ROOT)}")
    if check and stale:
        print("汇总索引与 plugins/listings 不一致，请本地运行：")
        print("  python3 .github/scripts/build_plugin_index.py")
        print("然后把生成的两份 index.json 一起提交。不一致文件：")
        for path in stale:
            print(f"  - {path}")
        return 1
    if check:
        print("汇总索引与 plugins/listings 一致。")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
