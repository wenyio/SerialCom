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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.data.SessionSettingsStore
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.serial.SerialDisplayMode
import com.iscolt.serialcom.serial.SerialErrorKind
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.serial.SerialSendMode
import com.iscolt.serialcom.serial.TerminalMessage
import com.iscolt.serialcom.serial.encodeSendPayload
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import com.iscolt.serialcom.ui.components.TerminalInputBar
import com.iscolt.serialcom.ui.components.TerminalLogView
import com.iscolt.serialcom.ui.components.TerminalStatsRow
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TerminalScreen(
    session: SessionItem,
    sessionIndex: Int = -1,
    expanded: Boolean,
    showTimestamp: Boolean,
    showFullTimestamp: Boolean,
    runtime: SerialRuntimeState = SerialRuntimeState(),
    devicePaths: List<String> = emptyList(),
    onSend: (String, SerialSendMode, String?) -> Unit = { _, _, _ -> },
    onClearLog: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    val context = LocalContext.current
    val sessionSettingsStore = androidx.compose.runtime.remember(context) { SessionSettingsStore(context) }
    var input by rememberSaveable { mutableStateOf("") }
    var inputFocused by rememberSaveable { mutableStateOf(false) }
    var displayMode by rememberSaveable(sessionIndex) {
        mutableStateOf(sessionSettingsStore.loadDisplayMode(sessionIndex))
    }
    var sendMode by rememberSaveable(sessionIndex) {
        mutableStateOf(sessionSettingsStore.loadSendMode(sessionIndex))
    }
    var sendTargetPath by rememberSaveable { mutableStateOf(devicePaths.firstOrNull()) }
    var inputError by rememberSaveable { mutableStateOf(false) }
    var showAccessDetails by rememberSaveable { mutableStateOf(false) }
    val logScrollState = rememberScrollState()
    val targetScrollState = rememberScrollState()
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

    fun toggleDisplayMode() {
        displayMode = if (displayMode == SerialDisplayMode.TEXT) {
            SerialDisplayMode.HEX
        } else {
            SerialDisplayMode.TEXT
        }
        sessionSettingsStore.saveDisplayMode(sessionIndex, displayMode)
    }

    fun toggleSendMode() {
        sendMode = if (sendMode == SerialSendMode.TEXT) {
            SerialSendMode.HEX
        } else {
            SerialSendMode.TEXT
        }
        inputError = false
        sessionSettingsStore.saveSendMode(sessionIndex, sendMode)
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
                selected = displayMode == SerialDisplayMode.HEX,
                onClick = ::toggleDisplayMode,
                label = { Text(stringResource(if (displayMode == SerialDisplayMode.HEX) R.string.display_mode_hex else R.string.display_mode_text)) }
            )
            Text(
                text = stringResource(R.string.action_clear_log),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onClearLog)
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.TopStart
        ) {
            TerminalLogView(
                runtime = runtime,
                displayMode = displayMode,
                showTimestamp = showTimestamp,
                showFullTimestamp = showFullTimestamp,
                scrollState = logScrollState,
                rxLabel = rxLabel,
                txLabel = txLabel,
                pathDirectionFormat = pathDirectionFormat
            )
        }
        TerminalInputBar(
            input = input,
            inputFocused = inputFocused,
            inputError = inputError,
            sendMode = sendMode,
            devicePaths = devicePaths,
            sendTargetPath = sendTargetPath,
            targetScrollState = targetScrollState,
            runtime = runtime,
            onInputChange = { input = it; inputError = false },
            onInputFocusChange = { inputFocused = it },
            onTargetSelected = { sendTargetPath = it },
            onToggleSendMode = ::toggleSendMode,
            onShowAccessDetails = { showAccessDetails = true },
            onSend = { sendInput(clearFocus = true) },
            hexInputInvalid = hexInputInvalid
        )
        TerminalStatsRow(
            runtime = runtime,
            bytesUnitBytes = bytesUnitBytes,
            bytesUnitKilobytes = bytesUnitKilobytes,
            bytesUnitMegabytes = bytesUnitMegabytes,
            onShowError = { showAccessDetails = true }
        )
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
