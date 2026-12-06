package com.lumen.browser.core.search

import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 搜索联想。
 *
 * 每家引擎挖一个公开的 suggest 接口，返回的都是「第一项是原词、第二项是字符串数组」，
 * 少部分（百度）外面裹了层 JS 调用，得先把 `{...}` 抠出来。
 *
 * 设计取舍：
 *  - 只用 HttpURLConnection，不引第三方解析器，省得跟内核抢网络栈
 *  - 300ms 防抖和「组词中不发」由 UI 层控，这里只负责一次性取
 *  - 同一 (引擎, 关键词) 缓存 5 分钟，来回删字不会把接口打爆
 *  - 任何异常都吞掉返回空表：联想失败不该弹错误，也不该挡住"直接搜索"
 */
object SuggestProvider {

    /** 缓存键带上引擎 id，换引擎不会读到上一家的候选 */
    private val cache = LruCache<String, Entry>(96)

    private data class Entry(val at: Long, val items: List<String>)

    private const val TTL_MS = 5 * 60 * 1000L
    private const val TIMEOUT_MS = 4000

    /**
     * 取一家引擎对一个词的联想。
     *
     * @return 去重、去空、最长 8 条；失败或没配接口时返回空表
     */
    suspend fun suggest(engine: SearchProvider, query: String): List<String> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()

        val key = engine.id + "\u0000" + q
        cache.get(key)?.let { if (System.currentTimeMillis() - it.at < TTL_MS) return it.items }

        val endpoint = endpointOf(engine, q) ?: return emptyList()
        val items = withContext(Dispatchers.IO) { fetch(endpoint) }
        if (items.isNotEmpty()) cache.put(key, Entry(System.currentTimeMillis(), items))
        return items
    }

    /** 每家的接口地址。没有对应接口的自定义引擎退化成 Bing 的格式。 */
    private fun endpointOf(engine: SearchProvider, q: String): String? {
        val e = URLEncoder.encode(q, "UTF-8")
        return when (engine.id) {
            "bing" -> "https://api.bing.com/osjson.aspx?query=$e"
            // 百度只给 GBK 之外的 utf-8 时是这段；外面包一层 window.baidu.sug(...)
            "baidu" -> "https://suggestion.baidu.com/su?wd=$e&json=2&ie=utf-8&cb="
            "google" -> "https://suggestqueries.google.com/complete/search?client=firefox&ie=utf-8&oe=utf-8&hl=zh-CN&q=$e"
            "ddg" -> "https://duckduckgo.com/ac/?q=$e&type=list"
            "ecosia" -> "https://ac.ecosia.org/autocomplete?q=$e&type=list"
            "yandex" -> "https://suggest.yandex.com/suggest-ff.cgi?part=$e"
            // 自定义引擎没有公开接口，用 Bing 的格式碰运气；拿不到就是空表
            else -> "https://api.bing.com/osjson.aspx?query=$e"
        }
    }

    private fun fetch(endpoint: String): List<String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android) Lumen")
                setRequestProperty("Accept", "application/json,text/javascript,*/*")
            }
            if (conn.responseCode !in 200..299) return emptyList()
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            parse(body)
        } catch (_: Throwable) {
            emptyList()
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    /**
     * 解析两种形态：
     *  1. 标准 JSON 数组 `["词", ["候选1", "候选2"]]`
     *  2. 包了 JS 的 `window.baidu.sug({"q":"词","s":["候选1"]});`
     */
    private fun parse(body: String): List<String> {
        val text = body.trim()
        if (text.isEmpty()) return emptyList()

        runCatching { parseStandard(JSONArray(text)) }.getOrNull()?.let { return it }

        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start in 0 until end) {
            val slice = text.substring(start, end + 1)
            runCatching {
                val obj = JSONObject(slice)
                val arr = obj.optJSONArray("s") ?: return@runCatching emptyList<String>()
                toStrings(arr)
            }.getOrNull()?.let { return it }
        }
        return emptyList()
    }

    private fun parseStandard(arr: JSONArray): List<String> {
        // 标准格式：第 1 项是原词，第 2 项是候选数组
        val inner = arr.optJSONArray(1) ?: return emptyList()
        return toStrings(inner)
    }

    private fun toStrings(arr: JSONArray): List<String> {
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val v = arr.optString(i).trim()
            if (v.isNotEmpty() && !out.contains(v)) out += v
            if (out.size >= 8) break
        }
        return out
    }
}
