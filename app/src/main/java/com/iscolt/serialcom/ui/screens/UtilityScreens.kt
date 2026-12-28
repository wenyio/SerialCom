package com.iscolt.serialcom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.data.AppLanguage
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
@OptIn(ExperimentalMaterial3Api::class)
fun SettingsPage(
    onBack: () -> Unit,
    showTimestamp: Boolean,
    onShowTimestampChange: (Boolean) -> Unit,
    showFullTimestamp: Boolean,
    onShowFullTimestampChange: (Boolean) -> Unit,
    appLanguage: AppLanguage,
    onAppLanguageChange: (AppLanguage) -> Unit,
    commonBaudRates: List<String>,
    onCommonBaudRatesChange: (List<String>) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back_icon_description)
                        )
                    }
                },
                title = { Text(stringResource(R.string.nav_settings), fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SettingsScreen(
                showTimestamp = showTimestamp,
                onShowTimestampChange = onShowTimestampChange,
                showFullTimestamp = showFullTimestamp,
                onShowFullTimestampChange = onShowFullTimestampChange,
                appLanguage = appLanguage,
                onAppLanguageChange = onAppLanguageChange,
                commonBaudRates = commonBaudRates,
                onCommonBaudRatesChange = onCommonBaudRatesChange
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPagePreview() {
    SettingsPage(
        onBack = {},
        showTimestamp = true,
        onShowTimestampChange = {},
        showFullTimestamp = false,
        onShowFullTimestampChange = {},
        appLanguage = AppLanguage.SYSTEM,
        onAppLanguageChange = {},
        commonBaudRates = listOf(
            stringResource(R.string.baud_rate_9600),
            stringResource(R.string.baud_rate_115200)
        ),
        onCommonBaudRatesChange = {}
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SettingsScreen(
    showTimestamp: Boolean,
    onShowTimestampChange: (Boolean) -> Unit,
    showFullTimestamp: Boolean,
    onShowFullTimestampChange: (Boolean) -> Unit,
    appLanguage: AppLanguage,
    onAppLanguageChange: (AppLanguage) -> Unit,
    commonBaudRates: List<String>,
    onCommonBaudRatesChange: (List<String>) -> Unit
) {
    var showBaudRateDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Text(
                stringResource(R.string.general_settings),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLanguageDialog = true },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.setting_language),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        stringResource(
                            when (appLanguage) {
                                AppLanguage.SYSTEM -> R.string.language_system
                                AppLanguage.CHINESE -> R.string.language_chinese
                                AppLanguage.ENGLISH -> R.string.language_english
                            }
                        ),
                        modifier = Modifier.padding(top = 6.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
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
        item {
            Text(
                stringResource(R.string.settings_section_serial),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showBaudRateDialog = true },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.setting_common_baud_rates),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (commonBaudRates.isEmpty()) {
                            stringResource(R.string.no_common_baud_rates)
                        } else {
                            commonBaudRates.joinToString(", ")
                        },
                        modifier = Modifier.padding(top = 6.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (showBaudRateDialog) {
        ModalBottomSheet(
            onDismissRequest = { showBaudRateDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            CommonBaudRatesSheet(
                rates = commonBaudRates,
                onRatesChange = onCommonBaudRatesChange,
                onDismiss = { showBaudRateDialog = false }
            )
        }
    }
    if (showLanguageDialog) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            LanguageSheet(
                selectedLanguage = appLanguage,
                onLanguageSelected = {
                    showLanguageDialog = false
                    onAppLanguageChange(it)
                },
                onDismiss = { showLanguageDialog = false }
            )
        }
    }
}

@Composable
private fun LanguageSheet(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(R.string.language_picker_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        listOf(
            AppLanguage.SYSTEM to R.string.language_system,
            AppLanguage.CHINESE to R.string.language_chinese,
            AppLanguage.ENGLISH to R.string.language_english
        ).forEach { (language, labelRes) ->
            SettingLanguageOption(
                label = stringResource(labelRes),
                selected = language == selectedLanguage,
                onClick = { onLanguageSelected(language) }
            )
        }
        OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_cancel))
        }
    }
}

@Composable
private fun SettingLanguageOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Text(
            label,
            modifier = Modifier.padding(16.dp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun CommonBaudRatesSheet(
    rates: List<String>,
    onRatesChange: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var draftRate by remember { mutableStateOf("") }
    val normalizedDraftRate = draftRate.toLongOrNull()
        ?.takeIf { it in 1..Int.MAX_VALUE }
        ?.toString()
    val canAdd = normalizedDraftRate != null && normalizedDraftRate !in rates

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            stringResource(R.string.common_baud_rates),
            style = MaterialTheme.typography.headlineSmall
        )
        Column(
            modifier = Modifier
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rates.forEach { rate ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(rate)
                    TextButton(onClick = { onRatesChange(rates - rate) }) {
                        Text(stringResource(R.string.action_delete))
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draftRate,
                onValueChange = { draftRate = it.filter(Char::isDigit) },
                label = { Text(stringResource(R.string.add_baud_rate)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (canAdd) {
                        onRatesChange(rates + normalizedDraftRate!!)
                        draftRate = ""
                    }
                },
                enabled = canAdd
            ) {
                Text(stringResource(R.string.action_add))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_confirm))
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_cancel))
            }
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
        onShowFullTimestampChange = {},
        appLanguage = AppLanguage.SYSTEM,
        onAppLanguageChange = {},
        commonBaudRates = listOf(
            stringResource(R.string.baud_rate_9600),
            stringResource(R.string.baud_rate_115200),
            stringResource(R.string.baud_rate_921600)
        ),
        onCommonBaudRatesChange = {}
    )
}
