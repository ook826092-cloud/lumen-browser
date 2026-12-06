package com.lumen.browser.core.diag

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 日志设置。
 *
 * 三件事：记不记（总开关）、删不删（永久保留）、按什么规则删（天数 + 大小）。
 * 规则只作用于 `run_log` / `net_log` 两张表，绝不碰书签和历史——这是硬约束。
 */
class LogSettings(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("lumen_log_settings", Context.MODE_PRIVATE)

    /** 总开关：关掉之后新日志一条不写，已有的不删。 */
    var enabled by mutableStateOf(sp.getBoolean(KEY_ENABLED, true))
        private set

    /** 打开 = 永远不删除，下面的天数/大小全部失效。 */
    var keepForever by mutableStateOf(sp.getBoolean(KEY_KEEP_FOREVER, false))
        private set

    /** 保留天数；0 表示不限。 */
    var retentionDays by mutableIntStateOf(sp.getInt(KEY_DAYS, 14))
        private set

    /** 大小上限（MB）；0 表示不限。 */
    var maxMb by mutableIntStateOf(sp.getInt(KEY_MAX_MB, 200))
        private set

    fun applyEnabled(value: Boolean) {
        enabled = value
        sp.edit().putBoolean(KEY_ENABLED, value).apply()
    }

    fun applyKeepForever(value: Boolean) {
        keepForever = value
        sp.edit().putBoolean(KEY_KEEP_FOREVER, value).apply()
    }

    fun applyRetentionDays(value: Int) {
        retentionDays = value.coerceAtLeast(0)
        sp.edit().putInt(KEY_DAYS, retentionDays).apply()
    }

    fun applyMaxMb(value: Int) {
        maxMb = value.coerceAtLeast(0)
        sp.edit().putInt(KEY_MAX_MB, maxMb).apply()
    }

    /** 是否真的需要执行清理。 */
    fun shouldPrune(): Boolean {
        if (keepForever) return false
        // 两个规则都没设：不删，当临时存储
        return retentionDays > 0 || maxMb > 0
    }

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_KEEP_FOREVER = "keep_forever"
        const val KEY_DAYS = "retention_days"
        const val KEY_MAX_MB = "max_mb"
    }
}
