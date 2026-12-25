package com.iscolt.serialcom.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DevicePathPicker(
    label: String,
    selectedPath: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var inputValue by remember(selectedPath) { mutableStateOf(selectedPath) }
    val devices = listOf(
        stringResource(R.string.path_tty_s1),
        stringResource(R.string.path_tty_gs0),
        stringResource(R.string.path_tty_s2),
        stringResource(R.string.path_tty_usb0)
    )

    androidx.compose.material3.ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = inputValue,
            onValueChange = {
                inputValue = it
                onSelected(it)
                expanded = true
            },
            label = { Text(label) },
            placeholder = { Text(stringResource(R.string.device_path_input_hint)) },
            trailingIcon = {
                androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            devices.forEach { device ->
                DropdownMenuItem(
                    text = { Text(device) },
                    onClick = {
                        inputValue = device
                        onSelected(device)
                        expanded = false
                    }
                )
            }
        }
    }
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
                    stringResource(R.string.flow_control_hardware)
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






