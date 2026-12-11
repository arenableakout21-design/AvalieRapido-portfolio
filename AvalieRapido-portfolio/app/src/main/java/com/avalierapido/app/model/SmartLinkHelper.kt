package com.avalierapido.app.model

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Monta e interpreta links amigáveis para quem não domina URLs
 * (WhatsApp a partir do DDD+número, Instagram a partir do @usuario).
 */
object SmartLinkHelper {

    fun buildWhatsAppUrl(phoneRaw: String, message: String = ""): String {
        val digits = phoneRaw.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        val withCountry = when {
            digits.length in 10..11 -> "55$digits"
            else -> digits
        }
        val cleanMsg = message.trim()
        return if (cleanMsg.isEmpty()) {
            "https://wa.me/$withCountry"
        } else {
            val encoded = URLEncoder.encode(cleanMsg, "UTF-8").replace("+", "%20")
            "https://wa.me/$withCountry?text=$encoded"
        }
    }

    /**
     * Extrai (telefone sem 55 quando BR, mensagem) de um link wa.me existente.
     */
    fun parseWhatsAppUrl(url: String): Pair<String, String>? {
        val trimmed = url.trim()
        val match = Regex(
            """^https?://(?:www\.)?wa\.me/(\d+)(?:\?(.*))?$""",
            RegexOption.IGNORE_CASE
        ).find(trimmed) ?: return null

        val rawDigits = match.groupValues[1]
        val displayDigits = if (rawDigits.startsWith("55") && rawDigits.length in 12..13) {
            rawDigits.removePrefix("55")
        } else {
            rawDigits
        }

        val query = match.groupValues.getOrNull(2).orEmpty()
        val msg = query.split("&")
            .firstOrNull { it.startsWith("text=", ignoreCase = true) }
            ?.substringAfter("=")
            ?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrDefault(it) }
            .orEmpty()

        return displayDigits to msg
    }

    fun buildInstagramUrl(handleRaw: String): String {
        val trimmed = handleRaw.trim()
        if (trimmed.isEmpty()) return ""
        val cleaned = trimmed
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .removePrefix("instagram.com/")
            .removePrefix("@")
            .substringBefore("?")
            .substringBefore("/")
            .trim()
        return if (cleaned.isEmpty()) "" else "https://instagram.com/$cleaned"
    }

    fun parseInstagramHandle(url: String): String? {
        val trimmed = url.trim()
        val match = Regex(
            """^https?://(?:www\.)?instagram\.com/([^/?#]+)""",
            RegexOption.IGNORE_CASE
        ).find(trimmed) ?: return null
        return match.groupValues[1]
    }
}
