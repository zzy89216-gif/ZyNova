/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — AI 联网搜索使用的引擎
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 */
package com.movtery.zalithlauncher.ai

import com.movtery.zalithlauncher.R

/**
 * 联网搜索的引擎。
 *
 * - [DUCKDUCKGO]：抓公开网页结果，免 Key，默认；
 *   实现是**多引擎兜底链**（DuckDuckGo HTML → DuckDuckGo Lite → Bing → 百度（中文关键词）
 *   → Mojeek，见 `agent/tools/WebSearchFallback.kt`），单点被风控拦截不再等于整个搜索不可用；
 * - [DEEPSEEK]：调用 DeepSeek 官方 Search API（`POST <Base URL>/tools/search`，
 *   官方默认 `https://api.deepseek.com/v1/tools/search`），
 *   结果带长摘要 summary，中文语境更准；按成功请求计费。
 *
 * DeepSeek 失败（没配 Key、欠费、限流、超时）时仍然会用 DuckDuckGo 兜底，
 * 但**结果里会写明失败原因**（不再静默降级），用户能看出这次不是 DeepSeek 搜的。
 */
enum class AISearchEngine(val labelRes: Int) {
    DUCKDUCKGO(R.string.ai_search_engine_duckduckgo),
    DEEPSEEK(R.string.ai_search_engine_deepseek);

    companion object {
        fun fromName(name: String?): AISearchEngine =
            entries.firstOrNull { it.name == name } ?: DUCKDUCKGO
    }
}
