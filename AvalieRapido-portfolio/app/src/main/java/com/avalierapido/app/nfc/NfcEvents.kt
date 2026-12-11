package com.avalierapido.app.nfc

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class NfcTransferEvent(
    val cardId: String,
    val url: String,
    val totalTaps: Int
)

/**
 * Canal leve em memória para controlar quando o emissor NFC HCE está liberado
 * e avisar a tela quando um cliente ler o cartão via NFC.
 */
object NfcEvents {
    /**
     * Só fica `true` quando o cartão está maximizado em tela cheia, virado para a FRENTE,
     * com o aplicativo em primeiro plano (e fora do gravador de tag física).
     */
    @Volatile
    var isCardEmissionActive: Boolean = false

    private val _linkTransferred = MutableSharedFlow<NfcTransferEvent>(extraBufferCapacity = 4)
    val linkTransferred: SharedFlow<NfcTransferEvent> = _linkTransferred.asSharedFlow()

    fun emitLinkTransferred(cardId: String, url: String, totalTaps: Int) {
        _linkTransferred.tryEmit(NfcTransferEvent(cardId, url, totalTaps))
    }
}
