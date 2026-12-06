package com.lumen.browser.core.search

import android.content.Context
import com.lumen.browser.R
import kotlinx.serialization.Serializable
import java.net.URLEncoder

/**
 * 一个搜索提供者。
 *
 * 内置的走字符串资源，自定义的用用户填的名字；两者对上层完全一样。
 * 地址由「前缀 + 编码后的关键词 + 后缀」拼成，兼容 `?q=%s&lang=zh` 这类带尾巴的模板。
 */
sealed interface SearchProvider {
    val id: String
    val queryUrl: String

    /** 关键词之后的部分，默认没有。 */
    val querySuffix: String get() = ""

    fun searchUrl(query: String): String =
        queryUrl + URLEncoder.encode(query, "UTF-8") + querySuffix

    fun label(context: Context): String
}

data class BuiltinEngine(
    override val id: String,
    val labelRes: Int,
    override val queryUrl: String,
) : SearchProvider {
    override fun label(context: Context): String = context.getString(labelRes)
}

/** 用户自定义的搜索引擎，落盘在 search_engines.json。 */
@Serializable
data class CustomEngine(
    override val id: String,
    val name: String,
    override val queryUrl: String,
    val suffix: String = "",
) : SearchProvider {
    override val querySuffix: String get() = suffix

    override fun label(context: Context): String = name
}

/** 解析后的模板。 */
data class SearchTemplate(val prefix: String, val suffix: String)

object SearchEngines {

    /** 内置清单。顺序就是设置页的展示顺序。 */
    val builtins: List<BuiltinEngine> = listOf(
        BuiltinEngine("bing", R.string.engine_bing, "https://cn.bing.com/search?q="),
        BuiltinEngine("google", R.string.engine_google, "https://www.google.com/search?q="),
        BuiltinEngine("ddg", R.string.engine_ddg, "https://duckduckgo.com/?q="),
        // Ecosia：德国环保搜索引擎，广告收入拿去种树，结果由 Bing 提供
        BuiltinEngine("ecosia", R.string.engine_ecosia, "https://www.ecosia.org/search?q="),
        BuiltinEngine("baidu", R.string.engine_baidu, "https://www.baidu.com/s?wd="),
        BuiltinEngine("yandex", R.string.engine_yandex, "https://yandex.com/search/?text="),
    )

    val default: BuiltinEngine get() = builtins.first()

    fun fromId(id: String?, customs: List<CustomEngine>): SearchProvider =
        customs.firstOrNull { it.id == id } ?: builtins.firstOrNull { it.id == id } ?: default

    /**
     * 把用户填的模板拆成「前缀 + 后缀」。
     *
     * 支持 `%s` 和 `{query}`；没有占位符、或不是 http(s) 开头的，判无效。
     * 关键词放在中间也行：`https://x.com/s?q=%s&lang=zh` → 前缀 ...q=、后缀 &lang=zh。
     */
    fun parseTemplate(raw: String): SearchTemplate? {
        var text = raw.trim()
        if (text.isEmpty()) return null
        text = text.replace("{query}", "%s")
        if (!text.startsWith("http://") && !text.startsWith("https://")) return null
        if (!text.contains("%s")) return null

        val index = text.indexOf("%s")
        val prefix = text.substring(0, index)
        // 后面的占位符不再生效，直接去掉，避免重复拼关键词
        val suffix = text.substring(index + 2).replace("%s", "")
        return SearchTemplate(prefix = prefix, suffix = suffix)
    }
}
