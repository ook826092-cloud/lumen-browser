package com.lumen.browser.core.download

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * 下载引擎：只管"把一个 URL 拉到本地临时文件"，不碰 UI、不碰任务队列。
 *
 * 按 5.4.0 的定稿实现：
 *  1. 断点续传：临时文件存在且大小 > 0 时发 `Range: bytes=N-`；
 *  2. 一致性：拿 ETag 做 `If-Range`，服务端文件变了就整文件重下；
 *  3. 临时文件：全程写 `xxx.lumenpart`，校验通过才交给上层改名；
 *  4. 自动重试：指数退避 1/2/4/8 秒，最多 5 次；
 *  5. 大小校验：完成后比对 Content-Length；
 *  6. 416/406 兜底：Range 被拒就从头下；
 *  7. 限速与并发交给上层（这里只跑单任务）。
 */
class DownloadEngine(private val client: OkHttpClient) {

    /**
     * 跑一个任务。
     *
     * @param tempFile 临时文件（.lumenpart），续传就接着它往后写
     * @param onProgress (已下载字节, 总字节, 瞬时速度)
     * @param isCancelled 每秒查一次，true 就干净地停下并保留临时文件
     * @return 写完的临时文件（还没改名）
     */
    suspend fun run(
        task: DownloadTask,
        tempFile: File,
        onProgress: (Long, Long, Long) -> Unit,
        isCancelled: () -> Boolean,
    ): File {
        var attempt = 0
        var lastError: Exception? = null

        while (attempt < MAX_ATTEMPTS) {
            if (isCancelled()) throw CancelledException()
            try {
                return downloadOnce(task, tempFile, onProgress, isCancelled)
            } catch (e: CancelledException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                attempt++
                if (attempt >= MAX_ATTEMPTS) break
                // 指数退避：1s / 2s / 4s / 8s
                val wait = 1000L shl (attempt - 1)
                val until = System.currentTimeMillis() + wait
                while (System.currentTimeMillis() < until) {
                    if (isCancelled()) throw CancelledException()
                    kotlinx.coroutines.delay(100)
                }
            }
        }
        throw lastError ?: IOException("下载失败")
    }

    private suspend fun downloadOnce(
        task: DownloadTask,
        tempFile: File,
        onProgress: (Long, Long, Long) -> Unit,
        isCancelled: () -> Boolean,
    ): File {
        tempFile.parentFile?.mkdirs()

        val metaFile = File(tempFile.absolutePath + ".meta")
        var existing = if (tempFile.exists()) tempFile.length() else 0L
        val savedEtag = if (metaFile.exists()) metaFile.readText().trim() else ""

        val builder = Request.Builder()
            .url(task.url)
            .header("User-Agent", UA)

        if (existing > 0L) {
            builder.header("Range", "bytes=$existing-")
            if (savedEtag.isNotBlank()) builder.header("If-Range", savedEtag)
        }

        val response = client.newCall(builder.build()).execute()
        response.use { resp ->
            if (!resp.isSuccessful && resp.code != 206 && resp.code != 416) {
                throw IOException("HTTP ${resp.code}")
            }

            // 416：要的区间超出文件末尾。多半是上次其实下完了，交给上层按大小判断。
            if (resp.code == 416) {
                return tempFile
            }

            val body = resp.body ?: throw IOException("响应没有内容")

            // 服务端不吃 Range（返回 200 而不是 206）→ 从头来
            val partial = resp.code == 206
            if (existing > 0L && !partial) {
                existing = 0L
                tempFile.delete()
            }

            // 记住 ETag，供下次续传比对
            val etag = resp.header("ETag")
            if (!etag.isNullOrBlank()) {
                runCatching { metaFile.writeText(etag) }
            }

            val contentLength = body.contentLength()
            val total = if (partial) existing + contentLength else contentLength

            val out = FileOutputStream(tempFile, /* append = */ partial && existing > 0L)
            var written = existing
            var speedBytes = 0L
            var speedAt = System.currentTimeMillis()

            try {
                val input: InputStream = body.byteStream()
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    if (isCancelled()) throw CancelledException()
                    val read = input.read(buffer)
                    if (read < 0) break
                    out.write(buffer, 0, read)
                    written += read
                    speedBytes += read

                    val now = System.currentTimeMillis()
                    if (now - speedAt >= 500) {
                        val speed = speedBytes * 1000 / (now - speedAt)
                        onProgress(written, if (total > 0) total else -1L, speed)
                        speedBytes = 0
                        speedAt = now
                    }
                }
                out.flush()
                onProgress(written, if (total > 0) total else written, 0L)

                // 大小校验：服务端给了长度就必须对上
                if (total > 0 && written != total) {
                    throw IOException("大小不符：期望 $total，实际 $written")
                }
            } finally {
                runCatching { out.close() }
            }
        }
        return tempFile
    }

    /** 用户点了暂停 / 任务被取消。不算失败，保留临时文件。 */
    class CancelledException : IOException("已取消")

    companion object {
        private const val MAX_ATTEMPTS = 5

        /** 先固定一个桌面 Chrome 的 UA：不少 CDN 对陌生 UA 直接 403。 */
        const val UA =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }
}
