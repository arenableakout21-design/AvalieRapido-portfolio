package com.avalierapido.app.nfc

/**
 * Máquina de estados ISO-DEP para emulação de NFC Forum Type 4 Tag (v2.0).
 *
 * Comandos suportados:
 * - SELECT NDEF Tag Application AID: D2760000850101
 * - SELECT Capability Container (CC): E103
 * - SELECT NDEF File: E104
 * - READ BINARY (com suporte a offset, Le curto, Le=00 -> 256 bytes e Le estendido)
 */
class NdefType4TagEngine(
    private val urlProvider: () -> String,
    private val onNdefReadCompleted: ((String) -> Unit)? = null,
    private val isEmissionEnabled: () -> Boolean = { true }
) {

    private enum class SelectedFile {
        NONE,
        CAPABILITY_CONTAINER,
        NDEF_FILE
    }

    private var appSelected: Boolean = false
    private var selectedFile: SelectedFile = SelectedFile.NONE
    private var cachedNdefUrl: String = ""
    private var cachedNdefFile: ByteArray = ByteArray(0)
    private var notifiedForCurrentSelection: Boolean = false

    fun processCommandApdu(commandApdu: ByteArray): ByteArray {
        if (!isEmissionEnabled()) {
            reset()
            return SW_FILE_NOT_FOUND
        }
        if (commandApdu.size < 4) return SW_WRONG_LENGTH

        val cla = commandApdu[0].toInt() and 0xFF
        val ins = commandApdu[1].toInt() and 0xFF
        val p1 = commandApdu[2].toInt() and 0xFF
        val p2 = commandApdu[3].toInt() and 0xFF

        if (cla != 0x00) return SW_CLA_NOT_SUPPORTED

        return when (ins) {
            INS_SELECT -> handleSelect(commandApdu, p1, p2)
            INS_READ_BINARY -> handleReadBinary(commandApdu, p1, p2)
            else -> SW_INS_NOT_SUPPORTED
        }
    }

    fun reset() {
        appSelected = false
        selectedFile = SelectedFile.NONE
        notifiedForCurrentSelection = false
    }

    private fun handleSelect(apdu: ByteArray, p1: Int, p2: Int): ByteArray {
        if (apdu.size < 5) return SW_WRONG_LENGTH
        val lc = apdu[4].toInt() and 0xFF
        if (apdu.size < 5 + lc) return SW_WRONG_LENGTH
        val data = apdu.copyOfRange(5, 5 + lc)

        return when {
            // SELECT by DF Name (AID)
            p1 == 0x04 && p2 == 0x00 -> {
                if (data.contentEquals(NDEF_AID)) {
                    appSelected = true
                    selectedFile = SelectedFile.NONE
                    notifiedForCurrentSelection = false
                    SW_OK
                } else {
                    appSelected = false
                    selectedFile = SelectedFile.NONE
                    SW_FILE_NOT_FOUND
                }
            }

            // SELECT Elementary File by ID (CC = E103, NDEF = E104)
            p1 == 0x00 && (p2 == 0x0C || p2 == 0x00) -> {
                if (!appSelected) return SW_CONDITIONS_NOT_SATISFIED
                if (data.size != 2) return SW_FILE_NOT_FOUND

                when {
                    data.contentEquals(CC_FILE_ID) -> {
                        selectedFile = SelectedFile.CAPABILITY_CONTAINER
                        SW_OK
                    }

                    data.contentEquals(NDEF_FILE_ID) -> {
                        val normalized = NdefMessageBuilder.normalizeUrl(urlProvider())
                        if (normalized.isEmpty()) {
                            selectedFile = SelectedFile.NONE
                            return SW_FILE_NOT_FOUND
                        }
                        selectedFile = SelectedFile.NDEF_FILE
                        cachedNdefUrl = normalized
                        cachedNdefFile = NdefMessageBuilder.buildNdefFile(cachedNdefUrl)
                        notifiedForCurrentSelection = false
                        SW_OK
                    }

                    else -> SW_FILE_NOT_FOUND
                }
            }

            else -> SW_WRONG_P1_P2
        }
    }

    private fun handleReadBinary(apdu: ByteArray, p1: Int, p2: Int): ByteArray {
        if (!appSelected || selectedFile == SelectedFile.NONE) {
            return SW_CONDITIONS_NOT_SATISFIED
        }

        val offset = (p1 shl 8) or p2
        val expectedLength = when {
            apdu.size == 5 -> {
                val le = apdu[4].toInt() and 0xFF
                if (le == 0) 256 else le
            }
            apdu.size == 7 && apdu[4] == 0x00.toByte() -> {
                val le = ((apdu[5].toInt() and 0xFF) shl 8) or (apdu[6].toInt() and 0xFF)
                if (le == 0) 65536 else le
            }
            else -> return SW_WRONG_LENGTH
        }

        val fileBytes = when (selectedFile) {
            SelectedFile.CAPABILITY_CONTAINER -> CAPABILITY_CONTAINER_FILE
            SelectedFile.NDEF_FILE -> cachedNdefFile
            SelectedFile.NONE -> return SW_CONDITIONS_NOT_SATISFIED
        }

        if (offset > fileBytes.size) return SW_WRONG_P1_P2

        val bytesAvailable = fileBytes.size - offset
        val lengthToRead = minOf(expectedLength, bytesAvailable)
        val response = ByteArray(lengthToRead + 2)
        if (lengthToRead > 0) {
            System.arraycopy(fileBytes, offset, response, 0, lengthToRead)
        }
        response[lengthToRead] = SW_OK[0]
        response[lengthToRead + 1] = SW_OK[1]

        // Dispara callback de leitura concluída quando o leitor termina de ler o corpo NDEF
        if (
            selectedFile == SelectedFile.NDEF_FILE &&
            !notifiedForCurrentSelection &&
            fileBytes.size > 2 &&
            offset + lengthToRead >= fileBytes.size
        ) {
            notifiedForCurrentSelection = true
            onNdefReadCompleted?.invoke(cachedNdefUrl)
        }

        return response
    }

    companion object {
        private const val INS_SELECT = 0xA4
        private const val INS_READ_BINARY = 0xB0

        val NDEF_AID = byteArrayOf(
            0xD2.toByte(), 0x76, 0x00, 0x00, 0x85.toByte(), 0x01, 0x01
        )
        val CC_FILE_ID = byteArrayOf(0xE1.toByte(), 0x03)
        val NDEF_FILE_ID = byteArrayOf(0xE1.toByte(), 0x04)

        /**
         * Capability Container (15 bytes) - NFC Forum Type 4 Tag v2.0:
         * - CCLEN: 00 0F (15 bytes)
         * - Mapping Version: 20 (v2.0)
         * - MLe: 00 FF (255 bytes)
         * - MLc: 00 FF (255 bytes)
         * - NDEF File Control TLV: 04 06 E1 04 7F FF 00 FF (File E104, max 32767 bytes, RO)
         */
        val CAPABILITY_CONTAINER_FILE = byteArrayOf(
            0x00, 0x0F,
            0x20,
            0x00, 0xFF.toByte(),
            0x00, 0xFF.toByte(),
            0x04, 0x06,
            0xE1.toByte(), 0x04,
            0x7F, 0xFF.toByte(),
            0x00,
            0xFF.toByte()
        )

        val SW_OK = byteArrayOf(0x90.toByte(), 0x00)
        val SW_WRONG_LENGTH = byteArrayOf(0x67, 0x00)
        val SW_CONDITIONS_NOT_SATISFIED = byteArrayOf(0x69, 0x85.toByte())
        val SW_FILE_NOT_FOUND = byteArrayOf(0x6A, 0x82.toByte())
        val SW_WRONG_P1_P2 = byteArrayOf(0x6B, 0x00)
        val SW_INS_NOT_SUPPORTED = byteArrayOf(0x6D, 0x00)
        val SW_CLA_NOT_SUPPORTED = byteArrayOf(0x6E, 0x00)
    }
}
