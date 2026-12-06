package com.lumen.browser.core.search

import com.lumen.browser.R
import java.net.URLEncoder

/**
 * 搜索引擎清单。
 *
 * 搜索只在地址栏输入的是"词"时才发生；输入的是网址就直接访问。
 * 默认必应，可在设置里换。
 */
enum class SearchEngine(
    val id: String,
    val labelRes: Int,
    val queryUrl: String,
) {
    BING("bing", R.string.engine_bing, "https://cn.bing.com/search?q="),
    GOOGLE("google", R.string.engine_google, "https://www.google.com/search?q="),
    DUCKDUCKGO("ddg", R.string.engine_ddg, "https://duckduckgo.com/?q="),
    BAIDU("baidu", R.string.engine_baidu, "https://www.baidu.com/s?wd="),
    YANDEX("yandex", R.string.engine_yandex, "https://yandex.com/search/?text=");

    fun searchUrl(query: String): String = queryUrl + URLEncoder.encode(query, "UTF-8")

    companion object {
        fun fromId(id: String?): SearchEngine = entries.firstOrNull { it.id == id } ?: BING
    }
}
