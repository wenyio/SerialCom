package com.iscolt.serialcom.ui.sheets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.serial.ForwardDirection

 data class SessionFormState(
    val kind: SessionKind = SessionKind.Serial,
    val devicePath: String = "",
    val targetPath: String = "",
    val baudRate: String = "",
    val targetBaudRate: String = baudRate,
    val dataBits: String = "",
    val parity: String = "",
    val stopBits: String = "",
    val flowControl: String = "",
    val lineEnding: String = "",
    val autoReconnect: Boolean = true,
    val openAfterCreate: Boolean = false,
    val forwardDirection: ForwardDirection = ForwardDirection.BIDIRECTIONAL
)

@Composable
fun rememberNewSessionFormState(): MutableState<SessionFormState> {
    val defaultPath = stringResource(R.string.default_device_path)
    val defaultBaudRate = stringResource(R.string.default_baud_rate)
    val defaultDataBits = stringResource(R.string.data_bits_8)
    val defaultParity = stringResource(R.string.parity_none)
    val defaultStopBits = stringResource(R.string.stop_bits_1)
    val defaultFlowControl = stringResource(R.string.flow_control_none)
    val defaultLineEnding = stringResource(R.string.line_ending_none)
    return remember(defaultPath, defaultBaudRate, defaultDataBits, defaultParity, defaultStopBits, defaultFlowControl, defaultLineEnding) {
        mutableStateOf(
            SessionFormState(
                devicePath = defaultPath,
                baudRate = defaultBaudRate,
                targetBaudRate = defaultBaudRate,
                dataBits = defaultDataBits,
                parity = defaultParity,
                stopBits = defaultStopBits,
                flowControl = defaultFlowControl,
                lineEnding = defaultLineEnding,
                openAfterCreate = true
            )
        )
    }
}

fun SessionFormState.toNewSessionDraft(): NewSessionDraft = NewSessionDraft(
    kind = kind,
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
    forwardDirection = forwardDirection
)

fun NewSessionDraft.toSerialSettings(): SessionSerialSettings = SessionSerialSettings(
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

fun SessionFormState.toSerialSettings(): SessionSerialSettings = SessionSerialSettings(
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

fun SessionSerialSettings.toSessionFormState(kind: SessionKind, defaultLineEnding: String): SessionFormState = SessionFormState(
    kind = kind,
    devicePath = devicePath,
    targetPath = targetPath,
    baudRate = baudRate,
    targetBaudRate = targetBaudRate,
    dataBits = dataBits,
    parity = parity,
    stopBits = stopBits,
    flowControl = flowControl,
    lineEnding = lineEnding.ifBlank { defaultLineEnding },
    forwardDirection = forwardDirection,
    autoReconnect = true,
    openAfterCreate = false
)
