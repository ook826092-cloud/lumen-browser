package com.lumen.browser.core.parser

import com.lumen.browser.core.MediaItem
import com.lumen.browser.core.MediaKind
import com.lumen.browser.core.ParsedResult
import com.lumen.browser.core.ParserGrade
import com.lumen.browser.core.SiteParseException
import com.lumen.browser.core.SiteParser
import java.util.concurrent.CopyOnWriteArrayList

/**
 * 解析器注册表。
 *
 * 三层兜底：
 *  1. **站点专用解析器**（A/B 级）：抖音、B 站、X、YouTube 等，出直链；
 *  2. **浏览器嗅探**：GeckoView 的 `MediaElement` / 网络请求钩子，抓到啥算啥；
 *  3. **yt-dlp 兜底**（仅 full flavor）：长尾站点。
 *
 * 路由：按 host 后缀匹配，最长匹配优先。没匹配上就走嗅探。
 */
object SiteParserRegistry {

    private val parsers = CopyOnWriteArrayList<SiteParser>()

    init {
        // 首批 16 站：A 级 4 个，B 级 12 个。
        // 这里只放最稳定的几个；其余按 19.4 节清单逐个补。
        register(DouyinParser())
        register(BilibiliParser())
        register(XParser())
        register(GenericMediaParser())
    }

    fun register(parser: SiteParser) {
        parsers += parser
    }

    /** 按 URL 找解析器；最长 host 后缀优先 */
    fun resolve(url: String): SiteParser? {
        val host = hostOf(url)
        return parsers
            .filter { p -> p.hosts.any { host.endsWith(it, ignoreCase = true) } }
            .maxByOrNull { p -> p.hosts.maxOf { it.length } }
    }

    /** 主入口：解析一个 URL */
    suspend fun parse(url: String, headers: Map<String, String> = emptyMap()): ParsedResult {
        val parser = resolve(url)
            ?: return ParsedResult(
                source = "sniff",
                error = "没有匹配的站点解析器，请用资源嗅探手动抓取",
            )
        return try {
            parser.parse(url, headers)
        } catch (e: SiteParseException) {
            ParsedResult(source = parser.id, error = e.message)
        } catch (e: Throwable) {
            ParsedResult(source = parser.id, error = "解析异常：${e::class.simpleName}: ${e.message}")
        }
    }

    fun all(): List<SiteParser> = parsers.toList()

    private fun hostOf(url: String): String = try {
        java.net.URI(url).host ?: url
    } catch (_: Throwable) {
        url
    }
}

// ───────────────────────── 通用嗅探兜底 ─────────────────────────

/**
 * 通用媒体解析器：不针对特定站点，靠 HTML 里的 `<video>` / `<audio>` / `og:image`
 * 等通用标记抓媒体。作为没专用解析器时的最后一站。
 */
class GenericMediaParser : SiteParser {
    override val id = "generic"
    override val displayName = "通用媒体嗅探"
    override val hosts: List<String> = emptyList()  // 不参与 host 路由，只做兜底
    override val grade = ParserGrade.B

    override fun matches(url: String) = true

    override suspend fun parse(url: String, headers: Map<String, String>): ParsedResult {
        val doc = try {
            org.jsoup.Jsoup.connect(url)
                .userAgent(UA)
                .headers(headers)
                .timeout(15_000)
                .get()
        } catch (e: Throwable) {
            return ParsedResult(source = id, error = "抓取失败：${e.message}")
        }

        val media = mutableListOf<MediaItem>()

        // <video src> / <video><source src>
        doc.select("video, video source").forEach { el ->
            val src = el.absUrl("src").ifBlank { el.attr("src") }
            if (src.isNotBlank()) {
                media += MediaItem(
                    id = src.hashCode().toString(),
                    kind = MediaKind.VIDEO,
                    url = src,
                    title = doc.title(),
                    mimeType = el.attr("type").ifBlank { null },
                )
            }
        }

        // <audio src>
        doc.select("audio, audio source").forEach { el ->
            val src = el.absUrl("src").ifBlank { el.attr("src") }
            if (src.isNotBlank()) {
                media += MediaItem(
                    id = src.hashCode().toString(),
                    kind = MediaKind.AUDIO,
                    url = src,
                    title = doc.title(),
                    mimeType = el.attr("type").ifBlank { null },
                )
            }
        }

        // og:image / og:video
        doc.select("meta[property=og:video], meta[property=og:video:url]").forEach { el ->
            val src = el.attr("content")
            if (src.isNotBlank()) {
                media += MediaItem(
                    id = src.hashCode().toString(),
                    kind = MediaKind.VIDEO,
                    url = src,
                    title = doc.title(),
                )
            }
        }

        return ParsedResult(
            source = id,
            media = media,
            canonicalUrl = doc.location(),
            error = if (media.isEmpty()) "页面里没找到可下载的媒体" else null,
        )
    }

    private companion object {
        const val UA = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Lumen/0.1 Mobile Safari/537.36"
    }
}
