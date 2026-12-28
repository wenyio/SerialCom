package com.iscolt.serialcom.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.iscolt.serialcom.R
import com.iscolt.serialcom.serial.SerialDeviceDiscovery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DevicePathPicker(
    label: String,
    selectedPath: String,
    onSelected: (String) -> Unit
) {
    var chooserVisible by remember { mutableStateOf(false) }
    val devices by produceState(initialValue = emptyList<String>(), chooserVisible) {
        if (chooserVisible) {
            value = withContext(Dispatchers.IO) { SerialDeviceDiscovery.discover() }
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedPath,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon(expanded = chooserVisible)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { chooserVisible = true }
        )
    }

    if (chooserVisible) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { chooserVisible = false },
            sheetState = androidx.compose.material3.rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            DevicePathSelectionSheet(
                label = label,
                selectedPath = selectedPath,
                devices = devices,
                onDismiss = { chooserVisible = false },
                onConfirm = { path ->
                    onSelected(path)
                    chooserVisible = false
                }
            )
        }
    }
}

@Composable
private fun DevicePathSelectionSheet(
    label: String,
    selectedPath: String,
    devices: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var draftPath by remember(selectedPath) { mutableStateOf(selectedPath) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            stringResource(R.string.device_path_picker_title),
            style = MaterialTheme.typography.headlineSmall
        )
        OutlinedTextField(
            value = draftPath,
            onValueChange = { draftPath = it },
            label = { Text(label) },
            placeholder = { Text(stringResource(R.string.device_path_input_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            stringResource(R.string.discovered_devices),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (devices.isEmpty()) {
                Text(
                    stringResource(R.string.no_discovered_devices),
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                devices.forEach { device ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { draftPath = device },
                        shape = MaterialTheme.shapes.medium,
                        color = if (device == draftPath) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                    ) {
                        Text(
                            device,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.Button(
                onClick = { onConfirm(draftPath) },
                modifier = Modifier.weight(1f),
                enabled = draftPath.isNotBlank()
            ) {
                Text(stringResource(R.string.action_confirm))
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BaudRatePicker(
    label: String,
    selectedRate: String,
    commonRates: List<String>,
    onSelected: (String) -> Unit,
    onRemember: (String) -> Unit = {}
) {
    var chooserVisible by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedRate,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon(expanded = chooserVisible)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { chooserVisible = true }
        )
    }

    if (chooserVisible) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { chooserVisible = false },
            sheetState = androidx.compose.material3.rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            BaudRateSelectionSheet(
                label = label,
                selectedRate = selectedRate,
                commonRates = commonRates,
                onDismiss = { chooserVisible = false },
                onConfirm = { rate, rememberRate ->
                    onSelected(rate)
                    if (rememberRate) {
                        onRemember(rate)
                    }
                    chooserVisible = false
                }
            )
        }
    }
}

@Composable
private fun BaudRateSelectionSheet(
    label: String,
    selectedRate: String,
    commonRates: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, Boolean) -> Unit
) {
    var draftRate by remember(selectedRate) { mutableStateOf(selectedRate) }
    var rememberNewRate by remember(selectedRate) { mutableStateOf(false) }
    val normalizedDraftRate = draftRate.toLongOrNull()
        ?.takeIf { it in 1..Int.MAX_VALUE }
        ?.toString()
    val canRemember = normalizedDraftRate != null && normalizedDraftRate !in commonRates

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            stringResource(R.string.baud_rate_picker_title),
            style = MaterialTheme.typography.headlineSmall
        )
        OutlinedTextField(
            value = draftRate,
            onValueChange = { draftRate = it.filter(Char::isDigit) },
            label = { Text(label) },
            placeholder = { Text(stringResource(R.string.baud_rate_input_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (commonRates.isNotEmpty()) {
            Text(
                stringResource(R.string.common_baud_rates),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                commonRates.forEach { rate ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { draftRate = rate },
                        shape = MaterialTheme.shapes.medium,
                        color = if (rate == draftRate) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                    ) {
                        Text(
                            rate,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        if (canRemember) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = rememberNewRate,
                    onCheckedChange = { rememberNewRate = it }
                )
                Text(stringResource(R.string.remember_baud_rate))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.Button(
                onClick = {
                    normalizedDraftRate?.let {
                        onConfirm(it, rememberNewRate && canRemember)
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = normalizedDraftRate != null
            ) {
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
private fun DevicePathSelectionSheetPreview() {
    DevicePathSelectionSheet(
        label = stringResource(R.string.field_device_path),
        selectedPath = stringResource(R.string.path_tty_s1),
        devices = listOf(
            stringResource(R.string.path_tty_s1),
            stringResource(R.string.path_tty_gs0),
            stringResource(R.string.path_tty_s2),
            stringResource(R.string.path_tty_usb0)
        ),
        onDismiss = {},
        onConfirm = {}
    )
}

@Composable
fun SerialChoiceRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelected(option) },
                    label = { Text(option) }
                )
            }
        }
    }
}

@Composable
fun SerialFormatSummary(
    dataBits: String,
    parity: String,
    stopBits: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.field_serial_format), style = MaterialTheme.typography.labelLarge)
        Text(
            stringResource(
                R.string.serial_format_summary,
                dataBits,
                when (parity) {
                    stringResource(R.string.parity_even) -> stringResource(R.string.parity_symbol_even)
                    stringResource(R.string.parity_odd) -> stringResource(R.string.parity_symbol_odd)
                    else -> stringResource(R.string.parity_symbol_none)
                },
                stopBits
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SerialAdvancedFields(
    dataBits: String,
    parity: String,
    stopBits: String,
    flowControl: String,
    lineEnding: String,
    autoReconnect: Boolean,
    openAfterCreate: Boolean,
    onDataBitsChange: (String) -> Unit,
    onParityChange: (String) -> Unit,
    onStopBitsChange: (String) -> Unit,
    onFlowControlChange: (String) -> Unit,
    onLineEndingChange: (String) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onOpenAfterCreateChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SerialChoiceRow(
                label = stringResource(R.string.field_data_bits),
                options = listOf(stringResource(R.string.data_bits_7), stringResource(R.string.data_bits_8)),
                selected = dataBits,
                onSelected = onDataBitsChange
            )
            SerialChoiceRow(
                label = stringResource(R.string.field_parity),
                options = listOf(
                    stringResource(R.string.parity_none),
                    stringResource(R.string.parity_even),
                    stringResource(R.string.parity_odd)
                ),
                selected = parity,
                onSelected = onParityChange
            )
            SerialChoiceRow(
                label = stringResource(R.string.field_stop_bits),
                options = listOf(stringResource(R.string.stop_bits_1), stringResource(R.string.stop_bits_2)),
                selected = stopBits,
                onSelected = onStopBitsChange
            )
            SerialChoiceRow(
                label = stringResource(R.string.field_flow_control),
                options = listOf(
                    stringResource(R.string.flow_control_none),
                    stringResource(R.string.flow_control_hardware),
                    stringResource(R.string.flow_control_software)
                ),
                selected = flowControl,
                onSelected = onFlowControlChange
            )
            SerialChoiceRow(
                label = stringResource(R.string.field_line_ending),
                options = listOf(
                    stringResource(R.string.line_ending_none),
                    stringResource(R.string.line_ending_lf),
                    stringResource(R.string.line_ending_crlf)
                ),
                selected = lineEnding,
                onSelected = onLineEndingChange
            )
            SwitchRow(
                label = stringResource(R.string.option_auto_reconnect),
                checked = autoReconnect,
                onCheckedChange = onAutoReconnectChange
            )
            SwitchRow(
                label = stringResource(R.string.option_open_after_create),
                checked = openAfterCreate,
                onCheckedChange = onOpenAfterCreateChange
            )
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Preview(showBackground = true)
@Composable
private fun DevicePathPickerPreview() {
    DevicePathPicker(
        label = stringResource(R.string.field_device_path),
        selectedPath = stringResource(R.string.path_tty_s1),
        onSelected = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun BaudRatePickerPreview() {
    BaudRatePicker(
        label = stringResource(R.string.field_baud_rate),
        selectedRate = stringResource(R.string.baud_rate_115200),
        commonRates = listOf(
            stringResource(R.string.baud_rate_9600),
            stringResource(R.string.baud_rate_115200),
            stringResource(R.string.baud_rate_921600)
        ),
        onSelected = {}
    )
}
