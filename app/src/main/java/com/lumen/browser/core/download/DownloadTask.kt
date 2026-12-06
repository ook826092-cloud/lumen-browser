package com.lumen.browser.core.download

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** 下载任务状态。 */
enum class DownloadStatus {
    /** 已确认，等着开始 */
    PENDING,

    /** 正在下 */
    RUNNING,

    /** 用户暂停 / 进程被杀 */
    PAUSED,

    /** 下完了 */
    DONE,

    /** 试了 5 次还是失败 */
    FAILED,
}

/**
 * 一条下载任务。
 *
 * 状态字段用 Compose 的 mutableState，UI 直接读就会自动重组；
 * 引擎只负责改，不碰 UI。
 */
class DownloadTask(
    val id: Long,
    /** 真实下载地址（302 跳转后的） */
    val url: String,
    val fileName: String,
    /** 服务端给的大小，-1 表示未知 */
    val totalBytes: Long,
    /** 从哪个页面触发的，用来做"离开即作废" */
    val pageUrl: String?,
) {
    var status by mutableStateOf(DownloadStatus.PENDING)
    var downloaded by mutableLongStateOf(0L)
    var speed by mutableLongStateOf(0L)
    var error by mutableStateOf<String?>(null)

    /** 完成后落在公共下载目录里的绝对路径 */
    var savedPath by mutableStateOf<String?>(null)

    val progress: Float
        get() = if (totalBytes > 0) {
            (downloaded.toFloat() / totalBytes).coerceIn(0f, 1f)
        } else {
            0f
        }

    /** 去重键：同链接 + 同文件名才算同一个下载。 */
    val key: String
        get() = url.substringBefore('#') + "|" + fileName
}
