package com.lumen.browser.core.crx

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * CRX → XPI 转换器（App 内）。
 *
 * 背景：Chrome 扩展是 `.crx`，Firefox 扩展是 `.xpi`。
 * 两者内层都是 ZIP + `manifest.json`，只是外壳不同、manifest 字段命名不同、
 * API 命名不同（`chrome.*` vs `browser.*`）。所以可以机械转换，
 * 转换后再送 AMO unlisted 签名（Mozilla 预编译 GeckoView 强制签名）。
 *
 * 兼容分级（见 [ConversionGrade]）：
 *  A = 只用了 browser.* 或纯声明式权限，转完基本能跑；
 *  B = 用了少量 chrome.* API，已机械替换成 browser.*，需要人工复测；
 *  C = 用了 Service Worker / 专有 API / Native Messaging，转完大概率跑不通，
 *      仅作"看效果"，不打包进 release，只在 parser-lab 里。
 *
 * 参考：CRX2/CRX3 容器格式见 Chromium `crx3.proto`；
 * WebExtension manifest 差异见 MDN "Chrome incompatibilities"。
 */
object CrxToXpi {

    private const val CRX_MAGIC = "Cr24"
    private const val CRX_VERSION_2 = 2
    private const val CRX_VERSION_3 = 3

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        prettyPrint = true
    }

    // ───────────────────────── 对外入口 ─────────────────────────

    /**
     * 把一个 `.crx` / `.zip` 转成可安装的 `.xpi`。
     *
     * @param input  CRX 文件
     * @param output 目标 XPI 文件
     * @return 转换报告，包含兼容分级和警告
     */
    fun convert(input: File, output: File): ConversionReport {
        val bytes = input.readBytes()
        val (payload, containerInfo) = stripContainer(bytes)
        return convertZipBytes(payload, output, containerInfo)
    }

    /** 流式版本，给"从下载直接转"用 */
    fun convert(input: InputStream, output: File, hintName: String = "extension"): ConversionReport {
        val payload = input.readBytes()
        return convertZipBytes(payload, output, ContainerInfo("zip", hintName, null))
    }

    // ───────────────────────── 容器剥离 ─────────────────────────

    /**
     * 剥掉 CRX 外壳，返回内层 ZIP 字节。
     * 如果不是 CRX（比如已经是 ZIP），原样返回。
     */
    private fun stripContainer(bytes: ByteArray): Pair<ByteArray, ContainerInfo> {
        if (bytes.size < 16) {
            throw CrxParseException("文件太小，不是有效的 CRX/ZIP")
        }

        val magic = String(bytes, 0, 4, Charsets.US_ASCII)
        if (magic != CRX_MAGIC) {
            // 不是 CRX，按普通 ZIP 处理
            return bytes to ContainerInfo("zip", "extension", null)
        }

        val version = ByteBuffer.wrap(bytes, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
        return when (version) {
            CRX_VERSION_2 -> stripCrx2(bytes)
            CRX_VERSION_3 -> stripCrx3(bytes)
            else -> throw CrxParseException("不支持的 CRX 版本：$version")
        }
    }

    /** CRX2：magic(4) + version(4) + pubKeyLen(4) + sigLen(4) + pubKey + sig + zip */
    private fun stripCrx2(bytes: ByteArray): Pair<ByteArray, ContainerInfo> {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        buf.position(8)
        val pubKeyLen = buf.int
        val sigLen = buf.int
        if (pubKeyLen < 0 || sigLen < 0 || 16 + pubKeyLen + sigLen > bytes.size) {
            throw CrxParseException("CRX2 头部长度非法：pubKeyLen=$pubKeyLen sigLen=$sigLen")
        }
        val pubKey = bytes.copyOfRange(16, 16 + pubKeyLen)
        val zipStart = 16 + pubKeyLen + sigLen
        val payload = bytes.copyOfRange(zipStart, bytes.size)
        return payload to ContainerInfo("crx2", "extension", pubKey.toPem())
    }

    /**
     * CRX3：magic(4) + version(4) + headerSize(4) + CrxFileHeaderBuf(protobuf) + zip。
     * 这里只取 headerSize 跳过 protobuf，不解析签名细节——我们不需要验签，
     * 只需要拿到公钥算扩展 ID。
     */
    private fun stripCrx3(bytes: ByteArray): Pair<ByteArray, ContainerInfo> {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        buf.position(8)
        val headerSize = buf.int
        if (headerSize < 0 || 12 + headerSize > bytes.size) {
            throw CrxParseException("CRX3 头部长度非法：$headerSize")
        }
        val header = bytes.copyOfRange(12, 12 + headerSize)
        val pubKey = Crx3Proto.extractPublicKey(header)
        val zipStart = 12 + headerSize
        val payload = bytes.copyOfRange(zipStart, bytes.size)
        return payload to ContainerInfo("crx3", "extension", pubKey?.toPem())
    }

    // ───────────────────────── ZIP 转换 ─────────────────────────

    private fun convertZipBytes(
        zipBytes: ByteArray,
        output: File,
        info: ContainerInfo,
    ): ConversionReport {
        val entries = linkedMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zin ->
            var entry = zin.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    entries[entry.name] = zin.readBytes()
                }
                zin.closeEntry()
                entry = zin.nextEntry
            }
        }

        val manifestBytes = entries["manifest.json"]
            ?: throw CrxParseException("包里没有 manifest.json，不是有效的 Chrome 扩展")

        val manifest = json.parseToJsonElement(String(manifestBytes, Charsets.UTF_8)).jsonObject
        val (newManifest, warnings) = ManifestMapper.map(manifest, info)

        // 需要转的 JS：chrome.* → browser.*
        val scriptWarnings = mutableListOf<String>()
        val out = linkedMapOf<String, ByteArray>()
        for ((name, data) in entries) {
            out[name] = if (name.endsWith(".js") || name.endsWith(".mjs") || name.endsWith(".html")) {
                val (newData, ws) = JsApiMapper.rewrite(name, data)
                scriptWarnings += ws
                newData
            } else data
        }
        out["manifest.json"] = json.encodeToString(JsonObject.serializer(), newManifest)
            .toByteArray(Charsets.UTF_8)

        output.parentFile?.mkdirs()
        ZipOutputStream(output.outputStream().buffered()).use { zos ->
            for ((name, data) in out) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(data)
                zos.closeEntry()
            }
        }

        val allWarnings = warnings + scriptWarnings
        val grade = GradeCalculator.calc(newManifest, allWarnings)
        return ConversionReport(
            outputPath = output.absolutePath,
            containerType = info.containerType,
            grade = grade,
            warnings = allWarnings,
            extensionId = ExtensionId.of(info.publicKeyPem, newManifest),
            entryCount = out.size,
        )
    }

    // ───────────────────────── 工具 ─────────────────────────

    private fun ByteArray.toPem(): String {
        val b64 = java.util.Base64.getEncoder().encodeToString(this)
        return buildString {
            appendLine("-----BEGIN PUBLIC KEY-----")
            b64.chunked(64).forEach { appendLine(it) }
            append("-----END PUBLIC KEY-----")
        }
    }
}

// ───────────────────────── 容器信息 ─────────────────────────

internal data class ContainerInfo(
    val containerType: String,
    val name: String,
    /** CRX 的公钥，转成 Firefox 扩展 ID 用 */
    val publicKeyPem: String?,
)

// ───────────────────────── 报告 ─────────────────────────

enum class ConversionGrade { A, B, C }

@Serializable
data class ConversionReport(
    val outputPath: String,
    val containerType: String,
    val grade: ConversionGrade,
    val warnings: List<String> = emptyList(),
    val extensionId: String,
    val entryCount: Int,
)

class CrxParseException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * 兼容分级规则：
 *  - 有 Service Worker / Native Messaging / `chrome.debugger` → C
 *  - 有 chrome.* 替换痕迹或未识别 API → B
 *  - 否则 A
 */
object GradeCalculator {
    fun calc(manifest: JsonObject, warnings: List<String>): ConversionGrade {
        val bg = manifest["background"]?.jsonObject
        val hasServiceWorker = bg?.get("service_worker") != null
        val perms = manifest.readStringList("permissions") + manifest.readStringList("host_permissions")
        val hasNativeMessaging = perms.any { it.contains("nativeMessaging") }
        val hasDebugger = perms.any { it.contains("debugger") }
        return when {
            hasServiceWorker || hasNativeMessaging || hasDebugger -> ConversionGrade.C
            warnings.isNotEmpty() -> ConversionGrade.B
            else -> ConversionGrade.A
        }
    }
}

/** 扩展 ID：Firefox 要求 `id` 形如 `xxx@yyy` 或 `{uuid}`。
 *  这里用公钥 SHA-256 派生一个确定性 ID，保证同一 CRX 多次转换得到同一 ID。 */
object ExtensionId {
    fun of(publicKeyPem: String?, manifest: JsonObject): String {
        val gecko = (manifest["browser_specific_settings"] as? JsonObject)
            ?.get("gecko") as? JsonObject
        val declared = (gecko?.get("id") as? JsonPrimitive)
            ?.takeIf { it.isString }
            ?.content
        if (!declared.isNullOrBlank()) return declared

        val seed = publicKeyPem ?: (manifest["name"] as? JsonPrimitive)?.content ?: "lumen"
        val sha = MessageDigest.getInstance("SHA-256").digest(seed.toByteArray(Charsets.UTF_8))
        val hex = sha.take(16).joinToString("") { "%02x".format(it) }
        return "$hex@crx2xpi.lumen"
    }
}
