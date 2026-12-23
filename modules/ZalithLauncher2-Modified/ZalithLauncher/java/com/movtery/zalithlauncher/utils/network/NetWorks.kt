/*
 * Provenance: ZalithLauncher2-Modified （上游修改）
 * Source: based on the corresponding ZalithLauncher2 upstream file,
 * modified by ZyNova. Changes: see diff against the upstream
 * counterpart and this repository's git history (per-file summary
 * not stated where not determinable).
 * Copyright: upstream authors for upstream portions; ZyNova
 * contributors for ZyNova modifications.
 * License: upstream portions GPL-3.0; ZyNova modifications GPL-3.0
 * with Additional Terms 1-6 under GPLv3 Section 7 (see LICENSE/NOTICE).
 */
/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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
 *
 * As distributed in ZyNova, ZyNova's contributions to this file are
 * licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) — see the LICENSE
 * file and NOTICE for the Additional Terms (Terms 1-6 under
 * GPLv3 Section 7; trademark reserved). Upstream portions remain
 * available under
 * GPL-3.0 from their original sources.
 */

package com.movtery.zalithlauncher.utils.network

import com.movtery.zalithlauncher.game.download.engine.DownloadFailureException
import com.movtery.zalithlauncher.game.download.engine.DownloadFailureReason
import com.movtery.zalithlauncher.game.download.engine.findHttpCode
import com.movtery.zalithlauncher.path.GLOBAL_CLIENT
import com.movtery.zalithlauncher.path.GLOBAL_JSON
import com.movtery.zalithlauncher.utils.logging.Logger
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Parameters
import io.ktor.http.contentType
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.decodeFromStream
import java.io.IOException
import java.nio.channels.UnresolvedAddressException
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration.Companion.milliseconds

private const val TAG = "NetWorks"

/**
 * 用户自填地址是否为「明文 http 且非本机回环」（安全审计 M-25 三处警告共用）。
 *
 * 全局禁明文做不到：外置登录服务器、AI 中转、自建镜像都有真实的 http 部署
 * （含局域网地址），network-security-config 又不能按用户填写的域名动态放行，
 * 一刀切等于砍掉这些现有功能。所以策略是：官方敏感域名在 NSC 里钉死禁明文，
 * 用户自填 http 时在填写处明确警告、由用户决定。回环地址不上网线，不警告。
 */
fun String.isInsecureHttpUrl(): Boolean {
    val value = trim()
    if (!value.startsWith("http://", ignoreCase = true)) return false
    val authority = value.substring(7).substringBefore('/').substringBefore('?')
    val host = authority.substringAfterLast('@')
        .removePrefix("[").substringBefore(']').substringBefore(':')
        .lowercase()
    return host !in setOf("localhost", "127.0.0.1", "::1")
}

@OptIn(ExperimentalSerializationApi::class)
suspend inline fun <reified T> HttpResponse.safeBodyAsJson(): T {
    return GLOBAL_JSON.decodeFromStream(bodyAsChannel().toInputStream())
}

suspend fun HttpResponse.safeBodyAsText(): String {
    val channel = bodyAsChannel()
    return channel.toInputStream().bufferedReader().use { reader ->
        val buffer = CharArray(8 * 1024)
        val sb = StringBuilder()
        var read: Int
        while (reader.read(buffer).also { read = it } != -1) {
            sb.appendRange(buffer, 0, read)
        }
        sb.toString()
    }
}

suspend inline fun <reified T> submitForm(
    url: String,
    parameters: Parameters,
    context: CoroutineContext = Dispatchers.IO
): T = withContext(context) {
    GLOBAL_CLIENT.submitForm(
        url = url,
        formParameters = parameters
    ) {
        contentType(ContentType.Application.FormUrlEncoded)
    }.body()
}

suspend inline fun <reified T> httpPostJson(
    url: String,
    headers: List<Pair<String, Any?>>? = null,
    body: Any,
    context: CoroutineContext = Dispatchers.IO
): T = withContext(context) {
    GLOBAL_CLIENT.post(url) {
        contentType(ContentType.Application.Json)
        headers?.takeIf { it.isNotEmpty() }?.forEach { (k, v) -> header(k, v) }
        setBody(body)
    }.safeBodyAsJson()
}

suspend inline fun <reified T> httpGetJson(
    url: String,
    headers: List<Pair<String, Any?>>? = null,
    parameters: Parameters? = null,
    context: CoroutineContext = Dispatchers.IO
): T = withContext(context) {
    GLOBAL_CLIENT.get(url) {
        headers?.takeIf { it.isNotEmpty() }?.forEach { (k, v) -> header(k, v) }
        parameters?.let { value ->
            url {
                this.parameters.appendAll(value)
            }
        }
    }.safeBodyAsJson()
}

suspend fun <T> withRetry(
    logTag: String,
    maxRetries: Int = 3,
    initialDelay: Long = 1000,
    maxDelay: Long = 10_000,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    var retryCount = 0
    var lastError: Throwable? = null

    while (retryCount < maxRetries) {
        try {
            return block()
        } catch (e: CancellationException) {
            //协程被取消时不重试，直接抛出。
            //⚠️ 取消是正常控制流（翻页 / 离开页面 / 切换搜索条件都会触发），
            //不要打日志：一次列表刷新能刷出上百行「Cancelled」，把真正的错误淹掉。
            throw e
        } catch (e: Exception) {
            // 部分异常（如 UnresolvedAddressException）message 为 null，需要输出异常类型以便诊断
            Logger.debug(TAG, "$logTag: Attempt ${retryCount + 1} failed: ${e::class.simpleName}: ${e.message}")
            lastError = e
            if (canRetry(e)) {
                delay(currentDelay.milliseconds)
                currentDelay = (currentDelay * 2).coerceAtMost(maxDelay)
                retryCount++
            } else {
                throw e //不可重试
            }
        }
    }
    throw lastError ?: Exception("Failed after $maxRetries retries")
}

private fun canRetry(e: Exception): Boolean {
    //下载层已经完成归类：只对临时性失败再给一轮机会，403/404 等确定性失败不重试
    if (e is DownloadFailureException) {
        return when (e.reason) {
            DownloadFailureReason.TIMEOUT,
            DownloadFailureReason.SERVER_ERROR,
            DownloadFailureReason.SOURCE_UNAVAILABLE,
            DownloadFailureReason.NETWORK -> true
            else -> false
        }
    }
    //下载异常可能被包装，沿因果链取 HTTP 状态码
    e.findHttpCode()?.let { code ->
        return code == 408 || code == 425 || code == 429 || code in 500..599
    }
    return when (e) {
        //ktor 的 5xx / 408 / 429 是临时性错误；4xx 不重试
        is ResponseException -> e.response.status.value.let { code ->
            code == 408 || code == 425 || code == 429 || code in 500..599
        }
        is UnresolvedAddressException -> true // DNS解析失败，可能是临时性故障
        is IOException -> true //网络错误
        else -> false
    }
}