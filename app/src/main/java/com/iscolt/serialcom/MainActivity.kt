package com.iscolt.serialcom

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.tooling.preview.Preview
import com.iscolt.serialcom.ui.SerialComApp
import com.iscolt.serialcom.ui.theme.SerialComTheme
import com.iscolt.serialcom.data.AppLanguage
import com.iscolt.serialcom.data.AppLocale
import com.iscolt.serialcom.data.AppSettingsStore

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val language = AppSettingsStore(newBase).loadLanguage()
        super.attachBaseContext(AppLocale.wrap(newBase, language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLocale.apply(this, AppSettingsStore(this).loadLanguage())
        enableEdgeToEdge()
        setContent {
            SerialComTheme {
                SerialComApp()
            }
        }
    }
}
