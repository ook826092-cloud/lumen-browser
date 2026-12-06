package com.lumen.browser.core.store

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lumen.browser.core.search.CustomEngine
import com.lumen.browser.core.search.SearchEngines
import com.lumen.browser.core.search.SearchProvider
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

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
 * 写入时顺手落盘。自定义搜索引擎单独存一份 JSON，和书签一个套路。
 */
class AppSettings(context: Context) {

    private val sp = context.getSharedPreferences("lumen_settings", Context.MODE_PRIVATE)
    private val engineDao = com.lumen.browser.core.db.LumenDatabase.get(context.applicationContext).engines()
    private val scope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main.immediate
    )
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    /** 用户自定义的搜索引擎 */
    val customEngines = mutableStateListOf<CustomEngine>()

    /** 内置 + 自定义，设置页按这个顺序展示 */
    val engines: List<SearchProvider>
        get() = SearchEngines.builtins + customEngines

    var searchEngine by mutableStateOf<SearchProvider>(SearchEngines.default)
        private set

    var redirectMode by mutableStateOf(RedirectMode.fromId(sp.getString(KEY_REDIRECT, null)))
        private set

    /** 单次导航最多跟几次重定向，超过就断。 */
    var maxRedirects by mutableIntStateOf(sp.getInt(KEY_MAX_REDIRECTS, 5))
        private set

    /** 自动解包 google.com/url?q= 这类追踪中转。 */
    var unwrapTracking by mutableStateOf(sp.getBoolean(KEY_UNWRAP, true))
        private set

    /** 网页字号倍率，先留字段，字号跟随系统已经由内核负责。 */
    var fontSizePercent by mutableIntStateOf(sp.getInt(KEY_FONT_SCALE, 100))
        private set

    /** 加载过渡：抓旧页面截图糊开垫底，代替白屏。关掉就只有底色 + 进度条。 */
    var blurTransition by mutableStateOf(sp.getBoolean(KEY_BLUR_TRANSITION, true))
        private set

    /** 自定义引擎列表第一次从库里读回来之后，才按存储的 id 恢复选中项。 */
    private var engineRestored = false

    init {
        scope.launch {
            engineDao.observe().collect { rows ->
                customEngines.clear()
                customEngines.addAll(rows.map { CustomEngine(it.id, it.name, it.queryUrl, it.suffix) })
                if (!engineRestored) {
                    engineRestored = true
                    searchEngine = SearchEngines.fromId(sp.getString(KEY_SEARCH, null), customEngines)
                }
            }
        }
        searchEngine = SearchEngines.fromId(sp.getString(KEY_SEARCH, null), customEngines)
    }

    fun applySearchEngine(engine: SearchProvider) {
        searchEngine = engine
        sp.edit().putString(KEY_SEARCH, engine.id).apply()
    }

    /**
     * 新增一个自定义搜索引擎。
     *
     * @param name 展示名，空的话用域名兜底
     * @param rawTemplate 搜索地址模板，必须含 %s 或 {query}
     * @return 成功返回 true；模板不合法返回 false
     */
    fun addCustomEngine(name: String, rawTemplate: String): Boolean {
        val parsed = SearchEngines.parseTemplate(rawTemplate) ?: return false
        val trimmedName = name.trim().ifBlank { hostOf(parsed.prefix) }
        val engine = CustomEngine(
            id = "custom-${System.currentTimeMillis()}",
            name = trimmedName,
            queryUrl = parsed.prefix,
            suffix = parsed.suffix,
        )
        scope.launch {
            engineDao.upsert(
                com.lumen.browser.core.db.EngineEntity(engine.id, engine.name, engine.queryUrl, engine.suffix)
            )
        }
        return true
    }

    fun removeCustomEngine(id: String) {
        if (searchEngine.id == id) applySearchEngine(SearchEngines.default)
        scope.launch { engineDao.delete(id) }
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

    fun applyBlurTransition(value: Boolean) {
        blurTransition = value
        sp.edit().putBoolean(KEY_BLUR_TRANSITION, value).apply()
    }

    private fun hostOf(url: String): String =
        runCatching { android.net.Uri.parse(url).host ?: url }.getOrDefault(url)

    private companion object {
        const val KEY_SEARCH = "search_engine"
        const val KEY_REDIRECT = "redirect_mode"
        const val KEY_MAX_REDIRECTS = "max_redirects"
        const val KEY_UNWRAP = "unwrap_tracking"
        const val KEY_FONT_SCALE = "font_scale"
        const val KEY_BLUR_TRANSITION = "blur_transition"
    }
}
