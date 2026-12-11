package com.avalierapido.app.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.avalierapido.app.model.CardIcon
import com.avalierapido.app.model.CardTexture
import kotlin.math.cos
import kotlin.math.sin

private val GoldBright = Color(0xFFFFDF7E)
private val GoldMid = Color(0xFFF5B82E)
private val GoldDeep = Color(0xFFB87914)

/**
 * Emblema exclusivo AvalieAí: estrela esculpida em ouro escovado + ondas NFC.
 */
@Composable
fun AvalieEmblemIcon(
    modifier: Modifier = Modifier.size(32.dp),
    goldGradient: Boolean = true,
    tint: Color = GoldMid
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val brush = if (goldGradient) {
            Brush.linearGradient(
                colors = listOf(GoldBright, GoldMid, GoldDeep),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        } else {
            Brush.linearGradient(listOf(tint, tint))
        }

        // Estrela 5 pontas ligeiramente deslocada para equilibrar com as ondas NFC
        val starPath = buildStarPath(
            cx = w * 0.44f,
            cy = h * 0.56f,
            outerR = w * 0.40f,
            innerR = w * 0.175f
        )
        drawPath(path = starPath, brush = brush)

        // Duas ondas NFC curvas no quadrante superior direito
        val strokeW = (w * 0.075f).coerceAtLeast(1.8f)
        val center = Offset(w * 0.56f, h * 0.44f)
        drawArc(
            brush = brush,
            startAngle = -80f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = Offset(center.x - w * 0.20f, center.y - w * 0.20f),
            size = Size(w * 0.40f, w * 0.40f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        drawArc(
            brush = brush,
            startAngle = -84f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(center.x - w * 0.34f, center.y - w * 0.34f),
            size = Size(w * 0.68f, w * 0.68f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }
}

/**
 * Chip metálico estilo cartão Black (EMV / NFC) com linhas gravadas a laser.
 */
@Composable
fun MetallicSmartChip(
    accent: Color = GoldMid,
    isLightSurface: Boolean = false,
    modifier: Modifier = Modifier.size(width = 42.dp, height = 31.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = CornerRadius(h * 0.22f, h * 0.22f)

        val metalBrush = Brush.linearGradient(
            colors = if (isLightSurface) {
                listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFCBD5E1))
            } else {
                listOf(
                    accent.copy(alpha = 0.95f),
                    Color(0xFFFFF1C1).copy(alpha = 0.9f),
                    accent.copy(alpha = 0.55f)
                )
            },
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        drawRoundRect(brush = metalBrush, cornerRadius = corner)

        val lineColor = if (isLightSurface) Color(0xFF475569).copy(alpha = 0.55f) else Color(0xFF0A0D14).copy(alpha = 0.55f)
        val stroke = Stroke(width = 1.25f)

        // Linhas internas do chip metálico
        drawLine(lineColor, Offset(w * 0.34f, 0f), Offset(w * 0.34f, h), strokeWidth = 1.25f)
        drawLine(lineColor, Offset(w * 0.66f, 0f), Offset(w * 0.66f, h), strokeWidth = 1.25f)
        drawLine(lineColor, Offset(0f, h * 0.34f), Offset(w * 0.34f, h * 0.34f), strokeWidth = 1.25f)
        drawLine(lineColor, Offset(0f, h * 0.66f), Offset(w * 0.34f, h * 0.66f), strokeWidth = 1.25f)
        drawLine(lineColor, Offset(w * 0.66f, h * 0.34f), Offset(w, h * 0.34f), strokeWidth = 1.25f)
        drawLine(lineColor, Offset(w * 0.66f, h * 0.66f), Offset(w, h * 0.66f), strokeWidth = 1.25f)

        drawRoundRect(
            color = lineColor,
            topLeft = Offset(w * 0.34f, h * 0.24f),
            size = Size(w * 0.32f, h * 0.52f),
            cornerRadius = CornerRadius(h * 0.10f, h * 0.10f),
            style = stroke
        )
    }
}

/**
 * Ondas NFC estilizadas sob medida (para cartão e indicador de aproximação).
 */
@Composable
fun NfcWavesCustomIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = (w * 0.095f).coerceAtLeast(1.8f)
        val origin = Offset(w * 0.18f, h * 0.5f)
        listOf(0.24f, 0.44f, 0.64f).forEachIndexed { idx, factor ->
            val r = w * factor
            drawArc(
                color = tint.copy(alpha = 1f - idx * 0.14f),
                startAngle = -42f,
                sweepAngle = 84f,
                useCenter = false,
                topLeft = Offset(origin.x - r, origin.y - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Ícone exclusivo de categoria dentro dos cartões (com anel 4 cores estilo Google no card de Avaliação!).
 */
@Composable
fun CustomCardBadgeIcon(
    icon: CardIcon,
    accent: Color,
    modifier: Modifier = Modifier.size(38.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (icon) {
            CardIcon.STAR -> {
                // Emblema autoral AvalieAí (anel metálico ouro/platina + estrela esculpida — 100% seguro pra Play Store!)
                val ringBrush = Brush.linearGradient(
                    colors = listOf(GoldBright, GoldMid, GoldDeep, GoldBright),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
                val pad = w * 0.08f
                drawCircle(
                    color = GoldMid.copy(alpha = 0.08f),
                    radius = w * 0.42f
                )
                drawCircle(
                    brush = ringBrush,
                    radius = (w - pad * 2) / 2f,
                    style = Stroke(width = w * 0.055f)
                )
                drawPath(
                    buildStarPath(cx, cy, w * 0.27f, w * 0.12f),
                    brush = Brush.linearGradient(listOf(GoldBright, GoldMid, GoldDeep))
                )
            }

            CardIcon.WHATSAPP -> {
                val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawCircle(Color(0xFF25D366).copy(alpha = 0.16f), radius = w * 0.44f)
                val bubble = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(w * 0.2f, h * 0.18f, w * 0.82f, h * 0.8f))
                }
                drawPath(bubble, color = Color(0xFF25D366), style = stroke)
                val tail = Path().apply {
                    moveTo(w * 0.28f, h * 0.68f)
                    lineTo(w * 0.20f, h * 0.84f)
                    lineTo(w * 0.39f, h * 0.76f)
                }
                drawPath(tail, color = Color(0xFF25D366), style = stroke)
                // Traço de telefone estilizado no centro
                drawArc(
                    color = Color(0xFF25D366),
                    startAngle = 25f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(w * 0.34f, h * 0.32f),
                    size = Size(w * 0.32f, h * 0.32f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
            }

            CardIcon.INSTAGRAM -> {
                val instaBrush = Brush.linearGradient(
                    listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
                )
                val stroke = Stroke(width = w * 0.075f)
                drawRoundRect(
                    brush = instaBrush,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
                    style = stroke
                )
                drawCircle(brush = instaBrush, radius = w * 0.17f, style = stroke)
                drawCircle(brush = instaBrush, radius = w * 0.045f, center = Offset(w * 0.68f, h * 0.32f))
            }

            CardIcon.PIX -> {
                // Losango geométrico estilo Pix
                val pixColor = Color(0xFF32BCAD)
                val stroke = Stroke(width = w * 0.075f, join = StrokeJoin.Round)
                rotate(45f) {
                    drawRoundRect(
                        color = pixColor.copy(alpha = 0.2f),
                        topLeft = Offset(w * 0.24f, h * 0.24f),
                        size = Size(w * 0.52f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                    )
                    drawRoundRect(
                        color = pixColor,
                        topLeft = Offset(w * 0.24f, h * 0.24f),
                        size = Size(w * 0.52f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                        style = stroke
                    )
                }
                drawCircle(pixColor, radius = w * 0.08f)
            }

            CardIcon.WEBSITE -> {
                val stroke = Stroke(width = w * 0.068f)
                drawCircle(accent, radius = w * 0.34f, style = stroke)
                drawOval(
                    color = accent,
                    topLeft = Offset(w * 0.33f, h * 0.16f),
                    size = Size(w * 0.34f, h * 0.68f),
                    style = stroke
                )
                drawLine(accent, Offset(w * 0.16f, cy), Offset(w * 0.84f, cy), strokeWidth = w * 0.065f)
            }

            CardIcon.STORE -> {
                val stroke = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.2f, h * 0.42f),
                    size = Size(w * 0.6f, h * 0.38f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
                val roof = Path().apply {
                    moveTo(w * 0.15f, h * 0.42f)
                    lineTo(w * 0.24f, h * 0.22f)
                    lineTo(w * 0.76f, h * 0.22f)
                    lineTo(w * 0.85f, h * 0.42f)
                }
                drawPath(roof, color = accent, style = stroke)
                drawLine(accent, Offset(cx, h * 0.56f), Offset(cx, h * 0.80f), strokeWidth = w * 0.07f)
            }

            CardIcon.CONTACT -> {
                val stroke = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
                drawCircle(accent, radius = w * 0.14f, center = Offset(cx, h * 0.35f), style = stroke)
                drawArc(
                    color = accent,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.54f),
                    size = Size(w * 0.60f, h * 0.44f),
                    style = stroke
                )
            }

            CardIcon.LINK -> {
                val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
                rotate(-45f) {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(w * 0.16f, h * 0.37f),
                        size = Size(w * 0.38f, h * 0.26f),
                        cornerRadius = CornerRadius(h * 0.13f, h * 0.13f),
                        style = stroke
                    )
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(w * 0.46f, h * 0.37f),
                        size = Size(w * 0.38f, h * 0.26f),
                        cornerRadius = CornerRadius(h * 0.13f, h * 0.13f),
                        style = stroke
                    )
                }
            }
        }
    }
}

/**
 * Ícones exclusivos da barra inferior (estilo fintech Black dual-tone).
 */
@Composable
fun NavWalletIcon(
    selected: Boolean,
    activeColor: Color = GoldMid,
    modifier: Modifier = Modifier.size(23.dp)
) {
    val color = if (selected) activeColor else Color(0xFF7B808C)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Cartão de trás empilhado
        drawRoundRect(
            color = color.copy(alpha = if (selected) 0.45f else 0.4f),
            topLeft = Offset(w * 0.16f, h * 0.14f),
            size = Size(w * 0.68f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            style = stroke
        )
        // Cartão principal na frente
        if (selected) {
            drawRoundRect(
                color = color.copy(alpha = 0.20f),
                topLeft = Offset(w * 0.08f, h * 0.30f),
                size = Size(w * 0.84f, h * 0.56f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
            )
        }
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, h * 0.30f),
            size = Size(w * 0.84f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = stroke
        )
        // Detalhe do chip no cartão
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.22f, h * 0.49f),
            size = Size(w * 0.18f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

@Composable
fun NavMetricsIcon(
    selected: Boolean,
    activeColor: Color = GoldMid,
    modifier: Modifier = Modifier.size(23.dp)
) {
    val color = if (selected) activeColor else Color(0xFF7B808C)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barW = w * 0.16f
        val r = CornerRadius(barW / 2f, barW / 2f)

        drawRoundRect(color.copy(alpha = 0.55f), Offset(w * 0.14f, h * 0.56f), Size(barW, h * 0.32f), r)
        drawRoundRect(color.copy(alpha = 0.78f), Offset(w * 0.42f, h * 0.38f), Size(barW, h * 0.50f), r)
        drawRoundRect(color, Offset(w * 0.70f, h * 0.16f), Size(barW, h * 0.72f), r)
        if (selected) {
            drawCircle(activeColor, radius = w * 0.06f, center = Offset(w * 0.78f, h * 0.08f))
        }
    }
}

@Composable
fun NavStudioIcon(
    selected: Boolean,
    activeColor: Color = GoldMid,
    modifier: Modifier = Modifier.size(23.dp)
) {
    val color = if (selected) activeColor else Color(0xFF7B808C)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        // Estrela-diamante 4 pontas de estúdio criativo
        val spark = Path().apply {
            moveTo(cx, h * 0.10f)
            quadraticTo(cx, cy, w * 0.90f, cy)
            quadraticTo(cx, cy, cx, h * 0.90f)
            quadraticTo(cx, cy, w * 0.10f, cy)
            quadraticTo(cx, cy, cx, h * 0.10f)
            close()
        }
        if (selected) {
            drawPath(spark, color = color.copy(alpha = 0.28f))
        }
        drawPath(spark, color = color, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))
        drawCircle(color, radius = w * 0.06f, center = Offset(w * 0.80f, h * 0.20f))
    }
}

@Composable
fun NavAccountIcon(
    selected: Boolean,
    activeColor: Color = GoldMid,
    modifier: Modifier = Modifier.size(23.dp)
) {
    val color = if (selected) activeColor else Color(0xFF7B808C)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        if (selected) {
            drawCircle(color.copy(alpha = 0.22f), radius = w * 0.19f, center = Offset(w / 2f, h * 0.32f))
        }
        drawCircle(color, radius = w * 0.18f, center = Offset(w / 2f, h * 0.32f), style = stroke)
        drawArc(
            color = color,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.14f, h * 0.56f),
            size = Size(w * 0.72f, h * 0.52f),
            style = stroke
        )
    }
}

/**
 * Ícones autorais sob medida do AvalieAí (traço geométrico fino dual-tone — zero ícones genéricos!).
 */
@Composable
fun ActionPresentCardIcon(tint: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Cartão vertical minimalista central
        drawRoundRect(
            color = tint.copy(alpha = 0.16f),
            topLeft = Offset(w * 0.25f, h * 0.12f),
            size = Size(w * 0.50f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.25f, h * 0.12f),
            size = Size(w * 0.50f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = stroke
        )
        // Pequena onda NFC no centro do cartão
        drawArc(
            color = tint,
            startAngle = -42f,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = Offset(w * 0.36f, h * 0.37f),
            size = Size(w * 0.22f, h * 0.26f),
            style = stroke
        )
        // Cantinhos de expansão nas laterais
        drawLine(tint, Offset(w * 0.10f, h * 0.32f), Offset(w * 0.10f, h * 0.68f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.90f, h * 0.32f), Offset(w * 0.90f, h * 0.68f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
    }
}

@Composable
fun ActionQrFrameIcon(tint: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val sq = w * 0.28f
        val r = CornerRadius(w * 0.07f, w * 0.07f)
        // 3 localizadores geométricos de QR
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(sq, sq), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.58f, h * 0.14f), Size(sq, sq), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.58f), Size(sq, sq), r, style = stroke)
        // Módulos internos finos no quadrante inferior direito
        drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.64f, h * 0.64f))
        drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.82f, h * 0.64f))
        drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.64f, h * 0.82f))
        drawCircle(tint.copy(alpha = 0.55f), radius = w * 0.055f, center = Offset(w * 0.82f, h * 0.82f))
    }
}

@Composable
fun ActionStudioEditIcon(tint: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // 3 trilhos elegantes de estúdio (sliders minimalistas)
        val ys = listOf(h * 0.25f, h * 0.50f, h * 0.75f)
        val knobs = listOf(w * 0.68f, w * 0.34f, w * 0.60f)
        for (i in 0..2) {
            drawLine(tint.copy(alpha = 0.45f), Offset(w * 0.14f, ys[i]), Offset(w * 0.86f, ys[i]), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF0E1422), radius = w * 0.11f, center = Offset(knobs[i], ys[i]))
            drawCircle(tint, radius = w * 0.105f, center = Offset(knobs[i], ys[i]), style = stroke)
        }
    }
}

@Composable
fun ActionAddCardIcon(tint: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.09f
        drawLine(tint, Offset(w * 0.5f, h * 0.20f), Offset(w * 0.5f, h * 0.80f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.20f, h * 0.5f), Offset(w * 0.80f, h * 0.5f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun ToolPulseIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.10f, h * 0.72f)
            lineTo(w * 0.34f, h * 0.52f)
            lineTo(w * 0.54f, h * 0.64f)
            lineTo(w * 0.86f, h * 0.24f)
        }
        drawPath(path, color = tint, style = stroke)
        drawCircle(tint.copy(alpha = 0.28f), radius = w * 0.14f, center = Offset(w * 0.86f, h * 0.24f))
        drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.86f, h * 0.24f))
    }
}

@Composable
fun ToolPosterIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Placa acrílica vertical de balcão + base
        drawRoundRect(
            color = tint.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.20f, h * 0.10f),
            size = Size(w * 0.60f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.10f),
            size = Size(w * 0.60f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = stroke
        )
        // Mini quadradinho QR centralizado na placa
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.36f, h * 0.30f),
            size = Size(w * 0.28f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
            style = stroke
        )
        // Base da placa de mesa
        drawLine(tint, Offset(w * 0.14f, h * 0.90f), Offset(w * 0.86f, h * 0.90f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
    }
}

@Composable
fun ToolNfcTagIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        drawCircle(tint.copy(alpha = 0.14f), radius = w * 0.40f)
        drawCircle(tint, radius = w * 0.40f, style = stroke)
        // Ondas NFC internas
        val origin = Offset(w * 0.34f, h * 0.50f)
        listOf(0.14f, 0.27f).forEach { factor ->
            val r = w * factor
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(origin.x - r, origin.y - r),
                size = Size(r * 2f, r * 2f),
                style = stroke
            )
        }
    }
}

@Composable
fun ToolShareLinkIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Seta elegante saindo para cima-direita + base
        val boxPath = Path().apply {
            moveTo(w * 0.48f, h * 0.22f)
            lineTo(w * 0.22f, h * 0.22f)
            quadraticTo(w * 0.14f, h * 0.22f, w * 0.14f, h * 0.30f)
            lineTo(w * 0.14f, h * 0.78f)
            quadraticTo(w * 0.14f, h * 0.86f, w * 0.22f, h * 0.86f)
            lineTo(w * 0.70f, h * 0.86f)
            quadraticTo(w * 0.78f, h * 0.86f, w * 0.78f, h * 0.78f)
            lineTo(w * 0.78f, h * 0.52f)
        }
        drawPath(boxPath, color = tint, style = stroke)
        drawLine(tint, Offset(w * 0.46f, h * 0.54f), Offset(w * 0.84f, h * 0.16f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(w * 0.62f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.38f)
        }
        drawPath(arrow, color = tint, style = stroke)
    }
}

@Composable
fun ToolTeamIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.088f, cap = StrokeCap.Round)
        // Pessoa principal
        drawCircle(tint.copy(alpha = 0.16f), radius = w * 0.16f, center = Offset(w * 0.38f, h * 0.32f))
        drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.38f, h * 0.32f), style = stroke)
        drawArc(
            color = tint,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.10f, h * 0.56f),
            size = Size(w * 0.56f, h * 0.44f),
            style = stroke
        )
        // Segundo membro discreto ao lado
        drawCircle(tint.copy(alpha = 0.72f), radius = w * 0.12f, center = Offset(w * 0.72f, h * 0.38f), style = stroke)
        drawArc(
            color = tint.copy(alpha = 0.72f),
            startAngle = 210f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(w * 0.52f, h * 0.58f),
            size = Size(w * 0.40f, h * 0.34f),
            style = stroke
        )
    }
}

/**
 * Ícone autêntico "G" 4 cores para o botão Entrar com Conta Google.
 */
@Composable
fun GoogleGIcon(modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.18f
        val pad = strokeW / 2f + 1f
        val arcSize = Size(w - pad * 2, h - pad * 2)
        val tl = Offset(pad, pad)
        val style = Stroke(width = strokeW, cap = StrokeCap.Butt)

        drawArc(Color(0xFFEA4335), 215f, 95f, false, tl, arcSize, style = style)
        drawArc(Color(0xFFFBBC05), 145f, 70f, false, tl, arcSize, style = style)
        drawArc(Color(0xFF34A853), 45f, 100f, false, tl, arcSize, style = style)
        drawArc(Color(0xFF4285F4), -5f, 52f, false, tl, arcSize, style = style)
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.50f, h * 0.50f),
            end = Offset(w * 0.90f, h * 0.50f),
            strokeWidth = strokeW * 0.95f,
            cap = StrokeCap.Butt
        )
    }
}

/**
 * Textura procedural de luxo desenhada diretamente na superfície do cartão (frente E verso idênticos!).
 */
@Composable
fun CardTextureOverlay(
    texture: CardTexture,
    isLightSurface: Boolean,
    accent: Color,
    tiltX: Float = 0f,
    tiltY: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseColor = if (isLightSurface) Color(0xFF0F172A) else Color.White
        val shiftX = -tiltX * w * 0.22f
        val shiftY = (tiltY - 0.5f) * h * 0.14f

        when (texture) {
            CardTexture.PIANO_GLOSS -> {
                // Acabamento Black Piano (vidro/laca preta espelhada de luxo — bem pretão sem ser fosco!)
                val glossBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.26f to Color.Transparent,
                        0.39f to baseColor.copy(alpha = if (isLightSurface) 0.05f else 0.085f),
                        0.45f to baseColor.copy(alpha = if (isLightSurface) 0.12f else 0.145f),
                        0.49f to baseColor.copy(alpha = if (isLightSurface) 0.02f else 0.025f),
                        0.55f to baseColor.copy(alpha = if (isLightSurface) 0.04f else 0.055f),
                        0.66f to Color.Transparent,
                        1.00f to Color.Transparent
                    ),
                    start = Offset(-w * 0.15f + shiftX, -h * 0.1f + shiftY),
                    end = Offset(w * 1.15f + shiftX, h * 0.92f + shiftY)
                )
                drawRect(brush = glossBrush)

                val topBevel = Brush.verticalGradient(
                    colors = listOf(
                        baseColor.copy(alpha = if (isLightSurface) 0.06f else 0.12f),
                        baseColor.copy(alpha = if (isLightSurface) 0.01f else 0.025f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.24f
                )
                drawRect(brush = topBevel)

                if (!isLightSurface) {
                    val bottomDepth = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.44f)),
                        startY = h * 0.55f,
                        endY = h
                    )
                    drawRect(brush = bottomDepth)
                }
            }

            CardTexture.EPIC_GEOMETRIC -> {
                // Acabamento Epic Geométrico (estilo PicPay Epic / Revolut Ultra: micro-linhas diagonais + borda laser)
                val step = 22f
                val diagColor = baseColor.copy(alpha = if (isLightSurface) 0.045f else 0.032f)
                var d = -h
                while (d < w + h) {
                    drawLine(
                        color = diagColor,
                        start = Offset(d, 0f),
                        end = Offset(d + h * 0.65f, h),
                        strokeWidth = 1.0f
                    )
                    d += step
                }
                // Faixa angular gravada a laser no canto inferior direito com a cor assinatura do cartão
                val accentBeam = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.64f to Color.Transparent,
                        0.82f to accent.copy(alpha = if (isLightSurface) 0.08f else 0.10f),
                        0.92f to accent.copy(alpha = if (isLightSurface) 0.03f else 0.04f),
                        1.00f to Color.Transparent
                    ),
                    start = Offset(shiftX, shiftY),
                    end = Offset(w + shiftX, h + shiftY)
                )
                drawRect(brush = accentBeam)
                // Reflexo acetinado suave no topo
                val satin = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.32f to baseColor.copy(alpha = if (isLightSurface) 0.05f else 0.065f),
                        0.50f to Color.Transparent,
                        1.00f to Color.Transparent
                    ),
                    start = Offset(-w * 0.1f + shiftX, 0f),
                    end = Offset(w * 0.9f + shiftX, h * 0.85f)
                )
                drawRect(brush = satin)
            }

            CardTexture.CARBON -> {
                // Trama diagonal 2x2 autêntica de fibra de carbono esportiva envernizada (mantém o pretão profundo!)
                val cell = 14f
                val weaveAlpha = if (isLightSurface) 0.04f else 0.036f
                val shadowAlpha = if (isLightSurface) 0.02f else 0.30f
                var y = 0f
                var row = 0
                while (y < h) {
                    var x = if (row % 2 == 0) 0f else cell * 0.5f
                    while (x < w) {
                        // Filamento brilhante curto
                        drawRect(
                            color = baseColor.copy(alpha = weaveAlpha),
                            topLeft = Offset(x, y),
                            size = Size(cell * 0.46f, cell * 0.24f)
                        )
                        // Sombra de profundidade logo abaixo do filamento
                        if (!isLightSurface) {
                            drawRect(
                                color = Color.Black.copy(alpha = shadowAlpha),
                                topLeft = Offset(x, y + cell * 0.24f),
                                size = Size(cell * 0.46f, cell * 0.24f)
                            )
                        }
                        x += cell
                    }
                    y += cell * 0.48f
                    row++
                }
                // Verniz diagonal sutil por cima da fibra de carbono
                val clearCoat = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.34f to Color.Transparent,
                        0.48f to baseColor.copy(alpha = if (isLightSurface) 0.05f else 0.075f),
                        0.60f to Color.Transparent,
                        1.00f to Color.Transparent
                    ),
                    start = Offset(shiftX, shiftY),
                    end = Offset(w + shiftX, h * 0.9f + shiftY)
                )
                drawRect(brush = clearCoat)
            }

            CardTexture.BRUSHED_METAL -> {
                // Metal Black: aço escovado fino + brilho metálico anisotrópico que desliza na inclinação
                var y = 0f
                var idx = 0
                while (y < h) {
                    val lineAlpha = when (idx % 4) {
                        0 -> if (isLightSurface) 0.032f else 0.042f
                        1 -> if (isLightSurface) 0.012f else 0.015f
                        2 -> if (isLightSurface) 0.024f else 0.030f
                        else -> if (isLightSurface) 0.008f else 0.010f
                    }
                    drawLine(
                        color = baseColor.copy(alpha = lineAlpha),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.0f
                    )
                    y += 3.2f
                    idx++
                }
                // Faixa metálica diagonal característica de cartão de metal anodizado
                val metalSheen = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.18f to baseColor.copy(alpha = if (isLightSurface) 0.04f else 0.045f),
                        0.36f to Color.Transparent,
                        0.52f to baseColor.copy(alpha = if (isLightSurface) 0.09f else 0.115f),
                        0.64f to Color.Transparent,
                        0.82f to accent.copy(alpha = if (isLightSurface) 0.04f else 0.055f),
                        1.00f to Color.Transparent
                    ),
                    start = Offset(-w * 0.1f + shiftX, 0f),
                    end = Offset(w * 1.1f + shiftX, h)
                )
                drawRect(brush = metalSheen)
            }

            CardTexture.TOPOGRAPHIC -> {
                val lineColor = accent.copy(alpha = if (isLightSurface) 0.11f else 0.12f)
                val stroke = Stroke(width = 1.35f)
                for (i in 1..6) {
                    val radius = w * (0.28f + i * 0.14f)
                    drawCircle(
                        color = lineColor,
                        radius = radius,
                        center = Offset(w * 0.92f, h * 0.88f),
                        style = stroke
                    )
                }
                for (i in 1..3) {
                    val radius = w * (0.18f + i * 0.12f)
                    drawCircle(
                        color = baseColor.copy(alpha = 0.04f),
                        radius = radius,
                        center = Offset(w * 0.08f, h * 0.12f),
                        style = stroke
                    )
                }
            }

            CardTexture.OBSIDIAN_MATTE -> {
                // Preto Fosco aveludado limpo — apenas micro profundidade sutil na base
                if (!isLightSurface) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.02f), Color.Transparent, Color.Black.copy(alpha = 0.25f))
                        )
                    )
                }
            }
        }
    }
}

private fun DrawScope.buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    return Path().apply {
        for (i in 0 until 10) {
            val angle = Math.toRadians((-90 + i * 36).toDouble())
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
