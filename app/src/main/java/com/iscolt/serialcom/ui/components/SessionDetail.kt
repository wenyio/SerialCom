package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.SessionKind

@Composable
fun SessionDetail(session: SessionItem, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.displaySubtitle ?: stringResource(session.subtitleResId), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusPill(stringResource(session.statusResId), session.connected)
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (session.kind == SessionKind.Serial) {
                DetailLine(stringResource(R.string.detail_serial_parameters), session.displayConfig ?: stringResource(session.configResId))
                DetailLine(stringResource(R.string.detail_received_data), stringResource(session.rxResId))
                DetailLine(stringResource(R.string.detail_sent_data), stringResource(session.txResId))
                DetailLine(
                    stringResource(R.string.detail_device_type),
                    stringResource(
                        if (session.subtitleResId == R.string.path_tty_gs0 ||
                            session.subtitleResId == R.string.path_tty_gs0_to_tty_s1
                        ) {
                            R.string.device_type_usb_gadget
                        } else {
                            R.string.device_type_linux_tty
                        }
                    )
                )
            } else {
                DetailLine(stringResource(R.string.detail_forward_mode), session.displayConfig ?: stringResource(session.configResId))
                DetailLine(stringResource(R.string.detail_received_data), stringResource(session.rxResId))
                DetailLine(stringResource(R.string.detail_sent_data), stringResource(session.txResId))
                DetailLine(stringResource(R.string.detail_runtime_status), stringResource(session.statusResId))
            }
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(20.dp))
            Text(stringResource(R.string.recent_data), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Spacer(modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}) {
                    Text(stringResource(if (session.kind == SessionKind.Serial) R.string.action_terminal else R.string.action_view))
                }
                OutlinedButton(onClick = {}) {
                    Text(stringResource(if (session.connected) R.string.action_stop else R.string.action_open))
                }
                OutlinedButton(onClick = {}) { Text(stringResource(R.string.action_configure)) }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}


