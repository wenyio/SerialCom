package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import androidx.compose.ui.res.stringResource
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.ui.screens.formatBytes

@Composable
fun TerminalStatsRow(
    runtime: SerialRuntimeState,
    bytesUnitBytes: String,
    bytesUnitKilobytes: String,
    bytesUnitMegabytes: String,
    onShowError: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(
                R.string.rx_tx_format,
                formatBytes(runtime.rxBytes, bytesUnitBytes, bytesUnitKilobytes, bytesUnitMegabytes),
                formatBytes(runtime.txBytes, bytesUnitBytes, bytesUnitKilobytes, bytesUnitMegabytes)
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        runtime.lastError?.let { error ->
            Text(
                error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f).clickable(onClick = onShowError)
            )
        }
    }
}
