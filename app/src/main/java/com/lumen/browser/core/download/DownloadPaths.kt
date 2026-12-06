package com.lumen.browser.core.download

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.IOException

/**
 * 下载落盘路径。
 *
 * 临时文件放应用自己的外部目录（不需要任何权限、能随机写、适合断点续传），
 * 下完再"发布"到系统下载目录 `Download/Lumen/`：
 *  - API 29+ 走 MediaStore（RELATIVE_PATH=Download/Lumen，IS_PENDING 保证半成品不可见）
 *  - API 26–28 直接写文件 + 存储权限
 *
 * 这样系统文件管理器能看到成品，而半截文件永远不会露出来。
 */
object DownloadPaths {

    /** 临时目录：应用外部私有区，不需要权限。 */
    fun tempDir(context: Context): File =
        File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "tmp").apply { mkdirs() }

    fun tempFile(context: Context, fileName: String): File =
        File(tempDir(context), "$fileName.lumenpart")

    /**
     * 把下好的临时文件搬到公共下载目录。
     *
     * @return 可给用户看的路径（MediaStore 给 content://，旧系统给绝对路径）
     */
    fun publish(context: Context, temp: File, fileName: String, mime: String?): String {
        val type = mime?.takeIf { it.isNotBlank() } ?: guessMime(fileName)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, type)
                put(
                    MediaStore.Downloads.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + File.separator + "Lumen",
                )
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri: Uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("无法在下载目录创建文件")

            try {
                resolver.openOutputStream(uri)?.use { out ->
                    temp.inputStream().use { it.copyTo(out, 128 * 1024) }
                } ?: throw IOException("打不开输出流")

                val done = ContentValues().apply {
                    put(MediaStore.Downloads.IS_PENDING, 0)
                }
                resolver.update(uri, done, null, null)
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
            runCatching { temp.delete() }
            return uri.toString()
        }

        // API 26–28：直接落文件
        @Suppress("DEPRECATION")
        val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "Lumen",
        ).apply { mkdirs() }
        val dest = uniqueFile(dir, fileName)
        if (!temp.renameTo(dest)) {
            temp.inputStream().use { input -> dest.outputStream().use { input.copyTo(it) } }
            runCatching { temp.delete() }
        }
        return dest.absolutePath
    }

    /** 同名文件不覆盖，自动加 (1) (2)。 */
    private fun uniqueFile(dir: File, name: String): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var i = 1
        while (candidate.exists()) {
            candidate = File(dir, "$base($i)$ext")
            i++
        }
        return candidate
    }

    private fun guessMime(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "apk" -> "application/vnd.android.package-archive"
        "zip" -> "application/zip"
        "rar" -> "application/x-rar-compressed"
        "7z" -> "application/x-7z-compressed"
        "pdf" -> "application/pdf"
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "mp3" -> "audio/mpeg"
        "mp4" -> "video/mp4"
        "m4a" -> "audio/mp4"
        "txt" -> "text/plain"
        "json" -> "application/json"
        "js" -> "application/javascript"
        else -> "application/octet-stream"
    }
}
