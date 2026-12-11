package com.avalierapido.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.model.CardPreset
import com.avalierapido.app.model.CardPresets
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianDivider
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianSurfaceElevated
import com.avalierapido.app.ui.theme.ObsidianTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickPresetsSheet(
    onDismiss: () -> Unit,
    onSelectPreset: (SmartCard) -> Unit,
    onOpenTeamImport: () -> Unit
) {
    val accent = LocalAppAccent.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF08090C),
        contentColor = Color(0xFFF8FAFC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Novo cartão",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Escolha um modelo pronto — você personaliza tudo em seguida.",
                fontSize = 13.sp,
                color = ObsidianTextMuted
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(CardPresets.templates) { preset ->
                    PresetRow(
                        preset = preset,
                        onClick = { onSelectPreset(preset.create()) }
                    )
                }

                item {
                    HorizontalDivider(
                        color = ObsidianDivider,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(ObsidianSurface)
                            .border(1.dp, accent.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenTeamImport)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(accent.primary.copy(alpha = 0.14f))
                                .border(1.dp, accent.primary.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GroupAdd,
                                contentDescription = null,
                                tint = accent.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Importar cartão da equipe",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "Cole o código enviado pelo WhatsApp da empresa",
                                fontSize = 12.sp,
                                color = ObsidianTextMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = accent.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetRow(
    preset: CardPreset,
    onClick: () -> Unit
) {
    val accent = Color(preset.theme.accentColor)
    val badgeBrush = Brush.linearGradient(
        colors = listOf(Color(preset.theme.startColor), Color(preset.theme.endColor))
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurfaceElevated)
            .border(1.dp, ObsidianDivider, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(badgeBrush)
                .border(1.dp, accent.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = preset.icon.toVector(),
                contentDescription = null,
                tint = if (preset.theme.isLightSurface) Color(0xFF1E293B) else accent,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = preset.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = preset.description,
                fontSize = 12.sp,
                color = ObsidianTextMuted
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF525661)
        )
    }
}
