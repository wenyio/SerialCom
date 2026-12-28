package com.iscolt.serialcom.data

enum class AppLanguage(val storedValue: String, val languageTag: String?) {
    SYSTEM("system", null),
    CHINESE("zh", "zh"),
    ENGLISH("en", "en");

    companion object {
        fun fromStoredValue(value: String?): AppLanguage = entries.firstOrNull {
            it.storedValue == value
        } ?: SYSTEM
    }
}
