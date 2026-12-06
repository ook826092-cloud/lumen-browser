package com.lumen.browser.core.diag

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class ApiHeader(val name: String, val value: String)

/** 一次待发的请求。字段和 UI 表单一一对应。 */
data class ApiRequest(
    val method: String = "GET",
    val url: String = "",
    val headers: List<ApiHeader> = emptyList(),
    val body: String = "",
    val contentType: String = "application/json",
)

data class ApiResult(
    val status: Int = 0,
    val millis: Long = 0,
    val headers: String = "",
    val body: String = "",
    val size: Long = 0,
    val error: String? = null,
)

/**
 * 开发者工具里的「网络请求」：一个能发 GET/POST/PUT/PATCH/DELETE/HEAD 的小 Postman。
 *
 * 走 OkHttp，和浏览器内核的流量互不干扰（内核是 GeckoView 自己的网络栈）。
 * 每次请求都抄一份进 [NetLog]，方便事后回看。
 */
object ApiClient {

    private const val MAX_PREVIEW = 256 * 1024

    val METHODS = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(40, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun execute(spec: ApiRequest): ApiResult = withContext(Dispatchers.IO) {
        val url = normalizeUrl(spec.url)
        if (url == null) {
            return@withContext ApiResult(error = "地址不合法：需要以 http:// 或 https:// 开头")
        }
        val started = System.currentTimeMillis()
        try {
            val builder = Request.Builder().url(url)
            spec.headers
                .filter { it.name.isNotBlank() }
                .forEach { builder.addHeader(it.name.trim(), it.value) }

            val method = spec.method.uppercase()
            val hasBody = method in setOf("POST", "PUT", "PATCH", "DELETE") && spec.body.isNotEmpty()
            if (hasBody) {
                val media = (spec.contentType.ifBlank { "text/plain" }).toMediaTypeOrNull()
                builder.method(method, spec.body.toRequestBody(media))
            } else {
                builder.method(method, if (method == "GET" || method == "HEAD") null else "".toRequestBody(null))
            }

            client.newCall(builder.build()).execute().use { response ->
                val millis = System.currentTimeMillis() - started
                val preview = runCatching { response.peekBody(MAX_PREVIEW.toLong()).string() }
                    .getOrElse { "" }
                val headersText = response.headers.joinToString("\n") { "${it.first}: ${it.second}" }
                val reqHeaders = spec.headers.joinToString("\n") { "${it.name}: ${it.value}" }
                val result = ApiResult(
                    status = response.code,
                    millis = millis,
                    headers = headersText,
                    body = preview,
                    size = preview.toByteArray().size.toLong(),
                )
                NetLog.record(
                    NetEntry(
                        seq = 0,
                        at = System.currentTimeMillis(),
                        method = method,
                        url = url,
                        status = response.code,
                        millis = millis,
                        requestBytes = spec.body.toByteArray().size.toLong(),
                        responseBytes = result.size,
                        requestHeaders = reqHeaders,
                        responseHeaders = headersText,
                        responsePreview = preview.take(4000),
                    ),
                )
                result
            }
        } catch (t: Throwable) {
            val millis = System.currentTimeMillis() - started
            val message = t.message ?: t.javaClass.simpleName
            NetLog.record(
                NetEntry(
                    seq = 0,
                    at = System.currentTimeMillis(),
                    method = spec.method.uppercase(),
                    url = url,
                    status = 0,
                    millis = millis,
                    requestBytes = spec.body.toByteArray().size.toLong(),
                    responseBytes = 0,
                    error = message,
                    requestHeaders = spec.headers.joinToString("\n") { "${it.name}: ${it.value}" },
                ),
            )
            ApiResult(millis = millis, error = message)
        }
    }

    /** 没写协议头时按 https 补，顺手挡掉明显不是地址的输入。 */
    fun normalizeUrl(raw: String): String? {
        val t = raw.trim()
        if (t.isEmpty()) return null
        val withScheme = if (t.startsWith("http://", true) || t.startsWith("https://", true)) t else "https://$t"
        return runCatching { java.net.URL(withScheme) }.getOrNull()?.let {
            if (it.host.isNullOrBlank()) null else withScheme
        }
    }
}
