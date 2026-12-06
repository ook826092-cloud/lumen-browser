package com.lumen.browser.core

import kotlinx.serialization.Serializable

/**
 * 领域模型总表。
 *
 * 设计原则：
 *  1. 全部 `@Serializable`，落 Room / DataStore 时直接 JSON 存，省一层映射；
 *  2. 只放数据，不放业务；业务在各自 Manager 里；
 *  3. 与 UI 解耦：Compose 层只读不改，改动走 ViewModel + Repository。
 */

// ───────────────────────── 下载 ─────────────────────────

enum class DownloadKind { HTTP, MAGNET, TORRENT, HLS }

enum class DownloadState { QUEUED, RUNNING, PAUSED, FINISHED, FAILED, CANCELLED }

@Serializable
data class DownloadTask(
    val id: String,
    val kind: DownloadKind,
    /** 原始 URL / magnet 链接 / .torrent 本地路径 */
    val source: String,
    /** 展示名（文件名） */
    val title: String,
    /** 落盘绝对路径，下载完成后就是最终文件 */
    val targetPath: String,
    val state: DownloadState = DownloadState.QUEUED,
    val totalBytes: Long = -1L,
    val doneBytes: Long = 0L,
    /** 线程数；HTTP 多线程用，BT 忽略 */
    val threads: Int = 4,
    /** 来源页面，方便回跳 */
    val referer: String? = null,
    val mimeType: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

// ───────────────────────── 视频 / 媒体解析 ─────────────────────────

enum class MediaKind { VIDEO, AUDIO, IMAGE, GIF, DOCUMENT }

@Serializable
data class MediaItem(
    val id: String,
    val kind: MediaKind,
    /** 直链；HLS / DASH 时是清单地址 */
    val url: String,
    val title: String,
    val durationSec: Int? = null,
    val width: Int? = null,
    val height: Int? = null,
    val bitrateKbps: Int? = null,
    val sizeBytes: Long? = null,
    val coverUrl: String? = null,
    val mimeType: String? = null,
    /** true = 需要 Referer / Cookie / 自定义 Header 才能取 */
    val needsHeaders: Boolean = false,
    val headers: Map<String, String> = emptyMap(),
    /** 来源站点 ID，对应 SiteParser.id */
    val fromSite: String? = null,
)

@Serializable
data class ParsedResult(
    /** 解析来源：`sniff` / 站点 ID / `ytdlp` */
    val source: String,
    /** 单条作品可含多段媒体（图文、多图、分P视频） */
    val media: List<MediaItem> = emptyList(),
    /** X / 微博 / 小红书 这类带正文的，一起带出来 */
    val text: String? = null,
    val author: String? = null,
    val authorHandle: String? = null,
    val publishedAt: String? = null,
    val canonicalUrl: String? = null,
    /** 解析失败原因，UI 用来显示"为什么抓不到" */
    val error: String? = null,
)

// ───────────────────────── 站点解析器 ─────────────────────────

/**
 * 一个站点解析器。
 *
 * 实现约定：
 *  - [matches] 只看 URL 前缀 / host，不做网络请求，必须快；
 *  - [parse] 才发请求；失败抛 [SiteParseException] 或返回带 error 的 [ParsedResult]；
 *  - 解析器必须无状态，方便并发调用。
 */
interface SiteParser {
    /** 站点 ID，如 `douyin`、`bilibili`、`x` */
    val id: String

    /** 展示名 */
    val displayName: String

    /** 支持的 host 后缀，用于路由匹配 */
    val hosts: List<String>

    /** 这个 URL 该不该交给本解析器 */
    fun matches(url: String): Boolean

    /** 真正解析；返回 [ParsedResult]，失败时 error 非空 */
    suspend fun parse(url: String, headers: Map<String, String> = emptyMap()): ParsedResult

    /**
     * 能力分级，用于 UI 提示和兜底策略：
     *  A = 稳定，可直接出直链；
     *  B = 可用但可能随站点改版失效；
     *  C = 实验性，仅供看效果，不默认启用。
     */
    val grade: ParserGrade get() = ParserGrade.B
}

enum class ParserGrade { A, B, C }

class SiteParseException(message: String, cause: Throwable? = null) : Exception(message, cause)

// ───────────────────────── 书架 ─────────────────────────

enum class BookFormat { PDF, EPUB, TXT, MD }

@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String? = null,
    val format: BookFormat,
    /** 书文件绝对路径 */
    val path: String,
    val coverPath: String? = null,
    /** 0..100 的阅读进度百分比 */
    val progress: Int = 0,
    /** 阅读位置：PDF 是页码，EPUB 是 CFI / href */
    val locator: String? = null,
    val sizeBytes: Long = 0L,
    val addedAt: Long = System.currentTimeMillis(),
    val lastOpenedAt: Long = 0L,
)

// ───────────────────────── 网页抓取 ─────────────────────────

/**
 * 抓取产物。同一份数据出 Markdown / PDF / DOCX 三种格式，
 * 避免三套抽取逻辑不一致。
 */
@Serializable
data class CapturedDocument(
    val title: String,
    val url: String,
    val siteName: String? = null,
    val author: String? = null,
    val publishedAt: String? = null,
    /** Readability 抽出来的正文 HTML（已清洗） */
    val cleanHtml: String,
    /** Turndown 转好的 Markdown */
    val markdown: String,
    /** 正文里的图片：默认远程链接，可选下载本地化 */
    val images: List<CapturedImage> = emptyList(),
    /** 音视频只存链接 + 封面，不塞二进制 */
    val mediaRefs: List<MediaItem> = emptyList(),
    val capturedAt: Long = System.currentTimeMillis(),
    val wordCount: Int = 0,
)

@Serializable
data class CapturedImage(
    val originalUrl: String,
    /** 本地化后的绝对路径；null 表示保留远程链接 */
    val localPath: String? = null,
    val alt: String? = null,
    val width: Int? = null,
    val height: Int? = null,
)

enum class ExportFormat { MARKDOWN, PDF, DOCX }

// ───────────────────────── 扩展（XPI）─────────────────────────

enum class ExtensionState { ENABLED, DISABLED, PENDING_REVIEW }

@Serializable
data class InstalledExtension(
    val id: String,
    val name: String,
    val version: String,
    val description: String? = null,
    /** XPI 绝对路径 */
    val xpiPath: String,
    val state: ExtensionState = ExtensionState.ENABLED,
    /** 来源：AMO / 本地文件 / CRX 转换 */
    val origin: String,
    val installedAt: Long = System.currentTimeMillis(),
)

// ───────────────────────── 通用 ─────────────────────────

/** 统一的分页结果，给列表页用 */
@Serializable
data class Page<T>(
    val items: List<T>,
    val hasMore: Boolean,
    val nextCursor: String? = null,
)
