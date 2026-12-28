package com.iscolt.serialcom.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.serial.ForwardDirection
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import kotlinx.coroutines.launch

data class NewSessionDraft(
    val kind: SessionKind,
    val devicePath: String,
    val targetPath: String,
    val baudRate: String,
    val targetBaudRate: String,
    val dataBits: String,
    val parity: String,
    val stopBits: String,
    val flowControl: String,
    val lineEnding: String,
    val autoReconnect: Boolean,
    val openAfterCreate: Boolean,
    val forwardDirection: ForwardDirection
)

@Composable
fun AddSessionSheet(
    onDismiss: () -> Unit,
    onCreate: (NewSessionDraft) -> Unit = {},
    commonBaudRates: List<String> = emptyList(),
    onRememberBaudRate: (String) -> Unit = {}
) {
    val defaultPath = stringResource(R.string.default_device_path)
    val defaultBaudRate = stringResource(R.string.default_baud_rate)
    val defaultDataBits = stringResource(R.string.data_bits_8)
    val defaultParity = stringResource(R.string.parity_none)
    val defaultStopBits = stringResource(R.string.stop_bits_1)
    val defaultFlowControl = stringResource(R.string.flow_control_none)
    val defaultLineEnding = stringResource(R.string.line_ending_none)
    var kind by remember { mutableStateOf(SessionKind.Serial) }
    var path by remember(defaultPath) { mutableStateOf(defaultPath) }
    var targetPath by remember { mutableStateOf("") }
    var baudRate by remember(defaultBaudRate) { mutableStateOf(defaultBaudRate) }
    var targetBaudRate by remember(defaultBaudRate) { mutableStateOf(defaultBaudRate) }
    var dataBits by remember(defaultDataBits) { mutableStateOf(defaultDataBits) }
    var parity by remember(defaultParity) { mutableStateOf(defaultParity) }
    var stopBits by remember(defaultStopBits) { mutableStateOf(defaultStopBits) }
    var flowControl by remember(defaultFlowControl) { mutableStateOf(defaultFlowControl) }
    var lineEnding by remember(defaultLineEnding) { mutableStateOf(defaultLineEnding) }
    var autoReconnect by remember { mutableStateOf(true) }
    var openAfterCreate by remember { mutableStateOf(true) }
    var forwardDirection by remember { mutableStateOf(ForwardDirection.BIDIRECTIONAL) }

    ConnectionFormSheet(
        title = stringResource(R.string.add_session),
        kind = kind,
        devicePath = path,
        targetPath = targetPath,
        baudRate = baudRate,
        targetBaudRate = targetBaudRate,
        dataBits = dataBits,
        parity = parity,
        stopBits = stopBits,
        flowControl = flowControl,
        lineEnding = lineEnding,
        autoReconnect = autoReconnect,
        openAfterCreate = openAfterCreate,
        forwardDirection = forwardDirection,
        onForwardDirectionChange = { forwardDirection = it },
        primaryAction = stringResource(R.string.action_create),
        onKindChange = { kind = it },
        onDevicePathChange = { path = it },
        onTargetPathChange = { targetPath = it },
        onBaudRateChange = { baudRate = it },
        onTargetBaudRateChange = { targetBaudRate = it },
        commonBaudRates = commonBaudRates,
        onRememberBaudRate = onRememberBaudRate,
        onDataBitsChange = { dataBits = it },
        onParityChange = { parity = it },
        onStopBitsChange = { stopBits = it },
        onFlowControlChange = { flowControl = it },
        onLineEndingChange = { lineEnding = it },
        onAutoReconnectChange = { autoReconnect = it },
        onOpenAfterCreateChange = { openAfterCreate = it },
        onDismiss = onDismiss,
        onPrimaryAction = {
            onCreate(
                NewSessionDraft(
                    kind = kind,
                    devicePath = path,
                    targetPath = targetPath,
                    baudRate = baudRate,
                    targetBaudRate = targetBaudRate,
                    dataBits = dataBits,
                    parity = parity,
                    stopBits = stopBits,
                    flowControl = flowControl,
                    lineEnding = lineEnding,
                    autoReconnect = autoReconnect,
                    openAfterCreate = openAfterCreate,
                    forwardDirection = forwardDirection
                )
            )
            onDismiss()
        }
    )
}

@Composable
fun ConnectionFormSheet(
    title: String,
    kind: SessionKind,
    devicePath: String,
    targetPath: String,
    baudRate: String,
    targetBaudRate: String = baudRate,
    dataBits: String,
    parity: String,
    stopBits: String,
    flowControl: String,
    lineEnding: String,
    autoReconnect: Boolean,
    openAfterCreate: Boolean,
    forwardDirection: ForwardDirection = ForwardDirection.BIDIRECTIONAL,
    primaryAction: String,
    onKindChange: (SessionKind) -> Unit,
    onDevicePathChange: (String) -> Unit,
    onTargetPathChange: (String) -> Unit,
    onBaudRateChange: (String) -> Unit,
    onTargetBaudRateChange: (String) -> Unit = {},
    commonBaudRates: List<String> = emptyList(),
    onRememberBaudRate: (String) -> Unit = {},
    onDataBitsChange: (String) -> Unit,
    onParityChange: (String) -> Unit,
    onStopBitsChange: (String) -> Unit,
    onFlowControlChange: (String) -> Unit,
    onLineEndingChange: (String) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onOpenAfterCreateChange: (Boolean) -> Unit,
    onForwardDirectionChange: (ForwardDirection) -> Unit = {},
    onDismiss: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val selectedTabIndex = pagerState.currentPage
    val basicPageScrollState = rememberScrollState()
    val advancedPageScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearFocusAndHideKeyboardOnTap()
            .fillMaxHeight()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)

        TabRow(selectedTabIndex = selectedTabIndex) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                text = { Text(stringResource(R.string.settings_tab_basic)) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                text = { Text(stringResource(R.string.settings_tab_advanced)) }
            )
        }

        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fill,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.Top
        ) { page ->
            if (page == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(basicPageScrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        stringResource(R.string.field_connection_type),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = kind == SessionKind.Serial,
                            onClick = { onKindChange(SessionKind.Serial) },
                            label = { Text(stringResource(R.string.session_type_serial)) }
                        )
                        FilterChip(
                            selected = kind == SessionKind.Forward,
                            onClick = { onKindChange(SessionKind.Forward) },
                            label = { Text(stringResource(R.string.session_type_forward)) }
                        )
                    }
                    DevicePathPicker(
                        label = stringResource(R.string.field_device_path),
                        selectedPath = devicePath,
                        onSelected = onDevicePathChange
                    )
                    BaudRatePicker(
                        label = stringResource(R.string.field_baud_rate),
                        selectedRate = baudRate,
                        commonRates = commonBaudRates,
                        onSelected = onBaudRateChange,
                        onRemember = onRememberBaudRate
                    )
                    if (kind == SessionKind.Forward) {
                        DevicePathPicker(
                            label = stringResource(R.string.field_target_device_path),
                            selectedPath = targetPath,
                            onSelected = onTargetPathChange
                        )
                        BaudRatePicker(
                            label = stringResource(R.string.field_target_baud_rate),
                            selectedRate = targetBaudRate,
                            commonRates = commonBaudRates,
                            onSelected = onTargetBaudRateChange,
                            onRemember = onRememberBaudRate
                        )
                        val bidirectionalLabel = stringResource(R.string.forward_direction_bidirectional)
                        val primaryToSecondaryLabel = stringResource(R.string.forward_direction_primary_to_secondary)
                        val secondaryToPrimaryLabel = stringResource(R.string.forward_direction_secondary_to_primary)
                        SerialChoiceRow(
                            label = stringResource(R.string.field_forward_direction),
                            options = listOf(bidirectionalLabel, primaryToSecondaryLabel, secondaryToPrimaryLabel),
                            selected = when (forwardDirection) {
                                ForwardDirection.BIDIRECTIONAL -> bidirectionalLabel
                                ForwardDirection.PRIMARY_TO_SECONDARY -> primaryToSecondaryLabel
                                ForwardDirection.SECONDARY_TO_PRIMARY -> secondaryToPrimaryLabel
                            },
                            onSelected = { value ->
                                onForwardDirectionChange(
                                    when (value) {
                                        primaryToSecondaryLabel -> ForwardDirection.PRIMARY_TO_SECONDARY
                                        secondaryToPrimaryLabel -> ForwardDirection.SECONDARY_TO_PRIMARY
                                        else -> ForwardDirection.BIDIRECTIONAL
                                    }
                                )
                            }
                        )
                    }
                    SerialFormatSummary(dataBits = dataBits, parity = parity, stopBits = stopBits)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(advancedPageScrollState)
                ) {
                    SerialAdvancedFields(
                        dataBits = dataBits,
                        parity = parity,
                        stopBits = stopBits,
                        flowControl = flowControl,
                        lineEnding = lineEnding,
                        autoReconnect = autoReconnect,
                        openAfterCreate = openAfterCreate,
                        onDataBitsChange = onDataBitsChange,
                        onParityChange = onParityChange,
                        onStopBitsChange = onStopBitsChange,
                        onFlowControlChange = onFlowControlChange,
                        onLineEndingChange = onLineEndingChange,
                        onAutoReconnectChange = onAutoReconnectChange,
                        onOpenAfterCreateChange = onOpenAfterCreateChange
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onPrimaryAction, modifier = Modifier.weight(1f)) { Text(primaryAction) }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun AddSessionSheetPreview() {
    AddSessionSheet(
        onDismiss = {},
        commonBaudRates = listOf(
            stringResource(R.string.baud_rate_9600),
            stringResource(R.string.baud_rate_115200),
            stringResource(R.string.baud_rate_921600)
        )
    )
}






