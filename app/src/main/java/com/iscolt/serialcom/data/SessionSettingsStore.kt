package com.iscolt.serialcom.data

import android.content.Context
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import com.iscolt.serialcom.serial.ForwardDirection

class SessionSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun load(index: Int): SessionSerialSettings? {
        val prefix = key(index)
        val devicePath = preferences.getString("${prefix}devicePath", null) ?: return null
        return SessionSerialSettings(
            devicePath = devicePath,
            baudRate = preferences.getString("${prefix}baudRate", "115200") ?: "115200",
            dataBits = preferences.getString("${prefix}dataBits", "8") ?: "8",
            parity = preferences.getString("${prefix}parity", "") ?: "",
            stopBits = preferences.getString("${prefix}stopBits", "1") ?: "1",
            flowControl = preferences.getString("${prefix}flowControl", "") ?: "",
            targetPath = preferences.getString("${prefix}targetPath", "") ?: "",
            targetBaudRate = preferences.getString("${prefix}targetBaudRate", "115200") ?: "115200",
            lineEnding = preferences.getString("${prefix}lineEnding", "") ?: "",
            forwardDirection = runCatching {
                ForwardDirection.valueOf(
                    preferences.getString("${prefix}forwardDirection", ForwardDirection.BIDIRECTIONAL.name)
                        ?: ForwardDirection.BIDIRECTIONAL.name
                )
            }.getOrDefault(ForwardDirection.BIDIRECTIONAL)
        )
    }

    fun save(index: Int, settings: SessionSerialSettings) {
        val prefix = key(index)
        preferences.edit()
            .putString("${prefix}devicePath", settings.devicePath)
            .putString("${prefix}baudRate", settings.baudRate)
            .putString("${prefix}dataBits", settings.dataBits)
            .putString("${prefix}parity", settings.parity)
            .putString("${prefix}stopBits", settings.stopBits)
            .putString("${prefix}flowControl", settings.flowControl)
            .putString("${prefix}targetPath", settings.targetPath)
            .putString("${prefix}targetBaudRate", settings.targetBaudRate)
            .putString("${prefix}lineEnding", settings.lineEnding)
            .putString("${prefix}forwardDirection", settings.forwardDirection.name)
            .apply()
    }

    private fun key(index: Int): String = "session_${index}_"

    companion object {
        private const val PREFERENCES_NAME = "serialcom_sessions"
    }
}
