/*
 * Provenance: ZyNova （原创新增）
 * Source: ZyNova module file; it also carries an upstream
 * copyright header below — upstream portions remain under their
 * original license (GPL-3.0), ZyNova material under the license below.
 * Copyright: ZyNova contributors for ZyNova material;
 * upstream authors for upstream portions (see header below).
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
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

package com.movtery.zalithlauncher.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.util.Base64
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.webkit.ConsoleMessage
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.toArgb
import androidx.webkit.WebViewAssetLoader
import com.movtery.zalithlauncher.game.account.wardrobe.EmptyCape
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.yggdrasil.PlayerProfile
import com.movtery.zalithlauncher.path.PathManager
import org.json.JSONObject
import java.io.File
import java.io.InputStream

@SuppressLint("SetJavaScriptEnabled")
class PlayerSkin(
    context: Context,
    localSkinsDir: File = PathManager.DIR_ACCOUNT_SKIN,
    localCapeDir: File = PathManager.DIR_ACCOUNT_CAPE,
) {
    /**
     * 皮肤 / 披风的**真实**位置（公共目录 `/ZyNova/.Minecraft/account_skins`）。
     */
    private val sourceSkinsDir: File = localSkinsDir
    private val sourceCapesDir: File = localCapeDir

    /**
     * WebView 实际读取的位置：应用**内部缓存**。
     *
     * ⚠️ 这里绝对不能直接注册公共目录：`WebViewAssetLoader.InternalStoragePathHandler`
     * 只接受「应用内部存储」下的目录，传公共目录会抛
     * `IllegalArgumentException: The given directory ... doesn't exist under an allowed
     * app internal storage directory`，表现就是**一进账号管理就崩溃**。
     * 所以先注册内部缓存目录，加载哪张皮肤时再把那张图镜像过来（64×64 的 PNG，代价可以忽略）。
     */
    private val servedSkinsDir: File = File(PathManager.DIR_CACHE, "skinview/skins").apply { mkdirs() }
    private val servedCapesDir: File = File(PathManager.DIR_CACHE, "skinview/capes").apply { mkdirs() }

    private val assetLoader = WebViewAssetLoader.Builder()
        .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
        .addPathHandler(
            "/skins/",
            WebViewAssetLoader.InternalStoragePathHandler(context, servedSkinsDir)
        )
        .addPathHandler(
            "/capes/",
            WebViewAssetLoader.InternalStoragePathHandler(context, servedCapesDir)
        )
        .build()

    /**
     * 把源文件镜像到可被 WebView 读取的目录，成功返回文件名（不带路径）。
     *
     * 源文件不存在就直接返回 null，调用方会回退到默认皮肤。
     */
    private fun mirror(source: File, targetDir: File, name: String): String? {
        return runCatching {
            if (!source.isFile) return null
            val target = File(targetDir, name)
            val outdated = !target.exists() ||
                target.length() != source.length() ||
                target.lastModified() < source.lastModified()
            if (outdated) {
                source.copyTo(target, overwrite = true)
                target.setLastModified(source.lastModified())
            }
            name
        }.getOrNull()
    }

    /**
     * 皮肤/披风 id 来自账号数据与服务端资料，必须是单个安全文件名片段：
     * 含 `/`、`..` 的 id 能让 mirror 读/写到镜像目录之外（低危汇总 mirror 路径拼接），
     * 不合规直接当作没有这张图。
     */
    private fun safeImageId(id: String): String? =
        id.takeIf { it.matches(Regex("[A-Za-z0-9_-]{1,64}")) }

    /** 镜像账号皮肤；返回可在 `/skins/` 下访问的文件名 */
    private fun mirrorSkin(id: String): String? = safeImageId(id)?.let { safeId ->
        mirror(File(sourceSkinsDir, "$safeId.png"), servedSkinsDir, "$safeId.png")
    }

    /** 镜像披风；返回可在 `/capes/` 下访问的文件名 */
    private fun mirrorCape(id: String): String? = safeImageId(id)?.let { safeId ->
        mirror(File(sourceCapesDir, "$safeId.png"), servedCapesDir, "$safeId.png")
    }

    private var webview: WebView? = null

    private val skinView = AssetsUrlBuilder()
        .append("assets")
        .append("skinview")
        .append("skinview.html")
        .toString()

    private val defaultSkin = AssetsUrlBuilder()
        .append("assets")
        .append("steve.png")
        .toString()

    /**
     * @param onLongPress 长按模型回调（主界面人物模型设置面板入口，
     * 灵感来自 FCL 皮肤模型设置菜单，ZyNova 改为长按触发）。
     * 监听只观察不消费事件：短按、拖动旋转、双击回正与原来一致；
     * 按住不动超过长按时长才触发，移动超过触摸阈值即取消。
     */
    fun loadWebView(
        context: Context,
        onPageFinished: () -> Unit = {},
        onLongPress: (() -> Unit)? = null
    ): WebView {
        val view = WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                //皮肤预览只走 WebViewAssetLoader 的 https 虚拟域名，
                //不需要也不应开 file/content 访问（低危汇总）
                allowFileAccess = false
                allowContentAccess = false
                loadWithOverviewMode = true
                useWideViewPort = true
            }
            setBackgroundColor(Transparent.toArgb())
            overScrollMode = WebView.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            webViewClient = object : WebViewClient() {
                //只允许停留在资产虚拟域名内，页面内任何外跳都拦截
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    return request?.url?.host != "appassets.androidplatform.net"
                }

                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url)
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    onPageFinished()
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                    Log.d(
                        "WebViewConsole", (consoleMessage.message()
                                + " (line " + consoleMessage.lineNumber() + ")")
                    )
                    return true
                }

                override fun onJsAlert(view: WebView?, url: String?, message: String, result: JsResult): Boolean {
                    Log.d("WebViewAlert", message)
                    result.confirm()
                    return true
                }
            }

            if (onLongPress != null) {
                val handler = Handler(Looper.getMainLooper())
                val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
                var downX = 0f
                var downY = 0f
                var longPressRunnable: Runnable? = null
                fun cancelLongPress() {
                    longPressRunnable?.let { handler.removeCallbacks(it) }
                    longPressRunnable = null
                }
                setOnTouchListener { view, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            downX = event.x
                            downY = event.y
                            cancelLongPress()
                            val runnable = Runnable {
                                longPressRunnable = null
                                view.performHapticFeedback(
                                    HapticFeedbackConstants.LONG_PRESS
                                )
                                onLongPress()
                            }
                            longPressRunnable = runnable
                            handler.postDelayed(
                                runnable,
                                ViewConfiguration.getLongPressTimeout().toLong()
                            )
                        }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = event.x - downX
                            val dy = event.y - downY
                            if (dx * dx + dy * dy > touchSlop * touchSlop) {
                                cancelLongPress()
                            }
                        }
                        MotionEvent.ACTION_UP,
                        MotionEvent.ACTION_CANCEL,
                        MotionEvent.ACTION_POINTER_DOWN -> cancelLongPress()
                    }
                    //不消费：事件继续交给 WebView 做拖动旋转/双击回正
                    false
                }
            }
            loadUrl(skinView)
        }
        this.webview = view
        return view
    }

    fun loadSkin(skinId: String?, model: SkinModelType?) {
        val modelString = model?.takeIf { it != SkinModelType.NONE }?.modelType ?: "auto-detect"
        val jsUrl = skinId?.let { id ->
            mirrorSkin(id)?.let { fileName ->
                AssetsUrlBuilder()
                    .append("skins")
                    .append(fileName)
                    .toString()
            }
        } ?: defaultSkin
        //拼 JS 时所有字符串参数都过 JSONObject.quote 转义，
        //id/URL 里混入引号也不能逃逸出字符串字面量（低危汇总 cape id 转义）
        webview?.evaluateJavascript(
            "loadSkin(${JSONObject.quote(jsUrl)}, ${JSONObject.quote(modelString)})", null
        )
    }

    fun loadSkin(inputStream: InputStream?, model: SkinModelType?) {
        inputStream?.asBase64Image()?.let { dataUrl ->
            val modelString = model.takeIf { it != SkinModelType.NONE }?.modelType ?: "auto-detect"
            webview?.evaluateJavascript(
                "loadSkin(${JSONObject.quote(dataUrl)}, ${JSONObject.quote(modelString)})", null
            )
        } ?: run {
            loadSkin(skinId = null, model)
        }
    }

    fun loadCape(cape: PlayerProfile.Cape?) {
        val path = cape?.takeIf { it != EmptyCape }?.id?.let { id ->
            mirrorCape(id)?.let { fileName ->
                AssetsUrlBuilder()
                    .append("capes")
                    .append(fileName)
                    .toString()
            }
        }
        val jsUrl = path?.let { JSONObject.quote(it) } ?: "null"
        webview?.evaluateJavascript("loadCape($jsUrl)", null)
    }

    fun loadCape(inputStream: InputStream?) {
        inputStream?.asBase64Image()?.let { dataUrl ->
            webview?.evaluateJavascript("loadCape(${JSONObject.quote(dataUrl)})", null)
        } ?: run {
            loadCape(cape = null)
        }
    }

    fun resetSkin() {
        loadSkin(skinId = null, SkinModelType.NONE)
        loadCape(cape = null)
    }

    fun startAnim(
        animation: ModelAnimation,
        speed: Float? = null
    ) {
        webview?.evaluateJavascript(
            "startAnim(${JSONObject.quote(animation.name)}, $speed)",
            null
        )
    }

    /** 停止模型动画（skin_preview animation=none）。 */
    fun stopAnim() {
        webview?.evaluateJavascript("stopAnim()", null)
    }

    /** 缓慢自转开关（skin_preview rotate）。 */
    fun setAutoRotate(enabled: Boolean) {
        webview?.evaluateJavascript("setAutoRotate($enabled)", null)
    }

    /** 自转开关 + 速度（人物模型设置面板；速度为倍数，如 1.2）。 */
    fun setAutoRotate(enabled: Boolean, speed: Float) {
        val safeSpeed = speed.takeIf { it.isFinite() }?.coerceIn(0.1f, 5f) ?: 1.2f
        webview?.evaluateJavascript("setAutoRotate($enabled, $safeSpeed)", null)
    }

    /** 皮肤外层（第二层）显隐（人物模型设置面板）。 */
    fun setOuterLayerVisible(visible: Boolean) {
        webview?.evaluateJavascript("setOuterLayerVisible($visible)", null)
    }

    /** 点击弹跳压扁开关（人物模型设置面板，默认开）。 */
    fun setTapSquash(enabled: Boolean) {
        webview?.evaluateJavascript("setTapSquash($enabled)", null)
    }

    /** 人物模型音效开关（点击/压扁/动画配套音效，默认开）。 */
    fun setModelSound(enabled: Boolean) {
        webview?.evaluateJavascript("setModelSound($enabled)", null)
    }

    fun setAzimuthAndPitch(azimuthDeg: Int, pitchDeg: Int, distance: Int = 60) {
        webview?.evaluateJavascript(
            "setAzimuthAndPitch($azimuthDeg, $pitchDeg, $distance)",
            null
        )
    }

    /**
     * 销毁 WebView 并释放资源
     * 应在包含该组件的 Composable 离开组合树时调用
     */
    fun destroy() {
        webview?.apply {
            stopLoading()
            loadUrl("about:blank")
            clearHistory()
            removeAllViews()
            destroy()
        }
        webview = null
    }

    private fun InputStream.asBase64Image(): String {
        return readBytes().let { bytes ->
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            "data:image/png;base64,$base64"
        }
    }
}

enum class ModelAnimation {
    DefaultIdle,
    NewIdle,
    Walking,
    Running,
    Flying,
    Wave,
    Crouch,
    Hit,
    Swimming,
    HandsUpRunning,
    HandsUpJumping,
    FriendWine,
    IdleVariants,
    HiddenDance
}

private class AssetsUrlBuilder {
    private val builder = StringBuilder()

    init {
        builder.append("https://appassets.androidplatform.net")
    }

    fun append(path: String): AssetsUrlBuilder {
        builder.append("/")
        builder.append(path)
        return this
    }

    override fun toString(): String {
        return builder.toString()
    }
}