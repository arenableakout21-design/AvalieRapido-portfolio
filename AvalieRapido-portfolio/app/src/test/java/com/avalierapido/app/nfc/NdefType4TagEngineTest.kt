package com.avalierapido.app.nfc

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NdefType4TagEngineTest {

    private val sampleReviewUrl = "https://g.page/r/EXEMPLO123/review"

    private fun hex(vararg values: Int): ByteArray =
        values.map { it.toByte() }.toByteArray()

    @Test
    fun `uri ndef message uses 0x04 prefix for https review url`() {
        val message = NdefMessageBuilder.buildUriNdefMessage(sampleReviewUrl)

        assertEquals(0xD1.toByte(), message[0])
        assertEquals(0x01.toByte(), message[1])
        assertEquals(0x55.toByte(), message[3]) // 'U'
        assertEquals(0x04.toByte(), message[4]) // https://

        val remainder = String(message.copyOfRange(5, message.size), Charsets.UTF_8)
        assertEquals("g.page/r/EXEMPLO123/review", remainder)
        assertEquals(1 + remainder.toByteArray(Charsets.UTF_8).size, message[2].toInt() and 0xFF)
    }

    @Test
    fun `full nfc forum type 4 tag flow serves cc and ndef cleanly`() {
        var currentUrl = sampleReviewUrl
        val completedReads = mutableListOf<String>()
        val engine = NdefType4TagEngine(
            urlProvider = { currentUrl },
            onNdefReadCompleted = { completedReads.add(it) }
        )

        // 1. SELECT AID D2760000850101
        val selectAidResp = engine.processCommandApdu(
            hex(0x00, 0xA4, 0x04, 0x00, 0x07, 0xD2, 0x76, 0x00, 0x00, 0x85, 0x01, 0x01, 0x00)
        )
        assertArrayEquals(NdefType4TagEngine.SW_OK, selectAidResp)

        // 2. SELECT CC (E103) + READ BINARY CC
        assertArrayEquals(
            NdefType4TagEngine.SW_OK,
            engine.processCommandApdu(hex(0x00, 0xA4, 0x00, 0x0C, 0x02, 0xE1, 0x03))
        )
        assertArrayEquals(
            NdefType4TagEngine.CAPABILITY_CONTAINER_FILE + NdefType4TagEngine.SW_OK,
            engine.processCommandApdu(hex(0x00, 0xB0, 0x00, 0x00, 0x0F))
        )

        // 3. SELECT NDEF (E104) + READ BINARY NLEN + BODY
        assertArrayEquals(
            NdefType4TagEngine.SW_OK,
            engine.processCommandApdu(hex(0x00, 0xA4, 0x00, 0x0C, 0x02, 0xE1, 0x04))
        )
        val readNlenResp = engine.processCommandApdu(hex(0x00, 0xB0, 0x00, 0x00, 0x02))
        assertTrue(completedReads.isEmpty())
        val nlen = ((readNlenResp[0].toInt() and 0xFF) shl 8) or (readNlenResp[1].toInt() and 0xFF)

        val readBodyResp = engine.processCommandApdu(hex(0x00, 0xB0, 0x00, 0x02, nlen))
        assertArrayEquals(
            NdefMessageBuilder.buildUriNdefMessage(sampleReviewUrl),
            readBodyResp.copyOfRange(0, nlen)
        )
        assertEquals(listOf(sampleReviewUrl), completedReads)

        // 4. Troca link em tempo real
        currentUrl = "https://instagram.com/minhaempresa"
        assertArrayEquals(
            NdefType4TagEngine.SW_OK,
            engine.processCommandApdu(hex(0x00, 0xA4, 0x00, 0x0C, 0x02, 0xE1, 0x04))
        )
        val fullReadResp = engine.processCommandApdu(hex(0x00, 0xB0, 0x00, 0x00, 0x00))
        assertArrayEquals(NdefMessageBuilder.buildNdefFile(currentUrl) + NdefType4TagEngine.SW_OK, fullReadResp)
        assertEquals(2, completedReads.size)
    }

    @Test
    fun `empty active url returns file not found instead of leaking third-party url`() {
        val engine = NdefType4TagEngine(urlProvider = { "" })
        engine.processCommandApdu(
            hex(0x00, 0xA4, 0x04, 0x00, 0x07, 0xD2, 0x76, 0x00, 0x00, 0x85, 0x01, 0x01)
        )
        assertArrayEquals(
            NdefType4TagEngine.SW_FILE_NOT_FOUND,
            engine.processCommandApdu(hex(0x00, 0xA4, 0x00, 0x0C, 0x02, 0xE1, 0x04))
        )
    }

    @Test
    fun `unknown aid and out of bounds read return proper iso status words`() {
        val engine = NdefType4TagEngine(urlProvider = { sampleReviewUrl })

        assertArrayEquals(
            NdefType4TagEngine.SW_CONDITIONS_NOT_SATISFIED,
            engine.processCommandApdu(hex(0x00, 0xB0, 0x00, 0x00, 0x02))
        )
        assertArrayEquals(
            NdefType4TagEngine.SW_FILE_NOT_FOUND,
            engine.processCommandApdu(hex(0x00, 0xA4, 0x04, 0x00, 0x05, 0xA0, 0x00, 0x00, 0x00, 0x01))
        )

        engine.processCommandApdu(
            hex(0x00, 0xA4, 0x04, 0x00, 0x07, 0xD2, 0x76, 0x00, 0x00, 0x85, 0x01, 0x01)
        )
        engine.processCommandApdu(hex(0x00, 0xA4, 0x00, 0x0C, 0x02, 0xE1, 0x03))
        assertArrayEquals(
            NdefType4TagEngine.SW_WRONG_P1_P2,
            engine.processCommandApdu(hex(0x00, 0xB0, 0x00, 0xFF, 0x02))
        )
    }

    @Test
    fun `disabled emission gate rejects select aid and never triggers callback`() {
        var emissionEnabled = false
        val completedReads = mutableListOf<String>()
        val engine = NdefType4TagEngine(
            urlProvider = { sampleReviewUrl },
            onNdefReadCompleted = { completedReads.add(it) },
            isEmissionEnabled = { emissionEnabled }
        )

        // Quando bloqueado (menu, verso QR ou app minimizado), até o SELECT AID é recusado
        assertArrayEquals(
            NdefType4TagEngine.SW_FILE_NOT_FOUND,
            engine.processCommandApdu(
                hex(0x00, 0xA4, 0x04, 0x00, 0x07, 0xD2, 0x76, 0x00, 0x00, 0x85, 0x01, 0x01, 0x00)
            )
        )
        assertTrue(completedReads.isEmpty())

        // Quando o cartão é maximizado de frente, o fluxo volta a funcionar imediatamente
        emissionEnabled = true
        assertArrayEquals(
            NdefType4TagEngine.SW_OK,
            engine.processCommandApdu(
                hex(0x00, 0xA4, 0x04, 0x00, 0x07, 0xD2, 0x76, 0x00, 0x00, 0x85, 0x01, 0x01, 0x00)
            )
        )
        assertArrayEquals(
            NdefType4TagEngine.SW_OK,
            engine.processCommandApdu(hex(0x00, 0xA4, 0x00, 0x0C, 0x02, 0xE1, 0x04))
        )

        // Se o usuário virar pro verso QR no meio da sessão, a leitura seguinte é bloqueada na hora
        emissionEnabled = false
        assertArrayEquals(
            NdefType4TagEngine.SW_FILE_NOT_FOUND,
            engine.processCommandApdu(hex(0x00, 0xB0, 0x00, 0x00, 0x00))
        )
        assertTrue(completedReads.isEmpty())
    }
}
