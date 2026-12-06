package com.lumen.browser.core.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * 全应用唯一的业务数据库。
 *
 * 六张表：书签、历史、自定义搜索引擎、标签会话、运行日志、网络日志。
 * 版本号从 1 起，改表结构必须同时写迁移并把 schema 快照提交进仓库（app/schemas）。
 */
@Database(
    entities = [
        BookmarkEntity::class,
        HistoryEntity::class,
        EngineEntity::class,
        TabEntity::class,
        RunLogEntity::class,
        NetLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class LumenDatabase : RoomDatabase() {

    abstract fun bookmarks(): BookmarkDao
    abstract fun history(): HistoryDao
    abstract fun engines(): EngineDao
    abstract fun tabs(): TabDao
    abstract fun runLog(): RunLogDao
    abstract fun netLog(): NetLogDao

    companion object {

        @Volatile
        private var instance: LumenDatabase? = null

        fun get(context: Context): LumenDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                LumenDatabase::class.java,
                NAME,
            )
                // 第一版没有历史包袱；以后加版本必须补 Migration，不许用这个兜底
                .build()
                .also { instance = it }
        }

        /** 备份恢复时要先关连接，覆盖文件后再拿新的。 */
        fun close() {
            synchronized(this) {
                instance?.close()
                instance = null
            }
        }

        const val NAME = "lumen.db"
    }
}
