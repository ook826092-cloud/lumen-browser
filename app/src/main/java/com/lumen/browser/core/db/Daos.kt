package com.lumen.browser.core.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    @Query("SELECT * FROM bookmarks ORDER BY sortOrder ASC, createdAt DESC")
    fun observe(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<BookmarkEntity>)

    @Query("DELETE FROM bookmarks WHERE url = :url")
    suspend fun delete(url: String)

    @Query("UPDATE bookmarks SET title = :title WHERE url = :url")
    suspend fun rename(url: String, title: String)

    @Query("SELECT COUNT(*) FROM bookmarks WHERE url = :url")
    suspend fun countOf(url: String): Int

    @Query("SELECT COUNT(*) FROM bookmarks")
    suspend fun total(): Int
}

@Dao
interface HistoryDao {

    @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT :limit")
    fun observe(limit: Int = 500): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HistoryEntity>)

    @Query("DELETE FROM history WHERE url = :url")
    suspend fun delete(url: String)

    @Query("DELETE FROM history")
    suspend fun clear()

    /** 只保留最新的 keep 条，多出来的从最旧删。 */
    @Query("DELETE FROM history WHERE id NOT IN (SELECT id FROM history ORDER BY visitedAt DESC LIMIT :keep)")
    suspend fun pruneTo(keep: Int)
}

@Dao
interface EngineDao {

    @Query("SELECT * FROM engines")
    fun observe(): Flow<List<EngineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: EngineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<EngineEntity>)

    @Query("DELETE FROM engines WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface TabDao {

    @Query("SELECT * FROM tabs ORDER BY position ASC")
    fun observe(): Flow<List<TabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<TabEntity>)

    @Query("DELETE FROM tabs")
    suspend fun clear()

    @Query("DELETE FROM tabs WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface RunLogDao {

    @Query("SELECT * FROM run_log ORDER BY id DESC LIMIT :limit")
    fun observe(limit: Int = 4000): Flow<List<RunLogEntity>>

    @Query("SELECT * FROM run_log ORDER BY id DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<RunLogEntity>

    @Insert
    suspend fun insert(item: RunLogEntity): Long

    @Insert
    suspend fun insertAll(items: List<RunLogEntity>)

    @Query("SELECT COUNT(*) FROM run_log")
    suspend fun total(): Int

    @Query("DELETE FROM run_log")
    suspend fun clear()

    @Query("DELETE FROM run_log WHERE at < :before")
    suspend fun deleteOlderThan(before: Long): Int

    /** 从最老的开始删掉 count 条。 */
    @Query("DELETE FROM run_log WHERE id IN (SELECT id FROM run_log ORDER BY id ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int): Int
}

@Dao
interface NetLogDao {

    @Query("SELECT * FROM net_log ORDER BY id DESC LIMIT :limit")
    fun observe(limit: Int = 800): Flow<List<NetLogEntity>>

    @Query("SELECT * FROM net_log ORDER BY id DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<NetLogEntity>

    @Insert
    suspend fun insert(item: NetLogEntity): Long

    @Query("SELECT COUNT(*) FROM net_log")
    suspend fun total(): Int

    @Query("DELETE FROM net_log")
    suspend fun clear()

    @Query("DELETE FROM net_log WHERE at < :before")
    suspend fun deleteOlderThan(before: Long): Int

    @Query("DELETE FROM net_log WHERE id IN (SELECT id FROM net_log ORDER BY id ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int): Int
}

@Dao
interface ShortcutDao {

    @Query("SELECT * FROM shortcuts ORDER BY sortOrder ASC")
    fun observe(): Flow<List<ShortcutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShortcutEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ShortcutEntity>)

    @Query("DELETE FROM shortcuts WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT COUNT(*) FROM shortcuts")
    suspend fun count(): Int
}
