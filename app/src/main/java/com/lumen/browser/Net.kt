package com.lumen.browser

import android.content.Context
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.EventListener
import okhttp3.Handshake
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

/** 一个域名测出来的最优节点。 */
data class Node(
    val host: String,
    val ip: String,
    val rtt: Long,
    val ts: Long,
)

/**
 * 网络层全部使用 OkHttp。
 *
 * 测速思路：对每个候选 IP 单独建一个 OkHttpClient，DNS 强制指向这个 IP，
 * 用 EventListener 记录 callStart → secureConnectEnd 的真实握手耗时。
 * TLS 握手、SNI、证书链校验都走 OkHttp / 系统实现，
 * 证书对不上、或者连不上的 IP 会被直接剔除，不会把错误地址写进 hosts。
 */
class Net(private val context: Context) {

    companion object {
        val HOSTS = listOf(
            "github.com",
            "api.github.com",
            "raw.githubusercontent.com",
            "codeload.github.com",
            "objects.githubusercontent.com",
        )
    }

    private val probeBase: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(2500, TimeUnit.MILLISECONDS)
        .readTimeout(2500, TimeUnit.MILLISECONDS)
        .writeTimeout(2500, TimeUnit.MILLISECONDS)
        .retryOnConnectionFailure(false)
        .connectionPool(ConnectionPool(0, 1, TimeUnit.MILLISECONDS))
        .build()

    private val dohClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    /** 同步版 DoH，给下载用的 DNS 调用（DNS 接口本身是阻塞的）。 */
    fun resolveViaDohBlocking(host: String): List<String> {
        val endpoints = listOf(
            "https://dns.alidns.com/resolve?name=$host&type=1",
            "https://doh.pub/dns-query?name=$host&type=1",
            "https://1.1.1.1/dns-query?name=$host&type=A",
        )
        for (endpoint in endpoints) {
            try {
                val request = Request.Builder()
                    .url(endpoint)
                    .header("Accept", "application/dns-json")
                    .build()
                val body = dohClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) response.body.string() else null
                } ?: continue
                val answers = JSONObject(body).optJSONArray("Answer") ?: continue
                val ips = ArrayList<String>()
                for (i in 0 until answers.length()) {
                    val item = answers.getJSONObject(i)
                    if (item.optInt("type") == 1) {
                        val ip = item.optString("data")
                        if (isPublic(ip) && ip !in ips) ips.add(ip)
                    }
                }
                if (ips.isNotEmpty()) return ips
            } catch (_: Throwable) {
                // 换下一个 DoH 服务商
            }
        }
        return emptyList()
    }

    suspend fun resolveViaDoh(host: String): List<String> =
        withContext(Dispatchers.IO) { resolveViaDohBlocking(host) }

    private fun isPublic(ip: String): Boolean = try {
        val address = InetAddress.getByName(ip)
        !(address.isAnyLocalAddress || address.isLoopbackAddress || address.isLinkLocalAddress ||
            address.isSiteLocalAddress || address.isMulticastAddress)
    } catch (_: Throwable) {
        false
    }

    private class ProbeListener : EventListener() {
        private var start = 0L
        private var secured = 0L

        override fun callStart(call: okhttp3.Call) {
            start = System.nanoTime()
        }

        override fun secureConnectEnd(call: okhttp3.Call, handshake: Handshake?) {
            secured = System.nanoTime()
        }

        fun elapsedMs(): Long? =
            if (start > 0 && secured > start) (secured - start) / 1_000_000 else null
    }

    /** 测单个 IP：真实发一次请求，证书校验通过且有响应才算有效，返回握手往返毫秒。 */
    suspend fun probe(host: String, ip: String): Long? = withContext(Dispatchers.IO) {
        val listener = ProbeListener()
        val client = probeBase.newBuilder()
            .dns(
                Dns { _ ->
                    listOf(InetAddress.getByName(ip))
                },
            )
            .eventListener(listener)
            .build()
        val begin = System.nanoTime()
        try {
            val request = Request.Builder()
                .url("https://$host/")
                .header("User-Agent", "GitGo/2.0")
                .head()
                .build()
            client.newCall(request).execute().use { response ->
                val total = (System.nanoTime() - begin) / 1_000_000
                if (response.code in 100..599) listener.elapsedMs() ?: total else null
            }
        } catch (_: Throwable) {
            null
        } finally {
            client.connectionPool.evictAll()
        }
    }

    /** 测一个域名：DoH 拿候选 → 并发实测 → 取最快。 */
    suspend fun testHost(host: String): Node? {
        val ips = resolveViaDoh(host)
        if (ips.isEmpty()) return null
        val candidates = ips.take(6)
        val results = coroutineScope {
            candidates.map { ip ->
                async(Dispatchers.IO) {
                    val rtt = probe(host, ip)
                    if (rtt != null) Node(host, ip, rtt, System.currentTimeMillis()) else null
                }
            }.awaitAll()
        }.filterNotNull()
        return results.minByOrNull { it.rtt }
    }
}

/** 节点缓存：存 SharedPreferences，App 重启后仍然生效。 */
class NodeStore(context: Context) {

    private val prefs = context.getSharedPreferences("gitgo_nodes", Context.MODE_PRIVATE)

    fun load(): List<Node> {
        val text = prefs.getString("nodes", null) ?: return emptyList()
        return try {
            val array = JSONArray(text)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        Node(
                            host = item.getString("host"),
                            ip = item.getString("ip"),
                            rtt = item.getLong("rtt"),
                            ts = item.optLong("ts"),
                        ),
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun save(nodes: List<Node>) {
        val array = JSONArray()
        for (node in nodes) {
            array.put(
                JSONObject()
                    .put("host", node.host)
                    .put("ip", node.ip)
                    .put("rtt", node.rtt)
                    .put("ts", node.ts),
            )
        }
        prefs.edit().putString("nodes", array.toString()).apply()
    }

    fun best(host: String): Node? = load().firstOrNull { it.host == host }

    fun ageMinutes(): Long {
        val nodes = load()
        if (nodes.isEmpty()) return Long.MAX_VALUE
        return (System.currentTimeMillis() - nodes.maxOf { it.ts }) / 60_000
    }

    fun hostsText(): String {
        val nodes = load().sortedBy { it.host }
        if (nodes.isEmpty()) return "# 还没有测速结果，先点“开始测速”"
        val time = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
            .format(java.util.Date())
        return buildString {
            appendLine("# GitGo hosts · $time")
            appendLine("# Windows: C:\\Windows\\System32\\drivers\\etc\\hosts")
            appendLine("# macOS / Linux: /etc/hosts")
            for (node in nodes) {
                append(node.ip.padEnd(18))
                append(node.host)
                append('\n')
            }
        }
    }
}

/** 下载用的 DNS：优先测速出来的最优 IP，没有就走 DoH 拿干净 IP，最后才用系统 DNS。 */
class BestDns(private val store: NodeStore, private val net: Net) : Dns {

    override fun lookup(hostname: String): List<InetAddress> {
        val cached = store.best(hostname)
        if (cached != null) {
            runCatching { return listOf(InetAddress.getByName(cached.ip)) }
        }
        if (hostname in Net.HOSTS) {
            val resolved = net.resolveViaDohBlocking(hostname)
            if (resolved.isNotEmpty()) {
                val addresses = resolved.mapNotNull {
                    runCatching { InetAddress.getByName(it) }.getOrNull()
                }
                if (addresses.isNotEmpty()) return addresses
            }
        }
        return Dns.SYSTEM.lookup(hostname)
    }
}
