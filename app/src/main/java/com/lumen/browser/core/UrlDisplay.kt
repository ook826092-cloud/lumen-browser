package com.lumen.browser.core

/**
 * 地址栏显示用的域名处理。
 *
 * 常态只显示主域名（eTLD+1），完整 URL 留在编辑态。
 * 不引公共后缀库，内置一张常见复合后缀表，够覆盖国内和常见国际站。
 */
object UrlDisplay {

    private val IPV4 = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

    /** 这些后缀要取三段才算主域名。 */
    private val COMPOUND = setOf(
        // 英国
        "co.uk", "org.uk", "ac.uk", "gov.uk", "me.uk", "net.uk",
        // 中国
        "com.cn", "net.cn", "org.cn", "gov.cn", "edu.cn", "ac.cn",
        // 港澳台
        "com.hk", "org.hk", "net.hk", "edu.hk", "gov.hk",
        "com.tw", "org.tw", "net.tw", "edu.tw", "gov.tw",
        "com.mo",
        // 东南亚
        "com.sg", "com.my", "com.ph", "com.vn", "com.th", "co.th",
        "co.id", "or.id", "ac.id", "go.id",
        // 日韩
        "co.jp", "ne.jp", "or.jp", "ac.jp", "go.jp",
        "co.kr", "or.kr", "ne.kr", "go.kr",
        // 大洋洲
        "com.au", "net.au", "org.au", "edu.au", "gov.au",
        "co.nz", "net.nz", "org.nz", "govt.nz",
        // 南亚
        "co.in", "net.in", "org.in", "gov.in",
        // 拉美
        "com.br", "com.mx", "com.ar", "com.co", "com.pe", "com.ve", "com.cl",
        // 欧洲其他国家
        "com.tr", "com.ru", "com.ua", "com.pl", "co.il",
        // 非洲 / 中东
        "co.za", "org.za", "gov.za", "com.eg", "com.sa", "com.ae",
    )

    /**
     * 从完整 URL 取显示用主域名。
     *
     * ```
     * https://baike.baidu.com/item/法国  → baidu.com
     * https://www.gov.cn/              → gov.cn
     * http://192.168.1.1:8080/         → 192.168.1.1
     * about:blank                      → about:blank
     * ```
     */
    fun mainDomain(url: String): String {
        if (url.isBlank()) return ""
        val isHttp = url.startsWith("http://", true) || url.startsWith("https://", true)
        if (!isHttp) return url.take(40)
        val host = runCatching { android.net.Uri.parse(url).host }.getOrNull()
        if (host.isNullOrBlank()) return url.take(40)
        return ofHost(host)
    }

    /** 只处理主机名本身。 */
    fun ofHost(rawHost: String): String {
        val host = rawHost.removePrefix("www.").lowercase()
        if (host.isEmpty()) return rawHost
        if (IPV4.matches(host)) return host
        val parts = host.split('.')
        if (parts.size <= 2) return host
        val lastTwo = parts.takeLast(2).joinToString(".")
        return if (lastTwo in COMPOUND) {
            parts.takeLast(3).joinToString(".")
        } else {
            lastTwo
        }
    }
}
