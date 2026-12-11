package com.avalierapido.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.nfc.NdefMessageBuilder
import com.avalierapido.app.qr.QrCodeGenerator

@Composable
fun SmartCardView(
    card: SmartCard,
    nfcEnabled: Boolean,
    tilt: CardTilt = CardTilt(),
    modifier: Modifier = Modifier
) {
    val isLight = card.theme.isLightSurface
    val primaryText = if (isLight) Color(0xFF0F172A) else Color.White
    val secondaryText = if (isLight) Color(0xFF475569) else Color.White.copy(alpha = 0.76f)
    val subtleSurface = if (isLight) Color(0xFF0F172A).copy(alpha = 0.06f) else Color.White.copy(alpha = 0.10f)
    val accent = Color(card.theme.accentColor)

    val qrBitmap = remember(card.url) {
        QrCodeGenerator.generateBitmap(card.url, sizePx = 760)
    }

    val logoBitmap = remember(card.logoPath) {
        card.logoPath?.let { path ->
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        }
    }

    val displayUrl = remember(card.url) {
        NdefMessageBuilder.normalizeUrl(card.url)
            .removePrefix("https://")
            .removePrefix("http://")
            .removeSuffix("/")
    }

    val nfcPulse = rememberInfiniteTransition(label = "card_nfc_wave")
    val waveAlpha by nfcPulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_alpha"
    )

    val cardShape = RoundedCornerShape(30.dp)
    val gradient = Brush.linearGradient(
        colors = listOf(Color(card.theme.startColor), Color(card.theme.endColor)),
        start = Offset(0f, 0f),
        end = Offset(900f, 1500f)
    )

    // Borda metálica com brilho que desloca suavemente com a inclinação
    val borderBrush = if (isLight) {
        Brush.linearGradient(listOf(Color(0xFFCBD5E1), Color(0xFFE2E8F0)))
    } else {
        Brush.linearGradient(
            colors = listOf(
                accent.copy(alpha = 0.48f),
                Color.White.copy(alpha = 0.12f),
                accent.copy(alpha = 0.22f)
            ),
            start = Offset(200f - tilt.x * 260f, 0f),
            end = Offset(700f + tilt.x * 260f, 1300f)
        )
    }

    // Reflexo metálico suave acompanhando o giroscópio (estilo cartão Black)
    val sheenCenterX = 480f - tilt.x * 380f
    val sheenCenterY = 260f + (tilt.y - 0.5f) * 320f

    Box(
        modifier = modifier
            .shadow(elevation = 24.dp, shape = cardShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(cardShape)
            .background(gradient)
            .border(1.2.dp, borderBrush, cardShape)
    ) {
        // Reflexo especular metálico dinâmico
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (isLight) 0.08f else 0.20f),
                            Color.White.copy(alpha = if (isLight) 0.0f else 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(sheenCenterX, sheenCenterY),
                        radius = 720f
                    )
                )
        )

        // Faixa diagonal acetinada sutil
        if (!isLight) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.045f),
                                Color.Transparent
                            ),
                            start = Offset(0f - tilt.x * 220f, 200f),
                            end = Offset(900f - tilt.x * 220f, 900f)
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Cabeçalho: logo/ícone + etiqueta + ondas NFC
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (logoBitmap != null) {
                        Image(
                            bitmap = logoBitmap,
                            contentDescription = "Logo do card",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, accent.copy(alpha = 0.85f), CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(subtleSurface)
                                .border(1.dp, accent.copy(alpha = 0.48f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = card.icon.toVector(),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (card.badgeLabel.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(subtleSurface)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = card.badgeLabel.uppercase(),
                                color = if (isLight) accent else primaryText.copy(alpha = 0.92f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(subtleSurface)
                        .border(0.8.dp, accent.copy(alpha = if (nfcEnabled) 0.35f else 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = "NFC",
                        tint = if (nfcEnabled) accent else secondaryText.copy(alpha = 0.45f),
                        modifier = Modifier
                            .size(20.dp)
                            .alpha(if (nfcEnabled) waveAlpha else 0.5f)
                    )
                }
            }

            // Título, subtítulo e 5 estrelas opcionais
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.title.ifBlank { "Avalie nossa empresa" },
                    color = primaryText,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (card.subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.subtitle,
                        color = secondaryText,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (card.showStars) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // QR Code grande de alto contraste
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val qrContainerSize = minOf(maxWidth, maxHeight, 265.dp)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = if (isLight) 4.dp else 14.dp,
                    modifier = Modifier
                        .size(qrContainerSize)
                        .border(
                            width = 1.dp,
                            color = if (isLight) Color(0xFFE2E8F0) else Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(22.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "QR Code de ${card.title}",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .aspectRatio(1f)
                            )
                        } else {
                            Text(
                                text = "Configure um link",
                                color = Color(0xFF64748B),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Rodapé: instrução + domínio + contador discreto de leituras NFC
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (nfcEnabled) {
                        "Aproxime o celular (NFC) ou aponte a câmera"
                    } else {
                        "Aponte a câmera do celular para o QR Code"
                    },
                    color = primaryText.copy(alpha = 0.92f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = if (card.nfcTapCount > 0) 195.dp else 280.dp)
                            .clip(RoundedCornerShape(50))
                            .background(subtleSurface)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = displayUrl,
                            color = secondaryText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (card.nfcTapCount > 0) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(accent.copy(alpha = if (isLight) 0.14f else 0.16f))
                                .border(0.8.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(50))
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Contactless,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${card.nfcTapCount}",
                                color = if (isLight) accent else primaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
