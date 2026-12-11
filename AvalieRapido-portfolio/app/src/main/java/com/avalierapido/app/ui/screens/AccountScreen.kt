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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.data.CloudUserInfo
import com.avalierapido.app.data.OwnerProfile
import com.avalierapido.app.ui.icons.AvalieEmblemIcon
import com.avalierapido.app.ui.icons.GoogleGIcon
import com.avalierapido.app.ui.theme.AppAccentStyle
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianDivider
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianSurfaceElevated
import com.avalierapido.app.ui.theme.ObsidianTextMuted
import com.avalierapido.app.ui.theme.glassBorderBrush

@Composable
fun AccountScreen(
    profile: OwnerProfile,
    cardsCount: Int,
    cloudUser: CloudUserInfo?,
    cloudAvailable: Boolean,
    isSyncingCloud: Boolean,
    lastSyncLabel: String?,
    appAccentStyle: AppAccentStyle,
    onChangeAppAccent: (AppAccentStyle) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignInWithEmail: (email: String, password: String, createNew: Boolean) -> Unit,
    onSyncCloudNow: () -> Unit,
    onSignOutCloud: () -> Unit,
    onDeleteCloudAccount: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onSaveProfile: (OwnerProfile) -> Unit,
    onOpenNfcSettings: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onExportActiveCardTeamCode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalAppAccent.current
    var showProfileDialog by remember { mutableStateOf(false) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val activeDisplayName = remember(profile.displayName, cloudUser) {
        val cloudName = cloudUser?.displayName
        if (profile.displayName == "Minha Empresa" && !cloudName.isNullOrBlank()) {
            cloudName
        } else {
            profile.displayName
        }
    }

    val initials = remember(activeDisplayName) {
        activeDisplayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "AA" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Conta & Nuvem",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        )

        // Cabeçalho do perfil (OLED Carvão + borda chanfrada)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
                .clickable { showProfileDialog = true }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(accent.primaryLight, accent.primary, accent.primaryDeep))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = accent.onPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeDisplayName,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = (cloudUser?.email?.takeIf { it.isNotBlank() } ?: profile.businessEmail).ifBlank {
                        when (cardsCount) {
                            0 -> "Nenhum cartão cadastrado ainda"
                            1 -> "1 cartão salvo neste aparelho"
                            else -> "$cardsCount cartões salvos neste aparelho"
                        }
                    },
                    color = ObsidianTextMuted,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Editar perfil",
                tint = ObsidianTextMuted,
                modifier = Modifier.size(19.dp)
            )
        }

        // Card REAL de Login Google + Sincronização Firebase Cloud Firestore (São Paulo)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(
                    1.dp,
                    glassBorderBrush(if (cloudUser != null) Color(0xFF11C76F) else accent.primary, highlighted = cloudUser != null),
                    RoundedCornerShape(22.dp)
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            (if (cloudUser != null) Color(0xFF11C76F) else Color.White).copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = if (cloudUser != null) Color(0xFF11C76F) else Color(0xFFE5E7EB),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            !cloudAvailable -> "Modo local"
                            cloudUser != null -> "Nuvem ativa"
                            else -> "Sincronizar com Conta Google"
                        },
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (!cloudAvailable) "Os dados ficam neste aparelho." else if (cloudUser != null) {
                            lastSyncLabel ?: "Cartões, logos e métricas salvos automaticamente"
                        } else {
                            "Guarde seus cartões e logos na nuvem e restaure em outro celular"
                        },
                        color = ObsidianTextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            if (cloudAvailable && cloudUser == null) {
                Button(
                    onClick = onSignInWithGoogle,
                    enabled = !isSyncingCloud,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0A0A0D)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (isSyncingCloud) {
                        CircularProgressIndicator(
                            color = Color(0xFF0A0A0D),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Conectando...", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    } else {
                        GoogleGIcon(modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continuar com Google", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(
                    onClick = { showEmailDialog = true },
                    enabled = !isSyncingCloud,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "Ou entrar com e-mail e senha",
                        color = ObsidianTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else if (cloudUser != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSyncCloudNow,
                        enabled = !isSyncingCloud,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent.primary,
                            contentColor = accent.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        if (isSyncingCloud) {
                            CircularProgressIndicator(
                                color = accent.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSyncingCloud) "Sincronizando..." else "Sincronizar agora",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onSignOutCloud,
                        enabled = !isSyncingCloud,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sair",
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sair", color = Color(0xFFF87171), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Seletor de Estilo / Tema Black do App inteiro (Automático / Platina Ultra / Epic Verde / Ouro Black / Ultravioleta)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tema do aplicativo",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (appAccentStyle == AppAccentStyle.AUTO_CARD) {
                            "Acompanha automaticamente a cor do cartão ativo"
                        } else {
                            "Cor fixa em todas as telas do aplicativo"
                        },
                        color = ObsidianTextMuted,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = appAccentStyle.label,
                    color = accent.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppAccentStyle.entries.forEach { style ->
                    val selected = style == appAccentStyle
                    val chipPrimary = if (style == AppAccentStyle.AUTO_CARD) accent.primary else style.primary
                    val chipOnPrimary = if (style == AppAccentStyle.AUTO_CARD) accent.onPrimary else style.onPrimary
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) chipPrimary.copy(alpha = 0.16f) else Color(0xFF0A0B0E))
                            .border(
                                width = if (selected) 1.3.dp else 1.dp,
                                color = if (selected) chipPrimary else ObsidianDivider,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onChangeAppAccent(style) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(chipPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = chipOnPrimary,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                        Text(
                            text = style.label,
                            color = if (selected) Color.White else ObsidianTextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Showcase AvalieAí Pro
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface))
                )
                .border(1.dp, glassBorderBrush(accent.primary, highlighted = true), RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvalieEmblemIcon(
                    goldGradient = accent.isGold,
                    tint = accent.primary,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Avalie", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Aí", color = accent.primary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.primary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("EPIC", color = accent.onPrimary, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Text(
                        text = "Todos os recursos liberados nesta versão",
                        color = ObsidianTextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                text = "• Cartões Black Epic, Piano, Carbono, Metal e Prisma 3D\n• Logos Auto-HD com gravação a laser (Ouro, Platina, Cor do cartão)\n• Nuvem Google + Placa HD + Gravação em tags NFC físicas",
                color = Color(0xFFD1D5DB),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        // Atalhos de configuração (monocromático elegante)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
        ) {
            if (cardsCount > 0) {
                AccountMenuRow(
                    icon = Icons.Rounded.Share,
                    title = "Backup / Enviar cartão ativo (código)",
                    subtitle = "Compartilhe o código CARD1:... com sua equipe",
                    onClick = onExportActiveCardTeamCode
                )
                HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
            }
            AccountMenuRow(
                icon = Icons.Rounded.Contactless,
                title = "Configurações de NFC do Android",
                subtitle = "Ativar NFC ou conferir app padrão de aproximação",
                onClick = onOpenNfcSettings
            )
            HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
            AccountMenuRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "Assistente de início (30 segundos)",
                subtitle = "Criar um novo cartão passo a passo do zero",
                onClick = onReplayOnboarding
            )
            HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
            AccountMenuRow(
                icon = Icons.Rounded.Policy,
                title = "Política de Privacidade",
                subtitle = "Como o protótipo usa os dados",
                onClick = onOpenPrivacyPolicy
            )
            if (cloudUser != null) {
                HorizontalDivider(color = ObsidianDivider, thickness = 0.7.dp, modifier = Modifier.padding(horizontal = 16.dp))
                AccountMenuRow(
                    icon = Icons.Rounded.DeleteForever,
                    title = "Excluir minha conta e dados",
                    subtitle = "Remove permanentemente sua conta e cartões da nuvem",
                    danger = true,
                    onClick = { showDeleteAccountDialog = true }
                )
            }
        }

        Text(
            text = "AvalieAí • Demo de portfólio",
            color = Color(0xFF525661),
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(92.dp))
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Excluir conta permanentemente?", color = Color.White) },
            text = {
                Text(
                    "Esta ação apaga permanentemente sua conta (${cloudUser?.email.orEmpty()}), seus cartões salvos na nuvem, logos sincronizadas e métricas do servidor.\n\nNão é possível desfazer depois.",
                    color = Color(0xFFD1D5DB),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteCloudAccount()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    )
                ) {
                    Text("Excluir tudo", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancelar", color = ObsidianTextMuted)
                }
            }
        )
    }

    if (showProfileDialog) {
        var nameInput by remember { mutableStateOf(activeDisplayName) }
        var emailInput by remember { mutableStateOf(profile.businessEmail.ifBlank { cloudUser?.email.orEmpty() }) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Perfil do negócio", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Nome da empresa ou dono") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent.primary,
                            unfocusedBorderColor = ObsidianDivider,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("E-mail (opcional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent.primary,
                            unfocusedBorderColor = ObsidianDivider,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProfile(profile.copy(displayName = nameInput, businessEmail = emailInput))
                        showProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = accent.onPrimary)
                ) {
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Cancelar", color = ObsidianTextMuted)
                }
            }
        )
    }

    if (showEmailDialog) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var createMode by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEmailDialog = false },
            containerColor = ObsidianSurface,
            title = {
                Text(
                    if (createMode) "Criar conta na nuvem" else "Entrar com e-mail",
                    color = Color.White
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Seu e-mail") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent.primary,
                            unfocusedBorderColor = ObsidianDivider,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Senha (mín. 6 caracteres)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent.primary,
                            unfocusedBorderColor = ObsidianDivider,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    TextButton(onClick = { createMode = !createMode }) {
                        Text(
                            if (createMode) "Já tenho conta — fazer login" else "Não tenho conta — criar agora",
                            color = accent.primary,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEmailDialog = false
                        onSignInWithEmail(email, password, createMode)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = accent.onPrimary)
                ) {
                    Text(if (createMode) "Criar conta" else "Entrar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailDialog = false }) {
                    Text("Cancelar", color = ObsidianTextMuted)
                }
            }
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    val iconTint = if (danger) Color(0xFFF87171) else Color(0xFFE5E7EB)
    val titleColor = if (danger) Color(0xFFF87171) else Color.White
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (danger) Color(0xFFEF4444).copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = titleColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = ObsidianTextMuted, fontSize = 11.sp)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF525661))
    }
}
