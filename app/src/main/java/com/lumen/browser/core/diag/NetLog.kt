package com.lumen.browser.core.diag

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateListOf
import com.lumen.browser.core.db.LumenDatabase
import com.lumen.browser.core.db.NetLogDao
import com.lumen.browser.core.db.NetLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 一条网络请求实录。 */
data class NetEntry(
    val seq: Long,
    val at: Long,
    val method: String,
    val url: String,
    val status: Int,
    val millis: Long,
    val requestBytes: Long,
    val responseBytes: Long,
    val error: String? = null,
    val requestHeaders: String = "",
    val responseHeaders: String = "",
    val responsePreview: String = "",
    val source: String = "API",
) {
    val ok: Boolean get() = error == null && status in 200..399

    fun time(): String = TIME.format(Date(at))
}

private val TIME = SimpleDateFormat("HH:mm:ss", Locale.US)

/**
 * 网络请求日志。
 *
 * 只要走了 [ApiClient] 的请求都会记一条：方法、地址、状态码、耗时、收发字节数，
 * 点开还能看请求/响应头和响应体预览。落 Room 的 `net_log` 表，重启还在。
 * 抓不到内核页面里的资源请求（GeckoView 不走 OkHttp）。
 */
object NetLog {

    private const val CAPACITY = 800

    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var dao: NetLogDao? = null
    private var seq = 0L

    private val _entries = mutableStateListOf<NetEntry>()
    val entries: List<NetEntry> get() = _entries

    fun init(context: Context) {
        if (dao != null) return
        val d = LumenDatabase.get(context.applicationContext).netLog()
        dao = d
        scope.launch {
            runCatching {
                val recent = d.recent(CAPACITY)
                main.post {
                    _entries.clear()
                    _entries.addAll(recent.map { it.toEntry() })
                    seq = _entries.firstOrNull()?.seq ?: 0L
                }
            }
        }
    }

    fun record(entry: NetEntry) {
        val withSeq = entry.copy(seq = ++seq)
        main.post {
            _entries.add(0, withSeq) // 新的在最上面
            val overflow = _entries.size - CAPACITY
            if (overflow > 0) {
                repeat(overflow) { if (_entries.isNotEmpty()) _entries.removeAt(_entries.lastIndex) }
            }
        }
        val d = dao
        if (d != null) {
            scope.launch {
                runCatching {
                    d.insert(
                        NetLogEntity(
                            at = withSeq.at,
                            method = withSeq.method,
                            url = withSeq.url,
                            status = withSeq.status,
                            millis = withSeq.millis,
                            reqBytes = withSeq.requestBytes,
                            respBytes = withSeq.responseBytes,
                            error = withSeq.error,
                            reqHeaders = withSeq.requestHeaders,
                            respHeaders = withSeq.responseHeaders,
                            respPreview = withSeq.responsePreview,
                            source = withSeq.source,
                        ),
                    )
                }
            }
        }

        val tag = "HTTP"
        if (withSeq.error != null) {
            LogBus.e(tag, "${withSeq.method} ${withSeq.url} → ${withSeq.error} (${withSeq.millis}ms)")
        } else {
            LogBus.i(tag, "${withSeq.method} ${withSeq.url} → ${withSeq.status} ${withSeq.responseBytes}B ${withSeq.millis}ms")
        }
    }

    fun clear() {
        main.post { _entries.clear() }
        val d = dao ?: return
        scope.launch { runCatching { d.clear() } }
    }

    fun dump(): String = _entries.joinToString("\n") { e ->
        val line = "${e.time()} ${e.method} ${e.url} → ${e.error ?: e.status} ${e.millis}ms ${e.responseBytes}B"
        if (e.error != null) "$line  err=${e.error}" else line
    }

    private fun NetLogEntity.toEntry() = NetEntry(
        seq = id,
        at = at,
        method = method,
        url = url,
        status = status,
        millis = millis,
        requestBytes = reqBytes,
        responseBytes = respBytes,
        error = error,
        requestHeaders = reqHeaders,
        responseHeaders = respHeaders,
        responsePreview = respPreview,
        source = source,
    )
}
