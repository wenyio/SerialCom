package com.iscolt.serialcom.ui.state

import android.content.res.Resources
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings

data class SessionEntry(
    val storageIndex: Int,
    val item: SessionItem
)

class SessionItemFactory(private val resources: Resources) {
    fun create(kind: SessionKind, settings: SessionSerialSettings): SessionItem {
        val subtitle = if (kind == SessionKind.Forward) {
            resources.getString(R.string.forward_path_format).format(settings.devicePath, settings.targetPath)
        } else {
            settings.devicePath
        }
        val config = if (kind == SessionKind.Forward) {
            resources.getString(R.string.config_bidirectional_forward)
        } else {
            resources.getString(R.string.serial_config_format).format(
                settings.baudRate,
                settings.dataBits,
                when (settings.parity) {
                    resources.getString(R.string.parity_even) -> resources.getString(R.string.parity_symbol_even)
                    resources.getString(R.string.parity_odd) -> resources.getString(R.string.parity_symbol_odd)
                    else -> resources.getString(R.string.parity_symbol_none)
                },
                settings.stopBits
            )
        }
        return SessionItem(
            nameResId = R.string.app_name,
            subtitleResId = R.string.default_device_path,
            configResId = R.string.config_115200_8n1,
            statusResId = R.string.status_not_open,
            rxResId = R.string.sample_zero_bytes,
            txResId = R.string.sample_zero_bytes,
            connected = false,
            kind = kind,
            displaySubtitle = subtitle,
            displayConfig = config
        )
    }
}
