package com.lumen.browser.core.store

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.lumen.browser.core.db.BookmarkEntity
import com.lumen.browser.core.db.LumenDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class Bookmark(
    val url: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * 书签仓库。
 *
 * 数据落在 Room 的 `bookmarks` 表里，url 当主键天然去重。
 * 对外还是暴露一个内存列表给 Compose 直接读，数据库变化由 Flow 推过来。
 */
class BookmarkStore(context: Context) {

    private val dao = LumenDatabase.get(context.applicationContext).bookmarks()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val items = mutableStateListOf<Bookmark>()

    init {
        scope.launch {
            dao.observe().collect { rows ->
                items.clear()
                items.addAll(rows.map { Bookmark(it.url, it.title, it.createdAt) })
            }
        }
    }

    fun contains(url: String): Boolean = items.any { it.url == url }

    /** 返回 true 表示这次是"加"进去了，false 表示移除了。 */
    fun toggle(url: String, title: String): Boolean {
        val exists = items.any { it.url == url }
        scope.launch {
            if (exists) {
                dao.delete(url)
            } else {
                dao.upsert(
                    BookmarkEntity(
                        url = url,
                        title = title.ifBlank { url },
                        createdAt = System.currentTimeMillis(),
                        sortOrder = 0,
                    ),
                )
            }
        }
        return !exists
    }

    fun remove(url: String) {
        scope.launch { dao.delete(url) }
    }

    fun rename(url: String, title: String) {
        scope.launch { dao.rename(url, title) }
    }
}
