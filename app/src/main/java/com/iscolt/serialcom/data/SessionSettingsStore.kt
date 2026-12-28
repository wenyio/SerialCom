package com.iscolt.serialcom.data

import android.content.Context
import com.iscolt.serialcom.serial.ForwardDirection
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings

class SessionSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    data class SessionRecord(
        val index: Int,
        val kind: SessionKind,
        val settings: SessionSerialSettings
    )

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

    fun loadSessionRecords(): List<SessionRecord> {
        val storedIndices = preferences.all.keys.mapNotNull { key ->
            SESSION_DEVICE_PATH_KEY.matchEntire(key)?.groupValues?.getOrNull(1)?.toIntOrNull()
        }.toSet()
        val count = preferences.getInt(SESSION_COUNT_KEY, 0)
        val indices = (storedIndices + (0 until count)).sorted()
        return indices.mapNotNull { index ->
            val settings = load(index) ?: return@mapNotNull null
            val kind = runCatching {
                SessionKind.valueOf(
                    preferences.getString("${key(index)}kind", SessionKind.Serial.name)
                        ?: SessionKind.Serial.name
                )
            }.getOrDefault(SessionKind.Serial)
            SessionRecord(index, kind, settings)
        }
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

    fun saveSession(index: Int, kind: SessionKind, settings: SessionSerialSettings) {
        save(index, settings)
        preferences.edit()
            .putString("${key(index)}kind", kind.name)
            .putInt(SESSION_COUNT_KEY, maxOf(preferences.getInt(SESSION_COUNT_KEY, 0), index + 1))
            .apply()
    }

    fun delete(index: Int) {
        val prefix = key(index)
        preferences.edit()
            .also { editor ->
                preferences.all.keys
                    .filter { it.startsWith(prefix) }
                    .forEach(editor::remove)
            }
            .apply()
    }

    private fun key(index: Int): String = "session_${index}_"

    companion object {
        private const val PREFERENCES_NAME = "serialcom_sessions"
        private const val SESSION_COUNT_KEY = "session_count"
        private val SESSION_DEVICE_PATH_KEY = Regex("session_(\\d+)_devicePath")
    }
}
