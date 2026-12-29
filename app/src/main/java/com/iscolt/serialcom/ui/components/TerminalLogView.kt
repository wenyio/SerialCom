package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.serial.SerialDisplayMode
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.serial.TerminalMessage
import com.iscolt.serialcom.ui.screens.formatMessageLabel
import com.iscolt.serialcom.ui.screens.formatPayloadLines
import com.iscolt.serialcom.ui.screens.formatTimestamp

@Composable
fun TerminalLogView(
    runtime: SerialRuntimeState,
    displayMode: SerialDisplayMode,
    showTimestamp: Boolean,
    showFullTimestamp: Boolean,
    scrollState: androidx.compose.foundation.ScrollState,
    rxLabel: String,
    txLabel: String,
    pathDirectionFormat: String
) {
    LaunchedEffect(runtime.messages.lastOrNull(), showTimestamp, showFullTimestamp) {
        withFrameNanos { }
        scrollState.scrollTo(scrollState.maxValue)
    }
    SelectionContainer {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(scrollState).padding(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            runtime.messages.forEach { message ->
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatMessageLabel(message, rxLabel, txLabel, pathDirectionFormat),
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (showTimestamp) {
                            Text(
                                text = stringResource(R.string.terminal_timestamp_format, formatTimestamp(message.timestampMillis, showFullTimestamp)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    formatPayloadLines(message, displayMode).forEach { payload ->
                        Text(payload, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
