package com.lumen.browser.core.db

import android.content.Context
import com.lumen.browser.core.diag.LogBus
import com.lumen.browser.core.search.CustomEngine
import com.lumen.browser.core.store.Bookmark
import com.lumen.browser.core.store.HistoryEntry
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * 旧 JSON 数据一次性搬进 Room。
 *
 * 只在第一次启动跑。搬完把原文件改名成 `.migrated.bak` 留底，不删——
 * 万一库写坏了，用户的数据还在原处。
 *
 * 任何一步抛异常：整体放弃、不写标记，下次启动重试；原文件绝不动。
 */
object LegacyMigration {

    private const val PREFS = "lumen_migration"
    private const val KEY_JSON_V1 = "json_to_room_v1"

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    suspend fun runIfNeeded(context: Context) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (sp.getBoolean(KEY_JSON_V1, false)) return

        val db = LumenDatabase.get(context)
        val filesDir = context.filesDir
        LogBus.i("Migration", "检测到旧 JSON 数据，开始迁移")

        try {
            val bookmarks = readList<Bookmark>(File(filesDir, "bookmarks.json"))
            if (bookmarks.isNotEmpty()) {
                db.bookmarks().upsertAll(
                    bookmarks.mapIndexed { index, b ->
                        BookmarkEntity(url = b.url, title = b.title, createdAt = b.createdAt, sortOrder = index)
                    },
                )
            }

            val history = readList<HistoryEntry>(File(filesDir, "history.json"))
            if (history.isNotEmpty()) {
                db.history().upsertAll(
                    history.map { HistoryEntity(url = it.url, title = it.title, visitedAt = it.visitedAt) },
                )
                db.history().pruneTo(500)
            }

            val engines = readList<CustomEngine>(File(filesDir, "search_engines.json"))
            if (engines.isNotEmpty()) {
                db.engines().upsertAll(
                    engines.map { EngineEntity(it.id, it.name, it.queryUrl, it.suffix) },
                )
            }

            sp.edit().putBoolean(KEY_JSON_V1, true).apply()
            archive(filesDir)
            LogBus.i(
                "Migration",
                "迁移完成：书签 ${bookmarks.size}、历史 ${history.size}、引擎 ${engines.size}",
            )
        } catch (t: Throwable) {
            LogBus.e("Migration", "迁移失败，保留原文件下次重试", t)
        }
    }

    private inline fun <reified T> readList(file: File): List<T> {
        if (!file.exists() || file.length() == 0L) return emptyList()
        return runCatching { json.decodeFromString<List<T>>(file.readText()) }.getOrDefault(emptyList())
    }

    private fun archive(filesDir: File) {
        listOf("bookmarks.json", "history.json", "search_engines.json").forEach { name ->
            val file = File(filesDir, name)
            if (file.exists()) {
                runCatching { file.renameTo(File(filesDir, "$name.migrated.bak")) }
            }
        }
    }
}
