package com.lumen.browser.core.store

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.lumen.browser.core.db.LumenDatabase
import com.lumen.browser.core.db.ShortcutEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class Shortcut(
    val id: String,
    val title: String,
    val url: String,
    val iconType: String = "letter",
    val iconValue: String = "",
    val sortOrder: Int = 0,
)

/**
 * 输入态的快捷方式。
 *
 * 跟书签分开：书签是"收藏的网页"，快捷方式是"常去的入口"。
 * 第一次启动塞四个内部入口，用户想要什么自己加。
 */
class ShortcutStore(context: Context) {

    private val dao = LumenDatabase.get(context.applicationContext).shortcuts()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val items = mutableStateListOf<Shortcut>()

    init {
        scope.launch {
            if (dao.count() == 0) {
                dao.upsertAll(defaults())
            }
            dao.observe().collect { rows ->
                items.clear()
                items.addAll(
                    rows.map { Shortcut(it.id, it.title, it.url, it.iconType, it.iconValue, it.sortOrder) },
                )
            }
        }
    }

    fun add(title: String, url: String) {
        val t = title.ifBlank { url }
        scope.launch {
            dao.upsert(
                ShortcutEntity(
                    id = "s_${System.currentTimeMillis()}",
                    title = t,
                    url = url,
                    sortOrder = items.size,
                ),
            )
        }
    }

    fun remove(id: String) {
        scope.launch { dao.delete(id) }
    }

    private fun defaults(): List<ShortcutEntity> = listOf(
        ShortcutEntity("s_bookmarks", "书签", "lumen://bookmarks", "letter", "书", 0),
        ShortcutEntity("s_history", "历史", "lumen://history", "letter", "历", 1),
        ShortcutEntity("s_settings", "设置", "lumen://settings", "letter", "设", 2),
        ShortcutEntity("s_about", "关于", "lumen://about", "letter", "关", 3),
    )
}
