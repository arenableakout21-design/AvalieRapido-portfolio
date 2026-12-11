package com.avalierapido.app.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.data.CardRepository
import com.avalierapido.app.data.LogoProcessor
import com.avalierapido.app.model.CardIcon
import com.avalierapido.app.model.CardTexture
import com.avalierapido.app.model.CardTheme
import com.avalierapido.app.model.LogoStyle
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.model.SmartLinkHelper
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianDivider
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianSurfaceElevated
import com.avalierapido.app.ui.theme.ObsidianTextMuted
import com.avalierapido.app.ui.theme.glassBorderBrush

private enum class EditorTab(val label: String, val icon: ImageVector) {
    VISUAL("Visual", Icons.Rounded.Palette),
    DATA("Dados", Icons.Rounded.EditNote),
    MORE("Ferramentas", Icons.Rounded.Tune)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardEditorSheet(
    card: SmartCard,
    isNewCard: Boolean,
    cardIndex: Int,
    totalCards: Int,
    nfcAvailable: Boolean,
    onDismiss: () -> Unit,
    onSave: (SmartCard) -> Unit,
    onDuplicate: (SmartCard) -> Unit,
    onMove: (delta: Int) -> Unit,
    onDelete: (SmartCard) -> Unit,
    onExportPoster: (SmartCard) -> Unit,
    onWritePhysicalTag: (SmartCard) -> Unit,
    onShareToTeam: (SmartCard) -> Unit,
    onOpenMetrics: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val accent = LocalAppAccent.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(card.id) { mutableStateOf(card.title) }
    var subtitle by remember(card.id) { mutableStateOf(card.subtitle) }
    var badgeLabel by remember(card.id) { mutableStateOf(card.badgeLabel) }
    var url by remember(card.id) { mutableStateOf(card.url) }
    var selectedTheme by remember(card.id) { mutableStateOf(card.theme) }
    var selectedIcon by remember(card.id) { mutableStateOf(card.icon) }
    var selectedTexture by remember(card.id) { mutableStateOf(card.texture) }
    var showStars by remember(card.id) { mutableStateOf(card.showStars) }
    var ratingScore by remember(card.id) { mutableStateOf(card.ratingScore) }
    var showChip by remember(card.id) { mutableStateOf(card.showChip) }
    var defaultToQr by remember(card.id) { mutableStateOf(card.defaultToQr) }
    var logoPath by remember(card.id) { mutableStateOf(card.logoPath) }
    var logoStyle by remember(card.id) { mutableStateOf(card.logoStyle) }

    var previewFlipped by remember(card.id) { mutableStateOf(false) }
    var activeTab by remember(card.id) {
        mutableStateOf(
            if ((isNewCard && card.title.isBlank()) || card.url.isBlank()) EditorTab.DATA
            else EditorTab.VISUAL
        )
    }
    var confirmDelete by remember { mutableStateOf(false) }
    var showGoogleGuide by remember { mutableStateOf(false) }
    var forceRawUrl by remember(card.id) { mutableStateOf(false) }

    // Campos guiados fáceis (WhatsApp por número / Instagram por @)
    val parsedWa = remember(card.id) { SmartLinkHelper.parseWhatsAppUrl(card.url) }
    var waPhone by remember(card.id) { mutableStateOf(parsedWa?.first.orEmpty()) }
    var waMessage by remember(card.id) { mutableStateOf(parsedWa?.second.orEmpty()) }

    val parsedInsta = remember(card.id) { SmartLinkHelper.parseInstagramHandle(card.url) }
    var instaHandle by remember(card.id) { mutableStateOf(parsedInsta.orEmpty()) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = CardRepository.saveLogoFromUri(context, card.id, uri)
            if (savedPath != null) {
                logoPath = savedPath
            }
        }
    }

    val previewCard = SmartCard(
        id = card.id,
        title = title,
        subtitle = subtitle,
        url = url,
        badgeLabel = badgeLabel,
        theme = selectedTheme,
        icon = selectedIcon,
        texture = selectedTexture,
        showStars = showStars,
        ratingScore = ratingScore.trim(),
        showChip = showChip,
        defaultToQr = defaultToQr,
        logoPath = logoPath,
        logoStyle = logoStyle,
        nfcTapCount = card.nfcTapCount
    )

    val logoQuality = remember(logoPath, logoStyle, selectedTheme.isLightSurface, selectedTheme.accentColor) {
        LogoProcessor.inspectLogoQuality(logoPath, logoStyle, selectedTheme.isLightSurface, selectedTheme.accentColor.toInt())
    }

    val previewFlipAngle by animateFloatAsState(
        targetValue = if (previewFlipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
        label = "editor_preview_flip"
    )

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent.primary,
        unfocusedBorderColor = ObsidianDivider,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = accent.primary,
        unfocusedLabelColor = ObsidianTextMuted,
        cursorColor = accent.primary
    )

    val tabs = remember(isNewCard) {
        if (isNewCard) listOf(EditorTab.DATA, EditorTab.VISUAL)
        else listOf(EditorTab.VISUAL, EditorTab.DATA, EditorTab.MORE)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color(0xFF08090C),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.93f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // 1. CABEÇALHO COMPACTO + BOTÃO VIRAR PREVIEW (FRENTE / VERSO QR)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isNewCard) "Novo cartão Black" else "Editar cartão",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "${selectedTheme.label} • ${selectedTexture.label}",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ObsidianSurfaceElevated)
                            .border(1.dp, ObsidianDivider, RoundedCornerShape(50))
                            .clickable { previewFlipped = !previewFlipped }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlipCameraAndroid,
                            contentDescription = "Virar prévia",
                            tint = accent.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (previewFlipped) "Ver Frente" else "Ver Verso QR",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fechar",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // 2. PREVIEW REAL FIXO NO TOPO (NUNCA SOME AO ROLAR — TOQUE PARA VIRAR FRENTE/VERSO!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF181920), Color(0xFF090A0D))
                        )
                    )
                    .border(1.dp, glassBorderBrush(Color(selectedTheme.accentColor)), RoundedCornerShape(24.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationY = previewFlipAngle
                            cameraDistance = 14f * density
                        }
                ) {
                    if (previewFlipAngle <= 90f) {
                        WalletStealthCard(
                            card = previewCard,
                            nfcEnabled = nfcAvailable,
                            tilt = CardTilt(0.18f, 0.42f),
                            onClick = { previewFlipped = true }
                        )
                    } else {
                        WalletStealthCardBackQr(
                            card = previewCard,
                            tilt = CardTilt(0.18f, 0.42f),
                            onClick = { previewFlipped = false },
                            modifier = Modifier.graphicsLayer { rotationY = 180f }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. ABAS LIMPAS EM PÍLULA SEGMENTADA (VISUAL / DADOS / FERRAMENTAS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianDivider, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { tab ->
                    val selected = tab == activeTab
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) accent.primary else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selected) accent.onPrimary else ObsidianTextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.label,
                            color = if (selected) accent.onPrimary else Color(0xFFD1D5DB),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. CONTEÚDO ROLÁVEL DA ABA ATIVA (COM O CARTÃO SEMPRE VISÍVEL ACIMA!)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    EditorTab.VISUAL -> {
                        // Acabamento (Black Piano, Black Carbono, Metal Black, Linhas Black, Preto Fosco)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Acabamento (frente e verso)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = selectedTexture.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent.primary
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CardTexture.entries.forEach { tex ->
                                    val selected = tex == selectedTexture
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) accent.primary else ObsidianSurface)
                                            .border(
                                                1.dp,
                                                if (selected) accent.primary else ObsidianDivider,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable { selectedTexture = tex }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = tex.label,
                                            color = if (selected) accent.onPrimary else Color(0xFFD1D5DB),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = selectedTexture.description,
                                fontSize = 11.sp,
                                color = ObsidianTextMuted
                            )
                        }

                        // Cor / Estilo do cartão
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Cor do cartão",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = selectedTheme.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent.primary
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CardTheme.entries.forEach { theme ->
                                    val isSelected = theme == selectedTheme
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(theme.startColor), Color(theme.endColor))
                                                )
                                            )
                                            .border(
                                                width = if (isSelected) 3.dp else 1.2.dp,
                                                color = if (isSelected) Color(theme.accentColor) else Color(0xFF475569),
                                                shape = CircleShape
                                            )
                                            .clickable { selectedTheme = theme },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = theme.label,
                                                tint = if (theme.isLightSurface) Color(0xFF0F172A) else Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Logo da empresa + selo Auto-HD + formatos
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ObsidianSurface)
                                .border(1.dp, ObsidianDivider, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Logo da empresa",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    if (logoPath != null) {
                                        Text(
                                            text = "Remover",
                                            color = Color(0xFFF87171),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { logoPath = null }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (logoPath != null) "Otimizada automaticamente no cartão"
                                        else "Remove fundo branco e otimiza em HD",
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 10.dp)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            logoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Image,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (logoPath != null) "Trocar" else "Escolher", fontSize = 12.sp)
                                    }
                                }
                            }

                            if (logoQuality != null) {
                                val badgeText = when {
                                    logoQuality.wasAutoEnhanced && logoQuality.removedLightBackground ->
                                        "Auto-HD ativo: ${logoQuality.originalWidth}×${logoQuality.originalHeight} → ${logoQuality.outputWidth}×${logoQuality.outputHeight} • fundo limpo"
                                    logoQuality.wasAutoEnhanced ->
                                        "Auto-HD ativo: nitidez elevada para ${logoQuality.outputWidth}×${logoQuality.outputHeight}"
                                    logoQuality.removedLightBackground ->
                                        "Logo HD (${logoQuality.outputWidth}×${logoQuality.outputHeight}) • fundo branco removido"
                                    else ->
                                        "Logo em alta definição (${logoQuality.outputWidth}×${logoQuality.outputHeight})"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF0E2920))
                                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = badgeText,
                                        color = Color(0xFFA7F3D0),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LogoStyle.entries.forEach { style ->
                                        val selected = style == logoStyle
                                        FilterChip(
                                            selected = selected,
                                            onClick = { logoStyle = style },
                                            label = { Text(style.label, fontSize = 12.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = accent.primary,
                                                selectedLabelColor = accent.onPrimary,
                                                containerColor = ObsidianSurfaceElevated,
                                                labelColor = Color(0xFFD1D5DB)
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Toggles limpos de acabamento
                        EditorToggleRow(
                            title = "Mostrar 5 estrelas douradas",
                            subtitle = "Destaque visual clássico para avaliação Google",
                            checked = showStars,
                            onCheckedChange = { showStars = it }
                        )

                        if (showStars) {
                            OutlinedTextField(
                                value = ratingScore,
                                onValueChange = { if (it.length <= 6) ratingScore = it },
                                label = { Text("Nota ao lado das estrelas (opcional)") },
                                placeholder = { Text("Deixe vazio para só as 5 estrelas") },
                                singleLine = true,
                                colors = textFieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        EditorToggleRow(
                            title = "Chip metálico estilo cartão Black",
                            subtitle = "Detalhe gravado a laser na frente do cartão",
                            checked = showChip,
                            onCheckedChange = { showChip = it }
                        )

                        EditorToggleRow(
                            title = "Abrir direto no QR Code",
                            subtitle = "Ideal para clientes com celular sem NFC",
                            checked = defaultToQr,
                            onCheckedChange = { defaultToQr = it }
                        )
                    }

                    EditorTab.DATA -> {
                        // Tipo / Ícone do card
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Tipo do cartão",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CardIcon.entries.forEach { icon ->
                                    val selected = icon == selectedIcon
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            selectedIcon = icon
                                            forceRawUrl = false
                                        },
                                        label = { Text(icon.label, fontSize = 12.sp) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = icon.toVector(),
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = accent.primary,
                                            selectedLabelColor = accent.onPrimary,
                                            selectedLeadingIconColor = accent.onPrimary,
                                            containerColor = ObsidianSurface,
                                            labelColor = Color(0xFFD1D5DB),
                                            iconColor = ObsidianTextMuted
                                        )
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Nome da empresa ou título") },
                            placeholder = { Text("Ex.: Nome da sua empresa") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Entrada inteligente de link (WhatsApp / Instagram / URL)
                        when {
                            selectedIcon == CardIcon.WHATSAPP && !forceRawUrl -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(ObsidianSurface)
                                        .border(1.dp, ObsidianDivider, RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "WhatsApp fácil (montamos o link)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF34D399)
                                        )
                                        TextButton(onClick = { forceRawUrl = true }) {
                                            Text("Usar URL", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                        }
                                    }
                                    OutlinedTextField(
                                        value = waPhone,
                                        onValueChange = { input ->
                                            waPhone = input
                                            url = SmartLinkHelper.buildWhatsAppUrl(input, waMessage)
                                        },
                                        label = { Text("Número com DDD") },
                                        placeholder = { Text("Ex.: 67 99999-9999") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        colors = textFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = waMessage,
                                        onValueChange = { input ->
                                            waMessage = input
                                            url = SmartLinkHelper.buildWhatsAppUrl(waPhone, input)
                                        },
                                        label = { Text("Mensagem pronta (opcional)") },
                                        placeholder = { Text("Ex.: Olá! Vim pelo seu cartão.") },
                                        singleLine = true,
                                        colors = textFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (url.isNotBlank()) {
                                        Text(
                                            text = "Link: $url",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            selectedIcon == CardIcon.INSTAGRAM && !forceRawUrl -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(ObsidianSurface)
                                        .border(1.dp, ObsidianDivider, RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Instagram fácil",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFC084FC)
                                        )
                                        TextButton(onClick = { forceRawUrl = true }) {
                                            Text("Usar URL", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                        }
                                    }
                                    OutlinedTextField(
                                        value = instaHandle,
                                        onValueChange = { input ->
                                            instaHandle = input
                                            url = SmartLinkHelper.buildInstagramUrl(input)
                                        },
                                        label = { Text("Seu @usuario") },
                                        placeholder = { Text("Ex.: @suaempresa") },
                                        singleLine = true,
                                        colors = textFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (url.isNotBlank()) {
                                        Text(
                                            text = "Link: $url",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            else -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = url,
                                        onValueChange = { url = it },
                                        label = { Text("Link do QR Code e NFC") },
                                        placeholder = { Text("https://g.page/r/.../review") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                        trailingIcon = {
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        clipboard.getText()?.text?.trim()?.takeIf { it.isNotEmpty() }?.let {
                                                            url = it
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.ContentPaste,
                                                        contentDescription = "Colar link",
                                                        tint = Color(0xFF94A3B8),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                if (url.isNotBlank()) {
                                                    IconButton(onClick = { onOpenUrl(url) }) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                            contentDescription = "Testar link",
                                                            tint = Color(0xFF60A5FA),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        colors = textFieldColors,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (selectedIcon == CardIcon.STAR) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { showGoogleGuide = !showGoogleGuide }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                                contentDescription = null,
                                                tint = accent.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Onde achar seu link de avaliação do Google?",
                                                fontSize = 12.sp,
                                                color = accent.primary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        AnimatedVisibility(visible = showGoogleGuide) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(ObsidianSurface)
                                                    .border(1.dp, ObsidianDivider, RoundedCornerShape(14.dp))
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "Como copiar em 3 passos:",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "1. Pesquise o nome da sua empresa no Google (logado na conta dona).\n2. Toque em \"Solicitar avaliações\".\n3. Copie o link e toque no ícone de Colar acima.",
                                                    fontSize = 12.sp,
                                                    lineHeight = 17.sp,
                                                    color = Color(0xFFCBD5E1)
                                                )
                                                OutlinedButton(
                                                    onClick = { onOpenUrl("https://www.google.com/search?q=minha+empresa") },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Abrir meu Perfil no Google", fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = subtitle,
                            onValueChange = { subtitle = it },
                            label = { Text("Frase de chamada (subtítulo)") },
                            placeholder = { Text("Ex.: Avalie nossa empresa no Google") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = badgeLabel,
                            onValueChange = { badgeLabel = it },
                            label = { Text("Etiqueta da placa / carteira (opcional)") },
                            placeholder = { Text("Ex.: AVALIAÇÃO GOOGLE, WHATSAPP") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    EditorTab.MORE -> {
                        Text(
                            text = "Ferramentas profissionais",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onExportPoster(previewCard) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Placa HD", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { onWritePhysicalTag(previewCard) },
                                enabled = nfcAvailable,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Contactless, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gravar Tag", fontSize = 12.sp)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onShareToTeam(previewCard) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Enviar equipe", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = onOpenMetrics,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Insights, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Leituras NFC", fontSize = 12.sp)
                            }
                        }

                        HorizontalDivider(color = Color(0xFF1E293B))

                        Text(
                            text = "Organizar na carteira",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (totalCards > 1) {
                                OutlinedButton(
                                    onClick = { onMove(-1) },
                                    enabled = cardIndex > 0,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Subir", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { onMove(1) },
                                    enabled = cardIndex < totalCards - 1,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Descer", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }

                            OutlinedButton(
                                onClick = { onDuplicate(previewCard) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Duplicar", fontSize = 12.sp)
                            }
                        }

                        TextButton(
                            onClick = { confirmDelete = true },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Excluir este cartão", color = Color(0xFFF87171))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // 5. RODAPÉ FIXO SEMPRE ACESSÍVEL (SALVAR SEM PRECISAR ROLAR!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF08090C))
                    .border(width = 0.8.dp, color = Color(0xFF1C1D24))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { onSave(previewCard) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent.primary,
                        contentColor = accent.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (isNewCard) "Criar cartão Black" else "Salvar alterações",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = ObsidianSurface,
            title = { Text("Excluir cartão?", color = Color.White) },
            text = {
                Text(
                    "O cartão \"${card.title}\" será removido deste aparelho.",
                    color = Color(0xFFD1D5DB)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete(card)
                    }
                ) {
                    Text("Excluir", color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancelar", color = ObsidianTextMuted)
                }
            }
        )
    }
}

@Composable
private fun EditorToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurface)
            .border(1.dp, ObsidianDivider, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = ObsidianTextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
