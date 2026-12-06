package com.lumen.browser.core.store

import android.content.Context
import com.lumen.browser.core.diag.LogBus
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

@Serializable
data class BackupMeta(
    val app: String = "Lumen",
    val versionName: String,
    val createdAt: Long,
    val includeSettings: Boolean,
    val includeLogs: Boolean,
)

data class RestoreReport(
    val ok: Boolean,
    val restored: List<String> = emptyList(),
    val needsRestart: Boolean = false,
    val error: String? = null,
)

/**
 * 备份与恢复。
 *
 * 把书签、历史、自定义搜索引擎、设置（SharedPreferences 原文件）、可选运行日志
 * 打成一个 zip；再用密码加密时，zip 整体走 AES-256-GCM（PBKDF2 派生密钥），
 * 外面套一层 [MAGIC] 头，没密码连里面是 zip 都看不出来。
 *
 * 全程在内存里做，几十 KB 到几 MB 的包不会卡。
 */
object BackupManager {

    /** 明文包开头；加密包的标记是 MAGIC + 0x01。 */
    private const val MAGIC = "LUMENBAK"

    private const val PBKDF2_ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val GCM_TAG_BITS = 128

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    /** 备份里收哪些文件（相对 filesDir）。 */
    private val DATA_FILES = listOf(
        "bookmarks.json",
        "history.json",
        "search_engines.json",
    )

    fun buildBackup(
        context: Context,
        versionName: String,
        password: String?,
        includeSettings: Boolean,
        includeLogs: Boolean,
    ): ByteArray {
        LogBus.i("Backup", "开始备份：加密=${password != null} 设置=$includeSettings 日志=$includeLogs")
        val zipBytes = buildZip(context, versionName, includeSettings, includeLogs)
        val output = if (password.isNullOrEmpty()) {
            zipBytes
        } else {
            encrypt(zipBytes, password)
        }
        LogBus.i("Backup", "备份完成：${output.size} 字节")
        return output
    }

    fun restoreBackup(context: Context, data: ByteArray, password: String?): RestoreReport {
        return try {
            val zipBytes = if (isEncrypted(data)) {
                if (password.isNullOrEmpty()) {
                    return RestoreReport(ok = false, error = "这是加密备份，需要输入密码")
                }
                decrypt(data, password)
            } else {
                data
            }
            unzipInto(context, zipBytes)
        } catch (t: Throwable) {
            LogBus.e("Backup", "恢复失败", t)
            RestoreReport(ok = false, error = t.message ?: "文件损坏或密码不对")
        }
    }

    fun isEncrypted(data: ByteArray): Boolean {
        if (data.size < MAGIC.length + 1) return false
        val head = String(data, 0, MAGIC.length, Charsets.US_ASCII)
        return head == MAGIC && data[MAGIC.length].toInt() == 1
    }

    // ───────────── zip ─────────────

    private fun buildZip(
        context: Context,
        versionName: String,
        includeSettings: Boolean,
        includeLogs: Boolean,
    ): ByteArray {
        val buffer = ByteArrayOutputStream()
        ZipOutputStream(buffer).use { zip ->
            fun put(name: String, bytes: ByteArray) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }

            DATA_FILES.forEach { name ->
                val file = java.io.File(context.filesDir, name)
                if (file.exists() && file.isFile) put(name, file.readBytes())
            }

            if (includeSettings) {
                val prefs = java.io.File(context.applicationInfo.dataDir, "shared_prefs/lumen_settings.xml")
                if (prefs.exists()) put("settings/lumen_settings.xml", prefs.readBytes())
            }

            if (includeLogs) {
                val logs = LogBus.dump()
                if (logs.isNotEmpty()) put("logs/runtime.log", logs.toByteArray())
            }

            val meta = BackupMeta(
                versionName = versionName,
                createdAt = System.currentTimeMillis(),
                includeSettings = includeSettings,
                includeLogs = includeLogs,
            )
            put("meta.json", json.encodeToString(meta).toByteArray())
        }
        return buffer.toByteArray()
    }

    private fun unzipInto(context: Context, zipBytes: ByteArray): RestoreReport {
        val restored = mutableListOf<String>()
        var needsRestart = false

        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                // 防路径穿越：只认白名单文件，别的条目一律丢掉
                val target: java.io.File? = when {
                    name in DATA_FILES -> java.io.File(context.filesDir, name)
                    name == "settings/lumen_settings.xml" ->
                        java.io.File(context.applicationInfo.dataDir, "shared_prefs/lumen_settings.xml")
                    else -> null
                }
                if (target != null) {
                    target.parentFile?.mkdirs()
                    val bytes = zip.readBytes()
                    target.writeBytes(bytes)
                    restored += name
                    if (name.startsWith("settings/")) needsRestart = true
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        if (restored.isEmpty()) {
            return RestoreReport(ok = false, error = "包里没有可识别的数据")
        }
        LogBus.i("Backup", "恢复完成：${restored.joinToString()}")
        return RestoreReport(ok = true, restored = restored, needsRestart = needsRestart)
    }

    // ───────────── AES-GCM ─────────────

    private fun encrypt(plain: ByteArray, password: String): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(16).also(random::nextBytes)
        val iv = ByteArray(12).also(random::nextBytes)
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherText = cipher.doFinal(plain)

        val out = ByteArrayOutputStream()
        out.write(MAGIC.toByteArray(Charsets.US_ASCII))
        out.write(1) // 版本 / 加密标记
        out.write(salt.size)
        out.write(salt)
        out.write(iv.size)
        out.write(iv)
        out.write(cipherText)
        return out.toByteArray()
    }

    private fun decrypt(data: ByteArray, password: String): ByteArray {
        var pos = MAGIC.length
        require(data.size > pos + 1) { "文件不完整" }
        pos++ // 版本位
        val saltLen = data[pos++].toInt() and 0xFF
        require(data.size > pos + saltLen) { "文件不完整" }
        val salt = data.copyOfRange(pos, pos + saltLen)
        pos += saltLen
        val ivLen = data[pos++].toInt() and 0xFF
        require(data.size > pos + ivLen) { "文件不完整" }
        val iv = data.copyOfRange(pos, pos + ivLen)
        pos += ivLen
        val cipherText = data.copyOfRange(pos, data.size)

        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(cipherText)
    }

    private fun deriveKey(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }
}
