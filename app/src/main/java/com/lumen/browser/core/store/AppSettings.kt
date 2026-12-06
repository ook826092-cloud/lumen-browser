package com.lumen.browser.core.store

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lumen.browser.core.search.SearchEngine

/** 重定向策略。业务层只认可这三档，UI 直接映射成单选项。 */
enum class RedirectMode(val id: String) {
    /** 正常跟随，但限制跳数、拦劫持、解追踪链接 */
    SMART("smart"),

    /** 智能档全部行为 + 跨站重定向直接拦下 */
    STRICT("strict"),

    /** 传统行为，全部自动跟随 */
    OFF("off");

    companion object {
        fun fromId(id: String?): RedirectMode = entries.firstOrNull { it.id == id } ?: SMART
    }
}

/**
 * 应用设置。
 *
 * 量小、单进程，用 SharedPreferences 足够；Compose 侧用 mutableState 直接读，
 * 写入时顺手落盘。等设置项多到需要类型化迁移时再换 DataStore。
 */
class AppSettings(context: Context) {

    private val sp = context.getSharedPreferences("lumen_settings", Context.MODE_PRIVATE)

    var searchEngine by mutableStateOf(SearchEngine.fromId(sp.getString(KEY_SEARCH, null)))
        private set

    var redirectMode by mutableStateOf(RedirectMode.fromId(sp.getString(KEY_REDIRECT, null)))
        private set

    /** 单次导航最多跟几次重定向，超过就断。 */
    var maxRedirects by mutableIntStateOf(sp.getInt(KEY_MAX_REDIRECTS, 5))
        private set

    /** 自动解包 google.com/url?q= 这类追踪中转。 */
    var unwrapTracking by mutableStateOf(sp.getBoolean(KEY_UNWRAP, true))
        private set

    /** 网页字号倍率，跟随系统还是手动，先给 100% / 115% / 130% 三档。 */
    var fontSizePercent by mutableIntStateOf(sp.getInt(KEY_FONT_SCALE, 100))
        private set

    fun applySearchEngine(engine: SearchEngine) {
        searchEngine = engine
        sp.edit().putString(KEY_SEARCH, engine.id).apply()
    }

    fun applyRedirectMode(mode: RedirectMode) {
        redirectMode = mode
        sp.edit().putString(KEY_REDIRECT, mode.id).apply()
    }

    fun applyMaxRedirects(value: Int) {
        maxRedirects = value.coerceIn(1, 20)
        sp.edit().putInt(KEY_MAX_REDIRECTS, maxRedirects).apply()
    }

    fun applyUnwrapTracking(value: Boolean) {
        unwrapTracking = value
        sp.edit().putBoolean(KEY_UNWRAP, value).apply()
    }

    fun applyFontSizePercent(value: Int) {
        fontSizePercent = value.coerceIn(80, 200)
        sp.edit().putInt(KEY_FONT_SCALE, fontSizePercent).apply()
    }

    private companion object {
        const val KEY_SEARCH = "search_engine"
        const val KEY_REDIRECT = "redirect_mode"
        const val KEY_MAX_REDIRECTS = "max_redirects"
        const val KEY_UNWRAP = "unwrap_tracking"
        const val KEY_FONT_SCALE = "font_scale"
    }
}
