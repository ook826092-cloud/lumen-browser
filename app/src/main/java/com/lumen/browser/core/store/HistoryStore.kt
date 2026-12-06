package com.lumen.browser.core.store

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class HistoryEntry(
    val url: String,
    val title: String,
    val visitedAt: Long,
)

/**
 * 浏览历史。
 *
 * 同一条 URL 只保留最新一次，超过上限裁掉最旧的。
 * 无痕标签不写这里（M1 接无痕时用独立会话，直接不调用 record）。
 */
class HistoryStore(context: Context) {

    private val file = File(context.filesDir, "history.json")
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    val items = mutableStateListOf<HistoryEntry>()

    init {
        runCatching {
            if (file.exists() && file.length() > 0) {
                items.addAll(json.decodeFromString<List<HistoryEntry>>(file.readText()))
            }
        }
    }

    fun record(url: String, title: String) {
        if (url.isBlank() || url == "about:blank" || url.startsWith("about:")) return
        val entry = HistoryEntry(url, title.ifBlank { url }, System.currentTimeMillis())
        val old = items.indexOfFirst { it.url == url }
        if (old >= 0) items.removeAt(old)
        items.add(0, entry)
        while (items.size > MAX_ENTRIES) items.removeAt(items.lastIndex)
        persist()
    }

    fun clear() {
        items.clear()
        persist()
    }

    fun remove(url: String) {
        if (items.removeAll { it.url == url }) persist()
    }

    private fun persist() {
        runCatching { file.writeText(json.encodeToString(items.toList())) }
    }

    private companion object {
        const val MAX_ENTRIES = 500
    }
}
