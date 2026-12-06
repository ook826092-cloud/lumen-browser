package com.lumen.browser.core.diag

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateListOf
import com.lumen.browser.core.db.LumenDatabase
import com.lumen.browser.core.db.RunLogDao
import com.lumen.browser.core.db.RunLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/** 日志级别。 */
enum class LogLevel(val short: String) {
    DEBUG("D"),
    INFO("I"),
    WARN("W"),
    ERROR("E"),
}

data class LogEntry(
    val seq: Long,
    val at: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
) {
    fun time(): String = TIME.format(Date(at))
}

private val TIME = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

/**
 * 应用内运行日志。
 *
 * 内核回调、标签页生命周期、下载、网络请求、备份全往这里写一份，
 * 出问题时不用连电脑抓 logcat，在「运行日志」页就能看到完整时间线。
 *
 * 落盘落在 Room 的 `run_log` 表里，重启还在；内存里同时留一份给 Compose 实时刷新。
 * 容量和清理规则由 [LogSettings] 管，清理只动日志表（[LogPruner]）。
 */
object LogBus {

    private const val CAPACITY = 4000
    private const val PRUNE_EVERY = 200

    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var dao: RunLogDao? = null
    private var settings: LogSettings? = null
    private var appContext: Context? = null

    private val writeCount = AtomicInteger(0)
    private var seq = 0L

    private val _entries = mutableStateListOf<LogEntry>()
    val entries: List<LogEntry> get() = _entries

    @Volatile
    var minLevel: LogLevel = LogLevel.DEBUG

    /** App 启动时调一次：接上数据库、读上次的日志、跑一次清理。 */
    fun init(context: Context) {
        if (dao != null) return
        val app = context.applicationContext
        appContext = app
        val s = LogSettings(app)
        settings = s
        val d = LumenDatabase.get(app).runLog()
        dao = d
        scope.launch {
            runCatching {
                val recent = d.recent(CAPACITY)
                main.post {
                    _entries.clear()
                    _entries.addAll(recent.asReversed().map { it.toEntry() })
                    seq = _entries.lastOrNull()?.seq ?: 0L
                }
            }
            runCatching { LogPruner.prune(app, s) }
        }
    }

    fun settings(): LogSettings? = settings

    fun d(tag: String, message: String) = log(LogLevel.DEBUG, tag, message)

    fun i(tag: String, message: String) = log(LogLevel.INFO, tag, message)

    fun w(tag: String, message: String) = log(LogLevel.WARN, tag, message)

    fun e(tag: String, message: String) = log(LogLevel.ERROR, tag, message)

    /** 顺手把异常堆栈摊平成可读文本。 */
    fun e(tag: String, message: String, t: Throwable) =
        log(LogLevel.ERROR, tag, message + "\n" + t.stackTraceToString())

    fun log(level: LogLevel, tag: String, message: String) {
        if (settings?.enabled == false) return
        if (level.ordinal < minLevel.ordinal) return
        // logcat 也留一份，adb 在场时两处都能看
        when (level) {
            LogLevel.DEBUG -> android.util.Log.d(tag, message)
            LogLevel.INFO -> android.util.Log.i(tag, message)
            LogLevel.WARN -> android.util.Log.w(tag, message)
            LogLevel.ERROR -> android.util.Log.e(tag, message)
        }
        val entry = LogEntry(++seq, System.currentTimeMillis(), level, tag, message)
        main.post { append(entry) }

        val d = dao ?: return
        scope.launch {
            runCatching {
                d.insert(RunLogEntity(at = entry.at, level = level.name, tag = tag, message = message))
                if (writeCount.incrementAndGet() % PRUNE_EVERY == 0) {
                    val s = settings ?: return@launch
                    val ctx = appContext ?: return@launch
                    LogPruner.prune(ctx, s)
                }
            }
        }
    }

    private fun append(entry: LogEntry) {
        _entries.add(entry)
        val overflow = _entries.size - CAPACITY
        if (overflow > 0) {
            repeat(overflow) { if (_entries.isNotEmpty()) _entries.removeAt(0) }
        }
    }

    fun clear() {
        main.post { _entries.clear() }
        val d = dao ?: return
        scope.launch { runCatching { d.clear() } }
    }

    /** 导出成纯文本，给「复制全部 / 分享」用。 */
    fun dump(level: LogLevel = LogLevel.DEBUG, query: String = ""): String {
        val q = query.trim()
        return _entries
            .filter { it.level.ordinal >= level.ordinal }
            .filter { q.isEmpty() || it.message.contains(q, true) || it.tag.contains(q, true) }
            .joinToString("\n") { "${it.time()} ${it.level.short}/${it.tag}: ${it.message}" }
    }

    private fun RunLogEntity.toEntry() = LogEntry(
        seq = id,
        at = at,
        level = runCatching { LogLevel.valueOf(level) }.getOrDefault(LogLevel.INFO),
        tag = tag,
        message = message,
    )
}
