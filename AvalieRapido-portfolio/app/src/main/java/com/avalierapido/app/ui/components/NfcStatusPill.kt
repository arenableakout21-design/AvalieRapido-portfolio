package com.avalierapido.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class NfcHardwareState {
    ENABLED,
    DISABLED,
    UNSUPPORTED
}

enum class NfcPresentationMode {
    /** Menu / Carteira: hardware NFC ok, mas emissão pausada até maximizar o cartão. */
    STANDBY,
    /** Cartão maximizado de frente: emissão NFC HCE ativa agora. */
    BROADCASTING,
    /** Cartão maximizado no verso QR: somente QR Code, NFC pausado. */
    QR_ONLY,
    /** Cartão maximizado sem link cadastrado: NFC bloqueado até colar a URL. */
    MISSING_LINK
}

@Composable
fun NfcStatusPill(
    state: NfcHardwareState,
    justTransferred: Boolean,
    onOpenNfcSettings: () -> Unit,
    mode: NfcPresentationMode = NfcPresentationMode.STANDBY,
    onConfigureMissingLink: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isActivelyBroadcasting =
        state == NfcHardwareState.ENABLED && mode == NfcPresentationMode.BROADCASTING

    val pulseTransition = rememberInfiniteTransition(label = "nfc_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            mode == NfcPresentationMode.MISSING_LINK -> Color(0xFF78350F).copy(alpha = 0.85f)
            justTransferred -> Color(0xFF065F46)
            mode == NfcPresentationMode.QR_ONLY -> Color(0xFF15161C).copy(alpha = 0.90f)
            isActivelyBroadcasting -> Color(0xFF064E3B).copy(alpha = 0.78f)
            state == NfcHardwareState.ENABLED -> Color(0xFF15161C).copy(alpha = 0.90f)
            state == NfcHardwareState.DISABLED -> Color(0xFF78350F).copy(alpha = 0.78f)
            else -> Color(0xFF15161C).copy(alpha = 0.88f)
        },
        label = "pill_bg"
    )

    val borderColor = when {
        mode == NfcPresentationMode.MISSING_LINK -> Color(0xFFF59E0B).copy(alpha = 0.75f)
        justTransferred -> Color(0xFF34D399)
        mode == NfcPresentationMode.QR_ONLY -> Color.White.copy(alpha = 0.16f)
        isActivelyBroadcasting -> Color(0xFF10B981).copy(alpha = 0.65f)
        state == NfcHardwareState.ENABLED -> Color.White.copy(alpha = 0.16f)
        state == NfcHardwareState.DISABLED -> Color(0xFFF59E0B).copy(alpha = 0.65f)
        else -> Color.White.copy(alpha = 0.14f)
    }

    val contentColor = when {
        mode == NfcPresentationMode.MISSING_LINK -> Color(0xFFFDE68A)
        justTransferred -> Color(0xFFD1FAE5)
        mode == NfcPresentationMode.QR_ONLY -> Color(0xFFE5E7EB)
        isActivelyBroadcasting -> Color(0xFF6EE7B7)
        state == NfcHardwareState.ENABLED -> Color(0xFFD1D5DB)
        state == NfcHardwareState.DISABLED -> Color(0xFFFDE68A)
        else -> Color(0xFFCBD5E1)
    }

    val label = when {
        mode == NfcPresentationMode.MISSING_LINK -> "Sem link • Editar"
        justTransferred -> "Link enviado via NFC!"
        mode == NfcPresentationMode.QR_ONLY -> "QR • NFC pausado"
        isActivelyBroadcasting -> "NFC ativo"
        state == NfcHardwareState.ENABLED -> "NFC pronto"
        state == NfcHardwareState.DISABLED -> "NFC desligado"
        else -> "Modo QR Code"
    }

    val clickableModifier = when {
        mode == NfcPresentationMode.MISSING_LINK && onConfigureMissingLink != null ->
            Modifier.clickable { onConfigureMissingLink() }
        state == NfcHardwareState.DISABLED && mode != NfcPresentationMode.QR_ONLY ->
            Modifier.clickable { onOpenNfcSettings() }
        else -> Modifier
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .then(clickableModifier)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        when {
            mode == NfcPresentationMode.MISSING_LINK -> {
                Icon(
                    imageVector = Icons.Rounded.LinkOff,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
            }

            justTransferred -> {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(16.dp)
                )
            }

            mode == NfcPresentationMode.QR_ONLY -> {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
            }

            isActivelyBroadcasting -> {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(Color(0xFF34D399))
                )
                Icon(
                    imageVector = Icons.Rounded.Contactless,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
            }

            state == NfcHardwareState.ENABLED -> {
                Icon(
                    imageVector = Icons.Rounded.Contactless,
                    contentDescription = null,
                    tint = Color(0xFF11C76F),
                    modifier = Modifier.size(15.dp)
                )
            }

            state == NfcHardwareState.DISABLED -> {
                Icon(
                    imageVector = Icons.Rounded.Contactless,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
            }

            else -> {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Text(
            text = label,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
