package com.lumen.browser.browser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import com.lumen.browser.core.download.DownloadSpec
import com.lumen.browser.core.net.RedirectGuard
import com.lumen.browser.core.store.AppSettings
import com.lumen.browser.core.store.HistoryStore
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.WebResponse

/**
 * 一个标签页 = 一个 GeckoSession + 一份 UI 状态 + 一个重定向守卫。
 *
 * 标签页之间的 Session 互相独立：Cookie 共用（同一运行时），
 * 历史、返回栈、页面状态各自独立，这是浏览器的正常语义。
 */
class BrowserTab(
    val id: Long,
    runtime: GeckoRuntime,
    private val settings: AppSettings,
    private val history: HistoryStore,
    private val onRedirectBlocked: (host: String, reason: RedirectGuard.BlockReason) -> Unit,
    /** 内核认出"这是个下载"时回调，交给 DownloadManager 判断弹不弹 */
    private val onExternalDownload: (DownloadSpec) -> Unit = {},
    /** 长按网页元素，交给上层画自己的菜单 */
    private val onLongPress: (GeckoSession.ContentDelegate.ContextElement) -> Unit = {},
) {

    val state = BrowserUiState()

    /** 一开始就按移动端要页面：viewport 与 UA 都锁 mobile，省掉"先桌面再回退"的一轮。 */
    val session = GeckoSession(
        GeckoSessionSettings.Builder()
            .viewportMode(GeckoSessionSettings.VIEWPORT_MODE_MOBILE)
            .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_MOBILE)
            .build()
    )

    private val guard = RedirectGuard(
        mode = { settings.redirectMode },
        maxRedirects = { settings.maxRedirects },
        onBlocked = { host, reason -> onRedirectBlocked(host, reason) },
    )

    init {
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                if (url == "about:blank") return
                state.loading = true
                state.showStart = false
                state.firstPaint = false
                state.firstPaintAt = 0L
                state.loadGen++
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                state.loading = false
                state.progress = 0
                // 兜底：某些页面不触发首帧回调，加载结束也放行
                if (!state.firstPaint) state.firstPaintAt = android.os.SystemClock.elapsedRealtime()
                state.firstPaint = true
                if (success && state.url.isNotBlank()) {
                    history.record(state.url, state.title)
                    // 页面落定后顺手抓一张缩略图，标签墙打开时就不必等
                    captureThumb()
                }
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                state.progress = progress
            }
        }

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                session: GeckoSession,
                url: String?,
                perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
                hasUserGesture: Boolean,
            ) {
                if (url.isNullOrBlank() || url == "about:blank") return
                state.url = url
                state.showStart = false
                if (!state.editing) state.input = url
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                state.canBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                state.canForward = canGoForward
            }

            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest,
            ): GeckoResult<AllowOrDeny> {
                val allowed = guard.shouldAllow(
                    url = request.uri,
                    isRedirect = request.isRedirect,
                    currentUrl = state.url,
                )
                // 跳转前先抓一张旧页面，加载期间拿它做模糊垫底（33.9）。
                // 只抓主文档、非重定向的那一次；子资源不走这里。
                if (allowed && !request.isRedirect && state.url.isNotBlank()) {
                    captureBeforeNavigate(session)
                }
                return GeckoResult.fromValue(if (allowed) AllowOrDeny.ALLOW else AllowOrDeny.DENY)
            }
        }

        // 滚动联动：内核每滚一点就报一次，交给状态机决定顶栏底栏收不收
        session.scrollDelegate = object : GeckoSession.ScrollDelegate {
            override fun onScrollChanged(session: GeckoSession, scrollX: Int, scrollY: Int) {
                state.onScroll(scrollY)
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                state.title = title.orEmpty()
            }

            override fun onFirstContentfulPaint(session: GeckoSession) {
                // 首帧往往还是"没样式的骨架"，记下时刻，遮罩再多盖一会儿让 CSS 落定
                state.firstPaintAt = android.os.SystemClock.elapsedRealtime()
                state.firstPaint = true
            }

            /**
             * 内核处理不了这个响应（下载、附件、二进制文件）时会走这里。
             *
             * 注意：response.body 只在回调期间有效，必须立刻处理或关掉；
             * 我们要断点续传，所以不用它给的数据流，只取元信息，自己重连。
             */
            override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
                val header = { name: String ->
                    response.headers.entries.firstOrNull {
                        it.key.equals(name, ignoreCase = true)
                    }?.value
                }
                val disposition = header("Content-Disposition")
                val mime = header("Content-Type")
                val length = header("Content-Length")?.toLongOrNull() ?: -1L
                val fileName = guessFileName(disposition, response.uri, mime)

                // 把内核这条流放掉，别让页面挂着
                runCatching { response.body?.close() }

                onExternalDownload(
                    DownloadSpec(
                        url = response.uri,
                        fileName = fileName,
                        totalBytes = length,
                        mime = mime,
                        pageUrl = state.url.takeIf { it.isNotBlank() },
                    ),
                )
            }

            /**
             * 长按网页元素。
             *
             * 返回 null 表示"这个菜单我们画了，内核别再画"，交互就完全由我们的
             * [LinkSheet] 接管：链接五条、图片四条、视频三条、文字四条。
             * 内核自己那套菜单是英文、样式也不归我们管，一律不用。
             */
            override fun onContextMenu(
                session: GeckoSession,
                screenX: Int,
                screenY: Int,
                element: GeckoSession.ContentDelegate.ContextElement,
            ): GeckoResult<GeckoSession.ContentDelegate.ContextElement>? {
                onLongPress(element)
                return null
            }
        }

        session.open(runtime)
    }

    fun load(url: String) {
        state.showStart = false
        state.editing = false
        state.input = url
        state.resetScroll()
        session.loadUri(url)
    }

    fun goHome() {
        // 只停掉当前加载，不再多发一次 about:blank；起始页是 Compose 盖在上面的
        runCatching { session.stop() }
        state.resetToStart()
    }

    fun reloadOrStop() {
        if (state.loading) session.stop() else session.reload()
    }

    /**
     * 抓一张当前画面给加载过渡用。
     *
     * 只留最新一张，旧的自然被替换掉；抓失败（刚启动、页面还没画）就当没有，
     * 上层退化成一底色 + 进度条，不会卡住加载。
     */
    private fun captureBeforeNavigate(session: GeckoSession) {
        runCatching {
            session.capturePixels().accept(
                { bitmap -> if (bitmap != null) state.lastShot = bitmap },
                { /* 抓不到就算了 */ },
            )
        }
    }

    /**
     * 抓一张标签墙用的缩略图。
     *
     * 原图是整屏像素，几十张标签一起存会吃掉几百兆；按宽度 480 缩一遍
     * （candy 的规则也是这个量级），既够 2 列网格看，也不至于糊。
     */
    fun captureThumb() {
        if (state.showStart && state.url.isBlank()) {
            state.thumb = null
            return
        }
        runCatching {
            session.capturePixels().accept(
                { bitmap ->
                    if (bitmap == null) return@accept
                    state.thumb = scaleThumb(bitmap)
                },
                { /* 抓不到留占位 */ },
            )
        }
    }

    private fun scaleThumb(src: android.graphics.Bitmap): android.graphics.Bitmap {
        val targetW = 480
        if (src.width <= targetW) return src
        val h = (src.height.toFloat() * targetW / src.width).toInt().coerceAtLeast(1)
        return android.graphics.Bitmap.createScaledBitmap(src, targetW, h, true)
    }

    fun close() {
        runCatching { session.close() }
    }
}

/**
 * 标签页集合。
 *
 * 上限先给 12，超过就把最老的、非当前标签关掉。
 * 关闭最后一个标签时自动补一个新的，保证永远至少有一页。
 */
class TabManager(
    private val runtime: GeckoRuntime,
    private val settings: AppSettings,
    private val history: HistoryStore,
    private val onRedirectBlocked: (host: String, reason: RedirectGuard.BlockReason) -> Unit,
    private val onExternalDownload: (DownloadSpec) -> Unit = {},
    private val onLongPress: (GeckoSession.ContentDelegate.ContextElement) -> Unit = {},
) {

    val tabs = mutableStateListOf<BrowserTab>()
    var currentIndex by mutableIntStateOf(0)
        private set

    private var nextId = 1L

    val current: BrowserTab?
        get() = tabs.getOrNull(currentIndex)

    fun newTab(): BrowserTab {
        if (tabs.size >= MAX_TABS) {
            val victim = tabs.indexOfFirst { it !== current }.takeIf { it >= 0 } ?: 0
            closeTab(victim)
        }
        val tab = BrowserTab(nextId++, runtime, settings, history, onRedirectBlocked, onExternalDownload, onLongPress)
        tabs.add(tab)
        currentIndex = tabs.lastIndex
        return tab
    }

    fun select(index: Int) {
        if (index in tabs.indices) currentIndex = index
    }

    fun closeTab(index: Int) {
        val tab = tabs.getOrNull(index) ?: return
        tab.close()
        tabs.removeAt(index)
        if (tabs.isEmpty()) {
            newTab()
        } else if (currentIndex >= tabs.size) {
            currentIndex = tabs.lastIndex
        } else if (index < currentIndex) {
            currentIndex--
        }
    }

    fun closeAll() {
        tabs.forEach { it.close() }
        tabs.clear()
    }

    private companion object {
        const val MAX_TABS = 12
    }
}

/**
 * 从 Content-Disposition 里猜测文件名。
 *
 * 优先级：filename*=UTF-8''xxx > filename="xxx" > URL 最后一段 > 兜底名字。
 * 都做一次百分号解码，因为中文文件名的 filename* 一定是编码过的。
 */
private fun guessFileName(disposition: String?, url: String, mime: String?): String {
    disposition?.let { d ->
        // RFC 5987 的 filename*=UTF-8''%E4%B8%AD%E6%96%87.pdf
        val star = Regex("filename\\*\\s*=\\s*[^']*''([^;]+)", RegexOption.IGNORE_CASE)
            .find(d)?.groupValues?.getOrNull(1)
        if (!star.isNullOrBlank()) {
            val decoded = runCatching { java.net.URLDecoder.decode(star.trim(), "UTF-8") }.getOrNull()
            if (!decoded.isNullOrBlank()) return sanitizeName(decoded)
        }
        val plain = Regex("filename\\s*=\\s*\"?([^\";]+)\"?", RegexOption.IGNORE_CASE)
            .find(d)?.groupValues?.getOrNull(1)
        if (!plain.isNullOrBlank()) {
            val decoded = runCatching { java.net.URLDecoder.decode(plain.trim(), "UTF-8") }.getOrNull()
            return sanitizeName(decoded ?: plain.trim())
        }
    }

    val last = url.substringBefore('#').substringBefore('?').trimEnd('/').substringAfterLast('/')
    if (last.isNotBlank() && last.contains('.')) {
        return sanitizeName(runCatching { java.net.URLDecoder.decode(last, "UTF-8") }.getOrDefault(last))
    }

    val ext = when {
        mime?.contains("zip") == true -> ".zip"
        mime?.contains("pdf") == true -> ".pdf"
        mime?.contains("apk") == true -> ".apk"
        mime?.contains("image") == true -> ".jpg"
        mime?.contains("video") == true -> ".mp4"
        else -> ".bin"
    }
    return "download_${System.currentTimeMillis()}$ext"
}

private fun sanitizeName(name: String): String {
    val cleaned = name
        .replace('/', '_')
        .replace('\\', '_')
        .replace("\u0000", "")
        .trim()
    return if (cleaned.isBlank()) "download_${System.currentTimeMillis()}.bin" else cleaned.take(120)
}
