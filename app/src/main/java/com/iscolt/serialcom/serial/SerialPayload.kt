package com.iscolt.serialcom.serial

import java.nio.charset.StandardCharsets

fun encodeSendPayload(
    input: String,
    mode: SerialSendMode,
    lineEnding: String = ""
): ByteArray {
    val payload = when (mode) {
        SerialSendMode.TEXT -> input.toByteArray(StandardCharsets.UTF_8)
        SerialSendMode.HEX -> parseHexBytes(input)
    }
    return payload + lineEnding.toByteArray(StandardCharsets.UTF_8)
}

private fun parseHexBytes(input: String): ByteArray {
    val compact = input.filterNot { it.isWhitespace() }
    require(compact.isNotEmpty())
    require(compact.length % 2 == 0)
    require(compact.all { it in '0'..'9' || it.uppercaseChar() in 'A'..'F' })

    return ByteArray(compact.length / 2) { index ->
        compact.substring(index * 2, index * 2 + 2).toInt(16).toByte()
    }
}
