package com.lumen.browser.core.store

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class Bookmark(
    val url: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * 书签仓库。
 *
 * 存 JSON 文件，写的时候整份覆盖。书签量级几百条，够用；
 * 等要支持多设备同步或者上万条，再换 Room。
 */
class BookmarkStore(context: Context) {

    private val file = File(context.filesDir, "bookmarks.json")
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    val items = mutableStateListOf<Bookmark>()

    init {
        runCatching {
            if (file.exists() && file.length() > 0) {
                items.addAll(json.decodeFromString<List<Bookmark>>(file.readText()))
            }
        }
    }

    fun contains(url: String): Boolean = items.any { it.url == url }

    fun toggle(url: String, title: String): Boolean {
        val existing = items.indexOfFirst { it.url == url }
        return if (existing >= 0) {
            items.removeAt(existing)
            persist()
            false
        } else {
            items.add(0, Bookmark(url = url, title = title.ifBlank { url }))
            persist()
            true
        }
    }

    fun remove(url: String) {
        if (items.removeAll { it.url == url }) persist()
    }

    fun rename(url: String, title: String) {
        val index = items.indexOfFirst { it.url == url }
        if (index >= 0) {
            items[index] = items[index].copy(title = title)
            persist()
        }
    }

    private fun persist() {
        runCatching { file.writeText(json.encodeToString(items.toList())) }
    }
}
