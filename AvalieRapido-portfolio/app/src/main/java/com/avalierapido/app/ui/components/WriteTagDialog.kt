package com.avalierapido.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.nfc.TagWriteResult
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianTextMuted

@Composable
fun WriteTagDialog(
    card: SmartCard,
    result: TagWriteResult?,
    onResetResult: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalAppAccent.current
    val pulse = rememberInfiniteTransition(label = "write_tag_pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = when (result) {
                    is TagWriteResult.Success -> "Tag gravada!"
                    is TagWriteResult.Error -> "Não foi possível gravar"
                    null -> "Gravar em cartão/tag NFC"
                },
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (result) {
                    is TagWriteResult.Success -> {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF064E3B))
                                .border(2.dp, Color(0xFF34D399), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Text(
                            text = "O link de \"${card.title}\" foi gravado na tag física! Já pode testar aproximando qualquer celular (Android ou iPhone).",
                            color = Color(0xFFD1D5DB),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    is TagWriteResult.Error -> {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF450A0A))
                                .border(2.dp, Color(0xFFF87171), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Text(
                            text = result.message,
                            color = Color(0xFFFECACA),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    null -> {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .scale(scale)
                                .clip(CircleShape)
                                .background(accent.primary.copy(alpha = 0.14f))
                                .border(2.dp, accent.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Contactless,
                                contentDescription = null,
                                tint = accent.primary,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        Text(
                            text = "Encoste o adesivo ou cartão NFC físico (NTAG213 / NTAG215) nas costas do celular e segure por 1 segundo.",
                            color = Color(0xFFD1D5DB),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Cartão: ${card.title}",
                            color = ObsidianTextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (result is TagWriteResult.Error) {
                Button(
                    onClick = onResetResult,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent.primary,
                        contentColor = accent.onPrimary
                    )
                ) {
                    Text("Tentar de novo", fontWeight = FontWeight.Bold)
                }
            } else if (result is TagWriteResult.Success) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) {
                    Text("Concluir", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (result is TagWriteResult.Success) onResetResult() else onDismiss()
                }
            ) {
                Text(
                    text = if (result is TagWriteResult.Success) "Gravar outra" else "Cancelar",
                    color = ObsidianTextMuted
                )
            }
        }
    )
}
