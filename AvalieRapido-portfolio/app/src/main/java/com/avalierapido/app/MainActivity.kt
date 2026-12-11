package com.avalierapido.app

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.nfc.NfcAdapter
import android.nfc.cardemulation.CardEmulation
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.avalierapido.app.export.CardPosterExporter
import com.avalierapido.app.model.CardShareCodec
import com.avalierapido.app.model.SmartCard
import com.avalierapido.app.nfc.NdefHostApduService
import com.avalierapido.app.nfc.NdefMessageBuilder
import com.avalierapido.app.nfc.NfcEvents
import com.avalierapido.app.nfc.NfcTagWriter
import com.avalierapido.app.nfc.TagWriteResult
import com.avalierapido.app.ui.AvalieRapidoApp
import com.avalierapido.app.ui.components.NfcHardwareState
import com.avalierapido.app.ui.theme.AvalieRapidoTheme

class MainActivity : ComponentActivity() {

    private var nfcState by mutableStateOf(NfcHardwareState.UNSUPPORTED)
    private var highBrightnessMode by mutableStateOf(false)
    private var tagWriteCard by mutableStateOf<SmartCard?>(null)
    private var tagWriteResult by mutableStateOf<TagWriteResult?>(null)
    private var launchExpandedRequestCount by mutableIntStateOf(0)
    private var startWithoutSplash by mutableStateOf(false)
    private var isActivityResumed = false
    private var cardEmissionRequested = false
    private var keepScreenOnForExpandedCard = false

    private val nfcStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == NfcAdapter.ACTION_ADAPTER_STATE_CHANGED) {
                refreshNfcState()
                applyNfcHardwareMode()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        NfcEvents.isCardEmissionActive = false
        handleLaunchIntent(intent)
        refreshNfcState()

        setContent {
            AvalieRapidoTheme {
                AvalieRapidoApp(
                    nfcState = nfcState,
                    highBrightnessMode = highBrightnessMode,
                    tagWriteCard = tagWriteCard,
                    tagWriteResult = tagWriteResult,
                    launchExpandedRequestCount = launchExpandedRequestCount,
                    skipInitialSplash = startWithoutSplash,
                    onNfcEmissionActiveChanged = { active -> updateCardEmissionRequested(active) },
                    onCardExpandedChanged = { expanded -> updateKeepScreenOnForCard(expanded) },
                    onToggleBrightnessMode = { toggleBrightnessMode() },
                    onOpenNfcSettings = { openNfcSettings() },
                    onShareCard = { card -> shareCardLink(card) },
                    onShareToTeam = { card -> shareCardToTeam(card) },
                    onExportPoster = { card -> exportAndSharePoster(card) },
                    onStartWritePhysicalTag = { card -> startPhysicalTagWriter(card) },
                    onResetWriteResult = { tagWriteResult = null },
                    onStopWritePhysicalTag = { stopPhysicalTagWriter() },
                    onOpenUrl = { rawUrl -> openUrlInBrowser(rawUrl) },
                    onNfcTransferHaptic = { triggerTransferHaptic() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_EXPANDED, false) == true) {
            startWithoutSplash = true
            launchExpandedRequestCount += 1
            intent.removeExtra(EXTRA_OPEN_EXPANDED)
        }
    }

    override fun onResume() {
        super.onResume()
        isActivityResumed = true
        refreshNfcState()
        registerNfcReceiver()
        applyNfcHardwareMode()
    }

    override fun onPause() {
        isActivityResumed = false
        NfcEvents.isCardEmissionActive = false
        disablePhysicalTagReaderMode()
        releaseForegroundHceControl()
        unregisterNfcReceiver()
        super.onPause()
    }

    private fun updateCardEmissionRequested(active: Boolean) {
        if (cardEmissionRequested == active) return
        cardEmissionRequested = active
        applyNfcHardwareMode()
    }

    private fun applyNfcHardwareMode() {
        if (!isActivityResumed) {
            NfcEvents.isCardEmissionActive = false
            return
        }

        val writeTarget = tagWriteCard
        if (writeTarget != null) {
            NfcEvents.isCardEmissionActive = false
            releaseForegroundHceControl()
            enablePhysicalTagReaderMode(writeTarget)
            return
        }

        disablePhysicalTagReaderMode()
        if (cardEmissionRequested) {
            NfcEvents.isCardEmissionActive = true
            enableForegroundHcePriority()
        } else {
            NfcEvents.isCardEmissionActive = false
            pauseForegroundHceEmission()
        }
    }

    private fun refreshNfcState() {
        val adapter = NfcAdapter.getDefaultAdapter(this)
        val hasHce = packageManager.hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION)
        nfcState = when {
            adapter == null || !hasHce -> NfcHardwareState.UNSUPPORTED
            adapter.isEnabled -> NfcHardwareState.ENABLED
            else -> NfcHardwareState.DISABLED
        }
    }

    private fun registerNfcReceiver() {
        val filter = IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED)
        ContextCompat.registerReceiver(
            this,
            nfcStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    private fun unregisterNfcReceiver() {
        runCatching { unregisterReceiver(nfcStateReceiver) }
    }

    private fun enableForegroundHcePriority() {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
        runCatching {
            val emulation = CardEmulation.getInstance(adapter)
            emulation.setPreferredService(
                this,
                ComponentName(this, NdefHostApduService::class.java)
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            runCatching {
                adapter.setDiscoveryTechnology(
                    this,
                    NfcAdapter.FLAG_READER_DISABLE,
                    NfcAdapter.FLAG_LISTEN_KEEP
                )
            }
        }
    }

    private fun pauseForegroundHceEmission() {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
        runCatching {
            CardEmulation.getInstance(adapter).unsetPreferredService(this)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            runCatching {
                adapter.setDiscoveryTechnology(
                    this,
                    NfcAdapter.FLAG_READER_KEEP,
                    NfcAdapter.FLAG_LISTEN_DISABLE
                )
            }
        }
    }

    private fun releaseForegroundHceControl() {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            runCatching {
                adapter.resetDiscoveryTechnology(this)
            }
        }
        runCatching {
            CardEmulation.getInstance(adapter).unsetPreferredService(this)
        }
    }

    private fun startPhysicalTagWriter(card: SmartCard) {
        tagWriteCard = card
        tagWriteResult = null
        applyNfcHardwareMode()
    }

    private fun stopPhysicalTagWriter() {
        tagWriteCard = null
        tagWriteResult = null
        applyNfcHardwareMode()
    }

    private fun enablePhysicalTagReaderMode(card: SmartCard) {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
        val flags = NfcAdapter.FLAG_READER_NFC_A or
            NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_NFC_F or
            NfcAdapter.FLAG_READER_NFC_V
        runCatching {
            adapter.enableReaderMode(
                this,
                { tag ->
                    if (tagWriteResult != null) return@enableReaderMode
                    val writeResult = NfcTagWriter.writeUriToTag(tag, card.url)
                    runOnUiThread {
                        tagWriteResult = writeResult
                        if (writeResult is TagWriteResult.Success) {
                            triggerTransferHaptic()
                        }
                    }
                },
                flags,
                null
            )
        }
    }

    private fun disablePhysicalTagReaderMode() {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
        runCatching { adapter.disableReaderMode(this) }
    }

    private fun updateKeepScreenOnForCard(expanded: Boolean) {
        if (keepScreenOnForExpandedCard == expanded) return
        keepScreenOnForExpandedCard = expanded
        updateKeepScreenOnFlag()
    }

    private fun updateKeepScreenOnFlag() {
        if (highBrightnessMode || keepScreenOnForExpandedCard) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun toggleBrightnessMode() {
        highBrightnessMode = !highBrightnessMode
        val params = window.attributes
        params.screenBrightness =
            if (highBrightnessMode) 1.0f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window.attributes = params
        updateKeepScreenOnFlag()
    }

    private fun openNfcSettings() {
        val intent = Intent(Settings.ACTION_NFC_SETTINGS)
        runCatching { startActivity(intent) }.onFailure {
            runCatching { startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
        }
    }

    private fun shareCardLink(card: SmartCard) {
        val normalized = NdefMessageBuilder.normalizeUrl(card.url)
        val shareText = buildString {
            if (card.title.isNotBlank()) appendLine(card.title)
            if (card.subtitle.isNotBlank()) appendLine(card.subtitle)
            append(normalized)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Compartilhar ${card.title}"))
    }

    private fun shareCardToTeam(card: SmartCard) {
        val text = CardShareCodec.buildTeamShareMessage(card)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Enviar cartão para equipe"))
    }

    private fun exportAndSharePoster(card: SmartCard) {
        val uri = CardPosterExporter.exportPosterUri(this, card)
        if (uri == null) {
            Toast.makeText(this, "Não foi possível gerar a placa agora.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Placa QR Code — ${card.title}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Enviar ou salvar placa de balcão"))
    }

    private fun openUrlInBrowser(rawUrl: String) {
        val normalized = NdefMessageBuilder.normalizeUrl(rawUrl)
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
        }
    }

    private fun triggerTransferHaptic() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(
                VibrationEffect.createOneShot(70L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        }
    }

    companion object {
        const val EXTRA_OPEN_EXPANDED = "com.avalieai.EXTRA_OPEN_EXPANDED"
    }
}
