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
        ShortcutEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class LumenDatabase : RoomDatabase() {

    abstract fun bookmarks(): BookmarkDao
    abstract fun history(): HistoryDao
    abstract fun engines(): EngineDao
    abstract fun tabs(): TabDao
    abstract fun runLog(): RunLogDao
    abstract fun netLog(): NetLogDao
    abstract fun shortcuts(): ShortcutDao

    companion object {

        @Volatile
        private var instance: LumenDatabase? = null

        fun get(context: Context): LumenDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                LumenDatabase::class.java,
                NAME,
            )
                .addMigrations(MIGRATION_1_2)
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

        /** v2：输入态要用的快捷方式表。只加表，不动旧表。 */
        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `shortcuts` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `iconType` TEXT NOT NULL,
                        `iconValue` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_shortcuts_sortOrder` ON `shortcuts` (`sortOrder`)")
            }
        }

        const val NAME = "lumen.db"
    }

}
