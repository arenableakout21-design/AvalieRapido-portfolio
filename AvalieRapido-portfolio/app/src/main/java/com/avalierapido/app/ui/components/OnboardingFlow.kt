package com.avalierapido.app.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.model.CardIcon
import com.avalierapido.app.model.CardTexture
import com.avalierapido.app.model.CardTheme
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.model.SmartLinkHelper
import com.avalierapido.app.ui.icons.AvalieEmblemIcon
import com.avalierapido.app.ui.icons.GoogleGIcon
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianBg
import com.avalierapido.app.ui.theme.ObsidianDivider
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianSurfaceElevated
import com.avalierapido.app.ui.theme.ObsidianTextMuted

private val ONBOARDING_THEMES = listOf(
    CardTheme.CARBON_BLACK,
    CardTheme.EPIC_BLACK,
    CardTheme.REVOLUT_ULTRA,
    CardTheme.MIDNIGHT_GOLD,
    CardTheme.INTER_WIN,
    CardTheme.PRISM_BLACK,
    CardTheme.ULTRAVIOLET,
    CardTheme.CLEAN_WHITE
)

/**
 * Assistente guiado de 30 segundos (3 passos) em estética OLED Black
 * para qualquer pessoa criar o primeiro Cartão Black sem saber mexer em URLs.
 */
@Composable
fun OnboardingFlow(
    connectedEmail: String? = null,
    isSigningIn: Boolean = false,
    authErrorMessage: String? = null,
    onSignInWithGoogle: (() -> Unit)? = null,
    onFinish: (SmartCard) -> Unit,
    onSkip: () -> Unit
) {
    val accent = LocalAppAccent.current
    val clipboard = LocalClipboardManager.current

    var step by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("Avalie nossa empresa no Google") }
    var cardIcon by remember { mutableStateOf(CardIcon.STAR) }
    var badgeLabel by remember { mutableStateOf("AVALIAÇÃO GOOGLE") }
    var waPhone by remember { mutableStateOf("") }
    var instaHandle by remember { mutableStateOf("") }
    var rawUrl by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf(CardTheme.CARBON_BLACK) }
    var showStars by remember { mutableStateOf(true) }

    val resolvedUrl = when (cardIcon) {
        CardIcon.WHATSAPP -> SmartLinkHelper.buildWhatsAppUrl(waPhone)
        CardIcon.INSTAGRAM -> SmartLinkHelper.buildInstagramUrl(instaHandle)
        else -> rawUrl.trim()
    }

    val draftCard = SmartCard(
        title = title.trim().ifBlank { "Minha Empresa" },
        subtitle = subtitle.trim(),
        url = resolvedUrl,
        badgeLabel = badgeLabel,
        theme = selectedTheme,
        icon = cardIcon,
        texture = if (selectedTheme == CardTheme.EPIC_BLACK || selectedTheme == CardTheme.INTER_WIN) {
            CardTexture.EPIC_GEOMETRIC
        } else {
            CardTexture.PIANO_GLOSS
        },
        showStars = showStars,
        showChip = false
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Cabeçalho com barra de progresso e botão Pular
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvalieEmblemIcon(
                        goldGradient = accent.isGold,
                        tint = accent.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Passo ${step + 1} de 3",
                        color = ObsidianTextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                TextButton(onClick = onSkip) {
                    Text("Pular", color = ObsidianTextMuted, fontSize = 13.sp)
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1) / 3f },
                color = accent.primary,
                trackColor = ObsidianDivider,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        // Conteúdo animado dos 3 passos
        AnimatedContent(
            targetState = step,
            label = "onboarding_step",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 20.dp)
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentStep) {
                    0 -> {
                        Text(
                            text = "Seu cartão digital\nsempre no bolso.",
                            color = Color.White,
                            fontSize = 28.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "Em 30 segundos seu celular vira um cartão NFC + QR Code pronto para mostrar ao cliente.",
                            color = ObsidianTextMuted,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Nome da empresa ou seu nome") },
                            placeholder = { Text("Ex.: Barbearia Silva") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = subtitle,
                            onValueChange = { subtitle = it },
                            label = { Text("Frase curta no cartão") },
                            placeholder = { Text("Ex.: Avalie nossa empresa no Google") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    1 -> {
                        Text(
                            text = "O que o cliente\nvai abrir?",
                            color = Color.White,
                            fontSize = 26.sp,
                            lineHeight = 31.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Escolha o primeiro cartão — depois você pode criar quantos quiser.",
                            color = ObsidianTextMuted,
                            fontSize = 14.sp
                        )

                        val options = listOf(
                            Triple(CardIcon.STAR, "Avaliação Google", "AVALIAÇÃO GOOGLE"),
                            Triple(CardIcon.WHATSAPP, "WhatsApp", "WHATSAPP"),
                            Triple(CardIcon.INSTAGRAM, "Instagram", "INSTAGRAM"),
                            Triple(CardIcon.LINK, "Site / Pix / Outro", "CARTÃO DIGITAL")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            options.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { (icon, label, badge) ->
                                        val selected = cardIcon == icon
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (selected) ObsidianSurfaceElevated else ObsidianSurface)
                                                .border(
                                                    width = if (selected) 1.4.dp else 1.dp,
                                                    color = if (selected) accent.primary else ObsidianDivider,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    cardIcon = icon
                                                    badgeLabel = badge
                                                    showStars = icon == CardIcon.STAR
                                                    subtitle = when (icon) {
                                                        CardIcon.STAR -> "Avalie nossa empresa no Google"
                                                        CardIcon.WHATSAPP -> "Fale direto no WhatsApp"
                                                        CardIcon.INSTAGRAM -> "Siga nosso Instagram"
                                                        else -> "Aproxime ou escaneie o QR Code"
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon.toVector(),
                                                contentDescription = null,
                                                tint = if (selected) accent.primary else ObsidianTextMuted,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            Text(
                                                text = label,
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        when (cardIcon) {
                            CardIcon.WHATSAPP -> {
                                OutlinedTextField(
                                    value = waPhone,
                                    onValueChange = { waPhone = it },
                                    label = { Text("Número do WhatsApp (com DDD)") },
                                    placeholder = { Text("Ex.: 67 99999-9999") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            CardIcon.INSTAGRAM -> {
                                OutlinedTextField(
                                    value = instaHandle,
                                    onValueChange = { instaHandle = it },
                                    label = { Text("Seu @ do Instagram") },
                                    placeholder = { Text("Ex.: @suaempresa") },
                                    singleLine = true,
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            else -> {
                                OutlinedTextField(
                                    value = rawUrl,
                                    onValueChange = { rawUrl = it },
                                    label = {
                                        Text(
                                            if (cardIcon == CardIcon.STAR) "Cole seu link de avaliação Google"
                                            else "Cole o link do site ou Pix"
                                        )
                                    },
                                    placeholder = { Text("https://g.page/r/.../review") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                    trailingIcon = {
                                        IconButton(
                                            onClick = {
                                                clipboard.getText()?.text?.trim()?.takeIf { it.isNotEmpty() }?.let {
                                                    rawUrl = it
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentPaste,
                                                contentDescription = "Colar",
                                                tint = accent.primary,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    },
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Não tem o link em mãos agora? Pode avançar e colar depois em Editar.",
                                    color = ObsidianTextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Escolha o visual\ndo seu Cartão Black",
                            color = Color.White,
                            fontSize = 26.sp,
                            lineHeight = 31.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        // Preview REAL do cartão Black escolhido!
                        WalletStealthCard(
                            card = draftCard,
                            nfcEnabled = true,
                            tilt = CardTilt(0.18f, 0.44f),
                            onClick = {}
                        )

                        Text(
                            text = "Estilo — ${selectedTheme.label}",
                            color = Color(0xFFD1D5DB),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ONBOARDING_THEMES.forEach { theme ->
                                val selected = theme == selectedTheme
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(theme.startColor), Color(theme.endColor))
                                            )
                                        )
                                        .border(
                                            width = if (selected) 3.dp else 1.2.dp,
                                            color = if (selected) Color(theme.accentColor) else Color(0xFF343742),
                                            shape = CircleShape
                                        )
                                        .clickable { selectedTheme = theme },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = theme.label,
                                            tint = if (theme.isLightSurface) Color(0xFF0F172A) else Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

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
                            Text(
                                text = "Mostrar 5 estrelas douradas",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Switch(checked = showStars, onCheckedChange = { showStars = it })
                        }
                    }
                }
            }
        }

        // Navegação inferior na cor assinatura + atalho "Já tem conta? Entrar com Google" no passo 1
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (step == 0 && onSignInWithGoogle != null) {
                if (!authErrorMessage.isNullOrBlank()) {
                    Text(
                        text = authErrorMessage,
                        color = Color(0xFFF87171),
                        fontSize = 12.sp
                    )
                }
                if (!connectedEmail.isNullOrBlank()) {
                    Text(
                        text = "Nuvem conectada: $connectedEmail",
                        color = Color(0xFF34D399),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    OutlinedButton(
                        onClick = onSignInWithGoogle,
                        enabled = !isSigningIn,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Restaurando sua conta...",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            GoogleGIcon(modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Já tem conta? Entrar com Google",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                }

                Button(
                    onClick = {
                        if (step < 2) {
                            step += 1
                        } else {
                            onFinish(draftCard)
                        }
                    },
                    enabled = !isSigningIn,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent.primary,
                        contentColor = accent.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(
                        text = if (step < 2) "Continuar" else "Criar meu cartão",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (step < 2) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
