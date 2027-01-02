#!/usr/bin/env python3
"""Strip redundant float weights from RNNoise's rnnoise_data.c.

The model ships both int8 (quantised) and float copies of the large
GRU/conv2 weights; the runtime prefers float when present and falls
back to the int8 path when the float arrays are absent
(opt_array_check in parse_lpcnet_weights.c). Dropping the float
copies cuts librnnoise4j.so from ~5.4 MB to ~1.2 MB with the
upstream-designed quantised model. conv1 / dense_out / vad_dense
only exist as float and are kept.

ZyNova original code. License: GPL-3.0 with Additional Terms
under GPLv3 Section 7 (see repository LICENSE and NOTICE).
"""
import re
import sys

KEEP = ("conv1_weights_float", "dense_out_weights_float", "vad_dense_weights_float")

src = open(sys.argv[1]).read()
out = []
i = 0
removed = []
pattern = re.compile(
    r"#define WEIGHTS_(\w+_weights_float)_DEFINED\n"
    r"#define WEIGHTS_\1_TYPE [^\n]*\n"
    r"static const float \1\[\d+\] = \{.*?\};\n",
    re.S,
)
for m in pattern.finditer(src):
    name = m.group(1)
    if name in KEEP:
        continue
    out.append(src[i:m.start()])
    i = m.end()
    removed.append(name)
out.append(src[i:])
result = "".join(out)
# Drop the array-table entries for removed weights too.
for name in removed:
    result = re.sub(
        r"#ifdef WEIGHTS_" + name + r"_DEFINED\n"
        r"\s*\{\"" + name + r"\",[^\n]*\n#endif\n",
        "",
        result,
    )
open(sys.argv[2], "w").write(result)
print("stripped float weights:", ", ".join(removed))
