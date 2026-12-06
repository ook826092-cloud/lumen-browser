package com.lumen.browser.browser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 单个标签页的 UI 状态。
 *
 * M0 只有一页，所以状态直接放 Activity 里；M1 上标签页后改成 ViewModel + 列表。
 */
class BrowserUiState(val homepage: String = DEFAULT_HOME) {

    var url by mutableStateOf(homepage)
    var input by mutableStateOf(homepage)
    var title by mutableStateOf("")
    var progress by mutableIntStateOf(0)
    var loading by mutableStateOf(false)
    var canBack by mutableStateOf(false)
    var canForward by mutableStateOf(false)

    /** 用户正在改地址栏时，不要用页面回调把输入框冲掉 */
    var editing by mutableStateOf(false)

    fun normalize(raw: String): String {
        val t = raw.trim()
        if (t.isEmpty()) return homepage
        if (t.startsWith("http://") || t.startsWith("https://") ||
            t.startsWith("about:") || t.startsWith("file:") || t.startsWith("data:")
        ) return t
        // 看着像域名就当网址，否则当搜索词
        if (!t.contains(' ') && t.contains('.')) return "https://$t"
        return SEARCH_BASE + java.net.URLEncoder.encode(t, "UTF-8")
    }

    companion object {
        const val DEFAULT_HOME = "https://www.bing.com"
        const val SEARCH_BASE = "https://www.bing.com/search?q="
    }
}
