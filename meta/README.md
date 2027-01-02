# meta/ 维护资料索引

这里是维护者与接手者的资料仓，**不是用户文档**（用户文档在 [`docs/`](../docs/README.md)）。入口顺序：根目录 [`AGENTS.md`](../AGENTS.md) → 本目录。结构总览见 [`REPO_MAP.md`](REPO_MAP.md)。

| 文件 | 用途 | 谁是准绳 |
|---|---|---|
| [`HANDOFF.md`](HANDOFF.md) | 主交接：架构、历史、每版做了什么 | 与简要冲突时以它为准 |
| [`HANDOFF_BRIEF.md`](HANDOFF_BRIEF.md) | 交接简要：现状速览 | 必须与主交接一起更新，不许只改一份 |
| [`AGENTS_DETAILS.md`](AGENTS_DETAILS.md) | AGENTS 第三节功能清单 + 第七节历史决定（原文迁出） | 改功能/重提旧议前必读 |
| [`CHANGELOG.md`](CHANGELOG.md) | 更新日志（未发布段 + 各版本） | 版本内容以它为准 |
| [`REPO_MAP.md`](REPO_MAP.md) | 仓库结构与放置约定 | 放文件前先看 |
| [`CODE_PROVENANCE.md`](CODE_PROVENANCE.md) | 代码来源三类分类清单与方法 | 溯源分类以它为准 |
| [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) | 第三方开源声明 | 另有 APK 内副本，两处必须同步 |
| `official-signature.json` | 官方签名证书 SHA-256（防盗版校验） | 勿改 |
| `research/` | 研究记录（上游同步、依赖审计等） | 参考，非现行规则 |
| `patches/` | 维护用补丁存档 | 参考 |

冲突处理：现行规则看 `AGENTS.md`，历史事实看 `HANDOFF.md`，版本内容看 `CHANGELOG.md`；发现口径不一致当场修正落后的一份，不要两份都留。
