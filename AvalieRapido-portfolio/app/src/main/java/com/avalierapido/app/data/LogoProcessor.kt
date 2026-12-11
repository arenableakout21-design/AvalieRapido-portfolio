package com.avalierapido.app.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.avalierapido.app.model.LogoStyle
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class LogoQualityInfo(
    val originalWidth: Int,
    val originalHeight: Int,
    val outputWidth: Int,
    val outputHeight: Int,
    val wasAutoEnhanced: Boolean,
    val removedLightBackground: Boolean
)

data class EnhancedLogoData(
    val pixels: IntArray,
    val width: Int,
    val height: Int,
    val quality: LogoQualityInfo
)

/**
 * Motor puro de otimização automática de logos (sem dependências Android — 100% testável em JVM):
 * 1. Detecta fundo branco/claro sólido e remove sem halo usando projeção de cor da tinta vizinha.
 * 2. Recorta margens sobrando e dilata a cor para fora da borda (edge padding) evitando sangramento.
 * 3. Se a logo for pequena/pixelada, aplica super-resolução bicúbica Catmull-Rom + alisamento de curva
 *    na silhueta (curve-smoothing gaussian + smoothstep) para curvas lisas estilo vetor SVG.
 * 4. Para estilos metálicos (Platina, Ouro 18k, Cor do Cartão, Ouro Rosé, Black Stealth), aplica
 *    acabamento de gravação a laser em gradiente metálico diagonal real sobre a silhueta super-lisa.
 */
object LogoImageEnhancer {

    private const val TARGET_HD_MAX_SIDE = 840
    private const val LOW_RES_THRESHOLD = 680

    private data class ColorStop(val pos: Float, val r: Float, val g: Float, val b: Float)

    fun enhance(
        srcPixels: IntArray,
        width: Int,
        height: Int,
        style: LogoStyle,
        isLightSurface: Boolean = false,
        accentArgb: Int = 0xFFE2E8F0.toInt()
    ): EnhancedLogoData {
        if (width <= 2 || height <= 2 || srcPixels.size < width * height) {
            return EnhancedLogoData(
                pixels = srcPixels,
                width = width,
                height = height,
                quality = LogoQualityInfo(width, height, width, height, false, false)
            )
        }

        val removeBg = style == LogoStyle.FREE_TRANSPARENT || style.isMetallicMono
        val corners = intArrayOf(
            srcPixels[0],
            srcPixels[width - 1],
            srcPixels[(height - 1) * width],
            srcPixels[height * width - 1]
        )

        var lightCornerCount = 0
        var bgRSum = 0f
        var bgGSum = 0f
        var bgBSum = 0f
        for (c in corners) {
            val a = (c ushr 24) and 0xFF
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val minCh = min(r, min(g, b))
            val maxCh = max(r, max(g, b))
            if (a > 230 && minCh > 218 && (maxCh - minCh) <= 24) {
                lightCornerCount++
                bgRSum += r
                bgGSum += g
                bgBSum += b
            }
        }
        val hasLightBg = lightCornerCount >= 3
        val bgR = if (hasLightBg) bgRSum / lightCornerCount else 255f
        val bgG = if (hasLightBg) bgGSum / lightCornerCount else 255f
        val bgB = if (hasLightBg) bgBSum / lightCornerCount else 255f

        val count = width * height
        val rArr = FloatArray(count)
        val gArr = FloatArray(count)
        val bArr = FloatArray(count)
        val aArr = FloatArray(count)

        for (i in 0 until count) {
            val c = srcPixels[i]
            aArr[i] = ((c ushr 24) and 0xFF) / 255f
            rArr[i] = ((c ushr 16) and 0xFF).toFloat()
            gArr[i] = ((c ushr 8) and 0xFF).toFloat()
            bArr[i] = (c and 0xFF).toFloat()
        }

        val removedLightBg = removeBg && hasLightBg
        if (removedLightBg) {
            decontaminateLightBackground(rArr, gArr, bArr, aArr, width, height, bgR, bgG, bgB)
        }

        // Recorte inteligente de margens vazias (ou margens brancas no modo Selo claro)
        val trimBounds = when {
            removeBg -> findAlphaBounds(aArr, width, height, threshold = 0.04f, pad = 4)
            style == LogoStyle.FREE_PILL && hasLightBg ->
                findNonBgBounds(rArr, gArr, bArr, aArr, width, height, bgR, bgG, bgB, pad = 4)
            else -> intArrayOf(0, 0, width, height)
        }

        val cropX = trimBounds[0]
        val cropY = trimBounds[1]
        val cw = trimBounds[2] - cropX
        val ch = trimBounds[3] - cropY

        val croppedCount = cw * ch
        val cr = FloatArray(croppedCount)
        val cg = FloatArray(croppedCount)
        val cb = FloatArray(croppedCount)
        val ca = FloatArray(croppedCount)
        var hasTransparency = false

        for (y in 0 until ch) {
            val srcRow = (cropY + y) * width + cropX
            val dstRow = y * cw
            for (x in 0 until cw) {
                val si = srcRow + x
                val di = dstRow + x
                cr[di] = rArr[si]
                cg[di] = gArr[si]
                cb[di] = bArr[si]
                val aVal = aArr[si]
                ca[di] = aVal
                if (aVal < 0.96f) hasTransparency = true
            }
        }

        // Dilatação de cor (edge padding) para que o bicúbico nunca misture preto/branco nas bordas
        if (hasTransparency && !style.isMetallicMono) {
            bleedForegroundRgb(cr, cg, cb, ca, cw, ch, iterations = 6)
        }

        // Auto-HD: se a imagem útil for pequena/pixelada, aplica super-resolução Catmull-Rom + alisamento vetorial
        val maxSide = max(cw, ch)
        val needsUpscale = maxSide < LOW_RES_THRESHOLD && (TARGET_HD_MAX_SIDE.toFloat() / maxSide) > 1.15f

        val outW: Int
        val outH: Int
        val fr: FloatArray
        val fg: FloatArray
        val fb: FloatArray
        val fa: FloatArray

        if (needsUpscale) {
            val scale = TARGET_HD_MAX_SIDE.toFloat() / maxSide.toFloat()
            outW = (cw * scale).roundToInt().coerceAtLeast(1)
            outH = (ch * scale).roundToInt().coerceAtLeast(1)

            fa = resampleCatmullRom(ca, cw, ch, outW, outH, 0f, 1f)

            if (hasTransparency) {
                // Otimizador de curva vetorial: micro-alisamento gaussiano elimina 100% de serrilhado/tremido
                // antes da rampa de anti-aliasing afiada (crucial para estilos metálicos brilhantes!).
                val smoothPasses = if (style.isMetallicMono && scale >= 2.0f) 2 else if (scale >= 2.5f) 1 else 0
                repeat(smoothPasses) {
                    applyGaussian5Tap(fa, outW, outH, minVal = 0f, maxVal = 1f)
                }
                val lo = if (style.isMetallicMono) 0.37f else if (scale >= 2.5f) 0.34f else 0.22f
                val hi = if (style.isMetallicMono) 0.63f else if (scale >= 2.5f) 0.66f else 0.78f
                val invSpan = 1f / (hi - lo)
                for (i in fa.indices) {
                    val t = ((fa[i] - lo) * invSpan).coerceIn(0f, 1f)
                    fa[i] = t * t * (3f - 2f * t)
                }
            }

            if (style.isMetallicMono) {
                // Em estilos metálicos a cor vem do shader metálico limpo — zero ruído de RGB original!
                fr = FloatArray(outW * outH)
                fg = FloatArray(outW * outH)
                fb = FloatArray(outW * outH)
            } else {
                fr = resampleCatmullRom(cr, cw, ch, outW, outH, 0f, 255f)
                fg = resampleCatmullRom(cg, cw, ch, outW, outH, 0f, 255f)
                fb = resampleCatmullRom(cb, cw, ch, outW, outH, 0f, 255f)
                applyGentleUnsharp(fr, outW, outH, amount = 0.85f, threshold = 4f)
                applyGentleUnsharp(fg, outW, outH, amount = 0.85f, threshold = 4f)
                applyGentleUnsharp(fb, outW, outH, amount = 0.85f, threshold = 4f)
            }
        } else {
            outW = cw
            outH = ch
            fa = ca
            if (style.isMetallicMono && hasTransparency) {
                // Mesmo em logos HD, 1 passada leve garante contorno sedoso na gravação metálica
                applyGaussian5Tap(fa, outW, outH, minVal = 0f, maxVal = 1f)
                val invSpan = 1f / 0.50f
                for (i in fa.indices) {
                    val t = ((fa[i] - 0.25f) * invSpan).coerceIn(0f, 1f)
                    fa[i] = t * t * (3f - 2f * t)
                }
            }
            fr = if (style.isMetallicMono) FloatArray(outW * outH) else cr
            fg = if (style.isMetallicMono) FloatArray(outW * outH) else cg
            fb = if (style.isMetallicMono) FloatArray(outW * outH) else cb
        }

        // Acabamentos de gravação metálica a laser (gradiente diagonal real — zero manchas ou ruído!)
        if (style.isMetallicMono) {
            val stops = metallicStopsFor(style, isLightSurface, accentArgb)
            renderDiagonalMetallicGradient(fr, fg, fb, outW, outH, stops)
        }

        val outPixels = IntArray(outW * outH)
        for (i in outPixels.indices) {
            val aInt = (fa[i] * 255f).roundToInt().coerceIn(0, 255)
            if (aInt == 0) {
                outPixels[i] = 0
            } else {
                val rInt = fr[i].roundToInt().coerceIn(0, 255)
                val gInt = fg[i].roundToInt().coerceIn(0, 255)
                val bInt = fb[i].roundToInt().coerceIn(0, 255)
                outPixels[i] = (aInt shl 24) or (rInt shl 16) or (gInt shl 8) or bInt
            }
        }

        return EnhancedLogoData(
            pixels = outPixels,
            width = outW,
            height = outH,
            quality = LogoQualityInfo(
                originalWidth = width,
                originalHeight = height,
                outputWidth = outW,
                outputHeight = outH,
                wasAutoEnhanced = needsUpscale,
                removedLightBackground = removedLightBg
            )
        )
    }

    private fun metallicStopsFor(
        style: LogoStyle,
        isLightSurface: Boolean,
        accentArgb: Int
    ): List<ColorStop> {
        return when (style) {
            LogoStyle.MONO_PLATINUM -> if (isLightSurface) {
                listOf(
                    ColorStop(0.00f, 38f, 48f, 64f),
                    ColorStop(0.42f, 15f, 23f, 42f),
                    ColorStop(0.72f, 51f, 65f, 85f),
                    ColorStop(1.00f, 15f, 23f, 42f)
                )
            } else {
                listOf(
                    ColorStop(0.00f, 255f, 255f, 255f),
                    ColorStop(0.36f, 206f, 216f, 228f),
                    ColorStop(0.64f, 250f, 252f, 255f),
                    ColorStop(1.00f, 152f, 166f, 188f)
                )
            }

            LogoStyle.MONO_GOLD -> listOf(
                ColorStop(0.00f, 255f, 244f, 196f),
                ColorStop(0.36f, 245f, 184f, 46f),
                ColorStop(0.66f, 255f, 224f, 130f),
                ColorStop(1.00f, 184f, 121f, 20f)
            )

            LogoStyle.MONO_ROSE_GOLD -> listOf(
                ColorStop(0.00f, 255f, 234f, 224f),
                ColorStop(0.40f, 238f, 168f, 144f),
                ColorStop(0.70f, 252f, 210f, 194f),
                ColorStop(1.00f, 174f, 106f, 90f)
            )

            LogoStyle.MONO_STEALTH -> if (isLightSurface) {
                listOf(
                    ColorStop(0.00f, 148f, 163f, 184f),
                    ColorStop(0.45f, 100f, 116f, 139f),
                    ColorStop(1.00f, 71f, 85f, 105f)
                )
            } else {
                listOf(
                    ColorStop(0.00f, 148f, 163f, 184f),
                    ColorStop(0.40f, 74f, 88f, 108f),
                    ColorStop(0.70f, 122f, 136f, 156f),
                    ColorStop(1.00f, 48f, 58f, 76f)
                )
            }

            LogoStyle.MONO_THEME -> {
                val ar = ((accentArgb ushr 16) and 0xFF).toFloat()
                val ag = ((accentArgb ushr 8) and 0xFF).toFloat()
                val ab = (accentArgb and 0xFF).toFloat()
                if (isLightSurface) {
                    listOf(
                        ColorStop(0.00f, ar * 0.75f, ag * 0.75f, ab * 0.75f),
                        ColorStop(0.50f, ar * 0.45f, ag * 0.45f, ab * 0.45f),
                        ColorStop(1.00f, ar * 0.65f, ag * 0.65f, ab * 0.65f)
                    )
                } else {
                    // Cria brilho especular metálico a partir da cor accent do cartão escolhido!
                    val hiR = min(255f, ar + (255f - ar) * 0.65f)
                    val hiG = min(255f, ag + (255f - ag) * 0.65f)
                    val hiB = min(255f, ab + (255f - ab) * 0.65f)
                    val midR = min(255f, ar + (255f - ar) * 0.28f)
                    val midG = min(255f, ag + (255f - ag) * 0.28f)
                    val midB = min(255f, ab + (255f - ab) * 0.28f)
                    val deepR = ar * 0.62f
                    val deepG = ag * 0.62f
                    val deepB = ab * 0.62f
                    listOf(
                        ColorStop(0.00f, hiR, hiG, hiB),
                        ColorStop(0.38f, ar, ag, ab),
                        ColorStop(0.68f, midR, midG, midB),
                        ColorStop(1.00f, deepR, deepG, deepB)
                    )
                }
            }

            else -> listOf(ColorStop(0f, 255f, 255f, 255f), ColorStop(1f, 220f, 220f, 220f))
        }
    }

    private fun renderDiagonalMetallicGradient(
        fr: FloatArray,
        fg: FloatArray,
        fb: FloatArray,
        w: Int,
        h: Int,
        stops: List<ColorStop>
    ) {
        val invW = 1f / w.coerceAtLeast(1)
        val invH = 1f / h.coerceAtLeast(1)
        val lastIdx = stops.lastIndex

        for (y in 0 until h) {
            val uy = (y * invH) * 0.28f
            val row = y * w
            for (x in 0 until w) {
                val u = ((x * invW) * 0.72f + uy).coerceIn(0f, 1f)
                var seg = 0
                while (seg < lastIdx - 1 && u > stops[seg + 1].pos) {
                    seg++
                }
                val s0 = stops[seg]
                val s1 = stops[seg + 1]
                val span = (s1.pos - s0.pos).coerceAtLeast(1e-5f)
                val f = ((u - s0.pos) / span).coerceIn(0f, 1f)
                val idx = row + x
                fr[idx] = s0.r + (s1.r - s0.r) * f
                fg[idx] = s0.g + (s1.g - s0.g) * f
                fb[idx] = s0.b + (s1.b - s0.b) * f
            }
        }
    }

    /**
     * Remove fundo claro sólido estimando a cor pura da tinta na vizinhança 7x7 de cada pixel de borda
     * e projetando o pixel observado no segmento (BG -> Tinta Pura). Elimina 100% do halo branco/rosa.
     */
    private fun decontaminateLightBackground(
        rArr: FloatArray,
        gArr: FloatArray,
        bArr: FloatArray,
        aArr: FloatArray,
        w: Int,
        h: Int,
        bgR: Float,
        bgG: Float,
        bgB: Float
    ) {
        val count = w * h
        val diffR = FloatArray(count)
        val diffG = FloatArray(count)
        val diffB = FloatArray(count)
        val dist = FloatArray(count)
        val normR = FloatArray(count)
        val normG = FloatArray(count)
        val normB = FloatArray(count)
        val isBg = BooleanArray(count)

        for (i in 0 until count) {
            val dr = rArr[i] - bgR
            val dg = gArr[i] - bgG
            val db = bArr[i] - bgB
            val d = sqrt(dr * dr + dg * dg + db * db)
            diffR[i] = dr
            diffG[i] = dg
            diffB[i] = db
            dist[i] = d
            if (d > 1e-4f) {
                val inv = 1f / d
                normR[i] = dr * inv
                normG[i] = dg * inv
                normB[i] = db * inv
            }
            isBg[i] = aArr[i] < 0.05f || d < 22f
        }

        val nearBg = BooleanArray(count)
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                val idx = row + x
                if (isBg[idx]) continue
                var found = false
                var dy = -2
                while (dy <= 2 && !found) {
                    val ny = (y + dy).coerceIn(0, h - 1)
                    val nRow = ny * w
                    var dx = -2
                    while (dx <= 2 && !found) {
                        if (dx * dx + dy * dy <= 5) {
                            val nx = (x + dx).coerceIn(0, w - 1)
                            if (isBg[nRow + nx]) found = true
                        }
                        dx++
                    }
                    dy++
                }
                nearBg[idx] = found
            }
        }

        val outR = rArr.copyOf()
        val outG = gArr.copyOf()
        val outB = bArr.copyOf()
        val outA = aArr.copyOf()

        for (i in 0 until count) {
            if (isBg[i]) outA[i] = 0f
        }

        for (y in 0 until h) {
            val y0 = max(0, y - 3)
            val y1 = min(h - 1, y + 3)
            val row = y * w
            for (x in 0 until w) {
                val idx = row + x
                if (isBg[idx] || !nearBg[idx]) continue

                val pdr = diffR[idx]
                val pdg = diffG[idx]
                val pdb = diffB[idx]
                val pDist = dist[idx]
                val pnr = normR[idx]
                val png = normG[idx]
                val pnb = normB[idx]
                val minNeighborDist = pDist * 0.98f

                val x0 = max(0, x - 3)
                val x1 = min(w - 1, x + 3)
                var bestScore = -1f
                var bestIdx = -1

                for (ny in y0..y1) {
                    val nRow = ny * w
                    for (nx in x0..x1) {
                        val nIdx = nRow + nx
                        if (isBg[nIdx]) continue
                        val nDist = dist[nIdx]
                        if (nDist < minNeighborDist) continue
                        val cosSim = normR[nIdx] * pnr + normG[nIdx] * png + normB[nIdx] * pnb
                        if (cosSim <= 0.88f) continue
                        val c2 = cosSim * cosSim
                        val score = nDist * c2 * c2
                        if (score > bestScore) {
                            bestScore = score
                            bestIdx = nIdx
                        }
                    }
                }

                if (bestIdx >= 0) {
                    val fgDr = diffR[bestIdx]
                    val fgDg = diffG[bestIdx]
                    val fgDb = diffB[bestIdx]
                    val fgLen2 = fgDr * fgDr + fgDg * fgDg + fgDb * fgDb
                    if (fgLen2 > 400f) {
                        val alpha = ((pdr * fgDr + pdg * fgDg + pdb * fgDb) / fgLen2).coerceIn(0f, 1f)
                        outR[idx] = rArr[bestIdx]
                        outG[idx] = gArr[bestIdx]
                        outB[idx] = bArr[bestIdx]
                        outA[idx] = aArr[idx] * alpha
                    }
                }
            }
        }

        outR.copyInto(rArr)
        outG.copyInto(gArr)
        outB.copyInto(bArr)
        outA.copyInto(aArr)
    }

    private fun findAlphaBounds(aArr: FloatArray, w: Int, h: Int, threshold: Float, pad: Int): IntArray {
        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                if (aArr[row + x] > threshold) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX <= minX || maxY <= minY) return intArrayOf(0, 0, w, h)
        return intArrayOf(
            (minX - pad).coerceAtLeast(0),
            (minY - pad).coerceAtLeast(0),
            (maxX + pad + 1).coerceAtMost(w),
            (maxY + pad + 1).coerceAtMost(h)
        )
    }

    private fun findNonBgBounds(
        rArr: FloatArray,
        gArr: FloatArray,
        bArr: FloatArray,
        aArr: FloatArray,
        w: Int,
        h: Int,
        bgR: Float,
        bgG: Float,
        bgB: Float,
        pad: Int
    ): IntArray {
        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                val idx = row + x
                if (aArr[idx] < 0.08f) continue
                val dr = rArr[idx] - bgR
                val dg = gArr[idx] - bgG
                val db = bArr[idx] - bgB
                if (dr * dr + dg * dg + db * db > 484f) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX <= minX || maxY <= minY) return intArrayOf(0, 0, w, h)
        return intArrayOf(
            (minX - pad).coerceAtLeast(0),
            (minY - pad).coerceAtLeast(0),
            (maxX + pad + 1).coerceAtMost(w),
            (maxY + pad + 1).coerceAtMost(h)
        )
    }

    private fun bleedForegroundRgb(
        r: FloatArray,
        g: FloatArray,
        b: FloatArray,
        a: FloatArray,
        w: Int,
        h: Int,
        iterations: Int
    ) {
        val count = w * h
        var known = BooleanArray(count) { a[it] > 0.15f }
        val nextR = r.copyOf()
        val nextG = g.copyOf()
        val nextB = b.copyOf()
        val nextKnown = known.copyOf()

        repeat(iterations) {
            var changed = false
            for (y in 0 until h) {
                val row = y * w
                for (x in 0 until w) {
                    val idx = row + x
                    if (known[idx]) continue
                    var sr = 0f
                    var sg = 0f
                    var sb = 0f
                    var cnt = 0
                    for (dy in -1..1) {
                        val ny = y + dy
                        if (ny !in 0 until h) continue
                        val nRow = ny * w
                        for (dx in -1..1) {
                            if (dx == 0 && dy == 0) continue
                            val nx = x + dx
                            if (nx !in 0 until w) continue
                            val nIdx = nRow + nx
                            if (known[nIdx]) {
                                sr += r[nIdx]
                                sg += g[nIdx]
                                sb += b[nIdx]
                                cnt++
                            }
                        }
                    }
                    if (cnt > 0) {
                        val inv = 1f / cnt
                        nextR[idx] = sr * inv
                        nextG[idx] = sg * inv
                        nextB[idx] = sb * inv
                        nextKnown[idx] = true
                        changed = true
                    }
                }
            }
            if (!changed) return
            nextR.copyInto(r)
            nextG.copyInto(g)
            nextB.copyInto(b)
            known = nextKnown.copyOf()
        }
    }

    private fun catmullRomWeight(t: Float): Float {
        val x = abs(t)
        return when {
            x <= 1f -> (1.5f * x - 2.5f) * x * x + 1f
            x < 2f -> ((-0.5f * x + 2.5f) * x - 4f) * x + 2f
            else -> 0f
        }
    }

    private fun resampleCatmullRom(
        src: FloatArray,
        sw: Int,
        sh: Int,
        dw: Int,
        dh: Int,
        minVal: Float,
        maxVal: Float
    ): FloatArray {
        val tmp = FloatArray(dw * sh)
        val scaleX = sw.toFloat() / dw.toFloat()
        val xIdx = IntArray(dw * 4)
        val xWgt = FloatArray(dw * 4)
        for (x in 0 until dw) {
            val fx = (x + 0.5f) * scaleX - 0.5f
            val ix = floor(fx).toInt()
            val frac = fx - ix
            val base = x * 4
            var wSum = 0f
            for (k in 0..3) {
                val tap = ix + k - 1
                xIdx[base + k] = tap.coerceIn(0, sw - 1)
                val w = catmullRomWeight(frac - (k - 1))
                xWgt[base + k] = w
                wSum += w
            }
            if (wSum != 0f && wSum != 1f) {
                val inv = 1f / wSum
                for (k in 0..3) xWgt[base + k] *= inv
            }
        }

        for (y in 0 until sh) {
            val sRow = y * sw
            val tRow = y * dw
            for (x in 0 until dw) {
                val base = x * 4
                val v = src[sRow + xIdx[base]] * xWgt[base] +
                    src[sRow + xIdx[base + 1]] * xWgt[base + 1] +
                    src[sRow + xIdx[base + 2]] * xWgt[base + 2] +
                    src[sRow + xIdx[base + 3]] * xWgt[base + 3]
                tmp[tRow + x] = v.coerceIn(minVal, maxVal)
            }
        }

        val dst = FloatArray(dw * dh)
        val scaleY = sh.toFloat() / dh.toFloat()
        for (y in 0 until dh) {
            val fy = (y + 0.5f) * scaleY - 0.5f
            val iy = floor(fy).toInt()
            val frac = fy - iy
            val r0 = (iy - 1).coerceIn(0, sh - 1) * dw
            val r1 = iy.coerceIn(0, sh - 1) * dw
            val r2 = (iy + 1).coerceIn(0, sh - 1) * dw
            val r3 = (iy + 2).coerceIn(0, sh - 1) * dw
            var w0 = catmullRomWeight(frac + 1f)
            var w1 = catmullRomWeight(frac)
            var w2 = catmullRomWeight(frac - 1f)
            var w3 = catmullRomWeight(frac - 2f)
            val wSum = w0 + w1 + w2 + w3
            if (wSum != 0f && wSum != 1f) {
                val inv = 1f / wSum
                w0 *= inv; w1 *= inv; w2 *= inv; w3 *= inv
            }
            val dRow = y * dw
            for (x in 0 until dw) {
                val v = tmp[r0 + x] * w0 + tmp[r1 + x] * w1 + tmp[r2 + x] * w2 + tmp[r3 + x] * w3
                dst[dRow + x] = v.coerceIn(minVal, maxVal)
            }
        }
        return dst
    }

    private fun applyGaussian5Tap(channel: FloatArray, w: Int, h: Int, minVal: Float, maxVal: Float) {
        val tmp = FloatArray(w * h)
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                val xm2 = max(0, x - 2)
                val xm1 = max(0, x - 1)
                val xp1 = min(w - 1, x + 1)
                val xp2 = min(w - 1, x + 2)
                tmp[row + x] = (
                    channel[row + xm2] +
                        4f * channel[row + xm1] +
                        6f * channel[row + x] +
                        4f * channel[row + xp1] +
                        channel[row + xp2]
                    ) * 0.0625f
            }
        }
        for (y in 0 until h) {
            val ym2 = max(0, y - 2) * w
            val ym1 = max(0, y - 1) * w
            val y0 = y * w
            val yp1 = min(h - 1, y + 1) * w
            val yp2 = min(h - 1, y + 2) * w
            for (x in 0 until w) {
                val v = (
                    tmp[ym2 + x] +
                        4f * tmp[ym1 + x] +
                        6f * tmp[y0 + x] +
                        4f * tmp[yp1 + x] +
                        tmp[yp2 + x]
                    ) * 0.0625f
                channel[y0 + x] = v.coerceIn(minVal, maxVal)
            }
        }
    }

    private fun applyGentleUnsharp(
        channel: FloatArray,
        w: Int,
        h: Int,
        amount: Float,
        threshold: Float
    ) {
        val blurred = channel.copyOf()
        applyGaussian5Tap(blurred, w, h, minVal = 0f, maxVal = 255f)
        for (i in channel.indices) {
            val diff = channel[i] - blurred[i]
            if (abs(diff) > threshold) {
                channel[i] = (channel[i] + amount * diff).coerceIn(0f, 255f)
            }
        }
    }
}

/**
 * Wrapper Android com cache LRU em memória para evitar reprocessamento em cada recomposição.
 */
object LogoProcessor {

    private data class CachedLogo(
        val bitmap: Bitmap,
        val quality: LogoQualityInfo
    )

    private val cache = object : LruCache<String, CachedLogo>(10) {}

    fun loadLogoBitmap(
        path: String?,
        style: LogoStyle,
        isLightSurface: Boolean = false,
        accentArgb: Int = 0xFFE2E8F0.toInt()
    ): Bitmap? = loadLogoResult(path, style, isLightSurface, accentArgb)?.first

    fun inspectLogoQuality(
        path: String?,
        style: LogoStyle = LogoStyle.FREE_TRANSPARENT,
        isLightSurface: Boolean = false,
        accentArgb: Int = 0xFFE2E8F0.toInt()
    ): LogoQualityInfo? = loadLogoResult(path, style, isLightSurface, accentArgb)?.second

    private fun loadLogoResult(
        path: String?,
        style: LogoStyle,
        isLightSurface: Boolean,
        accentArgb: Int
    ): Pair<Bitmap, LogoQualityInfo>? {
        if (path.isNullOrBlank()) return null
        val keyAccent = if (style == LogoStyle.MONO_THEME) accentArgb else 0
        val key = "$path|${style.id}|$isLightSurface|$keyAccent"
        cache.get(key)?.let { cached ->
            if (!cached.bitmap.isRecycled) {
                return cached.bitmap to cached.quality
            }
        }

        val raw = runCatching { BitmapFactory.decodeFile(path) }.getOrNull() ?: return null
        val w = raw.width
        val h = raw.height
        val srcPixels = IntArray(w * h)
        raw.getPixels(srcPixels, 0, w, 0, 0, w, h)
        raw.recycle()

        val enhanced = LogoImageEnhancer.enhance(
            srcPixels = srcPixels,
            width = w,
            height = h,
            style = style,
            isLightSurface = isLightSurface,
            accentArgb = accentArgb
        )

        val outBitmap = Bitmap.createBitmap(enhanced.width, enhanced.height, Bitmap.Config.ARGB_8888)
        outBitmap.setPixels(enhanced.pixels, 0, enhanced.width, 0, 0, enhanced.width, enhanced.height)

        cache.put(key, CachedLogo(outBitmap, enhanced.quality))
        return outBitmap to enhanced.quality
    }
}
