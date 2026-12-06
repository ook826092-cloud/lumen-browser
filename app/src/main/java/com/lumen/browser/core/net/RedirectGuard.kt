package com.lumen.browser.core.net

import android.net.Uri
import android.util.Base64
import com.lumen.browser.core.store.RedirectMode

/**
 * 重定向守卫。
 *
 * 每个标签页一个实例，记住"这一次导航已经跳了几次"和"从哪个站出发"。
 * 三档策略：
 *  - OFF：全部放行，只做基本的安全解包
 *  - SMART：限跳数、拦自动刷新劫持（由调用方判断）、解追踪参数
 *  - STRICT：再额外拦跨站重定向（同站 http→https 升级不算）
 */
class RedirectGuard(
    private val mode: () -> RedirectMode,
    private val maxRedirects: () -> Int,
    private val onBlocked: (targetHost: String, reason: BlockReason) -> Unit,
) {

    enum class BlockReason { TOO_MANY, CROSS_SITE }

    private var hops = 0
    private var originHost: String? = null

    /** 新导航开始时清零；返回 true 放行，false 拦下。 */
    fun shouldAllow(url: String, isRedirect: Boolean, currentUrl: String?): Boolean {
        val host = hostOf(url) ?: return true

        if (!isRedirect) {
            hops = 0
            originHost = host
            return true
        }

        hops++
        val mode = mode()
        if (mode == RedirectMode.OFF) return true

        if (hops > maxRedirects()) {
            onBlocked(host, BlockReason.TOO_MANY)
            return false
        }

        if (mode == RedirectMode.STRICT) {
            val from = hostOf(currentUrl.orEmpty()) ?: originHost
            if (from != null && !sameSite(from, host) && !isHttpsUpgrade(currentUrl.orEmpty(), url)) {
                onBlocked(host, BlockReason.CROSS_SITE)
                return false
            }
        }

        return true
    }

    companion object {

        /** 已知的追踪中转参数，命中就直接取真实地址，少跳一次。 */
        fun unwrapTracking(url: String): String {
            val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return url
            val host = uri.host?.lowercase() ?: return url
            val target = when {
                host.endsWith("google.com") && uri.path == "/url" ->
                    uri.getQueryParameter("q") ?: uri.getQueryParameter("url")

                host.endsWith("bing.com") && uri.path?.startsWith("/ck/a") == true ->
                    decodeBingU(uri.getQueryParameter("u"))

                host.endsWith("facebook.com") && uri.path == "/l.php" ->
                    uri.getQueryParameter("u")

                host.endsWith("youtube.com") && uri.path == "/redirect" ->
                    uri.getQueryParameter("q")

                host == "l.facebook.com" || host == "lm.facebook.com" ->
                    uri.getQueryParameter("u")

                else -> null
            }
            return if (!target.isNullOrBlank() && target.startsWith("http")) target else url
        }

        /** 必应把真实地址编码成 a1<base64url>。 */
        private fun decodeBingU(raw: String?): String? {
            if (raw.isNullOrBlank()) return null
            val payload = raw.removePrefix("a1")
            return runCatching {
                String(Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP))
            }.getOrNull()
        }

        fun hostOf(url: String): String? =
            runCatching { Uri.parse(url).host?.lowercase() }.getOrNull()

        /** 粗粒度同站判断：去掉 www. 后比较后两段（覆盖常见的 com.cn / co.uk 这类）。 */
        fun sameSite(a: String, b: String): Boolean {
            val ha = normalizeHost(a)
            val hb = normalizeHost(b)
            if (ha == hb) return true
            return registrable(ha) == registrable(hb)
        }

        private fun normalizeHost(host: String): String =
            host.lowercase().removePrefix("www.")

        private fun registrable(host: String): String {
            val parts = host.split('.')
            if (parts.size <= 2) return host
            val twoLevelSuffixes = setOf("com.cn", "net.cn", "org.cn", "gov.cn", "co.uk", "org.uk",
                "co.jp", "com.hk", "com.tw", "com.au", "com.sg", "co.kr")
            val tail2 = parts.takeLast(2).joinToString(".")
            return if (tail2 in twoLevelSuffixes && parts.size >= 3) {
                parts.takeLast(3).joinToString(".")
            } else {
                tail2
            }
        }

        private fun isHttpsUpgrade(from: String, to: String): Boolean =
            from.startsWith("http://") && to.startsWith("https://") &&
                sameSite(hostOf(from).orEmpty(), hostOf(to).orEmpty())
    }
}
