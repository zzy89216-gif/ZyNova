/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 ZyNova Contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.announcement

import android.content.Context
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * 公告 HTML 子集原生渲染（不用 WebView，没有 JavaScript 可执行面）。
 *
 * 支持标签：p、br、b/strong、i/em、u、s、span、font、h1/h2/h3、
 * ul/ol/li、a（只许 https）、img（只许 https、尺寸限额、失败占位）、
 * blockquote、code、pre、hr。
 * 支持受限 style：color、background-color、font-size、font-family、
 * font-weight、font-style、text-align、line-height。
 * 净化：script/iframe/object/embed/form/input 等危险标签连内容剥离，
 * on* 事件属性、javascript:/data: 链接、定位与动画 CSS 一律丢弃，
 * 未知标签只剥标签保留文字。防伪造系统弹窗与钓鱼：链接只许 https，
 * 图片只许 https 且限高，公告框本身不可被内容覆盖或定位。
 *
 * 特殊字体：font-family 可填系统字体名（sans-serif/serif/monospace/
 * cursive）；公告 font{family,url,sha256} 指向 https 字体文件
 * （ttf/otf/woff2），下载限 8MB、校验 sha256、本地缓存，
 * 失败回退系统字体，body 里 font-family 引用该 family 生效。
 * woff2 部分机型 Typeface 加载不了，同样回退，不报错不卡弹窗。
 */
sealed interface AnnouncementBlock {
    data class TextBlock(
        val text: AnnotatedString,
        val align: TextAlign? = null,
        val lineHeightSp: Float? = null,
        val codeBlock: Boolean = false,
        val quote: Boolean = false
    ) : AnnouncementBlock

    data class ImageBlock(val url: String, val alt: String) : AnnouncementBlock
    data object RuleBlock : AnnouncementBlock
}

object AnnouncementHtml {

    private val DROP_CONTENT_TAGS = setOf(
        "script", "style", "iframe", "object", "embed", "form",
        "textarea", "select", "button", "noscript", "template",
        "svg", "math", "video", "audio", "canvas"
    )
    private val BLOCK_TAGS = setOf(
        "p", "div", "h1", "h2", "h3", "ul", "ol", "li",
        "blockquote", "pre", "hr", "img", "table", "tr"
    )
    private val NAMED_COLORS = mapOf(
        "black" to Color(0xFF000000), "white" to Color(0xFFFFFFFF),
        "red" to Color(0xFFE53935), "green" to Color(0xFF43A047),
        "blue" to Color(0xFF1E88E5), "orange" to Color(0xFFFB8C00),
        "purple" to Color(0xFF8E24AA), "pink" to Color(0xFFD81B60),
        "gray" to Color(0xFF757575), "grey" to Color(0xFF757575),
        "yellow" to Color(0xFFFDD835), "cyan" to Color(0xFF00ACC1),
        "teal" to Color(0xFF00897B), "brown" to Color(0xFF6D4C41)
    )

    private data class InlineStyle(
        val span: SpanStyle = SpanStyle(),
        val linkUrl: String? = null
    )

    /**
     * 解析公告 body 为块列表。customFontFamily 非空时，
     * font-family 等于公告 font.family 的文字用该字体；
     * 系统字体名直接映射。纯文本（无标签）按段落原样渲染，
     * 兼容旧版纯文本公告。
     */
    fun parse(
        body: String,
        customFontName: String? = null,
        customFontFamily: FontFamily? = null
    ): List<AnnouncementBlock> {
        val blocks = mutableListOf<AnnouncementBlock>()
        val styleStack = mutableListOf(InlineStyle())
        var builder = AnnotatedString.Builder()
        var blockAlign: TextAlign? = null
        var blockLineHeight: Float? = null
        var inPre = false
        var inQuote = false
        var listKind: String? = null
        var listIndex = 0
        var dropDepth = 0

        fun currentSpan(): SpanStyle {
            var result = SpanStyle()
            for (item in styleStack) result = result.merge(item.span)
            return result
        }

        fun appendText(raw: String) {
            if (dropDepth > 0) return
            val decoded = decodeEntities(raw)
            val text = if (inPre) decoded else
                decoded.replace(Regex("[ \\t\\r\\n]+"), " ")
            if (text.isEmpty()) return
            val link = styleStack.lastOrNull { it.linkUrl != null }?.linkUrl
            val start = builder.length
            builder.withStyle(currentSpan()) { append(text) }
            if (link != null) {
                builder.addStringAnnotation("URL", link, start, builder.length)
            }
        }

        fun flushBlock(codeBlock: Boolean = false) {
            val text = builder.toAnnotatedString()
            builder = AnnotatedString.Builder()
            if (text.text.isNotBlank() || codeBlock) {
                val trimmed = trimAnnotated(text)
                if (trimmed.text.isNotEmpty()) {
                    blocks.add(
                        AnnouncementBlock.TextBlock(
                            text = trimmed,
                            align = blockAlign,
                            lineHeightSp = blockLineHeight,
                            codeBlock = codeBlock,
                            quote = inQuote
                        )
                    )
                }
            }
            blockAlign = null
            blockLineHeight = null
        }

        val tokenRe = Regex(
            """<!--[\s\S]*?-->|</?[a-zA-Z][^>]*>|[^<]+|<""",
            RegexOption.IGNORE_CASE
        )
        for (match in tokenRe.findAll(body)) {
            val token = match.value
            if (!token.startsWith("<") || token == "<") {
                appendText(token)
                continue
            }
            if (token.startsWith("<!--")) continue
            val closing = token.startsWith("</")
            val nameMatch = Regex("""</?\s*([a-zA-Z0-9]+)""").find(token)
                ?: continue
            val tag = nameMatch.groupValues[1].lowercase()
            val attrs = if (closing) emptyMap() else parseAttrs(token)

            if (tag in DROP_CONTENT_TAGS) {
                if (closing) {
                    if (dropDepth > 0) dropDepth--
                } else if (!token.endsWith("/>")) {
                    dropDepth++
                }
                continue
            }
            if (dropDepth > 0) continue
            if (tag == "input" || tag == "link" || tag == "meta") continue

            when (tag) {
                "br" -> if (!closing) appendText("\n")
                "hr" -> if (!closing) {
                    flushBlock()
                    blocks.add(AnnouncementBlock.RuleBlock)
                }
                "img" -> if (!closing) {
                    val src = attrs["src"]?.trim().orEmpty()
                    if (src.startsWith("https://") && src.length <= 2048) {
                        flushBlock()
                        blocks.add(
                            AnnouncementBlock.ImageBlock(
                                url = src,
                                alt = decodeEntities(attrs["alt"].orEmpty())
                                    .take(120)
                            )
                        )
                    }
                    //非 https 图片直接丢弃，不占位不请求
                }
                "ul", "ol" -> {
                    flushBlock()
                    if (closing) {
                        listKind = null
                    } else {
                        listKind = tag
                        listIndex = 0
                    }
                }
                "li" -> {
                    flushBlock()
                    if (!closing) {
                        listIndex++
                        appendText(
                            if (listKind == "ol") "$listIndex. " else "• "
                        )
                    }
                }
                "pre" -> {
                    flushBlock(codeBlock = inPre)
                    inPre = !closing
                    if (!closing) {
                        styleStack.add(
                            InlineStyle(
                                SpanStyle(fontFamily = FontFamily.Monospace)
                            )
                        )
                    } else if (styleStack.size > 1) {
                        styleStack.removeAt(styleStack.lastIndex)
                    }
                }
                "blockquote" -> {
                    flushBlock()
                    inQuote = !closing
                }
                "p", "div", "h1", "h2", "h3", "table", "tr" -> {
                    flushBlock()
                    if (!closing) {
                        val style = parseStyle(
                            attrs["style"], customFontName, customFontFamily
                        )
                        blockAlign = style.align
                        blockLineHeight = style.lineHeightSp
                        val heading = when (tag) {
                            "h1" -> SpanStyle(
                                fontSize = 26.sp, fontWeight = FontWeight.Bold
                            )
                            "h2" -> SpanStyle(
                                fontSize = 22.sp, fontWeight = FontWeight.Bold
                            )
                            "h3" -> SpanStyle(
                                fontSize = 18.sp, fontWeight = FontWeight.Bold
                            )
                            else -> SpanStyle()
                        }
                        styleStack.add(InlineStyle(heading.merge(style.span)))
                    } else if (styleStack.size > 1) {
                        styleStack.removeAt(styleStack.lastIndex)
                    }
                }
                "b", "strong", "i", "em", "u", "s", "code",
                "span", "font", "a" -> {
                    if (closing) {
                        if (styleStack.size > 1) {
                            styleStack.removeAt(styleStack.lastIndex)
                        }
                    } else {
                        styleStack.add(
                            inlineStyleFor(
                                tag, attrs, customFontName, customFontFamily
                            )
                        )
                    }
                }
                else -> {
                    //未知标签：只剥标签，文字保留（块级未知标签先断段）
                    if (tag in BLOCK_TAGS) flushBlock()
                }
            }
        }
        flushBlock(codeBlock = inPre)
        return blocks.ifEmpty {
            listOf(
                AnnouncementBlock.TextBlock(
                    AnnotatedString(body.trim().take(2000))
                )
            )
        }
    }

    private data class ParsedStyle(
        val span: SpanStyle = SpanStyle(),
        val align: TextAlign? = null,
        val lineHeightSp: Float? = null
    )

    private fun inlineStyleFor(
        tag: String,
        attrs: Map<String, String>,
        customFontName: String?,
        customFontFamily: FontFamily?
    ): InlineStyle {
        var span = when (tag) {
            "b", "strong" -> SpanStyle(fontWeight = FontWeight.Bold)
            "i", "em" -> SpanStyle(fontStyle = FontStyle.Italic)
            "u" -> SpanStyle(textDecoration = TextDecoration.Underline)
            "s" -> SpanStyle(textDecoration = TextDecoration.LineThrough)
            "code" -> SpanStyle(
                fontFamily = FontFamily.Monospace,
                background = Color(0x22000000)
            )
            "a" -> SpanStyle(
                color = Color(0xFF1E88E5),
                textDecoration = TextDecoration.Underline
            )
            else -> SpanStyle()
        }
        if (tag == "font") {
            attrs["color"]?.let { parseColor(it)?.let { c ->
                span = span.merge(SpanStyle(color = c))
            } }
            attrs["face"]?.let { face ->
                fontFamilyFor(face, customFontName, customFontFamily)
                    ?.let { span = span.merge(SpanStyle(fontFamily = it)) }
            }
            attrs["size"]?.toIntOrNull()?.let { size ->
                //HTML font size 1..7 粗略映射，钳制防撑爆弹窗
                val sp = (10 + size.coerceIn(1, 7) * 2).coerceIn(10, 40)
                span = span.merge(SpanStyle(fontSize = sp.sp))
            }
        }
        val style = parseStyle(attrs["style"], customFontName, customFontFamily)
        span = span.merge(style.span)
        val link = if (tag == "a") {
            attrs["href"]?.trim()
                ?.takeIf { it.startsWith("https://") && it.length <= 2048 }
        } else {
            null
        }
        //非 https 链接只保留文字样式，不可点
        return InlineStyle(span = span, linkUrl = link)
    }

    /** style 白名单解析：定位/动画/未知属性一律丢弃。 */
    private fun parseStyle(
        style: String?,
        customFontName: String?,
        customFontFamily: FontFamily?
    ): ParsedStyle {
        if (style.isNullOrBlank()) return ParsedStyle()
        var span = SpanStyle()
        var align: TextAlign? = null
        var lineHeight: Float? = null
        for (decl in style.split(";")) {
            val parts = decl.split(":", limit = 2)
            if (parts.size != 2) continue
            val prop = parts[0].trim().lowercase()
            val value = parts[1].trim()
                .removeSuffix("!important").trim()
            when (prop) {
                "color" -> parseColor(value)?.let {
                    span = span.merge(SpanStyle(color = it))
                }
                "background-color" -> parseColor(value)?.let {
                    span = span.merge(SpanStyle(background = it))
                }
                "font-size" -> parseFontSize(value)?.let {
                    span = span.merge(SpanStyle(fontSize = it.sp))
                }
                "font-family" -> fontFamilyFor(
                    value, customFontName, customFontFamily
                )?.let { span = span.merge(SpanStyle(fontFamily = it)) }
                "font-weight" -> {
                    val weight = when (value.lowercase()) {
                        "bold", "bolder" -> FontWeight.Bold
                        "normal" -> FontWeight.Normal
                        "600" -> FontWeight.SemiBold
                        "500" -> FontWeight.Medium
                        "300" -> FontWeight.Light
                        else -> value.toIntOrNull()
                            ?.coerceIn(100, 900)
                            ?.let { FontWeight(it) }
                    }
                    weight?.let {
                        span = span.merge(SpanStyle(fontWeight = it))
                    }
                }
                "font-style" -> when (value.lowercase()) {
                    "italic", "oblique" ->
                        span = span.merge(
                            SpanStyle(fontStyle = FontStyle.Italic)
                        )
                    "normal" ->
                        span = span.merge(
                            SpanStyle(fontStyle = FontStyle.Normal)
                        )
                }
                "text-align" -> align = when (value.lowercase()) {
                    "center" -> TextAlign.Center
                    "right", "end" -> TextAlign.End
                    "left", "start" -> TextAlign.Start
                    "justify" -> TextAlign.Justify
                    else -> align
                }
                "line-height" -> lineHeight = parseLineHeight(value)
                //其余属性（position/animation/transform 等）全部丢弃
            }
        }
        return ParsedStyle(span, align, lineHeight)
    }

    private fun parseColor(value: String): Color? {
        val v = value.trim().lowercase()
        NAMED_COLORS[v]?.let { return it }
        val hex = v.removePrefix("#")
        if (hex.length == 6 && hex.all { it in "0123456789abcdef" }) {
            return Color(0xFF000000 or hex.toLong(16))
        }
        if (hex.length == 8 && hex.all { it in "0123456789abcdef" }) {
            return Color(hex.toLong(16))
        }
        val rgb = Regex("""rgb\(\s*(\d{1,3})\s*,\s*(\d{1,3})\s*,\s*(\d{1,3})\s*\)""")
            .matchEntire(v) ?: return null
        val (r, g, b) = rgb.destructured
        return Color(
            r.toInt().coerceIn(0, 255),
            g.toInt().coerceIn(0, 255),
            b.toInt().coerceIn(0, 255)
        )
    }

    private fun parseFontSize(value: String): Float? {
        val number = value.trim().lowercase()
            .removeSuffix("px").removeSuffix("sp").removeSuffix("pt")
            .toFloatOrNull() ?: return null
        return number.coerceIn(10f, 40f)
    }

    private fun parseLineHeight(value: String): Float? {
        val v = value.trim().lowercase()
        val number = v.removeSuffix("px").removeSuffix("sp")
            .toFloatOrNull() ?: return null
        //无单位倍数按 16sp 基准换算；带单位按 sp，统一钳制
        val sp = if (v.endsWith("px") || v.endsWith("sp")) number
            else number * 16f
        return sp.coerceIn(14f, 64f)
    }

    private fun fontFamilyFor(
        value: String,
        customFontName: String?,
        customFontFamily: FontFamily?
    ): FontFamily? {
        //取第一个字体名，去引号
        val name = value.split(",").firstOrNull()
            ?.trim()?.trim('\'', '"')?.takeIf { it.isNotEmpty() }
            ?: return null
        if (customFontName != null && customFontFamily != null &&
            name.equals(customFontName, ignoreCase = true)
        ) {
            return customFontFamily
        }
        return when (name.lowercase()) {
            "sans-serif", "sans", "system", "default" -> FontFamily.SansSerif
            "serif", "times", "times new roman", "georgia" -> FontFamily.Serif
            "monospace", "mono", "courier", "courier new" ->
                FontFamily.Monospace
            "cursive" -> FontFamily.Cursive
            else -> null
        }
    }

    private fun parseAttrs(token: String): Map<String, String> {
        val attrs = mutableMapOf<String, String>()
        val re = Regex(
            """([a-zA-Z-]+)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+))"""
        )
        for (m in re.findAll(token)) {
            val name = m.groupValues[1].lowercase()
            //on* 事件属性等一律不收，只收白名单
            if (name !in setOf(
                    "href", "src", "alt", "style", "color", "face", "size"
                )
            ) {
                continue
            }
            val value = m.groupValues[2].ifEmpty {
                m.groupValues[3].ifEmpty { m.groupValues[4] }
            }
            attrs[name] = decodeEntities(value)
        }
        return attrs
    }

    private fun decodeEntities(text: String): String {
        var result = text
            .replace("&nbsp;", " ")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
        result = Regex("""&#(\d{1,6});""").replace(result) { m ->
            m.groupValues[1].toIntOrNull()
                ?.takeIf { it in 32..0x10FFFF }
                ?.let { String(Character.toChars(it)) } ?: ""
        }
        result = Regex("""&#x([0-9a-fA-F]{1,6});""").replace(result) { m ->
            m.groupValues[1].toIntOrNull(16)
                ?.takeIf { it in 32..0x10FFFF }
                ?.let { String(Character.toChars(it)) } ?: ""
        }
        return result.replace("&amp;", "&")
    }

    private fun trimAnnotated(text: AnnotatedString): AnnotatedString {
        var start = 0
        var end = text.length
        while (start < end && text.text[start].isWhitespace()) start++
        while (end > start && text.text[end - 1].isWhitespace()) end--
        return if (start == 0 && end == text.length) text
            else text.subSequence(start, end)
    }
}

/** 自定义字体下载/缓存/校验：限 8MB、sha256 必对、失败回退系统字体。 */
object AnnouncementFontLoader {

    private const val MAX_FONT_BYTES = 8L * 1024 * 1024

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(false)
            .build()
    }

    suspend fun load(
        context: Context,
        font: AnnouncementFont
    ): FontFamily? = withContext(Dispatchers.IO) {
        runCatching {
            val ext = font.url.substringBefore("?")
                .substringAfterLast(".", "ttf").lowercase()
                .takeIf { it in setOf("ttf", "otf", "woff2") } ?: "ttf"
            val dir = File(context.filesDir, "announcement-fonts")
                .apply { mkdirs() }
            val file = File(dir, "${font.sha256.lowercase()}.$ext")
            if (!file.isFile || sha256(file) != font.sha256.lowercase()) {
                download(font.url, file)
                if (sha256(file) != font.sha256.lowercase()) {
                    file.delete()
                    return@runCatching null
                }
            }
            //woff2 等格式部分机型加载不了：回退系统字体，不报错
            val typeface = Typeface.createFromFile(file)
            FontFamily(typeface)
        }.getOrNull()
    }

    private fun download(url: String, target: File) {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "font http ${response.code}" }
            val body = response.body ?: error("font empty body")
            check(body.contentLength() in 1..MAX_FONT_BYTES) {
                "font too large"
            }
            val tmp = File(target.parentFile, target.name + ".tmp")
            body.byteStream().use { input ->
                tmp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        check(total <= MAX_FONT_BYTES) { "font too large" }
                        output.write(buffer, 0, read)
                    }
                }
            }
            check(tmp.renameTo(target)) { "font cache rename failed" }
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

/** 公告正文渲染：HTML 子集块列表，链接点击打开 https，图片限高占位。 */
@Composable
fun AnnouncementBody(announcement: Announcement) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var customFont by remember(announcement.font?.sha256) {
        mutableStateOf<FontFamily?>(null)
    }
    LaunchedEffect(announcement.font?.sha256) {
        val font = announcement.font ?: return@LaunchedEffect
        customFont = AnnouncementFontLoader.load(context, font)
    }
    val blocks = remember(announcement.body, customFont) {
        AnnouncementHtml.parse(
            body = announcement.body,
            customFontName = announcement.font?.family,
            customFontFamily = customFont
        )
    }
    Column {
        blocks.forEach { block ->
            when (block) {
                is AnnouncementBlock.TextBlock -> {
                    val style = MaterialTheme.typography.bodyMedium.copy(
                        textAlign = block.align ?: TextAlign.Start,
                        lineHeight = (block.lineHeightSp ?: 22f).sp
                    )
                    val modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (block.codeBlock) {
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x14000000))
                                    .padding(10.dp)
                            } else if (block.quote) {
                                Modifier.padding(start = 12.dp)
                            } else {
                                Modifier
                            }
                        )
                    @Suppress("DEPRECATION")
                    ClickableText(
                        text = block.text,
                        style = style.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = modifier,
                        onClick = { offset ->
                            block.text.getStringAnnotations("URL", offset, offset)
                                .firstOrNull()?.let { annotation ->
                                    if (annotation.item.startsWith("https://")) {
                                        runCatching {
                                            uriHandler.openUri(annotation.item)
                                        }
                                    }
                                }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                }
                is AnnouncementBlock.ImageBlock -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 80.dp, max = 240.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x14000000))
                    ) {
                        AsyncImage(
                            model = block.url,
                            contentDescription = block.alt
                                .takeIf { it.isNotBlank() },
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (block.alt.isNotBlank()) {
                            Text(
                                text = block.alt,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                AnnouncementBlock.RuleBlock -> {
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
