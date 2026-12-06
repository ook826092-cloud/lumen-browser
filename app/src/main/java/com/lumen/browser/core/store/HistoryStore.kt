package com.lumen.browser.core.store

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.lumen.browser.core.db.HistoryEntity
import com.lumen.browser.core.db.LumenDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class HistoryEntry(
    val url: String,
    val title: String,
    val visitedAt: Long,
)

/**
 * 浏览历史。
 *
 * 同一个 URL 只保留最新一次：靠 url 唯一索引 + REPLACE 冲突策略，一条 upsert 解决，
 * 不用先查再删。超过上限交给 SQL 的 pruneTo 裁掉最旧的。
 * 无痕标签不写这里（0.3.2 接无痕时直接不调用 record）。
 */
class HistoryStore(context: Context) {

    private val dao = LumenDatabase.get(context.applicationContext).history()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val items = mutableStateListOf<HistoryEntry>()

    init {
        scope.launch {
            dao.observe(MAX_ENTRIES).collect { rows ->
                items.clear()
                items.addAll(rows.map { HistoryEntry(it.url, it.title, it.visitedAt) })
            }
        }
    }

    fun record(url: String, title: String) {
        if (url.isBlank() || url == "about:blank" || url.startsWith("about:")) return
        scope.launch {
            dao.upsert(
                HistoryEntity(
                    url = url,
                    title = title.ifBlank { url },
                    visitedAt = System.currentTimeMillis(),
                ),
            )
            dao.pruneTo(MAX_ENTRIES)
        }
    }

    fun clear() {
        scope.launch { dao.clear() }
    }

    fun remove(url: String) {
        scope.launch { dao.delete(url) }
    }

    private companion object {
        const val MAX_ENTRIES = 500
    }
}
