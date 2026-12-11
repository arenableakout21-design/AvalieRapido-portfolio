package com.avalierapido.app.nfc

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable

sealed class TagWriteResult {
    data class Success(val url: String) : TagWriteResult()
    data class Error(val message: String) : TagWriteResult()
}

/**
 * Grava o link do card em uma tag ou cartão NFC físico (NTAG213 / NTAG215 / NTAG216).
 */
object NfcTagWriter {

    fun writeUriToTag(tag: Tag, rawUrl: String): TagWriteResult {
        val normalized = NdefMessageBuilder.normalizeUrl(rawUrl)
        val record = NdefRecord.createUri(normalized)
        val message = NdefMessage(arrayOf(record))
        val byteSize = message.toByteArray().size

        val ndef = Ndef.get(tag)
        if (ndef != null) {
            return runCatching {
                ndef.connect()
                if (!ndef.isWritable) {
                    return TagWriteResult.Error("Esta tag NFC está bloqueada somente para leitura.")
                }
                if (ndef.maxSize < byteSize) {
                    return TagWriteResult.Error(
                        "Tag muito pequena (${ndef.maxSize} bytes; o link precisa de $byteSize bytes)."
                    )
                }
                ndef.writeNdefMessage(message)
                TagWriteResult.Success(normalized)
            }.getOrElse { err ->
                TagWriteResult.Error("Não foi possível gravar: mantenha a tag encostada por 1 segundo. (${err.localizedMessage ?: "erro de comunicação"})")
            }.also {
                runCatching { ndef.close() }
            }
        }

        val formatable = NdefFormatable.get(tag)
        if (formatable != null) {
            return runCatching {
                formatable.connect()
                formatable.format(message)
                TagWriteResult.Success(normalized)
            }.getOrElse { err ->
                TagWriteResult.Error("Falha ao formatar e gravar a tag: ${err.localizedMessage ?: "tente novamente"}")
            }.also {
                runCatching { formatable.close() }
            }
        }

        return TagWriteResult.Error("Este cartão/tag não suporta gravação NDEF (use NTAG213/215/216).")
    }
}
