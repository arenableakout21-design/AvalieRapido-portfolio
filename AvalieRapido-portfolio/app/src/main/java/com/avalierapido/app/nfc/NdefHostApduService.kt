package com.avalierapido.app.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import android.util.Log
import com.avalierapido.app.data.CardRepository

/**
 * Serviço HCE que responde como uma NFC Forum Type 4 Tag contendo o link do card ativo.
 */
class NdefHostApduService : HostApduService() {

    private val engine by lazy {
        NdefType4TagEngine(
            urlProvider = { CardRepository.getActiveUrl(applicationContext) },
            onNdefReadCompleted = { url ->
                val (cardId, totalTaps) = CardRepository.incrementActiveCardTapCount(applicationContext)
                Log.i(TAG, "Leitura NDEF concluída (#$totalTaps) para: $url")
                NfcEvents.emitLinkTransferred(cardId, url, totalTaps)
            },
            isEmissionEnabled = { NfcEvents.isCardEmissionActive }
        )
    }

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        if (commandApdu == null) return NdefType4TagEngine.SW_WRONG_LENGTH
        if (!NfcEvents.isCardEmissionActive) {
            engine.reset()
            Log.d(TAG, "HCE pausado (cartão não está maximizado na frente) -> recusando APDU")
            return NdefType4TagEngine.SW_FILE_NOT_FOUND
        }
        val response = engine.processCommandApdu(commandApdu)
        Log.d(TAG, "APDU RX=${commandApdu.toHex()} -> TX=${response.toHex()}")
        return response
    }

    override fun onDeactivated(reason: Int) {
        Log.d(TAG, "HCE desativado (reason=$reason)")
        engine.reset()
    }

    companion object {
        private const val TAG = "AvalieRapidoNFC"

        private fun ByteArray.toHex(): String =
            joinToString("") { "%02X".format(it) }
    }
}
