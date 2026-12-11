package com.avalierapido.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.data.CardRepository
import com.avalierapido.app.data.CloudSyncManager
import com.avalierapido.app.data.DailyTapPoint
import com.avalierapido.app.model.CardTheme
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.nfc.NfcEvents
import com.avalierapido.app.nfc.TagWriteResult
import com.avalierapido.app.ui.components.CardEditorSheet
import com.avalierapido.app.ui.components.CardTilt
import com.avalierapido.app.ui.components.ExpandedVerticalBlackCardOverlay
import com.avalierapido.app.ui.components.NfcHardwareState
import com.avalierapido.app.ui.components.NfcPresentationMode
import com.avalierapido.app.ui.components.NfcStatusPill
import com.avalierapido.app.ui.components.OnboardingFlow
import com.avalierapido.app.ui.components.QuickPresetsSheet
import com.avalierapido.app.ui.components.SplashOverlay
import com.avalierapido.app.ui.components.TeamImportSheet
import com.avalierapido.app.ui.components.WalletStealthCard
import com.avalierapido.app.ui.components.WriteTagDialog
import com.avalierapido.app.ui.components.rememberCardTilt
import com.avalierapido.app.ui.icons.ActionAddCardIcon
import com.avalierapido.app.ui.icons.ActionPresentCardIcon
import com.avalierapido.app.ui.icons.ActionQrFrameIcon
import com.avalierapido.app.ui.icons.ActionStudioEditIcon
import com.avalierapido.app.ui.icons.AvalieEmblemIcon
import com.avalierapido.app.ui.icons.NavAccountIcon
import com.avalierapido.app.ui.icons.NavMetricsIcon
import com.avalierapido.app.ui.icons.NavStudioIcon
import com.avalierapido.app.ui.icons.NavWalletIcon
import com.avalierapido.app.ui.icons.NfcWavesCustomIcon
import com.avalierapido.app.ui.icons.ToolPosterIcon
import com.avalierapido.app.ui.icons.ToolPulseIcon
import com.avalierapido.app.ui.icons.ToolShareLinkIcon
import com.avalierapido.app.ui.screens.AccountScreen
import com.avalierapido.app.ui.screens.DashboardScreen
import com.avalierapido.app.ui.screens.StudioScreen
import com.avalierapido.app.ui.theme.AppAccentStyle
import com.avalierapido.app.ui.theme.AvalieRapidoTheme
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianBg
import com.avalierapido.app.ui.theme.ObsidianDivider
import com.avalierapido.app.ui.theme.ObsidianSurface
import com.avalierapido.app.ui.theme.ObsidianSurfaceElevated
import com.avalierapido.app.ui.theme.ObsidianTextMuted
import com.avalierapido.app.ui.theme.ResolvedAppAccent
import com.avalierapido.app.ui.theme.glassBorderBrush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class AppTab(val label: String) {
    WALLET("Carteira"),
    METRICS("Desempenho"),
    STUDIO("Estúdio"),
    ACCOUNT("Conta")
}

@Composable
fun AvalieRapidoApp(
    nfcState: NfcHardwareState,
    highBrightnessMode: Boolean,
    tagWriteCard: SmartCard?,
    tagWriteResult: TagWriteResult?,
    launchExpandedRequestCount: Int = 0,
    skipInitialSplash: Boolean = false,
    onNfcEmissionActiveChanged: (Boolean) -> Unit,
    onCardExpandedChanged: (Boolean) -> Unit,
    onToggleBrightnessMode: () -> Unit,
    onOpenNfcSettings: () -> Unit,
    onShareCard: (SmartCard) -> Unit,
    onShareToTeam: (SmartCard) -> Unit,
    onExportPoster: (SmartCard) -> Unit,
    onStartWritePhysicalTag: (SmartCard) -> Unit,
    onResetWriteResult: () -> Unit,
    onStopWritePhysicalTag: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onNfcTransferHaptic: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var appAccentStyle by remember {
        mutableStateOf(AppAccentStyle.fromId(CardRepository.loadAppAccentId(context)))
    }
    var showSplash by remember { mutableStateOf(!skipInitialSplash) }
    var showOnboarding by remember { mutableStateOf(!CardRepository.isOnboardingDone(context)) }
    var onboardingAuthError by remember { mutableStateOf<String?>(null) }
    var cards by remember { mutableStateOf(CardRepository.loadCards(context)) }
    var ownerProfile by remember { mutableStateOf(CardRepository.loadOwnerProfile(context)) }
    var last7Days by remember { mutableStateOf(CardRepository.loadLast7DaysTaps(context)) }

    val cloudAvailable = remember(context) { CloudSyncManager.isAvailable(context) }
    var cloudUser by remember(context) { mutableStateOf(CloudSyncManager.currentUser(context)) }
    var showPrivacyNotice by remember { mutableStateOf(false) }
    var isSyncingCloud by remember { mutableStateOf(false) }
    var lastSyncLabel by remember { mutableStateOf<String?>(null) }

    var activeCardId by remember {
        mutableStateOf(CardRepository.getActiveCardId(context, cards.firstOrNull()?.id))
    }
    var selectedTab by remember { mutableStateOf(AppTab.WALLET) }

    var isCardExpanded by remember { mutableStateOf(false) }
    var isExpandedFlippedToQr by remember { mutableStateOf(false) }
    var clientLockMode by remember { mutableStateOf(false) }
    var justTransferred by remember { mutableStateOf(false) }

    var showPresetsSheet by remember { mutableStateOf(false) }
    var showTeamImportSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<SmartCard?>(null) }
    var editingIsNew by remember { mutableStateOf(false) }

    val tilt by rememberCardTilt()

    val currentCard: SmartCard? = cards.firstOrNull { it.id == activeCardId } ?: cards.firstOrNull()

    fun timeNowLabel(): String =
        "Sincronizado às ${LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))}"

    fun syncToCloudInBackground(
        nextCards: List<SmartCard> = cards,
        nextActiveId: String? = activeCardId,
        nextProfile: com.avalierapido.app.data.OwnerProfile = ownerProfile,
        deletedId: String? = null
    ) {
        if (cloudUser == null) return
        scope.launch {
            CloudSyncManager.pushChangesQuietly(
                context = context,
                cards = nextCards,
                activeCardId = nextActiveId,
                profile = nextProfile,
                deletedCardId = deletedId
            )
            lastSyncLabel = timeNowLabel()
        }
    }

    fun runFullCloudSync(showToast: Boolean) {
        if (isSyncingCloud) return
        scope.launch {
            isSyncingCloud = true
            val res = CloudSyncManager.syncAll(context)
            isSyncingCloud = false
            res.onSuccess { synced ->
                cards = synced.cards
                activeCardId = synced.activeCardId
                ownerProfile = synced.profile
                last7Days = synced.dailyTaps
                cloudUser = CloudSyncManager.currentUser(context)
                lastSyncLabel = timeNowLabel()
                if (synced.cards.isNotEmpty() && showOnboarding) {
                    CardRepository.setOnboardingDone(context, true)
                    showOnboarding = false
                }
                if (showToast) {
                    val label = if (synced.syncedCardCount == 1) "1 cartão sincronizado" else "${synced.syncedCardCount} cartões sincronizados"
                    snackbarHostState.showSnackbar("Nuvem atualizada ($label)")
                }
            }.onFailure { err ->
                val msg = err.message ?: "Não foi possível sincronizar agora"
                if (showOnboarding) {
                    onboardingAuthError = msg
                } else if (showToast) {
                    snackbarHostState.showSnackbar(msg)
                }
            }
        }
    }

    LaunchedEffect(currentCard?.id, currentCard?.url) {
        CardRepository.setActiveCard(context, currentCard)
    }

    // NFC HCE só transmite quando o cartão estiver maximizado em tela cheia e virado para a FRENTE
    val shouldBroadcastNfc = isCardExpanded &&
        !isExpandedFlippedToQr &&
        currentCard != null &&
        currentCard.url.isNotBlank() &&
        !showSplash &&
        !showOnboarding &&
        editingCard == null &&
        !showPresetsSheet &&
        !showTeamImportSheet

    LaunchedEffect(shouldBroadcastNfc) {
        onNfcEmissionActiveChanged(shouldBroadcastNfc)
    }

    LaunchedEffect(isCardExpanded) {
        onCardExpandedChanged(isCardExpanded)
    }

    LaunchedEffect(launchExpandedRequestCount) {
        if (launchExpandedRequestCount > 0) {
            showSplash = false
            val targetCard = currentCard
            if (targetCard != null) {
                showOnboarding = false
                showPresetsSheet = false
                showTeamImportSheet = false
                editingCard = null
                selectedTab = AppTab.WALLET
                isExpandedFlippedToQr = targetCard.defaultToQr
                isCardExpanded = true
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onNfcEmissionActiveChanged(false)
            onCardExpandedChanged(false)
        }
    }

    // Sincronização silenciosa automática na abertura quando já estiver logado
    LaunchedEffect(Unit) {
        if (CloudSyncManager.currentUser(context) != null) {
            runFullCloudSync(showToast = false)
        }
    }

    LaunchedEffect(Unit) {
        NfcEvents.linkTransferred.collect { event ->
            onNfcTransferHaptic()
            val updatedCards = cards.map { card ->
                if (card.id == event.cardId) card.copy(nfcTapCount = event.totalTaps) else card
            }
            cards = updatedCards
            last7Days = CardRepository.loadLast7DaysTaps(context)
            syncToCloudInBackground(nextCards = updatedCards)
            justTransferred = true
            delay(2800)
            justTransferred = false
        }
    }

    fun openCardExpanded(card: SmartCard, forceQr: Boolean = false) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        activeCardId = card.id
        CardRepository.setActiveCard(context, card)
        isExpandedFlippedToQr = if (forceQr) true else card.defaultToQr
        isCardExpanded = true
    }

    fun signInWithGoogleAndSync(fromOnboarding: Boolean = false) {
        if (isSyncingCloud) return
        scope.launch {
            isSyncingCloud = true
            onboardingAuthError = null
            val authRes = CloudSyncManager.signInWithGoogle(context)
            authRes.onSuccess { user ->
                cloudUser = user
                isSyncingCloud = false
                if (!fromOnboarding) {
                    snackbarHostState.showSnackbar("Conectado como ${user.email}")
                }
                runFullCloudSync(showToast = !fromOnboarding)
            }.onFailure { err ->
                isSyncingCloud = false
                val msg = err.message ?: "Erro ao conectar com Google"
                if (fromOnboarding) {
                    onboardingAuthError = msg
                } else {
                    snackbarHostState.showSnackbar(msg)
                }
            }
        }
    }

    AvalieRapidoTheme(
        accentStyle = appAccentStyle,
        activeCardTheme = currentCard?.theme
    ) {
        if (showPrivacyNotice) {
            AlertDialog(
                onDismissRequest = { showPrivacyNotice = false },
                title = { Text("Privacidade no protótipo") },
                text = {
                    Text(
                        if (cloudAvailable) {
                            "Os cartões ficam no aparelho. Se você entrar em uma conta, a sincronização " +
                                "também usa o projeto Firebase configurado nesta instalação."
                        } else {
                            "Os cartões, logos e contadores ficam no aparelho. Esta versão não exige conta " +
                                "nem sincroniza com um servidor. Os links dos cartões podem abrir serviços externos."
                        }
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showPrivacyNotice = false }) { Text("Fechar") }
                }
            )
        }

        if (showOnboarding && !showSplash) {
            OnboardingFlow(
                connectedEmail = cloudUser?.email,
                isSigningIn = isSyncingCloud,
                authErrorMessage = onboardingAuthError,
                onSignInWithGoogle = if (cloudAvailable) {
                    { signInWithGoogleAndSync(fromOnboarding = true) }
                } else {
                    null
                },
                onFinish = { firstCard ->
                    val updated = listOf(firstCard) + cards
                    cards = updated
                    activeCardId = firstCard.id
                    CardRepository.saveCards(context, updated, firstCard.id)
                    CardRepository.setOnboardingDone(context, true)
                    syncToCloudInBackground(nextCards = updated, nextActiveId = firstCard.id)
                    showOnboarding = false
                    selectedTab = AppTab.WALLET
                },
                onSkip = {
                    CardRepository.setOnboardingDone(context, true)
                    showOnboarding = false
                }
            )
            return@AvalieRapidoTheme
        }

        Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
            // Iluminação OLED Obsidian sutil em Motion (zero azul-marinho — padrão PicPay Epic / Revolut Ultra!)
            HomeAtmosphericBackdrop(
                theme = currentCard?.theme ?: CardTheme.CARBON_BLACK,
                accentColor = LocalAppAccent.current.primary,
                tilt = tilt,
                modifier = Modifier.fillMaxSize()
            )

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (isCardExpanded) 16.dp else 88.dp)
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220))) togetherWith
                                fadeOut(tween(150))
                        },
                        label = "main_tab_transition"
                    ) { tab ->
                        when (tab) {
                            AppTab.WALLET -> WalletTabContent(
                                cards = cards,
                                activeCard = currentCard,
                                last7Days = last7Days,
                                monthlyGoal = ownerProfile.monthlyGoal,
                                ownerName = cloudUser?.displayName?.takeIf { ownerProfile.displayName == "Minha Empresa" }
                                    ?: ownerProfile.displayName,
                                isCloudConnected = cloudUser != null,
                                nfcState = nfcState,
                                justTransferred = justTransferred,
                                tilt = tilt,
                                onOpenCardExpanded = { card, forceQr -> openCardExpanded(card, forceQr) },
                                onSelectCard = { chosen ->
                                    activeCardId = chosen.id
                                    CardRepository.setActiveCard(context, chosen)
                                },
                                onOpenNfcSettings = onOpenNfcSettings,
                                onEditActiveCard = {
                                    currentCard?.let {
                                        editingCard = it
                                        editingIsNew = false
                                    }
                                },
                                onShareActiveCard = { currentCard?.let(onShareCard) },
                                onAddNewCard = { showPresetsSheet = true },
                                onImportFromTeam = { showTeamImportSheet = true },
                                onOpenStudio = { selectedTab = AppTab.STUDIO },
                                onOpenMetrics = { selectedTab = AppTab.METRICS },
                                onOpenAccount = { selectedTab = AppTab.ACCOUNT }
                            )

                            AppTab.METRICS -> DashboardScreen(
                                cards = cards,
                                last7Days = last7Days,
                                monthlyGoal = ownerProfile.monthlyGoal,
                                onChangeGoal = { newGoal ->
                                    val updatedProfile = ownerProfile.copy(monthlyGoal = newGoal)
                                    ownerProfile = updatedProfile
                                    CardRepository.saveOwnerProfile(context, updatedProfile)
                                    syncToCloudInBackground(nextProfile = updatedProfile)
                                },
                                onResetCounts = {
                                    val cleared = cards.map { it.copy(nfcTapCount = 0) }
                                    cards = cleared
                                    CardRepository.saveCards(context, cleared, currentCard?.id)
                                    CardRepository.clearDailyTapMetrics(context)
                                    last7Days = CardRepository.loadLast7DaysTaps(context)
                                    syncToCloudInBackground(nextCards = cleared)
                                    scope.launch { snackbarHostState.showSnackbar("Estatísticas zeradas") }
                                }
                            )

                            AppTab.STUDIO -> StudioScreen(
                                activeCard = currentCard,
                                nfcEnabled = nfcState == NfcHardwareState.ENABLED,
                                tilt = tilt,
                                onUpdateActiveCard = { updated ->
                                    val updatedList = cards.map { if (it.id == updated.id) updated else it }
                                    cards = updatedList
                                    CardRepository.saveCards(context, updatedList, updated.id)
                                    syncToCloudInBackground(nextCards = updatedList, nextActiveId = updated.id)
                                },
                                onPreviewCardExpanded = { currentCard?.let { openCardExpanded(it) } },
                                onOpenFullEditor = {
                                    currentCard?.let {
                                        editingCard = it
                                        editingIsNew = false
                                    }
                                },
                                onCreateNewCard = { showPresetsSheet = true },
                                onExportPoster = { currentCard?.let(onExportPoster) },
                                onWritePhysicalTag = { currentCard?.let(onStartWritePhysicalTag) },
                                onShareToTeam = { currentCard?.let(onShareToTeam) },
                                onImportFromTeam = { showTeamImportSheet = true }
                            )

                            AppTab.ACCOUNT -> AccountScreen(
                                profile = ownerProfile,
                                cardsCount = cards.size,
                                cloudUser = cloudUser,
                                cloudAvailable = cloudAvailable,
                                isSyncingCloud = isSyncingCloud,
                                lastSyncLabel = lastSyncLabel,
                                appAccentStyle = appAccentStyle,
                                onChangeAppAccent = { newStyle ->
                                    appAccentStyle = newStyle
                                    CardRepository.saveAppAccentId(context, newStyle.id)
                                },
                                onSignInWithGoogle = { signInWithGoogleAndSync(fromOnboarding = false) },
                                onSignInWithEmail = { email, password, createNew ->
                                    scope.launch {
                                        isSyncingCloud = true
                                        val authRes = CloudSyncManager.signInOrCreateWithEmail(email, password, createNew)
                                        authRes.onSuccess { user ->
                                            cloudUser = user
                                            isSyncingCloud = false
                                            snackbarHostState.showSnackbar("Conta conectada: ${user.email}")
                                            runFullCloudSync(showToast = true)
                                        }.onFailure { err ->
                                            isSyncingCloud = false
                                            snackbarHostState.showSnackbar(err.message ?: "Não foi possível entrar com e-mail")
                                        }
                                    }
                                },
                                onSyncCloudNow = { runFullCloudSync(showToast = true) },
                                onSignOutCloud = {
                                    scope.launch {
                                        CloudSyncManager.signOut(context)
                                        cloudUser = null
                                        lastSyncLabel = null
                                        snackbarHostState.showSnackbar("Desconectado da nuvem (seus cartões continuam neste aparelho)")
                                    }
                                },
                                onDeleteCloudAccount = {
                                    scope.launch {
                                        isSyncingCloud = true
                                        val res = CloudSyncManager.deleteAccountAndCloudData(context)
                                        isSyncingCloud = false
                                        res.onSuccess {
                                            cards.forEach { CardRepository.deleteLogoFile(it.logoPath) }
                                            cards = emptyList()
                                            activeCardId = null
                                            ownerProfile = com.avalierapido.app.data.OwnerProfile()
                                            CardRepository.saveCards(context, emptyList(), null)
                                            CardRepository.saveOwnerProfile(context, ownerProfile)
                                            CardRepository.clearDailyTapMetrics(context)
                                            last7Days = CardRepository.loadLast7DaysTaps(context)
                                            cloudUser = null
                                            lastSyncLabel = null
                                            isCardExpanded = false
                                            snackbarHostState.showSnackbar("Conta e dados excluídos permanentemente")
                                        }.onFailure { err ->
                                            snackbarHostState.showSnackbar(err.message ?: "Erro ao excluir conta")
                                        }
                                    }
                                },
                                onOpenPrivacyPolicy = {
                                    showPrivacyNotice = true
                                },
                                onSaveProfile = { updated ->
                                    ownerProfile = updated
                                    CardRepository.saveOwnerProfile(context, updated)
                                    syncToCloudInBackground(nextProfile = updated)
                                    scope.launch { snackbarHostState.showSnackbar("Perfil atualizado") }
                                },
                                onOpenNfcSettings = onOpenNfcSettings,
                                onReplayOnboarding = { showOnboarding = true },
                                onExportActiveCardTeamCode = { currentCard?.let(onShareToTeam) }
                            )
                        }
                    }

                    // Barra de navegação flutuante com fade OLED na base
                    AnimatedVisibility(
                        visible = !isCardExpanded,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xEB040406),
                                            ObsidianBg
                                        )
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            FloatingBlackBottomNav(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it }
                            )
                        }
                    }
                }
            }

            // MODO CARTÃO VERTICAL EM PÉ (Inclinação 3D real + Palco Motion + 3D Flip idêntico frente/verso)
            if (isCardExpanded && currentCard != null) {
                ExpandedVerticalBlackCardOverlay(
                    card = currentCard,
                    isFlippedToQr = isExpandedFlippedToQr,
                    nfcState = nfcState,
                    justTransferred = justTransferred,
                    clientLockMode = clientLockMode,
                    highBrightnessMode = highBrightnessMode,
                    tilt = tilt,
                    onFlipToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isExpandedFlippedToQr = !isExpandedFlippedToQr
                    },
                    onToggleClientLock = { locked ->
                        clientLockMode = locked
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                if (locked) "Modo Cliente travado — segure o cadeado p/ sair"
                                else "Modo Cliente destravado"
                            )
                        }
                    },
                    onClientLockHint = {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar("Segure o cadeado por 1 segundo para sair")
                        }
                    },
                    onToggleBrightnessMode = {
                        onToggleBrightnessMode()
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                if (!highBrightnessMode) "Brilho máximo ligado" else "Brilho normal"
                            )
                        }
                    },
                    onOpenNfcSettings = onOpenNfcSettings,
                    onConfigureMissingLink = {
                        clientLockMode = false
                        isCardExpanded = false
                        editingCard = currentCard
                        editingIsNew = false
                    },
                    onDismiss = {
                        clientLockMode = false
                        isCardExpanded = false
                    }
                )
            }

            if (showSplash) {
                SplashOverlay(onFinished = { showSplash = false })
            }
        }

        if (showPresetsSheet) {
            QuickPresetsSheet(
                onDismiss = { showPresetsSheet = false },
                onSelectPreset = { newTemplate ->
                    showPresetsSheet = false
                    editingCard = newTemplate
                    editingIsNew = true
                },
                onOpenTeamImport = {
                    showPresetsSheet = false
                    showTeamImportSheet = true
                }
            )
        }

        if (showTeamImportSheet) {
            TeamImportSheet(
                onDismiss = { showTeamImportSheet = false },
                onImportCard = { imported ->
                    val updatedList = cards + imported
                    cards = updatedList
                    activeCardId = imported.id
                    CardRepository.saveCards(context, updatedList, imported.id)
                    syncToCloudInBackground(nextCards = updatedList, nextActiveId = imported.id)
                    showTeamImportSheet = false
                    selectedTab = AppTab.WALLET
                    scope.launch {
                        snackbarHostState.showSnackbar("Cartão \"${imported.title}\" adicionado à Carteira!")
                    }
                }
            )
        }

        val activeEditorCard = editingCard
        if (activeEditorCard != null) {
            val currentIdx = cards.indexOfFirst { it.id == activeEditorCard.id }.coerceAtLeast(0)
            CardEditorSheet(
                card = activeEditorCard,
                isNewCard = editingIsNew,
                cardIndex = currentIdx,
                totalCards = cards.size,
                nfcAvailable = nfcState == NfcHardwareState.ENABLED,
                onDismiss = { editingCard = null },
                onSave = { updated ->
                    val safeCard = updated.copy(
                        title = updated.title.trim().ifBlank { "Meu Cartão" }
                    )
                    val updatedList = if (editingIsNew) {
                        cards + safeCard
                    } else {
                        cards.map { if (it.id == safeCard.id) safeCard else it }
                    }
                    cards = updatedList
                    activeCardId = safeCard.id
                    CardRepository.saveCards(context, updatedList, safeCard.id)
                    syncToCloudInBackground(nextCards = updatedList, nextActiveId = safeCard.id)
                    editingCard = null
                    selectedTab = AppTab.WALLET
                },
                onDuplicate = { source ->
                    val copy = source.copy(
                        id = UUID.randomUUID().toString(),
                        title = "${source.title} (cópia)",
                        nfcTapCount = 0
                    )
                    val updatedList = cards + copy
                    cards = updatedList
                    activeCardId = copy.id
                    CardRepository.saveCards(context, updatedList, copy.id)
                    syncToCloudInBackground(nextCards = updatedList, nextActiveId = copy.id)
                    editingCard = null
                },
                onMove = { delta ->
                    val from = cards.indexOfFirst { it.id == activeEditorCard.id }
                    val to = (from + delta).coerceIn(0, cards.lastIndex)
                    if (from >= 0 && from != to) {
                        val mutable = cards.toMutableList()
                        val item = mutable.removeAt(from)
                        mutable.add(to, item)
                        cards = mutable
                        CardRepository.saveCards(context, mutable, item.id)
                        syncToCloudInBackground(nextCards = mutable, nextActiveId = item.id)
                    }
                },
                onDelete = { target ->
                    val removedIndex = cards.indexOfFirst { it.id == target.id }.coerceAtLeast(0)
                    val updatedList = cards.filterNot { it.id == target.id }
                    CardRepository.deleteLogoFile(target.logoPath)
                    cards = updatedList
                    val nextActiveId = updatedList.getOrNull(removedIndex.coerceAtMost(updatedList.lastIndex))?.id
                    activeCardId = nextActiveId
                    CardRepository.saveCards(context, updatedList, nextActiveId)
                    syncToCloudInBackground(
                        nextCards = updatedList,
                        nextActiveId = nextActiveId,
                        deletedId = target.id
                    )
                    editingCard = null
                    if (updatedList.isEmpty()) {
                        isCardExpanded = false
                    }
                },
                onExportPoster = { cardToExport ->
                    editingCard = null
                    onExportPoster(cardToExport)
                },
                onWritePhysicalTag = { cardToWrite ->
                    editingCard = null
                    onStartWritePhysicalTag(cardToWrite)
                },
                onShareToTeam = { cardToTeam ->
                    editingCard = null
                    onShareToTeam(cardToTeam)
                },
                onOpenMetrics = {
                    editingCard = null
                    selectedTab = AppTab.METRICS
                },
                onOpenUrl = onOpenUrl
            )
        }

        if (tagWriteCard != null) {
            WriteTagDialog(
                card = tagWriteCard,
                result = tagWriteResult,
                onResetResult = onResetWriteResult,
                onDismiss = onStopWritePhysicalTag
            )
        }
    }
}

@Composable
private fun HomeAtmosphericBackdrop(
    theme: CardTheme,
    accentColor: Color,
    tilt: CardTilt,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "home_ambient_motion")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "home_aura_phase"
    )

    val primaryAura = remember(theme, accentColor) {
        when (theme) {
            CardTheme.CARBON_BLACK -> accentColor
            CardTheme.EPIC_BLACK -> Color(0xFF11C76F)
            CardTheme.REVOLUT_ULTRA -> Color(0xFFE5E7EB)
            CardTheme.INTER_WIN -> Color(0xFFFF7A00)
            CardTheme.PRISM_BLACK -> Color(0xFF38BDF8)
            CardTheme.MIDNIGHT_GOLD -> Color(0xFFF5B82E)
            CardTheme.ULTRAVIOLET, CardTheme.NEON_PURPLE -> Color(0xFFA855F7)
            CardTheme.EMERALD -> Color(0xFF10B981)
            CardTheme.RUBY -> Color(0xFFF43F5E)
            CardTheme.SUNSET -> Color(0xFFFF6A00)
            CardTheme.ROYAL_BLUE -> Color(0xFF3B82F6)
            CardTheme.ROSE_GOLD -> Color(0xFFF2B8A2)
            CardTheme.GRAPHITE, CardTheme.CLEAN_WHITE -> Color(0xFFA1A1AA)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Fundo preto OLED neutro puro (sem azul-marinho!)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0A0B0E), ObsidianBg, Color(0xFF020203))
            )
        )
        val c1 = Offset(
            x = w * (0.42f + 0.14f * cos(phase)) - tilt.x * w * 0.06f,
            y = h * (0.12f + 0.04f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryAura.copy(alpha = 0.13f), primaryAura.copy(alpha = 0.02f), Color.Transparent),
                center = c1,
                radius = w * 0.88f
            ),
            radius = w * 0.88f,
            center = c1
        )
    }
}

@Composable
private fun WalletTabContent(
    cards: List<SmartCard>,
    activeCard: SmartCard?,
    last7Days: List<DailyTapPoint>,
    monthlyGoal: Int,
    ownerName: String,
    isCloudConnected: Boolean,
    nfcState: NfcHardwareState,
    justTransferred: Boolean,
    tilt: CardTilt,
    onOpenCardExpanded: (SmartCard, Boolean) -> Unit,
    onSelectCard: (SmartCard) -> Unit,
    onOpenNfcSettings: () -> Unit,
    onEditActiveCard: () -> Unit,
    onShareActiveCard: () -> Unit,
    onAddNewCard: () -> Unit,
    onImportFromTeam: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenMetrics: () -> Unit,
    onOpenAccount: () -> Unit
) {
    val accent = LocalAppAccent.current
    val avatarInitials = remember(ownerName) {
        ownerName.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "AA" }
    }
    val weeklyTaps = remember(last7Days) { last7Days.sumOf { it.count } }
    val totalTaps = remember(cards) { cards.sumOf { it.nfcTapCount } }
    val goalProgress = remember(totalTaps, monthlyGoal) {
        (totalTaps.toFloat() / monthlyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        // 1. Cabeçalho minimalista estilo PicPay Epic / Revolut Ultra
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Avalie",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Aí",
                        color = accent.primary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NfcStatusPill(
                    state = nfcState,
                    justTransferred = false,
                    mode = NfcPresentationMode.STANDBY,
                    onOpenNfcSettings = onOpenNfcSettings
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ObsidianSurfaceElevated)
                        .border(
                            1.dp,
                            if (isCloudConnected) Color(0xFF11C76F).copy(alpha = 0.70f)
                            else Color.White.copy(alpha = 0.16f),
                            CircleShape
                        )
                        .clickable(onClick = onOpenAccount),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = avatarInitials,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (activeCard == null) {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                EmptyBlackWalletState(
                    onCreateFirstCard = onAddNewCard,
                    onImportTeamCard = onImportFromTeam
                )
            }
        } else {
            // 2. Cartão Black Protagonista (com carrossel lateral real quando há 2+ cartões)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (cards.size == 1) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        WalletStealthCard(
                            card = activeCard,
                            nfcEnabled = nfcState == NfcHardwareState.ENABLED,
                            tilt = tilt,
                            onClick = { onOpenCardExpanded(activeCard, false) }
                        )
                    }
                } else {
                    val activeIdx = cards.indexOfFirst { it.id == activeCard.id }.coerceAtLeast(0)
                    val pagerState = rememberPagerState(
                        initialPage = activeIdx,
                        pageCount = { cards.size }
                    )

                    LaunchedEffect(activeIdx) {
                        if (pagerState.currentPage != activeIdx && activeIdx in cards.indices) {
                            pagerState.animateScrollToPage(activeIdx)
                        }
                    }

                    LaunchedEffect(pagerState.currentPage, cards.size) {
                        val pageCard = cards.getOrNull(pagerState.currentPage)
                        if (pageCard != null && pageCard.id != activeCard.id) {
                            onSelectCard(pageCard)
                        }
                    }

                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 22.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val item = cards[page]
                        WalletStealthCard(
                            card = item,
                            nfcEnabled = nfcState == NfcHardwareState.ENABLED,
                            tilt = tilt,
                            onClick = { onOpenCardExpanded(item, false) }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(cards.size) { idx ->
                            val isCurrent = idx == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(if (isCurrent) 22.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) accent.primary else Color(0xFF2D2F39))
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NfcWavesCustomIcon(
                        tint = if (nfcState == NfcHardwareState.ENABLED) Color(0xFF11C76F) else ObsidianTextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Toque no cartão para apresentar e ativar o NFC",
                        color = ObsidianTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 3. 4 Ações Rápidas Circulares estilo Revolut Ultra / PicPay Epic (ícones 100% autorais!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                WalletCircleAction(
                    label = "Apresentar",
                    highlighted = true,
                    accent = accent,
                    onClick = { onOpenCardExpanded(activeCard, false) }
                ) { tint ->
                    ActionPresentCardIcon(tint = tint, modifier = Modifier.size(23.dp))
                }
                WalletCircleAction(
                    label = "QR Code",
                    accent = accent,
                    onClick = { onOpenCardExpanded(activeCard, true) }
                ) { tint ->
                    ActionQrFrameIcon(tint = tint, modifier = Modifier.size(22.dp))
                }
                WalletCircleAction(
                    label = "Editar",
                    accent = accent,
                    onClick = onEditActiveCard
                ) { tint ->
                    ActionStudioEditIcon(tint = tint, modifier = Modifier.size(22.dp))
                }
                WalletCircleAction(
                    label = "Novo",
                    accent = accent,
                    onClick = onAddNewCard
                ) { tint ->
                    ActionAddCardIcon(tint = tint, modifier = Modifier.size(22.dp))
                }
            }

            // 4. Card fino "Pulso da Semana" (Carvão OLED + borda cabelo-de-anjo)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
                    .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenMetrics)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.primary.copy(alpha = 0.13f))
                                .border(0.8.dp, accent.primary.copy(alpha = 0.32f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            ToolPulseIcon(tint = accent.primary, modifier = Modifier.size(19.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pulso da semana",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (weeklyTaps == 0) "Pronto p/ aproximações NFC"
                                else "$weeklyTaps leituras nos últimos 7 dias",
                                color = ObsidianTextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "$totalTaps",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF525661),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(ObsidianDivider)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(goalProgress.coerceAtLeast(if (totalTaps > 0) 0.04f else 0f))
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(accent.primary, accent.primaryLight))
                                )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Meta mensal",
                            color = Color(0xFF6B707D),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$totalTaps / $monthlyGoal",
                            color = ObsidianTextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 5. Atalhos limpos sem redundância (ferramentas completas moram na aba Estúdio!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletQuickShortcutPill(
                    title = "Compartilhar",
                    subtitle = "Enviar link",
                    onClick = onShareActiveCard,
                    modifier = Modifier.weight(1f),
                    iconContent = { c -> ToolShareLinkIcon(tint = c, modifier = Modifier.size(17.dp)) }
                )
                WalletQuickShortcutPill(
                    title = "Placa HD",
                    subtitle = "Estúdio & NFC",
                    onClick = onOpenStudio,
                    modifier = Modifier.weight(1f),
                    iconContent = { c -> ToolPosterIcon(tint = c, modifier = Modifier.size(17.dp)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }
}

@Composable
private fun WalletCircleAction(
    label: String,
    accent: ResolvedAppAccent,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    iconContent: @Composable (Color) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "action_spring"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier
            .width(74.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = if (highlighted) 14.dp else 8.dp,
                    shape = CircleShape,
                    ambientColor = if (highlighted) accent.primary else Color.Black,
                    spotColor = if (highlighted) accent.primary else Color.Black
                )
                .clip(CircleShape)
                .background(
                    if (highlighted) {
                        Brush.linearGradient(listOf(accent.primaryLight, accent.primary, accent.primaryDeep))
                    } else {
                        Brush.linearGradient(listOf(Color(0xFF1A1B22), Color(0xFF0E0F14)))
                    }
                )
                .border(
                    width = 1.dp,
                    brush = glassBorderBrush(accent.primary, highlighted = highlighted),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            iconContent(if (highlighted) accent.onPrimary else Color(0xFFECEEF2))
        }
        Text(
            text = label,
            color = if (highlighted) Color.White else Color(0xFFB4B8C4),
            fontSize = 11.sp,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WalletQuickShortcutPill(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable (Color) -> Unit
) {
    val accent = LocalAppAccent.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, ObsidianSurface)))
            .border(1.dp, glassBorderBrush(accent.primary), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(0.7.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            iconContent(Color(0xFFE5E7EB))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = ObsidianTextMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyBlackWalletState(
    onCreateFirstCard: () -> Unit,
    onImportTeamCard: () -> Unit
) {
    val accent = LocalAppAccent.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.586f)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(ObsidianSurfaceElevated, Color(0xFF060608))))
                .clickable(onClick = onCreateFirstCard),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.18f),
                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                    style = Stroke(
                        width = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                    )
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(accent.primary.copy(alpha = 0.14f))
                        .border(1.dp, accent.primary.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = accent.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Sua Carteira Black está vazia",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Crie seu primeiro cartão NFC + QR Code em 30 segundos",
                    color = ObsidianTextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Button(
            onClick = onCreateFirstCard,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent.primary,
                contentColor = accent.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Criar meu primeiro cartão",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        OutlinedButton(
            onClick = onImportTeamCard,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GroupAdd,
                contentDescription = null,
                tint = accent.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Importar cartão da equipe",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FloatingBlackBottomNav(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val accent = LocalAppAccent.current
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(24.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(Color(0xFF0D0E12))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.04f))
                ),
                shape = shape
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) accent.primary.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                when (tab) {
                    AppTab.WALLET -> NavWalletIcon(selected = selected, activeColor = accent.primary)
                    AppTab.METRICS -> NavMetricsIcon(selected = selected, activeColor = accent.primary)
                    AppTab.STUDIO -> NavStudioIcon(selected = selected, activeColor = accent.primary)
                    AppTab.ACCOUNT -> NavAccountIcon(selected = selected, activeColor = accent.primary)
                }
                Text(
                    text = tab.label,
                    color = if (selected) accent.primary else Color(0xFF7B808C),
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}
