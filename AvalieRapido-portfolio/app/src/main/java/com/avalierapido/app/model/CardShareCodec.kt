package com.avalierapido.app.model

import org.json.JSONObject
import java.util.Base64
import java.util.UUID

/**
 * Codifica e decodifica cartões em um código compacto ("CARD1:...")
 * para donos de empresa enviarem o cartão oficial pra equipe via WhatsApp.
 */
object CardShareCodec {

    private const val PREFIX = "CARD1:"
    private val CODE_REGEX = Regex("""CARD1:[A-Za-z0-9_-]+""")

    fun encode(card: SmartCard): String {
        val json = JSONObject().apply {
            put("t", card.title)
            put("s", card.subtitle)
            put("u", card.url)
            put("b", card.badgeLabel)
            put("th", card.theme.id)
            put("ic", card.icon.id)
            put("tx", card.texture.id)
            put("st", card.showStars)
            put("sc", card.ratingScore)
            put("ch", card.showChip)
        }.toString()

        val encoded = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(json.toByteArray(Charsets.UTF_8))
        return "$PREFIX$encoded"
    }

    /**
     * Aceita tanto o código puro quanto uma mensagem inteira copiada do WhatsApp
     * contendo "CARD1:..." no meio do texto.
     */
    fun decode(rawInput: String): SmartCard? {
        val match = CODE_REGEX.find(rawInput.trim()) ?: return null
        val payload = match.value.removePrefix(PREFIX)
        return runCatching {
            val bytes = Base64.getUrlDecoder().decode(payload)
            val json = JSONObject(String(bytes, Charsets.UTF_8))
            val url = json.optString("u", "").trim()
            val title = json.optString("t", "").trim()
            if (url.isEmpty()) return null

            SmartCard(
                id = UUID.randomUUID().toString(),
                title = title.ifEmpty { "Cartão Importado" },
                subtitle = json.optString("s", ""),
                url = url,
                badgeLabel = json.optString("b", "CARTÃO DIGITAL"),
                theme = CardTheme.fromId(json.optString("th")),
                icon = CardIcon.fromId(json.optString("ic")),
                texture = CardTexture.fromId(json.optString("tx")),
                showStars = json.optBoolean("st", false),
                ratingScore = json.optString("sc", ""),
                showChip = json.optBoolean("ch", false),
                logoPath = null,
                nfcTapCount = 0
            )
        }.getOrNull()
    }

    fun buildTeamShareMessage(card: SmartCard): String {
        val code = encode(card)
        return buildString {
            appendLine("Cartão oficial: ${card.title}")
            appendLine("Copie esta mensagem inteira, abra o AvalieAí → \"+ Novo card\" → \"Importar cartão da equipe\" e toque em Colar:")
            appendLine()
            append(code)
        }
    }
}
