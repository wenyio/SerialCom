package com.iscolt.serialcom.data

import android.content.Context

class AppSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun loadShowTimestamp(): Boolean = preferences.getBoolean(KEY_SHOW_TIMESTAMP, false)

    fun saveShowTimestamp(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOW_TIMESTAMP, value).apply()
    }

    fun loadShowFullTimestamp(): Boolean = preferences.getBoolean(KEY_SHOW_FULL_TIMESTAMP, false)

    fun saveShowFullTimestamp(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOW_FULL_TIMESTAMP, value).apply()
    }

    companion object {
        private const val PREFERENCES_NAME = "serialcom_settings"
        private const val KEY_SHOW_TIMESTAMP = "show_timestamp"
        private const val KEY_SHOW_FULL_TIMESTAMP = "show_full_timestamp"
    }
}
