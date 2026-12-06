package com.lumen.browser.browser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lumen.browser.core.net.RedirectGuard
import com.lumen.browser.core.search.SearchProvider

/**
 * 单个标签页的 UI 状态。
 *
 * M1 起每个标签一份，由 [TabManager] 统一持有。
 */
class BrowserUiState {

    var url by mutableStateOf("")
    var input by mutableStateOf("")
    var title by mutableStateOf("")
    var progress by mutableIntStateOf(0)
    var loading by mutableStateOf(false)
    var canBack by mutableStateOf(false)
    var canForward by mutableStateOf(false)

    /** 起始页可见（还没访问任何网页） */
    var showStart by mutableStateOf(true)

    /** 当前页是否已经画出第一帧；没画之前盖遮罩，避免闪一下桌面版大字 */
    var firstPaint by mutableStateOf(false)

    /** 首帧发生的时刻（elapsedRealtime），0 表示还没画。遮罩再盖一小段时间让样式落定。 */
    var firstPaintAt by mutableLongStateOf(0L)

    /** 加载计数：每发起一次新文档加载就 +1。用来让内核遮罩"每次加载只盖一次"。 */
    var loadGen by mutableIntStateOf(0)

    /** 用户正在改地址栏时，不要用页面回调把输入框冲掉 */
    var editing by mutableStateOf(false)

    /**
     * 跳转前抓下的旧页面截图。
     *
     * 加载期间把它糊开垫在下面，新页面从糊里清晰起来——不给你看白屏。
     * 只存在内存里，关标签就没了；抓不到（冷启动、起始页）时为 null，退化成底色 + 进度条。
     */
    var lastShot by mutableStateOf<android.graphics.Bitmap?>(null)

    fun resetToStart() {
        url = ""
        input = ""
        title = ""
        progress = 0
        loading = false
        showStart = true
        firstPaint = false
        firstPaintAt = 0L
        editing = false
    }

    /**
     * 把地址栏里的东西变成可以加载的 URL。
     *
     * - 空 → null，回起始页，绝不跳任何网站
     * - 有协议头 → 原样
     * - 像域名 → 补 https://
     * - 其它 → 用当前搜索引擎搜
     * - 追踪中转 → 先拆包
     */
    fun normalize(raw: String, engine: SearchProvider, unwrapTracking: Boolean): String? {
        val text = raw.trim()
        if (text.isEmpty()) return null

        val direct = when {
            text.startsWith("http://") || text.startsWith("https://") ||
                text.startsWith("about:") || text.startsWith("file:") || text.startsWith("data:") -> text

            !text.contains(' ') && text.contains('.') && !text.endsWith(".") -> "https://$text"

            else -> engine.searchUrl(text)
        }
        return if (unwrapTracking) RedirectGuard.unwrapTracking(direct) else direct
    }
}
