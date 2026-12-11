package com.avalierapido.app.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.avalierapido.app.data.LogoProcessor
import com.avalierapido.app.model.LogoStyle
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.nfc.NdefMessageBuilder
import com.avalierapido.app.qr.QrCodeGenerator
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

/**
 * Gera uma imagem em alta resolução (1080x1520) no formato placa de balcão
 * para imprimir, enviar à gráfica ou compartilhar no WhatsApp.
 */
object CardPosterExporter {

    private const val WIDTH = 1080
    private const val HEIGHT = 1520

    fun exportPosterUri(context: Context, card: SmartCard): Uri? {
        return runCatching {
            val bitmap = renderPosterBitmap(card)
            val dir = File(context.cacheDir, "posters").apply { mkdirs() }
            val safeName = card.title
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "card" }
            val file = File(dir, "placa_${safeName}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }.getOrNull()
    }

    private fun renderPosterBitmap(card: SmartCard): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val isLight = card.theme.isLightSurface
        val startInt = card.theme.startColor.toInt()
        val endInt = card.theme.endColor.toInt()
        val accentInt = card.theme.accentColor.toInt()
        val primaryText = if (isLight) Color.parseColor("#0F172A") else Color.WHITE
        val secondaryText = if (isLight) Color.parseColor("#475569") else Color.argb(200, 255, 255, 255)
        val pillBg = if (isLight) Color.argb(18, 15, 23, 42) else Color.argb(28, 255, 255, 255)

        // 1. Fundo em gradiente diagonal
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
                startInt, endInt,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        // 2. Brilho metálico suave no topo esquerdo
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            val alphaColor = Color.argb(
                if (isLight) 24 else 52,
                Color.red(accentInt),
                Color.green(accentInt),
                Color.blue(accentInt)
            )
            shader = RadialGradient(
                WIDTH * 0.2f, HEIGHT * 0.12f, WIDTH * 0.78f,
                alphaColor, Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), glowPaint)

        // 3. Moldura interna refinada
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = if (isLight) Color.parseColor("#CBD5E1") else Color.argb(46, 255, 255, 255)
        }
        canvas.drawRoundRect(RectF(42f, 42f, WIDTH - 42f, HEIGHT - 42f), 54f, 54f, framePaint)

        var cursorY = 110f

        // 4. Logo (respeitando estilo Original HD / Metálicos / Selo claro / Sem recorte / Redonda)
        val logoBitmap = LogoProcessor.loadLogoBitmap(card.logoPath, card.logoStyle, isLight, accentInt)
        if (logoBitmap != null) {
            when (card.logoStyle) {
                LogoStyle.CIRCLE -> {
                    val radius = 66f
                    val cx = WIDTH / 2f
                    val cy = cursorY + radius
                    drawCircularBitmap(canvas, logoBitmap, cx, cy, radius, accentInt)
                    cursorY = cy + radius + 30f
                }

                LogoStyle.FREE_PILL -> {
                    val maxW = 380f
                    val maxH = 140f
                    val scale = minOf(maxW / logoBitmap.width.coerceAtLeast(1), maxH / logoBitmap.height.coerceAtLeast(1))
                    val drawW = logoBitmap.width * scale
                    val drawH = logoBitmap.height * scale
                    val pillRect = RectF(
                        (WIDTH - drawW) / 2f - 36f,
                        cursorY,
                        (WIDTH + drawW) / 2f + 36f,
                        cursorY + drawH + 40f
                    )
                    canvas.drawRoundRect(pillRect, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                    val dest = RectF(
                        (WIDTH - drawW) / 2f,
                        cursorY + 20f,
                        (WIDTH + drawW) / 2f,
                        cursorY + 20f + drawH
                    )
                    canvas.drawBitmap(logoBitmap, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
                    cursorY = pillRect.bottom + 30f
                }

                LogoStyle.FREE_TRANSPARENT,
                LogoStyle.MONO_PLATINUM,
                LogoStyle.MONO_GOLD,
                LogoStyle.MONO_THEME,
                LogoStyle.MONO_ROSE_GOLD,
                LogoStyle.MONO_STEALTH,
                LogoStyle.FREE_RAW -> {
                    val maxW = 420f
                    val maxH = 160f
                    val scale = minOf(maxW / logoBitmap.width.coerceAtLeast(1), maxH / logoBitmap.height.coerceAtLeast(1))
                    val drawW = logoBitmap.width * scale
                    val drawH = logoBitmap.height * scale
                    val dest = RectF(
                        (WIDTH - drawW) / 2f,
                        cursorY,
                        (WIDTH + drawW) / 2f,
                        cursorY + drawH
                    )
                    canvas.drawBitmap(logoBitmap, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
                    cursorY = dest.bottom + 30f
                }
            }
        }

        // 5. Etiqueta superior (badge)
        if (card.badgeLabel.isNotBlank()) {
            val badgeText = card.badgeLabel.uppercase()
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLight) accentInt else Color.argb(235, 255, 255, 255)
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.14f
                textAlign = Paint.Align.CENTER
            }
            val textWidth = badgePaint.measureText(badgeText)
            val pillRect = RectF(
                (WIDTH - textWidth) / 2f - 42f,
                cursorY,
                (WIDTH + textWidth) / 2f + 42f,
                cursorY + 58f
            )
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pillBg }
            canvas.drawRoundRect(pillRect, 29f, 29f, pillPaint)
            canvas.drawText(badgeText, WIDTH / 2f, cursorY + 39f, badgePaint)
            cursorY += 94f
        }

        // 6. Título principal com quebra automática elegante
        val titleText = card.title.ifBlank { "Avalie nossa empresa" }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryText
            textSize = 64f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titleLayout = StaticLayout.Builder
            .obtain(titleText, 0, titleText.length, titlePaint, WIDTH - 140)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(70f, cursorY)
        titleLayout.draw(canvas)
        canvas.restore()
        cursorY += titleLayout.height + 18f

        // 7. Subtítulo
        if (card.subtitle.isNotBlank()) {
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = secondaryText
                textSize = 36f
            }
            val subLayout = StaticLayout.Builder
                .obtain(card.subtitle, 0, card.subtitle.length, subPaint, WIDTH - 160)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(2)
                .build()
            canvas.save()
            canvas.translate(80f, cursorY)
            subLayout.draw(canvas)
            canvas.restore()
            cursorY += subLayout.height + 24f
        }

        // 8. 5 estrelas douradas + pontuação de score (se habilitado)
        if (card.showStars) {
            val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FBBF24")
                style = Paint.Style.FILL
            }
            val spacing = 62f
            val hasScore = card.ratingScore.isNotBlank()
            val scoreOffset = if (hasScore) 48f else 0f
            val startX = WIDTH / 2f - spacing * 2f - scoreOffset
            val starCy = cursorY + 24f
            for (i in 0 until 5) {
                drawStar(canvas, startX + i * spacing, starCy, 24f, 10.5f, starPaint)
            }
            if (hasScore) {
                val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primaryText
                    textSize = 42f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(card.ratingScore, startX + spacing * 4f + 42f, starCy + 15f, scorePaint)
            }
            cursorY += 74f
        }

        // 9. Caixa branca com QR Code grande (640x640)
        val qrBoxSize = 660f
        val qrBoxTop = maxOf(cursorY + 24f, (HEIGHT - qrBoxSize) / 2f + 70f).coerceAtMost(HEIGHT - qrBoxSize - 240f)
        val qrBoxLeft = (WIDTH - qrBoxSize) / 2f
        val qrBoxRect = RectF(qrBoxLeft, qrBoxTop, qrBoxLeft + qrBoxSize, qrBoxTop + qrBoxSize)

        val whiteBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            setShadowLayer(28f, 0f, 12f, Color.argb(90, 0, 0, 0))
        }
        canvas.drawRoundRect(qrBoxRect, 48f, 48f, whiteBoxPaint)

        val qrBitmap = QrCodeGenerator.generateBitmap(card.url, sizePx = 600)
        if (qrBitmap != null) {
            val qrPadding = 40f
            val dest = RectF(
                qrBoxRect.left + qrPadding,
                qrBoxRect.top + qrPadding,
                qrBoxRect.right - qrPadding,
                qrBoxRect.bottom - qrPadding
            )
            canvas.drawBitmap(qrBitmap, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
            qrBitmap.recycle()
        }

        // 10. Chamada inferior + domínio limpo
        val calloutY = qrBoxRect.bottom + 82f
        val calloutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryText
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Aponte a câmera do celular para o QR Code", WIDTH / 2f, calloutY, calloutPaint)

        val displayUrl = NdefMessageBuilder.normalizeUrl(card.url)
            .removePrefix("https://")
            .removePrefix("http://")
            .removeSuffix("/")
        val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryText
            textSize = 27f
            textAlign = Paint.Align.CENTER
        }
        val clippedUrl = if (displayUrl.length > 44) displayUrl.take(43) + "…" else displayUrl
        val urlPillWidth = (urlPaint.measureText(clippedUrl) + 76f).coerceAtMost(WIDTH - 140f)
        val urlPillRect = RectF(
            (WIDTH - urlPillWidth) / 2f,
            calloutY + 32f,
            (WIDTH + urlPillWidth) / 2f,
            calloutY + 92f
        )
        canvas.drawRoundRect(urlPillRect, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pillBg })
        canvas.drawText(clippedUrl, WIDTH / 2f, calloutY + 72f, urlPaint)

        return bitmap
    }

    private fun drawCircularBitmap(
        canvas: Canvas,
        src: Bitmap,
        cx: Float,
        cy: Float,
        radius: Float,
        borderColor: Int
    ) {
        val diameter = radius * 2f
        val scale = maxOf(diameter / src.width, diameter / src.height)
        val matrix = Matrix().apply {
            postScale(scale, scale)
            postTranslate(cx - (src.width * scale) / 2f, cy - (src.height * scale) / 2f)
        }
        val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
            setLocalMatrix(matrix)
        }
        canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader })
        canvas.drawCircle(
            cx, cy, radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 5f
                color = borderColor
            }
        )
    }

    private fun drawStar(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        outerRadius: Float,
        innerRadius: Float,
        paint: Paint
    ) {
        val path = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians((-90 + i * 36).toDouble())
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
    }
}
