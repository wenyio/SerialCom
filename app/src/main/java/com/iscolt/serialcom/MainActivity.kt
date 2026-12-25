package com.iscolt.serialcom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.tooling.preview.Preview
import com.iscolt.serialcom.ui.SerialComApp
import com.iscolt.serialcom.ui.theme.SerialComTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SerialComTheme {
                SerialComApp()
            }
        }
    }
}
