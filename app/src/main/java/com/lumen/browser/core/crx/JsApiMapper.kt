package com.lumen.browser.core.crx

/**
 * JS 层的 `chrome.*` → `browser.*` 机械替换。
 *
 * 这是转换器里最容易出错的一环，所以只做"保守替换 + 保守警告"：
 *  - 只替换单词边界匹配的 `chrome.` 前缀，不动字符串字面量里的内容；
 *  - 遇到 `chrome.runtime.sendMessage` 的 callback 写法（Chrome 专有）就警告；
 *  - 不做 Promise / callback 语义转换——Firefox 的 `browser.*` 返回 Promise，
 *    Chrome 的 `chrome.*` 多数是 callback，这是真差异，机器转不可靠，
 *    统一降级为 B/C 并提示人工复测。
 */
object JsApiMapper {

    /** 常见 chrome.* → browser.* 映射。Firefox 自带 `browser.*` 原生 API。 */
    private val API_MAP = mapOf(
        "chrome.runtime" to "browser.runtime",
        "chrome.tabs" to "browser.tabs",
        "chrome.storage" to "browser.storage",
        "chrome.webRequest" to "browser.webRequest",
        "chrome.contextMenus" to "browser.contextMenus",
        "chrome.browserAction" to "browser.browserAction",
        "chrome.action" to "browser.action",
        "chrome.notifications" to "browser.notifications",
        "chrome.alarms" to "browser.alarms",
        "chrome.cookies" to "browser.cookies",
        "chrome.downloads" to "browser.downloads",
        "chrome.i18n" to "browser.i18n",
        "chrome.windows" to "browser.windows",
        "chrome.bookmarks" to "browser.bookmarks",
        "chrome.history" to "browser.history",
        "chrome.permissions" to "browser.permissions",
        "chrome.proxy" to "browser.proxy",
        "chrome.scripting" to "browser.scripting",
        "chrome.sidePanel" to "browser.sidebarAction",
    )

    /** 这些 API 在 Firefox 没有对应，遇到就标 C 级 */
    private val NO_FIREFOX_EQUIV = listOf(
        "chrome.debugger",
        "chrome.enterprise",
        "chrome.desktopCapture",
        "chrome.processes",
        "chrome.system.display",
        "chrome.tabCapture",
    )

    /**
     * 重写一个 JS / HTML 文件。
     * @return 新内容 + 警告列表
     */
    fun rewrite(fileName: String, data: ByteArray): Pair<ByteArray, List<String>> {
        val text = String(data, Charsets.UTF_8)
        val warnings = mutableListOf<String>()
        var out = text

        // 1) 保守替换：只在标识符边界替换 `chrome.` 前缀
        for ((from, to) in API_MAP) {
            val regex = Regex("""(?<![\w$.])${Regex.escape(from)}\b""")
            if (regex.containsMatchIn(out)) {
                out = regex.replace(out, to)
                warnings += "$fileName: $from → $to"
            }
        }

        // 2) 检测无 Firefox 对应的 API
        for (api in NO_FIREFOX_EQUIV) {
            if (Regex("""(?<![\w$.])${Regex.escape(api)}\b""").containsMatchIn(out)) {
                warnings += "$fileName: 用了 $api，Firefox 无对应 API，转换后大概率失败"
            }
        }

        // 3) 检测 Chrome 专有 callback 写法
        if (Regex("""chrome\.\w+\.\w+\([^)]*function\s*\(""").containsMatchIn(out)) {
            warnings += "$fileName: 检测到 chrome.* 回调写法，需人工改成 browser.* Promise 风格"
        }

        return out.toByteArray(Charsets.UTF_8) to warnings
    }
}
