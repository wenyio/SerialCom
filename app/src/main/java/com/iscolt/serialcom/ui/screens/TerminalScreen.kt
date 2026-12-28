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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.serial.SerialDisplayMode
import com.iscolt.serialcom.serial.SerialErrorKind
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.serial.SerialSendMode
import com.iscolt.serialcom.serial.TerminalMessage
import com.iscolt.serialcom.serial.encodeSendPayload
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TerminalScreen(
    session: SessionItem,
    expanded: Boolean,
    showTimestamp: Boolean,
    showFullTimestamp: Boolean,
    runtime: SerialRuntimeState = SerialRuntimeState(),
    devicePaths: List<String> = emptyList(),
    onSend: (String, SerialSendMode, String?) -> Unit = { _, _, _ -> },
    onClearLog: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    var input by rememberSaveable { mutableStateOf("") }
    var inputFocused by rememberSaveable { mutableStateOf(false) }
    var displayMode by rememberSaveable { mutableStateOf(SerialDisplayMode.TEXT) }
    var sendMode by rememberSaveable { mutableStateOf(SerialSendMode.TEXT) }
    var sendTargetPath by rememberSaveable { mutableStateOf(devicePaths.firstOrNull()) }
    var inputError by rememberSaveable { mutableStateOf(false) }
    var showAccessDetails by rememberSaveable { mutableStateOf(false) }
    val logScrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val txLabel = stringResource(R.string.tx_prefix).trim()
    val rxLabel = stringResource(R.string.rx_prefix)
    val bytesUnitBytes = stringResource(R.string.bytes_format_bytes)
    val bytesUnitKilobytes = stringResource(R.string.bytes_format_kilobytes)
    val bytesUnitMegabytes = stringResource(R.string.bytes_format_megabytes)
    val hexInputInvalid = stringResource(R.string.hex_input_invalid)
    val pathDirectionFormat = stringResource(R.string.terminal_path_direction)
    val sendTargetLabel = stringResource(R.string.terminal_send_target)
    LaunchedEffect(devicePaths) {
        if (sendTargetPath !in devicePaths) {
            sendTargetPath = devicePaths.firstOrNull()
        }
    }
    LaunchedEffect(runtime.messages.lastOrNull(), showTimestamp, showFullTimestamp) {
        withFrameNanos { }
        logScrollState.scrollTo(logScrollState.maxValue)
    }
    fun sendInput(clearFocus: Boolean = false) {
        if (input.isNotBlank()) {
            val valid = sendMode != SerialSendMode.HEX ||
                runCatching { encodeSendPayload(input, sendMode) }.isSuccess
            if (valid) {
                onSend(input, sendMode, sendTargetPath)
                input = ""
                inputError = false
            } else {
                inputError = true
            }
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
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(logScrollState)
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                runtime.messages.forEach { message ->
                    formatPayloadLines(message, displayMode).forEachIndexed { lineIndex, payload ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatMessageLabel(
                                    message = message,
                                    rxLabel = rxLabel,
                                    txLabel = txLabel,
                                    pathDirectionFormat = pathDirectionFormat
                                ),
                                modifier = Modifier.width(
                                    if (message.sourcePath != null || message.targetPath != null) 150.dp else 24.dp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (showTimestamp) {
                                Text(
                                    text = if (lineIndex == 0) {
                                        stringResource(
                                            R.string.terminal_timestamp_format,
                                            formatTimestamp(message.timestampMillis, showFullTimestamp)
                                        )
                                    } else {
                                        ""
                                    },
                                    modifier = Modifier.width(if (showFullTimestamp) 152.dp else 80.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = payload,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        val inputShape = RoundedCornerShape(28.dp)
        Column(modifier = Modifier.fillMaxWidth()) {
            if (devicePaths.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = sendTargetLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    devicePaths.forEach { path ->
                        FilterChip(
                            selected = sendTargetPath == path,
                            onClick = { sendTargetPath = path },
                            label = { Text(path) }
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                FilterChip(
                    selected = sendMode == SerialSendMode.TEXT,
                    onClick = {
                        sendMode = SerialSendMode.TEXT
                        inputError = false
                    },
                    label = { Text(stringResource(R.string.display_mode_text)) }
                )
                FilterChip(
                    selected = sendMode == SerialSendMode.HEX,
                    onClick = {
                        sendMode = SerialSendMode.HEX
                        inputError = false
                    },
                    label = { Text(stringResource(R.string.display_mode_hex)) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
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
                    if (runtime.lastError != null && runtime.state in setOf(
                            com.iscolt.serialcom.serial.SerialSessionState.ERROR,
                            com.iscolt.serialcom.serial.SerialSessionState.DISCONNECTED
                        )
                    ) {
                        IconButton(
                            onClick = { showAccessDetails = true },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_warning),
                                contentDescription = stringResource(R.string.serial_access_status_icon_description),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    BasicTextField(
                        value = input,
                        onValueChange = {
                            input = it
                            inputError = false
                        },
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
                                        if (sendMode == SerialSendMode.HEX) {
                                            stringResource(R.string.terminal_hex_input_hint)
                                        } else {
                                            stringResource(R.string.terminal_input_hint)
                                        },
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
            if (inputError) {
                Text(
                    text = hexInputInvalid,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.rx_tx_format,
                    formatBytes(runtime.rxBytes, bytesUnitBytes, bytesUnitKilobytes, bytesUnitMegabytes),
                    formatBytes(runtime.txBytes, bytesUnitBytes, bytesUnitKilobytes, bytesUnitMegabytes)
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            runtime.lastError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showAccessDetails = true }
                )
            }
        }
    }

    if (showAccessDetails && runtime.lastError != null) {
        ModalBottomSheet(
            onDismissRequest = { showAccessDetails = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            SerialAccessDetailsSheet(
                devicePaths = devicePaths,
                error = runtime.lastError,
                errorKind = runtime.lastErrorKind,
                onRetry = {
                    showAccessDetails = false
                    onRetry()
                },
                onDismiss = { showAccessDetails = false }
            )
        }
    }
}

@Composable
private fun SerialAccessDetailsSheet(
    devicePaths: List<String>,
    error: String,
    errorKind: SerialErrorKind = SerialErrorKind.UNKNOWN,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            stringResource(R.string.serial_access_diagnostics_title),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            stringResource(
                if (errorKind == SerialErrorKind.CONFIGURATION) {
                    R.string.serial_configuration_diagnostics_summary
                } else {
                    R.string.serial_access_diagnostics_summary
                }
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            stringResource(R.string.serial_access_device_path),
            style = MaterialTheme.typography.titleMedium
        )
        devicePaths.forEach { path ->
            Text(path, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HorizontalDivider()
        Text(
            stringResource(R.string.serial_access_error_label),
            style = MaterialTheme.typography.titleMedium
        )
        Text(error, color = MaterialTheme.colorScheme.error)
        Text(
            stringResource(R.string.serial_access_steps_title),
            style = MaterialTheme.typography.titleMedium
        )
        if (errorKind == SerialErrorKind.CONFIGURATION) {
            Text(stringResource(R.string.serial_configuration_step_check_parameters))
        } else {
            Text(stringResource(R.string.serial_access_step_check_enforce))
            devicePaths.forEach { path ->
                Text(stringResource(R.string.serial_access_step_check_node, path))
            }
            Text(stringResource(R.string.serial_access_step_temporary))
        }
        Text(stringResource(R.string.serial_access_step_retry))
        Text(
            stringResource(R.string.serial_access_no_system_change),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onRetry, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.serial_access_retry))
            }
            androidx.compose.material3.OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SerialAccessDetailsSheetPreview() {
    SerialAccessDetailsSheet(
        devicePaths = listOf("/dev/ttyGS0"),
        error = "Permission denied",
        errorKind = SerialErrorKind.ACCESS,
        onRetry = {},
        onDismiss = {}
    )
}

private fun formatMessageLabel(
    message: TerminalMessage,
    rxLabel: String,
    txLabel: String,
    pathDirectionFormat: String
): String = when {
    message.sourcePath != null && message.targetPath != null ->
        pathDirectionFormat.format("$rxLabel ${message.sourcePath}", message.targetPath)
    message.sourcePath != null -> "$rxLabel ${message.sourcePath}"
    message.targetPath != null -> "$txLabel → ${message.targetPath}"
    message.isTx -> txLabel
    else -> rxLabel
}

private fun formatPayloadLines(message: TerminalMessage, mode: SerialDisplayMode): List<String> {
    if (mode == SerialDisplayMode.HEX) {
        return message.data
            .joinToString(" ") { byte -> "%02X".format(byte.toInt() and 0xFF) }
            .takeUnless(String::isEmpty)
            ?.let(::listOf)
            .orEmpty()
    }

    return String(message.data, StandardCharsets.UTF_8)
        .replace("\r\n", "\n")
        .replace('\r', '\n')
        .split('\n')
        .dropLastWhile(String::isEmpty)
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
