package com.avalierapido.app.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SmartLinkHelperTest {

    @Test
    fun `whatsapp builder adds Brazil DDI 55 and encodes optional message`() {
        assertEquals(
            "https://wa.me/5500900000000",
            SmartLinkHelper.buildWhatsAppUrl("(00) 90000-0000")
        )
        assertEquals(
            "https://wa.me/5500900000000?text=Ol%C3%A1%20vim%20pelo%20cart%C3%A3o",
            SmartLinkHelper.buildWhatsAppUrl("00 90000-0000", "Olá vim pelo cartão")
        )
    }

    @Test
    fun `whatsapp parser recovers local digits and message`() {
        val parsed = SmartLinkHelper.parseWhatsAppUrl(
            "https://wa.me/5500900000000?text=Oi%20tudo%20bem"
        )
        assertEquals("00900000000" to "Oi tudo bem", parsed)
    }

    @Test
    fun `instagram builder handles at-sign and pasted urls cleanly`() {
        assertEquals(
            "https://instagram.com/avalie_demo_example",
            SmartLinkHelper.buildInstagramUrl("@avalie_demo_example")
        )
        assertEquals(
            "https://instagram.com/avalie_demo_example",
            SmartLinkHelper.buildInstagramUrl("https://www.instagram.com/avalie_demo_example/?hl=pt-br")
        )
        assertEquals(
            "avalie_demo_example",
            SmartLinkHelper.parseInstagramHandle("https://instagram.com/avalie_demo_example")
        )
    }
}
