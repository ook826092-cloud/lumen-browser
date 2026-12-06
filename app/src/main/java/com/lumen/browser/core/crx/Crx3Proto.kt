package com.lumen.browser.core.crx

/**
 * 极简 CRX3 protobuf 解析——只提取 `sha256_with_rsa` 里的公钥，
 * 不验签、不解析完整 schema。
 *
 * CRX3 头部结构（见 Chromium `crx3.proto`）：
 * ```
 * message CrxFileHeader {
 *   repeated AsymmetricKeyProof sha256_with_rsa = 2;
 *   repeated AsymmetricKeyProof sha256_with_ecdsa = 3;
 *   optional bytes verified_contents = 4;
 * }
 * message AsymmetricKeyProof {
 *   bytes public_key = 1;   // DER 编码的 SubjectPublicKeyInfo
 *   bytes signature  = 2;
 * }
 * ```
 * 我们只要 field 2 (sha256_with_rsa) 里第一个 proof 的 field 1 (public_key)。
 */
internal object Crx3Proto {

    /**
     * 从 CRX3 头部字节里抽公钥（DER）。
     * 解析失败返回 null——不影响转换，只是扩展 ID 退化成用 manifest name 派生。
     */
    fun extractPublicKey(header: ByteArray): ByteArray? {
        return try {
            val fields = parseMessage(header)
            // field 2 = sha256_with_rsa（repeated AsymmetricKeyProof）
            val proofs = fields.filter { it.first == 2 }
            for (proof in proofs) {
                val inner = parseMessage(proof.second)
                // field 1 = public_key
                inner.firstOrNull { it.first == 1 }?.let { return it.second }
            }
            null
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * 解析 protobuf 顶层 message，返回 (field_number, value_bytes) 列表。
     * 只支持 wire type 0 (varint) / 2 (length-delimited)，其他跳过。
     */
    private fun parseMessage(data: ByteArray): List<Pair<Int, ByteArray>> {
        val result = mutableListOf<Pair<Int, ByteArray>>()
        var pos = 0
        while (pos < data.size) {
            val (key, newPos) = readVarint(data, pos)
            pos = newPos
            val fieldNumber = (key shr 3).toInt()
            val wireType = (key and 0x7L).toInt()
            when (wireType) {
                0 -> {
                    val (_, p2) = readVarint(data, pos)
                    pos = p2
                }
                2 -> {
                    val (len, p2) = readVarint(data, pos)
                    pos = p2
                    val start = pos
                    val end = start + len.toInt()
                    if (end > data.size) break
                    result += fieldNumber to data.copyOfRange(start, end)
                    pos = end
                }
                5 -> pos += 4  // fixed32
                1 -> pos += 8  // fixed64
                else -> break
            }
        }
        return result
    }

    private fun readVarint(data: ByteArray, start: Int): Pair<Long, Int> {
        var result = 0L
        var shift = 0
        var pos = start
        while (pos < data.size) {
            val b = data[pos].toLong() and 0xFF
            result = result or ((b and 0x7F) shl shift)
            pos++
            if ((b and 0x80) == 0L) break
            shift += 7
            if (shift > 63) break
        }
        return result to pos
    }
}
