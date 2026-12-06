package com.lumen.browser.core.parser

import com.lumen.browser.core.MediaItem
import com.lumen.browser.core.MediaKind
import com.lumen.browser.core.ParsedResult
import com.lumen.browser.core.ParserGrade
import com.lumen.browser.core.SiteParseException
import com.lumen.browser.core.SiteParser
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jsoup.Jsoup

/**
 * 站点解析器实现。
 *
 * 实现约定（跟 [SiteParser] 文档一致）：
 *  - [matches] 只看 URL，不发请求；
 *  - [parse] 内部发请求，失败返回带 error 的 [ParsedResult]；
 *  - 解析器无状态，可并发。
 *
 * 站点改版是常态，所以每个解析器都要：
 *  1. 取不到就返回 error，不要瞎猜；
 *  2. 兼容多种返回格式（JSON / HTML / 移动端接口）；
 *  3. 不要存 Cookie 到磁盘。
 */

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

private const val UA_MOBILE =
    "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Mobile Safari/537.36"

// ───────────────────────── 抖音 ─────────────────────────

/**
 * 抖音：短链 → 展开 → 取 `RENDER_DATA` / `__pace_f` 里的 JSON。
 * 图文（图集）与视频都从同一份数据里出。
 */
class DouyinParser : SiteParser {
    override val id = "douyin"
    override val displayName = "抖音"
    override val hosts = listOf("douyin.com", "iesdouyin.com", "v.douyin.com")
    override val grade = ParserGrade.A

    override fun matches(url: String) = hosts.any { url.contains(it, ignoreCase = true) }

    override suspend fun parse(url: String, headers: Map<String, String>): ParsedResult {
        val doc = fetch(url, headers)
        val renderData = doc.select("script[id=RENDER_DATA]").firstOrNull()?.data()?.let {
            java.net.URLDecoder.decode(it, "UTF-8")
        }
        if (renderData.isNullOrBlank()) {
            return ParsedResult(
                source = id,
                error = "没拿到 RENDER_DATA，可能触发了风控或页面已改版",
            )
        }

        return try {
            val root = json.parseToJsonElement(renderData).jsonObject
            val detail = root.findItemObject("aweme") ?: root
            val media = mutableListOf<MediaItem>()

            // 视频
            detail.findString("video", "play_addr", "url_list")?.let { u ->
                media += MediaItem(
                    id = detail.findString("aweme_id") ?: u.hashCode().toString(),
                    kind = MediaKind.VIDEO,
                    url = u,
                    title = detail.findString("desc") ?: "抖音视频",
                    width = detail.findInt("video", "width"),
                    height = detail.findInt("video", "height"),
                    durationSec = detail.findInt("video", "duration")?.div(1000),
                    coverUrl = detail.findString("video", "cover", "url_list"),
                    fromSite = id,
                )
            }

            // 图集
            detail.findArray("images")?.forEach { img ->
                val url2 = img.findString("url_list") ?: return@forEach
                media += MediaItem(
                    id = url2.hashCode().toString(),
                    kind = MediaKind.IMAGE,
                    url = url2,
                    title = detail.findString("desc") ?: "抖音图片",
                    fromSite = id,
                )
            }

            ParsedResult(
                source = id,
                media = media,
                text = detail.findString("desc"),
                author = detail.findString("author", "nickname"),
                authorHandle = detail.findString("author", "unique_id"),
                canonicalUrl = url,
                error = if (media.isEmpty()) "解析到结构但没找到媒体直链" else null,
            )
        } catch (e: Throwable) {
            ParsedResult(source = id, error = "解析 RENDER_DATA 失败：${e.message}")
        }
    }

    private fun fetch(url: String, headers: Map<String, String>) =
        Jsoup.connect(url).userAgent(UA_MOBILE).headers(headers).timeout(15_000).get()
}

// ───────────────────────── B 站 ─────────────────────────

/**
 * B 站：`playurl` 接口 + WBI 签名。
 * WBI 签名算法较复杂（需要取 nav 接口的 img_key/sub_key 做混合 + MD5），
 * 这里只放骨架，实现在 19.4 节逐步补完。
 */
class BilibiliParser : SiteParser {
    override val id = "bilibili"
    override val displayName = "哔哩哔哩"
    override val hosts = listOf("bilibili.com", "b23.tv")
    override val grade = ParserGrade.B

    override fun matches(url: String) = hosts.any { url.contains(it, ignoreCase = true) }

    override suspend fun parse(url: String, headers: Map<String, String>): ParsedResult {
        val bvid = Regex("""(?:video/|bvid=)(BV[0-9A-Za-z]+)""").find(url)?.groupValues?.get(1)
            ?: return ParsedResult(source = id, error = "从 URL 里拿不到 BV 号")

        // TODO(19.4): 实现 WBI 签名后再调 playurl；目前返回骨架，供看结构
        return ParsedResult(
            source = id,
            canonicalUrl = "https://www.bilibili.com/video/$bvid",
            error = "WBI 签名尚未实现，暂不能出直链；可先用资源嗅探",
        )
    }
}

// ───────────────────────── X (Twitter) ─────────────────────────

/**
 * X：抓单条公开推文，出正文、作者、时间、图片、视频封面、引用帖；
 * 可选抓同一作者的整串 thread。
 *
 * 不走官方 API（要付费），走公开页面 + GraphQL guest token。
 */
class XParser : SiteParser {
    override val id = "x"
    override val displayName = "X (Twitter)"
    override val hosts = listOf("x.com", "twitter.com", "fxtwitter.com", "vxtwitter.com")
    override val grade = ParserGrade.B

    override fun matches(url: String) = hosts.any { url.contains(it, ignoreCase = true) }

    override suspend fun parse(url: String, headers: Map<String, String>): ParsedResult {
        // fxtwitter / vxtwitter 是开源镜像，直接出 JSON，最省事
        val fxUrl = when {
            url.contains("fxtwitter.com") -> url
            url.contains("vxtwitter.com") -> url.replace("vxtwitter.com", "api.fxtwitter.com")
            else -> url.replace(Regex("""(?:www\.)?(?:x|twitter)\.com"""), "api.fxtwitter.com")
        }

        return try {
            val body = Jsoup.connect(fxUrl)
                .userAgent(UA_MOBILE)
                .ignoreContentType(true)
                .timeout(15_000)
                .execute()
                .body()

            val root = json.parseToJsonElement(body).jsonObject
            val tweet = root["tweet"]?.jsonObject ?: root
            val media = mutableListOf<MediaItem>()

            tweet.findArray("media", "photos")?.forEach { p ->
                val u = p.findString("url") ?: return@forEach
                media += MediaItem(
                    id = u.hashCode().toString(),
                    kind = MediaKind.IMAGE,
                    url = u,
                    title = tweet.findString("text")?.take(50) ?: "X 图片",
                    width = p.findInt("width"),
                    height = p.findInt("height"),
                    fromSite = id,
                )
            }
            tweet["media"]?.jsonObject?.get("video")?.jsonObject?.let { v ->
                val u = v.findString("url") ?: return@let
                media += MediaItem(
                    id = u.hashCode().toString(),
                    kind = MediaKind.VIDEO,
                    url = u,
                    title = tweet.findString("text")?.take(50) ?: "X 视频",
                    width = v.findInt("width"),
                    height = v.findInt("height"),
                    coverUrl = v.findString("thumbnail_url"),
                    durationSec = v.findInt("duration"),
                    fromSite = id,
                )
            }

            ParsedResult(
                source = id,
                media = media,
                text = tweet.findString("text"),
                author = tweet.findString("author", "name"),
                authorHandle = tweet.findString("author", "screen_name"),
                publishedAt = tweet.findString("created_at"),
                canonicalUrl = tweet.findString("url") ?: url,
                error = if (media.isEmpty() && tweet.findString("text").isNullOrBlank()) {
                    "没抓到内容，推文可能已删除或受保护"
                } else null,
            )
        } catch (e: Throwable) {
            ParsedResult(source = id, error = "抓取失败：${e.message}")
        }
    }
}

// ───────────────────────── JSON 取值小工具 ─────────────────────────

private fun JsonObject.findString(vararg path: String): String? {
    var cur: kotlinx.serialization.json.JsonElement = this
    for (p in path) {
        cur = (cur as? JsonObject)?.get(p) ?: return null
    }
    return (cur as? kotlinx.serialization.json.JsonPrimitive)?.let {
        if (it.isString) it.content else it.toString()
    }
}

private fun JsonObject.findInt(vararg path: String): Int? =
    findString(*path)?.toIntOrNull()

private fun JsonObject.findArray(vararg path: String): List<JsonObject>? {
    var cur: kotlinx.serialization.json.JsonElement = this
    for (p in path) {
        cur = (cur as? JsonObject)?.get(p) ?: return null
    }
    return (cur as? kotlinx.serialization.json.JsonArray)
        ?.mapNotNull { it as? JsonObject }
}

/** 在 JSON 里递归找第一个含目标 key 的对象 */
private fun JsonObject.findItemObject(key: String): JsonObject? {
    if (this.containsKey(key)) return this[key] as? JsonObject
    for (v in values) {
        (v as? JsonObject)?.findItemObject(key)?.let { return it }
    }
    return null
}
