package com.lumen.browser.core.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** 书签。url 天然去重，直接当主键。 */
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val url: String,
    val title: String,
    val createdAt: Long,
    val sortOrder: Int = 0,
)

/** 历史。同一个地址只留最新一条，url 建唯一索引。 */
@Entity(
    tableName = "history",
    indices = [Index(value = ["url"], unique = true), Index("visitedAt")],
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val title: String,
    val visitedAt: Long,
)

/** 自定义搜索引擎。内置引擎写死在代码里，不入库。 */
@Entity(tableName = "engines")
data class EngineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val queryUrl: String,
    val suffix: String = "",
)

/** 标签会话。休眠标签只存这几列，一个标签几 KB。 */
@Entity(tableName = "tabs")
data class TabEntity(
    @PrimaryKey val id: Long,
    val url: String,
    val title: String,
    val position: Int,
    val lastActiveAt: Long,
    val sleeping: Boolean = false,
)

/** 运行日志。 */
@Entity(tableName = "run_log", indices = [Index("at"), Index("level")])
data class RunLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val at: Long,
    val level: String,
    val tag: String,
    val message: String,
)

/** 网络请求日志。 */
@Entity(tableName = "net_log", indices = [Index("at")])
data class NetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val at: Long,
    val method: String,
    val url: String,
    val status: Int,
    val millis: Long,
    val reqBytes: Long,
    val respBytes: Long,
    val error: String? = null,
    val reqHeaders: String = "",
    val respHeaders: String = "",
    val respPreview: String = "",
    val source: String = "API",
)

/** 输入态的快捷方式入口。跟书签分开：书签是"收藏的网页"，这个是"常去的入口"。 */
@Entity(tableName = "shortcuts", indices = [Index("sortOrder")])
data class ShortcutEntity(
    @PrimaryKey val id: String,
    val title: String,
    val url: String,
    /** letter：色块+首字；favicon：抓站点图标；image：用户选的图 */
    val iconType: String = "letter",
    val iconValue: String = "",
    val sortOrder: Int = 0,
)
