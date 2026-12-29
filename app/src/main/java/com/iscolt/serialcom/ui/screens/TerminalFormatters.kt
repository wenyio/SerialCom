package com.iscolt.serialcom.ui.screens

import com.iscolt.serialcom.serial.SerialDisplayMode
import com.iscolt.serialcom.serial.TerminalMessage
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun formatMessageLabel(message: TerminalMessage, rxLabel: String, txLabel: String, pathDirectionFormat: String): String = when {
    message.isTx && message.sourcePath != null && message.targetPath != null -> pathDirectionFormat.format(
        "$txLabel ${message.sourcePath.toCompactEndpointLabel()}", message.targetPath.toCompactEndpointLabel()
    )
    message.isTx && message.targetPath != null -> "$txLabel ${message.targetPath.toCompactEndpointLabel()}"
    message.isTx -> txLabel
    else -> rxLabel
}

private fun String.toCompactEndpointLabel(): String = substringAfterLast('/')

fun formatPayloadLines(message: TerminalMessage, mode: SerialDisplayMode): List<String> {
    if (mode == SerialDisplayMode.HEX) {
        return message.data.joinToString(" ") { byte -> "%02X".format(byte.toInt() and 0xFF) }
            .takeUnless(String::isEmpty)?.let(::listOf).orEmpty()
    }
    return String(message.data, StandardCharsets.UTF_8).replace("\r\n", "\n").replace('\r', '\n').split('\n').dropLastWhile(String::isEmpty)
}

fun formatTimestamp(timestampMillis: Long, full: Boolean): String {
    val pattern = if (full) "yyyy-MM-dd HH:mm:ss" else "HH:mm:ss"
    return DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(timestampMillis))
}

fun formatBytes(bytes: Long, bytesTemplate: String, kilobytesTemplate: String, megabytesTemplate: String): String = when {
    bytes >= 1024 * 1024 -> megabytesTemplate.format(bytes.toDouble() / (1024 * 1024))
    bytes >= 1024 -> kilobytesTemplate.format(bytes.toDouble() / 1024)
    else -> bytesTemplate.format(bytes)
}
