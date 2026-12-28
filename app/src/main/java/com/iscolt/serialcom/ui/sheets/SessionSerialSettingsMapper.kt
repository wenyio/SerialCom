package com.iscolt.serialcom.ui.sheets

import android.content.res.Resources
import com.iscolt.serialcom.R
import com.iscolt.serialcom.serial.SerialConfig
import com.iscolt.serialcom.serial.SerialFlowControl
import com.iscolt.serialcom.serial.SerialParity

fun SessionSerialSettings.toPrimaryConfig(resources: Resources): SerialConfig = SerialConfig(
    devicePath = devicePath,
    baudRate = baudRate.toIntOrNull() ?: error(resources.getString(R.string.invalid_baud_rate)),
    dataBits = dataBits.toIntOrNull() ?: 8,
    parity = when (parity) {
        resources.getString(R.string.parity_even) -> SerialParity.EVEN
        resources.getString(R.string.parity_odd) -> SerialParity.ODD
        else -> SerialParity.NONE
    },
    stopBits = stopBits.toIntOrNull() ?: 1,
    flowControl = when (flowControl) {
        resources.getString(R.string.flow_control_hardware) -> SerialFlowControl.HARDWARE
        resources.getString(R.string.flow_control_software) -> SerialFlowControl.SOFTWARE
        else -> SerialFlowControl.NONE
    }
)

fun SessionSerialSettings.toSecondaryConfig(resources: Resources): SerialConfig? {
    if (targetPath.isBlank()) return null
    return SerialConfig(
        devicePath = targetPath,
        baudRate = targetBaudRate.toIntOrNull() ?: error(resources.getString(R.string.invalid_baud_rate)),
        dataBits = dataBits.toIntOrNull() ?: 8,
        parity = when (parity) {
            resources.getString(R.string.parity_even) -> SerialParity.EVEN
            resources.getString(R.string.parity_odd) -> SerialParity.ODD
            else -> SerialParity.NONE
        },
        stopBits = stopBits.toIntOrNull() ?: 1,
        flowControl = when (flowControl) {
            resources.getString(R.string.flow_control_hardware) -> SerialFlowControl.HARDWARE
            resources.getString(R.string.flow_control_software) -> SerialFlowControl.SOFTWARE
            else -> SerialFlowControl.NONE
        }
    )
}
