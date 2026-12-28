/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ai.agent

import com.movtery.zalithlauncher.ai.agent.AIToolSchema.intentSummary
import com.movtery.zalithlauncher.ai.agent.AIToolSchema.withIntentSummary
import com.movtery.zalithlauncher.ai.agent.AIToolSchema.stripIntentSummary
import com.movtery.zalithlauncher.ai.aiString
import com.movtery.zalithlauncher.ai.audit.AIAuditLog
import com.movtery.zalithlauncher.ai.audit.AIAuditStatus
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ai.AIPermissionMode
import com.movtery.zalithlauncher.ai.model.AIMessage
import com.movtery.zalithlauncher.ai.model.AIRole
import com.movtery.zalithlauncher.ai.model.AIToolCall
import com.movtery.zalithlauncher.ai.model.AIToolResult
import com.movtery.zalithlauncher.ai.provider.AIChatRequest
import com.movtery.zalithlauncher.ai.provider.AI_JSON
import com.movtery.zalithlauncher.ai.provider.AIStreamEvent
import com.movtery.zalithlauncher.ai.provider.AIProviders
import com.movtery.zalithlauncher.ai.provider.AIProviderType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import java.util.UUID

/**
 * Agent 运行过程中向外发出的事件。
 *
 * UI 只需要按序消费这些事件即可把「思考 → 调工具 → 拿结果 → 继续回答」画出来。
 */
sealed interface AgentEvent {
    /** 模型正在输出的正文增量 */
    data class TextDelta(val text: String) : AgentEvent

    /** 模型正在输出的思考增量（界面默认收起） */
    data class ReasoningDelta(val text: String) : AgentEvent

    /** 一轮助手消息结束（可能带工具调用）*/
    data class TurnFinished(val message: AIMessage) : AgentEvent

    /** 开始执行某个工具 */
    data class ToolStarted(val call: AIToolCall) : AgentEvent

    /** 工具执行完成 */
    data class ToolFinished(val result: AIToolResult) : AgentEvent

    /** 失败（网络 / 鉴权 / 达到步数上限等）*/
    data class Failed(val message: String) : AgentEvent

    /** 模型不再调用工具，本轮对话结束 */
    data object Done : AgentEvent
}

/**
 * AI Agent 主循环。
 *
 * 流程：
 * 1. 把当前对话发给模型（带工具定义），流式接收
 * 2. 若模型返回工具调用 → 逐个执行（受权限模式约束）→ 结果作为 TOOL 消息回灌
 * 3. 回到第 1 步，直到模型不再调用工具
 *
 * ⚠️ **没有工具调用轮数上限**：Agent 会一直做到模型自己认为完成为止。
 * 用户随时可以点「停止」中止（协程取消）。
 *
 * 唯一的保护是「重复调用保护」：如果模型**用完全相同的参数反复调用同一个工具**
 * 超过 [MAX_IDENTICAL_CALLS] 次，说明它卡死了，此时才会停止并说明原因。
 * 这不是步数限制——正常的多步任务（调不同工具、或参数不同）不会触发。
 *
 * @param conversation 初始对话（user/assistant/tool 消息，**不含**系统提示）
 */
object AIAgent {

    /**
     * 同一个工具 + 完全相同的参数，最多允许重复执行的次数。
     * 超过说明模型陷入死循环，停止以免无限消耗额度。
     */
    private const val MAX_IDENTICAL_CALLS = 6

    /**
     * 一次任务里「模型 → 工具 → 模型」的最大轮数。
     *
     * 以前没有上限：模型只要每次换参数（遍历目录、反复微调配置）就能一直跑下去，
     * 持续消耗用户额度并不断写文件，只能靠用户手动点停止（安全审计 F-14）。
     */
    private const val MAX_TOOL_ROUNDS = 40

    fun run(
        providerType: AIProviderType,
        apiKey: String,
        baseUrl: String,
        model: String,
        temperature: Float,
        systemPrompt: String?,
        conversation: List<AIMessage>,
        context: AIToolContext,
        permissionMode: AIPermissionMode,
        toolNames: List<String>? = null,
    ): Flow<AgentEvent> = flow {
        val provider = AIProviders.get(providerType)
        val tools = AIToolRegistry.all()
            .filter { toolNames == null || it.spec.name in toolNames }
            //所有工具统一注入必填的 summary 参数：模型必须先写「这一步在做什么」
            .map { it.spec.withIntentSummary() }

        val history = conversation.toMutableList()
        /** 本次运行中「工具名 + 参数」的出现次数，用于识别死循环 */
        val callSignatures = mutableMapOf<String, Int>()
        /** 已经跑过的轮数，用于步数上限 */
        var toolRound = 0

        while (true) {
            if (++toolRound > MAX_TOOL_ROUNDS) {
                emit(AgentEvent.Failed(aiString(R.string.ai_error_step_limit, MAX_TOOL_ROUNDS)))
                return@flow
            }
            val request = AIChatRequest(
                apiKey = apiKey,
                baseUrl = baseUrl,
                model = model,
                messages = history.toList(),
                tools = tools,
                temperature = temperature,
                systemPrompt = systemPrompt,
            )

            val text = StringBuilder()
            val reasoning = StringBuilder()
            val accumulators = linkedMapOf<Int, ToolCallAccumulator>()
            var failure: String? = null

            provider.streamChat(request).collect { event ->
                when (event) {
                    is AIStreamEvent.ReasoningDelta -> {
                        reasoning.append(event.text)
                        emit(AgentEvent.ReasoningDelta(event.text))
                    }

                    is AIStreamEvent.TextDelta -> {
                        text.append(event.text)
                        emit(AgentEvent.TextDelta(event.text))
                    }

                    is AIStreamEvent.ToolCallDelta -> {
                        accumulators.getOrPut(event.index) { ToolCallAccumulator() }.apply(event)
                    }

                    is AIStreamEvent.Completed -> Unit

                    is AIStreamEvent.Failed -> failure = event.message
                }
            }

            failure?.let {
                emit(AgentEvent.Failed(it))
                return@flow
            }

            val calls = accumulators.toSortedMap().values
                .mapNotNull { it.build() }
                .filter { it.name.isNotBlank() }

            val assistant = AIMessage(
                id = UUID.randomUUID().toString(),
                role = AIRole.ASSISTANT,
                text = text.toString(),
                reasoning = reasoning.toString(),
                toolCalls = calls,
            )
            history += assistant
            emit(AgentEvent.TurnFinished(assistant))

            // 没有工具调用 → 本轮结束
            if (calls.isEmpty()) {
                emit(AgentEvent.Done)
                return@flow
            }

            val results = mutableListOf<AIToolResult>()
            var runaway: String? = null

            for (call in calls) {
                //重复调用保护：同一个工具 + 完全相同的参数反复出现 → 模型卡死了
                val signature = "${call.name}\u0000${call.argumentsWithoutSummary()}"
                val times = (callSignatures[signature] ?: 0) + 1
                callSignatures[signature] = times
                if (times > MAX_IDENTICAL_CALLS) {
                    runaway = aiString(R.string.ai_error_runaway, call.name, times)
                    break
                }

                emit(AgentEvent.ToolStarted(call))
                val result = executeTool(call, context, permissionMode)
                results += result
                emit(AgentEvent.ToolFinished(result))
            }

            runaway?.let {
                emit(AgentEvent.Failed(it))
                return@flow
            }

            history += AIMessage(
                id = UUID.randomUUID().toString(),
                role = AIRole.TOOL,
                toolResults = results,
            )
        }
    }

    /**
     * 执行单个工具调用，包含权限裁决与异常兜底。
     *
     * 关键安全点：**「操作确认」模式下若上层没有提供确认器，一律拒绝写操作**，
     * 避免出现「用户以为要确认、实际直接执行」的情况。
     */
    private suspend fun executeTool(
        call: AIToolCall,
        context: AIToolContext,
        permissionMode: AIPermissionMode,
    ): AIToolResult {
        val tool = AIToolRegistry.get(call.name)
            ?: return AIToolResult(
                toolCallId = call.id,
                name = call.name,
                content = aiString(R.string.ai_error_no_tool, call.name),
                isError = true,
            )

        val rawArgs: JsonObject = runCatching {
            if (call.arguments.isBlank()) JsonObject(emptyMap())
            else AI_JSON.parseToJsonElement(call.arguments).jsonObject
        }.getOrElse { e ->
            return AIToolResult(
                toolCallId = call.id,
                name = call.name,
                content = aiString(R.string.ai_error_bad_arguments, call.arguments.take(300), e.message.orEmpty()),
                isError = true,
                summary = call.summary,
            )
        }

        //summary 只给界面看，执行前剥掉，工具实现拿不到这个多余参数
        val summary = call.summary.ifBlank { rawArgs.intentSummary() }
        val args = rawArgs.stripIntentSummary()

        // 权限裁决
        if (permissionMode == AIPermissionMode.CONFIRM && tool.risk != AIToolRisk.READ) {
            val approved = runCatching {
                context.confirm(call.name, describe(call, args))
            }.getOrDefault(false)
            if (!approved) {
                // #12：写操作被拒绝也要留痕
                AIAuditLog.append(
                    tool = call.name,
                    risk = tool.risk.name,
                    args = args.toString(),
                    status = AIAuditStatus.DENIED,
                    detail = "用户拒绝执行",
                )
                return AIToolResult(
                    toolCallId = call.id,
                    name = call.name,
                    content = aiString(R.string.ai_error_denied),
                    isError = true,
                    writeOperation = true,
                    summary = summary,
                )
            }
        }

        // #12：只对写操作类工具做审计，只读工具不记录（否则日志会被刷满）
        val audited = tool.risk != AIToolRisk.READ

        return try {
            val output = tool.execute(args, context)
            val content = output.ifBlank { aiString(R.string.ai_error_empty_output) }
            if (audited) {
                AIAuditLog.append(
                    tool = call.name,
                    risk = tool.risk.name,
                    args = args.toString(),
                    status = AIAuditStatus.SUCCESS,
                    detail = content,
                )
            }
            AIToolResult(
                toolCallId = call.id,
                name = call.name,
                content = content,
                writeOperation = audited,
                summary = summary,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val content = aiString(R.string.ai_error_tool_failed, e.message ?: e::class.simpleName.orEmpty())
            if (audited) {
                AIAuditLog.append(
                    tool = call.name,
                    risk = tool.risk.name,
                    args = args.toString(),
                    status = AIAuditStatus.ERROR,
                    detail = content,
                )
            }
            AIToolResult(
                toolCallId = call.id,
                name = call.name,
                content = content,
                isError = true,
                writeOperation = audited,
                summary = summary,
            )
        }
    }

    private fun describe(call: AIToolCall, args: JsonObject): String = buildString {
        append("工具：").append(call.name).append('\n')
        append("参数：").append(args.toString().take(500))
    }
}

/**
 * 去掉 summary 后的参数文本，用于「同一工具 + 同一参数」的死循环识别：
 * 模型每次换一句概括、但干的是同一件事时，也必须被识别成重复调用。
 */
private fun AIToolCall.argumentsWithoutSummary(): String = runCatching {
    AI_JSON.parseToJsonElement(arguments).jsonObject.stripIntentSummary().toString()
}.getOrDefault(arguments)

/**
 * 把 Provider 分片吐出来的工具调用拼成完整的 [AIToolCall]。
 * 兼容协议会把 id / name / 参数拆成多块，这里负责拼回完整的一次调用。
 */
private class ToolCallAccumulator {
    private var id: String? = null
    private var name: String = ""
    private val args = StringBuilder()

    fun apply(delta: AIStreamEvent.ToolCallDelta) {
        delta.id?.takeIf { it.isNotBlank() }?.let { id = it }
        delta.name?.takeIf { it.isNotBlank() }?.let { name = name.ifBlank { it } }
        delta.argumentsDelta?.let { args.append(it) }
    }

    fun build(): AIToolCall? {
        if (name.isBlank()) return null
        val raw = args.toString().ifBlank { "{}" }
        //参数此时已经是完整 JSON，顺手把「动作概括」解出来给界面用
        val summary = runCatching {
            AI_JSON.parseToJsonElement(raw).jsonObject.intentSummary()
        }.getOrDefault("")
        return AIToolCall(
            id = id ?: "call_${UUID.randomUUID()}",   // 个别中转不返回 id，兜底生成一个
            name = name,
            arguments = raw,
            summary = summary,
        )
    }
}
