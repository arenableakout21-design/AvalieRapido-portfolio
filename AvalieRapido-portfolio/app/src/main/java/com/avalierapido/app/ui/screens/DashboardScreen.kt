package com.avalierapido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.data.DailyTapPoint
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.ui.icons.CustomCardBadgeIcon
import com.avalierapido.app.ui.icons.NfcWavesCustomIcon
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianDivider
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianSurfaceElevated
import com.avalierapido.app.ui.theme.ObsidianTextMuted
import com.avalierapido.app.ui.theme.glassBorderBrush

@Composable
fun DashboardScreen(
    cards: List<SmartCard>,
    last7Days: List<DailyTapPoint>,
    monthlyGoal: Int,
    onChangeGoal: (Int) -> Unit,
    onResetCounts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalAppAccent.current
    val totalTaps = cards.sumOf { it.nfcTapCount }
    val todayTaps = last7Days.lastOrNull()?.count ?: 0
    val weekTaps = last7Days.sumOf { it.count }
    val maxDay = last7Days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
    val goalProgress = (totalTaps.toFloat() / monthlyGoal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val maxCardTap = cards.maxOfOrNull { it.nfcTapCount }?.coerceAtLeast(1) ?: 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Desempenho",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = "Acompanhe as aproximações NFC dos seus cartões",
                color = ObsidianTextMuted,
                fontSize = 13.sp
            )
        }

        // Card Hero KPI estilo Banco Black OLED
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(1.dp, glassBorderBrush(accent.primary, highlighted = true), RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TOTAL DE APROXIMAÇÕES NFC",
                        color = ObsidianTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$totalTaps",
                        color = accent.primary,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(accent.primary.copy(alpha = 0.14f))
                        .border(1.dp, accent.primary.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    NfcWavesCustomIcon(tint = accent.primary, modifier = Modifier.size(26.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniKpiPill(
                    label = "Hoje",
                    value = "$todayTaps",
                    accent = Color(0xFF11C76F),
                    modifier = Modifier.weight(1f)
                )
                MiniKpiPill(
                    label = "7 dias",
                    value = "$weekTaps",
                    accent = Color.White,
                    modifier = Modifier.weight(1f)
                )
                MiniKpiPill(
                    label = "Cartões",
                    value = "${cards.size}",
                    accent = accent.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Meta mensal editável
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Meta: $totalTaps / $monthlyGoal leituras",
                        color = Color(0xFFE5E7EB),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallRoundAdjustButton(Icons.Rounded.Remove) {
                            onChangeGoal((monthlyGoal - 10).coerceAtLeast(10))
                        }
                        SmallRoundAdjustButton(Icons.Rounded.Add) {
                            onChangeGoal(monthlyGoal + 10)
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { goalProgress },
                    color = accent.primary,
                    trackColor = ObsidianDivider,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        // Gráfico de barras dos últimos 7 dias (OLED Carvão + cor assinatura no dia atual)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Atividade nos últimos 7 dias",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                last7Days.forEachIndexed { idx, point ->
                    val isToday = idx == last7Days.lastIndex
                    val barRatio = if (point.count == 0) 0.08f else (point.count.toFloat() / maxDay.toFloat()).coerceIn(0.14f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (point.count > 0) {
                            Text(
                                text = "${point.count}",
                                color = if (isToday) accent.primary else ObsidianTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height((84 * barRatio).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    if (isToday) Brush.verticalGradient(listOf(accent.primaryLight, accent.primaryDeep))
                                    else Brush.verticalGradient(listOf(Color(0xFF4B4F5E), Color(0xFF23252E)))
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = point.shortLabel,
                            color = if (isToday) Color.White else Color(0xFF6B707D),
                            fontSize = 10.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Ranking por cartão
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Desempenho por cartão",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            if (cards.isEmpty()) {
                Text(
                    text = "Crie seu primeiro cartão na Carteira para acompanhar cada aproximação NFC por aqui.",
                    color = ObsidianTextMuted,
                    fontSize = 13.sp
                )
            } else {
                cards.sortedByDescending { it.nfcTapCount }.forEach { card ->
                    val cardColor = Color(card.theme.accentColor)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CustomCardBadgeIcon(
                                icon = card.icon,
                                accent = cardColor,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = card.title,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${card.nfcTapCount} NFC",
                                color = cardColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { card.nfcTapCount.toFloat() / maxCardTap.toFloat() },
                            color = cardColor,
                            trackColor = ObsidianDivider,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        if (totalTaps > 0) {
            TextButton(
                onClick = onResetCounts,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = Color(0xFFF87171),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Zerar estatísticas", color = Color(0xFFF87171), fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(92.dp))
    }
}

@Composable
private fun MiniKpiPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0B0E))
            .border(1.dp, ObsidianDivider, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, color = accent, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = ObsidianTextMuted, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun SmallRoundAdjustButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(Color(0xFF1E2029))
            .border(0.7.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}
