package com.avalierapido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.model.CardTexture
import com.avalierapido.app.model.CardTheme
import com.avalierapido.app.model.LogoStyle
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.ui.components.CardTilt
import com.avalierapido.app.ui.components.WalletStealthCard
import com.avalierapido.app.ui.icons.CardTextureOverlay
import com.avalierapido.app.ui.icons.NfcWavesCustomIcon
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianDivider
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianSurfaceElevated
import com.avalierapido.app.ui.theme.ObsidianTextMuted
import com.avalierapido.app.ui.theme.glassBorderBrush

private data class LuxuryCardShowcase(
    val name: String,
    val tag: String,
    val theme: CardTheme,
    val texture: CardTexture
)

private val LUXURY_SHOWCASE = listOf(
    LuxuryCardShowcase("Epic Black", "EPIC", CardTheme.EPIC_BLACK, CardTexture.EPIC_GEOMETRIC),
    LuxuryCardShowcase("Black Piano", "PIANO", CardTheme.CARBON_BLACK, CardTexture.PIANO_GLOSS),
    LuxuryCardShowcase("Platina Ultra", "ULTRA", CardTheme.REVOLUT_ULTRA, CardTexture.BRUSHED_METAL),
    LuxuryCardShowcase("Black & Ouro", "GOLD", CardTheme.MIDNIGHT_GOLD, CardTexture.BRUSHED_METAL),
    LuxuryCardShowcase("Black Win", "WIN", CardTheme.INTER_WIN, CardTexture.EPIC_GEOMETRIC),
    LuxuryCardShowcase("Black Prisma", "PRISMA", CardTheme.PRISM_BLACK, CardTexture.PIANO_GLOSS),
    LuxuryCardShowcase("Ultravioleta", "UV", CardTheme.ULTRAVIOLET, CardTexture.PIANO_GLOSS),
    LuxuryCardShowcase("Carbono", "SPORT", CardTheme.CARBON_BLACK, CardTexture.CARBON)
)

@Composable
fun StudioScreen(
    activeCard: SmartCard?,
    nfcEnabled: Boolean,
    tilt: CardTilt,
    onUpdateActiveCard: (SmartCard) -> Unit,
    onPreviewCardExpanded: () -> Unit,
    onOpenFullEditor: () -> Unit,
    onCreateNewCard: () -> Unit,
    onExportPoster: () -> Unit,
    onWritePhysicalTag: () -> Unit,
    onShareToTeam: () -> Unit,
    onImportFromTeam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalAppAccent.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Estúdio Black",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = if (activeCard != null) "Escolha um modelo da coleção alta renda ou personalize nos detalhes"
                else "Crie seu primeiro cartão Black para destravar o estúdio",
                color = ObsidianTextMuted,
                fontSize = 13.sp
            )
        }

        if (activeCard == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                    .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Nenhum cartão criado ainda",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Crie seu cartão de avaliação Google, WhatsApp ou Instagram em 30 segundos.",
                    color = ObsidianTextMuted,
                    fontSize = 13.sp
                )
                StudioToolRow(
                    icon = Icons.Rounded.Add,
                    title = "Criar meu primeiro cartão",
                    subtitle = "Escolha um modelo pronto Black",
                    onClick = onCreateNewCard
                )
                StudioToolRow(
                    icon = Icons.Rounded.GroupAdd,
                    title = "Importar cartão da equipe",
                    subtitle = "Cole um código CARD1:... recebido no WhatsApp",
                    onClick = onImportFromTeam
                )
            }
            Spacer(modifier = Modifier.height(92.dp))
            return
        }

        // Preview ao vivo do cartão Black (toque para abrir em pé no palco 3D!)
        WalletStealthCard(
            card = activeCard,
            nfcEnabled = nfcEnabled,
            tilt = tilt,
            onClick = onPreviewCardExpanded
        )

        // VITRINE COLEÇÃO ALTA RENDA (estilo vitrine de cartões Revolut / PicPay Epic em 1 toque!)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "COLEÇÃO ALTA RENDA",
                    color = ObsidianTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${activeCard.theme.label} • ${activeCard.texture.label}",
                    color = accent.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LUXURY_SHOWCASE.forEach { preset ->
                    val isSelected = activeCard.theme == preset.theme && activeCard.texture == preset.texture
                    val presetAccent = Color(preset.theme.accentColor)
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(82.dp)
                            .clip(shape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(preset.theme.startColor), Color(preset.theme.endColor))
                                )
                            )
                            .border(
                                width = if (isSelected) 1.8.dp else 1.dp,
                                color = if (isSelected) accent.primary else presetAccent.copy(alpha = 0.28f),
                                shape = shape
                            )
                            .clickable {
                                onUpdateActiveCard(activeCard.copy(theme = preset.theme, texture = preset.texture))
                            }
                    ) {
                        CardTextureOverlay(
                            texture = preset.texture,
                            isLightSurface = preset.theme.isLightSurface,
                            accent = presetAccent,
                            modifier = Modifier.fillMaxSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = preset.tag,
                                    color = presetAccent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                                NfcWavesCustomIcon(tint = presetAccent.copy(alpha = 0.8f), modifier = Modifier.size(12.dp))
                            }
                            Text(
                                text = preset.name,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Personalização detalhada (OLED Carvão + borda chanfrada)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Acabamento da superfície — ${activeCard.texture.label}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardTexture.entries.forEach { texture ->
                    val selected = activeCard.texture == texture
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) accent.primary else Color(0xFF0A0B0E))
                            .border(
                                width = 1.dp,
                                color = if (selected) accent.primary else ObsidianDivider,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onUpdateActiveCard(activeCard.copy(texture = texture)) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = texture.label,
                            color = if (selected) accent.onPrimary else Color(0xFFD1D5DB),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "Cor do cartão — ${activeCard.theme.label}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                CardTheme.entries.forEach { theme ->
                    val selected = activeCard.theme == theme
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(theme.startColor), Color(theme.endColor))
                                )
                            )
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color(theme.accentColor) else Color(0xFF343742),
                                shape = CircleShape
                            )
                            .clickable { onUpdateActiveCard(activeCard.copy(theme = theme)) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = theme.label,
                                tint = if (theme.isLightSurface) Color(0xFF0F172A) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (activeCard.logoPath != null) {
                Text(
                    text = "Estilo da logo — ${activeCard.logoStyle.label}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LogoStyle.entries.forEach { style ->
                        val selected = activeCard.logoStyle == style
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) accent.primary else Color(0xFF0A0B0E))
                                .border(
                                    width = 1.dp,
                                    color = if (selected) accent.primary else ObsidianDivider,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onUpdateActiveCard(activeCard.copy(logoStyle = style)) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = style.label,
                                color = if (selected) accent.onPrimary else Color(0xFFD1D5DB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            StudioToggleRow(
                title = "Chip metálico estilo cartão Black",
                subtitle = "Detalhe gravado a laser na frente do cartão",
                checked = activeCard.showChip,
                onCheckedChange = { onUpdateActiveCard(activeCard.copy(showChip = it)) }
            )

            StudioToggleRow(
                title = "Abrir direto no QR Code",
                subtitle = "Útil se a maioria dos seus clientes usa celular sem NFC",
                checked = activeCard.defaultToQr,
                onCheckedChange = { onUpdateActiveCard(activeCard.copy(defaultToQr = it)) }
            )
        }

        // Ferramentas Profissionais (bloco agrupado monocromático platina elegante!)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "FERRAMENTAS PROFISSIONAIS",
                color = ObsidianTextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                    .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
            ) {
                StudioToolRow(
                    icon = Icons.Rounded.Edit,
                    title = "Editar textos, link e logo",
                    subtitle = "Trocar nome, link fácil e foto da marca",
                    onClick = onOpenFullEditor
                )
                HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
                StudioToolRow(
                    icon = Icons.Rounded.Print,
                    title = "Exportar Placa HD de balcão",
                    subtitle = "Imagem 1080×1520 pronta pra gráfica ou WhatsApp",
                    onClick = onExportPoster
                )
                HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
                StudioToolRow(
                    icon = Icons.Rounded.Contactless,
                    title = "Gravar em cartão/tag NFC físico",
                    subtitle = if (nfcEnabled) "Grava este link em adesivos ou cartões NTAG213/215"
                    else "Ative o NFC do celular para gravar tags físicas",
                    enabled = nfcEnabled,
                    onClick = onWritePhysicalTag
                )
                HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
                StudioToolRow(
                    icon = Icons.Rounded.Groups,
                    title = "Enviar cartão para a equipe",
                    subtitle = "Gera código CARD1:... pro WhatsApp dos funcionários",
                    onClick = onShareToTeam
                )
                HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
                StudioToolRow(
                    icon = Icons.Rounded.GroupAdd,
                    title = "Importar cartão da equipe",
                    subtitle = "Recebeu um código no WhatsApp? Importe em 1 toque",
                    onClick = onImportFromTeam
                )
                HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
                StudioToolRow(
                    icon = Icons.Rounded.Add,
                    title = "Criar novo cartão",
                    subtitle = "Avaliação Google, WhatsApp, Instagram, Pix ou Site",
                    onClick = onCreateNewCard
                )
            }
        }

        Spacer(modifier = Modifier.height(92.dp))
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0B0E))
            .border(0.8.dp, ObsidianDivider, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = ObsidianTextMuted, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun StudioToolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val activeTint = if (enabled) Color(0xFFE5E7EB) else Color(0xFF4B4F5A)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = if (enabled) 0.06f else 0.025f))
                .border(0.7.dp, Color.White.copy(alpha = if (enabled) 0.12f else 0.04f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = activeTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) Color.White else Color(0xFF5A5E6B),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = ObsidianTextMuted,
                fontSize = 11.sp
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF4B4F5A),
            modifier = Modifier.size(18.dp)
        )
    }
}
