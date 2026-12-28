package com.iscolt.serialcom.data

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import com.iscolt.serialcom.R
import com.iscolt.serialcom.serial.ForwardDirection
import com.iscolt.serialcom.serial.SerialDisplayMode
import com.iscolt.serialcom.serial.SerialSendMode
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import java.util.Locale

class SessionSettingsStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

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
            parity = decodeParity(preferences.getString("${prefix}parity", null)),
            stopBits = preferences.getString("${prefix}stopBits", "1") ?: "1",
            flowControl = decodeFlowControl(preferences.getString("${prefix}flowControl", null)),
            targetPath = preferences.getString("${prefix}targetPath", "") ?: "",
            targetBaudRate = preferences.getString("${prefix}targetBaudRate", "115200") ?: "115200",
            lineEnding = decodeLineEnding(preferences.getString("${prefix}lineEnding", null)),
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
        putSettings(preferences.edit(), prefix, settings).apply()
    }

    fun loadDisplayMode(index: Int): SerialDisplayMode = runCatching {
        SerialDisplayMode.valueOf(
            preferences.getString("${key(index)}displayMode", SerialDisplayMode.TEXT.name)
                ?: SerialDisplayMode.TEXT.name
        )
    }.getOrDefault(SerialDisplayMode.TEXT)

    fun saveDisplayMode(index: Int, mode: SerialDisplayMode) {
        preferences.edit().putString("${key(index)}displayMode", mode.name).apply()
    }

    fun loadSendMode(index: Int): SerialSendMode = runCatching {
        SerialSendMode.valueOf(
            preferences.getString("${key(index)}sendMode", SerialSendMode.TEXT.name)
                ?: SerialSendMode.TEXT.name
        )
    }.getOrDefault(SerialSendMode.TEXT)

    fun saveSendMode(index: Int, mode: SerialSendMode) {
        preferences.edit().putString("${key(index)}sendMode", mode.name).apply()
    }

    fun saveSession(index: Int, kind: SessionKind, settings: SessionSerialSettings) {
        val prefix = key(index)
        putSettings(preferences.edit(), prefix, settings)
            .putString("${prefix}kind", kind.name)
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

    private fun putSettings(
        editor: SharedPreferences.Editor,
        prefix: String,
        settings: SessionSerialSettings
    ): SharedPreferences.Editor = editor
            .putString("${prefix}devicePath", settings.devicePath)
            .putString("${prefix}baudRate", settings.baudRate)
            .putString("${prefix}dataBits", settings.dataBits)
            .putString("${prefix}parity", encodeParity(settings.parity))
            .putString("${prefix}stopBits", settings.stopBits)
            .putString("${prefix}flowControl", encodeFlowControl(settings.flowControl))
            .putString("${prefix}targetPath", settings.targetPath)
            .putString("${prefix}targetBaudRate", settings.targetBaudRate)
            .putString("${prefix}lineEnding", encodeLineEnding(settings.lineEnding))
            .putString("${prefix}forwardDirection", settings.forwardDirection.name)
    private fun encodeParity(value: String): String = when {
        value == "EVEN" || matchesString(value, R.string.parity_even) -> "EVEN"
        value == "ODD" || matchesString(value, R.string.parity_odd) -> "ODD"
        else -> "NONE"
    }

    private fun decodeParity(value: String?): String = when (value?.uppercase()) {
        "EVEN" -> appContext.getString(R.string.parity_even)
        "ODD" -> appContext.getString(R.string.parity_odd)
        else -> appContext.getString(R.string.parity_none)
    }

    private fun encodeFlowControl(value: String): String = when {
        value == "HARDWARE" || matchesString(value, R.string.flow_control_hardware) -> "HARDWARE"
        value == "SOFTWARE" || matchesString(value, R.string.flow_control_software) -> "SOFTWARE"
        else -> "NONE"
    }

    private fun decodeFlowControl(value: String?): String = when (value?.uppercase()) {
        "HARDWARE" -> appContext.getString(R.string.flow_control_hardware)
        "SOFTWARE" -> appContext.getString(R.string.flow_control_software)
        else -> appContext.getString(R.string.flow_control_none)
    }

    private fun encodeLineEnding(value: String): String = when {
        value == "LF" || matchesString(value, R.string.line_ending_lf) -> "LF"
        value == "CRLF" || matchesString(value, R.string.line_ending_crlf) -> "CRLF"
        else -> "NONE"
    }

    private fun decodeLineEnding(value: String?): String = when (value?.uppercase()) {
        "LF" -> appContext.getString(R.string.line_ending_lf)
        "CRLF" -> appContext.getString(R.string.line_ending_crlf)
        else -> appContext.getString(R.string.line_ending_none)
    }

    private fun matchesString(value: String, resourceId: Int): Boolean {
        return listOf(Locale.getDefault(), Locale.ENGLISH, Locale.SIMPLIFIED_CHINESE)
            .distinct()
            .any { locale ->
                val configuration = Configuration(appContext.resources.configuration).apply {
                    setLocale(locale)
                }
                value == appContext.createConfigurationContext(configuration).getString(resourceId)
            }
    }

    private fun key(index: Int): String = "session_${index}_"

    companion object {
        private const val PREFERENCES_NAME = "serialcom_sessions"
        private const val SESSION_COUNT_KEY = "session_count"
        private val SESSION_DEVICE_PATH_KEY = Regex("session_(\\d+)_devicePath")
    }
}
