package com.avalierapido.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardShareCodecTest {

    @Test
    fun `encode and decode preserves card fields cleanly`() {
        val original = SmartCard(
            id = "orig-1",
            title = "Barbearia Black",
            subtitle = "Avalie nossa empresa no Google",
            url = "https://g.page/r/EXEMPLO123/review",
            badgeLabel = "AVALIAÇÃO GOOGLE",
            theme = CardTheme.CARBON_BLACK,
            icon = CardIcon.STAR,
            showStars = true,
            nfcTapCount = 42
        )

        val code = CardShareCodec.encode(original)
        assertTrue(code.startsWith("CARD1:"))

        val decoded = CardShareCodec.decode(code)
        assertNotNull(decoded)
        decoded!!
        assertEquals(original.title, decoded.title)
        assertEquals(original.subtitle, decoded.subtitle)
        assertEquals(original.url, decoded.url)
        assertEquals(original.badgeLabel, decoded.badgeLabel)
        assertEquals(original.theme, decoded.theme)
        assertEquals(original.icon, decoded.icon)
        assertEquals(original.showStars, decoded.showStars)
        assertEquals(0, decoded.nfcTapCount) // Novo aparelho começa zerado
    }

    @Test
    fun `decode extracts CARD1 code from full WhatsApp message`() {
        val card = SmartCard(
            title = "Barbearia Black",
            subtitle = "Agende pelo WhatsApp",
            url = "https://wa.me/5500900000000",
            badgeLabel = "WHATSAPP",
            theme = CardTheme.CARBON_BLACK,
            icon = CardIcon.WHATSAPP,
            showStars = false
        )

        val whatsappText = CardShareCodec.buildTeamShareMessage(card)
        val decoded = CardShareCodec.decode(whatsappText)

        assertNotNull(decoded)
        assertEquals("Barbearia Black", decoded?.title)
        assertEquals("https://wa.me/5500900000000", decoded?.url)
        assertEquals(CardTheme.CARBON_BLACK, decoded?.theme)
        assertEquals(CardIcon.WHATSAPP, decoded?.icon)
    }

    @Test
    fun `decode returns null for invalid text`() {
        assertNull(CardShareCodec.decode("mensagem comum sem codigo"))
        assertNull(CardShareCodec.decode("CARD1:!!!invalido!!!"))
    }
}
