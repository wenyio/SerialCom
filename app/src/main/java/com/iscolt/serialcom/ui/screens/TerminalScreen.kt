package com.iscolt.serialcom.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.serial.SerialDisplayMode
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.serial.TerminalMessage
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TerminalScreen(
    session: SessionItem,
    expanded: Boolean,
    showTimestamp: Boolean,
    showFullTimestamp: Boolean,
    runtime: SerialRuntimeState = SerialRuntimeState(),
    onSend: (String) -> Unit = {},
    onClearLog: () -> Unit = {}
) {
    var input by rememberSaveable { mutableStateOf("") }
    var inputFocused by rememberSaveable { mutableStateOf(false) }
    var displayMode by rememberSaveable { mutableStateOf(SerialDisplayMode.TEXT) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val txLabel = stringResource(R.string.tx_prefix).trim()
    val rxLabel = stringResource(R.string.rx_prefix)
    val bytesUnitBytes = stringResource(R.string.bytes_format_bytes)
    val bytesUnitKilobytes = stringResource(R.string.bytes_format_kilobytes)
    val bytesUnitMegabytes = stringResource(R.string.bytes_format_megabytes)
    val stateLabel = when (runtime.state) {
        com.iscolt.serialcom.serial.SerialSessionState.RUNNING -> stringResource(R.string.serial_state_running)
        com.iscolt.serialcom.serial.SerialSessionState.OPENING -> stringResource(R.string.serial_state_opening)
        com.iscolt.serialcom.serial.SerialSessionState.ERROR -> stringResource(R.string.serial_state_error)
        com.iscolt.serialcom.serial.SerialSessionState.DISCONNECTED -> stringResource(R.string.serial_state_disconnected)
        com.iscolt.serialcom.serial.SerialSessionState.STOPPED -> stringResource(R.string.serial_state_stopped)
    }

    fun sendInput(clearFocus: Boolean = false) {
        if (input.isNotBlank()) {
            onSend(input)
            input = ""
        }
        if (clearFocus) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusAndHideKeyboardOnTap()
            .padding(horizontal = if (expanded) 24.dp else 16.dp, vertical = 12.dp)
            .imePadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stateLabel,
                color = if (runtime.isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = displayMode == SerialDisplayMode.TEXT,
                onClick = { displayMode = SerialDisplayMode.TEXT },
                label = { Text(stringResource(R.string.display_mode_text)) }
            )
            FilterChip(
                selected = displayMode == SerialDisplayMode.HEX,
                onClick = { displayMode = SerialDisplayMode.HEX },
                label = { Text(stringResource(R.string.display_mode_hex)) }
            )
            Text(
                text = stringResource(R.string.action_clear_log),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onClearLog)
            )
        }

        runtime.lastError?.let { error ->
            Text(
                text = stringResource(R.string.serial_error_format, error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.rx_tx_format, formatBytes(runtime.rxBytes, bytesUnitBytes, bytesUnitKilobytes, bytesUnitMegabytes), formatBytes(runtime.txBytes, bytesUnitBytes, bytesUnitKilobytes, bytesUnitMegabytes)))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                runtime.messages.forEach { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (message.isTx) txLabel else rxLabel,
                            modifier = Modifier.width(20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge
                        )
                        if (showTimestamp) {
                            Text(
                                text = stringResource(
                                    R.string.terminal_timestamp_format,
                                    formatTimestamp(message.timestampMillis, showFullTimestamp)
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            text = formatPayload(message, displayMode),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        val inputShape = RoundedCornerShape(28.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(inputShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = if (inputFocused) 2.dp else 1.dp,
                    color = if (inputFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = inputShape
                )
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { inputFocused = it.isFocused },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendInput(clearFocus = true) }),
                decorationBox = { field ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) {
                            Text(
                                stringResource(R.string.terminal_input_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        field()
                    }
                }
            )
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (input.isNotBlank()) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable(enabled = input.isNotBlank(), onClick = { sendInput(clearFocus = true) }),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = stringResource(R.string.send_icon_description),
                    tint = if (input.isNotBlank()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private fun formatPayload(message: TerminalMessage, mode: SerialDisplayMode): String {
    return if (mode == SerialDisplayMode.HEX) {
        message.data.joinToString(" ") { byte -> "%02X".format(byte.toInt() and 0xFF) }
    } else {
        String(message.data, StandardCharsets.UTF_8)
    }
}

private fun formatTimestamp(timestampMillis: Long, full: Boolean): String {
    val pattern = if (full) "yyyy-MM-dd HH:mm:ss" else "HH:mm:ss"
    return DateTimeFormatter.ofPattern(pattern)
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(timestampMillis))
}

private fun formatBytes(
    bytes: Long,
    bytesTemplate: String,
    kilobytesTemplate: String,
    megabytesTemplate: String
): String = when {
    bytes >= 1024 * 1024 -> megabytesTemplate.format(bytes.toDouble() / (1024 * 1024))
    bytes >= 1024 -> kilobytesTemplate.format(bytes.toDouble() / 1024)
    else -> bytesTemplate.format(bytes)
}

@Preview(showBackground = true)
@Composable
private fun TerminalScreenPreview() {
    TerminalScreen(
        session = com.iscolt.serialcom.model.previewSessions.first(),
        expanded = false,
        showTimestamp = true,
        showFullTimestamp = false,
        runtime = SerialRuntimeState(
            messages = listOf(TerminalMessage(stringResource(R.string.preview_terminal_message).toByteArray(), System.currentTimeMillis(), false))
        )
    )
}
