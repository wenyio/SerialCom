package com.iscolt.serialcom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.ui.components.SettingSwitchCard


@Composable
fun EmptySessionsScreen(onAddSession: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                stringResource(R.string.empty_sessions_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(R.string.empty_sessions_message),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onAddSession) {
                Text(stringResource(R.string.action_add))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptySessionsScreenPreview() {
    EmptySessionsScreen(onAddSession = {})
}

@Composable
fun SettingsScreen(
    showTimestamp: Boolean,
    onShowTimestampChange: (Boolean) -> Unit,
    showFullTimestamp: Boolean,
    onShowFullTimestampChange: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Text(
                stringResource(R.string.settings_section_terminal),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            SettingSwitchCard(
                label = stringResource(R.string.setting_show_timestamp),
                checked = showTimestamp,
                onCheckedChange = onShowTimestampChange
            )
        }
        item {
            SettingSwitchCard(
                label = stringResource(R.string.setting_show_full_timestamp),
                checked = showFullTimestamp,
                onCheckedChange = onShowFullTimestampChange,
                enabled = showTimestamp
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(
        showTimestamp = false,
        onShowTimestampChange = {},
        showFullTimestamp = false,
        onShowFullTimestampChange = {}
    )
}
