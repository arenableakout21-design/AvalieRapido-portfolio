package com.avalierapido.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.data.LogoProcessor
import com.avalierapido.app.model.CardTexture
import com.avalierapido.app.model.CardTheme
import com.avalierapido.app.model.LogoStyle
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.nfc.NdefMessageBuilder
import com.avalierapido.app.qr.QrCodeGenerator
import com.avalierapido.app.ui.icons.AvalieEmblemIcon
import com.avalierapido.app.ui.icons.CardTextureOverlay
import com.avalierapido.app.ui.icons.CustomCardBadgeIcon
import com.avalierapido.app.ui.icons.MetallicSmartChip
import com.avalierapido.app.ui.icons.NfcWavesCustomIcon
import com.avalierapido.app.ui.theme.LocalAppAccent
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Superfície física unificada do cartão — usada tanto na FRENTE quanto no VERSO QR
 * para garantir que o acabamento (Black Piano, Carbono, Metal Black, Fosco...) e o brilho
 * sejam 100% idênticos nos dois lados ao virar o cartão!
 */
@Composable
fun BlackCardSurfaceShell(
    card: SmartCard,
    tilt: CardTilt,
    cornerRadius: Dp,
    shadowElevation: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isLight = card.theme.isLightSurface
    val accent = Color(card.theme.accentColor)
    val shape = RoundedCornerShape(cornerRadius)

    val bgGradient = Brush.linearGradient(
        colors = listOf(Color(card.theme.startColor), Color(card.theme.endColor)),
        start = Offset(0f, 0f),
        end = Offset(780f, 1180f)
    )

    val borderBrush = if (isLight) {
        Brush.linearGradient(listOf(Color(0xFFCBD5E1), Color(0xFFE2E8F0)))
    } else if (card.theme == CardTheme.PRISM_BLACK) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF38BDF8).copy(alpha = 0.45f),
                Color(0xFFC084FC).copy(alpha = 0.32f),
                Color(0xFFF5B82E).copy(alpha = 0.36f)
            ),
            start = Offset(90f - tilt.x * 260f, 0f),
            end = Offset(740f + tilt.x * 260f, 1080f)
        )
    } else {
        val topHighlight = when (card.texture) {
            CardTexture.PIANO_GLOSS -> Color.White.copy(alpha = 0.42f)
            CardTexture.EPIC_GEOMETRIC -> accent.copy(alpha = 0.46f)
            CardTexture.BRUSHED_METAL -> Color.White.copy(alpha = 0.36f)
            CardTexture.CARBON -> Color.White.copy(alpha = 0.28f)
            CardTexture.TOPOGRAPHIC -> accent.copy(alpha = 0.34f)
            CardTexture.OBSIDIAN_MATTE -> Color.White.copy(alpha = 0.16f)
        }
        Brush.linearGradient(
            colors = listOf(
                topHighlight,
                Color.White.copy(alpha = 0.06f),
                accent.copy(alpha = if (card.texture == CardTexture.OBSIDIAN_MATTE) 0.16f else 0.36f)
            ),
            start = Offset(110f - tilt.x * 240f, 0f),
            end = Offset(720f + tilt.x * 240f, 1080f)
        )
    }

    Box(
        modifier = modifier
            .shadow(shadowElevation, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(bgGradient)
            .border(1.15.dp, borderBrush, shape)
    ) {
        CardTextureOverlay(
            texture = card.texture,
            isLightSurface = isLight,
            accent = accent,
            tiltX = tilt.x,
            tiltY = tilt.y,
            modifier = Modifier.fillMaxSize()
        )

        // Reflexo holográfico prismático exclusivo do tema Black Prisma
        if (card.theme == CardTheme.PRISM_BLACK) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0.00f to Color.Transparent,
                                0.24f to Color(0xFF38BDF8).copy(alpha = 0.09f),
                                0.48f to Color(0xFFC084FC).copy(alpha = 0.11f),
                                0.70f to Color(0xFFF5B82E).copy(alpha = 0.07f),
                                1.00f to Color.Transparent
                            ),
                            start = Offset(-160f - tilt.x * 340f, -80f + (tilt.y - 0.5f) * 200f),
                            end = Offset(760f - tilt.x * 340f, 980f + (tilt.y - 0.5f) * 200f)
                        )
                    )
            )
        }

        // Reflexo especular frio sutil que acompanha a inclinação (mais controlado no Fosco, vivo no Piano/Metal)
        if (!isLight && card.texture != CardTexture.OBSIDIAN_MATTE) {
            val glintAlpha = when (card.texture) {
                CardTexture.PIANO_GLOSS -> 0.115f
                CardTexture.EPIC_GEOMETRIC -> 0.095f
                CardTexture.BRUSHED_METAL -> 0.095f
                CardTexture.CARBON -> 0.075f
                else -> 0.065f
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = glintAlpha),
                                Color.Transparent
                            ),
                            center = Offset(390f - tilt.x * 320f, 220f + (tilt.y - 0.5f) * 260f),
                            radius = 560f
                        )
                    )
            )
        }

        content()
    }
}

/**
 * Palco de fundo em Motion (Ambient Lighting animado 60fps) atrás do cartão aberto.
 * Contrasta suavemente com o cartão All Black / Metal Black, fazendo o cartão flutuar em 3D!
 */
@Composable
fun AmbientMotionStageBackground(
    card: SmartCard,
    tilt: CardTilt,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "ambient_motion_stage")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbital_phase"
    )
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_drift"
    )

    // Paleta atmosférica que contrasta e valoriza cada estilo de cartão (OLED Obsidian neutro!)
    val (orbPrimary, orbSecondary, rimHalo) = remember(card.theme) {
        when (card.theme) {
            CardTheme.CARBON_BLACK -> Triple(
                Color(0xFF94A3B8), // Platina neutra sofisticada (sem azulão!)
                Color(0xFF3F3F46), // Grafite profundo
                Color(0xFFE5E7EB)
            )
            CardTheme.EPIC_BLACK -> Triple(
                Color(0xFF11C76F), // Assinatura Esmeralda PicPay Epic
                Color(0xFF065F46),
                Color(0xFFA7F3D0)
            )
            CardTheme.REVOLUT_ULTRA -> Triple(
                Color(0xFFE2E8F0), // Platina Revolut Ultra
                Color(0xFF64748B),
                Color(0xFFFFFFFF)
            )
            CardTheme.INTER_WIN -> Triple(
                Color(0xFFFF7A00), // Âmbar Inter Win
                Color(0xFF7C2D12),
                Color(0xFFFED7AA)
            )
            CardTheme.PRISM_BLACK -> Triple(
                Color(0xFF38BDF8), // Prisma ciano + violeta
                Color(0xFFC084FC),
                Color(0xFFE0F2FE)
            )
            CardTheme.MIDNIGHT_GOLD -> Triple(
                Color(0xFFF5B82E),
                Color(0xFF92400E),
                Color(0xFFFDE68A)
            )
            CardTheme.ULTRAVIOLET, CardTheme.NEON_PURPLE -> Triple(
                Color(0xFFA855F7),
                Color(0xFFEC4899),
                Color(0xFFE9D5FF)
            )
            CardTheme.EMERALD -> Triple(
                Color(0xFF10B981),
                Color(0xFF0EA5E9),
                Color(0xFFA7F3D0)
            )
            CardTheme.RUBY -> Triple(
                Color(0xFFF43F5E),
                Color(0xFF9F1239),
                Color(0xFFFECDD3)
            )
            CardTheme.SUNSET -> Triple(
                Color(0xFFFF6A00),
                Color(0xFFEA580C),
                Color(0xFFFED7AA)
            )
            CardTheme.ROYAL_BLUE -> Triple(
                Color(0xFF3B82F6),
                Color(0xFF06B6D4),
                Color(0xFFBFDBFE)
            )
            CardTheme.ROSE_GOLD -> Triple(
                Color(0xFFF2B8A2),
                Color(0xFFBE185D),
                Color(0xFFFCE7F3)
            )
            CardTheme.GRAPHITE, CardTheme.CLEAN_WHITE -> Triple(
                Color(0xFF71717A),
                Color(0xFFA1A1AA),
                Color(0xFFF4F4F5)
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Base OLED Obsidian neutra (carvão escuro puro — zero azul-marinho!)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0C0D10),
                    Color(0xFF050507),
                    Color(0xFF090A0D)
                )
            )
        )

        // 2. Orbe Aurora 1 (topo-esquerda em órbita lenta + parallax do giroscópio)
        val orb1Center = Offset(
            x = w * (0.22f + 0.16f * cos(phase)) - tilt.x * w * 0.08f,
            y = h * (0.20f + 0.09f * sin(phase)) + (tilt.y - 0.5f) * h * 0.06f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbPrimary.copy(alpha = 0.24f), orbPrimary.copy(alpha = 0.05f), Color.Transparent),
                center = orb1Center,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = orb1Center
        )

        // 3. Orbe Aurora 2 (base-direita em contra-órbita suave)
        val orb2Center = Offset(
            x = w * (0.78f + 0.15f * sin(phase * 0.85f)) + tilt.x * w * 0.07f,
            y = h * (0.76f + 0.10f * cos(phase * 0.85f)) - (tilt.y - 0.5f) * h * 0.05f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbSecondary.copy(alpha = 0.22f), orbSecondary.copy(alpha = 0.04f), Color.Transparent),
                center = orb2Center,
                radius = w * 0.82f
            ),
            radius = w * 0.82f,
            center = orb2Center
        )

        // 4. Halo suave central logo atrás do cartão (recorta a silhueta Black em 3D!)
        val haloCenter = Offset(w * 0.5f - tilt.x * 24f, h * 0.49f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    rimHalo.copy(alpha = 0.13f + 0.04f * drift),
                    orbPrimary.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = haloCenter,
                radius = w * 0.64f
            ),
            radius = w * 0.64f,
            center = haloCenter
        )

        // 5. Feixe de luz diagonal atmosférico deslizando lentamente no palco
        val beamOffset = (drift - 0.5f) * w * 0.55f
        drawRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.00f to Color.Transparent,
                    0.38f to Color.Transparent,
                    0.50f to rimHalo.copy(alpha = 0.045f),
                    0.62f to Color.Transparent,
                    1.00f to Color.Transparent
                ),
                start = Offset(beamOffset, 0f),
                end = Offset(w + beamOffset, h)
            )
        )

        // 6. Micro-partículas sutis em deriva lenta (efeito motion de estúdio)
        for (i in 0 until 14) {
            val seed = i * 1.37f
            val px = ((sin(seed * 3.1f + phase * 0.35f) * 0.5f + 0.5f) * w)
            val py = ((cos(seed * 2.3f - phase * 0.28f) * 0.5f + 0.5f) * h)
            val radius = if (i % 3 == 0) 2.2f else 1.3f
            val alpha = 0.08f + 0.10f * (0.5f + 0.5f * sin(phase * 1.5f + seed))
            drawCircle(
                color = rimHalo.copy(alpha = alpha),
                radius = radius,
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Cartão Black compacto na Carteira (proporção horizontal estilo Google Wallet / cartão bancário).
 * Ao clicar nele, abre a visão expandida em pé (cartão físico vertical Black).
 */
@Composable
fun WalletStealthCard(
    card: SmartCard,
    nfcEnabled: Boolean,
    tilt: CardTilt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = card.theme.isLightSurface
    val primaryText = if (isLight) Color(0xFF0B1120) else Color.White
    val secondaryText = if (isLight) Color(0xFF475569) else Color(0xFF9CA3AF)
    val accent = Color(card.theme.accentColor)

    val logoBitmap = remember(card.logoPath, card.logoStyle, isLight, card.theme.accentColor) {
        LogoProcessor.loadLogoBitmap(card.logoPath, card.logoStyle, isLight, card.theme.accentColor.toInt())?.asImageBitmap()
    }

    BlackCardSurfaceShell(
        card = card,
        tilt = tilt,
        cornerRadius = 22.dp,
        shadowElevation = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.586f)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Topo limpo: só logo/emblema à esquerda e ondas NFC discretas à direita
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (logoBitmap != null) {
                    StyledCardLogo(
                        bitmap = logoBitmap,
                        style = card.logoStyle,
                        compact = true
                    )
                } else {
                    CustomCardBadgeIcon(
                        icon = card.icon,
                        accent = accent,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (card.showChip) {
                        MetallicSmartChip(
                            accent = if (card.theme.id == "midnight_gold") Color(0xFFF5B82E) else Color(0xFFCBD5E1),
                            isLightSurface = isLight,
                            modifier = Modifier.size(width = 34.dp, height = 24.dp)
                        )
                    }
                    NfcWavesCustomIcon(
                        tint = if (nfcEnabled) accent.copy(alpha = 0.85f) else secondaryText.copy(alpha = 0.35f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Base minimalista: 5 estrelas discretas acima + nome + subtítulo em largura total (zero corte!)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (card.showStars) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        repeat(5) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFF5B82E),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        if (card.ratingScore.isNotBlank()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = card.ratingScore,
                                color = primaryText.copy(alpha = 0.88f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = card.title.ifBlank { "Avalie nossa empresa" },
                    color = primaryText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = card.subtitle.ifBlank { card.badgeLabel },
                    color = secondaryText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Verso QR compacto (proporção horizontal) usado no Preview ao vivo do Editor
 * para mostrar em tempo real que a frente E o verso compartilham o mesmo estilo!
 */
@Composable
fun WalletStealthCardBackQr(
    card: SmartCard,
    tilt: CardTilt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = card.theme.isLightSurface
    val primaryText = if (isLight) Color(0xFF0B1120) else Color.White
    val secondaryText = if (isLight) Color(0xFF475569) else Color(0xFF9CA3AF)
    val qrBitmap = remember(card.url) {
        QrCodeGenerator.generateBitmap(card.url, sizePx = 420)
    }

    BlackCardSurfaceShell(
        card = card,
        tilt = tilt,
        cornerRadius = 22.dp,
        shadowElevation = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.586f)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "VERSO QR CODE",
                    color = secondaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = card.title.ifBlank { "Avalie nossa empresa" },
                    color = primaryText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${card.theme.label} • ${card.texture.label}",
                    color = secondaryText,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier.size(116.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = "Sem link",
                            color = Color(0xFF475569),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * MODO CARTÃO BLACK EM PÉ (VERTICAL EM TELA CHEIA — IGUAL CARTÃO FÍSICO REAL!)
 *
 * 1º clique na Carteira → expande com animação spring em formato de cartão Black vertical sobre palco Motion.
 * 2º clique no cartão aberto → dá FLIP 3D (180°) revelando o verso com o MESMO estilo/textura + QR Code!
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpandedVerticalBlackCardOverlay(
    card: SmartCard,
    isFlippedToQr: Boolean,
    nfcState: NfcHardwareState,
    justTransferred: Boolean,
    clientLockMode: Boolean,
    highBrightnessMode: Boolean,
    tilt: CardTilt,
    onFlipToggle: () -> Unit,
    onToggleClientLock: (Boolean) -> Unit,
    onClientLockHint: () -> Unit,
    onToggleBrightnessMode: () -> Unit,
    onOpenNfcSettings: () -> Unit,
    onConfigureMissingLink: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = !clientLockMode) {
        onDismiss()
    }

    val enterScale = remember { Animatable(0.84f) }
    val enterAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            enterScale.animateTo(
                1f,
                spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            enterAlpha.animateTo(1f, tween(220))
        }
    }

    val appAccent = LocalAppAccent.current
    val flipAngle by animateFloatAsState(
        targetValue = if (isFlippedToQr) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessLow
        ),
        label = "vertical_card_flip"
    )
    val showingBack = flipAngle > 90f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(enterAlpha.value)
    ) {
        // Fundo em Motion com luz ambiente viva que contrasta e destaca o cartão Black
        AmbientMotionStageBackground(
            card = card,
            tilt = tilt,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Barra superior minimalista em foco total
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val hasLink = card.url.isNotBlank()
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    NfcStatusPill(
                        state = nfcState,
                        justTransferred = justTransferred && !isFlippedToQr && hasLink,
                        mode = when {
                            !hasLink -> NfcPresentationMode.MISSING_LINK
                            isFlippedToQr -> NfcPresentationMode.QR_ONLY
                            else -> NfcPresentationMode.BROADCASTING
                        },
                        onOpenNfcSettings = onOpenNfcSettings,
                        onConfigureMissingLink = if (!clientLockMode) onConfigureMissingLink else null
                    )
                }

                if (clientLockMode) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0E0F13).copy(alpha = 0.88f))
                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(50))
                            .combinedClickable(
                                onClick = onClientLockHint,
                                onLongClick = { onToggleClientLock(false) }
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Segure para destravar",
                            tint = appAccent.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Segure p/ sair",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0E0F13).copy(alpha = 0.85f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .clickable { onToggleClientLock(true) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = "Travar Modo Cliente",
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (highBrightnessMode) appAccent.primary.copy(alpha = 0.20f)
                                    else Color(0xFF0E0F13).copy(alpha = 0.85f)
                                )
                                .border(
                                    1.dp,
                                    if (highBrightnessMode) appAccent.primary else Color.White.copy(alpha = 0.14f),
                                    CircleShape
                                )
                                .clickable(onClick = onToggleBrightnessMode),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LightMode,
                                contentDescription = "Brilho máximo",
                                tint = if (highBrightnessMode) appAccent.primary else Color(0xFFCBD5E1),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0E0F13).copy(alpha = 0.85f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Fechar cartão",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // O CARTÃO BLACK VERTICAL GIGANTE (proporção real de cartão físico em pé: 54 x 85.6 mm ≈ 0.63)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                val maxH = maxHeight
                val maxW = maxWidth
                val cardW = minOf(maxW * 0.92f, maxH * 0.63f, 336.dp)
                val cardH = cardW / 0.63f

                Box(
                    modifier = Modifier
                        .size(width = cardW, height = cardH)
                        .scale(enterScale.value)
                        .graphicsLayer {
                            // Inclinação 3D física estilo Revolut Ultra / Apple Wallet reagindo ao giroscópio!
                            val tiltRotY = (tilt.x * 6.5f).coerceIn(-7f, 7f)
                            val tiltRotX = (-(tilt.y - 0.5f) * 6.5f).coerceIn(-6f, 6f)
                            rotationY = flipAngle + if (showingBack) -tiltRotY else tiltRotY
                            rotationX = tiltRotX
                            cameraDistance = 16f * density
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onFlipToggle
                        )
                ) {
                    if (!showingBack) {
                        VerticalPhysicalCardFront(
                            card = card,
                            nfcEnabled = nfcState == NfcHardwareState.ENABLED && card.url.isNotBlank(),
                            justTransferred = justTransferred,
                            tilt = tilt,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        VerticalPhysicalCardBackQr(
                            card = card,
                            tilt = tilt,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                        )
                    }
                }
            }

            // Rodapé discreto indicando o 2º clique (virar pro QR / voltar pro NFC)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF0E0F13).copy(alpha = 0.88f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .clickable(onClick = onFlipToggle)
                    .padding(horizontal = 18.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = null,
                    tint = if (isFlippedToQr) Color(0xFFE2E8F0) else Color(card.theme.accentColor),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isFlippedToQr) "Toque para voltar ao NFC"
                    else "Toque no cartão para virar p/ QR Code",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * FRENTE DO CARTÃO VERTICAL BLACK (usa a mesma BlackCardSurfaceShell do verso!)
 */
@Composable
private fun VerticalPhysicalCardFront(
    card: SmartCard,
    nfcEnabled: Boolean,
    justTransferred: Boolean,
    tilt: CardTilt,
    modifier: Modifier = Modifier
) {
    val isLight = card.theme.isLightSurface
    val primaryText = if (isLight) Color(0xFF0B1120) else Color.White
    val secondaryText = if (isLight) Color(0xFF475569) else Color(0xFF9CA3AF)
    val accent = Color(card.theme.accentColor)

    val logoBitmap = remember(card.logoPath, card.logoStyle, isLight, card.theme.accentColor) {
        LogoProcessor.loadLogoBitmap(card.logoPath, card.logoStyle, isLight, card.theme.accentColor.toInt())?.asImageBitmap()
    }

    val infinite = rememberInfiniteTransition(label = "vertical_nfc_sonar")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    BlackCardSurfaceShell(
        card = card,
        tilt = tilt,
        cornerRadius = 28.dp,
        shadowElevation = 32.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (card.showChip) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    MetallicSmartChip(
                        accent = if (card.theme.id == "midnight_gold") Color(0xFFF5B82E) else Color(0xFFCBD5E1),
                        isLightSurface = isLight,
                        modifier = Modifier.size(width = 40.dp, height = 29.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Centro minimalista de luxo: Logo HD + 5 estrelas + Nome limpo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (logoBitmap != null) {
                    StyledCardLogo(
                        bitmap = logoBitmap,
                        style = card.logoStyle,
                        compact = false
                    )
                } else {
                    CustomCardBadgeIcon(
                        icon = card.icon,
                        accent = accent,
                        modifier = Modifier.size(104.dp)
                    )
                }

                if (card.showStars) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(5) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFF5B82E),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        if (card.ratingScore.isNotBlank()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = card.ratingScore,
                                color = primaryText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Text(
                    text = card.title.ifBlank { "Avalie nossa empresa" },
                    color = primaryText,
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Base minimalista: apenas ondas NFC limpas pulsando
            val nfcColor = when {
                justTransferred -> Color(0xFF34D399)
                nfcEnabled -> accent.copy(alpha = 0.92f)
                else -> secondaryText.copy(alpha = 0.35f)
            }

            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                if (nfcEnabled || justTransferred) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension * (0.24f + 0.24f * pulse)
                        val a = (1f - pulse).coerceIn(0f, 1f) * 0.35f
                        drawCircle(color = nfcColor.copy(alpha = a), radius = r, style = Stroke(width = 1.6f))
                    }
                }
                if (justTransferred) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(26.dp)
                    )
                } else {
                    NfcWavesCustomIcon(tint = nfcColor, modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}

/**
 * VERSO DO CARTÃO VERTICAL BLACK — usa EXATAMENTE a mesma BlackCardSurfaceShell da frente!
 * Mesmo gradiente, mesma textura, mesmo brilho Piano/Metal/Carbono ao virar.
 */
@Composable
private fun VerticalPhysicalCardBackQr(
    card: SmartCard,
    tilt: CardTilt,
    modifier: Modifier = Modifier
) {
    val isLight = card.theme.isLightSurface
    val primaryText = if (isLight) Color(0xFF0B1120) else Color.White
    val secondaryText = if (isLight) Color(0xFF475569) else Color(0xFF9CA3AF)

    val qrBitmap = remember(card.url) {
        QrCodeGenerator.generateBitmap(card.url, sizePx = 760)
    }
    val displayUrl = remember(card.url) {
        NdefMessageBuilder.normalizeUrl(card.url)
            .removePrefix("https://")
            .removePrefix("http://")
            .removeSuffix("/")
    }

    BlackCardSurfaceShell(
        card = card,
        tilt = tilt,
        cornerRadius = 28.dp,
        shadowElevation = 32.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = card.title.ifBlank { "Avalie nossa empresa" },
                color = primaryText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                shadowElevation = 12.dp,
                modifier = Modifier.size(226.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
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
                            text = "Adicione seu link na edição",
                            color = Color(0xFF475569),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = displayUrl,
                    color = secondaryText,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AvalieEmblemIcon(
                        goldGradient = card.theme == CardTheme.MIDNIGHT_GOLD,
                        tint = if (isLight) primaryText else Color(card.theme.accentColor),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "AvalieAí",
                        color = primaryText.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Mini cartão da pilha "Seus Cartões" estilo Google Wallet.
 */
@Composable
fun WalletDeckCardRow(
    card: SmartCard,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(card.theme.accentColor)
    val isLight = card.theme.isLightSurface
    val primaryText = if (isLight) Color(0xFF0F172A) else Color.White
    val secondaryText = if (isLight) Color(0xFF475569) else Color(0xFF9CA3AF)
    val shape = RoundedCornerShape(18.dp)

    val logoBitmap = remember(card.logoPath, card.logoStyle, isLight, card.theme.accentColor) {
        LogoProcessor.loadLogoBitmap(card.logoPath, card.logoStyle, isLight, card.theme.accentColor.toInt())?.asImageBitmap()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(card.theme.startColor), Color(card.theme.endColor))
                )
            )
            .border(
                width = if (isActive) 1.4.dp else 1.dp,
                color = if (isActive) Color.White.copy(alpha = 0.35f) else Color(0xFF1F2633),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        CardTextureOverlay(
            texture = card.texture,
            isLightSurface = isLight,
            accent = accent,
            modifier = Modifier.matchParentSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (logoBitmap != null) {
                StyledCardLogo(
                    bitmap = logoBitmap,
                    style = card.logoStyle,
                    compact = true
                )
            } else {
                CustomCardBadgeIcon(
                    icon = card.icon,
                    accent = accent,
                    modifier = Modifier.size(36.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title,
                    color = primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = card.badgeLabel.ifBlank { card.subtitle },
                    color = secondaryText,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isActive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (isLight) 0.1f else 0.12f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ATIVO",
                        color = primaryText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.9.sp
                    )
                }
            } else {
                NfcWavesCustomIcon(
                    tint = accent.copy(alpha = 0.55f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Renderiza a logo otimizada respeitando o formato escolhido
 * (Sem fundo HD, Platina Black, Selo claro, Original ou Redonda).
 */
@Composable
fun StyledCardLogo(
    bitmap: androidx.compose.ui.graphics.ImageBitmap,
    style: LogoStyle,
    compact: Boolean
) {
    when (style) {
        LogoStyle.CIRCLE -> {
            val size = if (compact) 40.dp else 108.dp
            Image(
                bitmap = bitmap,
                contentDescription = "Logo da empresa",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .border(1.2.dp, Color.White.copy(alpha = 0.24f), CircleShape)
            )
        }

        LogoStyle.FREE_PILL -> {
            val padH = if (compact) 10.dp else 18.dp
            val padV = if (compact) 6.dp else 14.dp
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(if (compact) 12.dp else 20.dp))
                    .background(Color.White)
                    .padding(horizontal = padH, vertical = padV),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Logo da empresa",
                    contentScale = ContentScale.Fit,
                    modifier = if (compact) {
                        Modifier.width(96.dp).height(34.dp)
                    } else {
                        Modifier.width(196.dp).height(84.dp)
                    }
                )
            }
        }

        LogoStyle.FREE_TRANSPARENT,
        LogoStyle.MONO_PLATINUM,
        LogoStyle.MONO_GOLD,
        LogoStyle.MONO_THEME,
        LogoStyle.MONO_ROSE_GOLD,
        LogoStyle.MONO_STEALTH,
        LogoStyle.FREE_RAW -> {
            Image(
                bitmap = bitmap,
                contentDescription = "Logo da empresa",
                contentScale = ContentScale.Fit,
                alignment = if (compact) Alignment.CenterStart else Alignment.Center,
                modifier = if (compact) {
                    Modifier.width(118.dp).height(44.dp)
                } else {
                    Modifier.width(216.dp).height(108.dp)
                }
            )
        }
    }
}
