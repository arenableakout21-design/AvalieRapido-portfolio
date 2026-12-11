package com.avalierapido.app.data

import com.avalierapido.app.model.LogoStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max

class LogoProcessorTest {

    private fun argb(a: Int, r: Int, g: Int, b: Int): Int =
        ((a and 0xFF) shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

    @Test
    fun removesWhiteBgAndDecontaminatesRedAntiAliasingHalo() {
        val w = 60
        val h = 40
        val white = argb(255, 255, 255, 255)
        val red = argb(255, 204, 14, 20)
        // Borda anti-aliased 40% vermelha + 60% branca (rosa claro que antes causava halo)
        val pinkEdge = argb(255, 235, 159, 161)
        val pixels = IntArray(w * h) { white }

        // Bloco vermelho com 1px de borda rosa anti-aliased
        for (y in 12..28) {
            for (x in 15..45) {
                pixels[y * w + x] = red
            }
        }
        for (x in 15..45) {
            pixels[11 * w + x] = pinkEdge
            pixels[29 * w + x] = pinkEdge
        }

        val res = LogoImageEnhancer.enhance(pixels, w, h, LogoStyle.FREE_TRANSPARENT, isLightSurface = false)
        assertTrue("Deveria detectar e remover fundo branco", res.quality.removedLightBackground)
        assertTrue("Logo pequena deveria acionar Auto-HD", res.quality.wasAutoEnhanced)
        assertTrue("Saída HD deveria ter lado maior >= 800px", max(res.width, res.height) >= 800)

        // Canto deve ser 100% transparente
        val cornerAlpha = (res.pixels[0] ushr 24) and 0xFF
        assertEquals(0, cornerAlpha)

        // Nenhum pixel visível deve ter casca branca/rosa clara opaca (G e B altos perto do vermelho)
        var haloPixels = 0
        for (p in res.pixels) {
            val a = (p ushr 24) and 0xFF
            val g = (p ushr 8) and 0xFF
            val b = p and 0xFF
            if (a > 180 && g > 100 && b > 100) haloPixels++
        }
        assertEquals("Não deve restar halo rosa/branco em bordas vermelhas", 0, haloPixels)
    }

    @Test
    fun preservesSolidGrayInteriorWithoutMakingItTransparent() {
        val w = 80
        val h = 40
        val white = argb(255, 255, 255, 255)
        val gray = argb(255, 115, 115, 115)
        val pixels = IntArray(w * h) { white }

        for (y in 10..30) {
            for (x in 15..65) {
                pixels[y * w + x] = gray
            }
        }

        val res = LogoImageEnhancer.enhance(pixels, w, h, LogoStyle.FREE_TRANSPARENT, isLightSurface = false)
        val center = res.pixels[(res.height / 2) * res.width + (res.width / 2)]
        val a = (center ushr 24) and 0xFF
        val r = (center ushr 16) and 0xFF

        assertTrue("Interior cinza deve continuar totalmente opaco", a >= 250)
        assertTrue("Interior cinza deve preservar luminância cinza (r=$r)", r in 95..135)
    }

    @Test
    fun monoPlatinumAdaptsToDarkAndLightCardSurfaces() {
        val w = 60
        val h = 40
        val white = argb(255, 255, 255, 255)
        val darkInk = argb(255, 30, 30, 30)
        val pixels = IntArray(w * h) { white }
        for (y in 12..28) {
            for (x in 15..45) {
                pixels[y * w + x] = darkInk
            }
        }

        val darkCard = LogoImageEnhancer.enhance(pixels, w, h, LogoStyle.MONO_PLATINUM, isLightSurface = false)
        val centerDark = darkCard.pixels[(darkCard.height / 2) * darkCard.width + (darkCard.width / 2)]
        val rDark = (centerDark ushr 16) and 0xFF
        assertTrue("Em cartão escuro, Platina Black deve ser claro/luminoso (r=$rDark)", rDark >= 220)

        val lightCard = LogoImageEnhancer.enhance(pixels, w, h, LogoStyle.MONO_PLATINUM, isLightSurface = true)
        val centerLight = lightCard.pixels[(lightCard.height / 2) * lightCard.width + (lightCard.width / 2)]
        val rLight = (centerLight ushr 16) and 0xFF
        assertTrue("Em cartão claro, Platina Black deve ser grafite escuro (r=$rLight)", rLight <= 65)
    }

    @Test
    fun metallicGoldAndThemeStylesApplyRichGradients() {
        val w = 60
        val h = 40
        val white = argb(255, 255, 255, 255)
        val darkInk = argb(255, 20, 20, 20)
        val pixels = IntArray(w * h) { white }
        for (y in 10..30) {
            for (x in 12..48) {
                pixels[y * w + x] = darkInk
            }
        }

        val gold = LogoImageEnhancer.enhance(pixels, w, h, LogoStyle.MONO_GOLD, isLightSurface = false)
        val gCenter = gold.pixels[(gold.height / 2) * gold.width + (gold.width / 2)]
        val gr = (gCenter ushr 16) and 0xFF
        val gg = (gCenter ushr 8) and 0xFF
        val gb = gCenter and 0xFF
        assertTrue("Ouro 18k deve ter R alto e B bem menor (r=$gr,g=$gg,b=$gb)", gr >= 210 && gg >= 160 && gb < 160)

        val violetAccent = 0xFFC084FC.toInt()
        val themed = LogoImageEnhancer.enhance(
            pixels, w, h, LogoStyle.MONO_THEME, isLightSurface = false, accentArgb = violetAccent
        )
        val tCenter = themed.pixels[(themed.height / 2) * themed.width + (themed.width / 2)]
        val tr = (tCenter ushr 16) and 0xFF
        val tg = (tCenter ushr 8) and 0xFF
        val tb = tCenter and 0xFF
        assertTrue("Cor do cartão (Ultravioleta) deve ter B e R altos com G menor (r=$tr,g=$tg,b=$tb)", tb >= 210 && tr >= 170 && tg < tb)
    }

    @Test
    fun alreadyHdLogoSkipsRedundantUpscale() {
        val w = 720
        val h = 300
        val pixels = IntArray(w * h) { argb(255, 20, 120, 220) }
        val res = LogoImageEnhancer.enhance(pixels, w, h, LogoStyle.FREE_RAW, isLightSurface = false)
        assertFalse("Logo já em HD não deve fazer upscale desnecessário", res.quality.wasAutoEnhanced)
        assertEquals(w, res.width)
        assertEquals(h, res.height)
    }
}
