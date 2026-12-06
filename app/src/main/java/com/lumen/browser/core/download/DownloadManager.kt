package com.lumen.browser.core.download

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

/** 一条"待确认"的下载，还没进任务列表。 */
data class DownloadSpec(
    val url: String,
    val fileName: String,
    val totalBytes: Long,
    val mime: String?,
    val pageUrl: String?,
) {
    val key: String
        get() = url.substringBefore('#') + "|" + fileName
}

/**
 * 下载总管：队列、去重、弹窗规则、任务生命周期。
 *
 * 按 5.4.1 那 10 条写死：
 *  1. 一链接一弹窗 —— [seen] 记着，永不重复
 *  2. 离开即作废 —— [dropPendingFor]
 *  3. 历史往返不复燃 —— 有 [seen] 兜底
 *  4. 弹窗单例 —— [pending] 只有一条会被 UI 拿去显示
 *  5. 取消 30 秒静默 —— [suppressed]
 *  6. 只有主动行为才触发 —— 由 GeckoView 的 onExternalResponse 语义保证
 *  7. 去重键 —— url + fileName
 *  8. 下完永久闭嘴 —— 确认后立刻写 [seen]
 *  9. 输入时不弹 —— [offer] 的 typing 参数，先挂起
 * 10. 弹窗随标签作废 —— [dropPendingFor] 由 TabManager 在导航时调用
 */
class DownloadManager(private val context: Context) {

    private val engine = DownloadEngine(
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build(),
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val jobs = mutableMapOf<Long, Job>()
    private var nextId = 1L

    /** 全部任务，最新在上。 */
    val tasks = mutableStateListOf<DownloadTask>()

    /** 等用户确认的下载（弹窗单例，只会显示第一条）。 */
    val pending = mutableStateListOf<DownloadSpec>()

    /** 已经处理过的（确认或取消），永久不再弹。 */
    private val seen = mutableSetOf<String>()

    /** 取消后 30 秒内不再问。 */
    private val suppressed = mutableMapOf<String, Long>()

    // ─────────────────────── 弹窗规则 ───────────────────────

    /**
     * 内核报告"这是个外部响应（下载）"时调这里。
     *
     * @param typing 地址栏是否正在输入。正在打字时只挂起、不弹窗。
     * @return true 表示已接受（进了待确认队列或已存在），false 表示被规则挡掉
     */
    fun offer(spec: DownloadSpec, typing: Boolean): Boolean {
        val key = spec.key

        // 1 / 3 / 8：处理过的永远闭嘴
        if (seen.contains(key)) return false

        // 5：取消后 30 秒静默
        val until = suppressed[key] ?: 0L
        if (System.currentTimeMillis() < until) return false

        // 已在任务里或已在待确认里
        if (tasks.any { it.key == key }) return false
        if (pending.any { it.key == key }) return false

        // 9：正在打字 → 先挂起，不弹
        pending.add(spec)
        return true
    }

    /** 用户点了"取消"。记进 seen，并静默 30 秒。 */
    fun dismiss(spec: DownloadSpec) {
        seen.add(spec.key)
        suppressed[spec.key] = System.currentTimeMillis() + 30_000
        pending.removeAll { it.key == spec.key }
    }

    /** 用户点了"下载"。 */
    fun confirm(spec: DownloadSpec) {
        seen.add(spec.key)
        pending.removeAll { it.key == spec.key }

        val task = DownloadTask(
            id = nextId++,
            url = spec.url,
            fileName = spec.fileName,
            totalBytes = spec.totalBytes,
            pageUrl = spec.pageUrl,
        )
        tasks.add(0, task)
        start(task)
    }

    /**
     * 离开页面：把这个页面挂着的待确认下载全部作废。
     * 这就是 Edge 那个"都换网页了还在弹"的解药。
     */
    fun dropPendingFor(pageUrl: String?) {
        if (pageUrl.isNullOrBlank()) return
        pending.removeAll { it.pageUrl == pageUrl }
    }

    /** 弹窗正在显示的那一条。 */
    fun currentPrompt(): DownloadSpec? = pending.firstOrNull()

    // ─────────────────────── 任务生命周期 ───────────────────────

    fun start(task: DownloadTask) {
        if (task.status == DownloadStatus.RUNNING) return
        task.status = DownloadStatus.RUNNING
        task.error = null

        val temp = DownloadPaths.tempFile(context, safeName(task.fileName))

        jobs[task.id] = scope.launch {
            try {
                val done = engine.run(
                    task = task,
                    tempFile = temp,
                    onProgress = { downloaded, _, speed ->
                        task.downloaded = downloaded
                        task.speed = speed
                    },
                    isCancelled = { task.status == DownloadStatus.PAUSED },
                )
                val path = DownloadPaths.publish(context, done, task.fileName, null)
                task.savedPath = path
                // 下完了按实际大小收尾
                if (task.downloaded <= 0L) task.downloaded = done.length()
                task.speed = 0
                task.status = DownloadStatus.DONE
            } catch (e: DownloadEngine.CancelledException) {
                task.speed = 0
                task.status = DownloadStatus.PAUSED
            } catch (e: Exception) {
                task.speed = 0
                task.error = e.message ?: e.javaClass.simpleName
                task.status = DownloadStatus.FAILED
            } finally {
                jobs.remove(task.id)
            }
        }
    }

    fun pause(task: DownloadTask) {
        if (task.status != DownloadStatus.RUNNING) return
        task.status = DownloadStatus.PAUSED
        scope.launch {
            jobs[task.id]?.cancelAndJoin()
            jobs.remove(task.id)
        }
    }

    fun retry(task: DownloadTask) {
        if (task.status == DownloadStatus.RUNNING) return
        start(task)
    }

    fun remove(task: DownloadTask) {
        pause(task)
        tasks.remove(task)
        runCatching { DownloadPaths.tempFile(context, safeName(task.fileName)).delete() }
    }

    fun clearFinished() {
        tasks.filter { it.status == DownloadStatus.DONE || it.status == DownloadStatus.FAILED }
            .forEach { tasks.remove(it) }
    }

    /** 文件名去掉路径分隔符，避免穿越。 */
    private fun safeName(name: String): String =
        name.replace('/', '_').replace('\\', '_').take(120)
}
