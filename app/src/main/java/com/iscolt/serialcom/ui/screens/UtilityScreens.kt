package com.iscolt.serialcom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.ui.components.SettingSwitchCard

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
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
