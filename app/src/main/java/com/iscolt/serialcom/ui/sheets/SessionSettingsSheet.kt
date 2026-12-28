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
    var devicePath by remember(initialSettings) { mutableStateOf(initialSettings.devicePath) }
    var targetPath by remember(initialSettings) { mutableStateOf(initialSettings.targetPath) }
    var baudRate by remember(initialSettings) { mutableStateOf(initialSettings.baudRate) }
    var targetBaudRate by remember(initialSettings) { mutableStateOf(initialSettings.targetBaudRate) }
    var dataBits by remember(initialSettings) { mutableStateOf(initialSettings.dataBits) }
    var parity by remember(initialSettings) { mutableStateOf(initialSettings.parity) }
    var stopBits by remember(initialSettings) { mutableStateOf(initialSettings.stopBits) }
    var flowControl by remember(initialSettings) { mutableStateOf(initialSettings.flowControl) }
    var lineEnding by remember(initialSettings) {
        mutableStateOf(initialSettings.lineEnding.ifBlank { defaultLineEnding })
    }
    var autoReconnect by remember { mutableStateOf(true) }
    var openAfterCreate by remember { mutableStateOf(false) }
    var forwardDirection by remember(initialSettings) { mutableStateOf(initialSettings.forwardDirection) }

    ConnectionFormSheet(
        title = stringResource(R.string.session_settings),
        kind = session.kind,
        devicePath = devicePath,
        targetPath = targetPath,
        baudRate = baudRate,
        targetBaudRate = targetBaudRate,
        dataBits = dataBits,
        parity = parity,
        stopBits = stopBits,
        flowControl = flowControl,
        lineEnding = lineEnding,
        autoReconnect = autoReconnect,
        openAfterCreate = openAfterCreate,
        forwardDirection = forwardDirection,
        onForwardDirectionChange = { forwardDirection = it },
        primaryAction = stringResource(R.string.action_save),
        onKindChange = {},
        onDevicePathChange = { devicePath = it },
        onTargetPathChange = { targetPath = it },
        onBaudRateChange = { baudRate = it },
        onTargetBaudRateChange = { targetBaudRate = it },
        commonBaudRates = commonBaudRates,
        onRememberBaudRate = onRememberBaudRate,
        onDataBitsChange = { dataBits = it },
        onParityChange = { parity = it },
        onStopBitsChange = { stopBits = it },
        onFlowControlChange = { flowControl = it },
        onLineEndingChange = { lineEnding = it },
        onAutoReconnectChange = { autoReconnect = it },
        onOpenAfterCreateChange = { openAfterCreate = it },
        onDismiss = onDismiss,
        onPrimaryAction = {
            onSave(
                SessionSerialSettings(
                    devicePath = devicePath,
                    baudRate = baudRate,
                    dataBits = dataBits,
                    parity = parity,
                    stopBits = stopBits,
                    flowControl = flowControl,
                    targetPath = targetPath,
                    targetBaudRate = targetBaudRate,
                    lineEnding = lineEnding,
                    forwardDirection = forwardDirection
                )
            )
        }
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
        onSave = {},
        commonBaudRates = listOf(
            stringResource(R.string.baud_rate_9600),
            stringResource(R.string.baud_rate_115200),
            stringResource(R.string.baud_rate_921600)
        )
    )
}
