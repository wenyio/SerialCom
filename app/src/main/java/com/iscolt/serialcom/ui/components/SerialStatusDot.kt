package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.serial.SerialSessionState

@Composable
fun SerialStatusDot(
    state: SerialSessionState,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .size(9.dp)
            .background(
                when (state) {
                    SerialSessionState.RUNNING -> Color(0xFF2E7D32)
                    SerialSessionState.ERROR,
                    SerialSessionState.DISCONNECTED -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline
                },
                CircleShape
            )
    )
}

@Preview(showBackground = true)
@Composable
private fun SerialStatusDotPreview() {
    SerialStatusDot(SerialSessionState.ERROR)
}
