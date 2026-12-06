package com.lumen.browser.core.diag

import android.content.Context
import com.lumen.browser.core.db.LumenDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 日志清理器。
 *
 * 只管两张日志表，书签、历史、标签会话一律不碰。
 * 规矩（照用户口述）：永久保留打开 → 不动；否则先按天数删，再按库大小从最老的删到 80%。
 */
object LogPruner {

    suspend fun prune(context: Context, settings: LogSettings) = withContext(Dispatchers.IO) {
        if (!settings.shouldPrune()) return@withContext
        val db = LumenDatabase.get(context.applicationContext)
        var removed = 0

        try {
            if (settings.retentionDays > 0) {
                val before = System.currentTimeMillis() - settings.retentionDays * 24L * 60 * 60 * 1000
                removed += db.runLog().deleteOlderThan(before)
                removed += db.netLog().deleteOlderThan(before)
            }

            if (settings.maxMb > 0) {
                val limit = settings.maxMb * 1024L * 1024L
                val target = (limit * 8 / 10).coerceAtLeast(1L)
                var size = dbSize(context)
                // 一次删一批（200 条），避免上万条时一条一条删
                var guard = 0
                while (size > target && guard < 200) {
                    val cut = db.runLog().deleteOldest(200) + db.netLog().deleteOldest(200)
                    if (cut == 0) break
                    removed += cut
                    size = dbSize(context)
                    guard++
                }
            }
        } catch (t: Throwable) {
            LogBus.e("LogPruner", "清理失败", t)
        }

        if (removed > 0) {
            LogBus.i("LogPruner", "已清理 $removed 条日志，库大小 ${dbSize(context) / 1024}KB")
        }
    }

    /** 主库 + WAL + SHM 的总大小。 */
    private fun dbSize(context: Context): Long {
        val base = context.getDatabasePath(LumenDatabase.NAME)
        return listOf(base, File("${base.path}-wal"), File("${base.path}-shm"))
            .filter { it.exists() }
            .sumOf { it.length() }
    }
}
