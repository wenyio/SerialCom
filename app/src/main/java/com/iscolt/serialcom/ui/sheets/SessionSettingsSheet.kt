package com.iscolt.serialcom.ui.sheets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.serial.ForwardDirection
import com.iscolt.serialcom.model.previewSessions

 data class SessionSerialSettings(
    val devicePath: String,
    val baudRate: String,
    val dataBits: String,
    val parity: String,
    val stopBits: String,
    val flowControl: String,
    val targetPath: String = "",
    val targetBaudRate: String = baudRate,
    val lineEnding: String = "",
    val forwardDirection: ForwardDirection = ForwardDirection.BIDIRECTIONAL
)

@Composable
fun SessionSettingsSheet(
    session: SessionItem,
    initialSettings: SessionSerialSettings,
    onDismiss: () -> Unit,
    onSave: (SessionSerialSettings) -> Unit,
    commonBaudRates: List<String> = emptyList(),
    onRememberBaudRate: (String) -> Unit = {}
) {
    val defaultLineEnding = stringResource(R.string.line_ending_none)
    var formState by remember(initialSettings, session.kind, defaultLineEnding) {
        mutableStateOf(initialSettings.toSessionFormState(session.kind, defaultLineEnding))
    }
    ConnectionFormSheet(
        title = stringResource(R.string.session_settings),
        state = formState,
        primaryAction = stringResource(R.string.action_save),
        commonBaudRates = commonBaudRates,
        onRememberBaudRate = onRememberBaudRate,
        onStateChange = { formState = it },
        onDismiss = onDismiss,
        onPrimaryAction = { onSave(formState.toSerialSettings()) }
    )
}

@Preview(showBackground = true)
@Composable
private fun SessionSettingsSheetPreview() {
    SessionSettingsSheet(
        session = previewSessions.first(),
        initialSettings = SessionSerialSettings(
            devicePath = stringResource(R.string.path_tty_gs0),
            baudRate = stringResource(R.string.baud_rate_115200),
            targetPath = stringResource(R.string.path_tty_s1),
            targetBaudRate = stringResource(R.string.baud_rate_115200),
            dataBits = stringResource(R.string.data_bits_8),
            parity = stringResource(R.string.parity_none),
            stopBits = stringResource(R.string.stop_bits_1),
            flowControl = stringResource(R.string.flow_control_none)
        ),
        onDismiss = {},
        onSave = {}
    )
}
