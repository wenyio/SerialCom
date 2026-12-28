package com.iscolt.serialcom.data

import android.content.Context

class AppSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun loadShowTimestamp(): Boolean = preferences.getBoolean(KEY_SHOW_TIMESTAMP, false)

    fun loadLanguage(): AppLanguage = AppLanguage.fromStoredValue(
        preferences.getString(KEY_LANGUAGE, null)
    )

    fun saveLanguage(language: AppLanguage) {
        preferences.edit().putString(KEY_LANGUAGE, language.storedValue).apply()
    }

    fun saveShowTimestamp(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOW_TIMESTAMP, value).apply()
    }

    fun loadShowFullTimestamp(): Boolean = preferences.getBoolean(KEY_SHOW_FULL_TIMESTAMP, false)

    fun saveShowFullTimestamp(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOW_FULL_TIMESTAMP, value).apply()
    }

    fun loadCommonBaudRates(defaults: List<String>): List<String> {
        val stored = preferences.getString(KEY_COMMON_BAUD_RATES, null) ?: return normalizeBaudRates(defaults)
        return normalizeBaudRates(stored.split(BAUD_RATE_SEPARATOR))
    }

    fun saveCommonBaudRates(rates: List<String>): List<String> {
        val normalized = normalizeBaudRates(rates)
        preferences.edit()
            .putString(KEY_COMMON_BAUD_RATES, normalized.joinToString(BAUD_RATE_SEPARATOR))
            .apply()
        return normalized
    }

    private fun normalizeBaudRates(rates: List<String>): List<String> = rates
        .mapNotNull { rate ->
            rate.trim().toLongOrNull()
                ?.takeIf { it in 1..Int.MAX_VALUE }
                ?.toString()
        }
        .distinct()

    companion object {
        private const val PREFERENCES_NAME = "serialcom_settings"
        private const val KEY_SHOW_TIMESTAMP = "show_timestamp"
        private const val KEY_SHOW_FULL_TIMESTAMP = "show_full_timestamp"
        private const val KEY_COMMON_BAUD_RATES = "common_baud_rates"
        private const val KEY_LANGUAGE = "language"
        private const val BAUD_RATE_SEPARATOR = ","
    }
}
