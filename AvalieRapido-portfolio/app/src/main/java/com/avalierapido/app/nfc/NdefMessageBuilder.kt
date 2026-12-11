package com.avalierapido.app.nfc

/**
 * Codifica URLs no formato NFC Forum Type 4 Tag NDEF File:
 * [2 bytes NLEN big-endian] + [NDEF URI Record].
 *
 * Suporta prefixos URI oficiais do NFC Forum RTD (incluindo 0x04 para "https://").
 */
object NdefMessageBuilder {

    private val URI_PREFIXES: List<Pair<Byte, String>> = listOf(
        0x01.toByte() to "http://www.",
        0x02.toByte() to "https://www.",
        0x03.toByte() to "http://",
        0x04.toByte() to "https://",
        0x05.toByte() to "tel:",
        0x06.toByte() to "mailto:"
    )

    fun normalizeUrl(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        val lower = trimmed.lowercase()
        val hasScheme = lower.startsWith("http://") ||
            lower.startsWith("https://") ||
            lower.startsWith("tel:") ||
            lower.startsWith("mailto:") ||
            trimmed.contains("://")
        return if (hasScheme) trimmed else "https://$trimmed"
    }

    fun buildUriNdefMessage(rawUrl: String): ByteArray {
        val normalized = normalizeUrl(rawUrl)
        if (normalized.isEmpty()) return ByteArray(0)

        var prefixCode: Byte = 0x00
        var remainder = normalized
        for ((code, prefix) in URI_PREFIXES) {
            if (normalized.startsWith(prefix, ignoreCase = true)) {
                prefixCode = code
                remainder = normalized.substring(prefix.length)
                break
            }
        }

        val uriBytes = remainder.toByteArray(Charsets.UTF_8)
        val payload = ByteArray(1 + uriBytes.size)
        payload[0] = prefixCode
        System.arraycopy(uriBytes, 0, payload, 1, uriBytes.size)

        val typeBytes = byteArrayOf(0x55) // 'U' (URI Well-Known Type)

        return if (payload.size <= 255) {
            // Short Record: MB=1, ME=1, CF=0, SR=1, IL=0, TNF=0x01 -> 0xD1
            ByteArray(3 + typeBytes.size + payload.size).apply {
                this[0] = 0xD1.toByte()
                this[1] = typeBytes.size.toByte()
                this[2] = payload.size.toByte()
                System.arraycopy(typeBytes, 0, this, 3, typeBytes.size)
                System.arraycopy(payload, 0, this, 3 + typeBytes.size, payload.size)
            }
        } else {
            // Normal Record: MB=1, ME=1, CF=0, SR=0, IL=0, TNF=0x01 -> 0xC1
            val len = payload.size
            ByteArray(6 + typeBytes.size + payload.size).apply {
                this[0] = 0xC1.toByte()
                this[1] = typeBytes.size.toByte()
                this[2] = ((len ushr 24) and 0xFF).toByte()
                this[3] = ((len ushr 16) and 0xFF).toByte()
                this[4] = ((len ushr 8) and 0xFF).toByte()
                this[5] = (len and 0xFF).toByte()
                System.arraycopy(typeBytes, 0, this, 6, typeBytes.size)
                System.arraycopy(payload, 0, this, 6 + typeBytes.size, payload.size)
            }
        }
    }

    /**
     * Constrói o arquivo NDEF completo da Tag Tipo 4:
     * 2 bytes de comprimento (NLEN) em big-endian + mensagem NDEF.
     */
    fun buildNdefFile(rawUrl: String): ByteArray {
        val message = buildUriNdefMessage(rawUrl)
        val nlen = message.size
        return ByteArray(2 + nlen).apply {
            this[0] = ((nlen ushr 8) and 0xFF).toByte()
            this[1] = (nlen and 0xFF).toByte()
            if (nlen > 0) {
                System.arraycopy(message, 0, this, 2, nlen)
            }
        }
    }
}
